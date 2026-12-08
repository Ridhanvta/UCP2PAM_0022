package com.example.ternakku.repositori

sealed interface ApiResult<out T> {
    data class Success<T>(
        val data: T,
        val message: String = ""
    ) : ApiResult<T>

    data class HttpError(
        val code: Int,
        val message: String?
    ) : ApiResult<Nothing>

    data object NetworkError : ApiResult<Nothing>
}