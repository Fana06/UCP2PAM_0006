package com.fana06.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.ternakku.data.model.Hewan
import com.fana06.ternakku.data.model.HewanRequest
import com.fana06.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class HewanUiState(
    val isLoading: Boolean = false,
    val isLoadingDetail: Boolean = false,
    val isSaving: Boolean = false,
    val items: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val error: String? = null
)

class HewanViewModel(
    private val repository: HewanRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState = _uiState.asStateFlow()

    fun loadAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val items = repository.getAll()
                _uiState.update { it.copy(isLoading = false, items = items, error = null) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update { it.copy(isLoading = false, error = readableError(exception)) }
            }
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetail = true, selectedHewan = null, error = null) }
            try {
                val item = repository.getById(id)
                _uiState.update { it.copy(isLoadingDetail = false, selectedHewan = item, error = null) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update { it.copy(isLoadingDetail = false, error = readableError(exception)) }
            }
        }
    }

    fun create(request: HewanRequest, onSuccess: () -> Unit) {
        mutate(onSuccess) {
            repository.create(request)
        }
    }

    fun update(id: Int, request: HewanRequest, onSuccess: () -> Unit) {
        mutate(onSuccess) {
            repository.update(id, request)
        }
    }

    fun delete(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                repository.delete(id)
                val latest = repository.getAll()
                _uiState.update {
                    it.copy(isSaving = false, items = latest, selectedHewan = null, error = null)
                }
                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update { it.copy(isSaving = false, error = readableError(exception)) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun mutate(onSuccess: () -> Unit, operation: suspend () -> Hewan) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                val saved = operation()
                val latest = repository.getAll()
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        items = latest,
                        selectedHewan = saved,
                        error = null
                    )
                }
                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update { it.copy(isSaving = false, error = readableError(exception)) }
            }
        }
    }

    private fun readableError(exception: Exception): String = when (exception) {
        is UnknownHostException, is ConnectException -> "Server belum dapat dijangkau. Periksa BASE_URL dan backend."
        is SocketTimeoutException -> "Koneksi ke server melewati batas waktu."
        is IOException -> "Koneksi jaringan bermasalah."
        else -> exception.message ?: "Terjadi kesalahan. Coba lagi."
    }
}
