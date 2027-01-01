package io.github.ayoublad.snakebattle.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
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

    private data class PlayTestCase(val firstPlayer: PlayerId, val turn: Int, val expectedLength: Int)
    private val playCases = listOf(
        PlayTestCase(PlayerId.ONE, 4, 3),
        PlayTestCase(PlayerId.ONE, 5, 4),
        PlayTestCase(PlayerId.ONE, 6, 3),
        PlayTestCase(PlayerId.TWO, 4, 3),
        PlayTestCase(PlayerId.TWO, 5, 4),
        PlayTestCase(PlayerId.TWO, 6, 3)
    )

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

    @Test
    fun testValidMovement() {
        val snake = buildSnake(Cell(0, 1), Cell(0, 2), Cell(0, 3))
        val otherSnake = buildSnake(Cell(4, 1), Cell(4, 2), Cell(4, 3))
        val game = Game(buildGameArena(), snake, otherSnake, PlayerId.ONE)
        assertEquals(PlayerId.ONE, game.currentPlayer)
        val result = game.play(Direction.DOWN)
        assertEquals(MoveResult.VALID, result)
        assertEquals(PlayerId.TWO, game.currentPlayer)
        assertTrue(!game.isOver)
    }

    @Test
    fun testPlaySwitchesPlayersAndUpdatesTurn() {
        for (case in playCases) {
            val snake = buildSnake(Cell(0, 1), Cell(0, 2), Cell(0, 3))
            val otherSnake = buildSnake(Cell(4, 1), Cell(4, 2), Cell(4, 3))
            val game = Game(buildGameArena(), snake, otherSnake, case.firstPlayer, case.turn)

            assertEquals("$case", MoveResult.VALID, game.play(Direction.RIGHT))
            assertEquals("$case", case.firstPlayer.opponent, game.currentPlayer)
            assertEquals("$case", case.turn, game.turn)

            assertEquals("$case", MoveResult.VALID, game.play(Direction.RIGHT))
            assertEquals("$case", case.firstPlayer, game.currentPlayer)
            assertEquals("$case", case.turn + 1, game.turn)

            assertEquals("$case", Cell(1, 3), snake.head)
            assertEquals("$case", Cell(5, 3), otherSnake.head)
            assertEquals("$case", case.expectedLength, snake.body.size)
            assertEquals("$case", case.expectedLength, otherSnake.body.size)
        }
    }

    @Test
    fun testRefusedMovement() {
        val snake = buildSnake(Cell(0, 1), Cell(0, 2), Cell(0, 3))
        val otherSnake = buildSnake(Cell(4, 1), Cell(4, 2), Cell(4, 3))
        val snakeBefore = snake.body
        val otherSnakeBefore = otherSnake.body
        val game = Game(buildGameArena(), snake, otherSnake, PlayerId.ONE, turn = 3)

        assertEquals(MoveResult.REFUSED, game.play(Direction.UP))

        assertEquals(3, game.turn)
        assertEquals(PlayerId.ONE, game.currentPlayer)
        assertTrue(!game.isOver)
        assertEquals(snakeBefore, snake.body)
        assertEquals(otherSnakeBefore, otherSnake.body)
    }

    @Test
    fun testFatalMovement() {
        for (firstPlayer in PlayerId.entries) {
            val snake = buildSnake(Cell(0, 1), Cell(0, 2), Cell(0, 3))
            val otherSnake = buildSnake(Cell(3, 2), Cell(3, 3), Cell(3, 4))
            val snakeBefore = snake.body
            val otherSnakeBefore = otherSnake.body
            val game = Game(buildGameArena(), snake, otherSnake, firstPlayer)

            assertEquals("$firstPlayer", MoveResult.FATAL, game.play(Direction.LEFT))

            assertTrue("$firstPlayer", game.isOver)
            assertEquals("$firstPlayer", firstPlayer, game.currentPlayer)
            assertEquals("$firstPlayer", firstPlayer.opponent, game.winner)
            assertEquals("$firstPlayer", snakeBefore, snake.body)
            assertEquals("$firstPlayer", otherSnakeBefore, otherSnake.body)

            assertThrows(IllegalStateException::class.java) { game.play(Direction.RIGHT) }
        }
    }
}