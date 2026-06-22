package com.lord.chess.core.chess.model

enum class GameOutcome {
    ONGOING,
    CHECKMATE,
    STALEMATE,
    DRAW_FIFTY_MOVE,
    DRAW_INSUFFICIENT_MATERIAL,
    TIMEOUT,
}

data class GameStatus(
    val outcome: GameOutcome = GameOutcome.ONGOING,
    val checkedKing: PieceColor? = null,
    val winner: PieceColor? = null,
) {
    val isGameOver: Boolean
        get() = outcome != GameOutcome.ONGOING

    companion object {
        val ongoing = GameStatus()
    }
}
