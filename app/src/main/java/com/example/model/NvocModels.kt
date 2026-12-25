package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CosmicNebula
import com.example.ui.theme.CrimsonNova
import com.example.ui.theme.EmeraldMatrix
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.PulsarCyan
import com.example.ui.theme.SingularityBlue
import com.example.ui.theme.SingularityCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldSoft
import com.example.ui.theme.SupernovaMagenta
import com.example.ui.theme.UbuntuOrange
import com.example.ui.theme.UniverseIndigo

enum class PcServerProfile(
    val id: String,
    val label: String,
    val shortLabel: String,
    val subtitle: String,
    val kernelBadge: String
) {
    NVOC(
        id = "nvoc",
        label = "NVOC PC",
        shortLabel = "NVOC PC",
        subtitle = "Black Hole & Lion • Win11-style 1K/8K Computer",
        kernelBadge = "NV.iso v4.2"
    ),
    XTRO_HYPER(
        id = "xtro_hyper",
        label = "Xtro Hyper PC",
        shortLabel = "Xtro PC",
        subtitle = "Ubuntu Universe OS • Coding, Cyber Labs & Game Studio",
        kernelBadge = "Xtro-Ubuntu 24.04 LTS"
    ),
    AURORA_PC(
        id = "aurora_pc",
        label = "AURORA PC",
        shortLabel = "Aurora PC",
        subtitle = "AURORA X OS • Glass Workspaces, 60 Apps & Core Suite",
        kernelBadge = "AURORA X v1.0 Ultimate"
    )
}

enum class AuroraPowerProfile(val id: String, val label: String) {
    PERFORMANCE("perf", "Performance"),
    BALANCED("balanced", "Balanced"),
    POWER_SAVER("saver", "Power Saver")
}

data class AuroraNotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val source: String,
    val timestampLabel: String,
    val isPriority: Boolean = false
)

data class AuroraTaskItem(
    val id: String,
    val title: String,
    val priority: String = "Normal",
    val done: Boolean = false
)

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
    CRIMSON_NOVA("crimson", "Crimson Nova", CrimsonNova, SolarGold),
    DEEP_UNIVERSE("universe", "Deep Universe", UniverseIndigo, PulsarCyan),
    COSMIC_NEBULA("cosmic", "Cosmic Nebula", CosmicNebula, SupernovaMagenta),
    SUPERNOVA_X("supernova", "Supernova X", SupernovaMagenta, PulsarCyan),
    UBUNTU_ORANGE("ubuntu", "Ubuntu Orange", UbuntuOrange, CosmicNebula),
    AURORA_NEON("aurora_neon", "Aurora X", AuroraCyan, AuroraPurple),
    AURORA_MINT("aurora_mint", "Aurora Mint", AuroraMint, AuroraCyan),
    AURORA_ROYAL("aurora_royal", "Aurora Royal", AuroraPurple, AuroraCyan)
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

enum class ResolutionPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val widthPx: Int,
    val heightPx: Int,
    val recommendedSwDp: Int
) {
    HD_720("hd_720", "HD 720p (1280×720)", "720p", 1280, 720, 600),
    FHD_1080("fhd_1080", "Full HD 1080p (1920×1080)", "1080p", 1920, 1080, 760),
    QHD_1440("qhd_1440", "2K QHD (2560×1440)", "2K", 2560, 1440, 960),
    UHD_4K("uhd_4k", "4K UHD (3840×2160)", "4K", 3840, 2160, 1280),
    UHD_5K("uhd_5k", "5K Studio (5120×2880)", "5K", 5120, 2880, 1680),
    PC_8K("pc_8k", "8K Ultra DPI (7680×4320)", "8K", 7680, 4320, 2160)
}

enum class TaskbarStyle(val id: String, val label: String) {
    WIN11_CENTERED("win11", "Win11 Center"),
    CLASSIC_LEFT("classic", "Classic Left")
}

data class DesktopSettings(
    val isDarkMode: Boolean = true,
    val accentPreset: AccentPreset = AccentPreset.SOLAR_GOLD,
    val wallpaperId: WallpaperId = WallpaperId.IMG_BLACK_HOLE,
    val selectedWallpaperId: String = "img_blackhole",
    val customWallpaperUri: String? = null,
    val windowOpacity: Float = 0.94f,
    val windowCornerRadiusDp: Int = 14,
    val desktopIconSizeDp: Int = 44,
    val taskbarCompact: Boolean = false,
    val taskbarStyle: TaskbarStyle = TaskbarStyle.WIN11_CENTERED,
    val floatingTaskbar: Boolean = true,
    val showDesktopClock: Boolean = true,
    val use24HourClock: Boolean = false,
    val cursorEnabled: Boolean = true,
    val cursorStyle: CursorStyle = CursorStyle.CLASSIC,
    val selectedCursorId: String = "cur_classic_1",
    val cursorScale: Float = 1.0f,
    val showTrackpadDock: Boolean = false,
    val iconLabelShadow: Boolean = true,
    val volumeLevel: Float = 0.72f,
    val brightnessLevel: Float = 0.92f,
    val showDevMenuButton: Boolean = true,
    val resolutionPreset: ResolutionPreset = ResolutionPreset.FHD_1080,
    val smallestWidthDp: Int = 720,
    val customScaleEnabled: Boolean = false,
    val fontScaleOverride: Float = 1.0f,
    val browserGpuAcceleration: Boolean = true,
    val browserDesktopMode: Boolean = false,
    val browserBlockPopups: Boolean = true,
    val browserThirdPartyCookies: Boolean = true,
    val gameTurboMode: Boolean = true,
    val activeServer: PcServerProfile = PcServerProfile.NVOC,
    val httpsForceUpgrade: Boolean = true,
    val httpsHeaderAudit: Boolean = true,
    val httpsTlsInspector: Boolean = true,
    val httpsJsonPretty: Boolean = true,
    val httpsLatencyMonitor: Boolean = true,
    val auroraThemeVariant: String = "Aurora",
    val auroraPowerProfile: AuroraPowerProfile = AuroraPowerProfile.BALANCED,
    val auroraDnd: Boolean = false,
    val auroraReducedMotion: Boolean = false,
    val auroraHighContrast: Boolean = false,
    val auroraAutoHideBar: Boolean = false,
    val auroraBarTop: Boolean = false,
    val auroraUserName: String = "Aurora User",
    val auroraDisabledPlugins: String = ""
)

enum class BuiltInAppType(
    val title: String,
    val shortLabel: String,
    val isSystemApp: Boolean = true
) {
    BROWSER("NV Browser", "Browser"),
    YOUTUBE("YouTube", "YouTube"),
    POKI_GAMES("Poki Games", "Poki"),
    BGAMES("Bgames.com", "Bgames"),
    NETFLIX("Netflix", "Netflix"),
    INSTAGRAM("Instagram", "Instagram"),
    BLENDER_3D("NV Blender 3D", "Blender"),
    MX_PLAYER("MX Player", "MX Player"),
    PRIME_VIDEO("Prime Video", "Prime Video"),
    MEDIA_HUB("Media Hub", "Media"),
    HTTPS_PLUGINS("HTTPS Lab", "HTTPS Lab"),
    AURORA_CORE("Aurora X Core", "Aurora X"),
    AURORA_WRITER("Aurora Writer", "Writer"),
    AURORA_SHEET("Aurora Sheet", "Sheet"),
    AURORA_TASKS("Aurora Tasks", "Tasks"),
    AURORA_TOOLS("Aurora Tools", "Tools"),
    APP_STORE("2000+ PC Apps", "PC Apps"),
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
    FEATURE_HUB("7000+ Hub", "7K+ Hub"),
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
    EXE("Windows EXE"),
    MSI("Windows MSI")
}

data class InstalledApp(
    val id: String,
    val name: String,
    val kind: InstalledAppKind,
    val extension: String,
    val sourceOrUrl: String,
    val isUrl: Boolean,
    val accentColorHex: Long,
    val installedAt: Long,
    val customIconUrl: String? = null
)

data class DesktopWindow(
    val id: String,
    val title: String,
    val appType: BuiltInAppType,
    val installedAppId: String? = null,
    val targetUrl: String? = null,
    val targetFilePath: String? = null,
    val customIconUrl: String? = null,
    val forceDesktopUa: Boolean = false,
    val isGameMode: Boolean = false,
    val xDp: Float = 60f,
    val yDp: Float = 24f,
    val widthDp: Float = 640f,
    val heightDp: Float = 360f,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = false,
    val zIndex: Int = 1,
    val workspaceIndex: Int = 0,
    val alwaysOnTop: Boolean = false,
    val ownerPc: PcServerProfile = PcServerProfile.NVOC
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
    val quickPanelOpen: Boolean = false,
    val devMenuOpen: Boolean = false,
    val devMenuTab: Int = 0,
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
    val batteryPercent: Int = 100,
    val browserCacheVersion: Int = 0,
    val isSwitchingServer: Boolean = false,
    val serverSwitchTarget: PcServerProfile? = null,
    val activeWorkspace: Int = 0,
    val auroraLockScreenOpen: Boolean = false,
    val auroraNotificationCenterOpen: Boolean = false,
    val auroraNotifications: List<AuroraNotificationItem> = emptyList(),
    val auroraStartTab: Int = 0,
    val auroraInitialSection: String? = null
)
