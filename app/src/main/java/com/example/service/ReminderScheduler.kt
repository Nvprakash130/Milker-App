package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.preferences.AppSettings
import java.util.Calendar

class ReminderScheduler(private val context: Context) {

    fun scheduleMorningReminder(hour: Int = 9, minute: Int = 0) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MilkReminderReceiver::class.java).apply {
            putExtra("session", "MORNING")
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setAlarmClock(
                        AlarmManager.AlarmClockInfo(calendar.timeInMillis, pendingIntent),
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(calendar.timeInMillis, pendingIntent),
                    pendingIntent
                )
            }
            Log.d("ReminderScheduler", "Scheduled morning reminder for $hour:$minute")
        } catch (e: Exception) {
            Log.e("ReminderScheduler", "Failed to schedule morning reminder", e)
        }
    }

    fun scheduleEveningReminder(hour: Int = 19, minute: Int = 0) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MilkReminderReceiver::class.java).apply {
            putExtra("session", "EVENING")
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setAlarmClock(
                        AlarmManager.AlarmClockInfo(calendar.timeInMillis, pendingIntent),
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(calendar.timeInMillis, pendingIntent),
                    pendingIntent
                )
            }
            Log.d("ReminderScheduler", "Scheduled evening reminder for $hour:$minute")
        } catch (e: Exception) {
            Log.e("ReminderScheduler", "Failed to schedule evening reminder", e)
        }
    }

    fun cancelAllReminders() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val morningIntent = PendingIntent.getBroadcast(
            context,
            1001,
            Intent(context, MilkReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        morningIntent?.let { alarmManager.cancel(it) }

        val eveningIntent = PendingIntent.getBroadcast(
            context,
            1002,
            Intent(context, MilkReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        eveningIntent?.let { alarmManager.cancel(it) }
        Log.d("ReminderScheduler", "Cancelled all scheduled reminders")
    }

    fun rescheduleAll(settings: AppSettings) {
        cancelAllReminders()
        val remindersEnabled = settings.morningReminderEnabled || settings.eveningReminderEnabled
        if (remindersEnabled) {
            if (settings.morningReminderEnabled) {
                val parts = settings.morningReminderTime.split(":")
                val hour = parts.getOrNull(0)?.toIntOrNull() ?: 6
                val minute = parts.getOrNull(1)?.toIntOrNull() ?: 30
                scheduleMorningReminder(hour, minute)
            }
            if (settings.eveningReminderEnabled) {
                val parts = settings.eveningReminderTime.split(":")
                val hour = parts.getOrNull(0)?.toIntOrNull() ?: 19
                val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
                scheduleEveningReminder(hour, minute)
            }
        }
    }
}
