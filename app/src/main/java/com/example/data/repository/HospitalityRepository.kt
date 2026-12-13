package com.example.data.repository

import com.example.data.model.BookingStatus
import com.example.data.model.BookingType
import com.example.data.model.CustomerFeedback
import com.example.data.model.DutyShift
import com.example.data.model.HospitalityBooking
import com.example.data.model.HospitalityCustomer
import com.example.data.model.HospitalityOrder
import com.example.data.model.HospitalityOrderType
import com.example.data.model.HospitalityStaff
import com.example.data.model.HospitalityStaffRole
import com.example.data.model.KitchenEmergencyAlert
import com.example.data.model.MenuItem
import com.example.data.model.OrderStatus
import com.example.data.model.SosStatus
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.data.util.SecurityDateUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

data class CartMenuSelection(
    val menuItem: MenuItem,
    val quantity: Int
)

class HospitalityRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val workspaceOwnerUid: String = ""
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: workspaceOwnerUid.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must sign in or join with an owner invite link before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeMenuItems(userId: String): Flow<List<MenuItem>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/menuItems"
        emitAll(
            userDoc(userId).collection("menuItems").snapshots().map { snap ->
                snap.toObjects(
                    MenuItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(compareBy<MenuItem> { it.category }.thenBy { it.name.lowercase(Locale.getDefault()) })
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeStaff(userId: String): Flow<List<HospitalityStaff>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/hospitalityStaff"
        emitAll(
            userDoc(userId).collection("hospitalityStaff").snapshots().map { snap ->
                snap.toObjects(
                    HospitalityStaff::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.name.lowercase(Locale.getDefault()) }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeBookings(userId: String): Flow<List<HospitalityBooking>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/hospitalityBookings"
        emitAll(
            userDoc(userId).collection("hospitalityBookings").snapshots().map { snap ->
                snap.toObjects(
                    HospitalityBooking::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeOrders(userId: String): Flow<List<HospitalityOrder>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/hospitalityOrders"
        emitAll(
            userDoc(userId).collection("hospitalityOrders").snapshots().map { snap ->
                snap.toObjects(
                    HospitalityOrder::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.orderedEpochMs }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeCustomers(userId: String): Flow<List<HospitalityCustomer>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/hospitalityCustomers"
        emitAll(
            userDoc(userId).collection("hospitalityCustomers").snapshots().map { snap ->
                snap.toObjects(
                    HospitalityCustomer::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.loyaltyPoints }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeFeedback(userId: String): Flow<List<CustomerFeedback>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/hospitalityFeedback"
        emitAll(
            userDoc(userId).collection("hospitalityFeedback").snapshots().map { snap ->
                snap.toObjects(
                    CustomerFeedback::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeKitchenAlerts(userId: String): Flow<List<KitchenEmergencyAlert>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/kitchenAlerts"
        emitAll(
            userDoc(userId).collection("kitchenAlerts").snapshots().map { snap ->
                snap.toObjects(
                    KitchenEmergencyAlert::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    suspend fun saveMenuItem(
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
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/menuItems"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanCategory = category.trim().ifBlank { "Main Course" }
            require(cleanName.length in 1..80) { "Item name is required (max 80 chars)" }
            require(price in 0.0..1_000_000.0) { "Valid price required" }
            require(costPrice in 0.0..1_000_000.0) { "Valid cost price required" }
            require(stockQty >= 0L && lowStockThreshold >= 0L) { "Stock cannot be negative" }

            val col = userDoc(uid).collection("menuItems")
            if (existingId.isNullOrBlank()) {
                val ref = col.document()
                docPath = ref.path
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "category" to cleanCategory.take(50),
                        "price" to price,
                        "costPrice" to costPrice,
                        "photoBase64" to photoBase64.take(350_000),
                        "discountPercent" to discountPercent.coerceIn(0.0, 95.0),
                        "offerTitle" to offerTitle.trim().take(80),
                        "stockQty" to stockQty,
                        "lowStockThreshold" to lowStockThreshold,
                        "itemAvailable" to available,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = col.document(existingId)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "name" to cleanName,
                        "category" to cleanCategory.take(50),
                        "price" to price,
                        "costPrice" to costPrice,
                        "photoBase64" to photoBase64.take(350_000),
                        "discountPercent" to discountPercent.coerceIn(0.0, 95.0),
                        "offerTitle" to offerTitle.trim().take(80),
                        "stockQty" to stockQty,
                        "lowStockThreshold" to lowStockThreshold,
                        "itemAvailable" to available,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateMenuItemOffer(
        itemId: String,
        discountPercent: Double,
        offerTitle: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/menuItems/$itemId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("menuItems").document(itemId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "discountPercent" to discountPercent.coerceIn(0.0, 95.0),
                    "offerTitle" to offerTitle.trim().take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adjustMenuItemStock(itemId: String, newStockQty: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/menuItems/$itemId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("menuItems").document(itemId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "stockQty" to newStockQty.coerceIn(0L, 1_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleMenuItemAvailability(itemId: String, available: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/menuItems/$itemId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("menuItems").document(itemId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "itemAvailable" to available,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMenuItem(itemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/menuItems/$itemId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("menuItems").document(itemId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addStaff(
        name: String,
        phone: String,
        staffRole: HospitalityStaffRole,
        shift: DutyShift,
        salaryMonthly: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityStaff"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanPhone = phone.trim()
            require(cleanName.length in 1..80) { "Staff name is required" }
            require(cleanPhone.length in 1..24) { "Staff phone is required" }

            val ref = userDoc(uid).collection("hospitalityStaff").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "phone" to cleanPhone,
                    "staffRole" to staffRole.name,
                    "shift" to shift.name,
                    "salaryMonthly" to salaryMonthly.coerceAtLeast(0.0),
                    "onDuty" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleStaffOnDuty(staffId: String, onDuty: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityStaff/$staffId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("hospitalityStaff").document(staffId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "onDuty" to onDuty,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStaff(staffId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityStaff/$staffId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("hospitalityStaff").document(staffId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createBooking(
        bookingType: BookingType,
        customerName: String,
        customerPhone: String,
        unitLabel: String,
        guestCount: Long,
        bookingTime: String,
        roomTariff: Double,
        notes: String,
        initialStatus: BookingStatus = BookingStatus.PENDING
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityBookings"
        return try {
            val uid = requireUserId()
            val cleanName = customerName.trim()
            val cleanPhone = customerPhone.trim()
            val cleanUnit = unitLabel.trim()
            require(cleanName.length in 1..80) { "Customer name is required" }
            require(cleanPhone.length in 1..24) { "Customer phone is required" }
            require(cleanUnit.length in 1..80) { "Table or Room number is required" }

            val ref = userDoc(uid).collection("hospitalityBookings").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "bookingType" to bookingType.name,
                    "customerName" to cleanName,
                    "customerPhone" to cleanPhone,
                    "unitLabel" to cleanUnit,
                    "guestCount" to guestCount.coerceIn(1L, 200L),
                    "bookingTime" to bookingTime.trim().ifBlank { "Now" }.take(80),
                    "roomTariff" to roomTariff.coerceAtLeast(0.0),
                    "status" to initialStatus.name,
                    "notes" to notes.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatus(bookingId: String, status: BookingStatus): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityBookings/$bookingId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("hospitalityBookings").document(bookingId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBooking(bookingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityBookings/$bookingId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("hospitalityBookings").document(bookingId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun placeOrderAndDeductStock(
        selections: List<CartMenuSelection>,
        orderType: HospitalityOrderType,
        tableOrRoom: String,
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        extraDiscount: Double,
        urgentOrder: Boolean,
        markPaidImmediately: Boolean,
        assignedStaffName: String,
        deliveryLat: Double = 0.0,
        deliveryLng: Double = 0.0
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityOrders"
        return try {
            val uid = requireUserId()
            require(selections.isNotEmpty()) { "Select at least one menu item" }

            val batch = db.batch()
            val orderRef = userDoc(uid).collection("hospitalityOrders").document()
            docPath = orderRef.path

            val subtotal = selections.sumOf { it.menuItem.price * it.quantity }
            val menuDiscounts = selections.sumOf {
                (it.menuItem.price - it.menuItem.effectivePrice()) * it.quantity
            }
            val totalDiscount = (menuDiscounts + extraDiscount.coerceAtLeast(0.0)).coerceAtMost(subtotal)
            val totalAmount = (subtotal - totalDiscount).coerceAtLeast(0.0)
            val estimatedCost = selections.sumOf { it.menuItem.costPrice * it.quantity }
            val summary = selections.joinToString(", ") { "${it.quantity}x ${it.menuItem.name}" }.take(600)
            val kotCode = "KOT-${(100 + (System.currentTimeMillis() % 900)).toInt()}"
            val cleanUnit = tableOrRoom.trim().ifBlank {
                if (orderType == HospitalityOrderType.DELIVERY) "Home Delivery" else "Counter"
            }.take(80)
            val nowMs = System.currentTimeMillis()
            val status = if (markPaidImmediately) OrderStatus.PAID else OrderStatus.NEW_KOT

            batch.set(
                orderRef,
                mapOf(
                    "userId" to uid,
                    "orderNumber" to kotCode,
                    "orderType" to orderType.name,
                    "tableOrRoom" to cleanUnit,
                    "customerName" to customerName.trim().take(80),
                    "customerPhone" to customerPhone.trim().take(24),
                    "deliveryAddress" to deliveryAddress.trim().take(240),
                    "deliveryLat" to deliveryLat.coerceIn(-90.0, 90.0),
                    "deliveryLng" to deliveryLng.coerceIn(-180.0, 180.0),
                    "itemsSummary" to summary,
                    "subtotal" to subtotal,
                    "discountAmount" to totalDiscount,
                    "totalAmount" to totalAmount,
                    "estimatedCost" to estimatedCost,
                    "dateKey" to SecurityDateUtils.todayKey(),
                    "status" to status.name,
                    "urgentOrder" to urgentOrder,
                    "paid" to markPaidImmediately,
                    "orderedEpochMs" to nowMs,
                    "readyEpochMs" to 0L,
                    "assignedStaffName" to assignedStaffName.trim().take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Deduct stock quantity on each ordered menu item
            selections.forEach { sel ->
                val itemRef = userDoc(uid).collection("menuItems").document(sel.menuItem.id)
                val nextQty = (sel.menuItem.stockQty - sel.quantity).coerceAtLeast(0L)
                batch.update(
                    itemRef,
                    mapOf(
                        "stockQty" to nextQty,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()

            if (markPaidImmediately && customerPhone.isNotBlank()) {
                creditCustomerLoyalty(uid, customerName.ifBlank { "Guest" }, customerPhone, totalAmount)
            }

            Result.success(kotCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(
        orderId: String,
        status: OrderStatus,
        assignedStaffName: String? = null,
        urgentOrder: Boolean? = null,
        paid: Boolean? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityOrders/$orderId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("hospitalityOrders").document(orderId)
            docPath = ref.path
            val updates = mutableMapOf<String, Any>(
                "status" to status.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (status == OrderStatus.READY) {
                updates["readyEpochMs"] = System.currentTimeMillis()
            }
            if (assignedStaffName != null) {
                updates["assignedStaffName"] = assignedStaffName.trim().take(80)
            }
            if (urgentOrder != null) {
                updates["urgentOrder"] = urgentOrder
            }
            if (paid != null) {
                updates["paid"] = paid
            }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOrderDeliveryCoordinates(orderId: String, lat: Double, lng: Double): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityOrders/$orderId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("hospitalityOrders").document(orderId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "deliveryLat" to lat.coerceIn(-90.0, 90.0),
                    "deliveryLng" to lng.coerceIn(-180.0, 180.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun settleOrderBill(order: HospitalityOrder): Result<Unit> {
        return settleOrdersGroup(listOf(order))
    }

    suspend fun settleOrdersGroup(orders: List<HospitalityOrder>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityOrders"
        return try {
            val uid = requireUserId()
            val unpaid = orders.filter { !it.paid }
            if (unpaid.isEmpty()) return Result.success(Unit)

            val batch = db.batch()
            unpaid.forEach { order ->
                val ref = userDoc(uid).collection("hospitalityOrders").document(order.id)
                docPath = ref.path
                batch.update(
                    ref,
                    mapOf(
                        "paid" to true,
                        "status" to OrderStatus.PAID.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()

            val totalPaid = unpaid.sumOf { it.totalAmount }
            val phone = unpaid.firstOrNull { it.customerPhone.isNotBlank() }?.customerPhone.orEmpty()
            val name = unpaid.firstOrNull { it.customerName.isNotBlank() }?.customerName ?: "Walk-in Guest"
            if (phone.isNotBlank() && totalPaid > 0.0) {
                creditCustomerLoyalty(uid, name, phone, totalPaid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun creditCustomerLoyalty(
        uid: String,
        name: String,
        phone: String,
        billAmount: Double
    ) {
        val cleanPhone = phone.trim().take(24)
        if (cleanPhone.isBlank()) return
        val docId = cleanPhone.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "cust_${System.currentTimeMillis()}" }
        val ref = userDoc(uid).collection("hospitalityCustomers").document(docId)
        val snap = ref.get().await()
        val pointsEarned = (billAmount / 100.0).toLong().coerceAtLeast(1L)
        if (snap.exists()) {
            val existingPoints = snap.getLong("loyaltyPoints") ?: 0L
            val existingSpent = snap.getDouble("totalSpent") ?: 0.0
            val existingVisits = snap.getLong("visitsCount") ?: 0L
            ref.update(
                mapOf(
                    "name" to name.trim().ifBlank { "Guest" }.take(80),
                    "loyaltyPoints" to (existingPoints + pointsEarned),
                    "totalSpent" to (existingSpent + billAmount),
                    "visitsCount" to (existingVisits + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.set(
                mapOf(
                    "userId" to uid,
                    "name" to name.trim().ifBlank { "Guest" }.take(80),
                    "phone" to cleanPhone,
                    "loyaltyPoints" to pointsEarned,
                    "totalSpent" to billAmount,
                    "visitsCount" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun upsertLoyaltyCustomer(
        customerId: String?,
        name: String,
        phone: String,
        newPoints: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityCustomers"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanPhone = phone.trim()
            require(cleanName.length in 1..80) { "Customer name required" }
            require(cleanPhone.length in 1..24) { "Customer phone required" }
            val safePoints = newPoints.coerceIn(0L, 10_000_000L)
            val col = userDoc(uid).collection("hospitalityCustomers")

            if (!customerId.isNullOrBlank()) {
                val ref = col.document(customerId)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "name" to cleanName,
                        "loyaltyPoints" to safePoints,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val docId = cleanPhone.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
                val ref = col.document(docId)
                docPath = ref.path
                val snap = ref.get().await()
                if (snap.exists()) {
                    ref.update(
                        mapOf(
                            "name" to cleanName,
                            "loyaltyPoints" to safePoints,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    ref.set(
                        mapOf(
                            "userId" to uid,
                            "name" to cleanName,
                            "phone" to cleanPhone,
                            "loyaltyPoints" to safePoints,
                            "totalSpent" to 0.0,
                            "visitsCount" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitFeedback(
        customerName: String,
        rating: Long,
        comment: String,
        orderOrUnit: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hospitalityFeedback"
        return try {
            val uid = requireUserId()
            val cleanName = customerName.trim().ifBlank { "Guest" }.take(80)
            val cleanComment = comment.trim()
            require(cleanComment.length in 1..400) { "Feedback comment is required" }

            val ref = userDoc(uid).collection("hospitalityFeedback").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "customerName" to cleanName,
                    "rating" to rating.coerceIn(1L, 5L),
                    "comment" to cleanComment,
                    "orderOrUnit" to orderOrUnit.trim().take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun triggerKitchenEmergencyAlert(
        triggeredBy: String,
        message: String,
        orderNumber: String = ""
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/kitchenAlerts"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("kitchenAlerts").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "triggeredBy" to triggeredBy.trim().ifBlank { "Kitchen Staff" }.take(80),
                    "message" to message.trim().ifBlank { "URGENT KITCHEN PRIORITY ALERT!" }.take(240),
                    "orderNumber" to orderNumber.trim().take(40),
                    "status" to SosStatus.ACTIVE.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resolveKitchenEmergencyAlert(alertId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/kitchenAlerts/$alertId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("kitchenAlerts").document(alertId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "status" to SosStatus.RESOLVED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private fun logStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(toLog, operationType, path)
        }
    }
}
