package com.example.expenseplanner_tracker.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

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
    background = PremiumBackground,
    surface = PremiumSurface,
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = PremiumSurface,
    onSurfaceVariant = Color.White
)

@Composable
fun ExpensePlannerTrackerTheme(
    darkTheme: Boolean = true, // Force dark theme by default to match mockup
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