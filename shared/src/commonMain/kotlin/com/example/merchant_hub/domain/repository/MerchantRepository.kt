package com.example.merchant_hub.domain.repository

import com.example.merchant_hub.domain.model.*

interface MerchantRepository {
    suspend fun getDashboardSummary(period: DashboardPeriod = DashboardPeriod.LAST_30_DAYS): Result<DashboardSummary>
    suspend fun getOrdersPage(
        page: Int,
        size: Int,
        query: String = "",
        statusFilter: OrderStatus? = null
    ): Result<PaginatedResponse<OrderItem>>
    suspend fun getOrderById(id: String): Result<OrderItem?>
    suspend fun updateOrderStatus(id: String, newStatus: OrderStatus): Result<OrderItem?>
    suspend fun getCustomersPage(
        page: Int,
        size: Int,
        query: String = "",
        tierFilter: CustomerTier? = null,
        cityFilter: String? = null
    ): Result<PaginatedResponse<CustomerItem>>
    suspend fun createCustomer(
        fullName: String,
        phone: String,
        email: String? = null
    ): Result<CustomerItem>
    suspend fun getCatalogProducts(): Result<List<CatalogProduct>>
    suspend fun createOrder(
        customer: CustomerItem,
        items: List<OrderLineItem>,
        fulfillment: FulfillmentMethod,
        destination: String,
        notes: String
    ): Result<OrderItem>
}
