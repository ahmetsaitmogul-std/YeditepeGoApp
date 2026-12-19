package com.yeditepe.go.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeditepe.go.data.AuthRepository
import com.yeditepe.go.data.SettingsRepository
import com.yeditepe.go.model.Language
import com.yeditepe.go.ui.login.LoginDestination
import com.yeditepe.go.ui.map.MapDestination
import com.yeditepe.go.ui.onboarding.OnboardingDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
    settingsRepository: SettingsRepository,
    authRepository: AuthRepository,
) : ViewModel() {
    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val settings = settingsRepository.getSettingsStream().first()
            _startDestination.value = when {
                !settings.onboardingDone -> OnboardingDestination.route
                authRepository.userId != null -> MapDestination.route
                else -> LoginDestination.route
            }
        }
    }

    val appUiState: StateFlow<AppUiState?> =
        settingsRepository.getSettingsStream()
            .map { AppUiState(language = it.language) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = null
            )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class AppUiState(val language: Language = Language.EN)
