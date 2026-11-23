package com.example.week2.list

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import com.example.week1.error.Task
import com.example.week1.error.TaskListViewModel
import com.example.week1.error.TaskStatus

class TaskListActivity : ComponentActivity() {
    private val viewModel by viewModels<TaskListViewModel>()
    private val detailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode != RESULT_OK) return@registerForActivityResult
        val data = result.data ?: return@registerForActivityResult
        val title = data.getStringExtra(TaskDetailActivity.EXTRA_TITLE)
            ?: return@registerForActivityResult
        viewModel.saveTask(
            id = data.getStringExtra(TaskDetailActivity.EXTRA_ID),
            title = title,
            description = data.getStringExtra(TaskDetailActivity.EXTRA_DESCRIPTION).orEmpty(),
            status = TaskStatus.fromValue(data.getStringExtra(TaskDetailActivity.EXTRA_STATUS)),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        setContent {
            TaskTheme {
                TaskListRoute(
                    viewModel = viewModel,
                    onBack = ::finish,
                    onAdd = { openEditor(null) },
                    onEdit = ::openEditor,
                )
            }
        }
    }

    private fun openEditor(task: Task?) {
        detailLauncher.launch(TaskDetailActivity.createIntent(this, task))
    }
}
