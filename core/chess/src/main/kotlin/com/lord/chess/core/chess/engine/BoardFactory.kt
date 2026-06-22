package com.lord.chess.core.chess.engine

import com.lord.chess.core.chess.model.Board
import com.lord.chess.core.chess.model.Piece
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.PieceType
import com.lord.chess.core.chess.model.Square

object BoardFactory {
    fun initialBoard(): Board {
        var board = Board.empty
        board = board.placeBackRank(PieceColor.WHITE, rank = 0)
        board = board.placePawns(PieceColor.WHITE, rank = 1)
        board = board.placeBackRank(PieceColor.BLACK, rank = 7)
        board = board.placePawns(PieceColor.BLACK, rank = 6)
        return board
    }

    private fun Board.placeBackRank(color: PieceColor, rank: Int): Board {
        val order = listOf(
            PieceType.ROOK,
            PieceType.KNIGHT,
            PieceType.BISHOP,
            PieceType.QUEEN,
            PieceType.KING,
            PieceType.BISHOP,
            PieceType.KNIGHT,
            PieceType.ROOK,
        )
        return order.foldIndexed(this) { file, current, type ->
            current.put(Square(file, rank), Piece(type, color))
        }
    }

    private fun Board.placePawns(color: PieceColor, rank: Int): Board {
        return (0..7).fold(this) { current, file ->
            current.put(Square(file, rank), Piece(PieceType.PAWN, color))
        }
    }
}
