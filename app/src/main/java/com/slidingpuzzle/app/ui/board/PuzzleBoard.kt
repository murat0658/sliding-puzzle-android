package com.slidingpuzzle.app.ui.board

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.slidingpuzzle.app.R
import com.slidingpuzzle.app.presentation.PuzzleUiState

@Composable
fun PuzzleBoard(
    state: PuzzleUiState,
    galleryImage: ImageBitmap?,
    onTileClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gs = state.gridSize
    val cells = gs * gs
    val empty = cells - 1

    // Cache picture resolution at board level (not per tile).
    val builtinPainter: Painter? = if (galleryImage == null) {
        when (state.themeIndex) {
            0 -> painterResource(id = R.drawable.puzzle_cappadocia)
            1 -> painterResource(id = R.drawable.puzzle_machu_picchu)
            2 -> painterResource(id = R.drawable.puzzle_einstein)
            else -> null
        }
    } else null
    val proceduralThemeIndex = state.themeIndex - 3

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        color = MaterialTheme.colorScheme.surface,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
        ) {
            val gap = 10.dp
            val tile = (maxWidth - gap * (gs - 1)) / gs
            Column(
                verticalArrangement = Arrangement.spacedBy(gap),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                for (r in 0 until gs) {
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        for (c in 0 until gs) {
                            val idx = r * gs + c
                            key(idx) {
                                val piece = if (idx < state.tiles.size) state.tiles[idx] else empty
                                if (piece == empty) {
                                    EmptyTile(modifier = Modifier.size(tile))
                                } else {
                                    TileSegment(
                                        pieceIndex = piece,
                                        gridSize = gs,
                                        proceduralThemeIndex = proceduralThemeIndex,
                                        builtinPainter = builtinPainter,
                                        galleryImage = galleryImage,
                                        modifier = Modifier
                                            .size(tile)
                                            .clickable { onTileClick(idx) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
