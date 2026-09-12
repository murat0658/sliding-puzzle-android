package com.slidingpuzzle.app.game

import kotlin.random.Random

/**
 * Classic n×n sliding puzzle. Tile values are 0..[size]-1; [emptyValue] = size-1.
 * Solved when tiles[i] == i for all i.
 */
class PuzzleEngine(val gridSize: Int) {
    val size: Int = gridSize * gridSize
    val emptyValue: Int = size - 1
    private val neighborTable: Array<IntArray> = precomputeNeighbors(gridSize)

    var tiles: IntArray = IntArray(size) { it }
        private set

    fun copyState(): IntArray = tiles.copyOf()

    fun loadState(state: IntArray) {
        require(state.size == size) { "Invalid state length" }
        tiles = state.copyOf()
    }

    fun isSolved(): Boolean {
        for (i in tiles.indices) {
            if (tiles[i] != i) return false
        }
        return true
    }

    /** Count of tiles (excluding blank) sitting in their solved slot. */
    fun correctlyPlacedCount(): Int {
        var n = 0
        for (i in tiles.indices) {
            val v = tiles[i]
            if (v != emptyValue && v == i) n++
        }
        return n
    }

    fun emptyIndex(): Int = tiles.indexOf(emptyValue)

    fun tryMove(atIndex: Int): Boolean {
        if (atIndex !in tiles.indices) return false
        if (tiles[atIndex] == emptyValue) return false
        val e = emptyIndex()
        if (!isAdjacent(atIndex, e)) return false
        swap(atIndex, e)
        return true
    }

    /**
     * Guaranteed solvable: random walk from solved state.
     */
    fun shuffle(randomMoves: Int = gridSize * gridSize * 80, rng: Random = Random.Default) {
        tiles = IntArray(size) { it }
        var last = -1
        repeat(randomMoves.coerceAtLeast(gridSize * gridSize)) {
            val e = emptyIndex()
            val ns = neighborTable[e]
            // pick a neighbor, avoiding immediate backtracking when possible
            var pick = ns[rng.nextInt(ns.size)]
            if (ns.size > 1 && pick == last) {
                pick = ns[rng.nextInt(ns.size)]
            }
            swap(e, pick)
            last = e
        }
        // Extra safety: never allow an unsolvable state to escape.
        if (isSolved() || !isSolvable(tiles)) shuffle(randomMoves, rng)
    }

    /**
     * Solvability for n×n sliding puzzles.
     * We treat [emptyValue] as the blank and ignore it in inversion count.
     */
    private fun isSolvable(state: IntArray): Boolean {
        val inv = inversionCount(state)
        return if (gridSize % 2 == 1) {
            // odd grid: solvable iff inversions even
            inv % 2 == 0
        } else {
            // even grid: solvable depends on blank row from bottom (1-indexed)
            val blankIndex = state.indexOf(emptyValue)
            val blankRowFromTop = blankIndex / gridSize // 0-based
            val blankRowFromBottom = gridSize - blankRowFromTop // 1-based
            if (blankRowFromBottom % 2 == 0) inv % 2 == 1 else inv % 2 == 0
        }
    }

    private fun inversionCount(state: IntArray): Int {
        var inv = 0
        for (i in 0 until state.size) {
            val a = state[i]
            if (a == emptyValue) continue
            for (j in i + 1 until state.size) {
                val b = state[j]
                if (b == emptyValue) continue
                if (a > b) inv++
            }
        }
        return inv
    }

    private fun precomputeNeighbors(gs: Int): Array<IntArray> {
        val s = gs * gs
        return Array(s) { idx ->
            val r = idx / gs
            val c = idx % gs
            val tmp = IntArray(4)
            var n = 0
            if (r > 0) tmp[n++] = idx - gs
            if (r < gs - 1) tmp[n++] = idx + gs
            if (c > 0) tmp[n++] = idx - 1
            if (c < gs - 1) tmp[n++] = idx + 1
            tmp.copyOf(n)
        }
    }

    private fun isAdjacent(a: Int, b: Int): Boolean {
        val ar = a / gridSize
        val ac = a % gridSize
        val br = b / gridSize
        val bc = b % gridSize
        return (kotlin.math.abs(ar - br) + kotlin.math.abs(ac - bc)) == 1
    }

    private fun swap(i: Int, j: Int) {
        val t = tiles[i]
        tiles[i] = tiles[j]
        tiles[j] = t
    }
}
