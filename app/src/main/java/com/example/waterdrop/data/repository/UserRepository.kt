package com.example.waterdrop.data.repository

import com.example.waterdrop.domain.model.User
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserRepository(private val db: FirebaseDatabase) {
    private val usersRef = db.getReference("users")
    private val friendsRef = db.getReference("friends")
    private val invitesRef = db.getReference("invites")

    private fun getCurrentDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    suspend fun saveUser(user: User) {
        usersRef.child(user.id).setValue(user).await()
    }

    fun getUser(userId: String): Flow<User?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.getValue(User::class.java)
                if (user != null) {
                    val today = getCurrentDate()
                    if (user.lastUpdateDate != today) {
                        // Reset water intake for a new day if date is different
                        usersRef.child(userId).child("currentWaterAmount").setValue(0)
                        usersRef.child(userId).child("lastUpdateDate").setValue(today)
                    }
                }
                trySend(user)
            }
            override fun onCancelled(error: DatabaseError) {
                close()
            }
        }
        usersRef.child(userId).addValueEventListener(listener)
        awaitClose { usersRef.child(userId).removeEventListener(listener) }
    }

    fun getAllUsers(): Flow<List<User>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val users = snapshot.children.mapNotNull { it.getValue(User::class.java) }
                trySend(users)
            }
            override fun onCancelled(error: DatabaseError) {
                close()
            }
        }
        usersRef.addValueEventListener(listener)
        awaitClose { usersRef.removeEventListener(listener) }
    }
    
    suspend fun updateWaterIntake(userId: String, amount: Int) {
        val userRef = usersRef.child(userId)
        val snapshot = userRef.get().await()
        val currentUser = snapshot.getValue(User::class.java)
        currentUser?.let {
            val today = getCurrentDate()
            val finalAmount = if (it.lastUpdateDate == today) it.currentWaterAmount + amount else amount
            val updates = mapOf(
                "currentWaterAmount" to finalAmount,
                "lastUpdateDate" to today
            )
            userRef.updateChildren(updates).await()
        }
    }

    suspend fun deleteUserData(userId: String): Result<Unit> {
        return try {
            usersRef.child(userId).removeValue().await()
            friendsRef.child(userId).removeValue().await()
            invitesRef.child(userId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Friends logic
    fun getFriends(userId: String): Flow<List<String>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val friends = snapshot.children.mapNotNull { it.key }
                trySend(friends)
            }
            override fun onCancelled(error: DatabaseError) { close() }
        }
        friendsRef.child(userId).addValueEventListener(listener)
        awaitClose { friendsRef.child(userId).removeEventListener(listener) }
    }

    fun getReceivedInvites(userId: String): Flow<List<String>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val senders = snapshot.children.mapNotNull { it.key }
                trySend(senders)
            }
            override fun onCancelled(error: DatabaseError) { close() }
        }
        invitesRef.child(userId).addValueEventListener(listener)
        awaitClose { invitesRef.child(userId).removeEventListener(listener) }
    }

    suspend fun sendInvite(fromUserId: String, toUserId: String): Result<Unit> {
        return try {
            invitesRef.child(toUserId).child(fromUserId).setValue(true).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun acceptInvite(userId: String, friendId: String): Result<Unit> {
        return try {
            friendsRef.child(userId).child(friendId).setValue(true).await()
            friendsRef.child(friendId).child(userId).setValue(true).await()
            invitesRef.child(userId).child(friendId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun declineInvite(userId: String, friendId: String): Result<Unit> {
        return try {
            invitesRef.child(userId).child(friendId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFriend(userId: String, friendId: String): Result<Unit> {
        return try {
            friendsRef.child(userId).child(friendId).removeValue().await()
            friendsRef.child(friendId).child(userId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
