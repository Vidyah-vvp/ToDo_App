package com.example.todo

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.ViewModelProvider
import java.text.SimpleDateFormat
import java.util.*

class AddEditTaskActivity : AppCompatActivity() {

    private lateinit var viewModel: TaskViewModel
    private var deadlineMillis = 0L
    private var reminderMillis = 0L
    private var editingTask: TaskEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_task)

        viewModel = ViewModelProvider(this)[TaskViewModel::class.java]

        val etTitle       = findViewById<EditText>(R.id.etTitle)
        val etDesc        = findViewById<EditText>(R.id.etDescription)
        val btnDeadline   = findViewById<Button>(R.id.btnPickDeadline)
        val btnReminder   = findViewById<Button>(R.id.btnPickReminder)
        val switchRepeat  = findViewById<SwitchCompat>(R.id.switchRepeat)
        val btnSave       = findViewById<Button>(R.id.btnSave)
        val tvDeadlineLbl = findViewById<TextView>(R.id.tvDeadlineLabel)
        val tvReminderLbl = findViewById<TextView>(R.id.tvReminderLabel)

        val fmt = SimpleDateFormat("MMM dd yyyy, hh:mm a", Locale.getDefault())

        val taskId = intent.getIntExtra("task_id", -1)

        if (taskId != -1) {
            supportActionBar?.title = "Edit Task"

            viewModel.allTasks.observe(this) { tasks ->
                tasks.find { it.id == taskId }?.let { task ->
                    if (editingTask == null) {
                        editingTask = task
                        etTitle.setText(task.title)
                        etDesc.setText(task.description)
                        switchRepeat.isChecked = task.isRepeating

                        if (task.deadlineMillis > 0) {
                            deadlineMillis = task.deadlineMillis
                            tvDeadlineLbl.text = fmt.format(Date(deadlineMillis))
                        }

                        if (task.reminderMillis > 0) {
                            reminderMillis = task.reminderMillis
                            tvReminderLbl.text = fmt.format(Date(reminderMillis))
                        }
                    }
                }
            }
        } else {
            supportActionBar?.title = "New Task"
        }

        btnDeadline.setOnClickListener {
            pickDateTime { millis ->
                deadlineMillis = millis
                tvDeadlineLbl.text = fmt.format(Date(millis))
            }
        }

        btnReminder.setOnClickListener {
            pickDateTime { millis ->
                reminderMillis = millis
                tvReminderLbl.text = fmt.format(Date(millis))
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()

            if (title.isEmpty()) {
                etTitle.error = getString(R.string.error_title_required)
                return@setOnClickListener
            }

            val task = (editingTask ?: TaskEntity(title = "")).copy(
                title       = title,
                description = etDesc.text.toString().trim(),
                deadlineMillis = deadlineMillis,
                reminderMillis = reminderMillis,
                isRepeating    = switchRepeat.isChecked
            )

            if (editingTask == null) {
                viewModel.insert(task)
            } else {
                viewModel.update(task)
                AlarmScheduler.cancel(this, task.id)
            }

            if (reminderMillis > 0 && reminderMillis > System.currentTimeMillis()) {
                AlarmScheduler.schedule(
                    context         = this,
                    taskId          = task.id,
                    title           = task.title,
                    triggerAtMillis = reminderMillis,
                    isRepeating     = task.isRepeating
                )
            }

            finish()
        }
    }

    private fun pickDateTime(onPicked: (Long) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                cal.set(year, month, dayOfMonth)
                TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        cal.set(Calendar.MINUTE, minute)
                        cal.set(Calendar.SECOND, 0)
                        onPicked(cal.timeInMillis)
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    false
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}
