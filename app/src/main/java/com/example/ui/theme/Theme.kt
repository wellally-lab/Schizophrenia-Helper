package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = CelestialPrimary,
    onPrimary = OnCelestialPrimary,
    primaryContainer = CelestialPrimaryContainer,
    background = CloudBg,
    surface = CleanWhite,
    onBackground = TextDarkCharcoal,
    onSurface = TextDarkCharcoal,
    error = RoseWarning,
    errorContainer = RoseWarningContainer,
    outline = TextLilacGrey
)

private val DarkColorScheme = darkColorScheme(
    primary = CelestialPrimary,
    onPrimary = OnCelestialPrimary,
    background = CloudBg, // Keep consistent light-therapeutic look even in dark mode if desired, or support soft slate
    surface = CleanWhite,
    onBackground = TextDarkCharcoal,
    onSurface = TextDarkCharcoal
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // We enforce our therapeutic color scheme consistently to avoid screen-jitter or dynamic wallpaper triggers
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    // For schizophrenia patients, maintaining a consistent, predictable, soothing theme is a primary therapeutic requirement
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
