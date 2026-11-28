package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ProductCategory(val label: String) {
    ALL("All"),
    PRO_FLAGSHIPS("Pro Flagships"),
    FOLDABLES("Foldables"),
    EVERYDAY("Value 5G"),
    ACCESSORIES("Audio & Power")
}

data class ColorOption(
    val name: String,
    val hex: Long
)

data class StorageOption(
    val label: String,
    val priceDelta: Double
)

data class DeviceSpecs(
    val display: String,
    val processor: String,
    val camera: String,
    val battery: String,
    val charging: String,
    val connectivity: String,
    val durability: String
)

data class StoreProduct(
    val id: String,
    val brand: String,
    val name: String,
    val tagline: String,
    val category: ProductCategory,
    val basePrice: Double,
    val originalPrice: Double? = null,
    val rating: Double,
    val reviewCount: Int,
    val inStockCount: Int,
    val featured: Boolean = false,
    val newArrival: Boolean = false,
    val drawableKey: String,
    val colorOptions: List<ColorOption>,
    val storageOptions: List<StorageOption>,
    val carrierOptions: List<String>,
    val specs: DeviceSpecs,
    val highlights: List<String>
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productName: String = "",
    val brand: String = "",
    val selectedColor: String = "",
    val selectedStorage: String = "",
    val selectedCarrier: String = "",
    val unitPrice: Double = 0.0,
    val quantity: Long = 1L,
    val drawableKey: String = "pro_max",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productName: String = "",
    val brand: String = "",
    val basePrice: Double = 0.0,
    val drawableKey: String = "pro_max",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderLineItem(
    val productId: String = "",
    val productName: String = "",
    val selectedColor: String = "",
    val selectedStorage: String = "",
    val selectedCarrier: String = "",
    val unitPrice: Double = 0.0,
    val quantity: Long = 1L
)

enum class OrderStatus(val label: String) {
    CONFIRMED("Confirmed"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: CONFIRMED
    }
}

enum class ShippingMethod(val label: String, val eta: String, val cost: Double) {
    EXPRESS("Free 2-Day Express", "Insured trackable delivery • 2 business days", 0.0),
    SAME_DAY("Free Same-Day Courier", "Live signature courier today by 8 PM", 0.0);

    companion object {
        fun fromRaw(raw: String): ShippingMethod =
            entries.firstOrNull { it.name == raw } ?: EXPRESS
    }
}

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val status: String = OrderStatus.CONFIRMED.name,
    val itemsSummary: String = "",
    val itemCount: Long = 1L,
    val items: List<OrderLineItem> = emptyList(),
    val subtotal: Double = 0.0,
    val tradeInDiscount: Double = 0.0,
    val welcomeDiscount: Double = 0.0,
    val freeGift: String = "",
    val shippingCost: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val shippingName: String = "",
    val shippingAddress: String = "",
    val shippingCityZip: String = "",
    val contactPhone: String = "",
    val shippingMethod: String = ShippingMethod.EXPRESS.name,
    val paymentMethod: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class TradeInCondition(val label: String, val multiplier: Double, val description: String) {
    MINT("Mint", 1.0, "Flawless screen & chassis, battery 85%+"),
    GOOD("Good", 0.78, "Light micro-wear, zero cracks, fully functional"),
    CRACKED("Cracked Screen", 0.45, "Powers on cleanly, glass crack or heavy wear");

    companion object {
        fun fromRaw(raw: String): TradeInCondition =
            entries.firstOrNull { it.name == raw } ?: GOOD
    }
}

@Keep
@IgnoreExtraProperties
data class TradeInQuote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceModel: String = "",
    val storage: String = "",
    val condition: String = TradeInCondition.GOOD.name,
    val estimatedValue: Double = 0.0,
    val applied: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InventoryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val brand: String = "",
    val model: String = "",
    val price: Double = 0.0,
    val storageCapacity: String = "256GB",
    val stockCount: Long = 0L,
    val drawableKey: String = "pro_max",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WelcomeReward(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "Welcome Sign-Up Bonus",
    val creditAmount: Double = 100.0,
    val minOrderSubtotal: Double = 300.0,
    val redeemed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class DeliveryStage(
    val label: String,
    val subtitle: String,
    val stepIndex: Int,
    val defaultProgress: Int
) {
    ORDER_CONFIRMED(
        label = "Order Confirmed",
        subtitle = "Verified payment & Zero-Scam IMEI allocation queued",
        stepIndex = 0,
        defaultProgress = 15
    ),
    PACKING_SEALED(
        label = "Sealed & IMEI Checked",
        subtitle = "Factory-sealed device + free gift packed at VoltMobile Hub",
        stepIndex = 1,
        defaultProgress = 38
    ),
    IN_TRANSIT(
        label = "In Transit",
        subtitle = "Insured priority dispatch en route to your local zone",
        stepIndex = 2,
        defaultProgress = 65
    ),
    OUT_FOR_DELIVERY(
        label = "Out for Delivery",
        subtitle = "Courier approaching your GPS drop-off location",
        stepIndex = 3,
        defaultProgress = 88
    ),
    DELIVERED(
        label = "Delivered",
        subtitle = "Handed off & signed at destination",
        stepIndex = 4,
        defaultProgress = 100
    ),
    CANCELLED(
        label = "Cancelled",
        subtitle = "Order cancelled before delivery completion",
        stepIndex = -1,
        defaultProgress = 0
    );

    companion object {
        fun fromRaw(raw: String): DeliveryStage =
            entries.firstOrNull { it.name == raw } ?: ORDER_CONFIRMED
    }
}

@Keep
@IgnoreExtraProperties
data class DeliveryTracking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderId: String = "",
    val orderNumber: String = "",
    val deliveryStage: String = DeliveryStage.ORDER_CONFIRMED.name,
    val courierName: String = "",
    val courierVehicle: String = "",
    val trackingCode: String = "",
    val currentLocationLabel: String = "",
    val lastCheckpointNote: String = "",
    val courierLatitude: Double = 30.2672,
    val courierLongitude: Double = -97.7431,
    val originLatitude: Double = 30.2672,
    val originLongitude: Double = -97.7431,
    val destinationLatitude: Double = 30.2849,
    val destinationLongitude: Double = -97.7341,
    val destinationAddress: String = "",
    val etaMinutes: Long = 120L,
    val progressPercent: Long = 15L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
