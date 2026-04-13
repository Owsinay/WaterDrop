package com.example.waterdrop.domain.model

data class User(
    val id: String = "",
    val nickname: String = "",
    val email: String = "",
    val dailyGoal: Int = 2000, // in ml
    val currentWaterAmount: Int = 0,
    val weight: Double = 0.0,
    val gender: String = "",
    val consent: Boolean = false
)
