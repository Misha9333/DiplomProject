package com.lord.chess.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lord.chess.core.chess.model.MatchHistoryEntry
import com.lord.chess.core.chess.model.MatchResult
@Composable
fun ProfileRoute(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScreen(state = state, onBack = onBack, onEdit = onEdit)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Профиль") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    androidx.compose.material3.TextButton(onClick = onEdit) {
                        Text("Изменить")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    ProfileHeader(
                        username = state.username,
                        avatarUri = state.avatarUri,
                        rankTitle = state.rankTitle,
                        eloRating = state.eloRating,
                        registrationEpochMillis = state.registrationEpochMillis,
                    )
                }

                item {
                    StatsGrid(
                        gamesPlayed = state.gamesPlayed,
                        wins = state.wins,
                        winRate = state.winRatePercent,
                        puzzlesSolved = state.puzzlesSolved,
                        trainingsCompleted = state.trainingsCompleted,
                        highestStreak = state.stats.highestWinStreak,
                    )
                }

                item {
                    Text(
                        text = "История партий",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                if (state.matchHistory.isEmpty()) {
                    item {
                        Text(
                            text = "Партий пока нет. Сыграйте против бота, чтобы начать статистику.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    items(state.matchHistory, key = { it.id }) { match ->
                        MatchHistoryRow(match)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(
    username: String,
    avatarUri: String?,
    rankTitle: String,
    eloRating: Int,
    registrationEpochMillis: Long,
) {
    val regDate = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ru"))
        .format(Date(registrationEpochMillis))
    val avatarModel = avatarUri?.let { path ->
        if (path.startsWith("content:") || path.startsWith("file:")) path else File(path)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (avatarModel != null) {
                    AsyncImage(
                        model = avatarModel,
                        contentDescription = "Аватар",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Text(
                        text = username.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Column {
                Text(username, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(rankTitle, color = MaterialTheme.colorScheme.primary)
                Text("$eloRating Elo", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Регистрация: $regDate",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatsGrid(
    gamesPlayed: Int,
    wins: Int,
    winRate: Float,
    puzzlesSolved: Int,
    trainingsCompleted: Int,
    highestStreak: Int,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatCard("Партий", gamesPlayed.toString(), Modifier.weight(1f))
            StatCard("Побед", wins.toString(), Modifier.weight(1f))
            StatCard("Побед %", "${winRate.toInt()}%", Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatCard("Задачи", puzzlesSolved.toString(), Modifier.weight(1f))
            StatCard("Тренировки", trainingsCompleted.toString(), Modifier.weight(1f))
            StatCard("Серия", highestStreak.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MatchHistoryRow(match: MatchHistoryEntry) {
    val resultColor = when (match.result) {
        MatchResult.WIN -> Color(0xFF22C55E)
        MatchResult.LOSS -> Color(0xFFEF4444)
        MatchResult.DRAW -> Color(0xFFFBBF24)
    }
    val dateText = SimpleDateFormat("d MMM, HH:mm", Locale.forLanguageTag("ru"))
        .format(Date(match.playedAtEpochMillis))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(match.opponentName, fontWeight = FontWeight.SemiBold)
                Text(
                    "$dateText · ${match.moveCount} ходов",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(match.result.labelRu, color = resultColor, fontWeight = FontWeight.Bold)
                Text(
                    if (match.eloDelta >= 0) "+${match.eloDelta}" else "${match.eloDelta}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
