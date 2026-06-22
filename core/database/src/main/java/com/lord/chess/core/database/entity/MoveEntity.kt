package com.lord.chess.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "game_moves",
    foreignKeys = [
        ForeignKey(
            entity = SavedGameEntity::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("gameId")],
)
data class MoveEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val gameId: String,
    val ply: Int,
    val coordinateMove: String,
    val san: String?,
    val fenAfterMove: String,
    val createdAtEpochMillis: Long,
)
