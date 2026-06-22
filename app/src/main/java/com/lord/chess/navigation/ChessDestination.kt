package com.lord.chess.navigation

sealed class ChessDestination(val route: String) {
    data object Home : ChessDestination("home")

    data object GameSelection : ChessDestination("game_selection")

    data object Game : ChessDestination("game/{mode}/{difficulty}") {
        fun createRoute(mode: String, difficulty: String = "INTERMEDIATE"): String =
            "game/$mode/$difficulty"
    }

    data object Profile : ChessDestination("profile")

    data object ProfileEdit : ChessDestination("profile_edit")

    data object Settings : ChessDestination("settings")

    data object TrainingList : ChessDestination("training_list")

    data object TrainingPlay : ChessDestination("training_play/{exerciseId}") {
        fun createRoute(exerciseId: String): String = "training_play/$exerciseId"
    }

    data object DailyTasks : ChessDestination("daily_tasks")

    data object Download : ChessDestination("download")

    companion object {
        const val MODE_ARG = "mode"
        const val DIFFICULTY_ARG = "difficulty"
        const val EXERCISE_ID_ARG = "exerciseId"
    }
}
