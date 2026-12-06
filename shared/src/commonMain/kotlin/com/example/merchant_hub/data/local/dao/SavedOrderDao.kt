package com.example.merchant_hub.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import com.example.merchant_hub.data.local.entity.SavedOrderEntity
import com.example.merchant_hub.data.local.entity.SavedOrderFull
import com.example.merchant_hub.data.local.entity.SavedOrderWithDelivery
import com.example.merchant_hub.data.local.entity.SavedOrderWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedOrderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: SavedOrderEntity)

    @Update
    suspend fun update(order: SavedOrderEntity)

    @Delete
    suspend fun delete(order: SavedOrderEntity)

    @Query("DELETE FROM saved_orders WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM saved_orders ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SavedOrderEntity>>

    @Query("SELECT id FROM saved_orders")
    fun observeSavedIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_orders WHERE id = :id)")
    suspend fun existsById(id: String): Boolean

    @Transaction
    @Query("SELECT * FROM saved_orders ORDER BY createdAt DESC")
    fun observeOrdersWithDelivery(): Flow<List<SavedOrderWithDelivery>>

    @Transaction
    @Query("SELECT * FROM saved_orders ORDER BY createdAt DESC")
    fun observeOrdersWithItems(): Flow<List<SavedOrderWithItems>>

    @Transaction
    @Query("SELECT * FROM saved_orders ORDER BY createdAt DESC")
    fun observeOrdersFull(): Flow<List<SavedOrderFull>>
}
