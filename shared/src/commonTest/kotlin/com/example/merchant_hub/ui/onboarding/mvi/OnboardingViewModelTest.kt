package com.example.merchant_hub.ui.onboarding.mvi

import com.example.merchant_hub.domain.usecase.CompleteOnboardingUseCase
import com.example.merchant_hub.testutil.FakeOnboardingRepository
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var onboardingRepository: FakeOnboardingRepository
    private lateinit var viewModel: OnboardingViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        onboardingRepository = FakeOnboardingRepository()
        viewModel = OnboardingViewModel(CompleteOnboardingUseCase(onboardingRepository))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun pageNavigationRespectsBoundsAndCompletesOnLastPage() = runTest(testDispatcher) {
        viewModel.handleIntent(OnboardingIntent.PreviousPage)
        assertEquals(0, viewModel.state.value.currentPage)

        viewModel.handleIntent(OnboardingIntent.NextPage)
        viewModel.handleIntent(OnboardingIntent.NextPage)
        assertEquals(2, viewModel.state.value.currentPage)

        viewModel.handleIntent(OnboardingIntent.PreviousPage)
        assertEquals(1, viewModel.state.value.currentPage)

        viewModel.handleIntent(OnboardingIntent.PageChanged(3))
        assertFalse(viewModel.state.value.isCompleted)

        viewModel.handleIntent(OnboardingIntent.NextPage)
        advanceUntilIdle()

        assertTrue(onboardingRepository.completed)
        assertTrue(viewModel.state.value.isCompleted)
        assertEquals(OnboardingEffect.NavigateToAuth, viewModel.effect.first())
    }

    @Test
    fun skipMarksOnboardingCompletedAndNavigatesToAuth() = runTest(testDispatcher) {
        viewModel.handleIntent(OnboardingIntent.Skip)
        advanceUntilIdle()

        assertTrue(onboardingRepository.completed)
        assertTrue(viewModel.state.value.isCompleted)
        assertEquals(OnboardingEffect.NavigateToAuth, viewModel.effect.first())
    }
}
