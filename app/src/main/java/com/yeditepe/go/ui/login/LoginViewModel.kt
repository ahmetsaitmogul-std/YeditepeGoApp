package com.yeditepe.go.ui.login

import androidx.annotation.StringRes
import com.yeditepe.go.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.yeditepe.go.data.AuthRepository
import com.yeditepe.go.data.SettingsRepository
import com.yeditepe.go.data.SyncRepository
import com.yeditepe.go.data.EmailNotVerifiedException
import com.yeditepe.go.data.NotSchoolEmailException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoginMessage(@StringRes val text: Int, val isError: Boolean = true) {
    EMPTY_FIELDS(R.string.login_empty_fields),
    EMPTY_EMAIL(R.string.login_empty_email),
    NOT_SCHOOL_EMAIL(R.string.login_not_school_email),
    WRONG_LOGIN(R.string.login_wrong_login),
    BAD_EMAIL(R.string.login_bad_email),
    EMAIL_USED(R.string.login_email_used),
    WEAK_PASSWORD(R.string.login_weak_password),
    NOT_VERIFIED(R.string.login_not_verified),
    TOO_MANY(R.string.login_too_many),
    NO_INTERNET(R.string.login_no_internet),
    UNKNOWN(R.string.login_unknown),
    VERIFY_SENT(R.string.login_verify_sent, isError = false),
    RESET_SENT(R.string.login_reset_sent, isError = false),
}

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val syncRepository: SyncRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val _loginUiState = MutableStateFlow(LoginUiState())
    val loginUiState: StateFlow<LoginUiState> = _loginUiState.asStateFlow()

    fun updateName(name: String) {
        _loginUiState.update { it.copy(name = name) }
    }

    fun updateEmail(email: String) {
        _loginUiState.update { it.copy(email = email) }
    }

    fun updatePassword(password: String) {
        _loginUiState.update { it.copy(password = password) }
    }

    fun signIn(onDone: () -> Unit) = submit {
        authRepository.signIn(_loginUiState.value.email.trim(), _loginUiState.value.password)
        authRepository.userId?.let(syncRepository::start)
        onDone()
    }

    fun signUp() = submit {
        val state = _loginUiState.value
        authRepository.signUp(state.email.trim(), state.password)
        val settings = settingsRepository.getSettingsStream().first()
        settingsRepository.updateProfile(state.name.trim(), settings.avatar)
        _loginUiState.update { it.copy(password = "", message = LoginMessage.VERIFY_SENT) }
    }

    fun resetPassword() {
        if (_loginUiState.value.email.isBlank()) {
            _loginUiState.update { it.copy(message = LoginMessage.EMPTY_EMAIL) }
            return
        }
        submit(needsPassword = false) {
            authRepository.resetPassword(_loginUiState.value.email.trim())
            _loginUiState.update { it.copy(message = LoginMessage.RESET_SENT) }
        }
    }

    private fun submit(needsPassword: Boolean = true, action: suspend () -> Unit) {
        val state = _loginUiState.value
        if (state.isBusy) return
        if (state.email.isBlank() || (needsPassword && state.password.isEmpty())) {
            _loginUiState.update { it.copy(message = LoginMessage.EMPTY_FIELDS) }
            return
        }
        _loginUiState.update { it.copy(isBusy = true, message = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (e: Exception) {
                _loginUiState.update { it.copy(message = messageFor(e)) }
            }
            _loginUiState.update { it.copy(isBusy = false) }
        }
    }

    private fun messageFor(e: Exception): LoginMessage = when (e) {
        is NotSchoolEmailException -> LoginMessage.NOT_SCHOOL_EMAIL
        is EmailNotVerifiedException -> LoginMessage.NOT_VERIFIED
        is FirebaseNetworkException -> LoginMessage.NO_INTERNET
        is FirebaseTooManyRequestsException -> LoginMessage.TOO_MANY
        is FirebaseAuthException -> when (e.errorCode) {
            "ERROR_INVALID_EMAIL" -> LoginMessage.BAD_EMAIL
            "ERROR_EMAIL_ALREADY_IN_USE" -> LoginMessage.EMAIL_USED
            "ERROR_WEAK_PASSWORD" -> LoginMessage.WEAK_PASSWORD
            "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND" -> LoginMessage.WRONG_LOGIN
            "ERROR_TOO_MANY_REQUESTS" -> LoginMessage.TOO_MANY
            else -> LoginMessage.UNKNOWN
        }
        else -> LoginMessage.UNKNOWN
    }
}

data class LoginUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isBusy: Boolean = false,
    val message: LoginMessage? = null,
)
