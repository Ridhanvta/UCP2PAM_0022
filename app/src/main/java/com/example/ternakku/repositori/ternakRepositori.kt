package com.example.ternakku.repositori

import com.example.ternakku.apiservice.SessionManager
import com.example.ternakku.apiservice.TernakApiService
import com.example.ternakku.modeldata.AuthResponse
import com.example.ternakku.modeldata.ErrorResponse
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.RegisterRequest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

interface TernakRepository {
    suspend fun register(username: String, email: String, password: String): ApiResult<AuthResponse>
    suspend fun login(email: String, password: String): ApiResult<AuthResponse>
    suspend fun getAllHewan(): ApiResult<List<Hewan>>
    suspend fun getHewanById(id: Int): ApiResult<Hewan>
    suspend fun createHewan(request: HewanRequest): ApiResult<Hewan>
    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<Hewan>
    suspend fun deleteHewan(id: Int): ApiResult<String>
    fun logout()
}

class NetworkTernakRepository(
    private val apiService: TernakApiService,
    private val sessionManager: SessionManager
) : TernakRepository {

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): ApiResult<AuthResponse> {
        return safeApiCall {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            ApiResult.Success(data = response, message = response.message)
        }
    }

    override suspend fun login(email: String, password: String): ApiResult<AuthResponse> {
        return safeApiCall {
            val response = apiService.login(
                LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )
            val token = response.token
            if (!token.isNullOrBlank()) {
                sessionManager.saveSession(token = token, user = response.user)
                ApiResult.Success(data = response, message = response.message)
            } else {
                ApiResult.HttpError(code = 401, message = response.message.ifBlank { null })
            }
        }
    }

    override suspend fun getAllHewan(): ApiResult<List<Hewan>> {
        return safeApiCall {
            val response = apiService.getAllHewan()
            if (response.success) {
                ApiResult.Success(data = response.data, message = response.message)
            } else {
                ApiResult.HttpError(code = 400, message = response.message.ifBlank { null })
            }
        }
    }

    override suspend fun getHewanById(id: Int): ApiResult<Hewan> {
        return safeApiCall {
            val response = apiService.getHewanById(id)
            val hewan = response.data
            if (response.success && hewan != null) {
                ApiResult.Success(data = hewan, message = response.message)
            } else {
                ApiResult.HttpError(code = 404, message = response.message.ifBlank { null })
            }
        }
    }

    override suspend fun createHewan(request: HewanRequest): ApiResult<Hewan> {
        return safeApiCall {
            val response = apiService.createHewan(request)
            val hewan = response.data
            if (response.success && hewan != null) {
                ApiResult.Success(data = hewan, message = response.message)
            } else {
                ApiResult.HttpError(code = 400, message = response.message.ifBlank { null })
            }
        }
    }

    override suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<Hewan> {
        return safeApiCall {
            val response = apiService.updateHewan(id, request)
            val hewan = response.data
            if (response.success && hewan != null) {
                ApiResult.Success(data = hewan, message = response.message)
            } else {
                ApiResult.HttpError(code = 400, message = response.message.ifBlank { null })
            }
        }
    }

    override suspend fun deleteHewan(id: Int): ApiResult<String> {
        return safeApiCall {
            val response = apiService.deleteHewan(id)
            if (response.success) {
                ApiResult.Success(data = response.message, message = response.message)
            } else {
                ApiResult.HttpError(code = 400, message = response.message.ifBlank { null })
            }
        }
    }

    override fun logout() {
        sessionManager.clearSession(expired = false)
    }

    private suspend fun <T> safeApiCall(block: suspend () -> ApiResult<T>): ApiResult<T> {
        return try {
            block()
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val parsedMessage = parseErrorMessage(errorBody)
            ApiResult.HttpError(code = e.code(), message = parsedMessage)
        } catch (e: IOException) {
            ApiResult.NetworkError
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiResult.HttpError(code = 500, message = null)
        }
    }

    private fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            val error = jsonParser.decodeFromString<ErrorResponse>(errorBody)
            error.message?.takeIf { it.isNotBlank() }
                ?: error.errors.firstNotNullOfOrNull { it.msg?.takeIf(String::isNotBlank) }
        } catch (_: Exception) {
            null
        }
    }
}
