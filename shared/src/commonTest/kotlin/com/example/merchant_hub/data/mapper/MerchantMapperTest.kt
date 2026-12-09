package com.example.merchant_hub.data.mapper

import com.example.merchant_hub.data.remote.dto.CustomerApiDto
import com.example.merchant_hub.data.remote.dto.OrderApiDto
import com.example.merchant_hub.data.remote.dto.OrderDetailsApiDto
import com.example.merchant_hub.data.remote.dto.OrderItemApiDto
import com.example.merchant_hub.data.remote.dto.ProductApiDto
import com.example.merchant_hub.data.remote.dto.ProductImageApiDto
import com.example.merchant_hub.domain.model.CatalogProduct
import com.example.merchant_hub.domain.model.CustomerTier
import com.example.merchant_hub.domain.model.OrderStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MerchantMapperTest {

    @Test
    fun mapBackendOrderStatusCoversAllKnownAndUnknownValues() {
        assertEquals(OrderStatus.PENDING, mapBackendOrderStatus("Submitted"))
        assertEquals(OrderStatus.CONFIRMED, mapBackendOrderStatus("Paid"))
        assertEquals(OrderStatus.CONFIRMED, mapBackendOrderStatus("confirmed"))
        assertEquals(OrderStatus.CONFIRMED, mapBackendOrderStatus("APPROVED"))
        assertEquals(OrderStatus.SHIPPED, mapBackendOrderStatus("Shipped"))
        assertEquals(OrderStatus.SHIPPED, mapBackendOrderStatus("Delivered"))
        assertEquals(OrderStatus.CANCELLED, mapBackendOrderStatus("Cancelled"))
        assertEquals(OrderStatus.PENDING, mapBackendOrderStatus("unexpected"))
        assertEquals(OrderStatus.PENDING, mapBackendOrderStatus(null))
    }

    @Test
    fun orderApiDtoToDomainOrderEnrichesCustomerAndCatalogData() {
        val dto = OrderApiDto(
            id = "order-987654",
            storeId = "store-1",
            customerId = "cust-abcdef",
            status = "Approved",
            paymentMethod = "ApplePay",
            totalAmount = 6210.0,
            version = 4,
            createdAt = "2026-12-08T10:15:00Z",
            details = OrderDetailsApiDto(
                deliveryProvider = "NovaPoshta",
                city = "Харків",
                warehouseAddress = "Відділення #9",
                recipientPhone = "+380991112233",
                notes = "Customer requested cancellation"
            ),
            items = listOf(
                OrderItemApiDto(
                    productId = "prod-1",
                    productName = null,
                    unitPrice = 3105.0,
                    quantity = 2
                )
            )
        )
        val customer = CustomerApiDto(
            id = "cust-abcdef",
            storeId = "store-1",
            phone = "+380501234567",
            fullName = "Анна Бондар"
        )
        val products = mapOf(
            "prod-1" to CatalogProduct(
                id = "prod-1",
                sku = "SKU-CAT-1",
                name = "Silk Scarf",
                unitPrice = 3105.0,
                stockCount = 12,
                imageUrl = "http://localhost:5000/img/scarf.png"
            )
        )

        val order = dto.toDomainOrder(customer = customer, productsMap = products)
        assertEquals("#ORD-987654", order.orderNumber)
        assertEquals("2026-12-08", order.timeAgo)
        assertEquals(OrderStatus.CONFIRMED, order.status)
        assertTrue(order.isPaid)
        assertTrue(order.isVip)
        assertEquals("Анна Бондар", order.customerName)
        assertEquals("АБ", order.customerInitials)
        assertEquals("+380501234567", order.customerPhone)
        assertEquals("Харків", order.deliveryBranch)
        assertEquals("Відділення #9", order.deliveryAddress)
        assertEquals("ApplePay", order.paymentMethod)
        assertEquals("$150.0 (Locked @ 41.40)", order.usdEquivalent)
        assertNull(order.cancelReason)
        assertEquals("SKU-CAT-1", order.items.single().sku)
        assertEquals("Silk Scarf", order.items.single().name)
        assertEquals("http://localhost:5000/img/scarf.png", order.items.single().imageUrl)

        val cancelledWithFallbacks = dto.copy(
            status = "Cancelled",
            totalAmount = 1200.0
        ).toDomainOrder(
            customer = null,
            productsMap = emptyMap(),
            fallbackCustomerName = "Резервний Клієнт",
            fallbackPhone = "+380670001122"
        )
        assertEquals(OrderStatus.CANCELLED, cancelledWithFallbacks.status)
        assertFalse(cancelledWithFallbacks.isPaid)
        assertFalse(cancelledWithFallbacks.isVip)
        assertEquals("Резервний Клієнт", cancelledWithFallbacks.customerName)
        assertEquals("+380991112233", cancelledWithFallbacks.customerPhone)
        assertEquals("Customer requested cancellation", cancelledWithFallbacks.cancelReason)
    }

    @Test
    fun customerApiDtoToDomainCustomerComputesTierLtvAvgCheckAndRepeatBrackets() {
        val baseCustomer = CustomerApiDto(
            id = "cust-1",
            storeId = "store-1",
            phone = "+380501112233",
            email = "vip@merchant.hub",
            fullName = "Тарас Шевченко",
            isRegistered = false,
            createdAt = "2026-10-01T08:00:00Z"
        )
        val orders = listOf(
            OrderApiDto(
                id = "o-1",
                storeId = "store-1",
                customerId = "cust-1",
                status = "Paid",
                totalAmount = 6000.0,
                createdAt = "2026-11-01T10:00:00Z",
                details = OrderDetailsApiDto(city = "Львів")
            ),
            OrderApiDto(
                id = "o-2",
                storeId = "store-1",
                customerId = "cust-1",
                status = "Cancelled",
                totalAmount = 9000.0,
                createdAt = "2026-12-01T10:00:00Z",
                details = OrderDetailsApiDto(city = "Дніпро")
            ),
            OrderApiDto(
                id = "o-3",
                storeId = "store-1",
                customerId = "cust-1",
                status = "Shipped",
                totalAmount = 5000.0,
                createdAt = "2026-12-05T10:00:00Z",
                details = OrderDetailsApiDto(city = "Одеса")
            )
        )

        val vipCustomer = baseCustomer.toDomainCustomer(orders)
        assertEquals(CustomerTier.VIP, vipCustomer.tier)
        assertEquals(3, vipCustomer.ordersCount)
        assertEquals(11000.0, vipCustomer.ltv)
        assertEquals(5500.0, vipCustomer.avgCheck)
        assertEquals(82, vipCustomer.repeatRatePercent)
        assertEquals("Повторний покупець", vipCustomer.repeatRate)
        assertEquals("Одеса", vipCustomer.city)
        assertEquals("2026-12-05", vipCustomer.lastOrderAgo)
        assertEquals("#ORD-O-3", vipCustomer.lastOrderNumber)
        assertEquals(5000.0, vipCustomer.lastOrderAmount)
        assertEquals(OrderStatus.SHIPPED, vipCustomer.lastOrderStatus)
        assertEquals("Гість", vipCustomer.statusActionLabel)

        val newGuest = baseCustomer.copy(fullName = "", isRegistered = false).toDomainCustomer(emptyList())
        assertEquals(CustomerTier.NEW, newGuest.tier)
        assertEquals("Customer", newGuest.fullName)
        assertEquals(0, newGuest.repeatRatePercent)
        assertEquals("Київ", newGuest.city)
        assertNull(newGuest.lastOrderStatus)

        val registeredRegular = baseCustomer.copy(isRegistered = true).toDomainCustomer(emptyList())
        assertEquals(CustomerTier.REGULAR, registeredRegular.tier)
        assertEquals("Зареєстрований", registeredRegular.statusActionLabel)

        val fourOrdersCustomer = baseCustomer.toDomainCustomer(
            List(4) { index ->
                OrderApiDto(id = "ord-$index", storeId = "store-1", customerId = "cust-1", status = "Submitted", totalAmount = 500.0)
            }
        )
        assertEquals(94, fourOrdersCustomer.repeatRatePercent)
    }

    @Test
    fun productAndImageUrlAndPhoneNormalizationWorkCorrectly() {
        val productDto = ProductApiDto(
            id = "12345678-abcd",
            name = "Perfume Set",
            sku = "",
            price = 2500.0,
            availableStock = 7,
            images = listOf(
                ProductImageApiDto(id = "2", url = "/images/second.jpg", displayOrder = 2),
                ProductImageApiDto(id = "1", url = "images/first.jpg", displayOrder = 1),
                ProductImageApiDto(id = "0", url = "   ", displayOrder = 0)
            )
        )

        val product = productDto.toCatalogProduct(baseUrl = "http://localhost:5000/")
        assertEquals("12345678", product.sku)
        assertEquals("Perfume Set", product.name)
        assertEquals(2500.0, product.unitPrice)
        assertEquals(7, product.stockCount)
        assertEquals("http://localhost:5000/images/first.jpg", product.imageUrl)

        assertEquals(
            "https://cdn.example.com/a.png",
            resolveProductImageUrl(
                listOf(ProductImageApiDto(url = "https://cdn.example.com/a.png", displayOrder = 0)),
                baseUrl = "http://localhost:5000"
            )
        )
        assertEquals(
            "http://localhost:5000/media/pic.png",
            resolveProductImageUrl(
                listOf(ProductImageApiDto(url = "/media/pic.png", displayOrder = 0)),
                baseUrl = "http://localhost:5000/"
            )
        )
        assertNull(resolveProductImageUrl(emptyList(), baseUrl = "http://localhost:5000"))

        assertEquals("+380501234567", normalizePhone("+38 (050) 123-45-67"))
        assertEquals("+380501112233", normalizePhone("12345"))
    }
}
