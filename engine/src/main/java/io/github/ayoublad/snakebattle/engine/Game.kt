package io.github.ayoublad.snakebattle.engine

class Game(
    val arena: Arena,
    private val snakeOne: Snake,
    private val snakeTwo: Snake,
    val firstPlayer: PlayerId,
    turn: Int = 0
) {
    var turn: Int = turn
        private set
    var currentPlayer: PlayerId = firstPlayer
        private set
    var winner: PlayerId? = null
        private set

    val isOver: Boolean get() = winner != null
    val isGrowthTurn: Boolean get() = turn % 5 == 0

    fun snakeOf(player: PlayerId): Snake = if (player == PlayerId.ONE) snakeOne else snakeTwo

    fun validateMove(player: PlayerId, direction: Direction): MoveResult {
        val currentSnake = snakeOf(player)
        val otherSnake = snakeOf(player.opponent)
        val nextPosition = nextCell(currentSnake.head, direction)

        if (nextPosition == currentSnake.neck) {
            return MoveResult.REFUSED
        }

        if (!arena.isInside(nextPosition) || arena.isWall(nextPosition)) {
            return MoveResult.FATAL
        }

        if (currentSnake.isCellOccupied(nextPosition)) {
            if (nextPosition != currentSnake.tail || isGrowthTurn) {
                return MoveResult.FATAL
            }
        }

        if (otherSnake.isCellOccupied(nextPosition)) {
            return MoveResult.FATAL
        }
        return MoveResult.VALID
    }

    private fun applyMove(direction: Direction) {
        val currentSnake = snakeOf(currentPlayer)
        val nextPosition = nextCell(currentSnake.head, direction)
        currentSnake.moveForward(nextPosition, isGrowthTurn)
        currentPlayer = currentPlayer.opponent
        if (currentPlayer == firstPlayer) {
            turn++
        }
    }

    fun play(direction: Direction): MoveResult {
        check(!isOver) {
            "La partie est déjà terminée."
        }

        val result = validateMove(currentPlayer, direction)
        if (result == MoveResult.VALID) {
            applyMove(direction)
        }

        if (result == MoveResult.FATAL) {
            winner = currentPlayer.opponent
        }

        return result
    }
}