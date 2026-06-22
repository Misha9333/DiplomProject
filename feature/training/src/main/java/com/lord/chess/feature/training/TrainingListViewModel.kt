package com.lord.chess.feature.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lord.chess.core.datastore.UserSettingsDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TrainingListUiState(
    val exercises: List<TrainingExercise> = emptyList(),
    val completedIds: Set<String> = emptySet(),
    val xp: Int = 0,
)

@HiltViewModel
class TrainingListViewModel @Inject constructor(
    userSettingsDataSource: UserSettingsDataSource,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        TrainingListUiState(exercises = TrainingCatalog.exercises),
    )
    val uiState: StateFlow<TrainingListUiState> = _uiState

    init {
        viewModelScope.launch {
            userSettingsDataSource.settings.collect { settings ->
                _uiState.update {
                    it.copy(
                        completedIds = settings.training.completedExerciseIds,
                        xp = settings.training.xp,
                    )
                }
            }
        }
    }
}
