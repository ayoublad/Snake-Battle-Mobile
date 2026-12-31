package io.github.ayoublad.snakebattle.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArenaTest {
    private val walls = setOf(
        Cell(3, 0), Cell(3, 1),
        Cell(3, 2), Cell(4, 2),
        Cell(0, 3), Cell(1, 3),
        Cell(1, 4)
    )

    private data class StartPositionsCase(val width: Int, val height: Int, val expected: StartPositions)

    @Test
    fun testStartPositions() {
        val cases = listOf(
            StartPositionsCase(10, 11, StartPositions(Cell(2, 5), Cell(7, 5))),
            StartPositionsCase(20, 10, StartPositions(Cell(2, 5), Cell(17, 5))),
            StartPositionsCase(15, 15, StartPositions(Cell(2, 7), Cell(12, 7)))
        )
        for (case in cases) {
            assertEquals("Cas $case", case.expected, startPositions(case.width, case.height))
        }
    }

    fun buildArena(): Arena {
        return Arena(5, 5, walls = walls)
    }

    @Test
    fun testCornersAreInside() {
        val arena = buildArena()
        assertTrue(arena.isInside(Cell(0, 0)))
        assertTrue(arena.isInside(Cell(4, 0)))
        assertTrue(arena.isInside(Cell(0, 4)))
        assertTrue(arena.isInside(Cell(4, 4)))
    }

    @Test
    fun testOutsideCells() {
        val arena = buildArena()
        assertFalse(arena.isInside(Cell(-1, 0)))
        assertFalse(arena.isInside(Cell(5, 0)))
        assertFalse(arena.isInside(Cell(0, -1)))
        assertFalse(arena.isInside(Cell(0, 5)))
    }

    @Test
    fun testWalls() {
        val arena = buildArena()
        for (wall in walls) {
            assertTrue(arena.isWall(wall))
        }
    }

    @Test
    fun testFreeCells() {
        val arena = buildArena()
        for (x in 0 until arena.width) {
            for (y in 0 until arena.height) {
                if (Cell(x, y) !in walls) {
                    assertFalse(arena.isWall(Cell(x, y)))
                }
            }
        }
    }

    @Test
    fun testXYOrder() {
        val arena = buildArena()
        assertTrue(arena.isWall(Cell(4, 2)))
        assertFalse(arena.isWall(Cell(2, 4)))
    }

    @Test
    fun testWallsAreCopied() {
        val walls = mutableListOf(Cell(1, 1), Cell(2, 2), Cell(3, 3))
        val arena = Arena(5, 5, walls=walls)
        walls.add(Cell(3, 4))
        assertFalse(arena.isWall(walls[walls.lastIndex]))
    }

    @Test
    fun testReachableCellsWithoutBlockedCells() {
        val arena = buildArena()
        val initialCell = Cell(1, 1)
        val reachable = arena.reachableCells(initialCell)
        assertEquals(setOf(
            Cell(0, 0), Cell(1, 0),
            Cell(2, 0), Cell(0, 1),
            Cell(1, 1), Cell(2, 1),
            Cell(0, 2), Cell(1, 2),
            Cell(2, 2), Cell(2, 3),
            Cell(4, 3), Cell(3, 3),
            Cell(2, 4), Cell(3, 4),
            Cell(4, 4)), reachable
        )
    }

    @Test
    fun testReachableCellsWithBlockedCells() {
        val arena = buildArena()
        val initialCell = Cell(1, 1)
        val blockedCell = setOf(Cell(2, 2))
        val reachable = arena.reachableCells(initialCell, blockedCell)
        assertEquals(setOf(
            Cell(0, 0), Cell(1, 0),
            Cell(2, 0), Cell(0, 1),
            Cell(1, 1), Cell(2, 1),
            Cell(0, 2), Cell(1, 2)),
            reachable
        )
    }

    @Test
    fun testReachableCellsWithInitialCellBlocked() {
        val arena = buildArena()
        val initialCell = Cell(1, 1)
        val reachable = arena.reachableCells(initialCell, setOf(initialCell))
        assertEquals(setOf(
            Cell(0, 0), Cell(1, 0),
            Cell(2, 0), Cell(0, 1),
            Cell(1, 1), Cell(2, 1),
            Cell(0, 2), Cell(1, 2),
            Cell(2, 2), Cell(2, 3),
            Cell(3, 3), Cell(4, 3),
            Cell(2, 4), Cell(3, 4),
            Cell(4, 4)), reachable
        )
    }
}