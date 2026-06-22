package com.lord.chess.core.chess.usecase

import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.Square

class GetLegalMovesForSquareUseCase(
    private val engine: GameEngine,
) {
    operator fun invoke(snapshot: GameSnapshot, square: Square): List<Move> {
        return engine.legalMovesFrom(snapshot, square)
    }
}
