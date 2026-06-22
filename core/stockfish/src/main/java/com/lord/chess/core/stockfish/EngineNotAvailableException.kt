package com.lord.chess.core.stockfish

class EngineNotAvailableException(
    message: String = "Бинарник Stockfish не найден в сборке.",
) : Exception(message)
