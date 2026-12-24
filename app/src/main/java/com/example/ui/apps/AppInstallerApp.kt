package com.example.ui.apps

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.InstalledApp
import com.example.ui.theme.BlockedRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VerifiedGreen

@Composable
fun NvocAppInstallerApp(
    installedApps: List<InstalledApp>,
    onInstallFromUri: (Uri) -> Unit,
    onInstallWebsite: (name: String, url: String) -> Unit,
    onInstallCodeApp: (name: String, ext: String, code: String) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onUninstallApp: (String) -> Unit
) {
    var modeTab by remember { mutableIntStateOf(0) } // 0 = File, 1 = Website, 2 = Code
    var webName by remember { mutableStateOf("") }
    var webUrl by remember { mutableStateOf("https://") }
    var codeName by remember { mutableStateOf("MyWebApp") }
    var codeExt by remember { mutableStateOf("html") }
    var codeBody by remember {
        mutableStateOf("<!DOCTYPE html><html><body style='background:#080b14;color:#f5b942;font-family:sans-serif;text-align:center;padding:40px'><h1>Hello from NVOC!</h1><p>Installed via NV App Installer</p></body></html>")
    }

    val pickPackageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onInstallFromUri(uri)
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // Left Installer Panel
        Column(
            modifier = Modifier
                .weight(1.15f)
                .fillMaxHeight()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Supported / Blocked Policy Banner
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "Allowed: HTML, Web App, Website, Java, Code, .apk (Inspect/Launch), .exe (PE Inspect)",
                            color = VerifiedGreen,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Block, contentDescription = null, tint = BlockedRed, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "Blocked: .zip  .xapk  .ipa  .xipa",
                            color = BlockedRed,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Mode Chips
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Import File", "Website / URL", "Write Code").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = modeTab == idx,
                        onClick = { modeTab = idx },
                        label = { Text(label, fontSize = 10.sp) }
                    )
                }
            }

            when (modeTab) {
                0 -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.UploadFile,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("Select APK, EXE, HTML, Java, or Source File", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Safely inspects .apk (launches if already installed) & .exe PE headers, and runs HTML/Web apps. Blocks .zip/.xapk/.ipa/.xipa.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { pickPackageLauncher.launch(arrayOf("*/*")) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = ObsidianVoid
                                ),
                                modifier = Modifier.testTag("installer_pick_file_button")
                            ) {
                                Text("Choose App File", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                1 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = webName,
                            onValueChange = { webName = it },
                            label = { Text("App Name (e.g. Wikipedia)", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("installer_web_name")
                        )
                        OutlinedTextField(
                            value = webUrl,
                            onValueChange = { webUrl = it },
                            label = { Text("Website or Web App URL", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("installer_web_url")
                        )
                        Button(
                            onClick = { onInstallWebsite(webName, webUrl) },
                            modifier = Modifier.align(Alignment.End).testTag("installer_install_web_button")
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Install Website App")
                        }
                    }
                }
                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = codeName,
                                onValueChange = { codeName = it },
                                label = { Text("Name", fontSize = 10.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = codeExt,
                                onValueChange = { codeExt = it },
                                label = { Text("Ext (html/java/py)", fontSize = 10.sp) },
                                singleLine = true,
                                modifier = Modifier.width(120.dp)
                            )
                        }
                        OutlinedTextField(
                            value = codeBody,
                            onValueChange = { codeBody = it },
                            label = { Text("Source Code", fontSize = 10.sp) },
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                        Button(
                            onClick = { onInstallCodeApp(codeName, codeExt, codeBody) },
                            modifier = Modifier.align(Alignment.End).testTag("installer_install_code_button")
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Install Source App")
                        }
                    }
                }
            }
        }

        // Right Installed Apps List
        Column(
            modifier = Modifier
                .weight(0.85f)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                .padding(10.dp)
        ) {
            Text(
                "Installed Apps (${installedApps.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(installedApps, key = { it.id }) { app ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color(app.accentColorHex).copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(app.accentColorHex).copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    app.extension.take(2).uppercase(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(app.accentColorHex)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.name, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(app.kind.label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onLaunchApp(app) }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Launch", tint = VerifiedGreen, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onUninstallApp(app.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Uninstall", tint = BlockedRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
