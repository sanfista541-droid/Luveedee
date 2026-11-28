package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.InventoryItem
import com.example.data.model.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.formatUsd
import com.example.ui.theme.VoltAmberPromo
import com.example.ui.theme.VoltCoralAlert
import com.example.ui.theme.VoltMintStock

@Composable
fun InventoryScreen(
    inventoryState: UiState<List<InventoryItem>>,
    onCreateItem: (brand: String, model: String, priceText: String, storageCapacity: String, stockText: String) -> Unit,
    onUpdateItem: (id: String, brand: String, model: String, priceText: String, storageCapacity: String, stockText: String) -> Unit,
    onAdjustStock: (InventoryItem, delta: Long) -> Unit,
    onDeleteItem: (InventoryItem) -> Unit,
    onRestockDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<InventoryItem?>(null) }

    if (showDialog) {
        InventoryEditDialog(
            initialItem = editingItem,
            onDismiss = {
                showDialog = false
                editingItem = null
            },
            onSave = { brand, model, priceText, storage, stockText ->
                val target = editingItem
                if (target == null) {
                    onCreateItem(brand, model, priceText, storage, stockText)
                } else {
                    onUpdateItem(target.id, brand, model, priceText, storage, stockText)
                }
                showDialog = false
                editingItem = null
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
                .widthIn(max = 840.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Store Inventory",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Manage brand, model, price, storage & live stock",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingItem = null
                        showDialog = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_inventory_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add cellphone SKU",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add SKU")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (inventoryState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    EmptyStatePanel(
                        icon = Icons.Outlined.Inventory2,
                        title = "Unable to load inventory",
                        subtitle = inventoryState.message,
                        action = {
                            OutlinedButton(onClick = onRestockDefaults) {
                                Text("Retry Default Catalog")
                            }
                        }
                    )
                }
                is UiState.Success -> {
                    val items = inventoryState.data
                    val totalUnits = items.sumOf { it.stockCount }
                    val lowStockCount = items.count { it.stockCount in 1L..5L }
                    val totalValue = items.sumOf { it.price * it.stockCount }

                    val filtered = remember(items, searchQuery) {
                        val q = searchQuery.trim().lowercase()
                        if (q.isEmpty()) items
                        else items.filter {
                            it.brand.lowercase().contains(q) ||
                                it.model.lowercase().contains(q) ||
                                it.storageCapacity.lowercase().contains(q)
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    InventoryMetricCard(
                                        label = "SKUs",
                                        value = items.size.toString(),
                                        accent = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    InventoryMetricCard(
                                        label = "Total Units",
                                        value = totalUnits.toString(),
                                        accent = VoltMintStock,
                                        modifier = Modifier.weight(1f)
                                    )
                                    InventoryMetricCard(
                                        label = "Low Stock",
                                        value = lowStockCount.toString(),
                                        accent = if (lowStockCount > 0) VoltAmberPromo else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Inventory2,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "Stock Value: ${formatUsd(totalValue)}",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = onRestockDefaults,
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("restock_defaults_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Reset Stock", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Filter by brand, model, or storage...") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Search, contentDescription = "Filter inventory")
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(Icons.Filled.Clear, contentDescription = "Clear filter")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("inventory_search_input")
                                )
                            }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Outlined.Inventory2,
                                    title = if (items.isEmpty()) "No inventory SKUs" else "No matching SKUs",
                                    subtitle = if (items.isEmpty()) {
                                        "Add a cellphone SKU or restore the flagship lineup."
                                    } else {
                                        "Try adjusting your inventory search filter."
                                    },
                                    action = {
                                        Button(onClick = onRestockDefaults) {
                                            Text("Load Default Lineup")
                                        }
                                    }
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { item ->
                                InventorySkuCard(
                                    item = item,
                                    onDecrement = { onAdjustStock(item, -1L) },
                                    onIncrement = { onAdjustStock(item, 1L) },
                                    onEdit = {
                                        editingItem = item
                                        showDialog = true
                                    },
                                    onDelete = { onDeleteItem(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryMetricCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun InventorySkuCard(
    item: InventoryItem,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val stockColor = when {
        item.stockCount <= 0L -> VoltCoralAlert
        item.stockCount <= 5L -> VoltAmberPromo
        else -> VoltMintStock
    }
    val stockStatusLabel = when {
        item.stockCount <= 0L -> "OUT OF STOCK"
        item.stockCount <= 5L -> "LOW STOCK"
        else -> "IN STOCK"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("inventory_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = item.brand.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = item.storageCapacity,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = item.model,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = formatUsd(item.price),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = stockColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "$stockStatusLabel • ${item.stockCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = stockColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onDecrement,
                                enabled = item.stockCount > 0L,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("stock_minus_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = "Decrease stock",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onIncrement,
                                enabled = item.stockCount < 10000L,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("stock_plus_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Increase stock",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("edit_inventory_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit ${item.model}"
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_inventory_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete ${item.model}",
                            tint = VoltCoralAlert
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InventoryEditDialog(
    initialItem: InventoryItem?,
    onDismiss: () -> Unit,
    onSave: (brand: String, model: String, priceText: String, storageCapacity: String, stockText: String) -> Unit
) {
    var brand by remember(initialItem) { mutableStateOf(initialItem?.brand ?: "") }
    var model by remember(initialItem) { mutableStateOf(initialItem?.model ?: "") }
    var priceText by remember(initialItem) {
        mutableStateOf(
            if (initialItem != null) {
                if (initialItem.price % 1.0 == 0.0) initialItem.price.toInt().toString()
                else initialItem.price.toString()
            } else ""
        )
    }
    var storageCapacity by remember(initialItem) { mutableStateOf(initialItem?.storageCapacity ?: "256GB") }
    var stockText by remember(initialItem) {
        mutableStateOf(initialItem?.stockCount?.toString() ?: "10")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialItem == null) "Add Cellphone to Inventory" else "Edit Inventory SKU",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand (e.g., Apple, Samsung)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inv_brand_input")
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Model (e.g., iPhone 16 Pro)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inv_model_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Price ($)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("inv_price_input")
                    )
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it },
                        label = { Text("Stock Count") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("inv_stock_input")
                    )
                }
                OutlinedTextField(
                    value = storageCapacity,
                    onValueChange = { storageCapacity = it },
                    label = { Text("Storage Capacity") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inv_storage_input")
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("128GB", "256GB", "512GB", "1TB").forEach { tier ->
                        FilterChip(
                            selected = storageCapacity == tier,
                            onClick = { storageCapacity = tier },
                            label = { Text(tier) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(brand, model, priceText, storageCapacity, stockText) },
                modifier = Modifier.testTag("save_inventory_button")
            ) {
                Text(if (initialItem == null) "Add to Store" else "Save Changes")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
