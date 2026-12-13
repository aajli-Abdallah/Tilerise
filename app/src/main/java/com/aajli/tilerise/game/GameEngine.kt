// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.game

import kotlin.random.Random

enum class Dir { UP, DOWN, LEFT, RIGHT }

/** One tile movement (board cell indices). merged = this tile merges into [to] together with another one. */
class Mv(val from: Int, val to: Int, val merged: Boolean)

class MoveResult(val board: IntArray, val gained: Int, val moves: List<Mv>)

/**
 * Pure game rules, no Android dependencies (unit-testable).
 * Board = row-major IntArray: 0 = empty, BLOCKED (-1) = obstacle, > 0 = tile.
 * Rules: 0 = x2 (equal tiles merge into the double), 1 = x3 (equal tiles merge into the triple),
 * 2 = Fibonacci (neighbours of the sequence merge into their sum, 1+1 included).
 */
object GameEngine {
    const val MIN_SIZE = 3
    const val MAX_SIZE = 6
    const val DEFAULT_SIZE = 4
    const val RULE_POW2 = 0
    const val RULE_X3 = 1
    const val RULE_FIB = 2
    const val BLOCKED = -1

    private val FIB = intArrayOf(1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765)

    /** Tile that wins the game on a given board size and rule. */
    fun target(size: Int, rule: Int = RULE_POW2): Int = when (rule) {
        RULE_X3 -> when (size) { 3 -> 81; 4 -> 729; 5 -> 2187; else -> 6561 }
        RULE_FIB -> when (size) { 3 -> 89; 4 -> 610; 5 -> 987; else -> 2584 }
        else -> when (size) { 3 -> 256; 4 -> 2048; 5 -> 4096; else -> 8192 }
    }

    /** Colour level of a tile (1 = smallest). */
    fun level(value: Int, rule: Int): Int = when (rule) {
        RULE_X3 -> {
            var v = value
            var l = 0
            while (v >= 3 && v % 3 == 0) { v /= 3; l++ }
            l
        }
        RULE_FIB -> FIB.indexOf(value) + 1
        else -> Integer.numberOfTrailingZeros(value)
    }

    fun maxLevel(rule: Int): Int = when (rule) {
        RULE_X3 -> 7
        RULE_FIB -> 14
        else -> 11
    }

    private fun canMerge(a: Int, b: Int, rule: Int): Boolean = when (rule) {
        RULE_FIB -> (a == 1 && b == 1) || (a != b && nextFib(minOf(a, b)) == maxOf(a, b))
        else -> a == b
    }

    private fun nextFib(v: Int): Int {
        val i = FIB.indexOf(v)
        return if (i >= 0 && i + 1 < FIB.size) FIB[i + 1] else -1
    }

    private fun merged(a: Int, b: Int, rule: Int): Int = if (rule == RULE_X3) a * 3 else a + b

    private class LineOut(val line: IntArray, val gained: Int, val moves: List<IntArray>)

    /** Slides a line toward index 0; obstacles split it into independent segments. moves = [fromPos, toPos, merged(0/1)]. */
    private fun trace(line: IntArray, rule: Int): LineOut {
        val out = IntArray(line.size)
        val moves = ArrayList<IntArray>()
        var gained = 0
        var s = 0
        while (s < line.size) {
            if (line[s] == BLOCKED) {
                out[s] = BLOCKED
                s++
                continue
            }
            var e = s
            while (e < line.size && line[e] != BLOCKED) e++
            val src = (s until e).filter { line[it] != 0 }
            var w = s
            var k = 0
            while (k < src.size) {
                val p = src[k]
                if (k + 1 < src.size && canMerge(line[p], line[src[k + 1]], rule)) {
                    val v = merged(line[p], line[src[k + 1]], rule)
                    out[w] = v
                    gained += v
                    moves.add(intArrayOf(p, w, 1))
                    moves.add(intArrayOf(src[k + 1], w, 1))
                    k += 2
                } else {
                    out[w] = line[p]
                    moves.add(intArrayOf(p, w, 0))
                    k++
                }
                w++
            }
            s = e
        }
        return LineOut(out, gained, moves)
    }

    fun slideLine(line: IntArray, rule: Int = RULE_POW2): Pair<IntArray, Int> {
        val o = trace(line, rule)
        return o.line to o.gained
    }

    /** Returns null when the move changes nothing. */
    fun move(board: IntArray, size: Int, dir: Dir, rule: Int = RULE_POW2): MoveResult? {
        val res = board.copyOf()
        var gained = 0
        val moves = ArrayList<Mv>()
        for (l in 0 until size) {
            val idx = IntArray(size) { p ->
                when (dir) {
                    Dir.LEFT -> l * size + p
                    Dir.RIGHT -> l * size + (size - 1 - p)
                    Dir.UP -> p * size + l
                    Dir.DOWN -> (size - 1 - p) * size + l
                }
            }
            val o = trace(IntArray(size) { board[idx[it]] }, rule)
            gained += o.gained
            for (p in 0 until size) res[idx[p]] = o.line[p]
            for (m in o.moves) moves.add(Mv(idx[m[0]], idx[m[1]], m[2] == 1))
        }
        return if (res.contentEquals(board)) null else MoveResult(res, gained, moves)
    }

    /** Adds one tile (small 90%, big 10%) on a random empty cell. Returns a new array. */
    fun spawn(board: IntArray, rnd: Random, rule: Int = RULE_POW2): IntArray {
        val empty = board.indices.filter { board[it] == 0 }
        if (empty.isEmpty()) return board
        val out = board.copyOf()
        val pos = empty[rnd.nextInt(empty.size)]
        val big = rnd.nextInt(10) == 0
        out[pos] = when (rule) {
            RULE_X3 -> if (big) 9 else 3
            RULE_FIB -> if (big) 2 else 1
            else -> if (big) 4 else 2
        }
        return out
    }

    private fun mix(x: Long): Long {
        var z = x + (-7046029254386353131L)
        z = (z xor (z ushr 30)) * (-4658895280553007687L)
        z = (z xor (z ushr 27)) * (-7723592293110705685L)
        return z xor (z ushr 31)
    }

    /** Stateless spawn: tile number [index] of a game with this [seed] (same board, same result). */
    fun spawnAt(board: IntArray, seed: Long, index: Int, rule: Int = RULE_POW2): IntArray =
        spawn(board, Random(mix(seed + index)), rule)

    fun obstacleCount(size: Int): Int = when (size) { 3 -> 1; 4 -> 2; 5 -> 3; else -> 4 }

    /** Empty board with obstacles placed from the seed (same seed, same layout). */
    fun placeObstacles(size: Int, seed: Long): IntArray {
        val b = IntArray(size * size)
        val cells = (0 until size * size).shuffled(Random(mix(seed xor 0x5DEECE66DL)))
        for (c in cells.take(obstacleCount(size))) b[c] = BLOCKED
        return b
    }

    fun canMove(board: IntArray, size: Int, rule: Int = RULE_POW2): Boolean =
        Dir.values().any { move(board, size, it, rule) != null }
}
