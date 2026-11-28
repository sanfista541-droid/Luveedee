package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LocalUserEntity::class,
        ActiveLocalSessionEntity::class,
        LocalCartItemEntity::class,
        LocalWishlistItemEntity::class,
        LocalOrderEntity::class,
        LocalTradeInEntity::class,
        LocalInventoryEntity::class,
        LocalWelcomeRewardEntity::class,
        LocalDeliveryTrackingEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class VoltMobileDatabase : RoomDatabase() {
    abstract fun localAuthDao(): LocalAuthDao
    abstract fun localStoreDao(): LocalStoreDao

    companion object {
        @Volatile
        private var INSTANCE: VoltMobileDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `local_delivery_tracking` (
                        `orderId` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `orderNumber` TEXT NOT NULL,
                        `deliveryStage` TEXT NOT NULL,
                        `courierName` TEXT NOT NULL,
                        `courierVehicle` TEXT NOT NULL,
                        `trackingCode` TEXT NOT NULL,
                        `currentLocationLabel` TEXT NOT NULL,
                        `lastCheckpointNote` TEXT NOT NULL,
                        `courierLatitude` REAL NOT NULL,
                        `courierLongitude` REAL NOT NULL,
                        `originLatitude` REAL NOT NULL,
                        `originLongitude` REAL NOT NULL,
                        `destinationLatitude` REAL NOT NULL,
                        `destinationLongitude` REAL NOT NULL,
                        `destinationAddress` TEXT NOT NULL,
                        `etaMinutes` INTEGER NOT NULL,
                        `progressPercent` INTEGER NOT NULL,
                        `createdAtEpochMs` INTEGER NOT NULL,
                        `updatedAtEpochMs` INTEGER NOT NULL,
                        PRIMARY KEY(`orderId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_local_delivery_tracking_userId` ON `local_delivery_tracking` (`userId`)"
                )
            }
        }

        fun getInstance(context: Context): VoltMobileDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VoltMobileDatabase::class.java,
                    "voltmobile_store.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
