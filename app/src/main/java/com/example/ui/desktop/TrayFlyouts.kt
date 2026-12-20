package com.example.ui.desktop

import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AeroGlassPalette
import com.example.data.DesktopAppId
import com.example.data.DesktopSettings
import com.example.data.DeviceTelemetry
import com.example.data.NotificationEntry
import com.example.data.SystemIntegration
import com.example.data.resolveGlassPalette
import com.example.ui.theme.AeroMonoFamily
import com.example.ui.theme.AeroSansFamily
import com.example.viewmodel.TrayFlyout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TrayFlyoutCard(
    flyout: TrayFlyout,
    telemetry: DeviceTelemetry,
    settings: DesktopSettings,
    notifications: List<NotificationEntry>,
    onVolumeChange: (Int) -> Unit,
    onPowerPlanChange: (String) -> Unit,
    onOpenApp: (DesktopAppId) -> Unit,
    onClearNotifications: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    palette: AeroGlassPalette = resolveGlassPalette(settings),
    onBrightnessChange: (Int) -> Unit = {},
    onToggleTheme: () -> Unit = {},
    onToggleFreeform: () -> Unit = {}
) {
    if (flyout == TrayFlyout.NONE) return
    val context = LocalContext.current
    val surfaceColor = if (palette.isDark) Color(0xEE1E293B) else Color(0xF5F8FAFC)
    val cardBorder = if (palette.isDark) Color.White.copy(alpha = 0.16f) else Color(0xFF0F172A).copy(alpha = 0.14f)
    val tileInactive = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0).copy(alpha = 0.72f)
    val primaryText = palette.textPrimary
    val secondaryText = palette.textSecondary

    Column(
        modifier = modifier
            .width(304.dp)
            .shadow(22.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceColor)
            .border(1.dp, cardBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        when (flyout) {
            TrayFlyout.QUICK_SETTINGS -> {
                Text(
                    text = "Quick Settings",
                    fontFamily = AeroSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = primaryText
                )
                Spacer(Modifier.height(10.dp))

                // Row 1: Wi-Fi, Bluetooth, Airplane
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickSettingTile(
                        icon = Icons.Filled.Wifi,
                        label = "Wi-Fi",
                        active = telemetry.wifiConnected,
                        accent = palette.accentHex,
                        inactiveBg = tileInactive,
                        textColor = primaryText,
                        modifier = Modifier.weight(1f).testTag("qs_wifi")
                    ) {
                        SystemIntegration.openSystemSettings(context, Settings.ACTION_WIFI_SETTINGS)
                    }
                    QuickSettingTile(
                        icon = Icons.Filled.Bluetooth,
                        label = "Bluetooth",
                        active = telemetry.bluetoothEnabled,
                        accent = palette.accentHex,
                        inactiveBg = tileInactive,
                        textColor = primaryText,
                        modifier = Modifier.weight(1f).testTag("qs_bt")
                    ) {
                        SystemIntegration.openSystemSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS)
                    }
                    QuickSettingTile(
                        icon = Icons.Filled.AirplanemodeActive,
                        label = "Airplane",
                        active = false,
                        accent = palette.accentHex,
                        inactiveBg = tileInactive,
                        textColor = primaryText,
                        modifier = Modifier.weight(1f).testTag("qs_airplane")
                    ) {
                        SystemIntegration.openSystemSettings(context, Settings.ACTION_AIRPLANE_MODE_SETTINGS)
                    }
                }
                Spacer(Modifier.height(8.dp))

                // Row 2: Theme, Freeform, Settings
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickSettingTile(
                        icon = if (palette.isDark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                        label = if (palette.isDark) "Dark" else "Light",
                        active = palette.isDark,
                        accent = palette.accentHex,
                        inactiveBg = tileInactive,
                        textColor = primaryText,
                        modifier = Modifier.weight(1f).testTag("qs_theme"),
                        onClick = onToggleTheme
                    )
                    QuickSettingTile(
                        icon = Icons.Filled.OpenInFull,
                        label = "Freeform",
                        active = settings.launchAppsInFreeform,
                        accent = palette.accentHex,
                        inactiveBg = tileInactive,
                        textColor = primaryText,
                        modifier = Modifier.weight(1f).testTag("qs_freeform"),
                        onClick = onToggleFreeform
                    )
                    QuickSettingTile(
                        icon = Icons.Filled.Settings,
                        label = "Settings",
                        active = false,
                        accent = palette.accentHex,
                        inactiveBg = tileInactive,
                        textColor = primaryText,
                        modifier = Modifier.weight(1f).testTag("qs_settings")
                    ) {
                        onOpenApp(DesktopAppId.CONTROL_PANEL)
                        onDismiss()
                    }
                }

                Spacer(Modifier.height(12.dp))
                // Brightness slider (window-level brightness, no WRITE_SETTINGS needed)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.BrightnessHigh, contentDescription = null, tint = palette.accentHex, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Slider(
                        value = settings.brightnessPercent.toFloat(),
                        onValueChange = { onBrightnessChange(it.toInt()) },
                        valueRange = 15f..100f,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${settings.brightnessPercent}%", fontFamily = AeroMonoFamily, fontSize = 10.sp, color = secondaryText, modifier = Modifier.width(34.dp), textAlign = TextAlign.End)
                }

                // Volume slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = palette.accentHex, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Slider(
                        value = telemetry.volumePercent.toFloat(),
                        onValueChange = { onVolumeChange(it.toInt()) },
                        valueRange = 0f..100f,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${telemetry.volumePercent}%", fontFamily = AeroMonoFamily, fontSize = 10.sp, color = secondaryText, modifier = Modifier.width(34.dp), textAlign = TextAlign.End)
                }

                HorizontalDivider(color = cardBorder, modifier = Modifier.padding(vertical = 6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.BatteryChargingFull, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${telemetry.batteryPercent}% · ${if (telemetry.isCharging) "Charging" else "Battery"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = primaryText
                        )
                    }
                    Text(
                        text = settings.powerPlan,
                        fontSize = 10.sp,
                        color = palette.accentHex,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable {
                                val next = when (settings.powerPlan) {
                                    "Balanced" -> "High performance"
                                    "High performance" -> "Power saver"
                                    else -> "Balanced"
                                }
                                onPowerPlanChange(next)
                            }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            TrayFlyout.VOLUME -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = palette.accentHex)
                    Spacer(Modifier.width(8.dp))
                    Text("Speakers (Android Media)", fontFamily = AeroSansFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = primaryText)
                }
                Spacer(Modifier.height(10.dp))
                Text("${telemetry.volumePercent}%", fontFamily = AeroMonoFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = palette.accentHex)
                Slider(
                    value = telemetry.volumePercent.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..100f
                )
                TextButton(onClick = { SystemIntegration.openSystemSettings(context, Settings.ACTION_SOUND_SETTINGS) }) {
                    Text("Android Sound Settings", fontSize = 12.sp)
                }
            }

            TrayFlyout.NETWORK -> {
                Text("Network Connections", fontFamily = AeroSansFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = primaryText)
                Spacer(Modifier.height(8.dp))
                TrayInfoRow(Icons.Filled.Wifi, "Wi-Fi", if (telemetry.wifiConnected) "Connected" else "Disconnected", palette)
                TrayInfoRow(Icons.Filled.Bluetooth, "Bluetooth", if (telemetry.bluetoothEnabled) "On" else "Off", palette)
                Text(
                    text = telemetry.wifiSsidHint,
                    fontSize = 11.sp,
                    color = secondaryText,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onOpenApp(DesktopAppId.NETWORK); onDismiss() }, modifier = Modifier.weight(1f)) {
                        Text("Network", fontSize = 11.sp)
                    }
                    TextButton(onClick = { SystemIntegration.openSystemSettings(context, Settings.ACTION_WIFI_SETTINGS) }) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Wi-Fi", fontSize = 11.sp)
                    }
                }
            }

            TrayFlyout.BATTERY -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.BatteryChargingFull, contentDescription = null, tint = Color(0xFF16A34A))
                    Spacer(Modifier.width(8.dp))
                    Text("${telemetry.batteryPercent}% remaining", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = primaryText)
                }
                Text(
                    text = "${if (telemetry.isCharging) "Plugged in, charging" else "On battery"} · ${telemetry.batteryTempC}°C",
                    fontSize = 11.sp,
                    color = secondaryText,
                    modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                )
                HorizontalDivider(color = cardBorder)
                Spacer(Modifier.height(6.dp))
                Text("Select a power plan:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = secondaryText)
                listOf("Balanced", "High performance", "Power saver").forEach { plan ->
                    val selected = settings.powerPlan == plan
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) palette.accentHex.copy(alpha = 0.18f) else Color.Transparent)
                            .clickable { onPowerPlanChange(plan) }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (selected) "●" else "○", color = palette.accentHex, fontSize = 12.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(plan, fontSize = 12.sp, color = primaryText)
                    }
                }
            }

            TrayFlyout.CLOCK -> {
                // Combined Windows 11 Notification Center + Calendar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Notifications", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = primaryText)
                    if (notifications.isNotEmpty()) {
                        TextButton(onClick = onClearNotifications) {
                            Text("Clear all", fontSize = 11.sp)
                        }
                    }
                }
                if (notifications.isEmpty()) {
                    Text("No new notifications.", fontSize = 11.sp, color = secondaryText, modifier = Modifier.padding(bottom = 8.dp))
                } else {
                    LazyColumn(
                        modifier = Modifier.height(100.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(notifications) { note ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(tileInactive)
                                    .clickable {
                                        note.appId?.let { onOpenApp(it) }
                                        onDismiss()
                                    }
                                    .padding(8.dp)
                            ) {
                                Text(note.title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.accentHex, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(note.message, fontSize = 10.5.sp, color = primaryText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                HorizontalDivider(color = cardBorder, modifier = Modifier.padding(vertical = 8.dp))

                val cal = rememberCalendarGrid()
                val now = Date()
                Text(
                    text = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(now),
                    fontFamily = AeroSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = palette.accentHex
                )
                Text(
                    text = SimpleDateFormat("h:mm:ss a", Locale.getDefault()).format(now),
                    fontFamily = AeroMonoFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryText,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { d ->
                        Text(d, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = secondaryText, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(3.dp))
                val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
                cal.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            val isToday = day == today
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(23.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isToday) palette.accentHex else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (day == 0) "" else "$day",
                                    fontSize = 11.sp,
                                    color = if (isToday) Color.White else primaryText,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { onOpenApp(DesktopAppId.CLOCK); onDismiss() }) {
                        Text("Clock App", fontSize = 11.sp)
                    }
                    TextButton(onClick = { onOpenApp(DesktopAppId.CALENDAR); onDismiss() }) {
                        Text("Calendar", fontSize = 11.sp)
                    }
                }
            }

            TrayFlyout.NOTIFICATIONS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Notification Center", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = primaryText)
                    TextButton(onClick = onClearNotifications) {
                        Text("Clear all", fontSize = 11.sp)
                    }
                }
                if (notifications.isEmpty()) {
                    Text("No new messages or alerts.", fontSize = 12.sp, color = secondaryText, modifier = Modifier.padding(vertical = 8.dp))
                } else {
                    LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(notifications) { note ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(tileInactive)
                                    .border(0.7.dp, cardBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        note.appId?.let { onOpenApp(it) }
                                        onDismiss()
                                    }
                                    .padding(8.dp)
                            ) {
                                Text(note.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.accentHex)
                                Text(note.message, fontSize = 11.sp, color = primaryText)
                            }
                        }
                    }
                }
            }

            TrayFlyout.HIDDEN_ICONS -> {
                Text("Quick Tools", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = primaryText)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        DesktopAppId.TASK_MANAGER,
                        DesktopAppId.DESKTOP_GADGETS,
                        DesktopAppId.CLIPBOARD_VIEWER,
                        DesktopAppId.SNIPPING_TOOL
                    ).forEach { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenApp(app); onDismiss() }
                                .padding(6.dp)
                        ) {
                            AeroAppIcon(app, size = 28.dp)
                            Spacer(Modifier.height(3.dp))
                            Text(app.title.split(" ").first(), fontSize = 9.sp, color = primaryText, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = { onOpenApp(DesktopAppId.CONTROL_PANEL); onDismiss() }) {
                    Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Settings...", fontSize = 11.sp)
                }
            }

            TrayFlyout.NONE -> Unit
        }
    }
}

@Composable
private fun QuickSettingTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    inactiveBg: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) accent else inactiveBg)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) Color.White else textColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = if (active) Color.White else textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TrayInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    palette: AeroGlassPalette
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = palette.accentHex, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 12.sp, color = palette.textPrimary, modifier = Modifier.weight(1f))
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textSecondary)
    }
}

private fun rememberCalendarGrid(): List<Int> {
    val cal = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val cells = mutableListOf<Int>()
    repeat(firstDayOfWeek) { cells.add(0) }
    for (d in 1..daysInMonth) cells.add(d)
    while (cells.size % 7 != 0) cells.add(0)
    return cells
}
