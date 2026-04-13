package com.example.waterdrop.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [WaterIntakeEntity::class], version = 1, exportSchema = false)
abstract class WaterDatabase : RoomDatabase() {
    abstract fun waterIntakeDao(): WaterIntakeDao
}
