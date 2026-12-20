package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AeroGlassPalette
import com.example.data.ClipboardEntry
import com.example.data.DesktopAppId
import com.example.data.DesktopWindow
import com.example.data.DeviceTelemetry
import com.example.data.InstalledAppInfo
import com.example.data.StickyNoteColors
import com.example.data.StickyNoteItem
import com.example.data.VirtualFileItem
import com.example.ui.theme.AeroMonoFamily
import com.example.ui.theme.AeroSansFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

@Composable
fun NotepadApp(
    initialFile: VirtualFileItem?,
    palette: AeroGlassPalette,
    onSave: (String?, String, String, String) -> String,
    onTitleChanged: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    var fileId by remember(initialFile?.id) { mutableStateOf(initialFile?.id) }
    var fileName by remember(initialFile?.id) { mutableStateOf(initialFile?.name ?: "Untitled.txt") }
    var text by remember(initialFile?.id) { mutableStateOf(initialFile?.content ?: "") }
    var wordWrap by remember { mutableStateOf(true) }
    var fontSizeSp by remember { mutableIntStateOf(13) }

    Column(modifier = Modifier.fillMaxSize().background(if (palette.isDark) Color(0xFF0F172A) else Color.White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.sidebarBg)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = {
                fileId = null; fileName = "Untitled.txt"; text = ""; onTitleChanged("Untitled - Notepad")
            }) { Text("New", fontSize = 11.sp) }
            TextButton(onClick = {
                val saved = onSave(fileId, fileName, "C:\\Users\\Aero\\Documents", text)
                fileId = saved
                onTitleChanged("$fileName - Notepad")
                onNotify("Saved $fileName")
            }) {
                Icon(Icons.Filled.Save, null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(3.dp))
                Text("Save", fontSize = 11.sp)
            }
            TextButton(onClick = { wordWrap = !wordWrap }) { Text(if (wordWrap) "Wrap: On" else "Wrap: Off", fontSize = 11.sp) }
            TextButton(onClick = { fontSizeSp = (fontSizeSp + 2).coerceAtMost(24) }) { Text("A+", fontSize = 11.sp) }
            TextButton(onClick = { fontSizeSp = (fontSizeSp - 2).coerceAtLeast(10) }) { Text("A-", fontSize = 11.sp) }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("File: ", fontSize = 11.sp, color = palette.textSecondary)
            BasicTextField(
                value = fileName,
                onValueChange = { fileName = it },
                singleLine = true,
                textStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary),
                cursorBrush = SolidColor(palette.accentHex),
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(color = Color(0xFFD0DBE6))
        BasicTextField(
            value = text,
            onValueChange = { text = it },
            textStyle = TextStyle(
                fontFamily = AeroMonoFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.45f).sp,
                color = if (palette.isDark) Color(0xFFF1F5F9) else Color(0xFF111827)
            ),
            cursorBrush = SolidColor(palette.accentHex),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp)
        )
        HorizontalDivider(color = Color(0xFFD0DBE6))
        Row(
            modifier = Modifier.fillMaxWidth().background(palette.sidebarBg).padding(horizontal = 10.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${text.lines().size} lines · ${text.length} chars", fontSize = 10.sp, color = palette.textSecondary)
            Text("UTF-8 · Aero Notepad", fontSize = 10.sp, color = palette.textSecondary)
        }
    }
}

@Composable
fun WordPadApp(
    palette: AeroGlassPalette,
    onSave: (String?, String, String, String) -> String,
    onNotify: (String) -> Unit
) {
    var docName by remember { mutableStateOf("Document.rtf") }
    var text by remember { mutableStateOf("Write formatted notes here...\n\nAero7 WordPad saves cleanly to your Documents library.") }
    var bold by remember { mutableStateOf(false) }
    var italic by remember { mutableStateOf(false) }
    var align by remember { mutableStateOf(TextAlign.Start) }
    var fontSizeSp by remember { mutableIntStateOf(15) }

    Column(modifier = Modifier.fillMaxSize().background(if (palette.isDark) Color(0xFF1E293B) else Color(0xFFE5EDF5))) {
        Row(
            modifier = Modifier.fillMaxWidth().background(palette.sidebarBg).padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { bold = !bold }) {
                Icon(Icons.Filled.FormatBold, "Bold", tint = if (bold) palette.accentHex else palette.textSecondary)
            }
            IconButton(onClick = { italic = !italic }) {
                Icon(Icons.Filled.FormatItalic, "Italic", tint = if (italic) palette.accentHex else palette.textSecondary)
            }
            IconButton(onClick = { align = TextAlign.Start }) { Icon(Icons.Filled.FormatAlignLeft, "Left", tint = palette.textPrimary) }
            IconButton(onClick = { align = TextAlign.Center }) { Icon(Icons.Filled.FormatAlignCenter, "Center", tint = palette.textPrimary) }
            IconButton(onClick = { align = TextAlign.End }) { Icon(Icons.Filled.FormatAlignRight, "Right", tint = palette.textPrimary) }
            TextButton(onClick = { fontSizeSp = (fontSizeSp + 2).coerceAtMost(28) }) { Text("A+") }
            TextButton(onClick = {
                onSave(null, docName, "C:\\Users\\Aero\\Documents", text)
                onNotify("Saved $docName to Documents")
            }) { Text("Save", fontSize = 11.sp) }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White)
                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(3.dp))
                .padding(14.dp)
        ) {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = TextStyle(
                    fontFamily = AeroSansFamily,
                    fontSize = fontSizeSp.sp,
                    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                    fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
                    textAlign = align,
                    color = Color(0xFF111827)
                ),
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun StickyNotesApp(
    notes: List<StickyNoteItem>,
    onAdd: (Long) -> Unit,
    onUpdate: (StickyNoteItem) -> Unit,
    onDelete: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF2B2B2B)).padding(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sticky Notes (${notes.size})", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                StickyNoteColors.take(4).forEach { colorHex ->
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(colorHex))
                            .clickable { onAdd(colorHex) }
                    )
                }
                IconButton(onClick = { onAdd(StickyNoteColors.first()) }) {
                    Icon(Icons.Filled.Add, "New Note", tint = Color.White)
                }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes, key = { it.id }) { note ->
                var draft by remember(note.id) { mutableStateOf(note.content) }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(note.colorHex))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.08f)).padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onDelete(note.id) }) {
                            Icon(Icons.Filled.Close, "Delete note", tint = Color(0xFF374151), modifier = Modifier.size(16.dp))
                        }
                    }
                    BasicTextField(
                        value = draft,
                        onValueChange = {
                            draft = it
                            onUpdate(note.copy(content = it))
                        },
                        textStyle = TextStyle(fontFamily = AeroSansFamily, fontSize = 13.sp, color = Color(0xFF1F2937)),
                        modifier = Modifier.fillMaxWidth().height(92.dp).padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CommandPromptApp(
    files: List<VirtualFileItem>,
    windows: List<DesktopWindow>,
    telemetry: DeviceTelemetry,
    installedApps: List<InstalledAppInfo>,
    onCreateFolder: (String, String) -> Unit,
    onOpenApp: (DesktopAppId) -> Unit
) {
    var cwd by remember { mutableStateOf("C:\\Users\\Aero") }
    var input by remember { mutableStateOf("") }
    var fgColor by remember { mutableStateOf(Color(0xFFE5E7EB)) }
    val output = remember {
        mutableStateListOf(
            "Aero7 Desktop Shell [Version 6.1.7601 Offline]",
            "(c) Aero7 Native Android Launcher. Type 'help' for commands.",
            ""
        )
    }

    fun exec(raw: String) {
        val line = raw.trim()
        output.add("$cwd> $line")
        if (line.isEmpty()) return
        val parts = line.split(" ", limit = 2)
        val cmd = parts[0].lowercase()
        val arg = parts.getOrNull(1)?.trim() ?: ""

        when (cmd) {
            "help" -> {
                output.add("DIR / LS         List files in current directory")
                output.add("CD <folder>      Change directory")
                output.add("MKDIR <name>     Create folder")
                output.add("TYPE <file>      Display text file contents")
                output.add("ECHO <text>      Print text")
                output.add("VER / WHOAMI     Show environment details")
                output.add("DATE / TIME      Show local date/time")
                output.add("SYSTEMINFO       Show Android hardware telemetry")
                output.add("IPCONFIG         Show network status")
                output.add("TASKLIST         List open desktop windows")
                output.add("APPS             List discovered Android apps")
                output.add("CALC / NOTEPAD   Launch built-in app")
                output.add("COLOR <0A|07|0B> Change terminal text color")
                output.add("CLS              Clear screen")
            }
            "cls", "clear" -> output.clear()
            "ver" -> output.add("Aero7 Desktop 1.0 · ${telemetry.androidVersion} (API ${telemetry.apiLevel})")
            "whoami" -> output.add("aero-device\\Aero User")
            "date" -> output.add(SimpleDateFormat("EEE MM/dd/yyyy", Locale.getDefault()).format(Date()))
            "time" -> output.add(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()))
            "echo" -> output.add(arg)
            "dir", "ls" -> {
                val items = files.filter { !it.inRecycleBin && it.parentPath.equals(cwd, ignoreCase = true) }
                if (items.isEmpty()) {
                    output.add("Directory of $cwd (showing libraries: Documents, Pictures, Music, Videos, Downloads)")
                } else {
                    items.forEach { f ->
                        output.add(if (f.isDirectory) " <DIR>   ${f.name}" else "         ${f.name} (${f.sizeBytes} B)")
                    }
                }
            }
            "cd" -> {
                cwd = when {
                    arg == ".." -> cwd.substringBeforeLast("\\", "C:\\Users\\Aero")
                    arg.startsWith("C:\\", ignoreCase = true) -> arg
                    arg.isNotBlank() -> "$cwd\\$arg"
                    else -> cwd
                }
            }
            "mkdir" -> {
                if (arg.isNotBlank()) {
                    onCreateFolder(cwd, arg)
                    output.add("Created directory '$arg'")
                } else output.add("Usage: mkdir <name>")
            }
            "type", "cat" -> {
                val f = files.find { !it.inRecycleBin && it.name.equals(arg, ignoreCase = true) }
                if (f != null) output.add(f.content.ifBlank { "(binary or empty file)" })
                else output.add("The system cannot find the file specified.")
            }
            "systeminfo" -> {
                output.add("Host Name:   ${telemetry.deviceName}")
                output.add("OS Version:  ${telemetry.androidVersion} (API ${telemetry.apiLevel})")
                output.add("Processor:   ${telemetry.processorInfo}")
                output.add("Memory:      ${telemetry.availableRamMb} MB free / ${telemetry.totalRamMb} MB total")
                output.add("Storage:     ${String.format("%.1f", telemetry.freeStorageGb)} GB free / ${String.format("%.1f", telemetry.totalStorageGb)} GB")
                output.add("Battery:     ${telemetry.batteryPercent}% (${if (telemetry.isCharging) "Charging" else "Battery"})")
            }
            "ipconfig" -> {
                output.add("Wi-Fi Adapter:     ${if (telemetry.wifiConnected) "Connected" else "Media disconnected"}")
                output.add("Cellular Adapter:  ${if (telemetry.cellularConnected) "Connected" else "Inactive"}")
                output.add("Bluetooth:         ${if (telemetry.bluetoothEnabled) "Enabled" else "Off"}")
                output.add("Internet Reach:    ${if (telemetry.internetConnected) "Yes" else "Offline"}")
            }
            "tasklist" -> {
                windows.forEach { w -> output.add(" ${w.title} [${if (w.isMinimized) "Minimized" else "Active"}]") }
            }
            "apps" -> {
                installedApps.take(20).forEach { output.add(" ${it.label} (${it.packageName})") }
            }
            "calc" -> onOpenApp(DesktopAppId.CALCULATOR)
            "notepad" -> onOpenApp(DesktopAppId.NOTEPAD)
            "explorer" -> onOpenApp(DesktopAppId.FILE_EXPLORER)
            "color" -> {
                fgColor = when (arg.uppercase()) {
                    "0A" -> Color(0xFF4ADE80)
                    "0B" -> Color(0xFF38BDF8)
                    "0E" -> Color(0xFFFDE047)
                    else -> Color(0xFFE5E7EB)
                }
            }
            else -> output.add("'$cmd' is not recognized as an internal command. Type 'help'.")
        }
        output.add("")
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0A0A)).padding(8.dp)) {
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            items(output) { line ->
                Text(text = line, fontFamily = AeroMonoFamily, fontSize = 11.5.sp, color = fgColor)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF334155)).padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$cwd> ", fontFamily = AeroMonoFamily, fontSize = 11.sp, color = fgColor)
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                textStyle = TextStyle(fontFamily = AeroMonoFamily, fontSize = 11.5.sp, color = fgColor),
                cursorBrush = SolidColor(fgColor),
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { exec(input); input = "" }) {
                Text("RUN", fontFamily = AeroMonoFamily, fontSize = 11.sp, color = Color(0xFF38BDF8))
            }
        }
    }
}

@Composable
fun CharacterMapApp(
    palette: AeroGlassPalette,
    onCopy: (String) -> Unit
) {
    val glyphs = remember {
        "© ® ™ ° ± × ÷ ≠ ≤ ≥ ≈ ∞ √ π Σ Ω µ § ¶ † ‡ • … — – ← → ↑ ↓ ↔ ↕ ★ ☆ ♠ ♣ ♥ ♦ ♪ ♫ ✓ ✗ ⚡ ❄ ☀ ☁ € £ ¥ ¢ ₹ ₿ α β γ δ θ λ σ".split(" ")
    }
    var buffer by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(10.dp)) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 44.dp),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(glyphs) { ch ->
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(palette.sidebarBg)
                        .border(0.7.dp, Color(0xFFCBD5E1), RoundedCornerShape(4.dp))
                        .clickable { buffer += ch },
                    contentAlignment = Alignment.Center
                ) {
                    Text(ch, fontSize = 18.sp, color = palette.textPrimary)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(value = buffer, onValueChange = { buffer = it }, label = { Text("Selected characters") }, singleLine = true, modifier = Modifier.weight(1f))
            Button(onClick = { if (buffer.isNotEmpty()) onCopy(buffer) }) {
                Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun CalendarApp(palette: AeroGlassPalette) {
    val cal = remember { Calendar.getInstance() }
    val monthTitle = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time) }
    val today = remember { cal.get(Calendar.DAY_OF_MONTH) }
    val grid = remember {
        val c = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
        val offset = c.get(Calendar.DAY_OF_WEEK) - 1
        val max = c.getActualMaximum(Calendar.DAY_OF_MONTH)
        buildList {
            repeat(offset) { add(0) }
            for (d in 1..max) add(d)
            while (size % 7 != 0) add(0)
        }
    }
    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(14.dp)) {
        Text(monthTitle, fontFamily = AeroSansFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.accentHex)
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { d ->
                Text(d, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(6.dp))
        grid.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                week.forEach { day ->
                    val isToday = day == today
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isToday) palette.accentHex else palette.sidebarBg.copy(alpha = if (day == 0) 0f else 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (day > 0) {
                            Text("$day", fontSize = 13.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal, color = if (isToday) Color.White else palette.textPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClipboardHistoryApp(
    entries: List<ClipboardEntry>,
    palette: AeroGlassPalette,
    onCopy: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(10.dp)) {
        Text("Clipboard History", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.accentHex)
        Spacer(Modifier.height(8.dp))
        if (entries.isEmpty()) {
            Text("Copy text from Notepad, Character Map, or Backup to see it here.", fontSize = 12.sp, color = palette.textSecondary)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(entries) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.sidebarBg)
                            .clickable { onCopy(entry.text) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(entry.text, fontSize = 12.sp, color = palette.textPrimary, maxLines = 2, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ContentCopy, "Copy", tint = palette.accentHex, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

/**
 * Classic Windows 7 Minesweeper-inspired mini game!
 */
@Composable
fun GamesMinesweeperApp(palette: AeroGlassPalette) {
    val size = 6
    val totalMines = 6
    var mines by remember { mutableStateOf(generateMines(size, totalMines)) }
    var revealed by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var flagged by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var gameOver by remember { mutableStateOf(false) }
    var flagMode by remember { mutableStateOf(false) }

    val won = revealed.size == (size * size - totalMines) && !gameOver

    Column(
        modifier = Modifier.fillMaxSize().background(palette.sidebarBg).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Mines: ${totalMines - flagged.size}", fontFamily = AeroMonoFamily, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            Button(onClick = {
                mines = generateMines(size, totalMines)
                revealed = emptySet()
                flagged = emptySet()
                gameOver = false
            }) {
                Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (gameOver) "Retry" else if (won) "Won!" else "New", fontSize = 12.sp)
            }
            TextButton(onClick = { flagMode = !flagMode }) {
                Text(if (flagMode) "Flag Mode" else "Dig Mode", fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            for (r in 0 until size) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val isRev = idx in revealed || (gameOver && idx in mines)
                        val isMine = idx in mines
                        val isFlag = idx in flagged
                        val adj = countAdj(r, c, size, mines)
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when {
                                        isRev && isMine -> Color(0xFFE04343)
                                        isRev -> Color.White
                                        else -> Color(0xFF459AE6)
                                    }
                                )
                                .border(1.dp, Color(0xFF1E3A5F).copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                .clickable(enabled = !gameOver && !won) {
                                    if (flagMode) {
                                        flagged = if (isFlag) flagged - idx else flagged + idx
                                    } else if (!isFlag) {
                                        if (isMine) gameOver = true
                                        else revealed = revealed + idx
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when {
                                    isRev && isMine -> "●"
                                    isRev && adj > 0 -> "$adj"
                                    isFlag && !isRev -> "⚑"
                                    else -> ""
                                },
                                fontFamily = AeroMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isRev && isMine) Color.White else if (isFlag) Color(0xFFFDE047) else Color(0xFF0369A1)
                            )
                        }
                    }
                }
            }
        }
        if (gameOver) Text("Boom! Hit a mine — tap Retry.", fontSize = 12.sp, color = Color(0xFFDC2626), modifier = Modifier.padding(top = 8.dp))
        if (won) Text("Victory! You cleared the board!", fontSize = 12.sp, color = Color(0xFF16A34A), modifier = Modifier.padding(top = 8.dp))
    }
}

private fun generateMines(size: Int, count: Int): Set<Int> {
    val set = mutableSetOf<Int>()
    while (set.size < count) set.add(Random.nextInt(size * size))
    return set
}

private fun countAdj(r: Int, c: Int, size: Int, mines: Set<Int>): Int {
    var total = 0
    for (dr in -1..1) {
        for (dc in -1..1) {
            if (dr == 0 && dc == 0) continue
            val nr = r + dr
            val nc = c + dc
            if (nr in 0 until size && nc in 0 until size && (nr * size + nc) in mines) total++
        }
    }
    return total
}
