package com.slidingpuzzle.app.ui.board

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.slidingpuzzle.app.ui.artwork.drawPuzzleArtwork

@Composable
fun EmptyTile(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(12.dp),
            ),
    )
}

@Composable
fun TileSegment(
    pieceIndex: Int,
    gridSize: Int,
    proceduralThemeIndex: Int,
    builtinPainter: Painter?,
    galleryImage: ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    val row = pieceIndex / gridSize
    val col = pieceIndex % gridSize
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.5.dp,
                color = Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape(12.dp),
            ),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val gs = gridSize.toFloat().coerceAtLeast(1f)
            val fullSize = Size(size.width * gs, size.height * gs)
            val fullIntSize = IntSize(fullSize.width.toInt().coerceAtLeast(1), fullSize.height.toInt().coerceAtLeast(1))
            val tx = -col * size.width
            val ty = -row * size.height
            withTransform({ translate(tx, ty) }) {
                if (galleryImage != null) {
                    drawImage(image = galleryImage, dstSize = fullIntSize)
                } else if (builtinPainter != null) {
                    with(builtinPainter) { draw(size = fullSize) }
                } else {
                    // procedural artwork: draw in a scaled coordinate space then offset viewport
                    val ptx = -col * (size.width / gs)
                    val pty = -row * (size.height / gs)
                    withTransform({ scale(gs, gs); translate(ptx, pty) }) {
                        drawPuzzleArtwork(proceduralThemeIndex)
                    }
                }
            }
        }
    }
}
