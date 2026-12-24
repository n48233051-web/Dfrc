package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BootFileItem
import com.example.model.BootFileStatus
import com.example.model.DriverPack
import com.example.model.NvocUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SingularityCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.VerifiedGreen

@Composable
fun SetupScreen(
    state: NvocUiState,
    onImportFile: (fileId: String, uri: Uri) -> Unit,
    onDownloadFile: (fileId: String) -> Unit,
    onDownloadDriver: (driverId: String) -> Unit,
    onDownloadAllDrivers: () -> Unit,
    onStartDesktop: (withoutFiles: Boolean) -> Unit,
    onReplayBoot: () -> Unit
) {
    var pendingFileId by remember { mutableStateOf<String?>(null) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val id = pendingFileId
        pendingFileId = null
        if (uri != null && id != null) {
            onImportFile(id, uri)
        }
    }

    val verifiedCount = state.bootFiles.count { it.status == BootFileStatus.VERIFIED }
    val totalFiles = state.bootFiles.size.coerceAtLeast(1)
    val installedDrivers = state.drivers.count { it.isInstalled }
    val primaryUyt = state.bootFiles.firstOrNull { it.isPrimary }
    val recommendedFiles = state.bootFiles.filterNot { it.isPrimary }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B1020), ObsidianVoid, Color(0xFF070A12))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top Bar with "Start Without Files" bypass option right at the top!
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianBase.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_nvoc_lion) else null
                        AsyncImage(
                            model = R.drawable.img_nvoc_lion,
                            contentDescription = "NVOC Emblem",
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, SolarGold, CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "NVOC Verified Boot Setup",
                                    color = TextPrimaryDark,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(SingularityCyan.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "NV.iso",
                                        color = SingularityCyan,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "Files verified: $verifiedCount/${state.bootFiles.size} • Drivers ready: $installedDrivers/${state.drivers.size}",
                                color = TextSecondaryDark,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onReplayBoot,
                            modifier = Modifier.testTag("setup_replay_boot_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Replay Black Hole Boot",
                                tint = TextSecondaryDark
                            )
                        }

                        OutlinedButton(
                            onClick = { onStartDesktop(true) },
                            border = BorderStroke(1.dp, SingularityCyan.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("setup_start_without_files_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = SingularityCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Start Without Files",
                                color = SingularityCyan,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Button(
                            onClick = { onStartDesktop(false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SolarGold,
                                contentColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("setup_boot_desktop_button")
                        ) {
                            Text(
                                text = "Boot NVOC",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Landscape Dual-Pane Body
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // LEFT PANE: Primary UYT.sh Import + Recommended System Files
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianBase.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier
                        .weight(1.28f)
                        .fillMaxHeight()
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Primary UYT.sh Import Hero Card
                        if (primaryUyt != null) {
                            item {
                                val isVerified = primaryUyt.status == BootFileStatus.VERIFIED
                                val borderColor by animateColorAsState(
                                    if (isVerified) VerifiedGreen else SolarGold.copy(alpha = 0.7f),
                                    label = "uyt_border"
                                )
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isVerified) VerifiedGreen.copy(alpha = 0.10f) else SolarGold.copy(alpha = 0.08f),
                                    border = BorderStroke(1.5.dp, borderColor),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (isVerified) VerifiedGreen.copy(alpha = 0.2f) else SolarGold.copy(alpha = 0.2f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = if (isVerified) Icons.Rounded.Verified else Icons.Rounded.Terminal,
                                                        contentDescription = null,
                                                        tint = if (isVerified) VerifiedGreen else SolarGold,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                                Spacer(Modifier.width(10.dp))
                                                Column {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = "Import UYT.sh",
                                                            color = TextPrimaryDark,
                                                            style = MaterialTheme.typography.titleMedium
                                                        )
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(
                                                            text = if (isVerified) "✓ VERIFIED" else "PRIMARY",
                                                            color = if (isVerified) VerifiedGreen else SolarGold,
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                    Text(
                                                        text = primaryUyt.statusNote ?: primaryUyt.roleDescription,
                                                        color = TextSecondaryDark,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (primaryUyt.sha256Short != null) {
                                                        Text(
                                                            text = "SHA-256: ${primaryUyt.sha256Short} • ${primaryUyt.importedName ?: primaryUyt.fileName}",
                                                            color = VerifiedGreen,
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontSize = 10.sp
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(Modifier.width(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TextButton(
                                                    onClick = { onDownloadFile(primaryUyt.id) },
                                                    enabled = primaryUyt.status != BootFileStatus.DOWNLOADING,
                                                    modifier = Modifier.testTag("download_uyt_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Link,
                                                        contentDescription = null,
                                                        tint = SingularityCyan,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Get", color = SingularityCyan, fontSize = 11.sp)
                                                }

                                                Button(
                                                    onClick = {
                                                        pendingFileId = primaryUyt.id
                                                        openDocLauncher.launch(arrayOf("*/*"))
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (isVerified) VerifiedGreen else SolarGold,
                                                        contentColor = ObsidianVoid
                                                    ),
                                                    modifier = Modifier
                                                        .height(40.dp)
                                                        .testTag("import_uyt_button")
                                                ) {
                                                    Icon(
                                                        imageVector = if (isVerified) Icons.Rounded.CheckCircle else Icons.Rounded.FolderOpen,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isVerified) "Re-verify" else "Open File",
                                                        style = MaterialTheme.typography.labelLarge
                                                    )
                                                }
                                            }
                                        }

                                        if (primaryUyt.status == BootFileStatus.DOWNLOADING || primaryUyt.status == BootFileStatus.VERIFYING) {
                                            Spacer(Modifier.height(8.dp))
                                            LinearProgressIndicator(
                                                progress = { primaryUyt.progress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(50)),
                                                color = SolarGold,
                                                trackColor = ObsidianCard
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = SingularityCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Recommended Import Files",
                                        color = TextPrimaryDark,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Text(
                                    text = "Auto SHA-256 verify",
                                    color = TextSecondaryDark,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        items(recommendedFiles, key = { it.id }) { item ->
                            BootFileRow(
                                item = item,
                                onImportClick = {
                                    pendingFileId = item.id
                                    openDocLauncher.launch(arrayOf("*/*"))
                                },
                                onDownloadClick = { onDownloadFile(item.id) }
                            )
                        }
                    }
                }

                // RIGHT PANE: Verification Summary + Drivers Download Center
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianBase.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier
                        .weight(0.92f)
                        .fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        // Verification Progress Summary Card
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(46.dp)) {
                                    val ratio = verifiedCount.toFloat() / totalFiles.toFloat()
                                    CircularProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier.fillMaxSize(),
                                        color = if (verifiedCount == totalFiles) VerifiedGreen else SingularityCyan,
                                        trackColor = ObsidianBorder,
                                        strokeWidth = 4.dp
                                    )
                                    Text(
                                        text = "${(ratio * 100).toInt()}%",
                                        color = TextPrimaryDark,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "System Integrity Status",
                                        color = TextPrimaryDark,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = if (verifiedCount == 0)
                                            "No files imported yet — import or skip to start."
                                        else
                                            "$verifiedCount of ${state.bootFiles.size} system images verified with tick.",
                                        color = TextSecondaryDark,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDownload,
                                    contentDescription = null,
                                    tint = SolarGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Drivers (Download)",
                                    color = TextPrimaryDark,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            TextButton(
                                onClick = onDownloadAllDrivers,
                                enabled = installedDrivers < state.drivers.size,
                                modifier = Modifier.testTag("download_all_drivers_button")
                            ) {
                                Text(
                                    text = if (installedDrivers == state.drivers.size) "All Ready ✓" else "Get All",
                                    color = if (installedDrivers == state.drivers.size) VerifiedGreen else SolarGold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.drivers, key = { it.id }) { drv ->
                                DriverDownloadRow(
                                    driver = drv,
                                    onDownload = { onDownloadDriver(drv.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Subtle toast banner at bottom center
        state.toastMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xEE111827),
                border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            ) {
                Text(
                    text = msg,
                    color = TextPrimaryDark,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun BootFileRow(
    item: BootFileItem,
    onImportClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    val isVerified = item.status == BootFileStatus.VERIFIED
    val isBusy = item.status == BootFileStatus.DOWNLOADING || item.status == BootFileStatus.VERIFYING

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isVerified) VerifiedGreen.copy(alpha = 0.08f) else ObsidianCard,
        border = BorderStroke(
            1.dp,
            if (isVerified) VerifiedGreen.copy(alpha = 0.65f) else ObsidianBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isVerified) Icons.Rounded.CheckCircle else Icons.Rounded.Description,
                    contentDescription = if (isVerified) "Verified" else "Missing file",
                    tint = if (isVerified) VerifiedGreen else TextSecondaryDark,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.fileName,
                            color = TextPrimaryDark,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = item.expectedSizeLabel,
                            color = TextSecondaryDark,
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = when {
                            isVerified && item.sha256Short != null -> "Verified • SHA ${item.sha256Short}"
                            !item.statusNote.isNullOrBlank() -> item.statusNote
                            else -> item.roleDescription
                        },
                        color = if (isVerified) VerifiedGreen else TextSecondaryDark,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Download link for missing file
                IconButton(
                    onClick = onDownloadClick,
                    enabled = !isBusy,
                    modifier = Modifier.testTag("download_file_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = "Download ${item.fileName}",
                        tint = if (isVerified) VerifiedGreen else SingularityCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }

                OutlinedButton(
                    onClick = onImportClick,
                    enabled = !isBusy,
                    border = BorderStroke(
                        1.dp,
                        if (isVerified) VerifiedGreen.copy(alpha = 0.7f) else SolarGold.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("import_file_${item.id}")
                ) {
                    Text(
                        text = if (isVerified) "Tick ✓" else "Import",
                        color = if (isVerified) VerifiedGreen else SolarGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (isBusy) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { item.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = SingularityCyan,
                    trackColor = ObsidianVoid
                )
            }
        }
    }
}

@Composable
private fun DriverDownloadRow(
    driver: DriverPack,
    onDownload: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (driver.isInstalled) VerifiedGreen.copy(alpha = 0.08f) else ObsidianCard,
        border = BorderStroke(
            1.dp,
            if (driver.isInstalled) VerifiedGreen.copy(alpha = 0.55f) else ObsidianBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (driver.isInstalled) Icons.Rounded.CheckCircle else Icons.Rounded.Memory,
                    contentDescription = null,
                    tint = if (driver.isInstalled) VerifiedGreen else SingularityCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${driver.name}  •  ${driver.version}",
                        color = TextPrimaryDark,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = driver.description,
                        color = TextSecondaryDark,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                if (driver.isInstalled) {
                    Text(
                        text = "READY",
                        color = VerifiedGreen,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Button(
                        onClick = onDownload,
                        enabled = !driver.isDownloading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SingularityCyan,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("download_driver_${driver.id}")
                    ) {
                        Text(
                            text = if (driver.isDownloading) "${(driver.progress * 100).toInt()}%" else "${driver.sizeMb} MB",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (driver.isDownloading || driver.isInstalled) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LinearProgressIndicator(
                        progress = { driver.progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (driver.isInstalled) VerifiedGreen else SolarGold,
                        trackColor = ObsidianVoid
                    )
                    if (driver.speedLabel.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = driver.speedLabel,
                            color = if (driver.isInstalled) VerifiedGreen else TextSecondaryDark,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}
