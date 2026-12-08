package com.example.ternakku.apiservice

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        val isAuthEndpoint = path.contains("auth/login") || path.contains("auth/register")
        val token = sessionManager.getToken()

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!isAuthEndpoint && !token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())

        if (!isAuthEndpoint && (response.code == 401 || response.code == 403)) {
            sessionManager.clearSession(expired = true)
        }

        return response
    }
}