package com.yeditepe.go

import com.yeditepe.go.data.UserSettings
import com.yeditepe.go.fake.FakeAuthRepository
import com.yeditepe.go.fake.FakeDataSource
import com.yeditepe.go.fake.FakePlantsRepository
import com.yeditepe.go.fake.FakeSettingsRepository
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.Level
import com.yeditepe.go.rules.TestDispatcherRule
import com.yeditepe.go.ui.profile.AchievementsUiState
import com.yeditepe.go.ui.profile.AchievementsViewModel
import com.yeditepe.go.ui.profile.ProfileUiState
import com.yeditepe.go.ui.profile.ProfileViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {
    @get:Rule
    val testDispatcher = TestDispatcherRule()

    @Test
    fun profileViewModel_Initialization_NameAvatarAndCountLoaded() = runTest {
        val viewModel = ProfileViewModel(
            plantsRepository = FakePlantsRepository(FakeDataSource.discoveredIds),
            settingsRepository = FakeSettingsRepository(UserSettings(name = "Ayşe", avatar = Avatar.AVATAR_7)),
            authRepository = FakeAuthRepository(signedIn = true),
        )
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.profileUiState.collect() }

        assertEquals(
            ProfileUiState(name = "Ayşe", email = FakeDataSource.email, avatar = Avatar.AVATAR_7, discoveredCount = 2),
            viewModel.profileUiState.value
        )
        assertEquals(Level.LEAF_SPOTTER, viewModel.profileUiState.value.level)
    }

    @Test
    fun profileViewModel_Guest_NoEmail() = runTest {
        val viewModel = ProfileViewModel(
            plantsRepository = FakePlantsRepository(),
            settingsRepository = FakeSettingsRepository(),
            authRepository = FakeAuthRepository(signedIn = false),
        )
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.profileUiState.collect() }

        assertEquals(null, viewModel.profileUiState.value.email)
    }

    @Test
    fun achievementsViewModel_ThreePlantsFound_PlantSeekerLevel() = runTest {
        val viewModel = AchievementsViewModel(FakePlantsRepository(setOf(9, 10, 12)))
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.achievementsUiState.collect() }

        assertEquals(AchievementsUiState(discoveredCount = 3), viewModel.achievementsUiState.value)
        assertEquals(Level.PLANT_SEEKER, viewModel.achievementsUiState.value.level)
    }

    @Test
    fun level_PlantCounts_RightLevels() {
        assertEquals(Level.LEAF_SPOTTER, Level.forPlants(0))
        assertEquals(Level.LEAF_SPOTTER, Level.forPlants(2))
        assertEquals(Level.PLANT_SEEKER, Level.forPlants(3))
        assertEquals(Level.GREEN_THUMB, Level.forPlants(10))
        assertEquals(Level.BOTANIST, Level.forPlants(39))
        assertEquals(Level.HEAD_GARDENER, Level.forPlants(40))
    }
}
