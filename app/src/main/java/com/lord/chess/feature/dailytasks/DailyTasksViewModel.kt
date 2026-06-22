package com.lord.chess.feature.dailytasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lord.chess.core.datastore.UserSettingsDataSource
import com.lord.chess.dailytasks.DailyTaskDefinitions
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DailyTaskUi(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val progress: Int,
    val rewardXp: Int,
    val completed: Boolean,
)

data class DailyTasksUiState(
    val tasks: List<DailyTaskUi> = emptyList(),
    val totalRewardXp: Int = 0,
)

@HiltViewModel
class DailyTasksViewModel @Inject constructor(
    private val dataSource: UserSettingsDataSource,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DailyTasksUiState())
    val uiState: StateFlow<DailyTasksUiState> = _uiState

    init {
        viewModelScope.launch {
            dataSource.settings.collect { settings ->
                val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
                val daily = settings.dailyTasks
                val progress = if (daily.dayEpoch == today) daily.progress else emptyMap()
                val completed = if (daily.dayEpoch == today) daily.completedTaskIds else emptySet()

                if (daily.dayEpoch != today) {
                    dataSource.updateDailyTasks(today, emptyMap(), emptySet())
                }

                val tasks = DailyTaskDefinitions.tasksForToday().map { def ->
                    val current = progress[def.id] ?: 0
                    DailyTaskUi(
                        id = def.id,
                        title = def.title,
                        description = def.description,
                        target = def.target,
                        progress = current.coerceAtMost(def.target),
                        rewardXp = def.rewardXp,
                        completed = def.id in completed || current >= def.target,
                    )
                }

                _uiState.update {
                    DailyTasksUiState(
                        tasks = tasks,
                        totalRewardXp = tasks.filter { it.completed }.sumOf { it.rewardXp },
                    )
                }

                tasks.forEach { task ->
                    if (task.progress >= task.target && !task.completed) {
                        viewModelScope.launch {
                            dataSource.completeDailyTask(task.id)
                        }
                    }
                }
            }
        }
    }
}
