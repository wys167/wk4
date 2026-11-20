package com.example.week1.error

import androidx.lifecycle.ViewModel

/** Keeps the unsaved draft in memory across configuration changes. */
class TaskDetailViewModel : ViewModel() {
    private var initialized = false
    var taskId: String? = null
        private set
    var title: String? = ""
    var description: String = ""
    var status: TaskStatus = TaskStatus.NOT_STARTED

    fun initialize(id: String?, title: String?, description: String?, status: TaskStatus) {
        if (!initialized) {
            taskId = id
            this.title = title
            this.description = description.orEmpty()
            this.status = status
            initialized = true
        }
    }
}
