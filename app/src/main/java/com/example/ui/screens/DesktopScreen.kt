package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CursorCatalog
import com.example.data.FeatureCatalog
import com.example.data.PcAppCatalog
import com.example.data.WallpaperCatalog
import com.example.model.BuiltInAppType
import com.example.model.InstalledAppKind
import com.example.model.NvocUiState
import com.example.ui.apps.NvocAppInstallerApp
import com.example.ui.apps.NvocArcadeApp
import com.example.ui.apps.NvocBlenderApp
import com.example.ui.apps.NvocBrowserApp
import com.example.ui.apps.NvocCalculatorApp
import com.example.ui.apps.NvocCalendarApp
import com.example.ui.apps.NvocClockApp
import com.example.ui.apps.NvocCodeStudioApp
import com.example.ui.apps.NvocFeatureHubApp
import com.example.ui.apps.NvocFilesApp
import com.example.ui.apps.NvocNotesApp
import com.example.ui.apps.NvocPackageInspectorApp
import com.example.ui.apps.NvocPaintApp
import com.example.ui.apps.NvocPcAppStoreApp
import com.example.ui.apps.NvocSettingsApp
import com.example.ui.apps.NvocSystemMonitorApp
import com.example.ui.apps.NvocTerminalApp
import com.example.ui.apps.QuickCommandPalette
import com.example.ui.components.DesktopCursorOverlay
import com.example.ui.components.DesktopWindowFrame
import com.example.ui.components.DevMenuPanel
import com.example.ui.components.FloatingDevButton
import com.example.ui.components.FloatingTrackpadDock
import com.example.ui.components.LionStartMenu
import com.example.ui.components.NvocAppLogo
import com.example.ui.components.NvocTaskbar
import com.example.ui.components.NvocWallpaperLayer
import com.example.ui.components.QuickControlCenterPopup
import com.example.ui.components.VolumeControlPopup
import com.example.ui.theme.BlockedRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VerifiedGreen
import com.example.viewmodel.NvocViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun DesktopScreen(
    state: NvocUiState,
    viewModel: NvocViewModel
) {
    val anyOverlayOpen = state.startMenuOpen ||
        state.volumePopupOpen ||
        state.quickPanelOpen ||
        state.devMenuOpen ||
        state.commandPaletteOpen

    BackHandler(enabled = anyOverlayOpen || state.activeWindowId != null) {
        when {
            anyOverlayOpen -> viewModel.closeOverlays()
            state.activeWindowId != null -> viewModel.minimizeWindow(state.activeWindowId)
        }
    }

    val baseDensity = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(state.settings.cursorEnabled) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val change = event.changes.firstOrNull()
                        if (change != null) {
                            val pos: Offset = change.position
                            viewModel.setCursorPosition(pos.x, pos.y, size.width.toFloat(), size.height.toFloat())
                            if (change.pressed && !change.previousPressed) {
                                viewModel.pulseCursorClick()
                            }
                        }
                    }
                }
            }
    ) {
        val fullWidthPx = with(baseDensity) { maxWidth.toPx() }
        val fullHeightPx = with(baseDensity) { maxHeight.toPx() }

        // Live Smallest-Width (DPI) scaling for the entire NVOC PC shell!
        val effectiveDensity = remember(
            baseDensity,
            fullWidthPx,
            state.settings.customScaleEnabled,
            state.settings.smallestWidthDp,
            state.settings.fontScaleOverride
        ) {
            if (!state.settings.customScaleEnabled) {
                baseDensity
            } else {
                val targetDensity = (fullWidthPx / state.settings.smallestWidthDp.coerceIn(320, 2400))
                    .coerceIn(baseDensity.density * 0.35f, baseDensity.density * 1.85f)
                Density(
                    density = targetDensity,
                    fontScale = (baseDensity.fontScale * state.settings.fontScaleOverride).coerceIn(0.65f, 1.45f)
                )
            }
        }

        CompositionLocalProvider(LocalDensity provides effectiveDensity) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val taskbarHeightDp = (if (state.settings.taskbarCompact) 48f else 52f) +
                    (if (state.settings.floatingTaskbar) 8f else 0f)
                val workspaceWidthDp = maxWidth.value
                val workspaceHeightDp = (maxHeight.value - taskbarHeightDp).coerceAtLeast(220f)
                val iconBoxDp = state.settings.desktopIconSizeDp.dp

                // 1. Live / 1K Static / 123+ Procedural / Custom Photo Wallpaper Layer
                NvocWallpaperLayer(
                    wallpaperId = state.settings.selectedWallpaperId,
                    customUri = state.settings.customWallpaperUri,
                    accent = state.settings.accentPreset
                )

                // 2. Desktop Workspace Area (above taskbar)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = taskbarHeightDp.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { viewModel.closeOverlays() }
                            )
                        }
                ) {
                    // Optional Desktop Clock + Live PC Status Pill (top-right corner)
                    if (state.settings.showDesktopClock) {
                        DesktopClockWidget(
                            use24Hour = state.settings.use24HourClock,
                            ramLabel = "${state.ramUsedMb}/${state.ramTotalMb}MB",
                            resLabel = "${state.settings.resolutionPreset.shortLabel} • ${state.settings.smallestWidthDp}sw",
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp)
                                .clickable { viewModel.toggleDevMenu(2) }
                        )
                    }

                    // Desktop Shortcut Icons Grid with Real Multi-Color App Logos
                    val builtInShortcuts = remember {
                        listOf(
                            BuiltInAppType.BROWSER,
                            BuiltInAppType.POKI_GAMES,
                            BuiltInAppType.BGAMES,
                            BuiltInAppType.NETFLIX,
                            BuiltInAppType.INSTAGRAM,
                            BuiltInAppType.YOUTUBE,
                            BuiltInAppType.BLENDER_3D,
                            BuiltInAppType.APP_STORE,
                            BuiltInAppType.FILES,
                            BuiltInAppType.CODE_STUDIO,
                            BuiltInAppType.APP_INSTALLER,
                            BuiltInAppType.SETTINGS,
                            BuiltInAppType.TERMINAL,
                            BuiltInAppType.MONITOR,
                            BuiltInAppType.CALCULATOR,
                            BuiltInAppType.PAINT,
                            BuiltInAppType.NOTES,
                            BuiltInAppType.CLOCK,
                            BuiltInAppType.CALENDAR,
                            BuiltInAppType.ARCADE,
                            BuiltInAppType.FEATURE_HUB
                        )
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        builtInShortcuts.chunked(5).forEach { col ->
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                col.forEach { app ->
                                    DesktopShortcutTile(
                                        label = app.shortLabel,
                                        iconBoxSize = iconBoxDp,
                                        icon = { NvocAppLogo(type = app, size = iconBoxDp * 0.65f) },
                                        onClick = { viewModel.openApp(app) },
                                        tag = "desktop_icon_${app.name.lowercase()}"
                                    )
                                }
                            }
                        }
                        if (state.installedApps.isNotEmpty()) {
                            state.installedApps.take(8).chunked(4).forEach { col ->
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    col.forEach { app ->
                                        DesktopShortcutTile(
                                            label = app.name,
                                            iconBoxSize = iconBoxDp,
                                            icon = {
                                                if (!app.customIconUrl.isNullOrBlank()) {
                                                    AsyncImage(
                                                        model = app.customIconUrl,
                                                        contentDescription = app.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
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
                                                        modifier = Modifier.size(iconBoxDp * 0.56f)
                                                    )
                                                }
                                            },
                                            onClick = { viewModel.launchInstalledApp(app) },
                                            tag = "desktop_installed_${app.id}"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Multi-Window Stack (Windows 11 Snap Left / Right + Acrylic Glass)
                    state.windows.sortedBy { it.zIndex }.forEach { win ->
                        DesktopWindowFrame(
                            window = win,
                            isActive = win.id == state.activeWindowId,
                            isDarkMode = state.settings.isDarkMode,
                            windowOpacity = state.settings.windowOpacity,
                            cornerRadiusDp = state.settings.windowCornerRadiusDp,
                            desktopWidthDp = workspaceWidthDp,
                            desktopHeightDp = workspaceHeightDp,
                            onFocus = { viewModel.focusWindow(win.id) },
                            onClose = { viewModel.closeWindow(win.id) },
                            onMinimize = { viewModel.minimizeWindow(win.id) },
                            onToggleMaximize = { viewModel.toggleMaximizeWindow(win.id) },
                            onSnapLeft = { viewModel.snapWindowHalf(win.id, left = true, workspaceWidthDp, workspaceHeightDp) },
                            onSnapRight = { viewModel.snapWindowHalf(win.id, left = false, workspaceWidthDp, workspaceHeightDp) },
                            onMoveDelta = { dx, dy -> viewModel.moveWindow(win.id, dx, dy, workspaceWidthDp, workspaceHeightDp) },
                            onResizeDelta = { dw, dh -> viewModel.resizeWindow(win.id, dw, dh, workspaceWidthDp, workspaceHeightDp) }
                        ) {
                            when (win.appType) {
                                BuiltInAppType.BROWSER -> NvocBrowserApp(
                                    initialUrl = win.targetUrl ?: "nvoc://home",
                                    gpuAcceleration = state.settings.browserGpuAcceleration,
                                    defaultDesktopMode = state.settings.browserDesktopMode,
                                    isGameMode = win.isGameMode,
                                    gameTurboMode = state.settings.gameTurboMode,
                                    blockPopups = state.settings.browserBlockPopups,
                                    allowThirdPartyCookies = state.settings.browserThirdPartyCookies,
                                    cacheVersion = state.browserCacheVersion,
                                    onInstallCurrentSite = { title, url -> viewModel.installWebsiteApp(title, url) }
                                )
                                BuiltInAppType.YOUTUBE -> NvocBrowserApp(
                                    initialUrl = "https://m.youtube.com",
                                    isYouTubeMode = true,
                                    gpuAcceleration = state.settings.browserGpuAcceleration,
                                    defaultDesktopMode = state.settings.browserDesktopMode,
                                    gameTurboMode = state.settings.gameTurboMode,
                                    blockPopups = state.settings.browserBlockPopups,
                                    allowThirdPartyCookies = state.settings.browserThirdPartyCookies,
                                    cacheVersion = state.browserCacheVersion,
                                    onInstallCurrentSite = { title, url -> viewModel.installWebsiteApp(title, url) }
                                )
                                BuiltInAppType.POKI_GAMES -> NvocBrowserApp(
                                    initialUrl = "https://poki.com",
                                    hideQuickStrip = true,
                                    gpuAcceleration = true,
                                    defaultDesktopMode = true,
                                    isGameMode = true,
                                    gameTurboMode = state.settings.gameTurboMode,
                                    blockPopups = state.settings.browserBlockPopups,
                                    allowThirdPartyCookies = state.settings.browserThirdPartyCookies,
                                    cacheVersion = state.browserCacheVersion,
                                    onInstallCurrentSite = { title, url -> viewModel.installWebsiteApp(title, url) }
                                )
                                BuiltInAppType.BGAMES -> NvocBrowserApp(
                                    initialUrl = "https://www.bgames.com",
                                    hideQuickStrip = true,
                                    gpuAcceleration = true,
                                    defaultDesktopMode = true,
                                    isGameMode = true,
                                    gameTurboMode = state.settings.gameTurboMode,
                                    blockPopups = state.settings.browserBlockPopups,
                                    allowThirdPartyCookies = state.settings.browserThirdPartyCookies,
                                    cacheVersion = state.browserCacheVersion,
                                    onInstallCurrentSite = { title, url -> viewModel.installWebsiteApp(title, url) }
                                )
                                BuiltInAppType.NETFLIX -> NvocBrowserApp(
                                    initialUrl = "https://www.netflix.com",
                                    hideQuickStrip = true,
                                    gpuAcceleration = true,
                                    defaultDesktopMode = true,
                                    gameTurboMode = state.settings.gameTurboMode,
                                    blockPopups = state.settings.browserBlockPopups,
                                    allowThirdPartyCookies = true,
                                    cacheVersion = state.browserCacheVersion,
                                    onInstallCurrentSite = { title, url -> viewModel.installWebsiteApp(title, url) }
                                )
                                BuiltInAppType.INSTAGRAM -> NvocBrowserApp(
                                    initialUrl = "https://www.instagram.com",
                                    hideQuickStrip = true,
                                    gpuAcceleration = state.settings.browserGpuAcceleration,
                                    defaultDesktopMode = state.settings.browserDesktopMode,
                                    gameTurboMode = state.settings.gameTurboMode,
                                    blockPopups = state.settings.browserBlockPopups,
                                    allowThirdPartyCookies = true,
                                    cacheVersion = state.browserCacheVersion,
                                    onInstallCurrentSite = { title, url -> viewModel.installWebsiteApp(title, url) }
                                )
                                BuiltInAppType.BLENDER_3D -> NvocBlenderApp(
                                    storage = viewModel.storage,
                                    onOpenWebTool = { name, url ->
                                        viewModel.openApp(
                                            appType = BuiltInAppType.WEB_APP,
                                            targetUrl = url,
                                            customTitle = name,
                                            forceDesktopUa = true
                                        )
                                    },
                                    onToast = { viewModel.showToast(it) }
                                )
                                BuiltInAppType.APP_STORE -> NvocPcAppStoreApp(
                                    onLaunchApp = { catalogApp ->
                                        viewModel.openApp(
                                            appType = BuiltInAppType.WEB_APP,
                                            targetUrl = catalogApp.url,
                                            customTitle = catalogApp.name,
                                            forceDesktopUa = catalogApp.forceDesktopUa
                                        )
                                    },
                                    onInstallApp = { catalogApp ->
                                        viewModel.installWebsiteApp(
                                            name = catalogApp.name,
                                            rawUrl = catalogApp.url,
                                            accentColorHex = catalogApp.colorHex
                                        )
                                    }
                                )
                                BuiltInAppType.FILES -> NvocFilesApp(
                                    storage = viewModel.storage,
                                    onOpenInStudio = { path, title -> viewModel.openApp(BuiltInAppType.CODE_STUDIO, targetFilePath = path, customTitle = "Studio — $title") },
                                    onRunHtmlFile = { path, title -> viewModel.openApp(BuiltInAppType.WEB_APP, targetFilePath = path, customTitle = title) },
                                    onToast = { viewModel.showToast(it) }
                                )
                                BuiltInAppType.CODE_STUDIO, BuiltInAppType.CODE_APP -> NvocCodeStudioApp(
                                    storage = viewModel.storage,
                                    initialFilePath = win.targetFilePath,
                                    onRunHtml = { path, title -> viewModel.openApp(BuiltInAppType.WEB_APP, targetFilePath = path, customTitle = title) },
                                    onToast = { viewModel.showToast(it) }
                                )
                                BuiltInAppType.WEB_APP -> NvocBrowserApp(
                                    initialUrl = win.targetUrl ?: "nvoc://home",
                                    localHtmlFilePath = win.targetFilePath,
                                    hideQuickStrip = true,
                                    gpuAcceleration = state.settings.browserGpuAcceleration || win.isGameMode,
                                    defaultDesktopMode = win.forceDesktopUa || state.settings.browserDesktopMode,
                                    isGameMode = win.isGameMode,
                                    gameTurboMode = state.settings.gameTurboMode,
                                    blockPopups = state.settings.browserBlockPopups,
                                    allowThirdPartyCookies = state.settings.browserThirdPartyCookies,
                                    cacheVersion = state.browserCacheVersion
                                )
                                BuiltInAppType.APP_INSTALLER -> NvocAppInstallerApp(
                                    installedApps = state.installedApps,
                                    onInstallFromUri = { uri -> viewModel.installAppFromUri(uri) },
                                    onInstallWebsite = { name, url -> viewModel.installWebsiteApp(name, url) },
                                    onInstallCodeApp = { name, ext, code -> viewModel.installSourceCodeApp(name, ext, code) },
                                    onLaunchApp = { app -> viewModel.launchInstalledApp(app) },
                                    onUninstallApp = { id -> viewModel.uninstallApp(id) }
                                )
                                BuiltInAppType.SETTINGS -> NvocSettingsApp(
                                    state = state,
                                    onUpdateSettings = { fn -> viewModel.updateSettings(fn) },
                                    onSetAccent = { viewModel.setAccent(it) },
                                    onSetSelectedWallpaper = { viewModel.setSelectedWallpaper(it) },
                                    onSetCustomWallpaper = { viewModel.setCustomWallpaper(it) },
                                    onSetSelectedCursor = { viewModel.setSelectedCursor(it) },
                                    onOpenSetup = { viewModel.goToSetup() },
                                    onResetDisplay = { viewModel.resetDisplaySettings() },
                                    onResetAll = { viewModel.resetAllSettings() },
                                    onClearCache = { viewModel.clearBrowserCache() }
                                )
                                BuiltInAppType.TERMINAL -> NvocTerminalApp(state = state, storage = viewModel.storage)
                                BuiltInAppType.MONITOR -> NvocSystemMonitorApp(state = state)
                                BuiltInAppType.CALCULATOR -> NvocCalculatorApp()
                                BuiltInAppType.PAINT -> NvocPaintApp()
                                BuiltInAppType.NOTES -> NvocNotesApp(storage = viewModel.storage)
                                BuiltInAppType.CLOCK -> NvocClockApp()
                                BuiltInAppType.CALENDAR -> NvocCalendarApp()
                                BuiltInAppType.ARCADE -> NvocArcadeApp()
                                BuiltInAppType.FEATURE_HUB -> NvocFeatureHubApp(
                                    onRunFeature = { feat -> viewModel.executeFeature(feat, workspaceWidthDp, workspaceHeightDp) }
                                )
                                BuiltInAppType.PACKAGE_INSPECTOR -> NvocPackageInspectorApp(
                                    filePath = win.targetFilePath,
                                    onOpenBrowserSearch = { url -> viewModel.openApp(BuiltInAppType.BROWSER, targetUrl = url) },
                                    onToast = { viewModel.showToast(it) }
                                )
                            }
                        }
                    }

                    // 4. Floating Start Menu (Centered for Win11, Left for Classic!)
                    LionStartMenu(
                        visible = state.startMenuOpen,
                        query = state.startMenuQuery,
                        installedApps = state.installedApps,
                        isDarkMode = state.settings.isDarkMode,
                        onQueryChange = { viewModel.setStartMenuQuery(it) },
                        onOpenBuiltIn = { viewModel.openApp(it) },
                        onLaunchInstalled = { viewModel.launchInstalledApp(it) },
                        onOpenSetup = { viewModel.goToSetup() },
                        onReplayBoot = { viewModel.replayBoot() },
                        modifier = Modifier
                            .align(
                                if (state.settings.taskbarStyle == com.example.model.TaskbarStyle.WIN11_CENTERED) {
                                    Alignment.BottomCenter
                                } else {
                                    Alignment.BottomStart
                                }
                            )
                            .padding(start = 8.dp, bottom = 8.dp)
                    )

                    // 5. PC-Plus Quick Command Palette (Search 5,200+ features!)
                    QuickCommandPalette(
                        visible = state.commandPaletteOpen,
                        onRunFeature = { feat -> viewModel.executeFeature(feat, workspaceWidthDp, workspaceHeightDp) },
                        onDismiss = { viewModel.closeOverlays() },
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                    )

                    // 6. Windows 11 Quick Settings Control Center
                    QuickControlCenterPopup(
                        visible = state.quickPanelOpen,
                        state = state,
                        onUpdateSettings = { fn -> viewModel.updateSettings(fn) },
                        onOpenDevMenu = { viewModel.toggleDevMenu(1) },
                        onOpenDisplaySettings = { viewModel.openApp(BuiltInAppType.SETTINGS) },
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 8.dp)
                    )

                    // 7. Volume Popup (legacy trigger)
                    VolumeControlPopup(
                        visible = state.volumePopupOpen,
                        volume = state.settings.volumeLevel,
                        isDarkMode = state.settings.isDarkMode,
                        onVolumeChange = { v -> viewModel.updateSettings { it.copy(volumeLevel = v) } },
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 90.dp, bottom = 8.dp)
                    )

                    // 8. Optional Mini PC Trackpad Dock
                    FloatingTrackpadDock(
                        visible = state.settings.showTrackpadDock,
                        onMoveDelta = { dx, dy -> viewModel.moveCursorBy(dx, dy, fullWidthPx, fullHeightPx) },
                        onTapClick = { viewModel.pulseCursorClick() },
                        onClose = { viewModel.updateSettings { it.copy(showTrackpadDock = false) } },
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 64.dp)
                    )

                    // 9. Floating Dev Menu Panel (Add URL+Name+Logo Apps, Customize PC, Display/DPI, GitHub APK)
                    DevMenuPanel(
                        state = state,
                        onSelectTab = { viewModel.setDevMenuTab(it) },
                        onClose = { viewModel.closeOverlays() },
                        onUpdateSettings = { fn -> viewModel.updateSettings(fn) },
                        onSetAccent = { viewModel.setAccent(it) },
                        onAddCustomApp = { name, url, iconUrl, accentHex, launchNow ->
                            viewModel.installWebsiteApp(
                                name = name,
                                rawUrl = url,
                                customIconUrl = iconUrl,
                                accentColorHex = accentHex,
                                launchNow = launchNow
                            )
                        },
                        onOpenApp = { viewModel.openApp(it) },
                        onTileWindows = { viewModel.tileWindows(workspaceWidthDp, workspaceHeightDp) },
                        onCascadeWindows = { viewModel.cascadeWindows() },
                        onMinimizeAll = { viewModel.minimizeAllWindows() },
                        onResetDisplay = { viewModel.resetDisplaySettings() },
                        onResetAll = { viewModel.resetAllSettings() },
                        onClearCache = { viewModel.clearBrowserCache() },
                        onOpenSetup = { viewModel.goToSetup() },
                        onReplayBoot = { viewModel.replayBoot() },
                        onToast = { viewModel.showToast(it) },
                        modifier = Modifier.align(Alignment.Center)
                    )

                    // 10. Draggable Floating Dev Button (Double-tap ONLY)
                    if (state.settings.showDevMenuButton) {
                        FloatingDevButton(
                            isOpen = state.devMenuOpen,
                            onClick = { viewModel.toggleDevMenu() },
                            onSingleTapHint = { viewModel.showToast("Double-tap Dev button (2×) to open") },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 14.dp)
                        )
                    }

                    // Toast notification chip
                    state.toastMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xEA0B1020),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)
                        ) {
                            Text(
                                text = msg,
                                color = Color.White,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // 11. Windows 11-Inspired Floating Glass Taskbar
                NvocTaskbar(
                    state = state,
                    onLionClick = { viewModel.toggleStartMenu() },
                    onOpenCommandPalette = { viewModel.toggleCommandPalette() },
                    onTileWindows = { viewModel.tileWindows(workspaceWidthDp, workspaceHeightDp) },
                    onWindowTabClick = { id ->
                        val win = state.windows.find { it.id == id }
                        if (win != null && win.id == state.activeWindowId && !win.isMinimized) {
                            viewModel.minimizeWindow(id)
                        } else {
                            viewModel.focusWindow(id)
                        }
                    },
                    onToggleTrackpad = { viewModel.updateSettings { it.copy(showTrackpadDock = !it.showTrackpadDock, cursorEnabled = true) } },
                    onToggleDarkMode = { viewModel.updateSettings { it.copy(isDarkMode = !it.isDarkMode) } },
                    onToggleQuickPanel = { viewModel.toggleQuickPanel() },
                    onQuickOpenApp = { viewModel.openApp(it) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                // Soft software brightness dimmer tied to Quick Settings slider
                val dimAlpha = (1f - state.settings.brightnessLevel).coerceIn(0f, 0.55f)
                if (dimAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = dimAlpha))
                    )
                }
            }
        }

        // 12. Global Movable PC Cursor Overlay (126+ Cursors!)
        if (state.settings.cursorEnabled) {
            val activeCursor = remember(state.settings.selectedCursorId) {
                CursorCatalog.findById(state.settings.selectedCursorId)
            }
            DesktopCursorOverlay(
                xPx = state.cursorXPx,
                yPx = state.cursorYPx,
                scale = state.settings.cursorScale,
                spec = activeCursor,
                clicking = state.cursorClicking
            )
        }

        // 13. Strict Blocked Package Format Alert Dialog
        state.blockedAlert?.let { alert ->
            AlertDialog(
                onDismissRequest = { viewModel.dismissBlockedAlert() },
                icon = { Icon(Icons.Rounded.Block, contentDescription = null, tint = BlockedRed, modifier = Modifier.size(32.dp)) },
                title = { Text("Blocked Package Format (.${alert.extension})", color = BlockedRed, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("File: ${alert.fileName}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                        Text(alert.reason, fontSize = 12.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissBlockedAlert() },
                        colors = ButtonDefaults.buttonColors(containerColor = BlockedRed, contentColor = Color.White)
                    ) { Text("Understood") }
                }
            )
        }
    }
}

@Composable
private fun DesktopShortcutTile(
    label: String,
    iconBoxSize: androidx.compose.ui.unit.Dp,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(64.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag(tag)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0x88080D1A),
            border = BorderStroke(1.dp, Color(0x38FFFFFF)),
            modifier = Modifier.size(iconBoxSize)
        ) {
            Box(contentAlignment = Alignment.Center) { icon() }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DesktopClockWidget(
    use24Hour: Boolean,
    ramLabel: String,
    resLabel: String,
    modifier: Modifier = Modifier
) {
    var clock by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    val locale = LocalLocale.current.platformLocale
    LaunchedEffect(use24Hour, locale) {
        val tf = SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm a", locale)
        val df = SimpleDateFormat("EEEE, MMM d", locale)
        while (true) {
            val d = Date()
            clock = tf.format(d)
            date = df.format(d)
            delay(1000)
        }
    }
    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x6E080B14))
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(text = clock, color = Color.White, fontFamily = JetBrainsMonoFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(text = date, color = Color(0xFFCBD5E1), fontSize = 10.sp)
        Spacer(Modifier.height(3.dp))
        Text(
            text = "${PcAppCatalog.count}+ PC Apps • ${FeatureCatalog.totalCount}+ Tools • ${WallpaperCatalog.count} Walls",
            color = VerifiedGreen,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 8.sp
        )
        Text(text = "RAM $ramLabel • $resLabel", color = Color(0xFF94A3B8), fontFamily = JetBrainsMonoFontFamily, fontSize = 8.sp)
    }
}
