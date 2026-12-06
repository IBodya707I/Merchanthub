package com.example.merchant_hub.data.local

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class MerchantDatabaseMigrationTest {

    @Test
    fun migrateFromVersion1ToVersion4PreservesAndTransformsAllData() {
        val tempDir = Files.createTempDirectory("merchant_hub_migration_test").toFile()
        val dbFile = File(tempDir, "migration_v1_to_v4.db")

        try {
            val v1Connection = BundledSQLiteDriver().open(dbFile.absolutePath)
            try {
                v1Connection.execSQL("PRAGMA foreign_keys = ON")
                v1Connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `saved_orders` (`id` TEXT NOT NULL, `orderCode` TEXT NOT NULL, `status` TEXT NOT NULL, `totalAmount` REAL NOT NULL, `customerName` TEXT NOT NULL, `customerPhone` TEXT NOT NULL, `isVip` INTEGER NOT NULL, `createdAt` TEXT NOT NULL, `version` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                v1Connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `saved_order_deliveries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `orderId` TEXT NOT NULL, `deliveryProvider` TEXT NOT NULL, `addressFull` TEXT NOT NULL, FOREIGN KEY(`orderId`) REFERENCES `saved_orders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                v1Connection.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_saved_order_deliveries_orderId` ON `saved_order_deliveries` (`orderId`)"
                )
                v1Connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `saved_order_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `orderId` TEXT NOT NULL, `productId` TEXT NOT NULL, `sku` TEXT NOT NULL, `productName` TEXT NOT NULL, `unitPrice` REAL NOT NULL, `quantity` INTEGER NOT NULL, FOREIGN KEY(`orderId`) REFERENCES `saved_orders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                v1Connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_saved_order_items_orderId` ON `saved_order_items` (`orderId`)"
                )
                v1Connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)"
                )
                v1Connection.execSQL(
                    "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '543e0287910f121935f7d1c7c8c21488')"
                )
                v1Connection.execSQL("PRAGMA user_version = 1")

                v1Connection.execSQL(
                    "INSERT INTO `saved_orders` (`id`, `orderCode`, `status`, `totalAmount`, `customerName`, `customerPhone`, `isVip`, `createdAt`, `version`) VALUES ('ord-1', '#ORD-100001', 'PENDING', 7300.0, 'Олена Коваль', '+380501112233', 1, '2026-12-06', 2)"
                )
                v1Connection.execSQL(
                    "INSERT INTO `saved_orders` (`id`, `orderCode`, `status`, `totalAmount`, `customerName`, `customerPhone`, `isVip`, `createdAt`, `version`) VALUES ('ord-2', '#ORD-200002', 'CONFIRMED', 4200.0, 'Ігор Мельник', '+380671234567', 0, '2026-12-05', 3)"
                )
                v1Connection.execSQL(
                    "INSERT INTO `saved_order_deliveries` (`id`, `orderId`, `deliveryProvider`, `addressFull`) VALUES (10, 'ord-1', 'NovaPoshta', 'Львів | Відділення #15')"
                )
                v1Connection.execSQL(
                    "INSERT INTO `saved_order_deliveries` (`id`, `orderId`, `deliveryProvider`, `addressFull`) VALUES (20, 'ord-2', 'UkrPoshta', 'Самовивіз із магазину')"
                )
                v1Connection.execSQL(
                    "INSERT INTO `saved_order_items` (`id`, `orderId`, `productId`, `sku`, `productName`, `unitPrice`, `quantity`) VALUES (100, 'ord-1', 'prod-1', 'SKU-1', 'Tom Ford Vanilla', 7300.0, 1)"
                )
                v1Connection.execSQL(
                    "INSERT INTO `saved_order_items` (`id`, `orderId`, `productId`, `sku`, `productName`, `unitPrice`, `quantity`) VALUES (200, 'ord-2', 'prod-2', 'SKU-2', 'Creed Aventus', 2100.0, 2)"
                )
            } finally {
                v1Connection.close()
            }

            val db = getRoomDatabase(
                Room.databaseBuilder<MerchantDatabase>(name = dbFile.absolutePath)
            )
            try {
                runBlocking {
                    val orders = db.savedOrderDao().observeOrdersFull().first()
                    assertEquals(2, orders.size)

                    val order1 = orders.firstOrNull { it.order.id == "ord-1" }
                    assertNotNull(order1)
                    assertEquals("#ORD-100001", order1.order.orderNumber)
                    assertEquals("Prepaid", order1.order.paymentMethod)
                    assertEquals("PENDING", order1.order.status)
                    assertNotNull(order1.delivery)
                    assertEquals(10L, order1.delivery.id)
                    assertEquals("Львів", order1.delivery.city)
                    assertEquals("Відділення #15", order1.delivery.warehouseAddress)
                    assertEquals(1, order1.items.size)
                    assertEquals("SKU-1", order1.items[0].sku)

                    val order2 = orders.firstOrNull { it.order.id == "ord-2" }
                    assertNotNull(order2)
                    assertEquals("#ORD-200002", order2.order.orderNumber)
                    assertEquals("Prepaid", order2.order.paymentMethod)
                    assertEquals("CONFIRMED", order2.order.status)
                    assertNotNull(order2.delivery)
                    assertEquals(20L, order2.delivery.id)
                    assertEquals("Київ", order2.delivery.city)
                    assertEquals("Самовивіз із магазину", order2.delivery.warehouseAddress)
                    assertEquals(1, order2.items.size)
                    assertEquals("SKU-2", order2.items[0].sku)

                    db.savedOrderDao().deleteById("ord-1")
                    assertEquals(
                        listOf("ord-2"),
                        db.savedOrderDeliveryDao().observeAll().first().map { it.orderId }
                    )
                    assertEquals(
                        listOf("ord-2"),
                        db.savedOrderItemDao().observeAll().first().map { it.orderId }
                    )
                }
            } finally {
                db.close()
            }
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
