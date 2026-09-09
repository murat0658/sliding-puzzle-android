package com.slidingpuzzle.app.ui.board

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slidingpuzzle.app.ui.artwork.drawPuzzleArtwork

private val TileCorner = RoundedCornerShape(8.dp)

@Composable
fun EmptyTile(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(TileCorner)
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
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                shape = TileCorner,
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
    showNumber: Boolean,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val row = pieceIndex / gridSize
    val col = pieceIndex % gridSize
    val borderColor = if (highlighted) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
    } else {
        Color.White.copy(alpha = 0.16f)
    }
    Box(
        modifier = modifier
            .clip(TileCorner)
            .border(
                width = if (highlighted) 2.dp else 1.dp,
                color = borderColor,
                shape = TileCorner,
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
                    val ptx = -col * (size.width / gs)
                    val pty = -row * (size.height / gs)
                    withTransform({ scale(gs, gs); translate(ptx, pty) }) {
                        drawPuzzleArtwork(proceduralThemeIndex)
                    }
                }
            }
        }
        if (showNumber) {
            Text(
                text = "${pieceIndex + 1}",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(3.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}
