package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.data.catalog.StoreCatalog
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.ShippingMethod
import com.example.data.model.StoreProduct
import com.example.data.model.UiState
import com.example.data.model.WelcomeReward
import com.example.data.model.WishlistItem
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.formatUsd
import com.example.ui.components.productDrawableRes
import com.example.ui.theme.VoltCoralAlert
import com.example.ui.theme.VoltMintStock
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun OrdersAccountScreen(
    userName: String?,
    userEmail: String?,
    ordersState: UiState<List<Order>>,
    wishlistState: UiState<List<WishlistItem>>,
    welcomeRewardState: UiState<WelcomeReward?>,
    onCancelOrder: (String) -> Unit,
    onTrackOrder: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onRemoveWishlist: (StoreProduct) -> Unit,
    onSignOut: () -> Unit,
    onBrowseStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Account Header Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        val initial = (userName?.firstOrNull() ?: userEmail?.firstOrNull() ?: 'V').uppercaseChar()
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initial.toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = userName?.takeIf { it.isNotBlank() } ?: "VoltMobile Member",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = userEmail?.takeIf { it.isNotBlank() } ?: "VoltMobile Member Account",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign Out")
                    }
                }
            }

            val reward = (welcomeRewardState as? UiState.Success)?.data
            if (reward != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (!reward.redeemed) VoltMintStock.copy(alpha = 0.12f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (!reward.redeemed) VoltMintStock.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = null,
                            tint = if (!reward.redeemed) VoltMintStock else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (!reward.redeemed)
                                "$100 Welcome Sign-Up Bonus Active • Applies to $300+ orders"
                            else "$100 Welcome Sign-Up Bonus Redeemed",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (!reward.redeemed) VoltMintStock else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null) },
                    modifier = Modifier.testTag("tab_orders")
                ) {
                    Text("Orders")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                    modifier = Modifier.testTag("tab_wishlist")
                ) {
                    Text("Saved Wishlist")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab == 0) {
                when (ordersState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is UiState.Error -> {
                        EmptyStatePanel(
                            icon = Icons.Outlined.LocalShipping,
                            title = "Could not load orders",
                            subtitle = ordersState.message
                        )
                    }
                    is UiState.Success -> {
                        if (ordersState.data.isEmpty()) {
                            EmptyStatePanel(
                                icon = Icons.Outlined.LocalShipping,
                                title = "No orders placed yet",
                                subtitle = "Once you place an order, live tracking and receipts appear here.",
                                action = {
                                    Button(onClick = onBrowseStore, shape = RoundedCornerShape(14.dp)) {
                                        Text("Explore Phones")
                                    }
                                }
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(ordersState.data, key = { it.id }) { order ->
                                    OrderHistoryCard(
                                        order = order,
                                        onTrackOrder = { onTrackOrder(order.id) },
                                        onCancelOrder = { onCancelOrder(order.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                when (wishlistState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is UiState.Error -> {
                        EmptyStatePanel(
                            icon = Icons.Outlined.FavoriteBorder,
                            title = "Could not load wishlist",
                            subtitle = wishlistState.message
                        )
                    }
                    is UiState.Success -> {
                        if (wishlistState.data.isEmpty()) {
                            EmptyStatePanel(
                                icon = Icons.Outlined.FavoriteBorder,
                                title = "No saved devices",
                                subtitle = "Tap the heart icon on any smartphone or accessory to compare and buy later.",
                                action = {
                                    Button(onClick = onBrowseStore, shape = RoundedCornerShape(14.dp)) {
                                        Text("Browse Catalog")
                                    }
                                }
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(wishlistState.data, key = { it.productId }) { item ->
                                    WishlistRowCard(
                                        item = item,
                                        onOpen = { onOpenProduct(item.productId) },
                                        onRemove = {
                                            StoreCatalog.findById(item.productId)?.let(onRemoveWishlist)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryCard(
    order: Order,
    onTrackOrder: () -> Unit,
    onCancelOrder: () -> Unit
) {
    val status = OrderStatus.fromRaw(order.status)
    val shipping = ShippingMethod.fromRaw(order.shippingMethod)
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.US) }
    val displayTs = order.updatedAt ?: order.createdAt ?: Timestamp.now()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Order ${order.orderNumber}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = dateFormat.format(displayTs.toDate()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val pillColor = if (status == OrderStatus.CONFIRMED) VoltMintStock else VoltCoralAlert
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = pillColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = status.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = pillColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            order.items.forEach { line ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${line.quantity}x ${line.productName}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "${line.selectedColor} • ${line.selectedStorage} • ${line.selectedCarrier}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatUsd(line.unitPrice * line.quantity),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            if (order.freeGift.isNotBlank()) {
                Text(
                    text = "Free Gift Included: ${order.freeGift} ($0.00)",
                    style = MaterialTheme.typography.labelMedium,
                    color = VoltMintStock
                )
            }
            if (order.welcomeDiscount > 0.0) {
                Text(
                    text = "Welcome Sign-Up Bonus Applied: -${formatUsd(order.welcomeDiscount)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = VoltMintStock
                )
            }

            Text(
                text = "${shipping.label} (FREE) • Ship to ${order.shippingName}, ${order.shippingAddress}, ${order.shippingCityZip}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Paid (${order.paymentMethod})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatUsd(order.totalAmount),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onTrackOrder,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("track_order_${order.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalShipping,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Track")
                    }

                    if (status == OrderStatus.CONFIRMED) {
                        OutlinedButton(
                            onClick = onCancelOrder,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("cancel_order_${order.id}")
                        ) {
                            Text("Cancel", color = VoltCoralAlert)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WishlistRowCard(
    item: WishlistItem,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = productDrawableRes(item.drawableKey)),
                contentDescription = item.productName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.brand.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.productName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "From ${formatUsd(item.basePrice)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Remove from wishlist"
                )
            }
        }
    }
}
