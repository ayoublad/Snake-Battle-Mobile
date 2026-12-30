package io.github.ayoublad.snakebattle.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class DirectionTest {
    private val startCell = Cell(3, 5)

    @Test
    fun nextCellMovesInTheRightDirection() {
        // 4 assertEquals : UP, DOWN, LEFT, RIGHT
        assertEquals(Cell(3, 4), nextCell(startCell, Direction.UP))
        assertEquals(Cell(3, 6), nextCell(startCell, Direction.DOWN))
        assertEquals(Cell(2, 5), nextCell(startCell, Direction.LEFT))
        assertEquals(Cell(4, 5), nextCell(startCell, Direction.RIGHT))
    }

    @Test
    fun nextCellIgnoresArenaBoundaries() {
        // 2 assertEquals depuis Cell(0, 0) : UP et LEFT
        val origin = Cell(0, 0)
        assertEquals(Cell(0, - 1), nextCell(origin, Direction.UP))
        assertEquals(Cell(-1, 0), nextCell(origin, Direction.LEFT))

    }

    @Test
    fun oppositeMovesReturnToStart() {
        // UP puis DOWN, LEFT puis RIGHT
        val up = nextCell(startCell, Direction.UP)
        val left = nextCell(startCell, Direction.LEFT)

        assertEquals(startCell, nextCell(up, Direction.DOWN))
        assertEquals(startCell, nextCell(left, Direction.RIGHT))
    }
}