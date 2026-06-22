package com.lord.chess.core.chess.model

data class GameSnapshot(
    val board: Board,
    val sideToMove: PieceColor,
    val castlingRights: CastlingRights,
    val enPassantTarget: Square?,
    val halfMoveClock: Int,
    val fullMoveNumber: Int,
    val status: GameStatus,
    val history: List<MoveRecord> = emptyList(),
) {
    val lastMove: Move?
        get() = history.lastOrNull()?.move
}


