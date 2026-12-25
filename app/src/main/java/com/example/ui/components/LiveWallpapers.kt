package com.example.ui.components

import androidx.core.net.toUri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.WallpaperCatalog
import com.example.data.WallpaperEngine
import com.example.data.WallpaperSpec
import com.example.model.AccentPreset
import com.example.ui.theme.ObsidianVoid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun NvocWallpaperLayer(
    wallpaperId: String,
    customUri: String?,
    accent: AccentPreset,
    modifier: Modifier = Modifier
) {
    if (wallpaperId == "custom_uri" && !customUri.isNullOrBlank()) {
        AsyncImage(
            model = customUri.toUri(),
            contentDescription = "Custom NVOC Wallpaper",
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    val spec = remember(wallpaperId) { WallpaperCatalog.findById(wallpaperId) }
    RenderWallpaperSpec(spec = spec, accent = accent, isThumbnail = false, modifier = modifier)
}

@Composable
fun WallpaperThumbnail(
    spec: WallpaperSpec,
    modifier: Modifier = Modifier
) {
    if (spec.engine == WallpaperEngine.STATIC_DRAWABLE && spec.resId != null) {
        val preview = if (LocalInspectionMode.current) painterResource(spec.resId) else null
        AsyncImage(
            model = spec.resId,
            contentDescription = spec.title,
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
    } else {
        Canvas(modifier = modifier.fillMaxSize()) {
            drawProceduralWallpaper(spec, phase = 0.35f)
        }
    }
}

@Composable
private fun RenderWallpaperSpec(
    spec: WallpaperSpec,
    accent: AccentPreset,
    isThumbnail: Boolean,
    modifier: Modifier = Modifier
) {
    if (spec.engine == WallpaperEngine.STATIC_DRAWABLE && spec.resId != null) {
        val preview = if (LocalInspectionMode.current) painterResource(spec.resId) else null
        AsyncImage(
            model = spec.resId,
            contentDescription = spec.title,
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    if (spec.isLive && !isThumbnail) {
        val inf = rememberInfiniteTransition(label = "wp_live_${spec.id}")
        val t by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(7200, easing = LinearEasing), RepeatMode.Restart),
            label = "phase"
        )
        Canvas(modifier = modifier.fillMaxSize().background(ObsidianVoid)) {
            drawProceduralWallpaper(spec.copy(primaryColor = spec.primaryColor, secondaryColor = spec.secondaryColor), phase = t)
        }
    } else {
        Canvas(modifier = modifier.fillMaxSize()) {
            drawProceduralWallpaper(spec, phase = 0.4f)
        }
    }
}

private fun DrawScope.drawProceduralWallpaper(spec: WallpaperSpec, phase: Float) {
    val w = size.width
    val h = size.height
    val m = size.minDimension
    val p1 = spec.primaryColor
    val p2 = spec.secondaryColor
    val angle = phase * 360f
    val rad = phase * (2f * PI).toFloat()

    // Base atmospheric gradient
    drawRect(
        brush = Brush.verticalGradient(listOf(spec.bgTop, spec.bgBottom, Color(0xFF020408)))
    )

    when (spec.engine) {
        WallpaperEngine.LIVE_BLACK_HOLE, WallpaperEngine.PROC_ORBIT_RINGS -> {
            val cx = w * 0.60f
            val cy = h * 0.46f
            drawCircle(
                brush = Brush.radialGradient(listOf(p1.copy(0.32f), p2.copy(0.16f), Color.Transparent), Offset(cx, cy), m * 0.68f),
                radius = m * 0.68f, center = Offset(cx, cy)
            )
            rotate(angle, pivot = Offset(cx, cy)) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(Color.Transparent, p2, p1, Color.White.copy(0.75f), Color.Transparent), Offset(cx, cy)),
                    startAngle = 0f, sweepAngle = 360f, useCenter = false,
                    topLeft = Offset(cx - m * 0.36f, cy - m * 0.20f),
                    size = Size(m * 0.72f, m * 0.40f),
                    style = Stroke(width = m * 0.045f, cap = StrokeCap.Round)
                )
            }
            rotate(-angle * 1.3f, pivot = Offset(cx, cy)) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(p1, Color.Transparent, p2, Color.White, p1), Offset(cx, cy)),
                    startAngle = 0f, sweepAngle = 280f, useCenter = false,
                    topLeft = Offset(cx - m * 0.23f, cy - m * 0.23f),
                    size = Size(m * 0.46f, m * 0.46f),
                    style = Stroke(width = m * 0.022f, cap = StrokeCap.Round)
                )
            }
            drawCircle(Color(0xFF020307), radius = m * 0.155f, center = Offset(cx, cy))
            drawCircle(p1.copy(0.8f), radius = m * 0.16f, center = Offset(cx, cy), style = Stroke(width = 2.8f))
        }

        WallpaperEngine.LIVE_CYBER_GRID, WallpaperEngine.PROC_MESH_GRID -> {
            val horizonY = h * 0.48f
            drawCircle(
                brush = Brush.radialGradient(listOf(p1.copy(0.55f), p2.copy(0.20f), Color.Transparent), Offset(w * 0.5f, horizonY), m * 0.38f),
                radius = m * 0.38f, center = Offset(w * 0.5f, horizonY)
            )
            for (i in -9..9) {
                drawLine(p2.copy(0.28f), Offset(w * 0.5f + i * 20f, horizonY), Offset(w * 0.5f + i * 165f, h), 1.5f)
            }
            for (j in 0..10) {
                val t = ((j + phase) % 10f) / 10f
                val y = horizonY + t * t * (h - horizonY)
                drawLine(p1.copy(0.14f + t * 0.38f), Offset(0f, y), Offset(w, y), 1.2f + t * 1.4f)
            }
        }

        WallpaperEngine.LIVE_STARFIELD, WallpaperEngine.LIVE_NEBULA_DRIFT -> {
            val rng = Random(spec.seed + 77)
            val cx = w * 0.5f
            val cy = h * 0.5f
            for (i in 0 until 85) {
                val dx = rng.nextFloat() * 2f - 1f
                val dy = rng.nextFloat() * 2f - 1f
                val z0 = rng.nextFloat()
                val z = ((z0 - phase) % 1f + 1f) % 1f
                val sc = 1f - z
                val px = cx + dx * cx * (sc * 1.35f + 0.08f)
                val py = cy + dy * cy * (sc * 1.35f + 0.08f)
                drawCircle(
                    color = if (i % 6 == 0) p1.copy(sc) else if (i % 4 == 0) p2.copy(sc) else Color.White.copy(sc * 0.85f),
                    radius = 0.8f + sc * 2.8f,
                    center = Offset(px, py)
                )
            }
            if (spec.engine == WallpaperEngine.LIVE_NEBULA_DRIFT) {
                drawCircle(
                    brush = Brush.radialGradient(listOf(p1.copy(0.26f), Color.Transparent), Offset(w * (0.3f + phase * 0.3f), h * 0.42f), m * 0.5f),
                    radius = m * 0.5f, center = Offset(w * (0.3f + phase * 0.3f), h * 0.42f)
                )
            }
        }

        WallpaperEngine.LIVE_AURORA, WallpaperEngine.PROC_PRISM_WAVES -> {
            listOf(p2.copy(0.28f), p1.copy(0.22f), p2.copy(0.14f)).forEachIndexed { bi, col ->
                val path = Path().apply {
                    moveTo(0f, h)
                    val steps = 24
                    val baseY = h * (0.34f + bi * 0.16f)
                    for (i in 0..steps) {
                        val x = w * (i.toFloat() / steps)
                        val wave = sin(rad + i * 0.38f + bi * 1.6f) * m * 0.08f
                        lineTo(x, baseY + wave)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(path, brush = Brush.verticalGradient(listOf(col, Color.Transparent), startY = h * 0.2f, endY = h))
            }
        }

        WallpaperEngine.LIVE_MATRIX_RAIN -> {
            val cols = 22
            val rng = Random(13)
            for (c in 0 until cols) {
                val x = (c + 0.5f) * (w / cols)
                val speedOffset = rng.nextFloat()
                val headY = (((phase + speedOffset) % 1f) * (h + m * 0.3f)) - m * 0.15f
                drawLine(
                    brush = Brush.verticalGradient(listOf(Color.Transparent, p1.copy(0.75f), Color.White), startY = headY - m * 0.28f, endY = headY),
                    start = Offset(x, headY - m * 0.28f),
                    end = Offset(x, headY),
                    strokeWidth = 3f
                )
            }
        }

        WallpaperEngine.LIVE_SOLAR_RINGS, WallpaperEngine.LIVE_HEX_PULSE -> {
            val cx = w * 0.55f
            val cy = h * 0.48f
            for (i in 1..5) {
                val rr = m * (0.12f * i) + sin(rad + i) * 12f
                drawCircle(
                    color = if (i % 2 == 0) p1.copy(0.45f / i + 0.1f) else p2.copy(0.45f / i + 0.1f),
                    radius = rr,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3f + (5 - i))
                )
            }
        }

        WallpaperEngine.LIVE_GALAXY_SPIRAL -> {
            val cx = w * 0.54f
            val cy = h * 0.49f
            // Deep space nebula backdrop glow
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(p1.copy(0.36f), p2.copy(0.18f), Color.Transparent),
                    Offset(cx, cy),
                    m * 0.85f
                ),
                radius = m * 0.85f,
                center = Offset(cx, cy)
            )
            // Twinkling background stars
            val rng = Random(spec.seed + 19)
            for (s in 0 until 75) {
                val sx = rng.nextFloat() * w
                val sy = rng.nextFloat() * h
                val twinkle = 0.25f + 0.75f * (0.5f + 0.5f * sin(rad * 2f + s))
                drawCircle(
                    color = if (s % 5 == 0) p2.copy(twinkle * 0.9f) else Color.White.copy(twinkle * 0.72f),
                    radius = 0.8f + rng.nextFloat() * 1.9f,
                    center = Offset(sx, sy)
                )
            }
            // Rotating spiral galaxy arms
            rotate(angle * 0.5f, pivot = Offset(cx, cy)) {
                val armCount = 4
                for (arm in 0 until armCount) {
                    val baseAngle = arm * (2f * PI.toFloat() / armCount)
                    for (k in 1..42) {
                        val frac = k / 42f
                        val rDist = frac * m * 0.56f
                        val theta = baseAngle + frac * 3.7f
                        val px = cx + cos(theta) * rDist
                        val py = cy + sin(theta) * rDist * 0.62f
                        val col = if (k % 2 == 0) p1 else p2
                        drawCircle(
                            color = col.copy(alpha = (1f - frac * 0.65f) * 0.75f),
                            radius = (1f - frac * 0.55f) * (m * 0.028f) + 1.5f,
                            center = Offset(px, py)
                        )
                    }
                }
            }
            // Bright galactic core
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, p1, p2.copy(0.4f), Color.Transparent), Offset(cx, cy), m * 0.14f),
                radius = m * 0.14f,
                center = Offset(cx, cy)
            )
        }

        WallpaperEngine.LIVE_WORMHOLE -> {
            val cx = w * 0.52f
            val cy = h * 0.50f
            drawCircle(
                brush = Brush.radialGradient(listOf(p2.copy(0.32f), p1.copy(0.18f), Color.Transparent), Offset(cx, cy), m * 0.82f),
                radius = m * 0.82f,
                center = Offset(cx, cy)
            )
            val ringCount = 12
            for (i in 0 until ringCount) {
                val t = ((i + phase * 3f) % ringCount) / ringCount
                val radiusX = m * (0.04f + t * t * 0.85f)
                val radiusY = radiusX * 0.62f
                val alpha = (1f - (t - 0.5f) * (t - 0.5f) * 3.6f).coerceIn(0.08f, 0.82f)
                rotate(sin(rad + i * 0.4f) * 14f, pivot = Offset(cx, cy)) {
                    drawOval(
                        color = if (i % 2 == 0) p1.copy(alpha) else p2.copy(alpha),
                        topLeft = Offset(cx - radiusX, cy - radiusY),
                        size = Size(radiusX * 2f, radiusY * 2f),
                        style = Stroke(width = 1.6f + t * 3.8f)
                    )
                }
            }
            drawCircle(Color(0xFF020108), radius = m * 0.065f, center = Offset(cx, cy))
            drawCircle(p2.copy(0.85f), radius = m * 0.07f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
        }

        WallpaperEngine.LIVE_COSMIC_DUST -> {
            val rng = Random(spec.seed + 313)
            // Three drifting nebula clouds
            listOf(
                Triple(0.28f + sin(rad) * 0.07f, 0.36f, p1.copy(0.28f)),
                Triple(0.72f + cos(rad) * 0.06f, 0.62f, p2.copy(0.26f)),
                Triple(0.50f, 0.48f + sin(rad * 0.5f) * 0.05f, p1.copy(0.16f))
            ).forEach { (fx, fy, col) ->
                val center = Offset(w * fx, h * fy)
                drawCircle(
                    brush = Brush.radialGradient(listOf(col, Color.Transparent), center, m * 0.55f),
                    radius = m * 0.55f,
                    center = center
                )
            }
            // Layered drifting stardust particles
            for (i in 0 until 95) {
                val bx = rng.nextFloat() * w
                val by = rng.nextFloat() * h
                val speed = 0.25f + rng.nextFloat() * 0.75f
                val px = (bx + phase * w * speed) % w
                val py = (by + sin(rad + i * 0.45f) * 18f + h) % h
                val rDot = 1.0f + rng.nextFloat() * 3.0f
                val col = when (i % 4) {
                    0 -> p1.copy(0.82f)
                    1 -> p2.copy(0.78f)
                    else -> Color.White.copy(0.45f + rng.nextFloat() * 0.45f)
                }
                drawCircle(col, radius = rDot, center = Offset(px, py))
            }
        }

        WallpaperEngine.LIVE_PULSAR_NEBULA -> {
            val cx = w * 0.55f
            val cy = h * 0.46f
            val pulse = 0.85f + 0.2f * sin(rad * 2f)
            // Twin cosmic pulsar jets
            rotate(angle * 0.35f - 28f, pivot = Offset(cx, cy)) {
                drawLine(
                    brush = Brush.linearGradient(listOf(Color.Transparent, p2.copy(0.55f), Color.White, p1.copy(0.55f), Color.Transparent), Offset(cx - m * 0.75f, cy), Offset(cx + m * 0.75f, cy)),
                    start = Offset(cx - m * 0.75f, cy),
                    end = Offset(cx + m * 0.75f, cy),
                    strokeWidth = m * 0.045f * pulse,
                    cap = StrokeCap.Round
                )
            }
            // Shockwave rings
            for (k in 1..4) {
                val frac = ((k / 4f) + phase) % 1f
                drawCircle(
                    color = (if (k % 2 == 0) p1 else p2).copy((1f - frac) * 0.52f),
                    radius = frac * m * 0.58f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.6f)
                )
            }
            // Glowing nebula cloud & neutron star core
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, p2.copy(0.85f), p1.copy(0.35f), Color.Transparent), Offset(cx, cy), m * 0.28f * pulse),
                radius = m * 0.28f * pulse,
                center = Offset(cx, cy)
            )
            // Ambient stars
            val rng = Random(spec.seed + 99)
            for (i in 0 until 55) {
                drawCircle(Color.White.copy(0.35f + rng.nextFloat() * 0.55f), 0.9f + rng.nextFloat() * 1.5f, Offset(rng.nextFloat() * w, rng.nextFloat() * h))
            }
        }

        WallpaperEngine.LIVE_AURORA_X_CURTAIN -> {
            // Futuristic deep navy sky + silky flowing northern-lights curtains
            drawRect(brush = Brush.verticalGradient(listOf(Color(0xFF030612), Color(0xFF070C20), Color(0xFF02040C))))
            val rng = Random(spec.seed + 77)
            for (i in 0 until 65) {
                val twinkle = 0.25f + 0.75f * (0.5f + 0.5f * sin(rad * 1.8f + i))
                drawCircle(Color.White.copy(twinkle * 0.65f), 0.8f + rng.nextFloat() * 1.6f, Offset(rng.nextFloat() * w, rng.nextFloat() * h * 0.62f))
            }
            val layers = listOf(
                Triple(0.28f, p2.copy(0.42f), 0.0f),
                Triple(0.40f, p1.copy(0.46f), 1.7f),
                Triple(0.52f, Color(0xFF2EE6A6).copy(0.28f), 3.3f)
            )
            layers.forEach { (baseFrac, col, phaseShift) ->
                val path = Path().apply {
                    moveTo(0f, h)
                    val steps = 28
                    for (i in 0..steps) {
                        val x = w * (i.toFloat() / steps)
                        val wave = sin(rad + i * 0.32f + phaseShift) * m * 0.09f +
                            cos(rad * 0.5f + i * 0.19f + phaseShift) * m * 0.04f
                        lineTo(x, h * baseFrac + wave)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        listOf(col, col.copy(alpha = 0.12f), Color.Transparent),
                        startY = h * (baseFrac - 0.14f),
                        endY = h * 0.92f
                    )
                )
            }
            // Subtle glowing horizon orb
            drawCircle(
                brush = Brush.radialGradient(listOf(p1.copy(0.22f), p2.copy(0.10f), Color.Transparent), Offset(w * 0.5f, h * 0.88f), m * 0.65f),
                radius = m * 0.65f,
                center = Offset(w * 0.5f, h * 0.88f)
            )
        }

        WallpaperEngine.LIVE_AURORA_SILK_GRID -> {
            drawRect(brush = Brush.linearGradient(listOf(Color(0xFF030716), Color(0xFF0A102A), Color(0xFF03040E))))
            val cx = w * 0.5f
            val cy = h * 0.44f
            drawCircle(
                brush = Brush.radialGradient(listOf(p1.copy(0.32f), p2.copy(0.18f), Color.Transparent), Offset(cx, cy), m * 0.72f),
                radius = m * 0.72f,
                center = Offset(cx, cy)
            )
            // Soft perspective aurora horizon grid
            val hz = h * 0.54f
            for (i in -8..8) {
                drawLine(p1.copy(0.14f), Offset(cx + i * 16f, hz), Offset(cx + i * 185f, h), 1.3f)
            }
            for (j in 0..8) {
                val t = ((j + phase) % 8f) / 8f
                val y = hz + t * t * (h - hz)
                drawLine(p2.copy(0.12f + t * 0.24f), Offset(0f, y), Offset(w, y), 1.2f)
            }
            // Floating luminous aurora ribbons
            val wavePath = Path().apply {
                for (i in 0..30) {
                    val x = w * (i / 30f)
                    val y = h * 0.34f + sin(rad + i * 0.30f) * m * 0.08f
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            drawPath(wavePath, brush = Brush.horizontalGradient(listOf(p2.copy(0.15f), p1.copy(0.75f), p2.copy(0.75f), p1.copy(0.15f))), style = Stroke(width = m * 0.03f, cap = StrokeCap.Round))
        }

        WallpaperEngine.PROC_RADIAL_HORIZON -> {
            val cx = w * (0.35f + (spec.seed % 5) * 0.08f)
            val cy = h * 0.48f
            drawCircle(
                brush = Brush.radialGradient(listOf(p1.copy(0.55f), p2.copy(0.22f), Color.Transparent), Offset(cx, cy), m * 0.72f),
                radius = m * 0.72f, center = Offset(cx, cy)
            )
            drawCircle(p1.copy(0.38f), radius = m * 0.24f, center = Offset(cx, cy), style = Stroke(width = 2.4f))
        }

        WallpaperEngine.PROC_DIAGONAL_SILK -> {
            drawRect(brush = Brush.linearGradient(listOf(spec.bgTop, p1.copy(0.35f), p2.copy(0.28f), spec.bgBottom), Offset.Zero, Offset(w, h)))
            val path = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.35f, h * 0.25f, w * 0.65f, h * 0.85f, w, h * 0.30f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(path, brush = Brush.linearGradient(listOf(p1.copy(0.35f), p2.copy(0.20f))))
        }

        WallpaperEngine.PROC_MOUNTAIN_LAYERS -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(p1.copy(0.75f), p2.copy(0.25f), Color.Transparent), Offset(w * 0.62f, h * 0.36f), m * 0.36f),
                radius = m * 0.36f, center = Offset(w * 0.62f, h * 0.36f)
            )
            listOf(0.56f to p2.copy(0.25f), 0.70f to p1.copy(0.18f), 0.84f to Color(0xCC060912)).forEachIndexed { li, (base, col) ->
                val p = Path().apply {
                    moveTo(0f, h)
                    val peaks = 6
                    for (k in 0..peaks) {
                        val px = w * (k.toFloat() / peaks)
                        val py = h * (base - ((k + li + spec.seed) % 3) * 0.08f)
                        lineTo(px, py)
                    }
                    lineTo(w, h); close()
                }
                drawPath(p, color = col)
            }
        }

        WallpaperEngine.PROC_DUAL_GLOW -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(p1.copy(0.45f), Color.Transparent), Offset(w * 0.26f, h * 0.30f), m * 0.62f),
                radius = m * 0.62f, center = Offset(w * 0.26f, h * 0.30f)
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(p2.copy(0.48f), Color.Transparent), Offset(w * 0.76f, h * 0.72f), m * 0.64f),
                radius = m * 0.64f, center = Offset(w * 0.76f, h * 0.72f)
            )
        }

        else -> {
            drawRect(brush = Brush.linearGradient(listOf(p1.copy(0.3f), p2.copy(0.3f))))
        }
    }
}
