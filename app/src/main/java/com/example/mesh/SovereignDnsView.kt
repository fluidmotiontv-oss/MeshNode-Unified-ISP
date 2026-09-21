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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.ui.theme.MeshCyanPrimary
import com.example.ui.theme.MeshDarkBorder
import com.example.ui.theme.MeshEmeraldRelay

@Composable
fun SovereignDnsView(
    uiState: MeshUiState,
    onQueryChange: (String) -> Unit,
    onExecuteQuery: () -> Unit,
    onPublishRecord: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPublishDialog by remember { mutableStateOf(false) }
    var newDomain by remember { mutableStateOf("") }
    var newTarget by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf("AAAA") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
            .padding(14.dp)
            .testTag("sovereign_dns_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Root Zone Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0F172A),
                border = androidx.compose.foundation.BorderStroke(1.dp, MeshDarkBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SOVEREIGN DNS & HANDSHAKE ROOT",
                                color = MeshCyanPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Decentralized P2P Root Zone (.mesh / .hns / .sovereign)",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }

                        ElevatedButton(
                            onClick = { showPublishDialog = !showPublishDialog },
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = Color(0xFF1E293B),
                                contentColor = MeshCyanPrimary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("publish_dns_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Publish", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (showPublishDialog) "Cancel" else "Publish", fontSize = 11.sp)
                        }
                    }

                    // Query Diagnostic Box
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.dnsQueryInput,
                            onValueChange = onQueryChange,
                            placeholder = { Text("Enter domain (e.g. core.sovereign)", fontSize = 11.sp, color = Color(0xFF64748B)) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dns_query_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MeshCyanPrimary,
                                unfocusedBorderColor = Color(0xFF334155),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        ElevatedButton(
                            onClick = onExecuteQuery,
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = MeshCyanPrimary,
                                contentColor = Color(0xFF070B12)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("resolve_dns_btn")
                        ) {
                            if (uiState.isDnsQuerying) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Color(0xFF070B12))
                            } else {
                                Icon(imageVector = Icons.Default.Search, contentDescription = "Resolve", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Resolve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Query Result Card
                    uiState.dnsQueryResult?.let { res ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF070B12),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MeshEmeraldRelay.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Resolved", tint = MeshEmeraldRelay, modifier = Modifier.size(14.dp))
                                        Text(text = res.domain, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(text = res.recordType, color = MeshCyanPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(text = "TTL ${res.ttl}s", color = Color(0xFF94A3B8), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Target: ${res.target}",
                                    color = MeshEmeraldRelay,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Authoritative DNSSEC Root Validated • P2P DHT proof verified",
                                    color = Color(0xFF64748B),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Publish Record Card (collapsible)
        if (showPublishDialog) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E293B),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MeshCyanPrimary)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "PUBLISH DECENTRALIZED MESH RECORD",
                            color = MeshCyanPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newDomain,
                            onValueChange = { newDomain = it },
                            placeholder = { Text("Domain (e.g. mynode.mesh or docs.hns)", fontSize = 11.sp, color = Color(0xFF64748B)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MeshCyanPrimary,
                                unfocusedBorderColor = Color(0xFF475569),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = newTarget,
                            onValueChange = { newTarget = it },
                            placeholder = { Text("Target IPv6 / IPFS CID / A record", fontSize = 11.sp, color = Color(0xFF64748B)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MeshCyanPrimary,
                                unfocusedBorderColor = Color(0xFF475569),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        ElevatedButton(
                            onClick = {
                                onPublishRecord(newDomain, newType, newTarget)
                                newDomain = ""
                                newTarget = ""
                                showPublishDialog = false
                            },
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = MeshCyanPrimary,
                                contentColor = Color(0xFF070B12)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Broadcast Record to Mesh DHT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Section: Active Sovereign Zone Records
        item {
            Text(
                text = "COMMUNITY ZONE RECORDS (${uiState.dnsRecords.size})",
                color = Color(0xFFCBD5E1),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }

        items(uiState.dnsRecords) { record ->
            DnsRecordItem(record = record)
        }
    }
}

@Composable
fun DnsRecordItem(record: DnsRecord) {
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
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1E293B))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = record.recordType,
                        color = MeshCyanPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Column {
                    Text(
                        text = record.domain,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = record.target,
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "DNSSEC",
                        tint = MeshEmeraldRelay,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = if (record.isAuthoritative) "AUTH ROOT" else "PEER CACHED",
                        color = if (record.isAuthoritative) MeshEmeraldRelay else Color(0xFF94A3B8),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "TTL ${record.ttl}s",
                    color = Color(0xFF64748B),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
