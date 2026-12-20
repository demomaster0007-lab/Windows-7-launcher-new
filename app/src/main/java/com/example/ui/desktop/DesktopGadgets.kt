package com.example.ui.desktop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DeviceTelemetry
import com.example.data.GadgetItem
import com.example.data.GadgetType
import com.example.ui.theme.AeroMonoFamily
import com.example.ui.theme.AeroSansFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DesktopGadgetCard(
    gadget: GadgetItem,
    telemetry: DeviceTelemetry,
    slideshowIndex: Int,
    onMove: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    onUpdateNote: (String) -> Unit,
    onRemove: () -> Unit
) {
    val density = LocalDensity.current
    var showChrome by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    with(density) { gadget.xDp.dp.toPx() }.roundToInt(),
                    with(density) { gadget.yDp.dp.toPx() }.roundToInt()
                )
            }
            .width(gadget.widthDp.dp)
            .height(gadget.heightDp.dp)
            .pointerInput(gadget.id) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val dx = with(density) { dragAmount.x.toDp().value }
                    val dy = with(density) { dragAmount.y.toDp().value }
                    onMove(dx, dy)
                }
            }
            .clickable { showChrome = !showChrome }
    ) {
        val shape = RoundedCornerShape(if (gadget.type == GadgetType.ANALOG_CLOCK) 80.dp else 10.dp)
        val bg = when (gadget.type) {
            GadgetType.NOTES -> Color(0xFFFFF49E).copy(alpha = 0.96f)
            GadgetType.CALENDAR -> Color(0xFFE65100).copy(alpha = 0.92f)
            else -> Color(0xCC0D1B2A)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(if (gadget.type == GadgetType.ANALOG_CLOCK) 8.dp else 6.dp, shape)
                .clip(shape)
                .background(bg)
                .border(1.dp, Color.White.copy(alpha = 0.45f), shape)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            when (gadget.type) {
                GadgetType.ANALOG_CLOCK -> AnalogClockGadget()
                GadgetType.DIGITAL_CLOCK -> DigitalClockGadget()
                GadgetType.CALENDAR -> CalendarGadget()
                GadgetType.SYSTEM_MONITOR -> SystemMonitorGadget(telemetry)
                GadgetType.BATTERY -> BatteryGadget(telemetry)
                GadgetType.WEATHER -> WeatherGadget(gadget.cityLabel)
                GadgetType.NOTES -> NotesGadget(gadget.noteText, onUpdateNote)
                GadgetType.SLIDESHOW -> SlideshowGadget(slideshowIndex)
                GadgetType.MUSIC -> MusicMiniGadget()
                GadgetType.COUNTDOWN -> CountdownGadget()
            }
        }

        if (showChrome) {
            // Remove gadget button
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .minimumInteractiveComponentSize()
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE04343))
                    .border(1.dp, Color.White, CircleShape)
                    .clickable(onClickLabel = "Remove gadget", onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
            }
            // Resize handle
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .minimumInteractiveComponentSize()
                    .size(18.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.7f))
                    .pointerInput(gadget.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val dw = with(density) { dragAmount.x.toDp().value }
                            val dh = with(density) { dragAmount.y.toDp().value }
                            onResize(dw, dh)
                        }
                    }
            )
        }
    }
}

@Composable
private fun AnalogClockGadget() {
    var cal by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            cal = Calendar.getInstance()
            delay(1000)
        }
    }
    val sec = cal.get(Calendar.SECOND)
    val min = cal.get(Calendar.MINUTE) + sec / 60f
    val hour = (cal.get(Calendar.HOUR) % 12) + min / 60f

    Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)

        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF1F2937), Color(0xFF0B1120))),
            radius = r,
            center = c
        )
        drawCircle(color = Color.White.copy(alpha = 0.65f), radius = r, center = c, style = Stroke(2.5f))

        // Hour ticks
        for (i in 0 until 12) {
            val angle = (i * 30 - 90) * PI / 180.0
            val start = Offset(c.x + (r * 0.78f * cos(angle)).toFloat(), c.y + (r * 0.78f * sin(angle)).toFloat())
            val end = Offset(c.x + (r * 0.90f * cos(angle)).toFloat(), c.y + (r * 0.90f * sin(angle)).toFloat())
            drawLine(Color.White.copy(alpha = 0.85f), start, end, strokeWidth = if (i % 3 == 0) 3.5f else 1.8f, cap = StrokeCap.Round)
        }

        // Hour hand
        val hAngle = (hour * 30 - 90) * PI / 180.0
        drawLine(Color.White, c, Offset(c.x + (r * 0.5f * cos(hAngle)).toFloat(), c.y + (r * 0.5f * sin(hAngle)).toFloat()), strokeWidth = 4.5f, cap = StrokeCap.Round)
        // Minute hand
        val mAngle = (min * 6 - 90) * PI / 180.0
        drawLine(Color(0xFFE0F2FE), c, Offset(c.x + (r * 0.72f * cos(mAngle)).toFloat(), c.y + (r * 0.72f * sin(mAngle)).toFloat()), strokeWidth = 3f, cap = StrokeCap.Round)
        // Second hand
        val sAngle = (sec * 6 - 90) * PI / 180.0
        drawLine(Color(0xFF38BDF8), c, Offset(c.x + (r * 0.82f * cos(sAngle)).toFloat(), c.y + (r * 0.82f * sin(sAngle)).toFloat()), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawCircle(Color(0xFF38BDF8), radius = 4.5f, center = c)
    }
}

@Composable
private fun DigitalClockGadget() {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(now)),
            fontFamily = AeroMonoFamily,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF7DD3FC)
        )
        Text(
            text = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(now)),
            fontFamily = AeroSansFamily,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun CalendarGadget() {
    val now = remember { Date() }
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(now).uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.9f)
        )
        Text(
            text = SimpleDateFormat("d", Locale.getDefault()).format(now),
            fontFamily = AeroSansFamily,
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = SimpleDateFormat("EEEE", Locale.getDefault()).format(now),
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun SystemMonitorGadget(telemetry: DeviceTelemetry) {
    val ramPct = (telemetry.usedRamPercent * 100).toInt().coerceIn(0, 100)
    val cpuEst = ((ramPct * 0.65f + (telemetry.cpuCores * 2)) % 88).toInt().coerceIn(8, 95)
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("CPU & RAM", fontSize = 10.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MiniGauge(label = "CPU", percent = cpuEst, color = Color(0xFF38BDF8))
            MiniGauge(label = "RAM", percent = ramPct, color = Color(0xFF34D399))
        }
        Text(
            text = "${telemetry.availableRamMb} MB free",
            fontFamily = AeroMonoFamily,
            fontSize = 9.sp,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun MiniGauge(label: String, percent: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color.White.copy(alpha = 0.16f),
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    style = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = color,
                    startAngle = 140f,
                    sweepAngle = 260f * (percent / 100f),
                    useCenter = false,
                    style = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Text("$percent%", fontFamily = AeroMonoFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Text(label, fontSize = 9.sp, color = Color.White.copy(alpha = 0.78f))
    }
}

@Composable
private fun BatteryGadget(telemetry: DeviceTelemetry) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (telemetry.isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryStd,
            contentDescription = null,
            tint = if (telemetry.batteryPercent > 20) Color(0xFF4ADE80) else Color(0xFFF87171),
            modifier = Modifier.size(30.dp)
        )
        Text("${telemetry.batteryPercent}%", fontFamily = AeroMonoFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(
            text = if (telemetry.isCharging) "Charging · ${telemetry.batteryTempC}°C" else "On Battery · ${telemetry.batteryTempC}°C",
            fontSize = 10.sp,
            color = Color(0xFFCBD5E1)
        )
    }
}

@Composable
private fun WeatherGadget(cityLabel: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.WbSunny, contentDescription = null, tint = Color(0xFFFDE047), modifier = Modifier.size(32.dp))
        Text("Offline Mode", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        Text(
            text = "$cityLabel\nConnect later for live weather",
            fontSize = 9.sp,
            color = Color(0xFFCBD5E1),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun NotesGadget(noteText: String, onUpdate: (String) -> Unit) {
    BasicTextField(
        value = noteText,
        onValueChange = onUpdate,
        textStyle = TextStyle(fontFamily = AeroSansFamily, fontSize = 12.sp, color = Color(0xFF1F2937)),
        modifier = Modifier.fillMaxSize().padding(2.dp)
    )
}

@Composable
private fun SlideshowGadget(slideshowIndex: Int) {
    val res = when (slideshowIndex % 3) {
        0 -> R.drawable.img_wallpaper_aurora
        1 -> R.drawable.img_wallpaper_meadow
        else -> R.drawable.img_wallpaper_twilight
    }
    Image(
        painter = painterResource(res),
        contentDescription = "Photo slideshow",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp))
    )
}

@Composable
private fun MusicMiniGadget() {
    var playing by remember { mutableStateOf(false) }
    var trackIdx by remember { mutableIntStateOf(0) }
    val tracks = listOf("Ready for local audio", "Open Media Player", "Add songs via Explorer")
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("MEDIA MINI-PLAYER", fontSize = 9.sp, color = Color(0xFF7DD3FC), fontWeight = FontWeight.Bold)
        Text(tracks[trackIdx], fontSize = 11.sp, color = Color.White, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0xFF0284C7)).clickable { playing = !playing },
                contentAlignment = Alignment.Center
            ) {
                Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = "Play/Pause", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Box(
                modifier = Modifier.size(30.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).clickable { trackIdx = (trackIdx + 1) % tracks.size },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun CountdownGadget() {
    var remainingSec by remember { mutableIntStateOf(300) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && remainingSec > 0) {
            delay(1000)
            remainingSec -= 1
        }
        if (remainingSec == 0) running = false
    }
    val mm = remainingSec / 60
    val ss = remainingSec % 60
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("COUNTDOWN", fontSize = 9.sp, color = Color(0xFFFDE68A), fontWeight = FontWeight.Bold)
        Text("%02d:%02d".format(mm, ss), fontFamily = AeroMonoFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFF0284C7)).clickable { running = !running },
                contentAlignment = Alignment.Center
            ) {
                Icon(if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = "Start/Pause", tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).clickable { running = false; remainingSec = 300 },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Reset", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}
