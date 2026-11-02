package com.example.merchant_hub

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.core.localization.setPlatformLocale
import com.example.merchant_hub.core.settings.AppSettings
import com.example.merchant_hub.di.appModule
import com.example.merchant_hub.domain.usecase.IsOnboardingCompletedUseCase
import com.example.merchant_hub.navigation.Screen
import com.example.merchant_hub.ui.auth.AuthScreen
import com.example.merchant_hub.ui.home.MerchantHomeScreen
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
    isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase = koinInject()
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

    val initialScreen = remember {
        if (isOnboardingCompleted) Screen.Auth else Screen.Onboarding
    }

    val backStack = remember {
        mutableStateListOf<Screen>(initialScreen)
    }

    var onboardingPage by remember {
        mutableStateOf(0)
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
                                    onLanguageChange = { newLang ->
                                        currentLanguage = newLang
                                        appSettings.currentLanguage = newLang
                                        setPlatformLocale(newLang.isoCode)
                                    },
                                    onFinished = {
                                        backStack.add(Screen.Auth)
                                    }
                                )
                            }
                            Screen.Auth -> {
                                AuthScreen(
                                    isDarkMode = effectiveDarkMode,
                                    onToggleDarkMode = toggleDarkMode,
                                    onLanguageChange = { newLang ->
                                        currentLanguage = newLang
                                        appSettings.currentLanguage = newLang
                                        setPlatformLocale(newLang.isoCode)
                                    },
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
                                        backStack.add(Screen.Home)
                                    }
                                )
                            }
                            Screen.Home -> {
                                MerchantHomeScreen(
                                    isDarkMode = effectiveDarkMode,
                                    onToggleDarkMode = toggleDarkMode,
                                    onResetOnboarding = {
                                        backStack.clear()
                                        onboardingPage = 0
                                        backStack.add(Screen.Onboarding)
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
