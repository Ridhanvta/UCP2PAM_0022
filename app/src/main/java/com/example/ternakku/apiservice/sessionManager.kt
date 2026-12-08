package com.example.ternakku.apiservice

import android.content.Context
import android.content.SharedPreferences
import com.example.ternakku.modeldata.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _isLoggedIn = MutableStateFlow(!getToken().isNullOrBlank())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    fun saveSession(token: String, user: UserDto?) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USERNAME, user?.username.orEmpty())
            .putString(KEY_EMAIL, user?.email.orEmpty())
            .apply()
        _sessionExpired.value = false
        _isLoggedIn.value = true
    }

    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, "").orEmpty()
    }

    fun getEmail(): String {
        return prefs.getString(KEY_EMAIL, "").orEmpty()
    }

    fun clearSession(expired: Boolean = false) {
        prefs.edit().clear().apply()
        _sessionExpired.value = expired
        _isLoggedIn.value = false
    }

    fun consumeSessionExpiredFlag() {
        _sessionExpired.value = false
    }

    companion object {
        private const val PREFS_NAME = "ternakku_session_prefs"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USERNAME = "user_username"
        private const val KEY_EMAIL = "user_email"
    }
}