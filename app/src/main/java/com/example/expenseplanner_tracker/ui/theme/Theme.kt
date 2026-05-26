package com.example.expenseplanner_tracker.ui.theme


import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PremiumPrimary,
    secondary = PremiumPrimaryDark,
    tertiary = PremiumCardGradStart,
    background = PremiumBackground,
    surface = PremiumSurface,
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = PremiumSurface,
    onSurfaceVariant = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = PremiumPrimary,
    secondary = PremiumPrimaryDark,
    tertiary = PremiumCardGradStart,
    background = LightBackground,
    surface = LightSurface,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant
)

@Composable
fun ExpensePlannerTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable dynamic colors to keep designed aesthetics
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}