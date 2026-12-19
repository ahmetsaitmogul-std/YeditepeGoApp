package com.yeditepe.go.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeditepe.go.data.DataSource
import com.yeditepe.go.data.LocationRepository
import com.yeditepe.go.data.PlantsRepository
import com.yeditepe.go.data.SettingsRepository
import com.yeditepe.go.data.UserLocation
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.Building
import com.yeditepe.go.model.CampusMap
import com.yeditepe.go.model.CampusPlant
import com.yeditepe.go.model.Level
import com.yeditepe.go.model.PlantSpot
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MapViewModel(
    plantsRepository: PlantsRepository,
    private val settingsRepository: SettingsRepository,
    private val locationRepository: LocationRepository,
) : ViewModel() {
    private val userLocation = MutableStateFlow<UserLocation?>(null)
    private var locationJob: Job? = null

    val mapUiState: StateFlow<MapUiState> =
        combine(
            plantsRepository.getDiscoveredIdsStream(),
            settingsRepository.getSettingsStream(),
            userLocation,
        ) { discoveredIds, settings, location ->
            MapUiState(
                discoveredIds = discoveredIds,
                avatar = settings.avatar,
                level = Level.forPlants(discoveredIds.size),
                userPosition = location?.let { mapPosition(it) },
                radar = location?.let { findRadar(it, DataSource.plants, discoveredIds) },
                showLocationCard = !settings.locationAsked && !locationRepository.hasPermission(),
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = MapUiState()
        )

    val plants: List<CampusPlant> = DataSource.plants

    private val _openedPlant = MutableStateFlow<CampusPlant?>(null)
    val openedPlant: StateFlow<CampusPlant?> = _openedPlant.asStateFlow()

    private val _selectedPlant = MutableStateFlow<CampusPlant?>(null)
    val selectedPlant: StateFlow<CampusPlant?> = _selectedPlant.asStateFlow()

    fun onPlantClick(plant: CampusPlant) {
        _openedPlant.value = plant
        _selectedPlant.value = plant
        _selectedBuilding.value = null
    }

    fun onPlantCardClose() {
        _openedPlant.value = null
    }

    private val _selectedBuilding = MutableStateFlow<Building?>(null)
    val selectedBuilding: StateFlow<Building?> = _selectedBuilding.asStateFlow()

    fun onMapTap(x: Float, y: Float) {
        _selectedBuilding.value = DataSource.buildings.lastOrNull { it.contains(x, y) }
        _selectedPlant.value = null
    }

    fun onLocationCardAnswered() {
        viewModelScope.launch { settingsRepository.setLocationAsked() }
    }

    fun hasLocationPermission(): Boolean = locationRepository.hasPermission()

    fun startLocationUpdates() {
        if (locationJob != null || !locationRepository.hasPermission()) return
        locationJob = viewModelScope.launch {
            locationRepository.getLocationStream().collect { userLocation.value = it }
        }
    }

    fun stopLocationUpdates() {
        locationJob?.cancel()
        locationJob = null
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class MapPosition(val x: Float, val y: Float)

data class RadarUiState(val x: Float, val y: Float, val distance: Double, val strength: Float)

data class MapUiState(
    val discoveredIds: Set<Int> = setOf(),
    val avatar: Avatar = Avatar.AVATAR_5,
    val level: Level = Level.LEAF_SPOTTER,
    val userPosition: MapPosition? = null,
    val radar: RadarUiState? = null,
    val showLocationCard: Boolean = false,
)

fun mapPosition(location: UserLocation): MapPosition? =
    if (CampusMap.isOnMap(location.latitude, location.longitude)) {
        MapPosition(
            CampusMap.x(location.latitude, location.longitude),
            CampusMap.y(location.latitude, location.longitude),
        )
    } else {
        null
    }

private const val FAR_METRES = 200.0
private const val NEAR_METRES = 15.0

fun findRadar(location: UserLocation, plants: List<CampusPlant>, discoveredIds: Set<Int>): RadarUiState? {
    if (!CampusMap.isOnMap(location.latitude, location.longitude)) return null
    val spots: List<PlantSpot> = plants.filter { it.id !in discoveredIds }.map { it.spot }
    val nearest = spots.minByOrNull { distanceTo(location, it) } ?: return null
    val distance = distanceTo(location, nearest)
    val strength = ((FAR_METRES - distance) / (FAR_METRES - NEAR_METRES)).coerceIn(0.0, 1.0).toFloat()
    return RadarUiState(nearest.x, nearest.y, distance, strength)
}

private fun distanceTo(location: UserLocation, spot: PlantSpot): Double =
    CampusMap.distance(location.latitude, location.longitude, spot.latitude, spot.longitude)
