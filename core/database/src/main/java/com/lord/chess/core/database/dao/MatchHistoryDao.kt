package com.lord.chess.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lord.chess.core.database.entity.MatchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchHistoryDao {
    @Query("SELECT * FROM match_history ORDER BY playedAtEpochMillis DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<MatchHistoryEntity>>

    @Query("SELECT * FROM match_history ORDER BY playedAtEpochMillis DESC")
    fun observeAll(): Flow<List<MatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(match: MatchHistoryEntity)

    @Query("DELETE FROM match_history")
    suspend fun clearAll()
}
