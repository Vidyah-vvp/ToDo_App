package com.example.todo

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId    = intent.getIntExtra("task_id", -1)
        val taskTitle = intent.getStringExtra("task_title") ?: "Task reminder"
        val isRepeat  = intent.getBooleanExtra("is_repeating", false)

        // Show notification
        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("⏰ Reminder")
            .setContentText(taskTitle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(taskId, notification)

        // If repeating, reschedule for next day
        if (isRepeat && taskId != -1) {
            val nextTrigger = System.currentTimeMillis() + 24 * 60 * 60 * 1000L
            AlarmScheduler.schedule(context, taskId, taskTitle, nextTrigger, true)
        }
    }
}
