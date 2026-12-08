package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.apiservice.SessionManager
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.repositori.ApiResult
import com.example.ternakku.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DaftarHewanUiState(
    val semuaHewan: List<Hewan> = emptyList(),
    val hasilPencarian: List<Hewan> = emptyList(),
    val queryPencarian: String = "",
    val usernameAktif: String = "",
    val isLoading: Boolean = false,
    val errorMessage: UiMessage? = null
)

class DaftarHewanViewModel(
    private val repository: TernakRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DaftarHewanUiState(usernameAktif = sessionManager.getUsername())
    )
    val uiState: StateFlow<DaftarHewanUiState> = _uiState.asStateFlow()

    init {
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    usernameAktif = sessionManager.getUsername()
                )
            }
            when (val result = repository.getAllHewan()) {
                is ApiResult.Success -> {
                    val list = result.data
                    val query = _uiState.value.queryPencarian
                    _uiState.update {
                        it.copy(
                            semuaHewan = list,
                            hasilPencarian = filterList(list, query),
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

    fun onQueryChange(newQuery: String) {
        _uiState.update { state ->
            state.copy(
                queryPencarian = newQuery,
                hasilPencarian = filterList(state.semuaHewan, newQuery)
            )
        }
    }

    fun logout() {
        repository.logout()
    }

    private fun filterList(source: List<Hewan>, query: String): List<Hewan> {
        val keyword = query.trim()
        if (keyword.isEmpty()) return source
        return source.filter { hewan ->
            hewan.nama.contains(keyword, ignoreCase = true) ||
                    hewan.jenis.contains(keyword, ignoreCase = true)
        }
    }
}