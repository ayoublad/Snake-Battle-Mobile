package io.github.ayoublad.snakebattle.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {
    private fun buildGameArena() = Arena(7, 7, listOf(Cell(2, 4)))

    private fun buildSnake(vararg cells: Cell): Snake {
        val snake = Snake(cells[0])
        for (cell in cells.drop(1)) {
            snake.moveForward(cell, growth = true)
        }
        return snake
    }

    @Test
    fun testCollisionWithOwnNeck() {
        val snake = buildSnake(Cell(0, 0), Cell(1, 0), Cell(2, 0))
        val otherSnake = buildSnake(Cell(4, 4), Cell(4, 3), Cell(3, 3))
        val game = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 3)
        val result = game.validateMove(player = PlayerId.ONE, Direction.LEFT)
        assertEquals(MoveResult.REFUSED, result)
    }

    @Test
    fun testEnteringOwnTailOnNormalTurnIsValid(){
        val snake = buildSnake(Cell(0, 0), Cell(1, 0),
            Cell(2, 0), Cell(2, 1), Cell(1, 1), Cell(0, 1)
        )
        val otherSnake = buildSnake(Cell(4, 4), Cell(4, 3), Cell(3, 3))
        val game = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 1)
        val result = game.validateMove(player = PlayerId.ONE, Direction.UP)
        assertEquals(MoveResult.VALID, result)
    }

    @Test
    fun testCollisionWithOwnTailDuringGrowthTurn(){
        val snake = buildSnake(Cell(0, 0), Cell(1, 0),
            Cell(2, 0), Cell(2, 1), Cell(1, 1), Cell(0, 1)
        )
        val otherSnake = buildSnake(Cell(4, 4), Cell(4, 3), Cell(3, 3))
        val game = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 5)
        val result = game.validateMove(player = PlayerId.ONE, Direction.UP)
        assertEquals(MoveResult.FATAL, result)
    }

    @Test
    fun testCollisionWithOwnBody() {
        val snake = buildSnake(Cell(0, 0), Cell(1, 0),
            Cell(2, 0), Cell(2, 1), Cell(1, 1)
        )
        val otherSnake = buildSnake(Cell(4, 4), Cell(4, 3), Cell(3, 3))
        val game = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 3)
        val result = game.validateMove(player = PlayerId.ONE, Direction.UP)
        assertEquals(MoveResult.FATAL, result)
    }

    @Test
    fun testCollisionWithWall() {
        val snake = buildSnake(Cell(2, 0), Cell(2, 1), Cell(2, 2), Cell(2, 3))
        val otherSnake = buildSnake(Cell(4, 4), Cell(4, 3), Cell(3, 3))
        val game = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 1)
        val result = game.validateMove(player = PlayerId.ONE, Direction.DOWN)
        assertTrue(buildGameArena().isWall(Cell(2, 4)))
        assertEquals(MoveResult.FATAL, result)
    }

    @Test
    fun testCollisionWithOutsideArena() {
        val snake = buildSnake(Cell(0, 0), Cell(1, 0), Cell(1, 1), Cell(0, 1))
        val otherSnake = buildSnake(Cell(4, 4), Cell(4, 3), Cell(3, 3))
        val game = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 1)
        val result = game.validateMove(player = PlayerId.ONE, Direction.LEFT)
        assertTrue(!buildGameArena().isInside(Cell(-1, 1)))
        assertEquals(MoveResult.FATAL, result)
    }

    @Test
    fun testCollisionWithOtherSnakeBody() {
        val snake = buildSnake(Cell(0, 0), Cell(1, 0), Cell(1, 1), Cell(1, 2))
        val otherSnake = buildSnake(Cell(2, 1), Cell(2, 2), Cell(2, 3))
        val game = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 3)
        val result = game.validateMove(player = PlayerId.ONE, Direction.RIGHT)
        assertTrue(otherSnake.isCellOccupied(Cell(2, 2)))
        assertEquals(MoveResult.FATAL, result)
    }

    @Test
    fun testCollisionWithOtherSnakeTail() {
        val snake = buildSnake(Cell(0, 0), Cell(1, 0), Cell(2, 0))
        val otherSnake = buildSnake(Cell(2, 1), Cell(2, 2), Cell(2, 3))
        val game = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 3)
        val result = game.validateMove(player = PlayerId.ONE, Direction.DOWN)
        assertEquals(Cell(2, 1), otherSnake.tail)
        assertEquals(MoveResult.FATAL, result)

        val gameTwo = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 5)
        val resultTwo = gameTwo.validateMove(player = PlayerId.ONE, Direction.DOWN)
        assertEquals(MoveResult.FATAL, resultTwo)
    }

    @Test
    fun testValidMovesAtTurnZero() {
        val snake = buildSnake(Cell(1, 1))
        val otherSnake = buildSnake(Cell(4, 4))
        val game = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 0)
        for (direction in Direction.entries) {
            val neighborCell = nextCell(snake.head, direction)
            assertTrue(buildGameArena().isInside(neighborCell) && !buildGameArena().isWall(neighborCell) && !otherSnake.isCellOccupied(neighborCell))
            val result = game.validateMove(player = PlayerId.ONE, direction)
            assertEquals(MoveResult.VALID, result)
        }
    }

    @Test
    fun testValidateMoveDoesNotModifySnakes() {
        val snake = buildSnake(Cell(0, 1), Cell(0, 2), Cell(0, 3))
        val otherSnake = buildSnake(Cell(4, 1), Cell(4, 2), Cell(4, 3))
        val game = Game(arena = buildGameArena(), snake, otherSnake, firstPlayer = PlayerId.ONE, turn = 3)
        val snakeBefore = snake.body
        val otherSnakeBefore = otherSnake.body
        for (direction in Direction.entries) {
            game.validateMove(PlayerId.ONE, direction)
            assertEquals(snakeBefore, snake.body)
            assertEquals(otherSnakeBefore, otherSnake.body)
        }
    }
}