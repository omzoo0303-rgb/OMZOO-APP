package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.SubscriptionPlan
import com.example.ui.components.CompactGoldenButton
import com.example.ui.components.GoldenGradientButton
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
fun SubscriptionScreen(
    plans: List<SubscriptionPlan>,
    isExpired: Boolean,
    onActivatePlan: (SubscriptionPlan) -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    var selectedPlan by remember { mutableStateOf<SubscriptionPlan?>(null) }
    var isPaying by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OmzooChampagneHeaderGradient),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(OmzooGoldGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = OmzooTextBlack,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Text(
                        text = if (isExpired) "Subscription Expired" else "OMZOO CRM Subscription",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = OmzooTextBlack,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (isExpired)
                            "Your monthly subscription has ended. Please renew to continue accessing your owner dashboard."
                        else
                            "Select a subscription plan to activate your business suite.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OmzooTextDarkGrey,
                        textAlign = TextAlign.Center
                    )
                }
            }

            items(plans.filter { it.active }, key = { it.id }) { plan ->
                val isSelected = selectedPlan?.id == plan.id
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(if (isSelected) 2.dp else 1.2.dp, if (isSelected) OmzooGoldDeep else OmzooGoldBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { selectedPlan = plan }
                        .testTag("plan_card_${plan.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = plan.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                            Surface(
                                color = OmzooChampagneSoft,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, OmzooGoldBorder)
                            ) {
                                Text(
                                    text = "₹${plan.price.toInt()} / ${plan.durationDays} Days",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooGoldDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Text(
                            text = plan.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            plan.features.forEach { feature ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = OmzooGoldDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = feature,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OmzooTextBlack
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedPlan != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = OmzooChampagneSoft),
                        border = BorderStroke(1.2.dp, OmzooGoldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Complete UPI Payment",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                            Text(
                                text = "Scan QR or Pay via UPI ID: ${selectedPlan?.upiId}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OmzooTextDarkGrey,
                                textAlign = TextAlign.Center
                            )

                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(OmzooPureWhite)
                                    .border(1.5.dp, OmzooGoldBorder, RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCode,
                                    contentDescription = "UPI QR Code",
                                    tint = OmzooTextBlack,
                                    modifier = Modifier.size(80.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    isPaying = true
                                    onActivatePlan(selectedPlan!!)
                                },
                                enabled = !isPaying,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pay_and_activate_btn")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(OmzooRoyalGoldButtonGradient, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isPaying) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = OmzooTextBlack,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(
                                            text = "Paid ₹${selectedPlan?.price?.toInt()} • Activate Plan",
                                            style = MaterialTheme.typography.labelLarge,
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

            item {
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(onClick = onOpenAdminPanel) {
                    Text("Admin Plan Management", color = OmzooGoldDeep, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
