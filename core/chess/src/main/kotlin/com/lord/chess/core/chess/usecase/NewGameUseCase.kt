package com.lord.chess.core.chess.usecase

import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.model.GameSnapshot

class NewGameUseCase(
    private val engine: GameEngine,
) {
    operator fun invoke(): GameSnapshot = engine.newGame()
}
