package com.lord.chess.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lord.chess.core.database.entity.MoveEntity
import com.lord.chess.core.database.entity.SavedGameEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedGameDao {
    @Query("SELECT * FROM saved_games ORDER BY updatedAtEpochMillis DESC")
    fun observeSavedGames(): Flow<List<SavedGameEntity>>

    @Query("SELECT * FROM saved_games WHERE id = :gameId LIMIT 1")
    fun observeSavedGame(gameId: String): Flow<SavedGameEntity?>

    @Query("SELECT * FROM game_moves WHERE gameId = :gameId ORDER BY ply ASC")
    fun observeMoves(gameId: String): Flow<List<MoveEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGame(game: SavedGameEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoves(moves: List<MoveEntity>)

    @Query("DELETE FROM game_moves WHERE gameId = :gameId")
    suspend fun deleteMoves(gameId: String)

    @Query("DELETE FROM saved_games WHERE id = :gameId")
    suspend fun deleteGame(gameId: String)
}
