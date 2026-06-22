package com.lord.chess.core.stockfish

import android.content.Context
import com.lord.chess.core.chess.engine.GameEngine

class AdaptiveUciEngine(
    private val context: Context,
    gameEngine: GameEngine,
) : UciEngine {
    private val stockfish = StockfishEngine(context)
    private val localBot = LocalBotEngine(gameEngine)
    private var stockfishActive = false
    private var stockfishProbed = false

    override val usesNativeEngine: Boolean
        get() = stockfishActive

    override suspend fun bestMove(fen: String, config: EngineConfig): EngineMove {
        probeStockfish()
        if (stockfishActive) {
            return runCatching { stockfish.bestMove(fen, config) }.getOrElse {
                stockfish.close()
                stockfishActive = false
                localBot.bestMove(fen, config)
            }
        }
        return localBot.bestMove(fen, config)
    }

    override suspend fun newGame() {
        probeStockfish()
        if (stockfishActive) {
            runCatching { stockfish.newGame() }.onFailure {
                stockfish.close()
                stockfishActive = false
            }
        }
    }

    override fun close() {
        stockfish.close()
    }

    private suspend fun probeStockfish() {
        if (stockfishProbed) return
        stockfishProbed = true
        if (!StockfishEngine.isBinaryAvailable(context)) return
        stockfishActive = runCatching { stockfish.newGame() }.isSuccess
    }
}
