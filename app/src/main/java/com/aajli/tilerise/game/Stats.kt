// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.game

import com.aajli.tilerise.data.GameRun
import java.time.LocalDate

enum class Ach {
    FIRST_GAME, TEN_GAMES, FIFTY_GAMES, TILE_512, TILE_1024, TILE_2048, TILE_4096,
    SCORE_10K, SCORE_30K, WIN_3X3, BIG_2048, DAILY_FIRST, DAILY_STREAK_3, DAILY_STREAK_7, ZEN_200,
    BLITZ_FIRST, OBSTACLES_FIRST, X3_FIRST, FIB_FIRST
}

class Summary(
    val games: Int, val bestTile: Int, val bestScore: Int, val avgScore: Int,
    val totalMoves: Int, val currentStreak: Int, val bestStreak: Int
)

/** Statistics and achievements are derived from the game_run history (nothing extra to store or migrate). */
object Stats {
    private const val ZEN = 1
    private const val DAILY = 2

    /** Daily seeds are yyyyMMdd numbers. */
    fun seedToDate(seed: Long): LocalDate? = runCatching {
        LocalDate.of((seed / 10000).toInt(), ((seed / 100) % 100).toInt(), (seed % 100).toInt())
    }.getOrNull()

    /** Returns (current streak, best streak) of days with a daily game. Current = ending today or yesterday. */
    fun streaks(runs: List<GameRun>, today: LocalDate): Pair<Int, Int> {
        val days = runs.filter { it.mode == DAILY }.mapNotNull { seedToDate(it.seed) }.distinct().sorted()
        var best = 0
        var len = 0
        var prev: LocalDate? = null
        for (d in days) {
            len = if (prev != null && prev.plusDays(1) == d) len + 1 else 1
            if (len > best) best = len
            prev = d
        }
        var cur = 0
        var d = if (days.contains(today)) today else today.minusDays(1)
        while (days.contains(d)) {
            cur++
            d = d.minusDays(1)
        }
        return cur to best
    }

    fun summary(runs: List<GameRun>, today: LocalDate): Summary {
        val (cur, best) = streaks(runs, today)
        return Summary(
            games = runs.size,
            bestTile = runs.maxOfOrNull { it.maxTile } ?: 0,
            bestScore = runs.maxOfOrNull { it.score } ?: 0,
            avgScore = if (runs.isEmpty()) 0 else runs.sumOf { it.score } / runs.size,
            totalMoves = runs.sumOf { it.moves },
            currentStreak = cur,
            bestStreak = best
        )
    }

    fun unlocked(runs: List<GameRun>, today: LocalDate): Set<Ach> {
        val u = mutableSetOf<Ach>()
        val tile = runs.maxOfOrNull { it.maxTile } ?: 0
        val score = runs.maxOfOrNull { it.score } ?: 0
        val bestStreak = streaks(runs, today).second
        if (runs.isNotEmpty()) u += Ach.FIRST_GAME
        if (runs.size >= 10) u += Ach.TEN_GAMES
        if (runs.size >= 50) u += Ach.FIFTY_GAMES
        if (tile >= 512) u += Ach.TILE_512
        if (tile >= 1024) u += Ach.TILE_1024
        if (tile >= 2048) u += Ach.TILE_2048
        if (tile >= 4096) u += Ach.TILE_4096
        if (score >= 10000) u += Ach.SCORE_10K
        if (score >= 30000) u += Ach.SCORE_30K
        if (runs.any { it.size == 3 && it.maxTile >= 256 }) u += Ach.WIN_3X3
        if (runs.any { it.size == 5 && it.maxTile >= 2048 }) u += Ach.BIG_2048
        if (runs.any { it.mode == DAILY }) u += Ach.DAILY_FIRST
        if (bestStreak >= 3) u += Ach.DAILY_STREAK_3
        if (bestStreak >= 7) u += Ach.DAILY_STREAK_7
        if (runs.any { it.mode == ZEN && it.moves >= 200 }) u += Ach.ZEN_200
        if (runs.any { it.mode == 3 }) u += Ach.BLITZ_FIRST
        if (runs.any { it.obstacles }) u += Ach.OBSTACLES_FIRST
        if (runs.any { it.rule == 1 }) u += Ach.X3_FIRST
        if (runs.any { it.rule == 2 }) u += Ach.FIB_FIRST
        return u
    }
}
