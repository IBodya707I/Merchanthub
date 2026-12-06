package com.example.merchant_hub.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.ui.auth.components.AuthBrandHeader
import com.example.merchant_hub.ui.auth.components.AuthFooterLinks
import com.example.merchant_hub.ui.auth.components.AuthFormCard
import com.example.merchant_hub.ui.auth.components.AuthSupportingPane
import com.example.merchant_hub.ui.auth.components.AuthTopBar
import com.example.merchant_hub.ui.auth.mvi.AuthEffect
import com.example.merchant_hub.ui.auth.mvi.AuthIntent
import com.example.merchant_hub.ui.auth.mvi.AuthViewModel
import com.example.merchant_hub.ui.common.formatUiError
import kotlinx.coroutines.flow.collectLatest
import merchanthub.shared.generated.resources.Res
import merchanthub.shared.generated.resources.auth_error_password_short
import merchanthub.shared.generated.resources.auth_error_username_empty
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onBack: (() -> Unit)? = null,
    viewModel: AuthViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UA
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    val emptyUsernameMsg = stringResource(Res.string.auth_error_username_empty)
    val shortPasswordMsg = stringResource(Res.string.auth_error_password_short)

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                AuthEffect.NavigateToHome -> {
                    focusManager.clearFocus()
                    onLoginSuccess()
                }
                is AuthEffect.ShowError -> {
                    val info = formatUiError(effect.message, isUk)
                    snackbarHostState.showSnackbar("${info.title}: ${info.description}")
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val navigator = rememberListDetailPaneScaffoldNavigator<Nothing>()

            LaunchedEffect(Unit) {
                navigator.navigateTo(ListDetailPaneScaffoldRole.Detail)
            }

            AuthTopBar(
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode,
                onLanguageChange = onLanguageChange,
                onBack = onBack
            )

            ListDetailPaneScaffold(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                directive = navigator.scaffoldDirective,
                value = navigator.scaffoldValue,
                listPane = {
                    AnimatedPane(
                        modifier = Modifier
                            .preferredWidth(610.dp)
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            AuthSupportingPane(
                                modifier = Modifier
                                    .widthIn(min = 460.dp, max = 610.dp)
                                    .fillMaxWidth()
                            )
                        }
                    }
                },
                detailPane = {
                    AnimatedPane(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 510.dp)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                AuthBrandHeader(
                                    isRegisterMode = state.isRegisterMode
                                )

                                AuthFormCard(
                                    username = state.username,
                                    onUsernameChange = {
                                        viewModel.handleIntent(AuthIntent.UsernameChanged(it))
                                    },
                                    usernameError = state.usernameError,
                                    password = state.password,
                                    onPasswordChange = {
                                        viewModel.handleIntent(AuthIntent.PasswordChanged(it))
                                    },
                                    passwordError = state.passwordError,
                                    rememberMe = state.rememberMe,
                                    onRememberMeChange = {
                                        viewModel.handleIntent(AuthIntent.RememberMeChanged(it))
                                    },
                                    isPasswordVisible = state.isPasswordVisible,
                                    onTogglePasswordVisibility = {
                                        viewModel.handleIntent(AuthIntent.TogglePasswordVisibility)
                                    },
                                    isRegisterMode = state.isRegisterMode,
                                    isLoading = state.isLoading,
                                    onSubmit = {
                                        viewModel.handleIntent(
                                            AuthIntent.Submit(
                                                emptyUsernameError = emptyUsernameMsg,
                                                shortPasswordError = shortPasswordMsg
                                            )
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                AuthFooterLinks(
                                    isRegisterMode = state.isRegisterMode,
                                    onToggleMode = {
                                        viewModel.handleIntent(AuthIntent.ToggleAuthMode)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}
