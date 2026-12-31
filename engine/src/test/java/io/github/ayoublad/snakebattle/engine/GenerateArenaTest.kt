package io.github.ayoublad.snakebattle.engine
import kotlin.math.round
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import kotlin.random.Random
import org.junit.Assert.assertThrows

class GenerateArenaTest {

    private data class WallCountTestCase(val width: Int, val height: Int, val density: Double, val expectedWalls: Int)
    private val wallCountCases = listOf(
        WallCountTestCase(15, 10, 0.15, 22),
        WallCountTestCase(10, 11, 0.25, 28),
        WallCountTestCase(20, 20, 0.20, 80),
        WallCountTestCase(17, 13, 0.18, 40),
        WallCountTestCase(10, 15, 0.18, 27)
    )

    fun checkArena(arena: Arena, width: Int, height: Int, expectedWalls: Int) {
        assertEquals(width, arena.width)
        assertEquals(height, arena.height)
        assertEquals(expectedWalls, arena.walls.size)

        for (wall in arena.walls) {
            assertTrue(arena.isInside((wall)))
        }
        val startCell = startPositions(width, height)
        assertTrue(!arena.isWall(startCell.human))
        assertTrue(!arena.isWall(startCell.ai))

        val neighborCellsForHuman = mutableSetOf<Cell>()
        val neighborCellsForAI = mutableSetOf<Cell>()

        for (direction in Direction.entries) {
            neighborCellsForHuman.add(nextCell(startCell.human, direction))
            neighborCellsForAI.add(nextCell(startCell.ai, direction))
        }

        for (cellHuman in neighborCellsForHuman) {
            assertTrue(!arena.isWall(cellHuman))
        }

        for (cellAI in neighborCellsForAI) {
            assertTrue(!arena.isWall(cellAI))
        }

        val setVisited = arena.reachableCells(startCell.human)
        assertTrue(startCell.ai in setVisited)
    }

    @Test
    fun testGenerateArena() {
        for ((width, height, density, expectedWalls) in wallCountCases) {
            for (randomSeed in 0 until 100) {
                val random = Random(randomSeed)
                val arena = generateArena(width, height, density, 1000, random)
                checkArena(arena, width, height, expectedWalls)
            }
        }
    }

    @Test
    fun testSameSeedGivesSameWalls() {
        val arena1 = generateArena(10, 10, 0.2, 1000, Random(42))
        val arena2 = generateArena(10, 10, 0.2, 1000, Random(42))
        assertEquals(arena1.walls, arena2.walls)
    }

    @Test
    fun testInvalidWidth() {
        assertThrows(IllegalArgumentException::class.java) {generateArena(9, 10, 0.2)}
    }

    @Test
    fun testInvalidHeight() {
        assertThrows(IllegalArgumentException::class.java) {generateArena(10, 9, 0.2)}
    }

    @Test
    fun testInvalidDensityLow() {
        assertThrows(IllegalArgumentException::class.java) {generateArena(10, 10, 0.12)}
    }

    @Test
    fun testInvalidDensityHigh() {
        assertThrows(IllegalArgumentException::class.java) {generateArena(10, 10, 0.26)}
    }

    @Test
    fun testZeroMaxAttempts() {
        assertThrows(RuntimeException::class.java) {generateArena(10, 10, 0.2, 0)}
    }
}