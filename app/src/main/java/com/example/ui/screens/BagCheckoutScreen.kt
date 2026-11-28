package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.catalog.StoreCatalog
import com.example.data.model.CartItem
import com.example.data.model.ShippingMethod
import com.example.data.model.TradeInQuote
import com.example.data.model.UiState
import com.example.data.model.WelcomeReward
import com.example.location.DeliveryLocationHelper
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.QuantityStepper
import com.example.ui.components.formatUsd
import com.example.ui.components.productDrawableRes
import com.example.ui.theme.VoltMintStock
import com.example.viewmodel.CheckoutFormState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BagCheckoutScreen(
    cartState: UiState<List<CartItem>>,
    tradeInsState: UiState<List<TradeInQuote>>,
    welcomeRewardState: UiState<WelcomeReward?>,
    checkoutForm: CheckoutFormState,
    isLocatingAddress: Boolean,
    isSubmittingOrder: Boolean,
    lastPlacedOrderNumber: String?,
    onUpdateQuantity: (cartItemId: String, newQty: Long) -> Unit,
    onRemoveItem: (cartItemId: String) -> Unit,
    onUpdateForm: ((CheckoutFormState) -> CheckoutFormState) -> Unit,
    onApplyPromo: (String) -> Unit,
    onUseCurrentLocation: () -> Unit,
    onLocationPermissionDenied: () -> Unit,
    onPlaceOrder: () -> Unit,
    onDismissConfirmation: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToTracking: () -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToTradeIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fineGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            onUseCurrentLocation()
        } else {
            onLocationPermissionDenied()
        }
    }

    if (lastPlacedOrderNumber != null) {
        AlertDialog(
            onDismissRequest = onDismissConfirmation,
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = VoltMintStock,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = { Text("Order Confirmed!") },
            text = {
                Text(
                    "Order $lastPlacedOrderNumber has been placed with your free gift (${checkoutForm.selectedFreeGift}) and free insured shipping. Zero-Scam IMEI Protection is active."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissConfirmation()
                        onNavigateToTracking()
                    },
                    modifier = Modifier.testTag("track_placed_order_button")
                ) {
                    Text("Track Delivery")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        onDismissConfirmation()
                        onNavigateToOrders()
                    },
                    modifier = Modifier.testTag("view_placed_order_button")
                ) {
                    Text("View Orders")
                }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Shopping Bag",
                    style = MaterialTheme.typography.headlineMedium
                )
                Icon(
                    imageVector = Icons.Filled.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            when (cartState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStatePanel(
                            icon = Icons.Outlined.ShoppingBag,
                            title = "Could not load your bag",
                            subtitle = cartState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val items = cartState.data
                    if (items.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyStatePanel(
                                icon = Icons.Outlined.ShoppingBag,
                                title = "Your bag is empty",
                                subtitle = "Pick any phone worldwide — Apple, Samsung, Pixel, Xiaomi & more with $100 Welcome Bonus, free gift, and free shipping.",
                                action = {
                                    Button(
                                        onClick = onNavigateToExplore,
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("Browse Storefront")
                                    }
                                }
                            )
                        }
                    } else {
                        val subtotal = items.sumOf { it.unitPrice * it.quantity }
                        val welcomeReward = (welcomeRewardState as? UiState.Success)?.data
                        val canUseWelcome = welcomeReward != null &&
                            !welcomeReward.redeemed &&
                            subtotal >= welcomeReward.minOrderSubtotal
                        val maxWelcome = (subtotal - 1.0).coerceAtLeast(0.0)
                        val welcomeDiscount = if (canUseWelcome && checkoutForm.applyWelcomeBonus) {
                            (welcomeReward?.creditAmount ?: 100.0).coerceAtMost(maxWelcome).coerceIn(0.0, 100.0)
                        } else {
                            0.0
                        }

                        val activeTradeIn = (tradeInsState as? UiState.Success)?.data?.firstOrNull { it.applied }
                        val promoDiscount = if (checkoutForm.promoApplied && subtotal >= 400.0) 50.0 else 0.0
                        val maxOtherDiscount = (subtotal - welcomeDiscount - 1.0).coerceAtLeast(0.0)
                        val tradeInAndPromoCredit = ((activeTradeIn?.estimatedValue ?: 0.0) + promoDiscount)
                            .coerceAtMost(maxOtherDiscount)

                        val shippingCost = 0.0
                        val taxableBase = (subtotal - welcomeDiscount - tradeInAndPromoCredit).coerceAtLeast(0.0)
                        val taxAmount = (taxableBase * 0.0825 * 100.0).toLong() / 100.0
                        val total = (((taxableBase + shippingCost + taxAmount) * 100.0).toLong() / 100.0).coerceAtLeast(1.0)

                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(items, key = { it.id }) { item ->
                                CartItemRowCard(
                                    item = item,
                                    onDecrement = { onUpdateQuantity(item.id, item.quantity - 1L) },
                                    onIncrement = { onUpdateQuantity(item.id, item.quantity + 1L) },
                                    onRemove = { onRemoveItem(item.id) }
                                )
                            }

                            // Welcome Sign-Up Bonus Card
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (canUseWelcome && checkoutForm.applyWelcomeBonus) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (canUseWelcome) VoltMintStock.copy(alpha = 0.65f)
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CardGiftcard,
                                                contentDescription = null,
                                                tint = VoltMintStock
                                            )
                                            Column {
                                                Text(
                                                    text = "$100 Welcome Sign-Up Bonus",
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                val subtitleText = when {
                                                    welcomeReward == null -> "Activating your member bonus..."
                                                    welcomeReward.redeemed -> "Already redeemed on a previous order"
                                                    subtotal < welcomeReward.minOrderSubtotal ->
                                                        "Add ${formatUsd(welcomeReward.minOrderSubtotal - subtotal)} more to unlock -$100"
                                                    checkoutForm.applyWelcomeBonus ->
                                                        "-${formatUsd(welcomeDiscount)} instant new-member savings applied"
                                                    else -> "Tap toggle to apply -$100 on this order"
                                                }
                                                Text(
                                                    text = subtitleText,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (canUseWelcome && checkoutForm.applyWelcomeBonus) {
                                                        VoltMintStock
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                        }
                                        if (welcomeReward != null && !welcomeReward.redeemed) {
                                            Switch(
                                                checked = checkoutForm.applyWelcomeBonus,
                                                enabled = canUseWelcome,
                                                onCheckedChange = { checked ->
                                                    onUpdateForm { it.copy(applyWelcomeBonus = checked) }
                                                },
                                                modifier = Modifier.testTag("welcome_bonus_switch")
                                            )
                                        }
                                    }
                                }
                            }

                            // Pick Your Free Gift ($0)
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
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
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CardGiftcard,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "Choose Your Free Gift",
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                            }
                                            Surface(
                                                color = VoltMintStock.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = "$0.00 FREE",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = VoltMintStock,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            StoreCatalog.freeGifts.forEachIndexed { idx, gift ->
                                                FilterChip(
                                                    selected = checkoutForm.selectedFreeGift == gift,
                                                    onClick = {
                                                        onUpdateForm { it.copy(selectedFreeGift = gift) }
                                                    },
                                                    label = { Text(gift) },
                                                    modifier = Modifier.testTag("free_gift_chip_$idx")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Trade-In Credit Callout
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(onClick = onNavigateToTradeIn)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.SwapHoriz,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Column {
                                                Text(
                                                    text = if (activeTradeIn != null)
                                                        "Trade-In Active: ${activeTradeIn.deviceModel}"
                                                    else "Add Device Trade-In Credit",
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                Text(
                                                    text = if (activeTradeIn != null)
                                                        "-${formatUsd(activeTradeIn.estimatedValue)} instant savings applied"
                                                    else "Save up to $650 by quoting your old phone",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (activeTradeIn != null) VoltMintStock
                                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (activeTradeIn != null) "Change" else "Estimate",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            // Promo Code
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = checkoutForm.promoCode,
                                            onValueChange = { code ->
                                                onUpdateForm { it.copy(promoCode = code) }
                                            },
                                            label = { Text("Promo code (try VOLT50)") },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Filled.LocalOffer,
                                                    contentDescription = null
                                                )
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("promo_code_input")
                                        )
                                        Button(
                                            onClick = { onApplyPromo(checkoutForm.promoCode) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.height(52.dp)
                                        ) {
                                            Text("Apply")
                                        }
                                    }
                                }
                            }

                            // Free Delivery Tiers
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.LocalShipping,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "100% Free Insured Shipping",
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                            }
                                            Text(
                                                text = "FREE",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = VoltMintStock,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        ShippingMethod.entries.forEach { method ->
                                            val selected = checkoutForm.shippingMethod == method
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        onUpdateForm { it.copy(shippingMethod = method) }
                                                    }
                                                    .padding(vertical = 6.dp)
                                            ) {
                                                RadioButton(
                                                    selected = selected,
                                                    onClick = { onUpdateForm { it.copy(shippingMethod = method) } }
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(method.label, style = MaterialTheme.typography.titleSmall)
                                                    Text(
                                                        method.eta,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = "FREE",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = VoltMintStock
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Shipping Address (with Device Location Pin) & Payment Form
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "Delivery Location & Payment",
                                            style = MaterialTheme.typography.titleMedium
                                        )

                                        OutlinedButton(
                                            onClick = {
                                                if (DeliveryLocationHelper.hasLocationPermission(context)) {
                                                    onUseCurrentLocation()
                                                } else {
                                                    locationPermissionLauncher.launch(
                                                        arrayOf(
                                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                                        )
                                                    )
                                                }
                                            },
                                            enabled = !isLocatingAddress,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("use_current_location_button")
                                        ) {
                                            if (isLocatingAddress) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(18.dp),
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Detecting Delivery Location...")
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Filled.MyLocation,
                                                    contentDescription = "Use current location",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Use Current Location for Delivery")
                                            }
                                        }

                                        if (checkoutForm.locationPinLabel != null) {
                                            Surface(
                                                color = VoltMintStock.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "GPS Location Verified: ${checkoutForm.locationPinLabel}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = VoltMintStock,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                )
                                            }
                                        }

                                        OutlinedTextField(
                                            value = checkoutForm.shippingName,
                                            onValueChange = { v -> onUpdateForm { it.copy(shippingName = v) } },
                                            label = { Text("Recipient Full Name") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("shipping_name_input")
                                        )
                                        OutlinedTextField(
                                            value = checkoutForm.shippingAddress,
                                            onValueChange = { v -> onUpdateForm { it.copy(shippingAddress = v) } },
                                            label = { Text("Street Address & Apt") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("shipping_address_input")
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedTextField(
                                                value = checkoutForm.shippingCityZip,
                                                onValueChange = { v -> onUpdateForm { it.copy(shippingCityZip = v) } },
                                                label = { Text("City, State & ZIP") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("shipping_city_input")
                                            )
                                            OutlinedTextField(
                                                value = checkoutForm.contactPhone,
                                                onValueChange = { v -> onUpdateForm { it.copy(contactPhone = v) } },
                                                label = { Text("Phone") },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("shipping_phone_input")
                                            )
                                        }

                                        Text(
                                            text = "Payment Method",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf("Google Pay", "Visa •••• 4242", "24-Mo 0% APR").forEach { method ->
                                                FilterChip(
                                                    selected = checkoutForm.paymentMethod == method,
                                                    onClick = { onUpdateForm { it.copy(paymentMethod = method) } },
                                                    label = { Text(method) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Order Summary & Place Order CTA
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        SummaryLine("Subtotal", formatUsd(subtotal))
                                        if (welcomeDiscount > 0.0) {
                                            SummaryLine(
                                                "Welcome Sign-Up Bonus",
                                                "-${formatUsd(welcomeDiscount)}",
                                                valueColor = VoltMintStock
                                            )
                                        }
                                        if (tradeInAndPromoCredit > 0.0) {
                                            SummaryLine(
                                                "Trade-In & Promo",
                                                "-${formatUsd(tradeInAndPromoCredit)}",
                                                valueColor = VoltMintStock
                                            )
                                        }
                                        SummaryLine(
                                            "Free Gift (${checkoutForm.selectedFreeGift})",
                                            "FREE",
                                            valueColor = VoltMintStock
                                        )
                                        SummaryLine(
                                            "Shipping (${checkoutForm.shippingMethod.label})",
                                            "FREE",
                                            valueColor = VoltMintStock
                                        )
                                        SummaryLine("Estimated Tax (8.25%)", formatUsd(taxAmount))
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Total", style = MaterialTheme.typography.titleLarge)
                                            Text(
                                                text = formatUsd(total),
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.padding(top = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.VerifiedUser,
                                                contentDescription = null,
                                                tint = VoltMintStock,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Zero-Scam Buyer Protection: Verified IMEI • Free Returns",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))
                                        Button(
                                            onClick = onPlaceOrder,
                                            enabled = !isSubmittingOrder,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(54.dp)
                                                .testTag("place_order_button")
                                        ) {
                                            if (isSubmittingOrder) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(22.dp),
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    strokeWidth = 2.5.dp
                                                )
                                            } else {
                                                Text(
                                                    text = "Place Order • ${formatUsd(total)}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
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
        }
    }
}

@Composable
private fun CartItemRowCard(
    item: CartItem,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = productDrawableRes(item.drawableKey)),
                contentDescription = item.productName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.productName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("remove_cart_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Remove ${item.productName}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "${item.selectedColor} • ${item.selectedStorage} • ${item.selectedCarrier}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatUsd(item.unitPrice * item.quantity),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    QuantityStepper(
                        quantity = item.quantity,
                        onDecrement = onDecrement,
                        onIncrement = onIncrement,
                        itemId = item.id
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor
        )
    }
}
