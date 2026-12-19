package com.yeditepe.go.ui.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeditepe.go.data.DataSource
import com.yeditepe.go.data.PlantsRepository
import com.yeditepe.go.model.CampusPlant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CollectionViewModel(plantsRepository: PlantsRepository) : ViewModel() {
    val collectionUiState: StateFlow<CollectionUiState> =
        plantsRepository.getDiscoveredIdsStream()
            .map { CollectionUiState(discoveredIds = it, isLoaded = true) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = CollectionUiState()
            )

    val plants: List<CampusPlant> = DataSource.plants

    private val _openedPlant = MutableStateFlow<CampusPlant?>(null)
    val openedPlant: StateFlow<CampusPlant?> = _openedPlant.asStateFlow()

    fun onCardClick(plant: CampusPlant) {
        if (plant.id in collectionUiState.value.discoveredIds) _openedPlant.value = plant
    }

    fun onPopupDismiss() {
        _openedPlant.value = null
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class CollectionUiState(
    val discoveredIds: Set<Int> = setOf(),
    val isLoaded: Boolean = false,
)
