package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BakiEntryType
import com.example.data.model.GroceryBakiCustomer
import com.example.data.model.GroceryBakiEntry
import com.example.data.model.ShopPaymentMode
import com.example.data.model.ShopProduct
import com.example.data.util.SecurityDateUtils
import com.example.ui.components.CompactGoldenButton
import com.example.ui.components.GoldenGradientButton
import com.example.ui.theme.OmzooAmber
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooEmerald
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldBorderSubtle
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRose
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import com.example.ui.viewmodel.CrmUiState
import com.example.ui.viewmodel.GroceryOwnerTab

// =============================================================================
// 1. GROCERY -> OWNER DASHBOARD
// =============================================================================

@Composable
fun GroceryOwnerScreen(
    state: CrmUiState.Ready,
    activeTab: GroceryOwnerTab,
    onSelectTab: (GroceryOwnerTab) -> Unit,
    onOpenAddEditProduct: (ShopProduct?) -> Unit,
    onAdjustStock: (ShopProduct, Long) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onOpenBilling: (initialProductId: String?, initialMode: ShopPaymentMode) -> Unit,
    onOpenStandaloneBarcodeScan: () -> Unit,
    onOpenAddBakiCustomer: () -> Unit,
    onOpenBakiEntry: (GroceryBakiCustomer?, BakiEntryType) -> Unit,
    onSendUdhaarReminder: (GroceryBakiCustomer) -> Unit,
    onDownloadDailyHisabPdf: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val todayPaidCollected = state.todayShopSales.sumOf { it.paidAmount } +
        state.groceryBakiEntries
            .filter { it.dateKey == state.todayKey && it.resolvedType() == BakiEntryType.PAYMENT_RECEIVED }
            .sumOf { it.amount }
    val todayBakiAdded = state.groceryBakiEntries
        .filter { it.dateKey == state.todayKey && it.resolvedType() == BakiEntryType.BAKI_ADDED }
        .sumOf { it.amount }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GroceryOwnerTab.entries.forEach { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { onSelectTab(tab) },
                    label = {
                        Text(
                            tab.label,
                            fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OmzooChampagneSoft,
                        selectedLabelColor = OmzooTextBlack,
                        containerColor = OmzooPureWhite,
                        labelColor = OmzooTextDarkGrey
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = activeTab == tab,
                        selectedBorderColor = OmzooGoldBorder,
                        borderColor = OmzooGoldBorderSubtle
                    ),
                    modifier = Modifier.testTag("grocery_owner_tab_${tab.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.lowStockShopProducts.isNotEmpty()) {
                item {
                    ShopAlertCard(
                        icon = Icons.Rounded.WarningAmber,
                        tint = OmzooRose,
                        title = "Low Stock Alert (${state.lowStockShopProducts.size} Grocery Items)",
                        subtitle = state.lowStockShopProducts.take(3).joinToString { "${it.name} (${it.stockQty})" },
                        actionLabel = "+10 Restock",
                        onAction = { onAdjustStock(state.lowStockShopProducts.first(), 10L) }
                    )
                }
            }

            when (activeTab) {
                GroceryOwnerTab.DAILY_HISAB -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                            border = BorderStroke(1.3.dp, OmzooGoldBorder),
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
                                    Column {
                                        Text(
                                            "Grocery Daily Hisab",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooTextBlack
                                        )
                                        Text(
                                            "Date: ${state.todayKey} • ${state.todayShopSales.size} Bills",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextDarkGrey
                                        )
                                    }
                                    CompactGoldenButton(
                                        text = "Hisab PDF",
                                        onClick = onDownloadDailyHisabPdf,
                                        icon = { Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(16.dp)) }
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ShopKpiBox("Today Sale", SecurityDateUtils.formatInr(state.todayShopTotalSale), OmzooGoldDeep, Modifier.weight(1f))
                                    ShopKpiBox("Cash/UPI In", SecurityDateUtils.formatInr(todayPaidCollected), OmzooEmerald, Modifier.weight(1f))
                                    ShopKpiBox("Total Udhaar", SecurityDateUtils.formatInr(state.totalGroceryBakiDue), OmzooRose, Modifier.weight(1f))
                                }

                                Text(
                                    "Baki Added Today: ${SecurityDateUtils.formatInr(todayBakiAdded)} • Low Stock Items: ${state.lowStockShopProducts.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldenGradientButton(
                                        text = "Scan Barcode Bikri",
                                        onClick = onOpenStandaloneBarcodeScan,
                                        modifier = Modifier.weight(1f).testTag("grocery_scan_bikri_btn"),
                                        icon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(18.dp)) }
                                    )
                                    OutlinedButton(
                                        onClick = { onOpenBilling(null, ShopPaymentMode.CASH_PAID) },
                                        border = BorderStroke(1.2.dp, OmzooGoldBorder),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(46.dp)
                                    ) {
                                        Icon(Icons.Rounded.PointOfSale, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Make Bill", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ShopSectionTitle("Today's Bills & Sales (${state.todayShopSales.size})")
                    }
                    if (state.shopSales.isEmpty()) {
                        item { EmptyShopCard("No bills created yet. Tap 'Scan Barcode Bikri' or 'Make Bill' above.") }
                    } else {
                        items(state.shopSales.take(15), key = { it.id }) { sale ->
                            ShopSaleCard(sale)
                        }
                    }
                }

                GroceryOwnerTab.BARCODE_BILL -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                            border = BorderStroke(1.3.dp, OmzooGoldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    "Barcode Scan Bikri & Billing",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                Text(
                                    "Scan any grocery product barcode with camera to instantly add to bill, or pick products below for Paid / Baki billing.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldenGradientButton(
                                        text = "Open Barcode Scanner",
                                        onClick = onOpenStandaloneBarcodeScan,
                                        modifier = Modifier.weight(1f).testTag("open_barcode_scanner_cta"),
                                        icon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(18.dp)) }
                                    )
                                    OutlinedButton(
                                        onClick = { onOpenAddEditProduct(null) },
                                        border = BorderStroke(1.2.dp, OmzooGoldBorder),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(46.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Add Item", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ShopSectionTitle(
                            title = "Tap Product for Quick Bill (${state.shopProducts.size})",
                            actionLabel = "Full Cart",
                            onAction = { onOpenBilling(null, ShopPaymentMode.CASH_PAID) }
                        )
                    }
                    if (state.shopProducts.isEmpty()) {
                        item { EmptyShopCard("No grocery items yet. Tap 'Add Item' and scan its barcode to register.") }
                    } else {
                        items(state.shopProducts, key = { "pos_${it.id}" }) { prod ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                                border = BorderStroke(1.dp, OmzooGoldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prod.name, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                        Text(
                                            "${SecurityDateUtils.formatInr(prod.effectivePrice())} / ${prod.unitLabel} • Stock: ${prod.stockQty}" +
                                                if (prod.barcode.isNotBlank()) " • #${prod.barcode}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextDarkGrey
                                        )
                                    }
                                    CompactGoldenButton(
                                        text = "+ Bill",
                                        onClick = { onOpenBilling(prod.id, ShopPaymentMode.CASH_PAID) }
                                    )
                                }
                            }
                        }
                    }
                }

                GroceryOwnerTab.BAKI_KHATA -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                            border = BorderStroke(1.3.dp, OmzooGoldBorder),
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
                                            "Baki Khata / Credit Book",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooTextBlack
                                        )
                                        Text(
                                            "Total Due: ${SecurityDateUtils.formatInr(state.totalGroceryBakiDue)} (${state.groceryBakiCustomers.count { it.totalBakiDue > 0 }} Active)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooRose
                                        )
                                    }
                                    CompactGoldenButton(
                                        text = "+ Customer",
                                        modifier = Modifier.testTag("add_baki_customer_btn"),
                                        onClick = onOpenAddBakiCustomer
                                    )
                                }

                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    label = { Text("Search Customer Name / Phone") },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = OmzooGoldDeep) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    val filteredCustomers = state.groceryBakiCustomers.filter {
                        searchQuery.isBlank() ||
                            it.name.contains(searchQuery, ignoreCase = true) ||
                            it.phone.contains(searchQuery, ignoreCase = true)
                    }
                    if (filteredCustomers.isEmpty()) {
                        item { EmptyShopCard("No Baki Khata customers match. Tap '+ Customer' to open a Khata account.") }
                    } else {
                        items(filteredCustomers, key = { it.id }) { cust ->
                            BakiCustomerCard(
                                customer = cust,
                                showUdhaarReminder = true,
                                onAddBaki = { onOpenBakiEntry(cust, BakiEntryType.BAKI_ADDED) },
                                onRecordPayment = { onOpenBakiEntry(cust, BakiEntryType.PAYMENT_RECEIVED) },
                                onSendReminder = { onSendUdhaarReminder(cust) }
                            )
                        }
                    }

                    if (state.groceryBakiEntries.isNotEmpty()) {
                        item { ShopSectionTitle("Recent Khata Ledger Entries") }
                        items(state.groceryBakiEntries.take(15), key = { it.id }) { entry ->
                            BakiLedgerEntryCard(entry)
                        }
                    }
                }

                GroceryOwnerTab.STOCK_ALERTS -> {
                    item {
                        ShopSectionTitle(
                            title = "Grocery Inventory & Stock Alerts (${state.shopProducts.size})",
                            actionLabel = "+ Add Item",
                            onAction = { onOpenAddEditProduct(null) }
                        )
                    }
                    if (state.shopProducts.isEmpty()) {
                        item { EmptyShopCard("No grocery products added yet. Tap '+ Add Item' above.") }
                    } else {
                        items(state.shopProducts, key = { "gstk_${it.id}" }) { prod ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (prod.hasLowStock()) OmzooRose else OmzooGoldBorder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(prod.name, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                            Text(
                                                "MRP ${SecurityDateUtils.formatInr(prod.price)} • Stock: ${prod.stockQty} (Alert <= ${prod.lowStockThreshold})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (prod.hasLowStock()) OmzooRose else OmzooTextDarkGrey
                                            )
                                            if (prod.barcode.isNotBlank()) {
                                                Text("Barcode: ${prod.barcode}", style = MaterialTheme.typography.labelSmall, color = OmzooGoldDeep)
                                            }
                                        }
                                        IconButton(onClick = { onOpenAddEditProduct(prod) }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = OmzooGoldDeep)
                                        }
                                        IconButton(onClick = { onDeleteProduct(prod.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = OmzooRose)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onAdjustStock(prod, -1L) }) {
                                            Text("-1", color = OmzooTextBlack)
                                        }
                                        OutlinedButton(onClick = { onAdjustStock(prod, 10L) }) {
                                            Text("+10 Restock", color = OmzooEmerald, fontWeight = FontWeight.Bold)
                                        }
                                        if (prod.hasLowStock()) {
                                            ShopStatusBadge("LOW STOCK", OmzooRose)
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

// =============================================================================
// 2. GROCERY -> STAFF DASHBOARD
// =============================================================================

@Composable
fun GroceryStaffDashboardScreen(
    state: CrmUiState.Ready,
    onOpenBilling: (initialProductId: String?, initialMode: ShopPaymentMode) -> Unit,
    onOpenStandaloneBarcodeScan: () -> Unit,
    onOpenBakiEntry: (GroceryBakiCustomer?, BakiEntryType) -> Unit,
    onRestockProduct: (ShopProduct) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Low Stock Red Alert Banner
        if (state.lowStockShopProducts.isNotEmpty()) {
            item {
                ShopAlertCard(
                    icon = Icons.Rounded.WarningAmber,
                    tint = OmzooRose,
                    title = "Low Stock Red Alert (${state.lowStockShopProducts.size} Items)",
                    subtitle = state.lowStockShopProducts.take(4).joinToString { "${it.name} (${it.stockQty})" },
                    actionLabel = "+10 Restock",
                    onAction = { onRestockProduct(state.lowStockShopProducts.first()) }
                )
            }
        }

        // Billing + Baki Likha + Record Payment Action Hub
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.3.dp, OmzooGoldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Grocery Counter Staff Desk",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OmzooTextBlack
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShopKpiBox("Today Sale", SecurityDateUtils.formatInr(state.todayShopTotalSale), OmzooEmerald, Modifier.weight(1f))
                        ShopKpiBox("Baki Due", SecurityDateUtils.formatInr(state.totalGroceryBakiDue), OmzooRose, Modifier.weight(1f))
                        ShopKpiBox("Low Stock", "${state.lowStockShopProducts.size}", OmzooAmber, Modifier.weight(1f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldenGradientButton(
                            text = "Make Bill / Scan",
                            onClick = { onOpenBilling(null, ShopPaymentMode.CASH_PAID) },
                            modifier = Modifier.weight(1f).testTag("staff_make_bill_btn"),
                            icon = { Icon(Icons.Rounded.PointOfSale, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(18.dp)) }
                        )
                        OutlinedButton(
                            onClick = onOpenStandaloneBarcodeScan,
                            border = BorderStroke(1.2.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Barcode Scan", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onOpenBakiEntry(null, BakiEntryType.BAKI_ADDED) },
                            border = BorderStroke(1.2.dp, OmzooRose.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("staff_add_baki_btn")
                        ) {
                            Text("+ Baki Likha", color = OmzooRose, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onOpenBakiEntry(null, BakiEntryType.PAYMENT_RECEIVED) },
                            border = BorderStroke(1.2.dp, OmzooEmerald.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("staff_record_payment_btn")
                        ) {
                            Text("Record Payment", color = OmzooEmerald, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Baki Customers Quick List for Add Credit / Record Payment
        item {
            ShopSectionTitle("Credit Customers / Baki Khata (${state.groceryBakiCustomers.size})")
        }
        if (state.groceryBakiCustomers.isEmpty()) {
            item { EmptyShopCard("No Baki Khata customers yet. Create a bill with 'Baki / Credit' to add one automatically.") }
        } else {
            items(state.groceryBakiCustomers, key = { "st_cust_${it.id}" }) { cust ->
                BakiCustomerCard(
                    customer = cust,
                    showUdhaarReminder = false,
                    onAddBaki = { onOpenBakiEntry(cust, BakiEntryType.BAKI_ADDED) },
                    onRecordPayment = { onOpenBakiEntry(cust, BakiEntryType.PAYMENT_RECEIVED) },
                    onSendReminder = {}
                )
            }
        }

        if (state.lowStockShopProducts.isNotEmpty()) {
            item { ShopSectionTitle("Low Stock Red Alert Items") }
            items(state.lowStockShopProducts, key = { "st_low_${it.id}" }) { prod ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooRose),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                            Text(
                                "Left: ${prod.stockQty} ${prod.unitLabel} (Threshold: ${prod.lowStockThreshold})",
                                style = MaterialTheme.typography.bodySmall,
                                color = OmzooRose
                            )
                        }
                        CompactGoldenButton(text = "+10 Restock", onClick = { onRestockProduct(prod) })
                    }
                }
            }
        }

        if (state.todayShopSales.isNotEmpty()) {
            item { ShopSectionTitle("Today's Bills (${state.todayShopSales.size})") }
            items(state.todayShopSales, key = { "st_sale_${it.id}" }) { sale ->
                ShopSaleCard(sale)
            }
        }
    }
}

@Composable
private fun BakiCustomerCard(
    customer: GroceryBakiCustomer,
    showUdhaarReminder: Boolean,
    onAddBaki: () -> Unit,
    onRecordPayment: () -> Unit,
    onSendReminder: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.2.dp, if (customer.totalBakiDue > 0.0) OmzooGoldBorder else OmzooGoldBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(customer.name, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                    Text(
                        "${customer.phone}${if (customer.address.isNotBlank()) " • ${customer.address}" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                    if (customer.lastTransactionNote.isNotBlank()) {
                        Text(
                            customer.lastTransactionNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = OmzooTextDarkGrey
                        )
                    }
                    if (customer.reminderCount > 0) {
                        Text(
                            "Reminders sent: ${customer.reminderCount} (${customer.lastReminderAtLabel})",
                            style = MaterialTheme.typography.labelSmall,
                            color = OmzooGoldDeep
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = SecurityDateUtils.formatInr(customer.totalBakiDue),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (customer.totalBakiDue > 0.0) OmzooRose else OmzooEmerald
                    )
                    Text(
                        text = if (customer.totalBakiDue > 0.0) "Baki Due" else "Settled",
                        style = MaterialTheme.typography.labelSmall,
                        color = OmzooTextDarkGrey
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAddBaki,
                    border = BorderStroke(1.dp, OmzooRose.copy(alpha = 0.7f))
                ) {
                    Text("+ Baki Likha", color = OmzooRose, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onRecordPayment,
                    border = BorderStroke(1.dp, OmzooEmerald.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, tint = OmzooEmerald, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Payment (-)", color = OmzooEmerald, fontWeight = FontWeight.SemiBold)
                }
                if (showUdhaarReminder && customer.totalBakiDue > 0.0) {
                    CompactGoldenButton(
                        text = "Udhaar Reminder",
                        onClick = onSendReminder,
                        icon = { Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(15.dp)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BakiLedgerEntryCard(entry: GroceryBakiEntry) {
    val isAdded = entry.resolvedType() == BakiEntryType.BAKI_ADDED
    val color = if (isAdded) OmzooRose else OmzooEmerald
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.dp, OmzooGoldBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${entry.customerName} • ${entry.resolvedType().label}", fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                Text("${entry.note} (${entry.dateKey} • ${entry.recordedBy})", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
            }
            Text(
                text = (if (isAdded) "+" else "-") + SecurityDateUtils.formatInr(entry.amount),
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
