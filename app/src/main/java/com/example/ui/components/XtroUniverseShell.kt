package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BuiltInAppType
import com.example.model.DesktopWindow
import com.example.model.PcServerProfile
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CosmicNebula
import com.example.ui.theme.PulsarCyan
import com.example.ui.theme.SupernovaMagenta
import com.example.ui.theme.UbuntuOrange
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Clean, authentic Ubuntu-inspired top panel for the Xtro Hyper Universe PC Server.
 */
@Composable
fun XtroUbuntuTopBar(
    activeWindowTitle: String?,
    use24Hour: Boolean,
    wifiConnected: Boolean,
    batteryPercent: Int,
    onToggleActivities: () -> Unit,
    onOpenHttpsLab: () -> Unit,
    onSwitchToNvoc: () -> Unit,
    onToggleQuickPanel: () -> Unit,
    onToggleVolume: () -> Unit,
    modifier: Modifier = Modifier
) {
    var clockText by remember { mutableStateOf("") }
    LaunchedEffect(use24Hour) {
        val pattern = if (use24Hour) "EEE MMM d  HH:mm" else "EEE MMM d  h:mm a"
        val fmt = SimpleDateFormat(pattern, Locale.US)
        while (true) {
            clockText = fmt.format(Date())
            delay(15_000L)
        }
    }

    Surface(
        color = Color(0xD90A0614),
        border = BorderStroke(0.5.dp, CosmicNebula.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .testTag("xtro_ubuntu_top_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Activities pill + Active window label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = UbuntuOrange.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, UbuntuOrange.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleActivities() }
                        .testTag("xtro_activities_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(UbuntuOrange)
                        )
                        Text(
                            "Activities",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = activeWindowTitle ?: "Xtro Hyper • Ubuntu Universe",
                    color = Color(0xFFE2E8F0),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Center: GNOME/Ubuntu date & clock
            Text(
                text = clockText,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.SansSerif
            )

            // Right: HTTPS Lab pill + NVOC quick switch + System status
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Spacer(Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF064E3B).copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenHttpsLab() }
                ) {
                    Row(
                        Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, null, tint = Color(0xFF34D399), modifier = Modifier.size(11.dp))
                        Text("HTTPS", color = Color(0xFFA7F3D0), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CosmicNebula.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, PulsarCyan.copy(alpha = 0.48f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSwitchToNvoc() }
                        .testTag("xtro_switch_nvoc_button")
                ) {
                    Row(
                        Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, null, tint = PulsarCyan, modifier = Modifier.size(12.dp))
                        Text("Aurora PC", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleQuickPanel() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.Wifi, "Network", tint = if (wifiConnected) PulsarCyan else Color(0xFFFB7185), modifier = Modifier.size(14.dp))
                    Icon(
                        Icons.Rounded.VolumeUp,
                        "Volume",
                        tint = Color(0xFFE2E8F0),
                        modifier = Modifier.size(14.dp).clickable { onToggleVolume() }
                    )
                    Icon(Icons.Rounded.BatteryFull, "Battery", tint = Color(0xFF34D399), modifier = Modifier.size(14.dp))
                    Text("$batteryPercent%", color = Color(0xFFE2E8F0), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Left vertical translucent Ubuntu Universe dock for the Xtro Hyper server.
 */
@Composable
fun XtroUbuntuDock(
    windows: List<DesktopWindow>,
    activeWindowId: String?,
    onOpenApp: (BuiltInAppType) -> Unit,
    onFocusWindow: (DesktopWindow) -> Unit,
    onToggleAppDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pinned = remember {
        listOf(
            BuiltInAppType.TERMINAL,
            BuiltInAppType.HTTPS_PLUGINS,
            BuiltInAppType.BLENDER_3D,
            BuiltInAppType.BROWSER,
            BuiltInAppType.FILES,
            BuiltInAppType.APP_STORE,
            BuiltInAppType.MEDIA_HUB,
            BuiltInAppType.MX_PLAYER,
            BuiltInAppType.PRIME_VIDEO,
            BuiltInAppType.APP_INSTALLER,
            BuiltInAppType.CODE_STUDIO,
            BuiltInAppType.SETTINGS
        )
    }

    Surface(
        color = Color(0xCF0D071A),
        border = BorderStroke(1.dp, CosmicNebula.copy(alpha = 0.34f)),
        modifier = modifier
            .width(56.dp)
            .fillMaxHeight()
            .testTag("xtro_ubuntu_dock")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                pinned.forEach { appType ->
                    val matchingWin = windows.firstOrNull { it.appType == appType }
                    val isOpen = matchingWin != null
                    val isFocused = matchingWin != null && matchingWin.id == activeWindowId && !matchingWin.isMinimized
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isFocused) UbuntuOrange.copy(alpha = 0.24f) else Color.Transparent)
                            .clickable {
                                if (matchingWin != null && matchingWin.isMinimized) onFocusWindow(matchingWin)
                                else onOpenApp(appType)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isOpen) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 2.dp)
                                    .width(3.dp)
                                    .height(if (isFocused) 18.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(if (isFocused) UbuntuOrange else PulsarCyan)
                            )
                        }
                        NvocAppLogo(type = appType, size = 28.dp)
                    }
                }
            }

            // Bottom Ubuntu 9-dot Universe Launcher button
            Surface(
                shape = CircleShape,
                color = UbuntuOrange.copy(alpha = 0.22f),
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(UbuntuOrange, SupernovaMagenta, PulsarCyan))),
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onToggleAppDrawer() }
                    .testTag("xtro_app_drawer_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(20.dp)) {
                        val step = size.width / 3f
                        for (r in 0..2) {
                            for (c in 0..2) {
                                drawCircle(
                                    color = if ((r + c) % 2 == 0) Color.White else PulsarCyan,
                                    radius = 2.4f.dp.toPx(),
                                    center = Offset(step * (c + 0.5f), step * (r + 0.5f))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen smooth cosmic warp transition shown while switching between NVOC and Xtro Hyper.
 */
@Composable
fun ServerSwitchOverlay(
    visible: Boolean,
    targetServer: PcServerProfile?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible && targetServer != null,
        enter = fadeIn(tween(240)) + scaleIn(tween(340, easing = FastOutSlowInEasing), initialScale = 0.94f),
        exit = fadeOut(tween(320)),
        modifier = modifier.fillMaxSize()
    ) {
        val target = targetServer ?: PcServerProfile.NVOC
        val isXtro = target == PcServerProfile.XTRO_HYPER
        val isAurora = target == PcServerProfile.AURORA_PC
        val primary = when {
            isAurora -> AuroraCyan
            isXtro -> UbuntuOrange
            else -> Color(0xFFF5B942)
        }
        val secondary = when {
            isAurora -> AuroraMint
            isXtro -> PulsarCyan
            else -> Color(0xFF22D3EE)
        }
        val tertiary = when {
            isAurora -> AuroraPurple
            isXtro -> SupernovaMagenta
            else -> Color(0xFFA78BFA)
        }

        val inf = rememberInfiniteTransition(label = "server_warp")
        val rot by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
            label = "warp_rot"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            tertiary.copy(alpha = 0.25f),
                            Color(0xFF06040F),
                            Color(0xFF010105)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Animated cosmic rings
            Canvas(modifier = Modifier.size(220.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                rotate(rot, c) {
                    drawArc(
                        brush = Brush.sweepGradient(listOf(Color.Transparent, primary, secondary, Color.Transparent), c),
                        startAngle = 0f,
                        sweepAngle = 290f,
                        useCenter = false,
                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                    )
                }
                rotate(-rot * 1.4f, c) {
                    drawCircle(
                        color = tertiary.copy(alpha = 0.65f),
                        radius = size.minDimension * 0.36f,
                        center = c,
                        style = Stroke(width = 4f)
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(listOf(primary.copy(0.6f), secondary.copy(0.18f), Color.Transparent), c, size.minDimension * 0.3f),
                    radius = size.minDimension * 0.3f,
                    center = c
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 250.dp)
            ) {
                Text(
                    text = when {
                        isAurora -> "BOOTING AURORA X"
                        isXtro -> "BOOTING XTRO HYPER"
                        else -> "SWITCHING TO NVOC"
                    },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )
                Text(
                    text = target.subtitle,
                    color = Color(0xFFCBD5E1),
                    fontSize = 12.sp
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = primary.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, primary.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "${target.kernelBadge} • ${when {
                            isAurora -> "Glass Workspaces + 60-App Suite"
                            isXtro -> "World Universe + HTTPS Lab"
                            else -> "Black Hole & Lion 1K/8K"
                        }}",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    color = secondary,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    modifier = Modifier.width(240.dp).height(4.dp).clip(CircleShape)
                )
            }
        }
    }
}
