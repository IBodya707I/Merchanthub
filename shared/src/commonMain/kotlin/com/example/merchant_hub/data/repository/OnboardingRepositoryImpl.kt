package com.example.merchant_hub.data.repository

import com.example.merchant_hub.core.settings.AppSettings
import com.example.merchant_hub.domain.repository.OnboardingRepository

class OnboardingRepositoryImpl(
    private val appSettings: AppSettings
) : OnboardingRepository {

    override fun isOnboardingCompleted(): Boolean {
        return appSettings.isOnboardingCompleted
    }

    override fun setOnboardingCompleted(completed: Boolean) {
        appSettings.isOnboardingCompleted = completed
    }
}
