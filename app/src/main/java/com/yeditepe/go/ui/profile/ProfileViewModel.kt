package com.yeditepe.go.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeditepe.go.data.AuthRepository
import com.yeditepe.go.data.PlantsRepository
import com.yeditepe.go.data.SettingsRepository
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.Level
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ProfileViewModel(
    plantsRepository: PlantsRepository,
    settingsRepository: SettingsRepository,
    authRepository: AuthRepository,
) : ViewModel() {
    private val email = authRepository.email

    val profileUiState: StateFlow<ProfileUiState> =
        combine(
            plantsRepository.getDiscoveredIdsStream(),
            settingsRepository.getSettingsStream(),
        ) { discoveredIds, settings ->
            ProfileUiState(
                name = settings.name,
                email = email,
                avatar = settings.avatar,
                discoveredCount = discoveredIds.size,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = ProfileUiState()
        )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class ProfileUiState(
    val name: String = "",
    val email: String? = null,
    val avatar: Avatar = Avatar.AVATAR_5,
    val discoveredCount: Int = 0,
) {
    val level: Level get() = Level.forPlants(discoveredCount)
}
