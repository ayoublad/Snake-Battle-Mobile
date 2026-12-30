package io.github.ayoublad.snakebattle.engine

enum class MoveResult(val code: Int) {
    REFUSED(-1),
    VALID(0),
    FATAL(1)
}