package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NvocPackagePolicy
import com.example.data.NvocStorage
import com.example.model.AccentPreset
import com.example.model.AuroraNotificationItem
import com.example.model.BootFileItem
import com.example.model.BootFileStatus
import com.example.model.BuiltInAppType
import com.example.model.CursorStyle
import com.example.model.DesktopSettings
import com.example.model.DesktopWindow
import com.example.model.InstalledApp
import com.example.model.InstalledAppKind
import com.example.model.InstallerResult
import com.example.model.NvocUiState
import com.example.model.OsStage
import com.example.model.PcServerProfile
import com.example.model.WallpaperId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.random.Random

class NvocViewModel(application: Application) : AndroidViewModel(application) {
    val storage = NvocStorage(application.applicationContext)

    private val _uiState = MutableStateFlow(
        NvocUiState(
            stage = OsStage.BOOT,
            bootFiles = storage.defaultBootFiles(),
            drivers = storage.defaultDrivers(),
            settings = storage.loadSettings(),
            installedApps = storage.loadInstalledApps(),
            filesRootPath = storage.fsRoot.absolutePath,
            auroraNotifications = storage.loadAuroraNotifications()
        )
    )
    val uiState: StateFlow<NvocUiState> = _uiState.asStateFlow()

    private var windowCounter = 1
    private var toastJob: Job? = null
    private val accentColors = listOf(0xFFF5B942, 0xFF22D3EE, 0xFFA78BFA, 0xFF34D399, 0xFFFB7185, 0xFF38BDF8)

    init {
        startTelemetryLoop()
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            var tick = 0L
            while (true) {
                val rt = Runtime.getRuntime()
                val usedMb = ((rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L)).toInt().coerceAtLeast(18)
                val maxMb = (rt.maxMemory() / (1024L * 1024L)).toInt().coerceAtLeast(256)
                val appCount = _uiState.value.windows.count { !it.isMinimized }
                val sample = (0.14f + appCount * 0.09f + Random.nextFloat() * 0.14f).coerceIn(0.06f, 0.94f)
                val wifi = isNetworkOnline()
                val bat = readBatteryPercent()
                tick += 1
                _uiState.update { state ->
                    state.copy(
                        ramUsedMb = usedMb,
                        ramTotalMb = maxMb,
                        cpuHistory = (state.cpuHistory.drop(1) + sample),
                        uptimeSeconds = tick * 2L,
                        wifiConnected = wifi,
                        batteryPercent = bat
                    )
                }
                delay(2000)
            }
        }
    }

    private fun isNetworkOnline(): Boolean {
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun readBatteryPercent(): Int {
        val bm = getApplication<Application>().getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 100
        return if (pct in 1..100) pct else 100
    }

    fun goToSetup() {
        _uiState.update { it.copy(stage = OsStage.SETUP, startMenuOpen = false, volumePopupOpen = false) }
    }

    fun replayBoot() {
        _uiState.update { it.copy(stage = OsStage.BOOT, startMenuOpen = false, volumePopupOpen = false) }
    }

    fun startDesktop(withoutFiles: Boolean = false) {
        _uiState.update {
            it.copy(
                stage = OsStage.DESKTOP,
                startMenuOpen = false,
                volumePopupOpen = false
            )
        }
        if (withoutFiles) {
            showToast("NVOC started in Express Mode (no boot files required)")
        } else {
            showToast("NVOC Desktop ready • Verified Boot active")
        }
    }

    fun switchServer(target: PcServerProfile) {
        if (_uiState.value.isSwitchingServer) return
        if (_uiState.value.settings.activeServer == target) {
            showToast("Already running ${target.label}")
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSwitchingServer = true,
                    serverSwitchTarget = target,
                    startMenuOpen = false,
                    quickPanelOpen = false,
                    volumePopupOpen = false,
                    devMenuOpen = false,
                    commandPaletteOpen = false
                )
            }
            delay(850)
            updateSettings { current ->
                when (target) {
                    PcServerProfile.XTRO_HYPER -> current.copy(
                        activeServer = PcServerProfile.XTRO_HYPER,
                        accentPreset = AccentPreset.UBUNTU_ORANGE,
                        selectedWallpaperId = "live_universe_galaxy",
                        isDarkMode = true,
                        gameTurboMode = true,
                        browserGpuAcceleration = true
                    )
                    PcServerProfile.AURORA_PC -> current.copy(
                        activeServer = PcServerProfile.AURORA_PC,
                        accentPreset = AccentPreset.AURORA_NEON,
                        selectedWallpaperId = "live_aurora_x",
                        isDarkMode = true,
                        gameTurboMode = true,
                        browserGpuAcceleration = true
                    )
                    PcServerProfile.NVOC -> current.copy(
                        activeServer = PcServerProfile.NVOC,
                        accentPreset = AccentPreset.SOLAR_GOLD,
                        selectedWallpaperId = "img_blackhole"
                    )
                }
            }
            if (target == PcServerProfile.AURORA_PC) {
                pushAuroraNotification(
                    title = "AURORA X Online",
                    body = "Glass workspaces 1–4, 60-app suite & real storage engine ready.",
                    source = "Aurora Core",
                    isPriority = true
                )
            }
            showToast(
                when (target) {
                    PcServerProfile.XTRO_HYPER -> "☠ Xtro Hyper PC (Ubuntu Universe) ready"
                    PcServerProfile.AURORA_PC -> "✦ AURORA PC (AURORA X Ultimate) ready"
                    PcServerProfile.NVOC -> "✓ Switched to NVOC PC"
                }
            )
            delay(260)
            _uiState.update { state ->
                val nextActive = state.windows
                    .filter { it.ownerPc == target && !it.isMinimized && (target != PcServerProfile.AURORA_PC || it.workspaceIndex == state.activeWorkspace || it.alwaysOnTop) }
                    .maxByOrNull { it.zIndex }?.id
                state.copy(isSwitchingServer = false, serverSwitchTarget = null, activeWindowId = nextActive)
            }
        }
    }

    fun verifyBootFileFromUri(fileId: String, uri: Uri) {
        viewModelScope.launch {
            val target = _uiState.value.bootFiles.find { it.id == fileId } ?: return@launch
            updateBootFile(fileId) {
                it.copy(status = BootFileStatus.VERIFYING, progress = 0.35f, statusNote = "Computing SHA-256...")
            }
            val (pickedName, shaShort, bytesRead) = withContext(Dispatchers.IO) {
                val name = storage.queryDisplayName(uri)
                val (hash, size) = storage.computeSha256Short(uri)
                Triple(name, hash, size)
            }
            delay(450)
            val matchesExpected = pickedName.equals(target.fileName, ignoreCase = true)
            val sizeKb = (bytesRead / 1024L).coerceAtLeast(1L)
            val note = if (matchesExpected) {
                "Verified exact match (${sizeKb} KB)"
            } else {
                "Accepted '$pickedName' (${sizeKb} KB) as ${target.fileName}"
            }
            storage.markBootFileVerified(fileId, pickedName, shaShort, note)
            updateBootFile(fileId) {
                it.copy(
                    status = BootFileStatus.VERIFIED,
                    progress = 1f,
                    importedName = pickedName,
                    sha256Short = shaShort,
                    statusNote = note
                )
            }
            showToast("✓ ${target.fileName} verified (SHA-256: $shaShort)")
        }
    }

    fun downloadMissingBootFile(fileId: String) {
        val item = _uiState.value.bootFiles.find { it.id == fileId } ?: return
        if (item.status == BootFileStatus.DOWNLOADING) return
        viewModelScope.launch {
            updateBootFile(fileId) {
                it.copy(status = BootFileStatus.DOWNLOADING, progress = 0.05f, statusNote = "Connecting to mirror...")
            }
            val steps = 14
            for (i in 1..steps) {
                delay(110)
                val pct = i.toFloat() / steps.toFloat()
                updateBootFile(fileId) {
                    it.copy(
                        progress = pct,
                        statusNote = if (pct < 0.85f) "Downloading ${(pct * 100).toInt()}%..." else "Verifying NV.iso checksum..."
                    )
                }
            }
            val hash = withContext(Dispatchers.IO) {
                storage.stageLocalBootManifest(item)
                storage.copyStringHashShort("${item.fileName}:${item.expectedSizeLabel}:NVOC")
            }
            val note = "Manifest verified (${item.expectedSizeLabel})"
            storage.markBootFileVerified(fileId, item.fileName, hash, note)
            updateBootFile(fileId) {
                it.copy(
                    status = BootFileStatus.VERIFIED,
                    progress = 1f,
                    importedName = item.fileName,
                    sha256Short = hash,
                    statusNote = note
                )
            }
            showToast("✓ ${item.fileName} downloaded & verified")
        }
    }

    private fun updateBootFile(id: String, transform: (BootFileItem) -> BootFileItem) {
        _uiState.update { state ->
            state.copy(bootFiles = state.bootFiles.map { if (it.id == id) transform(it) else it })
        }
    }

    fun downloadDriver(driverId: String) {
        val drv = _uiState.value.drivers.find { it.id == driverId } ?: return
        if (drv.isDownloading || drv.isInstalled) return
        viewModelScope.launch {
            updateDriver(driverId) { it.copy(isDownloading = true, progress = 0.04f, speedLabel = "Connecting...") }
            val steps = 18
            for (i in 1..steps) {
                delay(120)
                val pct = i.toFloat() / steps.toFloat()
                val speed = "%.1f MB/s".format(java.util.Locale.US, 8.4f + Random.nextFloat() * 14.2f)
                updateDriver(driverId) { it.copy(progress = pct, speedLabel = speed) }
            }
            withContext(Dispatchers.IO) {
                storage.stageDriverManifest(drv)
                storage.markDriverInstalled(driverId)
            }
            updateDriver(driverId) {
                it.copy(isDownloading = false, isInstalled = true, progress = 1f, speedLabel = "Installed")
            }
            showToast("✓ ${drv.name} installed")
        }
    }

    fun downloadAllDrivers() {
        _uiState.value.drivers.filter { !it.isInstalled && !it.isDownloading }.forEach {
            downloadDriver(it.id)
        }
    }

    private fun updateDriver(id: String, transform: (com.example.model.DriverPack) -> com.example.model.DriverPack) {
        _uiState.update { state ->
            state.copy(drivers = state.drivers.map { if (it.id == id) transform(it) else it })
        }
    }

    // ---------- Window Management ----------
    fun openApp(
        appType: BuiltInAppType,
        targetUrl: String? = null,
        targetFilePath: String? = null,
        customTitle: String? = null,
        installedAppId: String? = null,
        customIconUrl: String? = null,
        forceDesktopUa: Boolean = false
    ) {
        val current = _uiState.value
        // Reuse existing single-instance system window on THIS PC only
        if (installedAppId == null && targetFilePath == null && targetUrl == null) {
            val existing = current.windows.find {
                it.ownerPc == current.settings.activeServer && it.appType == appType && it.installedAppId == null
            }
            if (existing != null) {
                val maxZ = (current.windows.maxOfOrNull { it.zIndex } ?: 0) + 1
                _uiState.update { state ->
                    state.copy(
                        startMenuOpen = false,
                        volumePopupOpen = false,
                        quickPanelOpen = false,
                        devMenuOpen = false,
                        activeWindowId = existing.id,
                        windows = state.windows.map {
                            if (it.id == existing.id) it.copy(isMinimized = false, zIndex = maxZ, workspaceIndex = current.activeWorkspace) else it
                        }
                    )
                }
                return
            }
        }

        val maxZ = (current.windows.maxOfOrNull { it.zIndex } ?: 0) + 1
        val offset = ((windowCounter % 5) * 20).toFloat()
        val (w, h) = when (appType) {
            BuiltInAppType.BROWSER, BuiltInAppType.YOUTUBE,
            BuiltInAppType.POKI_GAMES, BuiltInAppType.BGAMES,
            BuiltInAppType.NETFLIX, BuiltInAppType.INSTAGRAM,
            BuiltInAppType.MX_PLAYER, BuiltInAppType.PRIME_VIDEO -> 700f to 360f
            BuiltInAppType.BLENDER_3D -> 740f to 372f
            BuiltInAppType.MEDIA_HUB, BuiltInAppType.HTTPS_PLUGINS -> 720f to 372f
            BuiltInAppType.AURORA_CORE -> 735f to 376f
            BuiltInAppType.AURORA_WRITER, BuiltInAppType.AURORA_SHEET,
            BuiltInAppType.AURORA_TOOLS -> 690f to 356f
            BuiltInAppType.AURORA_TASKS -> 540f to 340f
            BuiltInAppType.APP_STORE -> 710f to 365f
            BuiltInAppType.FILES, BuiltInAppType.CODE_STUDIO -> 640f to 340f
            BuiltInAppType.SETTINGS, BuiltInAppType.APP_INSTALLER, BuiltInAppType.FEATURE_HUB -> 690f to 355f
            BuiltInAppType.TERMINAL -> 560f to 300f
            BuiltInAppType.MONITOR -> 520f to 300f
            BuiltInAppType.CALCULATOR -> 340f to 335f
            BuiltInAppType.PAINT -> 600f to 330f
            BuiltInAppType.NOTES -> 480f to 310f
            BuiltInAppType.CLOCK -> 520f to 270f
            BuiltInAppType.CALENDAR -> 420f to 300f
            BuiltInAppType.ARCADE -> 520f to 290f
            BuiltInAppType.PACKAGE_INSPECTOR -> 580f to 350f
            BuiltInAppType.WEB_APP, BuiltInAppType.CODE_APP -> 680f to 350f
        }
        windowCounter += 1
        val isGame = appType == BuiltInAppType.POKI_GAMES || appType == BuiltInAppType.BGAMES ||
            (targetUrl?.contains("poki", ignoreCase = true) == true) ||
            (targetUrl?.contains("bgames", ignoreCase = true) == true) ||
            (targetUrl?.contains("crazygames", ignoreCase = true) == true) ||
            (targetUrl?.contains("game", ignoreCase = true) == true)
        val win = DesktopWindow(
            id = "win_${UUID.randomUUID().toString().take(8)}",
            title = customTitle ?: appType.title,
            appType = appType,
            installedAppId = installedAppId,
            targetUrl = targetUrl,
            targetFilePath = targetFilePath,
            customIconUrl = customIconUrl,
            forceDesktopUa = forceDesktopUa || appType == BuiltInAppType.NETFLIX || appType == BuiltInAppType.PRIME_VIDEO || isGame,
            isGameMode = isGame,
            xDp = 36f + offset,
            yDp = 12f + (offset * 0.4f),
            widthDp = w,
            heightDp = h,
            isMaximized = false,
            zIndex = maxZ,
            workspaceIndex = current.activeWorkspace,
            ownerPc = current.settings.activeServer
        )
        _uiState.update { state ->
            state.copy(
                windows = state.windows + win,
                activeWindowId = win.id,
                startMenuOpen = false,
                volumePopupOpen = false,
                quickPanelOpen = false,
                devMenuOpen = false
            )
        }
    }

    fun launchInstalledApp(app: InstalledApp) {
        when (app.kind) {
            InstalledAppKind.WEBSITE, InstalledAppKind.WEB_APP, InstalledAppKind.HTML -> {
                openApp(
                    appType = BuiltInAppType.WEB_APP,
                    installedAppId = app.id,
                    targetUrl = if (app.isUrl) app.sourceOrUrl else null,
                    targetFilePath = if (!app.isUrl) app.sourceOrUrl else null,
                    customTitle = app.name,
                    customIconUrl = app.customIconUrl
                )
            }
            InstalledAppKind.JAVA, InstalledAppKind.OTHER_CODE -> {
                openApp(
                    appType = BuiltInAppType.CODE_APP,
                    installedAppId = app.id,
                    targetFilePath = app.sourceOrUrl,
                    customTitle = "${app.name} (${app.extension.uppercase()})",
                    customIconUrl = app.customIconUrl
                )
            }
            InstalledAppKind.APK, InstalledAppKind.EXE, InstalledAppKind.MSI -> {
                openApp(
                    appType = BuiltInAppType.PACKAGE_INSPECTOR,
                    installedAppId = app.id,
                    targetFilePath = app.sourceOrUrl,
                    customTitle = "${app.name}.${app.extension}",
                    customIconUrl = app.customIconUrl
                )
            }
        }
    }

    fun snapWindowHalf(id: String, left: Boolean, maxW: Float, maxH: Float) {
        val halfW = (maxW / 2f).coerceAtLeast(260f)
        _uiState.update { state ->
            val maxZ = (state.windows.maxOfOrNull { it.zIndex } ?: 0) + 1
            state.copy(
                activeWindowId = id,
                windows = state.windows.map { w ->
                    if (w.id == id) {
                        w.copy(
                            isMaximized = false,
                            isMinimized = false,
                            xDp = if (left) 0f else halfW,
                            yDp = 0f,
                            widthDp = halfW,
                            heightDp = maxH.coerceAtLeast(200f),
                            zIndex = maxZ
                        )
                    } else w
                }
            )
        }
    }

    fun focusWindow(id: String) {
        _uiState.update { state ->
            val maxZ = (state.windows.maxOfOrNull { it.zIndex } ?: 0) + 1
            state.copy(
                activeWindowId = id,
                startMenuOpen = false,
                volumePopupOpen = false,
                windows = state.windows.map {
                    if (it.id == id) it.copy(isMinimized = false, zIndex = maxZ) else it
                }
            )
        }
    }

    fun closeWindow(id: String) {
        _uiState.update { state ->
            val remaining = state.windows.filterNot { it.id == id }
            val nextActive = remaining.filter { !it.isMinimized }.maxByOrNull { it.zIndex }?.id
            state.copy(windows = remaining, activeWindowId = nextActive)
        }
    }

    fun minimizeWindow(id: String) {
        _uiState.update { state ->
            val updated = state.windows.map {
                if (it.id == id) it.copy(isMinimized = true) else it
            }
            val nextActive = updated.filter { !it.isMinimized }.maxByOrNull { it.zIndex }?.id
            state.copy(windows = updated, activeWindowId = nextActive)
        }
    }

    fun toggleMaximizeWindow(id: String) {
        _uiState.update { state ->
            val maxZ = (state.windows.maxOfOrNull { it.zIndex } ?: 0) + 1
            state.copy(
                activeWindowId = id,
                windows = state.windows.map {
                    if (it.id == id) it.copy(isMaximized = !it.isMaximized, zIndex = maxZ) else it
                }
            )
        }
    }

    fun moveWindow(id: String, deltaXDp: Float, deltaYDp: Float, maxW: Float, maxH: Float) {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { w ->
                    if (w.id == id && !w.isMaximized) {
                        val nx = (w.xDp + deltaXDp).coerceIn(-120f, (maxW - 140f).coerceAtLeast(0f))
                        val ny = (w.yDp + deltaYDp).coerceIn(0f, (maxH - 80f).coerceAtLeast(0f))
                        w.copy(xDp = nx, yDp = ny)
                    } else w
                }
            )
        }
    }

    fun resizeWindow(id: String, deltaWDp: Float, deltaHDp: Float, maxW: Float, maxH: Float) {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { w ->
                    if (w.id == id && !w.isMaximized) {
                        w.copy(
                            widthDp = (w.widthDp + deltaWDp).coerceIn(300f, maxW.coerceAtLeast(320f)),
                            heightDp = (w.heightDp + deltaHDp).coerceIn(200f, maxH.coerceAtLeast(220f))
                        )
                    } else w
                }
            )
        }
    }

    fun toggleStartMenu() {
        _uiState.update {
            it.copy(
                startMenuOpen = !it.startMenuOpen,
                volumePopupOpen = false,
                quickPanelOpen = false,
                devMenuOpen = false,
                commandPaletteOpen = false,
                startMenuQuery = ""
            )
        }
    }

    fun toggleCommandPalette() {
        _uiState.update {
            it.copy(
                commandPaletteOpen = !it.commandPaletteOpen,
                startMenuOpen = false,
                volumePopupOpen = false,
                quickPanelOpen = false,
                devMenuOpen = false
            )
        }
    }

    fun toggleQuickPanel() {
        _uiState.update {
            it.copy(
                quickPanelOpen = !it.quickPanelOpen,
                startMenuOpen = false,
                volumePopupOpen = false,
                devMenuOpen = false,
                commandPaletteOpen = false
            )
        }
    }

    fun toggleDevMenu(tab: Int? = null) {
        _uiState.update {
            val open = if (tab != null) true else !it.devMenuOpen
            it.copy(
                devMenuOpen = open,
                devMenuTab = tab ?: it.devMenuTab,
                startMenuOpen = false,
                volumePopupOpen = false,
                quickPanelOpen = false,
                commandPaletteOpen = false
            )
        }
    }

    fun setDevMenuTab(tab: Int) {
        _uiState.update { it.copy(devMenuTab = tab) }
    }

    fun closeOverlays() {
        _uiState.update {
            it.copy(
                startMenuOpen = false,
                volumePopupOpen = false,
                quickPanelOpen = false,
                devMenuOpen = false,
                commandPaletteOpen = false,
                auroraNotificationCenterOpen = false
            )
        }
    }

    fun setWorkspace(index: Int) {
        val clamped = index.coerceIn(0, 3)
        _uiState.update { state ->
            val nextActive = state.windows
                .filter { it.ownerPc == state.settings.activeServer && !it.isMinimized && (it.workspaceIndex == clamped || it.alwaysOnTop) }
                .maxByOrNull { it.zIndex }?.id
            state.copy(activeWorkspace = clamped, activeWindowId = nextActive, startMenuOpen = false)
        }
        showToast("Workspace ${clamped + 1}")
    }

    fun toggleWindowAlwaysOnTop(id: String) {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { w ->
                    if (w.id == id) w.copy(alwaysOnTop = !w.alwaysOnTop) else w
                }
            )
        }
    }

    fun toggleAuroraLock(open: Boolean) {
        _uiState.update {
            it.copy(
                auroraLockScreenOpen = open,
                startMenuOpen = false,
                quickPanelOpen = false,
                devMenuOpen = false,
                auroraNotificationCenterOpen = false
            )
        }
    }

    fun toggleAuroraNotifications() {
        _uiState.update {
            it.copy(
                auroraNotificationCenterOpen = !it.auroraNotificationCenterOpen,
                startMenuOpen = false,
                quickPanelOpen = false,
                devMenuOpen = false
            )
        }
    }

    fun pushAuroraNotification(title: String, body: String, source: String = "Aurora Core", isPriority: Boolean = false) {
        val item = AuroraNotificationItem(
            id = "n_${UUID.randomUUID().toString().take(8)}",
            title = title,
            body = body,
            source = source,
            timestampLabel = "Now",
            isPriority = isPriority
        )
        _uiState.update { state ->
            val updated = listOf(item) + state.auroraNotifications.take(39)
            storage.saveAuroraNotifications(updated)
            state.copy(auroraNotifications = updated)
        }
    }

    fun dismissAuroraNotification(id: String) {
        _uiState.update { state ->
            val updated = state.auroraNotifications.filterNot { it.id == id }
            storage.saveAuroraNotifications(updated)
            state.copy(auroraNotifications = updated)
        }
    }

    fun clearAuroraNotifications() {
        storage.saveAuroraNotifications(emptyList())
        _uiState.update { it.copy(auroraNotifications = emptyList()) }
    }

    fun openAuroraCoreSection(section: String) {
        _uiState.update { it.copy(auroraInitialSection = section) }
        openApp(BuiltInAppType.AURORA_CORE)
    }

    fun setStartMenuQuery(q: String) {
        _uiState.update { it.copy(startMenuQuery = q) }
    }

    fun toggleVolumePopup() {
        _uiState.update {
            it.copy(
                volumePopupOpen = !it.volumePopupOpen,
                startMenuOpen = false,
                quickPanelOpen = false,
                devMenuOpen = false,
                commandPaletteOpen = false
            )
        }
    }

    fun tileWindows(maxW: Float, maxH: Float) {
        val currentPc = _uiState.value.settings.activeServer
        val visible = _uiState.value.windows.filter { it.ownerPc == currentPc && !it.isMinimized }
        if (visible.isEmpty()) return
        val cols = if (visible.size <= 1) 1 else 2
        val rows = (visible.size + cols - 1) / cols
        val cellW = (maxW / cols).coerceAtLeast(240f)
        val cellH = (maxH / rows).coerceAtLeast(180f)
        _uiState.update { state ->
            var idx = 0
            state.copy(
                windows = state.windows.map { w ->
                    if (w.ownerPc != currentPc || w.isMinimized) w else {
                        val c = idx % cols
                        val r = idx / cols
                        idx++
                        w.copy(isMaximized = false, xDp = c * cellW, yDp = r * cellH, widthDp = cellW - 4f, heightDp = cellH - 4f)
                    }
                }
            )
        }
        showToast("Tiled ${visible.size} windows")
    }

    fun cascadeWindows() {
        val currentPc = _uiState.value.settings.activeServer
        _uiState.update { state ->
            var i = 0
            state.copy(
                windows = state.windows.map { w ->
                    if (w.ownerPc != currentPc || w.isMinimized) w else {
                        val off = (i * 28f).coerceAtMost(140f)
                        i++
                        w.copy(isMaximized = false, xDp = 24f + off, yDp = 12f + off * 0.45f, widthDp = 560f, heightDp = 310f, zIndex = i)
                    }
                }
            )
        }
        showToast("Cascaded open windows")
    }

    fun minimizeAllWindows() {
        val currentPc = _uiState.value.settings.activeServer
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { if (it.ownerPc == currentPc) it.copy(isMinimized = true) else it },
                activeWindowId = null
            )
        }
        showToast("Showing ${currentPc.shortLabel} Desktop")
    }

    fun executeFeature(item: com.example.data.NvocFeatureItem, maxW: Float, maxH: Float) {
        when (item.actionType) {
            com.example.data.FeatureActionType.OPEN_APP -> {
                BuiltInAppType.entries.firstOrNull { it.name == item.payload }?.let { openApp(it) }
            }
            com.example.data.FeatureActionType.APPLY_CURSOR -> {
                setSelectedCursor(item.payload)
                showToast("✓ Applied ${item.title}")
            }
            com.example.data.FeatureActionType.APPLY_WALLPAPER -> {
                setSelectedWallpaper(item.payload)
                showToast("✓ Applied ${item.title}")
            }
            com.example.data.FeatureActionType.TILE_WINDOWS -> tileWindows(maxW, maxH)
            com.example.data.FeatureActionType.CASCADE_WINDOWS -> cascadeWindows()
            com.example.data.FeatureActionType.MINIMIZE_ALL -> minimizeAllWindows()
            com.example.data.FeatureActionType.TOGGLE_DARK_MODE -> updateSettings { it.copy(isDarkMode = !it.isDarkMode) }
            com.example.data.FeatureActionType.TOGGLE_TRACKPAD -> updateSettings { it.copy(showTrackpadDock = !it.showTrackpadDock, cursorEnabled = true) }
            com.example.data.FeatureActionType.TOGGLE_CLOCK -> updateSettings { it.copy(showDesktopClock = !it.showDesktopClock) }
            com.example.data.FeatureActionType.TOGGLE_GAME_TURBO -> {
                val next = !_uiState.value.settings.gameTurboMode
                updateSettings { it.copy(gameTurboMode = next, browserGpuAcceleration = true) }
                showToast(if (next) "⚡ Game Turbo ON (Ultra-Smooth GPU)" else "Game Turbo OFF")
            }
            com.example.data.FeatureActionType.TOGGLE_DESKTOP_SITE -> {
                val next = !_uiState.value.settings.browserDesktopMode
                updateSettings { it.copy(browserDesktopMode = next) }
                showToast(if (next) "Desktop Site ON for web apps" else "Mobile Site ON for web apps")
            }
            com.example.data.FeatureActionType.SET_DPI -> {
                val sw = (item.payload.toIntOrNull() ?: 720).coerceIn(320, 2400)
                updateSettings { it.copy(smallestWidthDp = sw, customScaleEnabled = true) }
                showToast("✓ Smallest Width DPI set to ${sw}dp")
            }
            com.example.data.FeatureActionType.OPEN_SETUP -> goToSetup()
            com.example.data.FeatureActionType.REPLAY_BOOT -> replayBoot()
            com.example.data.FeatureActionType.SET_OPACITY -> {
                val op = (item.payload.toFloatOrNull() ?: 92f) / 100f
                updateSettings { it.copy(windowOpacity = op.coerceIn(0.65f, 1f)) }
                showToast("Window opacity set to ${item.payload}%")
            }
            com.example.data.FeatureActionType.SET_ACCENT -> {
                AccentPreset.entries.firstOrNull { it.id == item.payload }?.let { setAccent(it) }
                showToast("Accent updated to ${item.payload}")
            }
            com.example.data.FeatureActionType.SWITCH_SERVER -> {
                PcServerProfile.entries.firstOrNull { it.id == item.payload }?.let { switchServer(it) }
            }
            com.example.data.FeatureActionType.COPY_TOAST -> showToast("✓ ${item.payload}")
        }
    }

    // ---------- Cursor Control ----------
    fun moveCursorBy(dx: Float, dy: Float, boundsW: Float, boundsH: Float) {
        _uiState.update { state ->
            state.copy(
                cursorXPx = (state.cursorXPx + dx).coerceIn(8f, (boundsW - 8f).coerceAtLeast(8f)),
                cursorYPx = (state.cursorYPx + dy).coerceIn(8f, (boundsH - 8f).coerceAtLeast(8f))
            )
        }
    }

    fun setCursorPosition(x: Float, y: Float, boundsW: Float, boundsH: Float) {
        val current = _uiState.value
        val nx = x.coerceIn(0f, boundsW.coerceAtLeast(10f))
        val ny = y.coerceIn(0f, boundsH.coerceAtLeast(10f))
        // Throttle tiny sub-2px jitter so WebView & animations never lag from redundant recompositions
        if (kotlin.math.abs(current.cursorXPx - nx) < 2f && kotlin.math.abs(current.cursorYPx - ny) < 2f) return
        _uiState.update { state -> state.copy(cursorXPx = nx, cursorYPx = ny) }
    }

    fun pulseCursorClick() {
        viewModelScope.launch {
            _uiState.update { it.copy(cursorClicking = true) }
            delay(140)
            _uiState.update { it.copy(cursorClicking = false) }
        }
    }

    // ---------- Settings & Themes ----------
    fun updateSettings(transform: (DesktopSettings) -> DesktopSettings) {
        _uiState.update { state ->
            val updated = transform(state.settings)
            storage.saveSettings(updated)
            state.copy(settings = updated)
        }
    }

    fun setAccent(preset: AccentPreset) = updateSettings { it.copy(accentPreset = preset) }
    fun setWallpaper(id: WallpaperId) = updateSettings { it.copy(wallpaperId = id, selectedWallpaperId = id.id) }
    fun setSelectedWallpaper(id: String) = updateSettings { it.copy(selectedWallpaperId = id) }
    fun setCustomWallpaper(uri: String) = updateSettings {
        it.copy(wallpaperId = WallpaperId.CUSTOM_URI, selectedWallpaperId = "custom_uri", customWallpaperUri = uri)
    }
    fun setCursorStyle(style: CursorStyle) = updateSettings { it.copy(cursorStyle = style) }
    fun setSelectedCursor(id: String) = updateSettings { it.copy(selectedCursorId = id, cursorEnabled = true) }

    fun resetDisplaySettings() {
        updateSettings {
            it.copy(
                customScaleEnabled = false,
                smallestWidthDp = 720,
                fontScaleOverride = 1.0f,
                resolutionPreset = com.example.model.ResolutionPreset.FHD_1080
            )
        }
        showToast("Display & DPI reset to default")
    }

    fun resetAllSettings() {
        val fresh = DesktopSettings()
        storage.saveSettings(fresh)
        _uiState.update { it.copy(settings = fresh) }
        showToast("PC settings restored to default")
    }

    fun clearBrowserCache() {
        _uiState.update { it.copy(browserCacheVersion = it.browserCacheVersion + 1) }
        showToast("Browser cache & web lag cleared")
    }

    // ---------- App Installer (Strict Format Enforcement) ----------
    fun installAppFromUri(uri: Uri) {
        viewModelScope.launch {
            val fileName = withContext(Dispatchers.IO) { storage.queryDisplayName(uri) }
            val ext = NvocPackagePolicy.extractExtension(fileName)
            if (NvocPackagePolicy.isBlockedExtension(ext)) {
                _uiState.update {
                    it.copy(
                        blockedAlert = InstallerResult.Blocked(
                            extension = ext.uppercase(),
                            fileName = fileName,
                            reason = "NVOC blocks .$ext archive packages for security. Supported: HTML, Web Apps, Websites, Java, Source Code, APK, EXE (PE) & MSI (OLE/CFBF Inspect)."
                        )
                    )
                }
                return@launch
            }
            val targetFolder = if (ext == "apk" || ext == "exe" || ext == "msi") "Packages" else "Web Apps"
            val imported = withContext(Dispatchers.IO) {
                storage.importUriIntoDirectory(uri, targetFolder)
            }
            if (imported == null) {
                showToast("Could not read selected file")
                return@launch
            }
            val (savedName, savedFile) = imported
            val appName = savedName.substringBeforeLast('.').ifBlank { savedName }
            val kind = NvocPackagePolicy.kindForExtension(ext.ifBlank { "txt" })
            val colorHex = when (kind) {
                InstalledAppKind.APK -> 0xFF3DDC84L
                InstalledAppKind.EXE -> 0xFF38BDF8L
                InstalledAppKind.MSI -> 0xFFE95420L
                else -> accentColors.random()
            }
            val app = InstalledApp(
                id = "app_${UUID.randomUUID().toString().take(8)}",
                name = appName,
                kind = kind,
                extension = ext.ifBlank { "txt" },
                sourceOrUrl = savedFile.absolutePath,
                isUrl = false,
                accentColorHex = colorHex,
                installedAt = System.currentTimeMillis()
            )
            addInstalledApp(app)
            if (kind == InstalledAppKind.APK || kind == InstalledAppKind.EXE || kind == InstalledAppKind.MSI) {
                showToast("✓ Added ${app.name}.${app.extension} — opening inspector")
                launchInstalledApp(app)
            } else {
                showToast("✓ Installed '${app.name}' (.${app.extension})")
            }
        }
    }

    fun installWebsiteApp(
        name: String,
        rawUrl: String,
        customIconUrl: String? = null,
        accentColorHex: Long? = null,
        launchNow: Boolean = false
    ) {
        val cleanName = name.trim().ifBlank { "Web App" }
        val trimmedUrl = rawUrl.trim()
        val ext = NvocPackagePolicy.extractExtension(trimmedUrl.substringBefore('?'))
        if (NvocPackagePolicy.isBlockedExtension(ext)) {
            _uiState.update {
                it.copy(
                    blockedAlert = InstallerResult.Blocked(
                        extension = ext.uppercase(),
                        fileName = trimmedUrl,
                        reason = "Direct .$ext package downloads cannot be installed on NVOC. Install an HTML page, Web App, or Website URL instead."
                    )
                )
            }
            return
        }
        val normalized = when {
            trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://") -> trimmedUrl
            trimmedUrl.isNotBlank() -> "https://$trimmedUrl"
            else -> {
                showToast("Enter a valid Website or Web App URL")
                return
            }
        }
        val app = InstalledApp(
            id = "web_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            kind = InstalledAppKind.WEBSITE,
            extension = "web",
            sourceOrUrl = normalized,
            isUrl = true,
            accentColorHex = accentColorHex ?: accentColors.random(),
            installedAt = System.currentTimeMillis(),
            customIconUrl = customIconUrl?.trim()?.takeIf { it.isNotBlank() }
        )
        addInstalledApp(app)
        showToast("✓ Installed '${app.name}'")
        if (launchNow) {
            launchInstalledApp(app)
        }
    }

    fun installSourceCodeApp(name: String, extension: String, sourceCode: String) {
        val cleanExt = extension.trim().trimStart('.').lowercase()
        val cleanName = name.trim().ifBlank { "MyApp" }
        if (NvocPackagePolicy.isBlockedExtension(cleanExt)) {
            _uiState.update {
                it.copy(
                    blockedAlert = InstallerResult.Blocked(
                        extension = cleanExt.uppercase(),
                        fileName = "$cleanName.$cleanExt",
                        reason = ".$cleanExt is strictly blocked on NVOC. Use html, css, js, java, py, kt, c, cpp, rs, go, sh, or json."
                    )
                )
            }
            return
        }
        val fileName = "${cleanName.replace(" ", "_")}.$cleanExt"
        val file = File(storage.fsRoot, "Web Apps/$fileName")
        storage.writeFileText(file.absolutePath, sourceCode)
        val app = InstalledApp(
            id = "src_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            kind = NvocPackagePolicy.kindForExtension(cleanExt),
            extension = cleanExt,
            sourceOrUrl = file.absolutePath,
            isUrl = false,
            accentColorHex = accentColors.random(),
            installedAt = System.currentTimeMillis()
        )
        addInstalledApp(app)
        showToast("✓ Installed '$cleanName.$cleanExt' to Desktop & All Apps")
    }

    private fun addInstalledApp(app: InstalledApp) {
        _uiState.update { state ->
            val updated = state.installedApps + app
            storage.saveInstalledApps(updated)
            state.copy(installedApps = updated)
        }
    }

    fun uninstallApp(appId: String) {
        _uiState.update { state ->
            val updated = state.installedApps.filterNot { it.id == appId }
            storage.saveInstalledApps(updated)
            state.copy(
                installedApps = updated,
                windows = state.windows.filterNot { it.installedAppId == appId }
            )
        }
        showToast("App uninstalled")
    }

    fun dismissBlockedAlert() {
        _uiState.update { it.copy(blockedAlert = null) }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2800)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }
}
