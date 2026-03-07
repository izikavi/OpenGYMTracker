package com.bbr.mygymtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Blue80,
    onPrimary = Blue20,
    secondary = Teal80,
    tertiary = Orange80,
    surface = DarkSurface,
    background = DarkBackground,
    surfaceVariant = DarkSurfaceVariant,
    error = RedError
)

private val LightColorScheme = lightColorScheme(
    primary = Blue40,
    onPrimary = LightSurface,
    secondary = Teal40,
    tertiary = Orange40,
    surface = LightSurface,
    background = LightBackground,
    surfaceVariant = LightSurfaceVariant,
    error = RedError
)

@Composable
fun MyGymTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
