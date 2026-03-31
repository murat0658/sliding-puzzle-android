package com.slidingpuzzle.app.ui.artwork

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PuzzleArtwork(themeIndex: Int, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        drawPuzzleArtwork(themeIndex)
    }
}

fun DrawScope.drawPuzzleArtwork(themeIndex: Int) {
    val theme = themeIndex.mod(6)
    val w = size.width
    val h = size.height
    when (theme) {
        0 -> drawAurora(w, h)
        1 -> drawSunset(w, h)
        2 -> drawForest(w, h)
        3 -> drawOcean(w, h)
        4 -> drawEmber(w, h)
        else -> drawLilac(w, h)
    }
}

private fun DrawScope.drawAurora(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF0D1B2A),
            0.45f to Color(0xFF1B263B),
            0.72f to Color(0xFF415A77),
            1f to Color(0xFF778DA9),
        ),
        size = Size(w, h),
    )
    val cx = w * 0.35f
    val cy = h * 0.4f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF7C4DFF).copy(alpha = 0.85f), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.55f,
        ),
        radius = w * 0.55f,
        center = Offset(cx, cy),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.35f), Color.Transparent),
            center = Offset(w * 0.7f, h * 0.25f),
            radius = w * 0.4f,
        ),
        radius = w * 0.4f,
        center = Offset(w * 0.7f, h * 0.25f),
    )
}

private fun DrawScope.drawSunset(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFFFF6B35),
            0.35f to Color(0xFFFF8E53),
            0.65f to Color(0xFFFFB347),
            1f to Color(0xFF2D1B69),
        ),
        size = Size(w, h),
    )
    drawCircle(
        color = Color(0xFFFFD166).copy(alpha = 0.9f),
        radius = w * 0.12f,
        center = Offset(w * 0.5f, h * 0.38f),
    )
}

private fun DrawScope.drawForest(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF87CEEB),
            0.4f to Color(0xFF2D6A4F),
            1f to Color(0xFF1B4332),
        ),
        size = Size(w, h),
    )
    repeat(5) { i ->
        val x = w * (0.12f + i * 0.18f)
        val path = Path().apply {
            moveTo(x, h)
            lineTo(x + w * 0.06f, h * 0.45f)
            lineTo(x - w * 0.06f, h * 0.45f)
            close()
        }
        drawPath(path, Color(0xFF40916C))
    }
}

private fun DrawScope.drawOcean(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF023E8A),
            0.5f to Color(0xFF0077B6),
            1f to Color(0xFF48CAE4),
        ),
        size = Size(w, h),
    )
    var y = h * 0.55f
    repeat(4) {
        drawLine(
            color = Color.White.copy(alpha = 0.15f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 3f,
        )
        y += h * 0.08f
    }
}

private fun DrawScope.drawEmber(w: Float, h: Float) {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6B00), Color(0xFF370617)),
            center = Offset(w * 0.5f, h * 0.55f),
            radius = w * 0.9f,
        ),
        size = Size(w, h),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD60A).copy(alpha = 0.7f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.45f),
            radius = w * 0.25f,
        ),
        radius = w * 0.25f,
        center = Offset(w * 0.5f, h * 0.45f),
    )
}

private fun DrawScope.drawLilac(w: Float, h: Float) {
    val c1 = Color(0xFF5C4D7D)
    val c2 = Color(0xFFB8A9C9)
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(c1, c2, lerp(c1, c2, 0.5f)),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        ),
        size = Size(w, h),
    )
    val n = 8
    for (i in 0 until n) {
        val t = (i / n.toFloat()) * Math.PI.toFloat() * 2f
        val cx = w * (0.5f + 0.35f * cos(t.toDouble()).toFloat())
        val cy = h * (0.5f + 0.35f * sin(t.toDouble()).toFloat())
        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = w * 0.08f,
            center = Offset(cx, cy),
        )
    }
}
