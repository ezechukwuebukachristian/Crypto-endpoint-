package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CryptoTransaction
import com.example.data.model.MarketRate
import com.example.data.model.UserProfile
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentMoMo
import com.example.ui.theme.AccentTelecel
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import java.util.Locale

@Composable
fun DashboardView(
    userProfile: UserProfile?,
    rates: Map<String, MarketRate>,
    transactions: List<CryptoTransaction>,
    onOpenTrade: (type: String) -> Unit,
    onViewAllTransactions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val usdtRate = rates["USDT"]?.priceGhs ?: 15.65
    val btcRate = rates["BTC"]?.priceGhs ?: 1045200.50
    val ethRate = rates["ETH"]?.priceGhs ?: 53890.00
    val solRate = rates["SOL"]?.priceGhs ?: 2980.00

    val fiat = userProfile?.balanceGhs ?: 14250.00
    val usdt = userProfile?.balanceUsdt ?: 480.50
    val btc = userProfile?.balanceBtc ?: 0.0245
    val eth = userProfile?.balanceEth ?: 0.12

    val totalGhsValue = fiat + (usdt * usdtRate) + (btc * btcRate) + (eth * ethRate)
    val totalUsdValue = if (usdtRate > 0) totalGhsValue / usdtRate else 0.0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Portfolio Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("portfolio_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(BrandGreenDark.copy(alpha = 0.25f), Color.Transparent),
                            radius = 450f
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "ESTIMATED NET WORTH",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "GH₵ ${String.format(Locale.US, "%,.2f", totalGhsValue)}",
                            color = TextWhite,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Text(
                        text = "≈ $${String.format(Locale.US, "%,.2f", totalUsdValue)} USD",
                        color = TextMuted,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Primary Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onOpenTrade("BUY") },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("buy_crypto_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Buy Crypto", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = { onOpenTrade("SELL") },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("sell_crypto_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sell for MoMo", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkBorder)
                                .clickable { onOpenTrade("SWAP") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = "Swap", tint = TextWhite)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Asset breakdown grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssetMiniCard(
                            label = "Fiat (GHS)",
                            value = "GH₵ ${String.format(Locale.US, "%,.0f", fiat)}",
                            color = TextWhite,
                            modifier = Modifier.weight(1f)
                        )
                        AssetMiniCard(
                            label = "USDT Tether",
                            value = "${String.format(Locale.US, "%.1f", usdt)} USDT",
                            color = BrandGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssetMiniCard(
                            label = "Bitcoin",
                            value = "${String.format(Locale.US, "%.4f", btc)} BTC",
                            color = AccentGold,
                            modifier = Modifier.weight(1f)
                        )
                        AssetMiniCard(
                            label = "Ethereum",
                            value = "${String.format(Locale.US, "%.3f", eth)} ETH",
                            color = Color(0xFF60A5FA),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Complete Payment Gateways Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Connected Payment Methods",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(BrandGreen, CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("All Gateways Active", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GatewayChip("MTN MoMo", AccentMoMo, "Instant", Modifier.weight(1f))
                    GatewayChip("Telecel Cash", AccentTelecel, "Instant", Modifier.weight(1f))
                    GatewayChip("AirtelTigo", Color(0xFF2563EB), "Instant", Modifier.weight(1f))
                    GatewayChip("Bank Transfer", Color(0xFF06B6D4), "Escrow", Modifier.weight(1f))
                }
            }
        }

        // Recent Orders Section
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "View All",
                    color = BrandGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onViewAllTransactions() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkCard, RoundedCornerShape(14.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No transactions yet. Start trading above!", color = TextMuted, fontSize = 13.sp)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    transactions.take(4).forEach { tx ->
                        TransactionRowItem(tx)
                    }
                }
            }
        }
    }
}

@Composable
private fun AssetMiniCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(DarkBg.copy(alpha = 0.8f))
            .border(1.dp, DarkBorder.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(text = label, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun GatewayChip(
    title: String,
    color: Color,
    speed: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(DarkBg)
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(text = speed, color = color, fontSize = 9.sp)
        }
    }
}

@Composable
fun TransactionRowItem(tx: CryptoTransaction) {
    val isBuy = tx.type == "BUY"
    val isSell = tx.type == "SELL"
    val typeColor = if (isBuy) BrandGreen else if (isSell) AccentGold else Color(0xFFA855F7)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(typeColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isBuy) Icons.Default.ArrowUpward else if (isSell) Icons.Default.ArrowDownward else Icons.Default.SwapHoriz,
                    contentDescription = tx.type,
                    tint = typeColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${tx.type} ${tx.asset}",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tx.reference,
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Text(
                    text = tx.gateway,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${if (isBuy) "+" else if (isSell) "-" else ""}${tx.amountCrypto} ${tx.asset.split(" ")[0]}",
                color = typeColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "GH₵ ${String.format(Locale.US, "%,.2f", tx.amountFiat)}",
                color = TextMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
