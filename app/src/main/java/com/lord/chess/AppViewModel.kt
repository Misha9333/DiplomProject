package com.lord.chess

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lord.chess.core.datastore.ThemeMode
import com.lord.chess.core.datastore.UserSettings
import com.lord.chess.core.datastore.UserSettingsDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class AppViewModel @Inject constructor(
    dataSource: UserSettingsDataSource,
) : ViewModel() {
    val settings: StateFlow<UserSettings> = dataSource.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings(),
    )

    val themeMode: StateFlow<ThemeMode> = settings
        .map { it.ui.themeMode }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)
}
