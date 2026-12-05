package com.example.merchant_hub.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.example.merchant_hub.core.network.requirePlatformContext

actual fun getDatabaseBuilder(): RoomDatabase.Builder<MerchantDatabase> {
    val ctx = requirePlatformContext()
    val dbFile = ctx.getDatabasePath("merchant_hub.db")
    return Room.databaseBuilder<MerchantDatabase>(
        context = ctx,
        name = dbFile.absolutePath
    )
}
