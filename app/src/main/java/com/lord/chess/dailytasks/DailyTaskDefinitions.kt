package com.lord.chess.dailytasks

data class DailyTaskDefinition(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardXp: Int,
)

object DailyTaskDefinitions {
    fun tasksForToday(): List<DailyTaskDefinition> = listOf(
        DailyTaskDefinition(
            id = "solve_puzzles",
            title = "Решить 3 задачи",
            description = "Пройдите тренировки или решите тактические задания",
            target = 3,
            rewardXp = 30,
        ),
        DailyTaskDefinition(
            id = "win_game",
            title = "Выиграть партию",
            description = "Победите бота или соперника",
            target = 1,
            rewardXp = 40,
        ),
        DailyTaskDefinition(
            id = "play_games",
            title = "Сыграть 5 партий",
            description = "Завершите 5 партий в любом режиме",
            target = 5,
            rewardXp = 50,
        ),
        DailyTaskDefinition(
            id = "complete_training",
            title = "Пройти тренировку",
            description = "Завершите хотя бы одно тренировочное задание",
            target = 1,
            rewardXp = 25,
        ),
        DailyTaskDefinition(
            id = "checkmate",
            title = "Поставить мат",
            description = "Завершите партию матом",
            target = 1,
            rewardXp = 35,
        ),
        DailyTaskDefinition(
            id = "combination",
            title = "Выполнить комбинацию",
            description = "Решите задание с вилкой или двойным ударом",
            target = 1,
            rewardXp = 30,
        ),
    )
}
