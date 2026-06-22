package com.lord.chess.feature.profile

import com.lord.chess.core.chess.model.MatchHistoryEntry
import com.lord.chess.core.chess.model.MatchResult
import com.lord.chess.core.chess.model.ProfileStats

data class ProfileUiState(
    val username: String = "Игрок",
    val avatarUri: String? = null,
    val eloRating: Int = 1200,
    val rankTitle: String = "Любитель",
    val registrationEpochMillis: Long = 0L,
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val winRatePercent: Float = 0f,
    val puzzlesSolved: Int = 0,
    val trainingsCompleted: Int = 0,
    val stats: ProfileStats = ProfileStats(),
    val matchHistory: List<MatchHistoryEntry> = emptyList(),
)

val MatchResult.labelRu: String
    get() = when (this) {
        MatchResult.WIN -> "Победа"
        MatchResult.LOSS -> "Поражение"
        MatchResult.DRAW -> "Ничья"
    }
