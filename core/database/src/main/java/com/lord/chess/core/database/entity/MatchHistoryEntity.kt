package com.lord.chess.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "match_history",
    indices = [
        Index("playedAtEpochMillis"),
        Index("result"),
    ],
)
data class MatchHistoryEntity(
    @PrimaryKey val id: String,
    val mode: String,
    val opponentName: String,
    val playerColor: String,
    val botDifficulty: String?,
    val result: String,
    val endReason: String,
    val playerEloBefore: Int,
    val playerEloAfter: Int,
    val eloDelta: Int,
    val moveCount: Int,
    val durationSeconds: Long,
    val pgn: String,
    val fenFinal: String,
    val playedAtEpochMillis: Long,
)
