package com.example.merchant_hub.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.merchant_hub.data.local.entity.SavedOrderDeliveryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedOrderDeliveryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(delivery: SavedOrderDeliveryEntity)

    @Update
    suspend fun update(delivery: SavedOrderDeliveryEntity)

    @Query("DELETE FROM saved_order_deliveries WHERE orderId = :orderId")
    suspend fun deleteByOrderId(orderId: String)

    @Query("SELECT * FROM saved_order_deliveries")
    fun observeAll(): Flow<List<SavedOrderDeliveryEntity>>
}
