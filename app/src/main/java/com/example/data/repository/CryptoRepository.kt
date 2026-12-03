package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.CryptoTransaction
import com.example.data.model.PaymentMethod
import com.example.data.model.UserProfile
import com.example.data.util.OperationType
import com.example.data.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CryptoRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("User must be authenticated before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<UserProfile?> {
        val docRef = db.collection("users").document(userId)
        return docRef.snapshots().map { snapshot ->
            if (snapshot.exists()) {
                snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                null
            }
        }
    }

    suspend fun getProfile(userId: String): UserProfile? {
        val docRef = db.collection("users").document(userId)
        val snapshot = docRef.get().await()
        return if (snapshot.exists()) {
            snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } else {
            null
        }
    }

    suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        return try {
            val exists = docRef.get().await().exists()
            if (!exists) {
                val data = mapOf(
                    "userId" to uid,
                    "email" to profile.email,
                    "displayName" to profile.displayName,
                    "tier" to profile.tier,
                    "momoNumber" to profile.momoNumber,
                    "balanceGhs" to profile.balanceGhs,
                    "balanceUsdt" to profile.balanceUsdt,
                    "balanceBtc" to profile.balanceBtc,
                    "balanceEth" to profile.balanceEth,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(data).await()
            } else {
                val updateData = mapOf(
                    "displayName" to profile.displayName,
                    "tier" to profile.tier,
                    "momoNumber" to profile.momoNumber,
                    "balanceGhs" to profile.balanceGhs,
                    "balanceUsdt" to profile.balanceUsdt,
                    "balanceBtc" to profile.balanceBtc,
                    "balanceEth" to profile.balanceEth,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateData).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeTransactions(userId: String): Flow<List<CryptoTransaction>> {
        val collRef = db.collection("users").document(userId).collection("transactions")
        return collRef.orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { querySnapshot ->
                querySnapshot.toObjects(CryptoTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
    }

    suspend fun createTransaction(transaction: CryptoTransaction): Result<String> {
        val uid = requireUserId()
        val collRef = db.collection("users").document(uid).collection("transactions")
        val docRef = collRef.document()
        return try {
            val payload = mapOf(
                "userId" to uid,
                "type" to transaction.type,
                "asset" to transaction.asset,
                "amountCrypto" to transaction.amountCrypto,
                "amountFiat" to transaction.amountFiat,
                "gateway" to transaction.gateway,
                "accountNumber" to transaction.accountNumber,
                "accountName" to transaction.accountName,
                "status" to transaction.status,
                "reference" to transaction.reference,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            // Update user balances accordingly
            val userDocRef = db.collection("users").document(uid)
            val currentProfile = getProfile(uid)
            if (currentProfile != null) {
                var newGhs = currentProfile.balanceGhs
                var newUsdt = currentProfile.balanceUsdt
                var newBtc = currentProfile.balanceBtc
                var newEth = currentProfile.balanceEth

                when (transaction.type) {
                    "BUY" -> {
                        // Spent Fiat to buy crypto
                        newGhs = (newGhs - transaction.amountFiat).coerceAtLeast(0.0)
                        when {
                            transaction.asset.contains("USDT") -> newUsdt += transaction.amountCrypto
                            transaction.asset.contains("BTC") -> newBtc += transaction.amountCrypto
                            transaction.asset.contains("ETH") -> newEth += transaction.amountCrypto
                        }
                    }
                    "SELL" -> {
                        // Sold crypto for Fiat (MoMo / Bank payout)
                        newGhs += transaction.amountFiat
                        when {
                            transaction.asset.contains("USDT") -> newUsdt = (newUsdt - transaction.amountCrypto).coerceAtLeast(0.0)
                            transaction.asset.contains("BTC") -> newBtc = (newBtc - transaction.amountCrypto).coerceAtLeast(0.0)
                            transaction.asset.contains("ETH") -> newEth = (newEth - transaction.amountCrypto).coerceAtLeast(0.0)
                        }
                    }
                    "SWAP" -> {
                        // Swap crypto
                        if (transaction.asset.startsWith("USDT")) {
                            newUsdt = (newUsdt - transaction.amountCrypto).coerceAtLeast(0.0)
                            if (transaction.asset.contains("BTC")) newBtc += transaction.amountFiat // amountFiat used as target crypto in swap
                            else if (transaction.asset.contains("ETH")) newEth += transaction.amountFiat
                        } else if (transaction.asset.startsWith("BTC")) {
                            newBtc = (newBtc - transaction.amountCrypto).coerceAtLeast(0.0)
                            newUsdt += transaction.amountFiat
                        } else if (transaction.asset.startsWith("ETH")) {
                            newEth = (newEth - transaction.amountCrypto).coerceAtLeast(0.0)
                            newUsdt += transaction.amountFiat
                        }
                    }
                }

                userDocRef.update(
                    mapOf(
                        "balanceGhs" to newGhs,
                        "balanceUsdt" to newUsdt,
                        "balanceBtc" to newBtc,
                        "balanceEth" to newEth,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, collRef.path)
            Result.failure(e)
        }
    }

    fun observePaymentMethods(userId: String): Flow<List<PaymentMethod>> {
        val collRef = db.collection("users").document(userId).collection("payment_methods")
        return collRef.orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { querySnapshot ->
                querySnapshot.toObjects(PaymentMethod::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
    }

    suspend fun savePaymentMethod(method: PaymentMethod): Result<String> {
        val uid = requireUserId()
        val collRef = db.collection("users").document(uid).collection("payment_methods")
        val docRef = if (method.id.isBlank()) collRef.document() else collRef.document(method.id)
        return try {
            val payload = mapOf(
                "userId" to uid,
                "type" to method.type,
                "provider" to method.provider,
                "accountNumber" to method.accountNumber,
                "accountName" to method.accountName,
                "isDefault" to method.isDefault,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, collRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePaymentMethod(userId: String, methodId: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("payment_methods").document(methodId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }
}
