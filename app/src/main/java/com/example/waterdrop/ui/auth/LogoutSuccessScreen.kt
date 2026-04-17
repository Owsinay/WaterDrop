package com.example.waterdrop.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LogoutSuccessScreen(onConfirm: () -> Unit) {
    AuthBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(64.dp))

            WaterDropLogo()

            Spacer(modifier = Modifier.height(48.dp))
            
            Text(
                text = "Logged out successfully!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = AuthBlueDark
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AuthBlueLight),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(text = "OK", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
