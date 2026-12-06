package com.example.merchant_hub

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.core.localization.setPlatformLocale
import com.example.merchant_hub.core.settings.AppSettings
import com.example.merchant_hub.di.appModule
import com.example.merchant_hub.domain.usecase.IsOnboardingCompletedUseCase
import com.example.merchant_hub.domain.usecase.IsUserAuthenticatedUseCase
import com.example.merchant_hub.domain.usecase.ObserveAuthStateUseCase
import com.example.merchant_hub.navigation.Screen
import com.example.merchant_hub.ui.auth.AuthScreen
import com.example.merchant_hub.ui.home.MerchantHomeScreen
import com.example.merchant_hub.ui.neworder.NewOrderScreen
import com.example.merchant_hub.ui.onboarding.OnboardingScreen
import com.example.merchant_hub.ui.theme.AppTheme
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject

@Composable
@Preview
fun App() {
    KoinApplication(application = {
        modules(appModule)
    }) {
        AppContent()
    }
}

@Composable
private fun AppContent(
    appSettings: AppSettings = koinInject(),
    isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase = koinInject(),
    isUserAuthenticatedUseCase: IsUserAuthenticatedUseCase = koinInject(),
    observeAuthStateUseCase: ObserveAuthStateUseCase = koinInject()
) {
    var currentLanguage by remember {
        mutableStateOf(appSettings.currentLanguage)
    }

    LaunchedEffect(currentLanguage) {
        setPlatformLocale(currentLanguage.isoCode)
    }

    val isOnboardingCompleted = remember {
        isOnboardingCompletedUseCase()
    }

    val isUserAuthenticated = remember {
        isUserAuthenticatedUseCase()
    }

    val isAuthValid by observeAuthStateUseCase().collectAsStateWithLifecycle()

    val initialScreen = remember {
        when {
            !isOnboardingCompleted -> Screen.Onboarding
            isUserAuthenticated -> Screen.Home
            else -> Screen.Auth
        }
    }

    val backStack = remember {
        mutableStateListOf<Screen>(initialScreen)
    }

    LaunchedEffect(isAuthValid) {
        if (!isAuthValid) {
            val current = backStack.lastOrNull()
            if (current == Screen.Home || current == Screen.NewOrder) {
                backStack.clear()
                backStack.add(Screen.Auth)
            }
        }
    }

    var onboardingPage by remember {
        mutableStateOf(0)
    }

    var pendingOrderId by remember {
        mutableStateOf<String?>(null)
    }

    val systemDark = isSystemInDarkTheme()
    var userDarkMode by remember {
        mutableStateOf(if (appSettings.isDarkModeConfigured) appSettings.isDarkMode else null)
    }

    val effectiveDarkMode = userDarkMode ?: systemDark

    val toggleDarkMode: (Boolean) -> Unit = {
        val nextMode = !effectiveDarkMode
        userDarkMode = nextMode
        appSettings.isDarkMode = nextMode
    }

    val changeLanguage: (AppLanguage) -> Unit = { newLang ->
        currentLanguage = newLang
        appSettings.currentLanguage = newLang
        setPlatformLocale(newLang.isoCode)
    }

    CompositionLocalProvider(
        LocalAppLanguage provides currentLanguage
    ) {
        key(currentLanguage, effectiveDarkMode) {
            AppTheme(darkTheme = effectiveDarkMode) {
                NavDisplay(
                    backStack = backStack
                ) { key ->
                    NavEntry(key) {
                        when (key) {
                            Screen.Onboarding -> {
                                OnboardingScreen(
                                    isDarkMode = effectiveDarkMode,
                                    initialPage = onboardingPage,
                                    onPageChange = { page ->
                                        onboardingPage = page
                                    },
                                    onToggleDarkMode = toggleDarkMode,
                                    onLanguageChange = changeLanguage,
                                    onFinished = {
                                        backStack.add(Screen.Auth)
                                    }
                                )
                            }
                            Screen.Auth -> {
                                AuthScreen(
                                    isDarkMode = effectiveDarkMode,
                                    onToggleDarkMode = toggleDarkMode,
                                    onLanguageChange = changeLanguage,
                                    onBack = {
                                        if (backStack.size > 1) {
                                            backStack.removeAt(backStack.size - 1)
                                        } else {
                                            backStack.clear()
                                            backStack.add(Screen.Onboarding)
                                        }
                                        onboardingPage = 0
                                    },
                                    onLoginSuccess = {
                                        backStack.clear()
                                        backStack.add(Screen.Home)
                                    }
                                )
                            }
                            Screen.Home -> {
                                MerchantHomeScreen(
                                    isDarkMode = effectiveDarkMode,
                                    onToggleDarkMode = toggleDarkMode,
                                    onLanguageChange = changeLanguage,
                                    onNewOrderClick = {
                                        backStack.add(Screen.NewOrder)
                                    },
                                    onResetOnboarding = {
                                        backStack.clear()
                                        onboardingPage = 0
                                        backStack.add(Screen.Onboarding)
                                    },
                                    onLogout = {
                                        backStack.clear()
                                        backStack.add(Screen.Auth)
                                    },
                                    initialOrderId = pendingOrderId,
                                    onInitialOrderConsumed = {
                                        pendingOrderId = null
                                    }
                                )
                            }
                            Screen.NewOrder -> {
                                NewOrderScreen(
                                    onCancel = {
                                        if (backStack.size > 1) {
                                            backStack.removeAt(backStack.size - 1)
                                        }
                                    },
                                    onOrderCreated = { createdOrderId ->
                                        pendingOrderId = createdOrderId
                                        if (backStack.size > 1) {
                                            backStack.removeAt(backStack.size - 1)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
