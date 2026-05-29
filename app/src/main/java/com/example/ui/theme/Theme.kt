package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = MainSaffron,
    onPrimary = Color.White,
    primaryContainer = DarkSaffron,
    onPrimaryContainer = Color.White,
    secondary = SandAccent,
    onSecondary = Color.Black,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = DarkOnSurface,
    onSurface = DarkOnSurface,
    error = CreditRed
)

private val LightColorScheme = lightColorScheme(
    primary = MainSaffron,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEFF6FF), // extremely soft blue background
    onPrimaryContainer = DarkSaffron,
    secondary = SandAccent,
    onSecondary = Color.White,
    background = LightBackground,
    surface = LightSurface,
    onBackground = LightOnSurface,
    onSurface = LightOnSurface,
    error = CreditRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Default to false for beautiful crisp white branding
    content: @Composable () -> Unit,
) {
    // Enforce the stunning modern White Theme for clean, premium financial ledger aesthetics
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
