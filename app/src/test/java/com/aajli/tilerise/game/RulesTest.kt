// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.game

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RulesTest {
    @Test fun x3MergesEqualTilesIntoTheTriple() {
        val (l, g) = GameEngine.slideLine(intArrayOf(3, 3, 0, 0), GameEngine.RULE_X3)
        assertArrayEquals(intArrayOf(9, 0, 0, 0), l); assertEquals(9, g)
    }

    @Test fun fibonacciMergesSequenceNeighboursOnly() {
        val f = GameEngine.RULE_FIB
        assertArrayEquals(intArrayOf(3, 0, 0, 0), GameEngine.slideLine(intArrayOf(1, 2, 0, 0), f).first)
        assertArrayEquals(intArrayOf(2, 0, 0, 0), GameEngine.slideLine(intArrayOf(1, 1, 0, 0), f).first)
        assertArrayEquals(intArrayOf(2, 2, 0, 0), GameEngine.slideLine(intArrayOf(2, 2, 0, 0), f).first)
        assertArrayEquals(intArrayOf(8, 0, 0, 0), GameEngine.slideLine(intArrayOf(5, 3, 0, 0), f).first)
    }

    @Test fun obstacleBlocksSliding() {
        val b = IntArray(16).also { it[0] = 2; it[1] = GameEngine.BLOCKED }
        assertNull(GameEngine.move(b, 4, Dir.RIGHT))
        assertNull(GameEngine.move(b, 4, Dir.LEFT))
    }

    @Test fun obstaclesAreDeterministic() {
        val a = GameEngine.placeObstacles(4, 9L)
        assertArrayEquals(a, GameEngine.placeObstacles(4, 9L))
        assertEquals(GameEngine.obstacleCount(4), a.count { it == GameEngine.BLOCKED })
    }

    @Test fun levelsPerRule() {
        assertEquals(11, GameEngine.level(2048, GameEngine.RULE_POW2))
        assertEquals(2, GameEngine.level(9, GameEngine.RULE_X3))
        assertEquals(5, GameEngine.level(8, GameEngine.RULE_FIB))
    }
}
