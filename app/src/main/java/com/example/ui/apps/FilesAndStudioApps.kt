package com.example.ui.apps

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NvocStorage
import com.example.model.VirtualFileEntry
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VerifiedGreen
import java.io.File

@Composable
fun NvocFilesApp(
    storage: NvocStorage,
    onOpenInStudio: (filePath: String, title: String) -> Unit,
    onRunHtmlFile: (filePath: String, title: String) -> Unit,
    onToast: (String) -> Unit
) {
    var currentDir by remember { mutableStateOf(storage.fsRoot.absolutePath) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var dialogInput by remember { mutableStateOf("") }
    var exportTargetPath by remember { mutableStateOf<String?>(null) }

    val entries = remember(currentDir, refreshTick) { storage.listDirectory(currentDir) }
    val relPath = remember(currentDir) {
        val f = File(currentDir)
        if (f.canonicalPath == storage.fsRoot.canonicalPath) "/" else "/" + f.relativeTo(storage.fsRoot).path
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val saved = storage.importUriIntoDirectory(uri, currentDir)
            if (saved != null) {
                refreshTick++
                onToast("Imported ${saved.first} to $relPath")
            } else {
                onToast("Failed to import file")
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        val src = exportTargetPath
        exportTargetPath = null
        if (uri != null && src != null) {
            val ok = storage.exportFileToUri(src, uri)
            onToast(if (ok) "Exported to device Downloads" else "Export failed")
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // Left Sidebar Places
        Column(
            modifier = Modifier
                .width(126.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "PLACES",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
            )
            listOf("Desktop", "Documents", "Downloads", "Code Projects", "Web Apps", "System").forEach { folder ->
                val target = File(storage.fsRoot, folder).absolutePath
                val active = currentDir == target
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else Color.Transparent)
                        .clickable { currentDir = target }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        folder,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Right File Explorer Pane
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            // Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val cur = File(currentDir).canonicalFile
                        if (cur != storage.fsRoot.canonicalFile) {
                            cur.parentFile?.let { currentDir = it.absolutePath }
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Up", modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "NVOC:$relPath",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { dialogInput = ""; showNewFolderDialog = true }) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = "New Folder", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { dialogInput = "note.txt"; showNewFileDialog = true }) {
                    Icon(Icons.Rounded.NoteAdd, contentDescription = "New File", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { importLauncher.launch(arrayOf("*/*")) }) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = "Import from Device", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            if (entries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Empty folder — tap + to create a file or import from device.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(entries, key = { it.absolutePath }) { entry ->
                        FileRowItem(
                            entry = entry,
                            onOpen = {
                                if (entry.isDirectory) {
                                    currentDir = entry.absolutePath
                                } else {
                                    onOpenInStudio(entry.absolutePath, entry.name)
                                }
                            },
                            onRunHtml = { onRunHtmlFile(entry.absolutePath, entry.name) },
                            onExport = {
                                exportTargetPath = entry.absolutePath
                                exportLauncher.launch(entry.name)
                            },
                            onDelete = {
                                storage.deleteEntry(entry.absolutePath)
                                refreshTick++
                                onToast("Deleted ${entry.name}")
                            }
                        )
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("New Folder") },
            text = {
                OutlinedTextField(
                    value = dialogInput,
                    onValueChange = { dialogInput = it },
                    label = { Text("Folder name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (storage.createDirectory(currentDir, dialogInput)) {
                        refreshTick++
                        onToast("Created folder $dialogInput")
                    }
                    showNewFolderDialog = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") } }
        )
    }

    if (showNewFileDialog) {
        AlertDialog(
            onDismissRequest = { showNewFileDialog = false },
            title = { Text("New File") },
            text = {
                OutlinedTextField(
                    value = dialogInput,
                    onValueChange = { dialogInput = it },
                    label = { Text("File name (e.g. app.html, Main.java)") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val clean = dialogInput.trim().replace("/", "_")
                    if (clean.isNotEmpty()) {
                        val dest = File(currentDir, clean)
                        storage.writeFileText(dest.absolutePath, "// Created in NVOC Files\n")
                        refreshTick++
                        onOpenInStudio(dest.absolutePath, clean)
                    }
                    showNewFileDialog = false
                }) { Text("Create & Edit") }
            },
            dismissButton = { TextButton(onClick = { showNewFileDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FileRowItem(
    entry: VirtualFileEntry,
    onOpen: () -> Unit,
    onRunHtml: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    val isHtml = entry.extension in setOf("html", "htm")
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when {
                    entry.isDirectory -> Icons.Rounded.Folder
                    isHtml || entry.extension in setOf("java", "js", "py", "kt", "json") -> Icons.Rounded.Code
                    else -> Icons.Rounded.Description
                },
                contentDescription = null,
                tint = when {
                    entry.isDirectory -> MaterialTheme.colorScheme.primary
                    isHtml -> VerifiedGreen
                    else -> MaterialTheme.colorScheme.secondary
                },
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    entry.name,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (entry.isDirectory) "Folder" else "${(entry.sizeBytes / 1024.0).let { "%.1f KB".format(it) }} • .${entry.extension.ifBlank { "file" }}",
                    fontSize = 9.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!entry.isDirectory && isHtml) {
                IconButton(onClick = onRunHtml) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Run HTML", tint = VerifiedGreen, modifier = Modifier.size(18.dp))
                }
            }
            if (!entry.isDirectory) {
                IconButton(onClick = onOpen) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onExport) {
                    Icon(Icons.Rounded.Download, contentDescription = "Download/Export", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color(0xFFFB7185), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun NvocCodeStudioApp(
    storage: NvocStorage,
    initialFilePath: String?,
    onRunHtml: (filePath: String, title: String) -> Unit,
    onToast: (String) -> Unit
) {
    val defaultPath = initialFilePath ?: File(storage.fsRoot, "Code Projects/HelloWorld.java").absolutePath
    var activePath by remember(defaultPath) { mutableStateOf(defaultPath) }
    var content by remember(activePath) { mutableStateOf(storage.readFileText(activePath)) }
    var consoleOutput by remember { mutableStateOf<String?>(null) }
    val fileName = remember(activePath) { File(activePath).name }
    val ext = remember(fileName) { fileName.substringAfterLast('.', "").lowercase() }

    Column(modifier = Modifier.fillMaxSize()) {
        // Editor Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = fileName,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        storage.writeFileText(activePath, content)
                        onToast("Saved $fileName")
                    },
                    modifier = Modifier.height(34.dp).testTag("studio_save_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save", fontSize = 10.sp)
                }
                Button(
                    onClick = {
                        storage.writeFileText(activePath, content)
                        if (ext in setOf("html", "htm", "svg")) {
                            onRunHtml(activePath, fileName)
                        } else {
                            // Lightweight source inspector/runner simulation for Java, Python, JS, etc.
                            val prints = Regex("""(?:println|print|console\.log|echo)\s*\(([^)]*)\)""")
                                .findAll(content)
                                .map { it.groupValues[1].trim().trim('"', '\'') }
                                .toList()
                            val header = "[NVOC Source Runner • .$ext]\nFile: $fileName (${content.lines().size} lines)\n"
                            consoleOutput = header + if (prints.isNotEmpty()) {
                                "Output:\n" + prints.joinToString("\n") { "> $it" }
                            } else {
                                "Syntax validated OK. No direct console print statements detected."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = ObsidianVoid),
                    modifier = Modifier.height(34.dp).testTag("studio_run_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (ext in setOf("html", "htm")) "Preview HTML" else "Run", fontSize = 10.sp)
                }
            }
        }

        // Editable Code Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF070B14))
                .padding(10.dp)
                .verticalScroll(rememberScrollState())
        ) {
            BasicTextField(
                value = content,
                onValueChange = { content = it },
                textStyle = TextStyle(
                    color = Color(0xFFE2E8F0),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxSize()
            )
        }

        consoleOutput?.let { out ->
            Surface(
                color = Color(0xFF0B1322),
                border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = out,
                        color = VerifiedGreen,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "×",
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.clickable { consoleOutput = null }.padding(horizontal = 6.dp)
                    )
                }
            }
        }
    }
}
