package com.example.week1.test

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.week1.test.DataClass.Task
import com.example.week1.test.DataClass.TaskDetailOperate
import com.example.week1.test.ui.theme.Week1Theme

class TaskDetailActivity : ComponentActivity() {
    override fun onPause() {
        Log.d("taskdetail","onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d("taskdetail","onStop")
        super.onStop()
    }
    override fun onDestroy() {
        Log.d("taskdetail","onDestroy")
        super.onDestroy()
    }

    override fun onStart() {
        super.onStart()
        Log.d("taskdetail","onStart")

    }
    override fun onResume() {
        super.onResume()
        Log.d("taskdetail","onResume")

    }

    override fun onRestart() {
        super.onRestart()
        Log.d("taskdetail","onRestart")

    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var task : Task? = intent.getSerializableExtra("Task-EditOrAdd") as? Task
        Log.d("taskdetail","收到数据"+task)
        enableEdgeToEdge()
        setContent {
            Week1Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting2(
                        task = task,
                        taskDetailOperate = TaskDetailOperate({
                            val intent = Intent()
                            intent.putExtra("task-save",it)
                            setResult(RESULT_OK,intent)
                            Log.d("taskdetail","保存数据"+it.toString())
                            finish()
                        }){
                            finish()
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting2(task: Task?,taskDetailOperate: TaskDetailOperate?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier) {
        Text("任务详情\n\n")
        Text("任务名称:\n")
        var name by rememberSaveable{ mutableStateOf(task?.name?:"") }
        var nameErr = name.trim().isEmpty()
        var r1: Int by rememberSaveable{ mutableIntStateOf(50) }
        OutlinedTextField(
            value = name,
            onValueChange = {
                if (it.trim() != it) {
                    Toast.makeText(context, "任务名称首尾不能输入空格", Toast.LENGTH_SHORT).show()
                } else if (it.length <= 50) {
                    name = it
                    r1 = 50-it.length
                }
            },
            label = { Text("请输入任务名称...") },
            supportingText = {
                if (nameErr){
                    Text("任务名称不能为空")
                }else{
                    Text(r1.toString())
                }
            },
            isError = nameErr
        )
        Text("任务描述:\n")
        var description by rememberSaveable{ mutableStateOf(task?.description?:"") }
        var descriptionError = description.trim().isEmpty()

        var r2: Int by rememberSaveable{ mutableIntStateOf(200)   }
        OutlinedTextField(
            value = description,
            onValueChange = {
                if (it.trim() != it) {
                    Toast.makeText(context, "任务描述首尾不能输入空格", Toast.LENGTH_SHORT).show()
                } else if (it.length <= 200) {
                    description = it
                    r2 = 200 - it.length
                }
            },
            label = { Text("请输入任务描述...") },
            supportingText = {
                if(descriptionError){
                    Text("任务描述不能为空")
                }else{
                    Text(r2.toString())
                }
            },
            isError = descriptionError
        )
        Text("任务状态:\n")
        var state by rememberSaveable { mutableStateOf(task?.status?:false) }
        Row{
            Switch(
                checked = state,
                onCheckedChange = {
                    state=it
                }
            )
            Text("是否完成\n\n")
        }
        Row{
            Button({
                taskDetailOperate?.back()
            }) {
                Text("取消")
            }
            Button(
                enabled = !nameErr&&!descriptionError,
                onClick = {
                taskDetailOperate?.save(Task(name.trim(), description.trim(), state, task?.i))
            }) {
                Text("保存")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview2() {

}