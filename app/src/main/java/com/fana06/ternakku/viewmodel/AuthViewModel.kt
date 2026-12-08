package com.fana06.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val username: String = "",
    val error: String? = null,
    val successMessage: String? = null,
    val registrationComplete: Boolean = false
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.session.collect { session ->
                _uiState.update {
                    it.copy(
                        isCheckingSession = false,
                        isAuthenticated = !session.token.isNullOrBlank(),
                        username = session.username.orEmpty()
                    )
                }
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Email dan password wajib diisi.", successMessage = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, successMessage = null) }
            try {
                val user = repository.login(email, password)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        username = user.username,
                        error = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = readableError(exception))
                }
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Semua kolom wajib diisi.", successMessage = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, successMessage = null, registrationComplete = false) }
            try {
                val message = repository.register(username, email, password)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        registrationComplete = true,
                        successMessage = message,
                        error = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = readableError(exception))
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update {
                it.copy(isAuthenticated = false, username = "", error = null, successMessage = null)
            }
        }
    }

    fun clearFeedback() {
        _uiState.update {
            it.copy(error = null, successMessage = null, registrationComplete = false)
        }
    }

    private fun readableError(exception: Exception): String = when (exception) {
        is UnknownHostException, is ConnectException -> "Server belum dapat dijangkau. Pastikan backend aktif dan BASE_URL benar."
        is SocketTimeoutException -> "Koneksi ke server melewati batas waktu. Coba lagi."
        is IOException -> "Koneksi jaringan bermasalah. Periksa emulator dan backend."
        else -> exception.message ?: "Terjadi kesalahan. Coba lagi."
    }
}
