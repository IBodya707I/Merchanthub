package com.example.merchant_hub.ui.onboarding.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.usecase.CompleteOnboardingUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val completeOnboardingUseCase: CompleteOnboardingUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state = _state.asStateFlow()

    private val _effect = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun handleIntent(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.PageChanged -> {
                _state.update { it.copy(currentPage = intent.page) }
            }
            OnboardingIntent.NextPage -> {
                if (_state.value.currentPage < 3) {
                    _state.update { it.copy(currentPage = it.currentPage + 1) }
                } else {
                    completeOnboarding()
                }
            }
            OnboardingIntent.PreviousPage -> {
                if (_state.value.currentPage > 0) {
                    _state.update { it.copy(currentPage = it.currentPage - 1) }
                }
            }
            OnboardingIntent.Skip -> {
                completeOnboarding()
            }
            OnboardingIntent.Complete -> {
                completeOnboarding()
            }
        }
    }

    private fun completeOnboarding() {
        completeOnboardingUseCase()
        _state.update { it.copy(isCompleted = true) }
        viewModelScope.launch {
            _effect.send(OnboardingEffect.NavigateToAuth)
        }
    }
}
