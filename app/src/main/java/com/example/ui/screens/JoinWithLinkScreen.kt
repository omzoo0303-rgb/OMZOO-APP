package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BusinessMode
import com.example.data.model.ShopBrand
import com.example.data.model.UserRole
import com.example.data.repository.CrmRepository
import com.example.ui.components.OmzooBrandHeader
import com.example.ui.theme.OmzooChampagneHeaderGradient
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldBorderSubtle
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooGoldGradient
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRoyalGoldButtonGradient
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@Composable
fun JoinWithLinkScreen(
    initialError: String? = null,
    onBack: () -> Unit,
    onStaffJoined: (BusinessMode, ShopBrand, UserRole) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val databaseId = context.getString(R.string.firestore_database_id)
    val db = remember { FirebaseFirestore.getInstance(databaseId) }
    val repo = remember { CrmRepository(db) }

    var inviteLinkInput by remember { mutableStateOf("") }
    var ownerCodeInput by remember { mutableStateOf("") }
    var selectedStaffRole by remember { mutableStateOf(UserRole.WAITER) }
    var selectedStaffMode by remember { mutableStateOf(BusinessMode.HOSPITALITY) }
    var selectedStaffBrand by remember { mutableStateOf(ShopBrand.ICECREAM) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember(initialError) { mutableStateOf(initialError) }

    androidx.activity.compose.BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OmzooChampagneHeaderGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 500.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Surface(
                        color = OmzooPureWhite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.1.dp, OmzooGoldBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onBack)
                            .testTag("back_to_home_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
                            Text("Back", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = OmzooTextBlack)
                        }
                    }
                }

                OmzooBrandHeader(
                    badgeText = "STAFF PORTAL",
                    subtitle = "Join Owner's Team via Invite Link or Code"
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Join With Link / Code",
                                style = MaterialTheme.typography.headlineSmall,
                                color = OmzooTextBlack,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Ask your Owner for Invite Link or 6-Digit Owner Code",
                                style = MaterialTheme.typography.bodySmall,
                                color = OmzooTextDarkGrey
                            )
                        }

                        // Input Box 1: PASTE OWNER LINK HERE
                        OutlinedTextField(
                            value = inviteLinkInput,
                            onValueChange = { inviteLinkInput = it; errorMessage = null },
                            label = { Text("1. Paste Owner Link Here") },
                            placeholder = { Text("https://omzoo.app/join/ABC123") },
                            leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, tint = OmzooGoldDeep) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedTextColor = OmzooTextBlack,
                                unfocusedTextColor = OmzooTextBlack,
                                focusedBorderColor = OmzooGoldDeep,
                                unfocusedBorderColor = OmzooGoldBorderSubtle,
                                focusedLabelColor = OmzooGoldDeep,
                                unfocusedLabelColor = OmzooTextDarkGrey,
                                cursorColor = OmzooGoldDeep
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("paste_owner_link_input")
                        )

                        // Input Box 2: OR ENTER OWNER CODE
                        OutlinedTextField(
                            value = ownerCodeInput,
                            onValueChange = { ownerCodeInput = it.filter { ch -> ch.isDigit() }.take(6); errorMessage = null },
                            label = { Text("2. Or Enter Owner Code (6-Digit)") },
                            placeholder = { Text("458921") },
                            leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = OmzooGoldDeep) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedTextColor = OmzooTextBlack,
                                unfocusedTextColor = OmzooTextBlack,
                                focusedBorderColor = OmzooGoldDeep,
                                unfocusedBorderColor = OmzooGoldBorderSubtle,
                                focusedLabelColor = OmzooGoldDeep,
                                unfocusedLabelColor = OmzooTextDarkGrey,
                                cursorColor = OmzooGoldDeep
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("enter_owner_code_input")
                        )

                        Text("Select Your Staff Role", style = MaterialTheme.typography.labelMedium, color = OmzooTextDarkGrey)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                Triple(BusinessMode.SECURITY, ShopBrand.ICECREAM, UserRole.GUARD),
                                Triple(BusinessMode.HOSPITALITY, ShopBrand.ICECREAM, UserRole.WAITER),
                                Triple(BusinessMode.HOSPITALITY, ShopBrand.ICECREAM, UserRole.KITCHEN),
                                Triple(BusinessMode.HOSPITALITY, ShopBrand.ICECREAM, UserRole.DELIVERY),
                                Triple(BusinessMode.SHOPS, ShopBrand.ICECREAM, UserRole.SHOP_STAFF),
                                Triple(BusinessMode.SHOPS, ShopBrand.GROCERY, UserRole.GROCERY_STAFF)
                            ).forEach { (m, b, r) ->
                                val selected = selectedStaffRole == r && selectedStaffMode == m
                                val labelText = when {
                                    m == BusinessMode.SHOPS && r == UserRole.SHOP_STAFF -> "Shop's (Icecream / Colddrink) • ${r.label}"
                                    m == BusinessMode.SHOPS && r == UserRole.GROCERY_STAFF -> "Shop's (Grocery) • ${r.label}"
                                    else -> "${m.label} • ${r.label}"
                                }
                                Surface(
                                    color = if (selected) OmzooChampagneSoft else OmzooPureWhite,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.1.dp, if (selected) OmzooGoldDeep else OmzooGoldBorderSubtle),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            selectedStaffMode = m
                                            selectedStaffBrand = b
                                            selectedStaffRole = r
                                        }
                                        .testTag("join_role_${r.name.lowercase()}")
                                ) {
                                    Text(
                                        text = labelText,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = OmzooTextBlack,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        if (errorMessage != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = errorMessage!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        // Button: JOIN NOW
                        Button(
                            onClick = {
                                val link = inviteLinkInput.trim()
                                val code = ownerCodeInput.trim()
                                val query = code.ifBlank { link }
                                if (query.isBlank()) {
                                    errorMessage = "Please paste owner link or enter 6-digit owner code."
                                    return@Button
                                }
                                isLoading = true
                                errorMessage = null
                                scope.launch {
                                    repo.findOwnerByCodeOrToken(query)
                                        .onSuccess { ownerProfile ->
                                            isLoading = false
                                            if (ownerProfile != null && ownerProfile.userId.isNotBlank()) {
                                                val resolvedBrand = if (selectedStaffMode == BusinessMode.SHOPS &&
                                                    selectedStaffRole == UserRole.SHOP_STAFF &&
                                                    ownerProfile.resolvedShopBrand() == ShopBrand.COLDDRINK
                                                ) {
                                                    ShopBrand.COLDDRINK
                                                } else {
                                                    selectedStaffBrand
                                                }
                                                val prefs = context.getSharedPreferences("omzoo_staff_prefs", Context.MODE_PRIVATE)
                                                prefs.edit()
                                                    .putString("staff_token", ownerProfile.inviteLinkToken)
                                                    .putString("staff_owner_uid", ownerProfile.userId)
                                                    .putString("staff_business_name", ownerProfile.businessName)
                                                    .putString("staff_mode", selectedStaffMode.name)
                                                    .putString("staff_brand", resolvedBrand.name)
                                                    .putString("staff_role", selectedStaffRole.name)
                                                    .apply()

                                                onStaffJoined(selectedStaffMode, resolvedBrand, selectedStaffRole)
                                            } else {
                                                errorMessage = "Invalid Link / Code, Ask Owner For New Link"
                                            }
                                        }
                                        .onFailure {
                                            isLoading = false
                                            errorMessage = "Invalid Link / Code, Ask Owner For New Link"
                                        }
                                }
                            },
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("join_now_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(OmzooRoyalGoldButtonGradient, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = OmzooTextBlack, strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = "JOIN NOW",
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
    }
}
