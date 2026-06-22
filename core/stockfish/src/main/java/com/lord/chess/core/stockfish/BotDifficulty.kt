package com.lord.chess.core.stockfish

enum class BotDifficulty(
    val displayName: String,
    val skillLevel: Int,
    val contempt: Int,
    val searchDepth: Int,
    val moveTimeMs: Long,
    val useEloLimit: Boolean,
    val elo: Int,
    val humanDelayMs: Long,
) {
    NOVICE("Новичок", 0, -20, 1, 150, false, 800, 500),
    BEGINNER("Начинающий", 3, -10, 3, 300, false, 1000, 650),
    INTERMEDIATE("Любитель", 8, 0, 6, 600, false, 1400, 800),
    ADVANCED("Продвинутый", 12, 10, 10, 900, false, 1700, 950),
    EXPERT("Эксперт", 16, 15, 14, 1_200, false, 2100, 1_100),
    MASTER("Мастер", 18, 20, 18, 1_800, false, 2500, 1_250),
    GRANDMASTER("Гроссмейстер", 20, 24, 22, 2_500, true, 2_800, 1_400),
    LEGEND("Легенда", 20, 30, 25, 4_000, true, 3_200, 1_500);

    companion object {
        val DEFAULT = INTERMEDIATE

        fun fromName(name: String?): BotDifficulty =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}

enum class AiStyle {
    BALANCED,
    AGGRESSIVE,
    SOLID,
}

data class EngineConfig(
    val difficulty: BotDifficulty = BotDifficulty.DEFAULT,
    val depth: Int = difficulty.searchDepth,
    val moveTimeMillis: Long = difficulty.moveTimeMs,
    val style: AiStyle = AiStyle.BALANCED,
)

data class EngineMove(
    val bestMove: String,
    val ponderMove: String? = null,
)
