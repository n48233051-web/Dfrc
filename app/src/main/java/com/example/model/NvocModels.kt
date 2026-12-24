package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CrimsonNova
import com.example.ui.theme.EmeraldMatrix
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.SingularityBlue
import com.example.ui.theme.SingularityCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldSoft

enum class OsStage {
    BOOT,
    SETUP,
    DESKTOP
}

enum class BootFileStatus {
    MISSING,
    DOWNLOADING,
    VERIFYING,
    VERIFIED,
    MISMATCH
}

data class BootFileItem(
    val id: String,
    val fileName: String,
    val roleDescription: String,
    val isPrimary: Boolean = false,
    val isRecommended: Boolean = true,
    val expectedSizeLabel: String,
    val downloadUrl: String,
    val status: BootFileStatus = BootFileStatus.MISSING,
    val progress: Float = 0f,
    val importedName: String? = null,
    val sha256Short: String? = null,
    val statusNote: String? = null
)

data class DriverPack(
    val id: String,
    val name: String,
    val version: String,
    val sizeMb: Int,
    val description: String,
    val downloadUrl: String,
    val progress: Float = 0f,
    val isDownloading: Boolean = false,
    val isInstalled: Boolean = false,
    val speedLabel: String = ""
)

enum class AccentPreset(
    val id: String,
    val label: String,
    val primary: Color,
    val secondary: Color
) {
    SOLAR_GOLD("gold", "Solar Gold", SolarGold, SingularityCyan),
    SINGULARITY_CYAN("cyan", "Event Cyan", SingularityCyan, SolarGoldSoft),
    NEBULA_VIOLET("violet", "Nebula Violet", NebulaViolet, SingularityBlue),
    EMERALD_MATRIX("emerald", "Matrix Emerald", EmeraldMatrix, SingularityCyan),
    CRIMSON_NOVA("crimson", "Crimson Nova", CrimsonNova, SolarGold)
}

enum class WallpaperId(
    val id: String,
    val title: String,
    val isLive: Boolean,
    @DrawableRes val resId: Int? = null
) {
    IMG_BLACK_HOLE("img_blackhole", "Black Hole 1K", false, R.drawable.img_wall_blackhole),
    IMG_NEBULA("img_nebula", "Aurora Glass", false, R.drawable.img_wall_nebula),
    IMG_LION_CORE("img_lion_core", "Lion Core", false, R.drawable.img_wall_lion_core),
    LIVE_BLACK_HOLE("live_blackhole", "Spinning Singularity", true, null),
    LIVE_CYBER_GRID("live_grid", "Pulse Grid", true, null),
    LIVE_STARFIELD("live_stars", "Warp Starfield", true, null),
    LIVE_AURORA("live_aurora", "Liquid Aurora", true, null),
    CUSTOM_URI("custom_uri", "Custom Image", false, null)
}

enum class CursorStyle(val id: String, val label: String) {
    CLASSIC("classic", "PC Arrow"),
    NEON("neon", "Glow Pointer"),
    PRECISION("precision", "Crosshair"),
    DOT("dot", "Orb Dot")
}

data class DesktopSettings(
    val isDarkMode: Boolean = true,
    val accentPreset: AccentPreset = AccentPreset.SOLAR_GOLD,
    val wallpaperId: WallpaperId = WallpaperId.IMG_BLACK_HOLE,
    val selectedWallpaperId: String = "img_blackhole",
    val customWallpaperUri: String? = null,
    val windowOpacity: Float = 0.92f,
    val taskbarCompact: Boolean = false,
    val showDesktopClock: Boolean = true,
    val use24HourClock: Boolean = false,
    val cursorEnabled: Boolean = true,
    val cursorStyle: CursorStyle = CursorStyle.CLASSIC,
    val selectedCursorId: String = "cur_classic_1",
    val cursorScale: Float = 1.0f,
    val showTrackpadDock: Boolean = false,
    val iconLabelShadow: Boolean = true,
    val volumeLevel: Float = 0.72f
)

enum class BuiltInAppType(
    val title: String,
    val shortLabel: String,
    val isSystemApp: Boolean = true
) {
    BROWSER("NV Browser", "Browser"),
    YOUTUBE("YouTube", "YouTube"),
    FILES("NV Files", "Files"),
    CODE_STUDIO("NV Studio", "Studio"),
    APP_INSTALLER("App Installer", "Installer"),
    SETTINGS("Settings", "Settings"),
    TERMINAL("NV Shell", "Terminal"),
    MONITOR("Sys Monitor", "Monitor"),
    CALCULATOR("Calculator", "Calc"),
    PAINT("NV Paint", "Paint"),
    NOTES("Sticky Notes", "Notes"),
    CLOCK("Clock & SW", "Clock"),
    CALENDAR("Calendar", "Calendar"),
    ARCADE("NV Arcade", "Arcade"),
    FEATURE_HUB("5200+ Hub", "5K+ Hub"),
    PACKAGE_INSPECTOR("Package Info", "Package", false),
    WEB_APP("Web App", "Web App", false),
    CODE_APP("Code Runner", "Code App", false)
}

enum class InstalledAppKind(val label: String) {
    HTML("HTML App"),
    WEB_APP("Web App"),
    WEBSITE("Website"),
    JAVA("Java Source"),
    OTHER_CODE("Source App"),
    APK("Android APK"),
    EXE("Windows EXE")
}

data class InstalledApp(
    val id: String,
    val name: String,
    val kind: InstalledAppKind,
    val extension: String,
    val sourceOrUrl: String,
    val isUrl: Boolean,
    val accentColorHex: Long,
    val installedAt: Long
)

data class DesktopWindow(
    val id: String,
    val title: String,
    val appType: BuiltInAppType,
    val installedAppId: String? = null,
    val targetUrl: String? = null,
    val targetFilePath: String? = null,
    val xDp: Float = 60f,
    val yDp: Float = 24f,
    val widthDp: Float = 640f,
    val heightDp: Float = 360f,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = false,
    val zIndex: Int = 1
)

data class VirtualFileEntry(
    val name: String,
    val absolutePath: String,
    val relativePath: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long,
    val extension: String
)

data class TerminalLine(
    val text: String,
    val isError: Boolean = false,
    val isCommand: Boolean = false,
    val isAccent: Boolean = false
)

sealed class InstallerResult {
    data class Success(val app: InstalledApp) : InstallerResult()
    data class Blocked(val extension: String, val fileName: String, val reason: String) : InstallerResult()
    data class Error(val message: String) : InstallerResult()
}

data class NvocUiState(
    val stage: OsStage = OsStage.BOOT,
    val bootFiles: List<BootFileItem> = emptyList(),
    val drivers: List<DriverPack> = emptyList(),
    val settings: DesktopSettings = DesktopSettings(),
    val windows: List<DesktopWindow> = emptyList(),
    val activeWindowId: String? = null,
    val installedApps: List<InstalledApp> = emptyList(),
    val startMenuOpen: Boolean = false,
    val volumePopupOpen: Boolean = false,
    val commandPaletteOpen: Boolean = false,
    val startMenuQuery: String = "",
    val cursorXPx: Float = 420f,
    val cursorYPx: Float = 220f,
    val cursorClicking: Boolean = false,
    val toastMessage: String? = null,
    val blockedAlert: InstallerResult.Blocked? = null,
    val filesRootPath: String = "",
    val ramUsedMb: Int = 0,
    val ramTotalMb: Int = 0,
    val cpuHistory: List<Float> = listOf(0.18f, 0.22f, 0.19f, 0.26f, 0.24f, 0.21f, 0.29f, 0.25f),
    val uptimeSeconds: Long = 0L,
    val wifiConnected: Boolean = true,
    val batteryPercent: Int = 100
)
