package com.lord.chess.feature.training

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lord.chess.core.chess.engine.GameEngine
import com.lord.chess.core.chess.model.GameSnapshot
import com.lord.chess.core.chess.model.GameStatus
import com.lord.chess.core.chess.model.Move
import com.lord.chess.core.chess.model.Square
import com.lord.chess.core.chess.usecase.GetLegalMovesForSquareUseCase
import com.lord.chess.core.datastore.UserSettingsDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TrainingPlayUiState(
    val exercise: TrainingExercise? = null,
    val snapshot: GameSnapshot? = null,
    val selectedSquare: Square? = null,
    val legalMoves: List<Move> = emptyList(),
    val attemptedMoves: List<Move> = emptyList(),
    val feedback: String? = null,
    val isSolved: Boolean = false,
    val showExplanation: Boolean = false,
    val error: Boolean = false,
)

@HiltViewModel
class TrainingPlayViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getLegalMovesForSquareUseCase: GetLegalMovesForSquareUseCase,
    private val userSettingsDataSource: UserSettingsDataSource,
    private val gameEngine: GameEngine,
    private val solutionVerifier: SolutionVerifier,
) : ViewModel() {
    private val exerciseId: String = savedStateHandle["exerciseId"] ?: ""

    private val _uiState = MutableStateFlow(TrainingPlayUiState())
    val uiState: StateFlow<TrainingPlayUiState> = _uiState

    init {
        val exercise = TrainingCatalog.byId(exerciseId)
        if (exercise == null) {
            _uiState.value = TrainingPlayUiState(feedback = "Задание не найдено", error = true)
        } else {
            loadInitialSnapshot(exercise)
                .onSuccess { snapshot ->
                    _uiState.value = TrainingPlayUiState(
                        exercise = exercise,
                        snapshot = snapshot,
                    )
                }
                .onFailure {
                    _uiState.value = TrainingPlayUiState(
                        exercise = exercise,
                        feedback = "Не удалось открыть задание. Попробуйте выбрать другую тренировку.",
                        error = true,
                    )
                }
        }
    }

    fun onSquareTapped(square: Square) {
        val state = _uiState.value
        val exercise = state.exercise ?: return
        val snapshot = state.snapshot ?: return
        if (state.isSolved) return

        val selected = state.selectedSquare
        if (selected == null) {
            val piece = snapshot.board.pieceAt(square)
            if (piece?.color != snapshot.sideToMove) {
                _uiState.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
                return
            }
            val legalMoves = runCatching { getLegalMovesForSquareUseCase(snapshot, square) }
                .getOrElse {
                    _uiState.update {
                        it.copy(
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            feedback = "Не удалось получить доступные ходы для этой позиции.",
                            error = true,
                        )
                    }
                    return
                }
            if (legalMoves.isEmpty()) {
                _uiState.update {
                    it.copy(
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        feedback = "У этой фигуры нет доступных ходов.",
                        error = false,
                    )
                }
                return
            }
            _uiState.update {
                it.copy(
                    selectedSquare = square,
                    legalMoves = legalMoves,
                    feedback = null,
                    error = false,
                )
            }
            return
        }

        val move = state.legalMoves.firstOrNull { it.to == square } ?: run {
            _uiState.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
            return
        }

        val attempted = state.attemptedMoves + move
        when (val result = solutionVerifier.verify(exercise, attempted)) {
            VerificationResult.Incorrect -> {
                _uiState.update {
                    it.copy(
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        attemptedMoves = emptyList(),
                        snapshot = loadInitialSnapshot(exercise).getOrElse { snapshot },
                        feedback = exercise.failureMessage,
                        error = true,
                        showExplanation = false,
                    )
                }
            }
            is VerificationResult.Partial -> {
                _uiState.update {
                    it.copy(
                        snapshot = result.snapshot,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        attemptedMoves = attempted,
                        feedback = "Верно! Продолжайте.",
                        error = false,
                    )
                }
            }
            is VerificationResult.Solved -> {
                viewModelScope.launch {
                    runCatching {
                        userSettingsDataSource.markExerciseCompleted(exercise.id, exercise.xpReward)
                        userSettingsDataSource.incrementDailyProgress("solve_puzzles")
                        userSettingsDataSource.incrementDailyProgress("complete_training")
                        if (exercise.tag == PuzzleTag.FORK) {
                            userSettingsDataSource.incrementDailyProgress("combination")
                        }
                    }.onFailure {
                        _uiState.update {
                            it.copy(
                                feedback = "Задание решено, но прогресс не удалось сохранить.",
                                error = true,
                            )
                        }
                    }
                }
                _uiState.update {
                    it.copy(
                        snapshot = result.finalSnapshot,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        attemptedMoves = attempted,
                        feedback = exercise.successMessage,
                        isSolved = true,
                        showExplanation = true,
                        error = false,
                    )
                }
            }
            is VerificationResult.Error -> {
                _uiState.update {
                    it.copy(
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        feedback = result.message,
                        error = true,
                    )
                }
            }
        }
    }

    fun dismissExplanation() {
        _uiState.update { it.copy(showExplanation = false) }
    }

    private fun loadInitialSnapshot(exercise: TrainingExercise): Result<GameSnapshot> =
        runCatching { gameEngine.fromFen(exercise.fen).copy(status = GameStatus.ongoing) }
}
