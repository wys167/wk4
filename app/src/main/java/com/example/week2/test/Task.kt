package com.example.week2.test

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "task")
data class Task(
    @ColumnInfo(name = "tid")
    @PrimaryKey(true)
    var tid: Long = 0,

    @ColumnInfo(name = "title", defaultValue = "''")
    var title: String,

    @ColumnInfo(name = "description", defaultValue = "''")
    var description:String,

    @ColumnInfo(name = "status", defaultValue = "0")
    var status: Boolean,

    @ColumnInfo(name = "priority", defaultValue = "0")
    var priority : Long
)
