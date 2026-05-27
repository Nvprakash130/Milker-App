package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MilkEntry::class], version = 1, exportSchema = false)
abstract class MilkDatabase : RoomDatabase() {
    abstract fun milkDao(): MilkDao
}
