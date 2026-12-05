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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slidingpuzzle.app.ui.artwork.drawPuzzleArtwork

internal val TileCorner = RoundedCornerShape(10.dp)

enum class HintDirection { Left, Right, Up, Down }

@Composable
internal fun hintBreath(): Float {
    val infinite = rememberInfiniteTransition(label = "hintBreath")
    val value by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hintBreathValue",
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

/** Soft destination marker — no icons, just a calm slot glow. */
@Composable
fun EmptyTile(
    modifier: Modifier = Modifier,
    hinted: Boolean = false,
) {
    val breath = if (hinted) hintBreath() else 0f
    val outline = MaterialTheme.colorScheme.outline
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .clip(TileCorner)
            .drawBehind {
                if (hinted) {
                    val glow = 0.12f + breath * 0.18f
                    drawRoundRect(
                        color = primary.copy(alpha = glow),
                        cornerRadius = CornerRadius(10.dp.toPx()),
                    )
                }
            }
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                    ),
                ),
            )
            .border(
                width = if (hinted) 1.5.dp else 1.dp,
                color = if (hinted) {
                    primary.copy(alpha = 0.35f + breath * 0.35f)
                } else {
                    outline.copy(alpha = 0.4f)
                },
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
    isHint: Boolean,
    isDragging: Boolean,
    modifier: Modifier = Modifier,
) {
    val row = pieceIndex / gridSize
    val col = pieceIndex % gridSize
    val breath = if (isHint) hintBreath() else 0f
    val glowColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .drawBehind {
                if (isHint) {
                    val pad = 3.dp.toPx() + breath * 2.dp.toPx()
                    val alpha = 0.22f + breath * 0.28f
                    drawRoundRect(
                        color = glowColor.copy(alpha = alpha * 0.55f),
                        topLeft = Offset(-pad, -pad),
                        size = Size(size.width + pad * 2, size.height + pad * 2),
                        cornerRadius = CornerRadius(12.dp.toPx()),
                    )
                    drawRoundRect(
                        color = glowColor.copy(alpha = alpha),
                        style = Stroke(width = 2.dp.toPx() + breath),
                        cornerRadius = CornerRadius(10.dp.toPx()),
                    )
                }
            }
            .clip(TileCorner)
            .border(
                width = when {
                    isDragging -> 2.dp
                    isHint -> 1.5.dp
                    else -> 1.dp
                },
                color = when {
                    isDragging -> Color.White.copy(alpha = 0.55f)
                    isHint -> glowColor.copy(alpha = 0.55f + breath * 0.35f)
                    else -> Color.White.copy(alpha = 0.14f)
                },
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
                    .padding(5.dp)
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}
