package com.slidingpuzzle.app.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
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
import com.slidingpuzzle.app.presentation.PuzzleThemes
import com.slidingpuzzle.app.presentation.PuzzleUiState
import kotlin.math.abs
import kotlin.math.roundToInt

private const val TileSlideMs = 175
private const val CommitFraction = 0.28f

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
        PuzzleThemes.drawableRes(state.themeIndex)?.let { painterResource(id = it) }
    } else {
        null
    }
    val proceduralThemeIndex = PuzzleThemes.proceduralIndex(state.themeIndex)
    val haptics = LocalHapticFeedback.current

    val nearGlow by animateFloatAsState(
        targetValue = if (state.nearComplete && !state.gameWon) 1f else 0f,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "nearGlow",
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        shadowElevation = (6 + nearGlow * 6).dp,
        color = MaterialTheme.colorScheme.surface,
        border = if (nearGlow > 0.01f) {
            BorderStroke(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f + nearGlow * 0.35f),
            )
        } else {
            null
        },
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
            val swipeMinPx = with(density) { 18.dp.toPx() }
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
            val latestTiles by rememberUpdatedState(state.tiles)

            var dragPiece by remember { mutableIntStateOf(-1) }
            var dragDx by remember { mutableFloatStateOf(0f) }
            var dragDy by remember { mutableFloatStateOf(0f) }

            fun clearDrag() {
                dragPiece = -1
                dragDx = 0f
                dragDy = 0f
            }

            fun tryMoveAt(index: Int): Boolean {
                val emptyNow = latestEmptyIndex
                if (latestLocked) return false
                if (index !in 0 until gs * gs) return false
                if (!areAdjacent(index, emptyNow, gs)) return false
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                latestOnTileClick(index)
                return true
            }

            fun axisClamp(from: Int, emptyNow: Int, dx: Float, dy: Float): Offset {
                val fromRow = from / gs
                val fromCol = from % gs
                val emptyRow = emptyNow / gs
                val emptyCol = emptyNow % gs
                return when {
                    fromRow == emptyRow && fromCol < emptyCol ->
                        Offset(dx.coerceIn(0f, stridePx), 0f)
                    fromRow == emptyRow && fromCol > emptyCol ->
                        Offset(dx.coerceIn(-stridePx, 0f), 0f)
                    fromCol == emptyCol && fromRow < emptyRow ->
                        Offset(0f, dy.coerceIn(0f, stridePx))
                    fromCol == emptyCol && fromRow > emptyRow ->
                        Offset(0f, dy.coerceIn(-stridePx, 0f))
                    else -> Offset.Zero
                }
            }

            fun cellAt(x: Float, y: Float): Int {
                val col = (x / stridePx).toInt().coerceIn(0, gs - 1)
                val row = (y / stridePx).toInt().coerceIn(0, gs - 1)
                return row * gs + col
            }

            val hintIndex = state.hintMoveIndex.takeIf {
                !locked && state.showMoveHints && it != null
            }

            Box(
                modifier = Modifier
                    .size(boardSide)
                    .pointerInput(gs, stridePx, swipeMinPx, empty) {
                        awaitEachGesture {
                            if (latestLocked) return@awaitEachGesture
                            val emptyNow = latestEmptyIndex
                            val tilesNow = latestTiles
                            val down = awaitFirstDown()
                            val downIndex = cellAt(down.position.x, down.position.y)
                            val downPiece = tilesNow.getOrNull(downIndex)?.takeIf { it != empty }
                            val canDragFromTile = downPiece != null && areAdjacent(downIndex, emptyNow, gs)
                            val canDragFromEmpty = downIndex == emptyNow

                            var total = Offset.Zero
                            var dragged = false
                            val slop = maxOf(viewConfiguration.touchSlop, swipeMinPx * 0.55f)

                            if (canDragFromTile && downPiece != null) {
                                dragPiece = downPiece
                                dragDx = 0f
                                dragDy = 0f
                            }

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: break
                                if (change.changedToUpIgnoreConsumed()) {
                                    val movedFar = total.getDistance() > slop || dragged
                                    if (canDragFromTile && downPiece != null) {
                                        val clamped = axisClamp(downIndex, emptyNow, dragDx, dragDy)
                                        val commit = abs(clamped.x) >= stridePx * CommitFraction ||
                                            abs(clamped.y) >= stridePx * CommitFraction
                                        clearDrag()
                                        if (commit || (!movedFar && !dragged)) {
                                            tryMoveAt(downIndex)
                                        }
                                    } else if (canDragFromEmpty && movedFar) {
                                        val intended = when {
                                            abs(total.x) > abs(total.y) && total.x > 0 ->
                                                (emptyNow - 1).takeIf { emptyNow % gs != 0 }
                                            abs(total.x) > abs(total.y) && total.x < 0 ->
                                                (emptyNow + 1).takeIf { emptyNow % gs != gs - 1 }
                                            total.y > 0 ->
                                                (emptyNow - gs).takeIf { emptyNow >= gs }
                                            else ->
                                                (emptyNow + gs).takeIf { emptyNow < gs * (gs - 1) }
                                        }
                                        if (intended != null) tryMoveAt(intended)
                                    } else if (!movedFar && !canDragFromEmpty) {
                                        tryMoveAt(downIndex)
                                    } else {
                                        clearDrag()
                                    }
                                    break
                                }
                                if (change.pressed) {
                                    total += change.positionChange()
                                    if (total.getDistance() > slop) dragged = true
                                    if (canDragFromTile && downPiece != null) {
                                        val clamped = axisClamp(downIndex, emptyNow, total.x, total.y)
                                        dragDx = clamped.x
                                        dragDy = clamped.y
                                    }
                                    change.consume()
                                } else {
                                    clearDrag()
                                    break
                                }
                            }
                        }
                    },
            ) {
                val emptyRow = emptyIndex / gs
                val emptyCol = emptyIndex % gs
                EmptyTile(
                    hinted = hintIndex != null,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (emptyCol * stridePx).roundToInt(),
                                y = (emptyRow * stridePx).roundToInt(),
                            )
                        }
                        .size(tile),
                )

                val slideSpec = tween<Float>(
                    durationMillis = TileSlideMs,
                    easing = FastOutSlowInEasing,
                )
                val breath = if (hintIndex != null) hintBreath() else 0f

                for (piece in 0 until empty) {
                    key(piece) {
                        val index = pieceSlots[piece]
                        if (index >= 0) {
                            val row = index / gs
                            val col = index % gs
                            val targetX = col * stridePx
                            val targetY = row * stridePx
                            val x by animateFloatAsState(targetX, slideSpec, label = "tileX$piece")
                            val y by animateFloatAsState(targetY, slideSpec, label = "tileY$piece")

                            val isHint = hintIndex != null && index == hintIndex
                            val isDragging = dragPiece == piece
                            val dir = if (isHint) hintDirection(index, emptyIndex, gs) else null

                            val nudgePx = if (isHint && !isDragging && dir != null) {
                                (4.dp.value * density.density) * (0.35f + breath * 0.65f)
                            } else {
                                0f
                            }
                            val nudgeX = when (dir) {
                                HintDirection.Left -> -nudgePx
                                HintDirection.Right -> nudgePx
                                else -> 0f
                            }
                            val nudgeY = when (dir) {
                                HintDirection.Up -> -nudgePx
                                HintDirection.Down -> nudgePx
                                else -> 0f
                            }

                            val dragOffX = if (isDragging) dragDx else 0f
                            val dragOffY = if (isDragging) dragDy else 0f

                            val lift by animateFloatAsState(
                                targetValue = if (isDragging) 1f else 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                                label = "lift$piece",
                            )

                            val settle = remember { Animatable(1f) }
                            val firstSlot = remember { booleanArrayOf(true) }
                            LaunchedEffect(index) {
                                if (firstSlot[0]) {
                                    firstSlot[0] = false
                                    return@LaunchedEffect
                                }
                                settle.snapTo(1.035f)
                                settle.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = 0.68f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }

                            TileSegment(
                                pieceIndex = piece,
                                gridSize = gs,
                                proceduralThemeIndex = proceduralThemeIndex,
                                builtinPainter = builtinPainter,
                                galleryImage = galleryImage,
                                showNumber = state.showTileNumbers,
                                isHint = isHint,
                                isDragging = isDragging,
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            x = (x + nudgeX + dragOffX).roundToInt(),
                                            y = (y + nudgeY + dragOffY).roundToInt(),
                                        )
                                    }
                                    .size(tile)
                                    .graphicsLayer {
                                        val s = settle.value * (1f + lift * 0.045f)
                                        scaleX = s
                                        scaleY = s
                                        shadowElevation = lift * 12.dp.toPx()
                                        translationZ = lift * 8f
                                    }
                                    .semantics {
                                        contentDescription = when {
                                            isHint -> "Tile ${piece + 1}, suggested next move"
                                            areAdjacent(index, emptyIndex, gs) && !locked ->
                                                "Tile ${piece + 1}, can slide"
                                            else -> "Tile ${piece + 1}"
                                        }
                                        if (!locked && areAdjacent(index, emptyIndex, gs)) {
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
