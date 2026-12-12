package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class BusinessMode(
    val number: Int,
    val label: String,
    val subtitle: String
) {
    SECURITY(
        number = 1,
        label = "Security",
        subtitle = "Guards, Shifts, Attendance, Duty Chart, Salary & Live GPS"
    ),
    HOSPITALITY(
        number = 2,
        label = "Restaurant / Hotel / Cafe",
        subtitle = "Digital Menu, Bookings, KOT, Waiter, Kitchen, Delivery & Rooms"
    ),
    SHOPS(
        number = 3,
        label = "Shop's",
        subtitle = "Icecream, Colddrink & Grocery • Branches, Stock, Barcode & Baki Khata"
    );

    companion object {
        fun fromRaw(raw: String?): BusinessMode =
            entries.firstOrNull { it.name == raw } ?: SECURITY
    }
}

enum class ShopBrand(
    val number: Int,
    val label: String,
    val subtitle: String
) {
    ICECREAM(
        number = 1,
        label = "Icecream",
        subtitle = "Branches, Stock, Expiry/Damage, Transfers, Distribution, Offers & Super Control"
    ),
    COLDDRINK(
        number = 2,
        label = "Colddrink",
        subtitle = "Icecream Features + Crate/Bottle Hisab, Bottle Return, Low Stock & Distributors"
    ),
    GROCERY(
        number = 3,
        label = "Grocery",
        subtitle = "Baki Khata, Barcode Scan Bikri, Udhaar Reminder, Stock Alert & Daily Hisab"
    );

    companion object {
        fun fromRaw(raw: String?): ShopBrand =
            entries.firstOrNull { it.name == raw } ?: ICECREAM
    }
}

enum class UserRole(
    val number: Int,
    val label: String,
    val subtitle: String
) {
    OWNER(
        number = 1,
        label = "OWNER",
        subtitle = "Guard Bio, Attendance, Auto Chart & Salary, Replacement, PDF, Shifts, Leaves & Live Map"
    ),
    GUARD(
        number = 2,
        label = "GUARD / STAFF",
        subtitle = "Duty Alert, Check-in/Out, My Chart & Salary, Shift, Apply Leave, Share GPS & SOS"
    ),
    CLIENT(
        number = 3,
        label = "CLIENT",
        subtitle = "My Guard Live Location & Photo, Write Complaint"
    ),
    WAITER(
        number = 2,
        label = "WAITER / COUNTER STAFF",
        subtitle = "Table / Room Hisab, Take Order & Bill, Home Delivery & Live Tracking"
    ),
    KITCHEN(
        number = 3,
        label = "KITCHEN STAFF",
        subtitle = "KOT Tickets, Order Timer, Stock Alert, Urgent Red Button & Today Count"
    ),
    DELIVERY(
        number = 4,
        label = "DELIVERY STAFF",
        subtitle = "Home Delivery Orders, Customer Location & Live Delivery Tracking"
    ),
    BRANCH_OWNER(
        number = 1,
        label = "BRANCH OWNER",
        subtitle = "Branch Sale & Stock, Expiry/Damage, Transfers, Distribution Order & Offers"
    ),
    SHOP_STAFF(
        number = 2,
        label = "STAFF",
        subtitle = "Check-in/Out, Shift, Daily Sales, Apply Leave / Chuti & Salary Notification"
    ),
    SUPER_OWNER(
        number = 3,
        label = "SUPER OWNER",
        subtitle = "All Branches Live View, Staff & Stock Tracking, Transfers, Money & Block/Unblock"
    ),
    GROCERY_OWNER(
        number = 1,
        label = "OWNER",
        subtitle = "Baki Khata, Barcode Scan Bikri, Udhaar Reminder, Stock Alert & Daily Hisab"
    ),
    GROCERY_STAFF(
        number = 2,
        label = "STAFF",
        subtitle = "Billing, Add to Credit / Baki Likha, Record Payment & Low Stock Alert"
    );

    fun subtitleFor(mode: BusinessMode, brand: ShopBrand = ShopBrand.ICECREAM): String = when {
        this == OWNER && mode == BusinessMode.HOSPITALITY ->
            "Digital Menu, Bookings, Rooms, Live Orders, Offers, Staff, Daily Hisab, Stock & Loyalty"
        this == BRANCH_OWNER && brand == ShopBrand.COLDDRINK ->
            "Branch Sale, Crate/Bottle Hisab, Bottle Return, Low Stock, Transfers & Distributors"
        this == SUPER_OWNER && brand == ShopBrand.COLDDRINK ->
            "All Branches Live, Crates/Bottles, Distributors, Transfers, Money Report & Block/Unblock"
        else -> subtitle
    }

    companion object {
        fun rolesForMode(mode: BusinessMode, brand: ShopBrand = ShopBrand.ICECREAM): List<UserRole> = when (mode) {
            BusinessMode.SECURITY -> listOf(OWNER, GUARD, CLIENT)
            BusinessMode.HOSPITALITY -> listOf(OWNER, WAITER, KITCHEN, DELIVERY)
            BusinessMode.SHOPS -> when (brand) {
                ShopBrand.ICECREAM, ShopBrand.COLDDRINK -> listOf(BRANCH_OWNER, SHOP_STAFF, SUPER_OWNER)
                ShopBrand.GROCERY -> listOf(GROCERY_OWNER, GROCERY_STAFF)
            }
        }

        fun defaultRoleFor(mode: BusinessMode, brand: ShopBrand = ShopBrand.ICECREAM): UserRole =
            rolesForMode(mode, brand).first()

        fun fromRaw(
            raw: String?,
            mode: BusinessMode = BusinessMode.SECURITY,
            brand: ShopBrand = ShopBrand.ICECREAM
        ): UserRole {
            val parsed = entries.firstOrNull { it.name == raw }
            val allowed = rolesForMode(mode, brand)
            return if (parsed != null && parsed in allowed) parsed else allowed.first()
        }
    }
}

// =============================================================================
// MODE 1: SECURITY MODELS (Preserved Intact)
// =============================================================================

enum class DutyShift(
    val label: String,
    val timing: String,
    val startHour24: Int
) {
    MORNING("Morning Shift", "06:00 AM - 02:00 PM", 6),
    EVENING("Evening Shift", "02:00 PM - 10:00 PM", 14),
    NIGHT("Night Shift", "10:00 PM - 06:00 AM", 22);

    companion object {
        fun fromRaw(raw: String?): DutyShift =
            entries.firstOrNull { it.name == raw } ?: MORNING
    }
}

enum class AttendanceStatus(val label: String) {
    PRESENT("Present"),
    LATE("Late"),
    ABSENT("Absent"),
    REPLACED("Replaced");

    companion object {
        fun fromRaw(raw: String?): AttendanceStatus =
            entries.firstOrNull { it.name == raw } ?: PRESENT
    }
}

enum class LeaveStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun fromRaw(raw: String?): LeaveStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class ComplaintStatus(val label: String) {
    OPEN("Open"),
    RESOLVED("Resolved");

    companion object {
        fun fromRaw(raw: String?): ComplaintStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

enum class SosStatus(val label: String) {
    ACTIVE("Active SOS"),
    RESOLVED("Resolved");

    companion object {
        fun fromRaw(raw: String?): SosStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

@Keep
@IgnoreExtraProperties
data class UserWorkspaceProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val malikName: String = "Owner",
    val mobileNumber: String = "",
    val passcodeHash: String = "",
    val passcodeSalt: String = "",
    val businessName: String = "OMZOO Operations",
    val activeMode: String = BusinessMode.SECURITY.name,
    val activeShopBrand: String = ShopBrand.ICECREAM.name,
    val activeRole: String = UserRole.OWNER.name,
    val activeBranchId: String = "",
    val activeGuardId: String = "",
    val activeClientName: String = "",
    val activeClientPhone: String = "",
    val ownerCode: String = "",
    val inviteLinkToken: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedMode(): BusinessMode = BusinessMode.fromRaw(activeMode)
    fun resolvedShopBrand(): ShopBrand = ShopBrand.fromRaw(activeShopBrand)
    fun resolvedRole(): UserRole = UserRole.fromRaw(activeRole, resolvedMode(), resolvedShopBrand())
    fun hasConfiguredPasscode(): Boolean = passcodeHash.isNotBlank() && passcodeSalt.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class SecurityGuard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val aadhar: String = "",
    val photoBase64: String = "",
    val shift: String = DutyShift.MORNING.name,
    val assignedSite: String = "",
    val clientName: String = "",
    val dailyRate: Double = 600.0,
    val available: Boolean = true,
    val sharingLocation: Boolean = false,
    val lastLat: Double = 0.0,
    val lastLng: Double = 0.0,
    val lastLocationLabel: String = "",
    val lastLocationEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedShift(): DutyShift = DutyShift.fromRaw(shift)
    fun hasLocation(): Boolean = lastLocationEpochMs > 0L && (lastLat != 0.0 || lastLng != 0.0)
    fun maskedAadhar(): String {
        val digits = aadhar.filter { it.isDigit() }
        return if (digits.length == 12) {
            "XXXX-XXXX-${digits.takeLast(4)}"
        } else {
            aadhar
        }
    }
}

@Keep
@IgnoreExtraProperties
data class GuardAttendance(
    @DocumentId val id: String = "",
    val userId: String = "",
    val guardId: String = "",
    val guardName: String = "",
    val siteName: String = "",
    val shift: String = DutyShift.MORNING.name,
    val dateKey: String = "",
    val status: String = AttendanceStatus.PRESENT.name,
    val checkInTime: String = "",
    val checkOutTime: String = "",
    val replacedByGuardId: String = "",
    val replacedByGuardName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedShift(): DutyShift = DutyShift.fromRaw(shift)
    fun resolvedStatus(): AttendanceStatus = AttendanceStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class DutyChartEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val guardId: String = "",
    val guardName: String = "",
    val dateKey: String = "",
    val dayLabel: String = "",
    val shift: String = DutyShift.MORNING.name,
    val shiftTime: String = "",
    val siteName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedShift(): DutyShift = DutyShift.fromRaw(shift)
}

@Keep
@IgnoreExtraProperties
data class LeaveRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val guardId: String = "",
    val guardName: String = "",
    val fromDate: String = "",
    val toDate: String = "",
    val reason: String = "",
    val status: String = LeaveStatus.PENDING.name,
    val reviewedNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedStatus(): LeaveStatus = LeaveStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ClientComplaint(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val guardId: String = "",
    val guardName: String = "",
    val siteName: String = "",
    val subject: String = "",
    val description: String = "",
    val status: String = ComplaintStatus.OPEN.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedStatus(): ComplaintStatus = ComplaintStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class SosAlert(
    @DocumentId val id: String = "",
    val userId: String = "",
    val guardId: String = "",
    val guardName: String = "",
    val siteName: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val message: String = "",
    val status: String = SosStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedStatus(): SosStatus = SosStatus.fromRaw(status)
}

// =============================================================================
// MODE 2: RESTAURANT / HOTEL / CAFE MODELS
// =============================================================================

enum class HospitalityStaffRole(val label: String) {
    WAITER("Waiter / Counter"),
    KITCHEN("Kitchen Staff"),
    DELIVERY("Delivery Staff");

    companion object {
        fun fromRaw(raw: String?): HospitalityStaffRole =
            entries.firstOrNull { it.name == raw } ?: WAITER
    }
}

enum class BookingType(val label: String) {
    TABLE("Table Booking"),
    ROOM("Hotel Room");

    companion object {
        fun fromRaw(raw: String?): BookingType =
            entries.firstOrNull { it.name == raw } ?: TABLE
    }
}

enum class BookingStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    CHECKED_IN("Checked In"),
    CHECKED_OUT("Checked Out");

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class HospitalityOrderType(val label: String) {
    DINE_IN("Dine-In Table"),
    ROOM_SERVICE("Hotel Room"),
    DELIVERY("Home Delivery"),
    TAKEAWAY("Counter Takeaway");

    companion object {
        fun fromRaw(raw: String?): HospitalityOrderType =
            entries.firstOrNull { it.name == raw } ?: DINE_IN
    }
}

enum class OrderStatus(val label: String) {
    NEW_KOT("New KOT"),
    PREPARING("Preparing"),
    READY("Ready"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    PAID("Paid / Closed");

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: NEW_KOT
    }
}

@Keep
@IgnoreExtraProperties
data class MenuItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: String = "Main Course",
    val price: Double = 0.0,
    val costPrice: Double = 0.0,
    val photoBase64: String = "",
    val discountPercent: Double = 0.0,
    val offerTitle: String = "",
    val stockQty: Long = 20L,
    val lowStockThreshold: Long = 5L,
    val itemAvailable: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectivePrice(): Double {
        val pct = discountPercent.coerceIn(0.0, 95.0)
        return price * (1.0 - pct / 100.0)
    }

    fun hasLowStock(): Boolean = stockQty <= lowStockThreshold
}

@Keep
@IgnoreExtraProperties
data class HospitalityStaff(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val staffRole: String = HospitalityStaffRole.WAITER.name,
    val shift: String = DutyShift.MORNING.name,
    val salaryMonthly: Double = 15000.0,
    val onDuty: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedStaffRole(): HospitalityStaffRole = HospitalityStaffRole.fromRaw(staffRole)
    fun resolvedShift(): DutyShift = DutyShift.fromRaw(shift)
}

@Keep
@IgnoreExtraProperties
data class HospitalityBooking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookingType: String = BookingType.TABLE.name,
    val customerName: String = "",
    val customerPhone: String = "",
    val unitLabel: String = "",
    val guestCount: Long = 2L,
    val bookingTime: String = "",
    val roomTariff: Double = 0.0,
    val status: String = BookingStatus.PENDING.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedType(): BookingType = BookingType.fromRaw(bookingType)
    fun resolvedStatus(): BookingStatus = BookingStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class HospitalityOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val orderType: String = HospitalityOrderType.DINE_IN.name,
    val tableOrRoom: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "",
    val deliveryLat: Double = 0.0,
    val deliveryLng: Double = 0.0,
    val itemsSummary: String = "",
    val subtotal: Double = 0.0,
    val discountAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val estimatedCost: Double = 0.0,
    val dateKey: String = "",
    val status: String = OrderStatus.NEW_KOT.name,
    val urgentOrder: Boolean = false,
    val paid: Boolean = false,
    val orderedEpochMs: Long = 0L,
    val readyEpochMs: Long = 0L,
    val assignedStaffName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedOrderType(): HospitalityOrderType = HospitalityOrderType.fromRaw(orderType)
    fun resolvedStatus(): OrderStatus = OrderStatus.fromRaw(status)
    fun hasDeliveryCoords(): Boolean = deliveryLat != 0.0 || deliveryLng != 0.0
}

@Keep
@IgnoreExtraProperties
data class HospitalityCustomer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val loyaltyPoints: Long = 0L,
    val totalSpent: Double = 0.0,
    val visitsCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomerFeedback(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val orderOrUnit: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class KitchenEmergencyAlert(
    @DocumentId val id: String = "",
    val userId: String = "",
    val triggeredBy: String = "",
    val message: String = "",
    val orderNumber: String = "",
    val status: String = SosStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedStatus(): SosStatus = SosStatus.fromRaw(status)
}
