package com.lord.chess.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lord.chess.core.database.dao.MatchHistoryDao
import com.lord.chess.core.database.dao.SavedGameDao
import com.lord.chess.core.database.entity.MatchHistoryEntity
import com.lord.chess.core.database.entity.MoveEntity
import com.lord.chess.core.database.entity.SavedGameEntity

@Database(
    entities = [
        SavedGameEntity::class,
        MoveEntity::class,
        MatchHistoryEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class ChessDatabase : RoomDatabase() {
    abstract fun savedGameDao(): SavedGameDao

    abstract fun matchHistoryDao(): MatchHistoryDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS match_history (
                        id TEXT NOT NULL PRIMARY KEY,
                        mode TEXT NOT NULL,
                        opponentName TEXT NOT NULL,
                        playerColor TEXT NOT NULL,
                        botDifficulty TEXT,
                        result TEXT NOT NULL,
                        endReason TEXT NOT NULL,
                        playerEloBefore INTEGER NOT NULL,
                        playerEloAfter INTEGER NOT NULL,
                        eloDelta INTEGER NOT NULL,
                        moveCount INTEGER NOT NULL,
                        durationSeconds INTEGER NOT NULL,
                        pgn TEXT NOT NULL,
                        fenFinal TEXT NOT NULL,
                        playedAtEpochMillis INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_match_history_playedAtEpochMillis ON match_history(playedAtEpochMillis)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_match_history_result ON match_history(result)",
                )
            }
        }
    }
}
