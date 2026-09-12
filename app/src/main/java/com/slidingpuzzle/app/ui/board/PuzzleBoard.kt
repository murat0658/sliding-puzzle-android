package com.slidingpuzzle.app.ui.board

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.offset
import com.slidingpuzzle.app.R
import com.slidingpuzzle.app.presentation.PuzzleThemes
import com.slidingpuzzle.app.presentation.PuzzleUiState
import kotlin.math.abs
import kotlin.math.roundToInt
private const val TileSlideMs = 95

internal fun areAdjacent(a: Int, b: Int, gridSize: Int): Boolean {
    if (a < 0 || b < 0) return false
    val ar = a / gridSize
    val ac = a % gridSize
    val br = b / gridSize
    val bc = b % gridSize
    return (ar == br && abs(ac - bc) == 1) || (ac == bc && abs(ar - br) == 1)
}

@Composable
fun PuzzleBoard(
    state: PuzzleUiState,
    galleryImage: ImageBitmap?,
    onTileClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gs = state.gridSize
    val empty = gs * gs - 1

    val builtinPainter: Painter? = if (galleryImage == null) {
        when (state.themeIndex) {
            0 -> painterResource(id = R.drawable.puzzle_cappadocia)
            1 -> painterResource(id = R.drawable.puzzle_machu_picchu)
            2 -> painterResource(id = R.drawable.puzzle_einstein)
            else -> null
        }
    } else null
    val proceduralThemeIndex = PuzzleThemes.proceduralIndex(state.themeIndex)
    val haptics = LocalHapticFeedback.current
    val nearTransition = rememberInfiniteTransition(label = "nearComplete")
    val nearPulseRaw by nearTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "nearAlpha",
    )
    val nearPulse = if (state.nearComplete && !state.gameWon) nearPulseRaw else 0f

    Surface(
        modifier = if (nearPulse > 0f) {
            modifier.border(
                width = 3.dp,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = nearPulse),
                shape = RoundedCornerShape(16.dp),
            )
        } else {
            modifier
        },
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        shadowElevation = if (nearPulse > 0f) 10.dp else 6.dp,
        color = MaterialTheme.colorScheme.surface,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
        ) {
            val gap = 3.dp
            val tile = (maxWidth - gap * (gs - 1)) / gs
            val boardSide = tile * gs + gap * (gs - 1)
            val emptyIndex = state.tiles.indexOf(empty).takeIf { it >= 0 } ?: empty
            val density = LocalDensity.current
            val stridePx = with(density) { (tile + gap).toPx() }
            val swipeMinPx = with(density) { 28.dp.toPx() }
            val locked = state.inputLocked
            val pieceSlots = remember(state.tiles, empty) {
                IntArray(empty) { -1 }.also { slots ->
                    state.tiles.forEachIndexed { slot, piece ->
                        if (piece in 0 until empty) slots[piece] = slot
                    }
                }
            }
            val latestEmptyIndex by rememberUpdatedState(emptyIndex)
            val latestLocked by rememberUpdatedState(locked)
            val latestOnTileClick by rememberUpdatedState(onTileClick)

            fun tryMoveAt(index: Int): Boolean {
                val emptyNow = latestEmptyIndex
                if (latestLocked) return false
                if (index !in 0 until gs * gs) return false
                if (!areAdjacent(index, emptyNow, gs)) return false
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                latestOnTileClick(index)
                return true
            }

            fun swipeTileIndex(dx: Float, dy: Float, emptyNow: Int): Int? {
                return when {
                    abs(dx) > abs(dy) && dx > 0 ->
                        (emptyNow - 1).takeIf { emptyNow % gs != 0 }
                    abs(dx) > abs(dy) && dx < 0 ->
                        (emptyNow + 1).takeIf { emptyNow % gs != gs - 1 }
                    dy > 0 ->
                        (emptyNow - gs).takeIf { emptyNow >= gs }
                    else ->
                        (emptyNow + gs).takeIf { emptyNow < gs * (gs - 1) }
                }
            }

            fun cellAt(x: Float, y: Float): Int {
                val col = (x / stridePx).toInt().coerceIn(0, gs - 1)
                val row = (y / stridePx).toInt().coerceIn(0, gs - 1)
                return row * gs + col
            }

            Box(
                modifier = Modifier
                    .size(boardSide)
                    .pointerInput(gs, stridePx, swipeMinPx) {
                        awaitEachGesture {
                            if (latestLocked) return@awaitEachGesture
                            val emptyNow = latestEmptyIndex
                            val down = awaitFirstDown()
                            val downIndex = cellAt(down.position.x, down.position.y)
                            var total = Offset.Zero
                            var dragged = false
                            val slop = maxOf(viewConfiguration.touchSlop * 2f, swipeMinPx)
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: break
                                if (change.changedToUpIgnoreConsumed()) {
                                    if (dragged) {
                                        val intended = swipeTileIndex(total.x, total.y, emptyNow)
                                        if (intended != null && (downIndex == intended || downIndex == emptyNow)) {
                                            tryMoveAt(intended)
                                        }
                                    } else {
                                        tryMoveAt(downIndex)
                                    }
                                    break
                                }
                                if (change.pressed) {
                                    total += change.positionChange()
                                    if (total.getDistance() > slop) dragged = true
                                    change.consume()
                                } else {
                                    break
                                }
                            }
                        }
                    },
            ) {
                val emptyRow = emptyIndex / gs
                val emptyCol = emptyIndex % gs
                EmptyTile(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (emptyCol * stridePx).roundToInt(),
                                y = (emptyRow * stridePx).roundToInt(),
                            )
                        }
                        .size(tile),
                )

                val anim = tween<Float>(
                    durationMillis = TileSlideMs,
                    easing = FastOutSlowInEasing,
                )
                for (piece in 0 until empty) {
                    key(piece) {
                        val index = pieceSlots[piece]
                        if (index >= 0) {
                            val row = index / gs
                            val col = index % gs
                            val targetX = col * stridePx
                            val targetY = row * stridePx
                            val x by animateFloatAsState(targetX, anim, label = "tileX$piece")
                            val y by animateFloatAsState(targetY, anim, label = "tileY$piece")
                            val movable = !locked && areAdjacent(index, emptyIndex, gs)
                            val isHint = !locked &&
                                state.showMoveHints &&
                                state.hintMoveIndex != null &&
                                index == state.hintMoveIndex
                            TileSegment(
                                pieceIndex = piece,
                                gridSize = gs,
                                proceduralThemeIndex = proceduralThemeIndex,
                                builtinPainter = builtinPainter,
                                galleryImage = galleryImage,
                                showNumber = state.showTileNumbers,
                                highlighted = movable && !isHint,
                                isHint = isHint,
                                hintDirection = if (isHint) hintDirection(index, emptyIndex, gs) else null,
                                modifier = Modifier
                                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                                    .size(tile)
                                    .semantics {
                                        contentDescription = when {
                                            isHint -> "Tile ${piece + 1}, suggested next move"
                                            movable -> "Tile ${piece + 1}, can slide"
                                            else -> "Tile ${piece + 1}"
                                        }
                                        if (movable) {
                                            onClick(label = if (isHint) "Slide suggested tile" else "Slide") {
                                                tryMoveAt(index)
                                                true
                                            }
                                        }
                                    },
                            )
                        }
                    }
                }
            }
        }
    }
}
