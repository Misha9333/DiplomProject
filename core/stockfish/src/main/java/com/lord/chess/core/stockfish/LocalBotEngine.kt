package com.lord.chess.core.stockfish

import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.PieceType
import kotlin.random.Random

class LocalBotEngine(
    private val gameEngine: GameEngine,
) : UciEngine {
    override val usesNativeEngine: Boolean = false

    override suspend fun bestMove(fen: String, config: EngineConfig): EngineMove {
        val snapshot = gameEngine.fromFen(fen)
        val moves = gameEngine.legalMoves(snapshot)
        if (moves.isEmpty()) {
            return EngineMove(bestMove = "(none)")
        }
        val chosen = selectMove(moves, snapshot, config.difficulty)
        return EngineMove(bestMove = chosen.coordinateNotation)
    }

    override suspend fun newGame() = Unit

    override fun close() = Unit

    private fun selectMove(
        moves: List<Move>,
        snapshot: GameSnapshot,
        difficulty: BotDifficulty,
    ): Move {
        if (moves.size == 1) return moves.first()

        val ranked = moves
            .map { move -> move to scoreMove(move, snapshot) }
            .sortedByDescending { (_, score) -> score }

        val poolSize = when {
            difficulty.skillLevel <= 3 -> ranked.size
            difficulty.skillLevel <= 8 -> (ranked.size * 0.65).toInt().coerceAtLeast(2)
            difficulty.skillLevel <= 14 -> (ranked.size * 0.35).toInt().coerceAtLeast(2)
            difficulty.skillLevel <= 18 -> (ranked.size * 0.15).toInt().coerceAtLeast(1)
            else -> 1
        }.coerceIn(1, ranked.size)

        return ranked.take(poolSize).random(Random.Default).first
    }

    private fun scoreMove(move: Move, snapshot: GameSnapshot): Int {
        var score = Random.nextInt(0, 8)
        val captured = snapshot.board.pieceAt(move.to)
        if (captured != null) {
            score += pieceValue(captured.type) * 10
        }
        if (move.promotion != null) {
            score += 80
        }
        return score
    }

    private fun pieceValue(type: PieceType): Int = when (type) {
        PieceType.PAWN -> 1
        PieceType.KNIGHT, PieceType.BISHOP -> 3
        PieceType.ROOK -> 5
        PieceType.QUEEN -> 9
        PieceType.KING -> 0
    }
}
