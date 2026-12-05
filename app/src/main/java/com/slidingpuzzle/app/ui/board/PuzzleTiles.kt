package com.slidingpuzzle.app.ui.board

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slidingpuzzle.app.ui.artwork.drawPuzzleArtwork

private val TileCorner = RoundedCornerShape(8.dp)

enum class HintDirection { Left, Right, Up, Down }

@Composable
private fun hintPulseAlpha(): Float {
    val infinite = rememberInfiniteTransition(label = "hintPulse")
    val value by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hintAlpha",
    )
    return value
}

internal fun hintDirection(fromIndex: Int, emptyIndex: Int, gridSize: Int): HintDirection? {
    return when {
        emptyIndex == fromIndex - 1 && fromIndex % gridSize != 0 -> HintDirection.Left
        emptyIndex == fromIndex + 1 && fromIndex % gridSize != gridSize - 1 -> HintDirection.Right
        emptyIndex == fromIndex - gridSize -> HintDirection.Up
        emptyIndex == fromIndex + gridSize -> HintDirection.Down
        else -> null
    }
}

@Composable
fun EmptyTile(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(TileCorner)
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                    ),
                ),
            )
            .border(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                shape = TileCorner,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    shape = CircleShape,
                ),
        )
    }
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
    isHint: Boolean,
    hintDirection: HintDirection?,
    modifier: Modifier = Modifier,
) {
    val row = pieceIndex / gridSize
    val col = pieceIndex % gridSize
    val pulse = if (isHint) hintPulseAlpha() else 1f
    val borderColor = when {
        isHint -> MaterialTheme.colorScheme.primary.copy(alpha = pulse)
        highlighted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        else -> Color.White.copy(alpha = 0.16f)
    }
    Box(
        modifier = modifier
            .clip(TileCorner)
            .border(
                width = if (isHint) 3.dp else if (highlighted) 2.dp else 1.dp,
                color = borderColor,
                shape = TileCorner,
            )
            .drawWithCache {
                val gs = gridSize.toFloat().coerceAtLeast(1f)
                val fullSize = Size(size.width * gs, size.height * gs)
                val fullIntSize = IntSize(
                    fullSize.width.toInt().coerceAtLeast(1),
                    fullSize.height.toInt().coerceAtLeast(1),
                )
                val tx = -col * size.width
                val ty = -row * size.height
                onDrawBehind {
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
            },
    ) {
        if (showNumber) {
            Text(
                text = "${pieceIndex + 1}",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        if (isHint && hintDirection != null) {
            val (alignment, icon) = when (hintDirection) {
                HintDirection.Left -> Alignment.CenterStart to Icons.Rounded.KeyboardArrowLeft
                HintDirection.Right -> Alignment.CenterEnd to Icons.Rounded.KeyboardArrowRight
                HintDirection.Up -> Alignment.TopCenter to Icons.Rounded.KeyboardArrowUp
                HintDirection.Down -> Alignment.BottomCenter to Icons.Rounded.KeyboardArrowDown
            }
            Box(
                modifier = Modifier
                    .align(alignment)
                    .padding(4.dp)
                    .size(22.dp)
                    .background(Color.Black.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
