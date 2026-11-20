package com.example.week1.error

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.week1.R
import com.example.week1.databinding.ActivityTaskListBinding
import com.example.week1.databinding.ViewTaskCardBinding
import kotlin.math.roundToInt

class TaskListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTaskListBinding
    private lateinit var model: TaskListViewModel
    private  val detailLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val data = result.data
        if (result.resultCode == RESULT_OK && data != null) {
            val title = data.getStringExtra(TaskDetailActivity.EXTRA_TITLE)
            val description = data.getStringExtra(TaskDetailActivity.EXTRA_DESCRIPTION)
            if (title != null) {
                model.saveTask(
                    data.getStringExtra(TaskDetailActivity.EXTRA_ID),
                    title,
                    if (description.isNullOrEmpty()) "任务还没有描述，尽快去编辑吧！" else description,
                    TaskStatus.fromValue(data.getStringExtra(TaskDetailActivity.EXTRA_STATUS)),
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: restored=${savedInstanceState != null}")
        WindowCompat.enableEdgeToEdge(window)
        binding = ActivityTaskListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        binding.back.setOnClickListener { finish() }
        binding.addTask.setOnClickListener { showEditor(null) }

        model = ViewModelProvider(this)[TaskListViewModel::class.java]
        model.tasks.observe(this, ::renderTasks)
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(
            TAG,
            "onDestroy: finishing=$isFinishing, changingConfigurations=$isChangingConfigurations"
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(TAG, "onSaveInstanceState")
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.d(TAG, "onRestoreInstanceState")
    }

    private fun renderTasks(tasks: List<Task>) {
        binding.taskScroll.visibility = if (tasks.isEmpty()) View.GONE else View.VISIBLE
        binding.emptyState.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
        binding.taskContainer.removeAllViews()
        val spacing = (26 * resources.displayMetrics.density).roundToInt()
        for ((index, task) in tasks.withIndex()) {
            val card = ViewTaskCardBinding.inflate(layoutInflater, binding.taskContainer, false)
            card.taskTitle.text = task.title
            card.taskDescription.text = task.description
            card.taskStatus.setText(task.status.label)
            card.editTask.contentDescription = getString(R.string.edit_task) + "：" + task.title
            card.editTask.setOnClickListener { showEditor(task) }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = if (index == 0) 0 else spacing }
            binding.taskContainer.addView(card.root, params)
        }
    }

    private fun showEditor(task: Task?) {
        val intent = Intent(this, TaskDetailActivity::class.java)
        if (task != null) {
            intent.putExtra(Bundle().apply {

            })
            intent.putExtra(TaskDetailActivity.EXTRA_ID, task.id)
            intent.putExtra(TaskDetailActivity.EXTRA_DESCRIPTION, task.description)
            intent.putExtra(TaskDetailActivity.EXTRA_STATUS, task.status.value)
            intent.putExtra(TaskDetailActivity.EXTRA_TITLE,task.title)
        }
        detailLauncher.launch(intent)
    }

    companion object {
        private const val TAG = "TaskListActivity_Tag"
    }

}
