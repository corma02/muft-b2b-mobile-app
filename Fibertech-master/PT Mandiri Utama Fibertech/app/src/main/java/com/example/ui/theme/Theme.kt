package com.example.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = FiberNavyPrimary,
    onPrimary = Color.White,
    primaryContainer = FiberCyanLight,
    onPrimaryContainer = FiberNavyDark,
    secondary = FiberTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB2EBF2),
    onSecondaryContainer = Color(0xFF004D40),
    tertiary = FiberAmber,
    onTertiary = Color.White,
    tertiaryContainer = FiberAmberLight,
    onTertiaryContainer = Color(0xFFE65100),
    background = SurfaceLight,
    onBackground = TextPrimary,
    surface = CardBackgroundLight,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF94A3B8),
    error = FiberRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = FiberCyan,
    onPrimary = FiberNavyDark,
    primaryContainer = FiberNavyPrimary,
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF4DD0E1),
    onSecondary = FiberNavyDark,
    background = FiberNavyDark,
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF13233C),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E3352),
    onSurfaceVariant = Color(0xFF94A3B8),
    tertiary = FiberAmber,
    error = Color(0xFFEF5350)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our brand colors for cohesive industrial look
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun FibertechTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MyApplicationTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

