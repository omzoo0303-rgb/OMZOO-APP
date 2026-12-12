package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Loyalty
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingStatus
import com.example.data.model.BookingType
import com.example.data.model.HospitalityCustomer
import com.example.data.model.HospitalityOrder
import com.example.data.model.HospitalityStaff
import com.example.data.model.MenuItem
import com.example.data.model.OrderStatus
import com.example.data.util.SecurityDateUtils
import com.example.ui.components.CompactGoldenButton
import com.example.ui.components.FoodThumbImage
import com.example.ui.components.GoldenGradientButton
import com.example.ui.theme.OmzooAmber
import com.example.ui.theme.OmzooChampagneHeaderGradient
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooEmerald
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldBorderSubtle
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooGoldGradient
import com.example.ui.theme.OmzooGoldHighlightGradient
import com.example.ui.theme.OmzooGoldPrimary
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRose
import com.example.ui.theme.OmzooSoftIvory
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import com.example.ui.viewmodel.CrmUiState
import com.example.ui.viewmodel.HospitalityOwnerTab
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun HospitalityOwnerScreen(
    state: CrmUiState.Ready,
    activeTab: HospitalityOwnerTab,
    onSelectTab: (HospitalityOwnerTab) -> Unit,
    onOpenAddEditMenu: (MenuItem?) -> Unit,
    onOpenCreateOffer: (MenuItem?) -> Unit,
    onRestockMenu: (MenuItem) -> Unit,
    onToggleMenuAvailability: (MenuItem) -> Unit,
    onDeleteMenuItem: (String) -> Unit,
    onOpenAddBooking: (BookingType) -> Unit,
    onUpdateBookingStatus: (String, BookingStatus) -> Unit,
    onDeleteBooking: (String) -> Unit,
    onOpenTakeOrder: () -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onSettleOrderBill: (HospitalityOrder) -> Unit,
    onOpenAddStaff: () -> Unit,
    onToggleStaffOnDuty: (HospitalityStaff) -> Unit,
    onDeleteStaff: (String) -> Unit,
    onOpenLoyaltyDialog: (HospitalityCustomer?) -> Unit,
    onOpenFeedbackDialog: () -> Unit,
    onResolveKitchenAlert: (String) -> Unit,
    onDownloadHisabPdf: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OmzooPureWhite)
    ) {
        // Horizontal Tab Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(OmzooPureWhite)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HospitalityOwnerTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Surface(
                    color = if (selected) OmzooGoldPrimary else OmzooPureWhite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.1.dp, if (selected) OmzooGoldDeep else OmzooGoldBorderSubtle),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("hosp_owner_tab_${tab.name.lowercase()}")
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = OmzooTextBlack,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        when (activeTab) {
            HospitalityOwnerTab.OVERVIEW -> HospitalityOverviewTab(
                state = state,
                onSelectTab = onSelectTab,
                onOpenAddEditMenu = onOpenAddEditMenu,
                onOpenAddBooking = onOpenAddBooking,
                onUpdateBookingStatus = onUpdateBookingStatus,
                onRestockMenu = onRestockMenu,
                onResolveKitchenAlert = onResolveKitchenAlert,
                onDownloadHisabPdf = onDownloadHisabPdf
            )

            HospitalityOwnerTab.MENU_OFFERS -> HospitalityMenuOffersTab(
                state = state,
                onOpenAddEditMenu = onOpenAddEditMenu,
                onOpenCreateOffer = onOpenCreateOffer,
                onRestockMenu = onRestockMenu,
                onToggleMenuAvailability = onToggleMenuAvailability,
                onDeleteMenuItem = onDeleteMenuItem
            )

            HospitalityOwnerTab.BOOKINGS_ROOMS -> HospitalityBookingsRoomsTab(
                state = state,
                onOpenAddBooking = onOpenAddBooking,
                onUpdateBookingStatus = onUpdateBookingStatus,
                onDeleteBooking = onDeleteBooking
            )

            HospitalityOwnerTab.ORDERS_HISAB -> HospitalityOrdersHisabTab(
                state = state,
                onOpenTakeOrder = onOpenTakeOrder,
                onUpdateOrderStatus = onUpdateOrderStatus,
                onSettleOrderBill = onSettleOrderBill,
                onDownloadHisabPdf = onDownloadHisabPdf
            )

            HospitalityOwnerTab.STAFF_LOYALTY -> HospitalityStaffLoyaltyTab(
                state = state,
                onOpenAddStaff = onOpenAddStaff,
                onToggleStaffOnDuty = onToggleStaffOnDuty,
                onDeleteStaff = onDeleteStaff,
                onOpenLoyaltyDialog = onOpenLoyaltyDialog,
                onOpenFeedbackDialog = onOpenFeedbackDialog
            )
        }
    }
}

@Composable
private fun HospitalityOverviewTab(
    state: CrmUiState.Ready,
    onSelectTab: (HospitalityOwnerTab) -> Unit,
    onOpenAddEditMenu: (MenuItem?) -> Unit,
    onOpenAddBooking: (BookingType) -> Unit,
    onUpdateBookingStatus: (String, BookingStatus) -> Unit,
    onRestockMenu: (MenuItem) -> Unit,
    onResolveKitchenAlert: (String) -> Unit,
    onDownloadHisabPdf: () -> Unit
) {
    val pendingBookings = state.hospitalityBookings.filter { it.resolvedStatus() == BookingStatus.PENDING }
    val activeRooms = state.hospitalityBookings.filter {
        it.resolvedType() == BookingType.ROOM &&
            (it.resolvedStatus() == BookingStatus.ACCEPTED || it.resolvedStatus() == BookingStatus.CHECKED_IN)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Active Kitchen Red Button Emergency Alerts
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
                                text = "KITCHEN URGENT ALERT • ${alert.triggeredBy}",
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
                            Text("Resolve", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Low Stock Red Alert Banner
        if (state.lowStockItems.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooRose.copy(alpha = 0.08f)),
                    border = BorderStroke(1.5.dp, OmzooRose)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = OmzooRose)
                            Text(
                                text = "STOCK ALERT: ${state.lowStockItems.size} Low Stock Item(s)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OmzooRose
                            )
                        }
                        state.lowStockItems.take(3).forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.name}: ${item.stockQty} left (min ${item.lowStockThreshold})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextBlack,
                                    modifier = Modifier.weight(1f)
                                )
                                CompactGoldenButton(text = "+10 Restock", onClick = { onRestockMenu(item) })
                            }
                        }
                    }
                }
            }
        }

        // Royal White + Gold Hero Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.3.dp, OmzooGoldBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(OmzooChampagneHeaderGradient)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "CAFE & HOTEL COMMAND • ${state.profile.businessName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OmzooTextBlack
                    )
                    Text(
                        text = "Today: ${state.todayKey} • ${state.menuItems.size} Menu Items • ${state.hospitalityOrders.count { !it.paid }} Active Orders",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldenGradientButton(
                            text = "+ Menu Item",
                            onClick = { onOpenAddEditMenu(null) },
                            modifier = Modifier.weight(1f).testTag("hosp_quick_add_menu_btn")
                        )
                        OutlinedButton(
                            onClick = { onOpenAddBooking(BookingType.ROOM) },
                            border = BorderStroke(1.3.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("hosp_quick_book_room_btn")
                        ) {
                            Icon(Icons.Rounded.Hotel, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Book Room", color = OmzooTextBlack, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onDownloadHisabPdf,
                            border = BorderStroke(1.3.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Daily Hisab PDF", tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // 4 KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HospKpiTile(
                        title = "Today Sale",
                        value = SecurityDateUtils.formatInr(state.todayTotalSale),
                        subtitle = "${state.todayHospitalityOrders.size} orders today",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        highlight = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(HospitalityOwnerTab.ORDERS_HISAB) }
                    )
                    HospKpiTile(
                        title = "Today Profit",
                        value = SecurityDateUtils.formatInr(state.todayTotalProfit),
                        subtitle = "Net from menu cost",
                        icon = Icons.Rounded.TrendingUp,
                        highlight = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(HospitalityOwnerTab.ORDERS_HISAB) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HospKpiTile(
                        title = "Stock Alert",
                        value = "${state.lowStockItems.size}",
                        subtitle = "${state.menuItems.count { it.discountPercent > 0 }} live offers",
                        icon = Icons.Rounded.RestaurantMenu,
                        highlight = false,
                        alertHighlight = state.lowStockItems.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(HospitalityOwnerTab.MENU_OFFERS) }
                    )
                    HospKpiTile(
                        title = "Rating & Loyalty",
                        value = if (state.averageRating > 0) String.format(Locale.US, "%.1f ★", state.averageRating) else "0.0 ★",
                        subtitle = "${state.hospitalityCustomers.size} loyalty • ${state.hospitalityFeedback.size} reviews",
                        icon = Icons.Rounded.Star,
                        highlight = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(HospitalityOwnerTab.STAFF_LOYALTY) }
                    )
                }
            }
        }

        // Pending Table Bookings Quick Accept/Reject
        if (pendingBookings.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Table Bookings (${pendingBookings.size} Pending)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                        pendingBookings.take(4).forEach { b ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${b.customerName} • ${b.unitLabel}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                    Text("${b.guestCount} guests • ${b.bookingTime}", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                                }
                                CompactGoldenButton(text = "Accept", onClick = { onUpdateBookingStatus(b.id, BookingStatus.ACCEPTED) })
                                OutlinedButton(
                                    onClick = { onUpdateBookingStatus(b.id, BookingStatus.REJECTED) },
                                    border = BorderStroke(1.dp, OmzooRose),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("Reject", color = OmzooRose, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Hotel Extra Quick Room Check-In / Check-Out
        if (activeRooms.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Hotel Rooms (${activeRooms.size} Active)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                        activeRooms.take(4).forEach { room ->
                            val rStatus = room.resolvedStatus()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${room.unitLabel} • ${room.customerName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                    Text("${room.bookingTime} • ${SecurityDateUtils.formatInr(room.roomTariff)}", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                                }
                                if (rStatus == BookingStatus.ACCEPTED) {
                                    CompactGoldenButton(text = "Check-In", onClick = { onUpdateBookingStatus(room.id, BookingStatus.CHECKED_IN) })
                                } else {
                                    OutlinedButton(
                                        onClick = { onUpdateBookingStatus(room.id, BookingStatus.CHECKED_OUT) },
                                        border = BorderStroke(1.dp, OmzooGoldBorder),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("Check-Out", color = OmzooTextBlack, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun HospitalityMenuOffersTab(
    state: CrmUiState.Ready,
    onOpenAddEditMenu: (MenuItem?) -> Unit,
    onOpenCreateOffer: (MenuItem?) -> Unit,
    onRestockMenu: (MenuItem) -> Unit,
    onToggleMenuAvailability: (MenuItem) -> Unit,
    onDeleteMenuItem: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var onlyLowStock by remember { mutableStateOf(false) }

    val filtered = remember(state.menuItems, query, onlyLowStock) {
        state.menuItems.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.name.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true)
            val matchesStock = !onlyLowStock || item.hasLowStock()
            matchesQuery && matchesStock
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Digital Menu (${filtered.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                Text("Dishes, Photos, Offers & Stock Alerts", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { onOpenCreateOffer(null) },
                    border = BorderStroke(1.dp, OmzooGoldBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("create_offer_btn")
                ) {
                    Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Offer", color = OmzooTextBlack, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                CompactGoldenButton(
                    text = "Add Dish",
                    onClick = { onOpenAddEditMenu(null) },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(15.dp)) },
                    modifier = Modifier.testTag("add_menu_item_btn")
                )
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search dish or category...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !onlyLowStock,
                onClick = { onlyLowStock = false },
                label = { Text("All (${state.menuItems.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OmzooChampagneSoft, selectedLabelColor = OmzooTextBlack)
            )
            FilterChip(
                selected = onlyLowStock,
                onClick = { onlyLowStock = !onlyLowStock },
                label = { Text("Low Stock Alerts (${state.lowStockItems.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = OmzooRose.copy(alpha = 0.14f),
                    selectedLabelColor = OmzooRose
                )
            )
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No menu items found. Tap 'Add Dish' to build your Digital Menu.", color = OmzooTextDarkGrey)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    val isLow = item.hasLowStock()
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                        border = BorderStroke(1.2.dp, if (isLow) OmzooRose else OmzooGoldBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FoodThumbImage(photoBase64 = item.photoBase64, name = item.name, size = 56.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                        if (isLow) {
                                            Surface(color = OmzooRose.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                                                Text("LOW STOCK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = OmzooRose, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                    }
                                    Text("${item.category} • Stock: ${item.stockQty} (alert <= ${item.lowStockThreshold})", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(SecurityDateUtils.formatInr(item.effectivePrice()), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooEmerald)
                                        if (item.discountPercent > 0.0) {
                                            Text(
                                                text = SecurityDateUtils.formatInr(item.price),
                                                style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                                color = OmzooTextDarkGrey
                                            )
                                            Surface(color = OmzooChampagneSoft, shape = RoundedCornerShape(6.dp)) {
                                                Text(
                                                    text = "${item.discountPercent.toInt()}% OFF ${item.offerTitle}".trim(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = OmzooGoldDeep,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                IconButton(onClick = { onOpenAddEditMenu(item) }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit Dish", tint = OmzooGoldDeep)
                                }
                                IconButton(onClick = { onDeleteMenuItem(item.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Dish", tint = OmzooRose)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CompactGoldenButton(text = "+10 Stock", onClick = { onRestockMenu(item) })
                                OutlinedButton(
                                    onClick = { onOpenCreateOffer(item) },
                                    border = BorderStroke(1.dp, OmzooGoldBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("Set Offer", color = OmzooTextBlack, style = MaterialTheme.typography.labelSmall)
                                }
                                FilterChip(
                                    selected = item.itemAvailable,
                                    onClick = { onToggleMenuAvailability(item) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OmzooEmerald.copy(alpha = 0.14f),
                                        selectedLabelColor = OmzooEmerald
                                    ),
                                    label = { Text(if (item.itemAvailable) "Available" else "Hidden", style = MaterialTheme.typography.labelSmall) }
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
private fun HospitalityBookingsRoomsTab(
    state: CrmUiState.Ready,
    onOpenAddBooking: (BookingType) -> Unit,
    onUpdateBookingStatus: (String, BookingStatus) -> Unit,
    onDeleteBooking: (String) -> Unit
) {
    var filterType by remember { mutableStateOf<BookingType?>(null) }
    val filtered = remember(state.hospitalityBookings, filterType) {
        if (filterType == null) state.hospitalityBookings
        else state.hospitalityBookings.filter { it.resolvedType() == filterType }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bookings & Hotel Rooms", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                    Text("Accept/Reject Tables • Room Check-In / Check-Out", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoldenGradientButton(
                    text = "+ Book Table",
                    onClick = { onOpenAddBooking(BookingType.TABLE) },
                    icon = { Icon(Icons.Rounded.TableRestaurant, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.weight(1f).testTag("add_table_booking_btn")
                )
                OutlinedButton(
                    onClick = { onOpenAddBooking(BookingType.ROOM) },
                    border = BorderStroke(1.3.dp, OmzooGoldBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(44.dp).testTag("add_room_booking_btn")
                ) {
                    Icon(Icons.Rounded.Hotel, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("+ Book Room", color = OmzooTextBlack, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filterType == null,
                    onClick = { filterType = null },
                    label = { Text("All (${state.hospitalityBookings.size})") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OmzooChampagneSoft, selectedLabelColor = OmzooTextBlack)
                )
                BookingType.entries.forEach { t ->
                    FilterChip(
                        selected = filterType == t,
                        onClick = { filterType = if (filterType == t) null else t },
                        label = { Text(t.label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OmzooChampagneSoft, selectedLabelColor = OmzooTextBlack)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Text("No bookings yet. Tap '+ Book Table' or '+ Book Room' above.", color = OmzooTextDarkGrey)
            }
        } else {
            items(filtered, key = { it.id }) { booking ->
                val bStatus = booking.resolvedStatus()
                val isRoom = booking.resolvedType() == BookingType.ROOM
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${booking.unitLabel} • ${booking.customerName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                Text(
                                    text = "${booking.resolvedType().label} • ${booking.guestCount} guests • ${booking.customerPhone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                                Text(
                                    text = "Time: ${booking.bookingTime}" + if (isRoom) " • Tariff ${SecurityDateUtils.formatInr(booking.roomTariff)}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OmzooGoldDeep
                                )
                            }
                            Surface(
                                color = when (bStatus) {
                                    BookingStatus.ACCEPTED, BookingStatus.CHECKED_IN -> OmzooEmerald.copy(alpha = 0.14f)
                                    BookingStatus.REJECTED -> OmzooRose.copy(alpha = 0.14f)
                                    BookingStatus.PENDING -> OmzooAmber.copy(alpha = 0.14f)
                                    BookingStatus.CHECKED_OUT -> OmzooChampagneSoft
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = bStatus.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when (bStatus) {
                                        BookingStatus.ACCEPTED, BookingStatus.CHECKED_IN -> OmzooEmerald
                                        BookingStatus.REJECTED -> OmzooRose
                                        BookingStatus.PENDING -> OmzooAmber
                                        BookingStatus.CHECKED_OUT -> OmzooGoldDeep
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (booking.notes.isNotBlank()) {
                            Text(booking.notes, style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (bStatus == BookingStatus.PENDING) {
                                CompactGoldenButton(text = "Accept", onClick = { onUpdateBookingStatus(booking.id, BookingStatus.ACCEPTED) })
                                OutlinedButton(
                                    onClick = { onUpdateBookingStatus(booking.id, BookingStatus.REJECTED) },
                                    border = BorderStroke(1.dp, OmzooRose)
                                ) {
                                    Text("Reject", color = OmzooRose, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (bStatus == BookingStatus.ACCEPTED || (isRoom && bStatus == BookingStatus.PENDING)) {
                                CompactGoldenButton(
                                    text = "Check-In",
                                    onClick = { onUpdateBookingStatus(booking.id, BookingStatus.CHECKED_IN) },
                                    modifier = Modifier.testTag("checkin_btn_${booking.id}")
                                )
                            }
                            if (bStatus == BookingStatus.CHECKED_IN) {
                                OutlinedButton(
                                    onClick = { onUpdateBookingStatus(booking.id, BookingStatus.CHECKED_OUT) },
                                    border = BorderStroke(1.2.dp, OmzooGoldBorder),
                                    modifier = Modifier.testTag("checkout_btn_${booking.id}")
                                ) {
                                    Text("Check-Out", color = OmzooTextBlack, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(onClick = { onDeleteBooking(booking.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Booking", tint = OmzooRose)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HospitalityOrdersHisabTab(
    state: CrmUiState.Ready,
    onOpenTakeOrder: () -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onSettleOrderBill: (HospitalityOrder) -> Unit,
    onDownloadHisabPdf: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Daily Hisab & Profit Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.3.dp, OmzooGoldBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Daily Hisab (${state.todayKey})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                            Text("${state.todayHospitalityOrders.size} orders today • ${state.hospitalityOrders.count { !it.paid }} unpaid", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
                        }
                        OutlinedButton(
                            onClick = onDownloadHisabPdf,
                            border = BorderStroke(1.2.dp, OmzooGoldBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", color = OmzooTextBlack, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = OmzooChampagneSoft,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OmzooGoldBorderSubtle),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Today Total Sale", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
                                Text(SecurityDateUtils.formatInr(state.todayTotalSale), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                            }
                        }
                        Surface(
                            color = OmzooEmerald.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OmzooEmerald),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Estimated Profit", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
                                Text(SecurityDateUtils.formatInr(state.todayTotalProfit), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OmzooEmerald)
                            }
                        }
                    }
                    GoldenGradientButton(
                        text = "+ Take Order / Make Bill",
                        onClick = onOpenTakeOrder,
                        icon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("owner_take_order_btn")
                    )
                }
            }
        }

        item {
            Text("Live Order Tracking (${state.hospitalityOrders.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
        }

        if (state.hospitalityOrders.isEmpty()) {
            item {
                Text("No orders placed yet. Take an order from Owner or Waiter dashboard.", color = OmzooTextDarkGrey)
            }
        } else {
            items(state.hospitalityOrders, key = { it.id }) { order ->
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

@Composable
private fun HospitalityStaffLoyaltyTab(
    state: CrmUiState.Ready,
    onOpenAddStaff: () -> Unit,
    onToggleStaffOnDuty: (HospitalityStaff) -> Unit,
    onDeleteStaff: (String) -> Unit,
    onOpenLoyaltyDialog: (HospitalityCustomer?) -> Unit,
    onOpenFeedbackDialog: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Staff Management
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.2.dp, OmzooGoldBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Staff Management (${state.hospitalityStaff.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                            Text("Waiter, Kitchen & Delivery Staff", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
                        }
                        CompactGoldenButton(
                            text = "Add Staff",
                            onClick = onOpenAddStaff,
                            modifier = Modifier.testTag("add_hosp_staff_btn")
                        )
                    }
                    if (state.hospitalityStaff.isEmpty()) {
                        Text("No staff added yet.", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                    } else {
                        state.hospitalityStaff.forEach { st ->
                            Surface(
                                color = OmzooSoftIvory,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(st.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                        Text("${st.resolvedStaffRole().label} • ${st.resolvedShift().label} • ${st.phone}", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
                                        Text("Salary: ${SecurityDateUtils.formatInr(st.salaryMonthly)}/mo", style = MaterialTheme.typography.labelSmall, color = OmzooGoldDeep)
                                    }
                                    FilterChip(
                                        selected = st.onDuty,
                                        onClick = { onToggleStaffOnDuty(st) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = OmzooEmerald.copy(alpha = 0.14f),
                                            selectedLabelColor = OmzooEmerald
                                        ),
                                        label = { Text(if (st.onDuty) "On Duty" else "Off", style = MaterialTheme.typography.labelSmall) }
                                    )
                                    IconButton(onClick = { onDeleteStaff(st.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete staff", tint = OmzooRose)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Loyalty Points
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.2.dp, OmzooGoldBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Loyalty, contentDescription = null, tint = OmzooGoldDeep)
                            Text("Customer Loyalty (${state.hospitalityCustomers.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                        }
                        CompactGoldenButton(text = "+ Loyalty", onClick = { onOpenLoyaltyDialog(null) })
                    }
                    if (state.hospitalityCustomers.isEmpty()) {
                        Text("Loyalty points auto-credit on settled bills with customer phone, or add manually.", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                    } else {
                        state.hospitalityCustomers.forEach { cust ->
                            Surface(
                                color = OmzooSoftIvory,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, OmzooGoldBorderSubtle),
                                modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { onOpenLoyaltyDialog(cust) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${cust.name} • ${cust.phone}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                        Text("${cust.visitsCount} visit(s) • Spent ${SecurityDateUtils.formatInr(cust.totalSpent)}", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
                                    }
                                    Surface(color = OmzooChampagneSoft, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, OmzooGoldBorder)) {
                                        Text("${cust.loyaltyPoints} pts", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = OmzooGoldDeep, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Rating + Feedback
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.2.dp, OmzooGoldBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ratings & Feedback (${String.format(Locale.US, "%.1f", state.averageRating)} ★)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                            Text("${state.hospitalityFeedback.size} customer reviews", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
                        }
                        CompactGoldenButton(text = "+ Feedback", onClick = onOpenFeedbackDialog)
                    }
                    if (state.hospitalityFeedback.isEmpty()) {
                        Text("No customer reviews recorded yet.", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                    } else {
                        state.hospitalityFeedback.forEach { fb ->
                            Surface(
                                color = OmzooSoftIvory,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(fb.customerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                        Text("${"★".repeat(fb.rating.toInt().coerceIn(1, 5))} (${fb.rating}/5)", style = MaterialTheme.typography.labelMedium, color = OmzooGoldDeep, fontWeight = FontWeight.Bold)
                                    }
                                    Text(fb.comment, style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                                    if (fb.orderOrUnit.isNotBlank()) {
                                        Text("Ref: ${fb.orderOrUnit}", style = MaterialTheme.typography.labelSmall, color = OmzooGoldDeep)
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
fun LiveOrderTrackingCard(
    order: HospitalityOrder,
    nowMs: Long,
    onUpdateStatus: (OrderStatus) -> Unit,
    onSettleBill: () -> Unit
) {
    val oStatus = order.resolvedStatus()
    val elapsedSec = if (order.orderedEpochMs > 0L) ((nowMs - order.orderedEpochMs).coerceAtLeast(0L) / 1000L) else 0L
    val mins = elapsedSec / 60L
    val secs = elapsedSec % 60L
    val timerText = String.format(Locale.US, "%02d:%02d", mins, secs)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.2.dp, if (order.urgentOrder && !order.paid) OmzooRose else OmzooGoldBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(order.orderNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                    if (order.urgentOrder) {
                        Surface(color = OmzooRose.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                            Text("URGENT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = OmzooRose, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!order.paid && oStatus != OrderStatus.PAID) {
                        Surface(color = OmzooChampagneSoft, shape = RoundedCornerShape(6.dp)) {
                            Text("⏱ $timerText", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = OmzooGoldDeep, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    Surface(
                        color = if (order.paid) OmzooEmerald.copy(alpha = 0.14f) else OmzooAmber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = oStatus.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (order.paid) OmzooEmerald else OmzooAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = "${order.resolvedOrderType().label} • ${order.tableOrRoom}" + if (order.customerName.isNotBlank()) " • ${order.customerName}" else "",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = OmzooGoldDeep
            )
            Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = OmzooTextBlack)
            if (order.deliveryAddress.isNotBlank()) {
                Text("Address: ${order.deliveryAddress}", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total: ${SecurityDateUtils.formatInr(order.totalAmount)}" + if (order.discountAmount > 0) " (Saved ${SecurityDateUtils.formatInr(order.discountAmount)})" else "",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OmzooTextBlack
                )
                Text(
                    text = if (order.paid) "PAID" else "UNPAID",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (order.paid) OmzooEmerald else OmzooRose
                )
            }

            if (!order.paid) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (oStatus == OrderStatus.NEW_KOT) {
                        OutlinedButton(onClick = { onUpdateStatus(OrderStatus.PREPARING) }, border = BorderStroke(1.dp, OmzooGoldBorder)) {
                            Text("Preparing", color = OmzooTextBlack, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (oStatus == OrderStatus.NEW_KOT || oStatus == OrderStatus.PREPARING) {
                        CompactGoldenButton(text = "Mark Ready", onClick = { onUpdateStatus(OrderStatus.READY) })
                    }
                    if (oStatus == OrderStatus.READY) {
                        CompactGoldenButton(text = "Delivered", onClick = { onUpdateStatus(OrderStatus.DELIVERED) })
                    }
                    CompactGoldenButton(text = "Settle & Pay", onClick = onSettleBill)
                }
            }
        }
    }
}

@Composable
private fun HospKpiTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    highlight: Boolean,
    alertHighlight: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.2.dp, if (alertHighlight) OmzooRose else OmzooGoldBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (highlight) OmzooGoldHighlightGradient else BrushForWhiteCard)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = OmzooTextDarkGrey)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .then(
                            if (alertHighlight) Modifier.background(OmzooRose.copy(alpha = 0.14f))
                            else Modifier.background(OmzooGoldGradient)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = if (alertHighlight) OmzooRose else OmzooTextBlack, modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (alertHighlight) OmzooRose else OmzooTextBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private val BrushForWhiteCard = androidx.compose.ui.graphics.Brush.linearGradient(
    colors = listOf(OmzooPureWhite, OmzooSoftIvory)
)
