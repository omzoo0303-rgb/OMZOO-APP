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
import com.example.ui.components.CompactGoldenButton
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
    var entryFlow by rememberSaveable { mutableStateOf<String?>(null) } // null, "OWNER", "JOIN_LINK"
    var selectedMode by rememberSaveable { mutableStateOf<BusinessMode?>(null) }
    var selectedBrand by rememberSaveable { mutableStateOf<ShopBrand?>(null) }
    var selectedRole by rememberSaveable { mutableStateOf<UserRole?>(null) }

    if (entryFlow == "JOIN_LINK") {
        JoinWithLinkScreen(
            onBack = { entryFlow = null },
            onStaffJoined = { mode, brand, role ->
                onAuthSuccess(mode, brand, role, "StaffLink", "pass", "", false)
            }
        )
        return
    }

    val step = when {
        entryFlow == null -> EntryStep.MODE_SELECT // Handled below in custom Home screen
        selectedMode == null -> EntryStep.MODE_SELECT
        selectedMode == BusinessMode.SHOPS && selectedBrand == null -> EntryStep.BRAND_SELECT
        selectedRole == null -> EntryStep.ROLE_SELECT
        else -> EntryStep.LOGIN
    }

    BackHandler(enabled = entryFlow != null) {
        if (showPasteLinkDialog) {
            showPasteLinkDialog = false
            entryFlow = null
        } else if (entryFlow == "JOIN_LINK") {
            entryFlow = null
        } else {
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
        }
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
                if (entryFlow == null) {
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
                                        .clickable { entryFlow = "JOIN_LINK" }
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
                                            Icon(
                                                imageVector = Icons.Rounded.Badge,
                                                contentDescription = null,
                                                tint = OmzooTextBlack,
                                                modifier = Modifier.size(24.dp)
                                            )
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
                } else {
                    // Owner Flow
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "omzoo_owner_flow"
                    ) { currentStep ->
                        when (currentStep) {
                            EntryStep.MODE_SELECT -> ModeSelectScreen(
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
            }
        }
    }
}


@Composable
private fun OmzooBrandHeader(badgeText: String, subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, OmzooGoldGradient, RoundedCornerShape(24.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_omzoo_logo),
                contentDescription = stringResource(R.string.cd_omzoo_logo),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "OMZOO",
                style = MaterialTheme.typography.displaySmall,
                color = OmzooTextBlack,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = OmzooChampagneSoft,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.2.dp, OmzooGoldBorder)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelLarge,
                    color = OmzooGoldDeep,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = OmzooTextDarkGrey,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ModeSelectScreen(
    onSelectMode: (BusinessMode) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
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
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackNavChip(
                label = "Mode Select",
                tag = "back_to_mode_btn",
                onClick = onBackToModeSelect
            )
            BadgeChip(
                icon = BusinessMode.SHOPS.icon(),
                label = "3. ${BusinessMode.SHOPS.label}"
            )
        }

        OmzooBrandHeader(
            badgeText = "SHOP'S",
            subtitle = "Select Brand • Icecream, Colddrink or Grocery"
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
                        text = stringResource(R.string.brand_select_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = OmzooTextBlack,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Choose your Shop Brand to select Role & Login",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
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
                            .testTag("entry_brand_${brand.name.lowercase()}")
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
                                    text = "${brand.number}. ${brand.label}",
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
    val roles = remember(mode, brand) {
        UserRole.rolesForMode(mode, brand).filter { role ->
            role == UserRole.OWNER || role == UserRole.BRANCH_OWNER || role == UserRole.SUPER_OWNER || role == UserRole.GROCERY_OWNER
        }
    }
    val modeBadge = when (mode) {
        BusinessMode.HOSPITALITY -> "CAFE / HOTEL"
        BusinessMode.SHOPS -> brand.label.uppercase()
        BusinessMode.SECURITY -> "SECURITY"
    }
    val backLabel = if (mode == BusinessMode.SHOPS) "Brand Select" else "Mode Select"
    val topBadgeLabel = if (mode == BusinessMode.SHOPS) "${brand.number}. ${brand.label}" else "${mode.number}. ${mode.label}"
    val topBadgeIcon = if (mode == BusinessMode.SHOPS) brand.icon() else mode.icon()
    val headerSubtitle = if (mode == BusinessMode.SHOPS) {
        "Select your role in OMZOO ${brand.label}"
    } else {
        "Select your role in OMZOO ${mode.label}"
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackNavChip(
                label = backLabel,
                tag = "back_to_mode_btn",
                onClick = onBack
            )
            BadgeChip(
                icon = topBadgeIcon,
                label = topBadgeLabel
            )
        }

        OmzooBrandHeader(
            badgeText = modeBadge,
            subtitle = headerSubtitle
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.role_select_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = OmzooTextBlack,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Choose your staff or owner role to open Login",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                }

                roles.forEach { role ->
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(OmzooChampagneHeaderGradient)
                            .border(1.2.dp, OmzooGoldBorder, shape)
                            .clickable { onSelectRole(role) }
                            .testTag("entry_role_${role.name.lowercase()}")
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(OmzooGoldGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = role.icon(),
                                    contentDescription = null,
                                    tint = OmzooTextBlack,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${role.number}. ${role.label}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                Text(
                                    text = role.subtitleFor(mode, brand),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OmzooTextDarkGrey,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Login as ${role.label}",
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

@Composable
private fun RoleLoginPanel(
    mode: BusinessMode,
    brand: ShopBrand,
    role: UserRole,
    onBackToRoleSelect: () -> Unit,
    onLoginComplete: (mobile: String, password: String, clientName: String, verifyCredentials: Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var mobileNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var clientSiteName by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val badgeModeText = when (mode) {
        BusinessMode.HOSPITALITY -> "HOSPITALITY"
        BusinessMode.SHOPS -> brand.label.uppercase()
        BusinessMode.SECURITY -> "SECURITY"
    }
    val topBadge = if (mode == BusinessMode.SHOPS) "${brand.label} • ${role.label}" else "${mode.label} • ${role.label}"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackNavChip(
                label = "Change Role",
                tag = "change_role_button",
                enabled = !isLoading,
                onClick = onBackToRoleSelect
            )
            BadgeChip(
                icon = role.icon(),
                label = topBadge
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        OmzooBrandHeader(
            badgeText = badgeModeText,
            subtitle = "${role.label} Portal Login"
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
            border = BorderStroke(1.2.dp, OmzooGoldBorder)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${role.label} Login",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OmzooTextBlack,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when {
                            role == UserRole.OWNER && mode == BusinessMode.SECURITY ->
                                "Sign in to manage guards, shifts, attendance, salary & live map"
                            role == UserRole.OWNER && mode == BusinessMode.HOSPITALITY ->
                                "Sign in to manage Digital Menu, Bookings, Rooms, Orders, Offers & Hisab"
                            role == UserRole.GUARD ->
                                "Enter your registered Guard mobile & passcode to open Duty Portal"
                            role == UserRole.CLIENT ->
                                "Enter your Client / Site name & phone to view Guard Live & submit complaints"
                            role == UserRole.WAITER ->
                                "Sign in to manage Table / Room Hisab, Take Orders & Home Delivery"
                            role == UserRole.KITCHEN ->
                                "Sign in to manage live KOT tickets, Order Timer, Stock Alerts & Urgent Red Button"
                            role == UserRole.DELIVERY ->
                                "Sign in to view Home Delivery orders and live delivery tracking"
                            role == UserRole.BRANCH_OWNER ->
                                "Sign in to manage ${brand.label} Branch Sales, Stock, Expiry, Transfers & Offers"
                            role == UserRole.SHOP_STAFF ->
                                "Sign in for Check-in/Out, Shift, Daily Sales, Leave / Chuti & Salary Status"
                            role == UserRole.SUPER_OWNER ->
                                "Sign in to monitor all ${brand.label} branches, staff, stock, money & block control"
                            role == UserRole.GROCERY_OWNER ->
                                "Sign in for Grocery Baki Khata, Barcode Scan Bikri, Udhaar Reminder & Daily Hisab"
                            else ->
                                "Sign in for Grocery Billing, Add Baki Likha, Record Payment & Stock Alerts"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                }

                if (role == UserRole.CLIENT) {
                    OutlinedTextField(
                        value = clientSiteName,
                        onValueChange = { clientSiteName = it; errorMessage = null },
                        label = { Text("Client / Site Name *") },
                        placeholder = { Text("e.g. Metro Plaza") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Business, contentDescription = null, tint = OmzooGoldDeep)
                        },
                        singleLine = true,
                        colors = authTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("client_name_input")
                    )
                }

                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = {
                        mobileNumber = it.filter { ch -> ch.isDigit() || ch == '+' || ch == '-' || ch == ' ' }
                        errorMessage = null
                    },
                    label = {
                        Text(
                            when (role) {
                                UserRole.OWNER -> "Owner Mobile Number *"
                                UserRole.GUARD -> "Guard Mobile Number *"
                                UserRole.CLIENT -> "Client Phone Number *"
                                UserRole.WAITER -> "Waiter / Counter Mobile *"
                                UserRole.KITCHEN -> "Kitchen Staff Mobile *"
                                UserRole.DELIVERY -> "Delivery Staff Mobile *"
                                UserRole.BRANCH_OWNER -> "Branch Owner Mobile *"
                                UserRole.SHOP_STAFF -> "${brand.label} Staff Mobile *"
                                UserRole.SUPER_OWNER -> "Super Owner Mobile *"
                                UserRole.GROCERY_OWNER -> "Grocery Owner Mobile *"
                                UserRole.GROCERY_STAFF -> "Grocery Staff Mobile *"
                            }
                        )
                    },
                    placeholder = { Text(stringResource(R.string.hint_mobile_number)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = OmzooGoldDeep)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    ),
                    colors = authTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("login_mobile_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = null },
                    label = {
                        Text(
                            if (role == UserRole.CLIENT) "Access Code / Password *"
                            else stringResource(R.string.label_password) + " *"
                        )
                    },
                    placeholder = { Text(stringResource(R.string.hint_password)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = OmzooGoldDeep)
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = OmzooTextDarkGrey
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    colors = authTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                )

                AnimatedVisibility(visible = errorMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        val cleanMobile = mobileNumber.trim()
                        val cleanClient = clientSiteName.trim()
                        if (role == UserRole.CLIENT && cleanClient.isBlank()) {
                            errorMessage = "Enter your Client or Site name."
                            return@Button
                        }
                        if (cleanMobile.length < 6) {
                            errorMessage = "Enter a valid mobile number (at least 6 digits)."
                            return@Button
                        }
                        if (password.length < 4) {
                            errorMessage = "Enter a password (at least 4 characters)."
                            return@Button
                        }
                        errorMessage = null
                        if (Firebase.auth.currentUser != null) {
                            onLoginComplete(cleanMobile, password, cleanClient, role == UserRole.OWNER)
                        } else {
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onLoginComplete(cleanMobile, password, cleanClient, role == UserRole.OWNER)
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = { isLoading = false }
                            )
                        }
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("role_login_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(OmzooRoyalGoldButtonGradient, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = OmzooTextBlack,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Login to ${role.label} Dashboard",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OmzooTextBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = OmzooGoldBorderSubtle)
                    Text("OR", style = MaterialTheme.typography.labelSmall, color = OmzooTextDarkGrey)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = OmzooGoldBorderSubtle)
                }

                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onLoginComplete(mobileNumber.trim(), password, clientSiteName.trim(), false)
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = { isLoading = false }
                        )
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, OmzooGoldBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = OmzooPureWhite,
                        contentColor = OmzooTextBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("google_sign_in_button")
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
