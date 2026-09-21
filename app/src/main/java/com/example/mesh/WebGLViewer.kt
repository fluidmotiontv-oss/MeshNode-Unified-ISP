package com.example.mesh

import android.content.Context
import android.graphics.PixelFormat
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Point3D(val x: Float, val y: Float, val z: Float)

data class ProjectedNodeScreen(
    val node: MeshNode,
    val screenX: Float,
    val screenY: Float,
    val depth: Float
)

/**
 * High-performance WebGLViewer component powered by OpenGL ES 2.0.
 * Features custom vertex and fragment shaders for dynamic nodes, 3D links,
 * and animated network traffic flow pulses.
 */
@Composable
fun WebGLViewer(
    nodes: List<MeshNode>,
    links: List<MeshLink>,
    selectedNodeId: String,
    onNodeSelected: (String) -> Unit,
    layoutMode: String = "constellation",
    trafficBurstTimestamp: Long = 0L,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    // Touch interaction states
    var yaw by remember { mutableFloatStateOf(24f) }
    var pitch by remember { mutableFloatStateOf(16f) }
    var zoomScale by remember { mutableFloatStateOf(1.0f) }

    // Screen projections computed by OpenGL matrix for labels and tap hit-testing
    var projectedNodes by remember { mutableStateOf<List<ProjectedNodeScreen>>(emptyList()) }

    // GLSurfaceView and Renderer references
    val renderer = remember {
        MeshOpenGlRenderer { projections ->
            projectedNodes = projections
        }
    }

    val glView = remember {
        GLSurfaceView(context).apply {
            setEGLContextClientVersion(2)
            setEGLConfigChooser(8, 8, 8, 8, 16, 0)
            holder.setFormat(PixelFormat.TRANSLUCENT)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    // Push data updates to GL renderer
    LaunchedEffect(nodes, links, layoutMode, selectedNodeId, trafficBurstTimestamp) {
        val isBurst = (System.currentTimeMillis() - trafficBurstTimestamp) < 3000
        renderer.updateData(
            nodes = nodes,
            links = links,
            layoutMode = layoutMode,
            selectedId = selectedNodeId,
            flowSpeed = if (isBurst) 2.2f else 0.8f
        )
    }

    // Sync camera rotation & zoom to GL renderer
    LaunchedEffect(yaw, pitch, zoomScale) {
        renderer.setCameraParams(yaw, pitch, zoomScale)
    }

    val transformState = rememberTransformableState { zoomChange, _, _ ->
        zoomScale = (zoomScale * zoomChange).coerceIn(0.6f, 2.5f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
            .testTag("webgl_viewer_canvas")
            .transformable(state = transformState)
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    val hit = projectedNodes
                        .filter { it.depth > 0f }
                        .minByOrNull {
                            val dx = it.screenX - tapOffset.x
                            val dy = it.screenY - tapOffset.y
                            dx * dx + dy * dy
                        }

                    if (hit != null) {
                        val dx = hit.screenX - tapOffset.x
                        val dy = hit.screenY - tapOffset.y
                        if (sqrt(dx * dx + dy * dy) < 70f) {
                            onNodeSelected(hit.node.id)
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    yaw += dragAmount.x * 0.45f
                    pitch = (pitch - dragAmount.y * 0.45f).coerceIn(-80f, 80f)
                }
            }
    ) {
        // OpenGL ES Surface
        AndroidView(
            factory = { glView },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay 2D Billboard Labels at projected 3D coordinates
        projectedNodes.filter { it.depth > 0.05f }.forEach { proj ->
            val isSelected = proj.node.id == selectedNodeId
            val roleColor = Color(android.graphics.Color.parseColor(proj.node.role.colorHex))

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (proj.screenX - 70f).toInt(),
                            y = (proj.screenY + 22f).toInt()
                        )
                    }
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) Color(0xDD0F172A) else Color(0x99070B12),
                    border = androidx.compose.foundation.BorderStroke(
                        0.5.dp,
                        if (isSelected) Color(0xFF00F0FF) else Color(0x441E293B)
                    )
                ) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = proj.node.name,
                            color = if (isSelected) Color.White else Color(0xFFCBD5E1),
                            fontSize = 9.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        Text(
                            text = "${proj.node.asn} • ${proj.node.role.label}",
                            color = roleColor,
                            fontSize = 7.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

/**
 * OpenGL ES 2.0 Renderer for the 3D Sovereign Mesh Topology.
 */
class MeshOpenGlRenderer(
    private val onProjectedCallback: (List<ProjectedNodeScreen>) -> Unit
) : GLSurfaceView.Renderer {

    // Matrices
    private val mvpMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val tempMatrix = FloatArray(16)

    // Camera parameters
    @Volatile private var yaw = 24f
    @Volatile private var pitch = 16f
    @Volatile private var zoom = 1.0f
    @Volatile private var autoDrift = 0f

    private var viewportWidth = 1
    private var viewportHeight = 1

    // Node & Edge Data
    private var currentNodes = listOf<MeshNode>()
    private var currentLinks = listOf<MeshLink>()
    private var currentSelectedId = "node-alpha-gw"
    private var currentFlowSpeed = 0.8f
    private var currentPositions = mapOf<String, Point3D>()

    // Vertex Buffers
    private var nodeVertexBuffer: FloatBuffer? = null
    private var nodeColorBuffer: FloatBuffer? = null
    private var nodeSizeBuffer: FloatBuffer? = null
    private var nodeCount = 0

    private var edgeVertexBuffer: FloatBuffer? = null
    private var edgeColorBuffer: FloatBuffer? = null
    private var edgeProgressBuffer: FloatBuffer? = null
    private var edgeVertexCount = 0

    private var starVertexBuffer: FloatBuffer? = null
    private var starBrightnessBuffer: FloatBuffer? = null
    private var starCount = 0

    // GL Programs
    private var nodeProgram = 0
    private var edgeProgram = 0
    private var starProgram = 0

    // Node Program Handles
    private var uNodeMVPLocation = 0
    private var uNodeTimeLocation = 0
    private var uNodeIsSelectedLocation = 0
    private var aNodePositionLocation = 0
    private var aNodeColorLocation = 0
    private var aNodeSizeLocation = 0

    // Edge Program Handles
    private var uEdgeMVPLocation = 0
    private var uEdgeTimeLocation = 0
    private var uEdgeFlowSpeedLocation = 0
    private var aEdgePositionLocation = 0
    private var aEdgeColorLocation = 0
    private var aEdgeProgressLocation = 0

    // Star Program Handles
    private var uStarMVPLocation = 0
    private var aStarPositionLocation = 0
    private var aStarBrightnessLocation = 0

    private var startTimeMs = System.currentTimeMillis()

    fun updateData(
        nodes: List<MeshNode>,
        links: List<MeshLink>,
        layoutMode: String,
        selectedId: String,
        flowSpeed: Float
    ) {
        currentNodes = nodes
        currentLinks = links
        currentSelectedId = selectedId
        currentFlowSpeed = flowSpeed

        // Compute 3D Positions based on layout mode
        val positions = nodes.associate { node ->
            val p = when (layoutMode) {
                "geodesic" -> {
                    val idx = nodes.indexOf(node)
                    val total = nodes.size.coerceAtLeast(1)
                    val phi = Math.acos(1.0 - 2.0 * (idx + 0.5) / total).toFloat()
                    val theta = (PI * (1.0 + sqrt(5.0)) * (idx + 0.5)).toFloat()
                    val r = 3.2f
                    Point3D(r * sin(phi) * cos(theta), r * cos(phi), r * sin(phi) * sin(theta))
                }
                "ring" -> {
                    val idx = nodes.indexOf(node)
                    val total = nodes.size.coerceAtLeast(1)
                    val angle = (2f * PI * idx / total).toFloat()
                    val r = 3.5f
                    Point3D(r * cos(angle), (idx % 2 * 0.8f - 0.4f), r * sin(angle))
                }
                else -> {
                    Point3D(node.position.x * 0.028f, node.position.y * 0.028f, node.position.z * 0.028f)
                }
            }
            node.id to p
        }
        currentPositions = positions

        // 1. Build Node Buffers
        nodeCount = nodes.size
        val nodePosArray = FloatArray(nodeCount * 3)
        val nodeColorArray = FloatArray(nodeCount * 4)
        val nodeSizeArray = FloatArray(nodeCount)

        for (i in nodes.indices) {
            val node = nodes[i]
            val pos = positions[node.id] ?: Point3D(0f, 0f, 0f)
            nodePosArray[i * 3] = pos.x
            nodePosArray[i * 3 + 1] = pos.y
            nodePosArray[i * 3 + 2] = pos.z

            val parsedColor = android.graphics.Color.parseColor(node.role.colorHex)
            nodeColorArray[i * 4] = android.graphics.Color.red(parsedColor) / 255f
            nodeColorArray[i * 4 + 1] = android.graphics.Color.green(parsedColor) / 255f
            nodeColorArray[i * 4 + 2] = android.graphics.Color.blue(parsedColor) / 255f
            nodeColorArray[i * 4 + 3] = 1.0f

            nodeSizeArray[i] = if (node.id == selectedId) 42f else if (node.isLocalHostNode) 36f else 28f
        }

        nodeVertexBuffer = createFloatBuffer(nodePosArray)
        nodeColorBuffer = createFloatBuffer(nodeColorArray)
        nodeSizeBuffer = createFloatBuffer(nodeSizeArray)

        // 2. Build Edge Buffers (with progress coordinates 0.0 -> 1.0 for traffic animation)
        val edgePosList = mutableListOf<Float>()
        val edgeColList = mutableListOf<Float>()
        val edgeProgList = mutableListOf<Float>()

        for (link in links) {
            val p1 = positions[link.source]
            val p2 = positions[link.target]
            if (p1 != null && p2 != null) {
                val (r, g, b) = when {
                    link.protocol.contains("WireGuard", ignoreCase = true) -> Triple(0.0f, 0.94f, 1.0f)
                    link.protocol.contains("Babel", ignoreCase = true) -> Triple(0.06f, 0.73f, 0.51f)
                    link.protocol.contains("LoRa", ignoreCase = true) -> Triple(0.66f, 0.33f, 0.97f)
                    else -> Triple(0.96f, 0.62f, 0.04f)
                }

                // Subdivide link into 6 segments so GPU interpolates traffic flow waves cleanly
                val segments = 6
                for (s in 0 until segments) {
                    val t0 = s.toFloat() / segments
                    val t1 = (s + 1).toFloat() / segments

                    val x0 = p1.x + (p2.x - p1.x) * t0
                    val y0 = p1.y + (p2.y - p1.y) * t0
                    val z0 = p1.z + (p2.z - p1.z) * t0

                    val x1 = p1.x + (p2.x - p1.x) * t1
                    val y1 = p1.y + (p2.y - p1.y) * t1
                    val z1 = p1.z + (p2.z - p1.z) * t1

                    // Vertex 0
                    edgePosList.addAll(listOf(x0, y0, z0))
                    edgeColList.addAll(listOf(r, g, b, link.quality))
                    edgeProgList.add(t0)

                    // Vertex 1
                    edgePosList.addAll(listOf(x1, y1, z1))
                    edgeColList.addAll(listOf(r, g, b, link.quality))
                    edgeProgList.add(t1)
                }
            }
        }

        edgeVertexCount = edgePosList.size / 3
        edgeVertexBuffer = createFloatBuffer(edgePosList.toFloatArray())
        edgeColorBuffer = createFloatBuffer(edgeColList.toFloatArray())
        edgeProgressBuffer = createFloatBuffer(edgeProgList.toFloatArray())
    }

    fun setCameraParams(newYaw: Float, newPitch: Float, newZoom: Float) {
        yaw = newYaw
        pitch = newPitch
        zoom = newZoom
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.027f, 0.043f, 0.070f, 1.0f)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)

        initShaders()
        initStarfield()
    }

    private fun initStarfield() {
        starCount = 100
        val starPos = FloatArray(starCount * 3)
        val starBri = FloatArray(starCount)
        for (i in 0 until starCount) {
            val theta = (i * 137.5 * PI / 180.0).toFloat()
            val phi = ((i % 40 - 20) * 0.15f)
            val rad = 7.0f + (i % 15) * 0.25f
            starPos[i * 3] = rad * cos(phi) * cos(theta)
            starPos[i * 3 + 1] = rad * sin(phi)
            starPos[i * 3 + 2] = rad * cos(phi) * sin(theta)
            starBri[i] = 0.25f + ((i % 5) * 0.15f)
        }
        starVertexBuffer = createFloatBuffer(starPos)
        starBrightnessBuffer = createFloatBuffer(starBri)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = width
        viewportHeight = height
        GLES20.glViewport(0, 0, width, height)

        val ratio = width.toFloat() / height.toFloat()
        Matrix.frustumM(projectionMatrix, 0, -ratio * 0.5f, ratio * 0.5f, -0.5f, 0.5f, 1.0f, 40.0f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val currentTimeSec = (System.currentTimeMillis() - startTimeMs) / 1000f
        autoDrift += 0.08f

        // 1. Build View & Model Matrices
        val effectiveYaw = yaw + autoDrift
        val eyeDistance = 9.5f / zoom
        val radYaw = effectiveYaw * PI.toFloat() / 180f
        val radPitch = pitch * PI.toFloat() / 180f

        val eyeX = eyeDistance * cos(radPitch) * sin(radYaw)
        val eyeY = eyeDistance * sin(radPitch)
        val eyeZ = eyeDistance * cos(radPitch) * cos(radYaw)

        Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.multiplyMM(tempMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, tempMatrix, 0)

        // Calculate screen projection coordinates for billboard labels & touch hit testing
        calculateScreenProjections()

        // 2. Render Starfield
        starVertexBuffer?.let { sPos ->
            starBrightnessBuffer?.let { sBri ->
                GLES20.glUseProgram(starProgram)
                GLES20.glUniformMatrix4fv(uStarMVPLocation, 1, false, mvpMatrix, 0)

                GLES20.glEnableVertexAttribArray(aStarPositionLocation)
                sPos.position(0)
                GLES20.glVertexAttribPointer(aStarPositionLocation, 3, GLES20.GL_FLOAT, false, 0, sPos)

                GLES20.glEnableVertexAttribArray(aStarBrightnessLocation)
                sBri.position(0)
                GLES20.glVertexAttribPointer(aStarBrightnessLocation, 1, GLES20.GL_FLOAT, false, 0, sBri)

                GLES20.glDrawArrays(GLES20.GL_POINTS, 0, starCount)
                GLES20.glDisableVertexAttribArray(aStarPositionLocation)
                GLES20.glDisableVertexAttribArray(aStarBrightnessLocation)
            }
        }

        // 3. Render Edges with Flowing Network Traffic Shaders
        edgeVertexBuffer?.let { ePos ->
            edgeColorBuffer?.let { eCol ->
                edgeProgressBuffer?.let { eProg ->
                    GLES20.glUseProgram(edgeProgram)
                    GLES20.glUniformMatrix4fv(uEdgeMVPLocation, 1, false, mvpMatrix, 0)
                    GLES20.glUniform1f(uEdgeTimeLocation, currentTimeSec)
                    GLES20.glUniform1f(uEdgeFlowSpeedLocation, currentFlowSpeed)

                    GLES20.glEnableVertexAttribArray(aEdgePositionLocation)
                    ePos.position(0)
                    GLES20.glVertexAttribPointer(aEdgePositionLocation, 3, GLES20.GL_FLOAT, false, 0, ePos)

                    GLES20.glEnableVertexAttribArray(aEdgeColorLocation)
                    eCol.position(0)
                    GLES20.glVertexAttribPointer(aEdgeColorLocation, 4, GLES20.GL_FLOAT, false, 0, eCol)

                    GLES20.glEnableVertexAttribArray(aEdgeProgressLocation)
                    eProg.position(0)
                    GLES20.glVertexAttribPointer(aEdgeProgressLocation, 1, GLES20.GL_FLOAT, false, 0, eProg)

                    GLES20.glLineWidth(3.0f * zoom)
                    GLES20.glDrawArrays(GLES20.GL_LINES, 0, edgeVertexCount)

                    GLES20.glDisableVertexAttribArray(aEdgePositionLocation)
                    GLES20.glDisableVertexAttribArray(aEdgeColorLocation)
                    GLES20.glDisableVertexAttribArray(aEdgeProgressLocation)
                }
            }
        }

        // 4. Render Dynamic Nodes with Glowing Halo Shaders
        nodeVertexBuffer?.let { nPos ->
            nodeColorBuffer?.let { nCol ->
                nodeSizeBuffer?.let { nSize ->
                    GLES20.glUseProgram(nodeProgram)
                    GLES20.glUniformMatrix4fv(uNodeMVPLocation, 1, false, mvpMatrix, 0)
                    GLES20.glUniform1f(uNodeTimeLocation, currentTimeSec)

                    GLES20.glEnableVertexAttribArray(aNodePositionLocation)
                    nPos.position(0)
                    GLES20.glVertexAttribPointer(aNodePositionLocation, 3, GLES20.GL_FLOAT, false, 0, nPos)

                    GLES20.glEnableVertexAttribArray(aNodeColorLocation)
                    nCol.position(0)
                    GLES20.glVertexAttribPointer(aNodeColorLocation, 4, GLES20.GL_FLOAT, false, 0, nCol)

                    GLES20.glEnableVertexAttribArray(aNodeSizeLocation)
                    nSize.position(0)
                    GLES20.glVertexAttribPointer(aNodeSizeLocation, 1, GLES20.GL_FLOAT, false, 0, nSize)

                    // Draw each node point
                    for (i in 0 until nodeCount) {
                        val isSel = currentNodes.getOrNull(i)?.id == currentSelectedId
                        GLES20.glUniform1f(uNodeIsSelectedLocation, if (isSel) 1.0f else 0.0f)
                        GLES20.glDrawArrays(GLES20.GL_POINTS, i, 1)
                    }

                    GLES20.glDisableVertexAttribArray(aNodePositionLocation)
                    GLES20.glDisableVertexAttribArray(aNodeColorLocation)
                    GLES20.glDisableVertexAttribArray(aNodeSizeLocation)
                }
            }
        }
    }

    private fun calculateScreenProjections() {
        if (viewportWidth <= 0 || viewportHeight <= 0) return

        val inVec = FloatArray(4)
        val outVec = FloatArray(4)

        val projections = currentNodes.mapNotNull { node ->
            val p = currentPositions[node.id] ?: return@mapNotNull null
            inVec[0] = p.x
            inVec[1] = p.y
            inVec[2] = p.z
            inVec[3] = 1.0f

            Matrix.multiplyMV(outVec, 0, mvpMatrix, 0, inVec, 0)
            val w = outVec[3]
            if (w > 0.05f) {
                val ndcX = outVec[0] / w
                val ndcY = outVec[1] / w
                val screenX = (ndcX + 1.0f) * 0.5f * viewportWidth
                val screenY = (1.0f - ndcY) * 0.5f * viewportHeight
                ProjectedNodeScreen(node, screenX, screenY, w)
            } else null
        }

        onProjectedCallback(projections)
    }

    private fun initShaders() {
        // --- 1. Node Shaders ---
        val nodeVertexShader = """
            uniform mat4 uMVPMatrix;
            attribute vec3 aPosition;
            attribute vec4 aColor;
            attribute float aSize;
            varying vec4 vColor;
            void main() {
                vec4 pos = uMVPMatrix * vec4(aPosition, 1.0);
                gl_Position = pos;
                gl_PointSize = aSize * (340.0 / max(0.1, pos.w));
                vColor = aColor;
            }
        """.trimIndent()

        val nodeFragmentShader = """
            precision mediump float;
            varying vec4 vColor;
            uniform float uTime;
            uniform float uIsSelected;
            void main() {
                vec2 coord = gl_PointCoord - vec2(0.5);
                float dist = length(coord);
                if (dist > 0.5) {
                    discard;
                }
                float core = smoothstep(0.18, 0.03, dist);
                float glow = 1.0 - smoothstep(0.28, 0.5, dist);
                vec3 col = mix(vColor.rgb, vec3(1.0), core * 0.85);
                if (uIsSelected > 0.5) {
                    float ring = smoothstep(0.42, 0.46, dist) - smoothstep(0.46, 0.5, dist);
                    col = mix(col, vec3(0.0, 0.94, 1.0), ring * (0.8 + 0.2 * sin(uTime * 8.0)));
                }
                float alpha = vColor.a * glow;
                gl_FragColor = vec4(col, alpha);
            }
        """.trimIndent()

        nodeProgram = createProgram(nodeVertexShader, nodeFragmentShader)
        uNodeMVPLocation = GLES20.glGetUniformLocation(nodeProgram, "uMVPMatrix")
        uNodeTimeLocation = GLES20.glGetUniformLocation(nodeProgram, "uTime")
        uNodeIsSelectedLocation = GLES20.glGetUniformLocation(nodeProgram, "uIsSelected")
        aNodePositionLocation = GLES20.glGetAttribLocation(nodeProgram, "aPosition")
        aNodeColorLocation = GLES20.glGetAttribLocation(nodeProgram, "aColor")
        aNodeSizeLocation = GLES20.glGetAttribLocation(nodeProgram, "aSize")

        // --- 2. Edge / Traffic Flow Shaders ---
        val edgeVertexShader = """
            uniform mat4 uMVPMatrix;
            attribute vec3 aPosition;
            attribute vec4 aColor;
            attribute float aProgress;
            varying float vProgress;
            varying vec4 vColor;
            void main() {
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
                vProgress = aProgress;
                vColor = aColor;
            }
        """.trimIndent()

        val edgeFragmentShader = """
            precision mediump float;
            varying float vProgress;
            varying vec4 vColor;
            uniform float uTime;
            uniform float uFlowSpeed;
            void main() {
                // Moving packet pulse wave
                float wave = fract(vProgress * 2.0 - uTime * uFlowSpeed);
                float pulse = pow(max(0.0, 1.0 - abs(wave - 0.5) * 4.0), 3.0);
                vec3 baseColor = vColor.rgb * 0.45;
                vec3 pulseColor = vec3(1.0, 1.0, 1.0) * pulse * 0.95;
                vec3 finalColor = baseColor + pulseColor;
                float finalAlpha = max(vColor.a * 0.35, pulse * 0.95);
                gl_FragColor = vec4(finalColor, finalAlpha);
            }
        """.trimIndent()

        edgeProgram = createProgram(edgeVertexShader, edgeFragmentShader)
        uEdgeMVPLocation = GLES20.glGetUniformLocation(edgeProgram, "uMVPMatrix")
        uEdgeTimeLocation = GLES20.glGetUniformLocation(edgeProgram, "uTime")
        uEdgeFlowSpeedLocation = GLES20.glGetUniformLocation(edgeProgram, "uFlowSpeed")
        aEdgePositionLocation = GLES20.glGetAttribLocation(edgeProgram, "aPosition")
        aEdgeColorLocation = GLES20.glGetAttribLocation(edgeProgram, "aColor")
        aEdgeProgressLocation = GLES20.glGetAttribLocation(edgeProgram, "aProgress")

        // --- 3. Starfield Shaders ---
        val starVertexShader = """
            uniform mat4 uMVPMatrix;
            attribute vec3 aPosition;
            attribute float aBrightness;
            varying float vBrightness;
            void main() {
                vec4 pos = uMVPMatrix * vec4(aPosition, 1.0);
                gl_Position = pos;
                gl_PointSize = max(1.5, 3.5 * (260.0 / max(0.1, pos.w)));
                vBrightness = aBrightness;
            }
        """.trimIndent()

        val starFragmentShader = """
            precision mediump float;
            varying float vBrightness;
            void main() {
                vec2 coord = gl_PointCoord - vec2(0.5);
                float dist = length(coord);
                if (dist > 0.5) discard;
                float alpha = vBrightness * (1.0 - smoothstep(0.1, 0.5, dist));
                gl_FragColor = vec4(0.22, 0.74, 0.97, alpha);
            }
        """.trimIndent()

        starProgram = createProgram(starVertexShader, starFragmentShader)
        uStarMVPLocation = GLES20.glGetUniformLocation(starProgram, "uMVPMatrix")
        aStarPositionLocation = GLES20.glGetAttribLocation(starProgram, "aPosition")
        aStarBrightnessLocation = GLES20.glGetAttribLocation(starProgram, "aBrightness")
    }

    private fun createProgram(vertexCode: String, fragmentCode: String): Int {
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexCode)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentCode)
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vertexShader)
        GLES20.glAttachShader(program, fragmentShader)
        GLES20.glLinkProgram(program)
        return program
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, shaderCode)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun createFloatBuffer(array: FloatArray): FloatBuffer {
        return ByteBuffer.allocateDirect(array.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(array)
                position(0)
            }
    }
}
