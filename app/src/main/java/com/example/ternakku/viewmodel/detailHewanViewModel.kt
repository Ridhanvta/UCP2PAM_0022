package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.repositori.ApiResult
import com.example.ternakku.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailHewanUiState(
    val hewan: Hewan? = null,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: UiMessage? = null,
    val deleteSuccessMessage: UiMessage? = null
)

class DetailHewanViewModel(
    private val repository: TernakRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailHewanUiState())
    val uiState: StateFlow<DetailHewanUiState> = _uiState.asStateFlow()

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getHewanById(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            hewan = result.data,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.HttpError -> {
                    val msg = when {
                        result.code == 401 || result.code == 403 ->
                            UiMessage.Resource(R.string.err_sesi_berakhir)
                        !result.message.isNullOrBlank() ->
                            UiMessage.Text(result.message)
                        else ->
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

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, errorMessage = null) }
            when (val result = repository.deleteHewan(id)) {
                is ApiResult.Success -> {
                    val msg = if (result.message.isNotBlank()) {
                        UiMessage.Text(result.message)
                    } else {
                        UiMessage.Resource(R.string.msg_hapus_sukses)
                    }
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            deleteSuccessMessage = msg
                        )
                    }
                }
                is ApiResult.HttpError -> {
                    val msg = when {
                        result.code == 401 || result.code == 403 ->
                            UiMessage.Resource(R.string.err_sesi_berakhir)
                        !result.message.isNullOrBlank() ->
                            UiMessage.Text(result.message)
                        else ->
                            UiMessage.Resource(R.string.err_server_umum)
                    }
                    _uiState.update { it.copy(isDeleting = false, errorMessage = msg) }
                }
                is ApiResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            errorMessage = UiMessage.Resource(R.string.err_jaringan)
                        )
                    }
                }
            }
        }
    }
}