package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.data.model.ProductCategory
import com.example.data.model.StoreProduct
import com.example.ui.components.formatUsd
import com.example.ui.components.productDrawableRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparePhonesScreen(
    leftProductId: String,
    rightProductId: String,
    onSelectDevices: (String, String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onBack: () -> Unit
) {
    val phones = remember {
        StoreCatalog.products.filter { it.category != ProductCategory.ACCESSORIES }
    }
    val left = StoreCatalog.findById(leftProductId) ?: phones.first()
    val right = StoreCatalog.findById(rightProductId) ?: phones.getOrElse(1) { phones.first() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Compare Smartphones", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("compare_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DeviceSelectorColumn(
                        product = left,
                        allPhones = phones,
                        onSelect = { onSelectDevices(it.id, right.id) },
                        onConfigure = { onOpenProduct(left.id) },
                        tagPrefix = "left",
                        modifier = Modifier.weight(1f)
                    )
                    DeviceSelectorColumn(
                        product = right,
                        allPhones = phones,
                        onSelect = { onSelectDevices(left.id, it.id) },
                        onConfigure = { onOpenProduct(right.id) },
                        tagPrefix = "right",
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        CompareSpecRow("Starting Price", formatUsd(left.basePrice), formatUsd(right.basePrice))
                        CompareSpecRow("Customer Rating", "${left.rating} ★ (${left.reviewCount})", "${right.rating} ★ (${right.reviewCount})")
                        CompareSpecRow("Display", left.specs.display, right.specs.display)
                        CompareSpecRow("Processor", left.specs.processor, right.specs.processor)
                        CompareSpecRow("Cameras", left.specs.camera, right.specs.camera)
                        CompareSpecRow("Battery", left.specs.battery, right.specs.battery)
                        CompareSpecRow("Charging", left.specs.charging, right.specs.charging)
                        CompareSpecRow("Connectivity", left.specs.connectivity, right.specs.connectivity)
                        CompareSpecRow("Durability", left.specs.durability, right.specs.durability, showDivider = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceSelectorColumn(
    product: StoreProduct,
    allPhones: List<StoreProduct>,
    onSelect: (StoreProduct) -> Unit,
    onConfigure: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { expanded = true }
                        .testTag("compare_dropdown_$tagPrefix")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = "Select device"
                        )
                    }
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    allPhones.forEach { phone ->
                        DropdownMenuItem(
                            text = { Text("${phone.brand} ${phone.name}") },
                            onClick = {
                                onSelect(phone)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Image(
                painter = painterResource(id = productDrawableRes(product.drawableKey)),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Text(
                text = formatUsd(product.basePrice),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Button(
                onClick = onConfigure,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Configure", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CompareSpecRow(
    label: String,
    leftValue: String,
    rightValue: String,
    showDivider: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = leftValue,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = rightValue,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
        if (showDivider) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        }
    }
}
