package com.example.week2.test

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModel

class DetailFragment : Fragment() {

    private var tid : Long? = null
    val vmList: ListFragmentViewModel by activityViewModels ()
    internal val vmSearch: TemplateSearchViewModel by activityViewModels ()

    var task: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            tid = it.getLong("id")
        }
    }

    private fun save(task: Task) {
        when (requireArguments().getString("vmName")) {
            "search" -> {
                vmSearch.save(task)
            }
            else -> {
                vmList.save(task)
            }
        }
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply{
        setContent {
            MaterialTheme{
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    DetailPage(
                        task = when (requireArguments().getString("vmName")) {
                            "search" ->
                                vmSearch.save(tid)

                            else ->
                                vmList.getById(tid)
                        },
                        tip = {
                            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        },
                        save = {
                            save(it)
                            parentFragmentManager.popBackStack()
                        },
                        back = {
                            parentFragmentManager.popBackStack()
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    companion object {
        fun edit(tid: Long,vmName: String) =
            DetailFragment().apply {
                arguments = Bundle().apply {
                    putLong("id", tid)
                    putString("vmName",vmName)
                }
            }
//        fun edit(tid: Long): DetailFragment{
//            val d = DetailFragment()
//            d.arguments = Bundle().apply { putLong("id", tid)}
//            return d
//        }
    }
}
@Composable
fun DetailPage(
    task: Task,
    tip:(msg: String)-> Unit,
    save:(task:Task)-> Unit,
    back:()-> Unit,
    modifier: Modifier){
    Column(modifier) {
        Text("任务名称: ")
        var Title by rememberSaveable{ mutableStateOf(task?.title?:"") }
        val titleError = if (Title.isBlank()) "任务名称不能为空" else null
        OutlinedTextField(
            value = Title,
            onValueChange = {
                val t = when{
                    it.startsWith(" ") -> "首位不能为空"
                    it.endsWith(" ") -> "末尾不能为空"
                    it.length>50 -> "不可超过50"
                    else -> {
                        Title=it
                        null
                    }
                }
                t?.let { tip(it) }
            },
            isError = titleError != null,
            supportingText = {
                if (titleError != null)
                    Text(titleError, color = Color.Red)
            }
        )
        var Description by rememberSaveable{ mutableStateOf(task?.description?:"") }
        OutlinedTextField(
            value = Description,
            onValueChange = {
                val t = when{
                    it.startsWith(" ") -> "首位不能为空"
                    it.endsWith(" ") -> "末尾不能为空"
                    it.length>200 -> "不可超过200"
                    else -> {
                        Description=it
                        null
                    }
                }
                t?.let { tip(it) }
            }
        )
        var priority by rememberSaveable{ mutableStateOf(task?.priority?.toString()?:"") }
        OutlinedTextField(
            value = priority,
            onValueChange = {
                if(it.all { it.isDigit() }){
                    priority=it
                }
            }
        )
        var Status by rememberSaveable{ mutableStateOf(task?.status?:false) }
        Text("任务状态:")
        Row{
            Switch(
                checked = Status,
                onCheckedChange = {
                    Status = it
                }
            )
            Text("是否完成")
        }
        Row {
            Button(
                onClick = {
                    save(Task(
                        title = Title,
                        description = Description,
                        status = Status,
                        tid = task.tid,
                        priority = if(priority.isEmpty()) 0L else priority.toLong()
                    ))
                },
                enabled = Title.isNotBlank()
            ) { Text("保存") }
            Button(
                onClick = {
                    back()
                }) { Text("取消") }
        }
    }
}