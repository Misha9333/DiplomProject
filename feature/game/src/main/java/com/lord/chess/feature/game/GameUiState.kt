package com.lord.chess.feature.game

import com.lord.chess.core.chess.model.GameOutcome
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.Piece
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.Square
import com.lord.chess.core.datastore.AnimationSpeed
import com.lord.chess.core.datastore.AudioSettings
import com.lord.chess.core.datastore.BoardTheme
import com.lord.chess.core.datastore.PieceSet
import com.lord.chess.core.stockfish.BotDifficulty

data class GameUiState(
    val snapshot: GameSnapshot,
    val clock: ChessClockState = ChessClockState(),
    val selectedSquare: Square? = null,
    val legalMovesForSelection: List<Move> = emptyList(),
    val boardFlipped: Boolean = false,
    val autoRotateBoard: Boolean = false,
    val gameMode: GameMode = GameMode.PLAYER_VS_PLAYER,
    val botDifficulty: BotDifficulty = BotDifficulty.INTERMEDIATE,
    val playerColor: PieceColor = PieceColor.WHITE,
    val isBotThinking: Boolean = false,
    val boardTheme: BoardTheme = BoardTheme.CLASSIC,
    val pieceSet: PieceSet = PieceSet.MODERN,
    val animationSpeed: AnimationSpeed = AnimationSpeed.NORMAL,
    val audioSettings: AudioSettings = AudioSettings(),
    val vibrationEnabled: Boolean = true,
    val highlightLegalMoves: Boolean = true,
    val showCoordinates: Boolean = true,
    val botEngineLabel: String? = null,
    val engineError: String? = null,
    val gameStartedAtMillis: Long = System.currentTimeMillis(),
) {
    val capturedByWhite: List<Piece>
        get() = capturedPieces(PieceColor.BLACK)

    val capturedByBlack: List<Piece>
        get() = capturedPieces(PieceColor.WHITE)

    val isGameOver: Boolean
        get() = snapshot.status.outcome != GameOutcome.ONGOING

    val isCheck: Boolean
        get() = snapshot.status.checkedKing != null

    val checkKing: PieceColor?
        get() = snapshot.status.checkedKing

    val winner: PieceColor?
        get() = snapshot.status.winner

    val isPlayerTurn: Boolean
        get() = snapshot.sideToMove == playerColor && !isGameOver

    val isBotTurn: Boolean
        get() = gameMode == GameMode.PLAYER_VS_AI &&
            snapshot.sideToMove != playerColor &&
            !isGameOver

    val statusText: String
        get() = when (snapshot.status.outcome) {
            GameOutcome.ONGOING -> {
                when {
                    isBotThinking -> "Бот думает..."
                    snapshot.status.checkedKing != null ->
                        "Королю ${snapshot.status.checkedKing!!.labelGenitive} шах"
                    else -> "Ход ${snapshot.sideToMove.labelGenitive}"
                }
            }
            GameOutcome.CHECKMATE -> "Мат. Победа ${winner?.labelGenitive.orEmpty()}"
            GameOutcome.STALEMATE -> "Пат"
            GameOutcome.DRAW_FIFTY_MOVE -> "Ничья (правило 50 ходов)"
            GameOutcome.DRAW_INSUFFICIENT_MATERIAL -> "Ничья (недостаточно материала)"
            GameOutcome.TIMEOUT -> "Время вышло. Победа ${winner?.labelGenitive.orEmpty()}"
        }

    val checkmateResultTitle: String?
        get() = if (snapshot.status.outcome == GameOutcome.CHECKMATE) {
            when {
                gameMode == GameMode.PLAYER_VS_AI && winner == playerColor -> "Поздравляем, победа!"
                gameMode == GameMode.PLAYER_VS_AI -> "Поражение"
                else -> "Шах и мат"
            }
        } else {
            null
        }

    val checkmateResultMessage: String?
        get() = if (snapshot.status.outcome == GameOutcome.CHECKMATE) {
            when {
                gameMode == GameMode.PLAYER_VS_AI && winner == playerColor ->
                    "Вы поставили мат сопернику. Отличная партия!"
                gameMode == GameMode.PLAYER_VS_AI ->
                    "Соперник поставил вам мат. Попробуйте ещё раз в новой партии."
                else ->
                    "Победа ${winner?.labelGenitive.orEmpty()}."
            }
        } else {
            null
        }

    private fun capturedPieces(color: PieceColor): List<Piece> {
        return snapshot.history.mapNotNull { record ->
            record.capturedPiece?.takeIf { it.color == color }
        }
    }
}

val PieceColor.label: String
    get() = if (this == PieceColor.WHITE) "Белые" else "Чёрные"

val PieceColor.labelGenitive: String
    get() = if (this == PieceColor.WHITE) "белых" else "чёрных"

enum class GameMode {
    PLAYER_VS_PLAYER,
    PLAYER_VS_AI,
}
