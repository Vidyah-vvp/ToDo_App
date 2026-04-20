package com.example.todo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            val dao = TaskDatabase.getDatabase(context).taskDao()
            
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val tasks = dao.getPendingTasksSync()
                    tasks.forEach { task ->
                        if (task.reminderMillis > System.currentTimeMillis()) {
                            AlarmScheduler.schedule(
                                context,
                                task.id,
                                task.title,
                                task.reminderMillis,
                                task.isRepeating
                            )
                        }
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
