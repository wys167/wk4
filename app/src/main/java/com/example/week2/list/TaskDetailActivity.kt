package com.example.week2.list

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.example.week1.error.Task
import com.example.week1.error.TaskStatus

class TaskDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        val initialTitle = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val initialDescription = intent.getStringExtra(EXTRA_DESCRIPTION).orEmpty()
        val initialStatus = TaskStatus.fromValue(intent.getStringExtra(EXTRA_STATUS))
        setContent {
            TaskTheme {
                TaskDetailRoute(
                    initialTitle = initialTitle,
                    initialDescription = initialDescription,
                    initialStatus = initialStatus,
                    onClose = ::finish,
                    onSave = ::returnTask,
                )
            }
        }
    }

    private fun returnTask(title: String, description: String, status: TaskStatus) {
        val result = Intent().apply {
            putExtra(EXTRA_ID, intent.getStringExtra(EXTRA_ID))
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_DESCRIPTION, description)
            putExtra(EXTRA_STATUS, status.value)
        }
        setResult(RESULT_OK, result)
        finish()
    }

    companion object {
        internal const val EXTRA_ID = "task_id"
        internal const val EXTRA_TITLE = "task_title"
        internal const val EXTRA_DESCRIPTION = "task_description"
        internal const val EXTRA_STATUS = "task_status"

        internal fun createIntent(context: Context, task: Task?): Intent =
            Intent(context, TaskDetailActivity::class.java).apply {
                if (task != null) {
                    putExtra(EXTRA_ID, task.id)
                    putExtra(EXTRA_TITLE, task.title)
                    putExtra(EXTRA_DESCRIPTION, task.description)
                    putExtra(EXTRA_STATUS, task.status.value)
                }
            }
    }
}
