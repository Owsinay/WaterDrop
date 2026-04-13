package com.example.waterdrop.data.repository

import com.example.waterdrop.data.local.WaterIntakeDao
import com.example.waterdrop.data.local.WaterIntakeEntity
import kotlinx.coroutines.flow.Flow

class WaterRepository(private val waterIntakeDao: WaterIntakeDao) {
    fun getAllIntakes(): Flow<List<WaterIntakeEntity>> = waterIntakeDao.getAllIntakes()

    suspend fun insertIntake(intake: WaterIntakeEntity) = waterIntakeDao.insertIntake(intake)

    suspend fun deleteIntake(intake: WaterIntakeEntity) = waterIntakeDao.deleteIntake(intake)
}
