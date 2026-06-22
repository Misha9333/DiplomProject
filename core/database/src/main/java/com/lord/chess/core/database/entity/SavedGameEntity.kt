package com.lord.chess.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_games")
data class SavedGameEntity(
    @PrimaryKey val id: String,
    val mode: String,
    val fen: String,
    val pgn: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val result: String?,
)
