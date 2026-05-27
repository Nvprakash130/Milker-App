package com.example.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.AppSettings
import com.example.data.repository.MilkRepository
import com.example.service.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: MilkRepository,
    private val scheduler: ReminderScheduler
) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.getSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            repository.updateSettings(settings)
            scheduler.rescheduleAll(settings)
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch {
            val current = settings.value
            val updated = current.copy(userName = name)
            repository.updateSettings(updated)
            scheduler.rescheduleAll(updated)
        }
    }

    fun updatePrice(price: Float) {
        viewModelScope.launch {
            val current = settings.value
            val updated = current.copy(pricePerLitre = price)
            repository.updateSettings(updated)
            scheduler.rescheduleAll(updated)
        }
    }

    class Factory(
        private val repository: MilkRepository,
        private val scheduler: ReminderScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(repository, scheduler) as T
        }
    }
}
