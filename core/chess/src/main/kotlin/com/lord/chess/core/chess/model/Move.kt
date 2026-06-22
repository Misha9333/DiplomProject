package com.lord.chess.core.chess.model

data class Move(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
) {
    val coordinateNotation: String
        get() = buildString {
            append(from.name)
            append(to.name)
            promotion?.let { append(it.fenSuffix) }
        }

    override fun toString(): String = coordinateNotation
}

enum class MoveTag {
    QUIET,
    CAPTURE,
    EN_PASSANT,
    CASTLE_KING_SIDE,
    CASTLE_QUEEN_SIDE,
    PROMOTION,
}

private val PieceType.fenSuffix: Char
    get() = when (this) {
        PieceType.QUEEN -> 'q'
        PieceType.ROOK -> 'r'
        PieceType.BISHOP -> 'b'
        PieceType.KNIGHT -> 'n'
        PieceType.KING,
        PieceType.PAWN,
        -> error("Only queen, rook, bishop, or knight can be used for promotion.")
    }
