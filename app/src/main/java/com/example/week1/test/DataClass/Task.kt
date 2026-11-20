package com.example.week1.test.DataClass

import java.io.Serializable

data class Task (
    var name: String,
    var description : String,
    var status : Boolean,
    var i : Int?
) : Serializable