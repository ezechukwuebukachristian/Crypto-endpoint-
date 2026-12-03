package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MarketRate
import com.example.data.model.PaymentMethod
import com.example.data.model.UserProfile
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentMoMo
import com.example.ui.theme.AccentTelecel
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeBottomSheet(
    sheetState: SheetState,
    initialType: String = "BUY", // BUY, SELL, SWAP
    rates: Map<String, MarketRate>,
    userProfile: UserProfile?,
    savedPaymentMethods: List<PaymentMethod>,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onExecuteOrder: (type: String, asset: String, amountCrypto: Double, amountFiat: Double, gateway: String, accountNum: String, accountName: String) -> Unit
) {
    var tradeType by remember { mutableStateOf(initialType) }
    var selectedAsset by remember { mutableStateOf("USDT") }
    var targetSwapAsset by remember { mutableStateOf("BTC") }

    val gateways = listOf(
        "MTN Mobile Money",
        "Telecel Cash",
        "AirtelTigo Money",
        "Bank Transfer",
        "Internal Escrow"
    )
    var selectedGateway by remember { mutableStateOf(gateways[0]) }

    var inputAmountText by remember { mutableStateOf("100") }
    var accountNumber by remember {
        mutableStateOf(userProfile?.momoNumber?.ifEmpty { "024 883 9102" } ?: "024 883 9102")
    }
    var accountName by remember {
        mutableStateOf(userProfile?.displayName?.ifEmpty { "Kwame Mensah" } ?: "Kwame Mensah")
    }

    val currentRate = rates[selectedAsset]?.priceGhs ?: 15.65
    val inputAmount = inputAmountText.toDoubleOrNull() ?: 0.0

    // Calculations based on type
    val cryptoAmount: Double
    val fiatAmount: Double

    when (tradeType) {
        "BUY" -> {
            // User enters crypto to buy or fiat
            cryptoAmount = inputAmount
            fiatAmount = cryptoAmount * currentRate
        }
        "SELL" -> {
            cryptoAmount = inputAmount
            fiatAmount = cryptoAmount * currentRate
        }
        else -> { // SWAP
            cryptoAmount = inputAmount
            val targetRate = rates[targetSwapAsset]?.priceGhs ?: 1045200.0
            fiatAmount = if (targetRate > 0) (cryptoAmount * currentRate) / targetRate else 0.0
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkCard,
        dragHandle = null,
        modifier = Modifier.testTag("trade_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Instant Exchange",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Trade Type Tabs: BUY, SELL, SWAP
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBg, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                listOf("BUY", "SELL", "SWAP").forEach { type ->
                    val isSelected = tradeType == type
                    val tabColor = when (type) {
                        "BUY" -> BrandGreen
                        "SELL" -> AccentGold
                        else -> Color(0xFFA855F7)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) tabColor.copy(alpha = 0.2f) else Color.Transparent)
                            .border(
                                width = if (isSelected) 1.dp else 0.dp,
                                color = if (isSelected) tabColor else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { tradeType = type }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (type == "BUY") "Buy Crypto" else if (type == "SELL") "Sell for MoMo" else "Swap Crypto",
                            color = if (isSelected) tabColor else TextMuted,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Asset selector
            Text("Select Asset", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("USDT", "BTC", "ETH", "SOL").forEach { asset ->
                    val isSelected = selectedAsset == asset
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) DarkBg else DarkCard)
                            .border(1.dp, if (isSelected) BrandGreen else DarkBorder, RoundedCornerShape(10.dp))
                            .clickable { selectedAsset = asset }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = asset,
                                color = if (isSelected) TextWhite else TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            rates[asset]?.let {
                                Text(
                                    text = "GH₵ ${String.format(Locale.US, "%,.0f", it.priceGhs)}",
                                    color = BrandGreen,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            if (tradeType == "SWAP") {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Swap To", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("BTC", "USDT", "ETH", "SOL").filter { it != selectedAsset }.forEach { asset ->
                        val isSelected = targetSwapAsset == asset
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) DarkBg else DarkCard)
                                .border(1.dp, if (isSelected) Color(0xFFA855F7) else DarkBorder, RoundedCornerShape(10.dp))
                            .clickable { targetSwapAsset = asset }
                            .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = asset,
                                color = if (isSelected) Color(0xFFA855F7) else TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Amount Input
            Text(
                text = if (tradeType == "BUY") "Crypto Amount to Buy ($selectedAsset)" else if (tradeType == "SELL") "Crypto Amount to Sell ($selectedAsset)" else "Amount to Swap ($selectedAsset)",
                color = TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = inputAmountText,
                onValueChange = { inputAmountText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("amount_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandGreen,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = DarkBg,
                    unfocusedContainerColor = DarkBg
                ),
                trailingIcon = {
                    Text(
                        text = selectedAsset,
                        color = BrandGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )

            // Quick percent chips
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("25%", "50%", "75%", "Max").forEach { pct ->
                    val userBalance = when (selectedAsset) {
                        "USDT" -> userProfile?.balanceUsdt ?: 480.0
                        "BTC" -> userProfile?.balanceBtc ?: 0.024
                        "ETH" -> userProfile?.balanceEth ?: 0.12
                        else -> 10.0
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(DarkBorder)
                            .clickable {
                                val factor = when (pct) {
                                    "25%" -> 0.25
                                    "50%" -> 0.50
                                    "75%" -> 0.75
                                    else -> 1.0
                                }
                                inputAmountText = String.format(Locale.US, "%.4f", userBalance * factor)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = pct, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Conversion Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBg, RoundedCornerShape(12.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (tradeType == "BUY") "Estimated Payment (Fiat):" else if (tradeType == "SELL") "You Receive (Mobile Money):" else "Estimated Receive:",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                        Text(
                            text = if (tradeType == "SWAP") {
                                "${String.format(Locale.US, "%.6f", fiatAmount)} $targetSwapAsset"
                            } else {
                                "GH₵ ${String.format(Locale.US, "%,.2f", fiatAmount)}"
                            },
                            color = if (tradeType == "SELL") AccentGold else BrandGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Exchange Rate:", color = TextMuted, fontSize = 11.sp)
                        Text(
                            "1 $selectedAsset = GH₵ ${String.format(Locale.US, "%,.2f", currentRate)}",
                            color = TextWhite,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Gateway Processing Fee:", color = TextMuted, fontSize = 11.sp)
                        Text("GH₵ 0.00 (Free Promo)", color = BrandGreen, fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Payment Gateway Selection
            Text("Payment Method / Gateway", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                gateways.forEach { gateway ->
                    val isSelected = selectedGateway == gateway
                    val gatewayColor = when {
                        gateway.contains("MTN") -> AccentMoMo
                        gateway.contains("Telecel") -> AccentTelecel
                        gateway.contains("Airtel") -> Color(0xFF2563EB)
                        gateway.contains("Bank") -> Color(0xFF06B6D4)
                        else -> Color(0xFFA855F7)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) DarkBg else DarkCard)
                            .border(1.dp, if (isSelected) gatewayColor else DarkBorder, RoundedCornerShape(10.dp))
                            .clickable { selectedGateway = gateway }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(gatewayColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = if (gateway.contains("Bank")) Icons.Default.AccountBalance else Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = gatewayColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = gateway, color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(
                                text = if (gateway.contains("Mobile") || gateway.contains("Cash")) "Instant payout (1-3 min)" else "Secure escrow transfer",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                        if (isSelected) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = gatewayColor, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Recipient Account Info
            if (selectedGateway != "Internal Escrow") {
                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { accountNumber = it },
                    label = { Text("Account / Phone Number") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_number_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandGreen,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = DarkBg,
                        unfocusedContainerColor = DarkBg
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = accountName,
                    onValueChange = { accountName = it },
                    label = { Text("Account Holder Full Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_name_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandGreen,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = DarkBg,
                        unfocusedContainerColor = DarkBg
                    )
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Security Escrow Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF064E3B).copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                    .border(1.dp, BrandGreen.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Security, contentDescription = "Escrow", tint = BrandGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Protected by Crypto Endpoint 256-bit Smart Escrow. Funds are released automatically once network verification completes.",
                    color = BrandGreen,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Button
            Button(
                onClick = {
                    val finalAsset = if (tradeType == "SWAP") "$selectedAsset -> $targetSwapAsset" else selectedAsset
                    onExecuteOrder(
                        tradeType,
                        finalAsset,
                        cryptoAmount,
                        fiatAmount,
                        selectedGateway,
                        accountNumber,
                        accountName
                    )
                },
                enabled = !isProcessing && inputAmount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_order_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tradeType == "SELL") AccentGold else BrandGreen
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.Black,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Processing with Gateway...", color = Color.Black, fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = if (tradeType == "BUY") "Confirm & Buy $selectedAsset" else if (tradeType == "SELL") "Confirm & Payout to MoMo" else "Confirm & Swap Assets",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
