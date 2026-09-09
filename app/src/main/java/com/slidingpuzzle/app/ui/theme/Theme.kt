package com.slidingpuzzle.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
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
    secondary = Color(0xFF80CBC4),
    background = Color(0xFF171824),
    surface = Color(0xFF1D1F2E),
    surfaceVariant = Color(0xFF2A2D43),
    onSurface = Color(0xFFE8E6EE),
    outline = Color(0xFF4B4F6A),
)

@Composable
fun SlidingPuzzleTheme(
    content: @Composable () -> Unit,
) {
    val colorScheme = PuzzleDark
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
