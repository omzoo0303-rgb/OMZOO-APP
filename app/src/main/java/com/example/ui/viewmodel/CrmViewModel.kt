package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AttendanceStatus
import com.example.data.model.BakiEntryType
import com.example.data.model.BookingStatus
import com.example.data.model.BookingType
import com.example.data.model.BusinessMode
import com.example.data.model.ClientComplaint
import com.example.data.model.CustomerFeedback
import com.example.data.model.DutyChartEntry
import com.example.data.model.DutyShift
import com.example.data.model.GroceryBakiCustomer
import com.example.data.model.GroceryBakiEntry
import com.example.data.model.GuardAttendance
import com.example.data.model.HospitalityBooking
import com.example.data.model.HospitalityCustomer
import com.example.data.model.HospitalityOrder
import com.example.data.model.HospitalityOrderType
import com.example.data.model.HospitalityStaff
import com.example.data.model.HospitalityStaffRole
import com.example.data.model.KitchenEmergencyAlert
import com.example.data.model.LeaveRequest
import com.example.data.model.LeaveStatus
import com.example.data.model.MenuItem
import com.example.data.model.OrderStatus
import com.example.data.model.SecurityGuard
import com.example.data.model.ShopAttendance
import com.example.data.model.ShopBranch
import com.example.data.model.ShopBrand
import com.example.data.model.ShopDistributor
import com.example.data.model.ShopLeave
import com.example.data.model.ShopPaymentMode
import com.example.data.model.ShopProduct
import com.example.data.model.ShopSalaryStatus
import com.example.data.model.ShopSale
import com.example.data.model.ShopStaff
import com.example.data.model.ShopTransfer
import com.example.data.model.SosAlert
import com.example.data.model.SosStatus
import com.example.data.model.UserRole
import com.example.data.model.UserWorkspaceProfile
import com.example.data.repository.CartMenuSelection
import com.example.data.repository.CrmRepository
import com.example.data.repository.HospitalityRepository
import com.example.data.repository.ShopCartSelection
import com.example.data.repository.ShopRepository
import com.example.data.security.PasscodeHasher
import com.example.data.util.DailyPdfReportGenerator
import com.example.data.util.LocationFetcher
import com.example.data.util.SecurityDateUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

enum class OwnerTab(val label: String) {
    OVERVIEW("Overview"),
    GUARDS("Guard Bio"),
    ATTENDANCE("Attendance"),
    DUTY_SALARY("Chart & Pay"),
    LIVE_OPS("Map & Leaves")
}

enum class HospitalityOwnerTab(val label: String) {
    OVERVIEW("Overview"),
    MENU_OFFERS("Menu & Offers"),
    BOOKINGS_ROOMS("Bookings & Rooms"),
    ORDERS_HISAB("Orders & Hisab"),
    STAFF_LOYALTY("Staff & Loyalty")
}

enum class ShopBranchOwnerTab(val label: String) {
    DASHBOARD("Dashboard"),
    STOCK_EXPIRY("Stock & Expiry"),
    TRANSFERS("Transfers & Hub"),
    OFFERS_EXTRA("Offers & Hisab")
}

enum class ShopSuperOwnerTab(val label: String) {
    LIVE_BRANCHES("Branches Live"),
    STOCK_TRANSFERS("Stock & Transfer"),
    STAFF_MONEY("Staff & Money"),
    CONTROL("Super Control")
}

enum class GroceryOwnerTab(val label: String) {
    DAILY_HISAB("Daily Hisab"),
    BARCODE_BILL("Scan & Bill"),
    BAKI_KHATA("Baki Khata"),
    STOCK_ALERTS("Stock Alerts")
}

data class GuardSalarySummary(
    val guard: SecurityGuard,
    val presentDays: Int,
    val lateDays: Int,
    val absentDays: Int,
    val replacedDays: Int,
    val earnedSalary: Double
)

sealed interface CrmUiState {
    data object Loading : CrmUiState
    data class Error(val message: String) : CrmUiState
    data class Ready(
        val profile: UserWorkspaceProfile,
        val activeMode: BusinessMode,
        val activeShopBrand: ShopBrand,
        val activeRole: UserRole,
        val isStaffSession: Boolean = false,
        val todayKey: String,
        // Mode 1 Security state
        val guards: List<SecurityGuard>,
        val attendance: List<GuardAttendance>,
        val todayAttendance: List<GuardAttendance>,
        val dutyCharts: List<DutyChartEntry>,
        val leaves: List<LeaveRequest>,
        val complaints: List<ClientComplaint>,
        val sosAlerts: List<SosAlert>,
        val activeSosAlerts: List<SosAlert>,
        val absentToday: List<GuardAttendance>,
        val availableReplacementGuards: List<SecurityGuard>,
        val salarySummaries: List<GuardSalarySummary>,
        val selectedGuardForRole: SecurityGuard?,
        val selectedClientGuard: SecurityGuard?,
        // Mode 2 Hospitality (Restaurant / Hotel / Cafe) state
        val menuItems: List<MenuItem>,
        val lowStockItems: List<MenuItem>,
        val hospitalityStaff: List<HospitalityStaff>,
        val hospitalityBookings: List<HospitalityBooking>,
        val hospitalityOrders: List<HospitalityOrder>,
        val todayHospitalityOrders: List<HospitalityOrder>,
        val todayTotalSale: Double,
        val todayTotalProfit: Double,
        val hospitalityCustomers: List<HospitalityCustomer>,
        val hospitalityFeedback: List<CustomerFeedback>,
        val averageRating: Double,
        val kitchenAlerts: List<KitchenEmergencyAlert>,
        val activeKitchenAlerts: List<KitchenEmergencyAlert>,
        // Mode 3 Shop's (Icecream / Colddrink / Grocery) state
        val shopBranches: List<ShopBranch>,
        val activeShopBranch: ShopBranch?,
        val shopProducts: List<ShopProduct>,
        val allBrandShopProducts: List<ShopProduct>,
        val lowStockShopProducts: List<ShopProduct>,
        val expiringShopProducts: List<ShopProduct>,
        val shopTransfers: List<ShopTransfer>,
        val shopStaff: List<ShopStaff>,
        val selectedShopStaff: ShopStaff?,
        val shopAttendance: List<ShopAttendance>,
        val shopLeaves: List<ShopLeave>,
        val shopSales: List<ShopSale>,
        val todayShopSales: List<ShopSale>,
        val todayShopTotalSale: Double,
        val shopDistributors: List<ShopDistributor>,
        val groceryBakiCustomers: List<GroceryBakiCustomer>,
        val groceryBakiEntries: List<GroceryBakiEntry>,
        val totalGroceryBakiDue: Double
    ) : CrmUiState
}

private sealed interface StreamResult<out T> {
    data object Loading : StreamResult<Nothing>
    data class Data<T>(val value: T) : StreamResult<T>
    data class Error(val message: String) : StreamResult<Nothing>
}

class CrmViewModel(
    private val repository: CrmRepository,
    private val hospitalityRepository: HospitalityRepository,
    private val shopRepository: ShopRepository,
    private val currentUserId: String,
    private val defaultDisplayName: String = "Owner",
    private val initialMode: BusinessMode = BusinessMode.SECURITY,
    private val initialBrand: ShopBrand = ShopBrand.ICECREAM,
    private val initialRole: UserRole = UserRole.OWNER,
    private val pendingMobile: String = "",
    private val pendingPassword: String = "",
    private val pendingClientName: String = "",
    private val verifyPendingCredentials: Boolean = false,
    private val isStaffSession: Boolean = false,
    private val staffInviteToken: String = "",
    private val staffBusinessName: String = ""
) : ViewModel() {

    private val _initialRoleSynced = MutableStateFlow(false)
    private val _selectedGuardIdOverride = MutableStateFlow<String?>(null)
    private val _selectedClientGuardIdOverride = MutableStateFlow<String?>(null)
    private val _selectedShopBranchOverride = MutableStateFlow<String?>(null)
    private val _selectedShopStaffOverride = MutableStateFlow<String?>(null)
    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _isMalikLocked = MutableStateFlow(false)
    val isMalikLocked: StateFlow<Boolean> = _isMalikLocked.asStateFlow()

    private val _lockError = MutableStateFlow<String?>(null)
    val lockError: StateFlow<String?> = _lockError.asStateFlow()

    private val _staffRevoked = MutableStateFlow(false)
    val staffRevoked: StateFlow<Boolean> = _staffRevoked.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var checkedPendingCredentials = false

    init {
        if (isStaffSession) {
            _initialRoleSynced.value = true
            viewModelScope.launch {
                var sawValidOnce = false
                repository.observeInviteValid(staffInviteToken, currentUserId).collect { valid ->
                    if (valid) {
                        sawValidOnce = true
                    } else if (sawValidOnce) {
                        _staffRevoked.value = true
                    } else {
                        val check = repository.verifyStaffInviteToken(staffInviteToken, currentUserId).getOrNull()
                        if (check == false) {
                            _staffRevoked.value = true
                        } else if (check == true) {
                            sawValidOnce = true
                        }
                    }
                }
            }
        } else {
            viewModelScope.launch {
                val result = repository.ensureProfileExists(
                    defaultName = defaultDisplayName,
                    mobileNumber = pendingMobile,
                    rawPassword = pendingPassword,
                    initialMode = initialMode,
                    initialBrand = initialBrand,
                    initialRole = initialRole,
                    clientName = pendingClientName
                )
                _initialRoleSynced.value = true
                result.onSuccess { profile ->
                    if (initialRole == UserRole.OWNER &&
                        !checkedPendingCredentials &&
                        verifyPendingCredentials &&
                        profile.hasConfiguredPasscode()
                    ) {
                        checkedPendingCredentials = true
                        val mobileMatches = profile.mobileNumber.isBlank() ||
                            profile.mobileNumber.equals(pendingMobile.trim(), ignoreCase = true)
                        val passwordMatches = PasscodeHasher.verifyPassword(
                            pendingPassword,
                            profile.passcodeSalt,
                            profile.passcodeHash
                        )
                        if (!mobileMatches || !passwordMatches) {
                            _isMalikLocked.value = true
                            _lockError.value = "Mobile number or Owner password did not match your saved credentials."
                        }
                    }
                }.onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Failed to initialize workspace profile")
                }
            }
        }
    }

    private fun <T> emptyListStream(): Flow<StreamResult<List<T>>> =
        kotlinx.coroutines.flow.flowOf(StreamResult.Data(emptyList()))

    private fun <T> Flow<T>.toStreamResult(label: String): Flow<StreamResult<T>> =
        this.map<T, StreamResult<T>> { StreamResult.Data(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(StreamResult.Error(rootError.message ?: "Failed to load $label"))
            }

    // Mode 1 Security Streams (role-scoped for Staff sessions)
    private val profileStream: Flow<StreamResult<UserWorkspaceProfile?>> = if (isStaffSession) {
        kotlinx.coroutines.flow.flowOf(
            StreamResult.Data(
                UserWorkspaceProfile(
                    id = currentUserId,
                    userId = currentUserId,
                    malikName = "Owner",
                    businessName = staffBusinessName.ifBlank { "OMZOO Team" },
                    activeMode = initialMode.name,
                    activeShopBrand = initialBrand.name,
                    activeRole = initialRole.name,
                    inviteLinkToken = staffInviteToken
                )
            )
        )
    } else {
        repository.observeProfile(currentUserId).toStreamResult("profile")
    }

    private val guardsStream = if (!isStaffSession || (initialMode == BusinessMode.SECURITY && initialRole == UserRole.GUARD)) {
        repository.observeGuards(currentUserId).toStreamResult("guards")
    } else emptyListStream()

    private val attendanceStream = if (!isStaffSession || (initialMode == BusinessMode.SECURITY && initialRole == UserRole.GUARD)) {
        repository.observeAttendance(currentUserId).toStreamResult("attendance")
    } else emptyListStream()

    private val dutyChartsStream = if (!isStaffSession || (initialMode == BusinessMode.SECURITY && initialRole == UserRole.GUARD)) {
        repository.observeDutyCharts(currentUserId).toStreamResult("dutyCharts")
    } else emptyListStream()

    private val leavesStream = if (!isStaffSession || (initialMode == BusinessMode.SECURITY && initialRole == UserRole.GUARD)) {
        repository.observeLeaves(currentUserId).toStreamResult("leaves")
    } else emptyListStream()

    private val complaintsStream = if (!isStaffSession) {
        repository.observeComplaints(currentUserId).toStreamResult("complaints")
    } else emptyListStream()

    private val sosStream = if (!isStaffSession || (initialMode == BusinessMode.SECURITY && initialRole == UserRole.GUARD)) {
        repository.observeSosAlerts(currentUserId).toStreamResult("sosAlerts")
    } else emptyListStream()

    // Mode 2 Hospitality Streams (role-scoped for Staff sessions)
    private val menuStream = if (!isStaffSession || (initialMode == BusinessMode.HOSPITALITY && (initialRole == UserRole.WAITER || initialRole == UserRole.KITCHEN))) {
        hospitalityRepository.observeMenuItems(currentUserId).toStreamResult("menuItems")
    } else emptyListStream()

    private val hospitalityStaffStream = if (!isStaffSession) {
        hospitalityRepository.observeStaff(currentUserId).toStreamResult("hospitalityStaff")
    } else emptyListStream()

    private val bookingsStream = if (!isStaffSession || (initialMode == BusinessMode.HOSPITALITY && initialRole == UserRole.WAITER)) {
        hospitalityRepository.observeBookings(currentUserId).toStreamResult("hospitalityBookings")
    } else emptyListStream()

    private val ordersStream = if (!isStaffSession || (initialMode == BusinessMode.HOSPITALITY && initialRole in setOf(UserRole.WAITER, UserRole.KITCHEN, UserRole.DELIVERY))) {
        hospitalityRepository.observeOrders(currentUserId).toStreamResult("hospitalityOrders")
    } else emptyListStream()

    private val customersStream = if (!isStaffSession) {
        hospitalityRepository.observeCustomers(currentUserId).toStreamResult("hospitalityCustomers")
    } else emptyListStream()

    private val feedbackStream = if (!isStaffSession) {
        hospitalityRepository.observeFeedback(currentUserId).toStreamResult("hospitalityFeedback")
    } else emptyListStream()

    private val kitchenAlertsStream = if (!isStaffSession || (initialMode == BusinessMode.HOSPITALITY && (initialRole == UserRole.WAITER || initialRole == UserRole.KITCHEN))) {
        hospitalityRepository.observeKitchenAlerts(currentUserId).toStreamResult("kitchenAlerts")
    } else emptyListStream()

    // Mode 3 Shop's Streams (role-scoped for Staff sessions)
    private val shopBranchesStream = if (!isStaffSession || (initialMode == BusinessMode.SHOPS && initialRole == UserRole.SHOP_STAFF)) {
        shopRepository.observeBranches(currentUserId).toStreamResult("shopBranches")
    } else emptyListStream()

    private val shopProductsStream = if (!isStaffSession || (initialMode == BusinessMode.SHOPS && (initialRole == UserRole.SHOP_STAFF || initialRole == UserRole.GROCERY_STAFF))) {
        shopRepository.observeProducts(currentUserId).toStreamResult("shopProducts")
    } else emptyListStream()

    private val shopTransfersStream = if (!isStaffSession) {
        shopRepository.observeTransfers(currentUserId).toStreamResult("shopTransfers")
    } else emptyListStream()

    private val shopStaffStream = if (!isStaffSession || (initialMode == BusinessMode.SHOPS && initialRole == UserRole.SHOP_STAFF)) {
        shopRepository.observeStaff(currentUserId).toStreamResult("shopStaff")
    } else emptyListStream()

    private val shopAttendanceStream = if (!isStaffSession || (initialMode == BusinessMode.SHOPS && initialRole == UserRole.SHOP_STAFF)) {
        shopRepository.observeAttendance(currentUserId).toStreamResult("shopAttendance")
    } else emptyListStream()

    private val shopLeavesStream = if (!isStaffSession || (initialMode == BusinessMode.SHOPS && initialRole == UserRole.SHOP_STAFF)) {
        shopRepository.observeLeaves(currentUserId).toStreamResult("shopLeaves")
    } else emptyListStream()

    private val shopSalesStream = if (!isStaffSession || (initialMode == BusinessMode.SHOPS && (initialRole == UserRole.SHOP_STAFF || initialRole == UserRole.GROCERY_STAFF))) {
        shopRepository.observeSales(currentUserId).toStreamResult("shopSales")
    } else emptyListStream()

    private val shopDistributorsStream = if (!isStaffSession) {
        shopRepository.observeDistributors(currentUserId).toStreamResult("shopDistributors")
    } else emptyListStream()

    private val bakiCustomersStream = if (!isStaffSession || (initialMode == BusinessMode.SHOPS && initialRole == UserRole.GROCERY_STAFF)) {
        shopRepository.observeBakiCustomers(currentUserId).toStreamResult("groceryBakiCustomers")
    } else emptyListStream()

    private val bakiEntriesStream = if (!isStaffSession || (initialMode == BusinessMode.SHOPS && initialRole == UserRole.GROCERY_STAFF)) {
        shopRepository.observeBakiEntries(currentUserId).toStreamResult("groceryBakiEntries")
    } else emptyListStream()

    private val securityGroup1 = combine(profileStream, guardsStream, attendanceStream, dutyChartsStream) { p, g, a, d ->
        listOf(p, g, a, d)
    }
    private val securityGroup2 = combine(leavesStream, complaintsStream, sosStream, _initialRoleSynced) { l, c, s, synced ->
        listOf(l, c, s, synced)
    }
    private val hospitalityGroup1 = combine(menuStream, hospitalityStaffStream, bookingsStream, ordersStream) { m, st, b, o ->
        listOf(m, st, b, o)
    }
    private val hospitalityGroup2 = combine(customersStream, feedbackStream, kitchenAlertsStream) { cu, fb, ka ->
        listOf(cu, fb, ka)
    }
    private val shopGroup1 = combine(shopBranchesStream, shopProductsStream, shopTransfersStream, shopStaffStream) { br, pr, tr, st ->
        listOf(br, pr, tr, st)
    }
    private val shopGroup2 = combine(shopAttendanceStream, shopLeavesStream, shopSalesStream, shopDistributorsStream) { at, lv, sl, di ->
        listOf(at, lv, sl, di)
    }
    private val shopAndOverridesGroup = combine(
        bakiCustomersStream,
        bakiEntriesStream,
        _selectedGuardIdOverride,
        _selectedClientGuardIdOverride,
        combine(_selectedShopBranchOverride, _selectedShopStaffOverride) { b, s -> b to s }
    ) { bc, be, gId, cGId, shopOv ->
        listOf(bc, be, gId, cGId, shopOv.first, shopOv.second)
    }

    private val coreCombinedGroup = combine(
        securityGroup1,
        securityGroup2,
        hospitalityGroup1,
        hospitalityGroup2
    ) { s1, s2, h1, h2 ->
        listOf(s1, s2, h1, h2)
    }

    private val shopCombinedGroup = combine(
        shopGroup1,
        shopGroup2,
        shopAndOverridesGroup
    ) { sh1, sh2, shOv ->
        Triple(sh1, sh2, shOv)
    }

    val uiState: StateFlow<CrmUiState> = combine(
        coreCombinedGroup,
        shopCombinedGroup
    ) { core, (sh1, sh2, shOv) ->
        val sec1 = core[0]
        val sec2 = core[1]
        val hosp1 = core[2]
        val hosp2 = core[3]

        @Suppress("UNCHECKED_CAST")
        val profileRes = sec1[0] as StreamResult<UserWorkspaceProfile?>
        @Suppress("UNCHECKED_CAST")
        val guardsRes = sec1[1] as StreamResult<List<SecurityGuard>>
        @Suppress("UNCHECKED_CAST")
        val attendanceRes = sec1[2] as StreamResult<List<GuardAttendance>>
        @Suppress("UNCHECKED_CAST")
        val chartsRes = sec1[3] as StreamResult<List<DutyChartEntry>>
        @Suppress("UNCHECKED_CAST")
        val leavesRes = sec2[0] as StreamResult<List<LeaveRequest>>
        @Suppress("UNCHECKED_CAST")
        val complaintsRes = sec2[1] as StreamResult<List<ClientComplaint>>
        @Suppress("UNCHECKED_CAST")
        val sosRes = sec2[2] as StreamResult<List<SosAlert>>
        val initialSynced = sec2[3] as Boolean

        @Suppress("UNCHECKED_CAST")
        val menuRes = hosp1[0] as StreamResult<List<MenuItem>>
        @Suppress("UNCHECKED_CAST")
        val hStaffRes = hosp1[1] as StreamResult<List<HospitalityStaff>>
        @Suppress("UNCHECKED_CAST")
        val bookingsRes = hosp1[2] as StreamResult<List<HospitalityBooking>>
        @Suppress("UNCHECKED_CAST")
        val ordersRes = hosp1[3] as StreamResult<List<HospitalityOrder>>
        @Suppress("UNCHECKED_CAST")
        val customersRes = hosp2[0] as StreamResult<List<HospitalityCustomer>>
        @Suppress("UNCHECKED_CAST")
        val feedbackRes = hosp2[1] as StreamResult<List<CustomerFeedback>>
        @Suppress("UNCHECKED_CAST")
        val kitchenAlertsRes = hosp2[2] as StreamResult<List<KitchenEmergencyAlert>>

        @Suppress("UNCHECKED_CAST")
        val shopBranchesRes = sh1[0] as StreamResult<List<ShopBranch>>
        @Suppress("UNCHECKED_CAST")
        val shopProductsRes = sh1[1] as StreamResult<List<ShopProduct>>
        @Suppress("UNCHECKED_CAST")
        val shopTransfersRes = sh1[2] as StreamResult<List<ShopTransfer>>
        @Suppress("UNCHECKED_CAST")
        val shopStaffRes = sh1[3] as StreamResult<List<ShopStaff>>
        @Suppress("UNCHECKED_CAST")
        val shopAttendanceRes = sh2[0] as StreamResult<List<ShopAttendance>>
        @Suppress("UNCHECKED_CAST")
        val shopLeavesRes = sh2[1] as StreamResult<List<ShopLeave>>
        @Suppress("UNCHECKED_CAST")
        val shopSalesRes = sh2[2] as StreamResult<List<ShopSale>>
        @Suppress("UNCHECKED_CAST")
        val shopDistributorsRes = sh2[3] as StreamResult<List<ShopDistributor>>
        @Suppress("UNCHECKED_CAST")
        val bakiCustomersRes = shOv[0] as StreamResult<List<GroceryBakiCustomer>>
        @Suppress("UNCHECKED_CAST")
        val bakiEntriesRes = shOv[1] as StreamResult<List<GroceryBakiEntry>>
        val guardOverride = shOv[2] as String?
        val clientGuardOverride = shOv[3] as String?
        val shopBranchOverride = shOv[4] as String?
        val shopStaffOverride = shOv[5] as String?

        val allStreams = listOf(
            profileRes, guardsRes, attendanceRes, chartsRes, leavesRes, complaintsRes, sosRes,
            menuRes, hStaffRes, bookingsRes, ordersRes, customersRes, feedbackRes, kitchenAlertsRes,
            shopBranchesRes, shopProductsRes, shopTransfersRes, shopStaffRes, shopAttendanceRes,
            shopLeavesRes, shopSalesRes, shopDistributorsRes, bakiCustomersRes, bakiEntriesRes
        )
        val firstError = allStreams.filterIsInstance<StreamResult.Error>().firstOrNull()
        if (firstError != null) {
            return@combine CrmUiState.Error(firstError.message)
        }
        if (allStreams.any { it is StreamResult.Loading }) {
            return@combine CrmUiState.Loading
        }

        val profile = (profileRes as StreamResult.Data).value
            ?: UserWorkspaceProfile(
                userId = currentUserId,
                malikName = defaultDisplayName,
                activeMode = initialMode.name,
                activeShopBrand = initialBrand.name,
                activeRole = initialRole.name
            )
        val activeMode = if (isStaffSession) initialMode else if (initialSynced) profile.resolvedMode() else initialMode
        val activeShopBrand = if (isStaffSession) initialBrand else if (initialSynced) profile.resolvedShopBrand() else initialBrand
        val activeRole = if (isStaffSession) initialRole else if (initialSynced) profile.resolvedRole() else initialRole

        val rawGuards = (guardsRes as StreamResult.Data).value
        val attendance = (attendanceRes as StreamResult.Data).value
        val charts = (chartsRes as StreamResult.Data).value
        val leaves = (leavesRes as StreamResult.Data).value
        val complaints = (complaintsRes as StreamResult.Data).value
        val sosAlerts = (sosRes as StreamResult.Data).value

        val menuItems = (menuRes as StreamResult.Data).value
        val hospitalityStaff = (hStaffRes as StreamResult.Data).value
        val bookings = (bookingsRes as StreamResult.Data).value
        val rawOrders = (ordersRes as StreamResult.Data).value
        val orders = if (isStaffSession && activeRole == UserRole.DELIVERY) {
            rawOrders.filter { it.resolvedOrderType() == HospitalityOrderType.DELIVERY }
        } else {
            rawOrders
        }
        val customers = (customersRes as StreamResult.Data).value
        val feedback = (feedbackRes as StreamResult.Data).value
        val kitchenAlerts = (kitchenAlertsRes as StreamResult.Data).value

        val allShopBranches = (shopBranchesRes as StreamResult.Data).value.filter { it.resolvedBrand() == activeShopBrand }
        val allBrandProducts = (shopProductsRes as StreamResult.Data).value.filter { it.resolvedBrand() == activeShopBrand }
        val brandTransfers = (shopTransfersRes as StreamResult.Data).value.filter { it.resolvedBrand() == activeShopBrand }
        val rawBrandStaff = (shopStaffRes as StreamResult.Data).value.filter { it.resolvedBrand() == activeShopBrand }
        val brandAttendance = (shopAttendanceRes as StreamResult.Data).value.filter { it.resolvedBrand() == activeShopBrand }
        val brandLeaves = (shopLeavesRes as StreamResult.Data).value.filter { it.resolvedBrand() == activeShopBrand }
        val brandSales = (shopSalesRes as StreamResult.Data).value.filter { it.resolvedBrand() == activeShopBrand }
        val brandDistributors = (shopDistributorsRes as StreamResult.Data).value.filter { it.resolvedBrand() == activeShopBrand }
        val bakiCustomers = (bakiCustomersRes as StreamResult.Data).value
        val bakiEntries = (bakiEntriesRes as StreamResult.Data).value

        val todayKey = SecurityDateUtils.todayKey()
        val soonCutoffKey = SecurityDateUtils.dateKeyOffset(7)
        val todayAttendance = attendance.filter { it.dateKey == todayKey }
        val absentToday = todayAttendance.filter { it.resolvedStatus() == AttendanceStatus.ABSENT }
        val absentGuardIds = absentToday.map { it.guardId }.toSet()

        val selectedGuardForRole = rawGuards.firstOrNull {
            val targetId = guardOverride ?: profile.activeGuardId
            targetId.isNotBlank() && it.id == targetId
        } ?: rawGuards.firstOrNull {
            pendingMobile.isNotBlank() && it.phone.equals(pendingMobile.trim(), ignoreCase = true)
        } ?: rawGuards.firstOrNull()

        // Privacy rule: in Staff session, redact phone/aadhar/dailyRate of other guards
        val guards = if (isStaffSession) {
            rawGuards.map { g ->
                if (g.id == selectedGuardForRole?.id) g
                else g.copy(phone = "", address = "", aadhar = "", dailyRate = 0.0)
            }
        } else {
            rawGuards
        }

        val availableReplacementGuards = guards.filter {
            it.available && it.id !in absentGuardIds
        }

        val salarySummaries = guards.map { guard ->
            val guardAtts = attendance.filter { it.guardId == guard.id }
            val presentDays = guardAtts.count { it.resolvedStatus() == AttendanceStatus.PRESENT }
            val lateDays = guardAtts.count { it.resolvedStatus() == AttendanceStatus.LATE }
            val absentDays = guardAtts.count { it.resolvedStatus() == AttendanceStatus.ABSENT }
            val replacedDays = guardAtts.count { it.resolvedStatus() == AttendanceStatus.REPLACED }
            val earned = (presentDays * guard.dailyRate) + (lateDays * guard.dailyRate * 0.85)
            GuardSalarySummary(
                guard = guard,
                presentDays = presentDays,
                lateDays = lateDays,
                absentDays = absentDays,
                replacedDays = replacedDays,
                earnedSalary = earned
            )
        }

        val selectedClientGuard = guards.firstOrNull {
            !clientGuardOverride.isNullOrBlank() && it.id == clientGuardOverride
        } ?: guards.firstOrNull {
            val clientKey = pendingClientName.ifBlank { profile.activeClientName }
            clientKey.isNotBlank() && (
                it.clientName.contains(clientKey, ignoreCase = true) ||
                    it.assignedSite.contains(clientKey, ignoreCase = true)
                )
        } ?: guards.firstOrNull()

        val todayOrders = orders.filter { it.dateKey == todayKey }
        val todaySale = todayOrders.sumOf { it.totalAmount }
        val todayCost = todayOrders.sumOf { it.estimatedCost }
        val todayProfit = (todaySale - todayCost).coerceAtLeast(0.0)
        val lowStock = menuItems.filter { it.hasLowStock() }
        val avgRating = if (feedback.isEmpty()) 0.0 else feedback.map { it.rating.toDouble() }.average()

        val activeShopBranch = allShopBranches.firstOrNull {
            val targetBranch = shopBranchOverride ?: profile.activeBranchId
            targetBranch.isNotBlank() && it.id == targetBranch
        } ?: allShopBranches.firstOrNull()

        val branchScopedProducts = if (
            activeShopBrand != ShopBrand.GROCERY &&
            activeRole == UserRole.BRANCH_OWNER &&
            activeShopBranch != null
        ) {
            allBrandProducts.filter { it.branchId.isBlank() || it.branchId == activeShopBranch.id }
        } else {
            allBrandProducts
        }

        val selectedShopStaff = rawBrandStaff.firstOrNull {
            !shopStaffOverride.isNullOrBlank() && it.id == shopStaffOverride
        } ?: rawBrandStaff.firstOrNull {
            pendingMobile.isNotBlank() && it.phone.equals(pendingMobile.trim(), ignoreCase = true)
        } ?: rawBrandStaff.firstOrNull()

        // Privacy rule: in Staff session, redact phone/salary of other shop staff
        val brandStaff = if (isStaffSession) {
            rawBrandStaff.map { st ->
                if (st.id == selectedShopStaff?.id) st
                else st.copy(phone = "", salaryMonthly = 0.0, salaryNotice = "")
            }
        } else {
            rawBrandStaff
        }

        val todayShopSales = brandSales.filter { it.dateKey == todayKey }
        val todayShopTotalSale = todayShopSales.sumOf { it.totalAmount }

        CrmUiState.Ready(
            profile = profile,
            activeMode = activeMode,
            activeShopBrand = activeShopBrand,
            activeRole = activeRole,
            isStaffSession = isStaffSession,
            todayKey = todayKey,
            guards = guards,
            attendance = attendance,
            todayAttendance = todayAttendance,
            dutyCharts = charts,
            leaves = leaves,
            complaints = complaints,
            sosAlerts = sosAlerts,
            activeSosAlerts = sosAlerts.filter { it.resolvedStatus() == SosStatus.ACTIVE },
            absentToday = absentToday,
            availableReplacementGuards = availableReplacementGuards,
            salarySummaries = salarySummaries,
            selectedGuardForRole = selectedGuardForRole,
            selectedClientGuard = selectedClientGuard,
            menuItems = menuItems,
            lowStockItems = lowStock,
            hospitalityStaff = hospitalityStaff,
            hospitalityBookings = bookings,
            hospitalityOrders = orders,
            todayHospitalityOrders = todayOrders,
            todayTotalSale = todaySale,
            todayTotalProfit = todayProfit,
            hospitalityCustomers = customers,
            hospitalityFeedback = feedback,
            averageRating = avgRating,
            kitchenAlerts = kitchenAlerts,
            activeKitchenAlerts = kitchenAlerts.filter { it.resolvedStatus() == SosStatus.ACTIVE },
            shopBranches = allShopBranches,
            activeShopBranch = activeShopBranch,
            shopProducts = branchScopedProducts,
            allBrandShopProducts = allBrandProducts,
            lowStockShopProducts = branchScopedProducts.filter { it.hasLowStock() },
            expiringShopProducts = branchScopedProducts.filter { it.isExpiringOrExpired(todayKey, soonCutoffKey) },
            shopTransfers = brandTransfers,
            shopStaff = brandStaff,
            selectedShopStaff = selectedShopStaff,
            shopAttendance = brandAttendance,
            shopLeaves = brandLeaves,
            shopSales = brandSales,
            todayShopSales = todayShopSales,
            todayShopTotalSale = todayShopTotalSale,
            shopDistributors = brandDistributors,
            groceryBakiCustomers = bakiCustomers,
            groceryBakiEntries = bakiEntries,
            totalGroceryBakiDue = bakiCustomers.sumOf { it.totalBakiDue }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CrmUiState.Loading
    )

    // =========================================================================
    // WORKSPACE & CREDENTIAL ACTIONS
    // =========================================================================

    fun regenerateInviteLink(state: CrmUiState.Ready) {
        if (isStaffSession) return
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repository.regenerateInviteCode(
                    userId = currentUserId,
                    oldCode = state.profile.ownerCode,
                    oldToken = state.profile.inviteLinkToken,
                    businessName = state.profile.businessName,
                    mode = state.activeMode,
                    brand = state.activeShopBrand
                ).onSuccess { (newCode, _) ->
                    _messages.tryEmit("New Invite Link & Owner Code ($newCode) generated. Old links disabled.")
                }.onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Failed to regenerate invite link")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun switchMode(mode: BusinessMode) {
        if (isStaffSession) return
        val currentState = uiState.value as? CrmUiState.Ready
        val currentBrand = currentState?.activeShopBrand ?: initialBrand
        val targetRole = if (currentState != null && currentState.activeRole in UserRole.rolesForMode(mode, currentBrand)) {
            currentState.activeRole
        } else {
            UserRole.defaultRoleFor(mode, currentBrand)
        }
        runMutation("Switched to ${mode.label}") {
            repository.updateActiveModeAndRole(mode, targetRole)
        }
    }

    fun switchModeAndBrand(mode: BusinessMode, brand: ShopBrand, role: UserRole) {
        if (isStaffSession) return
        val allowedRole = if (role in UserRole.rolesForMode(mode, brand)) role else UserRole.defaultRoleFor(mode, brand)
        runMutation("Switched to ${brand.label} (${allowedRole.label})") {
            repository.updateActiveModeBrandAndRole(mode, brand, allowedRole)
        }
    }

    fun switchRole(role: UserRole) {
        if (isStaffSession) return
        val currentState = uiState.value as? CrmUiState.Ready
        val currentBrand = currentState?.activeShopBrand ?: initialBrand
        val targetMode = when (role) {
            UserRole.GUARD, UserRole.CLIENT -> BusinessMode.SECURITY
            UserRole.WAITER, UserRole.KITCHEN, UserRole.DELIVERY -> BusinessMode.HOSPITALITY
            UserRole.BRANCH_OWNER, UserRole.SHOP_STAFF, UserRole.SUPER_OWNER,
            UserRole.GROCERY_OWNER, UserRole.GROCERY_STAFF -> BusinessMode.SHOPS
            UserRole.OWNER -> currentState?.activeMode?.takeIf { it != BusinessMode.SHOPS } ?: BusinessMode.SECURITY
        }
        val resolvedBrand = when (role) {
            UserRole.GROCERY_OWNER, UserRole.GROCERY_STAFF -> ShopBrand.GROCERY
            UserRole.BRANCH_OWNER, UserRole.SHOP_STAFF, UserRole.SUPER_OWNER ->
                if (currentBrand == ShopBrand.GROCERY) ShopBrand.ICECREAM else currentBrand
            else -> currentBrand
        }
        runMutation("Switched to ${role.label} Dashboard") {
            repository.updateActiveModeBrandAndRole(targetMode, resolvedBrand, role)
        }
    }

    fun selectShopBranch(branchId: String) {
        _selectedShopBranchOverride.value = branchId
        if (!isStaffSession) {
            viewModelScope.launch {
                repository.setActiveBranchId(branchId)
            }
        }
    }

    fun selectShopStaffProfile(staffId: String) {
        _selectedShopStaffOverride.value = staffId
    }

    fun selectGuardProfile(guardId: String) {
        _selectedGuardIdOverride.value = guardId
        if (!isStaffSession) {
            viewModelScope.launch {
                repository.setActiveGuardId(guardId)
            }
        }
    }

    fun selectClientGuard(guardId: String) {
        _selectedClientGuardIdOverride.value = guardId
    }

    fun unlockWithCredentials(mobile: String, password: String, profile: UserWorkspaceProfile) {
        if (!profile.hasConfiguredPasscode()) {
            _isMalikLocked.value = false
            _lockError.value = null
            return
        }
        val mobileMatches = profile.mobileNumber.isBlank() ||
            profile.mobileNumber.equals(mobile.trim(), ignoreCase = true)
        val passwordMatches = PasscodeHasher.verifyPassword(
            password,
            profile.passcodeSalt,
            profile.passcodeHash
        )
        if (mobileMatches && passwordMatches) {
            _isMalikLocked.value = false
            _lockError.value = null
        } else {
            _lockError.value = "Invalid mobile number or Owner password."
        }
    }

    fun bypassLockViaVerifiedGoogle() {
        _isMalikLocked.value = false
        _lockError.value = null
    }

    fun lockWorkspace() {
        _isMalikLocked.value = true
        _lockError.value = null
    }

    fun updateAgencySettings(ownerName: String, businessName: String, mobile: String, newPassword: String?) {
        runMutation("Workspace settings saved") {
            repository.updateAgencySettings(ownerName, businessName, mobile, newPassword)
        }
    }

    // =========================================================================
    // MODE 1 SECURITY ACTIONS (Preserved Intact)
    // =========================================================================

    fun addGuard(
        name: String,
        phone: String,
        address: String,
        aadhar: String,
        photoBase64: String,
        shift: DutyShift,
        assignedSite: String,
        clientName: String,
        dailyRate: Double
    ) {
        runMutation("Guard added: $name") {
            repository.addGuard(
                name = name,
                phone = phone,
                address = address,
                aadhar = aadhar,
                photoBase64 = photoBase64,
                shift = shift,
                assignedSite = assignedSite,
                clientName = clientName,
                dailyRate = dailyRate
            )
        }
    }

    fun updateGuardShift(guardId: String, shift: DutyShift) {
        runMutation("Updated shift to ${shift.label}") {
            repository.updateGuardShift(guardId, shift)
        }
    }

    fun toggleGuardAvailability(guard: SecurityGuard) {
        val next = !guard.available
        runMutation(
            if (next) "${guard.name} marked Available for Replacement"
            else "${guard.name} marked On Duty"
        ) {
            repository.toggleGuardAvailability(guard.id, next)
        }
    }

    fun deleteGuard(guardId: String) {
        runMutation("Guard removed") {
            repository.deleteGuard(guardId)
        }
    }

    fun markAttendance(guard: SecurityGuard, status: AttendanceStatus) {
        runMutation("${guard.name} marked ${status.label}") {
            repository.markAttendance(guard, status)
        }
    }

    fun guardCheckIn(guard: SecurityGuard) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val minute = Calendar.getInstance().get(Calendar.MINUTE)
        val shiftStart = guard.resolvedShift().startHour24
        val isLate = when (guard.resolvedShift()) {
            DutyShift.NIGHT -> hour == 22 && minute > 15 || hour == 23 || hour in 0..4
            else -> hour > shiftStart || (hour == shiftStart && minute > 15)
        }
        val status = if (isLate) AttendanceStatus.LATE else AttendanceStatus.PRESENT
        runMutation("Checked in (${status.label}) at ${SecurityDateUtils.currentTimeLabel()}") {
            repository.markAttendance(guard, status, checkInTime = SecurityDateUtils.currentTimeLabel())
        }
    }

    fun guardCheckOut(guard: SecurityGuard) {
        runMutation("Checked out at ${SecurityDateUtils.currentTimeLabel()}") {
            repository.guardCheckOut(guard)
        }
    }

    fun replaceAbsentGuard(absentAttendance: GuardAttendance, replacementGuard: SecurityGuard) {
        runMutation("${replacementGuard.name} assigned to replace ${absentAttendance.guardName}") {
            repository.replaceAbsentGuard(absentAttendance, replacementGuard)
        }
    }

    fun autoGenerateWeeklyDutyChart(guards: List<SecurityGuard>) {
        runMutation("7-Day Duty Chart generated for ${guards.size} guard(s)") {
            repository.autoGenerateWeeklyDutyChart(guards)
        }
    }

    fun applyLeave(guard: SecurityGuard, fromDate: String, toDate: String, reason: String) {
        runMutation("Leave request submitted") {
            repository.applyLeave(guard, fromDate, toDate, reason)
        }
    }

    fun reviewLeave(leaveId: String, approve: Boolean) {
        val next = if (approve) LeaveStatus.APPROVED else LeaveStatus.REJECTED
        runMutation("Leave ${next.label}") {
            repository.reviewLeave(leaveId, next, if (approve) "Approved by Owner" else "Rejected by Owner")
        }
    }

    fun shareMyLiveLocation(context: Context, guard: SecurityGuard) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val coords = LocationFetcher.fetchCurrentCoordinates(context)
                if (coords == null) {
                    _messages.tryEmit("GPS fix unavailable. Enable device Location/GPS and try again.")
                    return@launch
                }
                val (lat, lng) = coords
                val label = String.format(Locale.US, "%.5f, %.5f", lat, lng)
                repository.updateGuardLiveLocation(guard.id, lat, lng, label, sharing = true)
                    .onSuccess { _messages.tryEmit("Live GPS shared: $label") }
                    .onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to share location") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun stopSharingLocation(guard: SecurityGuard) {
        runMutation("Location sharing paused") {
            repository.updateGuardLiveLocation(
                guardId = guard.id,
                lat = guard.lastLat,
                lng = guard.lastLng,
                label = guard.lastLocationLabel,
                sharing = false
            )
        }
    }

    fun triggerSosEmergency(context: Context, guard: SecurityGuard) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val coords = LocationFetcher.fetchCurrentCoordinates(context)
                val lat = coords?.first ?: guard.lastLat
                val lng = coords?.second ?: guard.lastLng
                if (coords != null) {
                    val label = String.format(Locale.US, "%.5f, %.5f", lat, lng)
                    repository.updateGuardLiveLocation(guard.id, lat, lng, label, sharing = true)
                }
                repository.triggerSosAlert(
                    guard = guard,
                    lat = lat,
                    lng = lng,
                    message = "SOS EMERGENCY from ${guard.name} at ${guard.assignedSite}!"
                ).onSuccess {
                    _messages.tryEmit("SOS EMERGENCY ALERT SENT TO OWNER!")
                }.onFailure {
                    _messages.tryEmit(it.localizedMessage ?: "Failed to send SOS")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun resolveSosAlert(alertId: String) {
        runMutation("SOS alert marked Resolved") {
            repository.resolveSosAlert(alertId)
        }
    }

    fun submitComplaint(
        clientName: String,
        clientPhone: String,
        guard: SecurityGuard?,
        siteName: String,
        subject: String,
        description: String
    ) {
        runMutation("Complaint submitted to OMZOO Owner") {
            repository.submitComplaint(clientName, clientPhone, guard, siteName, subject, description)
        }
    }

    fun resolveComplaint(complaintId: String) {
        runMutation("Complaint marked Resolved") {
            repository.resolveComplaint(complaintId)
        }
    }

    fun downloadDailyPdfReport(context: Context, state: CrmUiState.Ready) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val todayCharts = state.dutyCharts.filter { it.dateKey == state.todayKey }
                DailyPdfReportGenerator.generateAndShareDailyReport(
                    context = context,
                    businessName = state.profile.businessName,
                    dateKey = state.todayKey,
                    guards = state.guards,
                    todayAttendance = state.todayAttendance,
                    todayCharts = todayCharts,
                    salaries = state.salarySummaries,
                    leaves = state.leaves,
                    sosAlerts = state.sosAlerts
                ).onSuccess { msg ->
                    _messages.tryEmit(msg)
                }.onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Failed to generate PDF report")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    // =========================================================================
    // MODE 2 RESTAURANT / HOTEL / CAFE ACTIONS
    // =========================================================================

    fun saveMenuItem(
        existingId: String?,
        name: String,
        category: String,
        price: Double,
        costPrice: Double,
        photoBase64: String,
        discountPercent: Double,
        offerTitle: String,
        stockQty: Long,
        lowStockThreshold: Long,
        available: Boolean
    ) {
        runMutation(if (existingId == null) "Added menu item: $name" else "Updated menu item: $name") {
            hospitalityRepository.saveMenuItem(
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
        }
    }

    fun updateMenuItemOffer(itemId: String, discountPercent: Double, offerTitle: String) {
        runMutation("Offer updated ($discountPercent% off)") {
            hospitalityRepository.updateMenuItemOffer(itemId, discountPercent, offerTitle)
        }
    }

    fun restockMenuItem(item: MenuItem, addQty: Long = 10L) {
        runMutation("Restocked ${item.name} (+${addQty})") {
            hospitalityRepository.adjustMenuItemStock(item.id, item.stockQty + addQty)
        }
    }

    fun adjustMenuItemStock(itemId: String, newStockQty: Long) {
        runMutation("Stock updated to $newStockQty") {
            hospitalityRepository.adjustMenuItemStock(itemId, newStockQty)
        }
    }

    fun toggleMenuItemAvailability(item: MenuItem) {
        val next = !item.itemAvailable
        runMutation("${item.name} marked ${if (next) "Available" else "Unavailable"}") {
            hospitalityRepository.toggleMenuItemAvailability(item.id, next)
        }
    }

    fun deleteMenuItem(itemId: String) {
        runMutation("Menu item deleted") {
            hospitalityRepository.deleteMenuItem(itemId)
        }
    }

    fun addHospitalityStaff(
        name: String,
        phone: String,
        staffRole: HospitalityStaffRole,
        shift: DutyShift,
        salaryMonthly: Double
    ) {
        runMutation("Added ${staffRole.label}: $name") {
            hospitalityRepository.addStaff(name, phone, staffRole, shift, salaryMonthly)
        }
    }

    fun toggleStaffOnDuty(staff: HospitalityStaff) {
        val next = !staff.onDuty
        runMutation("${staff.name} is now ${if (next) "On Duty" else "Off Duty"}") {
            hospitalityRepository.toggleStaffOnDuty(staff.id, next)
        }
    }

    fun deleteHospitalityStaff(staffId: String) {
        runMutation("Staff member removed") {
            hospitalityRepository.deleteStaff(staffId)
        }
    }

    fun createBooking(
        bookingType: BookingType,
        customerName: String,
        customerPhone: String,
        unitLabel: String,
        guestCount: Long,
        bookingTime: String,
        roomTariff: Double,
        notes: String,
        initialStatus: BookingStatus = BookingStatus.PENDING
    ) {
        runMutation("${bookingType.label} saved for $unitLabel") {
            hospitalityRepository.createBooking(
                bookingType = bookingType,
                customerName = customerName,
                customerPhone = customerPhone,
                unitLabel = unitLabel,
                guestCount = guestCount,
                bookingTime = bookingTime,
                roomTariff = roomTariff,
                notes = notes,
                initialStatus = initialStatus
            )
        }
    }

    fun updateBookingStatus(bookingId: String, status: BookingStatus) {
        runMutation("Booking marked ${status.label}") {
            hospitalityRepository.updateBookingStatus(bookingId, status)
        }
    }

    fun deleteBooking(bookingId: String) {
        runMutation("Booking removed") {
            hospitalityRepository.deleteBooking(bookingId)
        }
    }

    fun placeHospitalityOrder(
        selections: List<CartMenuSelection>,
        orderType: HospitalityOrderType,
        tableOrRoom: String,
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        extraDiscount: Double,
        urgentOrder: Boolean,
        markPaidImmediately: Boolean,
        assignedStaffName: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                hospitalityRepository.placeOrderAndDeductStock(
                    selections = selections,
                    orderType = orderType,
                    tableOrRoom = tableOrRoom,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    deliveryAddress = deliveryAddress,
                    extraDiscount = extraDiscount,
                    urgentOrder = urgentOrder,
                    markPaidImmediately = markPaidImmediately,
                    assignedStaffName = assignedStaffName
                ).onSuccess { kot ->
                    _messages.tryEmit("Order $kot created & sent to Kitchen KOT!")
                }.onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Failed to create order")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun updateOrderStatus(
        orderId: String,
        status: OrderStatus,
        assignedStaffName: String? = null,
        urgentOrder: Boolean? = null,
        paid: Boolean? = null
    ) {
        runMutation("Order updated to ${status.label}") {
            hospitalityRepository.updateOrderStatus(orderId, status, assignedStaffName, urgentOrder, paid)
        }
    }

    fun settleOrderBill(order: HospitalityOrder) {
        runMutation("Bill settled for ${order.orderNumber}") {
            hospitalityRepository.settleOrderBill(order)
        }
    }

    fun settleTableOrRoomOrders(unitLabel: String, orders: List<HospitalityOrder>) {
        runMutation("All bills settled for $unitLabel") {
            hospitalityRepository.settleOrdersGroup(orders)
        }
    }

    fun shareDeliveryLiveLocation(context: Context, order: HospitalityOrder) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val coords = LocationFetcher.fetchCurrentCoordinates(context)
                if (coords == null) {
                    _messages.tryEmit("GPS fix unavailable. Enable Location and try again.")
                    return@launch
                }
                hospitalityRepository.updateOrderDeliveryCoordinates(order.id, coords.first, coords.second)
                    .onSuccess {
                        _messages.tryEmit(
                            String.format(
                                Locale.US,
                                "Delivery GPS updated for %s: %.5f, %.5f",
                                order.orderNumber,
                                coords.first,
                                coords.second
                            )
                        )
                    }
                    .onFailure { err ->
                        _messages.tryEmit(err.localizedMessage ?: "Failed to update delivery GPS")
                    }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun upsertLoyaltyCustomer(customerId: String?, name: String, phone: String, points: Long) {
        runMutation("Loyalty saved for $name ($points pts)") {
            hospitalityRepository.upsertLoyaltyCustomer(customerId, name, phone, points)
        }
    }

    fun submitFeedback(customerName: String, rating: Long, comment: String, orderOrUnit: String) {
        runMutation("Rating & feedback saved") {
            hospitalityRepository.submitFeedback(customerName, rating, comment, orderOrUnit)
        }
    }

    fun triggerKitchenEmergency(triggeredBy: String, message: String, orderNumber: String = "") {
        runMutation("URGENT KITCHEN ALERT SENT!") {
            hospitalityRepository.triggerKitchenEmergencyAlert(triggeredBy, message, orderNumber)
        }
    }

    fun resolveKitchenEmergency(alertId: String) {
        runMutation("Kitchen emergency alert resolved") {
            hospitalityRepository.resolveKitchenEmergencyAlert(alertId)
        }
    }

    fun downloadHospitalityPdfReport(context: Context, state: CrmUiState.Ready) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                DailyPdfReportGenerator.generateAndShareHospitalityReport(
                    context = context,
                    businessName = state.profile.businessName,
                    dateKey = state.todayKey,
                    todayOrders = state.todayHospitalityOrders,
                    todaySale = state.todayTotalSale,
                    todayProfit = state.todayTotalProfit,
                    lowStockItems = state.lowStockItems,
                    bookings = state.hospitalityBookings
                ).onSuccess { msg ->
                    _messages.tryEmit(msg)
                }.onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Failed to generate Daily Hisab PDF")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    // =========================================================================
    // MODE 3 SHOP'S (ICECREAM / COLDDRINK / GROCERY) ACTIONS
    // =========================================================================

    fun saveShopBranch(
        existingId: String?,
        brand: ShopBrand,
        name: String,
        location: String,
        managerName: String,
        phone: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                shopRepository.saveBranch(existingId, brand, name, location, managerName, phone)
                    .onSuccess { newId ->
                        _selectedShopBranchOverride.value = newId
                        repository.setActiveBranchId(newId)
                        _messages.tryEmit("Branch saved: $name")
                    }
                    .onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to save branch") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun toggleBranchBlocked(branch: ShopBranch) {
        val next = !branch.blocked
        runMutation(
            if (next) "${branch.name} BLOCKED by Super Owner"
            else "${branch.name} UNBLOCKED & Active"
        ) {
            shopRepository.toggleBranchBlocked(branch.id, next)
        }
    }

    fun saveShopProduct(
        existingId: String?,
        brand: ShopBrand,
        branchId: String,
        branchName: String,
        name: String,
        barcode: String,
        unitLabel: String,
        price: Double,
        costPrice: Double,
        stockQty: Long,
        lowStockThreshold: Long,
        bottlesPerCrate: Long,
        cratesCount: Long,
        looseBottlesCount: Long,
        expiryDateKey: String,
        discountPercent: Double,
        offerTitle: String
    ) {
        runMutation(if (existingId == null) "Added item: $name" else "Updated item: $name") {
            shopRepository.saveShopProduct(
                existingId = existingId,
                brand = brand,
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
        }
    }

    fun adjustShopProductStock(product: ShopProduct, deltaUnits: Long) {
        val sign = if (deltaUnits >= 0) "+$deltaUnits" else "$deltaUnits"
        runMutation("${product.name} stock $sign") {
            shopRepository.adjustProductStock(product, deltaUnits)
        }
    }

    fun logShopDamage(product: ShopProduct, damageQty: Long) {
        runMutation("Logged $damageQty damaged unit(s) for ${product.name}") {
            shopRepository.logDamageQty(product, damageQty)
        }
    }

    fun updateShopOffer(productId: String, discountPercent: Double, offerTitle: String) {
        runMutation("Offer updated ($discountPercent% OFF)") {
            shopRepository.updateProductOffer(productId, discountPercent, offerTitle)
        }
    }

    fun recordEmptyBottleReturn(product: ShopProduct, returnedBottles: Long) {
        runMutation("Recorded $returnedBottles empty bottle return(s)") {
            shopRepository.recordEmptyBottleReturn(product, returnedBottles)
        }
    }

    fun deleteShopProduct(productId: String) {
        runMutation("Product removed") {
            shopRepository.deleteShopProduct(productId)
        }
    }

    fun transferStockBetweenBranches(
        brand: ShopBrand,
        fromBranch: ShopBranch,
        toBranch: ShopBranch,
        sourceProduct: ShopProduct,
        allProducts: List<ShopProduct>,
        quantity: Long,
        notes: String
    ) {
        runMutation("Transferred $quantity ${sourceProduct.unitLabel}(s) to ${toBranch.name}") {
            shopRepository.transferStockBetweenBranches(
                brand = brand,
                fromBranch = fromBranch,
                toBranch = toBranch,
                sourceProduct = sourceProduct,
                allProducts = allProducts,
                quantity = quantity,
                notes = notes
            )
        }
    }

    fun createDistributionOrder(
        brand: ShopBrand,
        toBranch: ShopBranch,
        product: ShopProduct?,
        customProductName: String,
        quantity: Long,
        unitCost: Double,
        notes: String
    ) {
        runMutation("Distribution order sent to Super Owner") {
            shopRepository.createDistributionOrder(
                brand = brand,
                toBranch = toBranch,
                product = product,
                customProductName = customProductName,
                quantity = quantity,
                unitCost = unitCost,
                notes = notes
            )
        }
    }

    fun reviewDistributionOrder(transfer: ShopTransfer, approve: Boolean, allProducts: List<ShopProduct>) {
        runMutation(
            if (approve) "Order approved & stock dispatched to ${transfer.toBranchName}"
            else "Distribution order rejected"
        ) {
            shopRepository.reviewDistributionOrder(transfer, approve, allProducts)
        }
    }

    fun addShopStaff(
        brand: ShopBrand,
        branchId: String,
        branchName: String,
        name: String,
        phone: String,
        shift: DutyShift,
        salaryMonthly: Double
    ) {
        runMutation("Added staff: $name") {
            shopRepository.addShopStaff(brand, branchId, branchName, name, phone, shift, salaryMonthly)
        }
    }

    fun updateShopStaffShift(staffId: String, shift: DutyShift) {
        runMutation("Shift updated to ${shift.label}") {
            shopRepository.updateShopStaffShift(staffId, shift)
        }
    }

    fun sendShopSalaryNotification(staffId: String, status: ShopSalaryStatus, notice: String) {
        runMutation("Salary notification sent (${status.label})") {
            shopRepository.sendSalaryNotification(staffId, status, notice)
        }
    }

    fun deleteShopStaff(staffId: String) {
        runMutation("Staff removed") {
            shopRepository.deleteShopStaff(staffId)
        }
    }

    fun shopStaffCheckIn(staff: ShopStaff) {
        runMutation("${staff.name} checked in (${SecurityDateUtils.currentTimeLabel()})") {
            shopRepository.shopStaffCheckIn(staff)
        }
    }

    fun shopStaffCheckOut(staff: ShopStaff) {
        runMutation("${staff.name} checked out (${SecurityDateUtils.currentTimeLabel()})") {
            shopRepository.shopStaffCheckOut(staff)
        }
    }

    fun applyShopLeave(staff: ShopStaff, fromDate: String, toDate: String, reason: String) {
        runMutation("Leave / Chuti application submitted") {
            shopRepository.applyShopLeave(staff, fromDate, toDate, reason)
        }
    }

    fun reviewShopLeave(leaveId: String, approve: Boolean) {
        runMutation(if (approve) "Leave Approved" else "Leave Rejected") {
            shopRepository.reviewShopLeave(leaveId, approve)
        }
    }

    fun recordShopSale(
        brand: ShopBrand,
        branchId: String,
        branchName: String,
        staffId: String,
        staffName: String,
        selections: List<ShopCartSelection>,
        extraDiscount: Double,
        paymentMode: ShopPaymentMode,
        customerName: String,
        customerPhone: String,
        existingCustomer: GroceryBakiCustomer?,
        bottlesReturned: Long,
        existingSaleCount: Int
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                shopRepository.recordShopSaleAndDeductStock(
                    brand = brand,
                    branchId = branchId,
                    branchName = branchName,
                    staffId = staffId,
                    staffName = staffName,
                    selections = selections,
                    extraDiscount = extraDiscount,
                    paymentMode = paymentMode,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    existingCustomer = existingCustomer,
                    bottlesReturned = bottlesReturned,
                    existingSaleCount = existingSaleCount
                ).onSuccess { billNo ->
                    _messages.tryEmit("Saved $billNo (${paymentMode.label})")
                }.onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Failed to record bill")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun addShopDistributor(
        brand: ShopBrand,
        name: String,
        companyName: String,
        phone: String,
        suppliedItems: String,
        pendingCrates: Long,
        balanceDue: Double
    ) {
        runMutation("Distributor added: $name") {
            shopRepository.addDistributor(brand, name, companyName, phone, suppliedItems, pendingCrates, balanceDue)
        }
    }

    fun toggleDistributorActive(distributor: ShopDistributor) {
        val next = !distributor.active
        runMutation("${distributor.name} ${if (next) "Activated" else "Paused"}") {
            shopRepository.toggleDistributorActive(distributor.id, next)
        }
    }

    fun adjustDistributorHisab(distributor: ShopDistributor, cratesDelta: Long, balanceDelta: Double) {
        runMutation("Updated distributor hisab for ${distributor.name}") {
            shopRepository.updateDistributorHisab(distributor, cratesDelta, balanceDelta)
        }
    }

    fun deleteDistributor(distributorId: String) {
        runMutation("Distributor deleted") {
            shopRepository.deleteDistributor(distributorId)
        }
    }

    fun addGroceryBakiCustomer(
        name: String,
        phone: String,
        address: String,
        openingBaki: Double,
        recordedBy: String
    ) {
        runMutation("Added Baki Khata customer: $name") {
            shopRepository.addBakiCustomer(name, phone, address, openingBaki, recordedBy)
        }
    }

    fun addGroceryBakiEntry(
        customer: GroceryBakiCustomer,
        entryType: BakiEntryType,
        amount: Double,
        note: String,
        recordedBy: String
    ) {
        runMutation(
            "${entryType.label}: ${SecurityDateUtils.formatInr(amount)} for ${customer.name}"
        ) {
            shopRepository.addBakiLedgerEntry(customer, entryType, amount, note, recordedBy)
        }
    }

    fun sendUdhaarReminder(context: Context, businessName: String, customer: GroceryBakiCustomer) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                shopRepository.markUdhaarReminderSent(customer)
                    .onSuccess {
                        val message = "Namaste ${customer.name} ji, your pending Udhaar / Baki Khata balance at $businessName is ${SecurityDateUtils.formatInr(customer.totalBakiDue)}. Kindly clear it at your convenience. Thank you!"
                        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_SUBJECT, "Udhaar Reminder - $businessName")
                            putExtra(android.content.Intent.EXTRA_TEXT, message)
                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching {
                            context.startActivity(
                                android.content.Intent.createChooser(shareIntent, "Send Udhaar Reminder").apply {
                                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        }
                        _messages.tryEmit("Udhaar reminder logged & ready to send to ${customer.name}")
                    }
                    .onFailure { err ->
                        _messages.tryEmit(err.localizedMessage ?: "Failed to update reminder")
                    }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun downloadShopPdfReport(context: Context, state: CrmUiState.Ready) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                DailyPdfReportGenerator.generateAndShareShopReport(
                    context = context,
                    businessName = state.profile.businessName,
                    brand = state.activeShopBrand,
                    dateKey = state.todayKey,
                    branches = state.shopBranches,
                    products = state.allBrandShopProducts,
                    sales = state.shopSales,
                    bakiCustomers = state.groceryBakiCustomers
                ).onSuccess { msg ->
                    _messages.tryEmit(msg)
                }.onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Failed to generate Shop Report PDF")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    private fun runMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                block()
                    .onSuccess { _messages.tryEmit(successMessage) }
                    .onFailure { err ->
                        _messages.tryEmit(err.localizedMessage ?: "Action failed")
                    }
            } finally {
                _isBusy.value = false
            }
        }
    }

    private companion object {
        const val TAG = "CrmViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
