package com.example.merchant_hub.core.network

import co.touchlab.kermit.Logger
import com.example.merchant_hub.core.security.TokenStorage
import com.example.merchant_hub.data.remote.dto.AuthResponse
import com.example.merchant_hub.data.remote.dto.RefreshTokenRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.plugin
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.encodedPath
import io.ktor.http.isSuccess
import io.ktor.http.setCookie
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

object HttpClientFactory {

    private val logger = Logger.withTag("KtorHttp")
    private val refreshMutex = Mutex()

    val jsonConfig = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    private val refreshClient: HttpClient by lazy {
        HttpClient {
            install(ContentNegotiation) {
                json(jsonConfig)
            }
            defaultRequest {
                url(gatewayBaseUrl)
                contentType(ContentType.Application.Json)
            }
        }
    }

    fun create(tokenStorage: TokenStorage): HttpClient {
        val client = HttpClient {
            install(ContentNegotiation) {
                json(jsonConfig)
            }

            install(Logging) {
                level = LogLevel.HEADERS
                logger = object : io.ktor.client.plugins.logging.Logger {
                    override fun log(message: String) {
                        this@HttpClientFactory.logger.d { message }
                    }
                }
            }

            defaultRequest {
                url(gatewayBaseUrl)
                contentType(ContentType.Application.Json)
            }

            install(Auth) {
                bearer {
                    loadTokens {
                        val access = tokenStorage.getAccessToken()
                        if (!access.isNullOrBlank()) {
                            BearerTokens(
                                accessToken = access,
                                refreshToken = tokenStorage.getRefreshToken() ?: ""
                            )
                        } else {
                            null
                        }
                    }

                    refreshTokens {
                        refreshSessionLocked(
                            tokenStorage = tokenStorage,
                            failedAccess = oldTokens?.accessToken
                        )
                    }

                    sendWithoutRequest { request ->
                        val path = request.url.encodedPath
                        !path.endsWith("/auth/login") &&
                            !path.endsWith("/auth/register") &&
                            !path.endsWith("/auth/refresh-token")
                    }
                }
            }
        }

        client.plugin(HttpSend).intercept { request ->
            val call = execute(request)
            val path = request.url.encodedPath
            val isPublicAuth = path.endsWith("/auth/login") ||
                path.endsWith("/auth/register") ||
                path.endsWith("/auth/refresh-token") ||
                path.endsWith("/auth/logout")
            if (call.response.status == HttpStatusCode.Unauthorized && !isPublicAuth) {
                val failedAccess = request.headers[HttpHeaders.Authorization]
                    ?.removePrefix("Bearer ")
                    ?.trim()
                val refreshed = refreshSessionLocked(
                    tokenStorage = tokenStorage,
                    failedAccess = failedAccess
                )
                if (refreshed != null) {
                    client.authProvider<BearerAuthProvider>()?.clearToken()
                    request.headers.remove(HttpHeaders.Authorization)
                    request.headers.append(HttpHeaders.Authorization, "Bearer ${refreshed.accessToken}")
                    val retryCall = execute(request)
                    if (retryCall.response.status == HttpStatusCode.Unauthorized) {
                        tokenStorage.clearSession()
                        client.authProvider<BearerAuthProvider>()?.clearToken()
                    }
                    retryCall
                } else {
                    tokenStorage.clearSession()
                    client.authProvider<BearerAuthProvider>()?.clearToken()
                    call
                }
            } else {
                call
            }
        }

        return client
    }

    private suspend fun refreshSessionLocked(
        tokenStorage: TokenStorage,
        failedAccess: String?
    ): BearerTokens? {
        return refreshMutex.withLock {
            val latestAccess = tokenStorage.getAccessToken()
            val latestRefresh = tokenStorage.getRefreshToken()
            if (!latestAccess.isNullOrBlank() && latestAccess != failedAccess) {
                return@withLock BearerTokens(
                    accessToken = latestAccess,
                    refreshToken = latestRefresh ?: ""
                )
            }

            val currentRefresh = latestRefresh
            if (currentRefresh.isNullOrBlank()) {
                tokenStorage.clearSession()
                return@withLock null
            }
            try {
                val response = refreshClient.post("/auth/refresh-token") {
                    setBody(RefreshTokenRequest(refreshToken = currentRefresh))
                }
                if (response.status.isSuccess()) {
                    val refreshed = response.body<AuthResponse>()
                    val newAccess = refreshed.accessToken
                    if (!newAccess.isNullOrBlank()) {
                        val cookieRefresh = response.setCookie()
                            .firstOrNull { it.name.contains("refresh", ignoreCase = true) }
                            ?.value
                        val newRefresh = refreshed.refreshToken?.takeIf { it.isNotBlank() }
                            ?: cookieRefresh?.takeIf { it.isNotBlank() }
                            ?: currentRefresh
                        tokenStorage.saveSession(
                            accessToken = newAccess,
                            refreshToken = newRefresh,
                            expiresAtUtc = refreshed.expiresAtUtc,
                            email = refreshed.user?.email ?: tokenStorage.getUserEmail(),
                            userName = refreshed.user?.userName ?: tokenStorage.getUserName()
                        )
                        BearerTokens(accessToken = newAccess, refreshToken = newRefresh)
                    } else {
                        tokenStorage.clearSession()
                        null
                    }
                } else {
                    tokenStorage.clearSession()
                    null
                }
            } catch (_: Exception) {
                tokenStorage.clearSession()
                null
            }
        }
    }
}
