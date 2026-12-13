package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AttendanceStatus
import com.example.data.model.LeaveStatus
import com.example.data.model.SecurityGuard
import com.example.data.model.UserRole
import com.example.data.util.SecurityDateUtils
import com.example.ui.components.CompactGoldenButton
import com.example.ui.components.GoldenGradientButton
import com.example.ui.components.GuardAvatarImage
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

private enum class PendingLocationAction {
    SHARE_LOCATION,
    SOS_EMERGENCY
}

@Composable
fun GuardDashboardScreen(
    state: CrmUiState.Ready,
    onSelectGuardProfile: (String) -> Unit,
    onCheckIn: (SecurityGuard) -> Unit,
    onCheckOut: (SecurityGuard) -> Unit,
    onShareLocation: (SecurityGuard) -> Unit,
    onStopSharingLocation: (SecurityGuard) -> Unit,
    onTriggerSos: (SecurityGuard) -> Unit,
    onOpenApplyLeave: (SecurityGuard) -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onLocationPermissionDenied: () -> Unit
) {
    val context = LocalContext.current
    val guard = state.selectedGuardForRole
    var pendingAction by remember { mutableStateOf<PendingLocationAction?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val targetGuard = guard
        val action = pendingAction
        pendingAction = null

        if (targetGuard != null) {
            when (action) {
                PendingLocationAction.SHARE_LOCATION -> {
                    if (granted) onShareLocation(targetGuard)
                    else onLocationPermissionDenied()
                }
                PendingLocationAction.SOS_EMERGENCY -> {
                    // Never block emergency SOS even if location permission is denied
                    onTriggerSos(targetGuard)
                }
                null -> Unit
            }
        }
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun requestOrExecuteLocationAction(action: PendingLocationAction, targetGuard: SecurityGuard) {
        if (hasLocationPermission()) {
            when (action) {
                PendingLocationAction.SHARE_LOCATION -> onShareLocation(targetGuard)
                PendingLocationAction.SOS_EMERGENCY -> onTriggerSos(targetGuard)
            }
        } else {
            pendingAction = action
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    if (guard == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OmzooPureWhite)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.3.dp, OmzooGoldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        tint = OmzooGoldDeep,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "No Guard Registered Yet",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OmzooTextBlack
                    )
                    Text(
                        text = if (state.isStaffSession) {
                            "Ask your OMZOO Owner to add your Guard Bio in the Owner Dashboard."
                        } else {
                            "Ask the OMZOO Owner to add your Guard Bio in the Owner Dashboard, or switch to Owner Portal to register guards."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = OmzooTextDarkGrey
                    )
                    if (!state.isStaffSession) {
                        GoldenGradientButton(
                            text = "Open Owner Portal",
                            onClick = { onSwitchRole(UserRole.OWNER) },
                            modifier = Modifier.testTag("guard_empty_switch_owner_btn")
                        )
                    }
                }
            }
        }
        return
    }

    val todayAtt = state.todayAttendance.firstOrNull { it.guardId == guard.id }
    val todayChart = state.dutyCharts.firstOrNull { it.guardId == guard.id && it.dateKey == state.todayKey }
    val myCharts = remember(state.dutyCharts, guard.id) {
        state.dutyCharts.filter { it.guardId == guard.id }.sortedBy { it.dateKey }
    }
    val mySalary = remember(state.salarySummaries, guard.id) {
        state.salarySummaries.firstOrNull { it.guard.id == guard.id }
    }
    val myLeaves = remember(state.leaves, guard.id) {
        state.leaves.filter { it.guardId == guard.id }
    }
    val myActiveSos = remember(state.activeSosAlerts, guard.id) {
        state.activeSosAlerts.filter { it.guardId == guard.id }
    }

    val activeShift = todayChart?.resolvedShift() ?: guard.resolvedShift()
    val activeSite = todayChart?.siteName?.ifBlank { guard.assignedSite } ?: guard.assignedSite

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(OmzooPureWhite)
    ) {
        // Guard Profile Switcher (if multiple guards registered)
        if (state.guards.size > 1) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Active Guard Profile",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OmzooGoldDeep
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.guards.forEach { g ->
                            val selected = g.id == guard.id
                            Surface(
                                color = if (selected) OmzooChampagneSoft else OmzooPureWhite,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) OmzooGoldBorder else OmzooGoldBorderSubtle
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectGuardProfile(g.id) }
                                    .testTag("guard_select_${g.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    GuardAvatarImage(photoBase64 = g.photoBase64, name = g.name, size = 28.dp)
                                    Text(
                                        text = g.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = OmzooTextBlack
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Big Red SOS Emergency Alert Button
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
                    if (myActiveSos.isNotEmpty()) {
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
                                Text(
                                    text = "SOS ACTIVE: Owner has been alerted with your location.",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooRose
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { requestOrExecuteLocationAction(PendingLocationAction.SOS_EMERGENCY, guard) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OmzooRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .testTag("guard_sos_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "SOS Emergency Alert",
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "SOS EMERGENCY ALERT",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Tap immediately to alert OMZOO Owner + GPS",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }
        }

        // 1. Duty Alert — Today Duty Time + Site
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GuardAvatarImage(photoBase64 = guard.photoBase64, name = guard.name, size = 56.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TODAY'S DUTY ALERT",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = OmzooGoldDeep
                            )
                            Text(
                                text = guard.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                            Text(
                                text = "${state.todayKey} • ${guard.phone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OmzooTextDarkGrey
                            )
                        }
                    }

                    Surface(
                        color = OmzooPureWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Site: ${activeSite.ifBlank { "Unassigned Site" }}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                            Text(
                                text = "Duty Time: ${activeShift.timing} (${activeShift.label})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OmzooGoldDeep
                            )
                            if (guard.clientName.isNotBlank()) {
                                Text(
                                    text = "Client: ${guard.clientName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Smart Attendance — Check-in / Check-out
        item {
            val status = todayAtt?.resolvedStatus()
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.FactCheck, contentDescription = null, tint = OmzooGoldDeep)
                            Text(
                                text = "Smart Attendance",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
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

                    Text(
                        text = if (todayAtt == null) {
                            "Not checked in yet today (${state.todayKey})."
                        } else {
                            buildString {
                                if (todayAtt.checkInTime.isNotBlank()) append("Check-In: ${todayAtt.checkInTime}")
                                else append("Status: ${todayAtt.resolvedStatus().label}")
                                if (todayAtt.checkOutTime.isNotBlank()) append("  •  Check-Out: ${todayAtt.checkOutTime}")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GoldenGradientButton(
                            text = if (todayAtt?.checkInTime.isNullOrBlank()) "Check-In" else "Checked In",
                            onClick = { onCheckIn(guard) },
                            enabled = todayAtt == null || todayAtt.resolvedStatus() == AttendanceStatus.ABSENT || todayAtt.checkInTime.isBlank(),
                            icon = { Icon(Icons.Rounded.Login, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.weight(1f).testTag("guard_checkin_btn")
                        )
                        OutlinedButton(
                            onClick = { onCheckOut(guard) },
                            enabled = todayAtt != null && todayAtt.checkInTime.isNotBlank() && todayAtt.checkOutTime.isBlank(),
                            border = BorderStroke(1.2.dp, OmzooGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("guard_checkout_btn")
                        ) {
                            Icon(Icons.Rounded.Logout, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (!todayAtt?.checkOutTime.isNullOrBlank()) "Checked Out" else "Check-Out",
                                color = OmzooTextBlack,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 3. Live Location Tracking — Share My Location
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = OmzooGoldDeep)
                            Text(
                                text = "Live Location Tracking",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                        }
                        Surface(
                            color = if (guard.sharingLocation) OmzooEmerald.copy(alpha = 0.14f) else OmzooChampagneSoft,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (guard.sharingLocation) "SHARING LIVE" else "PAUSED",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (guard.sharingLocation) OmzooEmerald else OmzooGoldDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = if (guard.hasLocation()) {
                            String.format(
                                Locale.US,
                                "Last GPS: %.5f, %.5f • %s",
                                guard.lastLat,
                                guard.lastLng,
                                SecurityDateUtils.formatDateTime(guard.lastLocationEpochMs)
                            )
                        } else {
                            "Tap 'Share My Location' to send your live GPS pin to Owner and Client dashboards."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GoldenGradientButton(
                            text = "Share My Location",
                            onClick = { requestOrExecuteLocationAction(PendingLocationAction.SHARE_LOCATION, guard) },
                            icon = { Icon(Icons.Rounded.GpsFixed, contentDescription = null, tint = OmzooTextBlack, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.weight(1f).testTag("share_location_btn")
                        )
                        if (guard.sharingLocation) {
                            OutlinedButton(
                                onClick = { onStopSharingLocation(guard) },
                                border = BorderStroke(1.2.dp, OmzooRose),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(44.dp).testTag("pause_location_btn")
                            ) {
                                Icon(Icons.Rounded.PauseCircleOutline, contentDescription = null, tint = OmzooRose, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Pause", color = OmzooRose, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 4. Duty Shift — My Shift
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.2.dp, OmzooGoldBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = OmzooChampagneSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, OmzooGoldBorder)
                    ) {
                        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = OmzooGoldDeep)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("My Duty Shift", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                        Text(activeShift.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                        Text("${activeShift.timing} • Site: $activeSite", style = MaterialTheme.typography.bodySmall, color = OmzooGoldDeep)
                    }
                }
            }
        }

        // 5. Auto Salary — My Salary View
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.2.dp, OmzooGoldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = OmzooGoldDeep)
                            Text("My Salary View", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                        }
                        Text(
                            text = SecurityDateUtils.formatInr(mySalary?.earnedSalary ?: 0.0),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OmzooEmerald
                        )
                    }
                    val present = mySalary?.presentDays ?: 0
                    val late = mySalary?.lateDays ?: 0
                    val absent = mySalary?.absentDays ?: 0
                    Text(
                        text = "Present: $present day(s) • Late (85%): $late day(s) • Absent: $absent day(s) • Rate: ${SecurityDateUtils.formatInr(guard.dailyRate)}/day",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                }
            }
        }

        // 6. Auto Duty Chart — My Duty Chart
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.2.dp, OmzooGoldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = OmzooGoldDeep)
                        Text(
                            text = "My Duty Chart (${myCharts.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                    }

                    if (myCharts.isEmpty()) {
                        Text(
                            text = "No weekly duty chart slots published yet. Owner can auto-create the weekly chart in 1 click.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )
                    } else {
                        myCharts.take(7).forEach { entry ->
                            Surface(
                                color = OmzooSoftIvory,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${entry.dayLabel} (${entry.dateKey})",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooTextBlack
                                        )
                                        Text(
                                            text = entry.siteName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextDarkGrey
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = entry.resolvedShift().label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooGoldDeep
                                        )
                                        Text(
                                            text = entry.shiftTime,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OmzooTextDarkGrey
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Leave Management — Apply Leave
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = OmzooGoldDeep)
                            Text(
                                text = "Leave Management",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                        }
                        CompactGoldenButton(
                            text = "Apply Leave",
                            onClick = { onOpenApplyLeave(guard) },
                            modifier = Modifier.testTag("apply_leave_btn")
                        )
                    }

                    if (myLeaves.isEmpty()) {
                        Text(
                            text = "No leave requests submitted yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )
                    } else {
                        myLeaves.forEach { leave ->
                            val lStatus = leave.resolvedStatus()
                            Surface(
                                color = OmzooSoftIvory,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${leave.fromDate} → ${leave.toDate}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooTextBlack
                                        )
                                        Text(
                                            text = leave.reason,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextDarkGrey,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        color = when (lStatus) {
                                            LeaveStatus.APPROVED -> OmzooEmerald.copy(alpha = 0.14f)
                                            LeaveStatus.REJECTED -> OmzooRose.copy(alpha = 0.14f)
                                            LeaveStatus.PENDING -> OmzooAmber.copy(alpha = 0.14f)
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = lStatus.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = when (lStatus) {
                                                LeaveStatus.APPROVED -> OmzooEmerald
                                                LeaveStatus.REJECTED -> OmzooRose
                                                LeaveStatus.PENDING -> OmzooAmber
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
}
