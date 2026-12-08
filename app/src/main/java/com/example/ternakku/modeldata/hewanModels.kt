package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"

    val opsiStatus = listOf(TERSEDIA, TERJUAL)
}

@Serializable
data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = StatusHewan.TERSEDIA
)

@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String
)

@Serializable
data class HewanListResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: List<Hewan> = emptyList()
)

@Serializable
data class HewanSingleResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: Hewan? = null
)

@Serializable
data class DeleteResponse(
    val success: Boolean = false,
    val message: String = ""
)


data class FormHewanState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = StatusHewan.TERSEDIA
)

fun FormHewanState.toHewanRequest(): HewanRequest {
    val hargaBersih = harga.filter { it.isDigit() }.toIntOrNull() ?: 0
    val tanggalFinal = tanggalLahir.trim().ifBlank { null }
    return HewanRequest(
        nama = nama.trim(),
        jenis = jenis.trim(),
        tanggalLahir = tanggalFinal,
        harga = hargaBersih,
        status = status
    )
}

fun Hewan.toFormState(): FormHewanState {
    return FormHewanState(
        nama = nama,
        jenis = jenis,
        tanggalLahir = tanggalLahir.orEmpty(),
        harga = harga.toString(),
        status = status.ifBlank { StatusHewan.TERSEDIA }
    )
}