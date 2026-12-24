package com.example.ui.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NvocStorage
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

// ---------------- 1. SCIENTIFIC PC CALCULATOR ----------------
@Composable
fun NvocCalculatorApp() {
    var display by remember { mutableStateOf("0") }
    var stored by remember { mutableDoubleStateOf(0.0) }
    var op by remember { mutableStateOf<String?>(null) }
    var fresh by remember { mutableStateOf(true) }
    var expression by remember { mutableStateOf("") }

    fun fmt(v: Double): String = if (v.isNaN() || v.isInfinite()) "Error"
    else if (v % 1.0 == 0.0 && kotlin.math.abs(v) < 1e12) v.toLong().toString()
    else "%.6f".format(Locale.US, v).trimEnd('0').trimEnd('.')

    fun evaluate(a: Double, b: Double, operator: String): Double = when (operator) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun onKey(k: String) {
        val cur = display.toDoubleOrNull() ?: 0.0
        when (k) {
            "C" -> { display = "0"; stored = 0.0; op = null; expression = ""; fresh = true }
            "⌫" -> display = if (display.length <= 1 || fresh) "0" else display.dropLast(1)
            "√" -> { display = fmt(sqrt(cur)); fresh = true }
            "x²" -> { display = fmt(cur * cur); fresh = true }
            "%" -> { display = fmt(cur / 100.0); fresh = true }
            "+", "−", "×", "÷" -> {
                stored = if (op != null && !fresh) evaluate(stored, cur, op!!) else cur
                op = k
                expression = "${fmt(stored)} $k"
                fresh = true
                display = fmt(stored)
            }
            "=" -> {
                if (op != null) {
                    val res = evaluate(stored, cur, op!!)
                    expression = "${fmt(stored)} $op ${fmt(cur)} ="
                    display = fmt(res)
                    stored = res
                    op = null
                    fresh = true
                }
            }
            "." -> {
                if (fresh) { display = "0."; fresh = false }
                else if (!display.contains(".")) display += "."
            }
            else -> {
                display = if (fresh || display == "0") k else (display + k).take(14)
                fresh = false
            }
        }
    }

    val rows = listOf(
        listOf("C", "√", "x²", "⌫"),
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "−"),
        listOf("0", ".", "%", "+"),
        listOf("=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF070B14),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(expression, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                Text(display, fontFamily = JetBrainsMonoFontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
            }
        }
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { key ->
                    val isOp = key in setOf("÷", "×", "−", "+")
                    val isEq = key == "="
                    val isClear = key == "C"
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isEq -> MaterialTheme.colorScheme.primary
                            isOp -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                            isClear -> Color(0x44FB7185)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onKey(key) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                key,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isEq) ObsidianVoid else Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------- 2. NV PAINT CANVAS ----------------
private data class PaintStroke(val points: List<Offset>, val color: Color, val width: Float)

@Composable
fun NvocPaintApp() {
    val strokes = remember { mutableStateListOf<PaintStroke>() }
    var currentPts by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var brushColor by remember { mutableStateOf(Color(0xFFF5B942)) }
    var brushSize by remember { mutableFloatStateOf(7f) }
    val colors = listOf(Color(0xFFF5B942), Color(0xFF22D3EE), Color(0xFFFB7185), Color(0xFF34D399), Color(0xFFA78BFA), Color.White, Color(0xFF0A0F1D))

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            colors.forEach { c ->
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(if (brushColor == c) 2.5.dp else 1.dp, Color.White, CircleShape)
                        .clickable { brushColor = c }
                )
            }
            Spacer(Modifier.weight(1f))
            listOf(4f to "S", 9f to "M", 16f to "L").forEach { (sz, lbl) ->
                Text(
                    lbl,
                    fontSize = 10.sp,
                    color = if (brushSize == sz) MaterialTheme.colorScheme.primary else Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x33FFFFFF))
                        .clickable { brushSize = sz }
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            IconButton(onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { strokes.clear() }) {
                Icon(Icons.Rounded.Delete, contentDescription = "Clear Canvas", tint = Color(0xFFFB7185), modifier = Modifier.size(18.dp))
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF0A0F1D))
                .pointerInput(brushColor, brushSize) {
                    detectDragGestures(
                        onDragStart = { offset -> currentPts = listOf(offset) },
                        onDrag = { change, _ ->
                            change.consume()
                            currentPts = currentPts + change.position
                        },
                        onDragEnd = {
                            if (currentPts.isNotEmpty()) {
                                strokes.add(PaintStroke(currentPts, brushColor, brushSize))
                                currentPts = emptyList()
                            }
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                fun drawPts(pts: List<Offset>, col: Color, w: Float) {
                    if (pts.size < 2) {
                        pts.firstOrNull()?.let { drawCircle(col, w / 2f, it) }
                        return
                    }
                    val p = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        pts.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(p, col, style = Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                strokes.forEach { drawPts(it.points, it.color, it.width) }
                if (currentPts.isNotEmpty()) drawPts(currentPts, brushColor, brushSize)
            }
            if (strokes.isEmpty() && currentPts.isEmpty()) {
                Text(
                    "Draw freely on the NVOC canvas",
                    color = Color(0x6694A3B8),
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// ---------------- 3. PERSISTENT STICKY NOTES ----------------
@Composable
fun NvocNotesApp(storage: NvocStorage) {
    val notesFilePath = "${storage.fsRoot.absolutePath}/Desktop/sticky_notes.json"
    val notes = remember {
        mutableStateListOf<String>().apply {
            val raw = storage.readFileText(notesFilePath)
            if (raw.isNotBlank()) {
                runCatching {
                    val arr = JSONArray(raw)
                    for (i in 0 until arr.length()) add(arr.getString(i))
                }
            }
            if (isEmpty()) {
                add("Welcome to NVOC Sticky Notes! Tap + to add a new note.")
                add("Tip: Press Ctrl+K (Search Hub) on the taskbar to browse 7,000+ features.")
            }
        }
    }
    var draft by remember { mutableStateOf("") }

    fun persist() {
        val arr = JSONArray()
        notes.forEach { arr.put(it) }
        storage.writeFileText(notesFilePath, arr.toString())
    }

    val cardCols = listOf(Color(0xFFFEF08A), Color(0xFFBAE6FD), Color(0xFFBBF7D0), Color(0xFFFBCFE8))

    Column(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Write a sticky note...", fontSize = 11.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val txt = draft.trim()
                    if (txt.isNotEmpty()) {
                        notes.add(0, txt)
                        draft = ""
                        persist()
                    }
                }
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Note", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add", fontSize = 11.sp)
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(notes.indices.toList()) { i ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = cardCols[i % cardCols.size],
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(notes[i], color = Color(0xFF1E293B), fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Delete Note",
                            tint = Color(0xFF475569),
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { notes.removeAt(i); persist() }
                        )
                    }
                }
            }
        }
    }
}

// ---------------- 4. ANALOG CLOCK & STOPWATCH ----------------
@Composable
fun NvocClockApp() {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var swRunning by remember { mutableStateOf(false) }
    var swMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            if (swRunning) swMs += 100L
            delay(100L)
        }
    }

    val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
    val hr = cal.get(Calendar.HOUR)
    val min = cal.get(Calendar.MINUTE)
    val sec = cal.get(Calendar.SECOND)
    val locale = LocalLocale.current.platformLocale
    val digital = SimpleDateFormat("HH:mm:ss", locale).format(Date(nowMs))
    val dateStr = SimpleDateFormat("EEEE, MMMM d, yyyy", locale).format(Date(nowMs))

    Row(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Live Analog Watch
        Canvas(modifier = Modifier.size(168.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension * 0.46f
            drawCircle(Color(0xFF0A0F1E), r, c)
            drawCircle(Color(0xFFF5B942), r, c, style = Stroke(4f))
            for (i in 0 until 12) {
                val a = (i * 30 - 90) * Math.PI / 180.0
                drawLine(
                    Color(0xFF94A3B8),
                    Offset(c.x + cos(a).toFloat() * r * 0.80f, c.y + sin(a).toFloat() * r * 0.80f),
                    Offset(c.x + cos(a).toFloat() * r * 0.92f, c.y + sin(a).toFloat() * r * 0.92f),
                    3f
                )
            }
            fun hand(deg: Float, len: Float, col: Color, w: Float) {
                val a = (deg - 90) * Math.PI / 180.0
                drawLine(col, c, Offset(c.x + cos(a).toFloat() * r * len, c.y + sin(a).toFloat() * r * len), w, StrokeCap.Round)
            }
            hand((hr + min / 60f) * 30f, 0.50f, Color.White, 6f)
            hand((min + sec / 60f) * 6f, 0.72f, Color(0xFF22D3EE), 4f)
            hand(sec * 6f, 0.82f, Color(0xFFFB7185), 2.5f)
            drawCircle(Color(0xFFF5B942), 6f, c)
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(digital, fontFamily = JetBrainsMonoFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(dateStr, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Stopwatch", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                    val s = swMs / 1000
                    Text(
                        "%02d:%02d.%d".format(s / 60, s % 60, (swMs % 1000) / 100),
                        fontFamily = JetBrainsMonoFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { swRunning = !swRunning }) {
                            Icon(if (swRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (swRunning) "Pause" else "Start", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = { swRunning = false; swMs = 0L }) {
                            Icon(Icons.Rounded.Refresh, null, Modifier.size(16.dp))
                            Text("Reset", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// ---------------- 5. MONTHLY CALENDAR ----------------
@Composable
fun NvocCalendarApp() {
    val cal = remember { Calendar.getInstance() }
    val locale = androidx.compose.ui.platform.LocalLocale.current.platformLocale
    val monthTitle = remember(locale) { SimpleDateFormat("MMMM yyyy", locale).format(cal.time) }
    val today = remember { cal.get(Calendar.DAY_OF_MONTH) }
    val daysInMonth = remember { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }
    var selectedDay by remember { mutableIntStateOf(today) }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(monthTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text("Selected: Day $selectedDay", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                Text(d, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(4.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f)
        ) {
            items((1..daysInMonth).toList()) { day ->
                val isToday = day == today
                val isSel = day == selectedDay
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        isSel -> MaterialTheme.colorScheme.primary
                        isToday -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    modifier = Modifier.height(34.dp).clickable { selectedDay = day }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "$day",
                            fontSize = 11.sp,
                            fontWeight = if (isToday || isSel) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSel) ObsidianVoid else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ---------------- 6. NV ARCADE (PLAYABLE SINGULARITY SNAKE) ----------------
@Composable
fun NvocArcadeApp() {
    val grid = 14
    var snake by remember { mutableStateOf(listOf(7 to 7, 6 to 7, 5 to 7)) }
    var dir by remember { mutableStateOf(1 to 0) }
    var food by remember { mutableStateOf(10 to 5) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }

    fun reset() {
        snake = listOf(7 to 7, 6 to 7, 5 to 7)
        dir = 1 to 0
        food = Random.nextInt(1, grid - 1) to Random.nextInt(1, grid - 1)
        score = 0
        running = true
    }

    LaunchedEffect(running) {
        while (running) {
            delay(175L)
            val head = snake.first()
            val nx = (head.first + dir.first + grid) % grid
            val ny = (head.second + dir.second + grid) % grid
            val next = nx to ny
            if (next in snake) {
                running = false
                if (score > best) best = score
            } else {
                val ate = next == food
                snake = if (ate) listOf(next) + snake else listOf(next) + snake.dropLast(1)
                if (ate) {
                    score += 10
                    if (score > best) best = score
                    food = (Random.nextInt(grid) to Random.nextInt(grid))
                }
            }
        }
    }

    Row(modifier = Modifier.fillMaxSize().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF060A14))
                .border(1.dp, MaterialTheme.colorScheme.secondary.copy(0.5f), RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val cw = size.width / grid
                val ch = size.height / grid
                // Food orb
                drawCircle(Color(0xFFF5B942), radius = minOf(cw, ch) * 0.42f, center = Offset((food.first + 0.5f) * cw, (food.second + 0.5f) * ch))
                snake.forEachIndexed { idx, (sx, sy) ->
                    drawRect(
                        color = if (idx == 0) Color(0xFF22D3EE) else VerifiedGreen,
                        topLeft = Offset(sx * cw + 1f, sy * ch + 1f),
                        size = androidx.compose.ui.geometry.Size(cw - 2f, ch - 2f)
                    )
                }
            }
        }
        Column(
            modifier = Modifier.width(136.dp).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SINGULARITY", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Score: $score  •  Best: $best", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = { if (dir.second != 1) dir = 0 to -1 }, modifier = Modifier.size(width = 48.dp, height = 36.dp)) { Text("▲", fontSize = 11.sp) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { if (dir.first != 1) dir = -1 to 0 }, modifier = Modifier.size(width = 48.dp, height = 36.dp)) { Text("◀", fontSize = 11.sp) }
                    Button(onClick = { if (dir.first != -1) dir = 1 to 0 }, modifier = Modifier.size(width = 48.dp, height = 36.dp)) { Text("▶", fontSize = 11.sp) }
                }
                Button(onClick = { if (dir.second != -1) dir = 0 to 1 }, modifier = Modifier.size(width = 48.dp, height = 36.dp)) { Text("▼", fontSize = 11.sp) }
            }
            Button(
                onClick = { if (running) running = false else reset() },
                colors = ButtonDefaults.buttonColors(containerColor = if (running) Color(0xFFFB7185) else VerifiedGreen, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (running) "Stop" else "Play Game", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }
}
