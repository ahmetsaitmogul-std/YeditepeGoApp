package com.yeditepe.go.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeditepe.go.data.AuthRepository
import com.yeditepe.go.data.SyncRepository
import com.yeditepe.go.data.SettingsRepository
import com.yeditepe.go.data.UserSettings
import com.yeditepe.go.model.Language
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val syncRepository: SyncRepository,
) : ViewModel() {
    val settingsUiState: StateFlow<UserSettings> =
        settingsRepository.getSettingsStream()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = UserSettings()
            )

    val isSignedIn: Boolean get() = authRepository.userId != null

    fun updateVibration(on: Boolean) {
        viewModelScope.launch { settingsRepository.updateVibration(on) }
    }

    fun updateLanguage(language: Language) {
        viewModelScope.launch { settingsRepository.updateLanguage(language) }
    }

    fun signOut() {
        if (isSignedIn) {
            syncRepository.stopAndClear()
            authRepository.signOut()
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}
