package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import android.content.Context
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.data.model.BusinessMode
import com.example.data.model.ShopBrand
import com.example.data.model.UserRole
import com.example.data.repository.CrmRepository
import com.example.ui.components.CompactGoldenButton
import com.example.ui.components.OmzooBrandHeader
import com.example.ui.theme.OmzooChampagneHeaderGradient
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldBorderSubtle
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooGoldGradient
import com.example.ui.theme.OmzooGoldPrimary
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRoyalGoldButtonGradient
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import com.example.ui.theme.OmzooTextMutedGrey
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class EntryStep {
    MODE_SELECT,
    BRAND_SELECT,
    ROLE_SELECT,
    LOGIN
}

fun BusinessMode.icon(): ImageVector = when (this) {
    BusinessMode.SECURITY -> Icons.Rounded.Security
    BusinessMode.HOSPITALITY -> Icons.Rounded.Restaurant
    BusinessMode.SHOPS -> Icons.Rounded.Storefront
}

fun ShopBrand.icon(): ImageVector = when (this) {
    ShopBrand.ICECREAM -> Icons.Rounded.Icecream
    ShopBrand.COLDDRINK -> Icons.Rounded.LocalDrink
    ShopBrand.GROCERY -> Icons.Rounded.ShoppingBasket
}

fun UserRole.icon(): ImageVector = when (this) {
    UserRole.OWNER -> Icons.Rounded.AdminPanelSettings
    UserRole.GUARD -> Icons.Rounded.Badge
    UserRole.CLIENT -> Icons.Rounded.Business
    UserRole.WAITER -> Icons.Rounded.PointOfSale
    UserRole.KITCHEN -> Icons.Rounded.RestaurantMenu
    UserRole.DELIVERY -> Icons.Rounded.DeliveryDining
    UserRole.BRANCH_OWNER -> Icons.Rounded.Store
    UserRole.SHOP_STAFF -> Icons.Rounded.Badge
    UserRole.SUPER_OWNER -> Icons.Rounded.WorkspacePremium
    UserRole.GROCERY_OWNER -> Icons.Rounded.AdminPanelSettings
    UserRole.GROCERY_STAFF -> Icons.Rounded.PointOfSale
}

@Composable
fun AuthScreen(
    onAuthSuccess: (
        mode: BusinessMode,
        brand: ShopBrand,
        role: UserRole,
        mobile: String,
        password: String,
        clientName: String,
        verifyCredentials: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember(context) {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }
    val repo = remember(db) { CrmRepository(db) }

    var entryFlow by rememberSaveable { mutableStateOf<String?>(null) } // null, "OWNER", "JOIN_LINK"
    var joinInitialError by rememberSaveable { mutableStateOf<String?>(null) }
    var checkingSavedStaffToken by remember { mutableStateOf(false) }
    var selectedMode by rememberSaveable { mutableStateOf<BusinessMode?>(null) }
    var selectedBrand by rememberSaveable { mutableStateOf<ShopBrand?>(null) }
    var selectedRole by rememberSaveable { mutableStateOf<UserRole?>(null) }

    val step = when {
        selectedMode == null -> EntryStep.MODE_SELECT
        selectedMode == BusinessMode.SHOPS && selectedBrand == null -> EntryStep.BRAND_SELECT
        selectedRole == null -> EntryStep.ROLE_SELECT
        else -> EntryStep.LOGIN
    }

    BackHandler(enabled = entryFlow != null || selectedMode != null) {
        if (entryFlow == "JOIN_LINK") {
            entryFlow = null
            joinInitialError = null
        } else if (entryFlow == "OWNER") {
            when (step) {
                EntryStep.LOGIN -> selectedRole = null
                EntryStep.ROLE_SELECT -> {
                    if (selectedMode == BusinessMode.SHOPS) {
                        selectedBrand = null
                    } else {
                        selectedMode = null
                    }
                }
                EntryStep.BRAND_SELECT -> selectedMode = null
                EntryStep.MODE_SELECT -> entryFlow = null
            }
        } else {
            entryFlow = null
        }
    }

    if (entryFlow == "JOIN_LINK") {
        JoinWithLinkScreen(
            initialError = joinInitialError,
            onBack = {
                entryFlow = null
                joinInitialError = null
            },
            onStaffJoined = { mode, brand, role ->
                onAuthSuccess(mode, brand, role, "StaffLink", "pass", "", false)
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        OmzooChampagneSoft.copy(alpha = 0.65f),
                        OmzooPureWhite,
                        OmzooPureWhite
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 500.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (entryFlow) {
                    "OWNER" -> {
                        // Owner Flow
                        AnimatedContent(
                            targetState = step,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "omzoo_owner_flow"
                        ) { currentStep ->
                            when (currentStep) {
                                EntryStep.MODE_SELECT -> ModeSelectScreen(
                                    onBack = { entryFlow = null },
                                    onSelectMode = { mode ->
                                        selectedMode = mode
                                        selectedBrand = null
                                        selectedRole = null
                                    }
                                )

                                EntryStep.BRAND_SELECT -> ShopBrandSelectScreen(
                                    onBackToModeSelect = {
                                        selectedMode = null
                                        selectedBrand = null
                                    },
                                    onSelectBrand = { brand ->
                                        selectedBrand = brand
                                        selectedRole = null
                                    }
                                )

                                EntryStep.ROLE_SELECT -> {
                                    val activeMode = selectedMode ?: BusinessMode.SECURITY
                                    val activeBrand = selectedBrand ?: ShopBrand.ICECREAM
                                    RoleSelectScreen(
                                        mode = activeMode,
                                        brand = activeBrand,
                                        onBack = {
                                            if (activeMode == BusinessMode.SHOPS) {
                                                selectedBrand = null
                                            } else {
                                                selectedMode = null
                                            }
                                        },
                                        onSelectRole = { role -> selectedRole = role }
                                    )
                                }

                                EntryStep.LOGIN -> {
                                    val activeMode = selectedMode ?: BusinessMode.SECURITY
                                    val activeBrand = selectedBrand ?: ShopBrand.ICECREAM
                                    val activeRole = selectedRole ?: UserRole.defaultRoleFor(activeMode, activeBrand)
                                    RoleLoginPanel(
                                        mode = activeMode,
                                        brand = activeBrand,
                                        role = activeRole,
                                        onBackToRoleSelect = { selectedRole = null },
                                        onLoginComplete = { mobile, password, clientName, verify ->
                                            onAuthSuccess(activeMode, activeBrand, activeRole, mobile, password, clientName, verify)
                                        }
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        // Home Screen with ONLY 2 Buttons: OWNER LOGIN & JOIN WITH LINK
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OmzooBrandHeader(
                                badgeText = "PORTAL",
                                subtitle = "Select Owner Login or Join with Link"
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
                                            text = "Welcome to OMZOO CRM",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = OmzooTextBlack,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Choose entry mode to continue",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OmzooTextDarkGrey
                                        )
                                    }

                                    // Button 1: OWNER LOGIN
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(OmzooRoyalGoldButtonGradient)
                                            .border(1.4.dp, OmzooGoldBorder, RoundedCornerShape(18.dp))
                                            .clickable { entryFlow = "OWNER" }
                                            .testTag("owner_login_entry_btn")
                                            .padding(horizontal = 20.dp, vertical = 18.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(OmzooPureWhite),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                                    contentDescription = null,
                                                    tint = OmzooTextBlack,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "OWNER LOGIN",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = OmzooTextBlack
                                                )
                                                Text(
                                                    text = "For Business Owner Only (Google / Passcode)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OmzooTextDarkGrey
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = OmzooTextBlack
                                            )
                                        }
                                    }

                                    // Button 2: JOIN WITH LINK
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(OmzooChampagneHeaderGradient)
                                            .border(1.4.dp, OmzooGoldBorder, RoundedCornerShape(18.dp))
                                            .clickable(enabled = !checkingSavedStaffToken) {
                                                val prefs = context.getSharedPreferences("omzoo_staff_prefs", Context.MODE_PRIVATE)
                                                val savedToken = prefs.getString("staff_token", "").orEmpty()
                                                val savedOwnerUid = prefs.getString("staff_owner_uid", "").orEmpty()
                                                val savedModeRaw = prefs.getString("staff_mode", "")
                                                val savedBrandRaw = prefs.getString("staff_brand", "")
                                                val savedRoleRaw = prefs.getString("staff_role", "")

                                                if (savedToken.isNotBlank() && savedOwnerUid.isNotBlank()) {
                                                    checkingSavedStaffToken = true
                                                    scope.launch {
                                                        val verifyResult = repo.verifyStaffInviteToken(savedToken, savedOwnerUid)
                                                        checkingSavedStaffToken = false
                                                        if (verifyResult.getOrNull() == true) {
                                                            val mode = BusinessMode.fromRaw(savedModeRaw)
                                                            val brand = ShopBrand.fromRaw(savedBrandRaw)
                                                            val role = UserRole.fromRaw(savedRoleRaw, mode, brand)
                                                            onAuthSuccess(mode, brand, role, "StaffLink", "pass", "", false)
                                                        } else {
                                                            prefs.edit().clear().apply()
                                                            joinInitialError = "Invalid Link / Code, Ask Owner For New Link"
                                                            entryFlow = "JOIN_LINK"
                                                        }
                                                    }
                                                } else {
                                                    joinInitialError = null
                                                    entryFlow = "JOIN_LINK"
                                                }
                                            }
                                            .testTag("join_with_link_entry_btn")
                                            .padding(horizontal = 20.dp, vertical = 18.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(OmzooGoldGradient),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (checkingSavedStaffToken) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(22.dp),
                                                        color = OmzooTextBlack,
                                                        strokeWidth = 2.dp
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Badge,
                                                        contentDescription = null,
                                                        tint = OmzooTextBlack,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "JOIN WITH LINK",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = OmzooTextBlack
                                                )
                                                Text(
                                                    text = "For Staff Only • Enter via Owner's Invite Link",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OmzooTextDarkGrey
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = OmzooGoldDeep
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
}

@Composable
private fun ModeSelectScreen(
    onBack: () -> Unit,
    onSelectMode: (BusinessMode) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            BackNavChip(
                label = "Back",
                tag = "back_to_portal_btn",
                onClick = onBack
            )
        }

        OmzooBrandHeader(
            badgeText = "CRM",
            subtitle = "Royal Business Suite • Select Your Mode"
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
            border = BorderStroke(1.2.dp, OmzooGoldBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.mode_select_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = OmzooTextBlack,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Choose Security, Restaurant/Hotel/Cafe, or Shop's to continue",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                }

                BusinessMode.entries.forEach { mode ->
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(OmzooChampagneHeaderGradient)
                            .border(1.4.dp, OmzooGoldBorder, shape)
                            .clickable { onSelectMode(mode) }
                            .testTag("entry_mode_${mode.name.lowercase()}")
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(OmzooGoldGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = mode.icon(),
                                    contentDescription = null,
                                    tint = OmzooTextBlack,
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "${mode.number}. ${mode.label}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(OmzooPureWhite)
                                    .border(1.2.dp, OmzooGoldBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Open ${mode.label}",
                                    tint = OmzooGoldDeep,
                                    modifier = Modifier.size(18.dp)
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
private fun ShopBrandSelectScreen(
    onBackToModeSelect: () -> Unit,
    onSelectBrand: (ShopBrand) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            BackNavChip(
                label = "Back to Modes",
                tag = "back_to_modes_btn",
                onClick = onBackToModeSelect
            )
        }

        OmzooBrandHeader(
            badgeText = "SHOPS SUITE",
            subtitle = "Select Shop Brand to Continue"
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
            border = BorderStroke(1.2.dp, OmzooGoldBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BadgeChip(icon = Icons.Rounded.Storefront, label = "Shop Brand Select")
                }

                ShopBrand.entries.forEach { brand ->
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(OmzooChampagneHeaderGradient)
                            .border(1.4.dp, OmzooGoldBorder, shape)
                            .clickable { onSelectBrand(brand) }
                            .testTag("shop_brand_${brand.name.lowercase()}")
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(OmzooGoldGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = brand.icon(),
                                    contentDescription = null,
                                    tint = OmzooTextBlack,
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = brand.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                Text(
                                    text = brand.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(OmzooPureWhite)
                                    .border(1.2.dp, OmzooGoldBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Select ${brand.label}",
                                    tint = OmzooGoldDeep,
                                    modifier = Modifier.size(18.dp)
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
private fun RoleSelectScreen(
    mode: BusinessMode,
    brand: ShopBrand,
    onBack: () -> Unit,
    onSelectRole: (UserRole) -> Unit
) {
    val roles = UserRole.rolesForMode(mode, brand).filter {
        it == UserRole.OWNER ||
            it == UserRole.BRANCH_OWNER ||
            it == UserRole.SUPER_OWNER ||
            it == UserRole.GROCERY_OWNER
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            BackNavChip(
                label = if (mode == BusinessMode.SHOPS) "Back to Brands" else "Back to Modes",
                tag = "back_to_previous_btn",
                onClick = onBack
            )
        }

        OmzooBrandHeader(
            badgeText = mode.label.uppercase(),
            subtitle = if (mode == BusinessMode.SHOPS) brand.label else "Select Owner Role"
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
            border = BorderStroke(1.2.dp, OmzooGoldBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BadgeChip(icon = mode.icon(), label = "Select Owner Role")
                }

                roles.forEach { role ->
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(OmzooChampagneHeaderGradient)
                            .border(1.4.dp, OmzooGoldBorder, shape)
                            .clickable { onSelectRole(role) }
                            .testTag("role_select_${role.name.lowercase()}")
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(OmzooGoldGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = role.icon(),
                                    contentDescription = null,
                                    tint = OmzooTextBlack,
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = role.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                Text(
                                    text = role.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(OmzooPureWhite)
                                    .border(1.2.dp, OmzooGoldBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Select ${role.label}",
                                    tint = OmzooGoldDeep,
                                    modifier = Modifier.size(18.dp)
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
private fun RoleLoginPanel(
    mode: BusinessMode,
    brand: ShopBrand,
    role: UserRole,
    onBackToRoleSelect: () -> Unit,
    onLoginComplete: (mobile: String, password: String, clientName: String, verify: Boolean) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var mobile by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var clientName by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isSubmitting by rememberSaveable { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            BackNavChip(
                label = "Back to Roles",
                tag = "back_to_roles_btn",
                onClick = onBackToRoleSelect
            )
        }

        OmzooBrandHeader(
            badgeText = role.label.uppercase(),
            subtitle = "Owner Authentication"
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BadgeChip(icon = role.icon(), label = "${role.label} Secure Login")
                }

                if (mode == BusinessMode.SECURITY && role == UserRole.CLIENT) {
                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it; errorMessage = null },
                        label = { Text("Client / Society Name") },
                        placeholder = { Text("e.g. Royal Palm Heights") },
                        leadingIcon = { Icon(Icons.Rounded.Business, contentDescription = null, tint = OmzooGoldDeep) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = authTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("client_name_input")
                    )
                }

                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it; errorMessage = null },
                    label = { Text("Mobile Number / Owner ID") },
                    placeholder = { Text("9876543210") },
                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = OmzooGoldDeep) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(14.dp),
                    colors = authTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("mobile_number_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = null },
                    label = { Text("Secure Passcode / Password") },
                    placeholder = { Text("••••••••") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = OmzooGoldDeep) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = OmzooGoldDeep
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(14.dp),
                    colors = authTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("passcode_input")
                )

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

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        val m = mobile.trim()
                        val p = password.trim()
                        val c = clientName.trim()
                        if (m.isBlank() || p.isBlank()) {
                            errorMessage = "Please enter mobile number and passcode."
                            return@Button
                        }
                        if (mode == BusinessMode.SECURITY && role == UserRole.CLIENT && c.isBlank()) {
                            errorMessage = "Please enter client/society name."
                            return@Button
                        }
                        focusManager.clearFocus()
                        if (Firebase.auth.currentUser != null) {
                            isSubmitting = true
                            onLoginComplete(m, p, c, true)
                        } else {
                            isSubmitting = true
                            errorMessage = null
                            val credentialManager = CredentialManager.create(context)
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isSubmitting = false
                                    onLoginComplete(m, p, c, true)
                                },
                                onAuthError = { msg ->
                                    isSubmitting = false
                                    errorMessage = msg
                                },
                                scope = coroutineScope,
                                onAuthCancelled = {
                                    isSubmitting = false
                                    errorMessage = "Google verification cancelled."
                                }
                            )
                        }
                    },
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_submit_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(OmzooRoyalGoldButtonGradient, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = OmzooTextBlack, strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = "LOGIN TO ${role.label.uppercase()}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = OmzooGoldBorderSubtle)

                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        isSubmitting = true
                        errorMessage = null
                        val credentialManager = CredentialManager.create(context)
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isSubmitting = false
                                val email = Firebase.auth.currentUser?.email ?: "google_owner@omzoo.app"
                                val cleanMobile = mobile.trim().ifBlank { email }
                                val cleanPass = password.trim()
                                onLoginComplete(cleanMobile, cleanPass, clientName.trim(), cleanPass.isNotBlank())
                            },
                            onAuthError = { msg ->
                                isSubmitting = false
                                errorMessage = msg
                            },
                            scope = coroutineScope,
                            onAuthCancelled = {
                                isSubmitting = false
                                errorMessage = "Google Sign-In was cancelled."
                            }
                        )
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("google_signin_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.4.dp, OmzooGoldBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = OmzooPureWhite)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = OmzooGoldDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_sign_in_google),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = OmzooTextBlack
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BackNavChip(
    label: String,
    tag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        color = OmzooPureWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.1.dp, OmzooGoldBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = label,
                tint = OmzooGoldDeep,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OmzooTextBlack
            )
        }
    }
}

@Composable
private fun BadgeChip(icon: ImageVector, label: String) {
    Surface(
        color = OmzooChampagneSoft,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.2.dp, OmzooGoldBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OmzooTextBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun authTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = OmzooTextBlack,
    unfocusedTextColor = OmzooTextBlack,
    focusedBorderColor = OmzooGoldPrimary,
    unfocusedBorderColor = OmzooGoldBorderSubtle,
    focusedLabelColor = OmzooGoldDeep,
    unfocusedLabelColor = OmzooTextDarkGrey,
    focusedPlaceholderColor = OmzooTextMutedGrey,
    unfocusedPlaceholderColor = OmzooTextMutedGrey,
    cursorColor = OmzooGoldDeep
)
