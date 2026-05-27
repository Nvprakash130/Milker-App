package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MilkDao {
    @Query("SELECT * FROM milk_entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<MilkEntry>>

    @Query("SELECT * FROM milk_entries WHERE date = :date")
    suspend fun getEntryByDate(date: String): MilkEntry?

    @Query("SELECT * FROM milk_entries WHERE date LIKE :monthPrefix || '%' ORDER BY date ASC")
    fun getEntriesForMonth(monthPrefix: String): Flow<List<MilkEntry>>

    @Upsert
    suspend fun upsertEntry(entry: MilkEntry)

    @Delete
    suspend fun deleteEntry(entry: MilkEntry)

    @Query("SELECT SUM(morningLitres + eveningLitres) FROM milk_entries WHERE date LIKE :monthPrefix || '%'")
    fun getMonthlyTotal(monthPrefix: String): Flow<Float?>
}
