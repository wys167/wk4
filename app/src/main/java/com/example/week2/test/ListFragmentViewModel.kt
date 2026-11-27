package com.example.week2.test

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Task(
    var Title: String,
    var Description:String,
    var Status: Boolean,
    var Id: Int,
)
class ListFragmentViewModel : ViewModel() {
    private var _listFm = MutableStateFlow<List<Task>>(emptyList())
    var listFm = _listFm.asStateFlow()
    private var _select =MutableStateFlow(3)
    var select = _select.asStateFlow()

    fun updateAndOr(task: Task){
        _listFm.update { i->
            if(i.any{it.Id == task.Id}){
                i.map {
                    if(it.Id == task.Id)
                        task
                    else
                        it
                }
            }else{
                i+task
            }
        }
    }
    fun setFilter(s : Int){
        _select.value = s
    }
    fun nextId(): Int {
        return (_listFm.value.maxOfOrNull { it.Id } ?: 0) + 1
    }
    fun getById(id: Int): Task?{
        return _listFm.value.find { it.Id==id }
    }
}