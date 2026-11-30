package com.example.merchant_hub.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.model.DashboardSummary
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.usecase.GetDashboardSummaryUseCase
import com.example.merchant_hub.domain.usecase.GetOrdersPageUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val summary: DashboardSummary? = null,
    val recentOrders: List<OrderItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class DashboardViewModel(
    private val getDashboardSummaryUseCase: GetDashboardSummaryUseCase,
    private val getOrdersPageUseCase: GetOrdersPageUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state = _state.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = it.summary == null, errorMessage = null) }
            coroutineScope {
                val summaryDeferred = async { getDashboardSummaryUseCase() }
                val ordersDeferred = async { getOrdersPageUseCase(page = 1, size = 4) }

                val summaryResult = summaryDeferred.await()
                val ordersResult = ordersDeferred.await()

                _state.update { current ->
                    current.copy(
                        summary = summaryResult.getOrNull() ?: current.summary,
                        recentOrders = ordersResult.getOrNull()?.items ?: current.recentOrders,
                        isLoading = false,
                        errorMessage = summaryResult.exceptionOrNull()?.message
                            ?: ordersResult.exceptionOrNull()?.message
                    )
                }
            }
        }
    }
}
