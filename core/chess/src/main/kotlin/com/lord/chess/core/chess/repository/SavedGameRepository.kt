package com.lord.chess.core.chess.repository

import com.lord.chess.core.chess.model.GameOutcome
import com.lord.chess.core.chess.model.GameSnapshot
import kotlinx.coroutines.flow.Flow

interface SavedGameRepository {
    fun observeSavedGames(): Flow<List<SavedGameSummary>>

    fun observeSavedGameFen(gameId: String): Flow<String?>

    suspend fun saveSnapshot(
        gameId: String,
        mode: GameMode,
        snapshot: GameSnapshot,
        pgn: String = snapshot.history.joinToString(" ") { it.move.coordinateNotation },
    )

    suspend fun deleteSavedGame(gameId: String)
}

data class SavedGameSummary(
    val id: String,
    val mode: GameMode,
    val updatedAtEpochMillis: Long,
    val result: GameOutcome?,
    val moveCount: Int,
)

enum class GameMode {
    LOCAL,
    AI,
    TRAINING,
}
