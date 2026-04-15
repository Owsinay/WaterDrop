package com.example.waterdrop.ui.auth

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.waterdrop.data.repository.AuthRepository
import com.example.waterdrop.data.repository.UserRepository
import com.example.waterdrop.domain.model.User
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _authState = mutableStateOf<AuthState>(AuthState.Idle)
    val authState: State<AuthState> = _authState

    val currentUser: FirebaseUser?
        get() = authRepository.currentUser

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Fields cannot be empty")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = authRepository.login(email, pass)
            result.onSuccess {
                _authState.value = AuthState.Authenticated(it)
            }.onFailure {
                _authState.value = AuthState.Error(it.message ?: "Login failed")
            }
        }
    }

    fun register(nickname: String, email: String, pass: String, weight: Double, gender: String, consent: Boolean) {
        if (nickname.isBlank() || email.isBlank() || pass.isBlank() || weight <= 0) {
            _authState.value = AuthState.Error("Please fill all fields correctly")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = authRepository.register(email, pass)
                result.onSuccess { firebaseUser ->
                    if (firebaseUser != null) {
                        val calculatedGoal = (weight * 35).toInt()
                        val newUser = User(
                            id = firebaseUser.uid,
                            nickname = nickname,
                            email = email,
                            weight = weight,
                            gender = gender,
                            consent = consent,
                            dailyGoal = calculatedGoal,
                            lastUpdateDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                        )
                        userRepository.saveUser(newUser)
                        _authState.value = AuthState.Authenticated(firebaseUser)
                    }
                }.onFailure {
                    _authState.value = AuthState.Error(it.message ?: "Registration failed")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Unexpected error")
            }
        }
    }

    fun deleteAccount(onComplete: () -> Unit) {
        val userId = authRepository.currentUser?.uid
        if (userId == null) {
            _authState.value = AuthState.Error("User not found")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                Log.d("WaterDrop", "Step 1: Deleting user data from RTDB...")
                // We MUST wait for database deletion to finish BEFORE deleting Auth
                val dbResult = userRepository.deleteUserData(userId)
                
                if (dbResult.isSuccess) {
                    Log.d("WaterDrop", "Step 2: Deleting Auth account...")
                    val authResult = authRepository.deleteAccount()
                    
                    if (authResult.isSuccess) {
                        Log.d("WaterDrop", "Step 3: Cleanup and Redirect")
                        authRepository.logout()
                        _authState.value = AuthState.Idle
                        onComplete()
                    } else {
                        Log.e("WaterDrop", "Auth delete failed - likely re-auth required")
                        _authState.value = AuthState.Error("Account security limit: Please log out and log in again to delete.")
                    }
                } else {
                    Log.e("WaterDrop", "DB delete failed")
                    _authState.value = AuthState.Error("Failed to delete data. Check connection.")
                }
            } catch (e: Exception) {
                Log.e("WaterDrop", "Critical delete failure: ${e.message}")
                _authState.value = AuthState.Error(e.message ?: "Delete failed")
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _authState.value = AuthState.Idle
    }
    
    fun clearError() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: FirebaseUser?) : AuthState()
    data class Error(val message: String) : AuthState()
}
