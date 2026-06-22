package com.lord.chess.feature.home

data class HomeUiState(
    val username: String = "Игрок",
    val rankTitle: String = "Любитель",
    val eloRating: Int = 1200,
    val dailyTasksCompleted: Int = 0,
    val dailyTasksTotal: Int = 6,
    val dailyChallengeTitle: String = "Задачи дня",
    val dailyChallengeDifficulty: String = "0/6 выполнено",
)
