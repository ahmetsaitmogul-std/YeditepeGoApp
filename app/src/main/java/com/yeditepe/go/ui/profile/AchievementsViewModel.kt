package com.yeditepe.go.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeditepe.go.data.PlantsRepository
import com.yeditepe.go.model.Level
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class AchievementsViewModel(plantsRepository: PlantsRepository) : ViewModel() {
    val achievementsUiState: StateFlow<AchievementsUiState> =
        plantsRepository.getDiscoveredIdsStream()
            .map { AchievementsUiState(discoveredCount = it.size) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = AchievementsUiState()
            )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class AchievementsUiState(val discoveredCount: Int = 0) {
    val level: Level get() = Level.forPlants(discoveredCount)
}
