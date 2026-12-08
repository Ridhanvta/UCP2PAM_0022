package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class UserDto(
    val id: String? = null,
    val username: String = "",
    val email: String = ""
)

@Serializable
data class AuthResponse(
    val success: Boolean? = null,
    val message: String = "",
    val token: String? = null,
    val user: UserDto? = null
)

@Serializable
data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationError> = emptyList()
)

@Serializable
data class ValidationError(
    val msg: String? = null
)
