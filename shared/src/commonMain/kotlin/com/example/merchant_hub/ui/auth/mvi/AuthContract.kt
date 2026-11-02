package com.example.merchant_hub.ui.auth.mvi

data class AuthState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val rememberMe: Boolean = true,
    val isRegisterMode: Boolean = false,
    val usernameError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false
)

sealed interface AuthIntent {
    data class UsernameChanged(val username: String) : AuthIntent
    data class PasswordChanged(val password: String) : AuthIntent
    data object TogglePasswordVisibility : AuthIntent
    data class RememberMeChanged(val checked: Boolean) : AuthIntent
    data object ToggleAuthMode : AuthIntent
    data class Submit(
        val emptyUsernameError: String = "Username cannot be empty",
        val shortPasswordError: String = "Password must be at least 8 characters"
    ) : AuthIntent
}

sealed interface AuthEffect {
    data object NavigateToHome : AuthEffect
    data class ShowError(val message: String) : AuthEffect
}
