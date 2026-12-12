package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.DutyShift
import com.example.data.model.SecurityGuard
import com.example.data.model.UserWorkspaceProfile
import com.example.data.util.PhotoEncodingUtils
import com.example.data.util.SecurityDateUtils
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import kotlinx.coroutines.launch

@Composable
private fun goldChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = OmzooChampagneSoft,
    selectedLabelColor = OmzooTextBlack,
    containerColor = OmzooPureWhite,
    labelColor = OmzooTextDarkGrey
)

@Composable
fun AddGuardDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        phone: String,
        address: String,
        aadhar: String,
        photoBase64: String,
        shift: DutyShift,
        assignedSite: String,
        clientName: String,
        dailyRate: Double
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var aadhar by remember { mutableStateOf("") }
    var assignedSite by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var dailyRateText by remember { mutableStateOf("600") }
    var shift by remember { mutableStateOf(DutyShift.MORNING) }
    var photoBase64 by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = PhotoEncodingUtils.encodeUriToBase64Thumbnail(context, uri)
                if (encoded != null) {
                    photoBase64 = encoded
                } else {
                    error = "Could not load selected photo."
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = {
            Text("Add Guard Bio", color = OmzooTextBlack, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GuardAvatarImage(
                        photoBase64 = photoBase64,
                        name = name.ifBlank { "G" },
                        size = 56.dp
                    )
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.dp, OmzooGoldBorder),
                        modifier = Modifier.weight(1f).testTag("pick_guard_photo_btn")
                    ) {
                        Icon(
                            Icons.Rounded.AddAPhoto,
                            contentDescription = "Pick Guard Photo",
                            tint = OmzooGoldDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (photoBase64.isBlank()) "Select Guard Photo" else "Change Photo",
                            color = OmzooTextBlack
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Guard Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("guard_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; error = null },
                    label = { Text("Phone Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("guard_phone_input")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; error = null },
                    label = { Text("Address *") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("guard_address_input")
                )
                OutlinedTextField(
                    value = aadhar,
                    onValueChange = { aadhar = it.filter { ch -> ch.isDigit() || ch == '-' || ch == ' ' }.take(16); error = null },
                    label = { Text("Aadhar Number *") },
                    placeholder = { Text("12-digit Aadhar") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("guard_aadhar_input")
                )
                OutlinedTextField(
                    value = assignedSite,
                    onValueChange = { assignedSite = it; error = null },
                    label = { Text("Duty Site *") },
                    placeholder = { Text("e.g. Gate 1 - Metro Plaza") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("guard_site_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it },
                        label = { Text("Client Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dailyRateText,
                        onValueChange = { dailyRateText = it },
                        label = { Text("Daily ₹ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }
                Text("Duty Shift", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DutyShift.entries.forEach { s ->
                        FilterChip(
                            selected = shift == s,
                            onClick = { shift = s },
                            colors = goldChipColors(),
                            label = { Text(s.label.removeSuffix(" Shift"), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Save Guard",
                onClick = {
                    val digits = aadhar.filter { it.isDigit() }
                    val rate = dailyRateText.toDoubleOrNull()
                    when {
                        name.isBlank() -> error = "Guard name is required"
                        phone.isBlank() -> error = "Phone number is required"
                        address.isBlank() -> error = "Address is required"
                        digits.length < 4 -> error = "Enter valid Aadhar number"
                        assignedSite.isBlank() -> error = "Duty site is required"
                        rate == null || rate < 0.0 -> error = "Enter valid daily salary rate"
                        else -> onConfirm(name, phone, address, aadhar, photoBase64, shift, assignedSite, clientName, rate)
                    }
                },
                modifier = Modifier.testTag("save_guard_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun ApplyLeaveDialog(
    guard: SecurityGuard,
    onDismiss: () -> Unit,
    onConfirm: (fromDate: String, toDate: String, reason: String) -> Unit
) {
    var fromDate by remember { mutableStateOf(SecurityDateUtils.dateKeyOffset(1)) }
    var toDate by remember { mutableStateOf(SecurityDateUtils.dateKeyOffset(1)) }
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Apply Leave • ${guard.name}", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fromDate,
                    onValueChange = { fromDate = it; error = null },
                    label = { Text("From Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = toDate,
                    onValueChange = { toDate = it; error = null },
                    label = { Text("To Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it; error = null },
                    label = { Text("Reason for Leave *") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("leave_reason_input")
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Submit Leave",
                onClick = {
                    when {
                        fromDate.isBlank() || toDate.isBlank() -> error = "Dates are required"
                        reason.isBlank() -> error = "Please enter leave reason"
                        else -> onConfirm(fromDate, toDate, reason)
                    }
                },
                modifier = Modifier.testTag("submit_leave_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun WriteComplaintDialog(
    defaultClientName: String,
    guards: List<SecurityGuard>,
    initialGuard: SecurityGuard?,
    onDismiss: () -> Unit,
    onConfirm: (clientName: String, guard: SecurityGuard?, siteName: String, subject: String, description: String) -> Unit
) {
    var clientName by remember { mutableStateOf(defaultClientName.ifBlank { initialGuard?.clientName ?: "" }) }
    var selectedGuard by remember { mutableStateOf(initialGuard ?: guards.firstOrNull()) }
    var siteName by remember { mutableStateOf(initialGuard?.assignedSite ?: "") }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = { Text("Write Complaint", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it; error = null },
                    label = { Text("Client / Company Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (guards.isNotEmpty()) {
                    Text("Select Guard (optional)", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        guards.forEach { g ->
                            FilterChip(
                                selected = selectedGuard?.id == g.id,
                                onClick = {
                                    selectedGuard = g
                                    if (siteName.isBlank()) siteName = g.assignedSite
                                },
                                colors = goldChipColors(),
                                label = { Text(g.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = siteName,
                    onValueChange = { siteName = it },
                    label = { Text("Site / Gate Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it; error = null },
                    label = { Text("Complaint Subject *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("complaint_subject_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; error = null },
                    label = { Text("Complaint Details *") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("complaint_desc_input")
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Submit Complaint",
                onClick = {
                    when {
                        clientName.isBlank() -> error = "Client name is required"
                        subject.isBlank() -> error = "Subject is required"
                        description.isBlank() -> error = "Complaint description is required"
                        else -> onConfirm(clientName, selectedGuard, siteName, subject, description)
                    }
                },
                modifier = Modifier.testTag("submit_complaint_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = OmzooTextDarkGrey) }
        }
    )
}

@Composable
fun OwnerLockDialog(
    profile: UserWorkspaceProfile,
    errorText: String?,
    onUnlock: (mobile: String, password: String) -> Unit,
    onContinueWithGoogle: () -> Unit
) {
    var mobile by remember { mutableStateOf(profile.mobileNumber) }
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = {},
        containerColor = OmzooPureWhite,
        title = { Text("Verify Owner Access", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Confirm your Owner mobile & password for ${profile.businessName}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OmzooTextDarkGrey
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("Mobile Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Owner Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                OutlinedButton(
                    onClick = onContinueWithGoogle,
                    border = BorderStroke(1.dp, OmzooGoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Verify with Google Session", color = OmzooTextBlack)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Unlock",
                onClick = { onUnlock(mobile, password) }
            )
        }
    )
}
