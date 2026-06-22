package com.lord.chess.feature.download

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lord.chess.core.datastore.UserSettingsDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class DownloadViewModel @Inject constructor(
    dataSource: UserSettingsDataSource,
) : ViewModel() {
    val downloadUrl: StateFlow<String> = dataSource.settings
        .map { it.app.apkDownloadUrl }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = com.lord.chess.core.datastore.AppSettings.DEFAULT_APK_DOWNLOAD_URL,
        )
}
