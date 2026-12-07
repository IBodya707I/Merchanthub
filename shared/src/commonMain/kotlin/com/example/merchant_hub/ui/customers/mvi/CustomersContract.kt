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
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isCreateDialogVisible: Boolean = false,
    val isCreatingCustomer: Boolean = false,
    val createErrorMessage: String? = null
)

sealed interface CustomersIntent {
    data class SearchQueryChanged(val query: String) : CustomersIntent
    data class TierSelected(val tier: CustomerTier?) : CustomersIntent
    data object Refresh : CustomersIntent
    data object OpenCreateDialog : CustomersIntent
    data object DismissCreateDialog : CustomersIntent
    data class CreateCustomer(
        val fullName: String,
        val phone: String,
        val email: String
    ) : CustomersIntent
}

sealed interface CustomersEffect {
    data object CustomerCreated : CustomersEffect
    data class ShowError(val message: String) : CustomersEffect
}
