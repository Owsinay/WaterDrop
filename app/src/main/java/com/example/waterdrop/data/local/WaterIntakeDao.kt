package com.example.waterdrop.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterIntakeDao {
    @Query("SELECT * FROM water_intake ORDER BY timestamp DESC")
    fun getAllIntakes(): Flow<List<WaterIntakeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIntake(intake: WaterIntakeEntity)

    @Delete
    suspend fun deleteIntake(intake: WaterIntakeEntity)

    @Update
    suspend fun updateIntake(intake: WaterIntakeEntity)
}
