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
import com.example.model.PcServerProfile
import com.example.ui.apps.AuroraCoreApp
import com.example.ui.apps.AuroraSpreadsheetApp
import com.example.ui.apps.AuroraTasksApp
import com.example.ui.apps.AuroraToolsApp
import com.example.ui.apps.AuroraWriterApp
import com.example.ui.apps.HttpsPluginsApp
import com.example.ui.apps.MediaHubApp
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
import com.example.ui.components.AuroraGlassTaskbar
import com.example.ui.components.AuroraLockScreenOverlay
import com.example.ui.components.AuroraNotificationCenter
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
import com.example.ui.components.ServerSwitchOverlay
import com.example.ui.components.VolumeControlPopup
import com.example.ui.components.XtroUbuntuDock
import com.example.ui.components.XtroUbuntuTopBar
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
        state.commandPaletteOpen ||
        state.auroraNotificationCenterOpen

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
                val isXtro = state.settings.activeServer == PcServerProfile.XTRO_HYPER
                val isAurora = state.settings.activeServer == PcServerProfile.AURORA_PC
                val taskbarHeightDp = when {
                    isXtro -> 0f
                    isAurora -> if (state.settings.auroraBarTop) 0f else 50f
                    else -> (if (state.settings.taskbarCompact) 48f else 52f) +
                        (if (state.settings.floatingTaskbar) 8f else 0f)
                }
                val topInsetDp = when {
                    isXtro -> 34f
                    isAurora && state.settings.auroraBarTop -> 50f
                    else -> 0f
                }
                val startInsetDp = if (isXtro) 56f else 0f
                val workspaceWidthDp = (maxWidth.value - startInsetDp).coerceAtLeast(240f)
                val workspaceHeightDp = (maxHeight.value - taskbarHeightDp - topInsetDp).coerceAtLeast(220f)
                val iconBoxDp = state.settings.desktopIconSizeDp.dp

                // 1. Live / 1K Static / Universe Live / Custom Photo Wallpaper Layer
                NvocWallpaperLayer(
                    wallpaperId = state.settings.selectedWallpaperId,
                    customUri = state.settings.customWallpaperUri,
                    accent = state.settings.accentPreset
                )

                // 2. Desktop Workspace Area (fits cleanly inside NVOC taskbar OR Xtro Ubuntu top bar + left dock)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = startInsetDp.dp, top = topInsetDp.dp, bottom = taskbarHeightDp.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { viewModel.closeOverlays() }
                            )
                        }
                ) {
                    // Optional Desktop Clock + Active PC Identity Pill (top-right corner)
                    if (state.settings.showDesktopClock) {
                        DesktopClockWidget(
                            pcLabel = state.settings.activeServer.label,
                            use24Hour = state.settings.use24HourClock,
                            ramLabel = "${state.ramUsedMb}/${state.ramTotalMb}MB",
                            resLabel = "${state.settings.resolutionPreset.shortLabel} • ${state.settings.smallestWidthDp}sw",
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp)
                                .clickable { viewModel.toggleDevMenu(2) }
                        )
                    }

                    // Separate Desktop Shortcut Apps per PC Computer!
                    val builtInShortcuts = remember(state.settings.activeServer) {
                        when (state.settings.activeServer) {
                            PcServerProfile.AURORA_PC -> listOf(
                                BuiltInAppType.AURORA_CORE,
                                BuiltInAppType.AURORA_WRITER,
                                BuiltInAppType.AURORA_SHEET,
                                BuiltInAppType.AURORA_TASKS,
                                BuiltInAppType.AURORA_TOOLS,
                                BuiltInAppType.BROWSER,
                                BuiltInAppType.FILES,
                                BuiltInAppType.CODE_STUDIO,
                                BuiltInAppType.TERMINAL,
                                BuiltInAppType.HTTPS_PLUGINS,
                                BuiltInAppType.BLENDER_3D,
                                BuiltInAppType.MEDIA_HUB,
                                BuiltInAppType.CALENDAR,
                                BuiltInAppType.NOTES,
                                BuiltInAppType.CALCULATOR,
                                BuiltInAppType.CLOCK,
                                BuiltInAppType.PAINT,
                                BuiltInAppType.SETTINGS
                            )
                            PcServerProfile.XTRO_HYPER -> listOf(
                                BuiltInAppType.TERMINAL,
                                BuiltInAppType.HTTPS_PLUGINS,
                                BuiltInAppType.BLENDER_3D,
                                BuiltInAppType.CODE_STUDIO,
                                BuiltInAppType.APP_INSTALLER,
                                BuiltInAppType.BROWSER,
                                BuiltInAppType.FILES,
                                BuiltInAppType.MONITOR,
                                BuiltInAppType.APP_STORE,
                                BuiltInAppType.MEDIA_HUB,
                                BuiltInAppType.MX_PLAYER,
                                BuiltInAppType.PRIME_VIDEO,
                                BuiltInAppType.NETFLIX,
                                BuiltInAppType.YOUTUBE,
                                BuiltInAppType.SETTINGS,
                                BuiltInAppType.FEATURE_HUB
                            )
                            PcServerProfile.NVOC -> listOf(
                                BuiltInAppType.BROWSER,
                                BuiltInAppType.POKI_GAMES,
                                BuiltInAppType.BGAMES,
                                BuiltInAppType.NETFLIX,
                                BuiltInAppType.INSTAGRAM,
                                BuiltInAppType.YOUTUBE,
                                BuiltInAppType.MX_PLAYER,
                                BuiltInAppType.PRIME_VIDEO,
                                BuiltInAppType.MEDIA_HUB,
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

                    // 3. Multi-Window Stack (STRICTLY isolated per PC computer + Aurora Workspaces + Always-On-Top)
                    val currentPcWindows = remember(state.windows, state.settings.activeServer) {
                        state.windows.filter { it.ownerPc == state.settings.activeServer }
                    }
                    currentPcWindows
                        .filter { !isAurora || it.workspaceIndex == state.activeWorkspace || it.alwaysOnTop }
                        .sortedWith(compareBy<com.example.model.DesktopWindow> { it.alwaysOnTop }.thenBy { it.zIndex })
                        .forEach { win ->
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
                            onResizeDelta = { dw, dh -> viewModel.resizeWindow(win.id, dw, dh, workspaceWidthDp, workspaceHeightDp) },
                            isUbuntuStyle = isXtro,
                            isAuroraStyle = isAurora,
                            onToggleAlwaysOnTop = { viewModel.toggleWindowAlwaysOnTop(win.id) }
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
                                BuiltInAppType.MX_PLAYER -> NvocBrowserApp(
                                    initialUrl = "https://www.mxplayer.in",
                                    hideQuickStrip = true,
                                    gpuAcceleration = true,
                                    defaultDesktopMode = state.settings.browserDesktopMode,
                                    gameTurboMode = state.settings.gameTurboMode,
                                    blockPopups = state.settings.browserBlockPopups,
                                    allowThirdPartyCookies = true,
                                    cacheVersion = state.browserCacheVersion,
                                    onInstallCurrentSite = { title, url -> viewModel.installWebsiteApp(title, url) }
                                )
                                BuiltInAppType.PRIME_VIDEO -> NvocBrowserApp(
                                    initialUrl = "https://www.primevideo.com",
                                    hideQuickStrip = true,
                                    gpuAcceleration = true,
                                    defaultDesktopMode = true,
                                    gameTurboMode = state.settings.gameTurboMode,
                                    blockPopups = state.settings.browserBlockPopups,
                                    allowThirdPartyCookies = true,
                                    cacheVersion = state.browserCacheVersion,
                                    onInstallCurrentSite = { title, url -> viewModel.installWebsiteApp(title, url) }
                                )
                                BuiltInAppType.MEDIA_HUB -> MediaHubApp(
                                    onOpenBuiltIn = { viewModel.openApp(it) },
                                    onOpenWebUrl = { title, url ->
                                        viewModel.openApp(BuiltInAppType.WEB_APP, targetUrl = url, customTitle = title)
                                    }
                                )
                                BuiltInAppType.HTTPS_PLUGINS -> HttpsPluginsApp(
                                    settings = state.settings,
                                    onUpdateSettings = { updated -> viewModel.updateSettings { updated } },
                                    onOpenWebUrl = { title, url ->
                                        viewModel.openApp(BuiltInAppType.WEB_APP, targetUrl = url, customTitle = title)
                                    }
                                )
                                BuiltInAppType.AURORA_CORE -> AuroraCoreApp(
                                    state = state,
                                    storage = viewModel.storage,
                                    onOpenApp = { viewModel.openApp(it) },
                                    onUpdateSettings = { updated -> viewModel.updateSettings { updated } },
                                    onSwitchServer = { viewModel.switchServer(it) },
                                    onSetWorkspace = { viewModel.setWorkspace(it) },
                                    onFocusWindow = { viewModel.focusWindow(it.id) },
                                    onCloseWindow = { viewModel.closeWindow(it) },
                                    onLockScreen = { viewModel.toggleAuroraLock(true) },
                                    onToast = { viewModel.showToast(it) }
                                )
                                BuiltInAppType.AURORA_WRITER -> AuroraWriterApp(
                                    storage = viewModel.storage,
                                    onToast = { viewModel.showToast(it) }
                                )
                                BuiltInAppType.AURORA_SHEET -> AuroraSpreadsheetApp(
                                    storage = viewModel.storage,
                                    onToast = { viewModel.showToast(it) }
                                )
                                BuiltInAppType.AURORA_TASKS -> AuroraTasksApp(
                                    storage = viewModel.storage,
                                    onToast = { viewModel.showToast(it) }
                                )
                                BuiltInAppType.AURORA_TOOLS -> AuroraToolsApp(
                                    storage = viewModel.storage,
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
                        onSwitchServer = { viewModel.switchServer(it) },
                        onOpenHttpsLab = { viewModel.openApp(BuiltInAppType.HTTPS_PLUGINS) },
                        modifier = Modifier
                            .align(if (isXtro) Alignment.TopEnd else Alignment.BottomEnd)
                            .padding(end = 10.dp, top = if (isXtro) 8.dp else 0.dp, bottom = if (isXtro) 0.dp else 8.dp)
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
                        onSwitchServer = { viewModel.switchServer(it) },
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
                    // Aurora Notification Center Panel
                    AuroraNotificationCenter(
                        visible = state.auroraNotificationCenterOpen,
                        notifications = state.auroraNotifications,
                        dndEnabled = state.settings.auroraDnd,
                        onToggleDnd = { viewModel.updateSettings { it.copy(auroraDnd = !it.auroraDnd) } },
                        onDismiss = { viewModel.dismissAuroraNotification(it) },
                        onClearAll = { viewModel.clearAuroraNotifications() },
                        onClose = { viewModel.toggleAuroraNotifications() },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                // 11. Separate OS Shell per PC: NVOC PC Taskbar OR Xtro Hyper Ubuntu Bar+Dock OR AURORA PC Glass Taskbar
                val currentPcWindows = state.windows.filter { it.ownerPc == state.settings.activeServer }
                if (isXtro) {
                    val activeTitle = currentPcWindows.firstOrNull { it.id == state.activeWindowId && !it.isMinimized }?.title
                    XtroUbuntuTopBar(
                        activeWindowTitle = activeTitle,
                        use24Hour = state.settings.use24HourClock,
                        wifiConnected = state.wifiConnected,
                        batteryPercent = state.batteryPercent,
                        onToggleActivities = { viewModel.toggleStartMenu() },
                        onOpenHttpsLab = { viewModel.openApp(BuiltInAppType.HTTPS_PLUGINS) },
                        onSwitchToNvoc = { viewModel.switchServer(PcServerProfile.AURORA_PC) },
                        onToggleQuickPanel = { viewModel.toggleQuickPanel() },
                        onToggleVolume = { viewModel.toggleVolumePopup() },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                    XtroUbuntuDock(
                        windows = currentPcWindows,
                        activeWindowId = state.activeWindowId,
                        onOpenApp = { viewModel.openApp(it) },
                        onFocusWindow = { viewModel.focusWindow(it.id) },
                        onToggleAppDrawer = { viewModel.toggleStartMenu() },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(top = 34.dp)
                    )
                } else if (isAurora) {
                    AuroraGlassTaskbar(
                        windows = currentPcWindows,
                        activeWindowId = state.activeWindowId,
                        activeWorkspace = state.activeWorkspace,
                        unreadCount = state.auroraNotifications.size,
                        dndEnabled = state.settings.auroraDnd,
                        use24Hour = state.settings.use24HourClock,
                        wifiConnected = state.wifiConnected,
                        batteryPercent = state.batteryPercent,
                        onToggleStart = { viewModel.toggleStartMenu() },
                        onOpenSearch = { viewModel.toggleCommandPalette() },
                        onSetWorkspace = { viewModel.setWorkspace(it) },
                        onOpenApp = { viewModel.openApp(it) },
                        onFocusWindow = { viewModel.focusWindow(it.id) },
                        onToggleNotifications = { viewModel.toggleAuroraNotifications() },
                        onCycleServer = { viewModel.switchServer(PcServerProfile.NVOC) },
                        onToggleQuickPanel = { viewModel.toggleQuickPanel() },
                        modifier = Modifier.align(
                            if (state.settings.auroraBarTop) Alignment.TopCenter else Alignment.BottomCenter
                        )
                    )
                } else {
                    NvocTaskbar(
                        state = state.copy(windows = currentPcWindows),
                        onLionClick = { viewModel.toggleStartMenu() },
                        onOpenCommandPalette = { viewModel.toggleCommandPalette() },
                        onTileWindows = { viewModel.tileWindows(workspaceWidthDp, workspaceHeightDp) },
                        onWindowTabClick = { id ->
                            val win = currentPcWindows.find { it.id == id }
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
                }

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

        // 14. Full-Screen Cosmic Warp Transition Overlay (NVOC ↔ Xtro Hyper ↔ AURORA PC)
        ServerSwitchOverlay(
            visible = state.isSwitchingServer,
            targetServer = state.serverSwitchTarget
        )

        // 15. AURORA X Local Lock Screen Overlay
        AuroraLockScreenOverlay(
            visible = state.auroraLockScreenOpen,
            userName = state.settings.auroraUserName,
            use24Hour = state.settings.use24HourClock,
            onUnlock = { viewModel.toggleAuroraLock(false) },
            onSwitchServer = { viewModel.switchServer(it) }
        )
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
    pcLabel: String,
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
        Text(
            text = pcLabel,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(text = clock, color = Color.White, fontFamily = JetBrainsMonoFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(text = date, color = Color(0xFFCBD5E1), fontSize = 10.sp)
        Spacer(Modifier.height(3.dp))
        Text(
            text = "Separate PC • ${PcAppCatalog.count}+ Apps • ${WallpaperCatalog.count} Walls",
            color = VerifiedGreen,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 8.sp
        )
        Text(text = "RAM $ramLabel • $resLabel", color = Color(0xFF94A3B8), fontFamily = JetBrainsMonoFontFamily, fontSize = 8.sp)
    }
}
