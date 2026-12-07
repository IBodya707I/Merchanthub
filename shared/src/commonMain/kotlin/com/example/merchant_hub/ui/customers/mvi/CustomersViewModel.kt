package com.example.merchant_hub.ui.customers.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.usecase.CreateCustomerUseCase
import com.example.merchant_hub.domain.usecase.GetCustomersPageUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CustomersViewModel(
    private val getCustomersPageUseCase: GetCustomersPageUseCase,
    private val createCustomerUseCase: CreateCustomerUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CustomersState())
    val state = _state.asStateFlow()

    private val _effect = Channel<CustomersEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        handleIntent(CustomersIntent.Refresh)
    }

    fun handleIntent(intent: CustomersIntent) {
        when (intent) {
            is CustomersIntent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = intent.query) }
                loadCustomers(updateStats = false)
            }
            is CustomersIntent.TierSelected -> {
                _state.update { it.copy(selectedTier = intent.tier) }
                loadCustomers(updateStats = false)
            }
            CustomersIntent.Refresh -> {
                loadCustomers(updateStats = true)
            }
            CustomersIntent.OpenCreateDialog -> {
                _state.update {
                    it.copy(
                        isCreateDialogVisible = true,
                        createErrorMessage = null
                    )
                }
            }
            CustomersIntent.DismissCreateDialog -> {
                if (!_state.value.isCreatingCustomer) {
                    _state.update {
                        it.copy(
                            isCreateDialogVisible = false,
                            createErrorMessage = null
                        )
                    }
                }
            }
            is CustomersIntent.CreateCustomer -> {
                createCustomer(intent.fullName, intent.phone, intent.email)
            }
        }
    }

    private fun createCustomer(fullName: String, phone: String, email: String) {
        if (_state.value.isCreatingCustomer) return
        _state.update { it.copy(isCreatingCustomer = true, createErrorMessage = null) }
        viewModelScope.launch {
            createCustomerUseCase(
                fullName = fullName,
                phone = phone,
                email = email.takeIf { it.isNotBlank() }
            ).onSuccess {
                _state.update {
                    it.copy(
                        isCreateDialogVisible = false,
                        isCreatingCustomer = false,
                        createErrorMessage = null
                    )
                }
                _effect.send(CustomersEffect.CustomerCreated)
                loadCustomers(updateStats = true)
            }.onFailure { error ->
                val message = error.message?.takeIf { it.isNotBlank() } ?: "Failed to create customer"
                _state.update {
                    it.copy(
                        isCreatingCustomer = false,
                        createErrorMessage = message
                    )
                }
            }
        }
    }

    private fun loadCustomers(updateStats: Boolean) {
        val current = _state.value
        _state.update { it.copy(errorMessage = null) }
        viewModelScope.launch {
            getCustomersPageUseCase(
                page = 1,
                size = 50,
                query = current.searchQuery,
                tierFilter = current.selectedTier,
                cityFilter = null
            ).onSuccess { page ->
                _state.update { state ->
                    if (updateStats) {
                        val active = page.items.count { it.ordersCount > 0 }
                        val avg = if (page.items.isNotEmpty()) {
                            page.items.sumOf { it.ltv } / page.items.size
                        } else {
                            0.0
                        }
                        state.copy(
                            customers = page.items,
                            totalCustomersCount = page.totalCount,
                            activeBuyersCount = active,
                            avgLtv = avg,
                            isLoading = false,
                            errorMessage = null
                        )
                    } else {
                        state.copy(
                            customers = page.items,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
            }.onFailure { error ->
                val message = error.message?.takeIf { it.isNotBlank() } ?: "Failed to load customers"
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = message
                    )
                }
                _effect.send(CustomersEffect.ShowError(message))
            }
        }
    }
}
