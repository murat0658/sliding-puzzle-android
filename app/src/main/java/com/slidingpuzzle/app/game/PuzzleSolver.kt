package com.slidingpuzzle.app.game

import kotlin.collections.ArrayDeque
import kotlin.math.abs

/**
 * Optimal (BFS) for 3×3, A* with Manhattan heuristic for 4×4.
 * Returns tile indices to "click" (same as [PuzzleEngine.tryMove]).
 */
object PuzzleSolver {

    /**
     * Returns a list of indices to "click" (same as [PuzzleEngine.tryMove]).
     *
     * For 4×4 this uses IDA* (Manhattan) so it can run a long time without
     * blowing up memory. It will only return null if [shouldAbort] becomes true.
     */
    fun solve(
        initial: IntArray,
        gridSize: Int,
        shouldAbort: () -> Boolean = { false },
        onExpanded: (Long) -> Unit = {},
    ): List<Int>? {
        require(initial.size == gridSize * gridSize)
        if (initial.indices.all { initial[it] == it }) return emptyList()
        return when (gridSize) {
            3 -> bfs(initial, gridSize, shouldAbort, onExpanded)
            4 -> idaStar4(start = initial, shouldAbort = shouldAbort, onExpanded = onExpanded)
            else -> null
        }
    }

    /**
     * Next tile index to tap. 3×3 uses an optimal path; 4×4 uses a short lookahead
     * so hints stay instant while the player is moving.
     */
    fun hintMove(
        initial: IntArray,
        gridSize: Int,
        previousClick: Int? = null,
        shouldAbort: () -> Boolean = { false },
    ): Int? {
        require(initial.size == gridSize * gridSize)
        if (isSolved(initial)) return null
        if (gridSize == 3) {
            val path = bfs(initial, gridSize, shouldAbort) { }
            if (shouldAbort()) return null
            if (path != null) return path.firstOrNull()
        }
        return lookaheadHint(initial, gridSize, previousClick, shouldAbort)
    }

    private fun lookaheadHint(
        start: IntArray,
        gs: Int,
        previousClick: Int?,
        shouldAbort: () -> Boolean,
        maxDepth: Int = 8,
    ): Int? {
        val empty = gs * gs - 1
        val tiles = start.copyOf()
        val blank = tiles.indexOf(empty)
        val options = neighbors(blank, gs)
        if (options.isEmpty()) return null

        var bestMove: Int? = null
        var bestScore = Int.MAX_VALUE
        for (n in options) {
            if (shouldAbort()) return null
            val undoPenalty = if (n == previousClick) 2 else 0
            swap(tiles, blank, n)
            val base = lookaheadScore(
                tiles = tiles,
                gs = gs,
                empty = empty,
                g = 1,
                depthLeft = maxDepth - 1,
                blankIndex = n,
                prevBlank = blank,
                shouldAbort = shouldAbort,
            )
            swap(tiles, blank, n)
            if (base == Int.MAX_VALUE) continue
            val score = base + undoPenalty
            if (score < bestScore) {
                bestScore = score
                bestMove = n
            }
        }
        return bestMove
    }

    private fun lookaheadScore(
        tiles: IntArray,
        gs: Int,
        empty: Int,
        g: Int,
        depthLeft: Int,
        blankIndex: Int,
        prevBlank: Int,
        shouldAbort: () -> Boolean,
    ): Int {
        if (shouldAbort()) return Int.MAX_VALUE
        val h = manhattan(tiles, gs, empty) + linearConflict(tiles, gs, empty)
        if (h == 0) return g
        if (depthLeft == 0) return g + h
        var best = Int.MAX_VALUE
        for (n in neighbors(blankIndex, gs)) {
            if (n == prevBlank) continue
            swap(tiles, blankIndex, n)
            val score = lookaheadScore(
                tiles = tiles,
                gs = gs,
                empty = empty,
                g = g + 1,
                depthLeft = depthLeft - 1,
                blankIndex = n,
                prevBlank = blankIndex,
                shouldAbort = shouldAbort,
            )
            swap(tiles, blankIndex, n)
            if (score < best) best = score
        }
        return best
    }

    private fun linearConflict(t: IntArray, gs: Int, empty: Int): Int {
        var conflicts = 0
        for (r in 0 until gs) {
            for (c1 in 0 until gs) {
                val v = t[r * gs + c1]
                if (v == empty || v / gs != r) continue
                for (c2 in c1 + 1 until gs) {
                    val w = t[r * gs + c2]
                    if (w == empty || w / gs != r) continue
                    if (v % gs > w % gs) conflicts++
                }
            }
        }
        for (c in 0 until gs) {
            for (r1 in 0 until gs) {
                val v = t[r1 * gs + c]
                if (v == empty || v % gs != c) continue
                for (r2 in r1 + 1 until gs) {
                    val w = t[r2 * gs + c]
                    if (w == empty || w % gs != c) continue
                    if (v / gs > w / gs) conflicts++
                }
            }
        }
        return conflicts * 2
    }

    private fun stateKey(t: IntArray): String = t.joinToString(",")

    private fun bfs(
        start: IntArray,
        gs: Int,
        shouldAbort: () -> Boolean,
        onExpanded: (Long) -> Unit,
    ): List<Int>? {
        val sk = stateKey(start)
        val q = ArrayDeque<IntArray>()
        val visited = HashSet<String>()
        val parent = HashMap<String, Pair<String, Int>>()

        q.add(start.copyOf())
        visited.add(sk)

        while (q.isNotEmpty()) {
            if (shouldAbort()) return null
            onExpanded(1)
            val cur = q.removeFirst()
            if (cur.indices.all { cur[it] == it }) {
                return reconstructPath(parent, sk, stateKey(cur))
            }
            val e = cur.indexOf(gs * gs - 1)
            for (n in neighbors(e, gs)) {
                val child = cur.copyOf()
                swap(child, e, n)
                val ck = stateKey(child)
                if (visited.add(ck)) {
                    parent[ck] = Pair(stateKey(cur), n)
                    q.add(child)
                }
            }
        }
        return null
    }

    private fun reconstructPath(
        parent: Map<String, Pair<String, Int>>,
        startKey: String,
        endKey: String,
    ): List<Int> {
        val rev = ArrayList<Int>()
        var k = endKey
        while (k != startKey) {
            val p = parent[k] ?: return emptyList()
            rev.add(p.second)
            k = p.first
        }
        rev.reverse()
        return rev
    }

    private fun isSolved(t: IntArray): Boolean = t.indices.all { t[it] == it }

    private fun manhattan(t: IntArray, gs: Int, empty: Int): Int {
        var h = 0
        for (i in t.indices) {
            val v = t[i]
            if (v == empty) continue
            val sr = i / gs
            val sc = i % gs
            val gr = v / gs
            val gc = v % gs
            h += abs(sr - gr) + abs(sc - gc)
        }
        return h
    }

    /**
     * 4×4 IDA* (iterative deepening A*): very low memory, can run long.
     * Returns null only if aborted.
     */
    private fun idaStar4(start: IntArray, shouldAbort: () -> Boolean, onExpanded: (Long) -> Unit): List<Int>? {
        val gs = 4
        val empty = 15
        if (isSolved(start)) return emptyList()

        val tiles = start.copyOf()
        var path = IntArray(128)
        val zeroIdx = tiles.indexOf(empty)

        var bound = manhattan(tiles, gs, empty)
        val lastBlank = -1

        while (true) {
            if (shouldAbort()) return null
            val res = idaDfs4(
                tiles = tiles,
                gs = gs,
                empty = empty,
                g = 0,
                bound = bound,
                blankIndex = zeroIdx,
                prevBlankIndex = lastBlank,
                path = path,
                depth = 0,
                shouldAbort = shouldAbort,
                onExpanded = onExpanded,
            )
            when {
                res.found -> return res.solution!!.toList()
                res.nextBound == Int.MAX_VALUE -> return null
                else -> {
                    bound = res.nextBound
                    // keep any grown buffer for next iteration
                    val buf = res.buffer
                    if (buf != null && buf.size > path.size) path = buf
                }
            }
        }
    }

    private data class IdaResult(
        val found: Boolean,
        val nextBound: Int,
        val solution: IntArray? = null,
        val buffer: IntArray? = null,
    )

    private fun idaDfs4(
        tiles: IntArray,
        gs: Int,
        empty: Int,
        g: Int,
        bound: Int,
        blankIndex: Int,
        prevBlankIndex: Int,
        path: IntArray,
        depth: Int,
        shouldAbort: () -> Boolean,
        onExpanded: (Long) -> Unit,
    ): IdaResult {
        if (shouldAbort()) return IdaResult(found = false, nextBound = Int.MAX_VALUE, buffer = path)

        val h = manhattan(tiles, gs, empty)
        val f = g + h
        if (f > bound) return IdaResult(found = false, nextBound = f, buffer = path)
        if (h == 0) {
            // Return a trimmed copy of the path (indices to click)
            val out = path.copyOf(depth)
            return IdaResult(found = true, nextBound = f, solution = out, buffer = path)
        }

        onExpanded(1)
        var minNext = Int.MAX_VALUE
        for (n in neighbors(blankIndex, gs)) {
            if (n == prevBlankIndex) continue
            // basic cycle cut: don't repeat the same tile index pattern (helps on 4×4)
            if (depth >= 2 && path[depth - 2] == n) continue
            // move tile at n into blank
            swap(tiles, blankIndex, n)
            var workingPath = path
            if (depth >= workingPath.size) {
                workingPath = workingPath.copyOf(workingPath.size * 2)
            }
            workingPath[depth] = n
            val r = idaDfs4(
                tiles = tiles,
                gs = gs,
                empty = empty,
                g = g + 1,
                bound = bound,
                blankIndex = n,
                prevBlankIndex = blankIndex,
                path = workingPath,
                depth = depth + 1,
                shouldAbort = shouldAbort,
                onExpanded = onExpanded,
            )
            // undo
            swap(tiles, blankIndex, n)

            if (r.found) return r
            if (r.nextBound < minNext) minNext = r.nextBound
            // propagate grown buffer upward so caller can keep it
            val rb = r.buffer
            if (rb != null && rb.size > workingPath.size) workingPath = rb
        }
        return IdaResult(found = false, nextBound = minNext, buffer = path)
    }

    private val neighbors3: Array<IntArray> by lazy { precomputeNeighbors(3) }
    private val neighbors4: Array<IntArray> by lazy { precomputeNeighbors(4) }

    private fun neighbors(i: Int, gs: Int): IntArray =
        when (gs) {
            3 -> neighbors3[i]
            4 -> neighbors4[i]
            else -> precomputeNeighbors(gs)[i]
        }

    private fun precomputeNeighbors(gs: Int): Array<IntArray> {
        val size = gs * gs
        return Array(size) { idx ->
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

    private fun swap(a: IntArray, i: Int, j: Int) {
        val t = a[i]
        a[i] = a[j]
        a[j] = t
    }
}
