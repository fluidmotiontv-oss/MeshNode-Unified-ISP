package com.example.mesh

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class MeshUiState(
    val currentTab: SovereignAppTab = SovereignAppTab.TOPOLOGY_3D,
    val localNode: MeshNode,
    val allNodes: List<MeshNode>,
    val links: List<MeshLink>,
    val selectedNodeId: String = "node-alpha-gw",
    val dnsRecords: List<DnsRecord>,
    val dnsQueryInput: String = "gateway.mesh",
    val dnsQueryResult: DnsRecord? = null,
    val isDnsQuerying: Boolean = false,
    val ipfsItems: List<IpfsContent>,
    val transitAccount: TransitAccount,
    val relayPackets: List<RelayPacket>,
    val outboundMessageRecipient: String = "node-bravo-relay",
    val outboundMessagePayload: String = "",
    val isTransmittingPacket: Boolean = false,
    val current3DLayout: String = "constellation",
    val nodeServiceRunning: Boolean = true
)

class MeshViewModel : ViewModel() {

    private val initialNodes = listOf(
        MeshNode(
            id = "node-alpha-gw",
            name = "Alpha Core Gateway",
            asn = "AS64512",
            meshIpv6 = "fc00:7a91:e001::1/64",
            role = NodeRole.GATEWAY_UPLINK,
            position = Vector3D(0f, 0f, 0f),
            status = "ONLINE",
            txRateKbps = 3450.0,
            rxRateKbps = 7820.0,
            batteryPercent = 100,
            etx = 1.02,
            latencyMs = 4,
            snrDb = 34.2,
            peers = listOf("node-bravo-relay", "node-charlie-dns", "node-echo-router"),
            pinnedCount = 28,
            isLocalHostNode = true
        ),
        MeshNode(
            id = "node-bravo-relay",
            name = "Community Relay Bravo",
            asn = "AS64512-SUB1",
            meshIpv6 = "fc00:7a91:e002::4/64",
            role = NodeRole.COMMUNITY_RELAY,
            position = Vector3D(120f, 30f, 60f),
            status = "ONLINE",
            txRateKbps = 1840.0,
            rxRateKbps = 2190.0,
            batteryPercent = 89,
            etx = 1.12,
            latencyMs = 18,
            snrDb = 27.5,
            peers = listOf("node-alpha-gw", "node-delta-ipfs", "node-echo-router"),
            pinnedCount = 12
        ),
        MeshNode(
            id = "node-charlie-dns",
            name = "Sovereign Root DNS",
            asn = "AS64512-DNS",
            meshIpv6 = "fc00:7a91:e003::8/64",
            role = NodeRole.SOVEREIGN_DNS,
            position = Vector3D(-90f, 80f, -40f),
            status = "ONLINE",
            txRateKbps = 920.0,
            rxRateKbps = 1450.0,
            batteryPercent = 95,
            etx = 1.06,
            latencyMs = 12,
            snrDb = 31.0,
            peers = listOf("node-alpha-gw", "node-foxtrot-edge"),
            pinnedCount = 6
        ),
        MeshNode(
            id = "node-delta-ipfs",
            name = "IPFS Cluster Storage",
            asn = "AS64512-IPFS",
            meshIpv6 = "fc00:7a91:e004::12/64",
            role = NodeRole.IPFS_STORAGE,
            position = Vector3D(60f, -95f, -70f),
            status = "ONLINE",
            txRateKbps = 4120.0,
            rxRateKbps = 3680.0,
            batteryPercent = 82,
            etx = 1.15,
            latencyMs = 24,
            snrDb = 25.4,
            peers = listOf("node-bravo-relay", "node-echo-router", "node-foxtrot-edge"),
            pinnedCount = 42
        ),
        MeshNode(
            id = "node-echo-router",
            name = "Autonomous ASN Peer",
            asn = "AS64513",
            meshIpv6 = "fc00:7a91:e005::2/64",
            role = NodeRole.CORE_ROUTER,
            position = Vector3D(-110f, -40f, 90f),
            status = "ONLINE",
            txRateKbps = 2890.0,
            rxRateKbps = 2940.0,
            batteryPercent = 91,
            etx = 1.08,
            latencyMs = 14,
            snrDb = 30.2,
            peers = listOf("node-alpha-gw", "node-bravo-relay", "node-delta-ipfs"),
            pinnedCount = 19
        ),
        MeshNode(
            id = "node-foxtrot-edge",
            name = "Edge Mobile Client",
            asn = "AS64512-CLI",
            meshIpv6 = "fc00:7a91:e006::9/64",
            role = NodeRole.EDGE_CLIENT,
            position = Vector3D(40f, 90f, -100f),
            status = "ONLINE",
            txRateKbps = 640.0,
            rxRateKbps = 1120.0,
            batteryPercent = 67,
            etx = 1.28,
            latencyMs = 38,
            snrDb = 21.8,
            peers = listOf("node-charlie-dns", "node-delta-ipfs"),
            pinnedCount = 4
        )
    )

    private val initialLinks = listOf(
        MeshLink("link-1", "node-alpha-gw", "node-bravo-relay", "Babel/802.11s", 0.95f, 54.0, 0.2),
        MeshLink("link-2", "node-alpha-gw", "node-charlie-dns", "WireGuard UDP", 0.98f, 100.0, 0.0),
        MeshLink("link-3", "node-alpha-gw", "node-echo-router", "BGP Peering", 0.92f, 85.0, 0.4),
        MeshLink("link-4", "node-bravo-relay", "node-delta-ipfs", "CJDNS IPv6", 0.88f, 42.0, 0.8),
        MeshLink("link-5", "node-charlie-dns", "node-foxtrot-edge", "Reticulum/LoRa", 0.85f, 12.0, 1.2),
        MeshLink("link-6", "node-echo-router", "node-delta-ipfs", "Babel/802.11s", 0.79f, 36.0, 1.5),
        MeshLink("link-7", "node-echo-router", "node-bravo-relay", "WireGuard UDP", 0.91f, 62.0, 0.3),
        MeshLink("link-8", "node-delta-ipfs", "node-foxtrot-edge", "Reticulum/LoRa", 0.82f, 15.0, 1.1)
    )

    private val initialDnsRecords = listOf(
        DnsRecord("dns-1", "gateway.mesh", "AAAA", "fc00:7a91:e001::1", 300, true, true),
        DnsRecord("dns-2", "core.sovereign", "AAAA", "fc00:7a91:e005::2", 300, true, true),
        DnsRecord("dns-3", "dns.hns", "A", "10.64.0.1", 600, true, true),
        DnsRecord("dns-4", "wiki.sovereign.mesh", "IPFS_CID", "bafybeic7...meshwiki", 3600, true, true),
        DnsRecord("dns-5", "chat.relay.mesh", "AAAA", "fc00:7a91:e002::4", 300, false, true),
        DnsRecord("dns-6", "archive.hns", "IPFS_CID", "bafybeihq...archive9", 7200, true, true)
    )

    private val initialIpfs = listOf(
        IpfsContent(
            cid = "bafybeicg2k3p7q7q264z3wixjnv76d7y67l73t47s",
            name = "Offline Wikipedia Community Mirror (v2026.09)",
            sizeFormatted = "1.8 GB",
            mimeType = "application/x-zim",
            pinnedLocally = true,
            replicasAcrossMesh = 5,
            description = "Complete sovereign encyclopedia cached locally for zero-internet access"
        ),
        IpfsContent(
            cid = "bafybeif4d3h7t6x9a1p3s4k5l8w2m1n0q9r8s7t6u",
            name = "Sovereign Mesh OS Firmware (v4.2.0-arm64)",
            sizeFormatted = "342 MB",
            mimeType = "application/octet-stream",
            pinnedLocally = true,
            replicasAcrossMesh = 4,
            description = "Cryptographically signed node kernel & Babel mesh routing daemon"
        ),
        IpfsContent(
            cid = "bafybeia2b3c4d5e6f7g8h9i0j1k2l3m4n5o6p7q8r",
            name = "OpenStreetMap Vector Regional Tiles",
            sizeFormatted = "520 MB",
            mimeType = "application/vnd.mapbox-vector-tile",
            pinnedLocally = true,
            replicasAcrossMesh = 6,
            description = "High-precision vector topology map tiles for sovereign spatial navigation"
        ),
        IpfsContent(
            cid = "bafybeie9h8g7f6e5d4c3b2a1z0y9x8w7v6u5t4s3r",
            name = "Disaster Medical Handbook & First Aid Guide",
            sizeFormatted = "48 MB",
            mimeType = "application/pdf",
            pinnedLocally = true,
            replicasAcrossMesh = 6,
            description = "Essential off-grid medical protocols, triage manuals, and communications guide"
        )
    )

    private val initialTransactions = listOf(
        TransitTransaction("tx-1", System.currentTimeMillis() - 140000, "node-bravo-relay", 18.4, 0.92, true, "Babel route relaying (hop fee)"),
        TransitTransaction("tx-2", System.currentTimeMillis() - 320000, "node-echo-router", 42.0, 2.10, true, "Transit to AS64513"),
        TransitTransaction("tx-3", System.currentTimeMillis() - 720000, "Uplink-Starlink-Bridge", 120.0, 4.80, false, "External WAN gateway transit"),
        TransitTransaction("tx-4", System.currentTimeMillis() - 1200000, "node-delta-ipfs", 64.5, 3.22, true, "IPFS swarm chunk distribution")
    )

    private val initialPackets = listOf(
        RelayPacket(
            packetId = "pkt-89a1",
            sender = "node-alpha-gw",
            destination = "node-foxtrot-edge",
            hopPath = listOf("node-alpha-gw", "node-charlie-dns", "node-foxtrot-edge"),
            payload = "BROADCAST: Autonomous Mesh Beacon [ETX=1.02, Routes=14, TransitRate=0.05/MB]",
            rssi = -68,
            snr = 24.5,
            timestamp = System.currentTimeMillis() - 15000
        ),
        RelayPacket(
            packetId = "pkt-77c2",
            sender = "node-bravo-relay",
            destination = "node-alpha-gw",
            hopPath = listOf("node-bravo-relay", "node-alpha-gw"),
            payload = "ROUTING UPDATE: 2 new peer links discovered via Wi-Fi 802.11s mesh interface",
            rssi = -61,
            snr = 28.0,
            timestamp = System.currentTimeMillis() - 42000
        ),
        RelayPacket(
            packetId = "pkt-64d8",
            sender = "node-delta-ipfs",
            destination = "node-echo-router",
            hopPath = listOf("node-delta-ipfs", "node-echo-router"),
            payload = "DHT ANNOUNCE: Pinned CID bafybeicg2k3p... (Wikipedia Mirror) replica=5",
            rssi = -74,
            snr = 21.0,
            timestamp = System.currentTimeMillis() - 95000
        )
    )

    private val _uiState = MutableStateFlow(
        MeshUiState(
            localNode = initialNodes[0],
            allNodes = initialNodes,
            links = initialLinks,
            selectedNodeId = "node-alpha-gw",
            dnsRecords = initialDnsRecords,
            ipfsItems = initialIpfs,
            transitAccount = TransitAccount(
                walletAddress = "mesh1q9f2p7...sov82",
                balanceCredits = 348.60,
                forwardingRatePerMb = 0.05,
                totalForwardedMb = 14820.4,
                revenueEarned = 741.02,
                transitSpent = 392.42,
                transactions = initialTransactions
            ),
            relayPackets = initialPackets
        )
    )
    val uiState: StateFlow<MeshUiState> = _uiState.asStateFlow()

    init {
        startTelemetryLoop()
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (true) {
                delay(3000)
                if (!_uiState.value.nodeServiceRunning) continue

                _uiState.update { current ->
                    // Slight realistic fluctuation in network telemetry
                    val txDelta = (-50..50).random()
                    val rxDelta = (-90..90).random()
                    val newTx = (current.localNode.txRateKbps + txDelta).coerceIn(1200.0, 9500.0)
                    val newRx = (current.localNode.rxRateKbps + rxDelta).coerceIn(2400.0, 14500.0)

                    val updatedLocal = current.localNode.copy(
                        txRateKbps = newTx,
                        rxRateKbps = newRx
                    )

                    // Increment forwarded megabytes and minor earnings
                    val addedMb = 0.45
                    val addedEarn = addedMb * current.transitAccount.forwardingRatePerMb
                    val updatedAccount = current.transitAccount.copy(
                        totalForwardedMb = current.transitAccount.totalForwardedMb + addedMb,
                        balanceCredits = current.transitAccount.balanceCredits + addedEarn,
                        revenueEarned = current.transitAccount.revenueEarned + addedEarn
                    )

                    current.copy(
                        localNode = updatedLocal,
                        transitAccount = updatedAccount
                    )
                }
            }
        }
    }

    fun selectTab(tab: SovereignAppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun selectNode(nodeId: String) {
        _uiState.update { it.copy(selectedNodeId = nodeId) }
    }

    fun toggleNodeService() {
        _uiState.update { current ->
            val newState = !current.nodeServiceRunning
            current.copy(
                nodeServiceRunning = newState,
                localNode = current.localNode.copy(
                    status = if (newState) "ONLINE" else "OFFLINE"
                )
            )
        }
    }

    fun setTransitRate(rate: Double) {
        _uiState.update { current ->
            current.copy(
                transitAccount = current.transitAccount.copy(
                    forwardingRatePerMb = rate
                )
            )
        }
    }

    fun setDnsQueryInput(input: String) {
        _uiState.update { it.copy(dnsQueryInput = input) }
    }

    fun executeDnsQuery() {
        val query = _uiState.value.dnsQueryInput.trim().lowercase(Locale.ROOT)
        if (query.isEmpty()) return

        _uiState.update { it.copy(isDnsQuerying = true) }
        viewModelScope.launch {
            delay(400) // Simulated mesh DHT query resolution latency
            val match = _uiState.value.dnsRecords.firstOrNull {
                it.domain.equals(query, ignoreCase = true) ||
                it.domain.contains(query, ignoreCase = true)
            } ?: DnsRecord(
                id = "dyn-" + UUID.randomUUID().toString().take(6),
                domain = query,
                recordType = "AAAA",
                target = "fc00:7a91:e009::" + (10..99).random(),
                ttl = 300,
                isAuthoritative = false,
                dnssecVerified = true
            )

            _uiState.update {
                it.copy(
                    dnsQueryResult = match,
                    isDnsQuerying = false
                )
            }
        }
    }

    fun publishDnsRecord(domain: String, type: String, target: String) {
        if (domain.isBlank() || target.isBlank()) return
        val newRecord = DnsRecord(
            id = "dns-" + UUID.randomUUID().toString().take(6),
            domain = domain.trim(),
            recordType = type,
            target = target.trim(),
            ttl = 300,
            isAuthoritative = true,
            dnssecVerified = true
        )
        _uiState.update { current ->
            current.copy(dnsRecords = listOf(newRecord) + current.dnsRecords)
        }
    }

    fun pinNewIpfsContent(name: String, description: String, mimeType: String) {
        if (name.isBlank()) return
        val newCid = "bafybei" + UUID.randomUUID().toString().replace("-", "").take(32)
        val newItem = IpfsContent(
            cid = newCid,
            name = name.trim(),
            sizeFormatted = "${(12..480).random()} MB",
            mimeType = mimeType,
            pinnedLocally = true,
            replicasAcrossMesh = 3,
            description = description.ifBlank { "Community dWeb decentralized asset" }
        )
        _uiState.update { current ->
            current.copy(ipfsItems = listOf(newItem) + current.ipfsItems)
        }
    }

    fun setOutboundRecipient(recipient: String) {
        _uiState.update { it.copy(outboundMessageRecipient = recipient) }
    }

    fun setOutboundPayload(payload: String) {
        _uiState.update { it.copy(outboundMessagePayload = payload) }
    }

    fun sendRelayPacket() {
        val payload = _uiState.value.outboundMessagePayload.trim()
        val dest = _uiState.value.outboundMessageRecipient
        if (payload.isEmpty()) return

        _uiState.update { it.copy(isTransmittingPacket = true) }
        viewModelScope.launch {
            delay(500) // Simulated radio packet hop
            val newPkt = RelayPacket(
                packetId = "pkt-" + UUID.randomUUID().toString().take(6),
                sender = _uiState.value.localNode.id,
                destination = dest,
                hopPath = listOf(_uiState.value.localNode.id, "node-bravo-relay", dest),
                payload = payload,
                rssi = (-78..-55).random(),
                snr = (22.0 + (1..10).random() * 0.8),
                timestamp = System.currentTimeMillis(),
                isEncrypted = true
            )

            _uiState.update { current ->
                current.copy(
                    relayPackets = listOf(newPkt) + current.relayPackets,
                    outboundMessagePayload = "",
                    isTransmittingPacket = false
                )
            }
        }
    }

    fun setLayoutMode(layout: String) {
        _uiState.update { it.copy(current3DLayout = layout) }
    }
}
