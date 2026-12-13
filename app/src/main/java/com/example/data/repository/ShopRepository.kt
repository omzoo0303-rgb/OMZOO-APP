package com.example.data.repository

import com.example.data.model.BakiEntryType
import com.example.data.model.DutyShift
import com.example.data.model.GroceryBakiCustomer
import com.example.data.model.GroceryBakiEntry
import com.example.data.model.LeaveStatus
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
import com.example.data.model.ShopTransferStatus
import com.example.data.model.ShopTransferType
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

data class ShopCartSelection(
    val product: ShopProduct,
    val quantity: Long
)

class ShopRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val workspaceOwnerUid: String = ""
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: workspaceOwnerUid.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must sign in or join with an owner invite link before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    // =========================================================================
    // REALTIME STREAMS
    // =========================================================================

    fun observeBranches(userId: String): Flow<List<ShopBranch>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/shopBranches"
        emitAll(
            userDoc(userId).collection("shopBranches").snapshots().map { snap ->
                snap.toObjects(
                    ShopBranch::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.name.lowercase(Locale.getDefault()) }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeProducts(userId: String): Flow<List<ShopProduct>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/shopProducts"
        emitAll(
            userDoc(userId).collection("shopProducts").snapshots().map { snap ->
                snap.toObjects(
                    ShopProduct::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.name.lowercase(Locale.getDefault()) }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeTransfers(userId: String): Flow<List<ShopTransfer>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/shopTransfers"
        emitAll(
            userDoc(userId).collection("shopTransfers").snapshots().map { snap ->
                snap.toObjects(
                    ShopTransfer::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeStaff(userId: String): Flow<List<ShopStaff>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/shopStaff"
        emitAll(
            userDoc(userId).collection("shopStaff").snapshots().map { snap ->
                snap.toObjects(
                    ShopStaff::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.name.lowercase(Locale.getDefault()) }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeAttendance(userId: String): Flow<List<ShopAttendance>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/shopAttendance"
        emitAll(
            userDoc(userId).collection("shopAttendance").snapshots().map { snap ->
                snap.toObjects(
                    ShopAttendance::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeLeaves(userId: String): Flow<List<ShopLeave>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/shopLeaves"
        emitAll(
            userDoc(userId).collection("shopLeaves").snapshots().map { snap ->
                snap.toObjects(
                    ShopLeave::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeSales(userId: String): Flow<List<ShopSale>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/shopSales"
        emitAll(
            userDoc(userId).collection("shopSales").snapshots().map { snap ->
                snap.toObjects(
                    ShopSale::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeDistributors(userId: String): Flow<List<ShopDistributor>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/shopDistributors"
        emitAll(
            userDoc(userId).collection("shopDistributors").snapshots().map { snap ->
                snap.toObjects(
                    ShopDistributor::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.name.lowercase(Locale.getDefault()) }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeBakiCustomers(userId: String): Flow<List<GroceryBakiCustomer>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/groceryBakiCustomers"
        emitAll(
            userDoc(userId).collection("groceryBakiCustomers").snapshots().map { snap ->
                snap.toObjects(
                    GroceryBakiCustomer::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.totalBakiDue }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    fun observeBakiEntries(userId: String): Flow<List<GroceryBakiEntry>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/groceryBakiEntries"
        emitAll(
            userDoc(userId).collection("groceryBakiEntries").snapshots().map { snap ->
                snap.toObjects(
                    GroceryBakiEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, path, userId)
                throw error
            }
        )
    }

    // =========================================================================
    // BRANCHES & SUPER CONTROL
    // =========================================================================

    suspend fun saveBranch(
        existingId: String?,
        brand: ShopBrand,
        name: String,
        location: String,
        managerName: String,
        phone: String
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopBranches"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            require(cleanName.length in 1..80) { "Branch name is required (max 80 chars)" }
            val col = userDoc(uid).collection("shopBranches")
            if (existingId.isNullOrBlank()) {
                val ref = col.document()
                docPath = ref.path
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "brand" to brand.name,
                        "name" to cleanName,
                        "location" to location.trim().take(120),
                        "managerName" to managerName.trim().take(80),
                        "phone" to phone.trim().take(24),
                        "blocked" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(ref.id)
            } else {
                val ref = col.document(existingId)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "name" to cleanName,
                        "location" to location.trim().take(120),
                        "managerName" to managerName.trim().take(80),
                        "phone" to phone.trim().take(24),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(existingId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBranchBlocked(branchId: String, blocked: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopBranches/$branchId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopBranches").document(branchId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "blocked" to blocked,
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

    // =========================================================================
    // PRODUCTS, STOCK, EXPIRY/DAMAGE, CRATE/BOTTLE HISAB & OFFERS
    // =========================================================================

    suspend fun saveShopProduct(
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
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopProducts"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            require(cleanName.length in 1..80) { "Product name is required (max 80 chars)" }
            require(price in 0.0..1_000_000.0 && costPrice in 0.0..1_000_000.0) { "Valid pricing required" }

            val cleanPerCrate = bottlesPerCrate.coerceIn(1L, 500L)
            val cleanCrates = cratesCount.coerceAtLeast(0L)
            val cleanLoose = looseBottlesCount.coerceAtLeast(0L)
            val computedStock = if (brand == ShopBrand.COLDDRINK) {
                val fromCrates = (cleanCrates * cleanPerCrate) + cleanLoose
                if (fromCrates > 0L) fromCrates else stockQty.coerceAtLeast(0L)
            } else {
                stockQty.coerceAtLeast(0L)
            }
            val finalCrates = if (brand == ShopBrand.COLDDRINK) computedStock / cleanPerCrate else 0L
            val finalLoose = if (brand == ShopBrand.COLDDRINK) computedStock % cleanPerCrate else 0L

            val col = userDoc(uid).collection("shopProducts")
            if (existingId.isNullOrBlank()) {
                val ref = col.document()
                docPath = ref.path
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "brand" to brand.name,
                        "branchId" to branchId.take(128),
                        "branchName" to branchName.trim().take(80),
                        "name" to cleanName,
                        "barcode" to barcode.trim().take(80),
                        "unitLabel" to unitLabel.trim().ifBlank { "Unit" }.take(30),
                        "price" to price,
                        "costPrice" to costPrice,
                        "stockQty" to computedStock.coerceAtMost(10_000_000L),
                        "lowStockThreshold" to lowStockThreshold.coerceIn(0L, 1_000_000L),
                        "bottlesPerCrate" to cleanPerCrate,
                        "cratesCount" to finalCrates,
                        "looseBottlesCount" to finalLoose,
                        "emptyBottlesReturned" to 0L,
                        "expiryDateKey" to expiryDateKey.trim().take(20),
                        "damagedQty" to 0L,
                        "discountPercent" to discountPercent.coerceIn(0.0, 95.0),
                        "offerTitle" to offerTitle.trim().take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = col.document(existingId)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "branchId" to branchId.take(128),
                        "branchName" to branchName.trim().take(80),
                        "name" to cleanName,
                        "barcode" to barcode.trim().take(80),
                        "unitLabel" to unitLabel.trim().ifBlank { "Unit" }.take(30),
                        "price" to price,
                        "costPrice" to costPrice,
                        "stockQty" to computedStock.coerceAtMost(10_000_000L),
                        "lowStockThreshold" to lowStockThreshold.coerceIn(0L, 1_000_000L),
                        "bottlesPerCrate" to cleanPerCrate,
                        "cratesCount" to finalCrates,
                        "looseBottlesCount" to finalLoose,
                        "expiryDateKey" to expiryDateKey.trim().take(20),
                        "discountPercent" to discountPercent.coerceIn(0.0, 95.0),
                        "offerTitle" to offerTitle.trim().take(80),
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

    suspend fun adjustProductStock(product: ShopProduct, deltaUnits: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopProducts/${product.id}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopProducts").document(product.id)
            docPath = ref.path
            val nextStock = (product.stockQty + deltaUnits).coerceIn(0L, 10_000_000L)
            val perCrate = product.bottlesPerCrate.coerceIn(1L, 500L)
            val updates = mutableMapOf<String, Any>(
                "stockQty" to nextStock,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (product.resolvedBrand() == ShopBrand.COLDDRINK) {
                updates["cratesCount"] = nextStock / perCrate
                updates["looseBottlesCount"] = nextStock % perCrate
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

    suspend fun logDamageQty(product: ShopProduct, damageDelta: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopProducts/${product.id}"
        return try {
            val uid = requireUserId()
            require(damageDelta > 0L) { "Damage quantity must be at least 1" }
            val ref = userDoc(uid).collection("shopProducts").document(product.id)
            docPath = ref.path
            val nextStock = (product.stockQty - damageDelta).coerceAtLeast(0L)
            val perCrate = product.bottlesPerCrate.coerceIn(1L, 500L)
            val updates = mutableMapOf<String, Any>(
                "stockQty" to nextStock,
                "damagedQty" to (product.damagedQty + damageDelta).coerceAtMost(1_000_000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (product.resolvedBrand() == ShopBrand.COLDDRINK) {
                updates["cratesCount"] = nextStock / perCrate
                updates["looseBottlesCount"] = nextStock % perCrate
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

    suspend fun updateProductOffer(productId: String, discountPercent: Double, offerTitle: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopProducts/$productId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopProducts").document(productId)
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

    suspend fun recordEmptyBottleReturn(product: ShopProduct, returnedBottles: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopProducts/${product.id}"
        return try {
            val uid = requireUserId()
            require(returnedBottles > 0L) { "Returned bottles must be at least 1" }
            val ref = userDoc(uid).collection("shopProducts").document(product.id)
            docPath = ref.path
            ref.update(
                mapOf(
                    "emptyBottlesReturned" to (product.emptyBottlesReturned + returnedBottles).coerceAtMost(10_000_000L),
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

    suspend fun deleteShopProduct(productId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopProducts/$productId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopProducts").document(productId)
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

    // =========================================================================
    // BRANCH TO BRANCH TRANSFERS & SUPER OWNER DISTRIBUTION ORDERS
    // =========================================================================

    suspend fun transferStockBetweenBranches(
        brand: ShopBrand,
        fromBranch: ShopBranch,
        toBranch: ShopBranch,
        sourceProduct: ShopProduct,
        allProducts: List<ShopProduct>,
        quantity: Long,
        notes: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopTransfers"
        return try {
            val uid = requireUserId()
            require(fromBranch.id != toBranch.id) { "Source and destination branch must differ" }
            require(!fromBranch.blocked && !toBranch.blocked) { "Cannot transfer stock with a Blocked branch" }
            require(quantity in 1L..sourceProduct.stockQty) {
                "Transfer qty must be 1..${sourceProduct.stockQty} available"
            }

            val batch = db.batch()
            val prodCol = userDoc(uid).collection("shopProducts")
            val srcRef = prodCol.document(sourceProduct.id)
            val perCrate = sourceProduct.bottlesPerCrate.coerceIn(1L, 500L)
            val nextSrcStock = (sourceProduct.stockQty - quantity).coerceAtLeast(0L)

            val srcUpdate = mutableMapOf<String, Any>(
                "stockQty" to nextSrcStock,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (brand == ShopBrand.COLDDRINK) {
                srcUpdate["cratesCount"] = nextSrcStock / perCrate
                srcUpdate["looseBottlesCount"] = nextSrcStock % perCrate
            }
            batch.update(srcRef, srcUpdate)

            val existingTarget = allProducts.firstOrNull {
                it.resolvedBrand() == brand &&
                    it.branchId == toBranch.id &&
                    it.name.equals(sourceProduct.name, ignoreCase = true)
            }
            if (existingTarget != null) {
                val dstRef = prodCol.document(existingTarget.id)
                val nextDstStock = (existingTarget.stockQty + quantity).coerceAtMost(10_000_000L)
                val dstPerCrate = existingTarget.bottlesPerCrate.coerceIn(1L, 500L)
                val dstUpdate = mutableMapOf<String, Any>(
                    "stockQty" to nextDstStock,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (brand == ShopBrand.COLDDRINK) {
                    dstUpdate["cratesCount"] = nextDstStock / dstPerCrate
                    dstUpdate["looseBottlesCount"] = nextDstStock % dstPerCrate
                }
                batch.update(dstRef, dstUpdate)
            } else {
                val dstRef = prodCol.document()
                batch.set(
                    dstRef,
                    mapOf(
                        "userId" to uid,
                        "brand" to brand.name,
                        "branchId" to toBranch.id,
                        "branchName" to toBranch.name,
                        "name" to sourceProduct.name,
                        "barcode" to sourceProduct.barcode,
                        "unitLabel" to sourceProduct.unitLabel,
                        "price" to sourceProduct.price,
                        "costPrice" to sourceProduct.costPrice,
                        "stockQty" to quantity,
                        "lowStockThreshold" to sourceProduct.lowStockThreshold,
                        "bottlesPerCrate" to perCrate,
                        "cratesCount" to if (brand == ShopBrand.COLDDRINK) quantity / perCrate else 0L,
                        "looseBottlesCount" to if (brand == ShopBrand.COLDDRINK) quantity % perCrate else 0L,
                        "emptyBottlesReturned" to 0L,
                        "expiryDateKey" to sourceProduct.expiryDateKey,
                        "damagedQty" to 0L,
                        "discountPercent" to sourceProduct.discountPercent,
                        "offerTitle" to sourceProduct.offerTitle,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val trRef = userDoc(uid).collection("shopTransfers").document()
            docPath = trRef.path
            val cratesQty = if (brand == ShopBrand.COLDDRINK) quantity / perCrate else 0L
            batch.set(
                trRef,
                mapOf(
                    "userId" to uid,
                    "brand" to brand.name,
                    "transferType" to ShopTransferType.BRANCH_TRANSFER.name,
                    "fromBranchId" to fromBranch.id,
                    "fromBranchName" to fromBranch.name,
                    "toBranchId" to toBranch.id,
                    "toBranchName" to toBranch.name,
                    "productId" to sourceProduct.id,
                    "productName" to sourceProduct.name,
                    "quantity" to quantity,
                    "cratesQty" to cratesQty,
                    "amount" to (quantity * sourceProduct.costPrice),
                    "status" to ShopTransferStatus.COMPLETED.name,
                    "dateKey" to SecurityDateUtils.todayKey(),
                    "notes" to notes.trim().take(240),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createDistributionOrder(
        brand: ShopBrand,
        toBranch: ShopBranch,
        product: ShopProduct?,
        customProductName: String,
        quantity: Long,
        unitCost: Double,
        notes: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopTransfers"
        return try {
            val uid = requireUserId()
            require(!toBranch.blocked) { "Branch is blocked by Super Owner" }
            require(quantity >= 1L) { "Order quantity must be at least 1" }
            val pName = (product?.name ?: customProductName).trim()
            require(pName.length in 1..80) { "Product name is required" }

            val trRef = userDoc(uid).collection("shopTransfers").document()
            docPath = trRef.path
            val perCrate = (product?.bottlesPerCrate ?: 24L).coerceIn(1L, 500L)
            val cratesQty = if (brand == ShopBrand.COLDDRINK) quantity / perCrate else 0L
            trRef.set(
                mapOf(
                    "userId" to uid,
                    "brand" to brand.name,
                    "transferType" to ShopTransferType.DISTRIBUTION_ORDER.name,
                    "fromBranchId" to "SUPER_HUB",
                    "fromBranchName" to "OMZOO Super Hub",
                    "toBranchId" to toBranch.id,
                    "toBranchName" to toBranch.name,
                    "productId" to (product?.id ?: ""),
                    "productName" to pName,
                    "quantity" to quantity,
                    "cratesQty" to cratesQty,
                    "amount" to (quantity * (product?.costPrice ?: unitCost.coerceAtLeast(0.0))),
                    "status" to ShopTransferStatus.PENDING.name,
                    "dateKey" to SecurityDateUtils.todayKey(),
                    "notes" to notes.trim().take(240),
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

    suspend fun reviewDistributionOrder(
        transfer: ShopTransfer,
        approve: Boolean,
        allProducts: List<ShopProduct>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopTransfers/${transfer.id}"
        return try {
            val uid = requireUserId()
            val trRef = userDoc(uid).collection("shopTransfers").document(transfer.id)
            docPath = trRef.path
            val batch = db.batch()
            val nextStatus = if (approve) ShopTransferStatus.APPROVED else ShopTransferStatus.REJECTED
            batch.update(
                trRef,
                mapOf(
                    "status" to nextStatus.name,
                    "notes" to if (approve) "Approved & Delivered by Super Owner" else "Rejected by Super Owner",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (approve) {
                val brand = ShopBrand.fromRaw(transfer.brand)
                val targetProd = allProducts.firstOrNull {
                    it.id == transfer.productId || (
                        it.resolvedBrand() == brand &&
                            it.branchId == transfer.toBranchId &&
                            it.name.equals(transfer.productName, ignoreCase = true)
                        )
                }
                val prodCol = userDoc(uid).collection("shopProducts")
                if (targetProd != null) {
                    val nextStock = (targetProd.stockQty + transfer.quantity).coerceAtMost(10_000_000L)
                    val perCrate = targetProd.bottlesPerCrate.coerceIn(1L, 500L)
                    val updates = mutableMapOf<String, Any>(
                        "stockQty" to nextStock,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (brand == ShopBrand.COLDDRINK) {
                        updates["cratesCount"] = nextStock / perCrate
                        updates["looseBottlesCount"] = nextStock % perCrate
                    }
                    batch.update(prodCol.document(targetProd.id), updates)
                } else {
                    val estPrice = if (transfer.quantity > 0) (transfer.amount / transfer.quantity).coerceAtLeast(10.0) else 20.0
                    batch.set(
                        prodCol.document(),
                        mapOf(
                            "userId" to uid,
                            "brand" to brand.name,
                            "branchId" to transfer.toBranchId,
                            "branchName" to transfer.toBranchName,
                            "name" to transfer.productName,
                            "barcode" to "",
                            "unitLabel" to if (brand == ShopBrand.COLDDRINK) "Bottle" else "Pack",
                            "price" to (estPrice * 1.25),
                            "costPrice" to estPrice,
                            "stockQty" to transfer.quantity,
                            "lowStockThreshold" to 10L,
                            "bottlesPerCrate" to 24L,
                            "cratesCount" to if (brand == ShopBrand.COLDDRINK) transfer.quantity / 24L else 0L,
                            "looseBottlesCount" to if (brand == ShopBrand.COLDDRINK) transfer.quantity % 24L else 0L,
                            "emptyBottlesReturned" to 0L,
                            "expiryDateKey" to "",
                            "damagedQty" to 0L,
                            "discountPercent" to 0.0,
                            "offerTitle" to "",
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
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // =========================================================================
    // SHOP STAFF, ATTENDANCE, SHIFT, LEAVE & SALARY NOTIFICATION
    // =========================================================================

    suspend fun addShopStaff(
        brand: ShopBrand,
        branchId: String,
        branchName: String,
        name: String,
        phone: String,
        shift: DutyShift,
        salaryMonthly: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopStaff"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanPhone = phone.trim()
            require(cleanName.length in 1..80) { "Staff name is required" }
            require(cleanPhone.length in 1..24) { "Phone number is required" }

            val ref = userDoc(uid).collection("shopStaff").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "brand" to brand.name,
                    "branchId" to branchId.take(128),
                    "branchName" to branchName.trim().take(80),
                    "name" to cleanName,
                    "phone" to cleanPhone,
                    "shift" to shift.name,
                    "salaryMonthly" to salaryMonthly.coerceIn(0.0, 10_000_000.0),
                    "salaryStatus" to ShopSalaryStatus.PENDING.name,
                    "salaryNotice" to "Payroll active for this month",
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

    suspend fun updateShopStaffShift(staffId: String, shift: DutyShift): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopStaff/$staffId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopStaff").document(staffId)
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

    suspend fun sendSalaryNotification(
        staffId: String,
        salaryStatus: ShopSalaryStatus,
        noticeMessage: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopStaff/$staffId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopStaff").document(staffId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "salaryStatus" to salaryStatus.name,
                    "salaryNotice" to noticeMessage.trim().ifBlank { salaryStatus.label }.take(200),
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

    suspend fun deleteShopStaff(staffId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopStaff/$staffId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopStaff").document(staffId)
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

    suspend fun shopStaffCheckIn(staff: ShopStaff): Result<Unit> {
        val todayKey = SecurityDateUtils.todayKey()
        val docId = "${staff.id}_$todayKey"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopAttendance/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopAttendance").document(docId)
            docPath = ref.path
            val existing = ref.get().await()
            val nowLabel = SecurityDateUtils.currentTimeLabel()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "shift" to staff.shift,
                        "checkInTime" to nowLabel,
                        "status" to "CHECKED_IN",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "brand" to staff.brand,
                        "branchId" to staff.branchId,
                        "staffId" to staff.id,
                        "staffName" to staff.name,
                        "shift" to staff.shift,
                        "dateKey" to todayKey,
                        "checkInTime" to nowLabel,
                        "checkOutTime" to "",
                        "status" to "CHECKED_IN",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            userDoc(uid).collection("shopStaff").document(staff.id)
                .update(mapOf("onDuty" to true, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun shopStaffCheckOut(staff: ShopStaff): Result<Unit> {
        val todayKey = SecurityDateUtils.todayKey()
        val docId = "${staff.id}_$todayKey"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopAttendance/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopAttendance").document(docId)
            docPath = ref.path
            val existing = ref.get().await()
            val nowLabel = SecurityDateUtils.currentTimeLabel()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "checkOutTime" to nowLabel,
                        "status" to "CHECKED_OUT",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "brand" to staff.brand,
                        "branchId" to staff.branchId,
                        "staffId" to staff.id,
                        "staffName" to staff.name,
                        "shift" to staff.shift,
                        "dateKey" to todayKey,
                        "checkInTime" to nowLabel,
                        "checkOutTime" to nowLabel,
                        "status" to "CHECKED_OUT",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            userDoc(uid).collection("shopStaff").document(staff.id)
                .update(mapOf("onDuty" to false, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun applyShopLeave(
        staff: ShopStaff,
        fromDate: String,
        toDate: String,
        reason: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopLeaves"
        return try {
            val uid = requireUserId()
            val cleanReason = reason.trim()
            require(fromDate.isNotBlank() && toDate.isNotBlank()) { "Dates required" }
            require(cleanReason.length in 1..300) { "Leave / Chuti reason required" }
            val ref = userDoc(uid).collection("shopLeaves").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "brand" to staff.brand,
                    "branchId" to staff.branchId,
                    "staffId" to staff.id,
                    "staffName" to staff.name,
                    "fromDate" to fromDate.trim().take(20),
                    "toDate" to toDate.trim().take(20),
                    "reason" to cleanReason,
                    "status" to LeaveStatus.PENDING.name,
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

    suspend fun reviewShopLeave(leaveId: String, approve: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopLeaves/$leaveId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopLeaves").document(leaveId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "status" to (if (approve) LeaveStatus.APPROVED else LeaveStatus.REJECTED).name,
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

    // =========================================================================
    // BILLING / SALE ENTRY + ATOMIC STOCK + CRATE + GROCERY BAKI KHATA UPDATE
    // =========================================================================

    suspend fun recordShopSaleAndDeductStock(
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
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopSales"
        return try {
            val uid = requireUserId()
            require(selections.isNotEmpty()) { "Select at least 1 item to bill" }

            var subtotal = 0.0
            var itemDiscountTotal = 0.0
            var totalUnitsSold = 0L
            val summaryParts = mutableListOf<String>()

            selections.forEach { sel ->
                val qty = sel.quantity.coerceAtLeast(1L)
                totalUnitsSold += qty
                val gross = sel.product.price * qty
                val effective = sel.product.effectivePrice() * qty
                subtotal += gross
                itemDiscountTotal += (gross - effective).coerceAtLeast(0.0)
                summaryParts += "${sel.product.name} x$qty"
            }

            val totalDiscount = (itemDiscountTotal + extraDiscount.coerceAtLeast(0.0)).coerceAtMost(subtotal)
            val finalTotal = (subtotal - totalDiscount).coerceAtLeast(0.0)
            val paidAmount = if (paymentMode == ShopPaymentMode.BAKI_CREDIT) 0.0 else finalTotal
            val bakiAmount = if (paymentMode == ShopPaymentMode.BAKI_CREDIT) finalTotal else 0.0
            val billNum = "BILL-${(1001 + existingSaleCount)}"
            val dateKey = SecurityDateUtils.todayKey()

            val batch = db.batch()
            val prodCol = userDoc(uid).collection("shopProducts")
            var cratesSold = 0L

            selections.forEachIndexed { idx, sel ->
                val nextStock = (sel.product.stockQty - sel.quantity).coerceAtLeast(0L)
                val perCrate = sel.product.bottlesPerCrate.coerceIn(1L, 500L)
                val prodUpdates = mutableMapOf<String, Any>(
                    "stockQty" to nextStock,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (brand == ShopBrand.COLDDRINK) {
                    cratesSold += sel.quantity / perCrate
                    prodUpdates["cratesCount"] = nextStock / perCrate
                    prodUpdates["looseBottlesCount"] = nextStock % perCrate
                    if (idx == 0 && bottlesReturned > 0L) {
                        prodUpdates["emptyBottlesReturned"] =
                            (sel.product.emptyBottlesReturned + bottlesReturned).coerceAtMost(10_000_000L)
                    }
                }
                batch.update(prodCol.document(sel.product.id), prodUpdates)
            }

            val saleRef = userDoc(uid).collection("shopSales").document()
            docPath = saleRef.path
            val resolvedCustName = existingCustomer?.name ?: customerName.trim()
            val resolvedCustPhone = existingCustomer?.phone ?: customerPhone.trim()

            batch.set(
                saleRef,
                mapOf(
                    "userId" to uid,
                    "brand" to brand.name,
                    "branchId" to branchId.take(128),
                    "branchName" to branchName.trim().take(80),
                    "staffId" to staffId.take(128),
                    "staffName" to staffName.trim().take(80),
                    "billNumber" to billNum,
                    "customerName" to resolvedCustName.take(80),
                    "customerPhone" to resolvedCustPhone.take(24),
                    "itemsSummary" to summaryParts.joinToString(", ").take(600),
                    "subtotal" to subtotal,
                    "discountAmount" to totalDiscount,
                    "totalAmount" to finalTotal,
                    "paidAmount" to paidAmount,
                    "bakiAmount" to bakiAmount,
                    "paymentMode" to paymentMode.name,
                    "cratesSold" to cratesSold.coerceAtLeast(0L),
                    "bottlesReturned" to bottlesReturned.coerceAtLeast(0L),
                    "dateKey" to dateKey,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // If Grocery Baki / Credit selected, update/create Baki Khata ledger automatically!
            if (brand == ShopBrand.GROCERY && paymentMode == ShopPaymentMode.BAKI_CREDIT && bakiAmount > 0.0) {
                val custCol = userDoc(uid).collection("groceryBakiCustomers")
                val entryCol = userDoc(uid).collection("groceryBakiEntries")
                val cleanCName = resolvedCustName.ifBlank { "Walk-in Customer" }.take(80)
                val cleanCPhone = resolvedCustPhone.ifBlank { "9999999999" }.take(24)

                val targetCustomerId: String
                if (existingCustomer != null) {
                    targetCustomerId = existingCustomer.id
                    batch.update(
                        custCol.document(targetCustomerId),
                        mapOf(
                            "totalBakiDue" to (existingCustomer.totalBakiDue + bakiAmount),
                            "lastTransactionNote" to "$billNum: ${summaryParts.joinToString(", ")}".take(200),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val newCustRef = custCol.document()
                    targetCustomerId = newCustRef.id
                    batch.set(
                        newCustRef,
                        mapOf(
                            "userId" to uid,
                            "name" to cleanCName,
                            "phone" to cleanCPhone,
                            "address" to "",
                            "totalBakiDue" to bakiAmount,
                            "lastTransactionNote" to "$billNum: ${summaryParts.joinToString(", ")}".take(200),
                            "lastReminderAtLabel" to "",
                            "reminderCount" to 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                batch.set(
                    entryCol.document(),
                    mapOf(
                        "userId" to uid,
                        "customerId" to targetCustomerId,
                        "customerName" to cleanCName,
                        "customerPhone" to cleanCPhone,
                        "entryType" to BakiEntryType.BAKI_ADDED.name,
                        "amount" to bakiAmount,
                        "note" to "$billNum: ${summaryParts.joinToString(", ")}".take(200),
                        "recordedBy" to staffName.ifBlank { "Owner" }.take(80),
                        "dateKey" to dateKey,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(billNum)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // =========================================================================
    // COLDDRINK DISTRIBUTOR CONTROL
    // =========================================================================

    suspend fun addDistributor(
        brand: ShopBrand,
        name: String,
        companyName: String,
        phone: String,
        suppliedItems: String,
        pendingCrates: Long,
        balanceDue: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopDistributors"
        return try {
            val uid = requireUserId()
            require(name.trim().length in 1..80) { "Distributor name is required" }
            require(companyName.trim().length in 1..80) { "Company / Agency name is required" }
            require(phone.trim().length in 1..24) { "Phone is required" }

            val ref = userDoc(uid).collection("shopDistributors").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "brand" to brand.name,
                    "name" to name.trim().take(80),
                    "companyName" to companyName.trim().take(80),
                    "phone" to phone.trim().take(24),
                    "suppliedItems" to suppliedItems.trim().take(240),
                    "pendingCrates" to pendingCrates.coerceAtLeast(0L),
                    "balanceDue" to balanceDue.coerceAtLeast(0.0),
                    "active" to true,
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

    suspend fun toggleDistributorActive(distributorId: String, active: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopDistributors/$distributorId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopDistributors").document(distributorId)
            docPath = ref.path
            ref.update(mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateDistributorHisab(
        distributor: ShopDistributor,
        cratesDelta: Long,
        balanceDelta: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopDistributors/${distributor.id}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopDistributors").document(distributor.id)
            docPath = ref.path
            ref.update(
                mapOf(
                    "pendingCrates" to (distributor.pendingCrates + cratesDelta).coerceAtLeast(0L),
                    "balanceDue" to (distributor.balanceDue + balanceDelta).coerceAtLeast(0.0),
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

    suspend fun deleteDistributor(distributorId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shopDistributors/$distributorId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("shopDistributors").document(distributorId)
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

    // =========================================================================
    // GROCERY BAKI KHATA / CREDIT BOOK / PAYMENT / UDHAAR REMINDER
    // =========================================================================

    suspend fun addBakiCustomer(
        name: String,
        phone: String,
        address: String,
        openingBaki: Double,
        recordedBy: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/groceryBakiCustomers"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanPhone = phone.trim()
            require(cleanName.length in 1..80) { "Customer name is required" }
            require(cleanPhone.length in 1..24) { "Phone number is required" }
            val cleanOpening = openingBaki.coerceAtLeast(0.0)

            val batch = db.batch()
            val custRef = userDoc(uid).collection("groceryBakiCustomers").document()
            docPath = custRef.path
            batch.set(
                custRef,
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "phone" to cleanPhone,
                    "address" to address.trim().take(200),
                    "totalBakiDue" to cleanOpening,
                    "lastTransactionNote" to if (cleanOpening > 0) "Opening balance" else "Account opened",
                    "lastReminderAtLabel" to "",
                    "reminderCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (cleanOpening > 0.0) {
                val entryRef = userDoc(uid).collection("groceryBakiEntries").document()
                batch.set(
                    entryRef,
                    mapOf(
                        "userId" to uid,
                        "customerId" to custRef.id,
                        "customerName" to cleanName,
                        "customerPhone" to cleanPhone,
                        "entryType" to BakiEntryType.BAKI_ADDED.name,
                        "amount" to cleanOpening,
                        "note" to "Opening Baki balance",
                        "recordedBy" to recordedBy.ifBlank { "Owner" }.take(80),
                        "dateKey" to SecurityDateUtils.todayKey(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addBakiLedgerEntry(
        customer: GroceryBakiCustomer,
        entryType: BakiEntryType,
        amount: Double,
        note: String,
        recordedBy: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/groceryBakiEntries"
        return try {
            val uid = requireUserId()
            require(amount > 0.0) { "Amount must be greater than zero" }

            val batch = db.batch()
            val custRef = userDoc(uid).collection("groceryBakiCustomers").document(customer.id)
            val entryRef = userDoc(uid).collection("groceryBakiEntries").document()
            docPath = entryRef.path

            val nextDue = if (entryType == BakiEntryType.BAKI_ADDED) {
                customer.totalBakiDue + amount
            } else {
                (customer.totalBakiDue - amount).coerceAtLeast(0.0)
            }
            val cleanNote = note.trim().ifBlank { entryType.label }.take(200)

            batch.set(
                entryRef,
                mapOf(
                    "userId" to uid,
                    "customerId" to customer.id,
                    "customerName" to customer.name,
                    "customerPhone" to customer.phone,
                    "entryType" to entryType.name,
                    "amount" to amount,
                    "note" to cleanNote,
                    "recordedBy" to recordedBy.ifBlank { "Staff" }.take(80),
                    "dateKey" to SecurityDateUtils.todayKey(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                custRef,
                mapOf(
                    "totalBakiDue" to nextDue,
                    "lastTransactionNote" to "${entryType.label}: ${SecurityDateUtils.formatInr(amount)} ($cleanNote)".take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markUdhaarReminderSent(customer: GroceryBakiCustomer): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/groceryBakiCustomers/${customer.id}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("groceryBakiCustomers").document(customer.id)
            docPath = ref.path
            ref.update(
                mapOf(
                    "reminderCount" to (customer.reminderCount + 1L),
                    "lastReminderAtLabel" to "${SecurityDateUtils.todayKey()} ${SecurityDateUtils.currentTimeLabel()}".take(60),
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
