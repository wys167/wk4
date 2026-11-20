package com.example.week1.error

/** Immutable task held by the task page. */
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val createdAt: Long,
    val status: TaskStatus,
)
