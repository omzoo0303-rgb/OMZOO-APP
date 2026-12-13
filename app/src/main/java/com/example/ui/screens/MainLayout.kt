package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.auth.signOut
import com.example.data.model.BakiEntryType
import com.example.data.model.BookingType
import com.example.data.model.BusinessMode
import com.example.data.model.GroceryBakiCustomer
import com.example.data.model.HospitalityCustomer
import com.example.data.model.HospitalityOrderType
import com.example.data.model.MenuItem
import com.example.data.model.SecurityGuard
import com.example.data.model.ShopBranch
import com.example.data.model.ShopBrand
import com.example.data.model.ShopPaymentMode
import com.example.data.model.ShopProduct
import com.example.data.model.ShopStaff
import com.example.data.model.UserRole
import com.example.data.model.UserWorkspaceProfile
import com.example.ui.components.AddBakiCustomerDialog
import com.example.ui.components.AddBookingDialog
import com.example.ui.components.AddDistributorDialog
import com.example.ui.components.AddEditMenuItemDialog
import com.example.ui.components.AddEditShopBranchDialog
import com.example.ui.components.AddEditShopProductDialog
import com.example.ui.components.AddFeedbackDialog
import com.example.ui.components.AddGuardDialog
import com.example.ui.components.AddHospitalityStaffDialog
import com.example.ui.components.AddShopStaffDialog
import com.example.ui.components.ApplyLeaveDialog
import com.example.ui.components.ApplyShopLeaveDialog
import com.example.ui.components.BakiLedgerEntryDialog
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.BranchTransferDialog
import com.example.ui.components.CompactGoldenButton
import com.example.ui.components.CreateOfferDialog
import com.example.ui.components.DistributionOrderDialog
import com.example.ui.components.InviteStaffDialog
import com.example.ui.components.LoyaltyCustomerDialog
import com.example.ui.components.OwnerLockDialog
import com.example.ui.components.QuantityEntryDialog
import com.example.ui.components.SalaryNotificationDialog
import com.example.ui.components.ShopBillingDialog
import com.example.ui.components.ShopOfferDialog
import com.example.ui.components.TakeOrderDialog
import com.example.ui.components.WriteComplaintDialog
import com.example.ui.theme.OmzooChampagneHeaderGradient
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldBorderSubtle
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooGoldPrimary
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRose
import com.example.ui.theme.OmzooRoyalGoldButtonGradient
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import com.example.ui.viewmodel.CrmUiState
import com.example.ui.viewmodel.CrmViewModel
import com.example.ui.viewmodel.GroceryOwnerTab
import com.example.ui.viewmodel.HospitalityOwnerTab
import com.example.ui.viewmodel.OwnerTab
import com.example.ui.viewmodel.ShopBranchOwnerTab
import com.example.ui.viewmodel.ShopSuperOwnerTab
import kotlinx.coroutines.launch

@Composable
fun MainWorkspaceHost(
    viewModel: CrmViewModel,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val isLocked by viewModel.isMalikLocked.collectAsStateWithLifecycle()
    val lockError by viewModel.lockError.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Mode 1 Security UI State
    var ownerTab by rememberSaveable { mutableStateOf(OwnerTab.OVERVIEW) }
    var showAddGuardDialog by remember { mutableStateOf(false) }
    var applyLeaveForGuard by remember { mutableStateOf<SecurityGuard?>(null) }
    var complaintTargetGuard by remember { mutableStateOf<SecurityGuard?>(null) }
    var showWriteComplaintDialog by remember { mutableStateOf(false) }

    // Mode 2 Hospitality UI State
    var hospOwnerTab by rememberSaveable { mutableStateOf(HospitalityOwnerTab.OVERVIEW) }
    var editingMenuItem by remember { mutableStateOf<MenuItem?>(null) }
    var showMenuDialog by remember { mutableStateOf(false) }
    var offerTargetMenuItem by remember { mutableStateOf<MenuItem?>(null) }
    var showOfferDialog by remember { mutableStateOf(false) }
    var showAddHospStaffDialog by remember { mutableStateOf(false) }
    var addBookingInitialType by remember { mutableStateOf<BookingType?>(null) }
    var takeOrderInitialType by remember { mutableStateOf<HospitalityOrderType?>(null) }
    var editingLoyaltyCustomer by remember { mutableStateOf<HospitalityCustomer?>(null) }
    var showLoyaltyDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }

    // Mode 3 Shop's UI State
    var branchOwnerTab by rememberSaveable { mutableStateOf(ShopBranchOwnerTab.DASHBOARD) }
    var superOwnerTab by rememberSaveable { mutableStateOf(ShopSuperOwnerTab.LIVE_BRANCHES) }
    var groceryOwnerTab by rememberSaveable { mutableStateOf(GroceryOwnerTab.DAILY_HISAB) }
    var editingShopBranch by remember { mutableStateOf<ShopBranch?>(null) }
    var showShopBranchDialog by remember { mutableStateOf(false) }
    var editingShopProduct by remember { mutableStateOf<ShopProduct?>(null) }
    var showShopProductDialog by remember { mutableStateOf(false) }
    var damageTargetProduct by remember { mutableStateOf<ShopProduct?>(null) }
    var bottleReturnTargetProduct by remember { mutableStateOf<ShopProduct?>(null) }
    var showBranchTransferDialog by remember { mutableStateOf(false) }
    var showDistributionOrderDialog by remember { mutableStateOf(false) }
    var offerTargetShopProduct by remember { mutableStateOf<ShopProduct?>(null) }
    var showShopOfferDialog by remember { mutableStateOf(false) }
    var showAddShopStaffDialog by remember { mutableStateOf(false) }
    var salaryNoticeTargetStaff by remember { mutableStateOf<ShopStaff?>(null) }
    var applyLeaveForShopStaff by remember { mutableStateOf<ShopStaff?>(null) }
    var showAddDistributorDialog by remember { mutableStateOf(false) }
    var showShopBillingDialog by remember { mutableStateOf(false) }
    var billingInitialProductId by remember { mutableStateOf<String?>(null) }
    var billingInitialPaymentMode by remember { mutableStateOf(ShopPaymentMode.CASH_PAID) }
    var showStandaloneBarcodeScanner by remember { mutableStateOf(false) }
    var showAddBakiCustomerDialog by remember { mutableStateOf(false) }
    var bakiEntryTargetCustomer by remember { mutableStateOf<GroceryBakiCustomer?>(null) }
    var bakiEntryTypeDialog by remember { mutableStateOf<BakiEntryType?>(null) }

    // Shared dialogs
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showRoleSwitchDialog by remember { mutableStateOf(false) }
    var showInviteStaffDialog by remember { mutableStateOf(false) }

    when (val state = uiState) {
        CrmUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OmzooPureWhite),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = OmzooGoldPrimary)
                    Text(
                        text = "Syncing OMZOO workspace...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OmzooTextDarkGrey
                    )
                }
            }
        }

        is CrmUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OmzooPureWhite)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Sync Error", style = MaterialTheme.typography.headlineSmall, color = OmzooTextBlack)
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OmzooTextDarkGrey
                    )
                    Button(
                        onClick = {
                            signOut(credentialManager, scope, onSignOutComplete = onSignedOut)
                        }
                    ) {
                        Text(stringResource(R.string.action_sign_out))
                    }
                }
            }
        }

        is CrmUiState.Ready -> {
            if (state.activeMode == BusinessMode.SECURITY &&
                state.activeRole == UserRole.OWNER &&
                ownerTab != OwnerTab.OVERVIEW
            ) {
                BackHandler {
                    ownerTab = OwnerTab.OVERVIEW
                }
            }

            if (state.activeMode == BusinessMode.HOSPITALITY &&
                state.activeRole == UserRole.OWNER &&
                hospOwnerTab != HospitalityOwnerTab.OVERVIEW
            ) {
                BackHandler {
                    hospOwnerTab = HospitalityOwnerTab.OVERVIEW
                }
            }

            if (state.activeMode == BusinessMode.SHOPS &&
                state.activeRole == UserRole.BRANCH_OWNER &&
                branchOwnerTab != ShopBranchOwnerTab.DASHBOARD
            ) {
                BackHandler {
                    branchOwnerTab = ShopBranchOwnerTab.DASHBOARD
                }
            }

            if (state.activeMode == BusinessMode.SHOPS &&
                state.activeRole == UserRole.SUPER_OWNER &&
                superOwnerTab != ShopSuperOwnerTab.LIVE_BRANCHES
            ) {
                BackHandler {
                    superOwnerTab = ShopSuperOwnerTab.LIVE_BRANCHES
                }
            }

            if (state.activeMode == BusinessMode.SHOPS &&
                state.activeRole == UserRole.GROCERY_OWNER &&
                groceryOwnerTab != GroceryOwnerTab.DAILY_HISAB
            ) {
                BackHandler {
                    groceryOwnerTab = GroceryOwnerTab.DAILY_HISAB
                }
            }

            if (isLocked && state.activeRole == UserRole.OWNER) {
                OwnerLockDialog(
                    profile = state.profile,
                    errorText = lockError,
                    onUnlock = { mobile, password ->
                        viewModel.unlockWithCredentials(mobile, password, state.profile)
                    },
                    onContinueWithGoogle = {
                        viewModel.bypassLockViaVerifiedGoogle()
                    }
                )
            }

            MainAdaptiveLayout(
                state = state,
                ownerTab = ownerTab,
                hospOwnerTab = hospOwnerTab,
                branchOwnerTab = branchOwnerTab,
                superOwnerTab = superOwnerTab,
                groceryOwnerTab = groceryOwnerTab,
                snackbarHostState = snackbarHostState,
                onSelectOwnerTab = { ownerTab = it },
                onSelectHospOwnerTab = { hospOwnerTab = it },
                onSelectBranchOwnerTab = { branchOwnerTab = it },
                onSelectSuperOwnerTab = { superOwnerTab = it },
                onSelectGroceryOwnerTab = { groceryOwnerTab = it },
                onSelectMode = { viewModel.switchMode(it) },
                onSelectShopBrand = { brand ->
                    viewModel.switchModeAndBrand(
                        mode = BusinessMode.SHOPS,
                        brand = brand,
                        role = UserRole.defaultRoleFor(BusinessMode.SHOPS, brand)
                    )
                },
                onSelectRole = { viewModel.switchRole(it) },
                onOpenRoleSwitchDialog = { if (!state.isStaffSession) showRoleSwitchDialog = true },
                onOpenInviteStaff = { if (!state.isStaffSession) showInviteStaffDialog = true },
                onOpenQuickOwnerAdd = {
                    when (state.activeMode) {
                        BusinessMode.HOSPITALITY -> {
                            editingMenuItem = null
                            showMenuDialog = true
                        }
                        BusinessMode.SHOPS -> {
                            editingShopProduct = null
                            showShopProductDialog = true
                        }
                        BusinessMode.SECURITY -> showAddGuardDialog = true
                    }
                },
                onDownloadDailyPdf = {
                    when (state.activeMode) {
                        BusinessMode.HOSPITALITY -> viewModel.downloadHospitalityPdfReport(context, state)
                        BusinessMode.SHOPS -> viewModel.downloadShopPdfReport(context, state)
                        BusinessMode.SECURITY -> viewModel.downloadDailyPdfReport(context, state)
                    }
                },
                onOpenSettings = { showSettingsDialog = true },
                onLockWorkspace = { viewModel.lockWorkspace() },
                onSignOut = {
                    signOut(credentialManager, scope, onSignOutComplete = onSignedOut)
                }
            ) { innerModifier ->
                Box(
                    modifier = innerModifier
                        .fillMaxSize()
                        .background(OmzooPureWhite)
                ) {
                    when (state.activeMode) {
                        BusinessMode.HOSPITALITY -> {
                            when (state.activeRole) {
                                UserRole.WAITER -> WaiterDashboardScreen(
                                    state = state,
                                    onOpenTakeOrder = { type -> takeOrderInitialType = type },
                                    onOpenBookRoom = { type -> addBookingInitialType = type },
                                    onUpdateBookingStatus = { id, status -> viewModel.updateBookingStatus(id, status) },
                                    onUpdateOrderStatus = { id, status -> viewModel.updateOrderStatus(id, status) },
                                    onSettleOrderBill = { order -> viewModel.settleOrderBill(order) },
                                    onSettleTableOrRoomOrders = { label, orders -> viewModel.settleTableOrRoomOrders(label, orders) },
                                    onResolveKitchenAlert = { alertId -> viewModel.resolveKitchenEmergency(alertId) }
                                )

                                UserRole.KITCHEN -> KitchenDashboardScreen(
                                    state = state,
                                    onUpdateOrderStatus = { id, status, urgent ->
                                        viewModel.updateOrderStatus(id, status, urgentOrder = urgent)
                                    },
                                    onRestockMenu = { item -> viewModel.restockMenuItem(item) },
                                    onTriggerKitchenEmergency = { by, msg, orderNo ->
                                        viewModel.triggerKitchenEmergency(by, msg, orderNo)
                                    },
                                    onResolveKitchenAlert = { alertId -> viewModel.resolveKitchenEmergency(alertId) }
                                )

                                UserRole.DELIVERY -> DeliveryDashboardScreen(
                                    state = state,
                                    onUpdateOrderStatus = { id, status -> viewModel.updateOrderStatus(id, status) },
                                    onSettleOrderBill = { order -> viewModel.settleOrderBill(order) },
                                    onShareDeliveryLocation = { order -> viewModel.shareDeliveryLiveLocation(context, order) },
                                    onLocationPermissionDenied = {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Location permission is required to share delivery GPS coordinates."
                                            )
                                        }
                                    }
                                )

                                else -> HospitalityOwnerScreen(
                                    state = state,
                                    activeTab = hospOwnerTab,
                                    onSelectTab = { hospOwnerTab = it },
                                    onOpenAddEditMenu = { item ->
                                        editingMenuItem = item
                                        showMenuDialog = true
                                    },
                                    onOpenCreateOffer = { item ->
                                        offerTargetMenuItem = item
                                        showOfferDialog = true
                                    },
                                    onRestockMenu = { item -> viewModel.restockMenuItem(item) },
                                    onToggleMenuAvailability = { item -> viewModel.toggleMenuItemAvailability(item) },
                                    onDeleteMenuItem = { id -> viewModel.deleteMenuItem(id) },
                                    onOpenAddBooking = { type -> addBookingInitialType = type },
                                    onUpdateBookingStatus = { id, status -> viewModel.updateBookingStatus(id, status) },
                                    onDeleteBooking = { id -> viewModel.deleteBooking(id) },
                                    onOpenTakeOrder = { takeOrderInitialType = HospitalityOrderType.DINE_IN },
                                    onUpdateOrderStatus = { id, status -> viewModel.updateOrderStatus(id, status) },
                                    onSettleOrderBill = { order -> viewModel.settleOrderBill(order) },
                                    onOpenAddStaff = { showAddHospStaffDialog = true },
                                    onToggleStaffOnDuty = { staff -> viewModel.toggleStaffOnDuty(staff) },
                                    onDeleteStaff = { id -> viewModel.deleteHospitalityStaff(id) },
                                    onOpenLoyaltyDialog = { cust ->
                                        editingLoyaltyCustomer = cust
                                        showLoyaltyDialog = true
                                    },
                                    onOpenFeedbackDialog = { showFeedbackDialog = true },
                                    onResolveKitchenAlert = { alertId -> viewModel.resolveKitchenEmergency(alertId) },
                                    onDownloadHisabPdf = { viewModel.downloadHospitalityPdfReport(context, state) }
                                )
                            }
                        }

                        BusinessMode.SHOPS -> {
                            if (state.activeShopBrand == ShopBrand.GROCERY) {
                                when (state.activeRole) {
                                    UserRole.GROCERY_STAFF -> GroceryStaffDashboardScreen(
                                        state = state,
                                        onOpenBilling = { productId, mode ->
                                            billingInitialProductId = productId
                                            billingInitialPaymentMode = mode
                                            showShopBillingDialog = true
                                        },
                                        onOpenStandaloneBarcodeScan = { showStandaloneBarcodeScanner = true },
                                        onOpenBakiEntry = { cust, entryType ->
                                            bakiEntryTargetCustomer = cust
                                            bakiEntryTypeDialog = entryType
                                        },
                                        onRestockProduct = { prod -> viewModel.adjustShopProductStock(prod, 10L) }
                                    )

                                    else -> GroceryOwnerScreen(
                                        state = state,
                                        activeTab = groceryOwnerTab,
                                        onSelectTab = { groceryOwnerTab = it },
                                        onOpenAddEditProduct = { prod ->
                                            editingShopProduct = prod
                                            showShopProductDialog = true
                                        },
                                        onAdjustStock = { prod, delta -> viewModel.adjustShopProductStock(prod, delta) },
                                        onDeleteProduct = { id -> viewModel.deleteShopProduct(id) },
                                        onOpenBilling = { productId, mode ->
                                            billingInitialProductId = productId
                                            billingInitialPaymentMode = mode
                                            showShopBillingDialog = true
                                        },
                                        onOpenStandaloneBarcodeScan = { showStandaloneBarcodeScanner = true },
                                        onOpenAddBakiCustomer = { showAddBakiCustomerDialog = true },
                                        onOpenBakiEntry = { cust, entryType ->
                                            bakiEntryTargetCustomer = cust
                                            bakiEntryTypeDialog = entryType
                                        },
                                        onSendUdhaarReminder = { cust ->
                                            viewModel.sendUdhaarReminder(context, state.profile.businessName, cust)
                                        },
                                        onDownloadDailyHisabPdf = { viewModel.downloadShopPdfReport(context, state) }
                                    )
                                }
                            } else {
                                when (state.activeRole) {
                                    UserRole.SHOP_STAFF -> ShopStaffDashboardScreen(
                                        state = state,
                                        onSelectStaff = { viewModel.selectShopStaffProfile(it) },
                                        onCheckIn = { viewModel.shopStaffCheckIn(it) },
                                        onCheckOut = { viewModel.shopStaffCheckOut(it) },
                                        onUpdateShift = { id, shift -> viewModel.updateShopStaffShift(id, shift) },
                                        onOpenApplyLeave = { applyLeaveForShopStaff = it },
                                        onOpenRecordSale = {
                                            billingInitialProductId = null
                                            billingInitialPaymentMode = ShopPaymentMode.CASH_PAID
                                            showShopBillingDialog = true
                                        },
                                        onOpenAddStaff = { showAddShopStaffDialog = true }
                                    )

                                    UserRole.SUPER_OWNER -> ShopSuperOwnerScreen(
                                        state = state,
                                        activeTab = superOwnerTab,
                                        onSelectTab = { superOwnerTab = it },
                                        onOpenAddBranch = { br ->
                                            editingShopBranch = br
                                            showShopBranchDialog = true
                                        },
                                        onToggleBranchBlocked = { br -> viewModel.toggleBranchBlocked(br) },
                                        onOpenAddStaff = { showAddShopStaffDialog = true },
                                        onOpenSalaryNotice = { st -> salaryNoticeTargetStaff = st },
                                        onReviewLeave = { id, approve -> viewModel.reviewShopLeave(id, approve) },
                                        onReviewDistributionOrder = { tr, approve ->
                                            viewModel.reviewDistributionOrder(tr, approve, state.allBrandShopProducts)
                                        },
                                        onOpenAddDistributor = { showAddDistributorDialog = true },
                                        onToggleDistributorActive = { dist -> viewModel.toggleDistributorActive(dist) },
                                        onAdjustDistributorHisab = { dist, cratesDelta, balanceDelta ->
                                            viewModel.adjustDistributorHisab(dist, cratesDelta, balanceDelta)
                                        },
                                        onDeleteDistributor = { id -> viewModel.deleteDistributor(id) },
                                        onDownloadMoneyPdf = { viewModel.downloadShopPdfReport(context, state) }
                                    )

                                    else -> ShopBranchOwnerScreen(
                                        state = state,
                                        activeTab = branchOwnerTab,
                                        onSelectTab = { branchOwnerTab = it },
                                        onSelectBranch = { viewModel.selectShopBranch(it) },
                                        onOpenAddBranch = { br ->
                                            editingShopBranch = br
                                            showShopBranchDialog = true
                                        },
                                        onOpenAddEditProduct = { prod ->
                                            editingShopProduct = prod
                                            showShopProductDialog = true
                                        },
                                        onAdjustStock = { prod, delta -> viewModel.adjustShopProductStock(prod, delta) },
                                        onDeleteProduct = { id -> viewModel.deleteShopProduct(id) },
                                        onOpenLogDamage = { prod -> damageTargetProduct = prod },
                                        onOpenBottleReturn = { prod -> bottleReturnTargetProduct = prod },
                                        onOpenTransfer = { showBranchTransferDialog = true },
                                        onOpenDistributionOrder = { showDistributionOrderDialog = true },
                                        onOpenCreateOffer = { prod ->
                                            offerTargetShopProduct = prod
                                            showShopOfferDialog = true
                                        },
                                        onOpenRecordSale = {
                                            billingInitialProductId = null
                                            billingInitialPaymentMode = ShopPaymentMode.CASH_PAID
                                            showShopBillingDialog = true
                                        },
                                        onOpenAddDistributor = { showAddDistributorDialog = true },
                                        onToggleDistributorActive = { dist -> viewModel.toggleDistributorActive(dist) },
                                        onAdjustDistributorHisab = { dist, cratesDelta, balanceDelta ->
                                            viewModel.adjustDistributorHisab(dist, cratesDelta, balanceDelta)
                                        },
                                        onDeleteDistributor = { id -> viewModel.deleteDistributor(id) }
                                    )
                                }
                            }
                        }

                        BusinessMode.SECURITY -> {
                            // Mode 1 Security (Preserved 100% Intact)
                            when (state.activeRole) {
                                UserRole.GUARD -> GuardDashboardScreen(
                                    state = state,
                                    onSelectGuardProfile = { viewModel.selectGuardProfile(it) },
                                    onCheckIn = { viewModel.guardCheckIn(it) },
                                    onCheckOut = { viewModel.guardCheckOut(it) },
                                    onShareLocation = { viewModel.shareMyLiveLocation(context, it) },
                                    onStopSharingLocation = { viewModel.stopSharingLocation(it) },
                                    onTriggerSos = { viewModel.triggerSosEmergency(context, it) },
                                    onOpenApplyLeave = { applyLeaveForGuard = it },
                                    onSwitchRole = { viewModel.switchRole(it) },
                                    onLocationPermissionDenied = {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Location permission is required to share live GPS coordinates."
                                            )
                                        }
                                    }
                                )

                                UserRole.CLIENT -> ClientDashboardScreen(
                                    state = state,
                                    onSelectClientGuard = { viewModel.selectClientGuard(it) },
                                    onOpenWriteComplaint = { guard ->
                                        complaintTargetGuard = guard
                                        showWriteComplaintDialog = true
                                    },
                                    onSwitchRole = { viewModel.switchRole(it) }
                                )

                                else -> OwnerDashboardScreen(
                                    state = state,
                                    activeTab = ownerTab,
                                    onSelectTab = { ownerTab = it },
                                    onOpenAddGuard = { showAddGuardDialog = true },
                                    onDeleteGuard = { viewModel.deleteGuard(it) },
                                    onUpdateGuardShift = { id, shift -> viewModel.updateGuardShift(id, shift) },
                                    onToggleGuardAvailability = { viewModel.toggleGuardAvailability(it) },
                                    onMarkAttendance = { guard, status -> viewModel.markAttendance(guard, status) },
                                    onReplaceAbsentGuard = { att, rep -> viewModel.replaceAbsentGuard(att, rep) },
                                    onAutoCreateWeeklyChart = { viewModel.autoGenerateWeeklyDutyChart(state.guards) },
                                    onDownloadDailyPdf = { viewModel.downloadDailyPdfReport(context, state) },
                                    onReviewLeave = { id, approve -> viewModel.reviewLeave(id, approve) },
                                    onResolveComplaint = { viewModel.resolveComplaint(it) },
                                    onResolveSos = { viewModel.resolveSosAlert(it) }
                                )
                            }
                        }
                    }
                }
            }

            // =================================================================
            // MODE 1 SECURITY DIALOGS
            // =================================================================
            if (showAddGuardDialog) {
                AddGuardDialog(
                    onDismiss = { showAddGuardDialog = false },
                    onConfirm = { name, phone, address, aadhar, photoBase64, shift, site, client, rate ->
                        viewModel.addGuard(
                            name = name,
                            phone = phone,
                            address = address,
                            aadhar = aadhar,
                            photoBase64 = photoBase64,
                            shift = shift,
                            assignedSite = site,
                            clientName = client,
                            dailyRate = rate
                        )
                        showAddGuardDialog = false
                    }
                )
            }

            applyLeaveForGuard?.let { targetGuard ->
                ApplyLeaveDialog(
                    guard = targetGuard,
                    onDismiss = { applyLeaveForGuard = null },
                    onConfirm = { fromDate, toDate, reason ->
                        viewModel.applyLeave(targetGuard, fromDate, toDate, reason)
                        applyLeaveForGuard = null
                    }
                )
            }

            if (showWriteComplaintDialog) {
                WriteComplaintDialog(
                    defaultClientName = state.profile.activeClientName,
                    guards = state.guards,
                    initialGuard = complaintTargetGuard ?: state.selectedClientGuard,
                    onDismiss = { showWriteComplaintDialog = false },
                    onConfirm = { clientName, guard, siteName, subject, description ->
                        viewModel.submitComplaint(
                            clientName = clientName,
                            clientPhone = state.profile.activeClientPhone,
                            guard = guard,
                            siteName = siteName,
                            subject = subject,
                            description = description
                        )
                        showWriteComplaintDialog = false
                    }
                )
            }

            // =================================================================
            // MODE 2 HOSPITALITY DIALOGS
            // =================================================================
            if (showMenuDialog) {
                AddEditMenuItemDialog(
                    initialItem = editingMenuItem,
                    onDismiss = {
                        showMenuDialog = false
                        editingMenuItem = null
                    },
                    onConfirm = { existingId, name, category, price, costPrice, photoBase64, discountPercent, offerTitle, stockQty, lowStockThreshold, available ->
                        viewModel.saveMenuItem(
                            existingId = existingId,
                            name = name,
                            category = category,
                            price = price,
                            costPrice = costPrice,
                            photoBase64 = photoBase64,
                            discountPercent = discountPercent,
                            offerTitle = offerTitle,
                            stockQty = stockQty,
                            lowStockThreshold = lowStockThreshold,
                            available = available
                        )
                        showMenuDialog = false
                        editingMenuItem = null
                    }
                )
            }

            if (showOfferDialog) {
                CreateOfferDialog(
                    menuItems = state.menuItems,
                    initialItem = offerTargetMenuItem,
                    onDismiss = {
                        showOfferDialog = false
                        offerTargetMenuItem = null
                    },
                    onConfirm = { itemId, discountPercent, offerTitle ->
                        viewModel.updateMenuItemOffer(itemId, discountPercent, offerTitle)
                        showOfferDialog = false
                        offerTargetMenuItem = null
                    }
                )
            }

            if (showAddHospStaffDialog) {
                AddHospitalityStaffDialog(
                    onDismiss = { showAddHospStaffDialog = false },
                    onConfirm = { name, phone, role, shift, salary ->
                        viewModel.addHospitalityStaff(name, phone, role, shift, salary)
                        showAddHospStaffDialog = false
                    }
                )
            }

            addBookingInitialType?.let { initType ->
                AddBookingDialog(
                    initialType = initType,
                    onDismiss = { addBookingInitialType = null },
                    onConfirm = { type, customerName, customerPhone, unitLabel, guestCount, bookingTime, roomTariff, notes, initialStatus ->
                        viewModel.createBooking(
                            bookingType = type,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            unitLabel = unitLabel,
                            guestCount = guestCount,
                            bookingTime = bookingTime,
                            roomTariff = roomTariff,
                            notes = notes,
                            initialStatus = initialStatus
                        )
                        addBookingInitialType = null
                    }
                )
            }

            takeOrderInitialType?.let { initOrderType ->
                TakeOrderDialog(
                    menuItems = state.menuItems,
                    initialOrderType = initOrderType,
                    initialTableOrRoom = when (initOrderType) {
                        HospitalityOrderType.DINE_IN -> "Table 1"
                        HospitalityOrderType.ROOM_SERVICE -> "Room 101"
                        HospitalityOrderType.DELIVERY -> "Home Delivery"
                        HospitalityOrderType.TAKEAWAY -> "Counter"
                    },
                    onDismiss = { takeOrderInitialType = null },
                    onConfirm = { selections, orderType, tableOrRoom, customerName, customerPhone, deliveryAddress, extraDiscount, urgentOrder, markPaidImmediately ->
                        viewModel.placeHospitalityOrder(
                            selections = selections,
                            orderType = orderType,
                            tableOrRoom = tableOrRoom,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            deliveryAddress = deliveryAddress,
                            extraDiscount = extraDiscount,
                            urgentOrder = urgentOrder,
                            markPaidImmediately = markPaidImmediately,
                            assignedStaffName = state.activeRole.label
                        )
                        takeOrderInitialType = null
                    }
                )
            }

            if (showLoyaltyDialog) {
                LoyaltyCustomerDialog(
                    initialCustomer = editingLoyaltyCustomer,
                    onDismiss = {
                        showLoyaltyDialog = false
                        editingLoyaltyCustomer = null
                    },
                    onConfirm = { customerId, name, phone, points ->
                        viewModel.upsertLoyaltyCustomer(customerId, name, phone, points)
                        showLoyaltyDialog = false
                        editingLoyaltyCustomer = null
                    }
                )
            }

            if (showFeedbackDialog) {
                AddFeedbackDialog(
                    onDismiss = { showFeedbackDialog = false },
                    onConfirm = { customerName, rating, comment, orderOrUnit ->
                        viewModel.submitFeedback(customerName, rating, comment, orderOrUnit)
                        showFeedbackDialog = false
                    }
                )
            }

            // =================================================================
            // MODE 3 SHOP'S DIALOGS
            // =================================================================
            if (showShopBranchDialog) {
                AddEditShopBranchDialog(
                    brand = state.activeShopBrand,
                    initialBranch = editingShopBranch,
                    onDismiss = {
                        showShopBranchDialog = false
                        editingShopBranch = null
                    },
                    onConfirm = { existingId, name, location, managerName, phone ->
                        viewModel.saveShopBranch(
                            existingId = existingId,
                            brand = state.activeShopBrand,
                            name = name,
                            location = location,
                            managerName = managerName,
                            phone = phone
                        )
                        showShopBranchDialog = false
                        editingShopBranch = null
                    }
                )
            }

            if (showShopProductDialog) {
                AddEditShopProductDialog(
                    brand = state.activeShopBrand,
                    branches = state.shopBranches,
                    defaultBranch = state.activeShopBranch,
                    initialProduct = editingShopProduct,
                    onDismiss = {
                        showShopProductDialog = false
                        editingShopProduct = null
                    },
                    onConfirm = { existingId, branchId, branchName, name, barcode, unitLabel, price, costPrice, stockQty, lowStockThreshold, bottlesPerCrate, cratesCount, looseBottlesCount, expiryDateKey, discountPercent, offerTitle ->
                        viewModel.saveShopProduct(
                            existingId = existingId,
                            brand = state.activeShopBrand,
                            branchId = branchId,
                            branchName = branchName,
                            name = name,
                            barcode = barcode,
                            unitLabel = unitLabel,
                            price = price,
                            costPrice = costPrice,
                            stockQty = stockQty,
                            lowStockThreshold = lowStockThreshold,
                            bottlesPerCrate = bottlesPerCrate,
                            cratesCount = cratesCount,
                            looseBottlesCount = looseBottlesCount,
                            expiryDateKey = expiryDateKey,
                            discountPercent = discountPercent,
                            offerTitle = offerTitle
                        )
                        showShopProductDialog = false
                        editingShopProduct = null
                    }
                )
            }

            damageTargetProduct?.let { prod ->
                QuantityEntryDialog(
                    title = "Log Damage / Wastage",
                    subtitle = "${prod.name} (Available Stock: ${prod.stockQty} ${prod.unitLabel})",
                    label = "Damaged Quantity *",
                    confirmText = "Log Damage",
                    onDismiss = { damageTargetProduct = null },
                    onConfirm = { qty ->
                        viewModel.logShopDamage(prod, qty)
                        damageTargetProduct = null
                    }
                )
            }

            bottleReturnTargetProduct?.let { prod ->
                QuantityEntryDialog(
                    title = "Empty Bottle Return Entry",
                    subtitle = "${prod.name} (Total Returned so far: ${prod.emptyBottlesReturned})",
                    label = "Empty Bottles Returned *",
                    confirmText = "Save Return",
                    onDismiss = { bottleReturnTargetProduct = null },
                    onConfirm = { qty ->
                        viewModel.recordEmptyBottleReturn(prod, qty)
                        bottleReturnTargetProduct = null
                    }
                )
            }

            if (showBranchTransferDialog) {
                BranchTransferDialog(
                    branches = state.shopBranches,
                    fromBranch = state.activeShopBranch,
                    products = state.allBrandShopProducts,
                    onDismiss = { showBranchTransferDialog = false },
                    onConfirm = { fromBranch, toBranch, sourceProduct, qty, notes ->
                        viewModel.transferStockBetweenBranches(
                            brand = state.activeShopBrand,
                            fromBranch = fromBranch,
                            toBranch = toBranch,
                            sourceProduct = sourceProduct,
                            allProducts = state.allBrandShopProducts,
                            quantity = qty,
                            notes = notes
                        )
                        showBranchTransferDialog = false
                    }
                )
            }

            if (showDistributionOrderDialog) {
                DistributionOrderDialog(
                    branches = state.shopBranches,
                    defaultBranch = state.activeShopBranch,
                    products = state.allBrandShopProducts,
                    onDismiss = { showDistributionOrderDialog = false },
                    onConfirm = { toBranch, product, customName, qty, unitCost, notes ->
                        viewModel.createDistributionOrder(
                            brand = state.activeShopBrand,
                            toBranch = toBranch,
                            product = product,
                            customProductName = customName,
                            quantity = qty,
                            unitCost = unitCost,
                            notes = notes
                        )
                        showDistributionOrderDialog = false
                    }
                )
            }

            if (showShopOfferDialog) {
                ShopOfferDialog(
                    products = state.shopProducts,
                    initialProduct = offerTargetShopProduct,
                    onDismiss = {
                        showShopOfferDialog = false
                        offerTargetShopProduct = null
                    },
                    onConfirm = { productId, discountPercent, offerTitle ->
                        viewModel.updateShopOffer(productId, discountPercent, offerTitle)
                        showShopOfferDialog = false
                        offerTargetShopProduct = null
                    }
                )
            }

            if (showAddShopStaffDialog) {
                AddShopStaffDialog(
                    brand = state.activeShopBrand,
                    branches = state.shopBranches,
                    defaultBranch = state.activeShopBranch,
                    onDismiss = { showAddShopStaffDialog = false },
                    onConfirm = { branchId, branchName, name, phone, shift, salary ->
                        viewModel.addShopStaff(
                            brand = state.activeShopBrand,
                            branchId = branchId,
                            branchName = branchName,
                            name = name,
                            phone = phone,
                            shift = shift,
                            salaryMonthly = salary
                        )
                        showAddShopStaffDialog = false
                    }
                )
            }

            salaryNoticeTargetStaff?.let { st ->
                SalaryNotificationDialog(
                    staff = st,
                    onDismiss = { salaryNoticeTargetStaff = null },
                    onConfirm = { status, notice ->
                        viewModel.sendShopSalaryNotification(st.id, status, notice)
                        salaryNoticeTargetStaff = null
                    }
                )
            }

            applyLeaveForShopStaff?.let { st ->
                ApplyShopLeaveDialog(
                    staff = st,
                    onDismiss = { applyLeaveForShopStaff = null },
                    onConfirm = { fromDate, toDate, reason ->
                        viewModel.applyShopLeave(st, fromDate, toDate, reason)
                        applyLeaveForShopStaff = null
                    }
                )
            }

            if (showAddDistributorDialog) {
                AddDistributorDialog(
                    onDismiss = { showAddDistributorDialog = false },
                    onConfirm = { name, company, phone, items, crates, balanceDue ->
                        viewModel.addShopDistributor(
                            brand = state.activeShopBrand,
                            name = name,
                            companyName = company,
                            phone = phone,
                            suppliedItems = items,
                            pendingCrates = crates,
                            balanceDue = balanceDue
                        )
                        showAddDistributorDialog = false
                    }
                )
            }

            if (showStandaloneBarcodeScanner) {
                BarcodeScannerDialog(
                    title = "Scan Grocery Barcode",
                    onDismiss = { showStandaloneBarcodeScanner = false },
                    onBarcodeDetected = { code ->
                        showStandaloneBarcodeScanner = false
                        val matched = state.shopProducts.firstOrNull {
                            it.barcode.equals(code, ignoreCase = true) ||
                                it.name.contains(code, ignoreCase = true)
                        }
                        if (matched != null) {
                            billingInitialProductId = matched.id
                            billingInitialPaymentMode = ShopPaymentMode.CASH_PAID
                            showShopBillingDialog = true
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "No item matched barcode '$code'. Tap '+ Item' to register it."
                                )
                            }
                        }
                    }
                )
            }

            if (showShopBillingDialog) {
                ShopBillingDialog(
                    brand = state.activeShopBrand,
                    products = state.shopProducts,
                    bakiCustomers = state.groceryBakiCustomers,
                    initialProductId = billingInitialProductId,
                    initialPaymentMode = billingInitialPaymentMode,
                    onDismiss = {
                        showShopBillingDialog = false
                        billingInitialProductId = null
                    },
                    onConfirmSale = { selections, extraDiscount, paymentMode, customerName, customerPhone, existingCustomer, bottlesReturned ->
                        val br = state.activeShopBranch
                        val staff = state.selectedShopStaff
                        viewModel.recordShopSale(
                            brand = state.activeShopBrand,
                            branchId = br?.id ?: "",
                            branchName = br?.name ?: "${state.activeShopBrand.label} Main",
                            staffId = staff?.id ?: "",
                            staffName = staff?.name ?: state.activeRole.label,
                            selections = selections,
                            extraDiscount = extraDiscount,
                            paymentMode = paymentMode,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            existingCustomer = existingCustomer,
                            bottlesReturned = bottlesReturned,
                            existingSaleCount = state.todayShopSales.size
                        )
                        showShopBillingDialog = false
                        billingInitialProductId = null
                    }
                )
            }

            if (showAddBakiCustomerDialog) {
                AddBakiCustomerDialog(
                    onDismiss = { showAddBakiCustomerDialog = false },
                    onConfirm = { name, phone, address, openingBaki ->
                        viewModel.addGroceryBakiCustomer(
                            name = name,
                            phone = phone,
                            address = address,
                            openingBaki = openingBaki,
                            recordedBy = state.activeRole.label
                        )
                        showAddBakiCustomerDialog = false
                    }
                )
            }

            bakiEntryTypeDialog?.let { entryType ->
                BakiLedgerEntryDialog(
                    customers = state.groceryBakiCustomers,
                    initialCustomer = bakiEntryTargetCustomer,
                    entryType = entryType,
                    onDismiss = {
                        bakiEntryTypeDialog = null
                        bakiEntryTargetCustomer = null
                    },
                    onConfirm = { cust, type, amount, note ->
                        viewModel.addGroceryBakiEntry(
                            customer = cust,
                            entryType = type,
                            amount = amount,
                            note = note,
                            recordedBy = state.activeRole.label
                        )
                        bakiEntryTypeDialog = null
                        bakiEntryTargetCustomer = null
                    }
                )
            }

            // =================================================================
            // SHARED WORKSPACE DIALOGS
            // =================================================================
            if (showRoleSwitchDialog && !state.isStaffSession) {
                RoleSwitchDialog(
                    activeMode = state.activeMode,
                    activeShopBrand = state.activeShopBrand,
                    activeRole = state.activeRole,
                    onDismiss = { showRoleSwitchDialog = false },
                    onSelectRole = {
                        viewModel.switchRole(it)
                        showRoleSwitchDialog = false
                    },
                    onSwitchMode = { targetMode ->
                        viewModel.switchMode(targetMode)
                        showRoleSwitchDialog = false
                    },
                    onSelectShopBrand = { brand ->
                        viewModel.switchModeAndBrand(
                            mode = BusinessMode.SHOPS,
                            brand = brand,
                            role = UserRole.defaultRoleFor(BusinessMode.SHOPS, brand)
                        )
                        showRoleSwitchDialog = false
                    }
                )
            }

            if (showInviteStaffDialog && !state.isStaffSession) {
                InviteStaffDialog(
                    profile = state.profile,
                    isBusy = isBusy,
                    onRegenerateLink = { viewModel.regenerateInviteLink(state) },
                    onDismiss = { showInviteStaffDialog = false }
                )
            }

            if (showSettingsDialog && !state.isStaffSession) {
                AgencySettingsDialog(
                    profile = state.profile,
                    onDismiss = { showSettingsDialog = false },
                    onSave = { ownerName, businessName, mobile, newPassword ->
                        viewModel.updateAgencySettings(ownerName, businessName, mobile, newPassword)
                        showSettingsDialog = false
                    }
                )
            }
        }
    }
}

@Composable
private fun MainAdaptiveLayout(
    state: CrmUiState.Ready,
    ownerTab: OwnerTab,
    hospOwnerTab: HospitalityOwnerTab,
    branchOwnerTab: ShopBranchOwnerTab,
    superOwnerTab: ShopSuperOwnerTab,
    groceryOwnerTab: GroceryOwnerTab,
    snackbarHostState: SnackbarHostState,
    onSelectOwnerTab: (OwnerTab) -> Unit,
    onSelectHospOwnerTab: (HospitalityOwnerTab) -> Unit,
    onSelectBranchOwnerTab: (ShopBranchOwnerTab) -> Unit,
    onSelectSuperOwnerTab: (ShopSuperOwnerTab) -> Unit,
    onSelectGroceryOwnerTab: (GroceryOwnerTab) -> Unit,
    onSelectMode: (BusinessMode) -> Unit,
    onSelectShopBrand: (ShopBrand) -> Unit,
    onSelectRole: (UserRole) -> Unit,
    onOpenRoleSwitchDialog: () -> Unit,
    onOpenInviteStaff: () -> Unit,
    onOpenQuickOwnerAdd: () -> Unit,
    onDownloadDailyPdf: () -> Unit,
    onOpenSettings: () -> Unit,
    onLockWorkspace: () -> Unit,
    onSignOut: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        if (isExpanded) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(280.dp),
                        drawerContainerColor = OmzooPureWhite
                    ) {
                        Row(modifier = Modifier.fillMaxHeight()) {
                            Box(modifier = Modifier.weight(1f)) {
                                WorkspaceSidebarContent(
                                    state = state,
                                    ownerTab = ownerTab,
                                    hospOwnerTab = hospOwnerTab,
                                    branchOwnerTab = branchOwnerTab,
                                    superOwnerTab = superOwnerTab,
                                    groceryOwnerTab = groceryOwnerTab,
                                    onSelectOwnerTab = onSelectOwnerTab,
                                    onSelectHospOwnerTab = onSelectHospOwnerTab,
                                    onSelectBranchOwnerTab = onSelectBranchOwnerTab,
                                    onSelectSuperOwnerTab = onSelectSuperOwnerTab,
                                    onSelectGroceryOwnerTab = onSelectGroceryOwnerTab,
                                    onSelectMode = onSelectMode,
                                    onSelectShopBrand = onSelectShopBrand,
                                    onSelectRole = onSelectRole,
                                    onOpenInviteStaff = onOpenInviteStaff,
                                    onOpenSettings = onOpenSettings,
                                    onSignOut = onSignOut
                                )
                            }
                            VerticalDivider(color = OmzooGoldBorderSubtle)
                        }
                    }
                }
            ) {
                WorkspaceScaffoldBody(
                    state = state,
                    ownerTab = ownerTab,
                    hospOwnerTab = hospOwnerTab,
                    branchOwnerTab = branchOwnerTab,
                    superOwnerTab = superOwnerTab,
                    groceryOwnerTab = groceryOwnerTab,
                    isExpanded = true,
                    snackbarHostState = snackbarHostState,
                    onOpenMobileMenu = {},
                    onSelectOwnerTab = onSelectOwnerTab,
                    onSelectHospOwnerTab = onSelectHospOwnerTab,
                    onSelectBranchOwnerTab = onSelectBranchOwnerTab,
                    onSelectSuperOwnerTab = onSelectSuperOwnerTab,
                    onSelectGroceryOwnerTab = onSelectGroceryOwnerTab,
                    onOpenRoleSwitchDialog = onOpenRoleSwitchDialog,
                    onOpenInviteStaff = onOpenInviteStaff,
                    onOpenQuickOwnerAdd = onOpenQuickOwnerAdd,
                    onDownloadDailyPdf = onDownloadDailyPdf,
                    onOpenSettings = onOpenSettings,
                    onLockWorkspace = onLockWorkspace,
                    onSelectMode = onSelectMode,
                    onSignOut = onSignOut,
                    content = content
                )
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(292.dp),
                        drawerContainerColor = OmzooPureWhite
                    ) {
                        WorkspaceSidebarContent(
                            state = state,
                            ownerTab = ownerTab,
                            hospOwnerTab = hospOwnerTab,
                            branchOwnerTab = branchOwnerTab,
                            superOwnerTab = superOwnerTab,
                            groceryOwnerTab = groceryOwnerTab,
                            onSelectOwnerTab = {
                                onSelectOwnerTab(it)
                                scope.launch { drawerState.close() }
                            },
                            onSelectHospOwnerTab = {
                                onSelectHospOwnerTab(it)
                                scope.launch { drawerState.close() }
                            },
                            onSelectBranchOwnerTab = {
                                onSelectBranchOwnerTab(it)
                                scope.launch { drawerState.close() }
                            },
                            onSelectSuperOwnerTab = {
                                onSelectSuperOwnerTab(it)
                                scope.launch { drawerState.close() }
                            },
                            onSelectGroceryOwnerTab = {
                                onSelectGroceryOwnerTab(it)
                                scope.launch { drawerState.close() }
                            },
                            onSelectMode = {
                                onSelectMode(it)
                                scope.launch { drawerState.close() }
                            },
                            onSelectShopBrand = {
                                onSelectShopBrand(it)
                                scope.launch { drawerState.close() }
                            },
                            onSelectRole = {
                                onSelectRole(it)
                                scope.launch { drawerState.close() }
                            },
                            onOpenInviteStaff = {
                                scope.launch { drawerState.close() }
                                onOpenInviteStaff()
                            },
                            onOpenSettings = {
                                scope.launch { drawerState.close() }
                                onOpenSettings()
                            },
                            onSignOut = {
                                scope.launch { drawerState.close() }
                                onSignOut()
                            }
                        )
                    }
                }
            ) {
                WorkspaceScaffoldBody(
                    state = state,
                    ownerTab = ownerTab,
                    hospOwnerTab = hospOwnerTab,
                    branchOwnerTab = branchOwnerTab,
                    superOwnerTab = superOwnerTab,
                    groceryOwnerTab = groceryOwnerTab,
                    isExpanded = false,
                    snackbarHostState = snackbarHostState,
                    onOpenMobileMenu = { scope.launch { drawerState.open() } },
                    onSelectOwnerTab = onSelectOwnerTab,
                    onSelectHospOwnerTab = onSelectHospOwnerTab,
                    onSelectBranchOwnerTab = onSelectBranchOwnerTab,
                    onSelectSuperOwnerTab = onSelectSuperOwnerTab,
                    onSelectGroceryOwnerTab = onSelectGroceryOwnerTab,
                    onOpenRoleSwitchDialog = onOpenRoleSwitchDialog,
                    onOpenInviteStaff = onOpenInviteStaff,
                    onOpenQuickOwnerAdd = onOpenQuickOwnerAdd,
                    onDownloadDailyPdf = onDownloadDailyPdf,
                    onOpenSettings = onOpenSettings,
                    onLockWorkspace = onLockWorkspace,
                    onSelectMode = onSelectMode,
                    onSignOut = onSignOut,
                    content = content
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkspaceScaffoldBody(
    state: CrmUiState.Ready,
    ownerTab: OwnerTab,
    hospOwnerTab: HospitalityOwnerTab,
    branchOwnerTab: ShopBranchOwnerTab,
    superOwnerTab: ShopSuperOwnerTab,
    groceryOwnerTab: GroceryOwnerTab,
    isExpanded: Boolean,
    snackbarHostState: SnackbarHostState,
    onOpenMobileMenu: () -> Unit,
    onSelectOwnerTab: (OwnerTab) -> Unit,
    onSelectHospOwnerTab: (HospitalityOwnerTab) -> Unit,
    onSelectBranchOwnerTab: (ShopBranchOwnerTab) -> Unit,
    onSelectSuperOwnerTab: (ShopSuperOwnerTab) -> Unit,
    onSelectGroceryOwnerTab: (GroceryOwnerTab) -> Unit,
    onOpenRoleSwitchDialog: () -> Unit,
    onOpenInviteStaff: () -> Unit,
    onOpenQuickOwnerAdd: () -> Unit,
    onDownloadDailyPdf: () -> Unit,
    onOpenSettings: () -> Unit,
    onLockWorkspace: () -> Unit,
    onSelectMode: (BusinessMode) -> Unit,
    onSignOut: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    var showOverflowMenu by remember { mutableStateOf(false) }

    val topTitle = when (state.activeMode) {
        BusinessMode.HOSPITALITY -> when (state.activeRole) {
            UserRole.WAITER -> "Waiter / Counter"
            UserRole.KITCHEN -> "Kitchen KOT"
            UserRole.DELIVERY -> "Delivery Tracker"
            else -> hospOwnerTab.label
        }
        BusinessMode.SHOPS -> when (state.activeRole) {
            UserRole.BRANCH_OWNER -> branchOwnerTab.label
            UserRole.SUPER_OWNER -> superOwnerTab.label
            UserRole.SHOP_STAFF -> "${state.activeShopBrand.label} Staff"
            UserRole.GROCERY_OWNER -> groceryOwnerTab.label
            UserRole.GROCERY_STAFF -> "Grocery Staff"
            else -> "${state.activeShopBrand.label} Hub"
        }
        BusinessMode.SECURITY -> when (state.activeRole) {
            UserRole.OWNER -> ownerTab.label
            UserRole.GUARD -> "Guard Portal"
            UserRole.CLIENT -> "Client Portal"
            else -> ownerTab.label
        }
    }

    val modeTag = when (state.activeMode) {
        BusinessMode.HOSPITALITY -> "OMZOO CAFE & HOTEL"
        BusinessMode.SHOPS -> "OMZOO ${state.activeShopBrand.label.uppercase()}"
        BusinessMode.SECURITY -> "OMZOO SECURITY"
    }

    val roleShortLabel = when (state.activeRole) {
        UserRole.OWNER -> "Owner"
        UserRole.GUARD -> "Guard"
        UserRole.CLIENT -> "Client"
        UserRole.WAITER -> "Waiter"
        UserRole.KITCHEN -> "Kitchen"
        UserRole.DELIVERY -> "Delivery"
        UserRole.BRANCH_OWNER -> "Branch"
        UserRole.SHOP_STAFF -> "Staff"
        UserRole.SUPER_OWNER -> "Super"
        UserRole.GROCERY_OWNER -> "Owner"
        UserRole.GROCERY_STAFF -> "Staff"
    }
    val isManagerRole = state.activeRole in setOf(
        UserRole.OWNER,
        UserRole.BRANCH_OWNER,
        UserRole.SUPER_OWNER,
        UserRole.GROCERY_OWNER
    )

    Scaffold(
        containerColor = OmzooPureWhite,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.background(OmzooPureWhite)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = OmzooPureWhite,
                        titleContentColor = OmzooTextBlack,
                        navigationIconContentColor = OmzooTextBlack,
                        actionIconContentColor = OmzooTextBlack
                    ),
                    navigationIcon = {
                        if (!isExpanded) {
                            IconButton(
                                onClick = onOpenMobileMenu,
                                modifier = Modifier.testTag("mobile_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = stringResource(R.string.cd_open_menu)
                                )
                            }
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_omzoo_logo),
                                contentDescription = stringResource(R.string.cd_omzoo_logo),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, OmzooGoldBorder, RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column {
                                Text(
                                    text = topTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = modeTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OmzooGoldDeep
                                )
                            }
                        }
                    },
                    actions = {
                        Surface(
                            color = OmzooChampagneSoft,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, OmzooGoldBorder),
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (!state.isStaffSession) Modifier.clickable(onClick = onOpenRoleSwitchDialog)
                                    else Modifier
                                )
                                .testTag("topbar_role_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = state.activeRole.icon(),
                                    contentDescription = null,
                                    tint = OmzooGoldDeep,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = roleShortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OmzooTextBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!state.isStaffSession) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = "Switch role",
                                        tint = OmzooGoldDeep,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        if (isManagerRole && !state.isStaffSession) {
                            Surface(
                                color = OmzooChampagneSoft,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, OmzooGoldBorder),
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenInviteStaff)
                                    .testTag("invite_staff_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAdd,
                                        contentDescription = "INVITE STAFF",
                                        tint = OmzooGoldDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "INVITE",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OmzooTextBlack
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDownloadDailyPdf,
                                modifier = Modifier.testTag("topbar_pdf_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = "Download Daily PDF",
                                    tint = OmzooGoldDeep
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .padding(end = 2.dp)
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(OmzooRoyalGoldButtonGradient)
                                    .clickable(onClick = onOpenQuickOwnerAdd)
                                    .testTag("topbar_quick_add_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = when (state.activeMode) {
                                        BusinessMode.HOSPITALITY -> "Add Dish"
                                        BusinessMode.SHOPS -> "Add Stock Item"
                                        BusinessMode.SECURITY -> "Add Guard"
                                    },
                                    tint = OmzooTextBlack,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Box {
                            IconButton(
                                onClick = { showOverflowMenu = true },
                                modifier = Modifier.testTag("topbar_more_button")
                            ) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "More options")
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false },
                                containerColor = OmzooPureWhite
                            ) {
                                if (!state.isStaffSession) {
                                    if (isManagerRole) {
                                        DropdownMenuItem(
                                            text = { Text("INVITE STAFF", color = OmzooTextBlack, fontWeight = FontWeight.Bold) },
                                            leadingIcon = { Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = OmzooGoldDeep) },
                                            onClick = {
                                                showOverflowMenu = false
                                                onOpenInviteStaff()
                                            }
                                        )
                                    }
                                    BusinessMode.entries
                                        .filter { it != state.activeMode }
                                        .forEach { otherMode ->
                                            DropdownMenuItem(
                                                text = { Text("Switch to ${otherMode.label}", color = OmzooTextBlack) },
                                                leadingIcon = { Icon(otherMode.icon(), contentDescription = null, tint = OmzooGoldDeep) },
                                                onClick = {
                                                    showOverflowMenu = false
                                                    onSelectMode(otherMode)
                                                }
                                            )
                                        }
                                    DropdownMenuItem(
                                        text = { Text("Switch Role / Brand", color = OmzooTextBlack) },
                                        leadingIcon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = OmzooGoldDeep) },
                                        onClick = {
                                            showOverflowMenu = false
                                            onOpenRoleSwitchDialog()
                                        }
                                    )
                                    if (isManagerRole) {
                                        DropdownMenuItem(
                                            text = { Text("Workspace Settings", color = OmzooTextBlack) },
                                            leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null, tint = OmzooGoldDeep) },
                                            onClick = {
                                                showOverflowMenu = false
                                                onOpenSettings()
                                            }
                                        )
                                        if (state.profile.hasConfiguredPasscode()) {
                                            DropdownMenuItem(
                                                text = { Text("Lock Owner Portal", color = OmzooTextBlack) },
                                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = OmzooGoldDeep) },
                                                onClick = {
                                                    showOverflowMenu = false
                                                    onLockWorkspace()
                                                }
                                            )
                                        }
                                    }
                                }
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (state.isStaffSession) "Exit Team / Sign Out" else stringResource(R.string.action_sign_out),
                                            color = OmzooRose
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = OmzooRose)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        onSignOut()
                                    }
                                )
                            }
                        }
                    }
                )
                HorizontalDivider(color = OmzooGoldBorderSubtle.copy(alpha = 0.7f))
            }
        },
        bottomBar = {
            if (!isExpanded && isManagerRole) {
                Column(modifier = Modifier.background(OmzooPureWhite)) {
                    HorizontalDivider(color = OmzooGoldBorderSubtle.copy(alpha = 0.7f))
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = OmzooPureWhite
                    ) {
                        val navColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OmzooGoldDeep,
                            selectedTextColor = OmzooTextBlack,
                            indicatorColor = OmzooChampagneSoft,
                            unselectedIconColor = OmzooTextDarkGrey,
                            unselectedTextColor = OmzooTextDarkGrey
                        )
                        when {
                            state.activeMode == BusinessMode.HOSPITALITY -> {
                                hospOwnerBottomNavItems.forEach { item ->
                                    val selected = hospOwnerTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { onSelectHospOwnerTab(item.tab) },
                                        icon = { Icon(item.icon, contentDescription = item.tab.label) },
                                        label = {
                                            Text(
                                                text = item.shortLabel,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = navColors,
                                        modifier = Modifier.testTag("bottom_nav_hosp_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                            state.activeMode == BusinessMode.SHOPS && state.activeRole == UserRole.BRANCH_OWNER -> {
                                branchOwnerBottomNavItems.forEach { item ->
                                    val selected = branchOwnerTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { onSelectBranchOwnerTab(item.tab) },
                                        icon = { Icon(item.icon, contentDescription = item.tab.label) },
                                        label = {
                                            Text(
                                                text = item.shortLabel,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = navColors,
                                        modifier = Modifier.testTag("bottom_nav_branch_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                            state.activeMode == BusinessMode.SHOPS && state.activeRole == UserRole.SUPER_OWNER -> {
                                superOwnerBottomNavItems.forEach { item ->
                                    val selected = superOwnerTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { onSelectSuperOwnerTab(item.tab) },
                                        icon = { Icon(item.icon, contentDescription = item.tab.label) },
                                        label = {
                                            Text(
                                                text = item.shortLabel,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = navColors,
                                        modifier = Modifier.testTag("bottom_nav_super_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                            state.activeMode == BusinessMode.SHOPS && state.activeRole == UserRole.GROCERY_OWNER -> {
                                groceryOwnerBottomNavItems.forEach { item ->
                                    val selected = groceryOwnerTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { onSelectGroceryOwnerTab(item.tab) },
                                        icon = { Icon(item.icon, contentDescription = item.tab.label) },
                                        label = {
                                            Text(
                                                text = item.shortLabel,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = navColors,
                                        modifier = Modifier.testTag("bottom_nav_grocery_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                            else -> {
                                ownerBottomNavItems.forEach { item ->
                                    val selected = ownerTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { onSelectOwnerTab(item.tab) },
                                        icon = { Icon(item.icon, contentDescription = item.tab.label) },
                                        label = {
                                            Text(
                                                text = item.shortLabel,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = navColors,
                                        modifier = Modifier.testTag("bottom_nav_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}

@Composable
private fun WorkspaceSidebarContent(
    state: CrmUiState.Ready,
    ownerTab: OwnerTab,
    hospOwnerTab: HospitalityOwnerTab,
    branchOwnerTab: ShopBranchOwnerTab,
    superOwnerTab: ShopSuperOwnerTab,
    groceryOwnerTab: GroceryOwnerTab,
    onSelectOwnerTab: (OwnerTab) -> Unit,
    onSelectHospOwnerTab: (HospitalityOwnerTab) -> Unit,
    onSelectBranchOwnerTab: (ShopBranchOwnerTab) -> Unit,
    onSelectSuperOwnerTab: (ShopSuperOwnerTab) -> Unit,
    onSelectGroceryOwnerTab: (GroceryOwnerTab) -> Unit,
    onSelectMode: (BusinessMode) -> Unit,
    onSelectShopBrand: (ShopBrand) -> Unit,
    onSelectRole: (UserRole) -> Unit,
    onOpenInviteStaff: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit
) {
    val brandSubtitle = when (state.activeMode) {
        BusinessMode.HOSPITALITY -> "OMZOO CAFE & HOTEL"
        BusinessMode.SHOPS -> "OMZOO ${state.activeShopBrand.label.uppercase()}"
        BusinessMode.SECURITY -> "OMZOO SECURITY"
    }
    val isManagerRole = state.activeRole in setOf(
        UserRole.OWNER,
        UserRole.BRANCH_OWNER,
        UserRole.SUPER_OWNER,
        UserRole.GROCERY_OWNER
    )

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(OmzooPureWhite)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(OmzooChampagneHeaderGradient)
                .border(1.2.dp, OmzooGoldBorder, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_omzoo_logo),
                    contentDescription = stringResource(R.string.cd_omzoo_logo),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.2.dp, OmzooGoldBorder, RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = brandSubtitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = OmzooTextBlack,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.profile.businessName} • ${state.activeRole.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OmzooTextDarkGrey,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (state.isStaffSession) {
            Surface(
                color = OmzooChampagneSoft.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, OmzooGoldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "STAFF PRIVACY MODE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OmzooGoldDeep
                    )
                    Text(
                        text = "You have role-scoped access to ${state.profile.businessName} as ${state.activeRole.label}. Owner reports, other staff contacts, and unrelated dashboards are locked.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OmzooTextDarkGrey
                    )
                }
            }
        } else {
            if (isManagerRole) {
                NavigationDrawerItem(
                    label = { Text("INVITE STAFF", fontWeight = FontWeight.Bold) },
                    selected = true,
                    onClick = onOpenInviteStaff,
                    icon = { Icon(Icons.Rounded.PersonAdd, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = OmzooChampagneSoft,
                        selectedIconColor = OmzooGoldDeep,
                        selectedTextColor = OmzooTextBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .border(1.2.dp, OmzooGoldBorder, RoundedCornerShape(14.dp))
                        .testTag("sidebar_invite_staff_btn")
                )
            }

            // Business Mode Switcher
            Text(
                text = "BUSINESS MODE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = OmzooGoldDeep,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
            )
            BusinessMode.entries.forEach { mode ->
                val selected = mode == state.activeMode
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = "${mode.number}. ${mode.label}",
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selected = selected,
                    onClick = { onSelectMode(mode) },
                    icon = { Icon(mode.icon(), contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = OmzooChampagneSoft,
                        selectedIconColor = OmzooGoldDeep,
                        selectedTextColor = OmzooTextBlack,
                        unselectedContainerColor = OmzooPureWhite,
                        unselectedIconColor = OmzooTextDarkGrey,
                        unselectedTextColor = OmzooTextDarkGrey
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .then(
                            if (selected) Modifier.border(1.dp, OmzooGoldBorder, RoundedCornerShape(14.dp))
                            else Modifier
                        )
                        .testTag("sidebar_mode_${mode.name.lowercase()}")
                )
            }

            if (state.activeMode == BusinessMode.SHOPS) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = OmzooGoldBorderSubtle
                )
                Text(
                    text = "SHOP BRAND",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = OmzooGoldDeep,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                ShopBrand.entries.forEach { brand ->
                    val selected = brand == state.activeShopBrand
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = "${brand.number}. ${brand.label}",
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        selected = selected,
                        onClick = { onSelectShopBrand(brand) },
                        icon = { Icon(brand.icon(), contentDescription = null) },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = OmzooChampagneSoft,
                            selectedIconColor = OmzooGoldDeep,
                            selectedTextColor = OmzooTextBlack,
                            unselectedContainerColor = OmzooPureWhite,
                            unselectedIconColor = OmzooTextDarkGrey,
                            unselectedTextColor = OmzooTextDarkGrey
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .then(
                                if (selected) Modifier.border(1.dp, OmzooGoldBorder, RoundedCornerShape(14.dp))
                                else Modifier
                            )
                            .testTag("sidebar_brand_${brand.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = OmzooGoldBorderSubtle
            )

            if (isManagerRole) {
                Text(
                    text = "OWNER NAVIGATION",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = OmzooGoldDeep,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                val drawerItemColors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = OmzooChampagneSoft,
                    selectedIconColor = OmzooGoldDeep,
                    selectedTextColor = OmzooTextBlack,
                    unselectedContainerColor = OmzooPureWhite,
                    unselectedIconColor = OmzooTextDarkGrey,
                    unselectedTextColor = OmzooTextDarkGrey
                )

                when {
                    state.activeMode == BusinessMode.HOSPITALITY -> {
                        hospOwnerBottomNavItems.forEach { item ->
                            val selected = hospOwnerTab == item.tab
                            NavigationDrawerItem(
                                label = { Text(item.tab.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                selected = selected,
                                onClick = { onSelectHospOwnerTab(item.tab) },
                                icon = { Icon(item.icon, contentDescription = null) },
                                colors = drawerItemColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .then(if (selected) Modifier.border(1.dp, OmzooGoldBorder, RoundedCornerShape(14.dp)) else Modifier)
                                    .testTag("sidebar_hosp_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                    state.activeMode == BusinessMode.SHOPS && state.activeRole == UserRole.BRANCH_OWNER -> {
                        branchOwnerBottomNavItems.forEach { item ->
                            val selected = branchOwnerTab == item.tab
                            NavigationDrawerItem(
                                label = { Text(item.tab.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                selected = selected,
                                onClick = { onSelectBranchOwnerTab(item.tab) },
                                icon = { Icon(item.icon, contentDescription = null) },
                                colors = drawerItemColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .then(if (selected) Modifier.border(1.dp, OmzooGoldBorder, RoundedCornerShape(14.dp)) else Modifier)
                                    .testTag("sidebar_branch_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                    state.activeMode == BusinessMode.SHOPS && state.activeRole == UserRole.SUPER_OWNER -> {
                        superOwnerBottomNavItems.forEach { item ->
                            val selected = superOwnerTab == item.tab
                            NavigationDrawerItem(
                                label = { Text(item.tab.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                selected = selected,
                                onClick = { onSelectSuperOwnerTab(item.tab) },
                                icon = { Icon(item.icon, contentDescription = null) },
                                colors = drawerItemColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .then(if (selected) Modifier.border(1.dp, OmzooGoldBorder, RoundedCornerShape(14.dp)) else Modifier)
                                    .testTag("sidebar_super_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                    state.activeMode == BusinessMode.SHOPS && state.activeRole == UserRole.GROCERY_OWNER -> {
                        groceryOwnerBottomNavItems.forEach { item ->
                            val selected = groceryOwnerTab == item.tab
                            NavigationDrawerItem(
                                label = { Text(item.tab.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                selected = selected,
                                onClick = { onSelectGroceryOwnerTab(item.tab) },
                                icon = { Icon(item.icon, contentDescription = null) },
                                colors = drawerItemColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .then(if (selected) Modifier.border(1.dp, OmzooGoldBorder, RoundedCornerShape(14.dp)) else Modifier)
                                    .testTag("sidebar_grocery_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                    else -> {
                        ownerBottomNavItems.forEach { item ->
                            val selected = ownerTab == item.tab
                            NavigationDrawerItem(
                                label = { Text(item.tab.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                selected = selected,
                                onClick = { onSelectOwnerTab(item.tab) },
                                icon = { Icon(item.icon, contentDescription = null) },
                                colors = drawerItemColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .then(if (selected) Modifier.border(1.dp, OmzooGoldBorder, RoundedCornerShape(14.dp)) else Modifier)
                                    .testTag("sidebar_owner_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }

                NavigationDrawerItem(
                    label = { Text("Workspace Settings", fontWeight = FontWeight.Medium) },
                    selected = false,
                    onClick = onOpenSettings,
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = OmzooPureWhite,
                        unselectedIconColor = OmzooTextDarkGrey,
                        unselectedTextColor = OmzooTextDarkGrey
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("sidebar_settings_btn")
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = OmzooGoldBorderSubtle
                )
            }

            Text(
                text = if (state.activeMode == BusinessMode.SHOPS) {
                    "${state.activeShopBrand.label.uppercase()} ROLES"
                } else {
                    "${state.activeMode.label.uppercase()} ROLES"
                },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = OmzooGoldDeep,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            UserRole.rolesForMode(state.activeMode, state.activeShopBrand).forEach { role ->
                val selected = role == state.activeRole
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = "${role.number}. ${role.label}",
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selected = selected,
                    onClick = { onSelectRole(role) },
                    icon = { Icon(role.icon(), contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = OmzooChampagneSoft,
                        selectedIconColor = OmzooGoldDeep,
                        selectedTextColor = OmzooTextBlack,
                        unselectedContainerColor = OmzooPureWhite,
                        unselectedIconColor = OmzooTextDarkGrey,
                        unselectedTextColor = OmzooTextDarkGrey
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .then(
                            if (selected) Modifier.border(1.dp, OmzooGoldBorder, RoundedCornerShape(14.dp))
                            else Modifier
                        )
                        .testTag("sidebar_role_${role.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f, fill = false))
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = OmzooGoldBorderSubtle
        )

        NavigationDrawerItem(
            label = {
                Text(
                    if (state.isStaffSession) "Exit Team / Sign Out" else stringResource(R.string.action_sign_out),
                    fontWeight = FontWeight.SemiBold
                )
            },
            selected = false,
            onClick = onSignOut,
            icon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null) },
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = OmzooRose.copy(alpha = 0.08f),
                unselectedIconColor = OmzooRose,
                unselectedTextColor = OmzooRose
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.testTag("sidebar_sign_out_btn")
        )
    }
}

@Composable
private fun RoleSwitchDialog(
    activeMode: BusinessMode,
    activeShopBrand: ShopBrand,
    activeRole: UserRole,
    onDismiss: () -> Unit,
    onSelectRole: (UserRole) -> Unit,
    onSwitchMode: (BusinessMode) -> Unit,
    onSelectShopBrand: (ShopBrand) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = {
            Text(
                text = if (activeMode == BusinessMode.SHOPS) {
                    "Switch ${activeShopBrand.label} Role"
                } else {
                    "Switch ${activeMode.label} Role"
                },
                color = OmzooTextBlack,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UserRole.rolesForMode(activeMode, activeShopBrand).forEach { role ->
                    val selected = role == activeRole
                    Surface(
                        color = if (selected) OmzooChampagneSoft else OmzooPureWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.2.dp,
                            if (selected) OmzooGoldBorder else OmzooGoldBorderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectRole(role) }
                            .testTag("dialog_role_${role.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(role.icon(), contentDescription = null, tint = OmzooGoldDeep)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${role.number}. ${role.label}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                                Text(
                                    text = role.subtitleFor(activeMode, activeShopBrand),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OmzooTextDarkGrey,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (activeMode == BusinessMode.SHOPS) {
                    HorizontalDivider(color = OmzooGoldBorderSubtle)
                    Text(
                        text = "Switch Shop Brand",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OmzooGoldDeep
                    )
                    ShopBrand.entries
                        .filter { it != activeShopBrand }
                        .forEach { brand ->
                            TextButton(
                                onClick = { onSelectShopBrand(brand) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(brand.icon(), contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Switch Brand to ${brand.label}", color = OmzooGoldDeep, fontWeight = FontWeight.Bold)
                            }
                        }
                }
                HorizontalDivider(color = OmzooGoldBorderSubtle)
                BusinessMode.entries
                    .filter { it != activeMode }
                    .forEach { otherMode ->
                        TextButton(
                            onClick = { onSwitchMode(otherMode) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(otherMode.icon(), contentDescription = null, tint = OmzooGoldDeep, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Switch Mode to ${otherMode.label}", color = OmzooGoldDeep, fontWeight = FontWeight.Bold)
                        }
                    }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = OmzooTextDarkGrey)
            }
        }
    )
}

@Composable
private fun AgencySettingsDialog(
    profile: UserWorkspaceProfile,
    onDismiss: () -> Unit,
    onSave: (ownerName: String, businessName: String, mobile: String, newPassword: String?) -> Unit
) {
    var ownerName by remember { mutableStateOf(profile.malikName) }
    var businessName by remember { mutableStateOf(profile.businessName) }
    var mobile by remember { mutableStateOf(profile.mobileNumber) }
    var newPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OmzooPureWhite,
        title = {
            Text("Workspace & Owner Settings", color = OmzooTextBlack, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it; error = null },
                    label = { Text("Owner Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it; error = null },
                    label = { Text("Business / Outlet Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("Owner Mobile") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Owner Password (optional)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            CompactGoldenButton(
                text = "Save",
                onClick = {
                    if (ownerName.isBlank() || businessName.isBlank()) {
                        error = "Owner name and business name are required."
                    } else {
                        onSave(
                            ownerName.trim(),
                            businessName.trim(),
                            mobile.trim(),
                            newPassword.takeIf { it.length >= 4 }
                        )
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

private data class OwnerNavItem(
    val tab: OwnerTab,
    val shortLabel: String,
    val icon: ImageVector
)

private val ownerBottomNavItems = listOf(
    OwnerNavItem(OwnerTab.OVERVIEW, "Overview", Icons.Rounded.Dashboard),
    OwnerNavItem(OwnerTab.GUARDS, "Guards", Icons.Rounded.Badge),
    OwnerNavItem(OwnerTab.ATTENDANCE, "Attend", Icons.Rounded.FactCheck),
    OwnerNavItem(OwnerTab.DUTY_SALARY, "Salary", Icons.Rounded.AccountBalanceWallet),
    OwnerNavItem(OwnerTab.LIVE_OPS, "Live Map", Icons.Rounded.LocationOn)
)

private data class HospOwnerNavItem(
    val tab: HospitalityOwnerTab,
    val shortLabel: String,
    val icon: ImageVector
)

private val hospOwnerBottomNavItems = listOf(
    HospOwnerNavItem(HospitalityOwnerTab.OVERVIEW, "Overview", Icons.Rounded.Dashboard),
    HospOwnerNavItem(HospitalityOwnerTab.MENU_OFFERS, "Menu", Icons.Rounded.RestaurantMenu),
    HospOwnerNavItem(HospitalityOwnerTab.BOOKINGS_ROOMS, "Rooms", Icons.Rounded.Hotel),
    HospOwnerNavItem(HospitalityOwnerTab.ORDERS_HISAB, "Hisab", Icons.Rounded.ReceiptLong),
    HospOwnerNavItem(HospitalityOwnerTab.STAFF_LOYALTY, "Staff", Icons.Rounded.Groups)
)

private data class ShopBranchOwnerNavItem(
    val tab: ShopBranchOwnerTab,
    val shortLabel: String,
    val icon: ImageVector
)

private val branchOwnerBottomNavItems = listOf(
    ShopBranchOwnerNavItem(ShopBranchOwnerTab.DASHBOARD, "Branch", Icons.Rounded.Store),
    ShopBranchOwnerNavItem(ShopBranchOwnerTab.STOCK_EXPIRY, "Stock", Icons.Rounded.Inventory2),
    ShopBranchOwnerNavItem(ShopBranchOwnerTab.TRANSFERS, "Transfer", Icons.Rounded.SwapHoriz),
    ShopBranchOwnerNavItem(ShopBranchOwnerTab.OFFERS_EXTRA, "Offers", Icons.Rounded.LocalOffer)
)

private data class ShopSuperOwnerNavItem(
    val tab: ShopSuperOwnerTab,
    val shortLabel: String,
    val icon: ImageVector
)

private val superOwnerBottomNavItems = listOf(
    ShopSuperOwnerNavItem(ShopSuperOwnerTab.LIVE_BRANCHES, "Branches", Icons.Rounded.Store),
    ShopSuperOwnerNavItem(ShopSuperOwnerTab.STOCK_TRANSFERS, "Stock", Icons.Rounded.Inventory2),
    ShopSuperOwnerNavItem(ShopSuperOwnerTab.STAFF_MONEY, "Money", Icons.Rounded.SupervisorAccount),
    ShopSuperOwnerNavItem(ShopSuperOwnerTab.CONTROL, "Control", Icons.Rounded.AccountBalance)
)

private data class GroceryOwnerNavItem(
    val tab: GroceryOwnerTab,
    val shortLabel: String,
    val icon: ImageVector
)

private val groceryOwnerBottomNavItems = listOf(
    GroceryOwnerNavItem(GroceryOwnerTab.DAILY_HISAB, "Hisab", Icons.Rounded.ReceiptLong),
    GroceryOwnerNavItem(GroceryOwnerTab.BARCODE_BILL, "Scan Bill", Icons.Rounded.QrCodeScanner),
    GroceryOwnerNavItem(GroceryOwnerTab.BAKI_KHATA, "Baki", Icons.Rounded.PointOfSale),
    GroceryOwnerNavItem(GroceryOwnerTab.STOCK_ALERTS, "Alerts", Icons.Rounded.WarningAmber)
)

