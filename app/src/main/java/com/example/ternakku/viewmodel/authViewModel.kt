package com.example.ternakku.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.apiservice.SessionManager
import com.example.ternakku.repositori.ApiResult
import com.example.ternakku.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: UiMessage? = null,
    val infoMessage: UiMessage? = null,
    val isAuthSuccess: Boolean = false
)

class AuthViewModel(
    private val repository: TernakRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isLoggedIn: StateFlow<Boolean> = sessionManager.isLoggedIn
    val sessionExpired: StateFlow<Boolean> = sessionManager.sessionExpired

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    fun resetAuthSuccess() {
        _uiState.update { it.copy(isAuthSuccess = false) }
    }

    fun resetForm() {
        _uiState.value = AuthUiState()
    }

    fun consumeSessionExpired() {
        sessionManager.consumeSessionExpiredFlag()
        _uiState.update {
            it.copy(errorMessage = UiMessage.Resource(R.string.err_sesi_berakhir))
        }
    }

    fun login() {
        val current = _uiState.value
        if (current.email.isBlank() || current.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_field_wajib)) }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(current.email.trim()).matches()) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_email_invalid)) }
            return
        }
        if (current.password.toByteArray(Charsets.UTF_8).size > 72) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_password_panjang)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val result = repository.login(current.email, current.password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            password = "",
                            isAuthSuccess = true
                        )
                    }
                }
                is ApiResult.HttpError -> {
                    val msg = if (!result.message.isNullOrBlank()) {
                        UiMessage.Text(result.message)
                    } else {
                        UiMessage.Resource(R.string.err_server_umum)
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
                is ApiResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = UiMessage.Resource(R.string.err_jaringan)
                        )
                    }
                }
            }
        }
    }

    fun register() {
        val current = _uiState.value
        if (current.username.isBlank() || current.email.isBlank() || current.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_field_wajib)) }
            return
        }
        val username = current.username
        if (username.length !in 3..50 || !Regex("^[\\p{L}\\p{N}]+$").matches(username)) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_username_invalid)) }
            return
        }
        if (current.email.trim().length > 254 || !Patterns.EMAIL_ADDRESS.matcher(current.email.trim()).matches()) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_email_invalid)) }
            return
        }
        if (current.password.length < 8) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_password_pendek)) }
            return
        }
        if (current.password.toByteArray(Charsets.UTF_8).size > 72) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_password_panjang)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val result = repository.register(username, current.email, current.password)) {
                is ApiResult.Success -> {
                    val successMsg = if (result.message.isNotBlank()) {
                        UiMessage.Text(result.message)
                    } else {
                        UiMessage.Resource(R.string.msg_register_sukses)
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            password = "",
                            infoMessage = successMsg,
                            isAuthSuccess = true
                        )
                    }
                }
                is ApiResult.HttpError -> {
                    val msg = if (!result.message.isNullOrBlank()) {
                        UiMessage.Text(result.message)
                    } else {
                        UiMessage.Resource(R.string.err_server_umum)
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
                is ApiResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = UiMessage.Resource(R.string.err_jaringan)
                        )
                    }
                }
            }
        }
    }
}
