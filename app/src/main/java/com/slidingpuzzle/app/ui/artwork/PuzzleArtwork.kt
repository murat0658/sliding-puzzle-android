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

/** [themeIndex] is the procedural index (0 = Aurora), not the global theme id. */
fun DrawScope.drawPuzzleArtwork(themeIndex: Int) {
    val w = size.width
    val h = size.height
    when (themeIndex.coerceAtLeast(0)) {
        0 -> drawAurora(w, h)
        1 -> drawSunset(w, h)
        2 -> drawForest(w, h)
        3 -> drawOcean(w, h)
        4 -> drawEmber(w, h)
        5 -> drawLilac(w, h)
        6 -> drawMeadow(w, h)
        7 -> drawCoral(w, h)
        8 -> drawMist(w, h)
        9 -> drawCanyon(w, h)
        else -> drawMidnight(w, h)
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

private fun DrawScope.drawMeadow(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFFA8DADC),
            0.4f to Color(0xFF457B9D),
            0.7f to Color(0xFF2A9D8F),
            1f to Color(0xFF264653),
        ),
        size = Size(w, h),
    )
    repeat(7) { i ->
        val x = w * (0.08f + i * 0.13f)
        drawCircle(
            color = Color(0xFFE9C46A).copy(alpha = 0.55f),
            radius = w * 0.035f,
            center = Offset(x, h * (0.62f + (i % 3) * 0.06f)),
        )
    }
}

private fun DrawScope.drawCoral(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFFFFCAD4),
            0.45f to Color(0xFFFF8FAB),
            1f to Color(0xFFFB6F92),
        ),
        size = Size(w, h),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFE5EC).copy(alpha = 0.9f), Color.Transparent),
            center = Offset(w * 0.3f, h * 0.35f),
            radius = w * 0.4f,
        ),
        radius = w * 0.4f,
        center = Offset(w * 0.3f, h * 0.35f),
    )
    drawCircle(
        color = Color(0xFFC9184A).copy(alpha = 0.35f),
        radius = w * 0.18f,
        center = Offset(w * 0.72f, h * 0.68f),
    )
}

private fun DrawScope.drawMist(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFFE8EEF2),
            0.5f to Color(0xFFB8C5D6),
            1f to Color(0xFF6B7C93),
        ),
        size = Size(w, h),
    )
    repeat(3) { i ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(w * (0.25f + i * 0.25f), h * (0.4f + i * 0.08f)),
                radius = w * 0.35f,
            ),
            radius = w * 0.35f,
            center = Offset(w * (0.25f + i * 0.25f), h * (0.4f + i * 0.08f)),
        )
    }
}

private fun DrawScope.drawCanyon(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFFF4A261),
            0.35f to Color(0xFFE76F51),
            0.7f to Color(0xFF9C6644),
            1f to Color(0xFF6D4C41),
        ),
        size = Size(w, h),
    )
    val ridge = Path().apply {
        moveTo(0f, h * 0.55f)
        lineTo(w * 0.25f, h * 0.4f)
        lineTo(w * 0.5f, h * 0.58f)
        lineTo(w * 0.75f, h * 0.38f)
        lineTo(w, h * 0.52f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(ridge, Color(0xFF8D6E63).copy(alpha = 0.55f))
}

private fun DrawScope.drawMidnight(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF0B1026),
            0.55f to Color(0xFF1B2545),
            1f to Color(0xFF3D405B),
        ),
        size = Size(w, h),
    )
    val stars = listOf(
        0.15f to 0.18f,
        0.32f to 0.12f,
        0.55f to 0.22f,
        0.72f to 0.15f,
        0.88f to 0.28f,
        0.42f to 0.35f,
        0.65f to 0.4f,
    )
    stars.forEach { (sx, sy) ->
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = w * 0.012f,
            center = Offset(w * sx, h * sy),
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFE0E1DD).copy(alpha = 0.85f), Color.Transparent),
            center = Offset(w * 0.78f, h * 0.2f),
            radius = w * 0.18f,
        ),
        radius = w * 0.18f,
        center = Offset(w * 0.78f, h * 0.2f),
    )
}
