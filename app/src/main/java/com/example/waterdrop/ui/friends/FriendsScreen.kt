package com.example.waterdrop.ui.friends

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun FriendsScreen(viewModel: FriendsViewModel, onNavigateToProfile: () -> Unit) {
    val friends by viewModel.friends.collectAsState()
    val invites by viewModel.invites.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Community", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = onNavigateToProfile) {
                Text("Profile")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Search for new friends
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            label = { Text("Search by nickname") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = { Icon(Icons.Default.Add, contentDescription = null) }
        )

        if (searchResults.isNotEmpty()) {
            Text(text = "Search Results", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                items(searchResults) { user ->
                    ListItem(
                        headlineContent = { Text(user.nickname) },
                        trailingContent = {
                            Button(onClick = { viewModel.sendInvite(user.id) }) {
                                Text("Invite")
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Pending Invites
        if (invites.isNotEmpty()) {
            Text(text = "Friend Requests", style = MaterialTheme.typography.titleLarge)
            invites.forEach { inviteUser ->
                ListItem(
                    headlineContent = { Text(inviteUser.nickname) },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { viewModel.acceptInvite(inviteUser.id) }) {
                                Icon(Icons.Default.Check, contentDescription = "Accept", tint = Color.Green)
                            }
                            IconButton(onClick = { viewModel.declineInvite(inviteUser.id) }) {
                                Icon(Icons.Default.Clear, contentDescription = "Decline", tint = Color.Red)
                            }
                        }
                    }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Friends List with Water Comparison
        Text(text = "Your Friends", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(friends) { friend ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = friend.nickname, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { viewModel.removeFriend(friend.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Gray)
                            }
                        }
                        
                        val progress = (friend.currentWaterAmount.toFloat() / friend.dailyGoal.toFloat()).coerceIn(0f, 1f)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFF2196F3)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "${(progress * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(text = "${friend.currentWaterAmount}ml / ${friend.dailyGoal}ml", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                }
            }
        }
    }
}
