package io.github.ayoublad.snakebattle.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.abs

class DirectionTest {
    private val startCell = Cell(3, 5)

    @Test
    fun nextCellMovesInTheRightDirection() {
        assertEquals(Cell(3, 4), nextCell(startCell, Direction.UP))
        assertEquals(Cell(3, 6), nextCell(startCell, Direction.DOWN))
        assertEquals(Cell(2, 5), nextCell(startCell, Direction.LEFT))
        assertEquals(Cell(4, 5), nextCell(startCell, Direction.RIGHT))
    }

    @Test
    fun nextCellIgnoresArenaBoundaries() {
        val origin = Cell(0, 0)
        assertEquals(Cell(0, - 1), nextCell(origin, Direction.UP))
        assertEquals(Cell(-1, 0), nextCell(origin, Direction.LEFT))

    }

    @Test
    fun oppositeMovesReturnToStart() {
        val up = nextCell(startCell, Direction.UP)
        val left = nextCell(startCell, Direction.LEFT)

        assertEquals(startCell, nextCell(up, Direction.DOWN))
        assertEquals(startCell, nextCell(left, Direction.RIGHT))
    }

    @Test
    fun testExactlyFourDirections() {
        assertEquals(setOf(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT), Direction.entries.toSet())
    }

    @Test
    fun testEachDirectionMovesExactlyOneCellWithoutDiagonal() {
        for (direction in Direction.entries) {
            assertEquals("Direction ${direction.name} is not a single-cell move",1, abs(direction.dx) + abs(direction.dy))
        }
    }
}