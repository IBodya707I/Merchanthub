package com.example.merchant_hub.ui.auth.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.usecase.LoginUseCase
import com.example.merchant_hub.domain.usecase.RegisterUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state = _state.asStateFlow()

    private val _effect = Channel<AuthEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun handleIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.UsernameChanged -> {
                _state.update {
                    it.copy(
                        username = intent.username,
                        usernameError = null
                    )
                }
            }
            is AuthIntent.PasswordChanged -> {
                _state.update {
                    it.copy(
                        password = intent.password,
                        passwordError = null
                    )
                }
            }
            AuthIntent.TogglePasswordVisibility -> {
                _state.update {
                    it.copy(isPasswordVisible = !it.isPasswordVisible)
                }
            }
            is AuthIntent.RememberMeChanged -> {
                _state.update {
                    it.copy(rememberMe = intent.checked)
                }
            }
            AuthIntent.ToggleAuthMode -> {
                _state.update {
                    it.copy(
                        isRegisterMode = !it.isRegisterMode,
                        usernameError = null,
                        passwordError = null
                    )
                }
            }
            is AuthIntent.Submit -> {
                submit(intent.emptyUsernameError, intent.shortPasswordError)
            }
        }
    }

    private fun submit(emptyUsernameError: String, shortPasswordError: String) {
        val currentState = _state.value
        if (currentState.isLoading) return

        val usernameBlank = currentState.username.isBlank()
        val passwordShort = currentState.password.length < 8

        if (usernameBlank || passwordShort) {
            _state.update {
                it.copy(
                    usernameError = if (usernameBlank) emptyUsernameError else null,
                    passwordError = if (passwordShort) shortPasswordError else null
                )
            }
            return
        }

        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val result = if (currentState.isRegisterMode) {
                val input = currentState.username.trim()
                val email = if (input.contains("@")) input else "$input@merchant.hub"
                val userName = input.substringBefore("@")
                registerUseCase(
                    userName = userName,
                    email = email,
                    password = currentState.password,
                    fullName = userName
                )
            } else {
                loginUseCase(
                    emailOrUserName = currentState.username,
                    password = currentState.password
                )
            }

            _state.update { it.copy(isLoading = false) }

            result.onSuccess {
                _effect.send(AuthEffect.NavigateToHome)
            }.onFailure { error ->
                _effect.send(
                    AuthEffect.ShowError(
                        error.message?.takeIf { it.isNotBlank() } ?: "Authentication failed"
                    )
                )
            }
        }
    }
}
