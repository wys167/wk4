package com.example.week1.test

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.registerForActivityResult
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.week1.test.DataClass.Task
import com.example.week1.test.DataClass.TaskDetailOperate
import com.example.week1.test.DataClass.TaskListOperate
import com.example.week1.test.ui.theme.Week1Theme
import kotlin.let

class TaskList : ComponentActivity() {
    val list = mutableStateListOf<Task>()
    var launch = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            var po: Task? = it?.data?.getSerializableExtra("task-save") as? Task
            Log.d("tasklist", "收到数据" + po)
            po?.let { task ->
                if (task.i != null) {
                    task?.i?.let { it1 -> list[it1] = task }
                } else {
                    task.i = list.size
                    list.add(task)
                }
            }
        }
    }

    override fun onPause() {
        Log.d("tasklist","onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d("tasklist","onStop")
        super.onStop()
    }
    override fun onDestroy() {
        Log.d("tasklist","onDestroy")
        super.onDestroy()
    }

    override fun onStart() {
        super.onStart()
        Log.d("tasklist","onStart")

    }
    override fun onResume() {
        super.onResume()
        Log.d("tasklist","onResume")

    }

    override fun onRestart() {
        super.onRestart()
        Log.d("tasklist","onRestart")

    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Week1Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        list = list,
                        taskListOperate = TaskListOperate(
                            add = {
                                var intent = Intent(this, TaskDetail::class.java)
                                intent.putExtra("Task-EditOrAdd", it)
                                Log.d("tasklist", "新增数据" + it.toString())
                                launch.launch(intent)
                            },
                            edit = {
                                var intent = Intent(this, TaskDetail::class.java)
                                intent.putExtra("Task-EditOrAdd", it)
                                Log.d("tasklist", "编辑数据" + it.toString())
                                launch.launch(intent)
                            }
                        ),
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(
    list: SnapshotStateList<Task>,
    taskListOperate: TaskListOperate,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Text("      任务列表")
        if (list.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("还没有任务，赶紧去创建吧！", color = Color.Gray)
            }
        } else {
            for (index in list.indices) {
                Text("\n")
                val i = list[index]
                Column {
                    Row {
                        Text(i.name)
                        Text("    ")
                        Text(if (i.status == true) "已完成" else "未开始")
                    }
                    Row {
                        Text(i.description)
                        Button({
                            taskListOperate.edit(i)
                        }) {
                            Text("编辑")
                        }
                    }
                }
            }
        }
        Text("\n")
        Button({
            taskListOperate.add(Task("", "", false, null))
        }) {
            Text("新增")
        }
    }
}


