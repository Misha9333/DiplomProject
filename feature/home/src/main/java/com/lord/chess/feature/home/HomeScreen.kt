package com.lord.chess.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeRoute(
    onPlayVsBot: () -> Unit,
    onLocalPlay: () -> Unit,
    onTraining: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onDailyTasks: () -> Unit,
    onDownload: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onPlayVsBot = onPlayVsBot,
        onLocalPlay = onLocalPlay,
        onTraining = onTraining,
        onProfile = onProfile,
        onSettings = onSettings,
        onDailyTasks = onDailyTasks,
        onDownload = onDownload,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onPlayVsBot: () -> Unit,
    onLocalPlay: () -> Unit,
    onTraining: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onDailyTasks: () -> Unit,
    onDownload: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopBar(
                onProfile = onProfile,
                onSettings = onSettings,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HeroBanner(
                username = state.username,
                rankTitle = state.rankTitle,
                eloRating = state.eloRating,
            )

            Text(
                text = "Быстрая игра",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )

            QuickPlayCard(
                title = "Игра против бота",
                subtitle = "Stockfish или встроенный бот",
                onClick = onPlayVsBot,
            )
            QuickPlayCard(
                title = "Игра вдвоём",
                subtitle = "Два игрока на одном устройстве",
                onClick = onLocalPlay,
            )
            QuickPlayCard(
                title = "Тренировки",
                subtitle = "20 тактических заданий с проверкой",
                onClick = onTraining,
            )

            DailyChallengeCard(
                completed = state.dailyTasksCompleted,
                total = state.dailyTasksTotal,
                subtitle = state.dailyChallengeDifficulty,
                onOpen = onDailyTasks,
            )

            OutlinedButton(
                onClick = onDownload,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Скачать приложение (QR)")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    onProfile: () -> Unit,
    onSettings: () -> Unit,
) {
    TopAppBar(
        title = {
            Text("Diplom Chess", fontWeight = FontWeight.Bold)
        },
        actions = {
            IconButton(onClick = onProfile) {
                Icon(Icons.Default.Person, contentDescription = "Профиль")
            }
            IconButton(onClick = onSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Настройки")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
private fun HeroBanner(
    username: String,
    rankTitle: String,
    eloRating: Int,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = "С возвращением,",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
            Text(
                text = username,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(rankTitle, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Text("$eloRating Elo", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun QuickPlayCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DailyChallengeCard(
    completed: Int,
    total: Int,
    subtitle: String,
    onOpen: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Задачи дня", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(
                "$completed из $total выполнено",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onOpen) { Text("Открыть задачи") }
        }
    }
}
