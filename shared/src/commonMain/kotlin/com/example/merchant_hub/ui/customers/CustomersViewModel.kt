package com.example.merchant_hub.ui.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.model.CustomerTier
import com.example.merchant_hub.domain.usecase.GetCustomersPageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CustomersUiState(
    val customers: List<CustomerItem> = emptyList(),
    val totalCustomersCount: Int = 0,
    val activeBuyersCount: Int = 0,
    val avgLtv: Double = 0.0,
    val searchQuery: String = "",
    val selectedTier: CustomerTier? = null,
    val selectedCity: String? = null,
    val isLoading: Boolean = true
)

class CustomersViewModel(
    private val getCustomersPageUseCase: GetCustomersPageUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CustomersUiState())
    val state = _state.asStateFlow()

    init {
        loadCustomers(updateStats = true)
    }

    fun onSearchQueryChanged(query: String) {
        _state.update { it.copy(searchQuery = query) }
        loadCustomers(updateStats = false)
    }

    fun onTierSelected(tier: CustomerTier?) {
        _state.update { it.copy(selectedTier = tier) }
        loadCustomers(updateStats = false)
    }

    fun onCitySelected(city: String?) {
        _state.update { it.copy(selectedCity = city) }
        loadCustomers(updateStats = false)
    }

    fun refresh() {
        loadCustomers(updateStats = true)
    }

    private fun loadCustomers(updateStats: Boolean) {
        val current = _state.value
        viewModelScope.launch {
            getCustomersPageUseCase(
                page = 1,
                size = 50,
                query = current.searchQuery,
                tierFilter = current.selectedTier,
                cityFilter = current.selectedCity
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
                            isLoading = false
                        )
                    } else {
                        state.copy(
                            customers = page.items,
                            isLoading = false
                        )
                    }
                }
            }.onFailure {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}
