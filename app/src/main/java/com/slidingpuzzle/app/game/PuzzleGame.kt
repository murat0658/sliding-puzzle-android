package com.slidingpuzzle.app.game

/**
 * Facade around [PuzzleEngine] so presentation code depends on this type, not raw arrays.
 */
class PuzzleGame {

    private var engine = PuzzleEngine(3)

    val gridSize: Int get() = engine.gridSize

    fun reset(gridSize: Int, difficulty: Int = 1, seed: Long? = null) {
        engine = PuzzleEngine(gridSize)
        // 4×4 becomes extremely hard if we random-walk too far from solved.
        // Keep it solvable by design (random walk), but with a reasonable distance
        // so the auto-solver and humans can finish without waiting minutes.
        val d = difficulty.coerceIn(0, 2)
        val moves = when (gridSize) {
            3 -> when (d) {
                0 -> 160
                1 -> 420
                else -> 900
            }
            4 -> when (d) {
                0 -> 60
                1 -> 140
                else -> 320
            }
            else -> gridSize * gridSize * 40
        }
        val rng = seed?.let { kotlin.random.Random(it) } ?: kotlin.random.Random.Default
        engine.shuffle(randomMoves = moves, rng = rng)
    }

    fun tryMove(index: Int): Boolean = engine.tryMove(index)

    fun emptyIndex(): Int = engine.emptyIndex()

    fun tilesSnapshot(): List<Int> = engine.tiles.toList()

    fun copyState(): IntArray = engine.copyState()

    fun restore(gridSize: Int, state: IntArray) {
        engine = PuzzleEngine(gridSize)
        engine.loadState(state)
    }

    fun loadState(state: IntArray) {
        engine.loadState(state)
    }

    fun isSolved(): Boolean = engine.isSolved()

    fun correctlyPlacedCount(): Int = engine.correctlyPlacedCount()
}
