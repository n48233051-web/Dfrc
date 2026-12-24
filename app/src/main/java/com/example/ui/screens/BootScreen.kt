package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SingularityCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldSoft
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BootScreen(
    onBootComplete: () -> Unit
) {
    var showLion by remember { mutableStateOf(false) }
    var bootProgress by remember { mutableFloatStateOf(0f) }
    var bootMessage by remember { mutableStateOf("Initializing Singularity Core...") }

    val lionScale = remember { Animatable(0.45f) }
    val lionAlpha = remember { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "blackhole_spin")
    val spinFast by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "spin_fast"
    )
    val spinSlow by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "spin_slow"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    val stars = remember {
        val rng = Random(42)
        List(72) {
            Triple(rng.nextFloat(), rng.nextFloat(), rng.nextFloat() * 2.2f + 0.6f)
        }
    }

    LaunchedEffect(Unit) {
        val stages = listOf(
            0.16f to "Spinning Black Hole Kernel...",
            0.34f to "Mounting NV.iso Verified Boot...",
            0.52f to "Checking Boot.json & UYT.sh slots...",
            0.70f to "Starting NV WebProcessor Bridge...",
            0.86f to "Awakening Lion Core Emblem...",
            1.0f to "NV Operating Computer Ready"
        )
        stages.forEachIndexed { idx, (pct, msg) ->
            bootMessage = msg
            val steps = 8
            val start = bootProgress
            for (s in 1..steps) {
                bootProgress = start + (pct - start) * (s.toFloat() / steps)
                delay(55)
            }
            if (idx == 2) {
                showLion = true
                lionAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
            }
            if (idx == 3) {
                lionScale.animateTo(1.0f, tween(700, easing = FastOutSlowInEasing))
            }
        }
        delay(550)
        onBootComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF10182E), ObsidianVoid, Color(0xFF020307))
                )
            )
    ) {
        // Rotating Black Hole + Gravitational Lensing + Photon Particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.45f
            val minDim = size.minDimension
            val horizonRadius = minDim * 0.145f * pulse

            // Starfield drifting slightly
            stars.forEachIndexed { i, (sx, sy, sr) ->
                val angle = (spinSlow * 0.004f) + i * 0.12f
                val ox = (sx * size.width + cos(angle) * 6f).coerceIn(0f, size.width)
                val oy = (sy * size.height + sin(angle) * 6f).coerceIn(0f, size.height)
                drawCircle(
                    color = if (i % 5 == 0) SingularityCyan.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.35f),
                    radius = sr,
                    center = Offset(ox, oy)
                )
            }

            // Ambient outer aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SolarGold.copy(alpha = 0.28f),
                        SingularityCyan.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = minDim * 0.52f
                ),
                radius = minDim * 0.52f,
                center = Offset(cx, cy)
            )

            // Outer tilted accretion disk (back glow)
            rotate(degrees = spinSlow, pivot = Offset(cx, cy)) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            SingularityCyan.copy(alpha = 0.72f),
                            SolarGold.copy(alpha = 0.92f),
                            Color.White.copy(alpha = 0.85f),
                            SolarGoldSoft.copy(alpha = 0.5f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy)
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(cx - minDim * 0.34f, cy - minDim * 0.22f),
                    size = Size(minDim * 0.68f, minDim * 0.44f),
                    style = Stroke(width = minDim * 0.036f, cap = StrokeCap.Round)
                )
            }

            // Inner high-velocity photon ring
            rotate(degrees = spinFast, pivot = Offset(cx, cy)) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            SolarGold,
                            Color.White,
                            SingularityCyan,
                            Color.Transparent,
                            SolarGold
                        ),
                        center = Offset(cx, cy)
                    ),
                    startAngle = 25f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(cx - minDim * 0.24f, cy - minDim * 0.24f),
                    size = Size(minDim * 0.48f, minDim * 0.48f),
                    style = Stroke(width = minDim * 0.022f, cap = StrokeCap.Round)
                )

                // Spiraling plasma knots
                for (k in 0 until 10) {
                    val theta = (k * 36.0) * (PI / 180.0)
                    val dist = minDim * (0.21f + (k % 3) * 0.065f)
                    val px = cx + cos(theta).toFloat() * dist
                    val py = cy + sin(theta).toFloat() * dist * 0.78f
                    drawCircle(
                        color = if (k % 2 == 0) SolarGoldSoft.copy(alpha = 0.85f) else SingularityCyan.copy(alpha = 0.85f),
                        radius = minDim * 0.008f,
                        center = Offset(px, py)
                    )
                }
            }

            // Gravitational Lensing Halo
            drawCircle(
                color = Color.White.copy(alpha = 0.28f),
                radius = horizonRadius * 1.18f,
                center = Offset(cx, cy),
                style = Stroke(width = 3.5f)
            )

            // Pure black event horizon core
            drawCircle(
                color = Color(0xFF010205),
                radius = horizonRadius,
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, SolarGold.copy(alpha = 0.45f)),
                    center = Offset(cx, cy),
                    radius = horizonRadius * 1.04f
                ),
                radius = horizonRadius * 1.04f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.5f)
            )
        }

        // Majestic Lion Symbol emerging from the Black Hole Singularity
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 44.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showLion) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_nvoc_lion)
                } else null

                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .scale(lionScale.value)
                        .alpha(lionAlpha.value)
                        .clip(CircleShape)
                        .background(ObsidianVoid)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(SolarGold, SingularityCyan)),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = R.drawable.img_nvoc_lion,
                        contentDescription = "NVOC Lion Symbol",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }
        }

        // Skip button in top-right safe area
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x8010182E))
                    .border(1.dp, SingularityCyan.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SolarGold)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "NV.iso • VERIFIED BOOT",
                    color = SingularityCyan,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            TextButton(
                onClick = onBootComplete,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("boot_skip_button")
            ) {
                Text(
                    text = "Skip Boot →",
                    color = TextSecondaryDark,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Bottom Title + Verified Boot Progress
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.56f)
                    .padding(bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = showLion,
                    enter = fadeIn(tween(500)) + scaleIn(initialScale = 0.9f)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "NVOC",
                            color = TextPrimaryDark,
                            style = MaterialTheme.typography.displayLarge,
                            letterSpacing = 6.sp
                        )
                        Text(
                            text = "NV OPERATING COMPUTER",
                            color = SolarGoldSoft,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 2.6.sp
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }

                LinearProgressIndicator(
                    progress = { bootProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = SolarGold,
                    trackColor = Color(0xFF1E293B)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = bootMessage,
                        color = TextSecondaryDark,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${(bootProgress * 100).toInt()}%",
                        color = SingularityCyan,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
