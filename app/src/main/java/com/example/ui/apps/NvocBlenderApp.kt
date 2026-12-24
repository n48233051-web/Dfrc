package com.example.ui.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NvocStorage
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VerifiedGreen
import java.io.File
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class PrimitiveShape(val label: String) {
    CUBE("Cube"),
    PYRAMID("Pyramid"),
    DIAMOND("Octa"),
    TORUS("Torus"),
    PILLAR("Pillar"),
    PLANE("Floor")
}

private enum class ViewportShader(val label: String) {
    SOLID("Solid"),
    WIREFRAME("Wire"),
    NEON("Neon"),
    METALLIC("Metal")
}

private enum class StudioThemePreset(
    val label: String,
    val bgTop: Color,
    val bgBottom: Color,
    val gridColor: Color
) {
    BLENDER("Blender", Color(0xFF28282B), Color(0xFF1A1A1D), Color(0x44FFFFFF)),
    STUDIO("Studio", Color(0xFF101829), Color(0xFF060912), Color(0x3338BDF8)),
    CYBER("Cyber", Color(0xFF160828), Color(0xFF06030D), Color(0x44E879F9)),
    SOLAR("Solar", Color(0xFF20160A), Color(0xFF0B0704), Color(0x44F5B942)),
    CAD("CAD", Color(0xFF0B2239), Color(0xFF05111E), Color(0x4493C5FD))
}

private data class Vec3(val x: Float, val y: Float, val z: Float)

private data class MeshData(
    val vertices: List<Vec3>,
    val faces: List<IntArray>
)

private data class SceneObject(
    val id: Int,
    val name: String,
    val shape: PrimitiveShape,
    val posX: Float = 0f,
    val posY: Float = 0f,
    val posZ: Float = 0f,
    val scale: Float = 1f,
    val rotSpeed: Float = 0f,
    val colorHex: Long = 0xFFEA7600L
)

private fun buildMesh(shape: PrimitiveShape): MeshData = when (shape) {
    PrimitiveShape.CUBE -> MeshData(
        vertices = listOf(
            Vec3(-0.7f, -0.7f, -0.7f), Vec3(0.7f, -0.7f, -0.7f),
            Vec3(0.7f, 0.7f, -0.7f), Vec3(-0.7f, 0.7f, -0.7f),
            Vec3(-0.7f, -0.7f, 0.7f), Vec3(0.7f, -0.7f, 0.7f),
            Vec3(0.7f, 0.7f, 0.7f), Vec3(-0.7f, 0.7f, 0.7f)
        ),
        faces = listOf(
            intArrayOf(0, 1, 2, 3), intArrayOf(4, 5, 6, 7),
            intArrayOf(0, 1, 5, 4), intArrayOf(2, 3, 7, 6),
            intArrayOf(0, 3, 7, 4), intArrayOf(1, 2, 6, 5)
        )
    )
    PrimitiveShape.PYRAMID -> MeshData(
        vertices = listOf(
            Vec3(-0.8f, -0.7f, -0.8f), Vec3(0.8f, -0.7f, -0.8f),
            Vec3(0.8f, -0.7f, 0.8f), Vec3(-0.8f, -0.7f, 0.8f),
            Vec3(0f, 1.0f, 0f)
        ),
        faces = listOf(
            intArrayOf(0, 1, 2, 3),
            intArrayOf(0, 1, 4), intArrayOf(1, 2, 4),
            intArrayOf(2, 3, 4), intArrayOf(3, 0, 4)
        )
    )
    PrimitiveShape.DIAMOND -> MeshData(
        vertices = listOf(
            Vec3(0f, 1.0f, 0f), Vec3(0f, -1.0f, 0f),
            Vec3(0.8f, 0f, 0f), Vec3(-0.8f, 0f, 0f),
            Vec3(0f, 0f, 0.8f), Vec3(0f, 0f, -0.8f)
        ),
        faces = listOf(
            intArrayOf(0, 2, 4), intArrayOf(0, 4, 3), intArrayOf(0, 3, 5), intArrayOf(0, 5, 2),
            intArrayOf(1, 4, 2), intArrayOf(1, 3, 4), intArrayOf(1, 5, 3), intArrayOf(1, 2, 5)
        )
    )
    PrimitiveShape.PILLAR -> MeshData(
        vertices = listOf(
            Vec3(-0.38f, -1.1f, -0.38f), Vec3(0.38f, -1.1f, -0.38f),
            Vec3(0.38f, 1.1f, -0.38f), Vec3(-0.38f, 1.1f, -0.38f),
            Vec3(-0.38f, -1.1f, 0.38f), Vec3(0.38f, -1.1f, 0.38f),
            Vec3(0.38f, 1.1f, 0.38f), Vec3(-0.38f, 1.1f, 0.38f)
        ),
        faces = listOf(
            intArrayOf(0, 1, 2, 3), intArrayOf(4, 5, 6, 7),
            intArrayOf(0, 1, 5, 4), intArrayOf(2, 3, 7, 6),
            intArrayOf(0, 3, 7, 4), intArrayOf(1, 2, 6, 5)
        )
    )
    PrimitiveShape.PLANE -> MeshData(
        vertices = listOf(
            Vec3(-1.4f, -0.7f, -1.4f), Vec3(1.4f, -0.7f, -1.4f),
            Vec3(1.4f, -0.7f, 1.4f), Vec3(-1.4f, -0.7f, 1.4f)
        ),
        faces = listOf(intArrayOf(0, 1, 2, 3))
    )
    PrimitiveShape.TORUS -> {
        val majorSeg = 12
        val minorSeg = 6
        val R = 0.72f
        val r = 0.24f
        val verts = ArrayList<Vec3>(majorSeg * minorSeg)
        for (i in 0 until majorSeg) {
            val u = (i.toFloat() / majorSeg) * (2f * PI.toFloat())
            val cu = cos(u)
            val su = sin(u)
            for (j in 0 until minorSeg) {
                val v = (j.toFloat() / minorSeg) * (2f * PI.toFloat())
                val cv = cos(v)
                val sv = sin(v)
                verts.add(Vec3((R + r * cv) * cu, r * sv, (R + r * cv) * su))
            }
        }
        val faces = ArrayList<IntArray>(majorSeg * minorSeg)
        for (i in 0 until majorSeg) {
            val ni = (i + 1) % majorSeg
            for (j in 0 until minorSeg) {
                val nj = (j + 1) % minorSeg
                faces.add(
                    intArrayOf(
                        i * minorSeg + j,
                        ni * minorSeg + j,
                        ni * minorSeg + nj,
                        i * minorSeg + nj
                    )
                )
            }
        }
        MeshData(verts, faces)
    }
}

private fun rotateVec(v: Vec3, yaw: Float, pitch: Float): Vec3 {
    val cy = cos(yaw); val sy = sin(yaw)
    val cp = cos(pitch); val sp = sin(pitch)
    val x1 = v.x * cy - v.z * sy
    val z1 = v.x * sy + v.z * cy
    val y2 = v.y * cp - z1 * sp
    val z2 = v.y * sp + z1 * cp
    return Vec3(x1, y2, z2)
}

private fun exportSceneToObj(objects: List<SceneObject>): String = buildString {
    appendLine("# NVOC Blender 3D Scene Export")
    appendLine("# Objects: ${objects.size}")
    var vertexOffset = 1
    objects.forEach { obj ->
        val mesh = buildMesh(obj.shape)
        appendLine("o ${obj.name.replace(" ", "_")}")
        mesh.vertices.forEach { v ->
            val wx = v.x * obj.scale + obj.posX
            val wy = v.y * obj.scale + obj.posY
            val wz = v.z * obj.scale + obj.posZ
            appendLine(String.format(Locale.US, "v %.4f %.4f %.4f", wx, wy, wz))
        }
        mesh.faces.forEach { f ->
            append("f")
            f.forEach { idx -> append(" ${idx + vertexOffset}") }
            appendLine()
        }
        vertexOffset += mesh.vertices.size
    }
}

@Composable
fun NvocBlenderApp(
    storage: NvocStorage,
    onOpenWebTool: (title: String, url: String) -> Unit,
    onToast: (String) -> Unit
) {
    var nextId by remember { mutableIntStateOf(4) }
    val objects = remember {
        mutableStateListOf(
            SceneObject(1, "HeroCube", PrimitiveShape.CUBE, posX = 0f, posY = 0f, posZ = 0f, scale = 1.0f, rotSpeed = 0.6f, colorHex = 0xFFEA7600L),
            SceneObject(2, "Crystal", PrimitiveShape.DIAMOND, posX = 2.0f, posY = 0.4f, posZ = -0.6f, scale = 0.72f, rotSpeed = 1.1f, colorHex = 0xFF22D3EEL),
            SceneObject(3, "Ground", PrimitiveShape.PLANE, posX = 0f, posY = -0.1f, posZ = 0f, scale = 1.6f, rotSpeed = 0f, colorHex = 0xFF334155L)
        )
    }
    var selectedId by remember { mutableIntStateOf(1) }
    var shader by remember { mutableStateOf(ViewportShader.SOLID) }
    var themePreset by remember { mutableStateOf(StudioThemePreset.BLENDER) }
    var yaw by remember { mutableFloatStateOf(0.65f) }
    var pitch by remember { mutableFloatStateOf(0.42f) }
    var zoom by remember { mutableFloatStateOf(1.1f) }
    var isPlaying by remember { mutableStateOf(true) }
    var animTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    animTime += dt
                }
                last = now
            }
        }
    }

    val selectedObj = objects.find { it.id == selectedId }
    val updateSelected: ((SceneObject) -> SceneObject) -> Unit = { fn ->
        val idx = objects.indexOfFirst { it.id == selectedId }
        if (idx >= 0) objects[idx] = fn(objects[idx])
    }

    val swatches = listOf(0xFFEA7600L, 0xFF22D3EEL, 0xFF3B82F6L, 0xFFF5B942L, 0xFF22C55EL, 0xFFA855F7L, 0xFFEF4444L, 0xFF94A3B8L)
    val webEngines = remember {
        listOf(
            "PlayCanvas" to "https://playcanvas.com",
            "Three.js" to "https://threejs.org/editor",
            "Blockbench" to "https://web.blockbench.net",
            "SculptGL" to "https://stephaneginier.com/sculptgl",
            "Spline" to "https://spline.design"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(themePreset.bgBottom)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Top Blender Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1F2229), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.ViewInAr, null, tint = Color(0xFFEA7600), modifier = Modifier.size(18.dp))
                Text("NV Blender 3D", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Spacer(Modifier.width(4.dp))
                ViewportShader.entries.forEach { mode ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (shader == mode) Color(0xFFEA7600) else Color(0xFF2E333E),
                        modifier = Modifier
                            .clickable { shader = mode }
                            .padding(horizontal = 1.dp)
                    ) {
                        Text(
                            mode.label,
                            color = if (shader == mode) ObsidianVoid else Color(0xFFE2E8F0),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isPlaying) VerifiedGreen.copy(0.22f) else Color(0xFF2E333E),
                    border = BorderStroke(1.dp, if (isPlaying) VerifiedGreen else Color.Transparent),
                    modifier = Modifier.clickable { isPlaying = !isPlaying }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause Turntable",
                            tint = if (isPlaying) VerifiedGreen else Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(if (isPlaying) "Run" else "Play", color = Color.White, fontSize = 9.sp)
                    }
                }
                OutlinedButton(
                    onClick = {
                        val objText = exportSceneToObj(objects)
                        val folder = File(storage.fsRoot, "Code Projects")
                        folder.mkdirs()
                        val target = File(folder, "nvoc_scene_${objects.size}_objs.obj")
                        storage.writeFileText(target.absolutePath, objText)
                        onToast("✓ Exported ${target.name} to Code Projects")
                    },
                    modifier = Modifier.height(30.dp).testTag("blender_export_obj")
                ) {
                    Icon(Icons.Rounded.Download, null, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Export .OBJ", fontSize = 9.sp)
                }
            }
        }

        // Main Workspace: Hierarchy | 3D Viewport | Inspector
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Left: Scene Outliner + Add Primitive
            Column(
                modifier = Modifier
                    .width(126.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF191C22), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(10.dp))
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Add Mesh", color = Color(0xFF94A3B8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                PrimitiveShape.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { shape ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF262B35),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        val newObj = SceneObject(
                                            id = nextId++,
                                            name = "${shape.label}_${nextId - 1}",
                                            shape = shape,
                                            posX = ((objects.size % 3) - 1) * 1.4f,
                                            posY = if (shape == PrimitiveShape.PLANE) -0.1f else 0.1f,
                                            posZ = ((objects.size / 3) % 2) * -0.8f,
                                            scale = if (shape == PrimitiveShape.PLANE) 1.5f else 0.9f,
                                            rotSpeed = if (shape == PrimitiveShape.PLANE) 0f else 0.45f,
                                            colorHex = swatches[objects.size % swatches.size]
                                        )
                                        objects.add(newObj)
                                        selectedId = newObj.id
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.AddBox, null, tint = Color(0xFFEA7600), modifier = Modifier.size(11.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text(shape.label, color = Color.White, fontSize = 8.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text("Outliner (${objects.size})", color = Color(0xFF94A3B8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    items(objects, key = { it.id }) { obj ->
                        val isSel = obj.id == selectedId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) Color(0x44EA7600) else Color(0xFF232730))
                                .border(1.dp, if (isSel) Color(0xFFEA7600) else Color.Transparent, RoundedCornerShape(6.dp))
                                .clickable { selectedId = obj.id }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(Color(obj.colorHex)))
                            Spacer(Modifier.width(5.dp))
                            Text(obj.name, color = Color.White, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Center: Interactive 3D Canvas Viewport
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.verticalGradient(listOf(themePreset.bgTop, themePreset.bgBottom)))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(10.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            yaw += dragAmount.x * 0.011f
                            pitch = (pitch + dragAmount.y * 0.009f).coerceIn(-1.2f, 1.2f)
                        }
                    }
                    .testTag("blender_3d_viewport")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val fov = size.minDimension * 0.72f * zoom
                    val camDist = 6.2f

                    fun project(p: Vec3): Offset {
                        val rp = rotateVec(p, yaw, pitch)
                        val dz = (camDist - rp.z).coerceAtLeast(1.2f)
                        val factor = fov / dz
                        return Offset(cx + rp.x * factor, cy - rp.y * factor)
                    }

                    // Draw 3D ground grid
                    val gridExtent = 4
                    for (g in -gridExtent..gridExtent) {
                        val gv = g * 0.85f
                        drawLine(themePreset.gridColor, project(Vec3(gv, -0.82f, -gridExtent * 0.85f)), project(Vec3(gv, -0.82f, gridExtent * 0.85f)), 1f)
                        drawLine(themePreset.gridColor, project(Vec3(-gridExtent * 0.85f, -0.82f, gv)), project(Vec3(gridExtent * 0.85f, -0.82f, gv)), 1f)
                    }
                    // X / Y / Z axes
                    drawLine(Color(0xFFEF4444), project(Vec3(0f, -0.8f, 0f)), project(Vec3(2.4f, -0.8f, 0f)), 2.5f)
                    drawLine(Color(0xFF22C55E), project(Vec3(0f, -0.8f, 0f)), project(Vec3(0f, 1.4f, 0f)), 2.5f)
                    drawLine(Color(0xFF3B82F6), project(Vec3(0f, -0.8f, 0f)), project(Vec3(0f, -0.8f, 2.4f)), 2.5f)

                    // Collect & painter-sort faces across all scene objects
                    data class DrawFace(val pts: List<Offset>, val depth: Float, val color: Color, val edge: Color, val isSelected: Boolean)
                    val facesToDraw = ArrayList<DrawFace>(objects.size * 12)
                    val lightDir = Vec3(0.45f, 0.78f, 0.42f)

                    objects.forEach { obj ->
                        val mesh = buildMesh(obj.shape)
                        val objYaw = animTime * obj.rotSpeed
                        val baseColor = Color(obj.colorHex)
                        val isSel = obj.id == selectedId
                        val worldVerts = mesh.vertices.map { v ->
                            val rv = rotateVec(Vec3(v.x * obj.scale, v.y * obj.scale, v.z * obj.scale), objYaw, 0f)
                            Vec3(rv.x + obj.posX, rv.y + obj.posY, rv.z + obj.posZ)
                        }
                        val camVerts = worldVerts.map { rotateVec(it, yaw, pitch) }
                        val projVerts = camVerts.map { cv ->
                            val dz = (camDist - cv.z).coerceAtLeast(1.2f)
                            val f = fov / dz
                            Offset(cx + cv.x * f, cy - cv.y * f)
                        }

                        mesh.faces.forEach { indices ->
                            val depth = indices.map { camVerts[it].z }.average().toFloat()
                            val a = worldVerts[indices[0]]
                            val b = worldVerts[indices[1]]
                            val c = worldVerts[indices[2]]
                            val ux = b.x - a.x; val uy = b.y - a.y; val uz = b.z - a.z
                            val vx = c.x - a.x; val vy = c.y - a.y; val vz = c.z - a.z
                            var nx = uy * vz - uz * vy
                            var ny = uz * vx - ux * vz
                            var nz = ux * vy - uy * vx
                            val len = kotlin.math.sqrt((nx * nx + ny * ny + nz * nz).coerceAtLeast(0.0001f))
                            nx /= len; ny /= len; nz /= len
                            val dot = kotlin.math.abs(nx * lightDir.x + ny * lightDir.y + nz * lightDir.z)
                            val shade = (0.38f + dot * 0.62f).coerceIn(0.3f, 1.15f)
                            val shaded = when (shader) {
                                ViewportShader.SOLID -> Color(
                                    (baseColor.red * shade).coerceIn(0f, 1f),
                                    (baseColor.green * shade).coerceIn(0f, 1f),
                                    (baseColor.blue * shade).coerceIn(0f, 1f),
                                    0.94f
                                )
                                ViewportShader.METALLIC -> Color(
                                    (baseColor.red * shade * 1.12f + 0.14f).coerceIn(0f, 1f),
                                    (baseColor.green * shade * 1.12f + 0.14f).coerceIn(0f, 1f),
                                    (baseColor.blue * shade * 1.15f + 0.18f).coerceIn(0f, 1f),
                                    0.98f
                                )
                                ViewportShader.NEON -> baseColor.copy(alpha = 0.25f)
                                ViewportShader.WIREFRAME -> Color.Transparent
                            }
                            val edge = when {
                                shader == ViewportShader.NEON -> baseColor.copy(alpha = 0.95f)
                                isSel -> Color(0xFFFFB74D)
                                else -> Color(0x66000000)
                            }
                            facesToDraw.add(DrawFace(indices.map { projVerts[it] }, depth, shaded, edge, isSel))
                        }
                    }

                    facesToDraw.sortBy { it.depth }
                    facesToDraw.forEach { df ->
                        val p = Path().apply {
                            df.pts.forEachIndexed { idx, pt ->
                                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                            }
                            close()
                        }
                        if (shader != ViewportShader.WIREFRAME) {
                            drawPath(p, color = df.color)
                        }
                        drawPath(
                            p,
                            color = if (shader == ViewportShader.WIREFRAME && !df.isSelected) Color(0xAA38BDF8) else df.edge,
                            style = Stroke(width = if (df.isSelected) 2f else if (shader == ViewportShader.NEON) 2.2f else 1.1f)
                        )
                    }
                }

                // HUD overlay inside viewport
                Row(
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Drag to orbit • ${objects.size} meshes",
                        color = Color(0xFFE2E8F0),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp,
                        modifier = Modifier.background(Color(0x99000000), RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }

                // Reset Camera + Zoom overlay
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { yaw = 0.65f; pitch = 0.42f; zoom = 1.1f }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset Camera", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    Text("Zoom", color = Color(0xFFCBD5E1), fontSize = 8.sp)
                    Slider(
                        value = zoom,
                        onValueChange = { zoom = it },
                        valueRange = 0.55f..2.1f,
                        modifier = Modifier.width(100.dp)
                    )
                }

                // Viewport theme selector
                Row(
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    StudioThemePreset.entries.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = if (themePreset == preset) Color(0xFFEA7600) else Color(0x88000000),
                            modifier = Modifier.clickable { themePreset = preset }
                        ) {
                            Text(
                                preset.label,
                                color = if (themePreset == preset) ObsidianVoid else Color.White,
                                fontSize = 8.sp,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Right: Object Transform Inspector
            Column(
                modifier = Modifier
                    .width(152.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF191C22), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(10.dp))
                    .padding(7.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (selectedObj != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedObj.name, color = Color(0xFFEA7600), fontWeight = FontWeight.Bold, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Row {
                            IconButton(onClick = {
                                val dup = selectedObj.copy(
                                    id = nextId++,
                                    name = "${selectedObj.shape.label}_${nextId - 1}",
                                    posX = selectedObj.posX + 0.9f
                                )
                                objects.add(dup)
                                selectedId = dup.id
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate", tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
                            }
                            IconButton(onClick = {
                                if (objects.size > 1) {
                                    objects.removeAll { it.id == selectedId }
                                    selectedId = objects.first().id
                                } else {
                                    onToast("Keep at least 1 mesh in scene")
                                }
                            }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color(0xFFFB7185), modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        item {
                            SliderMini("Pos X", selectedObj.posX, -3f..3f) { v -> updateSelected { it.copy(posX = v) } }
                            SliderMini("Pos Y", selectedObj.posY, -1.5f..2.5f) { v -> updateSelected { it.copy(posY = v) } }
                            SliderMini("Pos Z", selectedObj.posZ, -3f..3f) { v -> updateSelected { it.copy(posZ = v) } }
                            SliderMini("Scale", selectedObj.scale, 0.35f..2.4f) { v -> updateSelected { it.copy(scale = v) } }
                            SliderMini("Spin", selectedObj.rotSpeed, 0f..3.0f) { v -> updateSelected { it.copy(rotSpeed = v) } }
                            Spacer(Modifier.height(4.dp))
                            Text("Material Color", color = Color(0xFF94A3B8), fontSize = 8.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                swatches.take(4).forEach { hex ->
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(if (selectedObj.colorHex == hex) 2.dp else 0.dp, Color.White, CircleShape)
                                            .clickable { updateSelected { it.copy(colorHex = hex) } }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                swatches.drop(4).forEach { hex ->
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(if (selectedObj.colorHex == hex) 2.dp else 0.dp, Color.White, CircleShape)
                                            .clickable { updateSelected { it.copy(colorHex = hex) } }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Strip: Pro Cloud 3D Game-Making Engines
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                Text("Web 3D Engines:", color = Color(0xFF94A3B8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            items(webEngines) { (name, url) ->
                FilterChip(
                    selected = false,
                    onClick = { onOpenWebTool(name, url) },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Public, null, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(name, fontSize = 9.sp)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SliderMini(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color(0xFFCBD5E1), fontSize = 8.sp)
            Text(String.format(Locale.US, "%.2f", value), color = MaterialTheme.colorScheme.secondary, fontFamily = JetBrainsMonoFontFamily, fontSize = 8.sp)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range, modifier = Modifier.height(22.dp))
    }
}
