package com.lord.chess.core.chess.engine

import com.lord.chess.core.chess.model.Board
import com.lord.chess.core.chess.model.CastlingRights
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.GameStatus
import com.lord.chess.core.chess.model.Piece
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.Square

object Fen {
    fun encode(snapshot: GameSnapshot): String {
        return listOf(
            boardPart(snapshot.board),
            if (snapshot.sideToMove == PieceColor.WHITE) "w" else "b",
            snapshot.castlingRights.toString(),
            snapshot.enPassantTarget?.name ?: "-",
            snapshot.halfMoveClock.toString(),
            snapshot.fullMoveNumber.toString(),
        ).joinToString(" ")
    }

    fun decode(fen: String): GameSnapshot {
        val parts = fen.trim().split(Regex("\\s+"))
        require(parts.size >= 4) { "FEN must contain at least 4 fields." }

        return GameSnapshot(
            board = parseBoard(parts[0]),
            sideToMove = if (parts[1] == "w") PieceColor.WHITE else PieceColor.BLACK,
            castlingRights = CastlingRights.fromFen(parts[2]),
            enPassantTarget = parts[3].takeUnless { it == "-" }?.let(Square::fromName),
            halfMoveClock = parts.getOrNull(4)?.toIntOrNull() ?: 0,
            fullMoveNumber = parts.getOrNull(5)?.toIntOrNull() ?: 1,
            status = GameStatus.ongoing,
        )
    }

    private fun boardPart(board: Board): String {
        return (7 downTo 0).joinToString("/") { rank ->
            var emptyCount = 0
            buildString {
                for (file in 0..7) {
                    val piece = board.pieceAt(Square(file, rank))
                    if (piece == null) {
                        emptyCount++
                    } else {
                        if (emptyCount > 0) {
                            append(emptyCount)
                            emptyCount = 0
                        }
                        append(piece.fenChar)
                    }
                }
                if (emptyCount > 0) append(emptyCount)
            }
        }
    }

    private fun parseBoard(value: String): Board {
        val ranks = value.split("/")
        require(ranks.size == 8) { "FEN board must have 8 ranks." }

        var board = Board.empty
        ranks.forEachIndexed { rankIndex, rankValue ->
            var file = 0
            val rank = 7 - rankIndex
            rankValue.forEach { char ->
                if (char.isDigit()) {
                    file += char.digitToInt()
                } else {
                    val piece = Piece.fromFenChar(char)
                        ?: throw IllegalArgumentException("Invalid FEN piece: $char.")
                    board = board.put(Square(file, rank), piece)
                    file++
                }
            }
            require(file == 8) { "Invalid FEN rank width in $rankValue." }
        }
        return board
    }
}
