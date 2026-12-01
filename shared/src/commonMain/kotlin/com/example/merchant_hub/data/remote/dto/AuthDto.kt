package com.example.merchant_hub.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val emailOrUserName: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val userName: String,
    val email: String,
    val password: String,
    val fullName: String
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String?
)

@Serializable
data class UserProfileDto(
    val id: String? = null,
    val userName: String? = null,
    val email: String? = null,
    val fullName: String? = null,
    val roles: List<String>? = null
)

@Serializable
data class AuthResponse(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAtUtc: String? = null,
    val user: UserProfileDto? = null
)

@Serializable
data class ApiErrorResponse(
    val title: String? = null,
    val detail: String? = null,
    val message: String? = null
)
