package com.saveit.app.data.repository

import android.content.Context
import androidx.work.*
import com.saveit.app.data.local.dao.TaskReminderDao
import com.saveit.app.data.local.entity.TaskReminderEntity
import com.saveit.app.worker.BillReminderWorker
import com.saveit.app.worker.DailyLogReminderWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

interface ReminderRepository {
    fun getAllReminders(): Flow<List<TaskReminderEntity>>
    fun getPendingReminders(): Flow<List<TaskReminderEntity>>
    suspend fun addReminder(reminder: TaskReminderEntity): Long
    suspend fun updateReminderStatus(id: Long, isCompleted: Boolean)
    suspend fun deleteReminder(reminder: TaskReminderEntity)
    fun scheduleDailyLoggingReminder(hourOfDay: Int = 20, minute: Int = 0)
    fun scheduleBillReminder(reminderId: Long, title: String, amount: Double?, dueTimestamp: Long)
}

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val reminderDao: TaskReminderDao
) : ReminderRepository {

    private val workManager = WorkManager.getInstance(context)

    override fun getAllReminders(): Flow<List<TaskReminderEntity>> {
        return reminderDao.getAllReminders()
    }

    override fun getPendingReminders(): Flow<List<TaskReminderEntity>> {
        return reminderDao.getPendingReminders()
    }

    override suspend fun addReminder(reminder: TaskReminderEntity): Long {
        val id = reminderDao.insertReminder(reminder)
        scheduleBillReminder(id, reminder.title, reminder.amount, reminder.dueDateTimestamp)
        return id
    }

    override suspend fun updateReminderStatus(id: Long, isCompleted: Boolean) {
        reminderDao.updateReminderStatus(id, isCompleted)
    }

    override suspend fun deleteReminder(reminder: TaskReminderEntity) {
        reminderDao.deleteReminder(reminder)
        workManager.cancelUniqueWork("bill_reminder_${reminder.id}")
    }

    override fun scheduleDailyLoggingReminder(hourOfDay: Int, minute: Int) {
        val currentDate = Calendar.getInstance()
        val dueDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }

        if (dueDate.before(currentDate)) {
            dueDate.add(Calendar.HOUR_OF_DAY, 24)
        }

        val timeDiff = dueDate.timeInMillis - currentDate.timeInMillis

        val dailyWorkRequest = PeriodicWorkRequestBuilder<DailyLogReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(timeDiff, TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()

        workManager.enqueueUniquePeriodicWork(
            "daily_expense_log_reminder",
            ExistingPeriodicWorkPolicy.UPDATE,
            dailyWorkRequest
        )
    }

    override fun scheduleBillReminder(reminderId: Long, title: String, amount: Double?, dueTimestamp: Long) {
        val delay = dueTimestamp - System.currentTimeMillis()
        if (delay <= 0) return

        val inputData = workDataOf(
            "REMINDER_ID" to reminderId,
            "TITLE" to title,
            "AMOUNT" to (amount ?: 0.0)
        )

        val billWorkRequest = OneTimeWorkRequestBuilder<BillReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()

        workManager.enqueueUniqueWork(
            "bill_reminder_$reminderId",
            ExistingWorkPolicy.REPLACE,
            billWorkRequest
        )
    }
}
