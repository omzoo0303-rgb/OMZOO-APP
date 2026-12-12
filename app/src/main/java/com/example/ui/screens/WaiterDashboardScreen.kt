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
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingStatus
import com.example.data.model.BookingType
import com.example.data.model.HospitalityOrder
import com.example.data.model.HospitalityOrderType
import com.example.data.model.OrderStatus
import com.example.data.util.SecurityDateUtils
import com.example.ui.components.CompactGoldenButton
import com.example.ui.components.GoldenGradientButton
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
import kotlinx.coroutines.delay

@Composable
fun WaiterDashboardScreen(
    state: CrmUiState.Ready,
    onOpenTakeOrder: (HospitalityOrderType) -> Unit,
    onOpenBookRoom: (BookingType) -> Unit,
    onUpdateBookingStatus: (String, BookingStatus) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onSettleOrderBill: (HospitalityOrder) -> Unit,
    onSettleTableOrRoomOrders: (String, List<HospitalityOrder>) -> Unit,
    onResolveKitchenAlert: (String) -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }

    // Group unpaid orders by Table / Room for Table Wise Bill (Hisab)
    val unpaidGroupedByUnit = remember(state.hospitalityOrders) {
        state.hospitalityOrders
            .filter { !it.paid }
            .groupBy { it.tableOrRoom.ifBlank { it.resolvedOrderType().label } }
            .toList()
    }

    val liveOrders = remember(state.hospitalityOrders) {
        state.hospitalityOrders.filter { !it.paid || it.dateKey == state.todayKey }
    }

    val roomAndTableBookings = remember(state.hospitalityBookings) {
        state.hospitalityBookings.filter {
            val st = it.resolvedStatus()
            st != BookingStatus.REJECTED && st != BookingStatus.CHECKED_OUT
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(OmzooPureWhite)
    ) {
        // Active Kitchen Urgent Alerts visible on Counter too
        if (state.activeKitchenAlerts.isNotEmpty()) {
            items(state.activeKitchenAlerts, key = { it.id }) { alert ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooRose.copy(alpha = 0.1f)),
                    border = BorderStroke(1.5.dp, OmzooRose)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = OmzooRose)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "KITCHEN URGENT • ${alert.triggeredBy}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OmzooRose
                            )
                            Text(
                                text = alert.message + if (alert.orderNumber.isNotBlank()) " (${alert.orderNumber})" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = OmzooTextBlack
                            )
                        }
                        Button(
                            onClick = { onResolveKitchenAlert(alert.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = OmzooRose, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Acknowledge", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Waiter / Counter Hero POS & Hotel Actions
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.PointOfSale, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WAITER & COUNTER POS",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                            Text(
                                text = "${unpaidGroupedByUnit.size} Open Table/Room Bills • ${liveOrders.count { !it.paid }} Active Orders",
                                style = MaterialTheme.typography.bodySmall,
                                color = OmzooTextDarkGrey
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldenGradientButton(
                            text = "Take Order / Bill",
                            onClick = { onOpenTakeOrder(HospitalityOrderType.DINE_IN) },
                            icon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.weight(1f).testTag("waiter_take_order_btn")
                        )
                        OutlinedButton(
                            onClick = { onOpenTakeOrder(HospitalityOrderType.DELIVERY) },
                            border = BorderStroke(1.2.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("waiter_delivery_order_btn")
                        ) {
                            Icon(Icons.Rounded.DeliveryDining, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Delivery", color = OmzooTextBlack, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenBookRoom(BookingType.ROOM) },
                            border = BorderStroke(1.2.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(42.dp).testTag("waiter_book_room_btn")
                        ) {
                            Icon(Icons.Rounded.Hotel, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Hotel Book Room", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onOpenBookRoom(BookingType.TABLE) },
                            border = BorderStroke(1.2.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(42.dp).testTag("waiter_book_table_btn")
                        ) {
                            Icon(Icons.Rounded.TableRestaurant, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Book Table", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
            }
        }

        // 1. Table / Room Hisab (Table Wise Bill)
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
                        text = "Table / Room Hisab (${unpaidGroupedByUnit.size} Open)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OmzooTextBlack
                    )
                    if (unpaidGroupedByUnit.isEmpty()) {
                        Text(
                            text = "No open Table or Room bills right now. Tap 'Take Order / Bill' to start an order.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )
                    } else {
                        unpaidGroupedByUnit.forEach { (unitLabel, unitOrders) ->
                            val totalDue = unitOrders.sumOf { it.totalAmount }
                            val totalDiscount = unitOrders.sumOf { it.discountAmount }
                            Surface(
                                color = OmzooSoftIvory,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.1.dp, OmzooGoldBorder)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = unitLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = OmzooTextBlack
                                            )
                                            Text(
                                                text = "${unitOrders.size} ticket(s) • ${unitOrders.joinToString(", ") { it.orderNumber }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OmzooGoldDeep
                                            )
                                        }
                                        Text(
                                            text = SecurityDateUtils.formatInr(totalDue),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooEmerald
                                        )
                                    }

                                    Text(
                                        text = unitOrders.joinToString(" | ") { it.itemsSummary },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OmzooTextDarkGrey,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (totalDiscount > 0) "Discount saved: ${SecurityDateUtils.formatInr(totalDiscount)}" else "Ready to settle",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OmzooTextDarkGrey
                                        )
                                        CompactGoldenButton(
                                            text = "Settle Bill",
                                            onClick = { onSettleTableOrRoomOrders(unitLabel, unitOrders) },
                                            modifier = Modifier.testTag("settle_unit_bill_${unitLabel.replace(" ", "_").lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Hotel Extra: Room Check-In / Check-Out & Table Bookings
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hotel Check-In / Check-Out (${roomAndTableBookings.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                            Text(
                                text = "Room Bookings & Active Guest Check-In / Check-Out",
                                style = MaterialTheme.typography.labelSmall,
                                color = OmzooTextDarkGrey
                            )
                        }
                        CompactGoldenButton(
                            text = "+ Room",
                            onClick = { onOpenBookRoom(BookingType.ROOM) }
                        )
                    }

                    if (roomAndTableBookings.isEmpty()) {
                        Text(
                            text = "No active room or table bookings right now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )
                    } else {
                        roomAndTableBookings.forEach { booking ->
                            val bStatus = booking.resolvedStatus()
                            val isRoom = booking.resolvedType() == BookingType.ROOM
                            Surface(
                                color = OmzooSoftIvory,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${booking.unitLabel} • ${booking.customerName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = OmzooTextBlack
                                            )
                                            Text(
                                                text = "${booking.resolvedType().label} • ${booking.bookingTime}" +
                                                    if (isRoom) " • ${SecurityDateUtils.formatInr(booking.roomTariff)}" else "",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OmzooTextDarkGrey
                                            )
                                        }
                                        Surface(
                                            color = when (bStatus) {
                                                BookingStatus.CHECKED_IN, BookingStatus.ACCEPTED -> OmzooEmerald.copy(alpha = 0.14f)
                                                BookingStatus.PENDING -> OmzooAmber.copy(alpha = 0.14f)
                                                else -> OmzooChampagneSoft
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = bStatus.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = when (bStatus) {
                                                    BookingStatus.CHECKED_IN, BookingStatus.ACCEPTED -> OmzooEmerald
                                                    BookingStatus.PENDING -> OmzooAmber
                                                    else -> OmzooGoldDeep
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (bStatus == BookingStatus.PENDING) {
                                            CompactGoldenButton(
                                                text = "Accept",
                                                onClick = { onUpdateBookingStatus(booking.id, BookingStatus.ACCEPTED) }
                                            )
                                        }
                                        if (bStatus == BookingStatus.PENDING || bStatus == BookingStatus.ACCEPTED) {
                                            CompactGoldenButton(
                                                text = "Check-In",
                                                onClick = { onUpdateBookingStatus(booking.id, BookingStatus.CHECKED_IN) },
                                                modifier = Modifier.testTag("waiter_checkin_${booking.id}")
                                            )
                                        }
                                        if (bStatus == BookingStatus.CHECKED_IN) {
                                            OutlinedButton(
                                                onClick = { onUpdateBookingStatus(booking.id, BookingStatus.CHECKED_OUT) },
                                                border = BorderStroke(1.2.dp, OmzooGoldBorder),
                                                modifier = Modifier.testTag("waiter_checkout_${booking.id}")
                                            ) {
                                                Text("Check-Out", color = OmzooTextBlack, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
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

        // 3. Live Order Tracking
        item {
            Text(
                text = "Live Order Tracking (${liveOrders.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OmzooTextBlack
            )
        }

        if (liveOrders.isEmpty()) {
            item {
                Text(
                    text = "No live orders yet. Take an order to track kitchen & delivery status.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OmzooTextDarkGrey
                )
            }
        } else {
            items(liveOrders, key = { it.id }) { order ->
                LiveOrderTrackingCard(
                    order = order,
                    nowMs = nowMs,
                    onUpdateStatus = { status -> onUpdateOrderStatus(order.id, status) },
                    onSettleBill = { onSettleOrderBill(order) }
                )
            }
        }
    }
}
