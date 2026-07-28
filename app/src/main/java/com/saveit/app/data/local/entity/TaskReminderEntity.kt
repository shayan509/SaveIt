package com.saveit.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_reminders")
data class TaskReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double? = null,
    val dueDateTimestamp: Long,
    val isCompleted: Boolean = false,
    val category: String = "Bills",
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0
)
