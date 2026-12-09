package com.example.merchant_hub.data.local

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.merchant_hub.data.local.dao.SavedOrderDao
import com.example.merchant_hub.data.local.dao.SavedOrderDeliveryDao
import com.example.merchant_hub.data.local.dao.SavedOrderItemDao
import com.example.merchant_hub.data.local.entity.SavedOrderDeliveryEntity
import com.example.merchant_hub.data.local.entity.SavedOrderEntity
import com.example.merchant_hub.data.local.entity.SavedOrderItemEntity
import com.example.merchant_hub.data.repository.SavedOrdersRepositoryImpl
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderLineItem
import com.example.merchant_hub.domain.model.OrderStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class MerchantDatabaseInstrumentedTest {

    private lateinit var database: MerchantDatabase
    private lateinit var orderDao: SavedOrderDao
    private lateinit var deliveryDao: SavedOrderDeliveryDao
    private lateinit var itemDao: SavedOrderItemDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = getRoomDatabase(
            Room.inMemoryDatabaseBuilder<MerchantDatabase>(context = context)
        )
        orderDao = database.savedOrderDao()
        deliveryDao = database.savedOrderDeliveryDao()
        itemDao = database.savedOrderItemDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndObserveFullOrderWithRelations() = runBlocking {
        val order = SavedOrderEntity(
            id = "ord-1",
            orderNumber = "#ORD-100001",
            status = "PENDING",
            totalAmount = 6400.0,
            customerName = "Олена Коваль",
            customerPhone = "+380501112233",
            isVip = true,
            createdAt = "2026-12-08",
            version = 1,
            paymentMethod = "Prepaid"
        )
        val delivery = SavedOrderDeliveryEntity(
            orderId = "ord-1",
            deliveryProvider = "NovaPoshta",
            city = "Львів",
            warehouseAddress = "Відділення #15"
        )
        val items = listOf(
            SavedOrderItemEntity(
                orderId = "ord-1",
                productId = "prod-1",
                sku = "SKU-1",
                productName = "Tom Ford Vanilla",
                unitPrice = 3200.0,
                quantity = 2
            )
        )

        orderDao.insert(order)
        deliveryDao.insert(delivery)
        itemDao.insertAll(items)

        assertTrue(orderDao.existsById("ord-1"))
        assertEquals(listOf("ord-1"), orderDao.observeSavedIds().first())

        val fullList = orderDao.observeOrdersFull().first()
        assertEquals(1, fullList.size)
        val full = fullList.first()
        assertEquals("#ORD-100001", full.order.orderNumber)
        assertNotNull(full.delivery)
        assertEquals("Львів", full.delivery.city)
        assertEquals("Відділення #15", full.delivery.warehouseAddress)
        assertEquals(1, full.items.size)
        assertEquals("SKU-1", full.items.first().sku)

        val withDelivery = orderDao.observeOrdersWithDelivery().first().single()
        assertEquals("NovaPoshta", withDelivery.delivery?.deliveryProvider)

        val withItems = orderDao.observeOrdersWithItems().first().single()
        assertEquals(2, withItems.items.single().quantity)
    }

    @Test
    fun updateOrderDeliveryAndItemsPersistsChanges() = runBlocking {
        orderDao.insert(
            SavedOrderEntity(
                id = "ord-2",
                orderNumber = "#ORD-200002",
                status = "PENDING",
                totalAmount = 1500.0,
                customerName = "Ігор Мельник",
                customerPhone = "+380671234567",
                isVip = false,
                createdAt = "2026-12-08",
                version = 1,
                paymentMethod = "Prepaid"
            )
        )
        deliveryDao.insert(
            SavedOrderDeliveryEntity(
                orderId = "ord-2",
                deliveryProvider = "NovaPoshta",
                city = "Київ",
                warehouseAddress = "Відділення #1"
            )
        )
        itemDao.insertAll(
            listOf(
                SavedOrderItemEntity(
                    orderId = "ord-2",
                    productId = "prod-2",
                    sku = "SKU-2",
                    productName = "Creed Aventus",
                    unitPrice = 1500.0,
                    quantity = 1
                )
            )
        )

        val initial = orderDao.observeOrdersFull().first().single()
        orderDao.update(
            initial.order.copy(
                status = "SHIPPED",
                totalAmount = 3000.0,
                version = 2,
                paymentMethod = "Card"
            )
        )
        deliveryDao.update(
            initial.delivery!!.copy(
                city = "Одеса",
                warehouseAddress = "Відділення #9"
            )
        )
        itemDao.update(
            initial.items.single().copy(
                quantity = 2
            )
        )

        val updated = orderDao.observeOrdersFull().first().single()
        assertEquals("SHIPPED", updated.order.status)
        assertEquals(3000.0, updated.order.totalAmount)
        assertEquals(2, updated.order.version)
        assertEquals("Card", updated.order.paymentMethod)
        assertEquals("Одеса", updated.delivery?.city)
        assertEquals("Відділення #9", updated.delivery?.warehouseAddress)
        assertEquals(2, updated.items.single().quantity)
    }

    @Test
    fun deleteOrderCascadesToDeliveryAndItems() = runBlocking {
        orderDao.insert(
            SavedOrderEntity(
                id = "ord-1",
                orderNumber = "#ORD-1",
                status = "PENDING",
                totalAmount = 1000.0,
                customerName = "Клієнт 1",
                customerPhone = "+380501111111",
                isVip = false,
                createdAt = "2026-12-08",
                version = 1
            )
        )
        orderDao.insert(
            SavedOrderEntity(
                id = "ord-2",
                orderNumber = "#ORD-2",
                status = "CONFIRMED",
                totalAmount = 2000.0,
                customerName = "Клієнт 2",
                customerPhone = "+380502222222",
                isVip = false,
                createdAt = "2026-12-07",
                version = 1
            )
        )
        deliveryDao.insert(
            SavedOrderDeliveryEntity(
                orderId = "ord-1",
                deliveryProvider = "NovaPoshta",
                city = "Київ",
                warehouseAddress = "Відділення #1"
            )
        )
        deliveryDao.insert(
            SavedOrderDeliveryEntity(
                orderId = "ord-2",
                deliveryProvider = "UkrPoshta",
                city = "Дніпро",
                warehouseAddress = "Відділення #5"
            )
        )
        itemDao.insertAll(
            listOf(
                SavedOrderItemEntity(
                    orderId = "ord-1",
                    productId = "p-1",
                    sku = "SKU-1",
                    productName = "Item 1",
                    unitPrice = 1000.0,
                    quantity = 1
                ),
                SavedOrderItemEntity(
                    orderId = "ord-2",
                    productId = "p-2",
                    sku = "SKU-2",
                    productName = "Item 2",
                    unitPrice = 2000.0,
                    quantity = 1
                )
            )
        )

        orderDao.deleteById("ord-1")

        assertFalse(orderDao.existsById("ord-1"))
        assertTrue(orderDao.existsById("ord-2"))
        assertEquals(listOf("ord-2"), deliveryDao.observeAll().first().map { it.orderId })
        assertEquals(listOf("ord-2"), itemDao.observeAll().first().map { it.orderId })
    }

    @Test
    fun savedOrdersRepositoryEndToEndWithRoomDatabase() = runBlocking {
        val repository = SavedOrdersRepositoryImpl(
            savedOrderDao = orderDao,
            savedOrderDeliveryDao = deliveryDao,
            savedOrderItemDao = itemDao
        )
        val order = OrderItem(
            id = "ord-repo-1",
            version = 1,
            orderNumber = "#ORD-REPO1",
            timeAgo = "2026-12-08",
            status = OrderStatus.PENDING,
            customerName = "Марія Шевченко",
            customerInitials = "МШ",
            isVip = true,
            customerPhone = "+380509998877",
            deliveryProvider = "NovaPoshta",
            deliveryBranch = "Харків",
            deliveryAddress = "Відділення #12",
            items = listOf(
                OrderLineItem(
                    productId = "prod-99",
                    sku = "SKU-99",
                    name = "Luxury Gift Set",
                    variant = "Gift",
                    quantity = 1,
                    unitPrice = 5200.0
                )
            ),
            totalAmount = 5200.0,
            usdEquivalent = "$125.60",
            paymentMethod = "Prepaid",
            paymentBadge = "Prepaid",
            paymentAuthCode = "v1",
            isPaid = false
        )

        val savedFlag = repository.toggleSaveOrder(order).getOrThrow()
        assertTrue(savedFlag)
        assertEquals(setOf("ord-repo-1"), repository.observeSavedOrderIds().first())

        val loaded = repository.observeSavedOrders().first().single()
        assertEquals(OrderStatus.PENDING, loaded.status)
        assertEquals("Харків", loaded.deliveryBranch)
        assertEquals("SKU-99", loaded.items.single().sku)

        repository.upsertSavedOrder(order.copy(status = OrderStatus.SHIPPED, version = 2)).getOrThrow()
        val refreshed = repository.observeSavedOrders().first().single()
        assertEquals(OrderStatus.SHIPPED, refreshed.status)
        assertTrue(refreshed.isPaid)
        assertEquals(2, refreshed.version)

        val removedFlag = repository.toggleSaveOrder(refreshed).getOrThrow()
        assertFalse(removedFlag)
        assertTrue(repository.observeSavedOrders().first().isEmpty())
    }
}
