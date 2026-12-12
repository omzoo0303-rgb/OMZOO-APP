package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class SubscriptionPlan(
    @DocumentId val id: String = "",
    val name: String = "",
    val price: Double = 999.0,
    val durationDays: Long = 30L,
    val description: String = "Full access to OMZOO CRM Business Suite",
    val features: List<String> = listOf("All Business Features", "Priority Cloud Sync", "24/7 Support"),
    val active: Boolean = true,
    val upiId: String = "omzoo.business@oksbi"
)

@Keep
@IgnoreExtraProperties
data class OwnerSubscriptionStatus(
    @DocumentId val id: String = "current",
    val planId: String = "",
    val planName: String = "",
    val amountPaid: Double = 0.0,
    val activatedAtEpochMs: Long = 0L,
    val expiresAtEpochMs: Long = 0L,
    val active: Boolean = false
) {
    fun isExpired(): Boolean {
        if (!active) return true
        return System.currentTimeMillis() > expiresAtEpochMs
    }
}
