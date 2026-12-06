package com.example.merchant_hub.data.repository

import com.example.merchant_hub.data.local.dao.SavedOrderDao
import com.example.merchant_hub.data.local.dao.SavedOrderDeliveryDao
import com.example.merchant_hub.data.local.dao.SavedOrderItemDao
import com.example.merchant_hub.data.local.entity.SavedOrderDeliveryEntity
import com.example.merchant_hub.data.local.entity.SavedOrderEntity
import com.example.merchant_hub.data.local.entity.SavedOrderFull
import com.example.merchant_hub.data.local.entity.SavedOrderItemEntity
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderLineItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.repository.SavedOrdersRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

class SavedOrdersRepositoryImpl(
    private val savedOrderDao: SavedOrderDao,
    private val savedOrderDeliveryDao: SavedOrderDeliveryDao,
    private val savedOrderItemDao: SavedOrderItemDao
) : SavedOrdersRepository {

    override fun observeSavedOrders(): Flow<List<OrderItem>> {
        return savedOrderDao.observeOrdersFull().map { list ->
            list.map { full -> mapFullOrder(full) }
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
        savedOrderDao.insert(
            SavedOrderEntity(
                id = order.id,
                orderNumber = order.orderNumber,
                status = order.status.name,
                totalAmount = order.totalAmount,
                customerName = order.customerName,
                customerPhone = order.customerPhone,
                isVip = order.isVip,
                createdAt = order.timeAgo,
                version = order.version,
                paymentMethod = order.paymentMethod.ifBlank { "Prepaid" }
            )
        )
        savedOrderDeliveryDao.insert(
            SavedOrderDeliveryEntity(
                orderId = order.id,
                deliveryProvider = order.deliveryProvider,
                addressFull = "${order.deliveryBranch} | ${order.deliveryAddress}"
            )
        )
        if (order.items.isNotEmpty()) {
            savedOrderItemDao.insertAll(
                order.items.map { item ->
                    SavedOrderItemEntity(
                        orderId = order.id,
                        productId = item.productId,
                        sku = item.sku,
                        productName = item.name,
                        unitPrice = item.unitPrice,
                        quantity = item.quantity
                    )
                }
            )
        }
    }

    override suspend fun removeSavedOrder(orderId: String): Result<Unit> {
        return runCatching {
            savedOrderDao.deleteById(orderId)
        }
    }

    private fun mapFullOrder(full: SavedOrderFull): OrderItem {
        val entity = full.order
        val status = runCatching { OrderStatus.valueOf(entity.status) }.getOrDefault(OrderStatus.PENDING)
        val isPaid = status == OrderStatus.CONFIRMED || status == OrderStatus.SHIPPED
        val usd = ((entity.totalAmount / 41.4) * 100.0).roundToInt() / 100.0
        val addressParts = full.delivery?.addressFull?.split(" | ", limit = 2).orEmpty()
        val branch = addressParts.getOrNull(0)?.takeIf { it.isNotBlank() } ?: "Київ"
        val warehouse = addressParts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: "Відділення #1"

        return OrderItem(
            id = entity.id,
            version = entity.version,
            orderNumber = entity.orderNumber,
            timeAgo = entity.createdAt,
            status = status,
            customerName = entity.customerName,
            customerInitials = extractInitials(entity.customerName),
            isVip = entity.isVip,
            customerPhone = entity.customerPhone,
            deliveryProvider = full.delivery?.deliveryProvider ?: "NovaPoshta",
            deliveryBranch = branch,
            deliveryAddress = warehouse,
            items = full.items.map { item ->
                OrderLineItem(
                    productId = item.productId,
                    sku = item.sku,
                    name = item.productName,
                    variant = "Offline Copy",
                    quantity = item.quantity,
                    unitPrice = item.unitPrice,
                    fxRateLabel = "41.40 UAH/USD"
                )
            },
            totalAmount = entity.totalAmount,
            usdEquivalent = "$$usd (Locked @ 41.40)",
            paymentMethod = entity.paymentMethod,
            paymentBadge = entity.paymentMethod,
            paymentAuthCode = "v${entity.version}",
            isPaid = isPaid
        )
    }

    private fun extractInitials(fullName: String): String {
        val parts = fullName.trim().split(" ").filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "CU"
        }
    }
}
