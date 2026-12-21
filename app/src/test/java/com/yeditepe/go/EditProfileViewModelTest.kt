package com.yeditepe.go

import com.yeditepe.go.data.UserSettings
import com.yeditepe.go.fake.FakeSettingsRepository
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.rules.TestDispatcherRule
import com.yeditepe.go.ui.profile.EditProfileUiState
import com.yeditepe.go.ui.profile.EditProfileViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EditProfileViewModelTest {
    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private val settingsRepository = FakeSettingsRepository(UserSettings(name = "Ayşe", avatar = Avatar.AVATAR_3))
    private lateinit var viewModel: EditProfileViewModel

    @Before
    fun setupViewModel() {
        viewModel = EditProfileViewModel(settingsRepository)
    }

    @Test
    fun editProfileViewModel_Initialization_SavedNameAndAvatarShown() {
        assertEquals(EditProfileUiState(name = "Ayşe", selectedAvatar = Avatar.AVATAR_3), viewModel.editProfileUiState.value)
    }

    @Test
    fun editProfileViewModel_ChangedNotSaved_DatabaseUnchanged() = runTest {
        viewModel.updateName("Mehmet")
        viewModel.updateAvatar(Avatar.AVATAR_12)

        assertEquals(Avatar.AVATAR_12, viewModel.editProfileUiState.value.selectedAvatar)
        assertEquals(Avatar.AVATAR_3, settingsRepository.getSettingsStream().first().avatar)
        assertEquals("Ayşe", settingsRepository.getSettingsStream().first().name)
    }

    @Test
    fun editProfileViewModel_Saved_DatabaseUpdated() = runTest {
        viewModel.updateName("  Mehmet ")
        viewModel.updateAvatar(Avatar.AVATAR_12)
        viewModel.saveProfile()

        val saved = settingsRepository.getSettingsStream().first()
        assertEquals("Mehmet", saved.name)
        assertEquals(Avatar.AVATAR_12, saved.avatar)
    }

    @Test
    fun editProfileViewModel_LongName_Shortened() {
        viewModel.updateName("a".repeat(50))

        assertEquals(EditProfileViewModel.MAX_NAME_LENGTH, viewModel.editProfileUiState.value.name.length)
    }
}
