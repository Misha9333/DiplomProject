package com.lord.chess.core.chess.model

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true,
) {
    val isEmpty: Boolean
        get() = !whiteKingSide && !whiteQueenSide && !blackKingSide && !blackQueenSide

    override fun toString(): String {
        if (isEmpty) return "-"
        return buildString {
            if (whiteKingSide) append('K')
            if (whiteQueenSide) append('Q')
            if (blackKingSide) append('k')
            if (blackQueenSide) append('q')
        }
    }

    companion object {
        val none = CastlingRights(
            whiteKingSide = false,
            whiteQueenSide = false,
            blackKingSide = false,
            blackQueenSide = false,
        )

        fun fromFen(value: String): CastlingRights {
            if (value == "-") return none
            return CastlingRights(
                whiteKingSide = 'K' in value,
                whiteQueenSide = 'Q' in value,
                blackKingSide = 'k' in value,
                blackQueenSide = 'q' in value,
            )
        }
    }
}
