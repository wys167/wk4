package com.example.week2.test

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.storage.DS
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class ListFragmentViewModel(app: Application) : AndroidViewModel(app) {
    var repo : TaskRepository = TaskRepository(AppDatabase.get(app).taskDao())

    var lsFm : StateFlow<List<Task>> = repo.query().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _select = MutableStateFlow("3")
    val select: StateFlow<String> = _select.asStateFlow()

    fun setSelect(s: String){
        _select.value = s
        viewModelScope.launch {
            DS.setString("x",s)
        }
    }

    fun ini(){
        viewModelScope.launch {
            _select.value = DS.getString("x") ?: "3"
            if(repo.getSum()<1){
                for(i in 1..30){
                    repo.insert(Task(
                        title = "任务$i",
                        description = "描述$i",
                        status = false,
                        tid = 0L,
                        priority = 0L
                    ))
                }
            }
        }
    }

    fun delete(task: Task){
        viewModelScope.launch {
            repo.delete(task)
        }
    }
    fun save(task: Task){
        viewModelScope.launch {
            repo.insert(task)
        }
    }


    fun getById(id: Long?): Task?{
        return lsFm.value.find { it.tid==id }
    }
}