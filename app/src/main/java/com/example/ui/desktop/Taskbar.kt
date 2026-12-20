package com.example.ui.desktop

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SignalCellular4Bar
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    val iconSize = if (settings.taskbarSmallIcons) 26.dp else 30.dp
    val glassBg = if (palette.isClassic) {
        Brush.verticalGradient(listOf(Color(0xFFD4D0C8), Color(0xFFC2BDB3)))
    } else {
        val base = Color(settings.glassColorHex)
        val darkMix = Color(
            red = base.red * 0.28f + 0.03f,
            green = base.green * 0.32f + 0.05f,
            blue = base.blue * 0.42f + 0.09f,
            alpha = settings.taskbarTransparency.coerceIn(0.55f, 0.96f)
        )
        val topGlow = Color(
            red = base.red * 0.52f + 0.14f,
            green = base.green * 0.56f + 0.16f,
            blue = base.blue * 0.65f + 0.20f,
            alpha = settings.taskbarTransparency.coerceIn(0.55f, 0.96f)
        )
        Brush.verticalGradient(listOf(topGlow, darkMix, darkMix))
    }
    val topBorder = if (palette.isClassic) Color.White else Color.White.copy(alpha = 0.45f)

    if (!isVertical) {
        val insetMod = if (settings.taskbarPosition == TaskbarPosition.TOP) {
            Modifier.windowInsetsPadding(WindowInsets.statusBars)
        } else {
            Modifier.windowInsetsPadding(WindowInsets.navigationBars)
        }
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(glassBg)
                .then(insetMod)
        ) {
            // Luminous top glass hairline
            Box(
                modifier = Modifier
                    .align(if (settings.taskbarPosition == TaskbarPosition.TOP) Alignment.BottomCenter else Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(topBorder)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barThickness)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Iconic Start Orb Button
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clickable(onClickLabel = "Open Start menu", onClick = onStartClick)
                        .testTag("start_orb_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Windows7StartOrb(size = 42.dp, isPressed = startMenuOpen)
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Pinned & Running App Buttons
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    combinedApps.forEach { appId ->
                        val matchingWindows = wsWindows.filter { it.appId == appId }
                        val isRunning = matchingWindows.isNotEmpty()
                        val isActive = matchingWindows.any { it.id == activeWindowId && !it.isMinimized }
                        val btnBg = when {
                            isActive -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.46f), Color.White.copy(alpha = 0.16f)))
                            isRunning -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f)))
                            else -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height((barThickness - 6.dp).coerceAtLeast(42.dp))
                                .width(if (settings.taskbarGroupItems) 46.dp else 54.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(btnBg)
                                .then(
                                    if (isRunning) {
                                        Modifier.border(
                                            1.dp,
                                            if (isActive) Color.White.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.36f),
                                            RoundedCornerShape(4.dp)
                                        )
                                    } else Modifier
                                )
                                .combinedClickable(
                                    onClick = { onTaskbarAppClick(appId) },
                                    onLongClick = { if (isRunning) onShowWindowPreviews(appId) }
                                )
                                .testTag("taskbar_app_${appId.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            AeroAppIcon(appId = appId, size = iconSize)
                            if (matchingWindows.size > 1) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(2.dp)
                                        .size(12.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFF0284C7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${matchingWindows.size}",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            } else if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 1.dp)
                                        .width(20.dp)
                                        .height(2.dp)
                                        .clip(RoundedCornerShape(1.dp))
                                        .background(Color(0xFF7DD3FC))
                                )
                            }
                        }
                    }
                }

                // System Tray / Notification Area
                val trayContentColor = if (palette.isClassic) Color(0xFF111827) else Color.White
                Row(
                    modifier = Modifier.padding(start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TrayIconButton(
                        contentDescription = "Show hidden icons",
                        testTag = "tray_hidden_icons",
                        onClick = { onTrayClick(TrayFlyout.HIDDEN_ICONS) }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowUp,
                            contentDescription = null,
                            tint = trayContentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    TrayIconButton(
                        contentDescription = "Network status",
                        testTag = "tray_network",
                        onClick = { onTrayClick(TrayFlyout.NETWORK) }
                    ) {
                        Icon(
                            imageVector = when {
                                telemetry.wifiConnected -> Icons.Filled.Wifi
                                telemetry.cellularConnected -> Icons.Filled.SignalCellular4Bar
                                else -> Icons.Filled.WifiOff
                            },
                            contentDescription = null,
                            tint = trayContentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    TrayIconButton(
                        contentDescription = "Volume control",
                        testTag = "tray_volume",
                        onClick = { onTrayClick(TrayFlyout.VOLUME) }
                    ) {
                        Icon(
                            imageVector = if (telemetry.volumePercent == 0) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = null,
                            tint = trayContentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    TrayIconButton(
                        contentDescription = "Battery status",
                        testTag = "tray_battery",
                        onClick = { onTrayClick(TrayFlyout.BATTERY) }
                    ) {
                        Icon(
                            imageVector = when {
                                telemetry.isCharging -> Icons.Filled.BatteryChargingFull
                                telemetry.batteryPercent <= 15 -> Icons.Filled.BatteryAlert
                                telemetry.batteryPercent >= 90 -> Icons.Filled.BatteryFull
                                else -> Icons.Filled.BatteryStd
                            },
                            contentDescription = null,
                            tint = if (telemetry.batteryPercent <= 15 && !telemetry.isCharging) Color(0xFFFCA5A5) else trayContentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (notificationCount > 0) {
                        TrayIconButton(
                            contentDescription = "Action Center notifications",
                            testTag = "tray_notifications",
                            onClick = { onTrayClick(TrayFlyout.NOTIFICATIONS) }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Live Clock & Date
                    Column(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(onClickLabel = "Open Clock and Calendar") { onTrayClick(TrayFlyout.CLOCK) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("tray_clock"),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = timeStr,
                            fontFamily = AeroSansFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = trayContentColor,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = dateStr,
                            fontFamily = AeroSansFamily,
                            fontSize = 10.sp,
                            color = trayContentColor.copy(alpha = 0.85f),
                            textAlign = TextAlign.End
                        )
                    }

                    // Iconic far-right Aero Peek "Show Desktop" sliver button
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .width(16.dp)
                            .fillMaxHeight()
                            .padding(start = 2.dp, top = 2.dp, bottom = 2.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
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
        // Vertical taskbar (Left / Right) for landscape tablets & customization
        Column(
            modifier = modifier
                .width(barThickness + 4.dp)
                .fillMaxWidth(0f)
                .background(glassBg)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClickLabel = "Open Start menu", onClick = onStartClick)
                    .testTag("start_orb_button"),
                contentAlignment = Alignment.Center
            ) {
                Windows7StartOrb(size = 40.dp, isPressed = startMenuOpen)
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
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isRunning) Color.White.copy(alpha = 0.25f) else Color.Transparent)
                            .border(
                                if (isRunning) 1.dp else 0.dp,
                                if (isRunning) Color.White.copy(alpha = 0.5f) else Color.Transparent,
                                RoundedCornerShape(4.dp)
                            )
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
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clickable { onTrayClick(TrayFlyout.CLOCK) }
                    .padding(vertical = 6.dp)
            )
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
                    .clickable(onClick = onShowDesktopClick)
            )
        }
    }
}

@Composable
private fun TrayIconButton(
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(26.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClickLabel = contentDescription, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
