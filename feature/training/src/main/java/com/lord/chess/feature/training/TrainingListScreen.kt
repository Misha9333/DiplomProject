package com.lord.chess.feature.training

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TrainingListRoute(
    onBack: () -> Unit,
    onOpenExercise: (String) -> Unit,
    viewModel: TrainingListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TrainingListScreen(
        state = state,
        onBack = onBack,
        onOpenExercise = onOpenExercise,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingListScreen(
    state: TrainingListUiState,
    onBack: () -> Unit,
    onOpenExercise: (String) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Тренировки") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "Опыт: ${state.xp} XP · Пройдено ${state.completedIds.size}/${state.exercises.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.exercises, key = { it.id }) { exercise ->
                    val done = exercise.id in state.completedIds
                    Card(
                        onClick = { onOpenExercise(exercise.id) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            androidx.compose.foundation.layout.Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = exercise.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (done) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Text(
                                text = exercise.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = tagLabel(exercise.tag),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tagLabel(tag: PuzzleTag): String = when (tag) {
    PuzzleTag.CHECKMATE_IN_ONE -> "Мат в 1"
    PuzzleTag.CHECKMATE_IN_TWO -> "Мат в 2"
    PuzzleTag.CHECKMATE_IN_THREE -> "Мат в 3"
    PuzzleTag.FORK -> "Вилка / двойной удар"
    PuzzleTag.PIN -> "Связка"
    PuzzleTag.SKEWER -> "Сквозной удар"
    PuzzleTag.DISCOVERED_ATTACK -> "Вскрытый шах"
    PuzzleTag.DEFLECTION -> "Отвлечение"
    PuzzleTag.DECOY -> "Завлечение"
    PuzzleTag.OVERLOAD -> "Перегрузка"
    PuzzleTag.X_RAY -> "Рентген"
    PuzzleTag.QUEEN_WIN -> "Выигрыш ферзя"
    PuzzleTag.ROOK_WIN -> "Выигрыш ладьи"
    PuzzleTag.PAWN_BREAK -> "Пешечный прорыв"
    PuzzleTag.PROMOTION -> "Превращение"
    PuzzleTag.KING_PAWN_ENDGAME -> "Король и пешка"
    PuzzleTag.ROOK_ENDGAME -> "Ладейный эндшпиль"
    PuzzleTag.OPENING_TRAP -> "Дебютная ловушка"
    PuzzleTag.DEFENSIVE_RESOURCE -> "Защитный ресурс"
}
