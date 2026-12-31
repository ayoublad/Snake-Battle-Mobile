package io.github.ayoublad.snakebattle.engine
import kotlin.random.Random
import kotlin.math.round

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

fun generateArena(width: Int, height: Int, density: Double, maxAttempts: Int = 1000, random: Random = Random.Default): Arena {
    if (width < 10 || height < 10) {
        throw IllegalArgumentException("Width and height must be at least 10.")
    }

    require(density in 0.15..0.25) {
        "Density must be between 15% and 25%"
    }

    val startCell = startPositions(width, height)
    val neighborCellsForHuman = mutableSetOf<Cell>()
    val neighborCellsForAI = mutableSetOf<Cell>()

    for (direction in Direction.entries) {
        neighborCellsForHuman.add(nextCell(startCell.human, direction))
        neighborCellsForAI.add(nextCell(startCell.ai, direction))
    }

    val listCellsArenaCandidates = mutableListOf<Cell>()

    for (x in 0 until width) {
        for (y in 0 until height) {
            if (Cell(x, y) !in neighborCellsForHuman && Cell(x,y) !in neighborCellsForAI
                && Cell(x,y) != startCell.human && Cell(x,y) != startCell.ai) {
                listCellsArenaCandidates.add(Cell(x, y))
            }
        }
    }

    val nbWalls = round(width * height * density).toInt()
    repeat(maxAttempts) {
        val listWalls = listCellsArenaCandidates.shuffled(random).take(nbWalls)
        val arena = Arena(width, height, walls=listWalls)
        if (startCell.ai in arena.reachableCells(startCell.human)) {
            return arena
        }
    }
    throw RuntimeException("Failed to generate a valid arena after $maxAttempts attempts.")
}