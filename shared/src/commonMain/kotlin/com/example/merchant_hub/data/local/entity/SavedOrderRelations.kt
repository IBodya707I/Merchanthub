package com.example.merchant_hub.data.local.entity

import androidx.room3.Embedded
import androidx.room3.Relation

data class SavedOrderWithDelivery(
    @Embedded val order: SavedOrderEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["orderId"]
    )
    val delivery: SavedOrderDeliveryEntity?
)

data class SavedOrderWithItems(
    @Embedded val order: SavedOrderEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["orderId"]
    )
    val items: List<SavedOrderItemEntity>
)

data class SavedOrderFull(
    @Embedded val order: SavedOrderEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["orderId"]
    )
    val delivery: SavedOrderDeliveryEntity?,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["orderId"]
    )
    val items: List<SavedOrderItemEntity>
)
