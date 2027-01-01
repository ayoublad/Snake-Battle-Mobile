package io.github.ayoublad.snakebattle.engine

import kotlin.random.Random

class RandomAiPlayer(
    private val player: PlayerId,
    private val random: Random = Random.Default
) : AiPlayer {
    override fun chooseDirection(game: Game): Direction =
        Direction.entries
            .filter { game.validateMove(player, it) != MoveResult.REFUSED }
            .random(random)
}