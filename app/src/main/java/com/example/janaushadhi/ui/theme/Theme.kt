package com.example.janaushadhi.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = MedicalBlue,
    onPrimary = Color.White,
    secondary = MedicalGreen,
    onSecondary = Color.White,
    tertiary = MedicalBlueLight,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    primaryContainer = MedicalBlueDark,
    onPrimaryContainer = Color.White,
    secondaryContainer = Color(0xFF1B2B1B),
    onSecondaryContainer = MedicalGreenLight,
    surfaceVariant = Color(0xFF23292E),
    onSurfaceVariant = Color(0xFFC4C7CC)
)

private val LightColorScheme = lightColorScheme(
    primary = MedicalBlue,
    onPrimary = Color.White,
    secondary = MedicalGreen,
    onSecondary = Color.White,
    tertiary = MedicalBlueLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    primaryContainer = MedicalBlueLight,
    onPrimaryContainer = MedicalBlueDark,
    secondaryContainer = MedicalGreenLight,
    onSecondaryContainer = Color(0xFF003300),
    surfaceVariant = Color(0xFFE1E3E8),
    onSurfaceVariant = Color(0xFF44474E)
)

@Composable
fun JanAushadhiTheme(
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
