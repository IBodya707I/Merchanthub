package com.example.merchant_hub.core.security

import eu.anifantakis.lib.ksafe.KSafe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TokenStorage(
    private val kSafe: KSafe
) {
    private val _isAuthenticated = MutableStateFlow(!getAccessToken().isNullOrBlank())
    val isAuthenticatedFlow: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    companion object {
        private const val KEY_ACCESS_TOKEN = "auth_access_token"
        private const val KEY_REFRESH_TOKEN = "auth_refresh_token"
        private const val KEY_EXPIRES_AT = "auth_expires_at"
        private const val KEY_USER_EMAIL = "auth_user_email"
        private const val KEY_USER_NAME = "auth_user_name"
    }

    fun saveSession(
        accessToken: String,
        refreshToken: String?,
        expiresAtUtc: String?,
        email: String?,
        userName: String?
    ) {
        kSafe.putDirect(KEY_ACCESS_TOKEN, accessToken)
        if (!refreshToken.isNullOrBlank()) {
            kSafe.putDirect(KEY_REFRESH_TOKEN, refreshToken)
        }
        if (!expiresAtUtc.isNullOrBlank()) {
            kSafe.putDirect(KEY_EXPIRES_AT, expiresAtUtc)
        }
        if (!email.isNullOrBlank()) {
            kSafe.putDirect(KEY_USER_EMAIL, email)
        }
        if (!userName.isNullOrBlank()) {
            kSafe.putDirect(KEY_USER_NAME, userName)
        }
        _isAuthenticated.value = accessToken.isNotBlank()
    }

    fun getAccessToken(): String? {
        val token = kSafe.getDirect(KEY_ACCESS_TOKEN, "")
        return token.ifBlank { null }
    }

    fun getRefreshToken(): String? {
        val token = kSafe.getDirect(KEY_REFRESH_TOKEN, "")
        return token.ifBlank { null }
    }

    fun getUserEmail(): String? {
        val email = kSafe.getDirect(KEY_USER_EMAIL, "")
        return email.ifBlank { null }
    }

    fun getUserName(): String? {
        val name = kSafe.getDirect(KEY_USER_NAME, "")
        return name.ifBlank { null }
    }

    fun isAuthenticated(): Boolean {
        return !getAccessToken().isNullOrBlank()
    }

    fun clearSession() {
        kSafe.deleteDirect(KEY_ACCESS_TOKEN)
        kSafe.deleteDirect(KEY_REFRESH_TOKEN)
        kSafe.deleteDirect(KEY_EXPIRES_AT)
        kSafe.deleteDirect(KEY_USER_EMAIL)
        kSafe.deleteDirect(KEY_USER_NAME)
        _isAuthenticated.value = false
    }
}
