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

            BuiltInAppType.POKI_GAMES -> {
                // Playful teal-cyan Poki emblem with game smile & eyes
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF00838F))),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
                )
                drawCircle(Color.White, radius = w * 0.09f, center = Offset(w * 0.34f, h * 0.40f))
                drawCircle(Color.White, radius = w * 0.09f, center = Offset(w * 0.66f, h * 0.40f))
                drawCircle(Color(0xFF082F49), radius = w * 0.045f, center = Offset(w * 0.35f, h * 0.40f))
                drawCircle(Color(0xFF082F49), radius = w * 0.045f, center = Offset(w * 0.65f, h * 0.40f))
                drawArc(
                    color = Color.White,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.36f),
                    size = Size(w * 0.52f, h * 0.40f),
                    style = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
                )
            }

            BuiltInAppType.BGAMES -> {
                // Vibrant orange-gold arcade star badge
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFFFFB703), Color(0xFFFF5400))),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.24f, h * 0.22f),
                    size = Size(w * 0.16f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                drawCircle(Color.White, radius = w * 0.17f, center = Offset(w * 0.56f, h * 0.38f))
                drawCircle(Color.White, radius = w * 0.19f, center = Offset(w * 0.58f, h * 0.62f))
                drawCircle(Color(0xFFFF6D00), radius = w * 0.08f, center = Offset(w * 0.56f, h * 0.38f))
                drawCircle(Color(0xFFFF6D00), radius = w * 0.09f, center = Offset(w * 0.58f, h * 0.62f))
            }

            BuiltInAppType.NETFLIX -> {
                // Iconic dark badge with crimson N ribbon
                drawRoundRect(
                    color = Color(0xFF0A0A0A),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
                )
                drawRect(Color(0xFFB20710), topLeft = Offset(w * 0.24f, h * 0.18f), size = Size(w * 0.16f, h * 0.64f))
                drawRect(Color(0xFFB20710), topLeft = Offset(w * 0.60f, h * 0.18f), size = Size(w * 0.16f, h * 0.64f))
                val ribbon = Path().apply {
                    moveTo(w * 0.24f, h * 0.18f)
                    lineTo(w * 0.40f, h * 0.18f)
                    lineTo(w * 0.76f, h * 0.82f)
                    lineTo(w * 0.60f, h * 0.82f)
                    close()
                }
                drawPath(ribbon, color = Color(0xFFE50914))
            }

            BuiltInAppType.INSTAGRAM -> {
                // Classic sunset Instagram rounded camera badge
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFFEDA75), Color(0xFFFA7E1E), Color(0xFFD62976), Color(0xFF962FBF), Color(0xFF4F5BD5))
                    ),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.21f, h * 0.21f),
                    size = Size(w * 0.58f, h * 0.58f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = Stroke(width = w * 0.07f)
                )
                drawCircle(Color.White, radius = w * 0.15f, center = Offset(cx, cy), style = Stroke(width = w * 0.07f))
                drawCircle(Color.White, radius = w * 0.05f, center = Offset(w * 0.66f, h * 0.34f))
            }

            BuiltInAppType.BLENDER_3D -> {
                // Iconic Blender-inspired orange 3-ray vortex with crisp white & deep blue eye
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
                )
                drawLine(Color(0xFFEA7600), Offset(w * 0.26f, h * 0.30f), Offset(cx, h * 0.44f), strokeWidth = w * 0.13f, cap = StrokeCap.Round)
                drawLine(Color(0xFFEA7600), Offset(w * 0.20f, h * 0.56f), Offset(cx, h * 0.52f), strokeWidth = w * 0.13f, cap = StrokeCap.Round)
                drawLine(Color(0xFFEA7600), Offset(w * 0.30f, h * 0.78f), Offset(cx, h * 0.60f), strokeWidth = w * 0.13f, cap = StrokeCap.Round)
                drawCircle(Color(0xFFEA7600), radius = w * 0.27f, center = Offset(w * 0.58f, h * 0.56f))
                drawCircle(Color.White, radius = w * 0.16f, center = Offset(w * 0.58f, h * 0.56f))
                drawCircle(Color(0xFF265787), radius = w * 0.10f, center = Offset(w * 0.58f, h * 0.56f))
            }

            BuiltInAppType.MX_PLAYER -> {
                // Iconic blue gradient circle with crisp white play triangle
                drawCircle(
                    brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8))),
                    radius = r,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = r * 0.86f,
                    center = Offset(cx, cy),
                    style = Stroke(width = w * 0.045f)
                )
                val tri = Path().apply {
                    moveTo(w * 0.40f, h * 0.30f)
                    lineTo(w * 0.72f, h * 0.50f)
                    lineTo(w * 0.40f, h * 0.70f)
                    close()
                }
                drawPath(tri, color = Color.White)
            }

            BuiltInAppType.PRIME_VIDEO -> {
                // Deep sky-blue rounded badge with signature curved smile arrow
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF00A8E1), Color(0xFF0066B2))),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
                )
                // Stylized "P" play badge
                val playP = Path().apply {
                    moveTo(w * 0.38f, h * 0.24f)
                    lineTo(w * 0.68f, h * 0.41f)
                    lineTo(w * 0.38f, h * 0.58f)
                    close()
                }
                drawPath(playP, color = Color.White)
                // Smile arrow underneath
                drawArc(
                    color = Color.White,
                    startAngle = 22f,
                    sweepAngle = 136f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.44f),
                    size = Size(w * 0.64f, h * 0.34f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                )
                drawLine(Color.White, Offset(w * 0.74f, h * 0.64f), Offset(w * 0.81f, h * 0.72f), w * 0.06f, StrokeCap.Round)
            }

            BuiltInAppType.MEDIA_HUB -> {
                // Cosmic Universe equalizer & film media badge
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFFEC4899), Color(0xFF06B6D4))),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
                )
                // Equalizer bars inside
                val bars = listOf(0.28f to 0.32f, 0.43f to 0.56f, 0.58f to 0.42f, 0.73f to 0.62f)
                bars.forEach { (bx, bh) ->
                    val half = bh * h * 0.5f
                    drawLine(
                        color = Color.White,
                        start = Offset(w * bx, cy - half),
                        end = Offset(w * bx, cy + half),
                        strokeWidth = w * 0.095f,
                        cap = StrokeCap.Round
                    )
                }
            }

            BuiltInAppType.HTTPS_PLUGINS -> {
                // Neon emerald & cyan TLS padlock shield badge
                drawRoundRect(
                    color = Color(0xFF06161C),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF06B6D4))),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
                    style = Stroke(width = w * 0.06f)
                )
                // Padlock shackle
                drawArc(
                    color = Color(0xFF34D399),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.31f, h * 0.22f),
                    size = Size(w * 0.38f, h * 0.34f),
                    style = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
                )
                // Padlock body
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF34D399), Color(0xFF06B6D4))),
                    topLeft = Offset(w * 0.24f, h * 0.44f),
                    size = Size(w * 0.52f, h * 0.36f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                drawCircle(Color(0xFF06161C), radius = w * 0.07f, center = Offset(cx, h * 0.62f))
            }

            BuiltInAppType.AURORA_CORE -> {
                // Deep navy + neon cyan/purple Aurora X prism crest
                drawRoundRect(
                    color = Color(0xFF040714),
                    topLeft = Offset(w * 0.05f, h * 0.05f),
                    size = Size(w * 0.90f, h * 0.90f),
                    cornerRadius = CornerRadius(w * 0.25f, w * 0.25f)
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF9D4EDD), Color(0xFF2EE6A6))),
                    topLeft = Offset(w * 0.05f, h * 0.05f),
                    size = Size(w * 0.90f, h * 0.90f),
                    cornerRadius = CornerRadius(w * 0.25f, w * 0.25f),
                    style = Stroke(width = w * 0.065f)
                )
                val peak = Path().apply {
                    moveTo(cx, h * 0.20f)
                    lineTo(w * 0.78f, h * 0.76f)
                    lineTo(w * 0.62f, h * 0.76f)
                    lineTo(cx, h * 0.44f)
                    lineTo(w * 0.38f, h * 0.76f)
                    lineTo(w * 0.22f, h * 0.76f)
                    close()
                }
                drawPath(peak, brush = Brush.verticalGradient(listOf(Color(0xFF00E5FF), Color(0xFF9D4EDD))))
                drawCircle(Color(0xFF2EE6A6), radius = w * 0.09f, center = Offset(cx, h * 0.66f))
            }

            BuiltInAppType.AURORA_WRITER -> {
                // Crisp cobalt-cyan document sheet with glowing lines
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF0E7490))),
                    topLeft = Offset(w * 0.14f, h * 0.08f),
                    size = Size(w * 0.72f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                )
                drawLine(Color.White, Offset(w * 0.28f, h * 0.30f), Offset(w * 0.72f, h * 0.30f), w * 0.075f, StrokeCap.Round)
                drawLine(Color(0xFFBAE6FD), Offset(w * 0.28f, h * 0.48f), Offset(w * 0.72f, h * 0.48f), w * 0.065f, StrokeCap.Round)
                drawLine(Color(0xFF00E5FF), Offset(w * 0.28f, h * 0.66f), Offset(w * 0.58f, h * 0.66f), w * 0.065f, StrokeCap.Round)
            }

            BuiltInAppType.AURORA_SHEET -> {
                // Emerald-mint spreadsheet grid badge
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF2EE6A6))),
                    topLeft = Offset(w * 0.08f, h * 0.12f),
                    size = Size(w * 0.84f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                )
                drawLine(Color.White.copy(0.9f), Offset(w * 0.18f, h * 0.36f), Offset(w * 0.82f, h * 0.36f), w * 0.06f)
                drawLine(Color.White.copy(0.8f), Offset(w * 0.18f, h * 0.60f), Offset(w * 0.82f, h * 0.60f), w * 0.055f)
                drawLine(Color.White.copy(0.8f), Offset(w * 0.44f, h * 0.22f), Offset(w * 0.44f, h * 0.78f), w * 0.055f)
                drawLine(Color.White.copy(0.8f), Offset(w * 0.66f, h * 0.22f), Offset(w * 0.66f, h * 0.78f), w * 0.055f)
            }

            BuiltInAppType.AURORA_TASKS -> {
                // Purple-rose checklist badge with bold check stroke
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFFFF5C8A))),
                    topLeft = Offset(w * 0.08f, h * 0.08f),
                    size = Size(w * 0.84f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
                )
                drawLine(Color.White, Offset(w * 0.26f, h * 0.52f), Offset(w * 0.44f, h * 0.70f), w * 0.10f, StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.44f, h * 0.70f), Offset(w * 0.76f, h * 0.32f), w * 0.10f, StrokeCap.Round)
            }

            BuiltInAppType.AURORA_TOOLS -> {
                // Cyan-indigo Swiss toolbox matrix badge
                drawRoundRect(
                    color = Color(0xFF0B1228),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
                )
                drawRoundRect(
                    color = Color(0xFF00E5FF),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
                    style = Stroke(width = w * 0.055f)
                )
                drawLine(Color(0xFF2EE6A6), Offset(w * 0.26f, h * 0.28f), Offset(w * 0.74f, h * 0.72f), w * 0.10f, StrokeCap.Round)
                drawLine(Color(0xFF9D4EDD), Offset(w * 0.74f, h * 0.28f), Offset(w * 0.26f, h * 0.72f), w * 0.10f, StrokeCap.Round)
                drawCircle(Color.White, radius = w * 0.11f, center = Offset(cx, cy))
            }

            BuiltInAppType.APP_STORE -> {
                // Windows 11 glass store bag with 4-tile accent grid
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF0EA5E9))),
                    topLeft = Offset(w * 0.10f, h * 0.24f),
                    size = Size(w * 0.80f, h * 0.66f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                drawArc(
                    color = Color(0xFFE0F2FE),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.30f, h * 0.08f),
                    size = Size(w * 0.40f, h * 0.32f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                )
                val q = w * 0.15f
                drawRect(Color(0xFFF25022), Offset(w * 0.33f, h * 0.40f), Size(q, q))
                drawRect(Color(0xFF7FBA00), Offset(w * 0.52f, h * 0.40f), Size(q, q))
                drawRect(Color(0xFF00A4EF), Offset(w * 0.33f, h * 0.59f), Size(q, q))
                drawRect(Color(0xFFFFB900), Offset(w * 0.52f, h * 0.59f), Size(q, q))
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
