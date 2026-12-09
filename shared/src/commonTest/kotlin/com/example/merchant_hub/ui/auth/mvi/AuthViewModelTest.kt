package com.example.merchant_hub.ui.auth.mvi

import com.example.merchant_hub.domain.usecase.LoginUseCase
import com.example.merchant_hub.domain.usecase.RegisterUseCase
import com.example.merchant_hub.testutil.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var viewModel: AuthViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        authRepository = FakeAuthRepository()
        viewModel = AuthViewModel(
            loginUseCase = LoginUseCase(authRepository),
            registerUseCase = RegisterUseCase(authRepository)
        )
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fieldAndToggleIntentsUpdateStateAndClearErrors() {
        viewModel.handleIntent(AuthIntent.Submit(emptyUsernameError = "Empty user", shortPasswordError = "Short pass"))
        assertEquals("Empty user", viewModel.state.value.usernameError)
        assertEquals("Short pass", viewModel.state.value.passwordError)

        viewModel.handleIntent(AuthIntent.UsernameChanged("merchant@hub.ua"))
        assertEquals("merchant@hub.ua", viewModel.state.value.username)
        assertNull(viewModel.state.value.usernameError)

        viewModel.handleIntent(AuthIntent.PasswordChanged("secret123"))
        assertEquals("secret123", viewModel.state.value.password)
        assertNull(viewModel.state.value.passwordError)

        viewModel.handleIntent(AuthIntent.TogglePasswordVisibility)
        assertTrue(viewModel.state.value.isPasswordVisible)

        viewModel.handleIntent(AuthIntent.RememberMeChanged(false))
        assertFalse(viewModel.state.value.rememberMe)

        viewModel.handleIntent(AuthIntent.ToggleAuthMode)
        assertTrue(viewModel.state.value.isRegisterMode)
    }

    @Test
    fun submitLoginSuccessCallsUseCaseAndEmitsNavigateToHome() = runTest(testDispatcher) {
        viewModel.handleIntent(AuthIntent.UsernameChanged("owner@store.ua"))
        viewModel.handleIntent(AuthIntent.PasswordChanged("password123"))
        viewModel.handleIntent(AuthIntent.Submit())

        advanceUntilIdle()

        assertEquals("owner@store.ua", authRepository.lastLoginEmailOrUser)
        assertEquals("password123", authRepository.lastLoginPassword)
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(AuthEffect.NavigateToHome, viewModel.effect.first())
    }

    @Test
    fun submitLoginFailureEmitsShowErrorEffect() = runTest(testDispatcher) {
        authRepository.loginResult = Result.failure(IllegalStateException("Invalid credentials"))
        viewModel.handleIntent(AuthIntent.UsernameChanged("owner@store.ua"))
        viewModel.handleIntent(AuthIntent.PasswordChanged("wrongpass1"))
        viewModel.handleIntent(AuthIntent.Submit())

        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(AuthEffect.ShowError("Invalid credentials"), viewModel.effect.first())
    }

    @Test
    fun submitRegisterModeFormatsEmailAndEmitsNavigateToHome() = runTest(testDispatcher) {
        viewModel.handleIntent(AuthIntent.ToggleAuthMode)
        viewModel.handleIntent(AuthIntent.UsernameChanged("alex_merchant"))
        viewModel.handleIntent(AuthIntent.PasswordChanged("strongPass123"))
        viewModel.handleIntent(AuthIntent.Submit())

        advanceUntilIdle()

        assertEquals("alex_merchant", authRepository.lastRegisterUserName)
        assertEquals("alex_merchant@merchant.hub", authRepository.lastRegisterEmail)
        assertEquals("alex_merchant", authRepository.lastRegisterFullName)
        assertEquals(AuthEffect.NavigateToHome, viewModel.effect.first())
    }
}
