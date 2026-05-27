package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MilkerApplication
import kotlinx.coroutines.flow.first
import java.time.LocalTime

class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val appContainer = (applicationContext as MilkerApplication).container
        val settings = appContainer.repository.getSettings().first()

        val hour = LocalTime.now().hour
        val isMorning = hour < 12

        val shouldNotify = if (isMorning) {
            settings.morningReminderEnabled
        } else {
            settings.eveningReminderEnabled
        }

        if (shouldNotify) {
            val title = if (isMorning) "🌅 Morning Milk Reminder" else "🌙 Evening Milk Reminder"
            val message = if (isMorning) {
                "Did you receive your morning milk delivery? Update Milker now! 🍼"
            } else {
                "Time to log your evening milk delivery. Track every drop! 🥛"
            }
            sendNotification(title, message)
        }

        return Result.success()
    }

    private fun sendNotification(title: String, message: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "milker_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Milker Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily milk entry alerts"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
