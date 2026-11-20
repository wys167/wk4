package com.example.week1.test.DataClass

data class TaskDetailOperate(
    var save:(task:Task)-> Unit,
    var back:()-> Unit
)
