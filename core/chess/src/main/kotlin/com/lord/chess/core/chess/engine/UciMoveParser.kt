package com.lord.chess.core.chess.engine

import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.PieceType
import com.lord.chess.core.chess.model.Square

object UciMoveParser {

    fun parse(uci: String): Move? {
        if (uci == "(none)" || uci.length < 4) return null
        val from = runCatching { Square.fromName(uci.substring(0, 2)) }.getOrNull() ?: return null
        val to = runCatching { Square.fromName(uci.substring(2, 4)) }.getOrNull() ?: return null
        val promotion = uci.getOrNull(4)?.let(::promotionFromChar)
        return Move(from = from, to = to, promotion = promotion)
    }

    fun resolveLegalMove(snapshot: GameSnapshot, uci: String, engine: GameEngine): Move? {
        val requested = parse(uci) ?: return null
        return engine.legalMoves(snapshot).firstOrNull { legal ->
            legal.from == requested.from &&
                legal.to == requested.to &&
                legal.promotion == requested.promotion
        } ?: engine.legalMoves(snapshot).firstOrNull { legal ->
            legal.from == requested.from && legal.to == requested.to
        }
    }

    private fun promotionFromChar(char: Char): PieceType? = when (char.lowercaseChar()) {
        'q' -> PieceType.QUEEN
        'r' -> PieceType.ROOK
        'b' -> PieceType.BISHOP
        'n' -> PieceType.KNIGHT
        else -> null
    }
}
