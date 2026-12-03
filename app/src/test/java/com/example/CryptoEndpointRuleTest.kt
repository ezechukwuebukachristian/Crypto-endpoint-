package com.example

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.CryptoTransaction
import com.example.data.model.UserProfile
import com.example.data.repository.CryptoRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class CryptoEndpointRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun saveProfile_and_getProfile_succeedsForAuthenticatedUser() {
        runBlocking {
            val uid = signInTestUser(ALICE_EMAIL)
            val repository = CryptoRepository(firestore)

            val profile = UserProfile(
                userId = uid,
                email = ALICE_EMAIL,
                displayName = "Alice Doe",
                balanceGhs = 5000.0,
                balanceUsdt = 250.0
            )

            val saveResult = withTimeout(DEFAULT_TIMEOUT_MS) {
                repository.saveProfile(profile)
            }
            assertTrue(saveResult.isSuccess)

            val fetched = withTimeout(DEFAULT_TIMEOUT_MS) {
                repository.getProfile(uid)
            }
            assertNotNull(fetched)
            assertEquals(ALICE_EMAIL, fetched?.email)
            assertEquals(5000.0, fetched?.balanceGhs ?: 0.0, 0.001)
        }
    }

    @Test
    fun createTransaction_and_observe_succeedsForOwner() {
        runBlocking {
            val uid = signInTestUser(ALICE_EMAIL)
            val repository = CryptoRepository(firestore)

            repository.saveProfile(UserProfile(userId = uid, email = ALICE_EMAIL))

            val tx = CryptoTransaction(
                userId = uid,
                type = "BUY",
                asset = "USDT",
                amountCrypto = 100.0,
                amountFiat = 1565.0,
                gateway = "MTN Mobile Money",
                accountNumber = "0241112233",
                accountName = "Alice Doe",
                status = "Completed",
                reference = "REF-ALICE-1"
            )

            val createResult = withTimeout(DEFAULT_TIMEOUT_MS) {
                repository.createTransaction(tx)
            }
            assertTrue(createResult.isSuccess)

            val transactions = withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeTransactions(uid).first { list -> list.any { it.reference == "REF-ALICE-1" } }
            }
            assertTrue(transactions.any { it.reference == "REF-ALICE-1" })
        }
    }

    @Test
    fun crossUserAccess_bobCannotReadAliceTransactions() {
        runBlocking {
            val aliceUid = signInTestUser(ALICE_EMAIL)
            val aliceRepo = CryptoRepository(firestore)
            aliceRepo.saveProfile(UserProfile(userId = aliceUid, email = ALICE_EMAIL))

            val tx = CryptoTransaction(
                userId = aliceUid,
                type = "SELL",
                asset = "BTC",
                amountCrypto = 0.01,
                amountFiat = 10000.0,
                gateway = "Telecel Cash",
                reference = "REF-SECRET-ALICE"
            )
            aliceRepo.createTransaction(tx)

            // Now Bob signs in
            signInTestUser(BOB_EMAIL)
            val bobRepo = CryptoRepository(firestore)

            var caughtException: Exception? = null
            try {
                withTimeout(FLOW_TIMEOUT_MS) {
                    bobRepo.observeTransactions(aliceUid).first()
                }
                fail("Expected security rules rejection for cross-user observation")
            } catch (e: Exception) {
                caughtException = e
            }

            val firestoreException = checkNotNull(caughtException?.unwrapFirestoreException()) {
                "Expected nested FirebaseFirestoreException, got $caughtException"
            }
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException.code)
        }
    }

    private companion object {
        const val ALICE_EMAIL = "alice@cryptoendpoint.com"
        const val BOB_EMAIL = "bob@cryptoendpoint.com"
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 4000L
    }
}
