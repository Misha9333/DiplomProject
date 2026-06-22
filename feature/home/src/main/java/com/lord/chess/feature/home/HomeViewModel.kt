package com.lord.chess.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lord.chess.core.datastore.UserSettingsDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userSettingsDataSource: UserSettingsDataSource,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        viewModelScope.launch {
            userSettingsDataSource.settings.collect { settings ->
                val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
                val daily = settings.dailyTasks
                val completed = if (daily.dayEpoch == today) daily.completedTaskIds.size else 0
                val total = DAILY_TASK_COUNT
                _uiState.update {
                    it.copy(
                        username = settings.profile.username,
                        rankTitle = settings.profile.rankTitle,
                        eloRating = settings.profile.eloRating,
                        dailyTasksCompleted = completed,
                        dailyTasksTotal = total,
                        dailyChallengeDifficulty = "$completed/$total выполнено",
                    )
                }
            }
        }
    }

    private companion object {
        const val DAILY_TASK_COUNT = 6
    }
}
