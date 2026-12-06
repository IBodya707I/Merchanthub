package com.example.merchant_hub.data.local

import androidx.room3.RoomDatabase

expect fun getDatabaseBuilder(): RoomDatabase.Builder<MerchantDatabase>
