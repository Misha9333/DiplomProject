package com.lord.chess.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lord.chess.core.chess.repository.MatchHistoryRepository
import com.lord.chess.core.datastore.UserSettingsDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userSettingsDataSource: UserSettingsDataSource,
    matchHistoryRepository: MatchHistoryRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    init {
        viewModelScope.launch {
            combine(
                userSettingsDataSource.settings,
                matchHistoryRepository.observeRecent(50),
                matchHistoryRepository.observeStats(),
            ) { settings, history, stats ->
                val profile = settings.profile
                val winRate = if (profile.gamesPlayed > 0) {
                    profile.wins * 100f / profile.gamesPlayed
                } else {
                    0f
                }
                ProfileUiState(
                    username = profile.username,
                    avatarUri = profile.avatarUri,
                    eloRating = profile.eloRating,
                    rankTitle = profile.rankTitle,
                    registrationEpochMillis = profile.registrationEpochMillis,
                    gamesPlayed = profile.gamesPlayed,
                    wins = profile.wins,
                    winRatePercent = winRate,
                    puzzlesSolved = profile.puzzlesSolved,
                    trainingsCompleted = profile.trainingsCompleted,
                    stats = stats,
                    matchHistory = history,
                )
            }.collect { profile ->
                _uiState.value = profile
            }
        }
    }

    fun updateUsername(name: String) {
        viewModelScope.launch {
            userSettingsDataSource.updateProfile { profile ->
                profile.copy(username = name.trim().ifBlank { "Игрок" })
            }
        }
    }
}
