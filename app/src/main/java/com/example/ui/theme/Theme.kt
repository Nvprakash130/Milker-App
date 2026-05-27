package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = SleekPrimary,
    onPrimary = Color.White,
    secondary = SleekSecondary,
    onSecondary = Color.White,
    tertiary = SleekTertiary,
    background = SleekBg,
    surface = Color.White,
    onBackground = SleekTextPrimary,
    onSurface = SleekTextPrimary,
    surfaceVariant = SleekContainerBg,
    onSurfaceVariant = SleekTextSecondary,
    outline = SleekBorder,
    primaryContainer = SleekAccentContainer,
    onPrimaryContainer = SleekOnAccentContainer,
    error = Color(0xFFBA1A1A)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFBAC3FF),
    onPrimary = Color(0xFF062378),
    secondary = Color(0xFF8CD0FF),
    onSecondary = Color(0xFF00344B),
    background = DarkBg,
    surface = DarkSurface,
    onBackground = DarkOnSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkBorder,
    primaryContainer = Color(0xFF254290),
    onPrimaryContainer = Color(0xFFDBE2F9),
    error = Color(0xFFFFB4AB)
)

@Composable
fun MyApplicationTheme(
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
