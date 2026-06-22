package com.lord.chess.feature.game

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lord.chess.core.chess.engine.Fen
import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.engine.UciMoveParser
import com.lord.chess.core.chess.model.GameOutcome
import com.lord.chess.core.chess.model.GameStatus
import com.lord.chess.core.chess.model.MatchHistoryEntry
import com.lord.chess.core.chess.model.MatchResult
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.Square
import com.lord.chess.core.chess.repository.MatchHistoryRepository
import com.lord.chess.core.chess.usecase.GetLegalMovesForSquareUseCase
import com.lord.chess.core.chess.usecase.NewGameUseCase
import com.lord.chess.core.chess.usecase.PlayMoveUseCase
import com.lord.chess.core.chess.usecase.UndoMoveUseCase
import com.lord.chess.core.datastore.UserSettingsDataSource
import com.lord.chess.core.stockfish.BotDifficulty
import com.lord.chess.core.stockfish.EngineConfig
import com.lord.chess.core.stockfish.UciEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class GameViewModel @Inject constructor(
    private val newGameUseCase: NewGameUseCase,
    private val playMoveUseCase: PlayMoveUseCase,
    private val getLegalMovesForSquareUseCase: GetLegalMovesForSquareUseCase,
    private val undoMoveUseCase: UndoMoveUseCase,
    private val uciEngine: UciEngine,
    private val gameEngine: GameEngine,
    private val matchHistoryRepository: MatchHistoryRepository,
    private val userSettingsDataSource: UserSettingsDataSource,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        GameUiState(snapshot = newGameUseCase()),
    )
    val uiState: StateFlow<GameUiState> = _uiState

    private var matchSaved = false

    init {
        startClockTicker()
        viewModelScope.launch {
            userSettingsDataSource.settings.collect { settings ->
                _uiState.update { state ->
                    state.copy(
                        autoRotateBoard = settings.gameplay.autoRotateBoard,
                        boardTheme = settings.ui.boardTheme,
                        pieceSet = settings.ui.pieceSet,
                        animationSpeed = settings.ui.animationSpeed,
                        audioSettings = settings.audio,
                        vibrationEnabled = settings.accessibility.vibrationEnabled,
                        highlightLegalMoves = settings.ui.highlightLegalMoves,
                        showCoordinates = settings.ui.showCoordinates,
                        botDifficulty = BotDifficulty.fromName(settings.ai.botDifficulty),
                    )
                }
            }
        }
    }

    fun configure(
        mode: GameMode,
        botDifficulty: BotDifficulty = BotDifficulty.INTERMEDIATE,
        playerColor: PieceColor = PieceColor.WHITE,
    ) {
        matchSaved = false
        viewModelScope.launch {
            val settings = userSettingsDataSource.settings.first()
            _uiState.value = GameUiState(
                snapshot = newGameUseCase(),
                clock = ChessClockState.create(
                    minutes = settings.gameplay.defaultTimeMinutes,
                    incrementSeconds = settings.gameplay.incrementSeconds,
                ),
                gameMode = mode,
                botDifficulty = botDifficulty,
                playerColor = playerColor,
                boardFlipped = playerColor == PieceColor.BLACK,
                autoRotateBoard = settings.gameplay.autoRotateBoard,
                boardTheme = settings.ui.boardTheme,
                pieceSet = settings.ui.pieceSet,
                animationSpeed = settings.ui.animationSpeed,
                audioSettings = settings.audio,
                vibrationEnabled = settings.accessibility.vibrationEnabled,
                highlightLegalMoves = settings.ui.highlightLegalMoves,
                showCoordinates = settings.ui.showCoordinates,
                gameStartedAtMillis = System.currentTimeMillis(),
                engineError = null,
            )
            if (mode != GameMode.PLAYER_VS_AI) return@launch

            runCatching {
                withContext(Dispatchers.IO) { uciEngine.newGame() }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(engineError = "Ошибка движка: ${error.message ?: "неизвестная"}")
                }
            }
            _uiState.update { state ->
                state.copy(
                    botEngineLabel = if (uciEngine.usesNativeEngine) "Stockfish" else "Встроенный бот",
                )
            }
            maybeRequestBotMove()
        }
    }

    fun onSquareTapped(square: Square) {
        val state = _uiState.value
        if (state.isBotThinking || state.isGameOver) return
        if (state.gameMode == GameMode.PLAYER_VS_AI && !state.isPlayerTurn) return

        var movePlayed = false
        _uiState.update { current ->
            if (current.snapshot.status.isGameOver) return@update current

            val selected = current.selectedSquare
            if (selected == null) {
                return@update selectSquare(current, square)
            }

            val move = current.legalMovesForSelection.firstOrNull { it.to == square }
            if (move != null) {
                movePlayed = true
                return@update applyMove(current, move)
            }

            selectSquare(current, square)
        }
        if (movePlayed) maybeRequestBotMove()
    }

    fun onMoveDragged(from: Square, to: Square) {
        val state = _uiState.value
        if (state.isBotThinking || state.isGameOver) return
        if (state.gameMode == GameMode.PLAYER_VS_AI && !state.isPlayerTurn) return

        val move = getLegalMovesForSquareUseCase(state.snapshot, from).firstOrNull { it.to == to } ?: return
        _uiState.update { current -> applyMove(current, move) }
        maybeRequestBotMove()
    }

    fun newGame() {
        val current = _uiState.value
        configure(current.gameMode, current.botDifficulty, current.playerColor)
    }

    fun undoMove() {
        _uiState.update { state ->
            val previous = undoMoveUseCase(state.snapshot) ?: return@update state
            state.copy(
                snapshot = previous,
                selectedSquare = null,
                legalMovesForSelection = emptyList(),
                boardFlipped = if (state.autoRotateBoard) {
                    previous.sideToMove == PieceColor.BLACK
                } else {
                    state.boardFlipped
                },
            )
        }
    }

    fun toggleBoard() {
        _uiState.update { state ->
            state.copy(boardFlipped = !state.boardFlipped, autoRotateBoard = false)
        }
    }

    fun toggleAutoRotate() {
        val enabled = !_uiState.value.autoRotateBoard
        _uiState.update { state ->
            state.copy(
                autoRotateBoard = enabled,
                boardFlipped = if (enabled) state.snapshot.sideToMove == PieceColor.BLACK else state.boardFlipped,
            )
        }
        viewModelScope.launch {
            userSettingsDataSource.setAutoRotateBoard(enabled)
        }
    }

    private fun applyMove(state: GameUiState, move: Move): GameUiState {
        val nextSnapshot = playMoveUseCase(state.snapshot, move)
        val nextState = state.copy(
            snapshot = nextSnapshot,
            clock = state.clock.addIncrement(state.snapshot.sideToMove),
            selectedSquare = null,
            legalMovesForSelection = emptyList(),
            boardFlipped = if (state.autoRotateBoard) {
                nextSnapshot.sideToMove == PieceColor.BLACK
            } else {
                state.boardFlipped
            },
        )
        if (nextState.isGameOver) {
            persistMatchResult(nextState)
        }
        return nextState
    }

    private fun maybeRequestBotMove() {
        val state = _uiState.value
        if (!state.isBotTurn || state.isBotThinking) return

        viewModelScope.launch {
            _uiState.update { it.copy(isBotThinking = true, engineError = null) }
            delay(state.botDifficulty.humanDelayMs)

            val current = _uiState.value
            if (!current.isBotTurn) {
                _uiState.update { it.copy(isBotThinking = false) }
                return@launch
            }

            val move = runCatching {
                withContext(Dispatchers.IO) {
                    val fen = Fen.encode(current.snapshot)
                    val engineMove = uciEngine.bestMove(
                        fen,
                        EngineConfig(difficulty = current.botDifficulty),
                    )
                    UciMoveParser.resolveLegalMove(current.snapshot, engineMove.bestMove, gameEngine)
                }
            }.getOrElse { error ->
                _uiState.update {
                    it.copy(
                        isBotThinking = false,
                        engineError = "Не удалось получить ход бота: ${error.message ?: "неизвестная ошибка"}",
                    )
                }
                return@launch
            }

            if (move != null) {
                _uiState.update { applyMove(it, move).copy(isBotThinking = false) }
            } else {
                _uiState.update {
                    it.copy(
                        isBotThinking = false,
                        engineError = "Бот вернул некорректный ход.",
                    )
                }
            }
        }
    }

    private fun persistMatchResult(state: GameUiState) {
        if (matchSaved || state.gameMode != GameMode.PLAYER_VS_AI) return
        matchSaved = true

        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val settings = userSettingsDataSource.settings.first()

                val playerWon = state.winner == state.playerColor
                val isDraw = state.snapshot.status.outcome in setOf(
                    GameOutcome.STALEMATE,
                    GameOutcome.DRAW_FIFTY_MOVE,
                    GameOutcome.DRAW_INSUFFICIENT_MATERIAL,
                )
                val result = when {
                    isDraw -> MatchResult.DRAW
                    playerWon -> MatchResult.WIN
                    else -> MatchResult.LOSS
                }
                val eloDelta = when (result) {
                    MatchResult.WIN -> 15
                    MatchResult.LOSS -> -12
                    MatchResult.DRAW -> 3
                }
                val newElo = (settings.profile.eloRating + eloDelta).coerceAtLeast(400)
                val engineName = state.botEngineLabel ?: "Бот"

                matchHistoryRepository.insert(
                    MatchHistoryEntry(
                        id = UUID.randomUUID().toString(),
                        mode = "BOT",
                        opponentName = "$engineName (${state.botDifficulty.displayName})",
                        playerColor = state.playerColor,
                        botDifficulty = state.botDifficulty.name,
                        result = result,
                        endReason = state.snapshot.status.outcome.name,
                        playerEloBefore = settings.profile.eloRating,
                        playerEloAfter = newElo,
                        eloDelta = eloDelta,
                        moveCount = state.snapshot.history.size,
                        durationSeconds = (System.currentTimeMillis() - state.gameStartedAtMillis) / 1_000L,
                        pgn = buildSimplePgn(state),
                        fenFinal = Fen.encode(state.snapshot),
                        playedAtEpochMillis = System.currentTimeMillis(),
                    ),
                )

                userSettingsDataSource.updateProfile { profile ->
                    profile.copy(
                        eloRating = newElo,
                        gamesPlayed = profile.gamesPlayed + 1,
                        wins = profile.wins + if (playerWon) 1 else 0,
                        rankTitle = rankForElo(newElo),
                    )
                }
                if (playerWon) {
                    userSettingsDataSource.incrementDailyProgress("win_game")
                }
                if (state.snapshot.status.outcome == GameOutcome.CHECKMATE && playerWon) {
                    userSettingsDataSource.incrementDailyProgress("checkmate")
                }
                userSettingsDataSource.incrementDailyProgress("play_games")
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            var lastTick = SystemClock.elapsedRealtime()
            while (isActive) {
                delay(250L)
                val now = SystemClock.elapsedRealtime()
                val elapsed = now - lastTick
                lastTick = now

                _uiState.update { state ->
                    if (state.snapshot.status.isGameOver || state.snapshot.history.isEmpty()) return@update state

                    val clock = state.clock.tick(state.snapshot.sideToMove, elapsed)
                    val activeRemaining = clock.remainingMillis(state.snapshot.sideToMove)
                    if (activeRemaining > 0L) return@update state.copy(clock = clock)

                    val timedOut = state.copy(
                        clock = clock,
                        snapshot = state.snapshot.copy(
                            status = GameStatus(
                                outcome = GameOutcome.TIMEOUT,
                                winner = state.snapshot.sideToMove.opposite,
                            ),
                        ),
                    )
                    persistMatchResult(timedOut)
                    timedOut
                }
            }
        }
    }

    private fun selectSquare(state: GameUiState, square: Square): GameUiState {
        val piece = state.snapshot.board.pieceAt(square)
        if (piece?.color != state.snapshot.sideToMove) {
            return state.copy(selectedSquare = null, legalMovesForSelection = emptyList())
        }
        val legalMoves = getLegalMovesForSquareUseCase(state.snapshot, square)
        return state.copy(
            selectedSquare = square,
            legalMovesForSelection = legalMoves,
        )
    }

    private fun buildSimplePgn(state: GameUiState): String =
        state.snapshot.history.joinToString(" ") { it.move.coordinateNotation }

    private fun rankForElo(elo: Int): String = when {
        elo >= 2400 -> "Гроссмейстер"
        elo >= 2000 -> "Эксперт"
        elo >= 1600 -> "Продвинутый"
        elo >= 1200 -> "Любитель"
        else -> "Начинающий"
    }
}
