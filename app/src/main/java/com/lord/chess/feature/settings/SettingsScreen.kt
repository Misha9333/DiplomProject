package com.lord.chess.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lord.chess.core.datastore.AnimationSpeed
import com.lord.chess.core.datastore.BoardTheme
import com.lord.chess.core.datastore.PieceSet
import com.lord.chess.core.datastore.ThemeMode
import com.lord.chess.core.datastore.UserSettings
import com.lord.chess.ui.components.AppTopBar

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    SettingsScreen(
        settings = settings,
        onThemeModeChange = viewModel::setThemeMode,
        onBoardThemeChange = viewModel::setBoardTheme,
        onPieceSetChange = viewModel::setPieceSet,
        onAnimationSpeedChange = viewModel::setAnimationSpeed,
        onAutoRotateChange = viewModel::setAutoRotate,
        onHighlightMovesChange = viewModel::setHighlightLegalMoves,
        onCoordinatesChange = viewModel::setShowCoordinates,
        onSoundEnabledChange = viewModel::setSoundEnabled,
        onMoveSoundChange = viewModel::setMoveSound,
        onCaptureSoundChange = viewModel::setCaptureSound,
        onCheckSoundChange = viewModel::setCheckSound,
        onVibrationChange = viewModel::setVibrationEnabled,
        onTimeControlChange = viewModel::setTimeControl,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBoardThemeChange: (BoardTheme) -> Unit,
    onPieceSetChange: (PieceSet) -> Unit,
    onAnimationSpeedChange: (AnimationSpeed) -> Unit,
    onAutoRotateChange: (Boolean) -> Unit,
    onHighlightMovesChange: (Boolean) -> Unit,
    onCoordinatesChange: (Boolean) -> Unit,
    onSoundEnabledChange: (Boolean) -> Unit,
    onMoveSoundChange: (Boolean) -> Unit,
    onCaptureSoundChange: (Boolean) -> Unit,
    onCheckSoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onTimeControlChange: (minutes: Int, incrementSeconds: Int) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(title = "Настройки", showBack = true, onBack = onBack)
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SettingsCard(title = "Тема приложения") {
                ThemeMode.entries.forEach { mode ->
                    RadioOptionRow(
                        label = mode.label,
                        selected = settings.ui.themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                    )
                }
            }

            SettingsCard(title = "Доска") {
                ChipGroup {
                    BoardTheme.entries.forEach { theme ->
                        FilterChip(
                            selected = settings.ui.boardTheme == theme,
                            onClick = { onBoardThemeChange(theme) },
                            label = { Text(theme.label) },
                        )
                    }
                }
                SettingSwitchRow(
                    title = "Подсветка ходов",
                    subtitle = "Показывать допустимые ходы выбранной фигуры",
                    checked = settings.ui.highlightLegalMoves,
                    onCheckedChange = onHighlightMovesChange,
                )
                SettingSwitchRow(
                    title = "Координаты",
                    subtitle = "Показывать буквы и цифры на краях доски",
                    checked = settings.ui.showCoordinates,
                    onCheckedChange = onCoordinatesChange,
                )
                SettingSwitchRow(
                    title = "Автоповорот",
                    subtitle = "Автоматически разворачивать доску к стороне, которая ходит",
                    checked = settings.gameplay.autoRotateBoard,
                    onCheckedChange = onAutoRotateChange,
                )
            }

            SettingsCard(title = "Фигуры и анимации") {
                ChipGroup {
                    PieceSet.entries.forEach { pieceSet ->
                        FilterChip(
                            selected = settings.ui.pieceSet == pieceSet,
                            onClick = { onPieceSetChange(pieceSet) },
                            label = { Text(pieceSet.label) },
                        )
                    }
                }
                ChipGroup {
                    AnimationSpeed.entries.forEach { speed ->
                        FilterChip(
                            selected = settings.ui.animationSpeed == speed,
                            onClick = { onAnimationSpeedChange(speed) },
                            label = { Text(speed.label) },
                        )
                    }
                }
            }

            SettingsCard(title = "Контроль времени") {
                Text(
                    text = "${settings.gameplay.defaultTimeMinutes}+${settings.gameplay.incrementSeconds}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                ChipGroup {
                    TimePreset.entries.forEach { preset ->
                        FilterChip(
                            selected = settings.gameplay.defaultTimeMinutes == preset.minutes &&
                                settings.gameplay.incrementSeconds == preset.increment,
                            onClick = { onTimeControlChange(preset.minutes, preset.increment) },
                            label = { Text(preset.label) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            onTimeControlChange(
                                (settings.gameplay.defaultTimeMinutes - 1).coerceAtLeast(1),
                                settings.gameplay.incrementSeconds,
                            )
                        },
                        label = { Text("-1 мин") },
                    )
                    FilterChip(
                        selected = false,
                        onClick = {
                            onTimeControlChange(
                                (settings.gameplay.defaultTimeMinutes + 1).coerceAtMost(180),
                                settings.gameplay.incrementSeconds,
                            )
                        },
                        label = { Text("+1 мин") },
                    )
                    FilterChip(
                        selected = false,
                        onClick = {
                            onTimeControlChange(
                                settings.gameplay.defaultTimeMinutes,
                                (settings.gameplay.incrementSeconds + 1).coerceAtMost(60),
                            )
                        },
                        label = { Text("+1 сек") },
                    )
                }
            }

            SettingsCard(title = "Звук и вибрация") {
                SettingSwitchRow(
                    title = "Звуки",
                    subtitle = "Общий переключатель звуковых эффектов",
                    checked = settings.audio.soundEnabled,
                    onCheckedChange = onSoundEnabledChange,
                )
                SettingSwitchRow(
                    title = "Обычный ход",
                    subtitle = "Звук после тихого хода",
                    checked = settings.audio.moveSound,
                    onCheckedChange = onMoveSoundChange,
                )
                SettingSwitchRow(
                    title = "Взятие",
                    subtitle = "Отдельный звук для взятий",
                    checked = settings.audio.captureSound,
                    onCheckedChange = onCaptureSoundChange,
                )
                SettingSwitchRow(
                    title = "Шах и мат",
                    subtitle = "Сигнал для критических событий партии",
                    checked = settings.audio.checkSound,
                    onCheckedChange = onCheckSoundChange,
                )
                SettingSwitchRow(
                    title = "Вибрация",
                    subtitle = "Тактильный отклик после выполнения хода",
                    checked = settings.accessibility.vibrationEnabled,
                    onCheckedChange = onVibrationChange,
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
private fun RadioOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipGroup(content: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = { content() },
    )
}

private enum class TimePreset(
    val label: String,
    val minutes: Int,
    val increment: Int,
) {
    BULLET("Bullet 1+0", 1, 0),
    BLITZ("Blitz 3+2", 3, 2),
    RAPID("Rapid 10+0", 10, 0),
    CLASSICAL("Classical 30+0", 30, 0),
}

private val ThemeMode.label: String
    get() = when (this) {
        ThemeMode.LIGHT -> "Светлая"
        ThemeMode.DARK -> "Тёмная"
        ThemeMode.SYSTEM -> "Как в системе"
    }

private val BoardTheme.label: String
    get() = when (this) {
        BoardTheme.CLASSIC -> "Классика"
        BoardTheme.OCEAN -> "Океан"
        BoardTheme.GRAPHITE -> "Графит"
        BoardTheme.WOOD -> "Дерево"
        BoardTheme.GLASS -> "Стекло"
        BoardTheme.NEON -> "Неон"
    }

private val PieceSet.label: String
    get() = when (this) {
        PieceSet.UNICODE -> "Unicode"
        PieceSet.MODERN -> "Modern"
        PieceSet.WOOD -> "Wood"
        PieceSet.MINIMAL -> "Minimal"
        PieceSet.SHADOW -> "Shadow"
    }

private val AnimationSpeed.label: String
    get() = when (this) {
        AnimationSpeed.OFF -> "Без анимаций"
        AnimationSpeed.SLOW -> "Медленно"
        AnimationSpeed.NORMAL -> "Нормально"
        AnimationSpeed.FAST -> "Быстро"
    }
