package com.example.waterdrop.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.waterdrop.ui.auth.AuthState
import com.example.waterdrop.ui.auth.AuthViewModel
import com.example.waterdrop.ui.theme.LocalStanTrybu

@Composable
fun SettingsScreen(authViewModel: AuthViewModel, onLogout: () -> Unit) {
    var pokazPotwierdzenie by remember { mutableStateOf(false) }
    val stanAutoryzacji by authViewModel.authState
    val stanTrybu = LocalStanTrybu.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Active Account:", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = authViewModel.currentUser?.email ?: "Unknown",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (stanTrybu.ciemnyTryb) Icons.Default.DarkMode else Icons.Default.LightMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (stanTrybu.ciemnyTryb) "Tryb ciemny" else "Tryb jasny",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Switch(
                    checked = stanTrybu.ciemnyTryb,
                    onCheckedChange = { stanTrybu.ciemnyTryb = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (stanAutoryzacji is AuthState.Error) {
            Text(
                text = (stanAutoryzacji as AuthState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { authViewModel.clearError() }) {
                Text("Dismiss Error")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (stanAutoryzacji is AuthState.Loading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(
            onClick = {
                onLogout()
                authViewModel.logout()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = stanAutoryzacji !is AuthState.Loading
        ) {
            Text("Logout")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { pokazPotwierdzenie = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            enabled = stanAutoryzacji !is AuthState.Loading
        ) {
            Text("Delete Account")
        }
    }

    if (pokazPotwierdzenie) {
        AlertDialog(
            onDismissRequest = { pokazPotwierdzenie = false },
            title = { Text("Delete Account?") },
            text = { Text("This action is permanent and cannot be undone. You will be logged out and all data will be removed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pokazPotwierdzenie = false
                        authViewModel.deleteAccount { onLogout() }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Confirm Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pokazPotwierdzenie = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
