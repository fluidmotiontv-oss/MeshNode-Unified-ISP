package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.mesh.IpfsStorageView
import com.example.mesh.MeshTabBar
import com.example.mesh.MeshTopBar
import com.example.mesh.MeshViewModel
import com.example.mesh.RelayPacketsView
import com.example.mesh.RoutingPeersView
import com.example.mesh.SovereignAppTab
import com.example.mesh.SovereignDnsView
import com.example.mesh.TransitBillingView
import com.example.mesh.WebGlTopologyView
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MeshViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                SovereignMeshApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SovereignMeshApp(viewModel: MeshViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            MeshTopBar(
                uiState = uiState,
                onToggleService = { viewModel.toggleNodeService() }
            )
        },
        bottomBar = {
            MeshTabBar(
                selectedTab = uiState.currentTab,
                onSelectTab = { viewModel.selectTab(it) }
            )
        },
        containerColor = Color(0xFF070B12)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF070B12))
        ) {
            when (uiState.currentTab) {
                SovereignAppTab.TOPOLOGY_3D -> {
                    WebGlTopologyView(
                        uiState = uiState,
                        onSelectNode = { viewModel.selectNode(it) },
                        onSwitchLayout = { viewModel.setLayoutMode(it) }
                    )
                }
                SovereignAppTab.ROUTING_PEERS -> {
                    RoutingPeersView(
                        uiState = uiState,
                        onSelectNode = {
                            viewModel.selectNode(it)
                            viewModel.selectTab(SovereignAppTab.TOPOLOGY_3D)
                        }
                    )
                }
                SovereignAppTab.SOVEREIGN_DNS -> {
                    SovereignDnsView(
                        uiState = uiState,
                        onQueryChange = { viewModel.setDnsQueryInput(it) },
                        onExecuteQuery = { viewModel.executeDnsQuery() },
                        onPublishRecord = { domain, type, target ->
                            viewModel.publishDnsRecord(domain, type, target)
                        }
                    )
                }
                SovereignAppTab.TRANSIT_BILLING -> {
                    TransitBillingView(
                        uiState = uiState,
                        onRateChange = { viewModel.setTransitRate(it) }
                    )
                }
                SovereignAppTab.IPFS_STORAGE -> {
                    IpfsStorageView(
                        uiState = uiState,
                        onPinContent = { name, desc, mime ->
                            viewModel.pinNewIpfsContent(name, desc, mime)
                        }
                    )
                }
                SovereignAppTab.RELAY_PACKETS -> {
                    RelayPacketsView(
                        uiState = uiState,
                        onRecipientChange = { viewModel.setOutboundRecipient(it) },
                        onPayloadChange = { viewModel.setOutboundPayload(it) },
                        onSendPacket = { viewModel.sendRelayPacket() }
                    )
                }
            }
        }
    }
}

