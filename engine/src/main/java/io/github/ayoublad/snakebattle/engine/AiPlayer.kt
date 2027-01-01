package io.github.ayoublad.snakebattle.engine

interface AiPlayer {
    fun chooseDirection(game: Game): Direction
}