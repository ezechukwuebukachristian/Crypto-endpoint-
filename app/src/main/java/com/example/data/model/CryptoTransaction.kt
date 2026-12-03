package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class CryptoTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "", // BUY, SELL, SWAP
    val asset: String = "", // USDT, BTC, ETH, USDT -> BTC
    val amountCrypto: Double = 0.0,
    val amountFiat: Double = 0.0,
    val gateway: String = "", // MTN Mobile Money, Telecel Cash, AirtelTigo Money, Bank Transfer, Internal Escrow
    val accountNumber: String = "",
    val accountName: String = "",
    val status: String = "Completed", // Pending, Completed, Cancelled
    val reference: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
