package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.CursorShapeKind
import com.example.data.CursorSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DesktopCursorOverlay(
    xPx: Float,
    yPx: Float,
    scale: Float,
    spec: CursorSpec,
    clicking: Boolean
) {
    val sizePx = (28f * scale)
    Canvas(
        modifier = Modifier
            .offset { IntOffset(xPx.roundToInt() - 3, yPx.roundToInt() - 3) }
            .size(44.dp)
    ) {
        if (clicking) {
            drawCircle(
                color = spec.glowColor.copy(alpha = 0.42f),
                radius = sizePx * 0.85f,
                center = Offset(6f, 6f)
            )
            drawCircle(
                color = spec.strokeColor.copy(alpha = 0.7f),
                radius = sizePx * 0.65f,
                center = Offset(6f, 6f),
                style = Stroke(width = 2.2f)
            )
        }
        drawCursorShape(spec = spec, origin = Offset(3f, 3f), s = sizePx)
    }
}

@Composable
fun CursorPreviewBadge(
    spec: CursorSpec,
    modifier: Modifier = Modifier,
    size: Dp = 30.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension * 0.78f
        val origin = Offset(this.size.width * 0.16f, this.size.height * 0.10f)
        drawCursorShape(spec = spec, origin = origin, s = s)
    }
}

private fun DrawScope.drawCursorShape(spec: CursorSpec, origin: Offset, s: Float) {
    val ox = origin.x
    val oy = origin.y
    if (spec.hasGlow) {
        drawCircle(
            color = spec.glowColor.copy(alpha = 0.25f),
            radius = s * 0.62f,
            center = Offset(ox + s * 0.25f, oy + s * 0.25f)
        )
    }

    when (spec.shape) {
        CursorShapeKind.CLASSIC_ARROW -> {
            val p = Path().apply {
                moveTo(ox, oy)
                lineTo(ox, oy + s * 0.90f)
                lineTo(ox + s * 0.27f, oy + s * 0.66f)
                lineTo(ox + s * 0.46f, oy + s * 1.02f)
                lineTo(ox + s * 0.62f, oy + s * 0.94f)
                lineTo(ox + s * 0.42f, oy + s * 0.58f)
                lineTo(ox + s * 0.75f, oy + s * 0.58f)
                close()
            }
            drawPath(p, color = spec.fillColor)
            drawPath(p, color = spec.strokeColor, style = Stroke(width = 2.0f))
        }
        CursorShapeKind.SLEEK_DART -> {
            val p = Path().apply {
                moveTo(ox, oy)
                lineTo(ox + s * 0.30f, oy + s * 0.92f)
                lineTo(ox + s * 0.44f, oy + s * 0.44f)
                lineTo(ox + s * 0.92f, oy + s * 0.30f)
                close()
            }
            drawPath(p, color = spec.fillColor)
            drawPath(p, color = spec.strokeColor, style = Stroke(width = 2.0f))
        }
        CursorShapeKind.HOLLOW_DELTA -> {
            val p = Path().apply {
                moveTo(ox, oy)
                lineTo(ox + s * 0.16f, oy + s * 0.88f)
                lineTo(ox + s * 0.40f, oy + s * 0.54f)
                lineTo(ox + s * 0.82f, oy + s * 0.42f)
                close()
            }
            drawPath(p, color = spec.fillColor)
            drawPath(p, color = spec.strokeColor, style = Stroke(width = 2.6f))
        }
        CursorShapeKind.CROSSHAIR_PRO -> {
            val cx = ox + s * 0.35f
            val cy = oy + s * 0.35f
            val r = s * 0.35f
            drawLine(spec.fillColor, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 2.4f)
            drawLine(spec.fillColor, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 2.4f)
            drawCircle(spec.strokeColor, radius = r * 0.65f, center = Offset(cx, cy), style = Stroke(width = 1.8f))
            drawCircle(spec.fillColor, radius = 2.5f, center = Offset(cx, cy))
        }
        CursorShapeKind.SNIPER_RING -> {
            val cx = ox + s * 0.36f
            val cy = oy + s * 0.36f
            val r = s * 0.36f
            drawCircle(spec.fillColor, radius = r, center = Offset(cx, cy), style = Stroke(width = 2.2f))
            drawCircle(spec.strokeColor, radius = r * 0.45f, center = Offset(cx, cy), style = Stroke(width = 1.5f))
            drawCircle(spec.fillColor, radius = 3.2f, center = Offset(cx, cy))
        }
        CursorShapeKind.DIAMOND_POINT -> {
            val p = Path().apply {
                moveTo(ox, oy)
                lineTo(ox + s * 0.52f, oy + s * 0.16f)
                lineTo(ox + s * 0.68f, oy + s * 0.68f)
                lineTo(ox + s * 0.16f, oy + s * 0.52f)
                close()
            }
            drawPath(p, color = spec.fillColor)
            drawPath(p, color = spec.strokeColor, style = Stroke(width = 2.0f))
        }
        CursorShapeKind.PLASMA_ORB -> {
            val c = Offset(ox + s * 0.3f, oy + s * 0.3f)
            drawCircle(spec.glowColor.copy(alpha = 0.35f), radius = s * 0.42f, center = c)
            drawCircle(spec.fillColor, radius = s * 0.24f, center = c)
            drawCircle(spec.strokeColor, radius = s * 0.10f, center = c)
        }
        CursorShapeKind.RING_DOT -> {
            val c = Offset(ox + s * 0.32f, oy + s * 0.32f)
            drawCircle(spec.fillColor, radius = s * 0.32f, center = c, style = Stroke(width = 2.8f))
            drawCircle(spec.strokeColor, radius = s * 0.10f, center = c)
        }
        CursorShapeKind.NOVA_STAR -> {
            val cx = ox + s * 0.32f
            val cy = oy + s * 0.32f
            val p = Path()
            for (i in 0 until 8) {
                val r = if (i % 2 == 0) s * 0.44f else s * 0.16f
                val a = (i * 45.0) * (PI / 180.0)
                val px = cx + cos(a).toFloat() * r
                val py = cy + sin(a).toFloat() * r
                if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
            }
            p.close()
            drawPath(p, color = spec.fillColor)
            drawPath(p, color = spec.strokeColor, style = Stroke(width = 1.6f))
        }
        CursorShapeKind.KATANA_TIP -> {
            val p = Path().apply {
                moveTo(ox, oy)
                lineTo(ox + s * 0.72f, oy + s * 0.56f)
                lineTo(ox + s * 0.48f, oy + s * 0.68f)
                lineTo(ox + s * 0.28f, oy + s * 0.90f)
                close()
            }
            drawPath(p, color = spec.fillColor)
            drawPath(p, color = spec.strokeColor, style = Stroke(width = 1.8f))
        }
        CursorShapeKind.PIXEL_ARROW -> {
            // Crisp stepped retro pixel arrow
            val u = s * 0.14f
            listOf(
                0f to 0f, 0f to 1f, 1f to 1f, 0f to 2f, 1f to 2f, 2f to 2f,
                0f to 3f, 1f to 3f, 2f to 3f, 3f to 3f,
                0f to 4f, 1f to 4f, 2f to 4f, 3f to 4f, 4f to 4f,
                0f to 5f, 1f to 5f, 2f to 5f, 2f to 6f, 3f to 6f
            ).forEach { (gx, gy) ->
                drawRect(
                    color = spec.fillColor,
                    topLeft = Offset(ox + gx * u, oy + gy * u),
                    size = Size(u + 0.5f, u + 0.5f)
                )
            }
        }
        CursorShapeKind.HEX_POINTER -> {
            val p = Path().apply {
                moveTo(ox, oy)
                lineTo(ox + s * 0.46f, oy + s * 0.10f)
                lineTo(ox + s * 0.62f, oy + s * 0.46f)
                lineTo(ox + s * 0.46f, oy + s * 0.62f)
                lineTo(ox + s * 0.10f, oy + s * 0.46f)
                close()
            }
            drawPath(p, color = spec.fillColor)
            drawPath(p, color = spec.strokeColor, style = Stroke(width = 2.0f))
        }
        CursorShapeKind.BLACK_HOLE_CORE -> {
            val c = Offset(ox + s * 0.34f, oy + s * 0.34f)
            drawCircle(spec.fillColor.copy(alpha = 0.65f), radius = s * 0.42f, center = c, style = Stroke(width = 3.2f))
            drawCircle(Color(0xFF04060D), radius = s * 0.24f, center = c)
            drawCircle(spec.strokeColor, radius = s * 0.26f, center = c, style = Stroke(width = 1.4f))
        }
        CursorShapeKind.LION_CLAW -> {
            val p = Path().apply {
                moveTo(ox, oy)
                lineTo(ox + s * 0.78f, oy + s * 0.28f)
                lineTo(ox + s * 0.48f, oy + s * 0.46f)
                lineTo(ox + s * 0.68f, oy + s * 0.78f)
                lineTo(ox + s * 0.32f, oy + s * 0.58f)
                lineTo(ox + s * 0.14f, oy + s * 0.88f)
                close()
            }
            drawPath(p, color = spec.fillColor)
            drawPath(p, color = spec.strokeColor, style = Stroke(width = 1.8f))
        }
    }
}
