package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.ComplaintStatus
import com.example.data.model.DutyShift
import com.example.data.model.GuardAttendance
import com.example.data.model.LeaveStatus
import com.example.data.model.SecurityGuard
import com.example.data.util.SecurityDateUtils
import com.example.ui.components.CompactGoldenButton
import com.example.ui.components.GoldenGradientButton
import com.example.ui.components.GuardAvatarImage
import com.example.ui.components.LiveSecurityMapCard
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
import com.example.ui.viewmodel.OwnerTab

@Composable
fun OwnerDashboardScreen(
    state: CrmUiState.Ready,
    activeTab: OwnerTab,
    onSelectTab: (OwnerTab) -> Unit,
    onOpenAddGuard: () -> Unit,
    onDeleteGuard: (String) -> Unit,
    onUpdateGuardShift: (String, DutyShift) -> Unit,
    onToggleGuardAvailability: (SecurityGuard) -> Unit,
    onMarkAttendance: (SecurityGuard, AttendanceStatus) -> Unit,
    onReplaceAbsentGuard: (GuardAttendance, SecurityGuard) -> Unit,
    onAutoCreateWeeklyChart: () -> Unit,
    onDownloadDailyPdf: () -> Unit,
    onReviewLeave: (String, Boolean) -> Unit,
    onResolveComplaint: (String) -> Unit,
    onResolveSos: (String) -> Unit
) {
    val context = LocalContext.current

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
            OwnerTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Surface(
                    color = if (selected) OmzooGoldPrimary else OmzooPureWhite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.1.dp, if (selected) OmzooGoldDeep else OmzooGoldBorderSubtle),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("owner_tab_${tab.name.lowercase()}")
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
            OwnerTab.OVERVIEW -> OwnerOverviewTab(
                state = state,
                onSelectTab = onSelectTab,
                onOpenAddGuard = onOpenAddGuard,
                onDownloadDailyPdf = { onDownloadDailyPdf() },
                onReplaceAbsentGuard = onReplaceAbsentGuard,
                onAutoCreateWeeklyChart = onAutoCreateWeeklyChart,
                onReviewLeave = onReviewLeave,
                onResolveComplaint = onResolveComplaint,
                onResolveSos = onResolveSos
            )

            OwnerTab.GUARDS -> OwnerGuardsTab(
                state = state,
                onOpenAddGuard = onOpenAddGuard,
                onUpdateGuardShift = onUpdateGuardShift,
                onToggleGuardAvailability = onToggleGuardAvailability,
                onDeleteGuard = onDeleteGuard
            )

            OwnerTab.ATTENDANCE -> OwnerAttendanceTab(
                state = state,
                onMarkAttendance = onMarkAttendance,
                onReplaceAbsentGuard = onReplaceAbsentGuard
            )

            OwnerTab.DUTY_SALARY -> OwnerDutyChartAndSalaryTab(
                state = state,
                onAutoCreateWeeklyChart = onAutoCreateWeeklyChart,
                onDownloadDailyPdf = { onDownloadDailyPdf() }
            )

            OwnerTab.LIVE_OPS -> OwnerMapLeavesComplaintsTab(
                state = state,
                onReviewLeave = onReviewLeave,
                onResolveComplaint = onResolveComplaint,
                onResolveSos = onResolveSos
            )
        }
    }
}

@Composable
private fun OwnerOverviewTab(
    state: CrmUiState.Ready,
    onSelectTab: (OwnerTab) -> Unit,
    onOpenAddGuard: () -> Unit,
    onDownloadDailyPdf: () -> Unit,
    onReplaceAbsentGuard: (GuardAttendance, SecurityGuard) -> Unit,
    onAutoCreateWeeklyChart: () -> Unit,
    onReviewLeave: (String, Boolean) -> Unit,
    onResolveComplaint: (String) -> Unit,
    onResolveSos: (String) -> Unit
) {
    val presentCount = state.todayAttendance.count {
        it.resolvedStatus() == AttendanceStatus.PRESENT || it.resolvedStatus() == AttendanceStatus.LATE
    }
    val totalSalaryPool = state.salarySummaries.sumOf { it.earnedSalary }
    val pendingLeaves = state.leaves.filter { it.resolvedStatus() == LeaveStatus.PENDING }
    val openComplaints = state.complaints.filter { it.resolvedStatus() == ComplaintStatus.OPEN }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Active SOS Emergency Alerts Banner
        if (state.activeSosAlerts.isNotEmpty()) {
            items(state.activeSosAlerts, key = { it.id }) { alert ->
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
                                text = "SOS ALERT: ${alert.guardName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OmzooRose
                            )
                            Text(
                                text = "${alert.message} (${String.format("%.4f, %.4f", alert.lat, alert.lng)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = OmzooTextBlack
                            )
                        }
                        Button(
                            onClick = { onResolveSos(alert.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = OmzooRose, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Resolve", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Royal White + Gold Hero Card with One-Click PDF Report & Add Guard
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
                        text = "OWNER COMMAND • ${state.profile.businessName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OmzooTextBlack
                    )
                    Text(
                        text = "Today: ${state.todayKey} • ${state.guards.size} Guards • ${state.activeSosAlerts.size} Active SOS",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GoldenGradientButton(
                            text = "+ Guard Bio",
                            onClick = onOpenAddGuard,
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.weight(1f).testTag("owner_quick_add_guard_btn")
                        )
                        OutlinedButton(
                            onClick = onDownloadDailyPdf,
                            border = BorderStroke(1.3.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("owner_quick_pdf_btn")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Daily PDF", color = OmzooTextBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Instant Replacement Alert if any guard is Absent today
        if (state.absentToday.isNotEmpty()) {
            item {
                InstantReplacementCard(
                    absentList = state.absentToday,
                    availableGuards = state.availableReplacementGuards,
                    onReplace = onReplaceAbsentGuard
                )
            }
        }

        // 4 Owner KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OwnerKpiTile(
                        title = "Guard Bio",
                        value = "${state.guards.size}",
                        subtitle = "${state.availableReplacementGuards.size} ready reserve",
                        icon = Icons.Rounded.Badge,
                        highlight = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(OwnerTab.GUARDS) }
                    )
                    OwnerKpiTile(
                        title = "Attendance",
                        value = "$presentCount/${state.guards.size}",
                        subtitle = "${state.absentToday.size} absent today",
                        icon = Icons.Rounded.FactCheck,
                        highlight = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(OwnerTab.ATTENDANCE) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OwnerKpiTile(
                        title = "Auto Salary",
                        value = SecurityDateUtils.formatInr(totalSalaryPool),
                        subtitle = "From attendance",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        highlight = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(OwnerTab.DUTY_SALARY) }
                    )
                    OwnerKpiTile(
                        title = "Live GPS Map",
                        value = "${state.guards.count { it.hasLocation() }}",
                        subtitle = "${pendingLeaves.size} leaves • ${openComplaints.size} alerts",
                        icon = Icons.Rounded.LocationOn,
                        highlight = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(OwnerTab.LIVE_OPS) }
                    )
                }
            }
        }

        // Duty Shift Breakdown (Morning / Evening / Night)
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
                        Text("Duty Shifts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                        CompactGoldenButton(
                            text = "Auto Duty Chart",
                            onClick = onAutoCreateWeeklyChart,
                            enabled = state.guards.isNotEmpty(),
                            icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(14.dp)) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DutyShift.entries.forEach { shift ->
                            val count = state.guards.count { it.resolvedShift() == shift }
                            Surface(
                                color = OmzooSoftIvory,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, OmzooGoldBorderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectTab(OwnerTab.GUARDS) }
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(shift.label.removeSuffix(" Shift"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                    Text("$count guards", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooGoldDeep)
                                    Text(shift.timing, style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pending Leaves Quick Action
        if (pendingLeaves.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Leave Requests (${pendingLeaves.size} Pending)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                        pendingLeaves.take(3).forEach { leave ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(leave.guardName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                    Text("${leave.fromDate} → ${leave.toDate}: ${leave.reason}", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                CompactGoldenButton(text = "Approve", onClick = { onReviewLeave(leave.id, true) })
                                OutlinedButton(
                                    onClick = { onReviewLeave(leave.id, false) },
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

        // Open Client Complaints Quick Action
        if (openComplaints.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooAmber)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Client Complaints (${openComplaints.size} Open)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                        openComplaints.take(3).forEach { comp ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${comp.subject} • ${comp.clientName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                    Text(comp.description, style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                CompactGoldenButton(text = "Resolve", onClick = { onResolveComplaint(comp.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerGuardsTab(
    state: CrmUiState.Ready,
    onOpenAddGuard: () -> Unit,
    onUpdateGuardShift: (String, DutyShift) -> Unit,
    onToggleGuardAvailability: (SecurityGuard) -> Unit,
    onDeleteGuard: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var shiftFilter by remember { mutableStateOf<DutyShift?>(null) }

    val filtered = remember(state.guards, query, shiftFilter) {
        state.guards.filter { g ->
            val matchesQuery = query.isBlank() ||
                g.name.contains(query, ignoreCase = true) ||
                g.phone.contains(query, ignoreCase = true) ||
                g.assignedSite.contains(query, ignoreCase = true)
            val matchesShift = shiftFilter == null || g.resolvedShift() == shiftFilter
            matchesQuery && matchesShift
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Guard Bio (${filtered.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                Text("Name, Photo, Phone, Address, Aadhar & Shift", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
            }
            CompactGoldenButton(
                text = "Add Guard",
                onClick = onOpenAddGuard,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("add_guard_btn")
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search guard, phone, or site...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = shiftFilter == null,
                onClick = { shiftFilter = null },
                label = { Text("All Shifts") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OmzooChampagneSoft, selectedLabelColor = OmzooTextBlack)
            )
            DutyShift.entries.forEach { shift ->
                FilterChip(
                    selected = shiftFilter == shift,
                    onClick = { shiftFilter = if (shiftFilter == shift) null else shift },
                    label = { Text(shift.label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OmzooChampagneSoft, selectedLabelColor = OmzooTextBlack)
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No guards found. Tap 'Add Guard' to register your security staff.", color = OmzooTextDarkGrey)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { guard ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                        border = BorderStroke(1.2.dp, OmzooGoldBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GuardAvatarImage(photoBase64 = guard.photoBase64, name = guard.name, size = 54.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(guard.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                    Text("Phone: ${guard.phone} • Aadhar: ${guard.maskedAadhar()}", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                                    Text("Site: ${guard.assignedSite} • ${SecurityDateUtils.formatInr(guard.dailyRate)}/day", style = MaterialTheme.typography.labelSmall, color = OmzooGoldDeep, fontWeight = FontWeight.SemiBold)
                                    Text(guard.address, style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { onDeleteGuard(guard.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete guard", tint = OmzooRose)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DutyShift.entries.forEach { s ->
                                    val isCurrent = guard.resolvedShift() == s
                                    FilterChip(
                                        selected = isCurrent,
                                        onClick = { if (!isCurrent) onUpdateGuardShift(guard.id, s) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OmzooChampagneSoft, selectedLabelColor = OmzooTextBlack),
                                        label = { Text(s.label.removeSuffix(" Shift"), style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                                FilterChip(
                                    selected = guard.available,
                                    onClick = { onToggleGuardAvailability(guard) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OmzooEmerald.copy(alpha = 0.14f),
                                        selectedLabelColor = OmzooEmerald
                                    ),
                                    label = {
                                        Text(
                                            if (guard.available) "Reserve Available" else "Deployed",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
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
private fun OwnerAttendanceTab(
    state: CrmUiState.Ready,
    onMarkAttendance: (SecurityGuard, AttendanceStatus) -> Unit,
    onReplaceAbsentGuard: (GuardAttendance, SecurityGuard) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (state.absentToday.isNotEmpty()) {
            item {
                InstantReplacementCard(
                    absentList = state.absentToday,
                    availableGuards = state.availableReplacementGuards,
                    onReplace = onReplaceAbsentGuard
                )
            }
        }

        item {
            Text(
                text = "Smart Attendance (${state.todayKey})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OmzooTextBlack
            )
        }

        if (state.guards.isEmpty()) {
            item {
                Text("Add guards in Guard Bio first to mark daily attendance.", color = OmzooTextDarkGrey)
            }
        } else {
            items(state.guards, key = { it.id }) { guard ->
                val att = state.todayAttendance.firstOrNull { it.guardId == guard.id }
                val status = att?.resolvedStatus()

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(
                        1.2.dp,
                        when (status) {
                            AttendanceStatus.ABSENT -> OmzooRose
                            AttendanceStatus.LATE -> OmzooAmber
                            else -> OmzooGoldBorder
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GuardAvatarImage(photoBase64 = guard.photoBase64, name = guard.name, size = 44.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(guard.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                Text(
                                    text = "${guard.resolvedShift().label} • ${guard.assignedSite}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                                if (att != null && att.checkInTime.isNotBlank()) {
                                    Text(
                                        text = "In: ${att.checkInTime}${if (att.checkOutTime.isNotBlank()) " • Out: ${att.checkOutTime}" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OmzooGoldDeep
                                    )
                                }
                                if (att != null && att.replacedByGuardName.isNotBlank()) {
                                    Text(
                                        text = "Replaced by: ${att.replacedByGuardName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OmzooEmerald
                                    )
                                }
                            }
                            if (status != null) {
                                Surface(
                                    color = when (status) {
                                        AttendanceStatus.PRESENT, AttendanceStatus.REPLACED -> OmzooEmerald.copy(alpha = 0.14f)
                                        AttendanceStatus.LATE -> OmzooAmber.copy(alpha = 0.14f)
                                        AttendanceStatus.ABSENT -> OmzooRose.copy(alpha = 0.14f)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = status.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when (status) {
                                            AttendanceStatus.PRESENT, AttendanceStatus.REPLACED -> OmzooEmerald
                                            AttendanceStatus.LATE -> OmzooAmber
                                            AttendanceStatus.ABSENT -> OmzooRose
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            AttendanceActionChip(
                                label = "Present",
                                selected = status == AttendanceStatus.PRESENT,
                                activeColor = OmzooEmerald,
                                modifier = Modifier.weight(1f),
                                onClick = { onMarkAttendance(guard, AttendanceStatus.PRESENT) }
                            )
                            AttendanceActionChip(
                                label = "Late",
                                selected = status == AttendanceStatus.LATE,
                                activeColor = OmzooAmber,
                                modifier = Modifier.weight(1f),
                                onClick = { onMarkAttendance(guard, AttendanceStatus.LATE) }
                            )
                            AttendanceActionChip(
                                label = "Absent",
                                selected = status == AttendanceStatus.ABSENT,
                                activeColor = OmzooRose,
                                modifier = Modifier.weight(1f),
                                onClick = { onMarkAttendance(guard, AttendanceStatus.ABSENT) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerDutyChartAndSalaryTab(
    state: CrmUiState.Ready,
    onAutoCreateWeeklyChart: () -> Unit,
    onDownloadDailyPdf: () -> Unit
) {
    val groupedChart = remember(state.dutyCharts) {
        state.dutyCharts.groupBy { it.dateKey }.toSortedMap()
    }
    val totalSalary = state.salarySummaries.sumOf { it.earnedSalary }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Auto Duty Chart Header Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.2.dp, OmzooGoldBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Auto Weekly Duty Chart", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                    Text("Generate a balanced 7-day shift roster for all guards in 1 click.", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        GoldenGradientButton(
                            text = "Auto Create 7-Day Chart",
                            onClick = onAutoCreateWeeklyChart,
                            enabled = state.guards.isNotEmpty(),
                            modifier = Modifier.weight(1f).testTag("auto_duty_chart_btn")
                        )
                        OutlinedButton(
                            onClick = onDownloadDailyPdf,
                            border = BorderStroke(1.2.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(44.dp).testTag("download_pdf_btn")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", color = OmzooTextBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Auto Salary Breakdown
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
                            Text("Auto Salary Calculation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                            Text("Computed live from Present (100%) & Late (85%) attendance", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
                        }
                        Text(
                            text = SecurityDateUtils.formatInr(totalSalary),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OmzooGoldDeep
                        )
                    }
                    if (state.salarySummaries.isEmpty()) {
                        Text("No guards registered yet.", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                    } else {
                        state.salarySummaries.forEach { sal ->
                            Surface(
                                color = OmzooSoftIvory,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sal.guard.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                                        Text(
                                            text = "${sal.presentDays}P • ${sal.lateDays}L • ${sal.absentDays}A  (${SecurityDateUtils.formatInr(sal.guard.dailyRate)}/day)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OmzooTextDarkGrey
                                        )
                                    }
                                    Text(
                                        text = SecurityDateUtils.formatInr(sal.earnedSalary),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OmzooEmerald
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Weekly Duty Chart Schedule Entries
        if (groupedChart.isNotEmpty()) {
            item {
                Text("Weekly Roster (${state.dutyCharts.size} slots)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
            }
            groupedChart.forEach { (dateKey, entries) ->
                item(key = "day_$dateKey") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                        border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${entries.firstOrNull()?.dayLabel ?: dateKey} ($dateKey)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OmzooGoldDeep
                            )
                            entries.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${item.guardName} • ${item.siteName}", style = MaterialTheme.typography.bodySmall, color = OmzooTextBlack, modifier = Modifier.weight(1f))
                                    Text(item.resolvedShift().label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = OmzooTextDarkGrey)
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
private fun OwnerMapLeavesComplaintsTab(
    state: CrmUiState.Ready,
    onReviewLeave: (String, Boolean) -> Unit,
    onResolveComplaint: (String) -> Unit,
    onResolveSos: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            LiveSecurityMapCard(
                title = "All Guards Live Tracking Map",
                guards = state.guards,
                activeSosAlerts = state.activeSosAlerts
            )
        }

        // Leave Management
        item {
            Text("Leave Management (${state.leaves.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
        }
        if (state.leaves.isEmpty()) {
            item { Text("No leave requests yet.", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey) }
        } else {
            items(state.leaves, key = { it.id }) { leave ->
                val status = leave.resolvedStatus()
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.1.dp, OmzooGoldBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(leave.guardName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                            Text(
                                text = status.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when (status) {
                                    LeaveStatus.APPROVED -> OmzooEmerald
                                    LeaveStatus.REJECTED -> OmzooRose
                                    LeaveStatus.PENDING -> OmzooAmber
                                }
                            )
                        }
                        Text("${leave.fromDate} → ${leave.toDate} • ${leave.reason}", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                        if (status == LeaveStatus.PENDING) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CompactGoldenButton(text = "Approve", onClick = { onReviewLeave(leave.id, true) })
                                OutlinedButton(
                                    onClick = { onReviewLeave(leave.id, false) },
                                    border = BorderStroke(1.dp, OmzooRose)
                                ) {
                                    Text("Reject", color = OmzooRose)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Client Complaints
        item {
            Text("Client Complaints (${state.complaints.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
        }
        if (state.complaints.isEmpty()) {
            item { Text("No client complaints reported.", style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey) }
        } else {
            items(state.complaints, key = { it.id }) { comp ->
                val resolved = comp.resolvedStatus() == ComplaintStatus.RESOLVED
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.1.dp, if (resolved) OmzooGoldBorderSubtle else OmzooAmber)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${comp.subject} • ${comp.clientName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                            Text(comp.description, style = MaterialTheme.typography.bodySmall, color = OmzooTextDarkGrey)
                            if (comp.guardName.isNotBlank()) {
                                Text("Guard: ${comp.guardName} (${comp.siteName})", style = MaterialTheme.typography.labelSmall, color = OmzooGoldDeep)
                            }
                        }
                        if (!resolved) {
                            CompactGoldenButton(text = "Resolve", onClick = { onResolveComplaint(comp.id) })
                        } else {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Resolved", tint = OmzooEmerald)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstantReplacementCard(
    absentList: List<GuardAttendance>,
    availableGuards: List<SecurityGuard>,
    onReplace: (GuardAttendance, SecurityGuard) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.5.dp, OmzooRose)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = OmzooRose)
                Text(
                    text = "Instant Replacement Needed (${absentList.size} Absent)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OmzooRose
                )
            }
            absentList.forEach { absent ->
                Surface(
                    color = OmzooSoftIvory,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${absent.guardName} is ABSENT at ${absent.siteName} (${absent.resolvedShift().label})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                        if (availableGuards.isEmpty()) {
                            Text(
                                text = "No reserve guards available right now. Mark a guard as Reserve Available in Guard Bio.",
                                style = MaterialTheme.typography.labelSmall,
                                color = OmzooTextDarkGrey
                            )
                        } else {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                availableGuards.forEach { rep ->
                                    CompactGoldenButton(
                                        text = "Replace: ${rep.name}",
                                        onClick = { onReplace(absent, rep) },
                                        modifier = Modifier.testTag("replace_${absent.guardId}_with_${rep.id}")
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

@Composable
private fun OwnerKpiTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    highlight: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (highlight) {
                    Modifier
                        .background(OmzooGoldHighlightGradient)
                        .border(1.3.dp, OmzooGoldPrimary, shape)
                } else {
                    Modifier
                        .background(OmzooPureWhite)
                        .border(1.2.dp, OmzooGoldBorder, shape)
                }
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = OmzooTextDarkGrey)
                Icon(icon, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
            }
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = OmzooTextBlack, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AttendanceActionChip(
    label: String,
    selected: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) activeColor.copy(alpha = 0.16f) else OmzooPureWhite,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) activeColor else OmzooGoldBorderSubtle),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeColor else OmzooTextDarkGrey
            )
        }
    }
}
