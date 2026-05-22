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
    primaryContainer = LightSurface,
    onPrimaryContainer = DarkSaffron,
    secondary = SandAccent,
    onSecondary = Color.Black,
    background = LightBackground,
    surface = LightSurface,
    onBackground = LightOnSurface,
    onSurface = LightOnSurface,
    error = CreditRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // We enforce our signature Balaji Saffron theme to ensure branding consistency
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
