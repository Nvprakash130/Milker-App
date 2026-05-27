package com.example.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.MilkEntry
import com.example.data.preferences.AppSettings
import com.example.data.repository.MilkRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class HomeViewModel(private val repository: MilkRepository) : ViewModel() {

    val allEntries: StateFlow<List<MilkEntry>> = repository.getAllEntries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val settings: StateFlow<AppSettings> = repository.getSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    val todayEntry: StateFlow<MilkEntry?> = allEntries.map { entries ->
        val todayStr = LocalDate.now().toString()
        entries.find { it.date == todayStr }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val monthTotalLitres: StateFlow<Float> = allEntries.map { entries ->
        val monthPrefix = YearMonth.now().toString() // e.g. "2026-05"
        entries.filter { it.date.startsWith(monthPrefix) }
            .sumOf { (it.morningLitres + it.eveningLitres).toDouble() }
            .toFloat()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0f
    )

    fun saveEntry(dateStr: String, morningLitres: Float, eveningLitres: Float, notes: String = "", isPreMarked: Boolean = false) {
        viewModelScope.launch {
            val existing = repository.getEntryByDate(dateStr)
            val entry = (existing ?: MilkEntry(date = dateStr)).copy(
                morningLitres = morningLitres,
                eveningLitres = eveningLitres,
                notes = notes,
                isPreMarked = isPreMarked,
                updatedAt = System.currentTimeMillis()
            )
            repository.upsertEntry(entry)
        }
    }

    fun deleteEntry(entry: MilkEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
        }
    }

    fun updateUsername(name: String) {
        viewModelScope.launch {
            val current = settings.value
            repository.updateSettings(current.copy(userName = name))
        }
    }

    class Factory(private val repository: MilkRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
