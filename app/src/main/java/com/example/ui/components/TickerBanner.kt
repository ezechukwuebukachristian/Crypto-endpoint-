package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MarketRate
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import java.util.Locale

@Composable
fun TickerBanner(
    rates: Map<String, MarketRate>,
    lastUpdated: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF030712))
            .padding(vertical = 6.dp, horizontal = 12.dp)
            .testTag("ticker_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Live indicator
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(alphaAnim)
                        .background(BrandGreen, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "LIVE RATES (GHS):",
                    color = BrandGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // USDT
            rates["USDT"]?.let { usdt ->
                RateTickerItem(
                    label = "USDT/GHS",
                    price = "GH₵ ${String.format(Locale.US, "%.2f", usdt.priceGhs)}",
                    change = "+${usdt.change24h}%",
                    isPositive = true
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // BTC
            rates["BTC"]?.let { btc ->
                RateTickerItem(
                    label = "BTC/GHS",
                    price = "GH₵ ${String.format(Locale.US, "%,.0f", btc.priceGhs)}",
                    change = "${if (btc.change24h >= 0) "+" else ""}${btc.change24h}%",
                    isPositive = btc.change24h >= 0
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // ETH
            rates["ETH"]?.let { eth ->
                RateTickerItem(
                    label = "ETH/GHS",
                    price = "GH₵ ${String.format(Locale.US, "%,.0f", eth.priceGhs)}",
                    change = "${if (eth.change24h >= 0) "+" else ""}${eth.change24h}%",
                    isPositive = eth.change24h >= 0
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // SOL
            rates["SOL"]?.let { sol ->
                RateTickerItem(
                    label = "SOL/GHS",
                    price = "GH₵ ${String.format(Locale.US, "%,.0f", sol.priceGhs)}",
                    change = "${if (sol.change24h >= 0) "+" else ""}${sol.change24h}%",
                    isPositive = sol.change24h >= 0
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            Text(
                text = "Auto-Sync | $lastUpdated",
                color = TextMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun RateTickerItem(
    label: String,
    price: String,
    change: String,
    isPositive: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Text(
            text = "$label: ",
            color = TextMuted,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = price,
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = change,
            color = if (isPositive) BrandGreen else Color(0xFFF43F5E),
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}
