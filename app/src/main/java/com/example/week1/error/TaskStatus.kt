package com.example.week1.error

import androidx.annotation.StringRes
import com.example.week1.R

/** Stable status values, independent of the displayed labels. */
enum class TaskStatus(val value: String, @param:StringRes val label: Int) {
    NOT_STARTED("not_started", R.string.status_not_started),
    IN_PROGRESS("in_progress", R.string.status_in_progress),
    COMPLETED("completed", R.string.status_completed);

    companion object {
        fun fromValue(value: String?): TaskStatus =
            entries.firstOrNull { it.value == value } ?: NOT_STARTED
    }
}
