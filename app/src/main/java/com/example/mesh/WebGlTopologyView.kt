package com.example.mesh

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.MeshCyanPrimary
import com.example.ui.theme.MeshDarkBorder
import com.example.ui.theme.MeshDarkSurface
import com.example.ui.theme.MeshEmeraldRelay

class WebAppInterface(private val onNodeClick: (String) -> Unit) {
    @JavascriptInterface
    fun onNodeSelected(nodeId: String) {
        Handler(Looper.getMainLooper()).post {
            onNodeClick(nodeId)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebGlTopologyView(
    uiState: MeshUiState,
    onSelectNode: (String) -> Unit,
    onSwitchLayout: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    val selectedNode = uiState.allNodes.firstOrNull { it.id == uiState.selectedNodeId } ?: uiState.localNode
    var showInspector by remember { mutableStateOf(true) }
    var renderEngine by remember { mutableStateOf("native") } // "native" (WebGLViewer Canvas) or "webgl" (WebView)
    var trafficBurstTime by remember { mutableStateOf(0L) }

    // Sync node selection to WebGL
    LaunchedEffect(uiState.selectedNodeId) {
        webViewRef?.evaluateJavascript("window.selectMeshNode && window.selectMeshNode('${uiState.selectedNodeId}')", null)
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF070B12))) {
        // Render Foundation: Native 3D WebGLViewer or Hardware-Accelerated WebGL WebView
        if (renderEngine == "native") {
            WebGLViewer(
                nodes = uiState.allNodes,
                links = uiState.links,
                selectedNodeId = uiState.selectedNodeId,
                onNodeSelected = { id ->
                    onSelectNode(id)
                    showInspector = true
                },
                layoutMode = uiState.current3DLayout,
                trafficBurstTimestamp = trafficBurstTime,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("webgl_canvas_webview"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            allowFileAccess = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            cacheMode = WebSettings.LOAD_NO_CACHE
                        }
                        setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                view?.evaluateJavascript("window.selectMeshNode && window.selectMeshNode('${uiState.selectedNodeId}')", null)
                            }
                        }
                        addJavascriptInterface(WebAppInterface { id ->
                            onSelectNode(id)
                            showInspector = true
                        }, "AndroidBridge")
                        loadUrl("file:///android_asset/webgl_mesh_viewer.html")
                        webViewRef = this
                    }
                },
                update = { webView ->
                    webViewRef = webView
                }
            )
        }

        // Top 3D Control Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Layout mode selector chips
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xCC0F172A))
                        .border(1.dp, MeshDarkBorder, RoundedCornerShape(20.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LayoutChip(
                        label = "Constellation",
                        isSelected = uiState.current3DLayout == "constellation",
                        onClick = {
                            onSwitchLayout("constellation")
                            webViewRef?.evaluateJavascript("window.setMeshLayout && window.setMeshLayout('constellation')", null)
                        }
                    )
                    LayoutChip(
                        label = "Geodesic",
                        isSelected = uiState.current3DLayout == "geodesic",
                        onClick = {
                            onSwitchLayout("geodesic")
                            webViewRef?.evaluateJavascript("window.setMeshLayout && window.setMeshLayout('geodesic')", null)
                        }
                    )
                    LayoutChip(
                        label = "Ring",
                        isSelected = uiState.current3DLayout == "ring",
                        onClick = {
                            onSwitchLayout("ring")
                            webViewRef?.evaluateJavascript("window.setMeshLayout && window.setMeshLayout('ring')", null)
                        }
                    )
                }

                // Burst Traffic Action Button
                ElevatedButton(
                    onClick = {
                        trafficBurstTime = System.currentTimeMillis()
                        webViewRef?.evaluateJavascript("window.triggerTrafficBurst && window.triggerTrafficBurst()", null)
                    },
                    modifier = Modifier.testTag("burst_traffic_button"),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = Color(0xDD0F172A),
                        contentColor = MeshCyanPrimary
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Inject Traffic",
                        modifier = Modifier.size(16.dp),
                        tint = MeshCyanPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Burst Packets", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Engine Mode Switcher Bar (Native 3D Canvas vs WebGL WebView)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xBB0A0F1D))
                    .border(0.5.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .align(Alignment.Start),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (renderEngine == "native") Color(0xFF1E293B) else Color.Transparent)
                        .clickable { renderEngine = "native" }
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "OpenGL ES 3D Shaders",
                        fontSize = 10.sp,
                        fontWeight = if (renderEngine == "native") FontWeight.Bold else FontWeight.Normal,
                        color = if (renderEngine == "native") MeshCyanPrimary else Color(0xFF94A3B8)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (renderEngine == "webgl") Color(0xFF1E293B) else Color.Transparent)
                        .clickable { renderEngine = "webgl" }
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "WebGL Shader View",
                        fontSize = 10.sp,
                        fontWeight = if (renderEngine == "webgl") FontWeight.Bold else FontWeight.Normal,
                        color = if (renderEngine == "webgl") MeshCyanPrimary else Color(0xFF94A3B8)
                    )
                }
            }
        }

        // Bottom Selected Node Inspector Card
        AnimatedVisibility(
            visible = showInspector,
            enter = fadeIn() + slideInVertically { it / 2 },
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("node_inspector_card"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xF20F172A),
                tonalElevation = 6.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, MeshCyanPrimary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(
                                        Color(android.graphics.Color.parseColor(selectedNode.role.colorHex)),
                                        CircleShape
                                    )
                            )
                            Column {
                                Text(
                                    text = selectedNode.name,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${selectedNode.asn} • ${selectedNode.role.label}",
                                    color = Color(android.graphics.Color.parseColor(selectedNode.role.colorHex)),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        IconButton(
                            onClick = { showInspector = false },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Inspector",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mesh IPv6 address banner
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF070B12),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = "Mesh IPv6",
                                tint = MeshCyanPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = selectedNode.meshIpv6,
                                color = MeshCyanPrimary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Metric Badges Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricBadge(
                            label = "ETX METRIC",
                            value = "${selectedNode.etx}",
                            sub = "Expected Tx Count",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBadge(
                            label = "LATENCY",
                            value = "${selectedNode.latencyMs} ms",
                            sub = "Hop RTT",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBadge(
                            label = "LINK SNR",
                            value = "+${selectedNode.snrDb} dB",
                            sub = "Signal Quality",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBadge(
                            label = "IPFS PINS",
                            value = "${selectedNode.pinnedCount}",
                            sub = "Cached CIDs",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LayoutChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) MeshCyanPrimary else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color(0xFF070B12) else Color(0xFFCBD5E1)
        )
    }
}

@Composable
fun MetricBadge(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF070B12),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(
                text = label,
                color = Color(0xFF64748B),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = value,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = sub,
                color = Color(0xFF94A3B8),
                fontSize = 8.sp,
                maxLines = 1
            )
        }
    }
}
