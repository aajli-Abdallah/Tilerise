// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.game

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTraceTest {
    @Test fun mergeTraceHasTwoMovesIntoSameCell() {
        val b = IntArray(16).also { it[0] = 2; it[1] = 2 }
        val r = GameEngine.move(b, 4, Dir.LEFT)!!
        val merged = r.moves.filter { it.merged }
        assertEquals(2, merged.size)
        assertTrue(merged.all { it.to == 0 })
        assertEquals(4, r.board[0])
    }

    @Test fun plainSlideTraceFollowsTheTile() {
        val b = IntArray(16).also { it[3] = 8 }
        val m = GameEngine.move(b, 4, Dir.LEFT)!!.moves.single()
        assertEquals(3, m.from); assertEquals(0, m.to); assertFalse(m.merged)
    }

    @Test fun targetsPerSize() {
        assertEquals(256, GameEngine.target(3))
        assertEquals(2048, GameEngine.target(4))
    }

    @Test fun startingBoardHasTwoTilesOnEverySize() {
        for (n in GameEngine.MIN_SIZE..GameEngine.MAX_SIZE) {
            val b = GameEngine.spawn(GameEngine.spawn(IntArray(n * n), Random(n)), Random(n + 1))
            assertEquals(2, b.count { it != 0 })
        }
    }
}
