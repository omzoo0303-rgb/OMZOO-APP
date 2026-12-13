package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Recycling
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DutyShift
import com.example.data.model.LeaveStatus
import com.example.data.model.ShopBranch
import com.example.data.model.ShopBrand
import com.example.data.model.ShopDistributor
import com.example.data.model.ShopProduct
import com.example.data.model.ShopSalaryStatus
import com.example.data.model.ShopStaff
import com.example.data.model.ShopTransfer
import com.example.data.model.ShopTransferStatus
import com.example.data.model.ShopTransferType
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
import com.example.ui.theme.OmzooGoldHighlightGradient
import com.example.ui.theme.OmzooGoldPrimary
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRose
import com.example.ui.theme.OmzooSoftIvory
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import com.example.ui.viewmodel.CrmUiState
import com.example.ui.viewmodel.ShopBranchOwnerTab
import com.example.ui.viewmodel.ShopSuperOwnerTab

// =============================================================================
// 1. ICECREAM & COLDDRINK -> BRANCH OWNER DASHBOARD
// =============================================================================

@Composable
fun ShopBranchOwnerScreen(
    state: CrmUiState.Ready,
    activeTab: ShopBranchOwnerTab,
    onSelectTab: (ShopBranchOwnerTab) -> Unit,
    onSelectBranch: (String) -> Unit,
    onOpenAddBranch: (ShopBranch?) -> Unit,
    onOpenAddEditProduct: (ShopProduct?) -> Unit,
    onAdjustStock: (ShopProduct, Long) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onOpenLogDamage: (ShopProduct) -> Unit,
    onOpenBottleReturn: (ShopProduct) -> Unit,
    onOpenTransfer: () -> Unit,
    onOpenDistributionOrder: () -> Unit,
    onOpenCreateOffer: (ShopProduct?) -> Unit,
    onOpenRecordSale: () -> Unit,
    onOpenAddDistributor: () -> Unit,
    onToggleDistributorActive: (ShopDistributor) -> Unit,
    onAdjustDistributorHisab: (ShopDistributor, Long, Double) -> Unit,
    onDeleteDistributor: (String) -> Unit
) {
    val brand = state.activeShopBrand
    val isColddrink = brand == ShopBrand.COLDDRINK
    val branchSalesToday = if (state.activeShopBranch != null) {
        state.todayShopSales.filter { it.branchId.isBlank() || it.branchId == state.activeShopBranch.id }
    } else {
        state.todayShopSales
    }
    val branchSaleTotal = branchSalesToday.sumOf { it.totalAmount }
    val totalStockUnits = state.shopProducts.sumOf { it.stockQty }
    val totalCrates = state.shopProducts.sumOf { it.cratesCount }
    val totalLooseBottles = state.shopProducts.sumOf { it.looseBottlesCount }
    val totalEmptyReturned = state.shopProducts.sumOf { it.emptyBottlesReturned }

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal Tab Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShopBranchOwnerTab.entries.forEach { tab ->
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
                    modifier = Modifier.testTag("shop_branch_tab_${tab.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Blocked Branch Warning from Super Owner
            if (state.activeShopBranch?.blocked == true) {
                item {
                    ShopAlertCard(
                        icon = Icons.Rounded.Block,
                        tint = OmzooRose,
                        title = "BRANCH BLOCKED BY SUPER OWNER",
                        subtitle = "${state.activeShopBranch.name} is temporarily blocked. Transfers & distribution orders are paused."
                    )
                }
            }

            // Colddrink Low Stock Red Alert Banner
            if (state.lowStockShopProducts.isNotEmpty()) {
                item {
                    ShopAlertCard(
                        icon = Icons.Rounded.WarningAmber,
                        tint = OmzooRose,
                        title = "Low Stock Red Alert (${state.lowStockShopProducts.size} items)",
                        subtitle = state.lowStockShopProducts.take(3).joinToString { "${it.name} (${it.stockQty})" },
                        actionLabel = if (isColddrink) "Order Hub" else "Restock",
                        onAction = {
                            if (isColddrink) onOpenDistributionOrder()
                            else onAdjustStock(state.lowStockShopProducts.first(), 20L)
                        }
                    )
                }
            }

            when (activeTab) {
                ShopBranchOwnerTab.DASHBOARD -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                            border = BorderStroke(1.2.dp, OmzooGoldBorder),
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
                                            text = "${brand.label} Branch Dashboard",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooTextBlack
                                        )
                                        Text(
                                            text = state.activeShopBranch?.let {
                                                "${it.name} • ${it.location.ifBlank { "Active" }}"
                                            } ?: "No branch created yet — tap + Branch",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextDarkGrey
                                        )
                                    }
                                    CompactGoldenButton(
                                        text = "+ Branch",
                                        modifier = Modifier.testTag("add_shop_branch_btn"),
                                        onClick = { onOpenAddBranch(null) }
                                    )
                                }

                                if (state.shopBranches.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        state.shopBranches.forEach { br ->
                                            FilterChip(
                                                selected = state.activeShopBranch?.id == br.id,
                                                onClick = { onSelectBranch(br.id) },
                                                label = {
                                                    Text(if (br.blocked) "${br.name} (Blocked)" else br.name)
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = OmzooChampagneSoft,
                                                    selectedLabelColor = OmzooTextBlack
                                                )
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ShopKpiBox(
                                        title = "Today Sale",
                                        value = SecurityDateUtils.formatInr(branchSaleTotal),
                                        accent = OmzooEmerald,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ShopKpiBox(
                                        title = if (isColddrink) "Total Bottles" else "Total Stock",
                                        value = "$totalStockUnits",
                                        accent = OmzooGoldDeep,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ShopKpiBox(
                                        title = "Bills Today",
                                        value = "${branchSalesToday.size}",
                                        accent = OmzooAmber,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (isColddrink) {
                                    Surface(
                                        color = OmzooChampagneSoft,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, OmzooGoldBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    "Crate / Bottle Hisab",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = OmzooTextBlack
                                                )
                                                Text(
                                                    "$totalCrates Crates • $totalLooseBottles Loose • $totalEmptyReturned Empty Returned",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OmzooTextDarkGrey
                                                )
                                            }
                                            Icon(Icons.Rounded.LocalDrink, contentDescription = null, tint = OmzooGoldDeep)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    GoldenGradientButton(
                                        text = "Make Sale Bill",
                                        onClick = onOpenRecordSale,
                                        modifier = Modifier.weight(1f).testTag("branch_make_sale_btn"),
                                        icon = {
                                            Icon(Icons.Rounded.PointOfSale, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(18.dp))
                                        }
                                    )
                                    OutlinedButton(
                                        onClick = { onOpenAddEditProduct(null) },
                                        border = BorderStroke(1.2.dp, OmzooGoldBorder),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(46.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Add Stock", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ShopSectionTitle(
                            title = "Recent Branch Sales (${branchSalesToday.size} Today)",
                            actionLabel = "+ Sale",
                            onAction = onOpenRecordSale
                        )
                    }

                    if (state.shopSales.isEmpty()) {
                        item {
                            EmptyShopCard("No sales recorded yet. Tap 'Make Sale Bill' to start selling ${brand.label} stock.")
                        }
                    } else {
                        items(state.shopSales.take(12), key = { it.id }) { sale ->
                            ShopSaleCard(sale = sale)
                        }
                    }
                }

                ShopBranchOwnerTab.STOCK_EXPIRY -> {
                    item {
                        ShopSectionTitle(
                            title = if (isColddrink) "Stock + Crate/Bottle Hisab" else "Stock Management",
                            actionLabel = "+ Add Item",
                            onAction = { onOpenAddEditProduct(null) }
                        )
                    }

                    if (state.shopProducts.isEmpty()) {
                        item {
                            EmptyShopCard("No ${brand.label} items in this branch yet. Tap '+ Add Item' to add inventory.")
                        }
                    } else {
                        items(state.shopProducts, key = { it.id }) { prod ->
                            ShopProductCard(
                                product = prod,
                                isColddrink = isColddrink,
                                todayKey = state.todayKey,
                                soonCutoffKey = SecurityDateUtils.dateKeyOffset(7),
                                onEdit = { onOpenAddEditProduct(prod) },
                                onIncrease = { delta -> onAdjustStock(prod, delta) },
                                onDecrease = { delta -> onAdjustStock(prod, -delta) },
                                onLogDamage = { onOpenLogDamage(prod) },
                                onBottleReturn = { onOpenBottleReturn(prod) },
                                onDelete = { onDeleteProduct(prod.id) }
                            )
                        }
                    }

                    item {
                        ShopSectionTitle(
                            title = "Expiry + Damage Tracker (${state.expiringShopProducts.size} Expiring Soon)"
                        )
                    }

                    val damagedOrExpiring = state.shopProducts.filter {
                        it.damagedQty > 0L || it.isExpiringOrExpired(state.todayKey, SecurityDateUtils.dateKeyOffset(7))
                    }
                    if (damagedOrExpiring.isEmpty()) {
                        item {
                            EmptyShopCard("No expired/expiring or damaged ${brand.label} stock right now.")
                        }
                    } else {
                        items(damagedOrExpiring, key = { "exp_${it.id}" }) { prod ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                                border = BorderStroke(1.2.dp, OmzooRose.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.EventBusy, contentDescription = null, tint = OmzooRose)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prod.name, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                        Text(
                                            "Expiry: ${prod.expiryDateKey.ifBlank { "N/A" }} • Damaged: ${prod.damagedQty} • Left: ${prod.stockQty}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextDarkGrey
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenLogDamage(prod) },
                                        border = BorderStroke(1.dp, OmzooRose.copy(alpha = 0.6f))
                                    ) {
                                        Text("+ Damage", color = OmzooRose)
                                    }
                                }
                            }
                        }
                    }
                }

                ShopBranchOwnerTab.TRANSFERS -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                            border = BorderStroke(1.2.dp, OmzooGoldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "Transfers & Distribution Orders",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                Text(
                                    "Send stock directly to another active branch or order wholesale stock from Super Owner.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldenGradientButton(
                                        text = "Branch Transfer",
                                        onClick = onOpenTransfer,
                                        modifier = Modifier.weight(1f).testTag("open_branch_transfer_btn"),
                                        icon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(18.dp)) }
                                    )
                                    OutlinedButton(
                                        onClick = onOpenDistributionOrder,
                                        border = BorderStroke(1.2.dp, OmzooGoldBorder),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(46.dp).testTag("open_dist_order_btn")
                                    ) {
                                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Order Hub", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ShopSectionTitle(title = "Transfer & Distribution Log (${state.shopTransfers.size})")
                    }

                    if (state.shopTransfers.isEmpty()) {
                        item { EmptyShopCard("No branch transfers or distribution orders yet.") }
                    } else {
                        items(state.shopTransfers, key = { it.id }) { tr ->
                            ShopTransferCard(transfer = tr, showApproveControls = false, onApprove = {}, onReject = {})
                        }
                    }
                }

                ShopBranchOwnerTab.OFFERS_EXTRA -> {
                    item {
                        ShopSectionTitle(
                            title = "Offer System (${state.shopProducts.count { it.discountPercent > 0 }} Active)",
                            actionLabel = "+ Create Offer",
                            onAction = { onOpenCreateOffer(null) }
                        )
                    }

                    val offered = state.shopProducts.filter { it.discountPercent > 0 }
                    if (offered.isEmpty()) {
                        item { EmptyShopCard("No active offers yet. Tap '+ Create Offer' to launch a discount.") }
                    } else {
                        items(offered, key = { "off_${it.id}" }) { prod ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                                border = BorderStroke(1.2.dp, OmzooGoldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = OmzooGoldDeep)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${prod.name} • ${prod.discountPercent.toInt()}% OFF",
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooTextBlack
                                        )
                                        Text(
                                            "${prod.offerTitle.ifBlank { "Special Offer" }} • Now ${SecurityDateUtils.formatInr(prod.effectivePrice())} (MRP ${SecurityDateUtils.formatInr(prod.price)})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextDarkGrey
                                        )
                                    }
                                    OutlinedButton(onClick = { onOpenCreateOffer(prod) }) {
                                        Text("Edit", color = OmzooGoldDeep)
                                    }
                                }
                            }
                        }
                    }

                    if (isColddrink) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            ShopSectionTitle(
                                title = "Distributor Control (${state.shopDistributors.size})",
                                actionLabel = "+ Distributor",
                                onAction = onOpenAddDistributor
                            )
                        }

                        if (state.shopDistributors.isEmpty()) {
                            item {
                                EmptyShopCard("No Colddrink distributors added yet. Tap '+ Distributor' to track agencies, crates & dues.")
                            }
                        } else {
                            items(state.shopDistributors, key = { it.id }) { dist ->
                                ShopDistributorCard(
                                    distributor = dist,
                                    onToggleActive = { onToggleDistributorActive(dist) },
                                    onAdjustCrates = { delta -> onAdjustDistributorHisab(dist, delta, 0.0) },
                                    onAdjustBalance = { delta -> onAdjustDistributorHisab(dist, 0L, delta) },
                                    onDelete = { onDeleteDistributor(dist.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// 2. ICECREAM & COLDDRINK -> STAFF DASHBOARD
// =============================================================================

@Composable
fun ShopStaffDashboardScreen(
    state: CrmUiState.Ready,
    onSelectStaff: (String) -> Unit,
    onCheckIn: (ShopStaff) -> Unit,
    onCheckOut: (ShopStaff) -> Unit,
    onUpdateShift: (String, DutyShift) -> Unit,
    onOpenApplyLeave: (ShopStaff) -> Unit,
    onOpenRecordSale: () -> Unit,
    onOpenAddStaff: () -> Unit
) {
    val staff = state.selectedShopStaff
    val brand = state.activeShopBrand

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (staff == null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "No ${brand.label} Staff Profile Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                        Text(
                            if (state.isStaffSession) {
                                "Ask your Owner to add your staff profile so Attendance, Shift & Salary Notifications appear here."
                            } else {
                                "Register your staff profile to mark Attendance, switch Morning/Evening Shift, view Sales & Salary Notification."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )
                        if (!state.isStaffSession) {
                            GoldenGradientButton(
                                text = "Add Staff Profile",
                                onClick = onOpenAddStaff
                            )
                        }
                    }
                }
            }
        } else {
            if (state.shopStaff.size > 1) {
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.shopStaff.forEach { member ->
                            FilterChip(
                                selected = member.id == staff.id,
                                onClick = { onSelectStaff(member.id) },
                                label = { Text(member.name) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OmzooChampagneSoft)
                            )
                        }
                    }
                }
            }

            // Salary Notification Banner
            item {
                val salaryColor = when (staff.resolvedSalaryStatus()) {
                    ShopSalaryStatus.CREDITED -> OmzooEmerald
                    ShopSalaryStatus.APPROVED -> OmzooGoldDeep
                    ShopSalaryStatus.PENDING -> OmzooAmber
                }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.4.dp, salaryColor.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = salaryColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = salaryColor,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Salary Notification • ${staff.resolvedSalaryStatus().label}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                            Text(
                                text = "Monthly Salary: ${SecurityDateUtils.formatInr(staff.salaryMonthly)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = salaryColor
                            )
                            if (staff.salaryNotice.isNotBlank()) {
                                Text(
                                    text = staff.salaryNotice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                            }
                        }
                    }
                }
            }

            // Attendance & Shift System
            val todayAtt = state.shopAttendance.firstOrNull {
                it.staffId == staff.id && it.dateKey == state.todayKey
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "${staff.name} • ${staff.branchName.ifBlank { brand.label }}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                        Text(
                            text = when (todayAtt?.status) {
                                "CHECKED_IN" -> "Checked In at ${todayAtt.checkInTime}"
                                "CHECKED_OUT" -> "Checked In ${todayAtt.checkInTime} • Checked Out ${todayAtt.checkOutTime}"
                                else -> "Not checked in today"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (todayAtt?.status == "CHECKED_IN") OmzooEmerald else OmzooTextDarkGrey
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoldenGradientButton(
                                text = "Check-In",
                                onClick = { onCheckIn(staff) },
                                modifier = Modifier.weight(1f).testTag("shop_staff_checkin_btn")
                            )
                            OutlinedButton(
                                onClick = { onCheckOut(staff) },
                                border = BorderStroke(1.2.dp, OmzooGoldBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(46.dp).testTag("shop_staff_checkout_btn")
                            ) {
                                Text("Check-Out", color = OmzooTextBlack, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Text("Shift System", style = MaterialTheme.typography.labelLarge, color = OmzooTextBlack)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(DutyShift.MORNING, DutyShift.EVENING).forEach { sh ->
                                val selected = staff.resolvedShift() == sh
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdateShift(staff.id, sh) },
                                    label = { Text("${sh.label} (${sh.timing})") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OmzooChampagneSoft)
                                )
                            }
                        }
                    }
                }
            }

            // My Daily Sales Report + Leave / Chuti
            val staffSalesToday = state.todayShopSales.filter {
                it.staffId.isBlank() || it.staffId == staff.id
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder),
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
                                Text("My Daily Sales Report", fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                Text(
                                    "Today Sale: ${SecurityDateUtils.formatInr(staffSalesToday.sumOf { it.totalAmount })} (${staffSalesToday.size} bills)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooEmerald
                                )
                            }
                            CompactGoldenButton(text = "+ Make Bill", onClick = onOpenRecordSale)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Leave / Chuti", fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                            OutlinedButton(
                                onClick = { onOpenApplyLeave(staff) },
                                border = BorderStroke(1.dp, OmzooGoldBorder),
                                modifier = Modifier.testTag("apply_shop_leave_btn")
                            ) {
                                Text("Apply Chuti", color = OmzooGoldDeep, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            val myLeaves = state.shopLeaves.filter { it.staffId == staff.id }
            if (myLeaves.isNotEmpty()) {
                item { ShopSectionTitle("My Leave / Chuti History") }
                items(myLeaves, key = { it.id }) { lv ->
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
                                Text("${lv.fromDate} → ${lv.toDate}", fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                Text(lv.reason, style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                            }
                            ShopStatusBadge(
                                label = lv.resolvedStatus().label,
                                color = when (lv.resolvedStatus()) {
                                    LeaveStatus.APPROVED -> OmzooEmerald
                                    LeaveStatus.REJECTED -> OmzooRose
                                    LeaveStatus.PENDING -> OmzooAmber
                                }
                            )
                        }
                    }
                }
            }

            if (staffSalesToday.isNotEmpty()) {
                item { ShopSectionTitle("Today's Sales Bills") }
                items(staffSalesToday, key = { it.id }) { sale ->
                    ShopSaleCard(sale)
                }
            }
        }
    }
}

// =============================================================================
// 3. ICECREAM & COLDDRINK -> SUPER OWNER DASHBOARD
// =============================================================================

@Composable
fun ShopSuperOwnerScreen(
    state: CrmUiState.Ready,
    activeTab: ShopSuperOwnerTab,
    onSelectTab: (ShopSuperOwnerTab) -> Unit,
    onOpenAddBranch: (ShopBranch?) -> Unit,
    onToggleBranchBlocked: (ShopBranch) -> Unit,
    onOpenAddStaff: () -> Unit,
    onOpenSalaryNotice: (ShopStaff) -> Unit,
    onReviewLeave: (String, Boolean) -> Unit,
    onReviewDistributionOrder: (ShopTransfer, Boolean) -> Unit,
    onOpenAddDistributor: () -> Unit,
    onToggleDistributorActive: (ShopDistributor) -> Unit,
    onAdjustDistributorHisab: (ShopDistributor, Long, Double) -> Unit,
    onDeleteDistributor: (String) -> Unit,
    onDownloadMoneyPdf: () -> Unit
) {
    val brand = state.activeShopBrand
    val isColddrink = brand == ShopBrand.COLDDRINK
    val allTimeRevenue = state.shopSales.sumOf { it.totalAmount }
    val inventoryValue = state.allBrandShopProducts.sumOf { it.stockQty * it.price }
    val inventoryCost = state.allBrandShopProducts.sumOf { it.stockQty * it.costPrice }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShopSuperOwnerTab.entries.forEach { tab ->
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
                    modifier = Modifier.testTag("super_owner_tab_${tab.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (activeTab) {
                ShopSuperOwnerTab.LIVE_BRANCHES -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                            border = BorderStroke(1.2.dp, OmzooGoldBorder),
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
                                    Text(
                                        "${brand.label} All Branch Live View",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = OmzooTextBlack
                                    )
                                    CompactGoldenButton(
                                        text = "+ Branch",
                                        onClick = { onOpenAddBranch(null) }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ShopKpiBox("Today Live Sale", SecurityDateUtils.formatInr(state.todayShopTotalSale), OmzooEmerald, Modifier.weight(1f))
                                    ShopKpiBox("Branches", "${state.shopBranches.size}", OmzooGoldDeep, Modifier.weight(1f))
                                    ShopKpiBox("Low Stock", "${state.lowStockShopProducts.size}", OmzooRose, Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    if (state.shopBranches.isEmpty()) {
                        item { EmptyShopCard("No ${brand.label} branches added yet. Tap '+ Branch' above.") }
                    } else {
                        items(state.shopBranches, key = { it.id }) { branch ->
                            val bTodaySale = state.todayShopSales.filter { it.branchId == branch.id }.sumOf { it.totalAmount }
                            val bAllSale = state.shopSales.filter { it.branchId == branch.id }.sumOf { it.totalAmount }
                            val bStock = state.allBrandShopProducts.filter { it.branchId == branch.id }.sumOf { it.stockQty }
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                                border = BorderStroke(1.2.dp, if (branch.blocked) OmzooRose else OmzooGoldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(branch.name, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                        ShopStatusBadge(
                                            label = if (branch.blocked) "BLOCKED" else "LIVE ACTIVE",
                                            color = if (branch.blocked) OmzooRose else OmzooEmerald
                                        )
                                    }
                                    Text(
                                        "Today Sale: ${SecurityDateUtils.formatInr(bTodaySale)} • Total Revenue: ${SecurityDateUtils.formatInr(bAllSale)} • Stock: $bStock",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OmzooTextDarkGrey
                                    )
                                }
                            }
                        }
                    }
                }

                ShopSuperOwnerTab.STOCK_TRANSFERS -> {
                    item {
                        ShopSectionTitle(title = "Pending Distribution Orders")
                    }
                    val pendingOrders = state.shopTransfers.filter {
                        it.resolvedType() == ShopTransferType.DISTRIBUTION_ORDER &&
                            it.resolvedStatus() == ShopTransferStatus.PENDING
                    }
                    if (pendingOrders.isEmpty()) {
                        item { EmptyShopCard("No pending distribution orders from branches.") }
                    } else {
                        items(pendingOrders, key = { "ord_${it.id}" }) { tr ->
                            ShopTransferCard(
                                transfer = tr,
                                showApproveControls = true,
                                onApprove = { onReviewDistributionOrder(tr, true) },
                                onReject = { onReviewDistributionOrder(tr, false) }
                            )
                        }
                    }

                    item {
                        ShopSectionTitle(title = "All Branch Stock Tracking (${state.allBrandShopProducts.size} SKUs)")
                    }
                    items(state.allBrandShopProducts, key = { "stk_${it.id}" }) { prod ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                            border = BorderStroke(
                                1.dp,
                                if (prod.hasLowStock()) OmzooRose.copy(alpha = 0.6f) else OmzooGoldBorderSubtle
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${prod.name} (${prod.branchName.ifBlank { "All" }})",
                                        fontWeight = FontWeight.Bold,
                                        color = OmzooTextBlack
                                    )
                                    val extra = if (isColddrink) {
                                        " • ${prod.cratesCount} Crates + ${prod.looseBottlesCount} Loose • Ret: ${prod.emptyBottlesReturned}"
                                    } else ""
                                    Text(
                                        "Stock: ${prod.stockQty} ${prod.unitLabel}$extra",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OmzooTextDarkGrey
                                    )
                                }
                                if (prod.hasLowStock()) {
                                    ShopStatusBadge("LOW STOCK", OmzooRose)
                                }
                            }
                        }
                    }

                    item {
                        ShopSectionTitle(title = "Full Transfer History (${state.shopTransfers.size})")
                    }
                    items(state.shopTransfers, key = { "hist_${it.id}" }) { tr ->
                        ShopTransferCard(transfer = tr, showApproveControls = false, onApprove = {}, onReject = {})
                    }
                }

                ShopSuperOwnerTab.STAFF_MONEY -> {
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
                                    Text(
                                        "Full Money Report (${brand.label})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = OmzooTextBlack
                                    )
                                    CompactGoldenButton(
                                        text = "PDF Report",
                                        onClick = onDownloadMoneyPdf,
                                        icon = { Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(16.dp)) }
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ShopKpiBox("All-Time Sale", SecurityDateUtils.formatInr(allTimeRevenue), OmzooEmerald, Modifier.weight(1f))
                                    ShopKpiBox("Stock Value", SecurityDateUtils.formatInr(inventoryValue), OmzooGoldDeep, Modifier.weight(1f))
                                    ShopKpiBox("Est. Margin", SecurityDateUtils.formatInr((inventoryValue - inventoryCost).coerceAtLeast(0.0)), OmzooAmber, Modifier.weight(1f))
                                }
                                if (isColddrink) {
                                    Text(
                                        "Distributor Balance Due: ${SecurityDateUtils.formatInr(state.shopDistributors.sumOf { it.balanceDue })} • Pending Crates: ${state.shopDistributors.sumOf { it.pendingCrates }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OmzooTextDarkGrey
                                    )
                                }
                            }
                        }
                    }

                    item {
                        ShopSectionTitle(
                            title = "Staff Monitoring (${state.shopStaff.size})",
                            actionLabel = "+ Staff",
                            onAction = onOpenAddStaff
                        )
                    }
                    if (state.shopStaff.isEmpty()) {
                        item { EmptyShopCard("No staff registered under ${brand.label} yet.") }
                    } else {
                        items(state.shopStaff, key = { it.id }) { member ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                                border = BorderStroke(1.1.dp, OmzooGoldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${member.name} • ${member.branchName.ifBlank { brand.label }}",
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooTextBlack
                                        )
                                        Text(
                                            "${member.resolvedShift().label} • Pay: ${SecurityDateUtils.formatInr(member.salaryMonthly)} (${member.resolvedSalaryStatus().label})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextDarkGrey
                                        )
                                    }
                                    OutlinedButton(onClick = { onOpenSalaryNotice(member) }) {
                                        Text("Salary Notice", color = OmzooGoldDeep)
                                    }
                                }
                            }
                        }
                    }

                    val pendingLeaves = state.shopLeaves.filter { it.resolvedStatus() == LeaveStatus.PENDING }
                    if (pendingLeaves.isNotEmpty()) {
                        item { ShopSectionTitle("Pending Leave / Chuti Requests (${pendingLeaves.size})") }
                        items(pendingLeaves, key = { "lv_${it.id}" }) { lv ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                                border = BorderStroke(1.dp, OmzooAmber.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("${lv.staffName} (${lv.fromDate} → ${lv.toDate})", fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                    Text(lv.reason, style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CompactGoldenButton(text = "Approve", onClick = { onReviewLeave(lv.id, true) })
                                        OutlinedButton(onClick = { onReviewLeave(lv.id, false) }) {
                                            Text("Reject", color = OmzooRose)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ShopSuperOwnerTab.CONTROL -> {
                    item {
                        ShopSectionTitle(
                            title = "Super Control • Block / Unblock Branches",
                            actionLabel = "+ Add Branch",
                            onAction = { onOpenAddBranch(null) }
                        )
                    }
                    if (state.shopBranches.isEmpty()) {
                        item { EmptyShopCard("No branches created yet. Tap '+ Add Branch' to register branches.") }
                    } else {
                        items(state.shopBranches, key = { "ctrl_${it.id}" }) { branch ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                                border = BorderStroke(1.2.dp, if (branch.blocked) OmzooRose else OmzooGoldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(branch.name, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                        Text(
                                            "${branch.location.ifBlank { "Location N/A" }} • Mgr: ${branch.managerName.ifBlank { "Owner" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextDarkGrey
                                        )
                                        Text(
                                            if (branch.blocked) "STATUS: BLOCKED" else "STATUS: ACTIVE",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (branch.blocked) OmzooRose else OmzooEmerald
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onToggleBranchBlocked(branch) },
                                        border = BorderStroke(1.2.dp, if (branch.blocked) OmzooEmerald else OmzooRose),
                                        modifier = Modifier.testTag("toggle_block_branch_${branch.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (branch.blocked) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                            contentDescription = null,
                                            tint = if (branch.blocked) OmzooEmerald else OmzooRose,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            if (branch.blocked) "Unblock" else "Block",
                                            color = if (branch.blocked) OmzooEmerald else OmzooRose,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isColddrink) {
                        item {
                            ShopSectionTitle(
                                title = "Distributor Control (${state.shopDistributors.size})",
                                actionLabel = "+ Distributor",
                                onAction = onOpenAddDistributor
                            )
                        }
                        if (state.shopDistributors.isEmpty()) {
                            item { EmptyShopCard("No Colddrink distributors added yet.") }
                        } else {
                            items(state.shopDistributors, key = { "sup_dist_${it.id}" }) { dist ->
                                ShopDistributorCard(
                                    distributor = dist,
                                    onToggleActive = { onToggleDistributorActive(dist) },
                                    onAdjustCrates = { delta -> onAdjustDistributorHisab(dist, delta, 0.0) },
                                    onAdjustBalance = { delta -> onAdjustDistributorHisab(dist, 0L, delta) },
                                    onDelete = { onDeleteDistributor(dist.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// SHARED SHOP UI CARDS (WHITE + GOLDEN ROYAL STYLE)
// =============================================================================

@Composable
fun ShopKpiBox(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = OmzooChampagneSoft,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, OmzooGoldBorderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = OmzooTextDarkGrey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ShopSectionTitle(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OmzooTextBlack,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            CompactGoldenButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun ShopAlertCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.4.dp, tint),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(color = tint.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp)) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = tint, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
            }
            if (actionLabel != null && onAction != null) {
                OutlinedButton(
                    onClick = onAction,
                    border = BorderStroke(1.dp, tint)
                ) {
                    Text(actionLabel, color = tint, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ShopStatusBadge(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EmptyShopCard(message: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.dp, OmzooGoldBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = OmzooTextDarkGrey,
            modifier = Modifier.padding(18.dp)
        )
    }
}

@Composable
private fun ShopProductCard(
    product: ShopProduct,
    isColddrink: Boolean,
    todayKey: String,
    soonCutoffKey: String,
    onEdit: () -> Unit,
    onIncrease: (Long) -> Unit,
    onDecrease: (Long) -> Unit,
    onLogDamage: () -> Unit,
    onBottleReturn: () -> Unit,
    onDelete: () -> Unit
) {
    val lowStock = product.hasLowStock()
    val expiring = product.isExpiringOrExpired(todayKey, soonCutoffKey)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.2.dp, if (lowStock || expiring) OmzooRose else OmzooGoldBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                    Text(
                        "${SecurityDateUtils.formatInr(product.effectivePrice())} / ${product.unitLabel} • Stock: ${product.stockQty}",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooGoldDeep,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (isColddrink) {
                        Text(
                            "${product.cratesCount} Crates + ${product.looseBottlesCount} Loose (${product.bottlesPerCrate}/crate) • Empty Ret: ${product.emptyBottlesReturned}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OmzooTextDarkGrey
                        )
                    }
                    if (product.expiryDateKey.isNotBlank() || product.damagedQty > 0L) {
                        Text(
                            "Expiry: ${product.expiryDateKey.ifBlank { "N/A" }} • Damaged: ${product.damagedQty}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (expiring) OmzooRose else OmzooTextDarkGrey
                        )
                    }
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = OmzooGoldDeep)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = OmzooRose)
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val step = if (isColddrink) product.bottlesPerCrate.coerceAtLeast(1L) else 5L
                OutlinedButton(
                    onClick = { onDecrease(1L) },
                    border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                ) {
                    Text("-1", color = OmzooTextBlack)
                }
                OutlinedButton(
                    onClick = { onIncrease(1L) },
                    border = BorderStroke(1.dp, OmzooGoldBorder)
                ) {
                    Text("+1", color = OmzooGoldDeep, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onIncrease(step) },
                    border = BorderStroke(1.dp, OmzooGoldBorder)
                ) {
                    Text(if (isColddrink) "+1 Crate" else "+$step", color = OmzooEmerald, fontWeight = FontWeight.Bold)
                }
                if (isColddrink) {
                    OutlinedButton(
                        onClick = onBottleReturn,
                        border = BorderStroke(1.dp, OmzooGoldBorder)
                    ) {
                        Icon(Icons.Rounded.Recycling, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Return Btl", color = OmzooTextBlack)
                    }
                }
                OutlinedButton(
                    onClick = onLogDamage,
                    border = BorderStroke(1.dp, OmzooRose.copy(alpha = 0.6f))
                ) {
                    Text("Damage", color = OmzooRose)
                }
            }
        }
    }
}

@Composable
fun ShopSaleCard(sale: com.example.data.model.ShopSale) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.dp, OmzooGoldBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${sale.billNumber} • ${SecurityDateUtils.formatInr(sale.totalAmount)}",
                    fontWeight = FontWeight.Bold,
                    color = OmzooTextBlack
                )
                Text(
                    sale.itemsSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = OmzooTextDarkGrey,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${sale.branchName.ifBlank { "Store" }} • ${sale.dateKey}" +
                        if (sale.customerName.isNotBlank()) " • ${sale.customerName}" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = OmzooTextDarkGrey
                )
            }
            ShopStatusBadge(
                label = sale.resolvedPaymentMode().label,
                color = if (sale.bakiAmount > 0.0) OmzooRose else OmzooEmerald
            )
        }
    }
}

@Composable
private fun ShopTransferCard(
    transfer: ShopTransfer,
    showApproveControls: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val statusColor = when (transfer.resolvedStatus()) {
        ShopTransferStatus.COMPLETED, ShopTransferStatus.APPROVED -> OmzooEmerald
        ShopTransferStatus.PENDING -> OmzooAmber
        ShopTransferStatus.REJECTED -> OmzooRose
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.1.dp, OmzooGoldBorder),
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
                Text(
                    "${transfer.productName} (${transfer.quantity} units)",
                    fontWeight = FontWeight.Bold,
                    color = OmzooTextBlack
                )
                ShopStatusBadge(transfer.resolvedStatus().label, statusColor)
            }
            Text(
                "${transfer.fromBranchName} → ${transfer.toBranchName} • ${transfer.resolvedType().label}",
                style = MaterialTheme.typography.bodySmall,
                color = OmzooTextDarkGrey
            )
            if (transfer.notes.isNotBlank()) {
                Text(transfer.notes, style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
            }
            if (showApproveControls) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactGoldenButton(text = "Approve & Dispatch", onClick = onApprove)
                    OutlinedButton(onClick = onReject) {
                        Text("Reject", color = OmzooRose)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopDistributorCard(
    distributor: ShopDistributor,
    onToggleActive: () -> Unit,
    onAdjustCrates: (Long) -> Unit,
    onAdjustBalance: (Double) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.2.dp, if (distributor.active) OmzooGoldBorder else OmzooGoldBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${distributor.name} (${distributor.companyName})", fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                    Text(
                        "${distributor.phone} • ${distributor.suppliedItems}",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                    Text(
                        "Pending Crates: ${distributor.pendingCrates} • Balance Due: ${SecurityDateUtils.formatInr(distributor.balanceDue)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = OmzooGoldDeep,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = OmzooRose)
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(onClick = onToggleActive) {
                    Text(if (distributor.active) "Pause" else "Activate", color = OmzooGoldDeep)
                }
                OutlinedButton(onClick = { onAdjustCrates(1L) }) {
                    Text("+1 Crate", color = OmzooTextBlack)
                }
                OutlinedButton(onClick = { onAdjustCrates(-1L) }) {
                    Text("-1 Crate", color = OmzooEmerald)
                }
                OutlinedButton(onClick = { onAdjustBalance(500.0) }) {
                    Text("+₹500 Due", color = OmzooRose)
                }
                OutlinedButton(onClick = { onAdjustBalance(-500.0) }) {
                    Text("-₹500 Paid", color = OmzooEmerald)
                }
            }
        }
    }
}
