package com.lord.chess.feature.game

import com.lord.chess.core.chess.model.PieceColor

private const val DefaultClockMillis = 10 * 60 * 1_000L

data class ChessClockState(
    val whiteRemainingMillis: Long = DefaultClockMillis,
    val blackRemainingMillis: Long = DefaultClockMillis,
    val incrementMillis: Long = 0L,
) {
    fun tick(activeColor: PieceColor, elapsedMillis: Long): ChessClockState {
        return when (activeColor) {
            PieceColor.WHITE -> copy(whiteRemainingMillis = (whiteRemainingMillis - elapsedMillis).coerceAtLeast(0L))
            PieceColor.BLACK -> copy(blackRemainingMillis = (blackRemainingMillis - elapsedMillis).coerceAtLeast(0L))
        }
    }

    fun addIncrement(color: PieceColor): ChessClockState {
        if (incrementMillis <= 0L) return this
        return when (color) {
            PieceColor.WHITE -> copy(whiteRemainingMillis = whiteRemainingMillis + incrementMillis)
            PieceColor.BLACK -> copy(blackRemainingMillis = blackRemainingMillis + incrementMillis)
        }
    }

    fun remainingMillis(color: PieceColor): Long {
        return if (color == PieceColor.WHITE) whiteRemainingMillis else blackRemainingMillis
    }

    companion object {
        fun create(minutes: Int, incrementSeconds: Int): ChessClockState {
            val initialMillis = minutes.coerceIn(1, 180) * 60 * 1_000L
            return ChessClockState(
                whiteRemainingMillis = initialMillis,
                blackRemainingMillis = initialMillis,
                incrementMillis = incrementSeconds.coerceIn(0, 60) * 1_000L,
            )
        }
    }
}
