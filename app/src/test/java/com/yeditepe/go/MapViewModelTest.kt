package com.yeditepe.go

import com.yeditepe.go.data.DataSource
import com.yeditepe.go.data.UserLocation
import com.yeditepe.go.data.UserSettings
import com.yeditepe.go.fake.FakeDataSource
import com.yeditepe.go.fake.FakeLocationRepository
import com.yeditepe.go.fake.FakePlantsRepository
import com.yeditepe.go.fake.FakeSettingsRepository
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.CampusMap
import com.yeditepe.go.model.Level
import com.yeditepe.go.rules.TestDispatcherRule
import com.yeditepe.go.ui.map.MapViewModel
import com.yeditepe.go.ui.map.mapPosition
import com.yeditepe.go.ui.map.findRadar
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import com.yeditepe.go.model.Building
import com.yeditepe.go.R
import org.junit.Test

class MapViewModelTest {
    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private val settingsRepository = FakeSettingsRepository(UserSettings(avatar = Avatar.AVATAR_2))
    private val locationRepository = FakeLocationRepository()

    private fun mapViewModel() = MapViewModel(
        plantsRepository = FakePlantsRepository(FakeDataSource.discoveredIds),
        settingsRepository = settingsRepository,
        locationRepository = locationRepository,
    )

    private val onCampus = UserLocation(40.971801, 29.15306)

    @Test
    fun mapViewModel_Initialization_FoundPlantsAvatarAndLevelLoaded() = runTest {
        val viewModel = mapViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.mapUiState.collect() }

        val state = viewModel.mapUiState.value
        assertEquals(FakeDataSource.discoveredIds, state.discoveredIds)
        assertEquals(Avatar.AVATAR_2, state.avatar)
        assertEquals(Level.LEAF_SPOTTER, state.level)
        assertNull(state.userPosition)
    }

    @Test
    fun mapViewModel_LocationOnCampus_PinAndRadarShown() = runTest {
        locationRepository.location.value = onCampus
        val viewModel = mapViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.mapUiState.collect() }

        viewModel.startLocationUpdates()

        val state = viewModel.mapUiState.value
        assertNotNull(state.userPosition)
        assertNotNull(state.radar)
    }

    @Test
    fun mapViewModel_NoPermission_NoPinAndLocationCardShown() = runTest {
        locationRepository.permission = false
        locationRepository.location.value = onCampus
        val viewModel = mapViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.mapUiState.collect() }

        viewModel.startLocationUpdates()

        assertNull(viewModel.mapUiState.value.userPosition)
        assertTrue(viewModel.mapUiState.value.showLocationCard)
    }

    @Test
    fun mapViewModel_LocationCardAnswered_NotShownAgain() = runTest {
        locationRepository.permission = false
        val viewModel = mapViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.mapUiState.collect() }

        viewModel.onLocationCardAnswered()

        assertFalse(viewModel.mapUiState.value.showLocationCard)
        assertTrue(settingsRepository.getSettingsStream().first().locationAsked)
    }

    @Test
    fun mapViewModel_TreeClicked_CardOpenedAndClosed() {
        val viewModel = mapViewModel()
        val bay = DataSource.plants.first { it.id == FakeDataSource.bayId }

        viewModel.onPlantClick(bay)
        assertEquals(bay, viewModel.openedPlant.value)

        viewModel.onPlantCardClose()
        assertNull(viewModel.openedPlant.value)
    }

    @Test
    fun findRadar_StandingOnAPlant_FullStrength() {
        val plant = DataSource.plants.first()
        val spot = plant.spot

        val radar = findRadar(UserLocation(spot.latitude, spot.longitude), DataSource.plants, setOf())

        assertEquals(1f, radar!!.strength)
        assertEquals(spot.x, radar.x)
        assertEquals(spot.y, radar.y)
    }

    @Test
    fun findRadar_FoundPlantsSkipped() {
        val plant = DataSource.plants.first()
        val spot = plant.spot

        val radar = findRadar(UserLocation(spot.latitude, spot.longitude), DataSource.plants, setOf(plant.id))

        assertTrue(radar!!.distance > 0.0)
    }

    @Test
    fun findRadar_FarFromCampus_NoRadar() {
        val taksim = UserLocation(41.0369, 28.9850)

        assertNull(findRadar(taksim, DataSource.plants, setOf()))
        assertNull(findRadar(onCampus, DataSource.plants, DataSource.plantIds))
    }

    @Test
    fun campusMap_ControlPoint_OnTheRightBuilding() {
        assertEquals(173f, CampusMap.x(onCampus.latitude, onCampus.longitude), 15f)
        assertEquals(280f, CampusMap.y(onCampus.latitude, onCampus.longitude), 15f)
    }

    @Test
    fun dataSource_FortyPlantsWithFortyDifferentPlaces() {
        assertEquals(40, DataSource.plants.size)
        assertEquals(40, DataSource.plantIds.size)
        val spots = DataSource.plants.map { it.spot }
        spots.forEach { assertTrue(it.x in 0f..CampusMap.WIDTH && it.y in 0f..CampusMap.HEIGHT) }
        assertEquals(40, spots.map { it.latitude to it.longitude }.toSet().size)
        assertEquals(40, spots.map { it.x to it.y }.toSet().size)
    }

    @Test
    fun mapViewModel_BuildingTapped_NameShownThenHidden() {
        val viewModel = mapViewModel()
        val law = mapPosition(onCampus)!!

        viewModel.onMapTap(law.x, law.y)
        assertEquals(R.string.building_law, viewModel.selectedBuilding.value?.name)

        viewModel.onMapTap(2f, 2f)
        assertNull(viewModel.selectedBuilding.value)
    }

    @Test
    fun mapViewModel_TreeThenBuildingTapped_OnlyOneSelected() {
        val viewModel = mapViewModel()
        val plant = viewModel.plants.first()
        val law = mapPosition(onCampus)!!

        viewModel.onPlantClick(plant)
        assertEquals(plant, viewModel.selectedPlant.value)

        viewModel.onPlantCardClose()
        assertEquals(plant, viewModel.selectedPlant.value)
        viewModel.onMapTap(law.x, law.y)
        assertNull(viewModel.selectedPlant.value)
        assertEquals(R.string.building_law, viewModel.selectedBuilding.value?.name)

        viewModel.onPlantClick(plant)
        assertNull(viewModel.selectedBuilding.value)
    }

    @Test
    fun building_Contains_InsideAndOutsideOfTheShape() {
        val square = Building(R.string.building_law, listOf(0f, 0f, 10f, 0f, 10f, 10f, 0f, 10f))

        assertTrue(square.contains(5f, 5f))
        assertFalse(square.contains(15f, 5f))
    }

    @Test
    fun dataSource_EveryBuildingOnTheMap() {
        DataSource.buildings.forEach { building ->
            assertTrue(building.outline.size >= 6)
            building.outline.chunked(2).forEach { (x, y) ->
                assertTrue(x in 0f..CampusMap.WIDTH && y in 0f..CampusMap.HEIGHT)
            }
        }
    }
}
