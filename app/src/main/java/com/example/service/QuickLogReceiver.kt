package com.example.service

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.MilkerApplication
import com.example.data.preferences.AppSettings
import com.example.data.repository.Session
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

class QuickLogReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val sessionStr = intent.getStringExtra("session") ?: "MORNING"
        val litres = intent.getFloatExtra("litres", 0f)
        val today = LocalDate.now()

        val appContainer = (context.applicationContext as MilkerApplication).container
        val repository = appContainer.repository

        val session = if (sessionStr == "MORNING") Session.MORNING else Session.EVENING

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Log directly to Room (which keeps our offline-first core incredibly reliable)
                repository.updateSession(today, session, litres)
                Log.d("QuickLogReceiver", "Quick logged $litres litres for $sessionStr on $today")

                val settings = repository.getSettings().first()
                val successMessage = if (settings.tamilVoiceEnabled) {
                    "$litres லிட்டர் பால் சேமிக்கப்பட்டது. நன்றி!"
                } else {
                    "Got it! $litres litres $sessionStr saved. Thank you!"
                }

                // TTS vocal confirmation
                var tts: TextToSpeech? = null
                tts = TextToSpeech(context) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = if (settings.tamilVoiceEnabled) Locale("ta", "IN") else Locale.US
                        tts?.speak(successMessage, TextToSpeech.QUEUE_FLUSH, null, "quick_log_success")
                    }
                }

                // Dismiss notification
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(777)

            } catch (e: Exception) {
                Log.e("QuickLogReceiver", "Failed to quick log milk quantity", e)
            }
        }
    }
}
