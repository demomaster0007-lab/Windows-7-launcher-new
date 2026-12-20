package com.example.ui.desktop

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AeroGlassPalette
import com.example.data.DesktopAppId
import com.example.data.DesktopSettings
import com.example.data.DesktopWindow
import com.example.data.DeviceTelemetry
import com.example.data.TaskbarAlignment
import com.example.data.TaskbarPosition
import com.example.ui.theme.AeroSansFamily
import com.example.viewmodel.TrayFlyout
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Windows7Taskbar(
    settings: DesktopSettings,
    palette: AeroGlassPalette,
    windows: List<DesktopWindow>,
    activeWindowId: String?,
    currentWorkspace: Int,
    startMenuOpen: Boolean,
    telemetry: DeviceTelemetry,
    notificationCount: Int,
    onStartClick: () -> Unit,
    onTaskbarAppClick: (DesktopAppId) -> Unit,
    onWindowSelect: (String) -> Unit,
    onTrayClick: (TrayFlyout) -> Unit,
    onShowDesktopClick: () -> Unit,
    onAeroPeekToggle: () -> Unit,
    onShowWindowPreviews: (DesktopAppId) -> Unit,
    onSwipeUpAppDrawer: () -> Unit = {},
    onTaskbarLongPress: () -> Unit = {},
    onOpenOverview: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000)
        }
    }
    val timeStr = remember(nowMillis) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateStr = remember(nowMillis) {
        SimpleDateFormat("M/d/yyyy", Locale.getDefault()).format(Date(nowMillis))
    }

    val pinned = remember(settings.pinnedAppsCsv) {
        settings.pinnedAppsCsv.split(",").mapNotNull { name ->
            runCatching { DesktopAppId.valueOf(name) }.getOrNull()
        }
    }
    val wsWindows = remember(windows, currentWorkspace) {
        windows.filter { it.workspace == currentWorkspace }
    }
    val runningAppIds = remember(wsWindows) { wsWindows.map { it.appId }.distinct() }
    val combinedApps = remember(pinned, runningAppIds) {
        (pinned + runningAppIds).distinct()
    }

    val isVertical = settings.taskbarPosition == TaskbarPosition.LEFT || settings.taskbarPosition == TaskbarPosition.RIGHT
    val barThickness = if (settings.taskbarSmallIcons) 46.dp else 54.dp
    val iconSize = if (settings.taskbarSmallIcons) 24.dp else 28.dp

    val glassBg = when {
        palette.isClassic -> Brush.verticalGradient(listOf(Color(0xFFD4D0C8), Color(0xFFC2BDB3)))
        palette.isFluent && palette.isDark -> {
            val a = settings.taskbarTransparency.coerceIn(0.68f, 0.96f)
            Brush.verticalGradient(listOf(Color(0xFF1C2029).copy(alpha = a), Color(0xFF14171F).copy(alpha = a)))
        }
        palette.isFluent -> {
            val a = settings.taskbarTransparency.coerceIn(0.72f, 0.96f)
            Brush.verticalGradient(listOf(Color(0xFFF3F6FA).copy(alpha = a), Color(0xFFE7ECF2).copy(alpha = a)))
        }
        else -> {
            val base = Color(settings.glassColorHex)
            val darkMix = Color(base.red * 0.28f + 0.03f, base.green * 0.32f + 0.05f, base.blue * 0.42f + 0.09f, settings.taskbarTransparency.coerceIn(0.55f, 0.96f))
            val topGlow = Color(base.red * 0.52f + 0.14f, base.green * 0.56f + 0.16f, base.blue * 0.65f + 0.20f, settings.taskbarTransparency.coerceIn(0.55f, 0.96f))
            Brush.verticalGradient(listOf(topGlow, darkMix, darkMix))
        }
    }
    val topBorder = if (palette.isFluent && !palette.isDark) Color(0xFFCBD5E1).copy(alpha = 0.8f) else Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.45f)
    val trayContentColor = if (palette.isClassic || (palette.isFluent && !palette.isDark)) Color(0xFF18181B) else Color.White
    val activePillBg = if (palette.isFluent && !palette.isDark) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.16f)
    val swipeThreshold = (-36f / settings.swipeDrawerSensitivity.coerceIn(0.5f, 2.0f))

    var swipeAcc by remember { mutableFloatStateOf(0f) }

    if (!isVertical) {
        val insetMod = if (settings.taskbarPosition == TaskbarPosition.TOP) {
            Modifier.windowInsetsPadding(WindowInsets.statusBars)
        } else {
            Modifier.windowInsetsPadding(WindowInsets.navigationBars)
        }
        val useFloatingDock = settings.floatingTaskbarDock && palette.isFluent
        val dockShape = RoundedCornerShape(if (useFloatingDock) 16.dp else 0.dp)
        Box(
            modifier = modifier
                .fillMaxWidth()
                .then(insetMod)
                .padding(horizontal = if (useFloatingDock) 10.dp else 0.dp, vertical = if (useFloatingDock) 6.dp else 0.dp)
                .clip(dockShape)
                .background(glassBg)
                .then(
                    if (useFloatingDock) Modifier.border(1.dp, topBorder, dockShape) else Modifier
                )
                .pointerInput(swipeThreshold) {
                    detectVerticalDragGestures(
                        onDragStart = { swipeAcc = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            swipeAcc += dragAmount
                            if (swipeAcc < swipeThreshold) {
                                swipeAcc = 0f
                                onSwipeUpAppDrawer()
                            }
                        }
                    )
                }
                .combinedClickable(
                    onClick = {},
                    onLongClick = onTaskbarLongPress
                )
        ) {
            if (!useFloatingDock) {
                Box(
                    modifier = Modifier
                        .align(if (settings.taskbarPosition == TaskbarPosition.TOP) Alignment.BottomCenter else Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(topBorder)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barThickness)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Main Start + Search + App Icons Cluster (Center / Left / Right!)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = when (settings.taskbarAlignment) {
                        TaskbarAlignment.CENTER -> Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
                        TaskbarAlignment.LEFT -> Arrangement.spacedBy(3.dp, Alignment.Start)
                        TaskbarAlignment.RIGHT -> Arrangement.spacedBy(3.dp, Alignment.End)
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Start Button
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (startMenuOpen) activePillBg else Color.Transparent)
                            .clickable(onClickLabel = "Open Start menu", onClick = onStartClick)
                            .testTag("start_orb_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (palette.isFluent) {
                            FluentStartButtonIcon(size = 24.dp, isPressed = startMenuOpen)
                        } else {
                            Windows7StartOrb(size = 38.dp, isPressed = startMenuOpen)
                        }
                    }

                    // All Apps Drawer quick button
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClickLabel = "Open All Apps drawer", onClick = onSwipeUpAppDrawer)
                            .testTag("taskbar_all_apps_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Apps, contentDescription = "All Apps", tint = trayContentColor, modifier = Modifier.size(21.dp))
                    }

                    // Task View / Desktop Overview button
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClickLabel = "Desktop overview", onClick = onOpenOverview)
                            .testTag("taskbar_overview_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.ViewCarousel, contentDescription = "Task View", tint = trayContentColor, modifier = Modifier.size(20.dp))
                    }

                    // Optional Windows 11 Search icon/pill
                    if (settings.showTaskbarSearch) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(34.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(if (palette.isDark) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.72f))
                                .border(0.7.dp, Color(0xFF94A3B8).copy(alpha = 0.35f), RoundedCornerShape(17.dp))
                                .clickable(onClickLabel = "Search apps and files", onClick = onStartClick)
                                .padding(horizontal = 10.dp)
                                .testTag("taskbar_search_pill"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Search, null, tint = trayContentColor.copy(alpha = 0.75f), modifier = Modifier.size(15.dp))
                                if (!settings.taskbarSmallIcons) {
                                    Text("Search", fontSize = 11.sp, color = trayContentColor.copy(alpha = 0.75f), fontFamily = AeroSansFamily)
                                }
                            }
                        }
                    }

                    // Pinned & Running App Buttons
                    combinedApps.forEach { appId ->
                        val matchingWindows = wsWindows.filter { it.appId == appId }
                        val isRunning = matchingWindows.isNotEmpty()
                        val isActive = matchingWindows.any { it.id == activeWindowId && !it.isMinimized }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(42.dp)
                                .width(42.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isActive) activePillBg else if (isRunning) activePillBg.copy(alpha = 0.4f) else Color.Transparent)
                                .combinedClickable(
                                    onClick = { onTaskbarAppClick(appId) },
                                    onLongClick = { if (isRunning) onShowWindowPreviews(appId) }
                                )
                                .testTag("taskbar_app_${appId.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            AeroAppIcon(appId = appId, size = iconSize)
                            if (isRunning) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 2.dp)
                                        .width(if (isActive) 16.dp else 6.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (isActive) palette.accentHex else trayContentColor.copy(alpha = 0.55f))
                                )
                            }
                        }
                    }
                }

                // Right Cluster: Windows 11 Quick Settings Pill + Clock/Notifications + Show Desktop sliver
                Row(
                    modifier = Modifier.padding(start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Quick Settings Pill (Wi-Fi + Volume + Battery)
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClickLabel = "Open Quick Settings") { onTrayClick(TrayFlyout.QUICK_SETTINGS) }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("tray_quick_settings"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                telemetry.wifiConnected -> Icons.Filled.Wifi
                                telemetry.cellularConnected -> Icons.Filled.SignalCellular4Bar
                                else -> Icons.Filled.WifiOff
                            },
                            contentDescription = "Network",
                            tint = trayContentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Icon(
                            imageVector = if (telemetry.volumePercent == 0) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = "Volume",
                            tint = trayContentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Icon(
                            imageVector = when {
                                telemetry.isCharging -> Icons.Filled.BatteryChargingFull
                                telemetry.batteryPercent <= 15 -> Icons.Filled.BatteryAlert
                                telemetry.batteryPercent >= 90 -> Icons.Filled.BatteryFull
                                else -> Icons.Filled.BatteryStd
                            },
                            contentDescription = "Battery",
                            tint = if (telemetry.batteryPercent <= 15 && !telemetry.isCharging) Color(0xFFDC2626) else trayContentColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // Live Clock & Date -> Notification Center & Calendar
                    Column(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClickLabel = "Open Notifications and Calendar") { onTrayClick(TrayFlyout.CLOCK) }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                            .testTag("tray_clock"),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = timeStr,
                            fontFamily = AeroSansFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = trayContentColor,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = dateStr,
                            fontFamily = AeroSansFamily,
                            fontSize = 9.5.sp,
                            color = trayContentColor.copy(alpha = 0.78f),
                            textAlign = TextAlign.End
                        )
                    }

                    // Show Desktop / Aero Peek sliver
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .width(12.dp)
                            .fillMaxHeight()
                            .padding(start = 2.dp, top = 6.dp, bottom = 6.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(trayContentColor.copy(alpha = 0.14f))
                            .combinedClickable(
                                onClick = onShowDesktopClick,
                                onLongClick = onAeroPeekToggle
                            )
                            .testTag("show_desktop_button")
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier
                .width(barThickness + 4.dp)
                .background(glassBg)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clickable(onClickLabel = "Open Start menu", onClick = onStartClick)
                    .testTag("start_orb_button"),
                contentAlignment = Alignment.Center
            ) {
                if (palette.isFluent) FluentStartButtonIcon(size = 24.dp, isPressed = startMenuOpen)
                else Windows7StartOrb(size = 38.dp, isPressed = startMenuOpen)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                combinedApps.forEach { appId ->
                    val isRunning = wsWindows.any { it.appId == appId }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isRunning) activePillBg else Color.Transparent)
                            .clickable { onTaskbarAppClick(appId) },
                        contentAlignment = Alignment.Center
                    ) {
                        AeroAppIcon(appId = appId, size = 28.dp)
                    }
                }
            }
            Text(
                text = timeStr.replace(" ", "\n"),
                fontSize = 10.sp,
                color = trayContentColor,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clickable { onTrayClick(TrayFlyout.CLOCK) }
                    .padding(vertical = 6.dp)
            )
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(trayContentColor.copy(alpha = 0.2f))
                    .clickable(onClick = onShowDesktopClick)
            )
        }
    }
}
