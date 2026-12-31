package io.github.ayoublad.snakebattle.engine

class Arena(val width: Int, val height: Int, walls: Collection<Cell>) {
    val walls: Set<Cell> = walls.toSet()

    fun isInside(cell: Cell): Boolean = cell.x in 0 until width && cell.y in 0 until height

    fun isWall(cell: Cell): Boolean = cell in walls

    fun reachableCells(initialCell: Cell, blockedCells: Set<Cell> = emptySet()): Set<Cell> {
        val queue = ArrayDeque(listOf(initialCell))
        val setVisited = mutableSetOf(initialCell)
        while ((queue.isNotEmpty())) {
            val currentCell = queue.removeFirst()
            for (direction in Direction.entries) {
                val neighborCell = nextCell(currentCell, direction)
                if (isInside(neighborCell) && !isWall((neighborCell)) && neighborCell !in setVisited && neighborCell !in blockedCells) {
                    setVisited.add(neighborCell)
                    queue.add(neighborCell)
                }
            }
        }
        return setVisited
    }
}

data class StartPositions(val human: Cell, val ai: Cell)

fun startPositions(width: Int, height: Int): StartPositions =
    StartPositions(Cell(2, height / 2), Cell(width - 3, height / 2))