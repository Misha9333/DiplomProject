package com.lord.chess.feature.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.stockfish.BotDifficulty

@Composable
fun GameRoute(
    mode: GameMode,
    botDifficulty: BotDifficulty,
    playerColor: PieceColor = PieceColor.WHITE,
    onBack: () -> Unit,
    viewModel: GameViewModel = hiltViewModel(),
) {
    LaunchedEffect(mode, botDifficulty, playerColor) {
        viewModel.configure(mode, botDifficulty, playerColor)
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    GameScreen(
        state = state,
        onSquareClick = viewModel::onSquareTapped,
        onMoveDrag = viewModel::onMoveDragged,
        onNewGameClick = viewModel::newGame,
        onUndoClick = viewModel::undoMove,
        onFlipClick = viewModel::toggleBoard,
        onAutoRotateClick = viewModel::toggleAutoRotate,
        onBackClick = onBack,
    )
}

@Composable
fun GameSelectionScreen(
    onPlayVsBot: (BotDifficulty) -> Unit,
    onLocalPlay: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Выбор режима",
            style = MaterialTheme.typography.headlineSmall,
        )

        OutlinedButton(
            onClick = onLocalPlay,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Игра вдвоём на одном устройстве")
        }

        Text(
            text = "Игра против бота",
            style = MaterialTheme.typography.titleMedium,
        )

        BotDifficulty.entries.forEach { difficulty ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = difficulty.displayName,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Уровень ${difficulty.skillLevel} · ~${difficulty.elo} Elo",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Button(onClick = { onPlayVsBot(difficulty) }) {
                        Text("Играть")
                    }
                }
            }
        }

        TextButton(onClick = onBack) {
            Text("Назад")
        }
    }
}
