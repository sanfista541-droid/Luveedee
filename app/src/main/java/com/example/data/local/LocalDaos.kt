package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalAuthDao {
    @Query("SELECT * FROM local_users WHERE accountKey = :accountKey LIMIT 1")
    suspend fun findUserByAccountKey(accountKey: String): LocalUserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: LocalUserEntity)

    @Query("SELECT * FROM active_local_session WHERE slotId = 1 LIMIT 1")
    fun observeActiveSession(): Flow<ActiveLocalSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setActiveSession(session: ActiveLocalSessionEntity)

    @Query("DELETE FROM active_local_session")
    suspend fun clearActiveSession()
}

@Dao
interface LocalStoreDao {
    // Cart
    @Query("SELECT * FROM local_cart_items WHERE userId = :userId ORDER BY createdAtEpochMs ASC")
    fun observeCart(userId: String): Flow<List<LocalCartItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: LocalCartItemEntity)

    @Query("UPDATE local_cart_items SET quantity = :quantity, updatedAtEpochMs = :updatedAt WHERE id = :id AND userId = :userId")
    suspend fun updateCartQuantity(id: String, userId: String, quantity: Long, updatedAt: Long)

    @Query("DELETE FROM local_cart_items WHERE id = :id AND userId = :userId")
    suspend fun deleteCartItem(id: String, userId: String)

    @Query("DELETE FROM local_cart_items WHERE userId = :userId")
    suspend fun clearCartForUser(userId: String)

    // Wishlist
    @Query("SELECT * FROM local_wishlist_items WHERE userId = :userId ORDER BY createdAtEpochMs DESC")
    fun observeWishlist(userId: String): Flow<List<LocalWishlistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlistItem(item: LocalWishlistItemEntity)

    @Query("DELETE FROM local_wishlist_items WHERE userId = :userId AND productId = :productId")
    suspend fun deleteWishlistItem(userId: String, productId: String)

    // Orders
    @Query("SELECT * FROM local_orders WHERE userId = :userId ORDER BY createdAtEpochMs DESC")
    fun observeOrders(userId: String): Flow<List<LocalOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: LocalOrderEntity)

    @Query("UPDATE local_orders SET status = :status, updatedAtEpochMs = :updatedAt WHERE id = :orderId AND userId = :userId AND status = 'CONFIRMED'")
    suspend fun cancelOrder(orderId: String, userId: String, status: String, updatedAt: Long)

    // Trade-Ins
    @Query("SELECT * FROM local_trade_in_quotes WHERE userId = :userId ORDER BY createdAtEpochMs DESC")
    fun observeTradeIns(userId: String): Flow<List<LocalTradeInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTradeIn(quote: LocalTradeInEntity)

    @Query("UPDATE local_trade_in_quotes SET applied = 0, updatedAtEpochMs = :updatedAt WHERE userId = :userId AND applied = 1")
    suspend fun unapplyAllTradeIns(userId: String, updatedAt: Long)

    @Query("UPDATE local_trade_in_quotes SET applied = :applied, updatedAtEpochMs = :updatedAt WHERE id = :quoteId AND userId = :userId")
    suspend fun updateTradeInApplied(quoteId: String, userId: String, applied: Boolean, updatedAt: Long)

    @Query("DELETE FROM local_trade_in_quotes WHERE id = :quoteId AND userId = :userId")
    suspend fun deleteTradeIn(quoteId: String, userId: String)

    // Inventory
    @Query("SELECT * FROM local_inventory_items WHERE userId = :userId ORDER BY createdAtEpochMs ASC")
    fun observeInventory(userId: String): Flow<List<LocalInventoryEntity>>

    @Query("SELECT COUNT(*) FROM local_inventory_items WHERE userId = :userId")
    suspend fun countInventory(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventoryItems(items: List<LocalInventoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventoryItem(item: LocalInventoryEntity)

    @Query("UPDATE local_inventory_items SET brand = :brand, model = :model, price = :price, storageCapacity = :storageCapacity, stockCount = :stockCount, updatedAtEpochMs = :updatedAt WHERE id = :id AND userId = :userId")
    suspend fun updateInventoryItem(
        id: String,
        userId: String,
        brand: String,
        model: String,
        price: Double,
        storageCapacity: String,
        stockCount: Long,
        updatedAt: Long
    )

    @Query("UPDATE local_inventory_items SET stockCount = :stockCount, updatedAtEpochMs = :updatedAt WHERE id = :id AND userId = :userId")
    suspend fun updateInventoryStock(id: String, userId: String, stockCount: Long, updatedAt: Long)

    @Query("DELETE FROM local_inventory_items WHERE id = :id AND userId = :userId")
    suspend fun deleteInventoryItem(id: String, userId: String)

    // Welcome Reward
    @Query("SELECT * FROM local_welcome_rewards WHERE userId = :userId LIMIT 1")
    fun observeWelcomeReward(userId: String): Flow<LocalWelcomeRewardEntity?>

    @Query("SELECT * FROM local_welcome_rewards WHERE userId = :userId LIMIT 1")
    suspend fun getWelcomeRewardOnce(userId: String): LocalWelcomeRewardEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWelcomeRewardIfAbsent(reward: LocalWelcomeRewardEntity)

    @Query("UPDATE local_welcome_rewards SET redeemed = 1, updatedAtEpochMs = :updatedAt WHERE userId = :userId AND redeemed = 0")
    suspend fun markWelcomeRewardRedeemed(userId: String, updatedAt: Long)

    // Delivery Tracking
    @Query("SELECT * FROM local_delivery_tracking WHERE userId = :userId ORDER BY updatedAtEpochMs DESC")
    fun observeDeliveries(userId: String): Flow<List<LocalDeliveryTrackingEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDeliveryIfAbsent(tracking: LocalDeliveryTrackingEntity)

    @Query("UPDATE local_delivery_tracking SET destinationLatitude = :lat, destinationLongitude = :lng, destinationAddress = :address, lastCheckpointNote = :note, updatedAtEpochMs = :updatedAt WHERE orderId = :orderId AND userId = :userId")
    suspend fun updateDeliveryDestination(
        orderId: String,
        userId: String,
        lat: Double,
        lng: Double,
        address: String,
        note: String,
        updatedAt: Long
    )

    @Query("UPDATE local_delivery_tracking SET deliveryStage = :stage, lastCheckpointNote = :note, etaMinutes = 0, progressPercent = 0, updatedAtEpochMs = :updatedAt WHERE orderId = :orderId AND userId = :userId")
    suspend fun cancelDeliveryTracking(orderId: String, userId: String, stage: String, note: String, updatedAt: Long)
}
