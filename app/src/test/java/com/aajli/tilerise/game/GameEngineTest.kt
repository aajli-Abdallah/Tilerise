// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.game

import kotlin.random.Random
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class GameEngineTest {
    @Test fun mergesPairsOnce() {
        val (l, g) = GameEngine.slideLine(intArrayOf(2, 2, 2, 2))
        assertArrayEquals(intArrayOf(4, 4, 0, 0), l); assertEquals(8, g)
    }

    @Test fun skipsGaps() {
        val (l, g) = GameEngine.slideLine(intArrayOf(2, 0, 2, 4))
        assertArrayEquals(intArrayOf(4, 4, 0, 0), l); assertEquals(4, g)
    }

    @Test fun noDoubleMergeInOneMove() {
        val (l, g) = GameEngine.slideLine(intArrayOf(4, 2, 2, 0))
        assertArrayEquals(intArrayOf(4, 4, 0, 0), l); assertEquals(4, g)
    }

    @Test fun unchangedMoveReturnsNull() {
        val b = IntArray(16).also { it[0] = 2 }
        assertNull(GameEngine.move(b, 4, Dir.LEFT))
        assertNull(GameEngine.move(b, 4, Dir.UP))
    }

    @Test fun rightPacksToTheEnd() {
        val b = IntArray(16).also { it[0] = 2 }
        assertEquals(2, GameEngine.move(b, 4, Dir.RIGHT)!!.board[3])
    }

    @Test fun fullBoardWithoutPairsHasNoMove() {
        val b = intArrayOf(2, 4, 2, 4, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2)
        assertFalse(GameEngine.canMove(b, 4))
    }

    @Test fun spawnAddsExactlyOneTile() {
        assertEquals(1, GameEngine.spawn(IntArray(16), Random(1)).count { it != 0 })
    }

    @Test fun seededSpawnIsDeterministic() {
        assertArrayEquals(
            GameEngine.spawn(IntArray(16), Random(7)),
            GameEngine.spawn(IntArray(16), Random(7))
        )
    }
}
