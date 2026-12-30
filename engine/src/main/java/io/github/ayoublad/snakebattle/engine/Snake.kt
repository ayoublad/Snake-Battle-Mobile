package io.github.ayoublad.snakebattle.engine

class Snake(initialPosition: Cell) {
    private val cells = ArrayDeque(listOf(initialPosition))

    val body: List<Cell> get() = cells.toList()
    val head: Cell get() = cells.last()
    val neck: Cell? get() = cells.getOrNull(cells.size - 2)
    val tail: Cell get() = cells.first()

    fun isCellOccupied(cell: Cell): Boolean = cell in cells

    fun moveForward(destination: Cell, growth: Boolean) {
        if (!growth) {
            cells.removeFirst()
        }
        cells.addLast(destination)
    }
}