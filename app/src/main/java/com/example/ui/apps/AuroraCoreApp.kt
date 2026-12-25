package com.example.ui.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NvocStorage
import com.example.model.AccentPreset
import com.example.model.AuroraPowerProfile
import com.example.model.BuiltInAppType
import com.example.model.DesktopSettings
import com.example.model.DesktopWindow
import com.example.model.InstalledApp
import com.example.model.NvocUiState
import com.example.model.PcServerProfile
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.AuroraNavyBg
import com.example.ui.theme.AuroraNavyPanel
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.AuroraRose
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.util.Locale

private data class AuroraEcoApp(
    val name: String,
    val category: String,
    val description: String,
    val targetApp: BuiltInAppType,
    val coreSection: String? = null
)

private val AURORA_60_APPS: List<AuroraEcoApp> = listOf(
    // Productivity (10)
    AuroraEcoApp("Aurora Writer", "Productivity", "Markdown & rich docs", BuiltInAppType.AURORA_WRITER),
    AuroraEcoApp("Aurora Spreadsheet", "Productivity", "Live formulas & CSV", BuiltInAppType.AURORA_SHEET),
    AuroraEcoApp("Aurora Slides", "Productivity", "Markdown deck drafts", BuiltInAppType.AURORA_WRITER),
    AuroraEcoApp("Aurora Notes", "Productivity", "Quick sticky memos", BuiltInAppType.NOTES),
    AuroraEcoApp("Aurora Tasks", "Productivity", "Persistent checklist", BuiltInAppType.AURORA_TASKS),
    AuroraEcoApp("Aurora Calendar", "Productivity", "Schedule & dates", BuiltInAppType.CALENDAR),
    AuroraEcoApp("Aurora Reminders", "Productivity", "Priority task tracker", BuiltInAppType.AURORA_TASKS),
    AuroraEcoApp("Aurora Contacts", "Productivity", "Local directory docs", BuiltInAppType.NOTES),
    AuroraEcoApp("Aurora Mail", "Productivity", "Webmail in browser", BuiltInAppType.BROWSER),
    AuroraEcoApp("Aurora Planner", "Productivity", "Sprint & goal board", BuiltInAppType.AURORA_TASKS),
    // Creativity (8)
    AuroraEcoApp("Aurora Paint", "Creativity", "Digital canvas", BuiltInAppType.PAINT),
    AuroraEcoApp("Aurora Photo Studio", "Creativity", "Media viewer & gallery", BuiltInAppType.MEDIA_HUB),
    AuroraEcoApp("Aurora Video Studio", "Creativity", "Local video player", BuiltInAppType.MX_PLAYER),
    AuroraEcoApp("Aurora Audio Studio", "Creativity", "Audio & media hub", BuiltInAppType.MEDIA_HUB),
    AuroraEcoApp("Aurora Screen Studio", "Creativity", "3D viewport & studio", BuiltInAppType.BLENDER_3D),
    AuroraEcoApp("Aurora Design Canvas", "Creativity", "Vector sketch board", BuiltInAppType.PAINT),
    AuroraEcoApp("Aurora PDF Lab", "Creativity", "Doc reader & word count", BuiltInAppType.AURORA_TOOLS),
    AuroraEcoApp("Aurora Font Preview", "Creativity", "Text & doc viewer", BuiltInAppType.AURORA_WRITER),
    // System (12)
    AuroraEcoApp("Aurora File Explorer", "System", "Browse & edit files", BuiltInAppType.FILES),
    AuroraEcoApp("Aurora Settings", "System", "OS & theme prefs", BuiltInAppType.SETTINGS),
    AuroraEcoApp("Aurora Task Manager", "System", "Processes & RAM", BuiltInAppType.AURORA_CORE, "monitor"),
    AuroraEcoApp("Aurora Terminal", "System", "Command console", BuiltInAppType.TERMINAL),
    AuroraEcoApp("Aurora Storage Manager", "System", "Real disk & dup scan", BuiltInAppType.AURORA_CORE, "storage"),
    AuroraEcoApp("Aurora Security Center", "System", "Integrity & perms", BuiltInAppType.AURORA_CORE, "security"),
    AuroraEcoApp("Aurora Update Center", "System", "Build & changelog", BuiltInAppType.AURORA_CORE, "security"),
    AuroraEcoApp("Aurora Diagnostics", "System", "Core 20 services", BuiltInAppType.AURORA_CORE, "monitor"),
    AuroraEcoApp("Aurora Device Manager", "System", "Hardware summary", BuiltInAppType.MONITOR),
    AuroraEcoApp("Aurora Network Manager", "System", "TLS & DNS inspector", BuiltInAppType.HTTPS_PLUGINS),
    AuroraEcoApp("Aurora Battery Monitor", "System", "Power profile & pct", BuiltInAppType.AURORA_CORE, "control"),
    AuroraEcoApp("Aurora Backup Center", "System", "JSON export/restore", BuiltInAppType.AURORA_CORE, "security"),
    // Internet (6)
    AuroraEcoApp("Aurora Browser", "Internet", "Real WebView browser", BuiltInAppType.BROWSER),
    AuroraEcoApp("Aurora Download Hub", "Internet", "Downloads folder", BuiltInAppType.FILES),
    AuroraEcoApp("Aurora Cloud Sync", "Internet", "Backup snapshot JSON", BuiltInAppType.AURORA_CORE, "security"),
    AuroraEcoApp("Aurora News", "Internet", "Web reader hub", BuiltInAppType.BROWSER),
    AuroraEcoApp("Aurora Translate", "Internet", "Web translate tool", BuiltInAppType.BROWSER),
    AuroraEcoApp("Aurora Feed Reader", "Internet", "HTTPS JSON inspector", BuiltInAppType.HTTPS_PLUGINS),
    // Development (8)
    AuroraEcoApp("Aurora Code Studio", "Development", "Multi-lang IDE", BuiltInAppType.CODE_STUDIO),
    AuroraEcoApp("Aurora JSON Viewer", "Development", "Pretty JSON & TLS", BuiltInAppType.HTTPS_PLUGINS),
    AuroraEcoApp("Aurora API Tester", "Development", "Real HTTPS GET probe", BuiltInAppType.HTTPS_PLUGINS),
    AuroraEcoApp("Aurora Regex Tester", "Development", "Doc search & tools", BuiltInAppType.AURORA_TOOLS),
    AuroraEcoApp("Aurora Color Picker", "Development", "Theme accents", BuiltInAppType.AURORA_CORE, "control"),
    AuroraEcoApp("Aurora Markdown Studio", "Development", "Live .md drafting", BuiltInAppType.AURORA_WRITER),
    AuroraEcoApp("Aurora Diff Viewer", "Development", "Side-by-side notes", BuiltInAppType.CODE_STUDIO),
    AuroraEcoApp("Aurora Log Viewer", "Development", "Core event log", BuiltInAppType.AURORA_CORE, "monitor"),
    // Entertainment (6)
    AuroraEcoApp("Aurora Music Player", "Entertainment", "Audio & media hub", BuiltInAppType.MEDIA_HUB),
    AuroraEcoApp("Aurora Video Player", "Entertainment", "MX Player stream", BuiltInAppType.MX_PLAYER),
    AuroraEcoApp("Aurora Photo Gallery", "Entertainment", "Local images", BuiltInAppType.MEDIA_HUB),
    AuroraEcoApp("Aurora Game Center", "Entertainment", "Arcade & Poki", BuiltInAppType.ARCADE),
    AuroraEcoApp("Aurora Sound Board", "Entertainment", "Volume & media", BuiltInAppType.MEDIA_HUB),
    AuroraEcoApp("Aurora Podcast Hub", "Entertainment", "YouTube & audio", BuiltInAppType.YOUTUBE),
    // Utility (10)
    AuroraEcoApp("Aurora Calculator", "Utility", "PC calculator", BuiltInAppType.CALCULATOR),
    AuroraEcoApp("Aurora Unit Converter", "Utility", "Length/Mass/Temp/Data", BuiltInAppType.AURORA_TOOLS),
    AuroraEcoApp("Aurora World Clock", "Utility", "Clock & stopwatch", BuiltInAppType.CLOCK),
    AuroraEcoApp("Aurora Timer", "Utility", "Stopwatch & timer", BuiltInAppType.CLOCK),
    AuroraEcoApp("Aurora Clipboard Manager", "Utility", "Pin & reuse clips", BuiltInAppType.AURORA_TOOLS),
    AuroraEcoApp("Aurora Archive Manager", "Utility", "Package inspector", BuiltInAppType.APP_INSTALLER),
    AuroraEcoApp("Aurora QR & Hash Tool", "Utility", "Visual matrix + SHA", BuiltInAppType.AURORA_TOOLS),
    AuroraEcoApp("Aurora Password Gen", "Utility", "SecureRandom 20-char", BuiltInAppType.AURORA_TOOLS),
    AuroraEcoApp("Aurora Hash Generator", "Utility", "SHA-256 / MD5 / B64", BuiltInAppType.AURORA_TOOLS),
    AuroraEcoApp("Aurora Search Center", "Utility", "Command assistant", BuiltInAppType.AURORA_CORE, "assistant")
)

private data class AuroraServiceEntry(
    val name: String,
    val runtime: String,
    val status: String
)

private val AURORA_20_SERVICES = listOf(
    AuroraServiceEntry("Aurora Core", "Native Android", "Active"),
    AuroraServiceEntry("Aurora Runtime", "Native Android", "Active"),
    AuroraServiceEntry("Aurora Desktop Manager", "Native Android", "Active"),
    AuroraServiceEntry("Aurora Window Manager", "Native Android", "Active"),
    AuroraServiceEntry("Aurora Application Manager", "Native Android", "Active"),
    AuroraServiceEntry("Aurora File System Interface", "Native Android", "Active"),
    AuroraServiceEntry("Aurora Settings Engine", "Native Android", "Active"),
    AuroraServiceEntry("Aurora Notification Engine", "Native Android", "Active"),
    AuroraServiceEntry("Aurora Permission Manager", "Native Android", "Active"),
    AuroraServiceEntry("Aurora Device Manager", "Simulated OS", "Sandbox"),
    AuroraServiceEntry("Aurora Process Manager", "Native JVM", "Active"),
    AuroraServiceEntry("Aurora Memory Manager", "Native JVM", "Active"),
    AuroraServiceEntry("Aurora Network Manager", "Native Android", "Active"),
    AuroraServiceEntry("Aurora Update Manager", "Local Manifest", "Ready"),
    AuroraServiceEntry("Aurora Security Layer", "SHA-256 Engine", "Active"),
    AuroraServiceEntry("Aurora Service Manager", "Native Android", "Active"),
    AuroraServiceEntry("Aurora Event System", "StateFlow Bus", "Active"),
    AuroraServiceEntry("Aurora Logging Engine", "In-Memory Log", "Active"),
    AuroraServiceEntry("Aurora Recovery System", "JSON Backup", "Ready"),
    AuroraServiceEntry("Aurora Plugin Engine", "Prefs Registry", "Active")
)

private val AURORA_PLUGINS = listOf(
    "https_guard" to "HTTPS Strict Guard",
    "workspace_sync" to "Workspace Snap Helper",
    "dup_scanner" to "Duplicate SHA-256 Scanner",
    "glass_fx" to "Glass Blur & Accent FX",
    "doc_indexer" to "Local Doc Word Indexer",
    "clip_vault" to "Clipboard Pin Helper",
    "perf_hud" to "Telemetry Pulse HUD",
    "quick_search" to "Command Palette Bridge"
)

@Composable
fun AuroraCoreApp(
    state: NvocUiState,
    storage: NvocStorage,
    onOpenApp: (BuiltInAppType) -> Unit,
    onUpdateSettings: (DesktopSettings) -> Unit,
    onSwitchServer: (PcServerProfile) -> Unit,
    onSetWorkspace: (Int) -> Unit,
    onFocusWindow: (DesktopWindow) -> Unit,
    onCloseWindow: (String) -> Unit,
    onLockScreen: () -> Unit,
    onToast: (String) -> Unit
) {
    var activeTab by remember { mutableStateOf(state.auroraInitialSection ?: "ecosystem") }
    LaunchedEffect(state.auroraInitialSection) {
        state.auroraInitialSection?.let { activeTab = it }
    }

    val navItems = remember {
        listOf(
            Triple("ecosystem", "Apps (60)", Icons.Rounded.Apps),
            Triple("assistant", "Assistant", Icons.Rounded.AutoAwesome),
            Triple("monitor", "Core & Mon", Icons.Rounded.Memory),
            Triple("storage", "Storage", Icons.Rounded.Storage),
            Triple("control", "Control", Icons.Rounded.Tune),
            Triple("security", "Security", Icons.Rounded.Security)
        )
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(listOf(AuroraNavyBg, Color(0xFF070C20), Color(0xFF0D0922)))
            )
    ) {
        // Compact left glass navigation rail
        Surface(
            color = AuroraNavyPanel.copy(alpha = 0.92f),
            border = BorderStroke(0.75.dp, AuroraCyan.copy(alpha = 0.22f)),
            modifier = Modifier.width(126.dp).fillMaxHeight()
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AuroraCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("AURORA X", color = AuroraCyan, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 1.sp)
                        Text("v1.0 Ultimate", color = AuroraMint, fontSize = 9.sp)
                    }
                }
                Spacer(Modifier.height(4.dp))
                navItems.forEach { (id, label, icon) ->
                    val sel = activeTab == id
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) AuroraPurple.copy(alpha = 0.28f) else Color.Transparent,
                        border = if (sel) BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.5f)) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { activeTab = id }
                            .testTag("aurora_core_tab_$id")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(icon, null, tint = if (sel) AuroraCyan else Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                            Text(label, color = if (sel) Color.White else Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "Active WS: ${state.activeWorkspace + 1}",
                    color = AuroraMint,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
        }

        // Body panel
        Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(10.dp)) {
            when (activeTab) {
                "ecosystem" -> AuroraEcosystemPanel(
                    onLaunch = { eco ->
                        if (eco.targetApp == BuiltInAppType.AURORA_CORE && eco.coreSection != null) {
                            activeTab = eco.coreSection
                        } else {
                            onOpenApp(eco.targetApp)
                        }
                    }
                )
                "assistant" -> AuroraAssistantPanel(
                    state = state,
                    storage = storage,
                    onOpenApp = onOpenApp,
                    onSwitchServer = onSwitchServer,
                    onSetWorkspace = onSetWorkspace,
                    onJumpTab = { activeTab = it }
                )
                "monitor" -> AuroraCoreMonitorPanel(
                    state = state,
                    onFocusWindow = onFocusWindow,
                    onCloseWindow = onCloseWindow
                )
                "storage" -> AuroraStoragePanel(storage, onToast)
                "control" -> AuroraControlPanel(
                    settings = state.settings,
                    onUpdateSettings = onUpdateSettings,
                    onLockScreen = onLockScreen,
                    onToast = onToast
                )
                "security" -> AuroraSecurityPluginsPanel(
                    state = state,
                    storage = storage,
                    onUpdateSettings = onUpdateSettings,
                    onToast = onToast
                )
            }
        }
    }
}

@Composable
private fun AuroraEcosystemPanel(onLaunch: (AuroraEcoApp) -> Unit) {
    var category by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    val categories = remember { listOf("All", "Productivity", "Creativity", "System", "Internet", "Development", "Entertainment", "Utility") }
    val filtered = remember(category, query) {
        AURORA_60_APPS.filter { app ->
            (category == "All" || app.category == category) &&
                (query.isBlank() || app.name.contains(query, true) || app.description.contains(query, true))
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Search all 60 Aurora PC apps…", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = AuroraCyan, modifier = Modifier.size(16.dp)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = AuroraPurple.copy(alpha = 0.35f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            Surface(shape = RoundedCornerShape(10.dp), color = AuroraMint.copy(0.16f), border = BorderStroke(1.dp, AuroraMint.copy(0.45f))) {
                Text("${filtered.size} / 60", color = AuroraMint, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
            }
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            categories.forEach { cat ->
                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 10.sp) })
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            items(filtered, key = { it.name }) { app ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AuroraNavyPanel,
                    border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onLaunch(app) }
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(app.category.uppercase(Locale.US), color = AuroraPurple, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        Text(app.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(app.description, color = Color(0xFF94A3B8), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(top = 2.dp)) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = AuroraCyan, modifier = Modifier.size(12.dp))
                            Text("Launch", color = AuroraCyan, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuroraAssistantPanel(
    state: NvocUiState,
    storage: NvocStorage,
    onOpenApp: (BuiltInAppType) -> Unit,
    onSwitchServer: (PcServerProfile) -> Unit,
    onSetWorkspace: (Int) -> Unit,
    onJumpTab: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val log = remember {
        mutableStateListOf(
            "AURORA Command Assistant (Local Engine — no external LLM bundled).",
            "Try: 'open writer', 'open sheet', 'ram', 'storage', 'workspace 2', 'switch xtro', 'search guide', or 'help'."
        )
    }

    fun execute(raw: String) {
        val cmd = raw.trim()
        if (cmd.isEmpty()) return
        log.add("> $cmd")
        val lower = cmd.lowercase(Locale.US)
        when {
            lower == "help" -> log.add("Commands: open <writer|sheet|tasks|tools|browser|files|terminal|studio|blender|https>, ram, storage, workspace <1-4>, switch <nvoc|xtro|aurora>, search <text>, apps <text>.")
            lower.contains("ram") || lower.contains("memory") || lower.contains("status") ->
                log.add("JVM RAM: ${state.ramUsedMb}/${state.ramTotalMb} MB • Uptime: ${state.uptimeSeconds}s • Battery: ${state.batteryPercent}% • Windows: ${state.windows.size}")
            lower.contains("storage") || lower.contains("disk") -> {
                var bytes = 0L
                var count = 0
                storage.fsRoot.walkTopDown().forEach { if (it.isFile) { bytes += it.length(); count++ } }
                log.add("NVOC Storage: $count files • ${bytes / 1024} KB used. Opening Storage tab.")
                onJumpTab("storage")
            }
            lower.startsWith("workspace") -> {
                val n = lower.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 4) ?: 1
                onSetWorkspace(n - 1)
                log.add("Switched to Workspace $n.")
            }
            lower.contains("switch nvoc") -> { onSwitchServer(PcServerProfile.NVOC); log.add("Switching to NVOC Default…") }
            lower.contains("switch xtro") -> { onSwitchServer(PcServerProfile.XTRO_HYPER); log.add("Switching to Xtro Hyper…") }
            lower.contains("switch aurora") -> { onSwitchServer(PcServerProfile.AURORA_PC); log.add("Already on AURORA PC.") }
            lower.startsWith("search ") -> {
                val q = cmd.substringAfter(" ").trim()
                val hits = mutableListOf<String>()
                storage.fsRoot.walkTopDown().maxDepth(4).forEach { f ->
                    if (f.isFile && f.name.contains(q, true)) hits.add(f.relativeTo(storage.fsRoot).path)
                }
                log.add(if (hits.isEmpty()) "No files matching '$q'." else "Files: ${hits.take(6).joinToString(", ")}")
            }
            lower.startsWith("apps ") -> {
                val q = cmd.substringAfter(" ").trim()
                val hits = AURORA_60_APPS.filter { it.name.contains(q, true) || it.category.contains(q, true) }
                log.add(if (hits.isEmpty()) "No Aurora apps matching '$q'." else "Matches: ${hits.take(6).joinToString(", ") { it.name }}")
            }
            lower.startsWith("open ") -> {
                val t = lower.substringAfter("open ").trim()
                val target = when {
                    t.contains("writer") -> BuiltInAppType.AURORA_WRITER
                    t.contains("sheet") -> BuiltInAppType.AURORA_SHEET
                    t.contains("task") -> BuiltInAppType.AURORA_TASKS
                    t.contains("tool") -> BuiltInAppType.AURORA_TOOLS
                    t.contains("browser") -> BuiltInAppType.BROWSER
                    t.contains("file") -> BuiltInAppType.FILES
                    t.contains("term") -> BuiltInAppType.TERMINAL
                    t.contains("studio") -> BuiltInAppType.CODE_STUDIO
                    t.contains("blender") -> BuiltInAppType.BLENDER_3D
                    t.contains("https") -> BuiltInAppType.HTTPS_PLUGINS
                    t.contains("media") -> BuiltInAppType.MEDIA_HUB
                    t.contains("setting") -> BuiltInAppType.SETTINGS
                    else -> null
                }
                if (target != null) {
                    onOpenApp(target)
                    log.add("Launched ${target.title}.")
                } else {
                    log.add("Unknown app '$t'. Try: writer, sheet, tasks, tools, browser, files, terminal, https.")
                }
            }
            else -> log.add("Unrecognized command. Type 'help' to see real local commands (cloud AI is not bundled).")
        }
        input = ""
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = AuroraPurple.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, AuroraPurple.copy(alpha = 0.45f))
        ) {
            Text(
                "Local Command Assistant • Runs real app launches, file search, workspace switching & live telemetry. No external cloud AI API is called.",
                color = Color(0xFFE2E8F0),
                fontSize = 10.sp,
                modifier = Modifier.padding(8.dp)
            )
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF050A18),
            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            LazyColumn(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(log) { line ->
                    Text(
                        line,
                        color = if (line.startsWith(">")) AuroraCyan else AuroraMint,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                placeholder = { Text("Enter command (e.g., open writer, ram, workspace 2)…", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = AuroraPurple.copy(alpha = 0.4f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f).testTag("aurora_assistant_input")
            )
            Button(
                onClick = { execute(input) },
                colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = AuroraNavyBg),
                modifier = Modifier.testTag("aurora_assistant_run")
            ) {
                Icon(Icons.Rounded.Send, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Run", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun AuroraCoreMonitorPanel(
    state: NvocUiState,
    onFocusWindow: (DesktopWindow) -> Unit,
    onCloseWindow: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Real JVM Telemetry row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile("JVM RAM", "${state.ramUsedMb}/${state.ramTotalMb} MB", AuroraCyan, Modifier.weight(1f))
            MetricTile("Uptime", "${state.uptimeSeconds}s", AuroraMint, Modifier.weight(1f))
            MetricTile("Windows", "${state.windows.size} active", AuroraPurple, Modifier.weight(1f))
            MetricTile("Battery", "${state.batteryPercent}%", Color(0xFFF5B942), Modifier.weight(1f))
        }

        // Open Processes / Windows Manager
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = AuroraNavyPanel,
            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Active Window Processes on AURORA PC", color = AuroraCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                state.windows.filter { it.ownerPc == PcServerProfile.AURORA_PC }.forEach { w ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(w.title, color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("WS ${w.workspaceIndex + 1}", color = AuroraMint, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        TextButton(onClick = { onFocusWindow(w) }) { Text("Focus", fontSize = 10.sp, color = AuroraCyan) }
                        IconButton(onClick = { onCloseWindow(w.id) }) {
                            Icon(Icons.Rounded.Close, "Close ${w.title}", tint = AuroraRose, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // 20 Core Services Registry
        Text("Aurora Core Services (20 Modules — Honest Runtime Labels)", color = AuroraPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        AURORA_20_SERVICES.forEach { svc ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = AuroraNavyPanel,
                border = BorderStroke(0.75.dp, Color(0xFF23325C)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(svc.name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(svc.runtime, color = Color(0xFF94A3B8), fontSize = 9.sp)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (svc.runtime.contains("Simulated")) Color(0xFF3F2B00) else Color(0xFF06372C)
                        ) {
                            Text(
                                svc.status,
                                color = if (svc.runtime.contains("Simulated")) Color(0xFFF5B942) else AuroraMint,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = AuroraNavyPanel,
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, color = Color(0xFF94A3B8), fontSize = 9.sp)
            Text(value, color = color, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
private fun AuroraStoragePanel(storage: NvocStorage, onToast: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var scanning by remember { mutableStateOf(false) }
    var totalBytes by remember { mutableStateOf(0L) }
    var totalFiles by remember { mutableIntStateOf(0) }
    var folderStats by remember { mutableStateOf<List<Pair<String, Long>>>(emptyList()) }
    var largeFiles by remember { mutableStateOf<List<Pair<String, Long>>>(emptyList()) }
    var duplicates by remember { mutableStateOf<List<List<String>>>(emptyList()) }
    var tempCandidates by remember { mutableStateOf<List<File>>(emptyList()) }
    var confirmCleanup by remember { mutableStateOf(false) }

    fun scanStorage() {
        scanning = true
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                val root = storage.fsRoot
                var bytes = 0L
                var count = 0
                val folderMap = mutableMapOf<String, Long>()
                val allFiles = mutableListOf<File>()
                val hashMap = mutableMapOf<String, MutableList<String>>()
                val temps = mutableListOf<File>()

                root.walkTopDown().forEach { f ->
                    if (f.isFile) {
                        val len = f.length()
                        bytes += len
                        count++
                        allFiles.add(f)
                        val rel = f.relativeTo(root).path
                        val top = rel.substringBefore('/', "Root")
                        folderMap[top] = (folderMap[top] ?: 0L) + len
                        if (f.name.endsWith(".tmp", true) || f.name.endsWith(".cache", true) || f.name.endsWith(".bak", true)) {
                            temps.add(f)
                        }
                        if (len in 1..2_000_000L) {
                            val md = MessageDigest.getInstance("SHA-256")
                            val hex = md.digest(f.readBytes()).take(8).joinToString("") { "%02X".format(Locale.US, it) }
                            hashMap.getOrPut(hex) { mutableListOf() }.add(rel)
                        }
                    }
                }
                val dupes = hashMap.values.filter { it.size > 1 }
                val topFolders = folderMap.entries.sortedByDescending { it.value }.map { it.key to it.value }
                val biggest = allFiles.sortedByDescending { it.length() }.take(6).map { it.relativeTo(root).path to it.length() }
                Triple(bytes to count, topFolders to biggest, dupes to temps)
            }
            totalBytes = res.first.first
            totalFiles = res.first.second
            folderStats = res.second.first
            largeFiles = res.second.second
            duplicates = res.third.first
            tempCandidates = res.third.second
            scanning = false
        }
    }

    LaunchedEffect(Unit) { scanStorage() }

    if (confirmCleanup) {
        AlertDialog(
            onDismissRequest = { confirmCleanup = false },
            title = { Text("Confirm Cleanup") },
            text = { Text("Delete ${tempCandidates.size} temporary/cache files? Personal documents will NOT be touched.") },
            confirmButton = {
                TextButton(onClick = {
                    val deleted = tempCandidates.count { it.delete() }
                    confirmCleanup = false
                    onToast("Deleted $deleted temp files")
                    scanStorage()
                }) { Text("Delete", color = AuroraRose) }
            },
            dismissButton = {
                TextButton(onClick = { confirmCleanup = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            MetricTile("Used Space", "${String.format(Locale.US, "%.1f", totalBytes / 1024f)} KB", AuroraCyan, Modifier.weight(1f))
            MetricTile("Indexed Files", totalFiles.toString(), AuroraMint, Modifier.weight(1f))
            MetricTile("Duplicates", duplicates.size.toString(), AuroraPurple, Modifier.weight(1f))
            Button(onClick = { scanStorage() }, colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = AuroraNavyBg)) {
                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Scan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (scanning) LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = AuroraCyan)

        OutlinedButton(
            onClick = {
                if (tempCandidates.isEmpty()) onToast("No .tmp/.cache/.bak files found — storage is clean!")
                else confirmCleanup = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.CleaningServices, null, tint = AuroraMint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Review & Clean Temp Files (${tempCandidates.size} found)", color = AuroraMint, fontSize = 11.sp)
        }

        Surface(shape = RoundedCornerShape(10.dp), color = AuroraNavyPanel, border = BorderStroke(1.dp, AuroraCyan.copy(0.24f))) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Folder Breakdown (Real FS Scan)", color = AuroraCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                folderStats.forEach { (folder, bytes) ->
                    val frac = if (totalBytes > 0) (bytes.toFloat() / totalBytes).coerceIn(0.03f, 1f) else 0f
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(folder, color = Color.White, fontSize = 11.sp)
                            Text("${bytes} B", color = AuroraMint, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                        LinearProgressIndicator(progress = { frac }, color = AuroraPurple, trackColor = Color(0xFF172244), modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape))
                    }
                }
            }
        }

        if (largeFiles.isNotEmpty()) {
            Surface(shape = RoundedCornerShape(10.dp), color = AuroraNavyPanel, border = BorderStroke(1.dp, AuroraPurple.copy(0.24f))) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Largest Files", color = AuroraPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    largeFiles.forEach { (rel, bytes) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(rel, color = Color(0xFFE2E8F0), fontSize = 10.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("$bytes B", color = AuroraCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        if (duplicates.isNotEmpty()) {
            Surface(shape = RoundedCornerShape(10.dp), color = AuroraNavyPanel, border = BorderStroke(1.dp, AuroraRose.copy(0.35f))) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Duplicate Files (SHA-256 Match)", color = AuroraRose, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    duplicates.forEach { group ->
                        Text(group.joinToString("  ≡  "), color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
private fun AuroraControlPanel(
    settings: DesktopSettings,
    onUpdateSettings: (DesktopSettings) -> Unit,
    onLockScreen: () -> Unit,
    onToast: (String) -> Unit
) {
    var userNameDraft by remember(settings.auroraUserName) { mutableStateOf(settings.auroraUserName) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Theme Variants
        Text("Theme Preset", color = AuroraCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Aurora", "Dark", "Light", "Minimal", "Gaming", "Pro").forEach { v ->
                FilterChip(
                    selected = settings.auroraThemeVariant == v,
                    onClick = {
                        val nextDark = v != "Light"
                        val nextAccent = when (v) {
                            "Gaming" -> AccentPreset.AURORA_MINT
                            "Pro" -> AccentPreset.AURORA_ROYAL
                            "Minimal" -> AccentPreset.SINGULARITY_CYAN
                            else -> AccentPreset.AURORA_NEON
                        }
                        onUpdateSettings(settings.copy(auroraThemeVariant = v, isDarkMode = nextDark, accentPreset = nextAccent))
                        onToast("Applied $v theme")
                    },
                    label = { Text(v, fontSize = 11.sp) }
                )
            }
        }

        // Accent Swatches
        Text("Aurora Accents", color = AuroraCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(AccentPreset.AURORA_NEON, AccentPreset.AURORA_MINT, AccentPreset.AURORA_ROYAL, AccentPreset.SOLAR_GOLD, AccentPreset.COSMIC_NEBULA).forEach { preset ->
                FilterChip(
                    selected = settings.accentPreset == preset,
                    onClick = { onUpdateSettings(settings.copy(accentPreset = preset)) },
                    label = { Text(preset.label, fontSize = 10.sp) }
                )
            }
        }

        // Power Profile
        Text("Power Profile (Simulated OS Control)", color = AuroraMint, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AuroraPowerProfile.entries.forEach { p ->
                FilterChip(
                    selected = settings.auroraPowerProfile == p,
                    onClick = { onUpdateSettings(settings.copy(auroraPowerProfile = p)); onToast("Power mode: ${p.label}") },
                    label = { Text(p.label, fontSize = 11.sp) }
                )
            }
        }

        // Taskbar & Accessibility Toggles
        ControlToggleRow("Taskbar at Top", settings.auroraBarTop) { onUpdateSettings(settings.copy(auroraBarTop = it)) }
        ControlToggleRow("Auto-Hide Taskbar Hint", settings.auroraAutoHideBar) { onUpdateSettings(settings.copy(auroraAutoHideBar = it)) }
        ControlToggleRow("Do Not Disturb (Mute Popups)", settings.auroraDnd) { onUpdateSettings(settings.copy(auroraDnd = it)) }
        ControlToggleRow("Reduced Motion", settings.auroraReducedMotion) { onUpdateSettings(settings.copy(auroraReducedMotion = it)) }
        ControlToggleRow("High Contrast Borders", settings.auroraHighContrast) { onUpdateSettings(settings.copy(auroraHighContrast = it)) }

        // User Profile & Lock
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = userNameDraft,
                onValueChange = { userNameDraft = it },
                singleLine = true,
                label = { Text("Profile Display Name") },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AuroraCyan, unfocusedBorderColor = AuroraPurple.copy(0.4f), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                onUpdateSettings(settings.copy(auroraUserName = userNameDraft.trim().ifBlank { "Aurora User" }))
                onToast("Updated profile name")
            }) { Text("Save", fontSize = 11.sp) }
            OutlinedButton(onClick = onLockScreen) {
                Icon(Icons.Rounded.Lock, null, tint = AuroraCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Lock", color = AuroraCyan, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun ControlToggleRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = AuroraNavyPanel,
        border = BorderStroke(0.75.dp, Color(0xFF23325C))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, color = Color.White, fontSize = 12.sp)
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(checkedThumbColor = AuroraNavyBg, checkedTrackColor = AuroraCyan)
            )
        }
    }
}

@Composable
private fun AuroraSecurityPluginsPanel(
    state: NvocUiState,
    storage: NvocStorage,
    onUpdateSettings: (DesktopSettings) -> Unit,
    onToast: (String) -> Unit
) {
    val disabledSet = remember(state.settings.auroraDisabledPlugins) {
        state.settings.auroraDisabledPlugins.split(",").filter { it.isNotBlank() }.toSet()
    }
    var restoreConfirm by remember { mutableStateOf(false) }

    if (restoreConfirm) {
        AlertDialog(
            onDismissRequest = { restoreConfirm = false },
            title = { Text("Restore Backup Snapshot?") },
            text = { Text("Restore Aurora settings & tasks from Downloads/aurora_backup.json?") },
            confirmButton = {
                TextButton(onClick = {
                    val obj = storage.importAuroraBackup()
                    restoreConfirm = false
                    if (obj != null) {
                        onUpdateSettings(
                            state.settings.copy(
                                auroraThemeVariant = obj.optString("auroraThemeVariant", state.settings.auroraThemeVariant),
                                auroraUserName = obj.optString("auroraUserName", state.settings.auroraUserName),
                                auroraBarTop = obj.optBoolean("auroraBarTop", state.settings.auroraBarTop),
                                auroraAutoHideBar = obj.optBoolean("auroraAutoHideBar", state.settings.auroraAutoHideBar),
                                auroraDisabledPlugins = obj.optString("auroraDisabledPlugins", state.settings.auroraDisabledPlugins)
                            )
                        )
                        onToast("Restored backup snapshot!")
                    } else {
                        onToast("No backup found at Downloads/aurora_backup.json")
                    }
                }) { Text("Restore", color = AuroraMint) }
            },
            dismissButton = { TextButton(onClick = { restoreConfirm = false }) { Text("Cancel") } }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Backup & Recovery
        Surface(shape = RoundedCornerShape(10.dp), color = AuroraNavyPanel, border = BorderStroke(1.dp, AuroraMint.copy(0.35f))) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Backup, null, tint = AuroraMint, modifier = Modifier.size(16.dp))
                    Text("Backup & Recovery (Real JSON File)", color = AuroraMint, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val file = storage.exportAuroraBackup(state.settings, state.installedApps)
                            onToast("Exported ${file.name} (${file.length()} B)")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AuroraMint, contentColor = AuroraNavyBg)
                    ) { Text("Export Backup JSON", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    OutlinedButton(onClick = { restoreConfirm = true }) {
                        Text("Restore JSON", color = AuroraCyan, fontSize = 11.sp)
                    }
                }
            }
        }

        // Boot Integrity & Permissions
        Surface(shape = RoundedCornerShape(10.dp), color = AuroraNavyPanel, border = BorderStroke(1.dp, AuroraCyan.copy(0.28f))) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Security & Permission Transparency", color = AuroraCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Android Permissions: INTERNET, ACCESS_NETWORK_STATE only. Zero broad storage permissions.", color = AuroraMint, fontSize = 10.sp)
                state.bootFiles.forEach { bf ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(bf.fileName, color = Color.White, fontSize = 10.sp)
                        Text(bf.sha256Short ?: bf.status.name, color = Color(0xFF94A3B8), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        // Plugin Manager
        Surface(shape = RoundedCornerShape(10.dp), color = AuroraNavyPanel, border = BorderStroke(1.dp, AuroraPurple.copy(0.32f))) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Extension, null, tint = AuroraPurple, modifier = Modifier.size(16.dp))
                    Text("Aurora Plugin Manager (${AURORA_PLUGINS.size - disabledSet.size}/${AURORA_PLUGINS.size} active)", color = AuroraPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                AURORA_PLUGINS.forEach { (id, title) ->
                    val enabled = id !in disabledSet
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(title, color = Color.White, fontSize = 11.sp)
                        Switch(
                            checked = enabled,
                            onCheckedChange = { turnOn ->
                                val next = disabledSet.toMutableSet()
                                if (turnOn) next.remove(id) else next.add(id)
                                onUpdateSettings(settingsWithPlugins(state.settings, next))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = AuroraNavyBg, checkedTrackColor = AuroraMint)
                        )
                    }
                }
            }
        }

        // Update Engine (Honest Version Card)
        Surface(shape = RoundedCornerShape(10.dp), color = AuroraNavyPanel, border = BorderStroke(1.dp, AuroraCyan.copy(0.22f))) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Update Engine — AURORA X v1.0 Ultimate", color = AuroraCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Channel: Embedded Android Build • Up to date locally.", color = Color(0xFF94A3B8), fontSize = 10.sp)
                Text("Includes: Deep Navy Glass Shell, 4 Workspaces, 60-App Directory, Writer/Spreadsheet/Tasks/Tools, Real Storage Engine & Backup JSON.", color = Color(0xFFE2E8F0), fontSize = 10.sp)
            }
        }
    }
}

private fun settingsWithPlugins(settings: DesktopSettings, disabled: Set<String>): DesktopSettings =
    settings.copy(auroraDisabledPlugins = disabled.joinToString(","))
