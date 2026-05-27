package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class AppSettings(
    val pricePerLitre: Float = 52f,
    val morningReminderTime: String = "06:30",
    val eveningReminderTime: String = "19:00",
    val morningReminderEnabled: Boolean = true,
    val eveningReminderEnabled: Boolean = true,
    val voiceRemindersEnabled: Boolean = false,
    val tamilVoiceEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val googleSheetsConnected: Boolean = false,
    val userName: String = "Prakash"
)

private val Context.dataStore by preferencesDataStore(name = "milker_settings")

class AppPreferences(private val context: Context) {
    companion object {
        val PRICE_PER_LITRE = floatPreferencesKey("price_per_litre")
        val MORNING_REMINDER_TIME = stringPreferencesKey("morning_reminder_time")
        val EVENING_REMINDER_TIME = stringPreferencesKey("evening_reminder_time")
        val MORNING_REMINDER_ENABLED = booleanPreferencesKey("morning_reminder_enabled")
        val EVENING_REMINDER_ENABLED = booleanPreferencesKey("evening_reminder_enabled")
        val VOICE_REMINDERS_ENABLED = booleanPreferencesKey("voice_reminders_enabled")
        val TAMIL_VOICE_ENABLED = booleanPreferencesKey("tamil_voice_enabled")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val GOOGLE_SHEETS_CONNECTED = booleanPreferencesKey("google_sheets_connected")
        val USER_NAME = stringPreferencesKey("user_name")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data
        .map { preferences ->
            AppSettings(
                pricePerLitre = preferences[PRICE_PER_LITRE] ?: 52f,
                morningReminderTime = preferences[MORNING_REMINDER_TIME] ?: "06:30",
                eveningReminderTime = preferences[EVENING_REMINDER_TIME] ?: "19:00",
                morningReminderEnabled = preferences[MORNING_REMINDER_ENABLED] ?: true,
                eveningReminderEnabled = preferences[EVENING_REMINDER_ENABLED] ?: true,
                voiceRemindersEnabled = preferences[VOICE_REMINDERS_ENABLED] ?: false,
                tamilVoiceEnabled = preferences[TAMIL_VOICE_ENABLED] ?: true,
                darkModeEnabled = preferences[DARK_MODE_ENABLED] ?: false,
                googleSheetsConnected = preferences[GOOGLE_SHEETS_CONNECTED] ?: false,
                userName = preferences[USER_NAME] ?: "Prakash"
            )
        }

    suspend fun updateSettings(settings: AppSettings) {
        context.dataStore.edit { preferences ->
            preferences[PRICE_PER_LITRE] = settings.pricePerLitre
            preferences[MORNING_REMINDER_TIME] = settings.morningReminderTime
            preferences[EVENING_REMINDER_TIME] = settings.eveningReminderTime
            preferences[MORNING_REMINDER_ENABLED] = settings.morningReminderEnabled
            preferences[EVENING_REMINDER_ENABLED] = settings.eveningReminderEnabled
            preferences[VOICE_REMINDERS_ENABLED] = settings.voiceRemindersEnabled
            preferences[TAMIL_VOICE_ENABLED] = settings.tamilVoiceEnabled
            preferences[DARK_MODE_ENABLED] = settings.darkModeEnabled
            preferences[GOOGLE_SHEETS_CONNECTED] = settings.googleSheetsConnected
            preferences[USER_NAME] = settings.userName
        }
    }
}
