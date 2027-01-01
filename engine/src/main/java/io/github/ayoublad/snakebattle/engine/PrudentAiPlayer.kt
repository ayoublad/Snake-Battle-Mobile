package io.github.ayoublad.snakebattle.engine

import kotlin.random.Random

class PrudentAiPlayer(
    private val player: PlayerId,
    private val random: Random = Random.Default
) : AiPlayer {
    override fun chooseDirection(game: Game): Direction {
        val listValidMove = Direction.entries.filter { game.validateMove(player, it) == MoveResult.VALID }
        if (listValidMove.isNotEmpty()) {
            return listValidMove.random(random)
        } else{
            return Direction.entries.filter { game.validateMove(player, it) != MoveResult.REFUSED }.random(random)
        }
    }
}