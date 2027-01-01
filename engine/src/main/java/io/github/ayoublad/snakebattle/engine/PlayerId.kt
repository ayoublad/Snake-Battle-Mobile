package io.github.ayoublad.snakebattle.engine

enum class PlayerId {
    ONE, TWO;
    val opponent: PlayerId get() = if (this == ONE) TWO else ONE
}