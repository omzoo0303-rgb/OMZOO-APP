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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.ComplaintStatus
import com.example.data.model.SecurityGuard
import com.example.data.model.UserRole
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
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRose
import com.example.ui.theme.OmzooSoftIvory
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import com.example.ui.viewmodel.CrmUiState

@Composable
fun ClientDashboardScreen(
    state: CrmUiState.Ready,
    onSelectClientGuard: (String) -> Unit,
    onOpenWriteComplaint: (SecurityGuard?) -> Unit,
    onSwitchRole: (UserRole) -> Unit
) {
    val guard = state.selectedClientGuard
    val todayAtt = remember(state.todayAttendance, guard?.id) {
        if (guard == null) null
        else state.todayAttendance.firstOrNull { it.guardId == guard.id }
    }
    val replacementGuard = remember(state.guards, todayAtt?.replacedByGuardId) {
        val repId = todayAtt?.replacedByGuardId.orEmpty()
        if (repId.isBlank()) null else state.guards.firstOrNull { it.id == repId }
    }
    val mapGuards = remember(guard, replacementGuard) {
        listOfNotNull(guard, replacementGuard).distinctBy { it.id }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(OmzooPureWhite)
    ) {
        // Site / Guard Selector if multiple guards exist
        if (state.guards.size > 1) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Select Site / Guard",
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
                            val selected = g.id == guard?.id
                            Surface(
                                color = if (selected) OmzooChampagneSoft else OmzooPureWhite,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) OmzooGoldBorder else OmzooGoldBorderSubtle
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectClientGuard(g.id) }
                                    .testTag("client_guard_chip_${g.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    GuardAvatarImage(photoBase64 = g.photoBase64, name = g.name, size = 28.dp)
                                    Column {
                                        Text(
                                            text = g.assignedSite.ifBlank { g.name },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = OmzooTextBlack
                                        )
                                        Text(
                                            text = g.name,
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

        // Guard Live Card (Photo + Details + Today's Status)
        item {
            if (guard == null) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.3.dp, OmzooGoldBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Business,
                            contentDescription = null,
                            tint = OmzooGoldDeep,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No Guard Assigned Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                        Text(
                            text = "Once the OMZOO Owner assigns a guard to your site, their live photo and GPS tracking will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )
                        if (!state.isStaffSession) {
                            CompactGoldenButton(
                                text = "Open Owner Portal",
                                onClick = { onSwitchRole(UserRole.OWNER) }
                            )
                        }
                    }
                }
            } else {
                val status = todayAtt?.resolvedStatus()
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
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "MY GUARD LIVE",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooGoldDeep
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

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            GuardAvatarImage(
                                photoBase64 = guard.photoBase64,
                                name = guard.name,
                                size = 76.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = guard.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                Text(
                                    text = "Site: ${guard.assignedSite}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OmzooGoldDeep
                                )
                                Text(
                                    text = "${guard.resolvedShift().label} (${guard.resolvedShift().timing})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = guard.phone,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OmzooTextBlack
                                    )
                                }
                            }
                        }

                        if (replacementGuard != null) {
                            Surface(
                                color = OmzooEmerald.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, OmzooEmerald)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    GuardAvatarImage(
                                        photoBase64 = replacementGuard.photoBase64,
                                        name = replacementGuard.name,
                                        size = 44.dp,
                                        borderColor = OmzooEmerald
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Active Replacement Guard",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooEmerald
                                        )
                                        Text(
                                            text = "${replacementGuard.name} • ${replacementGuard.phone}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OmzooTextBlack
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Guard Live Map
        if (guard != null) {
            item {
                LiveSecurityMapCard(
                    title = "Guard Live Location",
                    guards = mapGuards,
                    activeSosAlerts = state.activeSosAlerts
                )
            }
        }

        // Complaint Section — Write Complaint + Status List
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.3.dp, OmzooGoldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.ReportProblem, contentDescription = null, tint = OmzooGoldDeep)
                        Text(
                            text = "Client Complaint Desk",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                    }
                    Text(
                        text = "Report a guard issue, late arrival, or site concern directly to the OMZOO Security Owner.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                    GoldenGradientButton(
                        text = "Write Complaint",
                        onClick = { onOpenWriteComplaint(guard) },
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = OmzooTextBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("write_complaint_btn")
                    )
                }
            }
        }

        item {
            Text(
                text = "Submitted Complaints (${state.complaints.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OmzooTextBlack
            )
        }

        if (state.complaints.isEmpty()) {
            item {
                Text(
                    text = "No complaints submitted yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OmzooTextDarkGrey
                )
            }
        } else {
            items(state.complaints, key = { it.id }) { comp ->
                val cStatus = comp.resolvedStatus()
                Surface(
                    color = OmzooSoftIvory,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = comp.subject,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                color = if (cStatus == ComplaintStatus.RESOLVED) {
                                    OmzooEmerald.copy(alpha = 0.14f)
                                } else {
                                    OmzooAmber.copy(alpha = 0.14f)
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = cStatus.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (cStatus == ComplaintStatus.RESOLVED) OmzooEmerald else OmzooAmber,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = comp.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )
                        Text(
                            text = listOfNotNull(
                                comp.siteName.takeIf { it.isNotBlank() }?.let { "Site: $it" },
                                comp.guardName.takeIf { it.isNotBlank() }?.let { "Guard: $it" }
                            ).joinToString(" • ").ifBlank { "Client: ${comp.clientName}" },
                            style = MaterialTheme.typography.labelSmall,
                            color = OmzooGoldDeep
                        )
                    }
                }
            }
        }
    }
}
