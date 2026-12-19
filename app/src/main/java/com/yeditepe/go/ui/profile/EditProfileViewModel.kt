package com.yeditepe.go.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeditepe.go.data.SettingsRepository
import com.yeditepe.go.model.Avatar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditProfileViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    private val _editProfileUiState = MutableStateFlow(EditProfileUiState())
    val editProfileUiState: StateFlow<EditProfileUiState> = _editProfileUiState.asStateFlow()

    init {
        viewModelScope.launch {
            val settings = settingsRepository.getSettingsStream().first()
            _editProfileUiState.update { it.copy(name = settings.name, selectedAvatar = settings.avatar) }
        }
    }

    fun updateName(name: String) {
        _editProfileUiState.update { it.copy(name = name.take(MAX_NAME_LENGTH)) }
    }

    fun updateAvatar(avatar: Avatar) {
        _editProfileUiState.update { it.copy(selectedAvatar = avatar) }
    }

    suspend fun saveProfile() {
        val state = _editProfileUiState.value
        settingsRepository.updateProfile(state.name.trim(), state.selectedAvatar)
    }

    companion object {
        const val MAX_NAME_LENGTH = 20
    }
}

data class EditProfileUiState(
    val name: String = "",
    val selectedAvatar: Avatar = Avatar.AVATAR_5,
)
