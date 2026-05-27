package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.MilkDatabase
import com.example.data.preferences.AppPreferences
import com.example.data.repository.MilkRepository
import com.example.domain.usecase.ParseVoiceCommandUseCase

class AppContainer(private val context: Context) {
    val database: MilkDatabase by lazy {
        Room.databaseBuilder(
            context,
            MilkDatabase::class.java,
            "milker_database"
        ).fallbackToDestructiveMigration().build()
    }

    val preferences: AppPreferences by lazy {
        AppPreferences(context)
    }

    val repository: MilkRepository by lazy {
        MilkRepository(database.milkDao(), preferences)
    }

    val parseVoiceCommandUseCase: ParseVoiceCommandUseCase by lazy {
        ParseVoiceCommandUseCase()
    }
}
