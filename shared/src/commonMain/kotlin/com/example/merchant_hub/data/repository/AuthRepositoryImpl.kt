package com.example.merchant_hub.data.repository

import com.example.merchant_hub.core.security.TokenStorage
import com.example.merchant_hub.data.remote.AuthApiService
import com.example.merchant_hub.data.remote.dto.LoginRequest
import com.example.merchant_hub.data.remote.dto.RegisterRequest
import com.example.merchant_hub.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow

class AuthRepositoryImpl(
    private val apiService: AuthApiService,
    private val tokenStorage: TokenStorage
) : AuthRepository {

    override suspend fun login(emailOrUserName: String, password: String): Result<Unit> {
        return runCatching {
            val response = apiService.login(
                LoginRequest(
                    emailOrUserName = emailOrUserName.trim(),
                    password = password
                )
            )
            val token = response.accessToken
            if (token.isNullOrBlank()) {
                throw IllegalStateException("Server did not return an access token")
            }
            tokenStorage.saveSession(
                accessToken = token,
                refreshToken = response.refreshToken,
                expiresAtUtc = response.expiresAtUtc,
                email = response.user?.email ?: emailOrUserName.trim(),
                userName = response.user?.userName ?: emailOrUserName.trim()
            )
            apiService.clearCachedTokens()
        }
    }

    override suspend fun register(
        userName: String,
        email: String,
        password: String,
        fullName: String
    ): Result<Unit> {
        return runCatching {
            val response = apiService.register(
                RegisterRequest(
                    userName = userName.trim(),
                    email = email.trim(),
                    password = password,
                    fullName = fullName.trim()
                )
            )
            val token = response.accessToken
            if (token.isNullOrBlank()) {
                throw IllegalStateException("Server did not return an access token")
            }
            tokenStorage.saveSession(
                accessToken = token,
                refreshToken = response.refreshToken,
                expiresAtUtc = response.expiresAtUtc,
                email = response.user?.email ?: email.trim(),
                userName = response.user?.userName ?: userName.trim()
            )
            apiService.clearCachedTokens()
        }
    }

    override suspend fun logout() {
        apiService.logout()
        tokenStorage.clearSession()
        apiService.clearCachedTokens()
    }

    override fun isAuthenticated(): Boolean {
        return tokenStorage.isAuthenticated()
    }

    override fun observeAuthState(): StateFlow<Boolean> {
        return tokenStorage.isAuthenticatedFlow
    }
}
