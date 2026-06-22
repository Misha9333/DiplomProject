package com.lord.chess.core.chess.engine

import com.lord.chess.core.chess.model.Board
import com.lord.chess.core.chess.model.CastlingRights
import com.lord.chess.core.chess.model.GameOutcome
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.GameStatus
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.MoveRecord
import com.lord.chess.core.chess.model.MoveTag
import com.lord.chess.core.chess.model.Piece
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.PieceType
import com.lord.chess.core.chess.model.Square
import kotlin.math.abs

class GameEngine(
    private val moveGenerator: LegalMoveGenerator = LegalMoveGenerator(),
) {
    fun newGame(): GameSnapshot {
        return GameSnapshot(
            board = BoardFactory.initialBoard(),
            sideToMove = PieceColor.WHITE,
            castlingRights = CastlingRights(),
            enPassantTarget = null,
            halfMoveClock = 0,
            fullMoveNumber = 1,
            status = GameStatus.ongoing,
        )
    }

    fun fromFen(fen: String): GameSnapshot {
        return evaluateStatus(Fen.decode(fen))
    }

    fun legalMoves(snapshot: GameSnapshot): List<Move> = moveGenerator.legalMoves(snapshot)

    fun legalMovesFrom(snapshot: GameSnapshot, square: Square): List<Move> {
        return moveGenerator.legalMovesFrom(snapshot, square)
    }

    fun play(snapshot: GameSnapshot, requestedMove: Move): GameSnapshot {
        require(!snapshot.status.isGameOver) { "Game is already over: ${snapshot.status.outcome}." }

        val legalMove = resolveLegalMove(snapshot, requestedMove)
            ?: throw IllegalArgumentException("Illegal move: $requestedMove.")
        val movedPiece = snapshot.board.pieceAt(legalMove.from)
            ?: throw IllegalArgumentException("No piece at ${legalMove.from}.")
        val capturedSquare = capturedSquare(snapshot, legalMove, movedPiece)
        val capturedPiece = capturedSquare?.let(snapshot.board::pieceAt)
        val boardAfter = moveGenerator.boardAfterMove(snapshot, legalMove)

        val record = MoveRecord(
            move = legalMove,
            movedPiece = movedPiece,
            capturedPiece = capturedPiece,
            capturedSquare = capturedSquare,
            tag = tagFor(legalMove, movedPiece, capturedPiece, snapshot),
            previousBoard = snapshot.board,
            previousSideToMove = snapshot.sideToMove,
            previousCastlingRights = snapshot.castlingRights,
            previousEnPassantTarget = snapshot.enPassantTarget,
            previousHalfMoveClock = snapshot.halfMoveClock,
            previousFullMoveNumber = snapshot.fullMoveNumber,
            previousStatus = snapshot.status,
        )

        val nextSnapshot = snapshot.copy(
            board = boardAfter,
            sideToMove = snapshot.sideToMove.opposite,
            castlingRights = updateCastlingRights(snapshot, legalMove, movedPiece, capturedSquare, capturedPiece),
            enPassantTarget = enPassantTargetFor(legalMove, movedPiece),
            halfMoveClock = if (movedPiece.type == PieceType.PAWN || capturedPiece != null) 0 else snapshot.halfMoveClock + 1,
            fullMoveNumber = if (snapshot.sideToMove == PieceColor.BLACK) snapshot.fullMoveNumber + 1 else snapshot.fullMoveNumber,
            history = snapshot.history + record,
        )

        return evaluateStatus(nextSnapshot)
    }

    fun undo(snapshot: GameSnapshot): GameSnapshot? {
        val record = snapshot.history.lastOrNull() ?: return null
        val previousHistory = snapshot.history.dropLast(1)
        return snapshot.copy(
            board = record.previousBoard,
            sideToMove = record.previousSideToMove,
            castlingRights = record.previousCastlingRights,
            enPassantTarget = record.previousEnPassantTarget,
            halfMoveClock = record.previousHalfMoveClock,
            fullMoveNumber = record.previousFullMoveNumber,
            status = record.previousStatus,
            history = previousHistory,
        )
    }

    private fun resolveLegalMove(snapshot: GameSnapshot, requestedMove: Move): Move? {
        val candidates = legalMoves(snapshot).filter {
            it.from == requestedMove.from && it.to == requestedMove.to
        }
        return candidates.firstOrNull { it.promotion == requestedMove.promotion }
            ?: candidates.firstOrNull { it.promotion == PieceType.QUEEN }
            ?: candidates.firstOrNull()
    }

    private fun capturedSquare(snapshot: GameSnapshot, move: Move, movedPiece: Piece): Square? {
        if (movedPiece.type == PieceType.PAWN && move.to == snapshot.enPassantTarget) {
            return Square(move.to.file, move.from.rank)
        }
        return if (snapshot.board.pieceAt(move.to) != null) move.to else null
    }

    private fun tagFor(
        move: Move,
        movedPiece: Piece,
        capturedPiece: Piece?,
        snapshot: GameSnapshot,
    ): MoveTag {
        return when {
            movedPiece.type == PieceType.PAWN && move.to.rank in listOf(0, 7) -> MoveTag.PROMOTION
            movedPiece.type == PieceType.KING && move.to.file - move.from.file == 2 -> MoveTag.CASTLE_KING_SIDE
            movedPiece.type == PieceType.KING && move.to.file - move.from.file == -2 -> MoveTag.CASTLE_QUEEN_SIDE
            movedPiece.type == PieceType.PAWN && move.to == snapshot.enPassantTarget -> MoveTag.EN_PASSANT
            capturedPiece != null -> MoveTag.CAPTURE
            else -> MoveTag.QUIET
        }
    }

    private fun enPassantTargetFor(move: Move, movedPiece: Piece): Square? {
        if (movedPiece.type != PieceType.PAWN || abs(move.to.rank - move.from.rank) != 2) return null
        return Square(move.from.file, (move.from.rank + move.to.rank) / 2)
    }

    private fun updateCastlingRights(
        snapshot: GameSnapshot,
        move: Move,
        movedPiece: Piece,
        capturedSquare: Square?,
        capturedPiece: Piece?,
    ): CastlingRights {
        var rights = snapshot.castlingRights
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

    private fun CastlingRights.withoutRookRight(color: PieceColor, square: Square): CastlingRights {
        return when (color to square) {
            PieceColor.WHITE to Square(7, 0) -> copy(whiteKingSide = false)
            PieceColor.WHITE to Square(0, 0) -> copy(whiteQueenSide = false)
            PieceColor.BLACK to Square(7, 7) -> copy(blackKingSide = false)
            PieceColor.BLACK to Square(0, 7) -> copy(blackQueenSide = false)
            else -> this
        }
    }

    private fun evaluateStatus(snapshot: GameSnapshot): GameSnapshot {
        val checkedKing = if (moveGenerator.isKingInCheck(snapshot, snapshot.sideToMove)) snapshot.sideToMove else null
        val status = when {
            !moveGenerator.hasLegalMoves(snapshot) && checkedKing != null -> GameStatus(
                outcome = GameOutcome.CHECKMATE,
                checkedKing = checkedKing,
                winner = snapshot.sideToMove.opposite,
            )
            !moveGenerator.hasLegalMoves(snapshot) -> GameStatus(outcome = GameOutcome.STALEMATE)
            snapshot.halfMoveClock >= 100 -> GameStatus(outcome = GameOutcome.DRAW_FIFTY_MOVE)
            hasInsufficientMaterial(snapshot.board) -> GameStatus(outcome = GameOutcome.DRAW_INSUFFICIENT_MATERIAL)
            else -> GameStatus(outcome = GameOutcome.ONGOING, checkedKing = checkedKing)
        }
        return snapshot.copy(status = status)
    }

    private fun hasInsufficientMaterial(board: Board): Boolean {
        val pieces = board.pieces.values.toList()
        val nonKings = pieces.filter { it.type != PieceType.KING }
        if (nonKings.isEmpty()) return true
        if (nonKings.any { it.type in listOf(PieceType.PAWN, PieceType.ROOK, PieceType.QUEEN) }) return false
        return nonKings.size == 1
    }
}
