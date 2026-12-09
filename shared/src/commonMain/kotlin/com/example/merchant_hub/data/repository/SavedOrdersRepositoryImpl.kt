package com.example.merchant_hub.data.repository

import com.example.merchant_hub.data.local.dao.SavedOrderDao
import com.example.merchant_hub.data.local.dao.SavedOrderDeliveryDao
import com.example.merchant_hub.data.local.dao.SavedOrderItemDao
import com.example.merchant_hub.data.mapper.toDomainOrder
import com.example.merchant_hub.data.mapper.toSavedOrderDeliveryEntity
import com.example.merchant_hub.data.mapper.toSavedOrderEntity
import com.example.merchant_hub.data.mapper.toSavedOrderItemEntities
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.repository.SavedOrdersRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SavedOrdersRepositoryImpl(
    private val savedOrderDao: SavedOrderDao,
    private val savedOrderDeliveryDao: SavedOrderDeliveryDao,
    private val savedOrderItemDao: SavedOrderItemDao
) : SavedOrdersRepository {

    override fun observeSavedOrders(): Flow<List<OrderItem>> {
        return savedOrderDao.observeOrdersFull().map { list ->
            list.map { full -> full.toDomainOrder() }
        }
    }

    override fun observeSavedOrderIds(): Flow<Set<String>> {
        return savedOrderDao.observeSavedIds().map { it.toSet() }
    }

    override suspend fun toggleSaveOrder(order: OrderItem): Result<Boolean> {
        return runCatching {
            if (savedOrderDao.existsById(order.id)) {
                savedOrderDao.deleteById(order.id)
                false
            } else {
                saveOrderToLocalDb(order)
                true
            }
        }
    }

    override suspend fun upsertSavedOrder(order: OrderItem): Result<Unit> {
        return runCatching {
            saveOrderToLocalDb(order)
        }
    }

    private suspend fun saveOrderToLocalDb(order: OrderItem) {
        savedOrderDao.insert(order.toSavedOrderEntity())
        savedOrderDeliveryDao.insert(order.toSavedOrderDeliveryEntity())
        if (order.items.isNotEmpty()) {
            savedOrderItemDao.insertAll(order.toSavedOrderItemEntities())
        }
    }

    override suspend fun removeSavedOrder(orderId: String): Result<Unit> {
        return runCatching {
            savedOrderDao.deleteById(orderId)
        }
    }
}
