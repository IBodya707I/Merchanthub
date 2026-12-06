package com.example.merchant_hub.ui.dashboard.mvi

import com.example.merchant_hub.domain.model.DashboardPeriod
import com.example.merchant_hub.domain.model.DashboardSummary
import com.example.merchant_hub.domain.model.OrderItem

data class DashboardState(
    val selectedPeriod: DashboardPeriod = DashboardPeriod.LAST_30_DAYS,
    val summary: DashboardSummary? = null,
    val recentOrders: List<OrderItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

sealed interface DashboardIntent {
    data object LoadDashboard : DashboardIntent
    data object Refresh : DashboardIntent
    data class PeriodSelected(val period: DashboardPeriod) : DashboardIntent
}

sealed interface DashboardEffect {
    data class ShowError(val message: String) : DashboardEffect
}
