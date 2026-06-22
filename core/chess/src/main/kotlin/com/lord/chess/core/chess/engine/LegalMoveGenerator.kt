package com.lord.chess.core.chess.engine

import com.lord.chess.core.chess.model.Board
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.Piece
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.PieceType
import com.lord.chess.core.chess.model.Square

class LegalMoveGenerator {
    fun legalMoves(snapshot: GameSnapshot): List<Move> {
        return pseudoLegalMoves(snapshot).filter { move ->
            !wouldLeaveKingInCheck(snapshot, move)
        }
    }

    fun legalMovesFrom(snapshot: GameSnapshot, square: Square): List<Move> {
        return legalMoves(snapshot).filter { it.from == square }
    }

    fun hasLegalMoves(snapshot: GameSnapshot): Boolean = legalMoves(snapshot).isNotEmpty()

    fun isKingInCheck(snapshot: GameSnapshot, color: PieceColor): Boolean {
        val kingSquare = snapshot.board.pieces.entries.firstOrNull { (_, piece) ->
            piece.type == PieceType.KING && piece.color == color
        }?.key ?: return false
        return isSquareAttacked(snapshot, kingSquare, color.opposite)
    }

    fun boardAfterMove(snapshot: GameSnapshot, move: Move): Board {
        val piece = snapshot.board.pieceAt(move.from)
            ?: throw IllegalArgumentException("No piece at ${move.from}.")
        var board = snapshot.board.remove(move.from)

        when {
            piece.type == PieceType.KING && kotlin.math.abs(move.to.file - move.from.file) == 2 -> {
                board = board.remove(if (move.to.file > move.from.file) Square(7, move.from.rank) else Square(0, move.from.rank))
                val rookFrom = if (move.to.file > move.from.file) Square(7, move.from.rank) else Square(0, move.from.rank)
                val rookTo = if (move.to.file > move.from.file) Square(5, move.from.rank) else Square(3, move.from.rank)
                val rook = snapshot.board.pieceAt(rookFrom)
                    ?: throw IllegalArgumentException("Missing rook for castling at $rookFrom.")
                board = board.put(rookTo, rook)
                board = board.put(move.to, piece)
            }
            piece.type == PieceType.PAWN && move.to == snapshot.enPassantTarget && snapshot.board.pieceAt(move.to) == null -> {
                val capturedSquare = Square(move.to.file, move.from.rank)
                board = board.remove(capturedSquare)
                board = board.put(move.to, promotedPiece(piece, move))
            }
            else -> {
                board = board.remove(move.to)
                board = board.put(move.to, promotedPiece(piece, move))
            }
        }

        return board
    }

    private fun pseudoLegalMoves(snapshot: GameSnapshot): List<Move> {
        return snapshot.board.pieces.entries
            .asSequence()
            .filter { (_, piece) -> piece.color == snapshot.sideToMove }
            .flatMap { (square, piece) -> movesForPiece(snapshot, square, piece).asSequence() }
            .toList()
    }

    private fun movesForPiece(snapshot: GameSnapshot, from: Square, piece: Piece): List<Move> {
        return when (piece.type) {
            PieceType.PAWN -> pawnMoves(snapshot, from, piece.color)
            PieceType.KNIGHT -> stepMoves(snapshot, from, piece.color, KNIGHT_DELTAS)
            PieceType.BISHOP -> slidingMoves(snapshot, from, piece.color, BISHOP_DELTAS)
            PieceType.ROOK -> slidingMoves(snapshot, from, piece.color, ROOK_DELTAS)
            PieceType.QUEEN -> slidingMoves(snapshot, from, piece.color, QUEEN_DELTAS)
            PieceType.KING -> kingMoves(snapshot, from, piece.color)
        }
    }

    private fun pawnMoves(snapshot: GameSnapshot, from: Square, color: PieceColor): List<Move> {
        val direction = if (color == PieceColor.WHITE) 1 else -1
        val startRank = if (color == PieceColor.WHITE) 1 else 6
        val promotionRank = if (color == PieceColor.WHITE) 7 else 0
        val moves = mutableListOf<Move>()

        val oneStep = from.offset(0, direction)
        if (oneStep != null && snapshot.board.pieceAt(oneStep) == null) {
            addPawnMove(moves, from, oneStep, promotionRank)
            val twoStep = from.offset(0, direction * 2)
            if (from.rank == startRank && twoStep != null && snapshot.board.pieceAt(twoStep) == null) {
                moves += Move(from, twoStep)
            }
        }

        for (fileDelta in listOf(-1, 1)) {
            val target = from.offset(fileDelta, direction) ?: continue
            val targetPiece = snapshot.board.pieceAt(target)
            if (targetPiece != null && targetPiece.color != color) {
                addPawnMove(moves, from, target, promotionRank)
            } else if (target == snapshot.enPassantTarget) {
                moves += Move(from, target)
            }
        }

        return moves
    }

    private fun addPawnMove(moves: MutableList<Move>, from: Square, to: Square, promotionRank: Int) {
        if (to.rank == promotionRank) {
            moves += listOf(
                Move(from, to, PieceType.QUEEN),
                Move(from, to, PieceType.ROOK),
                Move(from, to, PieceType.BISHOP),
                Move(from, to, PieceType.KNIGHT),
            )
        } else {
            moves += Move(from, to)
        }
    }

    private fun stepMoves(snapshot: GameSnapshot, from: Square, color: PieceColor, deltas: List<Pair<Int, Int>>): List<Move> {
        return deltas.mapNotNull { (fileDelta, rankDelta) ->
            val target = from.offset(fileDelta, rankDelta) ?: return@mapNotNull null
            val occupant = snapshot.board.pieceAt(target)
            if (occupant == null || occupant.color != color) Move(from, target) else null
        }
    }

    private fun slidingMoves(snapshot: GameSnapshot, from: Square, color: PieceColor, deltas: List<Pair<Int, Int>>): List<Move> {
        val moves = mutableListOf<Move>()
        for ((fileDelta, rankDelta) in deltas) {
            var cursor = from
            while (true) {
                cursor = cursor.offset(fileDelta, rankDelta) ?: break
                val occupant = snapshot.board.pieceAt(cursor)
                if (occupant == null) {
                    moves += Move(from, cursor)
                } else {
                    if (occupant.color != color) moves += Move(from, cursor)
                    break
                }
            }
        }
        return moves
    }

    private fun kingMoves(snapshot: GameSnapshot, from: Square, color: PieceColor): List<Move> {
        val moves = stepMoves(snapshot, from, color, KING_DELTAS).toMutableList()
        if (!isSquareAttacked(snapshot, from, color.opposite)) {
            addCastlingMoves(snapshot, from, color, moves)
        }
        return moves
    }

    private fun addCastlingMoves(snapshot: GameSnapshot, from: Square, color: PieceColor, moves: MutableList<Move>) {
        val rights = snapshot.castlingRights
        val rank = from.rank

        fun canCastleKingSide(): Boolean {
            if (color == PieceColor.WHITE && !rights.whiteKingSide) return false
            if (color == PieceColor.BLACK && !rights.blackKingSide) return false
            val rookSquare = Square(7, rank)
            val between = listOf(Square(5, rank), Square(6, rank))
            val rook = snapshot.board.pieceAt(rookSquare)
            if (rook?.type != PieceType.ROOK || rook.color != color) return false
            if (between.any { snapshot.board.pieceAt(it) != null }) return false
            return between.all { !isSquareAttacked(snapshot, it, color.opposite) }
        }

        fun canCastleQueenSide(): Boolean {
            if (color == PieceColor.WHITE && !rights.whiteQueenSide) return false
            if (color == PieceColor.BLACK && !rights.blackQueenSide) return false
            val rookSquare = Square(0, rank)
            val between = listOf(Square(1, rank), Square(2, rank), Square(3, rank))
            val rook = snapshot.board.pieceAt(rookSquare)
            if (rook?.type != PieceType.ROOK || rook.color != color) return false
            if (between.any { snapshot.board.pieceAt(it) != null }) return false
            return listOf(Square(2, rank), Square(3, rank)).all { !isSquareAttacked(snapshot, it, color.opposite) }
        }

        if (canCastleKingSide()) moves += Move(from, Square(6, rank))
        if (canCastleQueenSide()) moves += Move(from, Square(2, rank))
    }

    private fun wouldLeaveKingInCheck(snapshot: GameSnapshot, move: Move): Boolean {
        val piece = snapshot.board.pieceAt(move.from) ?: return true
        val nextBoard = boardAfterMove(snapshot, move)
        val nextSnapshot = snapshot.copy(board = nextBoard, sideToMove = snapshot.sideToMove.opposite)
        return isKingInCheck(nextSnapshot, piece.color)
    }

    private fun isSquareAttacked(snapshot: GameSnapshot, square: Square, attacker: PieceColor): Boolean {
        val pawnDirection = if (attacker == PieceColor.WHITE) 1 else -1
        val pawnAttackers = listOf(square.offset(-1, -pawnDirection), square.offset(1, -pawnDirection)).filterNotNull()
        if (pawnAttackers.any { snapshot.board.pieceAt(it) == Piece(attackerPawnType(), attacker) }) return true

        if (KNIGHT_DELTAS.any { delta ->
                val target = square.offset(delta.first, delta.second) ?: return@any false
                snapshot.board.pieceAt(target)?.let { it.type == PieceType.KNIGHT && it.color == attacker } == true
            }) return true

        if (KING_DELTAS.any { delta ->
                val target = square.offset(delta.first, delta.second) ?: return@any false
                snapshot.board.pieceAt(target)?.let { it.type == PieceType.KING && it.color == attacker } == true
            }) return true

        if (rayAttacked(snapshot, square, attacker, BISHOP_DELTAS, setOf(PieceType.BISHOP, PieceType.QUEEN))) return true
        if (rayAttacked(snapshot, square, attacker, ROOK_DELTAS, setOf(PieceType.ROOK, PieceType.QUEEN))) return true
        return false
    }

    private fun rayAttacked(
        snapshot: GameSnapshot,
        square: Square,
        attacker: PieceColor,
        deltas: List<Pair<Int, Int>>,
        attackers: Set<PieceType>,
    ): Boolean {
        for ((fileDelta, rankDelta) in deltas) {
            var cursor = square
            while (true) {
                cursor = cursor.offset(fileDelta, rankDelta) ?: break
                val occupant = snapshot.board.pieceAt(cursor) ?: continue
                return occupant.color == attacker && occupant.type in attackers
            }
        }
        return false
    }

    private fun promotedPiece(piece: Piece, move: Move): Piece {
        val promotion = move.promotion ?: return piece
        return Piece(type = promotion, color = piece.color)
    }

    private fun attackerPawnType(): PieceType = PieceType.PAWN

    companion object {
        private val KNIGHT_DELTAS = listOf(
            1 to 2, 2 to 1, 2 to -1, 1 to -2,
            -1 to -2, -2 to -1, -2 to 1, -1 to 2,
        )
        private val KING_DELTAS = listOf(
            1 to 1, 1 to 0, 1 to -1,
            0 to 1, 0 to -1,
            -1 to 1, -1 to 0, -1 to -1,
        )
        private val BISHOP_DELTAS = listOf(1 to 1, 1 to -1, -1 to 1, -1 to -1)
        private val ROOK_DELTAS = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
        private val QUEEN_DELTAS = BISHOP_DELTAS + ROOK_DELTAS
    }
}
