package com.saveit.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.saveit.app.data.repository.ReminderRepository
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SaveItApplication : Application() {

    @Inject
    lateinit var reminderRepository: ReminderRepository

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        reminderRepository.scheduleDailyLoggingReminder()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val dailyChannel = NotificationChannel(
                DAILY_REMINDER_CHANNEL_ID,
                "Daily Expense Prompt",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily reminders to log your daily expenses in SaveIt"
            }

            val billChannel = NotificationChannel(
                BILL_REMINDER_CHANNEL_ID,
                "Bill Payment Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for upcoming bill payment due dates"
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(dailyChannel)
            manager.createNotificationChannel(billChannel)
        }
    }

    companion object {
        const val DAILY_REMINDER_CHANNEL_ID = "saveit_daily_logging"
        const val BILL_REMINDER_CHANNEL_ID = "saveit_bill_reminders"
    }
}
