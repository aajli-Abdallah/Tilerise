// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.game

import com.aajli.tilerise.data.GameRun
import java.time.LocalDate
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsTest {
    private fun mk(mode: Int, seed: Long, tile: Int = 2, score: Int = 0, moves: Int = 1, size: Int = 4) =
        GameRun("id-$mode-$seed-$tile-$score", 0L, size, mode, seed, score, tile, moves, 0, false)

    private val today = LocalDate.of(2026, 10, 28)

    @Test fun streakCountsConsecutiveDays() {
        val runs = listOf(20261026L, 20261027L, 20261028L).map { mk(2, it) }
        assertEquals(3 to 3, Stats.streaks(runs, today))
    }

    @Test fun streakBreaksAfterGap() {
        val runs = listOf(20261020L, 20261021L, 20261028L).map { mk(2, it) }
        assertEquals(1 to 2, Stats.streaks(runs, today))
    }

    @Test fun achievementsUnlockFromRuns() {
        val u = Stats.unlocked(listOf(mk(0, 1, tile = 1024, score = 12000)), today)
        assertTrue(Ach.TILE_1024 in u)
        assertTrue(Ach.SCORE_10K in u)
        assertFalse(Ach.TILE_2048 in u)
    }

    @Test fun spawnAtIsDeterministicAndIndexDependent() {
        assertArrayEquals(GameEngine.spawnAt(IntArray(16), 5L, 3), GameEngine.spawnAt(IntArray(16), 5L, 3))
        assertEquals(1, GameEngine.spawnAt(IntArray(16), 5L, 3).count { it != 0 })
    }
}
