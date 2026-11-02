package com.example.merchant_hub.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.ui.onboarding.components.*
import com.example.merchant_hub.ui.onboarding.mvi.OnboardingEffect
import com.example.merchant_hub.ui.onboarding.mvi.OnboardingIntent
import com.example.merchant_hub.ui.onboarding.mvi.OnboardingViewModel
import com.example.merchant_hub.ui.theme.AppTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    isDarkMode: Boolean = AppTheme.colors.isDark,
    onToggleDarkMode: ((Boolean) -> Unit)? = null,
    initialPage: Int = 0,
    onPageChange: ((Int) -> Unit)? = null,
    viewModel: OnboardingViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 4 })

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                OnboardingEffect.NavigateToAuth -> onFinished()
            }
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        viewModel.handleIntent(OnboardingIntent.PageChanged(pagerState.currentPage))
        onPageChange?.invoke(pagerState.currentPage)
    }

    LaunchedEffect(state.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            pagerState.animateScrollToPage(state.currentPage)
        }
    }

    val currentSlideContent = OnboardingData.getSlide(state.currentPage)
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val isWide = windowSizeClass.isWidthAtLeastBreakpoint(780)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (isWide) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1100.dp)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                OnboardingTopBar(
                    onLanguageChange = onLanguageChange,
                    onSkipClick = {
                        viewModel.handleIntent(OnboardingIntent.Skip)
                    },
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = if (onToggleDarkMode != null) { { onToggleDarkMode(!isDarkMode) } } else null
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .widthIn(min = 380.dp, max = 500.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) { page ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when (page) {
                                    0 -> SlideOneCard()
                                    1 -> SlideTwoCard()
                                    2 -> SlideThreeCard()
                                    3 -> SlideFourCard()
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        OnboardingBottomBar(
                            title = currentSlideContent.title,
                            description = currentSlideContent.description,
                            currentPage = state.currentPage,
                            pageCount = 4,
                            nextButtonText = currentSlideContent.nextButtonText,
                            backButtonText = currentSlideContent.backButtonText,
                            isWide = true,
                            onNextClick = {
                                viewModel.handleIntent(OnboardingIntent.NextPage)
                            },
                            onBackClick = {
                                viewModel.handleIntent(OnboardingIntent.PreviousPage)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 430.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                OnboardingTopBar(
                    onLanguageChange = onLanguageChange,
                    onSkipClick = {
                        viewModel.handleIntent(OnboardingIntent.Skip)
                    },
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = if (onToggleDarkMode != null) { { onToggleDarkMode(!isDarkMode) } } else null
                )

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) { page ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (page) {
                            0 -> SlideOneCard()
                            1 -> SlideTwoCard()
                            2 -> SlideThreeCard()
                            3 -> SlideFourCard()
                        }
                    }
                }

                OnboardingBottomBar(
                    title = currentSlideContent.title,
                    description = currentSlideContent.description,
                    currentPage = state.currentPage,
                    pageCount = 4,
                    nextButtonText = currentSlideContent.nextButtonText,
                    backButtonText = currentSlideContent.backButtonText,
                    onNextClick = {
                        viewModel.handleIntent(OnboardingIntent.NextPage)
                    },
                    onBackClick = {
                        viewModel.handleIntent(OnboardingIntent.PreviousPage)
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
