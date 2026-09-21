package com.example.mesh

enum class NodeRole(val label: String, val colorHex: String) {
    GATEWAY_UPLINK("Gateway Uplink", "#A855F7"),
    CORE_ROUTER("Core ASN Router", "#00F0FF"),
    COMMUNITY_RELAY("Community Relay", "#10B981"),
    SOVEREIGN_DNS("Sovereign DNS / HNS", "#38BDF8"),
    IPFS_STORAGE("IPFS Content Node", "#F59E0B"),
    EDGE_CLIENT("Edge Mesh Client", "#EC4899")
}

data class Vector3D(
    val x: Float,
    val y: Float,
    val z: Float
)

data class MeshNode(
    val id: String,
    val name: String,
    val asn: String,
    val meshIpv6: String,
    val role: NodeRole,
    val position: Vector3D,
    val status: String = "ONLINE",
    val txRateKbps: Double = 1420.0,
    val rxRateKbps: Double = 2840.0,
    val batteryPercent: Int = 94,
    val etx: Double = 1.08,
    val latencyMs: Int = 12,
    val snrDb: Double = 26.4,
    val peers: List<String> = emptyList(),
    val pinnedCount: Int = 14,
    val isLocalHostNode: Boolean = false
)

data class MeshLink(
    val id: String,
    val source: String,
    val target: String,
    val protocol: String,
    val quality: Float, // 0.0 to 1.0
    val throughputMbps: Double,
    val lossRatePercent: Double,
    val isEncrypted: Boolean = true
)

data class DnsRecord(
    val id: String,
    val domain: String,
    val recordType: String,
    val target: String,
    val ttl: Int,
    val isAuthoritative: Boolean,
    val dnssecVerified: Boolean
)

data class IpfsContent(
    val cid: String,
    val name: String,
    val sizeFormatted: String,
    val mimeType: String,
    val pinnedLocally: Boolean,
    val replicasAcrossMesh: Int,
    val description: String
)

data class TransitTransaction(
    val id: String,
    val timestamp: Long,
    val peerNode: String,
    val megabytes: Double,
    val amount: Double,
    val isEarning: Boolean,
    val memo: String
)

data class TransitAccount(
    val walletAddress: String,
    val balanceCredits: Double,
    val forwardingRatePerMb: Double,
    val totalForwardedMb: Double,
    val revenueEarned: Double,
    val transitSpent: Double,
    val transactions: List<TransitTransaction>
)

data class RelayPacket(
    val packetId: String,
    val sender: String,
    val destination: String,
    val hopPath: List<String>,
    val payload: String,
    val rssi: Int,
    val snr: Double,
    val timestamp: Long,
    val isEncrypted: Boolean = true
)

enum class SovereignAppTab(val title: String, val subtitle: String) {
    TOPOLOGY_3D("3D WebGL", "Interactive Mesh"),
    ROUTING_PEERS("Mesh Router", "Babel / ASN / Links"),
    SOVEREIGN_DNS("Sovereign DNS", "HNS / .mesh Root"),
    TRANSIT_BILLING("Bandwidth Transit", "Cooperative Billing"),
    IPFS_STORAGE("IPFS Content", "Community dWeb CDN"),
    RELAY_PACKETS("Mesh Comms", "Zero-Net Terminal")
}
