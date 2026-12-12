package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

// =============================================================================
// MODE 3: SHOP'S (ICECREAM / COLDDRINK / GROCERY) MODELS
// =============================================================================

enum class ShopTransferType(val label: String) {
    BRANCH_TRANSFER("Branch Transfer"),
    DISTRIBUTION_ORDER("Distribution Order");

    companion object {
        fun fromRaw(raw: String?): ShopTransferType =
            entries.firstOrNull { it.name == raw } ?: BRANCH_TRANSFER
    }
}

enum class ShopTransferStatus(val label: String) {
    COMPLETED("Completed"),
    PENDING("Pending Super Owner"),
    APPROVED("Approved & Delivered"),
    REJECTED("Rejected");

    companion object {
        fun fromRaw(raw: String?): ShopTransferStatus =
            entries.firstOrNull { it.name == raw } ?: COMPLETED
    }
}

enum class ShopSalaryStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    CREDITED("Salary Credited");

    companion object {
        fun fromRaw(raw: String?): ShopSalaryStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class ShopPaymentMode(val label: String) {
    CASH_PAID("Cash Paid"),
    UPI_PAID("UPI Paid"),
    BAKI_CREDIT("Baki / Credit");

    companion object {
        fun fromRaw(raw: String?): ShopPaymentMode =
            entries.firstOrNull { it.name == raw } ?: CASH_PAID
    }
}

enum class BakiEntryType(val label: String) {
    BAKI_ADDED("Baki Likha (+)"),
    PAYMENT_RECEIVED("Payment Received (-)");

    companion object {
        fun fromRaw(raw: String?): BakiEntryType =
            entries.firstOrNull { it.name == raw } ?: BAKI_ADDED
    }
}

@Keep
@IgnoreExtraProperties
data class ShopBranch(
    @DocumentId val id: String = "",
    val userId: String = "",
    val brand: String = ShopBrand.ICECREAM.name,
    val name: String = "",
    val location: String = "",
    val managerName: String = "",
    val phone: String = "",
    val blocked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedBrand(): ShopBrand = ShopBrand.fromRaw(brand)
}

@Keep
@IgnoreExtraProperties
data class ShopProduct(
    @DocumentId val id: String = "",
    val userId: String = "",
    val brand: String = ShopBrand.ICECREAM.name,
    val branchId: String = "",
    val branchName: String = "",
    val name: String = "",
    val barcode: String = "",
    val unitLabel: String = "Unit",
    val price: Double = 0.0,
    val costPrice: Double = 0.0,
    val stockQty: Long = 0L,
    val lowStockThreshold: Long = 10L,
    val bottlesPerCrate: Long = 24L,
    val cratesCount: Long = 0L,
    val looseBottlesCount: Long = 0L,
    val emptyBottlesReturned: Long = 0L,
    val expiryDateKey: String = "",
    val damagedQty: Long = 0L,
    val discountPercent: Double = 0.0,
    val offerTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedBrand(): ShopBrand = ShopBrand.fromRaw(brand)

    fun effectivePrice(): Double {
        val pct = discountPercent.coerceIn(0.0, 95.0)
        return price * (1.0 - pct / 100.0)
    }

    fun hasLowStock(): Boolean = stockQty <= lowStockThreshold

    fun isExpiringOrExpired(todayKey: String, soonCutoffKey: String): Boolean {
        if (expiryDateKey.isBlank()) return false
        return expiryDateKey <= soonCutoffKey
    }

    fun isExpired(todayKey: String): Boolean {
        if (expiryDateKey.isBlank()) return false
        return expiryDateKey < todayKey
    }

    fun totalBottleCount(): Long {
        return if (resolvedBrand() == ShopBrand.COLDDRINK) {
            (cratesCount * bottlesPerCrate) + looseBottlesCount
        } else {
            stockQty
        }
    }
}

@Keep
@IgnoreExtraProperties
data class ShopTransfer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val brand: String = ShopBrand.ICECREAM.name,
    val transferType: String = ShopTransferType.BRANCH_TRANSFER.name,
    val fromBranchId: String = "",
    val fromBranchName: String = "",
    val toBranchId: String = "",
    val toBranchName: String = "",
    val productId: String = "",
    val productName: String = "",
    val quantity: Long = 0L,
    val cratesQty: Long = 0L,
    val amount: Double = 0.0,
    val status: String = ShopTransferStatus.COMPLETED.name,
    val dateKey: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedBrand(): ShopBrand = ShopBrand.fromRaw(brand)
    fun resolvedType(): ShopTransferType = ShopTransferType.fromRaw(transferType)
    fun resolvedStatus(): ShopTransferStatus = ShopTransferStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ShopStaff(
    @DocumentId val id: String = "",
    val userId: String = "",
    val brand: String = ShopBrand.ICECREAM.name,
    val branchId: String = "",
    val branchName: String = "",
    val name: String = "",
    val phone: String = "",
    val shift: String = DutyShift.MORNING.name,
    val salaryMonthly: Double = 14000.0,
    val salaryStatus: String = ShopSalaryStatus.PENDING.name,
    val salaryNotice: String = "",
    val onDuty: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedBrand(): ShopBrand = ShopBrand.fromRaw(brand)
    fun resolvedShift(): DutyShift = DutyShift.fromRaw(shift)
    fun resolvedSalaryStatus(): ShopSalaryStatus = ShopSalaryStatus.fromRaw(salaryStatus)
}

@Keep
@IgnoreExtraProperties
data class ShopAttendance(
    @DocumentId val id: String = "",
    val userId: String = "",
    val brand: String = ShopBrand.ICECREAM.name,
    val branchId: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val shift: String = DutyShift.MORNING.name,
    val dateKey: String = "",
    val checkInTime: String = "",
    val checkOutTime: String = "",
    val status: String = "CHECKED_IN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedBrand(): ShopBrand = ShopBrand.fromRaw(brand)
    fun resolvedShift(): DutyShift = DutyShift.fromRaw(shift)
}

@Keep
@IgnoreExtraProperties
data class ShopLeave(
    @DocumentId val id: String = "",
    val userId: String = "",
    val brand: String = ShopBrand.ICECREAM.name,
    val branchId: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val fromDate: String = "",
    val toDate: String = "",
    val reason: String = "",
    val status: String = LeaveStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedBrand(): ShopBrand = ShopBrand.fromRaw(brand)
    fun resolvedStatus(): LeaveStatus = LeaveStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ShopSale(
    @DocumentId val id: String = "",
    val userId: String = "",
    val brand: String = ShopBrand.ICECREAM.name,
    val branchId: String = "",
    val branchName: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val billNumber: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val itemsSummary: String = "",
    val subtotal: Double = 0.0,
    val discountAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val bakiAmount: Double = 0.0,
    val paymentMode: String = ShopPaymentMode.CASH_PAID.name,
    val cratesSold: Long = 0L,
    val bottlesReturned: Long = 0L,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedBrand(): ShopBrand = ShopBrand.fromRaw(brand)
    fun resolvedPaymentMode(): ShopPaymentMode = ShopPaymentMode.fromRaw(paymentMode)
}

@Keep
@IgnoreExtraProperties
data class ShopDistributor(
    @DocumentId val id: String = "",
    val userId: String = "",
    val brand: String = ShopBrand.COLDDRINK.name,
    val name: String = "",
    val companyName: String = "",
    val phone: String = "",
    val suppliedItems: String = "",
    val pendingCrates: Long = 0L,
    val balanceDue: Double = 0.0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedBrand(): ShopBrand = ShopBrand.fromRaw(brand)
}

@Keep
@IgnoreExtraProperties
data class GroceryBakiCustomer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val totalBakiDue: Double = 0.0,
    val lastTransactionNote: String = "",
    val lastReminderAtLabel: String = "",
    val reminderCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GroceryBakiEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val entryType: String = BakiEntryType.BAKI_ADDED.name,
    val amount: Double = 0.0,
    val note: String = "",
    val recordedBy: String = "",
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedType(): BakiEntryType = BakiEntryType.fromRaw(entryType)
}
