package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.util.signOut
import com.example.ui.components.GeminiAiChatSheet
import com.example.ui.components.NavbarHeader
import com.example.ui.components.TickerBanner
import com.example.ui.components.TradeBottomSheet
import com.example.ui.theme.AccentGold
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.AiChatViewModel
import com.example.ui.viewmodel.ExchangeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainExchangeScreen(
    exchangeViewModel: ExchangeViewModel,
    aiChatViewModel: AiChatViewModel = viewModel(),
    onSignOutComplete: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var activeTab by remember { mutableStateOf("dashboard") }
    var showTradeSheet by remember { mutableStateOf(false) }
    var initialTradeType by remember { mutableStateOf("BUY") }
    var showAiChatSheet by remember { mutableStateOf(false) }

    val tradeSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val aiSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbarHostState = remember { SnackbarHostState() }

    val userProfile by exchangeViewModel.userProfile.collectAsState()
    val rates by exchangeViewModel.rates.collectAsState()
    val transactions by exchangeViewModel.transactions.collectAsState()
    val paymentMethods by exchangeViewModel.paymentMethods.collectAsState()
    val lastUpdated by exchangeViewModel.lastUpdated.collectAsState()
    val isProcessingOrder by exchangeViewModel.isProcessingOrder.collectAsState()
    val orderMessage by exchangeViewModel.orderStatusMessage.collectAsState()

    var latestCompletedRef by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = activeTab != "dashboard") {
        activeTab = "dashboard"
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = DarkBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TickerBanner(rates = rates, lastUpdated = lastUpdated)
                NavbarHeader(
                    userProfile = userProfile,
                    onOpenAiChat = { showAiChatSheet = true },
                    onSignOut = {
                        signOut(context, credentialManager, onSignOutComplete, coroutineScope)
                    },
                    onProfileClick = { activeTab = "security" }
                )
            }
        },
        bottomBar = {
            Column {
                // Mobile quick trade trigger bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkCard)
                        .border(1.dp, DarkBorder)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            initialTradeType = "BUY"
                            showTradeSheet = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Buy Crypto", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            initialTradeType = "SELL"
                            showTradeSheet = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Sell for MoMo", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF064E3B))
                            .border(1.dp, BrandGreen, RoundedCornerShape(10.dp))
                            .clickable { showAiChatSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = BrandGreen, modifier = Modifier.size(18.dp))
                    }
                }

                NavigationBar(
                    containerColor = DarkCard,
                    contentColor = TextWhite
                ) {
                    NavigationBarItem(
                        selected = activeTab == "dashboard",
                        onClick = { activeTab = "dashboard" },
                        icon = { Icon(Icons.Default.PieChart, contentDescription = "Dashboard") },
                        label = { Text("Dashboard") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandGreen,
                            selectedTextColor = BrandGreen,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = Color(0xFF064E3B)
                        ),
                        modifier = Modifier.testTag("nav_dashboard")
                    )

                    NavigationBarItem(
                        selected = activeTab == "trades",
                        onClick = { activeTab = "trades" },
                        icon = { Icon(Icons.Default.History, contentDescription = "Orders") },
                        label = { Text("Orders") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandGreen,
                            selectedTextColor = BrandGreen,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = Color(0xFF064E3B)
                        ),
                        modifier = Modifier.testTag("nav_trades")
                    )

                    NavigationBarItem(
                        selected = activeTab == "rates",
                        onClick = { activeTab = "rates" },
                        icon = { Icon(Icons.Default.TrendingUp, contentDescription = "Rates") },
                        label = { Text("Rates") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandGreen,
                            selectedTextColor = BrandGreen,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = Color(0xFF064E3B)
                        ),
                        modifier = Modifier.testTag("nav_rates")
                    )

                    NavigationBarItem(
                        selected = activeTab == "security",
                        onClick = { activeTab = "security" },
                        icon = { Icon(Icons.Default.Lock, contentDescription = "Security") },
                        label = { Text("Security") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandGreen,
                            selectedTextColor = BrandGreen,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = Color(0xFF064E3B)
                        ),
                        modifier = Modifier.testTag("nav_security")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                "dashboard" -> DashboardView(
                    userProfile = userProfile,
                    rates = rates,
                    transactions = transactions,
                    onOpenTrade = { type ->
                        initialTradeType = type
                        showTradeSheet = true
                    },
                    onViewAllTransactions = { activeTab = "trades" }
                )
                "trades" -> TransactionsView(
                    transactions = transactions
                )
                "rates" -> MarketRatesView(
                    rates = rates,
                    onOpenTrade = { type ->
                        initialTradeType = type
                        showTradeSheet = true
                    }
                )
                "security" -> SecurityView(
                    userProfile = userProfile,
                    paymentMethods = paymentMethods,
                    onAddPaymentMethod = { type, provider, num, name, isDefault ->
                        exchangeViewModel.addPaymentMethod(type, provider, num, name, isDefault)
                    },
                    onDeletePaymentMethod = { id ->
                        exchangeViewModel.deletePaymentMethod(id)
                    },
                    onUpdateProfile = { name, momo ->
                        exchangeViewModel.updateProfile(name, momo)
                    }
                )
            }
        }
    }

    // Trade Bottom Sheet
    if (showTradeSheet) {
        TradeBottomSheet(
            sheetState = tradeSheetState,
            initialType = initialTradeType,
            rates = rates,
            userProfile = userProfile,
            savedPaymentMethods = paymentMethods,
            isProcessing = isProcessingOrder,
            onDismiss = { showTradeSheet = false },
            onExecuteOrder = { type, asset, amountCrypto, amountFiat, gateway, accountNum, accountName ->
                exchangeViewModel.executeOrder(
                    type = type,
                    asset = asset,
                    amountCrypto = amountCrypto,
                    amountFiat = amountFiat,
                    gateway = gateway,
                    accountNumber = accountNum,
                    accountName = accountName,
                    onSuccess = { ref ->
                        showTradeSheet = false
                        latestCompletedRef = ref
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Order $ref confirmed via $gateway!")
                        }
                    }
                )
            }
        )
    }

    // Gemini AI Chat Sheet
    if (showAiChatSheet) {
        GeminiAiChatSheet(
            sheetState = aiSheetState,
            viewModel = aiChatViewModel,
            onDismiss = { showAiChatSheet = false }
        )
    }

    // Order Completion Receipt Dialog
    latestCompletedRef?.let { ref ->
        AlertDialog(
            onDismissRequest = { latestCompletedRef = null },
            containerColor = DarkCard,
            title = {
                Text("Order Settlement Confirmed", color = TextWhite, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text = "Your transaction has been processed and settlement confirmed by the payment gateway.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Reference: $ref",
                        color = BrandGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Status: Completed (Escrow Released)",
                        color = TextWhite,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { latestCompletedRef = null },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Done", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
