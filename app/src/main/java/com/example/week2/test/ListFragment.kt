package com.example.week2.test

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
        if (vm.nextId() == 1) {
            for(i in 1..30){
                vm.updateAndOr(Task(
                    Title = "任务$i",
                    Description = "任务$i",
                    Status = false,
                    Id = i
                ))
            }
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
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                        toAdd()
                    }){Text("新增")}
                }
            ) { innerPadding ->
                ListPage(
                    vm = vm,
                    toEdit = {
                        toEdit(it)
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
    fun toEdit(Tid: Int){
        parentFragmentManager.beginTransaction()
            .add(android.R.id.content, DetailFragment.Edit(Tid))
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
}
@Composable
fun ListPage(vm: ListFragmentViewModel, toEdit:(id: Int)-> Unit, modifier: Modifier){
    val list by vm.listFm.collectAsStateWithLifecycle()
    val select by vm.select.collectAsStateWithLifecycle()
    val shownList = when(select){
        1 -> list.filter { !it.Status }
        2 -> list.filter { it.Status }
        else -> list
    }
    Column(modifier) {
        Row{
            listOf(3,2,1).forEach {
                FilterChip(
                    selected = select == it,
                    onClick = { vm.setFilter(it) },
                    label = {
                        when(it){
                            1->Text("未完成")
                            2->Text("已完成")
                            3->Text("全部")
                        }
                    }
                )
                Checkbox(
                    checked = select == it,
                    onCheckedChange = {}
                )
            }
        }
        LazyColumn {
            items(
                items = shownList,
                key = { it.Id }
            ) { task ->
                Spacer(Modifier.size(5.dp))
                OutlinedCard {
                    Row {
                        Column {
                            Text(task.Title, color = Color.Blue)
                            Text(task.Description)
                        }
                        Spacer(Modifier.weight(1f))
                        Column {
                            if (task.Status)
                                Text("已完成", color = Color.Green)
                            else
                                Text("未完成", color = Color.Red)
                            Button({
                                toEdit(task.Id)
                            }) { Text("编辑") }
                        }
                    }
                }
            }
        }
    }
}