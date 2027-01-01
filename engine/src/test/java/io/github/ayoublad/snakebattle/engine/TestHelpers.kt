package io.github.ayoublad.snakebattle.engine

fun buildSnake(vararg cells: Cell): Snake {
    val snake = Snake(cells[0])
    for (cell in cells.drop(1)) {
        snake.moveForward(cell, growth = true)
    }
    return snake
}