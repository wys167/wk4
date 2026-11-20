package com.example.week1.error

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.util.UUID

/** Keeps tasks in memory for this page's lifetime. */
class TaskListViewModel : ViewModel() {
    private val items = mutableListOf<Task>()
    private val taskList = MutableLiveData<List<Task>>(emptyList())
    val tasks: LiveData<List<Task>> = taskList

    fun saveTask(id: String?, title: String, description: String, status: TaskStatus) {
        val name = title.trim()
        val detail = description.trim()
        if (name.isEmpty()) return
        if (id == null) {
            items.add(Task(UUID.randomUUID().toString(), name, detail, System.currentTimeMillis(), status))
        } else {
            val index = items.indexOfFirst { it.id == id }
            if (index >= 0) {
                items[index] = items[index].copy(title = name, description = detail, status = status)
            }
        }
        taskList.value = items.toList()
    }
}
