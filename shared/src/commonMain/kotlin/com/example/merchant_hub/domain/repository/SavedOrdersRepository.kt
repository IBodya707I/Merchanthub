package com.example.merchant_hub.domain.repository

import com.example.merchant_hub.domain.model.OrderItem
import kotlinx.coroutines.flow.Flow

interface SavedOrdersRepository {
    fun observeSavedOrders(): Flow<List<OrderItem>>
    fun observeSavedOrderIds(): Flow<Set<String>>
    suspend fun toggleSaveOrder(order: OrderItem): Result<Boolean>
    suspend fun upsertSavedOrder(order: OrderItem): Result<Unit>
    suspend fun removeSavedOrder(orderId: String): Result<Unit>
}
