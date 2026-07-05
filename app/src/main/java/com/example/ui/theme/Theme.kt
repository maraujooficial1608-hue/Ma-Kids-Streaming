package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MAStreamingColorScheme = darkColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    secondary = BlueLight,
    onSecondary = Color.Black,
    tertiary = BlueGlow,
    background = NavyDark,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = RedError,
    onError = Color.White
)

@Composable
fun MAStreamingTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MAStreamingColorScheme,
        typography = Typography,
        content = content
    )
}
