package com.slidingpuzzle.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val PuzzleDark = darkColorScheme(
    primary = Color(0xFFB388FF),
    onPrimary = Color(0xFF1A0F2E),
    primaryContainer = Color(0xFF5A42A0),
    onPrimaryContainer = Color(0xFFEDE7FF),
    secondary = Color(0xFF80CBC4),
    onSecondary = Color(0xFF042F2C),
    tertiary = Color(0xFFFFB74D),
    onTertiary = Color(0xFF3A2200),
    background = Color(0xFF171824),
    surface = Color(0xFF1D1F2E),
    surfaceVariant = Color(0xFF2A2D43),
    onSurface = Color(0xFFE8E6EE),
    onBackground = Color(0xFFE8E6EE),
    outline = Color(0xFF4B4F6A),
)

private val PuzzleLight = lightColorScheme(
    primary = Color(0xFF5A42A0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE8DDFF),
    onPrimaryContainer = Color(0xFF1A0F2E),
    secondary = Color(0xFF2A9D8F),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFFC77800),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF6F4FA),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE7E2F0),
    onSurface = Color(0xFF1C1B21),
    onBackground = Color(0xFF1C1B21),
    outline = Color(0xFF7A758A),
)

@Composable
fun SlidingPuzzleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PuzzleDark else PuzzleLight
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
