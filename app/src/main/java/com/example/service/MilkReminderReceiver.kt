package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.MilkerApplication
import com.example.R
import com.example.data.preferences.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

class MilkReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val session = intent.getStringExtra("session") ?: "MORNING"
        val todayStr = LocalDate.now().toString()

        val appContainer = (context.applicationContext as MilkerApplication).container
        val repository = appContainer.repository
        val scheduler = ReminderScheduler(context)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = repository.getSettings().first()
                if (!settings.morningReminderEnabled && session == "MORNING") return@launch
                if (!settings.eveningReminderEnabled && session == "EVENING") return@launch

                // Get today's entry to see if pre-marked or already logged
                val entry = repository.getEntryByDate(todayStr)
                
                // If the day is pre-marked (holiday) or already logged, skip warning
                val isLogged = if (session == "MORNING") {
                    (entry?.morningLitres ?: 0f) > 0f
                } else {
                    (entry?.eveningLitres ?: 0f) > 0f
                }

                if (isLogged) {
                    Log.d("MilkReminderReceiver", "Milk already logged for $session. Skipping.")
                    scheduler.rescheduleAll(settings)
                    return@launch
                }

                // Fire TTS and notifications
                showVoiceReminderNotification(context, session, settings)
                scheduler.rescheduleAll(settings)
            } catch (e: Exception) {
                Log.e("MilkReminderReceiver", "Error in milk reminder receiver", e)
            }
        }
    }

    private fun showVoiceReminderNotification(context: Context, session: String, settings: AppSettings) {
        val channelId = "milker_reminders_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily milk entries reminds",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Speaks and requests daily quantities"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // 1. Voice prompt using TextToSpeech immediately
        val promptText = if (session == "MORNING") {
            if (settings.tamilVoiceEnabled) {
                "வணக்கம் மில்கர்! இன்று காலை எவ்வளவு பால்?"
            } else {
                "Hey Prakash! How much milk this morning?"
            }
        } else {
            if (settings.tamilVoiceEnabled) {
                "வணக்கம் மில்கர்! இன்று மாலை எவ்வளவு பால்?"
            } else {
                "Hey Prakash! How much milk this evening?"
            }
        }

        var tts: TextToSpeech? = null
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = if (settings.tamilVoiceEnabled) Locale("ta", "IN") else Locale.US
                tts?.speak(promptText, TextToSpeech.QUEUE_FLUSH, null, "reminder_$session")
            }
        }

        // 2. Main notification intent: Open MainActivity or a dedicated dialogue
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("action", "voice_reminder")
            putExtra("session", session)
        }
        
        val contentIntent = PendingIntent.getActivity(
            context,
            2001,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 3. Quick Log Actions: 0.5 Litres and 1.0 Litres
        val quickLog05Intent = Intent(context, QuickLogReceiver::class.java).apply {
            putExtra("session", session)
            putExtra("litres", 0.5f)
        }
        val quickLog05Pending = PendingIntent.getBroadcast(
            context,
            2101,
            quickLog05Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val quickLog10Intent = Intent(context, QuickLogReceiver::class.java).apply {
            putExtra("session", session)
            putExtra("litres", 1.0f)
        }
        val quickLog10Pending = PendingIntent.getBroadcast(
            context,
            2102,
            quickLog10Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val textBody = if (session == "MORNING") {
            "Time to log morning milk delivery"
        } else {
            "Time to log evening milk delivery"
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🥛 Milker Reminder")
            .setContentText(textBody)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(android.R.drawable.ic_input_add, "0.5 L", quickLog05Pending)
            .addAction(android.R.drawable.ic_input_add, "1.0 L", quickLog10Pending)
            .build()

        notificationManager.notify(777, notification)
    }
}
