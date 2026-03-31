package com.slidingpuzzle.app.game

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Rewards fewer moves and faster completion; 4×4 pays more than 3×3 for the same efficiency.
 */
object ScoreCalculator {

    fun compute(
        gridSize: Int,
        moves: Int,
        elapsedSeconds: Long,
    ): Int {
        val gs = gridSize.coerceAtLeast(3)
        val difficultyWeight = when (gs) {
            3 -> 1.0
            4 -> 1.65
            else -> 1.0 + (gs - 3) * 0.35
        }
        val base = 12_000.0 * difficultyWeight
        val moveDamp = 1.0 + (moves / (gs * 6.0))
        val timeDamp = 1.0 + (elapsedSeconds / (if (gs <= 3) 45.0 else 90.0))
        val raw = base / moveDamp / timeDamp
        return max(0, raw.roundToInt())
    }

    /**
     * 1–3 stars from how tight the solve is vs a soft reference (not true optimal).
     */
    fun stars(gridSize: Int, moves: Int, elapsedSeconds: Long): Int {
        val gs = gridSize
        val refMoves = gs * gs * 3
        val refTime = if (gs <= 3) 120L else 240L
        val moveScore = (refMoves.toDouble() / moves.coerceAtLeast(1)).coerceIn(0.0, 1.2)
        val timeScore = (refTime.toDouble() / elapsedSeconds.coerceAtLeast(1)).coerceIn(0.0, 1.2)
        val blend = (moveScore * 0.55 + timeScore * 0.45).coerceIn(0.0, 1.0)
        return when {
            blend >= 0.72 -> 3
            blend >= 0.42 -> 2
            else -> 1
        }
    }
}
