package com.example.week2.test

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class ListFragment : Fragment() {
    val vm: ListFragmentViewModel by activityViewModels ()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vm.ini()
    }
    private var launch = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){result ->
        val data = result.data
        if(result.resultCode == Activity.RESULT_OK && data!=null){
            val title = data.getStringExtra("title")?:"空"
            vm.save(Task(
                tid = 0,
                title = title,
                description = data.getStringExtra("description")?:"空",
                status = false,
                priority = 0
            ))
            Toast.makeText(context, "导入成功：$title", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    Row {
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                toAdd()
                            }) { Text("新增") }
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                            val intent =
                                Intent(requireContext(), TemplateSearchActivity::class.java)
                            launch.launch(intent)
                        }) { Text("模版") }
                    }
                }
            ) { innerPadding ->
                ListPage(
                    vm = vm,
                    toEdit = {
                        toEdit(it)
                    },
                    toDelete = {
                        toDelete(it)
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
    fun toEdit(tid: Long){
        parentFragmentManager.beginTransaction()
            .add(android.R.id.content, DetailFragment.edit(tid))
            .hide(parentFragmentManager.findFragmentByTag("ListFragment")?:return)
            .addToBackStack("list")
            .commit()
    }
    fun toAdd(){
        parentFragmentManager.beginTransaction()
            .add(android.R.id.content, DetailFragment())
            .hide(parentFragmentManager.findFragmentByTag("ListFragment")?:return)
            .addToBackStack("list")
            .commit()
    }
    fun toDelete(task: Task?){
        if(task!=null) {
            vm.delete(task)
            Toast.makeText(context, "删除成功", Toast.LENGTH_SHORT).show()
        }
        else{
            Toast.makeText(context, "删除失败", Toast.LENGTH_SHORT).show()
        }
    }
}
@Composable
fun ListPage(vm: ListFragmentViewModel, toEdit:(id: Long)-> Unit, toDelete:(task:Task?)-> Unit, modifier: Modifier){
    val list by vm.lsFm.collectAsStateWithLifecycle()
    val select by vm.select.collectAsStateWithLifecycle()
    val shownList = when(select){
        "1" -> list.filter { !it.status }
        "2" -> list.filter { it.status }
        "4" -> list.filter { it.priority >= 3 }.sortedByDescending { it.priority }
        else -> list
    }
    var isDelete by remember { mutableStateOf(false) }
    var did: Long by remember { mutableLongStateOf(0) }
    Column(modifier) {
        Row{
            listOf("3","2","1","4").forEach {
                FilterChip(
                    selected = select == it,
                    onClick = { vm.setSelect(it) },
                    label = {
                        when(it){
                            "1"->Text("未完成")
                            "2"->Text("已完成")
                            "4"->Text("排序")
                            else->Text("全部")
                        }
                    }
                )
            }
        }
        LazyColumn {
            items(
                items = shownList,
                key = { it.tid }
            ) { task ->
                Spacer(Modifier.size(5.dp))
                OutlinedCard (modifier = Modifier.clickable{
                    toEdit(task.tid)
                }){
                    Row {
                        Column {
                            Text(task.title, color = Color.Blue)
                            Text(task.description)
                        }
                        Spacer(Modifier.weight(1f))
                        Column {
                            if (task.status)
                                Text("已完成", color = Color.Green)
                            else
                                Text("未完成", color = Color.Red)
                            Button({
                                did = task.tid
                                isDelete = true
                            }) { Text("删除", color = Color.Red) }
                        }
                    }
                }
            }
        }
    }
    if (isDelete) {
        AlertDialog(
            onDismissRequest = { isDelete = false },
            title = { Text("确认删除") },
            confirmButton = {
                Button(onClick = {
                    val t: Task? = vm.getById(did)
                    toDelete(t)
                    isDelete = false
                }) { Text("确认") }
            },
            dismissButton = {
                Button({
                    isDelete = false
                }) { Text("取消") }
            }
        )
    }
}