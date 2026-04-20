package com.example.todo

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private val onToggle: (TaskEntity) -> Unit,
    private val onEdit:   (TaskEntity) -> Unit,
    private val onDelete: (TaskEntity) -> Unit
) : ListAdapter<TaskEntity, TaskAdapter.TaskViewHolder>(DiffCallback()) {

    inner class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val checkbox:    CheckBox    = view.findViewById(R.id.checkboxTask)
        val tvTitle:     TextView    = view.findViewById(R.id.tvTitle)
        val tvDeadline:  TextView    = view.findViewById(R.id.tvDeadline)
        val tvRepeat:    TextView    = view.findViewById(R.id.tvRepeat)
        val btnEdit:     ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete:   ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)
        val fmt  = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())

        holder.checkbox.isChecked = task.isCompleted
        holder.tvTitle.text  = task.title
        holder.tvTitle.paintFlags = if (task.isCompleted)
            holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        else
            holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

        holder.tvDeadline.text = if (task.deadlineMillis > 0)
            "Due: ${fmt.format(Date(task.deadlineMillis))}" else ""

        holder.tvRepeat.visibility = if (task.isRepeating) View.VISIBLE else View.GONE

        holder.checkbox.setOnCheckedChangeListener(null)
        holder.checkbox.setOnCheckedChangeListener { _, _ -> onToggle(task) }
        holder.btnEdit.setOnClickListener   { onEdit(task) }
        holder.btnDelete.setOnClickListener { onDelete(task) }
    }

    class DiffCallback : DiffUtil.ItemCallback<TaskEntity>() {
        override fun areItemsTheSame(a: TaskEntity, b: TaskEntity) = a.id == b.id
        override fun areContentsTheSame(a: TaskEntity, b: TaskEntity) = a == b
    }
}
