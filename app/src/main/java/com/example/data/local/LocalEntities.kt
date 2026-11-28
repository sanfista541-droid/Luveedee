package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "local_users",
    indices = [Index(value = ["accountKey"], unique = true)]
)
data class LocalUserEntity(
    @PrimaryKey val userId: String,
    val firstName: String,
    val surname: String,
    val accountKey: String,
    val saltHex: String,
    val passwordHashHex: String,
    val createdAtEpochMs: Long
)

@Entity(tableName = "active_local_session")
data class ActiveLocalSessionEntity(
    @PrimaryKey val slotId: Int = 1,
    val userId: String,
    val displayName: String
)

@Entity(
    tableName = "local_cart_items",
    indices = [Index(value = ["userId"])]
)
data class LocalCartItemEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val productId: String,
    val productName: String,
    val brand: String,
    val selectedColor: String,
    val selectedStorage: String,
    val selectedCarrier: String,
    val unitPrice: Double,
    val quantity: Long,
    val drawableKey: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

@Entity(
    tableName = "local_wishlist_items",
    primaryKeys = ["userId", "productId"]
)
data class LocalWishlistItemEntity(
    val userId: String,
    val productId: String,
    val productName: String,
    val brand: String,
    val basePrice: Double,
    val drawableKey: String,
    val createdAtEpochMs: Long
)

@Entity(
    tableName = "local_orders",
    indices = [Index(value = ["userId"])]
)
data class LocalOrderEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val orderNumber: String,
    val status: String,
    val itemsSummary: String,
    val itemCount: Long,
    val itemsJson: String,
    val subtotal: Double,
    val tradeInDiscount: Double,
    val welcomeDiscount: Double,
    val freeGift: String,
    val shippingCost: Double,
    val taxAmount: Double,
    val totalAmount: Double,
    val shippingName: String,
    val shippingAddress: String,
    val shippingCityZip: String,
    val contactPhone: String,
    val shippingMethod: String,
    val paymentMethod: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

@Entity(
    tableName = "local_trade_in_quotes",
    indices = [Index(value = ["userId"])]
)
data class LocalTradeInEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val deviceModel: String,
    val storage: String,
    val condition: String,
    val estimatedValue: Double,
    val applied: Boolean,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

@Entity(
    tableName = "local_inventory_items",
    indices = [Index(value = ["userId"])]
)
data class LocalInventoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val productId: String,
    val brand: String,
    val model: String,
    val price: Double,
    val storageCapacity: String,
    val stockCount: Long,
    val drawableKey: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

@Entity(tableName = "local_welcome_rewards")
data class LocalWelcomeRewardEntity(
    @PrimaryKey val userId: String,
    val title: String,
    val creditAmount: Double,
    val minOrderSubtotal: Double,
    val redeemed: Boolean,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

@Entity(
    tableName = "local_delivery_tracking",
    indices = [Index(value = ["userId"])]
)
data class LocalDeliveryTrackingEntity(
    @PrimaryKey val orderId: String,
    val userId: String,
    val orderNumber: String,
    val deliveryStage: String,
    val courierName: String,
    val courierVehicle: String,
    val trackingCode: String,
    val currentLocationLabel: String,
    val lastCheckpointNote: String,
    val courierLatitude: Double,
    val courierLongitude: Double,
    val originLatitude: Double,
    val originLongitude: Double,
    val destinationLatitude: Double,
    val destinationLongitude: Double,
    val destinationAddress: String,
    val etaMinutes: Long,
    val progressPercent: Long,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)
