package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DeliveryStage
import com.example.data.model.DeliveryTracking
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.ShippingMethod
import com.example.data.model.UiState
import com.example.location.DeliveryLocationHelper
import com.example.ui.components.EmptyStatePanel
import com.example.ui.theme.VoltCoralAlert
import com.example.ui.theme.VoltCyanAccent
import com.example.ui.theme.VoltElectricBlue
import com.example.ui.theme.VoltMintStock
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun DeliveryTrackingScreen(
    ordersState: UiState<List<Order>>,
    deliveriesState: UiState<List<DeliveryTracking>>,
    selectedOrderId: String?,
    isCloudGoogle: Boolean,
    isUpdatingPin: Boolean,
    onSelectOrder: (String) -> Unit,
    onEnsureTrackingForOrder: (Order) -> Unit,
    onUpdateDropOffPin: (orderId: String) -> Unit,
    onLocationPermissionDenied: () -> Unit,
    onConnectGoogleSync: () -> Unit,
    onOpenOrders: () -> Unit,
    onBrowseStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val orders = (ordersState as? UiState.Success)?.data ?: emptyList()
    val deliveries = (deliveriesState as? UiState.Success)?.data ?: emptyList()

    val selectedOrder = remember(orders, selectedOrderId) {
        orders.firstOrNull { it.id == selectedOrderId }
            ?: orders.firstOrNull { OrderStatus.fromRaw(it.status) == OrderStatus.CONFIRMED }
            ?: orders.firstOrNull()
    }
    val activeTracking = remember(deliveries, selectedOrder) {
        selectedOrder?.let { ord ->
            deliveries.firstOrNull { it.orderId == ord.id || it.id == ord.id }
        }
    }

    LaunchedEffect(selectedOrder?.id, activeTracking?.orderId) {
        val ord = selectedOrder
        if (ord != null && activeTracking == null && OrderStatus.fromRaw(ord.status) == OrderStatus.CONFIRMED) {
            onEnsureTrackingForOrder(ord)
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fineGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            selectedOrder?.id?.let(onUpdateDropOffPin)
        } else {
            onLocationPermissionDenied()
        }
    }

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

            // Top Stream Status Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Delivery Tracking",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = if (isCloudGoogle) {
                            "Streaming real-time courier location via Firestore"
                        } else {
                            "Tracking placed orders on this device"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCloudGoogle) VoltMintStock.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (isCloudGoogle) VoltMintStock.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isCloudGoogle) Icons.Filled.Sensors else Icons.Filled.CloudSync,
                            contentDescription = null,
                            tint = if (isCloudGoogle) VoltMintStock else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isCloudGoogle) "FIRESTORE LIVE" else "LOCAL TRACKING",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isCloudGoogle) VoltMintStock else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (!isCloudGoogle) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sync Real-Time Location via Firestore",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Connect a Google account to stream live courier GPS updates from Firestore across devices.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onConnectGoogleSync,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("connect_google_tracking_button")
                        ) {
                            Text("Connect")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                ordersState is UiState.Loading || deliveriesState is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                ordersState is UiState.Error -> {
                    EmptyStatePanel(
                        icon = Icons.Outlined.LocalShipping,
                        title = "Unable to load orders",
                        subtitle = ordersState.message
                    )
                }

                deliveriesState is UiState.Error -> {
                    EmptyStatePanel(
                        icon = Icons.Outlined.LocalShipping,
                        title = "Tracking stream interrupted",
                        subtitle = deliveriesState.message
                    )
                }

                orders.isEmpty() -> {
                    EmptyStatePanel(
                        icon = Icons.Outlined.LocalShipping,
                        title = "No active deliveries yet",
                        subtitle = "Place an order from the store and watch real-time courier location and checkpoints here.",
                        action = {
                            Button(
                                onClick = onBrowseStore,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("tracking_browse_store_button")
                            ) {
                                Text("Browse Smartphones")
                            }
                        }
                    )
                }

                selectedOrder != null -> {
                    if (orders.size > 1) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(orders, key = { it.id }) { order ->
                                val isSelected = order.id == selectedOrder.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectOrder(order.id) },
                                    label = { Text(order.orderNumber) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.LocalShipping,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("track_order_chip_${order.id}")
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    val tracking = activeTracking ?: buildFallbackViewModelTracking(selectedOrder)
                    val stage = if (OrderStatus.fromRaw(selectedOrder.status) == OrderStatus.CANCELLED) {
                        DeliveryStage.CANCELLED
                    } else {
                        DeliveryStage.fromRaw(tracking.deliveryStage)
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            LiveRouteMapCard(
                                tracking = tracking,
                                stage = stage,
                                isCloudGoogle = isCloudGoogle
                            )
                        }

                        item {
                            DeliveryStageTimelineCard(
                                order = selectedOrder,
                                tracking = tracking,
                                stage = stage
                            )
                        }

                        item {
                            TelemetryDetailsCard(
                                order = selectedOrder,
                                tracking = tracking,
                                stage = stage,
                                isUpdatingPin = isUpdatingPin,
                                onUpdatePinClick = {
                                    if (DeliveryLocationHelper.hasLocationPermission(context)) {
                                        onUpdateDropOffPin(selectedOrder.id)
                                    } else {
                                        locationLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                onOpenOrders = onOpenOrders
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveRouteMapCard(
    tracking: DeliveryTracking,
    stage: DeliveryStage,
    isCloudGoogle: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "courierPulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseRadius"
    )

    val distanceKm = remember(
        tracking.courierLatitude,
        tracking.courierLongitude,
        tracking.destinationLatitude,
        tracking.destinationLongitude
    ) {
        haversineKm(
            tracking.courierLatitude,
            tracking.courierLongitude,
            tracking.destinationLatitude,
            tracking.destinationLongitude
        )
    }
    val distanceMi = distanceKm * 0.621371

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0A1221),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_tracking_map_card")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF09111E), Color(0xFF0F1D36))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle coordinate gridlines
                    val gridColor = Color(0xFF1E3A5F).copy(alpha = 0.35f)
                    val cols = 6
                    val rows = 4
                    for (c in 1 until cols) {
                        val x = w * c / cols
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    }
                    for (r in 1 until rows) {
                        val y = h * r / rows
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    }

                    // Normalize origin, courier, and destination onto canvas bounds with padding
                    val lats = listOf(tracking.originLatitude, tracking.courierLatitude, tracking.destinationLatitude)
                    val lngs = listOf(tracking.originLongitude, tracking.courierLongitude, tracking.destinationLongitude)
                    val minLat = lats.min()
                    val maxLat = lats.max()
                    val minLng = lngs.min()
                    val maxLng = lngs.max()
                    val latSpan = (maxLat - minLat).coerceAtLeast(0.01)
                    val lngSpan = (maxLng - minLng).coerceAtLeast(0.01)

                    fun project(lat: Double, lng: Double): Offset {
                        val padX = w * 0.14f
                        val padY = h * 0.24f
                        val nx = ((lng - minLng) / lngSpan).toFloat().coerceIn(0f, 1f)
                        val ny = (1f - ((lat - minLat) / latSpan).toFloat()).coerceIn(0f, 1f)
                        return Offset(
                            x = padX + nx * (w - padX * 2f),
                            y = padY + ny * (h - padY * 2f)
                        )
                    }

                    val originPt = project(tracking.originLatitude, tracking.originLongitude)
                    val courierPt = project(tracking.courierLatitude, tracking.courierLongitude)
                    val destPt = project(tracking.destinationLatitude, tracking.destinationLongitude)

                    // Remaining route dashed line (courier -> destination)
                    drawLine(
                        color = Color(0xFF38BDF8).copy(alpha = 0.5f),
                        start = courierPt,
                        end = destPt,
                        strokeWidth = 5f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                    )

                    // Completed route solid glow (origin -> courier)
                    if (stage != DeliveryStage.CANCELLED) {
                        drawLine(
                            color = VoltMintStock,
                            start = originPt,
                            end = courierPt,
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Origin Hub marker
                    drawCircle(color = Color(0xFF64748B), radius = 10f, center = originPt)
                    drawCircle(color = Color.White, radius = 4f, center = originPt)

                    // Destination Drop-Off marker
                    drawCircle(color = VoltElectricBlue.copy(alpha = 0.35f), radius = 20f, center = destPt)
                    drawCircle(color = VoltElectricBlue, radius = 11f, center = destPt)
                    drawCircle(color = Color.White, radius = 4.5f, center = destPt)

                    // Live Courier Marker with pulse
                    val courierColor = if (stage == DeliveryStage.CANCELLED) VoltCoralAlert else VoltMintStock
                    drawCircle(
                        color = courierColor.copy(alpha = 0.28f),
                        radius = pulseRadius,
                        center = courierPt
                    )
                    drawCircle(color = courierColor, radius = 12f, center = courierPt)
                    drawCircle(color = Color.White, radius = 5f, center = courierPt)
                }

                // Top-left live telemetry badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color(0xFF334155)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (stage == DeliveryStage.CANCELLED) VoltCoralAlert else VoltMintStock)
                        )
                        Text(
                            text = if (isCloudGoogle) "LIVE FIRESTORE GPS" else "ORDER ROUTE MAP",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Top-right remaining distance pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color(0xFF334155)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f km (%.1f mi) away", distanceKm, distanceMi),
                        style = MaterialTheme.typography.labelSmall,
                        color = VoltCyanAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                // Bottom coordinates legend bar
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, Color(0xFF1E293B)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "COURIER LIVE COORDINATES",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%.5f, %.5f",
                                    tracking.courierLatitude,
                                    tracking.courierLongitude
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = VoltMintStock
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "EST. ARRIVAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = formatEta(tracking.etaMinutes, stage),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliveryStageTimelineCard(
    order: Order,
    tracking: DeliveryTracking,
    stage: DeliveryStage
) {
    val activeStages = listOf(
        DeliveryStage.ORDER_CONFIRMED,
        DeliveryStage.PACKING_SEALED,
        DeliveryStage.IN_TRANSIT,
        DeliveryStage.OUT_FOR_DELIVERY,
        DeliveryStage.DELIVERED
    )
    val stageColor = if (stage == DeliveryStage.CANCELLED) VoltCoralAlert else VoltMintStock
    val progressFraction = (tracking.progressPercent.toFloat() / 100f).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${order.orderNumber} • ${tracking.trackingCode}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = order.itemsSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = stageColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = stage.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = stageColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (stage != DeliveryStage.CANCELLED) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    color = VoltMintStock,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            activeStages.forEach { step ->
                val isCompleted = stage != DeliveryStage.CANCELLED && stage.stepIndex > step.stepIndex
                val isCurrent = stage == step
                val dotColor = when {
                    stage == DeliveryStage.CANCELLED -> VoltCoralAlert.copy(alpha = 0.45f)
                    isCompleted || isCurrent -> VoltMintStock
                    else -> MaterialTheme.colorScheme.outline
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "${step.label} completed",
                                tint = VoltMintStock,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(if (isCurrent) 14.dp else 10.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isCurrent || isCompleted) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Text(
                            text = step.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryDetailsCard(
    order: Order,
    tracking: DeliveryTracking,
    stage: DeliveryStage,
    isUpdatingPin: Boolean,
    onUpdatePinClick: () -> Unit,
    onOpenOrders: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.US) }
    val updatedTs = tracking.updatedAt ?: order.updatedAt ?: Timestamp.now()
    val shippingMethod = ShippingMethod.fromRaw(order.shippingMethod)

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
            Text(
                text = "Live Courier & Location Telemetry",
                style = MaterialTheme.typography.titleMedium
            )

            TelemetryRow(
                icon = Icons.Filled.GpsFixed,
                label = "Current Courier Location",
                value = tracking.currentLocationLabel
            )
            TelemetryRow(
                icon = Icons.Filled.LocalShipping,
                label = "Carrier & Unit",
                value = "${tracking.courierName} • ${tracking.courierVehicle} (${shippingMethod.label})"
            )
            TelemetryRow(
                icon = Icons.Filled.VerifiedUser,
                label = "Latest Checkpoint",
                value = "${tracking.lastCheckpointNote} (${dateFormat.format(updatedTs.toDate())})"
            )
            TelemetryRow(
                icon = Icons.Filled.LocationOn,
                label = "Drop-Off Destination",
                value = "${tracking.destinationAddress} • ${
                    String.format(Locale.US, "%.4f, %.4f", tracking.destinationLatitude, tracking.destinationLongitude)
                }"
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onUpdatePinClick,
                    enabled = !isUpdatingPin && stage != DeliveryStage.CANCELLED && stage != DeliveryStage.DELIVERED,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("update_dropoff_gps_button")
                ) {
                    if (isUpdatingPin) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pin My GPS")
                    }
                }

                OutlinedButton(
                    onClick = onOpenOrders,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tracking_open_orders_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ReceiptLong,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Receipt")
                }
            }
        }
    }
}

@Composable
private fun TelemetryRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun formatEta(etaMinutes: Long, stage: DeliveryStage): String {
    return when {
        stage == DeliveryStage.CANCELLED -> "Cancelled"
        stage == DeliveryStage.DELIVERED || etaMinutes <= 0L -> "Delivered"
        etaMinutes < 60L -> "~$etaMinutes min"
        else -> {
            val hrs = etaMinutes / 60L
            val mins = etaMinutes % 60L
            if (mins == 0L) "~$hrs hr" else "~${hrs}h ${mins}m"
        }
    }
}

private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return earthRadiusKm * c
}

private fun buildFallbackViewModelTracking(order: Order): DeliveryTracking {
    val isCancelled = OrderStatus.fromRaw(order.status) == OrderStatus.CANCELLED
    val shipping = ShippingMethod.fromRaw(order.shippingMethod)
    val stage = if (isCancelled) DeliveryStage.CANCELLED else DeliveryStage.ORDER_CONFIRMED
    return DeliveryTracking(
        id = order.id,
        userId = order.userId,
        orderId = order.id,
        orderNumber = order.orderNumber,
        deliveryStage = stage.name,
        courierName = if (shipping == ShippingMethod.SAME_DAY) {
            "VoltExpress Same-Day Courier"
        } else {
            "VoltPriority 2-Day Air & Ground"
        },
        courierVehicle = if (shipping == ShippingMethod.SAME_DAY) "EV Van #VM-14" else "Priority Sprinter #VM-208",
        trackingCode = "VOLT-${order.orderNumber.removePrefix("VM-")}",
        currentLocationLabel = "VoltMobile Regional Fulfillment Hub",
        lastCheckpointNote = if (isCancelled) {
            "Order cancelled before dispatch."
        } else {
            "Initializing live tracking record..."
        },
        destinationAddress = "${order.shippingAddress}, ${order.shippingCityZip}".trim(),
        etaMinutes = if (isCancelled) 0L else if (shipping == ShippingMethod.SAME_DAY) 135L else 1440L,
        progressPercent = stage.defaultProgress.toLong(),
        updatedAt = order.updatedAt ?: order.createdAt
    )
}
