package com.lord.chess.core.database.repository

import com.lord.chess.core.chess.model.MatchHistoryEntry
import com.lord.chess.core.chess.model.MatchResult
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.ProfileStats
import com.lord.chess.core.chess.repository.MatchHistoryRepository
import com.lord.chess.core.database.dao.MatchHistoryDao
import com.lord.chess.core.database.entity.MatchHistoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomMatchHistoryRepository(
    private val dao: MatchHistoryDao,
) : MatchHistoryRepository {

    override fun observeRecent(limit: Int): Flow<List<MatchHistoryEntry>> =
        dao.observeRecent(limit).map { entities -> entities.map(::toDomain) }

    override fun observeStats(): Flow<ProfileStats> =
        dao.observeAll().map { entries ->
            val total = entries.size
            val wins = entries.count { it.result == MatchResult.WIN.name }
            ProfileStats(
                totalGames = total,
                wins = wins,
                highestWinStreak = computeHighestWinStreak(entries),
            )
        }

    override suspend fun insert(entry: MatchHistoryEntry) {
        dao.insert(toEntity(entry))
    }

    private fun computeHighestWinStreak(entries: List<MatchHistoryEntity>): Int {
        val sorted = entries.sortedBy { it.playedAtEpochMillis }
        var current = 0
        var best = 0
        sorted.forEach { match ->
            if (match.result == MatchResult.WIN.name) {
                current++
                best = maxOf(best, current)
            } else {
                current = 0
            }
        }
        return best
    }

    private fun toDomain(entity: MatchHistoryEntity): MatchHistoryEntry =
        MatchHistoryEntry(
            id = entity.id,
            mode = entity.mode,
            opponentName = entity.opponentName,
            playerColor = if (entity.playerColor == "WHITE") PieceColor.WHITE else PieceColor.BLACK,
            botDifficulty = entity.botDifficulty,
            result = MatchResult.valueOf(entity.result),
            endReason = entity.endReason,
            playerEloBefore = entity.playerEloBefore,
            playerEloAfter = entity.playerEloAfter,
            eloDelta = entity.eloDelta,
            moveCount = entity.moveCount,
            durationSeconds = entity.durationSeconds,
            pgn = entity.pgn,
            fenFinal = entity.fenFinal,
            playedAtEpochMillis = entity.playedAtEpochMillis,
        )

    private fun toEntity(entry: MatchHistoryEntry): MatchHistoryEntity =
        MatchHistoryEntity(
            id = entry.id,
            mode = entry.mode,
            opponentName = entry.opponentName,
            playerColor = entry.playerColor.name,
            botDifficulty = entry.botDifficulty,
            result = entry.result.name,
            endReason = entry.endReason,
            playerEloBefore = entry.playerEloBefore,
            playerEloAfter = entry.playerEloAfter,
            eloDelta = entry.eloDelta,
            moveCount = entry.moveCount,
            durationSeconds = entry.durationSeconds,
            pgn = entry.pgn,
            fenFinal = entry.fenFinal,
            playedAtEpochMillis = entry.playedAtEpochMillis,
        )
}
