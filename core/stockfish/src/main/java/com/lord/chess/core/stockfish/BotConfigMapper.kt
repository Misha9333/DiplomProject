package com.lord.chess.core.stockfish

object BotConfigMapper {

    fun uciOptionCommands(config: EngineConfig): List<String> {
        val difficulty = config.difficulty
        return buildList {
            if (difficulty.useEloLimit) {
                add("setoption name UCI_LimitStrength value true")
                add("setoption name UCI_Elo value ${difficulty.elo.coerceIn(400, 3200)}")
            } else {
                add("setoption name UCI_LimitStrength value false")
                add("setoption name Skill Level value ${difficulty.skillLevel.coerceIn(0, 20)}")
            }

            val contempt = when (config.style) {
                AiStyle.AGGRESSIVE -> (difficulty.contempt + 15).coerceAtMost(100)
                AiStyle.SOLID -> (difficulty.contempt - 15).coerceAtLeast(-100)
                AiStyle.BALANCED -> difficulty.contempt
            }
            add("setoption name Contempt value ${contempt.coerceIn(-100, 100)}")
        }
    }

    fun goCommand(config: EngineConfig): String =
        if (config.moveTimeMillis > 0L) {
            "go movetime ${config.moveTimeMillis}"
        } else {
            "go depth ${config.depth.coerceIn(1, 30)}"
        }
}
