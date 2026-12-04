package com.example.week2.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import java.util.UUID
import kotlinx.coroutines.launch

internal class TaskListViewModel(application: Application) : AndroidViewModel(application) {
    private val database = TaskDatabase.getInstance(application)
    private val taskDao = database.taskDao()
    private val taskList = MutableLiveData<List<Task>>()
    val tasks: LiveData<List<Task>> = taskList

    private val initialization = viewModelScope.launch {
        database.withTransaction {
            if (!taskDao.hasTasks()) {
                taskDao.insertAll(createSampleTasks())
            }
        }
    }

    init {
        viewModelScope.launch {
            initialization.join()
            taskDao.observeTasks().collect { taskList.value = it }
        }
    }

    fun saveTask(id: String?, title: String?, description: String?, statusValue: String?) {
        val name = title.orEmpty().trim()
        if (name.isEmpty()) return

        val detail = description.orEmpty().trim()
        val status = TaskStatus.fromValue(statusValue)
        viewModelScope.launch {
            initialization.join()
            if (id == null) {
                taskDao.insert(
                    Task(
                        id = UUID.randomUUID().toString(),
                        title = name,
                        description = detail,
                        createdAt = System.currentTimeMillis(),
                        status = status,
                    ),
                )
            } else {
                taskDao.update(id, name, detail, status)
            }
        }
    }

    private fun createSampleTasks(): List<Task> {
        val createdAt = System.currentTimeMillis()
        return sampleTaskTitles.mapIndexed { index, title ->
            Task(
                id = "sample-${index + 1}",
                title = title,
                description = if (index % 5 == 0) "" else "完成「$title」并记录结果。",
                createdAt = createdAt,
                status = if ((index + 1) % 2 == 0) TaskStatus.COMPLETED else TaskStatus.NOT_STARTED,
            )
        }
    }
}

private val sampleTaskTitles = listOf(
    "阅读项目说明",
    "配置开发环境",
    "运行 Debug 构建",
    "熟悉工程目录",
    "检查首页入口",
    "查看任务列表",
    "新增第一条任务",
    "编辑任务名称",
    "填写任务描述",
    "切换任务状态",
    "检查空描述提示",
    "验证取消编辑",
    "验证返回操作",
    "检查空标题校验",
    "检查长标题显示",
    "检查多行描述显示",
    "检查列表滚动",
    "检查横屏布局",
    "检查键盘遮挡",
    "检查大字体显示",
    "核对列表卡片间距",
    "核对状态显示文案",
    "记录页面生命周期日志",
    "验证后台恢复",
    "验证旋转后的草稿",
    "运行单元测试",
    "生成 Debug APK",
    "准备功能演示",
    "整理验收结果",
    "更新项目 README",
)
