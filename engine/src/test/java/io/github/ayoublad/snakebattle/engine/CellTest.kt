package io.github.ayoublad.snakebattle.engine
import org.junit.Assert.assertTrue
import org.junit.Test

class CellTest {
    @Test
    fun sameCoordinatesAreRecognizedInSet() {
        val walls = setOf(Cell(3, 4))
        val position = Cell(3, 4)
        assertTrue(position in walls)
    }
}