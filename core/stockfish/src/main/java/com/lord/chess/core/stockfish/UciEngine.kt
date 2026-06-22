package com.lord.chess.core.stockfish

interface UciEngine : AutoCloseable {
    val usesNativeEngine: Boolean get() = false

    suspend fun bestMove(fen: String, config: EngineConfig): EngineMove

    suspend fun newGame()
}
