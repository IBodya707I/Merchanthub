package com.example.merchant_hub.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.merchant_hub.data.local.dao.SavedOrderDao
import com.example.merchant_hub.data.local.dao.SavedOrderDeliveryDao
import com.example.merchant_hub.data.local.dao.SavedOrderItemDao
import com.example.merchant_hub.data.local.entity.SavedOrderDeliveryEntity
import com.example.merchant_hub.data.local.entity.SavedOrderEntity
import com.example.merchant_hub.data.local.entity.SavedOrderItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [
        SavedOrderEntity::class,
        SavedOrderDeliveryEntity::class,
        SavedOrderItemEntity::class
    ],
    version = 4,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class)
    ]
)
@ConstructedBy(MerchantDatabaseConstructor::class)
abstract class MerchantDatabase : RoomDatabase() {
    abstract fun savedOrderDao(): SavedOrderDao
    abstract fun savedOrderDeliveryDao(): SavedOrderDeliveryDao
    abstract fun savedOrderItemDao(): SavedOrderItemDao
}

@Suppress("KotlinNoActualForExpect")
expect object MerchantDatabaseConstructor : RoomDatabaseConstructor<MerchantDatabase> {
    override fun initialize(): MerchantDatabase
}

fun getRoomDatabase(builder: RoomDatabase.Builder<MerchantDatabase>): MerchantDatabase {
    return builder
        .addMigrations(MIGRATION_3_4)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
