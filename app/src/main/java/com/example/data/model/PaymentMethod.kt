package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class PaymentMethod(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "MOBILE_MONEY", // MOBILE_MONEY, BANK
    val provider: String = "MTN Mobile Money", // MTN Mobile Money, Telecel Cash, AirtelTigo Money, GCB Bank
    val accountNumber: String = "",
    val accountName: String = "",
    val isDefault: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
