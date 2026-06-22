package com.lord.chess.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lord.chess.core.datastore.AnimationSpeed
import com.lord.chess.core.datastore.BoardTheme
import com.lord.chess.core.datastore.PieceSet
import com.lord.chess.core.datastore.ThemeMode
import com.lord.chess.core.datastore.UserSettings
import com.lord.chess.core.datastore.UserSettingsDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataSource: UserSettingsDataSource,
) : ViewModel() {
    val settings: StateFlow<UserSettings> = dataSource.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings(),
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { dataSource.setThemeMode(mode) }
    }

    fun setBoardTheme(theme: BoardTheme) {
        viewModelScope.launch { dataSource.setBoardTheme(theme) }
    }

    fun setPieceSet(pieceSet: PieceSet) {
        viewModelScope.launch { dataSource.setPieceSet(pieceSet) }
    }

    fun setAnimationSpeed(speed: AnimationSpeed) {
        viewModelScope.launch { dataSource.setAnimationSpeed(speed) }
    }

    fun setAutoRotate(enabled: Boolean) {
        viewModelScope.launch { dataSource.setAutoRotateBoard(enabled) }
    }

    fun setHighlightLegalMoves(enabled: Boolean) {
        viewModelScope.launch { dataSource.setHighlightLegalMoves(enabled) }
    }

    fun setShowCoordinates(enabled: Boolean) {
        viewModelScope.launch { dataSource.setShowCoordinates(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { dataSource.setSoundEnabled(enabled) }
    }

    fun setMoveSound(enabled: Boolean) {
        viewModelScope.launch { dataSource.setMoveSound(enabled) }
    }

    fun setCaptureSound(enabled: Boolean) {
        viewModelScope.launch { dataSource.setCaptureSound(enabled) }
    }

    fun setCheckSound(enabled: Boolean) {
        viewModelScope.launch { dataSource.setCheckSound(enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { dataSource.setVibrationEnabled(enabled) }
    }

    fun setTimeControl(minutes: Int, incrementSeconds: Int) {
        viewModelScope.launch { dataSource.setTimeControl(minutes, incrementSeconds) }
    }
}
