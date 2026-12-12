package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.SubscriptionPlan
import com.example.ui.components.CompactGoldenButton
import com.example.ui.theme.OmzooChampagneHeaderGradient
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooGoldGradient
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRoyalGoldButtonGradient
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey

@Composable
fun AdminPanelScreen(
    plans: List<SubscriptionPlan>,
    onSavePlan: (
        planId: String?,
        name: String,
        price: Double,
        durationDays: Long,
        description: String,
        features: List<String>,
        active: Boolean,
        upiId: String
    ) -> Unit,
    onDeletePlan: (String) -> Unit,
    onBack: () -> Unit
) {
    var adminPin by remember { mutableStateOf("") }
    var isAuthenticated by remember { mutableStateOf(false) }
    var pinError by remember { mutableStateOf<String?>(null) }

    var editingPlan by remember { mutableStateOf<SubscriptionPlan?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }

    if (!isAuthenticated) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OmzooChampagneHeaderGradient),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                border = BorderStroke(1.2.dp, OmzooGoldBorder),
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(OmzooGoldGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = OmzooTextBlack,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "Admin Panel Access",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = OmzooTextBlack
                    )
                    Text(
                        text = "Enter Admin PIN to manage subscription plans and pricing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )

                    OutlinedTextField(
                        value = adminPin,
                        onValueChange = { adminPin = it; pinError = null },
                        label = { Text("Admin PIN *") },
                        placeholder = { Text("Enter admin pin") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().testTag("admin_pin_input")
                    )

                    if (pinError != null) {
                        Text(pinError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = {
                            if (adminPin == "omzooadmin123" || adminPin == "1234") {
                                isAuthenticated = true
                                pinError = null
                            } else {
                                pinError = "Incorrect Admin PIN (try omzooadmin123)"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_login_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(OmzooRoyalGoldButtonGradient, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Verify Admin PIN", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = OmzooTextBlack)
                        }
                    }

                    TextButton(onClick = onBack) {
                        Text("Back", color = OmzooTextDarkGrey)
                    }
                }
            }
        }
        return
    }

    // Authenticated Admin Dashboard
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OmzooChampagneHeaderGradient)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        border = BorderStroke(1.1.dp, OmzooGoldBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Exit Admin", color = OmzooTextBlack)
                    }

                    CompactGoldenButton(
                        text = "Add New Plan",
                        onClick = {
                            editingPlan = null
                            showEditDialog = true
                        },
                        modifier = Modifier.testTag("add_new_plan_btn")
                    )
                }
            }

            items(plans, key = { it.id }) { plan ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder),
                    modifier = Modifier.fillMaxWidth()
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = plan.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                Text(
                                    text = "₹${plan.price.toInt()} • ${plan.durationDays} Days • Status: ${if (plan.active) "Active" else "Inactive"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = {
                                    editingPlan = plan
                                    showEditDialog = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit Plan", tint = OmzooGoldDeep)
                                }
                                IconButton(onClick = {
                                    onDeletePlan(plan.id)
                                }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Plan", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        Text(
                            text = plan.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )
                    }
                }
            }
        }

        if (showEditDialog) {
            EditPlanDialog(
                plan = editingPlan,
                onDismiss = { showEditDialog = false },
                onSave = { id, name, price, days, desc, feats, active, upi ->
                    onSavePlan(id, name, price, days, desc, feats, active, upi)
                    showEditDialog = false
                }
            )
        }
    }
}

@Composable
private fun EditPlanDialog(
    plan: SubscriptionPlan?,
    onDismiss: () -> Unit,
    onSave: (String?, String, Double, Long, String, List<String>, Boolean, String) -> Unit
) {
    var name by remember { mutableStateOf(plan?.name ?: "") }
    var priceText by remember { mutableStateOf(plan?.price?.toString() ?: "999") }
    var durationText by remember { mutableStateOf(plan?.durationDays?.toString() ?: "30") }
    var description by remember { mutableStateOf(plan?.description ?: "") }
    var featuresText by remember { mutableStateOf(plan?.features?.joinToString("\n") ?: "All Features\nCloud Sync") }
    var active by remember { mutableStateOf(plan?.active ?: true) }
    var upiId by remember { mutableStateOf(plan?.upiId ?: "omzoo.business@oksbi") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = {
            Text(if (plan == null) "Add Subscription Plan" else "Edit Subscription Plan", color = OmzooTextBlack, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Plan Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it; error = null },
                        label = { Text("Price ₹ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it; error = null },
                        label = { Text("Days *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = featuresText,
                    onValueChange = { featuresText = it },
                    label = { Text("Features (one per line)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("UPI ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Plan Active Status", style = MaterialTheme.typography.bodyMedium, color = OmzooTextBlack)
                    Switch(checked = active, onCheckedChange = { active = it })
                }

                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Save Plan",
                onClick = {
                    val price = priceText.toDoubleOrNull()
                    val days = durationText.toLongOrNull()
                    when {
                        name.isBlank() -> error = "Plan name is required"
                        price == null || price < 0 -> error = "Enter valid price"
                        days == null || days <= 0 -> error = "Enter valid duration days"
                        else -> {
                            val feats = featuresText.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                            onSave(plan?.id, name, price, days, description, feats, active, upiId)
                        }
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = OmzooTextDarkGrey)
            }
        }
    )
}
