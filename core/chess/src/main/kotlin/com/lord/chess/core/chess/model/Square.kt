package com.lord.chess.core.chess.model

data class Square(
    val file: Int,
    val rank: Int,
) {
    init {
        require(file in BOARD_RANGE) { "File must be in 0..7, was $file." }
        require(rank in BOARD_RANGE) { "Rank must be in 0..7, was $rank." }
    }

    val name: String
        get() = "${('a'.code + file).toChar()}${rank + 1}"

    fun offset(fileDelta: Int, rankDelta: Int): Square? {
        val nextFile = file + fileDelta
        val nextRank = rank + rankDelta
        return if (nextFile in BOARD_RANGE && nextRank in BOARD_RANGE) {
            Square(nextFile, nextRank)
        } else {
            null
        }
    }

    override fun toString(): String = name

    companion object {
        private val BOARD_RANGE = 0..7

        val all: List<Square> = (0..7).flatMap { rank ->
            (0..7).map { file -> Square(file, rank) }
        }

        fun fromName(name: String): Square {
            require(name.length == 2) { "Square must look like e4, was $name." }
            val file = name[0].lowercaseChar().code - 'a'.code
            val rank = name[1].digitToIntOrNull()?.minus(1) ?: -1
            require(file in BOARD_RANGE && rank in BOARD_RANGE) { "Invalid square $name." }
            return Square(file, rank)
        }
    }
}
