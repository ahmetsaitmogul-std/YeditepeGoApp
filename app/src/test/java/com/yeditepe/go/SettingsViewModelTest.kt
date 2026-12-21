package com.yeditepe.go

import com.yeditepe.go.data.UserSettings
import com.yeditepe.go.fake.FakeAuthRepository
import com.yeditepe.go.fake.FakeSettingsRepository
import com.yeditepe.go.fake.FakeSyncRepository
import com.yeditepe.go.model.Language
import com.yeditepe.go.rules.TestDispatcherRule
import com.yeditepe.go.ui.profile.SettingsViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {
    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private val authRepository = FakeAuthRepository(signedIn = true)
    private val syncRepository = FakeSyncRepository()
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setupViewModel() {
        viewModel = SettingsViewModel(FakeSettingsRepository(), authRepository, syncRepository)
    }

    @Test
    fun settingsViewModel_VibrationAndLanguageChanged_SettingsUpdated() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.settingsUiState.collect() }

        viewModel.updateVibration(true)
        viewModel.updateLanguage(Language.TR)

        assertEquals(UserSettings(vibration = true, language = Language.TR), viewModel.settingsUiState.value)
    }

    @Test
    fun settingsViewModel_SignOut_SignedOutAndPhoneDataCleared() {
        assertTrue(viewModel.isSignedIn)

        viewModel.signOut()

        assertFalse(viewModel.isSignedIn)
        assertTrue(syncRepository.cleared)
    }

    @Test
    fun settingsViewModel_GuestSignOut_GuestDataKept() {
        val guestSync = FakeSyncRepository()
        val guestViewModel = SettingsViewModel(FakeSettingsRepository(), FakeAuthRepository(), guestSync)

        guestViewModel.signOut()

        assertFalse(guestSync.cleared)
    }
}
