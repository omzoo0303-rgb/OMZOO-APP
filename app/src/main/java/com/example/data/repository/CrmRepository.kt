package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AttendanceStatus
import com.example.data.model.BusinessMode
import com.example.data.model.ClientComplaint
import com.example.data.model.ComplaintStatus
import com.example.data.model.DutyChartEntry
import com.example.data.model.DutyShift
import com.example.data.model.GuardAttendance
import com.example.data.model.LeaveRequest
import com.example.data.model.LeaveStatus
import com.example.data.model.SecurityGuard
import com.example.data.model.ShopBrand
import com.example.data.model.SosAlert
import com.example.data.model.SosStatus
import com.example.data.model.UserRole
import com.example.data.model.UserWorkspaceProfile
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.data.security.PasscodeHasher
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

class CrmRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val workspaceOwnerUid: String = ""
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: workspaceOwnerUid.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must sign in or join with an owner invite link before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun generateOwnerCode(): String = (100000..999999).random().toString()

    private fun generateInviteToken(): String =
        java.util.UUID.randomUUID().toString().replace("-", "").take(8).uppercase()

    private suspend fun syncInviteDocs(
        ownerUid: String,
        ownerCode: String,
        inviteToken: String,
        businessName: String,
        mode: BusinessMode,
        brand: ShopBrand
    ) {
        if (ownerUid.isBlank() || ownerCode.isBlank() || inviteToken.isBlank()) return
        val cleanBusiness = businessName.trim().ifBlank { "OMZOO Operations" }.take(80)
        val payload = mapOf(
            "ownerUid" to ownerUid,
            "ownerCode" to ownerCode,
            "inviteLinkToken" to inviteToken,
            "businessName" to cleanBusiness,
            "activeMode" to mode.name,
            "activeShopBrand" to brand.name,
            "active" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        runCatching {
            db.collection("invites").document(ownerCode).set(payload).await()
            db.collection("invites").document(inviteToken).set(payload).await()
        }
    }

    fun observeProfile(userId: String): Flow<UserWorkspaceProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId"
        emitAll(
            userDoc(userId).snapshots().map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        UserWorkspaceProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else null
            }.catch { error ->
                logStreamError(error, OperationType.GET, path, userId)
                throw error
            }
        )
    }

    fun observeGuards(userId: String): Flow<List<SecurityGuard>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/guards"
        emitAll(
            userDoc(userId).collection("guards").snapshots().map { snapshot ->
                snapshot.toObjects(
                    SecurityGuard::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.name.lowercase(Locale.getDefault()) }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeAttendance(userId: String): Flow<List<GuardAttendance>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/attendance"
        emitAll(
            userDoc(userId).collection("attendance").snapshots().map { snapshot ->
                snapshot.toObjects(
                    GuardAttendance::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.dateKey }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeDutyCharts(userId: String): Flow<List<DutyChartEntry>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/dutyCharts"
        emitAll(
            userDoc(userId).collection("dutyCharts").snapshots().map { snapshot ->
                snapshot.toObjects(
                    DutyChartEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(compareBy<DutyChartEntry> { it.dateKey }.thenBy { it.guardName })
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeLeaves(userId: String): Flow<List<LeaveRequest>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/leaves"
        emitAll(
            userDoc(userId).collection("leaves").snapshots().map { snapshot ->
                snapshot.toObjects(
                    LeaveRequest::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeComplaints(userId: String): Flow<List<ClientComplaint>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/complaints"
        emitAll(
            userDoc(userId).collection("complaints").snapshots().map { snapshot ->
                snapshot.toObjects(
                    ClientComplaint::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeSosAlerts(userId: String): Flow<List<SosAlert>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/sosAlerts"
        emitAll(
            userDoc(userId).collection("sosAlerts").snapshots().map { snapshot ->
                snapshot.toObjects(
                    SosAlert::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    suspend fun ensureProfileExists(
        defaultName: String,
        mobileNumber: String = "",
        rawPassword: String = "",
        initialMode: BusinessMode = BusinessMode.SECURITY,
        initialBrand: ShopBrand = ShopBrand.ICECREAM,
        initialRole: UserRole = UserRole.OWNER,
        clientName: String = ""
    ): Result<UserWorkspaceProfile> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                var existing = snap.toObject(
                    UserWorkspaceProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserWorkspaceProfile(userId = uid)

                val ensuredCode = existing.ownerCode.ifBlank { generateOwnerCode() }
                val ensuredToken = existing.inviteLinkToken.ifBlank { generateInviteToken() }

                val updates = mutableMapOf<String, Any>(
                    "activeMode" to initialMode.name,
                    "activeShopBrand" to initialBrand.name,
                    "activeRole" to initialRole.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (existing.ownerCode.isBlank()) {
                    updates["ownerCode"] = ensuredCode
                }
                if (existing.inviteLinkToken.isBlank()) {
                    updates["inviteLinkToken"] = ensuredToken
                }
                if (initialRole == UserRole.CLIENT && clientName.isNotBlank()) {
                    updates["activeClientName"] = clientName.trim().take(80)
                    updates["activeClientPhone"] = mobileNumber.trim().take(24)
                }
                if (initialRole == UserRole.OWNER && !existing.hasConfiguredPasscode() && rawPassword.isNotBlank()) {
                    val salt = PasscodeHasher.generateSalt()
                    val hash = PasscodeHasher.hashPassword(rawPassword, salt)
                    val cleanMobile = mobileNumber.trim().take(20)
                    updates["mobileNumber"] = cleanMobile
                    updates["passcodeSalt"] = salt
                    updates["passcodeHash"] = hash
                    existing = existing.copy(mobileNumber = cleanMobile, passcodeSalt = salt, passcodeHash = hash)
                }
                ref.update(updates).await()
                syncInviteDocs(
                    ownerUid = uid,
                    ownerCode = ensuredCode,
                    inviteToken = ensuredToken,
                    businessName = existing.businessName,
                    mode = initialMode,
                    brand = initialBrand
                )
                return Result.success(
                    existing.copy(
                        activeMode = initialMode.name,
                        activeShopBrand = initialBrand.name,
                        activeRole = initialRole.name,
                        ownerCode = ensuredCode,
                        inviteLinkToken = ensuredToken
                    )
                )
            }

            val cleanName = defaultName.trim().ifBlank { "Owner" }.take(80)
            val cleanMobile = mobileNumber.trim().take(20)
            val salt = if (initialRole == UserRole.OWNER && rawPassword.isNotBlank()) PasscodeHasher.generateSalt() else ""
            val hash = if (initialRole == UserRole.OWNER && rawPassword.isNotBlank()) PasscodeHasher.hashPassword(rawPassword, salt) else ""
            val defaultBusinessName = when (initialMode) {
                BusinessMode.HOSPITALITY -> "OMZOO Hospitality"
                BusinessMode.SHOPS -> "OMZOO ${initialBrand.label}"
                BusinessMode.SECURITY -> "OMZOO Security"
            }
            val newOwnerCode = generateOwnerCode()
            val newInviteToken = generateInviteToken()

            val payload = mapOf(
                "userId" to uid,
                "malikName" to cleanName,
                "mobileNumber" to cleanMobile,
                "passcodeHash" to hash,
                "passcodeSalt" to salt,
                "businessName" to defaultBusinessName,
                "activeMode" to initialMode.name,
                "activeShopBrand" to initialBrand.name,
                "activeRole" to initialRole.name,
                "activeBranchId" to "",
                "activeGuardId" to "",
                "activeClientName" to clientName.trim().take(80),
                "activeClientPhone" to if (initialRole == UserRole.CLIENT) cleanMobile else "",
                "ownerCode" to newOwnerCode,
                "inviteLinkToken" to newInviteToken,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            syncInviteDocs(
                ownerUid = uid,
                ownerCode = newOwnerCode,
                inviteToken = newInviteToken,
                businessName = defaultBusinessName,
                mode = initialMode,
                brand = initialBrand
            )
            Result.success(
                UserWorkspaceProfile(
                    id = uid,
                    userId = uid,
                    malikName = cleanName,
                    mobileNumber = cleanMobile,
                    passcodeHash = hash,
                    passcodeSalt = salt,
                    businessName = defaultBusinessName,
                    activeMode = initialMode.name,
                    activeShopBrand = initialBrand.name,
                    activeRole = initialRole.name,
                    activeBranchId = "",
                    activeClientName = clientName.trim().take(80),
                    activeClientPhone = if (initialRole == UserRole.CLIENT) cleanMobile else "",
                    ownerCode = newOwnerCode,
                    inviteLinkToken = newInviteToken
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateActiveModeAndRole(mode: BusinessMode, role: UserRole): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "activeMode" to mode.name,
                    "activeRole" to role.name,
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

    suspend fun updateActiveModeBrandAndRole(
        mode: BusinessMode,
        brand: ShopBrand,
        role: UserRole
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "activeMode" to mode.name,
                    "activeShopBrand" to brand.name,
                    "activeRole" to role.name,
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

    suspend fun setActiveBranchId(branchId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "activeBranchId" to branchId.take(128),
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

    suspend fun updateActiveRole(role: UserRole): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "activeRole" to role.name,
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

    suspend fun setActiveGuardId(guardId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "activeGuardId" to guardId.take(128),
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

    suspend fun updateAgencySettings(
        ownerName: String,
        businessName: String,
        mobileNumber: String,
        newPassword: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = ownerName.trim()
            val cleanBusiness = businessName.trim()
            val cleanMobile = mobileNumber.trim()
            require(cleanName.length in 1..80) { "Owner name is required (max 80 chars)" }
            require(cleanBusiness.length in 1..80) { "Agency name is required (max 80 chars)" }
            require(cleanMobile.length <= 20) { "Mobile number cannot exceed 20 chars" }

            val ref = userDoc(uid)
            docPath = ref.path
            val updateMap = mutableMapOf<String, Any>(
                "malikName" to cleanName,
                "businessName" to cleanBusiness,
                "mobileNumber" to cleanMobile,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!newPassword.isNullOrBlank()) {
                require(newPassword.length >= 4) { "Password must be at least 4 characters" }
                val salt = PasscodeHasher.generateSalt()
                val hash = PasscodeHasher.hashPassword(newPassword, salt)
                updateMap["passcodeSalt"] = salt
                updateMap["passcodeHash"] = hash
            }
            ref.update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addGuard(
        name: String,
        phone: String,
        address: String,
        aadhar: String,
        photoBase64: String,
        shift: DutyShift,
        assignedSite: String,
        clientName: String,
        dailyRate: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/guards"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanPhone = phone.trim()
            val cleanAddress = address.trim()
            val cleanAadhar = aadhar.trim()
            val cleanSite = assignedSite.trim()
            require(cleanName.length in 1..80) { "Guard name is required" }
            require(cleanPhone.length in 1..24) { "Guard phone is required" }
            require(cleanAddress.length in 1..200) { "Guard address is required" }
            require(cleanAadhar.length in 4..20) { "Valid Aadhar number is required" }
            require(cleanSite.length in 1..120) { "Assigned site is required" }
            require(dailyRate in 0.0..100_000.0) { "Daily rate must be non-negative" }

            val ref = userDoc(uid).collection("guards").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "name" to cleanName,
                "phone" to cleanPhone,
                "address" to cleanAddress,
                "aadhar" to cleanAadhar,
                "photoBase64" to photoBase64.take(350_000),
                "shift" to shift.name,
                "assignedSite" to cleanSite,
                "clientName" to clientName.trim().take(80),
                "dailyRate" to dailyRate,
                "available" to true,
                "sharingLocation" to false,
                "lastLat" to 0.0,
                "lastLng" to 0.0,
                "lastLocationLabel" to "",
                "lastLocationEpochMs" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateGuardShift(guardId: String, shift: DutyShift): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/guards/$guardId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("guards").document(guardId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "shift" to shift.name,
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

    suspend fun toggleGuardAvailability(guardId: String, available: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/guards/$guardId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("guards").document(guardId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "available" to available,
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

    suspend fun updateGuardLiveLocation(
        guardId: String,
        lat: Double,
        lng: Double,
        label: String,
        sharing: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/guards/$guardId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("guards").document(guardId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "sharingLocation" to sharing,
                    "lastLat" to lat.coerceIn(-90.0, 90.0),
                    "lastLng" to lng.coerceIn(-180.0, 180.0),
                    "lastLocationLabel" to label.trim().take(160),
                    "lastLocationEpochMs" to System.currentTimeMillis(),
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

    suspend fun deleteGuard(guardId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/guards/$guardId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("guards").document(guardId)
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

    suspend fun markAttendance(
        guard: SecurityGuard,
        status: AttendanceStatus,
        dateKey: String = SecurityDateUtils.todayKey(),
        checkInTime: String? = null,
        checkOutTime: String? = null
    ): Result<Unit> {
        val docId = "${guard.id}_$dateKey"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/attendance/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("attendance").document(docId)
            docPath = ref.path
            val snap = ref.get().await()
            val resolvedCheckIn = checkInTime ?: when (status) {
                AttendanceStatus.PRESENT, AttendanceStatus.LATE -> SecurityDateUtils.currentTimeLabel()
                else -> ""
            }
            if (snap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "guardName" to guard.name,
                    "siteName" to guard.assignedSite,
                    "shift" to guard.shift,
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (checkInTime != null || (status != AttendanceStatus.ABSENT && snap.getString("checkInTime").isNullOrBlank())) {
                    updates["checkInTime"] = resolvedCheckIn
                }
                if (checkOutTime != null) {
                    updates["checkOutTime"] = checkOutTime
                }
                ref.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "guardId" to guard.id,
                    "guardName" to guard.name,
                    "siteName" to guard.assignedSite,
                    "shift" to guard.shift,
                    "dateKey" to dateKey,
                    "status" to status.name,
                    "checkInTime" to resolvedCheckIn,
                    "checkOutTime" to (checkOutTime ?: ""),
                    "replacedByGuardId" to "",
                    "replacedByGuardName" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun guardCheckOut(guard: SecurityGuard, dateKey: String = SecurityDateUtils.todayKey()): Result<Unit> {
        val docId = "${guard.id}_$dateKey"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/attendance/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("attendance").document(docId)
            docPath = ref.path
            val snap = ref.get().await()
            val nowTime = SecurityDateUtils.currentTimeLabel()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "checkOutTime" to nowTime,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "guardId" to guard.id,
                    "guardName" to guard.name,
                    "siteName" to guard.assignedSite,
                    "shift" to guard.shift,
                    "dateKey" to dateKey,
                    "status" to AttendanceStatus.PRESENT.name,
                    "checkInTime" to nowTime,
                    "checkOutTime" to nowTime,
                    "replacedByGuardId" to "",
                    "replacedByGuardName" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun replaceAbsentGuard(
        absentAttendance: GuardAttendance,
        replacementGuard: SecurityGuard
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/attendance/${absentAttendance.id}"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val absentRef = userDoc(uid).collection("attendance").document(absentAttendance.id)
            docPath = absentRef.path
            batch.update(
                absentRef,
                mapOf(
                    "status" to AttendanceStatus.REPLACED.name,
                    "replacedByGuardId" to replacementGuard.id,
                    "replacedByGuardName" to replacementGuard.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Mark replacement guard as PRESENT on the absent guard's site & shift today
            val repAttId = "${replacementGuard.id}_${absentAttendance.dateKey}"
            val repAttRef = userDoc(uid).collection("attendance").document(repAttId)
            val repSnap = repAttRef.get().await()
            val nowTime = SecurityDateUtils.currentTimeLabel()
            if (repSnap.exists()) {
                batch.update(
                    repAttRef,
                    mapOf(
                        "siteName" to absentAttendance.siteName,
                        "shift" to absentAttendance.shift,
                        "status" to AttendanceStatus.PRESENT.name,
                        "checkInTime" to nowTime,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    repAttRef,
                    mapOf(
                        "userId" to uid,
                        "guardId" to replacementGuard.id,
                        "guardName" to replacementGuard.name,
                        "siteName" to absentAttendance.siteName,
                        "shift" to absentAttendance.shift,
                        "dateKey" to absentAttendance.dateKey,
                        "status" to AttendanceStatus.PRESENT.name,
                        "checkInTime" to nowTime,
                        "checkOutTime" to "",
                        "replacedByGuardId" to "",
                        "replacedByGuardName" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Update replacement guard site & mark unavailable (now deployed)
            val repGuardRef = userDoc(uid).collection("guards").document(replacementGuard.id)
            batch.update(
                repGuardRef,
                mapOf(
                    "assignedSite" to absentAttendance.siteName.ifBlank { replacementGuard.assignedSite },
                    "shift" to absentAttendance.shift,
                    "available" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun autoGenerateWeeklyDutyChart(guards: List<SecurityGuard>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/dutyCharts"
        return try {
            val uid = requireUserId()
            require(guards.isNotEmpty()) { "Add at least one guard before creating a weekly duty chart." }

            val batch = db.batch()
            val shifts = DutyShift.entries
            for (dayOffset in 0 until 7) {
                val dateKey = SecurityDateUtils.dateKeyOffset(dayOffset)
                val dayLabel = SecurityDateUtils.dayLabelOffset(dayOffset)
                guards.forEachIndexed { index, guard ->
                    // Day 0 keeps each guard's current shift; subsequent days rotate cleanly
                    val baseShiftIndex = shifts.indexOf(guard.resolvedShift()).coerceAtLeast(0)
                    val assignedShift = if (dayOffset == 0) {
                        guard.resolvedShift()
                    } else {
                        shifts[(baseShiftIndex + (dayOffset + index) / 3) % shifts.size]
                    }
                    val docId = "${guard.id}_$dateKey"
                    val ref = userDoc(uid).collection("dutyCharts").document(docId)
                    docPath = ref.path
                    batch.set(
                        ref,
                        mapOf(
                            "userId" to uid,
                            "guardId" to guard.id,
                            "guardName" to guard.name,
                            "dateKey" to dateKey,
                            "dayLabel" to dayLabel,
                            "shift" to assignedShift.name,
                            "shiftTime" to assignedShift.timing,
                            "siteName" to guard.assignedSite,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun applyLeave(
        guard: SecurityGuard,
        fromDate: String,
        toDate: String,
        reason: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/leaves"
        return try {
            val uid = requireUserId()
            val cleanReason = reason.trim()
            require(fromDate.isNotBlank() && toDate.isNotBlank()) { "From and To dates are required" }
            require(cleanReason.length in 1..300) { "Leave reason is required" }

            val ref = userDoc(uid).collection("leaves").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "guardId" to guard.id,
                    "guardName" to guard.name,
                    "fromDate" to fromDate.trim().take(20),
                    "toDate" to toDate.trim().take(20),
                    "reason" to cleanReason,
                    "status" to LeaveStatus.PENDING.name,
                    "reviewedNote" to "",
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

    suspend fun reviewLeave(leaveId: String, status: LeaveStatus, note: String = ""): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/leaves/$leaveId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("leaves").document(leaveId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "status" to status.name,
                    "reviewedNote" to note.trim().take(200),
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

    suspend fun submitComplaint(
        clientName: String,
        clientPhone: String,
        guard: SecurityGuard?,
        siteName: String,
        subject: String,
        description: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/complaints"
        return try {
            val uid = requireUserId()
            val cleanClient = clientName.trim().ifBlank { "Client" }.take(80)
            val cleanSubject = subject.trim()
            val cleanDesc = description.trim()
            require(cleanSubject.length in 1..120) { "Complaint subject is required" }
            require(cleanDesc.length in 1..500) { "Complaint description is required" }

            val ref = userDoc(uid).collection("complaints").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "clientName" to cleanClient,
                    "clientPhone" to clientPhone.trim().take(24),
                    "guardId" to (guard?.id ?: ""),
                    "guardName" to (guard?.name ?: ""),
                    "siteName" to siteName.trim().take(120),
                    "subject" to cleanSubject,
                    "description" to cleanDesc,
                    "status" to ComplaintStatus.OPEN.name,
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

    suspend fun resolveComplaint(complaintId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/complaints/$complaintId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("complaints").document(complaintId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "status" to ComplaintStatus.RESOLVED.name,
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

    suspend fun triggerSosAlert(
        guard: SecurityGuard,
        lat: Double,
        lng: Double,
        message: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sosAlerts"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("sosAlerts").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "guardId" to guard.id,
                    "guardName" to guard.name,
                    "siteName" to guard.assignedSite,
                    "lat" to lat.coerceIn(-90.0, 90.0),
                    "lng" to lng.coerceIn(-180.0, 180.0),
                    "message" to message.trim().ifBlank { "EMERGENCY SOS at ${guard.assignedSite}" }.take(240),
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

    suspend fun resolveSosAlert(alertId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sosAlerts/$alertId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("sosAlerts").document(alertId)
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

    suspend fun findOwnerByCodeOrToken(codeOrToken: String): Result<UserWorkspaceProfile?> {
        return try {
            val raw = codeOrToken.trim()
            if (raw.isBlank()) return Result.success(null)
            val candidate = raw
                .substringAfterLast("/")
                .substringBefore("?")
                .trim()
                .uppercase()
            if (candidate.isBlank() || candidate.length > 64) return Result.success(null)

            val snap = db.collection("invites").document(candidate).get().await()
            if (snap.exists() && snap.getBoolean("active") == true) {
                val ownerUid = snap.getString("ownerUid").orEmpty()
                if (ownerUid.isNotBlank()) {
                    return Result.success(
                        UserWorkspaceProfile(
                            id = ownerUid,
                            userId = ownerUid,
                            businessName = snap.getString("businessName").orEmpty().ifBlank { "OMZOO Operations" },
                            activeMode = snap.getString("activeMode").orEmpty().ifBlank { BusinessMode.SECURITY.name },
                            activeShopBrand = snap.getString("activeShopBrand").orEmpty().ifBlank { ShopBrand.ICECREAM.name },
                            ownerCode = snap.getString("ownerCode").orEmpty(),
                            inviteLinkToken = snap.getString("inviteLinkToken").orEmpty()
                        )
                    )
                }
            }
            Result.success(null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "invites/${codeOrToken.trim()}")
            Result.failure(e)
        }
    }

    suspend fun verifyStaffInviteToken(token: String, expectedOwnerUid: String): Result<Boolean> {
        return try {
            val cleanToken = token.trim().uppercase()
            if (cleanToken.isBlank() || expectedOwnerUid.isBlank()) {
                return Result.success(false)
            }
            val snap = db.collection("invites").document(cleanToken).get().await()
            val valid = snap.exists() &&
                snap.getBoolean("active") == true &&
                snap.getString("ownerUid") == expectedOwnerUid
            Result.success(valid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "invites/$token")
            Result.failure(e)
        }
    }

    fun observeInviteValid(token: String, expectedOwnerUid: String): Flow<Boolean> = flow {
        val cleanToken = token.trim().uppercase()
        if (cleanToken.isBlank() || expectedOwnerUid.isBlank()) {
            emit(false)
            return@flow
        }
        val docRef = db.collection("invites").document(cleanToken)
        emitAll(
            docRef.snapshots().map { snap ->
                snap.exists() &&
                    snap.getBoolean("active") == true &&
                    snap.getString("ownerUid") == expectedOwnerUid
            }.catch {
                emit(false)
            }
        )
    }

    suspend fun regenerateInviteCode(
        userId: String,
        oldCode: String = "",
        oldToken: String = "",
        businessName: String = "OMZOO Operations",
        mode: BusinessMode = BusinessMode.SECURITY,
        brand: ShopBrand = ShopBrand.ICECREAM
    ): Result<Pair<String, String>> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            if (oldCode.isNotBlank()) {
                runCatching { db.collection("invites").document(oldCode.trim()).delete().await() }
            }
            if (oldToken.isNotBlank()) {
                runCatching { db.collection("invites").document(oldToken.trim().uppercase()).delete().await() }
            }
            val newCode = generateOwnerCode()
            val newToken = generateInviteToken()
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "ownerCode" to newCode,
                    "inviteLinkToken" to newToken,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncInviteDocs(
                ownerUid = uid,
                ownerCode = newCode,
                inviteToken = newToken,
                businessName = businessName,
                mode = mode,
                brand = brand
            )
            Result.success(Pair(newCode, newToken))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
