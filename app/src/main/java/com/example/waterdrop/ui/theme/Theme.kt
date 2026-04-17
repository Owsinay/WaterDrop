package com.example.waterdrop.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

private val CiemnyMotyw = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val JasnyMotyw = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

class StanTrybu {
    var ciemnyTryb by mutableStateOf(false)
}

val LocalStanTrybu = compositionLocalOf { StanTrybu() }

@Composable
fun WaterdropTheme(
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val stanTrybu = remember { StanTrybu() }
    val systemowyCiemny = isSystemInDarkTheme()
    val uzyjCiemnego = stanTrybu.ciemnyTryb || systemowyCiemny && !stanTrybu.ciemnyTryb.let { false }

    val schemat = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val kontekst = LocalContext.current
            if (stanTrybu.ciemnyTryb) dynamicDarkColorScheme(kontekst) else dynamicLightColorScheme(kontekst)
        }
        stanTrybu.ciemnyTryb -> CiemnyMotyw
        else -> JasnyMotyw
    }

    CompositionLocalProvider(LocalStanTrybu provides stanTrybu) {
        MaterialTheme(
            colorScheme = schemat,
            typography = Typography,
            content = content
        )
    }
}
