package com.example.merchant_hub.ui.customers.mvi

import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.model.CustomerTier

data class CustomersState(
    val customers: List<CustomerItem> = emptyList(),
    val totalCustomersCount: Int = 0,
    val activeBuyersCount: Int = 0,
    val avgLtv: Double = 0.0,
    val searchQuery: String = "",
    val selectedTier: CustomerTier? = null,
    val selectedCity: String? = null,
    val isLoading: Boolean = true
)

sealed interface CustomersIntent {
    data class SearchQueryChanged(val query: String) : CustomersIntent
    data class TierSelected(val tier: CustomerTier?) : CustomersIntent
    data class CitySelected(val city: String?) : CustomersIntent
    data object Refresh : CustomersIntent
}

sealed interface CustomersEffect {
    data class ShowError(val message: String) : CustomersEffect
}
