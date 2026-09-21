package com.example.mesh

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MeshAmberTransit
import com.example.ui.theme.MeshCyanPrimary
import com.example.ui.theme.MeshDarkBorder
import com.example.ui.theme.MeshDarkSurface
import com.example.ui.theme.MeshEmeraldRelay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransitBillingView(
    uiState: MeshUiState,
    onRateChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val account = uiState.transitAccount

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
            .padding(14.dp)
            .testTag("transit_billing_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Wallet & Accounting Overview Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0F172A),
                border = androidx.compose.foundation.BorderStroke(1.dp, MeshAmberTransit.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "COOPERATIVE BANDWIDTH TRANSIT",
                                color = MeshAmberTransit,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Althea-style Pay-Per-Forwarding Node Ledger",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Wallet",
                            tint = MeshAmberTransit,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Balance Display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "NODE TRANSIT BALANCE",
                                color = Color(0xFF64748B),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${account.balanceCredits.format(2)} MESH-CR",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Text(
                            text = account.walletAddress,
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier
                                .background(Color(0xFF070B12), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Cumulative Stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            label = "FORWARDED",
                            value = "${(account.totalForwardedMb / 1024.0).format(2)} GB",
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = "EARNED",
                            value = "+${account.revenueEarned.format(2)} CR",
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = "SPENT UPLINK",
                            value = "-${account.transitSpent.format(2)} CR",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Forwarding Rate Configurator
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0D1424),
                border = androidx.compose.foundation.BorderStroke(1.dp, MeshDarkBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TRANSIT PRICING PER MEGABYTE",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${account.forwardingRatePerMb.format(3)} CR / MB",
                            color = MeshCyanPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Dynamic pricing advertised in Babel route announcements across neighboring hops",
                        color = Color(0xFF64748B),
                        fontSize = 10.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = account.forwardingRatePerMb.toFloat(),
                        onValueChange = { onRateChange(it.toDouble()) },
                        valueRange = 0.01f..0.20f,
                        colors = SliderDefaults.colors(
                            thumbColor = MeshCyanPrimary,
                            activeTrackColor = MeshCyanPrimary,
                            inactiveTrackColor = Color(0xFF1E293B)
                        ),
                        modifier = Modifier.testTag("transit_rate_slider")
                    )
                }
            }
        }

        // Live Ingress / Egress Telemetry Gauge
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0D1424),
                border = androidx.compose.foundation.BorderStroke(1.dp, MeshDarkBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BandwidthGauge(
                        label = "INGRESS (DOWN)",
                        rateKbps = uiState.localNode.rxRateKbps,
                        isDownload = true
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(50.dp)
                            .background(Color(0xFF1E293B))
                    )
                    BandwidthGauge(
                        label = "EGRESS (UP)",
                        rateKbps = uiState.localNode.txRateKbps,
                        isDownload = false
                    )
                }
            }
        }

        // Micro-settlement Ledger Transactions
        item {
            Text(
                text = "RECENT TRANSIT SETTLEMENTS (${account.transactions.size})",
                color = Color(0xFFCBD5E1),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }

        items(account.transactions) { tx ->
            TransactionRow(tx = tx)
        }
    }
}

@Composable
fun BandwidthGauge(
    label: String,
    rateKbps: Double,
    isDownload: Boolean
) {
    val mbps = rateKbps / 1000.0
    val color = if (isDownload) MeshEmeraldRelay else MeshCyanPrimary
    val icon = if (isDownload) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            Text(text = label, color = Color(0xFF64748B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${mbps.format(2)} Mb/s",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun TransactionRow(tx: TransitTransaction) {
    val timeStr = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(tx.timestamp))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0F172A),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF1E293B))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (tx.isEarning) Color(0x2210B981) else Color(0x22F59E0B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (tx.isEarning) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = null,
                        tint = if (tx.isEarning) MeshEmeraldRelay else MeshAmberTransit,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column {
                    Text(
                        text = tx.memo,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Peer: ${tx.peerNode} • ${tx.megabytes.format(1)} MB • $timeStr",
                        color = Color(0xFF64748B),
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Text(
                text = "${if (tx.isEarning) "+" else "-"}${tx.amount.format(2)} CR",
                color = if (tx.isEarning) MeshEmeraldRelay else MeshAmberTransit,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

private fun Double.format(decimals: Int): String = String.format(Locale.US, "%.${decimals}f", this)
