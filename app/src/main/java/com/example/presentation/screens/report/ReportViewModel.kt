package com.example.presentation.screens.report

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

class ReportViewModel(private val repository: MilkRepository) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth: StateFlow<YearMonth> = _selectedMonth.asStateFlow()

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

    // Weekly statistics calculations for Bar Chart
    val weeklyStats: StateFlow<List<WeekStat>> = monthEntries.map { entries ->
        val weeks = MutableList(4) { WeekStat() }
        entries.forEach { entry ->
            try {
                val date = LocalDate.parse(entry.date)
                // Map day of month 1-7 to W1, 8-14 to W2, 15-21 to W3, 22+ to W4
                val weekIndex = when (date.dayOfMonth) {
                    in 1..7 -> 0
                    in 8..14 -> 1
                    in 15..21 -> 2
                    else -> 3
                }
                weeks[weekIndex] = weeks[weekIndex].copy(
                    morningLitres = weeks[weekIndex].morningLitres + entry.morningLitres,
                    eveningLitres = weeks[weekIndex].eveningLitres + entry.eveningLitres
                )
            } catch (e: Exception) {
                // Ignore parsing issues
            }
        }
        weeks
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = listOf(WeekStat(), WeekStat(), WeekStat(), WeekStat())
    )

    val reportStats = monthEntries.map { entries ->
        val morning = entries.sumOf { it.morningLitres.toDouble() }.toFloat()
        val evening = entries.sumOf { it.eveningLitres.toDouble() }.toFloat()
        val daysCount = entries.count { it.morningLitres > 0 || it.eveningLitres > 0 }
        ReportStats(
            daysLogged = daysCount,
            morningTotal = morning,
            eveningTotal = evening,
            totalLitres = morning + evening
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReportStats()
    )

    fun selectMonth(month: YearMonth) {
        _selectedMonth.value = month
    }

    fun updatePrice(price: Float) {
        viewModelScope.launch {
            val current = settings.value
            repository.updateSettings(current.copy(pricePerLitre = price))
        }
    }

    class Factory(private val repository: MilkRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReportViewModel(repository) as T
        }
    }
}

data class WeekStat(
    val morningLitres: Float = 0f,
    val eveningLitres: Float = 0f
) {
    val totalLitres: Float
        get() = morningLitres + eveningLitres
}

data class ReportStats(
    val daysLogged: Int = 0,
    val morningTotal: Float = 0f,
    val eveningTotal: Float = 0f,
    val totalLitres: Float = 0f
)
