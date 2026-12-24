package com.example.ui.apps

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CursorCatalog
import com.example.data.CursorCategory
import com.example.data.NvocStorage
import com.example.data.PcAppCatalog
import com.example.data.WallpaperCatalog
import com.example.data.WallpaperCategory
import com.example.model.AccentPreset
import com.example.model.BootFileStatus
import com.example.model.DesktopSettings
import com.example.model.NvocUiState
import com.example.model.ResolutionPreset
import com.example.model.TaskbarStyle
import com.example.model.TerminalLine
import com.example.ui.components.CursorPreviewBadge
import com.example.ui.components.WallpaperThumbnail
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VerifiedGreen
import java.io.File
import java.util.Date
import kotlin.math.roundToInt

@Composable
fun NvocSettingsApp(
    state: NvocUiState,
    onUpdateSettings: ((DesktopSettings) -> DesktopSettings) -> Unit,
    onSetAccent: (AccentPreset) -> Unit,
    onSetSelectedWallpaper: (String) -> Unit,
    onSetCustomWallpaper: (String) -> Unit,
    onSetSelectedCursor: (String) -> Unit,
    onOpenSetup: () -> Unit,
    onResetDisplay: () -> Unit = {},
    onResetAll: () -> Unit = {},
    onClearCache: () -> Unit = {}
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Display & DPI, 1 = Wallpapers, 2 = Cursors, 3 = PC & Browser, 4 = System
    var wpCat by remember { mutableStateOf(WallpaperCategory.ALL) }
    var wpQuery by remember { mutableStateOf("") }
    var curCat by remember { mutableStateOf(CursorCategory.ALL) }
    var curQuery by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onSetCustomWallpaper(uri.toString())
    }

    val filteredWallpapers by remember(wpCat, wpQuery) {
        derivedStateOf {
            val byCat = if (wpCat == WallpaperCategory.ALL) WallpaperCatalog.allWallpapers
            else WallpaperCatalog.allWallpapers.filter { it.category == wpCat }
            if (wpQuery.isBlank()) byCat
            else byCat.filter { it.title.contains(wpQuery, ignoreCase = true) }
        }
    }

    val filteredCursors by remember(curCat, curQuery) {
        derivedStateOf {
            val byCat = if (curCat == CursorCategory.ALL) CursorCatalog.allCursors
            else CursorCatalog.allCursors.filter { it.category == curCat }
            if (curQuery.isBlank()) byCat
            else byCat.filter { it.name.contains(curQuery, ignoreCase = true) }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Top Category Tabs
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            val labels = listOf(
                "Display & DPI",
                "Wallpapers (${WallpaperCatalog.count}+)",
                "Cursors (${CursorCatalog.count}+)",
                "PC & Browser",
                "Themes & System"
            )
            items(labels.indices.toList()) { idx ->
                FilterChip(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    label = { Text(labels[idx], fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
            if (activeTab == 1) {
                item {
                    OutlinedButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.height(34.dp).testTag("settings_pick_wallpaper_button")
                    ) {
                        Icon(Icons.Rounded.Image, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Custom Photo", fontSize = 10.sp)
                    }
                }
            }
        }

        when (activeTab) {
            // ---------- 0: DISPLAY, RESOLUTION & DPI (SMALLEST WIDTH) ----------
            0 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Custom Resolution & Smallest Width (DPI)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(
                                        "${state.settings.resolutionPreset.label} • ${state.settings.smallestWidthDp} sw-dp • Font %.2fx".format(java.util.Locale.US, state.settings.fontScaleOverride),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Switch(
                                        checked = state.settings.customScaleEnabled,
                                        onCheckedChange = { v -> onUpdateSettings { it.copy(customScaleEnabled = v) } }
                                    )
                                    OutlinedButton(onClick = onResetDisplay) {
                                        Text("Reset DPI", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text("Resolution Profile", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        Spacer(Modifier.height(4.dp))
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
                                    label = { Text(preset.label, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Smallest Width (DPI Scale)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("${state.settings.smallestWidthDp} dp", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = state.settings.smallestWidthDp.toFloat().coerceIn(320f, 2400f),
                            onValueChange = { v -> onUpdateSettings { it.copy(smallestWidthDp = v.roundToInt(), customScaleEnabled = true) } },
                            valueRange = 320f..2400f
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf(480, 600, 720, 960, 1200, 1440, 1680, 1920, 2160, 2400)) { sw ->
                                FilterChip(
                                    selected = state.settings.smallestWidthDp == sw,
                                    onClick = { onUpdateSettings { it.copy(smallestWidthDp = sw, customScaleEnabled = true) } },
                                    label = { Text("${sw}dp", fontSize = 9.sp) }
                                )
                            }
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Font Scale Override", fontSize = 11.sp)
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

            // ---------- 1: 123+ WALLPAPERS TAB ----------
            1 -> {
                OutlinedTextField(
                    value = wpQuery,
                    onValueChange = { wpQuery = it },
                    placeholder = { Text("Search ${WallpaperCatalog.count} wallpapers (Black Hole, Aurora, Live, Gold...)", fontSize = 10.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(16.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(WallpaperCategory.entries) { cat ->
                        FilterChip(selected = wpCat == cat, onClick = { wpCat = cat }, label = { Text(cat.label, fontSize = 9.sp) })
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredWallpapers, key = { it.id }) { wp ->
                        val selected = state.settings.selectedWallpaperId == wp.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(0.5f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSetSelectedWallpaper(wp.id) }
                                .padding(4.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(7.dp))) {
                                WallpaperThumbnail(spec = wp)
                                if (wp.isLive) {
                                    Text(
                                        "LIVE",
                                        fontSize = 8.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .background(Color(0xAA000000), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(wp.title, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            // ---------- 2: 126+ CURSORS TAB ----------
            2 -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = curQuery,
                        onValueChange = { curQuery = it },
                        placeholder = { Text("Search ${CursorCatalog.count} cursors (Gold, Neon, Aim, Pixel...)", fontSize = 10.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(16.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Text("Size", fontSize = 10.sp)
                    Slider(
                        value = state.settings.cursorScale,
                        onValueChange = { v -> onUpdateSettings { it.copy(cursorScale = v) } },
                        valueRange = 0.75f..1.45f,
                        modifier = Modifier.width(120.dp)
                    )
                    Switch(
                        checked = state.settings.cursorEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(cursorEnabled = v) } }
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CursorCategory.entries) { cat ->
                        FilterChip(selected = curCat == cat, onClick = { curCat = cat }, label = { Text(cat.label, fontSize = 9.sp) })
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredCursors, key = { it.id }) { cur ->
                        val selected = state.settings.selectedCursorId == cur.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(0.45f))
                                .border(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(0.45f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSetSelectedCursor(cur.id) }
                                .padding(6.dp)
                        ) {
                            CursorPreviewBadge(spec = cur, size = 30.dp)
                            Spacer(Modifier.height(2.dp))
                            Text(cur.name, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            // ---------- 3: PC & BROWSER PERFORMANCE TAB ----------
            3 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    item {
                        Text("Windows 11 Shell & Desktop", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            TaskbarStyle.entries.forEach { st ->
                                FilterChip(
                                    selected = state.settings.taskbarStyle == st,
                                    onClick = { onUpdateSettings { it.copy(taskbarStyle = st) } },
                                    label = { Text(st.label, fontSize = 10.sp) }
                                )
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            SettingsSwitch("Floating Taskbar", state.settings.floatingTaskbar) { v -> onUpdateSettings { it.copy(floatingTaskbar = v) } }
                            SettingsSwitch("Floating Dev Button", state.settings.showDevMenuButton) { v -> onUpdateSettings { it.copy(showDevMenuButton = v) } }
                        }
                        Text("Window Corner Radius: ${state.settings.windowCornerRadiusDp}dp • Desktop Icon Size: ${state.settings.desktopIconSizeDp}dp", fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Slider(value = state.settings.windowCornerRadiusDp.toFloat(), onValueChange = { v -> onUpdateSettings { it.copy(windowCornerRadiusDp = v.roundToInt()) } }, valueRange = 4f..24f, modifier = Modifier.weight(1f))
                            Slider(value = state.settings.desktopIconSizeDp.toFloat(), onValueChange = { v -> onUpdateSettings { it.copy(desktopIconSizeDp = v.roundToInt()) } }, valueRange = 36f..54f, modifier = Modifier.weight(1f))
                        }
                    }
                    item {
                        Text("Browser Speed & Anti-Lag Engine", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            SettingsSwitch("GPU Hardware Accel", state.settings.browserGpuAcceleration) { v -> onUpdateSettings { it.copy(browserGpuAcceleration = v) } }
                            SettingsSwitch("Desktop Mode UA", state.settings.browserDesktopMode) { v -> onUpdateSettings { it.copy(browserDesktopMode = v) } }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            SettingsSwitch("Popup Shield", state.settings.browserBlockPopups) { v -> onUpdateSettings { it.copy(browserBlockPopups = v) } }
                            SettingsSwitch("3rd-Party Cookies", state.settings.browserThirdPartyCookies) { v -> onUpdateSettings { it.copy(browserThirdPartyCookies = v) } }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            SettingsSwitch("Game Turbo (Ultra-Smooth)", state.settings.gameTurboMode) { v -> onUpdateSettings { it.copy(gameTurboMode = v, browserGpuAcceleration = true) } }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onClearCache) { Text("Clear Browser Cache", fontSize = 10.sp) }
                            OutlinedButton(onClick = onResetAll) { Text("Restore Defaults", fontSize = 10.sp) }
                        }
                    }
                }
            }

            // ---------- 4: THEMES & SYSTEM TAB ----------
            4 -> {
                val verifiedCount = state.bootFiles.count { it.status == BootFileStatus.VERIFIED }
                val driverCount = state.drivers.count { it.isInstalled }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    item {
                        Text("Theme & Accent Colors", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AccentPreset.entries.forEach { preset ->
                                val selected = state.settings.accentPreset == preset
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(preset.primary)
                                        .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.Transparent, CircleShape)
                                        .clickable { onSetAccent(preset) }
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Text("Dark Glass", fontSize = 11.sp)
                            Switch(checked = state.settings.isDarkMode, onCheckedChange = { d -> onUpdateSettings { it.copy(isDarkMode = d) } })
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Window Glass Opacity", fontSize = 11.sp)
                            Text("${(state.settings.windowOpacity * 100).toInt()}%", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                        }
                        Slider(value = state.settings.windowOpacity, onValueChange = { v -> onUpdateSettings { it.copy(windowOpacity = v) } }, valueRange = 0.68f..1.0f)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Desktop Clock", fontSize = 11.sp)
                                Spacer(Modifier.width(6.dp))
                                Switch(checked = state.settings.showDesktopClock, onCheckedChange = { v -> onUpdateSettings { it.copy(showDesktopClock = v) } })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("24h Clock", fontSize = 11.sp)
                                Spacer(Modifier.width(6.dp))
                                Switch(checked = state.settings.use24HourClock, onCheckedChange = { v -> onUpdateSettings { it.copy(use24HourClock = v) } })
                            }
                        }
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(0.6f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Security, null, tint = VerifiedGreen)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("NVOC • NV.iso Verified Boot", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(
                                            "Files: $verifiedCount/${state.bootFiles.size} • Drivers: $driverCount/${state.drivers.size} • ${PcAppCatalog.count}+ PC Apps • ${CursorCatalog.count} Cursors",
                                            fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Button(onClick = onOpenSetup, modifier = Modifier.height(34.dp)) { Text("Open Setup", fontSize = 10.sp) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 10.sp)
        Spacer(Modifier.width(6.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun NvocTerminalApp(state: NvocUiState, storage: NvocStorage) {
    var cwd by remember { mutableStateOf(storage.fsRoot.absolutePath) }
    var input by remember { mutableStateOf("") }
    val lines = remember {
        mutableStateListOf(
            TerminalLine("NVOC Shell v4.2 — Verified Boot (NV.iso)", isAccent = true),
            TerminalLine("Type 'help' for commands: ls, cd, pwd, cat, mkdir, neofetch, verify, apps, clear")
        )
    }
    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) { if (lines.isNotEmpty()) listState.animateScrollToItem(lines.lastIndex) }

    val runCommand: (String) -> Unit = { raw ->
        val cmdLine = raw.trim()
        input = ""
        if (cmdLine.isNotEmpty()) {
            lines.add(TerminalLine("nvoc@pc:~$ $cmdLine", isCommand = true))
            val parts = cmdLine.split(Regex("\\s+"))
            when (parts[0].lowercase()) {
                "clear" -> lines.clear()
                "help" -> lines.add(TerminalLine("Commands: help, ls, pwd, cd, cat, mkdir, neofetch, verify, apps, date, uname, whoami, clear"))
                "whoami" -> lines.add(TerminalLine("nvoc_admin"))
                "uname" -> lines.add(TerminalLine("NVOC 4.2.0 NV.iso • ${CursorCatalog.count} Cursors • ${WallpaperCatalog.count} Wallpapers"))
                "date" -> lines.add(TerminalLine(Date().toString()))
                "pwd" -> lines.add(TerminalLine("/${File(cwd).relativeTo(storage.fsRoot).path}".replace("//", "/")))
                "ls" -> lines.add(TerminalLine(storage.listDirectory(cwd).joinToString("   ") { if (it.isDirectory) "[${it.name}]" else it.name }.ifBlank { "(empty)" }))
                "cd" -> {
                    val arg = parts.getOrNull(1) ?: ""
                    val target = when (arg) {
                        "", "/" -> storage.fsRoot
                        ".." -> File(cwd).parentFile?.takeIf { it.canonicalPath.startsWith(storage.fsRoot.canonicalPath) } ?: storage.fsRoot
                        else -> storage.resolveSafeFile("$cwd/$arg")
                    }
                    if (target != null && target.exists() && target.isDirectory) cwd = target.canonicalPath
                    else lines.add(TerminalLine("cd: directory not found: $arg", isError = true))
                }
                "mkdir" -> {
                    val arg = parts.getOrNull(1)
                    if (arg != null && storage.createDirectory(cwd, arg)) lines.add(TerminalLine("Created folder: $arg", isAccent = true))
                    else lines.add(TerminalLine("Usage: mkdir <name>", isError = true))
                }
                "cat" -> {
                    val arg = parts.getOrNull(1)
                    val f = arg?.let { storage.resolveSafeFile("$cwd/$it") }
                    if (f != null && f.exists() && f.isFile) lines.add(TerminalLine(storage.readFileText(f.absolutePath).take(600)))
                    else lines.add(TerminalLine("cat: file not found", isError = true))
                }
                "verify" -> state.bootFiles.forEach { bf ->
                    val mark = if (bf.status == BootFileStatus.VERIFIED) "✓ VERIFIED" else "○ MISSING"
                    lines.add(TerminalLine("[$mark] ${bf.fileName}", isAccent = bf.status == BootFileStatus.VERIFIED))
                }
                "apps" -> lines.add(TerminalLine("Installed apps (${state.installedApps.size}): " + state.installedApps.joinToString(", ") { "${it.name}.${it.extension}" }))
                "neofetch" -> {
                    lines.add(TerminalLine("  /\\_/\\   NVOC (NV Operating Computer)", isAccent = true))
                    lines.add(TerminalLine(" ( o.o )  Kernel : NV.iso Verified Boot v4.2"))
                    lines.add(TerminalLine("  > ^ <   Catalog: ${CursorCatalog.count} Cursors • ${WallpaperCatalog.count} Wallpapers"))
                    lines.add(TerminalLine("          RAM    : ${state.ramUsedMb}MB / ${state.ramTotalMb}MB"))
                }
                else -> lines.add(TerminalLine("Unknown command: ${parts[0]} (try 'help')", isError = true))
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF060A12)).padding(10.dp)) {
        LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            items(lines) { line ->
                Text(
                    line.text, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp,
                    color = when { line.isError -> Color(0xFFFB7185); line.isCommand -> MaterialTheme.colorScheme.secondary; line.isAccent -> VerifiedGreen; else -> Color(0xFFE2E8F0) }
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF101829)).padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text("nvoc@pc:~$ ", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
            BasicTextField(
                value = input, onValueChange = { input = it }, singleLine = true,
                textStyle = TextStyle(color = Color.White, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { runCommand(input) }),
                modifier = Modifier.weight(1f).testTag("terminal_input")
            )
        }
    }
}

@Composable
fun NvocSystemMonitorApp(state: NvocUiState) {
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val cores = remember { Runtime.getRuntime().availableProcessors() }
    val ramRatio = (state.ramUsedMb.toFloat() / state.ramTotalMb.coerceAtLeast(1)).coerceIn(0f, 1f)
    val verifiedFiles = state.bootFiles.count { it.status == BootFileStatus.VERIFIED }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill("RAM Used", "${state.ramUsedMb}/${state.ramTotalMb} MB", accent, Modifier.weight(1f))
            StatPill("CPU Cores", "$cores Threads", secondary, Modifier.weight(1f))
            StatPill("Boot Files", "$verifiedFiles/${state.bootFiles.size}", VerifiedGreen, Modifier.weight(1f))
            StatPill("Open Windows", "${state.windows.size}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
        }
        Surface(
            shape = RoundedCornerShape(12.dp), color = Color(0xFF070C17),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text("WebProcessor & OS Load History", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = secondary)
                Spacer(Modifier.height(6.dp))
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pts = state.cpuHistory
                    if (pts.size < 2) return@Canvas
                    val stepX = size.width / (pts.size - 1)
                    val path = Path()
                    pts.forEachIndexed { idx, v ->
                        val x = idx * stepX
                        val y = size.height * (1f - v.coerceIn(0.05f, 0.95f))
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    for (g in 1..3) { val gy = size.height * (g / 4f); drawLine(Color(0x22FFFFFF), Offset(0f, gy), Offset(size.width, gy), 1f) }
                    drawPath(path, color = accent, style = Stroke(width = 3.2f))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Memory Pressure: ${(ramRatio * 100).toInt()}% • Uptime: ${state.uptimeSeconds}s", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, null, tint = VerifiedGreen, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("1K Smooth Mode", color = VerifiedGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, color: Color, modifier: Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(0.5f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
