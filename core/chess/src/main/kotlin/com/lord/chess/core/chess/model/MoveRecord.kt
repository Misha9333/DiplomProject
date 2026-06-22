package com.lord.chess.core.chess.model

data class MoveRecord(
    val move: Move,
    val movedPiece: Piece,
    val capturedPiece: Piece?,
    val capturedSquare: Square?,
    val tag: MoveTag,
    val previousBoard: Board,
    val previousSideToMove: PieceColor,
    val previousCastlingRights: CastlingRights,
    val previousEnPassantTarget: Square?,
    val previousHalfMoveClock: Int,
    val previousFullMoveNumber: Int,
    val previousStatus: GameStatus,
)
