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
    fun delete(tid: Long){
        viewModelScope.launch {
            repo.delete(tid)
        }
    }
    fun save(task: Task){
        viewModelScope.launch {
            repo.save(task)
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