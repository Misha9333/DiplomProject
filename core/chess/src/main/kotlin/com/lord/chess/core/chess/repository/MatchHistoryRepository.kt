package com.lord.chess.core.chess.repository

import com.lord.chess.core.chess.model.MatchHistoryEntry
import com.lord.chess.core.chess.model.ProfileStats
import kotlinx.coroutines.flow.Flow

interface MatchHistoryRepository {
    fun observeRecent(limit: Int = 50): Flow<List<MatchHistoryEntry>>

    fun observeStats(): Flow<ProfileStats>

    suspend fun insert(entry: MatchHistoryEntry)
}
