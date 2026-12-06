package com.example.merchant_hub.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec

@RenameColumn(
    tableName = "saved_orders",
    fromColumnName = "orderCode",
    toColumnName = "orderNumber"
)
class Migration2To3 : AutoMigrationSpec
