package com.example.ui.apps

import android.provider.Settings
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AeroGlassPalette
import com.example.data.DesktopWindow
import com.example.data.DeviceTelemetry
import com.example.data.InstalledAppInfo
import com.example.data.SystemIntegration
import com.example.ui.desktop.AeroAppIcon
import com.example.ui.desktop.AndroidPackageIcon
import com.example.ui.theme.AeroMonoFamily
import com.example.ui.theme.AeroSansFamily
import kotlinx.coroutines.delay

@Composable
fun TaskManagerApp(
    windows: List<DesktopWindow>,
    telemetry: DeviceTelemetry,
    installedApps: List<InstalledAppInfo>,
    palette: AeroGlassPalette,
    onFocusWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit,
    onLaunchAndroidApp: (InstalledAppInfo) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val ramHistory = remember { mutableStateListOf<Float>().apply { repeat(20) { add(telemetry.usedRamPercent) } } }

    LaunchedEffect(telemetry.usedRamPercent) {
        ramHistory.add(telemetry.usedRamPercent)
        if (ramHistory.size > 24) ramHistory.removeAt(0)
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg)) {
        TabRow(selectedTabIndex = tabIndex) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Tasks", fontSize = 11.sp) })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Performance", fontSize = 11.sp) })
            Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("Apps", fontSize = 11.sp) })
        }
        when (tabIndex) {
            0 -> {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(windows) { w ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(palette.sidebarBg)
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AeroAppIcon(w.appId, size = 24.dp)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(w.title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
                                Text(if (w.isMinimized) "Minimized" else "Running", fontSize = 10.sp, color = palette.textSecondary)
                            }
                            TextButton(onClick = { onFocusWindow(w.id) }) { Text("Switch", fontSize = 10.sp) }
                            IconButton(onClick = { onCloseWindow(w.id) }) { Icon(Icons.Filled.Close, "End task", tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp)) }
                        }
                    }
                }
            }
            1 -> {
                Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Memory Usage History (${(telemetry.usedRamPercent * 100).toInt()}%)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = palette.accentHex)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0A1410))
                            .border(1.dp, Color(0xFF16A34A))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                            // Classic green grid
                            for (i in 1..4) {
                                val y = size.height * i / 5f
                                drawLine(Color(0x3316A34A), Offset(0f, y), Offset(size.width, y), 1f)
                            }
                            if (ramHistory.size > 1) {
                                val path = Path()
                                ramHistory.forEachIndexed { idx, value ->
                                    val x = size.width * idx / (ramHistory.size - 1).coerceAtLeast(1)
                                    val y = size.height * (1f - value.coerceIn(0f, 1f))
                                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(path, Color(0xFF4ADE80), style = Stroke(2.2f))
                            }
                        }
                    }
                    Text("RAM: ${telemetry.totalRamMb - telemetry.availableRamMb} MB used / ${telemetry.totalRamMb} MB", fontFamily = AeroMonoFamily, fontSize = 11.sp, color = palette.textPrimary)
                    LinearProgressIndicator(progress = { telemetry.usedRamPercent }, modifier = Modifier.fillMaxWidth())
                    HorizontalDivider()
                    Text("CPU: ${telemetry.processorInfo}", fontSize = 12.sp, color = palette.textPrimary)
                    Text("Device: ${telemetry.deviceName} · ${telemetry.androidVersion}", fontSize = 12.sp, color = palette.textSecondary)
                }
            }
            2 -> {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(installedApps) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(palette.sidebarBg)
                                .clickable { onLaunchAndroidApp(app) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AndroidPackageIcon(app.packageName, size = 26.dp)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.label, fontSize = 12.sp, color = palette.textPrimary)
                                Text(app.packageName, fontSize = 10.sp, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkCenterApp(telemetry: DeviceTelemetry, palette: AeroGlassPalette) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Network and Sharing Center", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.accentHex)
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(palette.sidebarBg).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Wifi, null, tint = if (telemetry.wifiConnected) Color(0xFF16A34A) else Color(0xFF64748B), modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Wi-Fi: ${if (telemetry.wifiConnected) "Connected" else "Disconnected"}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = palette.textPrimary)
                Text(if (telemetry.internetConnected) "Internet access available" else "Offline / local only", fontSize = 11.sp, color = palette.textSecondary)
            }
            OutlinedButton(onClick = { SystemIntegration.openSystemSettings(context, Settings.ACTION_WIFI_SETTINGS) }) {
                Text("Settings", fontSize = 11.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(palette.sidebarBg).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Bluetooth, null, tint = if (telemetry.bluetoothEnabled) Color(0xFF2563EB) else Color(0xFF64748B), modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Bluetooth: ${if (telemetry.bluetoothEnabled) "Enabled" else "Off"}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = palette.textPrimary)
                Text("Manage nearby audio & file-sharing devices", fontSize = 11.sp, color = palette.textSecondary)
            }
            OutlinedButton(onClick = { SystemIntegration.openSystemSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS) }) {
                Text("Open", fontSize = 11.sp)
            }
        }
        OutlinedButton(onClick = { SystemIntegration.openSystemSettings(context, Settings.ACTION_WIRELESS_SETTINGS) }) {
            Icon(Icons.Filled.OpenInNew, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Android Network Settings")
        }
    }
}

@Composable
fun AppsDrawerApp(
    installedApps: List<InstalledAppInfo>,
    palette: AeroGlassPalette,
    onRefresh: () -> Unit,
    onLaunch: (InstalledAppInfo) -> Unit,
    onPinToDesktop: (InstalledAppInfo) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(installedApps, query) {
        if (query.isBlank()) installedApps else installedApps.filter { it.label.contains(query, ignoreCase = true) }
    }
    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search installed Android apps", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRefresh) { Text("Refresh", fontSize = 11.sp) }
        }
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            Text("No external Android apps found. Tap Refresh to scan installed launcher apps.", fontSize = 12.sp, color = palette.textSecondary, modifier = Modifier.padding(12.dp))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 86.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.sidebarBg)
                            .clickable { onLaunch(app) }
                            .padding(8.dp)
                    ) {
                        AndroidPackageIcon(app.packageName, size = 38.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(app.label, fontSize = 10.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        Row {
                            IconButton(onClick = { onPinToDesktop(app) }) {
                                Icon(Icons.Filled.AddToHomeScreen, "Add to desktop", tint = palette.accentHex, modifier = Modifier.size(14.dp))
                            }
                            IconButton(onClick = { SystemIntegration.openAppInfo(context, app.packageName) }) {
                                Icon(Icons.Filled.Info, "App info", tint = palette.textSecondary, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DevicesPrintersApp(telemetry: DeviceTelemetry, palette: AeroGlassPalette) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Devices and Printers", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.accentHex)
        DeviceRow(Icons.Filled.Devices, telemetry.deviceName, "Android smartphone host · ${telemetry.androidVersion}", palette)
        DeviceRow(Icons.Filled.Headphones, "Android Audio Output", "Media volume ${telemetry.volumePercent}%", palette)
        DeviceRow(Icons.Filled.Bluetooth, "Bluetooth Radio", if (telemetry.bluetoothEnabled) "Active" else "Off", palette)
        Button(onClick = { SystemIntegration.openSystemSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS) }) {
            Text("Pair Bluetooth Device")
        }
    }
}

@Composable
private fun DeviceRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, sub: String, palette: AeroGlassPalette) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(palette.sidebarBg).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = palette.accentHex, modifier = Modifier.size(30.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Text(sub, fontSize = 11.sp, color = palette.textSecondary)
        }
    }
}

@Composable
fun MagnifierApp(settingsScale: Float, onScaleChange: (Float) -> Unit, palette: AeroGlassPalette) {
    var zoom by remember(settingsScale) { mutableFloatStateOf(settingsScale) }
    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Filled.ZoomIn, null, tint = palette.accentHex, modifier = Modifier.size(36.dp))
        Text("Desktop Display Scale: ${(zoom * 100).toInt()}%", fontFamily = AeroMonoFamily, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
        Slider(value = zoom, onValueChange = { zoom = it }, valueRange = 0.85f..1.35f)
        Button(onClick = { onScaleChange(zoom) }) { Text("Apply Scaling") }
    }
}

@Composable
fun HelpSupportApp(palette: AeroGlassPalette) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Help, null, tint = palette.accentHex, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(8.dp))
                Text("Aero7 Help and Support", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.accentHex)
            }
        }
        item { HelpCard("Set as Default Launcher", "Open Android Settings -> Apps -> Default apps -> Home app and select Aero7 Desktop.", palette) }
        item { HelpCard("Floating Windows & Aero Snap", "Drag any window title bar to move it freely. Drag to the left, right, or top edge on tablets/landscape to Aero Snap. Drag the bottom-right dots to resize.", palette) }
        item { HelpCard("Offline Privacy", "All files, notes, gadgets, profiles, and settings stay strictly offline on your device via local Room storage.", palette) }
        item { HelpCard("Keyboard Shortcuts", "Alt+Tab switches windows · Meta/Win toggles Start Menu · F2 renames selected icon · Delete moves to Recycle Bin · Ctrl+A selects all icons.", palette) }
    }
}

@Composable
private fun HelpCard(title: String, body: String, palette: AeroGlassPalette) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(palette.sidebarBg).padding(12.dp)) {
        Text(title, fontFamily = AeroSansFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = palette.accentHex)
        Spacer(Modifier.height(4.dp))
        Text(body, fontSize = 12.sp, color = palette.textPrimary)
    }
}
