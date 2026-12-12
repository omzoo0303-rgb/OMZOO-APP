package com.example.ui.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MenuItem
import com.example.data.model.OrderStatus
import com.example.ui.components.CompactGoldenButton
import com.example.ui.theme.OmzooAmber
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
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun KitchenDashboardScreen(
    state: CrmUiState.Ready,
    onUpdateOrderStatus: (String, OrderStatus, Boolean?) -> Unit,
    onRestockMenu: (MenuItem) -> Unit,
    onTriggerKitchenEmergency: (triggeredBy: String, message: String, orderNumber: String) -> Unit,
    onResolveKitchenAlert: (String) -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showCustomAlertDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val pendingKotOrders = remember(state.hospitalityOrders) {
        state.hospitalityOrders
            .filter {
                val s = it.resolvedStatus()
                s == OrderStatus.NEW_KOT || s == OrderStatus.PREPARING
            }
            .sortedWith(
                compareByDescending<com.example.data.model.HospitalityOrder> { it.urgentOrder }
                    .thenBy { it.orderedEpochMs }
            )
    }

    val readyOrders = remember(state.hospitalityOrders) {
        state.hospitalityOrders.filter { it.resolvedStatus() == OrderStatus.READY }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(OmzooPureWhite)
    ) {
        // 1. BIG RED EMERGENCY / URGENT ORDER BUTTON
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.5.dp, OmzooRose)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.activeKitchenAlerts.isNotEmpty()) {
                        state.activeKitchenAlerts.forEach { alert ->
                            Surface(
                                color = OmzooRose.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, OmzooRose)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = OmzooRose)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "ACTIVE URGENT ALERT",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooRose
                                        )
                                        Text(
                                            text = alert.message + if (alert.orderNumber.isNotBlank()) " (${alert.orderNumber})" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextBlack
                                        )
                                    }
                                    TextButton(onClick = { onResolveKitchenAlert(alert.id) }) {
                                        Text("Clear", color = OmzooRose, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onTriggerKitchenEmergency(
                                "Kitchen Staff",
                                "URGENT: Kitchen Rush / Priority Order Assistance Needed!",
                                pendingKotOrders.firstOrNull()?.orderNumber ?: ""
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OmzooRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .testTag("kitchen_emergency_red_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Emergency Urgent Order Button",
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "URGENT / EMERGENCY RED BUTTON",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Tap immediately to alert Owner & Counter Staff",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showCustomAlertDialog = true },
                        border = BorderStroke(1.dp, OmzooRose),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Send Custom Urgent Order Note", color = OmzooRose, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // 2. Daily Hisab (Today Orders Count + Pending + Ready)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.2.dp, OmzooGoldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Kitchen Daily Hisab (${state.todayKey})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OmzooTextBlack
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KitchenMetricPill(
                            label = "Today Orders",
                            value = "${state.todayHospitalityOrders.size}",
                            highlightColor = OmzooGoldDeep,
                            modifier = Modifier.weight(1f)
                        )
                        KitchenMetricPill(
                            label = "Pending KOT",
                            value = "${pendingKotOrders.size}",
                            highlightColor = OmzooAmber,
                            modifier = Modifier.weight(1f)
                        )
                        KitchenMetricPill(
                            label = "Ready",
                            value = "${readyOrders.size}",
                            highlightColor = OmzooEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 3. Stock Alert (Low Stock Alert)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.lowStockItems.isNotEmpty()) OmzooRose.copy(alpha = 0.06f) else OmzooPureWhite
                ),
                border = BorderStroke(1.2.dp, if (state.lowStockItems.isNotEmpty()) OmzooRose else OmzooGoldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (state.lowStockItems.isNotEmpty()) Icons.Rounded.WarningAmber else Icons.Rounded.RestaurantMenu,
                            contentDescription = null,
                            tint = if (state.lowStockItems.isNotEmpty()) OmzooRose else OmzooGoldDeep
                        )
                        Text(
                            text = if (state.lowStockItems.isNotEmpty()) {
                                "Stock Alert (${state.lowStockItems.size} Low Items)"
                            } else {
                                "Stock Alert: All Ingredients Healthy"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (state.lowStockItems.isNotEmpty()) OmzooRose else OmzooTextBlack
                        )
                    }
                    if (state.lowStockItems.isNotEmpty()) {
                        state.lowStockItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.name} • ${item.stockQty} left (min ${item.lowStockThreshold})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OmzooTextBlack,
                                    modifier = Modifier.weight(1f)
                                )
                                CompactGoldenButton(
                                    text = "+10 Restock",
                                    onClick = { onRestockMenu(item) }
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "No low-stock dishes right now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )
                    }
                }
            }
        }

        // 4. KOT (Kitchen Order Tickets) + Live Order Timer
        item {
            Text(
                text = "KOT Queue (${pendingKotOrders.size} Active)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OmzooTextBlack
            )
        }

        if (pendingKotOrders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorderSubtle)
                ) {
                    Text(
                        text = "Kitchen KOT queue is clear! New orders from Owner or Waiter will appear here live with timers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OmzooTextDarkGrey,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(pendingKotOrders, key = { it.id }) { order ->
                val oStatus = order.resolvedStatus()
                val elapsedSec = if (order.orderedEpochMs > 0L) ((nowMs - order.orderedEpochMs).coerceAtLeast(0L) / 1000L) else 0L
                val timerText = String.format(Locale.US, "%02d:%02d", elapsedSec / 60L, elapsedSec % 60L)
                val isOverdue = elapsedSec >= 900L // 15+ min highlight

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.5.dp, if (order.urgentOrder || isOverdue) OmzooRose else OmzooGoldBorder)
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
                                color = if (isOverdue) OmzooRose.copy(alpha = 0.14f) else OmzooChampagneSoft,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isOverdue) OmzooRose else OmzooGoldBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "Order Timer",
                                        tint = if (isOverdue) OmzooRose else OmzooGoldDeep,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = timerText,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOverdue) OmzooRose else OmzooTextBlack
                                    )
                                }
                            }
                        }

                        Text(
                            text = "${order.resolvedOrderType().label} • ${order.tableOrRoom}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = OmzooGoldDeep
                        )

                        Surface(
                            color = OmzooSoftIvory,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                        ) {
                            Text(
                                text = order.itemsSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OmzooTextBlack,
                                modifier = Modifier.fillMaxWidth().padding(12.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (oStatus == OrderStatus.NEW_KOT) {
                                OutlinedButton(
                                    onClick = { onUpdateOrderStatus(order.id, OrderStatus.PREPARING, null) },
                                    border = BorderStroke(1.2.dp, OmzooGoldBorder),
                                    modifier = Modifier.testTag("kot_preparing_${order.id}")
                                ) {
                                    Text("Start Cooking", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            CompactGoldenButton(
                                text = "Mark Ready",
                                onClick = { onUpdateOrderStatus(order.id, OrderStatus.READY, null) },
                                icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.testTag("mark_kot_ready_${order.id}")
                            )
                            OutlinedButton(
                                onClick = { onUpdateOrderStatus(order.id, oStatus, !order.urgentOrder) },
                                border = BorderStroke(1.dp, OmzooRose)
                            ) {
                                Text(
                                    text = if (order.urgentOrder) "Clear Urgent" else "Flag Urgent",
                                    color = OmzooRose,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }

        if (readyOrders.isNotEmpty()) {
            item {
                Text(
                    text = "Ready for Pickup (${readyOrders.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OmzooEmerald
                )
            }
            items(readyOrders.take(6), key = { "ready_${it.id}" }) { order ->
                Surface(
                    color = OmzooEmerald.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, OmzooEmerald)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${order.orderNumber} • ${order.tableOrRoom}", fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                            Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                        }
                        Text("READY", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = OmzooEmerald)
                    }
                }
            }
        }
    }

    if (showCustomAlertDialog) {
        var note by remember { mutableStateOf("") }
        var orderNum by remember { mutableStateOf(pendingKotOrders.firstOrNull()?.orderNumber ?: "") }
        AlertDialog(
            onDismissRequest = { showCustomAlertDialog = false },
            containerColor = OmzooPureWhite,
            title = { Text("Send Kitchen Urgent Alert", color = OmzooRose, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = orderNum,
                        onValueChange = { orderNum = it },
                        label = { Text("Order # / Table (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Urgent Message *") },
                        placeholder = { Text("e.g. VIP Table waiting, need extra chef") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (note.isNotBlank()) {
                            onTriggerKitchenEmergency("Kitchen Staff", note.trim(), orderNum.trim())
                            showCustomAlertDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OmzooRose, contentColor = Color.White)
                ) {
                    Text("Send Red Alert")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomAlertDialog = false }) { Text("Cancel", color = OmzooTextDarkGrey) }
            }
        )
    }
}

@Composable
private fun KitchenMetricPill(
    label: String,
    value: String,
    highlightColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = OmzooSoftIvory,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, OmzooGoldBorderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = highlightColor)
            Text(label, style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
        }
    }
}
