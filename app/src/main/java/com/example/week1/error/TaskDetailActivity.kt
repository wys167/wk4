package com.example.week1.error

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModelProvider
import com.example.week1.R
import com.example.week1.databinding.ActivityTaskDetailBinding

class TaskDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTaskDetailBinding
    private lateinit var model: TaskDetailViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, keyboard.bottom))
            insets
        }
        model = ViewModelProvider(this)[TaskDetailViewModel::class.java]
        model.initialize(
            intent.getStringExtra(EXTRA_ID),
            intent.getStringExtra(EXTRA_TITLE),
            intent.getStringExtra(EXTRA_DESCRIPTION),
            TaskStatus.fromValue(intent.getStringExtra(EXTRA_STATUS)),
        )
        if (!model.taskId.isNullOrEmpty()) {
            binding.inputTitle.setText(model.title?:"默认值".trim())
        }
        binding.inputDescription.setText(model.description)
        binding.inputTitle.doAfterTextChanged { model.title = it?.toString().orEmpty() }
        binding.inputDescription.doAfterTextChanged { model.description = it?.toString().orEmpty() }
        binding.statusGroup.check(
            when (model.status) {
                TaskStatus.IN_PROGRESS -> R.id.status_in_progress
                TaskStatus.COMPLETED -> R.id.status_completed
                TaskStatus.NOT_STARTED -> R.id.status_not_started
            },
        )
        binding.statusGroup.setOnCheckedChangeListener { _, checkedId ->
            model.status = when (checkedId) {
                R.id.status_in_progress -> TaskStatus.IN_PROGRESS
                R.id.status_completed -> TaskStatus.COMPLETED
                else -> TaskStatus.NOT_STARTED
            }
        }
        binding.back.setOnClickListener { finish() }
        binding.cancel.setOnClickListener { finish() }
        binding.save.setOnClickListener { saveTask() }
    }

    private fun saveTask() {
        val title = model.title.orEmpty().trim()
        val description = model.description.trim()
        if (title.isEmpty()) {
            binding.inputTitle.error = getString(R.string.name_required)
            binding.inputTitle.requestFocus()
            return
        }
        val result = Intent().apply {
            putExtra(EXTRA_ID, model.taskId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_DESCRIPTION, description)
            putExtra(EXTRA_STATUS, model.status.value)
        }
        setResult(RESULT_OK, result)
        finish()
    }

    companion object {
        const val EXTRA_ID = "task_id"
        const val EXTRA_TITLE = "task_title"
        const val EXTRA_DESCRIPTION = "task_description"
        const val EXTRA_STATUS = "task_status"
    }
}
