package com.example.waterdrop.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.waterdrop.data.local.WaterIntakeEntity
import com.example.waterdrop.data.repository.UserRepository
import com.example.waterdrop.data.repository.WaterRepository
import com.example.waterdrop.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeViewModel(
    private val userRepository: UserRepository,
    private val waterRepository: WaterRepository,
    private val userId: String
) : ViewModel() {

    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState

    private val _allUsers = MutableStateFlow<List<User>>(emptyList())
    val allUsers: StateFlow<List<User>> = _allUsers

    init {
        if (userId.isNotEmpty()) {
            viewModelScope.launch {
                userRepository.getUser(userId).collectLatest { user ->
                    // TYLKO aktualizujemy stan. NIE tworzymy profilu automatycznie,
                    // aby nie przeszkadzać w procesie usuwania konta.
                    _userState.value = user
                }
            }
            
            viewModelScope.launch {
                userRepository.getAllUsers().collectLatest { users ->
                    _allUsers.value = users.sortedByDescending { 
                        if (it.dailyGoal > 0) it.currentWaterAmount.toFloat() / it.dailyGoal.toFloat() else 0f 
                    }.take(10)
                }
            }
        }
    }

    fun addWater(amountMl: Int) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            waterRepository.insertIntake(WaterIntakeEntity(amountMl = amountMl))
            userRepository.updateWaterIntake(userId, amountMl)
        }
    }
}
