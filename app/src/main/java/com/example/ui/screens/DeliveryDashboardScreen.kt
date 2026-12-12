package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.HospitalityOrder
import com.example.data.model.HospitalityOrderType
import com.example.data.model.OrderStatus
import com.example.data.util.SecurityDateUtils
import com.example.ui.components.CompactGoldenButton
import com.example.ui.theme.OmzooAmber
import com.example.ui.theme.OmzooChampagneHeaderGradient
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooEmerald
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldBorderSubtle
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRose
import com.example.ui.theme.OmzooSoftIvory
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import com.example.ui.viewmodel.CrmUiState
import java.util.Locale

@Composable
fun DeliveryDashboardScreen(
    state: CrmUiState.Ready,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onSettleOrderBill: (HospitalityOrder) -> Unit,
    onShareDeliveryLocation: (HospitalityOrder) -> Unit,
    onLocationPermissionDenied: () -> Unit
) {
    val context = LocalContext.current
    var showOnlyActive by remember { mutableStateOf(true) }
    var pendingOrderForGps by remember { mutableStateOf<HospitalityOrder?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val target = pendingOrderForGps
        pendingOrderForGps = null
        if (target != null) {
            if (granted) onShareDeliveryLocation(target)
            else onLocationPermissionDenied()
        }
    }

    fun requestOrShareGps(order: HospitalityOrder) {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            onShareDeliveryLocation(order)
        } else {
            pendingOrderForGps = order
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val allDeliveryOrders = remember(state.hospitalityOrders) {
        state.hospitalityOrders.filter { it.resolvedOrderType() == HospitalityOrderType.DELIVERY }
    }
    val activeDeliveryOrders = remember(allDeliveryOrders) {
        allDeliveryOrders.filter {
            val s = it.resolvedStatus()
            (s != OrderStatus.DELIVERED && s != OrderStatus.PAID) || !it.paid
        }
    }
    val displayedOrders = if (showOnlyActive) activeDeliveryOrders else allDeliveryOrders

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(OmzooPureWhite)
    ) {
        // Delivery Header Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.4.dp, OmzooGoldBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(OmzooChampagneHeaderGradient)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.DeliveryDining, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(30.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "HOME DELIVERY TRACKER",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                            Text(
                                text = "${activeDeliveryOrders.size} Active Deliveries • ${allDeliveryOrders.count { it.resolvedStatus() == OrderStatus.DELIVERED || it.paid }} Completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = OmzooTextDarkGrey
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = showOnlyActive,
                            onClick = { showOnlyActive = true },
                            label = { Text("Active (${activeDeliveryOrders.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OmzooPureWhite,
                                selectedLabelColor = OmzooTextBlack
                            )
                        )
                        FilterChip(
                            selected = !showOnlyActive,
                            onClick = { showOnlyActive = false },
                            label = { Text("All Delivery (${allDeliveryOrders.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OmzooPureWhite,
                                selectedLabelColor = OmzooTextBlack
                            )
                        )
                    }
                }
            }
        }

        if (displayedOrders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorderSubtle)
                ) {
                    Text(
                        text = "No Home Delivery orders right now. Orders placed as 'Home Delivery' by Owner or Waiter will appear here live.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OmzooTextDarkGrey,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(displayedOrders, key = { it.id }) { order ->
                val oStatus = order.resolvedStatus()
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.3.dp, if (order.urgentOrder && !order.paid) OmzooRose else OmzooGoldBorder)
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = order.orderNumber,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                if (order.urgentOrder) {
                                    Surface(color = OmzooRose.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "URGENT",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooRose,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                color = when (oStatus) {
                                    OrderStatus.DELIVERED, OrderStatus.PAID -> OmzooEmerald.copy(alpha = 0.14f)
                                    OrderStatus.OUT_FOR_DELIVERY, OrderStatus.READY -> OmzooChampagneSoft
                                    else -> OmzooAmber.copy(alpha = 0.14f)
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = oStatus.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when (oStatus) {
                                        OrderStatus.DELIVERED, OrderStatus.PAID -> OmzooEmerald
                                        OrderStatus.OUT_FOR_DELIVERY, OrderStatus.READY -> OmzooGoldDeep
                                        else -> OmzooAmber
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Customer & Location Card
                        Surface(
                            color = OmzooSoftIvory,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = order.customerName.ifBlank { "Home Delivery Guest" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                if (order.customerPhone.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Phone, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(14.dp))
                                        Text(order.customerPhone, style = MaterialTheme.typography.bodySmall, color = OmzooGoldDeep, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Text(
                                    text = "Address: ${order.deliveryAddress.ifBlank { order.tableOrRoom }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextBlack
                                )
                                if (order.hasDeliveryCoords()) {
                                    Text(
                                        text = String.format(Locale.US, "Rider GPS: %.5f, %.5f", order.deliveryLat, order.deliveryLng),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OmzooEmerald,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Items: ${order.itemsSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Bill: ${SecurityDateUtils.formatInr(order.totalAmount)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                            Surface(
                                color = if (order.paid) OmzooEmerald.copy(alpha = 0.14f) else OmzooRose.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (order.paid) "PAID" else "COD / UNPAID",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (order.paid) OmzooEmerald else OmzooRose,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Map & GPS Actions
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val query = if (order.hasDeliveryCoords()) {
                                        String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f", order.deliveryLat, order.deliveryLng, order.deliveryLat, order.deliveryLng)
                                    } else {
                                        "geo:0,0?q=${Uri.encode(order.deliveryAddress.ifBlank { order.tableOrRoom })}"
                                    }
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(query))
                                    runCatching { context.startActivity(intent) }
                                },
                                border = BorderStroke(1.1.dp, OmzooGoldBorder),
                                modifier = Modifier.testTag("delivery_map_btn_${order.id}")
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Customer Location", color = OmzooTextBlack, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { requestOrShareGps(order) },
                                border = BorderStroke(1.1.dp, OmzooGoldBorder),
                                modifier = Modifier.testTag("delivery_gps_btn_${order.id}")
                            ) {
                                Icon(Icons.Rounded.GpsFixed, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Share My GPS", color = OmzooTextBlack, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Delivery Progression Actions
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (oStatus == OrderStatus.NEW_KOT || oStatus == OrderStatus.PREPARING || oStatus == OrderStatus.READY) {
                                CompactGoldenButton(
                                    text = "Out for Delivery",
                                    onClick = { onUpdateOrderStatus(order.id, OrderStatus.OUT_FOR_DELIVERY) },
                                    modifier = Modifier.testTag("delivery_pickup_btn_${order.id}")
                                )
                            }
                            if (oStatus == OrderStatus.OUT_FOR_DELIVERY || oStatus == OrderStatus.READY) {
                                CompactGoldenButton(
                                    text = "Mark Delivered",
                                    onClick = { onUpdateOrderStatus(order.id, OrderStatus.DELIVERED) },
                                    modifier = Modifier.testTag("delivery_complete_btn_${order.id}")
                                )
                            }
                            if (!order.paid) {
                                CompactGoldenButton(
                                    text = "Collect Cash / Paid",
                                    onClick = { onSettleOrderBill(order) },
                                    modifier = Modifier.testTag("delivery_paid_btn_${order.id}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
