package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "milk_entries")
data class MilkEntry(
    @PrimaryKey val date: String,       // "2026-05-27" (ISO format)
    val morningLitres: Float = 0f,      // 0, 0.5, 1.0, 1.5, 2.0
    val eveningLitres: Float = 0f,
    val notes: String = "",
    val isPreMarked: Boolean = false,   // true = user pre-set holiday, skip reminder
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalLitres: Float 
        get() = morningLitres + eveningLitres
}
