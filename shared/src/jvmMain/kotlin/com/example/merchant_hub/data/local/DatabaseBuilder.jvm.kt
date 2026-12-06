package com.example.merchant_hub.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

actual fun getDatabaseBuilder(): RoomDatabase.Builder<MerchantDatabase> {
    val dir = File(System.getProperty("user.home"), ".merchant_hub")
    if (!dir.exists()) {
        dir.mkdirs()
    }
    val dbFile = File(dir, "merchant_hub.db")
    return Room.databaseBuilder<MerchantDatabase>(
        name = dbFile.absolutePath
    )
}
