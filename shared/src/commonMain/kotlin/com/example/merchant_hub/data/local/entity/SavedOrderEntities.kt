package com.example.merchant_hub.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "saved_orders")
data class SavedOrderEntity(
    @PrimaryKey val id: String,
    val orderNumber: String,
    val status: String,
    val totalAmount: Double,
    val customerName: String,
    val customerPhone: String,
    val isVip: Boolean,
    val createdAt: String,
    val version: Int,
    @ColumnInfo(defaultValue = "Prepaid") val paymentMethod: String = "Prepaid"
)

@Entity(
    tableName = "saved_order_deliveries",
    foreignKeys = [
        ForeignKey(
            entity = SavedOrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"], unique = true)]
)
data class SavedOrderDeliveryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: String,
    val deliveryProvider: String,
    val city: String,
    val warehouseAddress: String
)

@Entity(
    tableName = "saved_order_items",
    foreignKeys = [
        ForeignKey(
            entity = SavedOrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"])]
)
data class SavedOrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: String,
    val productId: String,
    val sku: String,
    val productName: String,
    val unitPrice: Double,
    val quantity: Int
)
