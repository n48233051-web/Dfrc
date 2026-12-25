package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AuroraNotificationItem
import com.example.model.BuiltInAppType
import com.example.model.DesktopWindow
import com.example.model.PcServerProfile
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.AuroraNavyBg
import com.example.ui.theme.AuroraNavyPanel
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.AuroraRose
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AuroraGlassTaskbar(
    windows: List<DesktopWindow>,
    activeWindowId: String?,
    activeWorkspace: Int,
    unreadCount: Int,
    dndEnabled: Boolean,
    use24Hour: Boolean,
    wifiConnected: Boolean,
    batteryPercent: Int,
    onToggleStart: () -> Unit,
    onOpenSearch: () -> Unit,
    onSetWorkspace: (Int) -> Unit,
    onOpenApp: (BuiltInAppType) -> Unit,
    onFocusWindow: (DesktopWindow) -> Unit,
    onToggleNotifications: () -> Unit,
    onCycleServer: () -> Unit,
    onToggleQuickPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var clockText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }
    LaunchedEffect(use24Hour) {
        val timeFmt = SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm a", Locale.US)
        val dateFmt = SimpleDateFormat("MMM d", Locale.US)
        while (true) {
            val now = Date()
            clockText = timeFmt.format(now)
            dateText = dateFmt.format(now)
            delay(15_000L)
        }
    }

    val pinned = remember {
        listOf(
            BuiltInAppType.AURORA_CORE,
            BuiltInAppType.AURORA_WRITER,
            BuiltInAppType.AURORA_SHEET,
            BuiltInAppType.AURORA_TASKS,
            BuiltInAppType.AURORA_TOOLS,
            BuiltInAppType.BROWSER,
            BuiltInAppType.FILES,
            BuiltInAppType.TERMINAL
        )
    }

    Surface(
        color = Color(0xD9050918),
        border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(AuroraCyan.copy(0.45f), AuroraPurple.copy(0.45f), AuroraMint.copy(0.35f)))),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("aurora_glass_taskbar")
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Aurora Start Button
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AuroraCyan.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.55f)),
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleStart() }
                    .testTag("aurora_start_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, "Aurora Start", tint = AuroraCyan, modifier = Modifier.size(16.dp))
                    Text("Aurora", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            // Search Pill
            IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("aurora_search_button")) {
                Icon(Icons.Rounded.Search, "Search", tint = Color(0xFFCBD5E1), modifier = Modifier.size(19.dp))
            }

            // Workspaces 1–4 pill switcher
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AuroraNavyPanel,
                border = BorderStroke(0.75.dp, AuroraPurple.copy(alpha = 0.35f))
            ) {
                Row(modifier = Modifier.padding(2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (ws in 0 until 4) {
                        val active = ws == activeWorkspace
                        Box(
                            modifier = Modifier
                                .size(width = 24.dp, height = 28.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (active) AuroraPurple.copy(alpha = 0.65f) else Color.Transparent)
                                .clickable { onSetWorkspace(ws) }
                                .testTag("aurora_workspace_${ws + 1}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${ws + 1}",
                                color = if (active) Color.White else Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Pinned + Running scrollable dock area
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                pinned.forEach { appType ->
                    val openWin = windows.firstOrNull { it.appType == appType }
                    val isFocused = openWin != null && openWin.id == activeWindowId && !openWin.isMinimized
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isFocused) AuroraCyan.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable {
                                if (openWin != null && openWin.isMinimized) onFocusWindow(openWin)
                                else onOpenApp(appType)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        NvocAppLogo(type = appType, size = 24.dp)
                        if (openWin != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 2.dp)
                                    .width(if (isFocused) 16.dp else 6.dp)
                                    .height(2.5.dp)
                                    .clip(CircleShape)
                                    .background(if (isFocused) AuroraCyan else AuroraMint)
                            )
                        }
                    }
                }
            }

            // Quick server switch pill
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = AuroraPurple.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.45f)),
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .clickable { onCycleServer() }
                    .testTag("aurora_server_cycle_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.SwapHoriz, null, tint = AuroraCyan, modifier = Modifier.size(13.dp))
                    Text("NVOC PC", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Notification Bell
            Box {
                IconButton(onClick = onToggleNotifications, modifier = Modifier.testTag("aurora_notifications_button")) {
                    Icon(
                        if (dndEnabled) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications,
                        "Notifications",
                        tint = if (dndEnabled) AuroraRose else AuroraCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (unreadCount > 0 && !dndEnabled) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 8.dp)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(AuroraRose),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(unreadCount.coerceAtMost(9).toString(), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Tray & Clock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleQuickPanel() }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.Wifi, "Network", tint = if (wifiConnected) AuroraMint else AuroraRose, modifier = Modifier.size(14.dp))
                Icon(Icons.Rounded.BatteryFull, "Battery", tint = AuroraMint, modifier = Modifier.size(14.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(clockText, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, lineHeight = 11.sp)
                    Text("$dateText • $batteryPercent%", color = Color(0xFF94A3B8), fontSize = 8.sp, lineHeight = 9.sp)
                }
            }
        }
    }
}

@Composable
fun AuroraNotificationCenter(
    visible: Boolean,
    notifications: List<AuroraNotificationItem>,
    dndEnabled: Boolean,
    onToggleDnd: () -> Unit,
    onDismiss: (String) -> Unit,
    onClearAll: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AuroraNavyPanel.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.4f)),
            shadowElevation = 20.dp,
            modifier = Modifier
                .width(300.dp)
                .fillMaxHeight()
                .padding(8.dp)
                .testTag("aurora_notification_center")
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Notifications", color = AuroraCyan, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Row {
                        IconButton(onClick = onToggleDnd) {
                            Icon(if (dndEnabled) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications, "DND", tint = if (dndEnabled) AuroraRose else AuroraMint, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onClose) {
                            Icon(Icons.Rounded.Close, "Close", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (notifications.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("All caught up", color = Color(0xFF94A3B8), fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(notifications, key = { it.id }) { n ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AuroraNavyBg,
                                border = BorderStroke(1.dp, if (n.isPriority) AuroraCyan.copy(0.45f) else Color(0xFF23325C))
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.Top) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("${n.source} • ${n.timestampLabel}", color = AuroraMint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        Text(n.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(n.body, color = Color(0xFFCBD5E1), fontSize = 10.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { onDismiss(n.id) }) {
                                        Icon(Icons.Rounded.Close, "Dismiss", tint = Color(0xFF94A3B8), modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                    OutlinedButton(onClick = onClearAll, modifier = Modifier.fillMaxWidth()) {
                        Text("Clear All", color = AuroraRose, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AuroraLockScreenOverlay(
    visible: Boolean,
    userName: String,
    use24Hour: Boolean,
    onUnlock: () -> Unit,
    onSwitchServer: (PcServerProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var clock by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    LaunchedEffect(visible, use24Hour) {
        if (!visible) return@LaunchedEffect
        val tf = SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm a", Locale.US)
        val df = SimpleDateFormat("EEEE, MMMM d", Locale.US)
        while (true) {
            val now = Date()
            clock = tf.format(now)
            date = df.format(now)
            delay(10_000L)
        }
    }

    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xEE040714), Color(0xEE0D0726), Color(0xEE030A1C)))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(clock, color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.SansSerif)
                Text(date, color = AuroraCyan, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = CircleShape,
                    color = AuroraPurple.copy(0.28f),
                    border = BorderStroke(1.5.dp, AuroraCyan.copy(0.65f)),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Lock, null, tint = AuroraCyan, modifier = Modifier.size(28.dp))
                    }
                }
                Text(userName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("AURORA X Local Session Lock (no password required)", color = Color(0xFF94A3B8), fontSize = 10.sp)
                Button(
                    onClick = onUnlock,
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = AuroraNavyBg),
                    modifier = Modifier.height(48.dp).testTag("aurora_unlock_button")
                ) {
                    Text("Unlock Desktop", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onUnlock(); onSwitchServer(PcServerProfile.NVOC) }) {
                        Text("Safe Boot → NVOC", color = AuroraMint, fontSize = 10.sp)
                    }
                    OutlinedButton(onClick = { onUnlock(); onSwitchServer(PcServerProfile.XTRO_HYPER) }) {
                        Text("Switch → Xtro Hyper", color = AuroraPurple, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
