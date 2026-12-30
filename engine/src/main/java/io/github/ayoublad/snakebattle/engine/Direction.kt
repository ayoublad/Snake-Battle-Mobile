package io.github.ayoublad.snakebattle.engine

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0),
}

fun nextCell(cell: Cell, direction: Direction): Cell {
    return Cell(cell.x + direction.dx, cell.y + direction.dy)
}