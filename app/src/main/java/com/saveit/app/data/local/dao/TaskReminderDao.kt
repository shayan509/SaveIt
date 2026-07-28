package com.saveit.app.data.local.dao

import androidx.room.*
import com.saveit.app.data.local.entity.TaskReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskReminderDao {

    @Query("SELECT * FROM task_reminders ORDER BY dueDateTimestamp ASC")
    fun getAllReminders(): Flow<List<TaskReminderEntity>>

    @Query("SELECT * FROM task_reminders WHERE isCompleted = 0 ORDER BY dueDateTimestamp ASC")
    fun getPendingReminders(): Flow<List<TaskReminderEntity>>

    @Query("SELECT * FROM task_reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): TaskReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: TaskReminderEntity): Long

    @Query("UPDATE task_reminders SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateReminderStatus(id: Long, isCompleted: Boolean)

    @Delete
    suspend fun deleteReminder(reminder: TaskReminderEntity)
}
