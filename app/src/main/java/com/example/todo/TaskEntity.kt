package com.example.todo

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val deadlineMillis: Long = 0L,       // epoch millis, 0 = no deadline
    val reminderMillis: Long = 0L,       // when to fire the alarm
    val isCompleted: Boolean = false,
    val isRepeating: Boolean = false,    // daily repeat flag
    val createdAt: Long = System.currentTimeMillis()
)
