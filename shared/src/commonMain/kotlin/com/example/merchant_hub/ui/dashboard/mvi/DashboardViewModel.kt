package com.example.merchant_hub.ui.dashboard.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.usecase.GetDashboardSummaryUseCase
import com.example.merchant_hub.domain.usecase.GetOrdersPageUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val getDashboardSummaryUseCase: GetDashboardSummaryUseCase,
    private val getOrdersPageUseCase: GetOrdersPageUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()

    private val _effect = Channel<DashboardEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        handleIntent(DashboardIntent.LoadDashboard)
    }

    fun handleIntent(intent: DashboardIntent) {
        when (intent) {
            DashboardIntent.LoadDashboard,
            DashboardIntent.Refresh -> loadDashboard()
            is DashboardIntent.PeriodSelected -> {
                _state.update { it.copy(selectedPeriod = intent.period) }
                loadDashboard()
            }
        }
    }

    private fun loadDashboard() {
        val period = _state.value.selectedPeriod
        viewModelScope.launch {
            _state.update { it.copy(isLoading = it.summary == null, errorMessage = null) }
            coroutineScope {
                val summaryDeferred = async { getDashboardSummaryUseCase(period) }
                val ordersDeferred = async { getOrdersPageUseCase(page = 1, size = 4) }

                val summaryResult = summaryDeferred.await()
                val ordersResult = ordersDeferred.await()
                val errorMessage = summaryResult.exceptionOrNull()?.message
                    ?: ordersResult.exceptionOrNull()?.message

                _state.update { current ->
                    current.copy(
                        summary = summaryResult.getOrNull() ?: current.summary,
                        recentOrders = ordersResult.getOrNull()?.items ?: current.recentOrders,
                        isLoading = false,
                        errorMessage = errorMessage
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    _effect.send(DashboardEffect.ShowError(errorMessage))
                }
            }
        }
    }
}
