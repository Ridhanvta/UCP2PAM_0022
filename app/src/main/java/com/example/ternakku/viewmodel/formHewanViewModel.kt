package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.modeldata.FormHewanState
import com.example.ternakku.modeldata.StatusHewan
import com.example.ternakku.modeldata.toFormState
import com.example.ternakku.modeldata.toHewanRequest
import com.example.ternakku.repositori.ApiResult
import com.example.ternakku.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.text.ParseException
import java.util.Locale
import java.util.Date

data class FormHewanUiState(
    val form: FormHewanState = FormHewanState(),
    val isLoadingInitial: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: UiMessage? = null,
    val successMessage: UiMessage? = null
)

class FormHewanViewModel(
    private val repository: TernakRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormHewanUiState())
    val uiState: StateFlow<FormHewanUiState> = _uiState.asStateFlow()

    private val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun loadHewanForEdit(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingInitial = true, errorMessage = null) }
            when (val result = repository.getHewanById(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            form = result.data.toFormState(),
                            isLoadingInitial = false,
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
                    _uiState.update { it.copy(isLoadingInitial = false, errorMessage = msg) }
                }
                is ApiResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isLoadingInitial = false,
                            errorMessage = UiMessage.Resource(R.string.err_jaringan)
                        )
                    }
                }
            }
        }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(form = it.form.copy(nama = value), errorMessage = null) }
    }

    fun onJenisChange(value: String) {
        _uiState.update { it.copy(form = it.form.copy(jenis = value), errorMessage = null) }
    }

    fun onTanggalLahirChange(value: String) {
        _uiState.update { it.copy(form = it.form.copy(tanggalLahir = value), errorMessage = null) }
    }

    fun onHargaChange(value: String) {
        val digitOnly = value.filter { it.isDigit() }
        _uiState.update { it.copy(form = it.form.copy(harga = digitOnly), errorMessage = null) }
    }

    fun onStatusChange(value: String) {
        _uiState.update { it.copy(form = it.form.copy(status = value), errorMessage = null) }
    }

    fun simpanHewan(editId: Int? = null) {
        val form = _uiState.value.form
        if (form.nama.isBlank() || form.jenis.isBlank() || form.harga.isBlank() || form.status.isBlank()) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_field_wajib)) }
            return
        }
        if (form.nama.trim().length > 255 || form.jenis.trim().length > 255) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_field_panjang)) }
            return
        }
        if (!Regex("^[\\p{L}\\p{N} ]+$").matches(form.nama)) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_nama_invalid)) }
            return
        }
        if (form.status !in StatusHewan.opsiStatus) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_status_invalid)) }
            return
        }

        val hargaAngka = form.harga.filter { it.isDigit() }.toIntOrNull() ?: 0
        if (hargaAngka <= 0) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_harga_invalid)) }
            return
        }

        val tglTrimmed = form.tanggalLahir.trim()
        if (tglTrimmed.isNotEmpty() && !isValidDate(tglTrimmed)) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_tanggal_invalid)) }
            return
        }
        if (tglTrimmed.isNotEmpty() && isFutureDate(tglTrimmed)) {
            _uiState.update { it.copy(errorMessage = UiMessage.Resource(R.string.err_tanggal_masa_depan)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val request = form.toHewanRequest()
            val result = if (editId == null) {
                repository.createHewan(request)
            } else {
                repository.updateHewan(editId, request)
            }

            when (result) {
                is ApiResult.Success -> {
                    val defaultRes = if (editId == null) R.string.msg_simpan_sukses else R.string.msg_update_sukses
                    val msg = if (result.message.isNotBlank()) {
                        UiMessage.Text(result.message)
                    } else {
                        UiMessage.Resource(defaultRes)
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = msg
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
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = msg) }
                }
                is ApiResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = UiMessage.Resource(R.string.err_jaringan)
                        )
                    }
                }
            }
        }
    }

    private fun isValidDate(value: String): Boolean {
        if (!dateRegex.matches(value)) return false
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
        return try {
            val parsed = formatter.parse(value) ?: return false
            formatter.format(parsed) == value
        } catch (_: ParseException) {
            false
        }
    }

    private fun isFutureDate(value: String): Boolean {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
        return formatter.parse(value)?.after(Date()) == true
    }
}
