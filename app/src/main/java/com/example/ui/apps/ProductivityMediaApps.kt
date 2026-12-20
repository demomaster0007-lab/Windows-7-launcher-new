package com.example.ui.apps

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.AeroGlassPalette
import com.example.data.VirtualFileItem
import com.example.ui.theme.AeroMonoFamily
import com.example.ui.theme.AeroSansFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun PdfViewerApp(
    files: List<VirtualFileItem>,
    initialFileId: String?,
    palette: AeroGlassPalette,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val initialUri = remember(initialFileId, files) {
        files.find { it.id == initialFileId }?.externalUri?.let { Uri.parse(it) }
    }
    var selectedUri by remember(initialUri) { mutableStateOf(initialUri) }
    var pageIndex by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(0) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            selectedUri = uri
            pageIndex = 0
            errorMessage = null
        }
    }

    LaunchedEffect(selectedUri, pageIndex, zoom) {
        val uri = selectedUri ?: return@LaunchedEffect
        try {
            val pfd: ParcelFileDescriptor? = context.contentResolver.openFileDescriptor(uri, "r")
            if (pfd == null) {
                errorMessage = "Could not open this PDF document."
                return@LaunchedEffect
            }
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    pageCount = renderer.pageCount
                    val safeIdx = pageIndex.coerceIn(0, (renderer.pageCount - 1).coerceAtLeast(0))
                    if (safeIdx != pageIndex) pageIndex = safeIdx
                    renderer.openPage(safeIdx).use { page ->
                        val scale = zoom.coerceIn(0.75f, 2.2f)
                        val w = (page.width * scale * 1.6f).toInt().coerceIn(300, 2200)
                        val h = (page.height * scale * 1.6f).toInt().coerceIn(400, 2800)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        renderedBitmap = bmp
                        errorMessage = null
                    }
                }
            }
        } catch (e: Exception) {
            errorMessage = "Unable to render PDF: ${e.message ?: "unsupported file"}"
            onNotify("Failed to open PDF")
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg)) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.sidebarBg)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { picker.launch(arrayOf("application/pdf")) }) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Open PDF", fontSize = 11.sp)
            }
            if (pageCount > 0) {
                IconButton(
                    enabled = pageIndex > 0,
                    onClick = { pageIndex = (pageIndex - 1).coerceAtLeast(0) }
                ) {
                    Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "Previous page", tint = palette.textPrimary)
                }
                Text(
                    text = "Page ${pageIndex + 1} / $pageCount",
                    fontFamily = AeroMonoFamily,
                    fontSize = 11.sp,
                    color = palette.textPrimary
                )
                IconButton(
                    enabled = pageIndex < pageCount - 1,
                    onClick = { pageIndex = (pageIndex + 1).coerceAtMost(pageCount - 1) }
                ) {
                    Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Next page", tint = palette.textPrimary)
                }
            }
            Spacer(Modifier.weight(1f))
            Text("${(zoom * 100).toInt()}%", fontFamily = AeroMonoFamily, fontSize = 10.sp, color = palette.textSecondary)
        }

        if (selectedUri != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.sidebarBg.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Zoom", fontSize = 10.sp, color = palette.textSecondary)
                Slider(
                    value = zoom,
                    onValueChange = { zoom = it },
                    valueRange = 0.75f..2.0f,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(if (palette.isDark) Color(0xFF0F172A) else Color(0xFFE2E8F0)),
            contentAlignment = Alignment.Center
        ) {
            when {
                errorMessage != null -> {
                    Text(
                        text = errorMessage ?: "",
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
                renderedBitmap != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            bitmap = renderedBitmap!!.asImageBitmap(),
                            contentDescription = "PDF page ${pageIndex + 1}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .border(1.dp, Color.Black.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        )
                    }
                }
                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Select any PDF from your device to view", fontSize = 12.sp, color = palette.textSecondary)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { picker.launch(arrayOf("application/pdf")) }) {
                            Text("Browse PDF files", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoPlayerApp(
    files: List<VirtualFileItem>,
    initialFileId: String?,
    palette: AeroGlassPalette,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val initialUri = remember(initialFileId, files) {
        files.find { it.id == initialFileId }?.externalUri?.let { Uri.parse(it) }
    }
    var videoUri by remember(initialUri) { mutableStateOf(initialUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            videoUri = uri
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0B1120))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.sidebarBg)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = { picker.launch(arrayOf("video/*")) }) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Open Video", fontSize = 11.sp)
            }
            Text(
                text = videoUri?.lastPathSegment ?: "No video selected",
                fontSize = 11.sp,
                color = palette.textSecondary,
                maxLines = 1
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (videoUri != null) {
                var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
                DisposableEffect(videoUri) {
                    onDispose {
                        videoViewRef?.stopPlayback()
                    }
                }
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            val mc = MediaController(ctx)
                            mc.setAnchorView(this)
                            setMediaController(mc)
                            setOnErrorListener { _, _, _ ->
                                onNotify("Video format is not supported on this device")
                                true
                            }
                            setVideoURI(videoUri)
                            start()
                            videoViewRef = this
                        }
                    },
                    update = { view ->
                        if (view.tag != videoUri.toString()) {
                            view.tag = videoUri.toString()
                            view.setVideoURI(videoUri)
                            view.start()
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.VideoFile, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(52.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Open a local video file to play", color = Color(0xFFE2E8F0), fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = { picker.launch(arrayOf("video/*")) }) {
                        Text("Pick Video", color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ClockApp(palette: AeroGlassPalette) {
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("World Clock", "Stopwatch", "Timer")

    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.sidebarBg)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val selected = activeTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) palette.accentHex else Color.Transparent)
                        .clickable { activeTab = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontFamily = AeroSansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (selected) Color.White else palette.textPrimary
                    )
                }
            }
        }

        when (activeTab) {
            0 -> WorldClockTab(palette)
            1 -> StopwatchTab(palette)
            else -> CountdownTimerTab(palette)
        }
    }
}

@Composable
private fun WorldClockTab(palette: AeroGlassPalette) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val zones = listOf(
        "Local Time" to TimeZone.getDefault().id,
        "London" to "Europe/London",
        "New York" to "America/New_York",
        "Tokyo" to "Asia/Tokyo",
        "Sydney" to "Australia/Sydney"
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(zones) { _, (city, tzId) ->
            val fmt = SimpleDateFormat("h:mm:ss a", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone(tzId)
            }
            val dateFmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone(tzId)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.sidebarBg)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(city, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = palette.textPrimary)
                    Text(dateFmt.format(Date(nowMs)), fontSize = 11.sp, color = palette.textSecondary)
                }
                Text(fmt.format(Date(nowMs)), fontFamily = AeroMonoFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.accentHex)
            }
        }
    }
}

@Composable
private fun StopwatchTab(palette: AeroGlassPalette) {
    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(running) {
        var last = System.currentTimeMillis()
        while (running) {
            delay(50L)
            val now = System.currentTimeMillis()
            elapsedMs += (now - last)
            last = now
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = formatDurationMs(elapsedMs),
            fontFamily = AeroMonoFamily,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = palette.accentHex,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { running = !running }) {
                Icon(if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (running) "Pause" else "Start", fontSize = 12.sp)
            }
            OutlinedButton(enabled = running, onClick = { laps.add(0, elapsedMs) }) {
                Text("Lap", fontSize = 12.sp)
            }
            OutlinedButton(onClick = { running = false; elapsedMs = 0L; laps.clear() }) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            itemsIndexed(laps) { idx, ms ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(palette.sidebarBg).padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Lap ${laps.size - idx}", fontSize = 11.sp, color = palette.textSecondary)
                    Text(formatDurationMs(ms), fontFamily = AeroMonoFamily, fontSize = 12.sp, color = palette.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun CountdownTimerTab(palette: AeroGlassPalette) {
    var totalSeconds by remember { mutableIntStateOf(60) }
    var remainingSeconds by remember { mutableIntStateOf(60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
            if (remainingSeconds == 0) running = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val m = remainingSeconds / 60
        val s = remainingSeconds % 60
        Text(
            text = String.format(Locale.US, "%02d:%02d", m, s),
            fontFamily = AeroMonoFamily,
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            color = if (remainingSeconds == 0) Color(0xFFDC2626) else palette.accentHex
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(30, 60, 180, 300).forEach { sec ->
                OutlinedButton(onClick = {
                    running = false
                    totalSeconds = sec
                    remainingSeconds = sec
                }) {
                    Text(if (sec < 60) "${sec}s" else "${sec / 60}m", fontSize = 11.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = {
                if (remainingSeconds == 0) remainingSeconds = totalSeconds
                running = !running
            }) {
                Text(if (running) "Pause" else "Start", fontSize = 12.sp)
            }
            OutlinedButton(onClick = {
                running = false
                remainingSeconds = totalSeconds
            }) {
                Text("Reset", fontSize = 12.sp)
            }
        }
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalSec = ms / 1000L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    val centis = (ms % 1000L) / 10L
    return String.format(Locale.US, "%02d:%02d.%02d", mins, secs, centis)
}
