package com.saveit.app.worker

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.saveit.app.R
import com.saveit.app.SaveItApplication
import com.saveit.app.ui.MainActivity

class BillReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val reminderId = inputData.getLong("REMINDER_ID", -1)
        val title = inputData.getString("TITLE") ?: "Bill Due"
        val amount = inputData.getDouble("AMOUNT", 0.0)

        showBillNotification(reminderId, title, amount)
        return Result.success()
    }

    private fun showBillNotification(id: Long, title: String, amount: Double) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val amountStr = if (amount > 0) " ($${String.format("%.2f", amount)})" else ""

        val notification = NotificationCompat.Builder(context, SaveItApplication.BILL_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Bill Reminder: $title 🔔")
            .setContentText("Your payment for $title$amountStr is due today! Tap to view.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(2000 + id.toInt(), notification)
        } catch (_: SecurityException) {
            // Notification permission handling
        }
    }
}
