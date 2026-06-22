package com.lord.chess.core.chess.model

data class MatchHistoryEntry(
    val id: String,
    val mode: String,
    val opponentName: String,
    val playerColor: PieceColor,
    val botDifficulty: String?,
    val result: MatchResult,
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

enum class MatchResult {
    WIN,
    LOSS,
    DRAW,
}

data class ProfileStats(
    val totalGames: Int = 0,
    val wins: Int = 0,
    val highestWinStreak: Int = 0,
) {
    val winRatePercent: Float
        get() = if (totalGames == 0) 0f else wins * 100f / totalGames
}
