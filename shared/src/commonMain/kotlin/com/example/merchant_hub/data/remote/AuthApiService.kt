package com.example.merchant_hub.data.remote

import com.example.merchant_hub.core.network.HttpClientFactory
import com.example.merchant_hub.data.remote.dto.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.http.setCookie

class AuthApiException(message: String) : Exception(message)

class AuthApiService(
    private val httpClient: HttpClient,
    private val refreshClient: HttpClient
) {
    fun clearCachedTokens() {
        httpClient.authProvider<BearerAuthProvider>()?.clearToken()
    }
    suspend fun login(request: LoginRequest): AuthResponse {
        val response = httpClient.post("/auth/login") {
            setBody(request)
        }
        return parseAuthResponse(response)
    }

    suspend fun register(request: RegisterRequest): AuthResponse {
        val response = httpClient.post("/auth/register") {
            setBody(request)
        }
        return parseAuthResponse(response)
    }

    suspend fun refreshToken(refreshToken: String): AuthResponse {
        val response = refreshClient.post("/auth/refresh-token") {
            setBody(RefreshTokenRequest(refreshToken = refreshToken))
        }
        return parseAuthResponse(response)
    }

    suspend fun logout() {
        runCatching {
            httpClient.post("/auth/logout")
        }
    }

    suspend fun getMe(): UserProfileDto {
        val response = httpClient.get("/auth/me")
        if (!response.status.isSuccess()) {
            throw AuthApiException(extractErrorMessage(response))
        }
        return response.body()
    }

    private suspend fun parseAuthResponse(response: HttpResponse): AuthResponse {
        if (!response.status.isSuccess()) {
            throw AuthApiException(extractErrorMessage(response))
        }
        val body = response.body<AuthResponse>()
        val cookieRefresh = response.setCookie()
            .firstOrNull { it.name.contains("refresh", ignoreCase = true) }
            ?.value
        return if (body.refreshToken.isNullOrBlank() && !cookieRefresh.isNullOrBlank()) {
            body.copy(refreshToken = cookieRefresh)
        } else {
            body
        }
    }

    private suspend fun extractErrorMessage(response: HttpResponse): String {
        val raw = runCatching { response.bodyAsText() }.getOrNull().orEmpty()
        if (raw.isNotBlank()) {
            val parsed = runCatching {
                HttpClientFactory.jsonConfig.decodeFromString<ApiErrorResponse>(raw)
            }.getOrNull()
            val candidate = parsed?.detail ?: parsed?.message ?: parsed?.title
            if (!candidate.isNullOrBlank()) {
                return candidate
            }
        }
        return "HTTP ${response.status.value}: ${response.status.description}"
    }
}
