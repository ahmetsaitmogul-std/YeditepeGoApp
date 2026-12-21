package com.yeditepe.go

import com.yeditepe.go.data.UserSettings
import com.yeditepe.go.fake.FakeAuthRepository
import com.yeditepe.go.fake.FakeSettingsRepository
import com.yeditepe.go.model.Language
import com.yeditepe.go.rules.TestDispatcherRule
import com.yeditepe.go.ui.AppUiState
import com.yeditepe.go.ui.AppViewModel
import com.yeditepe.go.ui.login.LoginDestination
import com.yeditepe.go.ui.map.MapDestination
import com.yeditepe.go.ui.onboarding.OnboardingDestination
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppViewModelTest {
    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private val onboardingSeen = UserSettings(onboardingDone = true)

    @Test
    fun appViewModel_FirstStart_StartsOnOnboarding() {
        val viewModel = AppViewModel(FakeSettingsRepository(), FakeAuthRepository(signedIn = false))

        assertEquals(OnboardingDestination.route, viewModel.startDestination.value)
    }

    @Test
    fun appViewModel_Guest_StartsOnLogin() {
        val viewModel = AppViewModel(FakeSettingsRepository(onboardingSeen), FakeAuthRepository(signedIn = false))

        assertEquals(LoginDestination.route, viewModel.startDestination.value)
    }

    @Test
    fun appViewModel_SignedIn_StartsOnMap() {
        val viewModel = AppViewModel(FakeSettingsRepository(onboardingSeen), FakeAuthRepository(signedIn = true))

        assertEquals(MapDestination.route, viewModel.startDestination.value)
    }

    @Test
    fun appViewModel_TurkishSaved_TurkishLanguage() = runTest {
        val viewModel = AppViewModel(
            FakeSettingsRepository(UserSettings(language = Language.TR)),
            FakeAuthRepository(),
        )
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.appUiState.collect() }

        assertEquals(AppUiState(language = Language.TR), viewModel.appUiState.value)
    }
}
