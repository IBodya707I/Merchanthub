package com.example.merchant_hub.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@RenameColumn(
    tableName = "saved_orders",
    fromColumnName = "orderCode",
    toColumnName = "orderNumber"
)
class Migration2To3 : AutoMigrationSpec

val MIGRATION_3_4: Migration = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `saved_order_deliveries_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `orderId` TEXT NOT NULL, `deliveryProvider` TEXT NOT NULL, `city` TEXT NOT NULL, `warehouseAddress` TEXT NOT NULL, FOREIGN KEY(`orderId`) REFERENCES `saved_orders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        connection.execSQL(
            "INSERT INTO `saved_order_deliveries_new` (`id`, `orderId`, `deliveryProvider`, `city`, `warehouseAddress`) SELECT `id`, `orderId`, `deliveryProvider`, CASE WHEN instr(`addressFull`, ' | ') > 0 THEN substr(`addressFull`, 1, instr(`addressFull`, ' | ') - 1) ELSE 'Київ' END, CASE WHEN instr(`addressFull`, ' | ') > 0 THEN substr(`addressFull`, instr(`addressFull`, ' | ') + 3) ELSE `addressFull` END FROM `saved_order_deliveries`"
        )
        connection.execSQL("DROP TABLE `saved_order_deliveries`")
        connection.execSQL("ALTER TABLE `saved_order_deliveries_new` RENAME TO `saved_order_deliveries`")
        connection.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_saved_order_deliveries_orderId` ON `saved_order_deliveries` (`orderId`)"
        )
    }
}
