package com.lord.chess.core.chess.model

data class Piece(
    val type: PieceType,
    val color: PieceColor,
) {
    val fenChar: Char
        get() {
            val lower = when (type) {
                PieceType.KING -> 'k'
                PieceType.QUEEN -> 'q'
                PieceType.ROOK -> 'r'
                PieceType.BISHOP -> 'b'
                PieceType.KNIGHT -> 'n'
                PieceType.PAWN -> 'p'
            }
            return if (color == PieceColor.WHITE) lower.uppercaseChar() else lower
        }

    companion object {
        fun fromFenChar(value: Char): Piece? {
            val color = if (value.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
            val type = when (value.lowercaseChar()) {
                'k' -> PieceType.KING
                'q' -> PieceType.QUEEN
                'r' -> PieceType.ROOK
                'b' -> PieceType.BISHOP
                'n' -> PieceType.KNIGHT
                'p' -> PieceType.PAWN
                else -> return null
            }
            return Piece(type = type, color = color)
        }
    }
}
