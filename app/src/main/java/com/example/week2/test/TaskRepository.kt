package com.example.week2.test

import kotlinx.coroutines.flow.Flow

class TaskRepository(var taskDao: TaskDao) {
    fun query(): Flow<List<Task>> = taskDao.query()
    suspend fun insert(task: Task) = taskDao.insert(task)
    suspend fun getSum() = taskDao.getSum()
    suspend fun delete(task: Task) = taskDao.delete(task)
}