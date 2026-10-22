package com.example.inter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF236B4A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1E8D8),
    onPrimaryContainer = Color(0xFF082F1C),
    secondary = Color(0xFFB85C25),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDCC7),
    onSecondaryContainer = Color(0xFF3A1600),
    tertiary = Color(0xFF596B5F),
    background = Color(0xFFFFFBF5),
    surface = Color(0xFFFFFBF5),
    surfaceVariant = Color(0xFFE9EDE5),
    onSurface = Color(0xFF1B211C),
    onSurfaceVariant = Color(0xFF424A43),
    error = Color(0xFFBA1A1A)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB7D9C5),
    onPrimary = Color(0xFF073820),
    primaryContainer = Color(0xFF1D5138),
    onPrimaryContainer = Color(0xFFD1E8D8),
    secondary = Color(0xFFFFB787),
    onSecondary = Color(0xFF572000),
    tertiary = Color(0xFFD9D9C8)
)

@Composable
fun InterTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Paleta fija para que la demostración se vea igual en los distintos emuladores.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
