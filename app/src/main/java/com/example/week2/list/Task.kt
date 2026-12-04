package com.example.week2.list

import androidx.annotation.StringRes
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.week1.R

@Entity(tableName = "tasks")
internal data class Task(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val createdAt: Long,
    val status: TaskStatus,
//    @ColumnInfo(defaultValue = "0") val priority: Int = 0,
)

internal enum class TaskStatus(val value: String, @param:StringRes val label: Int) {
    NOT_STARTED("not_started", R.string.status_not_started),
    COMPLETED("completed", R.string.status_completed);

    companion object {
        fun fromValue(value: String?): TaskStatus =
            entries.firstOrNull { it.value == value } ?: NOT_STARTED
    }
}
