package com.example.week1.test.DataClass

data class TaskListOperate(
    var add : (task: Task)-> Unit,
    var edit : (task:Task)-> Unit
)
