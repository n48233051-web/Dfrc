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
