package io.github.ayoublad.snakebattle.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

class AiPlayerTest {
    private fun buildGame() = Game(
        arena = Arena(7, 7, listOf(Cell(4, 4))),
        snakeOne = buildSnake(Cell(1, 3), Cell(0, 3)),
        snakeTwo = buildSnake(Cell(4, 1), Cell(4, 2), Cell(4, 3)),
        firstPlayer = PlayerId.ONE
    )

    private fun chosenDirections(ai: AiPlayer, game: Game): Set<Direction> =
        List(100) { ai.chooseDirection(game) }.toSet()

    @Test
    fun testRandomAiUsesAllDirectionsExceptUTurn() {
        for (seed in 0 until 100) {
            val ai = RandomAiPlayer(PlayerId.TWO, Random(seed))
            assertEquals(
                "seed $seed",
                setOf(Direction.LEFT, Direction.RIGHT, Direction.DOWN),
                chosenDirections(ai, buildGame())
            )
        }
    }

    @Test
    fun testPrudentAiNeverPlaysFatalMove() {
        val ai = PrudentAiPlayer(PlayerId.TWO, Random(42))
        assertEquals(setOf(Direction.LEFT, Direction.RIGHT), chosenDirections(ai, buildGame()))
    }

    @Test
    fun testPrudentAiStillPlaysWhenAllMovesAreFatal() {
        val game = Game(
            arena = Arena(4, 4, listOf(Cell(0, 1))),
            snakeOne = buildSnake(Cell(3, 3), Cell(2, 3), Cell(1, 3)),
            snakeTwo = buildSnake(Cell(2, 0), Cell(1, 0), Cell(0, 0)),
            firstPlayer = PlayerId.ONE
        )
        val ai = PrudentAiPlayer(PlayerId.TWO, Random(42))
        val chosen = chosenDirections(ai, game)

        assertEquals(setOf(Direction.UP, Direction.LEFT, Direction.DOWN), chosen)
        for (direction in chosen) {
            assertEquals(MoveResult.FATAL, game.validateMove(PlayerId.TWO, direction))
        }
    }
}