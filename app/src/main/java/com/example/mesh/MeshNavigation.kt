package com.example.mesh

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MeshCyanPrimary
import com.example.ui.theme.MeshDarkBorder
import com.example.ui.theme.MeshDarkSurface
import com.example.ui.theme.MeshEmeraldRelay
import com.example.ui.theme.MeshRoseAlert

@Composable
fun MeshTopBar(
    uiState: MeshUiState,
    onToggleService: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth().testTag("mesh_top_bar"),
        color = Color(0xFF0B1120),
        tonalElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, MeshDarkBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Node Brand & Status
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, MeshCyanPrimary.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Router,
                            contentDescription = "Node Icon",
                            tint = MeshCyanPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "SOVEREIGN MESH NODE",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            // Status Pill
                            val statusColor by animateColorAsState(
                                if (uiState.nodeServiceRunning) MeshEmeraldRelay else MeshRoseAlert,
                                label = "statusColor"
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(statusColor.copy(alpha = 0.15f))
                                    .border(0.5.dp, statusColor, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .background(statusColor, CircleShape)
                                )
                                Text(
                                    text = if (uiState.nodeServiceRunning) "ACTIVE" else "HALTED",
                                    color = statusColor,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = "${uiState.localNode.asn} • ${uiState.localNode.meshIpv6}",
                            color = Color(0xFF64748B),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Power Toggle
                IconButton(
                    onClick = onToggleService,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (uiState.nodeServiceRunning) Color(0x2210B981) else Color(0x22F43F5E)
                        )
                        .border(
                            1.dp,
                            if (uiState.nodeServiceRunning) MeshEmeraldRelay else MeshRoseAlert,
                            CircleShape
                        )
                        .testTag("node_power_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Toggle Mesh Service",
                        tint = if (uiState.nodeServiceRunning) MeshEmeraldRelay else MeshRoseAlert,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Quick live telemetry ribbon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "▲ TX: ${(uiState.localNode.txRateKbps / 1000.0).format(1)} Mb/s",
                        color = MeshCyanPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "▼ RX: ${(uiState.localNode.rxRateKbps / 1000.0).format(1)} Mb/s",
                        color = MeshEmeraldRelay,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "ETX: ${uiState.localNode.etx}",
                        color = Color(0xFFCBD5E1),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Text(
                    text = "${uiState.transitAccount.balanceCredits.format(2)} MESH-CR",
                    color = Color(0xFFF59E0B),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun MeshTabBar(
    selectedTab: SovereignAppTab,
    onSelectTab: (SovereignAppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Surface(
        modifier = modifier.fillMaxWidth().testTag("mesh_tab_bar"),
        color = Color(0xFF070B12),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF1E293B))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SovereignTabItem(
                tab = SovereignAppTab.TOPOLOGY_3D,
                icon = Icons.Default.Layers,
                isSelected = selectedTab == SovereignAppTab.TOPOLOGY_3D,
                onClick = { onSelectTab(SovereignAppTab.TOPOLOGY_3D) }
            )
            SovereignTabItem(
                tab = SovereignAppTab.ROUTING_PEERS,
                icon = Icons.Default.Router,
                isSelected = selectedTab == SovereignAppTab.ROUTING_PEERS,
                onClick = { onSelectTab(SovereignAppTab.ROUTING_PEERS) }
            )
            SovereignTabItem(
                tab = SovereignAppTab.SOVEREIGN_DNS,
                icon = Icons.Default.Dns,
                isSelected = selectedTab == SovereignAppTab.SOVEREIGN_DNS,
                onClick = { onSelectTab(SovereignAppTab.SOVEREIGN_DNS) }
            )
            SovereignTabItem(
                tab = SovereignAppTab.TRANSIT_BILLING,
                icon = Icons.Default.Speed,
                isSelected = selectedTab == SovereignAppTab.TRANSIT_BILLING,
                onClick = { onSelectTab(SovereignAppTab.TRANSIT_BILLING) }
            )
            SovereignTabItem(
                tab = SovereignAppTab.IPFS_STORAGE,
                icon = Icons.Default.FolderSpecial,
                isSelected = selectedTab == SovereignAppTab.IPFS_STORAGE,
                onClick = { onSelectTab(SovereignAppTab.IPFS_STORAGE) }
            )
            SovereignTabItem(
                tab = SovereignAppTab.RELAY_PACKETS,
                icon = Icons.Default.ChatBubbleOutline,
                isSelected = selectedTab == SovereignAppTab.RELAY_PACKETS,
                onClick = { onSelectTab(SovereignAppTab.RELAY_PACKETS) }
            )
        }
    }
}

@Composable
fun SovereignTabItem(
    tab: SovereignAppTab,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) Color(0xFF1E293B) else Color.Transparent
    val borderColor = if (isSelected) MeshCyanPrimary else Color.Transparent
    val contentColor = if (isSelected) MeshCyanPrimary else Color(0xFF94A3B8)

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag("tab_${tab.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = tab.title,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = tab.title,
            color = if (isSelected) Color.White else contentColor,
            fontSize = 11.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

private fun Double.format(decimals: Int): String = String.format(java.util.Locale.US, "%.${decimals}f", this)
