package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CursorCatalog
import com.example.data.FeatureCatalog
import com.example.data.PcAppCatalog
import com.example.data.WallpaperCatalog
import com.example.model.BuiltInAppType
import com.example.model.DesktopSettings
import com.example.model.InstalledApp
import com.example.model.InstalledAppKind
import com.example.model.NvocUiState
import com.example.model.PcServerProfile
import com.example.model.TaskbarStyle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun NvocTaskbar(
    state: NvocUiState,
    onLionClick: () -> Unit,
    onOpenCommandPalette: () -> Unit,
    onTileWindows: () -> Unit,
    onWindowTabClick: (String) -> Unit,
    onToggleTrackpad: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleQuickPanel: () -> Unit,
    onQuickOpenApp: (BuiltInAppType) -> Unit,
    modifier: Modifier = Modifier
) {
    var timeText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }
    val locale = LocalLocale.current.platformLocale

    LaunchedEffect(state.settings.use24HourClock, locale) {
        val tFmt = SimpleDateFormat(if (state.settings.use24HourClock) "HH:mm" else "h:mm a", locale)
        val dFmt = SimpleDateFormat("MMM d", locale)
        while (true) {
            val now = Date()
            timeText = tFmt.format(now)
            dateText = dFmt.format(now)
            delay(1000)
        }
    }

    val isFloating = state.settings.floatingTaskbar
    val isCentered = state.settings.taskbarStyle == TaskbarStyle.WIN11_CENTERED
    val barHeight = if (state.settings.taskbarCompact) 48.dp else 52.dp
    val bgColor = if (state.settings.isDarkMode) Color(0xD80A1020) else Color(0xE8EEF2F8)
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_nvoc_lion) else null
    val pinnedApps = remember {
        listOf(
            BuiltInAppType.BROWSER,
            BuiltInAppType.APP_STORE,
            BuiltInAppType.POKI_GAMES,
            BuiltInAppType.NETFLIX,
            BuiltInAppType.INSTAGRAM,
            BuiltInAppType.YOUTUBE,
            BuiltInAppType.FILES
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (isFloating) 8.dp else 0.dp,
                vertical = if (isFloating) 4.dp else 0.dp
            )
    ) {
        Surface(
            shape = if (isFloating) RoundedCornerShape(16.dp) else RoundedCornerShape(0.dp),
            color = bgColor,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
            shadowElevation = if (isFloating) 16.dp else 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isCentered) {
                    // Left: Compact Search / 5K+ Feature pill + DPI indicator
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.32f)),
                        modifier = Modifier
                            .height(32.dp)
                            .clickable(onClick = onOpenCommandPalette)
                            .testTag("taskbar_command_palette_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = state.settings.resolutionPreset.shortLabel,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Center: Windows 11-style centered Lion Start + Pinned Icons + Open Windows
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LionStartButton(
                            isOpen = state.startMenuOpen,
                            preview = preview,
                            onClick = onLionClick
                        )
                        pinnedApps.forEach { app ->
                            val isRunning = state.windows.any { it.appType == app }
                            val isActive = state.windows.any { it.id == state.activeWindowId && it.appType == app && !it.isMinimized }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.testTag("taskbar_quick_${app.name.lowercase()}")
                            ) {
                                IconButton(
                                    onClick = { onQuickOpenApp(app) }
                                ) {
                                    NvocAppLogo(type = app, size = 22.dp)
                                }
                                Box(
                                    modifier = Modifier
                                        .width(if (isActive) 16.dp else if (isRunning) 6.dp else 0.dp)
                                        .height(2.5.dp)
                                        .clip(CircleShape)
                                        .background(if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(0.6f))
                                )
                            }
                        }
                        if (state.windows.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .width(1.dp)
                                    .height(22.dp)
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(state.windows.take(4), key = { it.id }) { win ->
                                    val isFocused = win.id == state.activeWindowId && !win.isMinimized
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isFocused) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isFocused) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else Color.Transparent
                                        ),
                                        modifier = Modifier
                                            .height(32.dp)
                                            .clickable { onWindowTabClick(win.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (!win.customIconUrl.isNullOrBlank()) {
                                                AsyncImage(
                                                    model = win.customIconUrl,
                                                    contentDescription = win.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp))
                                                )
                                            } else {
                                                NvocAppLogo(type = win.appType, size = 16.dp)
                                            }
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = win.title,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 9.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.width(54.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Classic Left Layout
                    LionStartButton(isOpen = state.startMenuOpen, preview = preview, onClick = onLionClick)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.35f)),
                        modifier = Modifier
                            .height(32.dp)
                            .clickable(onClick = onOpenCommandPalette)
                            .testTag("taskbar_command_palette_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${FeatureCatalog.totalCount / 1000}K+", color = MaterialTheme.colorScheme.onSurface, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        pinnedApps.take(5).forEach { app ->
                            IconButton(onClick = { onQuickOpenApp(app) }, modifier = Modifier.testTag("taskbar_quick_${app.name.lowercase()}")) {
                                NvocAppLogo(type = app, size = 21.dp)
                            }
                        }
                    }
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(state.windows, key = { it.id }) { win ->
                            val isFocused = win.id == state.activeWindowId && !win.isMinimized
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isFocused) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, if (isFocused) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else Color.Transparent),
                                modifier = Modifier.height(32.dp).clickable { onWindowTabClick(win.id) }
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                    NvocAppLogo(type = win.appType, size = 15.dp)
                                    Spacer(Modifier.width(4.dp))
                                    Text(win.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(60.dp))
                                }
                            }
                        }
                    }
                }

                // Right System Tray (clickable pill opens Windows 11 Quick Control Center!)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onTileWindows, modifier = Modifier.testTag("taskbar_tile_button")) {
                        Icon(Icons.Rounded.GridView, contentDescription = "Tile Windows", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onToggleTrackpad, modifier = Modifier.testTag("taskbar_cursor_pad_button")) {
                        Icon(
                            imageVector = Icons.Rounded.Mouse,
                            contentDescription = "Toggle PC Trackpad",
                            tint = if (state.settings.showTrackpadDock) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onToggleDarkMode, modifier = Modifier.testTag("taskbar_theme_toggle_button")) {
                        Icon(
                            imageVector = if (state.settings.isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            contentDescription = "Toggle Dark/Light Theme",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (state.quickPanelOpen) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else Color.Transparent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleQuickPanel)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("taskbar_quick_panel_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Volume", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = if (state.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                                contentDescription = "Network status",
                                tint = if (state.wifiConnected) VerifiedGreen else Color(0xFFFB7185),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = "Battery", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(start = 5.dp)) {
                                Text(timeText, color = MaterialTheme.colorScheme.onSurface, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(dateText, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LionStartButton(
    isOpen: Boolean,
    preview: androidx.compose.ui.graphics.painter.Painter?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isOpen) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag("taskbar_lion_start_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .border(
                    width = if (isOpen) 2.dp else 1.2.dp,
                    brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = R.drawable.img_nvoc_lion,
                contentDescription = "NVOC Lion Start Menu",
                placeholder = preview,
                error = preview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        }
    }
}

@Composable
fun LionStartMenu(
    visible: Boolean,
    query: String,
    installedApps: List<InstalledApp>,
    isDarkMode: Boolean,
    onQueryChange: (String) -> Unit,
    onOpenBuiltIn: (BuiltInAppType) -> Unit,
    onLaunchInstalled: (InstalledApp) -> Unit,
    onOpenSetup: () -> Unit,
    onReplayBoot: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 4 } + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + slideOutVertically { it / 4 },
        modifier = modifier
    ) {
        val systemApps = BuiltInAppType.entries.filter { it.isSystemApp }
        val filteredSystem = systemApps.filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
        val filteredInstalled = installedApps.filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isDarkMode) Color(0xF20B101E) else Color(0xF6F8FAFC),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            shadowElevation = 22.dp,
            modifier = Modifier
                .width(500.dp)
                .height(338.dp)
                .testTag("lion_start_menu")
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_nvoc_lion) else null
                        AsyncImage(
                            model = R.drawable.img_nvoc_lion,
                            contentDescription = "NVOC",
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(26.dp).clip(CircleShape).border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("NVOC All Apps", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(
                        "${PcAppCatalog.count}+ PC Apps • ${CursorCatalog.count} cursors • ${WallpaperCatalog.count} walls",
                        color = MaterialTheme.colorScheme.secondary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp
                    )
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search Blender, MX, Prime, HTTPS, ${PcAppCatalog.count}+ Store...", fontSize = 10.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_menu_search")
                )

                Spacer(Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(6),
                    contentPadding = PaddingValues(vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredSystem) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenBuiltIn(app) }
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .testTag("start_app_${app.name.lowercase()}")
                        ) {
                            NvocAppLogo(type = app, size = 30.dp)
                            Spacer(Modifier.height(3.dp))
                            Text(app.shortLabel, color = MaterialTheme.colorScheme.onSurface, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                    items(filteredInstalled, key = { it.id }) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onLaunchInstalled(app) }
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(Color(app.accentColorHex).copy(0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!app.customIconUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = app.customIconUrl,
                                        contentDescription = app.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Icon(
                                        imageVector = when (app.kind) {
                                            InstalledAppKind.APK -> Icons.Rounded.Android
                                            InstalledAppKind.EXE -> Icons.Rounded.DesktopWindows
                                            else -> Icons.Rounded.Web
                                        },
                                        contentDescription = app.name,
                                        tint = Color(app.accentColorHex),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(app.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "nvoc_admin • ${FeatureCatalog.totalCount}+ tools",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row {
                        TextButton(onClick = onOpenSetup) {
                            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Boot Setup", fontSize = 10.sp)
                        }
                        TextButton(onClick = onReplayBoot) {
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = Color(0xFFFB7185), modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Restart", color = Color(0xFFFB7185), fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickControlCenterPopup(
    visible: Boolean,
    state: NvocUiState,
    onUpdateSettings: ((DesktopSettings) -> DesktopSettings) -> Unit,
    onOpenDevMenu: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onSwitchServer: (PcServerProfile) -> Unit = {},
    onOpenHttpsLab: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = visible, enter = fadeIn() + slideInVertically { it / 5 }, exit = fadeOut(), modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (state.settings.isDarkMode) Color(0xF20D1426) else Color(0xF6F8FAFC),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.45f)),
            shadowElevation = 18.dp,
            modifier = Modifier.width(292.dp).testTag("win11_quick_panel")
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Quick Settings • ${state.settings.activeServer.shortLabel}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickTile("Dark", Icons.Rounded.DarkMode, state.settings.isDarkMode, Modifier.weight(1f)) {
                        onUpdateSettings { it.copy(isDarkMode = !it.isDarkMode) }
                    }
                    QuickTile("GPU Web", Icons.Rounded.Speed, state.settings.browserGpuAcceleration, Modifier.weight(1f)) {
                        onUpdateSettings { it.copy(browserGpuAcceleration = !it.browserGpuAcceleration) }
                    }
                    QuickTile("PC UA", Icons.Rounded.Computer, state.settings.browserDesktopMode, Modifier.weight(1f)) {
                        onUpdateSettings { it.copy(browserDesktopMode = !it.browserDesktopMode) }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickTile("Turbo", Icons.Rounded.Speed, state.settings.gameTurboMode, Modifier.weight(1f)) {
                        onUpdateSettings { it.copy(gameTurboMode = !it.gameTurboMode, browserGpuAcceleration = true) }
                    }
                    QuickTile("Dev 2×", Icons.Rounded.Build, state.settings.showDevMenuButton, Modifier.weight(1f)) {
                        onOpenDevMenu()
                    }
                    QuickTile("DPI", Icons.Rounded.DisplaySettings, state.settings.customScaleEnabled, Modifier.weight(1f)) {
                        onOpenDisplaySettings()
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickTile("Trackpad", Icons.Rounded.Mouse, state.settings.showTrackpadDock, Modifier.weight(1f)) {
                        onUpdateSettings { it.copy(showTrackpadDock = !it.showTrackpadDock, cursorEnabled = true) }
                    }
                    val nextServer = when (state.settings.activeServer) {
                        PcServerProfile.NVOC -> PcServerProfile.XTRO_HYPER
                        PcServerProfile.XTRO_HYPER -> PcServerProfile.AURORA_PC
                        PcServerProfile.AURORA_PC -> PcServerProfile.NVOC
                    }
                    QuickTile("→ ${nextServer.shortLabel}", Icons.Rounded.SwapHoriz, state.settings.activeServer != PcServerProfile.NVOC, Modifier.weight(1f)) {
                        onSwitchServer(nextServer)
                    }
                    QuickTile("HTTPS", Icons.Rounded.Lock, false, Modifier.weight(1f)) {
                        onOpenHttpsLab()
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.BrightnessHigh, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Slider(
                        value = state.settings.brightnessLevel,
                        onValueChange = { v -> onUpdateSettings { it.copy(brightnessLevel = v) } },
                        valueRange = 0.35f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VolumeUp, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Slider(
                        value = state.settings.volumeLevel,
                        onValueChange = { v -> onUpdateSettings { it.copy(volumeLevel = v) } },
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    label: String,
    icon: ImageVector,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) MaterialTheme.colorScheme.primary.copy(0.24f) else MaterialTheme.colorScheme.surfaceVariant.copy(0.55f),
        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(0.5f)),
        modifier = modifier.height(50.dp).clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Text(label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        }
    }
}

@Composable
fun VolumeControlPopup(
    visible: Boolean,
    volume: Float,
    isDarkMode: Boolean,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isDarkMode) Color(0xF00F172A) else Color(0xF5FFFFFF),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 14.dp,
            modifier = Modifier.width(220.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("NV Audio Output", style = MaterialTheme.typography.labelLarge)
                    Text("${(volume * 100).toInt()}%", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
                Slider(value = volume, onValueChange = onVolumeChange, colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary))
            }
        }
    }
}

@Composable
fun FloatingTrackpadDock(
    visible: Boolean,
    onMoveDelta: (dx: Float, dy: Float) -> Unit,
    onTapClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xDC0B1020),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)),
            shadowElevation = 16.dp,
            modifier = Modifier.width(176.dp).height(126.dp)
        ) {
            Column(modifier = Modifier.padding(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("NV Trackpad", color = Color.White, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp)
                    }
                    Text("×", color = Color(0xFFFB7185), modifier = Modifier.clickable(onClick = onClose).padding(horizontal = 6.dp))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF131C31))
                        .border(1.dp, Color(0xFF2B3A5E), RoundedCornerShape(10.dp))
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onMoveDelta(dragAmount.x * 1.8f, dragAmount.y * 1.8f)
                            }
                        }
                        .clickable(onClick = onTapClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Drag to move cursor\nTap to click", color = Color(0xFF94A3B8), fontSize = 9.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
