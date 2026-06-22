package com.lord.chess.feature.training

import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.model.CastlingRights
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.GameStatus
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.Piece
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.PieceType
import com.lord.chess.core.chess.model.Square
import kotlin.math.abs

class SolutionVerifier(
    private val engine: GameEngine = GameEngine(),
) {
    fun verify(exercise: TrainingExercise, attemptedMoves: List<Move>): VerificationResult =
        verify(
            Puzzle(
                id = exercise.id,
                title = exercise.title,
                level = exercise.level,
                fen = exercise.fen,
                solution = exercise.solution,
                tags = setOf(exercise.tag),
            ),
            attemptedMoves,
        )

    fun verify(puzzle: Puzzle, attemptedMoves: List<Move>): VerificationResult {
        if (attemptedMoves.size > puzzle.solution.size) return VerificationResult.Incorrect

        return runCatching {
            var snapshot: GameSnapshot = engine.fromFen(puzzle.fen).asTrainingSnapshot()
            attemptedMoves.forEachIndexed { index, move ->
                val expected = puzzle.solution[index]
                if (!move.sameAs(expected)) return VerificationResult.Incorrect

                val legalMove = snapshot.legalTrainingMove(expected)
                    ?: return VerificationResult.Error("Задание настроено некорректно: ожидаемый ход недоступен.")
                snapshot = snapshot.afterTrainingMove(
                    move = legalMove,
                    nextExpectedMove = puzzle.solution.getOrNull(index + 1),
                )
            }

            if (attemptedMoves.size == puzzle.solution.size) {
                VerificationResult.Solved(snapshot)
            } else {
                VerificationResult.Partial(
                    nextExpectedMove = puzzle.solution[attemptedMoves.size],
                    snapshot = snapshot,
                )
            }
        }.getOrElse {
            VerificationResult.Error("Не удалось проверить задание. Попробуйте открыть тренировку заново.")
        }
    }

    private fun GameSnapshot.asTrainingSnapshot(): GameSnapshot =
        copy(status = GameStatus.ongoing)

    private fun GameSnapshot.legalTrainingMove(expected: Move): Move? {
        return engine.legalMovesFrom(this, expected.from)
            .firstOrNull { it.sameAs(expected) }
    }

    private fun GameSnapshot.afterTrainingMove(
        move: Move,
        nextExpectedMove: Move?,
    ): GameSnapshot {
        val movedPiece = board.pieceAt(move.from)
            ?: throw IllegalArgumentException("No piece at ${move.from}.")
        val capturedSquare = capturedSquare(move, movedPiece)
        val capturedPiece = capturedSquare?.let(board::pieceAt)
        var nextBoard = board.remove(move.from)

        if (capturedSquare != null && capturedSquare != move.to) {
            nextBoard = nextBoard.remove(capturedSquare)
        }

        if (movedPiece.type == PieceType.KING && abs(move.to.file - move.from.file) == 2) {
            val rank = move.from.rank
            val kingSide = move.to.file > move.from.file
            val rookFrom = Square(if (kingSide) 7 else 0, rank)
            val rookTo = Square(if (kingSide) 5 else 3, rank)
            val rook = nextBoard.pieceAt(rookFrom)
                ?: throw IllegalArgumentException("Castling requires rook at $rookFrom.")
            nextBoard = nextBoard.remove(rookFrom).put(rookTo, rook)
        }

        val placedPiece = if (movedPiece.type == PieceType.PAWN && move.to.rank in listOf(0, 7)) {
            movedPiece.copy(type = move.promotion ?: PieceType.QUEEN)
        } else {
            movedPiece
        }
        nextBoard = nextBoard.put(move.to, placedPiece)
        val nextSideToMove = if (nextExpectedMove != null) {
            nextBoard.pieceAt(nextExpectedMove.from)?.color
                ?: throw IllegalArgumentException("No piece at ${nextExpectedMove.from} for next expected move.")
        } else {
            sideToMove.opposite
        }

        return copy(
            board = nextBoard,
            sideToMove = nextSideToMove,
            castlingRights = castlingRights.afterTrainingMove(move, movedPiece, capturedSquare, capturedPiece),
            enPassantTarget = enPassantTargetFor(move, movedPiece),
            halfMoveClock = if (movedPiece.type == PieceType.PAWN || capturedPiece != null) 0 else halfMoveClock + 1,
            fullMoveNumber = if (sideToMove == PieceColor.BLACK) fullMoveNumber + 1 else fullMoveNumber,
            status = GameStatus.ongoing,
        )
    }

    private fun GameSnapshot.capturedSquare(move: Move, movedPiece: Piece): Square? {
        if (movedPiece.type == PieceType.PAWN && move.to == enPassantTarget) {
            return Square(move.to.file, move.from.rank)
        }
        return if (board.pieceAt(move.to) != null) move.to else null
    }

    private fun enPassantTargetFor(move: Move, movedPiece: Piece): Square? {
        if (movedPiece.type != PieceType.PAWN || abs(move.to.rank - move.from.rank) != 2) return null
        return Square(move.from.file, (move.from.rank + move.to.rank) / 2)
    }

    private fun CastlingRights.afterTrainingMove(
        move: Move,
        movedPiece: Piece,
        capturedSquare: Square?,
        capturedPiece: Piece?,
    ): CastlingRights {
        var rights = this
        if (movedPiece.type == PieceType.KING) {
            rights = if (movedPiece.color == PieceColor.WHITE) {
                rights.copy(whiteKingSide = false, whiteQueenSide = false)
            } else {
                rights.copy(blackKingSide = false, blackQueenSide = false)
            }
        }
        if (movedPiece.type == PieceType.ROOK) {
            rights = rights.withoutRookRight(movedPiece.color, move.from)
        }
        if (capturedPiece?.type == PieceType.ROOK && capturedSquare != null) {
            rights = rights.withoutRookRight(capturedPiece.color, capturedSquare)
        }
        return rights
    }

    private fun CastlingRights.withoutRookRight(
        color: PieceColor,
        square: Square,
    ): CastlingRights {
        return when (color to square) {
            PieceColor.WHITE to Square(7, 0) -> copy(whiteKingSide = false)
            PieceColor.WHITE to Square(0, 0) -> copy(whiteQueenSide = false)
            PieceColor.BLACK to Square(7, 7) -> copy(blackKingSide = false)
            PieceColor.BLACK to Square(0, 7) -> copy(blackQueenSide = false)
            else -> this
        }
    }

    private fun Move.sameAs(other: Move): Boolean =
        from == other.from && to == other.to && promotion == other.promotion
}

sealed interface VerificationResult {
    data class Partial(val nextExpectedMove: Move, val snapshot: GameSnapshot) : VerificationResult
    data class Solved(val finalSnapshot: GameSnapshot) : VerificationResult
    data class Error(val message: String) : VerificationResult
    data object Incorrect : VerificationResult
}
