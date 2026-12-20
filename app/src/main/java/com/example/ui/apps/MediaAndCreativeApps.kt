package com.example.ui.apps

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Paint as AndroidPaint
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AeroGlassPalette
import com.example.data.SystemIntegration
import com.example.data.VirtualFileItem
import com.example.ui.theme.AeroMonoFamily
import com.example.ui.theme.AeroSansFamily
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun CalculatorApp(palette: AeroGlassPalette) {
    var display by remember { mutableStateOf("0") }
    var accumulator by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNext by remember { mutableStateOf(false) }
    var memory by remember { mutableStateOf(0.0) }
    var scientific by remember { mutableStateOf(false) }

    fun fmt(v: Double): String {
        return if (v.isNaN() || v.isInfinite()) "Error"
        else if (v % 1.0 == 0.0 && kotlin.math.abs(v) < 1e12) v.toLong().toString()
        else String.format("%.6f", v).trimEnd('0').trimEnd('.')
    }

    fun applyOp(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        "^" -> a.pow(b)
        else -> b
    }

    fun press(key: String) {
        val cur = display.toDoubleOrNull() ?: 0.0
        when (key) {
            "C" -> { display = "0"; accumulator = null; pendingOp = null; resetOnNext = false }
            "CE" -> display = "0"
            "⌫" -> display = if (display.length > 1) display.dropLast(1) else "0"
            "±" -> display = fmt(-cur)
            "MC" -> memory = 0.0
            "MR" -> { display = fmt(memory); resetOnNext = true }
            "MS" -> memory = cur
            "M+" -> memory += cur
            "√" -> { display = fmt(sqrt(cur)); resetOnNext = true }
            "x²" -> { display = fmt(cur * cur); resetOnNext = true }
            "sin" -> { display = fmt(sin(Math.toRadians(cur))); resetOnNext = true }
            "cos" -> { display = fmt(cos(Math.toRadians(cur))); resetOnNext = true }
            "1/x" -> { display = fmt(if (cur == 0.0) Double.NaN else 1.0 / cur); resetOnNext = true }
            "+", "-", "×", "÷", "^" -> {
                accumulator = if (accumulator != null && pendingOp != null && !resetOnNext) {
                    applyOp(accumulator!!, cur, pendingOp!!)
                } else cur
                pendingOp = key
                display = fmt(accumulator!!)
                resetOnNext = true
            }
            "=" -> {
                if (accumulator != null && pendingOp != null) {
                    val res = applyOp(accumulator!!, cur, pendingOp!!)
                    display = fmt(res)
                    accumulator = null
                    pendingOp = null
                    resetOnNext = true
                }
            }
            "." -> {
                if (resetOnNext) { display = "0."; resetOnNext = false }
                else if (!display.contains(".")) display += "."
            }
            else -> {
                display = if (display == "0" || resetOnNext || display == "Error") {
                    resetOnNext = false
                    key
                } else display + key
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (palette.isDark) Color(0xFF1E293B) else Color(0xFFD9E4F1))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (memory != 0.0) "M" else "", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accentHex)
            TextButton(onClick = { scientific = !scientific }) {
                Text(if (scientific) "Standard View" else "Scientific View", fontSize = 11.sp)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFEBF3FC), Color.White)))
                .border(1.dp, Color(0xFF8E9FB2), RoundedCornerShape(4.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(horizontalAlignment = Alignment.End) {
                if (pendingOp != null && accumulator != null) {
                    Text("${fmt(accumulator!!)} $pendingOp", fontSize = 11.sp, color = Color(0xFF64748B))
                }
                Text(display, fontFamily = AeroMonoFamily, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), maxLines = 1)
            }
        }
        val rows = buildList {
            add(listOf("MC", "MR", "MS", "M+"))
            if (scientific) add(listOf("√", "x²", "sin", "cos", "^"))
            add(listOf("CE", "C", "⌫", "÷"))
            add(listOf("7", "8", "9", "×"))
            add(listOf("4", "5", "6", "-"))
            add(listOf("1", "2", "3", "+"))
            add(listOf("±", "0", ".", "="))
        }
        rows.forEach { r ->
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                r.forEach { k ->
                    val isEq = k == "="
                    val isOp = k in listOf("+", "-", "×", "÷", "^")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when {
                                    isEq -> Color(0xFF2B7DC4)
                                    isOp -> Color(0xFFCFDFEE)
                                    else -> Color(0xFFF6F9FC)
                                }
                            )
                            .border(1.dp, Color(0xFF8CA0B5), RoundedCornerShape(4.dp))
                            .clickable { press(k) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = k,
                            fontFamily = AeroSansFamily,
                            fontSize = if (k.length > 2) 11.sp else 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isEq) Color.White else Color(0xFF0F172A)
                        )
                    }
                }
            }
        }
    }
}

private data class StrokeLine(val points: List<Offset>, val color: Color, val width: Float)

@Composable
fun PaintApp(
    palette: AeroGlassPalette,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val strokes = remember { mutableStateListOf<StrokeLine>() }
    var currentColor by remember { mutableStateOf(Color(0xFF1E3A8A)) }
    var brushWidth by remember { mutableFloatStateOf(6f) }
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    val colors = listOf(Color.Black, Color(0xFFDC2626), Color(0xFFEA580C), Color(0xFFEAB308), Color(0xFF16A34A), Color(0xFF0284C7), Color(0xFF1E3A8A), Color(0xFF9333EA), Color.White)

    Column(modifier = Modifier.fillMaxSize().background(palette.sidebarBg)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }) {
                    Icon(Icons.Filled.Undo, "Undo", tint = palette.textPrimary)
                }
                IconButton(onClick = { strokes.clear() }) {
                    Icon(Icons.Filled.Delete, "Clear canvas", tint = palette.textPrimary)
                }
                IconButton(onClick = {
                    val bmp = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)
                    val c = android.graphics.Canvas(bmp)
                    c.drawColor(android.graphics.Color.WHITE)
                    strokes.forEach { s ->
                        val p = AndroidPaint().apply {
                            color = s.color.toArgb()
                            strokeWidth = s.width
                            style = AndroidPaint.Style.STROKE
                            strokeCap = AndroidPaint.Cap.ROUND
                            isAntiAlias = true
                        }
                        for (i in 1 until s.points.size) {
                            c.drawLine(s.points[i - 1].x, s.points[i - 1].y, s.points[i].x, s.points[i].y, p)
                        }
                    }
                    val saved = SystemIntegration.saveBitmapToPictures(context, bmp, "AeroPaint")
                    onNotify(if (saved != null) "Saved ${saved.name} to Pictures" else "Could not save image")
                }) {
                    Icon(Icons.Filled.Save, "Save PNG", tint = palette.accentHex)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                items(colors) { col ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(col)
                            .border(if (col == currentColor) 2.5.dp else 1.dp, if (col == currentColor) palette.accentHex else Color.Gray, CircleShape)
                            .clickable { currentColor = col }
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Brush ${brushWidth.toInt()}px", fontSize = 11.sp, color = palette.textPrimary)
            Slider(value = brushWidth, onValueChange = { brushWidth = it }, valueRange = 2f..28f, modifier = Modifier.weight(1f).padding(start = 8.dp))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White)
                .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(4.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentColor, brushWidth) {
                        detectDragGestures(
                            onDragStart = { start -> activePoints = listOf(start) },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints = activePoints + change.position
                            },
                            onDragEnd = {
                                if (activePoints.size > 1) strokes.add(StrokeLine(activePoints, currentColor, brushWidth))
                                activePoints = emptyList()
                            }
                        )
                    }
            ) {
                strokes.forEach { s ->
                    drawStrokePath(s.points, s.color, s.width)
                }
                if (activePoints.size > 1) {
                    drawStrokePath(activePoints, currentColor, brushWidth)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStrokePath(points: List<Offset>, color: Color, width: Float) {
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
    }
    drawPath(path, color = color, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
fun PhotoViewerApp(
    files: List<VirtualFileItem>,
    initialFileId: String?,
    palette: AeroGlassPalette,
    onSetWallpaperUri: (String) -> Unit,
    onImportImage: (Uri, String) -> Unit,
    onNotify: (String) -> Unit
) {
    val images = remember(files) { files.filter { !it.inRecycleBin && it.mimeType.startsWith("image/") } }
    var idx by remember(initialFileId, images.size) {
        val found = images.indexOfFirst { it.id == initialFileId }
        mutableIntStateOf(if (found >= 0) found else 0)
    }
    var scale by remember { mutableFloatStateOf(1f) }
    var rotation by remember { mutableFloatStateOf(0f) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onImportImage(uri, "Photo_${System.currentTimeMillis() % 10000}.jpg")
            onNotify("Added photo to Pictures library")
        }
    }
    val current = images.getOrNull(idx)

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFEEF3F8))) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF1F2937))
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 4f)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (current != null) {
                val mod = Modifier.fillMaxSize().graphicsLayer(scaleX = scale, scaleY = scale, rotationZ = rotation)
                when {
                    current.externalUri != null -> AsyncImage(model = Uri.parse(current.externalUri), contentDescription = current.name, contentScale = ContentScale.Fit, modifier = mod)
                    current.drawableName == "img_wallpaper_aurora" -> Image(painterResource(R.drawable.img_wallpaper_aurora), current.name, contentScale = ContentScale.Fit, modifier = mod)
                    current.drawableName == "img_wallpaper_meadow" -> Image(painterResource(R.drawable.img_wallpaper_meadow), current.name, contentScale = ContentScale.Fit, modifier = mod)
                    else -> Image(painterResource(R.drawable.img_wallpaper_twilight), current.name, contentScale = ContentScale.Fit, modifier = mod)
                }
            } else {
                Text("No images found. Tap Add Photo below.", color = Color.White, fontSize = 13.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().background(palette.sidebarBg).padding(vertical = 4.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { if (images.isNotEmpty()) { idx = (idx - 1 + images.size) % images.size; scale = 1f; rotation = 0f } }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Previous", tint = palette.textPrimary)
            }
            IconButton(onClick = { rotation = (rotation + 90f) % 360f }) {
                Icon(Icons.Filled.RotateRight, "Rotate", tint = palette.textPrimary)
            }
            IconButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                Icon(Icons.Filled.AddPhotoAlternate, "Open photo", tint = palette.accentHex)
            }
            IconButton(onClick = {
                current?.externalUri?.let {
                    onSetWallpaperUri(it)
                    onNotify("Wallpaper updated!")
                } ?: onNotify("Switch wallpapers in Personalization")
            }) {
                Icon(Icons.Filled.Wallpaper, "Set as wallpaper", tint = palette.textPrimary)
            }
            IconButton(onClick = { if (images.isNotEmpty()) { idx = (idx + 1) % images.size; scale = 1f; rotation = 0f } }) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, "Next", tint = palette.textPrimary)
            }
        }
    }
}

@Composable
fun SnippingToolApp(palette: AeroGlassPalette, onNotify: (String) -> Unit) {
    var mode by remember { mutableStateOf("Rectangular Snip") }
    var lastSnip by remember { mutableStateOf<String?>(null) }
    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Snipping Tool", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.accentHex)
        Text("Choose a capture mode and click New Snip. Android system screenshots remain available via hardware keys.", fontSize = 12.sp, color = palette.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Rectangular Snip", "Window Snip", "Full-screen Snip").forEach { m ->
                OutlinedButton(onClick = { mode = m }) { Text(if (mode == m) "● ${m.split(" ").first()}" else m.split(" ").first(), fontSize = 11.sp) }
            }
        }
        Button(onClick = {
            lastSnip = "Captured $mode preview note at ${System.currentTimeMillis() % 10000}"
            onNotify("$mode ready — use Android screenshot or Paint to annotate")
        }) {
            Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("New Snip")
        }
        lastSnip?.let {
            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(palette.sidebarBg).padding(12.dp)) {
                Text(it, fontSize = 12.sp, color = palette.textPrimary)
            }
        }
    }
}

@Composable
fun SoundRecorderApp(palette: AeroGlassPalette, onNotify: (String) -> Unit) {
    val context = LocalContext.current
    var hasMic by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    var recording by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }
    var lastFile by remember { mutableStateOf<File?>(null) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMic = granted
        if (!granted) onNotify("Microphone permission denied")
    }

    LaunchedEffect(recording) {
        while (recording) {
            delay(1000)
            seconds += 1
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { recorder?.stop(); recorder?.release() }
            runCatching { player?.release() }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Mic, null, tint = if (recording) Color(0xFFDC2626) else palette.accentHex, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(8.dp))
        Text("%02d:%02d".format(seconds / 60, seconds % 60), fontFamily = AeroMonoFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
        Spacer(Modifier.height(14.dp))
        if (!hasMic) {
            Button(onClick = { permLauncher.launch(Manifest.permission.RECORD_AUDIO) }) {
                Text("Grant Microphone Permission")
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {
                    if (!recording) {
                        val outFile = File(context.cacheDir, "aero_rec_${System.currentTimeMillis()}.m4a")
                        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
                        runCatching {
                            r.setAudioSource(MediaRecorder.AudioSource.MIC)
                            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                            r.setOutputFile(outFile.absolutePath)
                            r.prepare()
                            r.start()
                            recorder = r
                            lastFile = outFile
                            seconds = 0
                            recording = true
                        }.onFailure { onNotify("Recording failed on this device") }
                    } else {
                        runCatching { recorder?.stop(); recorder?.release() }
                        recorder = null
                        recording = false
                        onNotify("Saved audio clip (${seconds}s)")
                    }
                }) {
                    Icon(if (recording) Icons.Filled.Stop else Icons.Filled.Mic, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (recording) "Stop" else "Start Recording")
                }
                if (!recording && lastFile != null) {
                    OutlinedButton(onClick = {
                        runCatching {
                            player?.release()
                            player = MediaPlayer().apply {
                                setDataSource(lastFile!!.absolutePath)
                                prepare()
                                start()
                            }
                        }
                    }) {
                        Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(16.dp))
                        Text("Play")
                    }
                }
            }
        }
    }
}

@Composable
fun MediaPlayerApp(
    palette: AeroGlassPalette,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var playlist by remember { mutableStateOf<List<Pair<String, Uri>>>(emptyList()) }
    var currentIdx by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf(false) }
    var shuffle by remember { mutableStateOf(false) }
    var positionMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(1) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            var name = "Audio Track"
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) name = c.getString(idx) ?: name
                }
            }
            playlist = playlist + (name to uri)
            onNotify("Added $name to Now Playing")
        }
    }

    fun playAt(index: Int) {
        val item = playlist.getOrNull(index) ?: return
        runCatching {
            mediaPlayer?.release()
            val mp = MediaPlayer().apply {
                setDataSource(context, item.second)
                prepare()
                isLooping = repeat
                start()
                setOnCompletionListener {
                    if (!repeat && playlist.isNotEmpty()) {
                        val next = if (shuffle) (playlist.indices).random() else (index + 1) % playlist.size
                        currentIdx = next
                        playAt(next)
                    }
                }
            }
            mediaPlayer = mp
            currentIdx = index
            durationMs = mp.duration.coerceAtLeast(1)
            isPlaying = true
        }.onFailure { onNotify("Could not play selected media") }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            mediaPlayer?.let {
                if (it.isPlaying) positionMs = it.currentPosition
            }
            delay(400)
        }
    }

    DisposableEffect(Unit) {
        onDispose { runCatching { mediaPlayer?.release() } }
    }

    Column(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0A2444), Color(0xFF0F172A))))) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(96.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0C4A6E)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(48.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = playlist.getOrNull(currentIdx)?.first ?: "Windows Media Player",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (playlist.isEmpty()) "Tap Open Media to play audio files from device" else "${currentIdx + 1} of ${playlist.size}",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = { picker.launch(arrayOf("audio/*")) }) {
                    Text("Open Local Audio File", fontSize = 12.sp)
                }
            }
        }
        Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF08192D)).padding(10.dp)) {
            Slider(
                value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                onValueChange = { frac ->
                    val seek = (frac * durationMs).toInt()
                    mediaPlayer?.seekTo(seek)
                    positionMs = seek
                }
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { shuffle = !shuffle }) { Icon(Icons.Filled.Shuffle, "Shuffle", tint = if (shuffle) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.6f)) }
                IconButton(onClick = { if (playlist.isNotEmpty()) playAt((currentIdx - 1 + playlist.size) % playlist.size) }) { Icon(Icons.Filled.SkipPrevious, "Previous", tint = Color.White) }
                IconButton(onClick = {
                    if (mediaPlayer == null && playlist.isNotEmpty()) playAt(currentIdx)
                    else if (isPlaying) { mediaPlayer?.pause(); isPlaying = false }
                    else { mediaPlayer?.start(); isPlaying = true }
                }) {
                    Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, "Play/Pause", tint = Color(0xFF38BDF8), modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = { mediaPlayer?.pause(); mediaPlayer?.seekTo(0); positionMs = 0; isPlaying = false }) { Icon(Icons.Filled.Stop, "Stop", tint = Color.White) }
                IconButton(onClick = { if (playlist.isNotEmpty()) playAt((currentIdx + 1) % playlist.size) }) { Icon(Icons.Filled.SkipNext, "Next", tint = Color.White) }
                IconButton(onClick = { repeat = !repeat; mediaPlayer?.isLooping = repeat }) { Icon(Icons.Filled.Repeat, "Repeat", tint = if (repeat) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.6f)) }
            }
        }
    }
}
