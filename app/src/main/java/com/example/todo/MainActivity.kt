package com.example.todo

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: TaskViewModel
    private lateinit var adapter: TaskAdapter
    private var showCompleted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        NotificationHelper.createChannel(this)

        viewModel = ViewModelProvider(this)[TaskViewModel::class.java]

        val recycler = findViewById<RecyclerView>(R.id.recyclerTasks)
        val fab      = findViewById<FloatingActionButton>(R.id.fabAdd)
        val tabs     = findViewById<TabLayout>(R.id.tabLayout)

        adapter = TaskAdapter(
            onToggle = { viewModel.toggleComplete(it) },
            onEdit   = { task ->
                startActivity(
                    Intent(this, AddEditTaskActivity::class.java)
                        .putExtra("task_id", task.id)
                )
            },
            onDelete = { task ->
                AlarmScheduler.cancel(this, task.id)
                viewModel.delete(task)
            }
        )

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // Observe the correct list depending on tab
        observeTasks()

        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                showCompleted = tab.position == 1
                observeTasks()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        fab.setOnClickListener {
            startActivity(Intent(this, AddEditTaskActivity::class.java))
        }
    }

    private fun observeTasks() {
        if (showCompleted) {
            viewModel.completedTasks.observe(this) { adapter.submitList(it) }
        } else {
            viewModel.pendingTasks.observe(this) { adapter.submitList(it) }
        }
    }
}
