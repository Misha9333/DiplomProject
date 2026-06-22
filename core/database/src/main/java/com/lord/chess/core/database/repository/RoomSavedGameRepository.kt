package com.lord.chess.core.database.repository

import com.lord.chess.core.chess.engine.Fen
import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.model.GameOutcome
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.repository.GameMode
import com.lord.chess.core.chess.repository.SavedGameRepository
import com.lord.chess.core.chess.repository.SavedGameSummary
import com.lord.chess.core.database.dao.SavedGameDao
import com.lord.chess.core.database.entity.MoveEntity
import com.lord.chess.core.database.entity.SavedGameEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomSavedGameRepository(
    private val dao: SavedGameDao,
    private val clock: () -> Long = System::currentTimeMillis,
) : SavedGameRepository {
    private val engine = GameEngine()

    override fun observeSavedGames(): Flow<List<SavedGameSummary>> {
        return dao.observeSavedGames().map { games ->
            games.map { entity ->
                SavedGameSummary(
                    id = entity.id,
                    mode = entity.mode.toGameMode(),
                    updatedAtEpochMillis = entity.updatedAtEpochMillis,
                    result = entity.result?.toGameOutcome(),
                    moveCount = entity.pgn.split(" ").count { it.isNotBlank() },
                )
            }
        }
    }

    override fun observeSavedGameFen(gameId: String): Flow<String?> {
        return dao.observeSavedGame(gameId).map { it?.fen }
    }

    override suspend fun saveSnapshot(
        gameId: String,
        mode: GameMode,
        snapshot: GameSnapshot,
        pgn: String,
    ) {
        val now = clock()
        dao.upsertGame(
            SavedGameEntity(
                id = gameId,
                mode = mode.name,
                fen = Fen.encode(snapshot),
                pgn = pgn,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now,
                result = snapshot.status.outcome.takeUnless { it == GameOutcome.ONGOING }?.name,
            ),
        )
        dao.deleteMoves(gameId)
        dao.insertMoves(
            snapshot.history.mapIndexed { index, record ->
                MoveEntity(
                    gameId = gameId,
                    ply = index + 1,
                    coordinateMove = record.move.coordinateNotation,
                    san = null,
                    fenAfterMove = runCatching {
                        val beforeMove = GameSnapshot(
                            board = record.previousBoard,
                            sideToMove = record.previousSideToMove,
                            castlingRights = record.previousCastlingRights,
                            enPassantTarget = record.previousEnPassantTarget,
                            halfMoveClock = record.previousHalfMoveClock,
                            fullMoveNumber = record.previousFullMoveNumber,
                            status = record.previousStatus,
                        )
                        Fen.encode(engine.play(beforeMove, record.move))
                    }.getOrDefault(Fen.encode(snapshot)),
                    createdAtEpochMillis = now,
                )
            },
        )
    }

    override suspend fun deleteSavedGame(gameId: String) {
        dao.deleteGame(gameId)
    }

    private fun String.toGameMode(): GameMode {
        return GameMode.entries.firstOrNull { it.name == this } ?: GameMode.LOCAL
    }

    private fun String.toGameOutcome(): GameOutcome? {
        return GameOutcome.entries.firstOrNull { it.name == this }
    }
}
