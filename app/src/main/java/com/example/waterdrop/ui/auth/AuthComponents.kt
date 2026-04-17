package com.example.waterdrop.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.waterdrop.R

val AuthBlueDark = Color(0xFF155196)
val AuthBlueLight = Color(0xFF4DB6FF)
val AuthBackgroundGrey = Color(0xFFE5E5E5)

@Composable
fun AuthBackground(
    backgroundRes: Int = R.drawable.auth_bg,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        content()
    }
}

@Composable
fun WaterDropLogo(modifier: Modifier = Modifier) {
    // Jeśli logo jest częścią tła auth_bg.png, to ten komponent może być pusty 
    // lub wyświetlać dodatkową ikonę, jeśli tło jej nie zawiera.
    // Zakładając, że tło zawiera bloby, ale nie logo na środku:
    Spacer(modifier = modifier.size(100.dp))
}
