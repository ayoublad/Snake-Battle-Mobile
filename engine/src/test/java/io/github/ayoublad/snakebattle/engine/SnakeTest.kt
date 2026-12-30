package io.github.ayoublad.snakebattle.engine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class SnakeTest {
    private fun buildAbc(): Snake {
        val snake = Snake(Cell(0, 0))
        snake.moveForward(Cell(1, 0), growth = true)
        snake.moveForward(Cell(2, 0), growth = true)
        return snake
    }

    @Test
    fun testInitialState() {
        val snake = Snake(Cell(3, 5))
        assertEquals(listOf(Cell(3, 5)), snake.body)
        assertEquals(Cell(3, 5), snake.head)
        assertEquals(Cell(3, 5), snake.tail)
        assertNull(snake.neck)
    }

    @Test
    fun testTurnZeroGrowth() {
        val snake = Snake(Cell(3, 5))
        snake.moveForward(Cell(3, 6), growth=true)
        assertEquals(listOf(Cell(3, 5), Cell(3, 6)), snake.body)
        assertEquals(Cell(3, 6),snake.head)
        assertEquals(Cell(3, 5),snake.neck)
        assertEquals(Cell(3, 5),snake.tail)
    }

    @Test
    fun testNormalMoveAbcToBcd() {
        val snake = buildAbc()
        snake.moveForward(Cell(3, 0), growth = false)
        assertEquals(listOf(Cell(1, 0), Cell(2, 0), Cell(3, 0)), snake.body)
        assertFalse(snake.isCellOccupied(Cell(0, 0)))
    }

    @Test
    fun testGrowthMoveAbcToBcd() {
        val snake = buildAbc()
        snake.moveForward(Cell(3, 0), growth = true)
        assertEquals(listOf(Cell(0, 0), Cell(1, 0), Cell(2, 0), Cell(3, 0)), snake.body)
        assertTrue(snake.isCellOccupied(Cell(0, 0)))
    }

    @Test
    fun test_coiled_snake_enters_its_tail(){
        val snake = Snake(Cell(0, 0))
        snake.moveForward(Cell(1, 0), growth = true)
        snake.moveForward(Cell(1, 1), growth = true)
        snake.moveForward(Cell(0, 1), growth = true)
        snake.moveForward(Cell(0, 0), growth = false)
        assertEquals(listOf(Cell(1, 0), Cell(1, 1), Cell(0, 1), Cell(0, 0)), snake.body)
        assertEquals(Cell(0, 0), snake.head)
        assertEquals(Cell(1, 0), snake.tail)
    }

    @Test
    fun testLengthOver20Turns() {
        val start = Cell(3, 5)
        val snake = Snake(start)
        for (turn in  0 until 20) {
            val growth = (turn % 5 == 0)
            val destination = nextCell(snake.head, Direction.DOWN)
            snake.moveForward(destination, growth)

            val expectedLength = 2 + turn / 5
            assertEquals("tour $turn : longueur ${snake.body.size}, attendu $expectedLength", expectedLength, snake.body.size)
            assertEquals("tour $turn : tête en ${snake.head}", Cell(3, 5 + turn + 1), snake.head)
        }
    }
}