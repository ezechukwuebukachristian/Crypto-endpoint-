package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CryptoTransaction
import com.example.data.model.MarketRate
import com.example.data.model.PaymentMethod
import com.example.data.model.UserProfile
import com.example.data.repository.CryptoRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class ExchangeViewModel(
    private val repository: CryptoRepository,
    val currentUserId: String
) : ViewModel() {

    val userProfile: StateFlow<UserProfile?> = repository.observeProfile(currentUserId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    val transactions: StateFlow<List<CryptoTransaction>> = repository.observeTransactions(currentUserId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val paymentMethods: StateFlow<List<PaymentMethod>> = repository.observePaymentMethods(currentUserId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val initialRates = mapOf(
        "USDT" to MarketRate(
            symbol = "USDT",
            name = "Tether USD",
            priceGhs = 15.65,
            priceUsd = 1.00,
            change24h = 0.15,
            high24hGhs = 15.72,
            low24hGhs = 15.60,
            volume24hUsd = "$48.2B"
        ),
        "BTC" to MarketRate(
            symbol = "BTC",
            name = "Bitcoin",
            priceGhs = 1045200.50,
            priceUsd = 67240.00,
            change24h = 3.42,
            high24hGhs = 1058000.0,
            low24hGhs = 1022000.0,
            volume24hUsd = "$32.4B"
        ),
        "ETH" to MarketRate(
            symbol = "ETH",
            name = "Ethereum",
            priceGhs = 53890.00,
            priceUsd = 3465.00,
            change24h = -1.18,
            high24hGhs = 55100.0,
            low24hGhs = 53200.0,
            volume24hUsd = "$16.8B"
        ),
        "SOL" to MarketRate(
            symbol = "SOL",
            name = "Solana",
            priceGhs = 2980.00,
            priceUsd = 188.50,
            change24h = 5.12,
            high24hGhs = 3050.0,
            low24hGhs = 2860.0,
            volume24hUsd = "$4.5B"
        )
    )

    private val _rates = MutableStateFlow(initialRates)
    val rates: StateFlow<Map<String, MarketRate>> = _rates.asStateFlow()

    private val _lastUpdated = MutableStateFlow(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()))
    val lastUpdated: StateFlow<String> = _lastUpdated.asStateFlow()

    private val _isProcessingOrder = MutableStateFlow(false)
    val isProcessingOrder: StateFlow<Boolean> = _isProcessingOrder.asStateFlow()

    private val _orderStatusMessage = MutableStateFlow<String?>(null)
    val orderStatusMessage: StateFlow<String?> = _orderStatusMessage.asStateFlow()

    init {
        // Initialize user profile in Firestore if it doesn't exist yet
        viewModelScope.launch {
            val existing = repository.getProfile(currentUserId)
            if (existing == null) {
                val user = Firebase.auth.currentUser
                val initialProfile = UserProfile(
                    userId = currentUserId,
                    email = user?.email ?: "user@cryptoendpoint.com",
                    displayName = user?.displayName ?: "Kwame Mensah",
                    tier = "Tier 2 Verified",
                    momoNumber = "024 883 9102",
                    balanceGhs = 14250.00,
                    balanceUsdt = 480.50,
                    balanceBtc = 0.0245,
                    balanceEth = 0.12
                )
                repository.saveProfile(initialProfile)

                // Add default sample payment method
                repository.savePaymentMethod(
                    PaymentMethod(
                        userId = currentUserId,
                        type = "MOBILE_MONEY",
                        provider = "MTN Mobile Money",
                        accountNumber = "024 883 9102",
                        accountName = user?.displayName ?: "Kwame Mensah",
                        isDefault = true
                    )
                )

                // Add initial starter transactions for realistic history
                val initialTxs = listOf(
                    CryptoTransaction(
                        userId = currentUserId,
                        type = "SELL",
                        asset = "USDT",
                        amountCrypto = 250.0,
                        amountFiat = 3912.50,
                        gateway = "MTN Mobile Money",
                        accountNumber = "024 883 9102",
                        accountName = "Kwame Mensah",
                        status = "Completed",
                        reference = "EBT-98421"
                    ),
                    CryptoTransaction(
                        userId = currentUserId,
                        type = "BUY",
                        asset = "BTC",
                        amountCrypto = 0.005,
                        amountFiat = 5226.00,
                        gateway = "Telecel Cash",
                        accountNumber = "020 445 1928",
                        accountName = "Kwame Mensah",
                        status = "Completed",
                        reference = "EBT-98399"
                    ),
                    CryptoTransaction(
                        userId = currentUserId,
                        type = "SWAP",
                        asset = "USDT -> BTC",
                        amountCrypto = 100.0,
                        amountFiat = 0.00148,
                        gateway = "Internal Escrow",
                        accountNumber = "Wallet Vault",
                        accountName = "Internal",
                        status = "Completed",
                        reference = "EBT-98310"
                    ),
                    CryptoTransaction(
                        userId = currentUserId,
                        type = "SELL",
                        asset = "ETH",
                        amountCrypto = 0.5,
                        amountFiat = 26945.00,
                        gateway = "AirtelTigo Money",
                        accountNumber = "026 771 9014",
                        accountName = "Kwame Mensah",
                        status = "Completed",
                        reference = "EBT-98102"
                    )
                )
                for (tx in initialTxs) {
                    repository.createTransaction(tx)
                }
            }
        }

        // Live rates simulation tick loop (every 4 seconds)
        viewModelScope.launch {
            while (true) {
                delay(4000L)
                val current = _rates.value
                val btcDelta = (Random.nextDouble() - 0.48) * 850
                val usdtDelta = (Random.nextDouble() - 0.49) * 0.02
                val ethDelta = (Random.nextDouble() - 0.48) * 45
                val solDelta = (Random.nextDouble() - 0.48) * 5

                val updated = current.toMutableMap()
                val btc = current["BTC"]
                if (btc != null) {
                    val newPrice = (btc.priceGhs + btcDelta).coerceAtLeast(1000000.0)
                    updated["BTC"] = btc.copy(priceGhs = newPrice, priceUsd = newPrice / 15.65)
                }
                val usdt = current["USDT"]
                if (usdt != null) {
                    val newPrice = ((usdt.priceGhs + usdtDelta) * 100).toInt() / 100.0
                    updated["USDT"] = usdt.copy(priceGhs = newPrice)
                }
                val eth = current["ETH"]
                if (eth != null) {
                    val newPrice = (eth.priceGhs + ethDelta).coerceAtLeast(45000.0)
                    updated["ETH"] = eth.copy(priceGhs = newPrice, priceUsd = newPrice / 15.65)
                }
                val sol = current["SOL"]
                if (sol != null) {
                    val newPrice = (sol.priceGhs + solDelta).coerceAtLeast(2500.0)
                    updated["SOL"] = sol.copy(priceGhs = newPrice, priceUsd = newPrice / 15.65)
                }

                _rates.value = updated
                _lastUpdated.value = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            }
        }
    }

    fun executeOrder(
        type: String, // BUY, SELL, SWAP
        asset: String,
        amountCrypto: Double,
        amountFiat: Double,
        gateway: String,
        accountNumber: String,
        accountName: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isProcessingOrder.value = true
            _orderStatusMessage.value = "Connecting to $gateway gateway..."
            delay(1200L) // Realistic escrow/payment confirmation simulation

            val refNumber = "EBT-${Random.nextInt(10000, 99999)}"
            val transaction = CryptoTransaction(
                userId = currentUserId,
                type = type,
                asset = asset,
                amountCrypto = amountCrypto,
                amountFiat = amountFiat,
                gateway = gateway,
                accountNumber = accountNumber,
                accountName = accountName,
                status = "Completed",
                reference = refNumber
            )

            val result = repository.createTransaction(transaction)
            _isProcessingOrder.value = false
            if (result.isSuccess) {
                _orderStatusMessage.value = "Order $refNumber completed successfully via $gateway!"
                onSuccess(refNumber)
            } else {
                _orderStatusMessage.value = "Order failed: ${result.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun addPaymentMethod(
        type: String,
        provider: String,
        accountNumber: String,
        accountName: String,
        isDefault: Boolean
    ) {
        viewModelScope.launch {
            val method = PaymentMethod(
                userId = currentUserId,
                type = type,
                provider = provider,
                accountNumber = accountNumber,
                accountName = accountName,
                isDefault = isDefault
            )
            repository.savePaymentMethod(method)
        }
    }

    fun deletePaymentMethod(methodId: String) {
        viewModelScope.launch {
            repository.deletePaymentMethod(currentUserId, methodId)
        }
    }

    fun updateProfile(displayName: String, momoNumber: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: return@launch
            val updated = current.copy(
                displayName = displayName,
                momoNumber = momoNumber
            )
            repository.saveProfile(updated)
        }
    }

    fun clearOrderStatusMessage() {
        _orderStatusMessage.value = null
    }
}
