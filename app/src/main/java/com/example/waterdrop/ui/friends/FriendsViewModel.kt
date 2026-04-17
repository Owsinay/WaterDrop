package com.example.waterdrop.ui.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.waterdrop.data.repository.UserRepository
import com.example.waterdrop.domain.model.User
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FriendsViewModel(
    private val userRepository: UserRepository,
    private val userId: String
) : ViewModel() {

    private val _friends = MutableStateFlow<List<User>>(emptyList())
    val friends: StateFlow<List<User>> = _friends

    private val _invites = MutableStateFlow<List<User>>(emptyList())
    val invites: StateFlow<List<User>> = _invites

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchResults = MutableStateFlow<List<User>>(emptyList())
    val searchResults: StateFlow<List<User>> = _searchResults

    init {
        loadFriends()
        loadInvites()
    }

    private fun loadFriends() {
        viewModelScope.launch {
            userRepository.getFriends(userId).collectLatest { friendIds ->
                userRepository.getAllUsers().collectLatest { allUsers ->
                    _friends.value = allUsers.filter { friendIds.contains(it.id) }
                }
            }
        }
    }

    private fun loadInvites() {
        viewModelScope.launch {
            userRepository.getReceivedInvites(userId).collectLatest { inviteIds ->
                userRepository.getAllUsers().collectLatest { allUsers ->
                    _invites.value = allUsers.filter { inviteIds.contains(it.id) }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.length >= 3) {
            viewModelScope.launch {
                userRepository.getAllUsers().collectLatest { allUsers ->
                    _searchResults.value = allUsers.filter { 
                        it.nickname.contains(query, ignoreCase = true) && 
                        it.id != userId && 
                        !_friends.value.any { f -> f.id == it.id } 
                    }
                }
            }
        } else {
            _searchResults.value = emptyList()
        }
    }

    fun sendInvite(toUserId: String) {
        viewModelScope.launch {
            userRepository.sendInvite(userId, toUserId)
        }
    }

    fun acceptInvite(friendId: String) {
        viewModelScope.launch {
            userRepository.acceptInvite(userId, friendId)
        }
    }

    fun declineInvite(friendId: String) {
        viewModelScope.launch {
            userRepository.declineInvite(userId, friendId)
        }
    }

    fun removeFriend(friendId: String) {
        viewModelScope.launch {
            userRepository.removeFriend(userId, friendId)
        }
    }
}
