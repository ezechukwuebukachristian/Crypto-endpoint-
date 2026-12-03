package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val tier: String = "Tier 2 Verified",
    val momoNumber: String = "",
    val balanceGhs: Double = 14250.00,
    val balanceUsdt: Double = 480.50,
    val balanceBtc: Double = 0.0245,
    val balanceEth: Double = 0.12,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
