package com.lord.chess.core.chess.usecase

import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.Move

class PlayMoveUseCase(
    private val engine: GameEngine,
) {
    operator fun invoke(snapshot: GameSnapshot, move: Move): GameSnapshot = engine.play(snapshot, move)
}
