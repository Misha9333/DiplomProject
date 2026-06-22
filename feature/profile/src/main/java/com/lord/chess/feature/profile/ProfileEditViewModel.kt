package com.lord.chess.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.lord.chess.core.datastore.UserSettingsDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileEditUiState(
    val username: String = "",
    val avatarUri: String? = null,
    val savedMessage: String? = null,
)

@HiltViewModel
class ProfileEditViewModel @Inject constructor(
    private val userSettingsDataSource: UserSettingsDataSource,
    private val avatarStorage: AvatarStorage,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileEditUiState())
    val uiState: StateFlow<ProfileEditUiState> = _uiState

    init {
        viewModelScope.launch {
            val profile = userSettingsDataSource.settings.first().profile
            _uiState.value = ProfileEditUiState(
                username = profile.username,
                avatarUri = profile.avatarUri ?: avatarStorage.currentPath(),
            )
        }
    }

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value) }
    }

    fun onAvatarPicked(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val path = avatarStorage.saveFromUri(uri)
                _uiState.update { it.copy(avatarUri = path) }
            }
        }
    }

    fun removeAvatar() {
        avatarStorage.clear()
        _uiState.update { it.copy(avatarUri = null) }
    }

    fun save() {
        viewModelScope.launch {
            val state = _uiState.value
            userSettingsDataSource.updateProfile { profile ->
                profile.copy(
                    username = state.username.trim().ifBlank { "Игрок" },
                    avatarUri = state.avatarUri,
                )
            }
            _uiState.update { it.copy(savedMessage = "Сохранено") }
        }
    }
}
