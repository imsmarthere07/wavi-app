package com.wavi.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wavi.app.core.data.AuthRepository
import com.wavi.app.core.data.AuthResult
import com.wavi.app.core.local.LoginHistoryEntity
import com.wavi.app.core.local.UserProfileEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = true,
    val currentUser: UserProfileEntity? = null,
    val deviceId: String = "",
    val errorMessage: String? = null,
    val recoveryCodeBanner: String? = null,
    val fetchedSecretQuestion: String? = null,
    val passwordResetSuccess: Boolean = false,
    val loginHistory: List<LoginHistoryEntity> = emptyList()
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState(deviceId = repo.getDeviceId()))
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val restored = repo.getRestoredUser()
            _state.value = _state.value.copy(
                isLoading = false,
                currentUser = restored
            )
            if (restored != null) {
                observeHistory(restored.username)
            }
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(
            errorMessage = null,
            passwordResetSuccess = false
        )
    }

    fun dismissRecoveryCodeBanner() {
        _state.value = _state.value.copy(recoveryCodeBanner = null)
    }

    fun register(
        username: String,
        profileName: String,
        password: String,
        confirmPassword: String,
        secretQuestion: String,
        secretAnswer: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            when (val res = repo.register(username, profileName, password, confirmPassword, secretQuestion, secretAnswer)) {
                is AuthResult.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        currentUser = res.user,
                        recoveryCodeBanner = res.generatedRecoveryCode
                    )
                    observeHistory(res.user.username)
                }
                is AuthResult.Error -> {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun login(username: String, password: String, rememberMe: Boolean) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            when (val res = repo.login(username, password, rememberMe)) {
                is AuthResult.Success -> {
                    _state.value = _state.value.copy(isLoading = false, currentUser = res.user)
                    observeHistory(res.user.username)
                }
                is AuthResult.Error -> {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun loadSecretQuestion(username: String) {
        viewModelScope.launch {
            val q = repo.getSecretQuestion(username)
            _state.value = _state.value.copy(
                fetchedSecretQuestion = q,
                errorMessage = if (q == null) "Account not found for username." else null
            )
        }
    }

    fun resetPassword(username: String, answerOrCode: String, newPassword: String, confirmNewPassword: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null, passwordResetSuccess = false)
            when (val res = repo.resetPasswordWithRecovery(username, answerOrCode, newPassword, confirmNewPassword)) {
                is AuthResult.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        passwordResetSuccess = true,
                        fetchedSecretQuestion = null
                    )
                }
                is AuthResult.Error -> {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun logout(allDevices: Boolean) {
        viewModelScope.launch {
            repo.logout(allDevices)
            _state.value = _state.value.copy(
                currentUser = null,
                loginHistory = emptyList(),
                recoveryCodeBanner = null
            )
        }
    }

    private fun observeHistory(username: String) {
        viewModelScope.launch {
            repo.observeLoginHistory(username).collectLatest { list ->
                _state.value = _state.value.copy(loginHistory = list)
            }
        }
    }
}
