package com.example.presentation.screens.calendar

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

class CalendarViewModel(private val repository: MilkRepository) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth: StateFlow<YearMonth> = _selectedMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow<LocalDate?>(null)
    val selectedDate: StateFlow<LocalDate?> = _selectedDate.asStateFlow()

    val settings: StateFlow<AppSettings> = repository.getSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    val monthEntries: StateFlow<List<MilkEntry>> = _selectedMonth.flatMapLatest { month ->
        repository.getEntriesForMonth(month)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Derived statistics
    val monthStats = monthEntries.map { entries ->
        val morningTotal = entries.sumOf { it.morningLitres.toDouble() }.toFloat()
        val eveningTotal = entries.sumOf { it.eveningLitres.toDouble() }.toFloat()
        val grandTotal = morningTotal + eveningTotal
        CalendarStats(
            daysLogged = entries.count { it.morningLitres > 0 || it.eveningLitres > 0 },
            morningTotalLitres = morningTotal,
            eveningTotalLitres = eveningTotal,
            totalLitres = grandTotal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarStats()
    )

    fun selectMonth(month: YearMonth) {
        _selectedMonth.value = month
    }

    fun prevMonth() {
        _selectedMonth.value = _selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        _selectedMonth.value = _selectedMonth.value.plusMonths(1)
    }

    fun selectDate(date: LocalDate?) {
        _selectedDate.value = date
    }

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

    class Factory(private val repository: MilkRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalendarViewModel(repository) as T
        }
    }
}

data class CalendarStats(
    val daysLogged: Int = 0,
    val morningTotalLitres: Float = 0f,
    val eveningTotalLitres: Float = 0f,
    val totalLitres: Float = 0f
)
