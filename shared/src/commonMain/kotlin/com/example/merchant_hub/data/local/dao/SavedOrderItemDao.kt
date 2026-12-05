package com.example.merchant_hub.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.merchant_hub.data.local.entity.SavedOrderItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedOrderItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SavedOrderItemEntity>)

    @Update
    suspend fun update(item: SavedOrderItemEntity)

    @Query("DELETE FROM saved_order_items WHERE orderId = :orderId")
    suspend fun deleteByOrderId(orderId: String)

    @Query("SELECT * FROM saved_order_items")
    fun observeAll(): Flow<List<SavedOrderItemEntity>>
}
