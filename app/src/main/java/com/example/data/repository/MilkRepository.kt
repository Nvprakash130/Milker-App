package com.example.data.repository

import com.example.data.local.MilkDao
import com.example.data.local.MilkEntry
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.AppSettings
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth

enum class Session { MORNING, EVENING }

class MilkRepository(
    private val dao: MilkDao,
    private val prefs: AppPreferences
) {
    fun getAllEntries(): Flow<List<MilkEntry>> = dao.getAllEntries()

    fun getEntriesForMonth(yearMonth: YearMonth): Flow<List<MilkEntry>> {
        return dao.getEntriesForMonth(yearMonth.toString()) // "2026-05"
    }

    suspend fun getEntryByDate(dateStr: String): MilkEntry? = dao.getEntryByDate(dateStr)

    suspend fun upsertEntry(entry: MilkEntry) = dao.upsertEntry(entry)

    suspend fun deleteEntry(entry: MilkEntry) = dao.deleteEntry(entry)

    suspend fun updateSession(date: LocalDate, session: Session, litres: Float) {
        val dateStr = date.toString()
        val existing = dao.getEntryByDate(dateStr) ?: MilkEntry(date = dateStr)
        val updated = when (session) {
            Session.MORNING -> existing.copy(
                morningLitres = litres,
                isPreMarked = false, // Logging milk clears automatic holiday state
                updatedAt = System.currentTimeMillis()
            )
            Session.EVENING -> existing.copy(
                eveningLitres = litres,
                isPreMarked = false, // Logging milk clears automatic holiday state
                updatedAt = System.currentTimeMillis()
            )
        }
        dao.upsertEntry(updated)
    }

    suspend fun preMarkDate(dateStr: String, notes: String = "No delivery") {
        val existing = dao.getEntryByDate(dateStr) ?: MilkEntry(date = dateStr)
        val updated = existing.copy(
            isPreMarked = true,
            morningLitres = 0f,
            eveningLitres = 0f,
            notes = notes,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertEntry(updated)
    }

    suspend fun clearPreMarkDate(dateStr: String) {
        val existing = dao.getEntryByDate(dateStr)
        if (existing != null) {
            val updated = existing.copy(
                isPreMarked = false,
                notes = "",
                updatedAt = System.currentTimeMillis()
            )
            dao.upsertEntry(updated)
        }
    }

    fun getMonthlyTotal(yearMonth: YearMonth): Flow<Float?> {
        return dao.getMonthlyTotal(yearMonth.toString())
    }

    fun getSettings(): Flow<AppSettings> = prefs.settingsFlow

    suspend fun updateSettings(settings: AppSettings) = prefs.updateSettings(settings)
}
