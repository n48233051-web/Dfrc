package com.example.ui.apps

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TableChart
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NvocStorage
import com.example.model.AuroraTaskItem
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.AuroraNavyBg
import com.example.ui.theme.AuroraNavyPanel
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.AuroraRose
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.UUID

// ─────────────────────────────────────────────────────────────────────────────
// 1. AURORA WRITER (Persistent Markdown / Rich Document Studio)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun AuroraWriterApp(
    storage: NvocStorage,
    onToast: (String) -> Unit
) {
    var fileName by remember { mutableStateOf("aurora_doc.md") }
    var docText by remember {
        mutableStateOf(
            storage.readFileText("Documents/aurora_doc.md").ifBlank {
                "# AURORA X Document\n\nWrite notes, specifications, or markdown drafts here.\nSave stores directly into Documents/ inside your NVOC storage."
            }
        )
    }
    var docFiles by remember { mutableStateOf<List<String>>(emptyList()) }

    fun refreshDocs() {
        docFiles = storage.listDirectory("Documents")
            .filter { !it.isDirectory && (it.extension in setOf("md", "txt", "json", "csv", "log")) }
            .map { it.name }
    }

    LaunchedEffect(Unit) { refreshDocs() }

    val words = remember(docText) {
        docText.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }
    val chars = docText.length
    val readMin = ((words / 200f).coerceAtLeast(if (words > 0) 0.5f else 0f))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuroraNavyBg)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header toolbar
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = AuroraNavyPanel,
            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.28f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Description, null, tint = AuroraCyan, modifier = Modifier.size(18.dp))
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it.replace("/", "_") },
                    singleLine = true,
                    placeholder = { Text("filename.md", fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuroraCyan,
                        unfocusedBorderColor = AuroraPurple.copy(alpha = 0.35f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.weight(1f).testTag("aurora_writer_filename")
                )
                Button(
                    onClick = {
                        val clean = fileName.trim().ifBlank { "aurora_doc.md" }
                        val ok = storage.writeFileText("Documents/$clean", docText)
                        refreshDocs()
                        onToast(if (ok) "Saved Documents/$clean" else "Could not save document")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = AuroraNavyBg),
                    modifier = Modifier.testTag("aurora_writer_save")
                ) {
                    Icon(Icons.Rounded.Save, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Templates + saved docs strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = false,
                onClick = {
                    docText = "# Project Spec\n\n## Goals\n- Define scope\n- Build cleanly\n\n## Milestones\n1. Architecture\n2. Prototype\n3. Polish"
                    onToast("Loaded Spec template")
                },
                label = { Text("Spec Template", fontSize = 10.sp) }
            )
            FilterChip(
                selected = false,
                onClick = {
                    docText = "# Meeting Notes\nDate: Today\n\n## Attendees\n- Team\n\n## Action Items\n- [ ] Follow up"
                    onToast("Loaded Meeting template")
                },
                label = { Text("Meeting", fontSize = 10.sp) }
            )
            docFiles.take(8).forEach { name ->
                FilterChip(
                    selected = fileName == name,
                    onClick = {
                        fileName = name
                        docText = storage.readFileText("Documents/$name")
                        onToast("Opened $name")
                    },
                    label = { Text(name, fontSize = 10.sp, maxLines = 1) }
                )
            }
        }

        // Main Editor
        OutlinedTextField(
            value = docText,
            onValueChange = { docText = it },
            placeholder = { Text("Start writing in Aurora Writer…", color = Color(0xFF94A3B8)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AuroraCyan.copy(alpha = 0.7f),
                unfocusedBorderColor = AuroraPurple.copy(alpha = 0.30f),
                focusedContainerColor = Color(0xFF070C1E),
                unfocusedContainerColor = Color(0xFF070C1E),
                focusedTextColor = Color(0xFFF1F5F9),
                unfocusedTextColor = Color(0xFFF1F5F9)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("aurora_writer_editor")
        )

        // Status bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "$words words • $chars chars • ${String.format(Locale.US, "%.1f", readMin)} min read",
                color = AuroraMint,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                "Documents/${fileName.ifBlank { "aurora_doc.md" }}",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. AURORA SPREADSHEET (Interactive 8x5 Grid + Live Formulas + CSV Export)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun AuroraSpreadsheetApp(
    storage: NvocStorage,
    onToast: (String) -> Unit
) {
    val rows = 8
    val cols = 5
    val colHeaders = listOf("A", "B", "C", "D", "E")
    val cells = remember {
        mutableStateListOf<String>().apply {
            val defaults = listOf(
                "Item", "Qty", "Unit", "Score", "Note",
                "CPU Nodes", "4", "120", "96", "Active",
                "GPU Shaders", "2", "340", "92", "Warm",
                "RAM Modules", "8", "65", "98", "OK",
                "NVMe Disk", "1", "210", "95", "Fast",
                "", "", "", "", "",
                "", "", "", "", "",
                "", "", "", "", ""
            )
            addAll(defaults)
        }
    }
    var selectedIdx by remember { mutableIntStateOf(6) }

    val numericValues = remember(cells.toList()) {
        cells.mapNotNull { it.trim().toDoubleOrNull() }
    }
    val sum = numericValues.sum()
    val avg = if (numericValues.isNotEmpty()) sum / numericValues.size else 0.0
    val min = numericValues.minOrNull() ?: 0.0
    val max = numericValues.maxOrNull() ?: 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuroraNavyBg)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Formula & Action Bar
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = AuroraNavyPanel,
            border = BorderStroke(1.dp, AuroraMint.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.TableChart, null, tint = AuroraMint, modifier = Modifier.size(18.dp))
                val rSel = selectedIdx / cols
                val cSel = selectedIdx % cols
                Text(
                    "${colHeaders[cSel]}${rSel + 1}",
                    color = AuroraCyan,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = cells[selectedIdx],
                    onValueChange = { cells[selectedIdx] = it },
                    singleLine = true,
                    placeholder = { Text("Enter value or number", fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuroraMint,
                        unfocusedBorderColor = AuroraCyan.copy(alpha = 0.3f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.weight(1f).testTag("aurora_sheet_cell_input")
                )
                Button(
                    onClick = {
                        val csv = buildString {
                            for (r in 0 until rows) {
                                append((0 until cols).joinToString(",") { c ->
                                    val v = cells[r * cols + c].replace("\"", "\"\"")
                                    if (v.contains(",")) "\"$v\"" else v
                                })
                                append("\n")
                            }
                        }
                        val ok = storage.writeFileText("Documents/sheet_export.csv", csv)
                        onToast(if (ok) "Exported Documents/sheet_export.csv" else "Export failed")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraMint, contentColor = AuroraNavyBg),
                    modifier = Modifier.testTag("aurora_sheet_export")
                ) {
                    Icon(Icons.Rounded.Download, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("CSV", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // Live Formula Summary Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "SUM" to String.format(Locale.US, "%.2f", sum),
                "AVG" to String.format(Locale.US, "%.2f", avg),
                "MIN" to String.format(Locale.US, "%.2f", min),
                "MAX" to String.format(Locale.US, "%.2f", max),
                "COUNT" to numericValues.size.toString()
            ).forEach { (label, value) ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AuroraNavyPanel,
                    border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = AuroraPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(value, color = AuroraCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Interactive Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(modifier = Modifier.width(34.dp).height(26.dp), contentAlignment = Alignment.Center) {
                    Text("#", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                colHeaders.forEach { h ->
                    Surface(
                        color = Color(0xFF111B3A),
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier.weight(1f).height(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(h, color = AuroraCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Surface(
                        color = Color(0xFF111B3A),
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier.width(34.dp).height(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("${r + 1}", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        val isSel = idx == selectedIdx
                        Surface(
                            color = if (isSel) AuroraCyan.copy(alpha = 0.20f) else if (r == 0) Color(0xFF0E1734) else AuroraNavyPanel,
                            border = BorderStroke(
                                if (isSel) 1.5.dp else 0.75.dp,
                                if (isSel) AuroraCyan else Color(0xFF23325C)
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clickable { selectedIdx = idx }
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Text(
                                    text = cells[idx],
                                    color = if (r == 0) AuroraMint else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = if (r == 0) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 3. AURORA TASKS & PLANNER (Persistent Checklist + Priorities + Filters)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun AuroraTasksApp(
    storage: NvocStorage,
    onToast: (String) -> Unit
) {
    val tasks = remember { mutableStateListOf<AuroraTaskItem>().apply { addAll(storage.loadAuroraTasks()) } }
    var newTitle by remember { mutableStateOf("") }
    var newPriority by remember { mutableStateOf("Normal") }
    var filter by remember { mutableStateOf("All") }

    fun persist() = storage.saveAuroraTasks(tasks.toList())

    val filtered = remember(tasks.toList(), filter) {
        when (filter) {
            "Active" -> tasks.filter { !it.done }
            "Done" -> tasks.filter { it.done }
            "High" -> tasks.filter { it.priority == "High" }
            else -> tasks.toList()
        }
    }
    val doneCount = tasks.count { it.done }
    val progress = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuroraNavyBg)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Add task bar
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = AuroraNavyPanel,
            border = BorderStroke(1.dp, AuroraPurple.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    singleLine = true,
                    placeholder = { Text("Add a new task or milestone…", fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuroraCyan,
                        unfocusedBorderColor = AuroraPurple.copy(alpha = 0.35f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.weight(1f).testTag("aurora_tasks_input")
                )
                OutlinedButton(
                    onClick = {
                        newPriority = when (newPriority) {
                            "Low" -> "Normal"
                            "Normal" -> "High"
                            else -> "Low"
                        }
                    }
                ) {
                    Text(
                        newPriority,
                        color = when (newPriority) {
                            "High" -> AuroraRose
                            "Low" -> AuroraMint
                            else -> AuroraCyan
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = {
                        val t = newTitle.trim()
                        if (t.isNotEmpty()) {
                            tasks.add(0, AuroraTaskItem(UUID.randomUUID().toString(), t, newPriority, false))
                            newTitle = ""
                            persist()
                            onToast("Task added")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraPurple, contentColor = Color.White),
                    modifier = Modifier.testTag("aurora_tasks_add")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Text("Add", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Progress + Filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Active", "High", "Done").forEach { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f, fontSize = 10.sp) }
                )
            }
            Spacer(Modifier.weight(1f))
            Text("$doneCount / ${tasks.size} done", color = AuroraMint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        LinearProgressIndicator(
            progress = { progress },
            color = AuroraMint,
            trackColor = Color(0xFF1A2547),
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
        )

        // List
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AuroraNavyPanel,
                    border = BorderStroke(
                        1.dp,
                        if (item.done) AuroraMint.copy(alpha = 0.25f) else Color(0xFF26345D)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            val idx = tasks.indexOfFirst { it.id == item.id }
                            if (idx >= 0) {
                                tasks[idx] = tasks[idx].copy(done = !tasks[idx].done)
                                persist()
                            }
                        }) {
                            Icon(
                                if (item.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Toggle Task",
                                tint = if (item.done) AuroraMint else AuroraCyan
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.title,
                                color = if (item.done) Color(0xFF64748B) else Color.White,
                                fontSize = 12.sp,
                                textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Priority: ${item.priority}",
                                color = when (item.priority) {
                                    "High" -> AuroraRose
                                    "Low" -> AuroraMint
                                    else -> AuroraCyan
                                },
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = {
                            tasks.removeAll { it.id == item.id }
                            persist()
                        }) {
                            Icon(Icons.Rounded.Delete, "Delete Task", tint = AuroraRose.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 4. AURORA TOOLS (Unit Converter, Hash/Password/QR, Doc Reader, Clipboard)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun AuroraToolsApp(
    storage: NvocStorage,
    onToast: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Units", "Hash & Pass", "Doc Reader", "Clipboard")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuroraNavyBg)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when (tab) {
                0 -> AuroraUnitConverterPanel()
                1 -> AuroraCryptoPasswordPanel(onToast)
                2 -> AuroraDocReaderPanel(storage)
                3 -> AuroraClipboardPanel(onToast)
            }
        }
    }
}

@Composable
private fun AuroraUnitConverterPanel() {
    var category by remember { mutableStateOf("Length") }
    var inputText by remember { mutableStateOf("10") }
    val value = inputText.toDoubleOrNull() ?: 0.0

    val results = remember(category, value) {
        when (category) {
            "Length" -> listOf(
                "Meters" to String.format(Locale.US, "%.4f m", value),
                "Kilometers" to String.format(Locale.US, "%.5f km", value / 1000.0),
                "Miles" to String.format(Locale.US, "%.5f mi", value / 1609.344),
                "Feet" to String.format(Locale.US, "%.3f ft", value * 3.28084),
                "Inches" to String.format(Locale.US, "%.2f in", value * 39.3701)
            )
            "Mass" -> listOf(
                "Kilograms" to String.format(Locale.US, "%.4f kg", value),
                "Grams" to String.format(Locale.US, "%.1f g", value * 1000.0),
                "Pounds" to String.format(Locale.US, "%.4f lb", value * 2.20462),
                "Ounces" to String.format(Locale.US, "%.2f oz", value * 35.274)
            )
            "Temp" -> listOf(
                "Celsius" to String.format(Locale.US, "%.2f °C", value),
                "Fahrenheit" to String.format(Locale.US, "%.2f °F", value * 9.0 / 5.0 + 32.0),
                "Kelvin" to String.format(Locale.US, "%.2f K", value + 273.15)
            )
            "Data" -> listOf(
                "Megabytes" to String.format(Locale.US, "%.2f MB", value),
                "Gigabytes" to String.format(Locale.US, "%.4f GB", value / 1024.0),
                "Terabytes" to String.format(Locale.US, "%.6f TB", value / (1024.0 * 1024.0)),
                "Kilobytes" to String.format(Locale.US, "%.0f KB", value * 1024.0)
            )
            else -> listOf(
                "km/h" to String.format(Locale.US, "%.2f km/h", value),
                "mph" to String.format(Locale.US, "%.2f mph", value * 0.621371),
                "m/s" to String.format(Locale.US, "%.2f m/s", value / 3.6)
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf("Length", "Mass", "Temp", "Data", "Speed").forEach { c ->
                FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, fontSize = 10.sp) })
            }
        }
        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            singleLine = true,
            label = { Text("Base value ($category)") },
            leadingIcon = { Icon(Icons.Rounded.SwapHoriz, null, tint = AuroraCyan) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AuroraCyan,
                unfocusedBorderColor = AuroraPurple.copy(alpha = 0.4f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )
        results.forEach { (unit, formatted) ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AuroraNavyPanel,
                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(unit, color = Color(0xFF94A3B8), fontSize = 12.sp)
                    Text(formatted, color = AuroraMint, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AuroraCryptoPasswordPanel(onToast: (String) -> Unit) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("AURORA X Ultimate") }
    var generatedPass by remember { mutableStateOf("") }

    val sha256 = remember(input) { digestHex(input, "SHA-256") }
    val md5 = remember(input) { digestHex(input, "MD5") }
    val b64 = remember(input) {
        Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    }

    fun copy(label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        onToast("Copied $label")
    }

    fun generatePassword() {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$%^&*_-"
        val rng = SecureRandom()
        generatedPass = (0 until 20).map { chars[rng.nextInt(chars.length)] }.joinToString("")
    }

    LaunchedEffect(Unit) { if (generatedPass.isBlank()) generatePassword() }

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                label = { Text("Text to Hash / Encode / Matrix") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = AuroraPurple.copy(alpha = 0.4f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
            CryptoOutputCard("SHA-256", sha256) { copy("SHA-256", sha256) }
            CryptoOutputCard("MD5", md5) { copy("MD5", md5) }
            CryptoOutputCard("Base64", b64) { copy("Base64", b64) }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AuroraNavyPanel,
                border = BorderStroke(1.dp, AuroraMint.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Key, null, tint = AuroraMint, modifier = Modifier.size(16.dp))
                            Text("SecureRandom Password (20 chars)", color = AuroraMint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row {
                            IconButton(onClick = { generatePassword() }) {
                                Icon(Icons.Rounded.Refresh, "Regenerate", tint = AuroraCyan, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { copy("Password", generatedPass) }) {
                                Icon(Icons.Rounded.ContentCopy, "Copy Password", tint = AuroraMint, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Text(generatedPass, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    Text("Strength: Strong (CSPRNG)", color = AuroraMint, fontSize = 9.sp)
                }
            }
        }

        // Deterministic Visual Matrix Preview (SHA-256 Hash Pattern)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = AuroraNavyPanel,
            border = BorderStroke(1.dp, AuroraPurple.copy(alpha = 0.35f)),
            modifier = Modifier.width(164.dp)
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Hash Matrix", color = AuroraCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .size(128.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .padding(8.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cells = 11
                        val step = size.width / cells
                        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
                        for (r in 0 until cells) {
                            for (c in 0 until cells) {
                                val finder = (r < 3 && c < 3) || (r < 3 && c >= cells - 3) || (r >= cells - 3 && c < 3)
                                val bit = if (finder) {
                                    true
                                } else {
                                    val idx = (r * cells + c) % bytes.size
                                    ((bytes[idx].toInt() shr ((r + c) % 7)) and 1) == 1
                                }
                                if (bit) {
                                    drawRect(
                                        color = Color(0xFF040714),
                                        topLeft = Offset(c * step, r * step),
                                        size = Size(step + 0.5f, step + 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }
                Text("SHA-256 Visual Fingerprint", color = Color(0xFF94A3B8), fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun CryptoOutputCard(label: String, value: String, onCopy: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = AuroraNavyPanel,
        border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = AuroraCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(value, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onCopy) {
                Icon(Icons.Rounded.ContentCopy, "Copy $label", tint = AuroraCyan, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun AuroraDocReaderPanel(storage: NvocStorage) {
    var query by remember { mutableStateOf("") }
    var files by remember { mutableStateOf<List<File>>(emptyList()) }
    var selectedText by remember { mutableStateOf("Select a file on the left to read & analyze.") }
    var selectedName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val collected = mutableListOf<File>()
        storage.fsRoot.walkTopDown().maxDepth(4).forEach { f ->
            if (f.isFile && f.length() < 512_000L) collected.add(f)
        }
        files = collected.sortedBy { it.name.lowercase(Locale.US) }
    }

    val filtered = remember(files, query) {
        if (query.isBlank()) files else files.filter { it.name.contains(query, true) }
    }
    val words = remember(selectedText) { selectedText.split(Regex("\\s+")).count { it.isNotBlank() } }

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(modifier = Modifier.width(190.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Filter files…", fontSize = 10.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(15.dp)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = Color(0xFF26345D),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                items(filtered, key = { it.absolutePath }) { file ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selectedName == file.name) AuroraCyan.copy(0.20f) else AuroraNavyPanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedName = file.name
                                selectedText = storage.readFileText(file.absolutePath)
                            }
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(file.name, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${file.length()} B", color = Color(0xFF94A3B8), fontSize = 9.sp)
                        }
                    }
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = AuroraNavyPanel,
            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.25f)),
            modifier = Modifier.weight(1f).fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(selectedName.ifBlank { "Document Reader" }, color = AuroraCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("$words words • ${selectedText.length} chars", color = AuroraMint, fontSize = 10.sp)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    selectedText,
                    color = Color(0xFFE2E8F0),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                )
            }
        }
    }
}

@Composable
private fun AuroraClipboardPanel(onToast: (String) -> Unit) {
    val context = LocalContext.current
    val cm = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }
    val history = remember { mutableStateListOf<String>() }

    fun readCurrent() {
        val text = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        if (text.isNotBlank() && history.firstOrNull() != text) {
            history.add(0, text)
            onToast("Captured clipboard item")
        } else if (text.isBlank()) {
            onToast("Clipboard is currently empty")
        }
    }

    LaunchedEffect(Unit) { readCurrent() }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { readCurrent() },
                colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = AuroraNavyBg)
            ) {
                Icon(Icons.Rounded.ContentPaste, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Capture Clipboard", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = { history.clear(); onToast("Cleared clipboard history") }) {
                Text("Clear", fontSize = 11.sp, color = AuroraRose)
            }
        }
        if (history.isEmpty()) {
            Text("No pinned clips yet. Copy any text and press Capture Clipboard.", color = Color(0xFF94A3B8), fontSize = 12.sp)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(history) { clip ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AuroraNavyPanel,
                        border = BorderStroke(1.dp, AuroraPurple.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(clip, color = Color.White, fontSize = 11.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                cm.setPrimaryClip(ClipData.newPlainText("Aurora Clip", clip))
                                onToast("Copied back to clipboard")
                            }) {
                                Icon(Icons.Rounded.ContentCopy, "Copy Clip", tint = AuroraCyan, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun digestHex(text: String, algo: String): String {
    val md = MessageDigest.getInstance(algo)
    return md.digest(text.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(Locale.US, it) }
}
