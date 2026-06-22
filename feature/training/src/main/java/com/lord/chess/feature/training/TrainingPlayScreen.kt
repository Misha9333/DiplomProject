package com.lord.chess.feature.training

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lord.chess.core.chess.model.GameOutcome
import com.lord.chess.core.datastore.AnimationSpeed
import com.lord.chess.core.datastore.BoardTheme
import com.lord.chess.core.datastore.PieceSet
import com.lord.chess.feature.game.components.ChessBoard
import com.lord.chess.feature.game.theme.ChessThemes

@Composable
fun TrainingPlayRoute(
    onBack: () -> Unit,
    viewModel: TrainingPlayViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TrainingPlayScreen(
        state = state,
        onSquareClick = viewModel::onSquareTapped,
        onDismissExplanation = viewModel::dismissExplanation,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingPlayScreen(
    state: TrainingPlayUiState,
    onSquareClick: (com.lord.chess.core.chess.model.Square) -> Unit,
    onDismissExplanation: () -> Unit,
    onBack: () -> Unit,
) {
    val exercise = state.exercise
    val snapshot = state.snapshot
    val theme = ChessThemes.fromBoardTheme(BoardTheme.CLASSIC)

    if (state.showExplanation && exercise != null) {
        AlertDialog(
            onDismissRequest = onDismissExplanation,
            title = { Text(if (state.isSolved) "Задание выполнено" else "Подсказка") },
            text = { Text(exercise.explanation) },
            confirmButton = {
                TextButton(onClick = onDismissExplanation) { Text("Понятно") }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exercise?.title ?: "Тренировка") },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            exercise?.let {
                Text(
                    text = it.description,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                ) {
                    Text(
                        text = "Цель: ${it.goal}",
                        modifier = Modifier.padding(12.dp),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            state.feedback?.let { msg ->
                Text(
                    text = msg,
                    color = if (state.error) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    fontWeight = FontWeight.Medium,
                )
            }

            if (snapshot != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                ) {
                    ChessBoard(
                        snapshot = snapshot,
                        theme = theme,
                        selectedSquare = state.selectedSquare,
                        legalMoves = state.legalMoves,
                        boardFlipped = snapshot.sideToMove == com.lord.chess.core.chess.model.PieceColor.BLACK,
                        isCheck = snapshot.status.checkedKing != null,
                        checkKingSquare = snapshot.status.checkedKing?.let { color ->
                            com.lord.chess.feature.game.components.findKingSquare(snapshot.board, color)
                        },
                        isMate = snapshot.status.outcome == GameOutcome.CHECKMATE || snapshot.status.outcome == GameOutcome.STALEMATE,
                        pieceSet = PieceSet.MODERN,
                        animationSpeed = AnimationSpeed.NORMAL,
                        highlightLegalMoves = true,
                        showCoordinates = true,
                        onSquareClick = onSquareClick,
                        onMoveDrag = { _, _ -> },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            if (state.isSolved) {
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("К списку тренировок")
                }
            }
        }
    }
}
