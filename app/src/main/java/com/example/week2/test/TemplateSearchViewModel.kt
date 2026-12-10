package com.example.week2.test

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal interface TemplateSearchUiState{
    data object Loading: TemplateSearchUiState
    data class Success(var templateList : List<Task>): TemplateSearchUiState
    data object Empty: TemplateSearchUiState
    data class Error(var error: NetworkError): TemplateSearchUiState
}

internal class TemplateSearchViewModel(val repo: TemplateRepository = TemplateRepository()) : ViewModel(){
    private var _uiState = MutableStateFlow<TemplateSearchUiState>(TemplateSearchUiState.Loading)
    val uiState = _uiState.asStateFlow()

    var job: Job? = null
    var has: Boolean = false
    fun search(q: String){
        has = true
        job?.cancel()
        job = viewModelScope.launch {
            _uiState.value = TemplateSearchUiState.Loading
            val res: NetworkResult<List<Task>> = repo.search(q)
            _uiState.value = when(res){
                is NetworkResult.Success -> if(res.data.isEmpty()) TemplateSearchUiState.Empty
                else TemplateSearchUiState.Success(res.data)
                is NetworkResult.Failure -> TemplateSearchUiState.Error(res.error)
            }
        }
    }
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    fun clearMessage() {
        _message.value = null
    }

    fun delete(tid: Long){
        viewModelScope.launch {
            when (val res = repo.delete(tid)) {
                is NetworkResult.Success -> removeFromList(tid)
                is NetworkResult.Failure -> _message.value = "删除失败：${res.error.toText()}"
            }
        }
    }
    fun save(task: Task){
        viewModelScope.launch {
            when (val res = repo.save(task)) {
                is NetworkResult.Success -> upsertInList(res.data)
                is NetworkResult.Failure -> _message.value = "保存失败：${res.error.toText()}"
            }
        }
    }

    private fun removeFromList(tid: Long) {
        val state = _uiState.value
        if (state is TemplateSearchUiState.Success) {
            val newList = state.templateList.filterNot { it.tid == tid }
            _uiState.value = if (newList.isEmpty()) TemplateSearchUiState.Empty
            else TemplateSearchUiState.Success(newList)
        }
    }

    private fun upsertInList(task: Task) {
        when (val state = _uiState.value) {
            is TemplateSearchUiState.Success -> {
                val list = state.templateList
                val idx = list.indexOfFirst { it.tid == task.tid }
                val newList = if (idx >= 0) list.toMutableList().also { it[idx] = task }
                else list + task
                _uiState.value = TemplateSearchUiState.Success(newList)
            }
            is TemplateSearchUiState.Empty ->
                _uiState.value = TemplateSearchUiState.Success(listOf(task))
            else -> Unit
        }
    }
    fun getByTid(tid: Long?): Task?{
        val state = _uiState.value
        return if (state is TemplateSearchUiState.Success) {
            state.templateList.find { it.tid == tid }
        } else {
            null
        }
    }
}

private fun NetworkError.toText(): String = when (this) {
    is NetworkError.Http -> "服务器错误(${code})"
    NetworkError.Parse -> "数据解析错误"
    NetworkError.Connect -> "网络连接失败"
    else -> "未知错误"
}