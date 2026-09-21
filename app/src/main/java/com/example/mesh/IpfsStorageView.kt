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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MeshAmberTransit
import com.example.ui.theme.MeshCyanPrimary
import com.example.ui.theme.MeshDarkBorder
import com.example.ui.theme.MeshEmeraldRelay

@Composable
fun IpfsStorageView(
    uiState: MeshUiState,
    onPinContent: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }
    var newMime by remember { mutableStateOf("application/octet-stream") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
            .padding(14.dp)
            .testTag("ipfs_storage_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // IPFS Node Status Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0F172A),
                border = androidx.compose.foundation.BorderStroke(1.dp, MeshAmberTransit.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "IPFS NODE & COMMUNITY CDN",
                                color = MeshAmberTransit,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Decentralized P2P Content Addressing & Offline Caching",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }

                        ElevatedButton(
                            onClick = { showPinDialog = !showPinDialog },
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = Color(0xFF1E293B),
                                contentColor = MeshAmberTransit
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("pin_new_content_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (showPinDialog) "Close" else "Pin Asset", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(label = "PINNED ITEMS", value = "${uiState.ipfsItems.size}", modifier = Modifier.weight(1f))
                        StatCard(label = "CACHED SIZE", value = "2.71 GB", modifier = Modifier.weight(1f))
                        StatCard(label = "SWARM PEERS", value = "18 nodes", modifier = Modifier.weight(1f))
                        StatCard(label = "DHT SYNC", value = "100%", modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Pin Content Card Dialog
        if (showPinDialog) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E293B),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MeshAmberTransit)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "PIN NEW DWEB ASSET TO MESH SWARM",
                            color = MeshAmberTransit,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            placeholder = { Text("Asset Title (e.g. Local Community Emergency Map)", fontSize = 11.sp, color = Color(0xFF64748B)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MeshAmberTransit,
                                unfocusedBorderColor = Color(0xFF475569),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = newDesc,
                            onValueChange = { newDesc = it },
                            placeholder = { Text("Description & metadata tags", fontSize = 11.sp, color = Color(0xFF64748B)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MeshAmberTransit,
                                unfocusedBorderColor = Color(0xFF475569),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        ElevatedButton(
                            onClick = {
                                onPinContent(newName, newDesc, newMime)
                                newName = ""
                                newDesc = ""
                                showPinDialog = false
                            },
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = MeshAmberTransit,
                                contentColor = Color(0xFF070B12)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Distribute & Pin Across Sovereign Swarm", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Section Title: Pinned CIDs
        item {
            Text(
                text = "COMMUNITY PINNED ASSETS (${uiState.ipfsItems.size})",
                color = Color(0xFFCBD5E1),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }

        items(uiState.ipfsItems) { item ->
            IpfsItemRow(item = item)
        }
    }
}

@Composable
fun IpfsItemRow(item: IpfsContent) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0F172A),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pinned",
                        tint = MeshAmberTransit,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = item.name,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = item.sizeFormatted,
                    color = MeshCyanPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.description,
                color = Color(0xFF94A3B8),
                fontSize = 10.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // CID & Replicas bar
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFF070B12),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CID: ${item.cid}",
                        color = Color(0xFF64748B),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${item.replicasAcrossMesh} Swarm Replicas",
                        color = MeshEmeraldRelay,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
