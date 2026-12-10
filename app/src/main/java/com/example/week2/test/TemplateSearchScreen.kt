package com.example.week2.test

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast

@Composable
internal fun TemplateSearch(
    vm: TemplateSearchViewModel,
    queryAction:(q:String) -> Unit,
    importAction:(t: Task)-> Unit,
    toDetail: (tid:Long) -> Unit
){
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        if (!vm.has)
            vm.search("")
    }
    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            vm.clearMessage()
        }
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Row{
                Button({
                    toDetail(0L)
                }) {Text("新增模板")}
            }
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            var query by rememberSaveable { mutableStateOf("") }
            Row {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                    }
                )
                Button({
                    queryAction(query)
                }) {Text("搜索")}
            }
            when(val us = uiState){
                is TemplateSearchUiState.Loading->{
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is TemplateSearchUiState.Empty->{
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("空，无匹配任务")
                    }
                }
                is TemplateSearchUiState.Error->{
                    ErrorView(us.error){
                        queryAction(query)
                    }
                }
                is TemplateSearchUiState.Success->{
                    SuccessView(us.templateList,importAction,toDetail,{
                        vm.delete(it)
                    })
                }
            }
        }
    }
}
@Composable
internal fun SuccessView(
    templateList: List<Task>,
    importAction:(t: Task)-> Unit,
    toDetail:(tid:Long)-> Unit,
    toDelete:(tid:Long)-> Unit
){
    LazyColumn() {
        items(templateList){ item->
            Spacer(Modifier.size(1.dp))
            OutlinedCard(onClick = {
                toDetail(item.tid)
            }) {
                Text("${item.title} - ${item.description}")
                Button({
                    importAction(item)
                }) {Text("导入")}
                Button({
                    toDelete(item.tid)
                }) {Text("删除")}
            }
        }
    }
}
@Composable
internal fun ErrorView(err: NetworkError,retry:()-> Unit){
    Box(
        modifier = Modifier.fillMaxSize().clickable(
            onClick = {retry()}
        ),
        contentAlignment = Alignment.Center
    ){
        when(err){
            is NetworkError.Connect ->{
                Text("...网络错误...")
            }
            is NetworkError.Parse ->{
                Text("{❌}参数错误...")
            }
            is NetworkError.Unknow ->{
                Text("❌未知错误...")
            }
            is NetworkError.Http ->{
                Text("后端错误${err.code}")
            }
        }
    }
}
