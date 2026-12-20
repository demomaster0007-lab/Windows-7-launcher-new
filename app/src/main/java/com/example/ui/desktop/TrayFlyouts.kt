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
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DesktopAppId
import com.example.data.DesktopSettings
import com.example.data.DeviceTelemetry
import com.example.data.NotificationEntry
import com.example.data.SystemIntegration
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
    modifier: Modifier = Modifier
) {
    if (flyout == TrayFlyout.NONE) return
    val context = LocalContext.current

    Column(
        modifier = modifier
            .width(280.dp)
            .shadow(16.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF5F8FC).copy(alpha = 0.96f))
            .border(1.5.dp, Color(0xFF459AE6).copy(alpha = 0.85f), RoundedCornerShape(8.dp))
            .padding(14.dp)
    ) {
        when (flyout) {
            TrayFlyout.VOLUME -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = Color(0xFF0284C7))
                    Spacer(Modifier.width(8.dp))
                    Text("Speakers (Android Media)", fontFamily = AeroSansFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF111827))
                }
                Spacer(Modifier.height(10.dp))
                Text("${telemetry.volumePercent}%", fontFamily = AeroMonoFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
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
                Text("Network Connections", fontFamily = AeroSansFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF111827))
                Spacer(Modifier.height(8.dp))
                TrayInfoRow(Icons.Filled.Wifi, "Wi-Fi", if (telemetry.wifiConnected) "Connected" else "Disconnected")
                TrayInfoRow(Icons.Filled.Bluetooth, "Bluetooth", if (telemetry.bluetoothEnabled) "On" else "Off")
                Text(
                    text = telemetry.wifiSsidHint,
                    fontSize = 11.sp,
                    color = Color(0xFF475569),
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
                    Text("${telemetry.batteryPercent}% remaining", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF111827))
                }
                Text(
                    text = "${if (telemetry.isCharging) "Plugged in, charging" else "On battery"} · ${telemetry.batteryTempC}°C",
                    fontSize = 11.sp,
                    color = Color(0xFF475569),
                    modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                )
                HorizontalDivider()
                Spacer(Modifier.height(6.dp))
                Text("Select a power plan:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                listOf("Balanced", "High performance", "Power saver").forEach { plan ->
                    val selected = settings.powerPlan == plan
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (selected) Color(0xFFD6EEFF) else Color.Transparent)
                            .clickable { onPowerPlanChange(plan) }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (selected) "●" else "○", color = Color(0xFF0284C7), fontSize = 12.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(plan, fontSize = 12.sp, color = Color(0xFF111827))
                    }
                }
            }

            TrayFlyout.CLOCK -> {
                val cal = rememberCalendarGrid()
                val now = Date()
                Text(
                    text = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(now),
                    fontFamily = AeroSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Color(0xFF0369A1)
                )
                Text(
                    text = SimpleDateFormat("h:mm:ss a", Locale.getDefault()).format(now),
                    fontFamily = AeroMonoFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { d ->
                        Text(d, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(4.dp))
                val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
                cal.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            val isToday = day == today
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isToday) Color(0xFF0284C7) else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (day == 0) "" else "$day",
                                    fontSize = 11.sp,
                                    color = if (isToday) Color.White else Color(0xFF111827),
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
                TextButton(onClick = { onOpenApp(DesktopAppId.CALENDAR); onDismiss() }) {
                    Text("Open Calendar App", fontSize = 11.sp)
                }
            }

            TrayFlyout.NOTIFICATIONS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Action Center", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF111827))
                    TextButton(onClick = onClearNotifications) {
                        Text("Clear all", fontSize = 11.sp)
                    }
                }
                if (notifications.isEmpty()) {
                    Text("No new messages or alerts.", fontSize = 12.sp, color = Color(0xFF64748B), modifier = Modifier.padding(vertical = 8.dp))
                } else {
                    LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(notifications) { note ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White)
                                    .border(0.7.dp, Color(0xFFCBD5E1), RoundedCornerShape(4.dp))
                                    .clickable {
                                        note.appId?.let { onOpenApp(it) }
                                        onDismiss()
                                    }
                                    .padding(8.dp)
                            ) {
                                Text(note.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0369A1))
                                Text(note.message, fontSize = 11.sp, color = Color(0xFF334155))
                            }
                        }
                    }
                }
            }

            TrayFlyout.HIDDEN_ICONS -> {
                Text("Quick Launcher Tools", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF111827))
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
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onOpenApp(app); onDismiss() }
                                .padding(6.dp)
                        ) {
                            AeroAppIcon(app, size = 30.dp)
                            Spacer(Modifier.height(3.dp))
                            Text(app.title.split(" ").first(), fontSize = 9.sp, color = Color(0xFF111827), maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = { onOpenApp(DesktopAppId.CONTROL_PANEL); onDismiss() }) {
                    Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Customize...", fontSize = 11.sp)
                }
            }

            TrayFlyout.NONE -> Unit
        }
    }
}

@Composable
private fun TrayInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 12.sp, color = Color(0xFF111827), modifier = Modifier.weight(1f))
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF475569))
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
