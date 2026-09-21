package com.example.mesh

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.ui.theme.MeshCyanPrimary
import com.example.ui.theme.MeshDarkBorder
import com.example.ui.theme.MeshEmeraldRelay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RelayPacketsView(
    uiState: MeshUiState,
    onRecipientChange: (String) -> Unit,
    onPayloadChange: (String) -> Unit,
    onSendPacket: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
            .padding(14.dp)
            .testTag("relay_packets_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Zero-Internet Radio Terminal Header
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0F172A),
                border = androidx.compose.foundation.BorderStroke(1.dp, MeshCyanPrimary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "RETICULUM & LORA RELAY TERMINAL",
                                color = MeshCyanPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "End-to-End Encrypted Hop-by-Hop Packet Dispatch",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.CellTower,
                            contentDescription = "Radio",
                            tint = MeshCyanPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Outbound Packet Composer
                    Text(
                        text = "DESTINATION HOP TARGET",
                        color = Color(0xFF64748B),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    // Recipient Node Selector Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val targets = listOf("node-bravo-relay", "node-charlie-dns", "node-foxtrot-edge", "node-delta-ipfs")
                        for (target in targets) {
                            val isSel = uiState.outboundMessageRecipient == target
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) Color(0xFF1E293B) else Color(0xFF070B12))
                                    .border(1.dp, if (isSel) MeshCyanPrimary else Color(0xFF334155), RoundedCornerShape(6.dp))
                                    .clickable { onRecipientChange(target) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = target.replace("node-", "").replace("-", " "),
                                    color = if (isSel) MeshCyanPrimary else Color(0xFF94A3B8),
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.outboundMessagePayload,
                            onValueChange = onPayloadChange,
                            placeholder = { Text("Broadcast payload / encrypted text...", fontSize = 11.sp, color = Color(0xFF64748B)) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("packet_payload_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MeshCyanPrimary,
                                unfocusedBorderColor = Color(0xFF334155),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )

                        ElevatedButton(
                            onClick = onSendPacket,
                            enabled = !uiState.isTransmittingPacket && uiState.outboundMessagePayload.isNotBlank(),
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = MeshCyanPrimary,
                                contentColor = Color(0xFF070B12),
                                disabledContainerColor = Color(0xFF1E293B),
                                disabledContentColor = Color(0xFF475569)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("send_packet_btn")
                        ) {
                            if (uiState.isTransmittingPacket) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Color(0xFF070B12))
                            } else {
                                Icon(imageVector = Icons.Default.Send, contentDescription = "Transmit", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Send", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Section Title: Packet Traffic Stream
        item {
            Text(
                text = "LIVE RELAY PACKET TRACE STREAM (${uiState.relayPackets.size})",
                color = Color(0xFFCBD5E1),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }

        items(uiState.relayPackets) { pkt ->
            PacketRow(packet = pkt)
        }
    }
}

@Composable
fun PacketRow(packet: RelayPacket) {
    val timeStr = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(packet.timestamp))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0F172A),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(MeshEmeraldRelay, CircleShape)
                    )
                    Text(
                        text = packet.packetId,
                        color = MeshCyanPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Encrypted",
                        tint = MeshCyanPrimary,
                        modifier = Modifier.size(11.dp)
                    )
                }

                Text(
                    text = "${packet.rssi} dBm • SNR +${packet.snr}dB • $timeStr",
                    color = Color(0xFF64748B),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Hop path traceroute visualization
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF070B12), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hop Path: " + packet.hopPath.joinToString(" ➔ "),
                    color = MeshEmeraldRelay,
                    fontSize = 9.5.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = packet.payload,
                color = Color(0xFFCBD5E1),
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}
