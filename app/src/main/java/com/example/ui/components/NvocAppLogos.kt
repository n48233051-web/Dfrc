package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.BuiltInAppType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Recognizable, crisp multi-color brand-style PC app logos drawn with Canvas vectors
 * so every icon looks sharp at 1K resolution without flat generic silhouettes.
 */
@Composable
fun NvocAppLogo(
    type: BuiltInAppType,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.46f

        when (type) {
            BuiltInAppType.YOUTUBE -> {
                // Iconic Red YouTube rounded rectangle + white play triangle
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFF1A1A), Color(0xFFCC0000))),
                    topLeft = Offset(w * 0.04f, h * 0.17f),
                    size = Size(w * 0.92f, h * 0.66f),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
                )
                val tri = Path().apply {
                    moveTo(w * 0.40f, h * 0.34f)
                    lineTo(w * 0.69f, h * 0.50f)
                    lineTo(w * 0.40f, h * 0.66f)
                    close()
                }
                drawPath(tri, color = Color.White)
            }

            BuiltInAppType.BROWSER -> {
                // Chrome/Edge-style multi-color cosmic globe logo
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(Color(0xFFEA4335), Color(0xFFFBBC05), Color(0xFF34A853), Color(0xFF4285F4), Color(0xFF22D3EE), Color(0xFFEA4335)),
                        center = Offset(cx, cy)
                    ),
                    radius = r,
                    center = Offset(cx, cy)
                )
                drawCircle(color = Color.White, radius = r * 0.48f, center = Offset(cx, cy))
                drawCircle(
                    brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8))),
                    radius = r * 0.38f,
                    center = Offset(cx, cy)
                )
                drawCircle(color = Color.White.copy(alpha = 0.55f), radius = r * 0.12f, center = Offset(cx - r * 0.12f, cy - r * 0.12f))
            }

            BuiltInAppType.FILES -> {
                // Classic golden Windows Explorer folder with white paper tabs
                drawRoundRect(
                    color = Color(0xFFD97706),
                    topLeft = Offset(w * 0.08f, h * 0.18f),
                    size = Size(w * 0.40f, h * 0.24f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawRoundRect(
                    color = Color(0xFFF8FAFC),
                    topLeft = Offset(w * 0.16f, h * 0.27f),
                    size = Size(w * 0.68f, h * 0.42f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B))),
                    topLeft = Offset(w * 0.06f, h * 0.32f),
                    size = Size(w * 0.88f, h * 0.54f),
                    cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
                )
                drawRoundRect(
                    color = Color(0xFF0EA5E9),
                    topLeft = Offset(w * 0.22f, h * 0.62f),
                    size = Size(w * 0.56f, h * 0.12f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
            }

            BuiltInAppType.CODE_STUDIO -> {
                // VS Code inspired folded blue/cyan ribbon emblem
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.2f, w * 0.2f)
                )
                val ribbon = Path().apply {
                    moveTo(w * 0.22f, h * 0.34f)
                    lineTo(w * 0.72f, h * 0.76f)
                    lineTo(w * 0.78f, h * 0.66f)
                    lineTo(w * 0.78f, h * 0.32f)
                    lineTo(w * 0.72f, h * 0.22f)
                    lineTo(w * 0.22f, h * 0.64f)
                }
                drawPath(ribbon, color = Color(0xFF38BDF8), style = Stroke(width = w * 0.11f, cap = StrokeCap.Round))
            }

            BuiltInAppType.APP_INSTALLER -> {
                // Emerald/Gold Store Shield Bag logo
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF10B981), Color(0xFF047857))),
                    topLeft = Offset(w * 0.12f, h * 0.26f),
                    size = Size(w * 0.76f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                drawArc(
                    color = Color(0xFFFDE047),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.30f, h * 0.10f),
                    size = Size(w * 0.40f, h * 0.32f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                )
                // Download arrow inside
                drawLine(Color.White, Offset(cx, h * 0.42f), Offset(cx, h * 0.72f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.36f, h * 0.60f), Offset(cx, h * 0.73f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.64f, h * 0.60f), Offset(cx, h * 0.73f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
            }

            BuiltInAppType.SETTINGS -> {
                // Machined metallic gear with cyan core
                val teeth = 8
                for (i in 0 until teeth) {
                    val a = (i * (360f / teeth)) * (PI / 180f)
                    val tx = cx + cos(a).toFloat() * r * 0.72f
                    val ty = cy + sin(a).toFloat() * r * 0.72f
                    drawCircle(Color(0xFF94A3B8), radius = r * 0.22f, center = Offset(tx, ty))
                }
                drawCircle(
                    brush = Brush.linearGradient(listOf(Color(0xFFE2E8F0), Color(0xFF64748B))),
                    radius = r * 0.76f,
                    center = Offset(cx, cy)
                )
                drawCircle(color = Color(0xFF0F172A), radius = r * 0.36f, center = Offset(cx, cy))
                drawCircle(color = Color(0xFF22D3EE), radius = r * 0.20f, center = Offset(cx, cy))
            }

            BuiltInAppType.TERMINAL -> {
                // Dark console badge with green >_ prompt
                drawRoundRect(
                    color = Color(0xFF0B1120),
                    topLeft = Offset(w * 0.06f, h * 0.14f),
                    size = Size(w * 0.88f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                )
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(w * 0.06f, h * 0.14f),
                    size = Size(w * 0.88f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = Stroke(width = w * 0.05f)
                )
                drawLine(Color(0xFF34D399), Offset(w * 0.24f, h * 0.36f), Offset(w * 0.44f, h * 0.50f), w * 0.09f, StrokeCap.Round)
                drawLine(Color(0xFF34D399), Offset(w * 0.44f, h * 0.50f), Offset(w * 0.24f, h * 0.64f), w * 0.09f, StrokeCap.Round)
                drawLine(Color(0xFFF5B942), Offset(w * 0.52f, h * 0.65f), Offset(w * 0.76f, h * 0.65f), w * 0.09f, StrokeCap.Round)
            }

            BuiltInAppType.MONITOR -> {
                // Task Manager heartbeat oscilloscope card
                drawRoundRect(
                    color = Color(0xFF091A22),
                    topLeft = Offset(w * 0.06f, h * 0.14f),
                    size = Size(w * 0.88f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                )
                val pulse = Path().apply {
                    moveTo(w * 0.12f, h * 0.55f)
                    lineTo(w * 0.32f, h * 0.55f)
                    lineTo(w * 0.42f, h * 0.28f)
                    lineTo(w * 0.55f, h * 0.74f)
                    lineTo(w * 0.66f, h * 0.44f)
                    lineTo(w * 0.74f, h * 0.55f)
                    lineTo(w * 0.88f, h * 0.55f)
                }
                drawPath(pulse, color = Color(0xFF22D3EE), style = Stroke(width = w * 0.08f, cap = StrokeCap.Round))
            }

            BuiltInAppType.CALCULATOR -> {
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(w * 0.14f, h * 0.06f),
                    size = Size(w * 0.72f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.15f, w * 0.15f)
                )
                drawRoundRect(
                    color = Color(0xFF38BDF8),
                    topLeft = Offset(w * 0.24f, h * 0.16f),
                    size = Size(w * 0.52f, h * 0.22f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                val cols = listOf(0.24f, 0.54f)
                val rows = listOf(0.47f, 0.68f)
                rows.forEachIndexed { rIdx, ry ->
                    cols.forEachIndexed { cIdx, rx ->
                        val btnCol = if (rIdx == 1 && cIdx == 1) Color(0xFFF5B942) else Color(0xFF64748B)
                        drawRoundRect(
                            color = btnCol,
                            topLeft = Offset(w * rx, h * ry),
                            size = Size(w * 0.22f, h * 0.15f),
                            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                        )
                    }
                }
            }

            BuiltInAppType.PAINT -> {
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF22C55E), Color(0xFF3B82F6), Color(0xFFA855F7), Color(0xFFEF4444))
                    ),
                    radius = r,
                    center = Offset(cx, cy)
                )
                drawCircle(Color(0xFF0F172A), radius = r * 0.28f, center = Offset(cx + r * 0.26f, cy + r * 0.22f))
                drawCircle(Color.White, radius = r * 0.18f, center = Offset(cx - r * 0.28f, cy - r * 0.22f))
            }

            BuiltInAppType.NOTES -> {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFEAB308))),
                    topLeft = Offset(w * 0.10f, h * 0.10f),
                    size = Size(w * 0.80f, h * 0.80f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                listOf(0.32f, 0.50f, 0.68f).forEach { y ->
                    drawLine(Color(0xFF713F12), Offset(w * 0.24f, h * y), Offset(w * 0.76f, h * y), w * 0.07f, StrokeCap.Round)
                }
            }

            BuiltInAppType.CLOCK -> {
                drawCircle(Color(0xFF0F172A), radius = r, center = Offset(cx, cy))
                drawCircle(Color(0xFFF5B942), radius = r, center = Offset(cx, cy), style = Stroke(width = w * 0.07f))
                drawLine(Color.White, Offset(cx, cy), Offset(cx, h * 0.24f), w * 0.08f, StrokeCap.Round)
                drawLine(Color(0xFF22D3EE), Offset(cx, cy), Offset(w * 0.70f, h * 0.54f), w * 0.06f, StrokeCap.Round)
                drawCircle(Color(0xFFFB7185), radius = w * 0.07f, center = Offset(cx, cy))
            }

            BuiltInAppType.CALENDAR -> {
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.10f, h * 0.14f),
                    size = Size(w * 0.80f, h * 0.74f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                drawRoundRect(
                    color = Color(0xFFEF4444),
                    topLeft = Offset(w * 0.10f, h * 0.14f),
                    size = Size(w * 0.80f, h * 0.24f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                listOf(0.28f, 0.50f, 0.72f).forEach { rx ->
                    drawCircle(Color(0xFF0F172A), radius = w * 0.06f, center = Offset(w * rx, h * 0.56f))
                    drawCircle(Color(0xFF3B82F6), radius = w * 0.06f, center = Offset(w * rx, h * 0.74f))
                }
            }

            BuiltInAppType.ARCADE -> {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFFEC4899))),
                    topLeft = Offset(w * 0.06f, h * 0.22f),
                    size = Size(w * 0.88f, h * 0.58f),
                    cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
                )
                drawLine(Color.White, Offset(w * 0.28f, h * 0.42f), Offset(w * 0.28f, h * 0.60f), w * 0.07f, StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.19f, h * 0.51f), Offset(w * 0.37f, h * 0.51f), w * 0.07f, StrokeCap.Round)
                drawCircle(Color(0xFFFDE047), radius = w * 0.06f, center = Offset(w * 0.64f, h * 0.46f))
                drawCircle(Color(0xFF22D3EE), radius = w * 0.06f, center = Offset(w * 0.74f, h * 0.56f))
            }

            BuiltInAppType.FEATURE_HUB -> {
                // Gold + Cyan Diamond Matrix (5,200+ Features Hub!)
                val diamond = Path().apply {
                    moveTo(cx, h * 0.06f)
                    lineTo(w * 0.92f, cy)
                    lineTo(cx, h * 0.94f)
                    lineTo(w * 0.08f, cy)
                    close()
                }
                drawPath(diamond, brush = Brush.linearGradient(listOf(Color(0xFFF5B942), Color(0xFF22D3EE))))
                drawCircle(Color(0xFF060912), radius = r * 0.35f, center = Offset(cx, cy))
                drawCircle(Color.White, radius = r * 0.16f, center = Offset(cx, cy))
            }

            BuiltInAppType.PACKAGE_INSPECTOR -> {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF3DDC84), Color(0xFF0EA5E9))),
                    topLeft = Offset(w * 0.12f, h * 0.12f),
                    size = Size(w * 0.76f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
                drawCircle(Color(0xFF07111E), radius = r * 0.34f, center = Offset(cx, cy))
                drawCircle(Color.White, radius = r * 0.14f, center = Offset(cx, cy))
            }

            BuiltInAppType.WEB_APP, BuiltInAppType.CODE_APP -> {
                drawCircle(
                    brush = Brush.linearGradient(listOf(Color(0xFF22D3EE), Color(0xFF6366F1))),
                    radius = r,
                    center = Offset(cx, cy)
                )
                drawCircle(Color.White, radius = r * 0.58f, center = Offset(cx, cy), style = Stroke(width = w * 0.06f))
                drawOval(
                    color = Color.White,
                    topLeft = Offset(cx - r * 0.30f, cy - r * 0.58f),
                    size = Size(r * 0.60f, r * 1.16f),
                    style = Stroke(width = w * 0.05f)
                )
            }
        }
    }
}
