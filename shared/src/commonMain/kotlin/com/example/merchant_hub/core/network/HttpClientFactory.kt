package com.example.merchant_hub.core.network

import co.touchlab.kermit.Logger
import com.example.merchant_hub.core.security.TokenStorage
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object HttpClientFactory {

    private val logger = Logger.withTag("KtorHttp")

    val jsonConfig = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    fun createRefreshClient(): HttpClient {
        return HttpClient {
            install(ContentNegotiation) {
                json(jsonConfig)
            }
            defaultRequest {
                url(gatewayBaseUrl)
                contentType(ContentType.Application.Json)
            }
        }
    }

    fun create(
        tokenStorage: TokenStorage,
        onRefreshSession: suspend () -> Boolean
    ): HttpClient {
        return HttpClient {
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
                        if (onRefreshSession()) {
                            val access = tokenStorage.getAccessToken()
                            if (!access.isNullOrBlank()) {
                                BearerTokens(
                                    accessToken = access,
                                    refreshToken = tokenStorage.getRefreshToken() ?: ""
                                )
                            } else {
                                null
                            }
                        } else {
                            null
                        }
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
    }
}
