package com.example.merchant_hub.data.mapper

import com.example.merchant_hub.data.local.entity.SavedOrderDeliveryEntity
import com.example.merchant_hub.data.local.entity.SavedOrderEntity
import com.example.merchant_hub.data.local.entity.SavedOrderFull
import com.example.merchant_hub.data.local.entity.SavedOrderItemEntity
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderLineItem
import com.example.merchant_hub.domain.model.OrderStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SavedOrderMapperTest {

    private fun buildOrder(
        paymentMethod: String = "Card",
        deliveryBranch: String = "Львів",
        deliveryAddress: String = "Відділення #15"
    ): OrderItem {
        return OrderItem(
            id = "ord-100",
            version = 3,
            orderNumber = "#ORD-100",
            timeAgo = "2026-12-08",
            status = OrderStatus.CONFIRMED,
            customerName = "Олена Коваль",
            customerInitials = "ОК",
            isVip = true,
            customerPhone = "+380501112233",
            deliveryProvider = "NovaPoshta",
            deliveryBranch = deliveryBranch,
            deliveryAddress = deliveryAddress,
            items = listOf(
                OrderLineItem(
                    productId = "prod-1",
                    sku = "SKU-1",
                    name = "Tom Ford Vanilla",
                    variant = "100ml",
                    quantity = 2,
                    unitPrice = 3200.0
                ),
                OrderLineItem(
                    productId = "prod-2",
                    sku = "SKU-2",
                    name = "Creed Aventus",
                    variant = "50ml",
                    quantity = 1,
                    unitPrice = 4140.0
                )
            ),
            totalAmount = 10540.0,
            usdEquivalent = "$254.59",
            paymentMethod = paymentMethod,
            paymentBadge = paymentMethod,
            paymentAuthCode = "v3",
            isPaid = true
        )
    }

    @Test
    fun toSavedOrderEntityMapsAllFieldsAndDefaultsBlankPaymentMethod() {
        val entity = buildOrder(paymentMethod = "Card").toSavedOrderEntity()
        assertEquals("ord-100", entity.id)
        assertEquals("#ORD-100", entity.orderNumber)
        assertEquals("CONFIRMED", entity.status)
        assertEquals(10540.0, entity.totalAmount)
        assertEquals("Олена Коваль", entity.customerName)
        assertEquals("+380501112233", entity.customerPhone)
        assertTrue(entity.isVip)
        assertEquals("2026-12-08", entity.createdAt)
        assertEquals(3, entity.version)
        assertEquals("Card", entity.paymentMethod)

        val defaultPayment = buildOrder(paymentMethod = "   ").toSavedOrderEntity()
        assertEquals("Prepaid", defaultPayment.paymentMethod)
    }

    @Test
    fun toSavedOrderDeliveryEntityMapsFieldsAndAppliesFallbacks() {
        val delivery = buildOrder().toSavedOrderDeliveryEntity()
        assertEquals("ord-100", delivery.orderId)
        assertEquals("NovaPoshta", delivery.deliveryProvider)
        assertEquals("Львів", delivery.city)
        assertEquals("Відділення #15", delivery.warehouseAddress)

        val fallbackDelivery = buildOrder(
            deliveryBranch = "",
            deliveryAddress = "  "
        ).toSavedOrderDeliveryEntity()
        assertEquals("Київ", fallbackDelivery.city)
        assertEquals("Відділення #1", fallbackDelivery.warehouseAddress)
    }

    @Test
    fun toSavedOrderItemEntitiesMapsLineItemsWithOrderId() {
        val entities = buildOrder().toSavedOrderItemEntities()
        assertEquals(2, entities.size)
        assertEquals("ord-100", entities[0].orderId)
        assertEquals("prod-1", entities[0].productId)
        assertEquals("SKU-1", entities[0].sku)
        assertEquals("Tom Ford Vanilla", entities[0].productName)
        assertEquals(3200.0, entities[0].unitPrice)
        assertEquals(2, entities[0].quantity)
        assertEquals("SKU-2", entities[1].sku)
    }

    @Test
    fun savedOrderFullToDomainOrderMapsPaidAndUnpaidStatuses() {
        val confirmedFull = SavedOrderFull(
            order = SavedOrderEntity(
                id = "ord-1",
                orderNumber = "#ORD-1",
                status = "CONFIRMED",
                totalAmount = 4140.0,
                customerName = "Ігор Мельник",
                customerPhone = "+380671234567",
                isVip = false,
                createdAt = "2026-12-08",
                version = 2,
                paymentMethod = "Prepaid"
            ),
            delivery = SavedOrderDeliveryEntity(
                id = 5L,
                orderId = "ord-1",
                deliveryProvider = "UkrPoshta",
                city = "Одеса",
                warehouseAddress = "Відділення #7"
            ),
            items = listOf(
                SavedOrderItemEntity(
                    id = 11L,
                    orderId = "ord-1",
                    productId = "p-1",
                    sku = "SKU-P1",
                    productName = "Gift Box",
                    unitPrice = 4140.0,
                    quantity = 1
                )
            )
        )

        val confirmedDomain = confirmedFull.toDomainOrder()
        assertEquals(OrderStatus.CONFIRMED, confirmedDomain.status)
        assertTrue(confirmedDomain.isPaid)
        assertEquals("ІМ", confirmedDomain.customerInitials)
        assertEquals("UkrPoshta", confirmedDomain.deliveryProvider)
        assertEquals("Одеса", confirmedDomain.deliveryBranch)
        assertEquals("Відділення #7", confirmedDomain.deliveryAddress)
        assertEquals("$100.0 (Locked @ 41.40)", confirmedDomain.usdEquivalent)
        assertEquals("v2", confirmedDomain.paymentAuthCode)
        assertEquals("Offline Copy", confirmedDomain.items.single().variant)

        val shippedDomain = confirmedFull.copy(
            order = confirmedFull.order.copy(status = "SHIPPED")
        ).toDomainOrder()
        assertEquals(OrderStatus.SHIPPED, shippedDomain.status)
        assertTrue(shippedDomain.isPaid)

        val invalidStatusFallback = confirmedFull.copy(
            order = confirmedFull.order.copy(status = "UNKNOWN_STATUS"),
            delivery = null
        ).toDomainOrder()
        assertEquals(OrderStatus.PENDING, invalidStatusFallback.status)
        assertFalse(invalidStatusFallback.isPaid)
        assertEquals("NovaPoshta", invalidStatusFallback.deliveryProvider)
        assertEquals("Київ", invalidStatusFallback.deliveryBranch)
        assertEquals("Відділення #1", invalidStatusFallback.deliveryAddress)
    }

    @Test
    fun extractInitialsHandlesMultipleWordsSingleWordAndBlank() {
        assertEquals("ОК", extractInitials("Олена Коваль"))
        assertEquals("ІМ", extractInitials("  Іван   Мельник  Бойко "))
        assertEquals("MA", extractInitials("Maria"))
        assertEquals("X", extractInitials("X"))
        assertEquals("CU", extractInitials("   "))
    }
}
