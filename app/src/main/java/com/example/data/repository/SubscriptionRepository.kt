package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.OwnerSubscriptionStatus
import com.example.data.model.SubscriptionPlan
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SubscriptionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: "unauthenticated"

    fun observePlans(): Flow<List<SubscriptionPlan>> = flow {
        val col = db.collection("subscriptionPlans")
        // Seed default plans if collection is empty
        emitAll(
            col.snapshots().map { snap ->
                val plans = snap.toObjects(SubscriptionPlan::class.java)
                if (plans.isEmpty()) {
                    // Seed initial plans asynchronously
                    seedDefaultPlans()
                    listOf(
                        SubscriptionPlan(id = "monthly", name = "OMZOO Monthly Gold", price = 999.0, durationDays = 30L, description = "Billed monthly. Auto-renew required."),
                        SubscriptionPlan(id = "yearly", name = "OMZOO Yearly Royal", price = 9999.0, durationDays = 365L, description = "Save 20% with annual billing.")
                    )
                } else {
                    plans.sortedBy { it.price }
                }
            }
        )
    }

    suspend fun seedDefaultPlans() {
        try {
            val col = db.collection("subscriptionPlans")
            val monthly = col.document("monthly")
            if (!monthly.get().await().exists()) {
                monthly.set(
                    mapOf(
                        "name" to "OMZOO Monthly Gold",
                        "price" to 999.0,
                        "durationDays" to 30L,
                        "description" to "Billed monthly. Full CRM suite access.",
                        "features" to listOf("All 3 Business Modes", "Cloud Firestore Sync", "Priority WhatsApp Support"),
                        "active" to true,
                        "upiId" to "omzoo.business@oksbi"
                    )
                ).await()
            }
            val yearly = col.document("yearly")
            if (!yearly.get().await().exists()) {
                yearly.set(
                    mapOf(
                        "name" to "OMZOO Yearly Royal",
                        "price" to 9999.0,
                        "durationDays" to 365L,
                        "description" to "Annual billing. Save 20% compared to monthly.",
                        "features" to listOf("All 3 Business Modes", "Cloud Firestore Sync", "Dedicated Account Manager", "Free Custom Reports"),
                        "active" to true,
                        "upiId" to "omzoo.business@oksbi"
                    )
                ).await()
            }
        } catch (_: Exception) {}
    }

    fun observeOwnerSubscription(userId: String): Flow<OwnerSubscriptionStatus?> = flow {
        if (userId.isBlank() || userId == "unauthenticated") {
            emit(OwnerSubscriptionStatus(active = false))
            return@flow
        }
        val ref = db.collection("users").document(userId).collection("subscription").document("status")
        emitAll(
            ref.snapshots().map { snap ->
                if (snap.exists()) {
                    snap.toObject(OwnerSubscriptionStatus::class.java) ?: OwnerSubscriptionStatus(active = false)
                } else {
                    // Default trial or inactive
                    OwnerSubscriptionStatus(active = false)
                }
            }.catch {
                emit(OwnerSubscriptionStatus(active = false))
            }
        )
    }

    suspend fun activateSubscription(userId: String, plan: SubscriptionPlan): Result<Unit> {
        return try {
            val ref = db.collection("users").document(userId).collection("subscription").document("status")
            val now = System.currentTimeMillis()
            val durationMs = plan.durationDays * 24 * 60 * 60 * 1000L
            val expiresAt = now + durationMs

            val payload = mapOf(
                "planId" to plan.id,
                "planName" to plan.name,
                "amountPaid" to plan.price,
                "activatedAtEpochMs" to now,
                "expiresAtEpochMs" to expiresAt,
                "active" to true
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Admin methods to manage subscription plans in Firestore
    suspend fun adminSavePlan(
        planId: String?,
        name: String,
        price: Double,
        durationDays: Long,
        description: String,
        features: List<String>,
        active: Boolean,
        upiId: String
    ): Result<Unit> {
        return try {
            val col = db.collection("subscriptionPlans")
            val id = planId.takeIf { !it.isNullOrBlank() } ?: col.document().id
            val payload = mapOf(
                "name" to name.trim(),
                "price" to price,
                "durationDays" to durationDays,
                "description" to description.trim(),
                "features" to features,
                "active" to active,
                "upiId" to upiId.trim()
            )
            col.document(id).set(payload).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminDeletePlan(planId: String): Result<Unit> {
        return try {
            db.collection("subscriptionPlans").document(planId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
