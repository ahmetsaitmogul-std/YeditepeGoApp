package com.yeditepe.go

import com.yeditepe.go.fake.FakeAuthRepository
import com.yeditepe.go.fake.FakeDataSource
import com.yeditepe.go.fake.FakeSettingsRepository
import com.yeditepe.go.fake.FakeSyncRepository
import com.yeditepe.go.rules.TestDispatcherRule
import com.yeditepe.go.ui.login.LoginMessage
import com.yeditepe.go.ui.login.LoginViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {
    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val syncRepository = FakeSyncRepository()
    private val settingsRepository = FakeSettingsRepository()
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setupViewModel() {
        viewModel = LoginViewModel(authRepository, syncRepository, settingsRepository)
    }

    @Test
    fun loginViewModel_EmptyFields_ErrorShown() {
        var done = false

        viewModel.signIn { done = true }

        assertEquals(LoginMessage.EMPTY_FIELDS, viewModel.loginUiState.value.message)
        assertFalse(done)
    }

    @Test
    fun loginViewModel_CorrectSignIn_SyncStartedAndDone() {
        var done = false
        viewModel.updateEmail(FakeDataSource.email)
        viewModel.updatePassword("secret1")

        viewModel.signIn { done = true }

        assertTrue(done)
        assertEquals(FakeDataSource.userId, syncRepository.syncedUserId)
        assertFalse(viewModel.loginUiState.value.isBusy)
    }

    @Test
    fun loginViewModel_NotSchoolEmail_ErrorShown() {
        var done = false
        viewModel.updateEmail("someone@gmail.com")
        viewModel.updatePassword("secret1")

        viewModel.signIn { done = true }

        assertEquals(LoginMessage.NOT_SCHOOL_EMAIL, viewModel.loginUiState.value.message)
        assertFalse(done)
    }

    @Test
    fun loginViewModel_SignUp_VerifyMessageAndNameSaved() = runTest {
        viewModel.updateName(" Ayşe ")
        viewModel.updateEmail(FakeDataSource.email)
        viewModel.updatePassword("secret1")

        viewModel.signUp()

        assertEquals(LoginMessage.VERIFY_SENT, viewModel.loginUiState.value.message)
        assertEquals("", viewModel.loginUiState.value.password)
        assertEquals("Ayşe", settingsRepository.getSettingsStream().first().name)
    }

    @Test
    fun loginViewModel_ResetPasswordWithoutEmail_ErrorShown() {
        viewModel.resetPassword()

        assertEquals(LoginMessage.EMPTY_EMAIL, viewModel.loginUiState.value.message)
    }

    @Test
    fun loginViewModel_ResetPassword_LinkSent() {
        viewModel.updateEmail(" ${FakeDataSource.email} ")

        viewModel.resetPassword()

        assertEquals(LoginMessage.RESET_SENT, viewModel.loginUiState.value.message)
        assertEquals(FakeDataSource.email, authRepository.resetEmail)
    }
}
