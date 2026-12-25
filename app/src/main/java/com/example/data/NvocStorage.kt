package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.AccentPreset
import com.example.model.AuroraNotificationItem
import com.example.model.AuroraPowerProfile
import com.example.model.AuroraTaskItem
import com.example.model.BootFileItem
import com.example.model.BootFileStatus
import com.example.model.CursorStyle
import com.example.model.DesktopSettings
import com.example.model.DriverPack
import com.example.model.InstalledApp
import com.example.model.InstalledAppKind
import com.example.model.PcServerProfile
import com.example.model.ResolutionPreset
import com.example.model.TaskbarStyle
import com.example.model.VirtualFileEntry
import com.example.model.WallpaperId
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID

object NvocPackagePolicy {
    val BLOCKED_EXTENSIONS = setOf("zip", "xapk", "ipa", "xipa")

    val SUPPORTED_CODE_EXTENSIONS = setOf(
        "html", "htm", "css", "js", "mjs", "ts", "jsx", "tsx",
        "java", "kt", "kts", "py", "c", "h", "cpp", "hpp", "cc",
        "rs", "go", "php", "rb", "swift", "dart", "sql", "sh",
        "xml", "json", "yaml", "yml", "md", "txt", "svg", "csv",
        "apk", "exe", "msi"
    )

    fun extractExtension(fileName: String): String {
        val clean = fileName.trim().lowercase(Locale.US)
        val dot = clean.lastIndexOf('.')
        return if (dot in 0 until clean.lastIndex) clean.substring(dot + 1) else ""
    }

    fun isBlockedExtension(ext: String): Boolean =
        ext.trim().lowercase(Locale.US) in BLOCKED_EXTENSIONS

    fun isSupportedExtension(ext: String): Boolean {
        val clean = ext.trim().lowercase(Locale.US)
        return clean.isNotEmpty() && clean !in BLOCKED_EXTENSIONS && (clean in SUPPORTED_CODE_EXTENSIONS || clean.length in 1..6)
    }

    fun kindForExtension(ext: String): InstalledAppKind {
        return when (ext.lowercase(Locale.US)) {
            "html", "htm", "svg" -> InstalledAppKind.HTML
            "java" -> InstalledAppKind.JAVA
            "js", "ts", "css", "jsx", "tsx", "mjs" -> InstalledAppKind.WEB_APP
            "apk" -> InstalledAppKind.APK
            "exe" -> InstalledAppKind.EXE
            "msi" -> InstalledAppKind.MSI
            else -> InstalledAppKind.OTHER_CODE
        }
    }
}

class NvocStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences("nvoc_os_prefs", Context.MODE_PRIVATE)
    val fsRoot: File = File(context.filesDir, "nvoc_fs").apply { mkdirs() }

    init {
        seedVirtualFileSystem()
    }

    private fun seedVirtualFileSystem() {
        val dirs = listOf(
            "Desktop",
            "Documents",
            "Downloads",
            "Code Projects",
            "Web Apps",
            "Packages",
            "System"
        )
        dirs.forEach { File(fsRoot, it).mkdirs() }

        writeSeedIfMissing(
            "System/Boot.json",
            """
            {
              "os": "NVOC (NV Operating Computer)",
              "kernel": "NV.iso Verified Boot v4.2",
              "architecture": "WebProcessor + Mobile ARM64",
              "resolution": "1K Crisp Landscape",
              "verifiedEntry": "UYT.sh",
              "servers": ["NVOC Default", "Xtro Hyper (Ubuntu Universe)", "AURORA PC (AURORA X Ultimate)"],
              "supportedPackages": ["html", "web-app", "website", "java", "py", "js", "kt", "c", "cpp", "rs", "go", "sh", "apk-inspect", "exe-inspect", "msi-inspect"],
              "blockedPackages": ["zip", "xapk", "ipa", "xipa"]
            }
            """.trimIndent()
        )

        writeSeedIfMissing(
            "System/NV.iso.manifest",
            """
            NVOC VERIFIED BOOT MANIFEST
            ---------------------------
            Primary Boot Image : NV.iso
            Boot Entry Script  : UYT.sh
            Secondary Images   : SystemRunBUN.iso, NVOC.iso, NV.img
            Archive Bundles    : Unbun.zip, 85171ITunvunt7.zip
            Config File        : Boot.json
            Mode               : Landscape PC Shell (1K Optimized)
            """.trimIndent()
        )

        writeSeedIfMissing(
            "Documents/NVOC_Guide.md",
            """
            # Welcome to NVOC (NV Operating Computer)

            - Tap the **Lion** icon at the bottom-left to open All Apps.
            - Use **NV Browser** or **YouTube** for smooth web & video browsing.
            - Open **NV Files** to browse, create, edit, import, and export files.
            - Open **NV Studio** to write HTML, Java, Python, JS, Kotlin, and run HTML live.
            - Open **App Installer** to install HTML, Web Apps, Websites, Java, and source apps.
              Blocked formats: `.zip`, `.exe`, `.apk`, `.xapk`, `.ipa`, `.xipa`.
            - Open **Settings** to switch themes, 1K wallpapers, live wallpapers, and cursor styles.
            """.trimIndent()
        )

        writeSeedIfMissing(
            "Code Projects/HelloWorld.java",
            """
            public class HelloWorld {
                public static void main(String[] args) {
                    String os = "NVOC - NV Operating Computer";
                    System.out.println("Booted: " + os);
                    System.out.println("Kernel: NV.iso Verified Boot");
                    for (int i = 1; i <= 3; i++) {
                        System.out.println("[NV-Core " + i + "] Ready");
                    }
                }
            }
            """.trimIndent()
        )

        writeSeedIfMissing(
            "Web Apps/BlackHoleClock.html",
            """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>NVOC Horizon Clock</title>
              <style>
                * { box-sizing: border-box; margin: 0; padding: 0; }
                body {
                  height: 100vh;
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  justify-content: center;
                  background: radial-gradient(circle at center, #18223d 0%, #05070d 72%);
                  color: #f8fafc;
                  font-family: system-ui, -apple-system, sans-serif;
                  overflow: hidden;
                }
                .ring {
                  width: 220px; height: 220px;
                  border-radius: 50%;
                  border: 3px solid rgba(245, 185, 66, 0.7);
                  box-shadow: 0 0 40px rgba(34, 211, 238, 0.35), inset 0 0 36px rgba(245, 185, 66, 0.25);
                  display: flex; flex-direction: column;
                  align-items: center; justify-content: center;
                  animation: pulse 4s ease-in-out infinite;
                }
                @keyframes pulse {
                  0%, 100% { transform: scale(1); }
                  50% { transform: scale(1.04); }
                }
                #time { font-size: 2.3rem; font-weight: 700; letter-spacing: 2px; color: #f5b942; }
                #date { font-size: 0.85rem; color: #94a3b8; margin-top: 8px; }
                .badge { margin-top: 22px; font-size: 0.72rem; letter-spacing: 2px; color: #22d3ee; text-transform: uppercase; }
              </style>
            </head>
            <body>
              <div class="ring">
                <div id="time">00:00:00</div>
                <div id="date">Loading...</div>
              </div>
              <div class="badge">NVOC Live Web App</div>
              <script>
                function tick() {
                  const d = new Date();
                  document.getElementById('time').textContent = d.toLocaleTimeString();
                  document.getElementById('date').textContent = d.toDateString();
                }
                tick();
                setInterval(tick, 1000);
              </script>
            </body>
            </html>
            """.trimIndent()
        )

        writeSeedIfMissing(
            "Desktop/QuickNotes.txt",
            "NVOC Desktop Scratchpad\nWrite notes or code snippets here and press Save.\n"
        )
    }

    private fun writeSeedIfMissing(relativePath: String, content: String) {
        val f = File(fsRoot, relativePath)
        if (!f.exists()) {
            f.parentFile?.mkdirs()
            f.writeText(content)
        }
    }

    fun defaultBootFiles(): List<BootFileItem> {
        val verifiedMap = loadVerifiedBootMap()
        val raw = listOf(
            BootFileItem(
                id = "uyt_sh",
                fileName = "UYT.sh",
                roleDescription = "Primary Verified Boot script (recommended first)",
                isPrimary = true,
                isRecommended = true,
                expectedSizeLabel = "18 KB",
                downloadUrl = "https://nvoc-system.invalid/boot/UYT.sh"
            ),
            BootFileItem(
                id = "unbun_zip",
                fileName = "Unbun.zip",
                roleDescription = "Base runtime environment archive (verified only, not auto-extracted)",
                isRecommended = true,
                expectedSizeLabel = "142 MB",
                downloadUrl = "https://nvoc-system.invalid/images/Unbun.zip"
            ),
            BootFileItem(
                id = "system_run_bun_iso",
                fileName = "SystemRunBUN.iso",
                roleDescription = "Secondary system execution layer ISO image",
                isRecommended = true,
                expectedSizeLabel = "420 MB",
                downloadUrl = "https://nvoc-system.invalid/images/SystemRunBUN.iso"
            ),
            BootFileItem(
                id = "nvoc_iso",
                fileName = "NVOC.iso",
                roleDescription = "Main NV Operating Computer verified boot ISO",
                isRecommended = true,
                expectedSizeLabel = "680 MB",
                downloadUrl = "https://nvoc-system.invalid/images/NVOC.iso"
            ),
            BootFileItem(
                id = "nv_img",
                fileName = "NV.img",
                roleDescription = "Disk partition & boot sector image",
                isRecommended = true,
                expectedSizeLabel = "256 MB",
                downloadUrl = "https://nvoc-system.invalid/images/NV.img"
            ),
            BootFileItem(
                id = "boot_json",
                fileName = "Boot.json",
                roleDescription = "Boot manifest & NV.iso signature descriptor",
                isRecommended = true,
                expectedSizeLabel = "6 KB",
                downloadUrl = "https://nvoc-system.invalid/boot/Boot.json"
            ),
            BootFileItem(
                id = "unvunt_zip",
                fileName = "85171ITunvunt7.zip",
                roleDescription = "Extended NV subsystem verification bundle",
                isRecommended = true,
                expectedSizeLabel = "94 MB",
                downloadUrl = "https://nvoc-system.invalid/images/85171ITunvunt7.zip"
            )
        )
        return raw.map { item ->
            val saved = verifiedMap[item.id]
            if (saved != null) {
                item.copy(
                    status = BootFileStatus.VERIFIED,
                    progress = 1f,
                    importedName = saved.optString("name", item.fileName),
                    sha256Short = saved.optString("sha", "VERIFIED"),
                    statusNote = saved.optString("note", "Verified")
                )
            } else {
                item
            }
        }
    }

    fun defaultDrivers(): List<DriverPack> {
        val installed = loadInstalledDriverIds()
        return listOf(
            DriverPack(
                id = "drv_gpu_1k",
                name = "NV Graphics 1K Driver",
                version = "v4.2.1",
                sizeMb = 38,
                description = "Hardware-accelerated landscape compositor & live shaders",
                downloadUrl = "https://nvoc-system.invalid/drivers/nv-gpu-1k.drv",
                isInstalled = "drv_gpu_1k" in installed,
                progress = if ("drv_gpu_1k" in installed) 1f else 0f
            ),
            DriverPack(
                id = "drv_web_proc",
                name = "NV WebProcessor Engine",
                version = "v12.0.4",
                sizeMb = 54,
                description = "Low-latency HTML5, CSS, JS & Web App execution bridge",
                downloadUrl = "https://nvoc-system.invalid/drivers/nv-webprocessor.drv",
                isInstalled = "drv_web_proc" in installed,
                progress = if ("drv_web_proc" in installed) 1f else 0f
            ),
            DriverPack(
                id = "drv_media_yt",
                name = "Audio & YouTube Codec Pack",
                version = "v3.8.0",
                sizeMb = 29,
                description = "HD media playback, fullscreen video & stereo mix",
                downloadUrl = "https://nvoc-system.invalid/drivers/nv-media-codec.drv",
                isInstalled = "drv_media_yt" in installed,
                progress = if ("drv_media_yt" in installed) 1f else 0f
            ),
            DriverPack(
                id = "drv_input_cursor",
                name = "Pointer & Trackpad HID Driver",
                version = "v2.5.3",
                sizeMb = 12,
                description = "Smooth PC cursor acceleration, touch pad & USB mouse",
                downloadUrl = "https://nvoc-system.invalid/drivers/nv-hid-pointer.drv",
                isInstalled = "drv_input_cursor" in installed,
                progress = if ("drv_input_cursor" in installed) 1f else 0f
            )
        )
    }

    fun markBootFileVerified(id: String, importedName: String, sha256Short: String, note: String) {
        val map = loadVerifiedBootMap().toMutableMap()
        map[id] = JSONObject()
            .put("name", importedName)
            .put("sha", sha256Short)
            .put("note", note)
        val root = JSONObject()
        map.forEach { (k, v) -> root.put(k, v) }
        prefs.edit().putString("verified_boot_files", root.toString()).apply()
    }

    private fun loadVerifiedBootMap(): Map<String, JSONObject> {
        val str = prefs.getString("verified_boot_files", null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(str)
            val result = mutableMapOf<String, JSONObject>()
            obj.keys().forEach { key -> result[key] = obj.getJSONObject(key) }
            result
        }.getOrDefault(emptyMap())
    }

    fun markDriverInstalled(driverId: String) {
        val set = loadInstalledDriverIds().toMutableSet()
        set.add(driverId)
        prefs.edit().putStringSet("installed_drivers", set).apply()
    }

    private fun loadInstalledDriverIds(): Set<String> =
        prefs.getStringSet("installed_drivers", emptySet()) ?: emptySet()

    fun saveSettings(s: DesktopSettings) {
        val json = JSONObject()
            .put("isDarkMode", s.isDarkMode)
            .put("accentPreset", s.accentPreset.id)
            .put("wallpaperId", s.wallpaperId.id)
            .put("selectedWallpaperId", s.selectedWallpaperId)
            .put("customWallpaperUri", s.customWallpaperUri ?: "")
            .put("windowOpacity", s.windowOpacity.toDouble())
            .put("windowCornerRadiusDp", s.windowCornerRadiusDp)
            .put("desktopIconSizeDp", s.desktopIconSizeDp)
            .put("taskbarCompact", s.taskbarCompact)
            .put("taskbarStyle", s.taskbarStyle.id)
            .put("floatingTaskbar", s.floatingTaskbar)
            .put("showDesktopClock", s.showDesktopClock)
            .put("use24HourClock", s.use24HourClock)
            .put("cursorEnabled", s.cursorEnabled)
            .put("cursorStyle", s.cursorStyle.id)
            .put("selectedCursorId", s.selectedCursorId)
            .put("cursorScale", s.cursorScale.toDouble())
            .put("showTrackpadDock", s.showTrackpadDock)
            .put("iconLabelShadow", s.iconLabelShadow)
            .put("volumeLevel", s.volumeLevel.toDouble())
            .put("brightnessLevel", s.brightnessLevel.toDouble())
            .put("showDevMenuButton", s.showDevMenuButton)
            .put("resolutionPreset", s.resolutionPreset.id)
            .put("smallestWidthDp", s.smallestWidthDp)
            .put("customScaleEnabled", s.customScaleEnabled)
            .put("fontScaleOverride", s.fontScaleOverride.toDouble())
            .put("browserGpuAcceleration", s.browserGpuAcceleration)
            .put("browserDesktopMode", s.browserDesktopMode)
            .put("browserBlockPopups", s.browserBlockPopups)
            .put("browserThirdPartyCookies", s.browserThirdPartyCookies)
            .put("gameTurboMode", s.gameTurboMode)
            .put("activeServer", s.activeServer.id)
            .put("httpsForceUpgrade", s.httpsForceUpgrade)
            .put("httpsHeaderAudit", s.httpsHeaderAudit)
            .put("httpsTlsInspector", s.httpsTlsInspector)
            .put("httpsJsonPretty", s.httpsJsonPretty)
            .put("httpsLatencyMonitor", s.httpsLatencyMonitor)
            .put("auroraThemeVariant", s.auroraThemeVariant)
            .put("auroraPowerProfile", s.auroraPowerProfile.id)
            .put("auroraDnd", s.auroraDnd)
            .put("auroraReducedMotion", s.auroraReducedMotion)
            .put("auroraHighContrast", s.auroraHighContrast)
            .put("auroraAutoHideBar", s.auroraAutoHideBar)
            .put("auroraBarTop", s.auroraBarTop)
            .put("auroraUserName", s.auroraUserName)
            .put("auroraDisabledPlugins", s.auroraDisabledPlugins)
        prefs.edit().putString("desktop_settings", json.toString()).apply()
    }

    fun loadSettings(): DesktopSettings {
        val raw = prefs.getString("desktop_settings", null) ?: return DesktopSettings()
        return runCatching {
            val o = JSONObject(raw)
            DesktopSettings(
                isDarkMode = o.optBoolean("isDarkMode", true),
                accentPreset = AccentPreset.entries.find { it.id == o.optString("accentPreset") }
                    ?: AccentPreset.SOLAR_GOLD,
                wallpaperId = WallpaperId.entries.find { it.id == o.optString("wallpaperId") }
                    ?: WallpaperId.IMG_BLACK_HOLE,
                selectedWallpaperId = o.optString("selectedWallpaperId", "img_blackhole").ifBlank { "img_blackhole" },
                customWallpaperUri = o.optString("customWallpaperUri").takeIf { it.isNotBlank() },
                windowOpacity = o.optDouble("windowOpacity", 0.94).toFloat().coerceIn(0.65f, 1f),
                windowCornerRadiusDp = o.optInt("windowCornerRadiusDp", 14).coerceIn(4, 24),
                desktopIconSizeDp = o.optInt("desktopIconSizeDp", 44).coerceIn(34, 58),
                taskbarCompact = o.optBoolean("taskbarCompact", false),
                taskbarStyle = TaskbarStyle.entries.find { it.id == o.optString("taskbarStyle") }
                    ?: TaskbarStyle.WIN11_CENTERED,
                floatingTaskbar = o.optBoolean("floatingTaskbar", true),
                showDesktopClock = o.optBoolean("showDesktopClock", true),
                use24HourClock = o.optBoolean("use24HourClock", false),
                cursorEnabled = o.optBoolean("cursorEnabled", true),
                cursorStyle = CursorStyle.entries.find { it.id == o.optString("cursorStyle") }
                    ?: CursorStyle.CLASSIC,
                selectedCursorId = o.optString("selectedCursorId", "cur_classic_1").ifBlank { "cur_classic_1" },
                cursorScale = o.optDouble("cursorScale", 1.0).toFloat().coerceIn(0.75f, 1.5f),
                showTrackpadDock = o.optBoolean("showTrackpadDock", false),
                iconLabelShadow = o.optBoolean("iconLabelShadow", true),
                volumeLevel = o.optDouble("volumeLevel", 0.72).toFloat().coerceIn(0f, 1f),
                brightnessLevel = o.optDouble("brightnessLevel", 0.92).toFloat().coerceIn(0.35f, 1f),
                showDevMenuButton = o.optBoolean("showDevMenuButton", true),
                resolutionPreset = ResolutionPreset.entries.find { it.id == o.optString("resolutionPreset") }
                    ?: ResolutionPreset.FHD_1080,
                smallestWidthDp = o.optInt("smallestWidthDp", 720).coerceIn(320, 2400),
                customScaleEnabled = o.optBoolean("customScaleEnabled", false),
                fontScaleOverride = o.optDouble("fontScaleOverride", 1.0).toFloat().coerceIn(0.65f, 1.45f),
                browserGpuAcceleration = o.optBoolean("browserGpuAcceleration", true),
                browserDesktopMode = o.optBoolean("browserDesktopMode", false),
                browserBlockPopups = o.optBoolean("browserBlockPopups", true),
                browserThirdPartyCookies = o.optBoolean("browserThirdPartyCookies", true),
                gameTurboMode = o.optBoolean("gameTurboMode", true),
                activeServer = PcServerProfile.entries.find { it.id == o.optString("activeServer") }
                    ?: PcServerProfile.NVOC,
                httpsForceUpgrade = o.optBoolean("httpsForceUpgrade", true),
                httpsHeaderAudit = o.optBoolean("httpsHeaderAudit", true),
                httpsTlsInspector = o.optBoolean("httpsTlsInspector", true),
                httpsJsonPretty = o.optBoolean("httpsJsonPretty", true),
                httpsLatencyMonitor = o.optBoolean("httpsLatencyMonitor", true),
                auroraThemeVariant = o.optString("auroraThemeVariant", "Aurora").ifBlank { "Aurora" },
                auroraPowerProfile = AuroraPowerProfile.entries.find { it.id == o.optString("auroraPowerProfile") }
                    ?: AuroraPowerProfile.BALANCED,
                auroraDnd = o.optBoolean("auroraDnd", false),
                auroraReducedMotion = o.optBoolean("auroraReducedMotion", false),
                auroraHighContrast = o.optBoolean("auroraHighContrast", false),
                auroraAutoHideBar = o.optBoolean("auroraAutoHideBar", false),
                auroraBarTop = o.optBoolean("auroraBarTop", false),
                auroraUserName = o.optString("auroraUserName", "Aurora User").ifBlank { "Aurora User" },
                auroraDisabledPlugins = o.optString("auroraDisabledPlugins", "")
            )
        }.getOrDefault(DesktopSettings())
    }

    fun loadInstalledApps(): List<InstalledApp> {
        val raw = prefs.getString("installed_apps", null)
        if (raw.isNullOrBlank()) {
            // Seed one ready-to-run HTML web app so desktop feels alive immediately
            val seed = listOf(
                InstalledApp(
                    id = "seed_horizon_clock",
                    name = "Horizon Clock",
                    kind = InstalledAppKind.HTML,
                    extension = "html",
                    sourceOrUrl = File(fsRoot, "Web Apps/BlackHoleClock.html").absolutePath,
                    isUrl = false,
                    accentColorHex = 0xFFF5B942,
                    installedAt = System.currentTimeMillis()
                )
            )
            saveInstalledApps(seed)
            return seed
        }
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val kind = InstalledAppKind.entries.find { it.name == o.optString("kind") }
                        ?: InstalledAppKind.HTML
                    add(
                        InstalledApp(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            name = o.optString("name", "Web App"),
                            kind = kind,
                            extension = o.optString("extension", "html"),
                            sourceOrUrl = o.optString("sourceOrUrl", ""),
                            isUrl = o.optBoolean("isUrl", false),
                            accentColorHex = o.optLong("accentColorHex", 0xFF22D3EE),
                            installedAt = o.optLong("installedAt", System.currentTimeMillis()),
                            customIconUrl = o.optString("customIconUrl").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveInstalledApps(apps: List<InstalledApp>) {
        val arr = JSONArray()
        apps.forEach { app ->
            arr.put(
                JSONObject()
                    .put("id", app.id)
                    .put("name", app.name)
                    .put("kind", app.kind.name)
                    .put("extension", app.extension)
                    .put("sourceOrUrl", app.sourceOrUrl)
                    .put("isUrl", app.isUrl)
                    .put("accentColorHex", app.accentColorHex)
                    .put("installedAt", app.installedAt)
                    .put("customIconUrl", app.customIconUrl ?: "")
            )
        }
        prefs.edit().putString("installed_apps", arr.toString()).apply()
    }

    fun stageDriverManifest(driver: DriverPack) {
        val target = File(fsRoot, "System/${driver.id}.manifest.json")
        target.parentFile?.mkdirs()
        target.writeText(
            JSONObject()
                .put("id", driver.id)
                .put("name", driver.name)
                .put("version", driver.version)
                .put("sizeMb", driver.sizeMb)
                .put("status", "STAGED_OK")
                .put("verifiedAt", System.currentTimeMillis())
                .toString(2)
        )
    }

    fun stageLocalBootManifest(item: BootFileItem) {
        val target = File(fsRoot, "Downloads/${item.fileName}.verified.txt")
        target.parentFile?.mkdirs()
        target.writeText(
            "NVOC VERIFIED BOOT RECORD\nFile: ${item.fileName}\nRole: ${item.roleDescription}\nSource: ${item.downloadUrl}\nExpected Size: ${item.expectedSizeLabel}\nStatus: VERIFIED\n"
        )
    }

    fun listDirectory(dirPath: String): List<VirtualFileEntry> {
        val target = resolveSafeFile(dirPath) ?: fsRoot
        if (!target.exists() || !target.isDirectory) return emptyList()
        return target.listFiles()
            ?.sortedWith(compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase(Locale.US) })
            ?.map { f ->
                VirtualFileEntry(
                    name = f.name,
                    absolutePath = f.absolutePath,
                    relativePath = f.relativeTo(fsRoot).path.ifBlank { "/" },
                    isDirectory = f.isDirectory,
                    sizeBytes = if (f.isDirectory) 0L else f.length(),
                    lastModified = f.lastModified(),
                    extension = NvocPackagePolicy.extractExtension(f.name)
                )
            } ?: emptyList()
    }

    fun resolveSafeFile(path: String): File? {
        val rootCanonical = fsRoot.canonicalFile
        val candidate = if (path.isBlank() || path == "/") {
            rootCanonical
        } else if (path.startsWith(fsRoot.absolutePath)) {
            File(path).canonicalFile
        } else {
            File(rootCanonical, path.trimStart('/')).canonicalFile
        }
        return if (candidate.path.startsWith(rootCanonical.path)) candidate else null
    }

    fun readFileText(path: String): String {
        val file = resolveSafeFile(path) ?: return ""
        return if (file.exists() && file.isFile) {
            runCatching { file.readText().take(200_000) }.getOrDefault("")
        } else {
            ""
        }
    }

    fun writeFileText(path: String, content: String): Boolean {
        val file = resolveSafeFile(path) ?: return false
        return runCatching {
            file.parentFile?.mkdirs()
            file.writeText(content)
            true
        }.getOrDefault(false)
    }

    fun createDirectory(parentPath: String, folderName: String): Boolean {
        val cleanName = folderName.trim().replace("/", "_").replace("\\", "_")
        if (cleanName.isEmpty()) return false
        val parent = resolveSafeFile(parentPath) ?: fsRoot
        val dir = File(parent, cleanName)
        return dir.mkdirs() || dir.exists()
    }

    fun deleteEntry(path: String): Boolean {
        val file = resolveSafeFile(path) ?: return false
        if (file == fsRoot.canonicalFile) return false
        return runCatching { file.deleteRecursively() }.getOrDefault(false)
    }

    fun renameEntry(path: String, newName: String): Boolean {
        val clean = newName.trim().replace("/", "_").replace("\\", "_")
        if (clean.isEmpty()) return false
        val file = resolveSafeFile(path) ?: return false
        if (file == fsRoot.canonicalFile) return false
        val target = File(file.parentFile, clean)
        return runCatching { file.renameTo(target) }.getOrDefault(false)
    }

    fun queryDisplayName(uri: Uri): String {
        var name = uri.lastPathSegment?.substringAfterLast('/') ?: "imported_file"
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && c.moveToFirst()) {
                    c.getString(idx)?.let { name = it }
                }
            }
        }
        return name
    }

    fun computeSha256Short(uri: Uri): Pair<String, Long> {
        val md = MessageDigest.getInstance("SHA-256")
        var totalBytes = 0L
        val buffer = ByteArray(8192)
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                var read = stream.read(buffer)
                // Hash up to 16 MB quickly so giant ISOs never freeze the UI
                val capBytes = 16L * 1024L * 1024L
                while (read != -1 && totalBytes < capBytes) {
                    md.update(buffer, 0, read)
                    totalBytes += read
                    read = stream.read(buffer)
                }
            }
        }
        val hex = md.digest().take(6).joinToString("") { "%02X".format(Locale.US, it) }
        return hex to totalBytes
    }

    fun importUriIntoDirectory(uri: Uri, targetDirPath: String): Pair<String, File>? {
        val name = queryDisplayName(uri)
        val dir = resolveSafeFile(targetDirPath) ?: fsRoot
        dir.mkdirs()
        val outFile = File(dir, name)
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            }
            name to outFile
        }.getOrNull()
    }

    fun exportFileToUri(sourcePath: String, destUri: Uri): Boolean {
        val file = resolveSafeFile(sourcePath) ?: return false
        if (!file.exists() || !file.isFile) return false
        return runCatching {
            context.contentResolver.openOutputStream(destUri)?.use { out ->
                file.inputStream().use { it.copyTo(out) }
            }
            true
        }.getOrDefault(false)
    }

    fun copyStringHashShort(text: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(text.toByteArray()).take(6).joinToString("") { "%02X".format(Locale.US, it) }
    }

    fun loadAuroraTasks(): List<AuroraTaskItem> {
        val raw = prefs.getString("aurora_tasks", null)
        if (raw.isNullOrBlank()) {
            val seed = listOf(
                AuroraTaskItem("t_1", "Inspect Aurora X Storage Engine", "High", false),
                AuroraTaskItem("t_2", "Try Virtual Workspaces 1–4 from Glass Taskbar", "Normal", false),
                AuroraTaskItem("t_3", "Export an Aurora backup snapshot", "Low", false)
            )
            saveAuroraTasks(seed)
            return seed
        }
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        AuroraTaskItem(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            title = o.optString("title", "Task"),
                            priority = o.optString("priority", "Normal"),
                            done = o.optBoolean("done", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveAuroraTasks(tasks: List<AuroraTaskItem>) {
        val arr = JSONArray()
        tasks.forEach { t ->
            arr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("title", t.title)
                    .put("priority", t.priority)
                    .put("done", t.done)
            )
        }
        prefs.edit().putString("aurora_tasks", arr.toString()).apply()
    }

    fun loadAuroraNotifications(): List<AuroraNotificationItem> {
        val raw = prefs.getString("aurora_notifications", null)
        if (raw.isNullOrBlank()) {
            val seed = listOf(
                AuroraNotificationItem(
                    id = "n_welcome",
                    title = "AURORA X Ready",
                    body = "Deep navy glass shell, 4 workspaces, 60-app suite & real storage engine loaded.",
                    source = "Aurora Core",
                    timestampLabel = "Now",
                    isPriority = true
                )
            )
            saveAuroraNotifications(seed)
            return seed
        }
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        AuroraNotificationItem(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            title = o.optString("title", "Notification"),
                            body = o.optString("body", ""),
                            source = o.optString("source", "Aurora"),
                            timestampLabel = o.optString("timestampLabel", "Now"),
                            isPriority = o.optBoolean("isPriority", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveAuroraNotifications(list: List<AuroraNotificationItem>) {
        val arr = JSONArray()
        list.take(40).forEach { n ->
            arr.put(
                JSONObject()
                    .put("id", n.id)
                    .put("title", n.title)
                    .put("body", n.body)
                    .put("source", n.source)
                    .put("timestampLabel", n.timestampLabel)
                    .put("isPriority", n.isPriority)
            )
        }
        prefs.edit().putString("aurora_notifications", arr.toString()).apply()
    }

    fun exportAuroraBackup(settings: DesktopSettings, apps: List<InstalledApp>): File {
        val tasksArr = JSONArray().apply {
            loadAuroraTasks().forEach { t ->
                put(JSONObject().put("id", t.id).put("title", t.title).put("priority", t.priority).put("done", t.done))
            }
        }
        val appsArr = JSONArray().apply {
            apps.forEach { a ->
                put(
                    JSONObject()
                        .put("id", a.id)
                        .put("name", a.name)
                        .put("kind", a.kind.name)
                        .put("extension", a.extension)
                        .put("sourceOrUrl", a.sourceOrUrl)
                        .put("isUrl", a.isUrl)
                        .put("accentColorHex", a.accentColorHex)
                )
            }
        }
        val snapshot = JSONObject()
            .put("product", "AURORA PC (AURORA X v1.0 Ultimate)")
            .put("exportedAt", System.currentTimeMillis())
            .put("activeServer", settings.activeServer.id)
            .put("auroraThemeVariant", settings.auroraThemeVariant)
            .put("auroraPowerProfile", settings.auroraPowerProfile.id)
            .put("auroraUserName", settings.auroraUserName)
            .put("auroraBarTop", settings.auroraBarTop)
            .put("auroraAutoHideBar", settings.auroraAutoHideBar)
            .put("auroraDisabledPlugins", settings.auroraDisabledPlugins)
            .put("auroraHighContrast", settings.auroraHighContrast)
            .put("auroraReducedMotion", settings.auroraReducedMotion)
            .put("installedAppsCount", apps.size)
            .put("installedApps", appsArr)
            .put("auroraTasks", tasksArr)
        val outFile = File(fsRoot, "Downloads/aurora_backup.json")
        outFile.parentFile?.mkdirs()
        outFile.writeText(snapshot.toString(2))
        return outFile
    }

    fun importAuroraBackup(relativeOrAbsPath: String = "Downloads/aurora_backup.json"): JSONObject? {
        val file = resolveSafeFile(relativeOrAbsPath) ?: return null
        if (!file.exists() || !file.isFile) return null
        return runCatching {
            val obj = JSONObject(file.readText())
            obj.optJSONArray("auroraTasks")?.let { arr ->
                val tasks = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            AuroraTaskItem(
                                id = o.optString("id", UUID.randomUUID().toString()),
                                title = o.optString("title", "Task"),
                                priority = o.optString("priority", "Normal"),
                                done = o.optBoolean("done", false)
                            )
                        )
                    }
                }
                saveAuroraTasks(tasks)
            }
            obj
        }.getOrNull()
    }
}
