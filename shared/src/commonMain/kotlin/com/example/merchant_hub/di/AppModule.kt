package com.example.merchant_hub.di

import com.example.merchant_hub.core.settings.AppSettings
import com.example.merchant_hub.data.repository.OnboardingRepositoryImpl
import com.example.merchant_hub.domain.repository.OnboardingRepository
import com.example.merchant_hub.domain.usecase.CompleteOnboardingUseCase
import com.example.merchant_hub.domain.usecase.IsOnboardingCompletedUseCase
import com.example.merchant_hub.domain.usecase.ResetOnboardingUseCase
import com.example.merchant_hub.ui.auth.mvi.AuthViewModel
import com.example.merchant_hub.ui.home.HomeViewModel
import com.example.merchant_hub.ui.onboarding.mvi.OnboardingViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { AppSettings() }
    single<OnboardingRepository> { OnboardingRepositoryImpl(get()) }
    factory { CompleteOnboardingUseCase(get()) }
    factory { IsOnboardingCompletedUseCase(get()) }
    factory { ResetOnboardingUseCase(get()) }
    viewModel { OnboardingViewModel(get()) }
    viewModel { AuthViewModel() }
    viewModel { HomeViewModel(get(), get()) }
}
