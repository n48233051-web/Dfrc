package com.example.ui.apps

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.InspectedPackage
import com.example.data.NvocBinaryInspector
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SingularityCyan
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

@Composable
fun NvocPackageInspectorApp(
    filePath: String?,
    onOpenBrowserSearch: (String) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    var info by remember(filePath) { mutableStateOf<InspectedPackage?>(null) }

    LaunchedEffect(filePath) {
        if (filePath.isNullOrBlank()) return@LaunchedEffect
        val file = File(filePath)
        if (!file.exists()) return@LaunchedEffect
        info = withContext(Dispatchers.IO) {
            val lower = file.name.lowercase(Locale.US)
            when {
                lower.endsWith(".exe") -> NvocBinaryInspector.inspectExe(file)
                lower.endsWith(".msi") -> NvocBinaryInspector.inspectMsi(file)
                else -> NvocBinaryInspector.inspectApk(context, file)
            }
        }
    }

    if (filePath.isNullOrBlank() || !File(filePath).exists()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Package file not found in NVOC storage.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        return
    }

    val current = info
    if (current == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Inspecting binary header & SHA-256...", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = SingularityCyan)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (current) {
            is InspectedPackage.ApkInfo -> {
                val badgeColor = Color(0xFF3DDC84)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = badgeColor.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(badgeColor.copy(0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Android, null, tint = badgeColor, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(current.appLabel ?: current.fileName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(current.packageName ?: "Android APK Archive", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = badgeColor)
                            Text(
                                "${formatBytes(current.fileSizeBytes)} • ${current.entryCount} archive entries",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.VerifiedUser, null, tint = VerifiedGreen, modifier = Modifier.size(20.dp))
                    }
                }

                MetaRow("Version", "${current.versionName ?: "N/A"} (code ${current.versionCode ?: "-"})")
                MetaRow("SDK Targets", "minSdk ${current.minSdk ?: "-"} • targetSdk ${current.targetSdk ?: "-"}")
                MetaRow("SHA-256 Digest", current.sha256Short)
                MetaRow("Device Status", if (current.isInstalledOnDevice) "Already installed — ready to launch!" else "Saved in NVOC Packages (not yet installed on Android)")

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarningAmber.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Info, null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "For Android security & Play Policy compliance, NVOC never runs external APK code inside itself. If this app is already installed on your phone, tap Launch Installed App. Otherwise share/open the file with your device Files app to install it via Android.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (current.isInstalledOnDevice && current.packageName != null) {
                        Button(
                            onClick = {
                                val launch = context.packageManager.getLaunchIntentForPackage(current.packageName)
                                if (launch != null) {
                                    context.startActivity(launch)
                                } else {
                                    onToast("App launch intent unavailable")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = ObsidianVoid),
                            modifier = Modifier.testTag("apk_launch_installed_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Launch Installed App", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    File(current.filePath)
                                )
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/vnd.android.package-archive"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(send, "Open APK in System App"))
                            }.onFailure {
                                onToast("Could not share APK: ${it.message ?: "unknown error"}")
                            }
                        },
                        modifier = Modifier.testTag("apk_share_button")
                    ) {
                        Icon(Icons.Rounded.Share, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open / Share APK", fontSize = 11.sp)
                    }
                }
            }

            is InspectedPackage.ExeInfo -> {
                val badgeColor = Color(0xFF38BDF8)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = badgeColor.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(badgeColor.copy(0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.DesktopWindows, null, tint = badgeColor, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(current.fileName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (current.isValidPe) "Valid Windows PE/MZ Executable" else "Unrecognized EXE Header",
                                fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = badgeColor
                            )
                            Text(formatBytes(current.fileSizeBytes), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                MetaRow("CPU Architecture", current.architecture)
                MetaRow("Windows Subsystem", current.subsystem)
                MetaRow("PE Sections", "${current.sectionCount}")
                MetaRow("Compiled Timestamp", current.compiledAt)
                MetaRow("SHA-256 Digest", current.sha256Short)

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarningAmber.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Info, null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Windows .exe binaries target the Windows NT kernel (${current.architecture}) and cannot execute natively on Android ARM devices. NVOC safely inspected the PE header without running untrusted binary code. You can find a web-app equivalent right inside NV Browser.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val clean = current.fileName.substringBeforeLast('.')
                            onOpenBrowserSearch("https://www.google.com/search?q=${clean.replace(" ", "+")}+web+app+online")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SingularityCyan, contentColor = ObsidianVoid)
                    ) {
                        Icon(Icons.Rounded.Search, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Find Web Version", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    File(current.filePath)
                                )
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/octet-stream"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(send, "Share EXE File"))
                            }.onFailure {
                                onToast("Could not share file")
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share File", fontSize = 11.sp)
                    }
                }
            }

            is InspectedPackage.MsiInfo -> {
                val badgeColor = Color(0xFFE95420)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = badgeColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(badgeColor.copy(0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.DesktopWindows, null, tint = badgeColor, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(current.fileName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (current.isValidOleCfbf) "Valid Windows Installer (.msi OLE/CFBF)" else "Unrecognized MSI Header",
                                fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = badgeColor
                            )
                            Text(formatBytes(current.fileSizeBytes), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                MetaRow("Container Format", current.formatVersion)
                MetaRow("Sector / Mini-Sector", "${current.sectorSizeBytes} B / ${current.miniSectorSizeBytes} B")
                MetaRow("FAT Sectors", "${current.fatSectorCount}")
                MetaRow("Directory Sectors", "${current.dirSectorCount}")
                MetaRow("First Directory", current.firstDirSector)
                MetaRow("SHA-256 Digest", current.sha256Short)

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarningAmber.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Info, null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Windows Installer (.msi) packages use OLE Compound File Binary Format and require Windows Installer (msiexec.exe) on a Windows host. NVOC & Xtro Hyper safely inspected its binary header & SHA-256 without executing untrusted native code.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val clean = current.fileName.substringBeforeLast('.')
                            onOpenBrowserSearch("https://www.google.com/search?q=${clean.replace(" ", "+")}+web+or+linux+alternative")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = badgeColor, contentColor = Color.White)
                    ) {
                        Icon(Icons.Rounded.Search, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Find Web / Linux App", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    File(current.filePath)
                                )
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/octet-stream"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(send, "Share MSI File"))
                            }.onFailure {
                                onToast("Could not share file")
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share File", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(12.dp))
            Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> "%.2f MB".format(Locale.US, bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> "%.1f KB".format(Locale.US, bytes / 1024.0)
    else -> "$bytes B"
}
