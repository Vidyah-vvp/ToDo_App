package com.example.todo

import androidx.lifecycle.LiveData

class TaskRepository(private val taskDao: TaskDao) {

    val allTasks: LiveData<List<TaskEntity>> = taskDao.getAllTasks()
    val pendingTasks: LiveData<List<TaskEntity>> = taskDao.getPendingTasks()
    val completedTasks: LiveData<List<TaskEntity>> = taskDao.getCompletedTasks()

    suspend fun insert(task: TaskEntity): Long = taskDao.insert(task)

    suspend fun update(task: TaskEntity) = taskDao.update(task)

    suspend fun delete(task: TaskEntity) = taskDao.delete(task)

    suspend fun getById(id: Int): TaskEntity? = taskDao.getTaskById(id)
}
