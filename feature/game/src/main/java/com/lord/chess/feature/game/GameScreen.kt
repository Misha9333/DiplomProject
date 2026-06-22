package com.lord.chess.feature.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lord.chess.core.chess.model.GameOutcome
import com.lord.chess.core.chess.model.PieceColor
import com.lord.chess.core.chess.model.Square
import com.lord.chess.feature.game.components.CapturedPiecesRow
import com.lord.chess.feature.game.components.ChessBoard
import com.lord.chess.feature.game.components.ClockRow
import com.lord.chess.feature.game.components.GameFeedbackEffects
import com.lord.chess.feature.game.components.GlassCard
import com.lord.chess.feature.game.components.MoveHistoryStrip
import com.lord.chess.feature.game.components.PlayerCard
import com.lord.chess.feature.game.components.findKingSquare
import com.lord.chess.feature.game.theme.ChessThemes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    state: GameUiState,
    onSquareClick: (Square) -> Unit,
    onMoveDrag: (from: Square, to: Square) -> Unit,
    onNewGameClick: () -> Unit,
    onUndoClick: () -> Unit,
    onFlipClick: () -> Unit,
    onAutoRotateClick: () -> Unit,
    onBackClick: () -> Unit = {},
) {
    val theme = ChessThemes.fromBoardTheme(state.boardTheme)
    val checkKingSquare = state.checkKing?.let { color ->
        findKingSquare(state.snapshot.board, color)
    }

    GameFeedbackEffects(state)

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF1E293B), Color(0xFF020617)),
                    ),
                ),
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Diplom Chess", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = state.statusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
                    ),
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                state.engineError?.let { error ->
                    GlassCard(Modifier.fillMaxWidth()) {
                        Text(
                            text = error,
                            color = Color(0xFFFCA5A5),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                state.checkmateResultTitle?.let { title ->
                    CheckmateResultBanner(
                        title = title,
                        message = state.checkmateResultMessage.orEmpty(),
                        onNewGameClick = onNewGameClick,
                    )
                }

                GlassCard(Modifier.fillMaxWidth()) {
                    PlayerCard(
                        name = if (state.gameMode == GameMode.PLAYER_VS_AI) {
                            val engine = state.botEngineLabel ?: "Бот"
                            "$engine (${state.botDifficulty.displayName})"
                        } else {
                            "Чёрные"
                        },
                        color = PieceColor.BLACK,
                        isActive = state.snapshot.sideToMove == PieceColor.BLACK,
                        isThinking = state.isBotThinking && state.snapshot.sideToMove == PieceColor.BLACK,
                    )
                    Spacer(Modifier.height(8.dp))
                    ClockRow(
                        clock = state.clock,
                        activeColor = state.snapshot.sideToMove,
                    )
                }

                GlassCard(Modifier.fillMaxWidth()) {
                    CapturedPiecesRow(
                        title = "Взятые чёрными",
                        pieces = state.capturedByBlack,
                    )
                }

                GlassCard(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                ) {
                    ChessBoard(
                        snapshot = state.snapshot,
                        theme = theme,
                        selectedSquare = state.selectedSquare,
                        legalMoves = state.legalMovesForSelection,
                        boardFlipped = state.boardFlipped,
                        isCheck = state.isCheck,
                        isMate = state.snapshot.status.outcome == GameOutcome.CHECKMATE,
                        checkKingSquare = checkKingSquare,
                        pieceSet = state.pieceSet,
                        animationSpeed = state.animationSpeed,
                        highlightLegalMoves = state.highlightLegalMoves,
                        showCoordinates = state.showCoordinates,
                        onSquareClick = onSquareClick,
                        onMoveDrag = onMoveDrag,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                GlassCard(Modifier.fillMaxWidth()) {
                    PlayerCard(
                        name = "Вы (${state.playerColor.label})",
                        color = PieceColor.WHITE,
                        isActive = state.snapshot.sideToMove == PieceColor.WHITE,
                        isThinking = false,
                    )
                    Spacer(Modifier.height(8.dp))
                    CapturedPiecesRow(
                        title = "Взятые белыми",
                        pieces = state.capturedByWhite,
                    )
                }

                GlassCard(Modifier.fillMaxWidth()) {
                    MoveHistoryStrip(history = state.snapshot.history)
                }

                GlassCard(Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Button(onClick = onNewGameClick, modifier = Modifier.weight(1f)) {
                            Text("Новая")
                        }
                        OutlinedButton(
                            onClick = onUndoClick,
                            modifier = Modifier.weight(1f),
                            enabled = state.snapshot.history.isNotEmpty() && !state.isBotThinking,
                        ) {
                            Text("Отмена")
                        }
                        OutlinedButton(onClick = onFlipClick, modifier = Modifier.weight(1f)) {
                            Text("Поворот")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Автоповорот доски", fontWeight = FontWeight.Medium)
                        Switch(
                            checked = state.autoRotateBoard,
                            onCheckedChange = { onAutoRotateClick() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckmateResultBanner(
    title: String,
    message: String,
    onNewGameClick: () -> Unit,
) {
    GlassCard(Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
        Button(
            onClick = onNewGameClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
        ) {
            Text("Новая партия")
        }
    }
}
