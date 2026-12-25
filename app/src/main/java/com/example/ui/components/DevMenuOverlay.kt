package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.PcAppCatalog
import com.example.model.AccentPreset
import com.example.model.BuiltInAppType
import com.example.model.DesktopSettings
import com.example.model.NvocUiState
import com.example.model.PcServerProfile
import com.example.model.ResolutionPreset
import com.example.model.TaskbarStyle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VerifiedGreen
import kotlin.math.roundToInt

private const val GITHUB_ACTIONS_URL = "https://github.com/n48233051-web/Dfrc/actions"
private const val GITHUB_RELEASES_URL = "https://github.com/n48233051-web/Dfrc/releases"

@Composable
fun FloatingDevButton(
    isOpen: Boolean,
    onClick: () -> Unit,
    onSingleTapHint: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX = (offsetX + dragAmount.x).coerceIn(-680f, 80f)
                    offsetY = (offsetY + dragAmount.y).coerceIn(-480f, 80f)
                }
            }
            .pointerInput(onClick, onSingleTapHint) {
                detectTapGestures(
                    onTap = { onSingleTapHint() },
                    onDoubleTap = { onClick() }
                )
            }
            .testTag("floating_dev_menu_button")
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xE80A1224),
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                )
            ),
            shadowElevation = 14.dp,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isOpen) Icons.Rounded.Close else Icons.Rounded.Build,
                    contentDescription = "Double-tap to open Dev Menu",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Text(
                text = "2×",
                color = ObsidianVoid,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
fun DevMenuPanel(
    state: NvocUiState,
    onSelectTab: (Int) -> Unit,
    onClose: () -> Unit,
    onUpdateSettings: ((DesktopSettings) -> DesktopSettings) -> Unit,
    onSetAccent: (AccentPreset) -> Unit,
    onAddCustomApp: (name: String, url: String, iconUrl: String?, accentHex: Long, launchNow: Boolean) -> Unit,
    onOpenApp: (BuiltInAppType) -> Unit,
    onTileWindows: () -> Unit,
    onCascadeWindows: () -> Unit,
    onMinimizeAll: () -> Unit,
    onResetDisplay: () -> Unit,
    onResetAll: () -> Unit,
    onClearCache: () -> Unit,
    onOpenSetup: () -> Unit,
    onReplayBoot: () -> Unit,
    onSwitchServer: (PcServerProfile) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = state.devMenuOpen,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut(),
        modifier = modifier
    ) {
        @Suppress("DEPRECATION")
        val clipboard = LocalClipboardManager.current
        var appName by remember { mutableStateOf("") }
        var appUrl by remember { mutableStateOf("https://") }
        var appLogoUrl by remember { mutableStateOf("") }
        var pickedAccent by remember { mutableLongStateOf(0xFF00C2D1L) }

        val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) appLogoUrl = uri.toString()
        }

        val swatchColors = listOf(0xFF00C2D1L, 0xFFFF7A00L, 0xFFE50914L, 0xFFE1306CL, 0xFFF5B942L, 0xFF7C3AEDL, 0xFF22C55EL, 0xFF38BDF8L)

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (state.settings.isDarkMode) Color(0xF50B1120) else Color(0xF7F8FAFC),
            border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
            shadowElevation = 24.dp,
            modifier = Modifier
                .width(512.dp)
                .height(358.dp)
                .testTag("dev_menu_panel")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("NVOC Dev Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${PcAppCatalog.count}+ PC Apps",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = VerifiedGreen
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("dev_menu_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Dev Menu", modifier = Modifier.size(18.dp))
                    }
                }

                // 3 Separate Computers Switcher (NVOC PC ↔ Xtro Hyper PC ↔ AURORA PC)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PcServerProfile.entries.forEach { profile ->
                        val active = state.settings.activeServer == profile
                        val isXtro = profile == PcServerProfile.XTRO_HYPER
                        val isAurora = profile == PcServerProfile.AURORA_PC
                        val accentCol = when {
                            isAurora -> Color(0xFF00E5FF)
                            isXtro -> Color(0xFFE95420)
                            else -> Color(0xFFF5B942)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) accentCol.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) accentCol else MaterialTheme.colorScheme.outline.copy(0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSwitchServer(profile) }
                                .testTag("dev_server_${profile.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            isAurora -> "✦ ${profile.label}"
                                            isXtro -> "☠ ${profile.label}"
                                            else -> profile.shortLabel
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = when {
                                            isAurora -> "Aurora X • 60 Apps"
                                            isXtro -> "Ubuntu • Universe"
                                            else -> "Win11 • Lion 1K"
                                        },
                                        fontSize = 8.sp,
                                        color = if (active) accentCol else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = if (active) "ON" else "GO",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) VerifiedGreen else accentCol
                                )
                            }
                        }
                    }
                }

                // Tab Strip
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val tabs = listOf("Add App (URL+Logo)", "Customize PC", "Display & DPI", "GitHub & Tools")
                    items(tabs.indices.toList()) { idx ->
                        FilterChip(
                            selected = state.devMenuTab == idx,
                            onClick = { onSelectTab(idx) },
                            label = { Text(tabs[idx], fontSize = 10.sp) }
                        )
                    }
                }

                // Body
                when (state.devMenuTab) {
                    // ---------- 0: ADD CUSTOM APP (Name + URL + Logo) ----------
                    0 -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Live icon preview
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(pickedAccent).copy(alpha = 0.25f))
                                            .border(1.5.dp, Color(pickedAccent), RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (appLogoUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = appLogoUrl,
                                                contentDescription = "Preview Logo",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp))
                                            )
                                        } else {
                                            Text(
                                                text = appName.trim().take(2).uppercase().ifBlank { "NV" },
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 16.sp
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(
                                            value = appName,
                                            onValueChange = { appName = it },
                                            label = { Text("App Name (e.g. Poki, My Site)", fontSize = 10.sp) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("dev_app_name")
                                        )
                                        OutlinedTextField(
                                            value = appUrl,
                                            onValueChange = { appUrl = it },
                                            label = { Text("Website / App URL", fontSize = 10.sp) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("dev_app_url")
                                        )
                                    }
                                }
                            }
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = appLogoUrl,
                                        onValueChange = { appLogoUrl = it },
                                        label = { Text("Logo Image URL (or pick photo)", fontSize = 10.sp) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("dev_app_logo_url")
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Logo", fontSize = 10.sp)
                                    }
                                }
                            }
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Color:", fontSize = 10.sp)
                                    swatchColors.forEach { hex ->
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(Color(hex))
                                                .border(
                                                    if (pickedAccent == hex) 2.5.dp else 1.dp,
                                                    if (pickedAccent == hex) Color.White else Color.Transparent,
                                                    CircleShape
                                                )
                                                .clickable { pickedAccent = hex }
                                        )
                                    }
                                }
                            }
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            onAddCustomApp(appName, appUrl, appLogoUrl.ifBlank { null }, pickedAccent, false)
                                            appName = ""
                                            appUrl = "https://"
                                            appLogoUrl = ""
                                        },
                                        modifier = Modifier.testTag("dev_add_app_button")
                                    ) {
                                        Icon(Icons.Rounded.AddCircle, null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Add to PC", fontSize = 11.sp)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            onAddCustomApp(appName, appUrl, appLogoUrl.ifBlank { null }, pickedAccent, true)
                                            appName = ""
                                            appUrl = "https://"
                                            appLogoUrl = ""
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianVoid),
                                        modifier = Modifier.testTag("dev_add_launch_app_button")
                                    ) {
                                        Icon(Icons.Rounded.RocketLaunch, null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Add & Launch", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // ---------- 1: CUSTOMIZE PC ----------
                    1 -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Taskbar:", fontSize = 11.sp)
                                    TaskbarStyle.entries.forEach { st ->
                                        FilterChip(
                                            selected = state.settings.taskbarStyle == st,
                                            onClick = { onUpdateSettings { it.copy(taskbarStyle = st) } },
                                            label = { Text(st.label, fontSize = 10.sp) }
                                        )
                                    }
                                }
                            }
                            item {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    TogglePair("Floating Dock", state.settings.floatingTaskbar) { v -> onUpdateSettings { it.copy(floatingTaskbar = v) } }
                                    TogglePair("Dark Glass", state.settings.isDarkMode) { v -> onUpdateSettings { it.copy(isDarkMode = v) } }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    TogglePair("GPU Browser", state.settings.browserGpuAcceleration) { v -> onUpdateSettings { it.copy(browserGpuAcceleration = v) } }
                                    TogglePair("Desktop UA", state.settings.browserDesktopMode) { v -> onUpdateSettings { it.copy(browserDesktopMode = v) } }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    TogglePair("PC Cursor", state.settings.cursorEnabled) { v -> onUpdateSettings { it.copy(cursorEnabled = v) } }
                                    TogglePair("Trackpad", state.settings.showTrackpadDock) { v -> onUpdateSettings { it.copy(showTrackpadDock = v) } }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    TogglePair("Game Turbo", state.settings.gameTurboMode) { v -> onUpdateSettings { it.copy(gameTurboMode = v, browserGpuAcceleration = true) } }
                                    TogglePair("Dev 2×Hint", state.settings.showDevMenuButton) { v -> onUpdateSettings { it.copy(showDevMenuButton = v) } }
                                }
                            }
                            item {
                                Text("Window Radius: ${state.settings.windowCornerRadiusDp}dp • Opacity: ${(state.settings.windowOpacity * 100).toInt()}%", fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Slider(
                                        value = state.settings.windowCornerRadiusDp.toFloat(),
                                        onValueChange = { v -> onUpdateSettings { it.copy(windowCornerRadiusDp = v.roundToInt()) } },
                                        valueRange = 4f..24f,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Slider(
                                        value = state.settings.windowOpacity,
                                        onValueChange = { v -> onUpdateSettings { it.copy(windowOpacity = v) } },
                                        valueRange = 0.68f..1.0f,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Accent:", fontSize = 10.sp)
                                    AccentPreset.entries.forEach { preset ->
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(preset.primary)
                                                .border(
                                                    if (state.settings.accentPreset == preset) 2.5.dp else 1.dp,
                                                    if (state.settings.accentPreset == preset) Color.White else Color.Transparent,
                                                    CircleShape
                                                )
                                                .clickable { onSetAccent(preset) }
                                        )
                                    }
                                }
                            }
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = onTileWindows) { Text("Tile", fontSize = 10.sp) }
                                    OutlinedButton(onClick = onCascadeWindows) { Text("Cascade", fontSize = 10.sp) }
                                    OutlinedButton(onClick = onMinimizeAll) { Text("Desktop", fontSize = 10.sp) }
                                    OutlinedButton(onClick = onResetAll) { Text("Reset PC", fontSize = 10.sp) }
                                }
                            }
                        }
                    }

                    // ---------- 2: DISPLAY & DPI (SMALLEST WIDTH) ----------
                    2 -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    TogglePair("Enable Custom DPI", state.settings.customScaleEnabled) { v ->
                                        onUpdateSettings { it.copy(customScaleEnabled = v) }
                                    }
                                    OutlinedButton(onClick = onResetDisplay) {
                                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reset", fontSize = 10.sp)
                                    }
                                }
                            }
                            item {
                                Text("Resolution Preset", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(ResolutionPreset.entries) { preset ->
                                        FilterChip(
                                            selected = state.settings.resolutionPreset == preset,
                                            onClick = {
                                                onUpdateSettings {
                                                    it.copy(
                                                        resolutionPreset = preset,
                                                        smallestWidthDp = preset.recommendedSwDp,
                                                        customScaleEnabled = true
                                                    )
                                                }
                                            },
                                            label = { Text(preset.shortLabel, fontSize = 10.sp) }
                                        )
                                    }
                                }
                            }
                            item {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Smallest Width (Ultra DPI)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${state.settings.smallestWidthDp} dp", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                Slider(
                                    value = state.settings.smallestWidthDp.toFloat().coerceIn(320f, 2400f),
                                    onValueChange = { v ->
                                        onUpdateSettings {
                                            it.copy(smallestWidthDp = v.roundToInt(), customScaleEnabled = true)
                                        }
                                    },
                                    valueRange = 320f..2400f
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf(360, 480, 600, 720, 960, 1200, 1440, 1680, 1920, 2160, 2400)) { sw ->
                                        FilterChip(
                                            selected = state.settings.smallestWidthDp == sw,
                                            onClick = {
                                                onUpdateSettings { it.copy(smallestWidthDp = sw, customScaleEnabled = true) }
                                            },
                                            label = { Text("${sw}dp", fontSize = 9.sp) }
                                        )
                                    }
                                }
                            }
                            item {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Font Scale", fontSize = 11.sp)
                                    Text("%.2fx".format(java.util.Locale.US, state.settings.fontScaleOverride), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                                }
                                Slider(
                                    value = state.settings.fontScaleOverride.coerceIn(0.65f, 1.45f),
                                    onValueChange = { v -> onUpdateSettings { it.copy(fontScaleOverride = v, customScaleEnabled = true) } },
                                    valueRange = 0.65f..1.45f
                                )
                            }
                        }
                    }

                    // ---------- 3: GITHUB APK & DEV TOOLS ----------
                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("GitHub Auto APK Download", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(GITHUB_ACTIONS_URL, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = {
                                                clipboard.setText(AnnotatedString(GITHUB_ACTIONS_URL))
                                                onToast("Copied GitHub Actions link")
                                            }) {
                                                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Copy Actions", fontSize = 10.sp)
                                            }
                                            OutlinedButton(onClick = {
                                                clipboard.setText(AnnotatedString(GITHUB_RELEASES_URL))
                                                onToast("Copied GitHub Releases link")
                                            }) {
                                                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Copy Releases", fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = onClearCache) { Text("Clear Web Cache", fontSize = 10.sp) }
                                    OutlinedButton(onClick = { onOpenApp(BuiltInAppType.APP_STORE) }) { Text("${PcAppCatalog.count}+ Store", fontSize = 10.sp) }
                                    OutlinedButton(onClick = { onOpenApp(BuiltInAppType.TERMINAL) }) { Text("Terminal", fontSize = 10.sp) }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { onOpenApp(BuiltInAppType.MONITOR) }) { Text("Sys Monitor", fontSize = 10.sp) }
                                    OutlinedButton(onClick = onOpenSetup) { Text("Boot Setup", fontSize = 10.sp) }
                                    OutlinedButton(onClick = onReplayBoot) { Text("Replay Boot", fontSize = 10.sp) }
                                }
                            }
                            item {
                                Text(
                                    "Hide Floating Button? You can re-enable it anytime from Settings → PC & Browser.",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(onClick = {
                                    onUpdateSettings { it.copy(showDevMenuButton = false) }
                                    onClose()
                                }) {
                                    Text("Hide Dev Button", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TogglePair(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 10.sp, maxLines = 1)
        Spacer(Modifier.width(6.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
