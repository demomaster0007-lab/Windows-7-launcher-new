package com.example.ui.apps

import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AeroGlassPalette
import com.example.data.AppLaunchMode
import com.example.data.AppLaunchResult
import com.example.data.ConnectedDisplayInfo
import com.example.data.DesktopAppId
import com.example.data.DesktopMode
import com.example.data.DesktopSettings
import com.example.data.DeviceTelemetry
import com.example.data.FreeformSupportStatus
import com.example.data.GadgetType
import com.example.data.GlassColorSwatches
import com.example.data.IconSizePreset
import com.example.data.SoundScheme
import com.example.data.SystemIntegration
import com.example.data.TaskbarAlignment
import com.example.data.TaskbarPosition
import com.example.data.ThemePreset
import com.example.data.UserProfile
import com.example.data.WallpaperPreset
import com.example.ui.theme.AeroSansFamily

enum class ControlSection(val label: String) {
    HOME("Control Panel"),
    PERSONALIZATION("Appearance and Personalization"),
    SYSTEM("System and Security"),
    ACCOUNTS("User Accounts"),
    GADGETS("Desktop Gadgets"),
    TASKBAR("Taskbar and Desktop"),
    BACKUP("Backup and Restore")
}

@Composable
fun ControlPanelApp(
    initialSection: ControlSection = ControlSection.HOME,
    settings: DesktopSettings,
    palette: AeroGlassPalette,
    telemetry: DeviceTelemetry,
    profiles: List<UserProfile>,
    activeProfile: UserProfile,
    onUpdateSettings: ((DesktopSettings) -> DesktopSettings) -> Unit,
    onUpdateProfile: (String, String, String?) -> Unit,
    onCreateProfile: (String, String) -> Unit,
    onSwitchProfile: (String) -> Unit,
    onAddGadget: (GadgetType) -> Unit,
    onLaunchScreenSaver: () -> Unit,
    onOpenApp: (DesktopAppId) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onResetDefaults: () -> Unit,
    onCopyBackup: (String) -> Unit,
    freeformStatus: FreeformSupportStatus = SystemIntegration.getFreeformSupportStatus(LocalContext.current),
    onApplyDesktopMode: (DesktopMode) -> Unit = {},
    connectedDisplays: List<ConnectedDisplayInfo> = emptyList(),
    lastLaunchResult: AppLaunchResult? = null,
    onRefreshDiagnostics: () -> Unit = {}
) {
    var section by remember(initialSection) { mutableStateOf(initialSection) }
    val context = LocalContext.current

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onUpdateSettings {
                it.copy(
                    wallpaperPreset = WallpaperPreset.CUSTOM,
                    customWallpaperUri = uri.toString(),
                    wallpaperSlideshow = false
                )
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg)) {
        // Header breadcrumb
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.sidebarBg)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (section != ControlSection.HOME) {
                TextButton(onClick = { section = ControlSection.HOME }) {
                    Text("◂ All Control Panel Items", fontSize = 11.sp)
                }
            } else {
                Text(
                    "Adjust your computer's settings",
                    fontFamily = AeroSansFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accentHex
                )
            }
        }
        HorizontalDivider(color = Color(0xFFD0DBE6))

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (section) {
                ControlSection.HOME -> {
                    item {
                        ControlCategoryRow(Icons.Filled.Security, Color(0xFF0284C7), "System and Security", "View RAM, storage, Android version, and backup", palette) {
                            section = ControlSection.SYSTEM
                        }
                    }
                    item {
                        ControlCategoryRow(Icons.Filled.Language, Color(0xFF0D9488), "Network and Internet", "View Wi-Fi, Bluetooth, and connection status", palette) {
                            onOpenApp(DesktopAppId.NETWORK)
                        }
                    }
                    item {
                        ControlCategoryRow(Icons.Filled.Devices, Color(0xFF2563EB), "Hardware and Sound", "Manage audio volume, battery, and Android settings", palette) {
                            SystemIntegration.openSystemSettings(context, Settings.ACTION_SOUND_SETTINGS)
                        }
                    }
                    item {
                        ControlCategoryRow(Icons.Filled.Apps, Color(0xFF16A34A), "Programs", "Browse installed Android apps and pin shortcuts", palette) {
                            onOpenApp(DesktopAppId.APPS_DRAWER)
                        }
                    }
                    item {
                        ControlCategoryRow(Icons.Filled.Person, Color(0xFF7C3AED), "User Accounts", "Change profile name, avatar, and optional PIN lock", palette) {
                            section = ControlSection.ACCOUNTS
                        }
                    }
                    item {
                        ControlCategoryRow(Icons.Filled.Palette, Color(0xFFDB2777), "Appearance and Personalization", "Aero themes, wallpapers, glass color & transparency", palette) {
                            section = ControlSection.PERSONALIZATION
                        }
                    }
                    item {
                        ControlCategoryRow(Icons.Filled.Widgets, Color(0xFFD97706), "Desktop Gadgets & Taskbar", "Add widgets, change taskbar position & icon size", palette) {
                            section = ControlSection.TASKBAR
                        }
                    }
                    item {
                        ControlCategoryRow(Icons.Filled.Schedule, Color(0xFF0369A1), "Clock, Language, and Region", "Open Android date & time settings or Calendar", palette) {
                            SystemIntegration.openSystemSettings(context, Settings.ACTION_DATE_SETTINGS)
                        }
                    }
                    item {
                        ControlCategoryRow(Icons.Filled.AccessibilityNew, Color(0xFF4F46E5), "Ease of Access", "Open Magnifier, scaling & animation settings", palette) {
                            onOpenApp(DesktopAppId.MAGNIFIER)
                        }
                    }
                }

                ControlSection.PERSONALIZATION -> {
                    item { SectionTitle("Aero & Classic Themes", palette) }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ThemePreset.entries) { preset ->
                                val selected = settings.themePreset == preset
                                Column(
                                    modifier = Modifier
                                        .width(106.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) Color(0xFFD6EEFF) else palette.sidebarBg)
                                        .border(if (selected) 2.dp else 1.dp, if (selected) palette.accentHex else Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                                        .clickable { onUpdateSettings { it.copy(themePreset = preset) } }
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                    when (preset) {
                                                        ThemePreset.WIN12_LIGHT -> Color(0xFFE0F2FE)
                                                        ThemePreset.WIN12_DARK -> Color(0xFF0F172A)
                                                        ThemePreset.FLUENT_LIGHT -> Color(0xFFDBEAFE)
                                                        ThemePreset.FLUENT_DARK -> Color(0xFF18181B)
                                                        ThemePreset.AERO -> Color(0xFF2B7DC4)
                                                        ThemePreset.BASIC -> Color(0xFFB3CCE6)
                                                        ThemePreset.CLASSIC -> Color(0xFF0A246A)
                                                        ThemePreset.ULTIMATE_DARK -> Color(0xFF0F172A)
                                                        ThemePreset.EMERALD -> Color(0xFF0F766E)
                                                    }
                                            )
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(preset.label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = if (selected) Color(0xFF0F172A) else palette.textPrimary)
                                }
                            }
                        }
                    }

                    item { SectionTitle("Desktop Background (Win 12, 26H2 & Classic)", palette) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            WallpaperChoice("Horizon Light", R.drawable.img_win12_horizon_light, settings.wallpaperPreset == WallpaperPreset.WIN12_LIGHT, Modifier.weight(1f)) {
                                onUpdateSettings { it.copy(wallpaperPreset = WallpaperPreset.WIN12_LIGHT, wallpaperSlideshow = false) }
                            }
                            WallpaperChoice("Horizon Dark", R.drawable.img_win12_horizon_dark, settings.wallpaperPreset == WallpaperPreset.WIN12_DARK, Modifier.weight(1f)) {
                                onUpdateSettings { it.copy(wallpaperPreset = WallpaperPreset.WIN12_DARK, wallpaperSlideshow = false) }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            WallpaperChoice("Bloom Light", R.drawable.img_win11_bloom_light, settings.wallpaperPreset == WallpaperPreset.BLOOM_LIGHT, Modifier.weight(1f)) {
                                onUpdateSettings { it.copy(wallpaperPreset = WallpaperPreset.BLOOM_LIGHT, wallpaperSlideshow = false) }
                            }
                            WallpaperChoice("Bloom Dark", R.drawable.img_win11_bloom_dark, settings.wallpaperPreset == WallpaperPreset.BLOOM_DARK, Modifier.weight(1f)) {
                                onUpdateSettings { it.copy(wallpaperPreset = WallpaperPreset.BLOOM_DARK, wallpaperSlideshow = false) }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            WallpaperChoice("Harmony", R.drawable.img_wallpaper_aurora, settings.wallpaperPreset == WallpaperPreset.AURORA, Modifier.weight(1f)) {
                                onUpdateSettings { it.copy(wallpaperPreset = WallpaperPreset.AURORA, wallpaperSlideshow = false) }
                            }
                            WallpaperChoice("Meadow", R.drawable.img_wallpaper_meadow, settings.wallpaperPreset == WallpaperPreset.MEADOW, Modifier.weight(1f)) {
                                onUpdateSettings { it.copy(wallpaperPreset = WallpaperPreset.MEADOW, wallpaperSlideshow = false) }
                            }
                            WallpaperChoice("Twilight", R.drawable.img_wallpaper_twilight, settings.wallpaperPreset == WallpaperPreset.TWILIGHT, Modifier.weight(1f)) {
                                onUpdateSettings { it.copy(wallpaperPreset = WallpaperPreset.TWILIGHT, wallpaperSlideshow = false) }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                                Text("Pick Custom Wallpaper", fontSize = 12.sp)
                            }
                            OutlinedButton(onClick = onLaunchScreenSaver) {
                                Text("Screen Saver", fontSize = 12.sp)
                            }
                        }
                    }
                    item {
                        SettingSwitchRow("Wallpaper slideshow (12s cycle)", settings.wallpaperSlideshow, palette) { checked ->
                            onUpdateSettings { it.copy(wallpaperSlideshow = checked) }
                        }
                    }

                    item { SectionTitle("Window Color and Glass Intensity", palette) }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(GlassColorSwatches) { (_, hex) ->
                                val selected = settings.glassColorHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(if (selected) 2.5.dp else 1.dp, if (selected) Color.White else Color.Black.copy(alpha = 0.25f), CircleShape)
                                        .clickable { onUpdateSettings { it.copy(glassColorHex = hex) } },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    item {
                        Text("Window Glass Opacity: ${(settings.windowTransparency * 100).toInt()}%", fontSize = 12.sp, color = palette.textPrimary)
                        Slider(
                            value = settings.windowTransparency,
                            onValueChange = { v -> onUpdateSettings { it.copy(windowTransparency = v) } },
                            valueRange = 0.45f..0.98f
                        )
                    }
                    item {
                        Text("Taskbar Glass Opacity: ${(settings.taskbarTransparency * 100).toInt()}%", fontSize = 12.sp, color = palette.textPrimary)
                        Slider(
                            value = settings.taskbarTransparency,
                            onValueChange = { v -> onUpdateSettings { it.copy(taskbarTransparency = v) } },
                            valueRange = 0.50f..0.98f
                        )
                    }
                    item {
                        SectionTitle("Sound Scheme", palette)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SoundScheme.entries.forEach { sc ->
                                val sel = settings.soundScheme == sc
                                OutlinedButton(onClick = { onUpdateSettings { it.copy(soundScheme = sc) } }) {
                                    Text(if (sel) "✓ ${sc.label}" else sc.label, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }

                ControlSection.TASKBAR -> {
                    item { SectionTitle("Desktop Mode", palette) }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(DesktopMode.entries) { mode ->
                                val sel = settings.desktopMode == mode
                                OutlinedButton(onClick = { onApplyDesktopMode(mode) }) {
                                    Text(if (sel) "✓ ${mode.label}" else mode.label, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    item { SectionTitle("Taskbar Alignment & Position", palette) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TaskbarAlignment.entries.forEach { align ->
                                val sel = settings.taskbarAlignment == align
                                OutlinedButton(onClick = { onUpdateSettings { it.copy(taskbarAlignment = align) } }) {
                                    Text(if (sel) "● ${align.label}" else align.label, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TaskbarPosition.entries.forEach { pos ->
                                val sel = settings.taskbarPosition == pos
                                OutlinedButton(onClick = { onUpdateSettings { it.copy(taskbarPosition = pos) } }) {
                                    Text(if (sel) "● ${pos.label}" else pos.label, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    item { SettingSwitchRow("Floating Windows 12 dock taskbar", settings.floatingTaskbarDock, palette) { c -> onUpdateSettings { it.copy(floatingTaskbarDock = c) } } }
                    item { SettingSwitchRow("Show taskbar search pill", settings.showTaskbarSearch, palette) { c -> onUpdateSettings { it.copy(showTaskbarSearch = c) } } }
                    item { SettingSwitchRow("Use small taskbar icons", settings.taskbarSmallIcons, palette) { c -> onUpdateSettings { it.copy(taskbarSmallIcons = c) } } }
                    item { SettingSwitchRow("Lock the taskbar", settings.taskbarLocked, palette) { c -> onUpdateSettings { it.copy(taskbarLocked = c) } } }
                    item { SettingSwitchRow("Group taskbar buttons", settings.taskbarGroupItems, palette) { c -> onUpdateSettings { it.copy(taskbarGroupItems = c) } } }
                    item { SettingSwitchRow("Show desktop icons", settings.showDesktopIcons, palette) { c -> onUpdateSettings { it.copy(showDesktopIcons = c) } } }
                    item { SettingSwitchRow("Auto-arrange icons", settings.autoArrangeIcons, palette) { c -> onUpdateSettings { it.copy(autoArrangeIcons = c) } } }
                    item { SettingSwitchRow("Smooth window animations", settings.showAnimations, palette) { c -> onUpdateSettings { it.copy(showAnimations = c) } } }
                    item {
                        Text("Bottom-swipe drawer sensitivity: ${(settings.swipeDrawerSensitivity * 100).toInt()}%", fontSize = 12.sp, color = palette.textPrimary)
                        Slider(
                            value = settings.swipeDrawerSensitivity,
                            onValueChange = { v -> onUpdateSettings { it.copy(swipeDrawerSensitivity = v) } },
                            valueRange = 0.5f..1.5f
                        )
                    }
                    item {
                        SectionTitle("Android App Window Management & Diagnostics", palette)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(AppLaunchMode.entries) { mode ->
                                val sel = settings.preferredLaunchMode == mode
                                OutlinedButton(onClick = {
                                    onUpdateSettings {
                                        it.copy(
                                            preferredLaunchMode = mode,
                                            launchAppsInFreeform = mode == AppLaunchMode.FREEFORM
                                        )
                                    }
                                }) {
                                    Text(if (sel) "● ${mode.shortLabel}" else mode.shortLabel, fontSize = 11.sp)
                                }
                            }
                        }
                        if (connectedDisplays.size > 1) {
                            Spacer(Modifier.height(6.dp))
                            Text("Target Display", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(connectedDisplays) { disp ->
                                    val sel = settings.launchDisplayId == disp.displayId
                                    OutlinedButton(onClick = { onUpdateSettings { it.copy(launchDisplayId = disp.displayId) } }) {
                                        Text(if (sel) "✓ ${disp.name}" else disp.name, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.sidebarBg)
                                .border(1.dp, Color(0xFF94A3B8).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text("Live Freeform Diagnostics", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.accentHex)
                            Text("• Freeform Global Flag: ${when (freeformStatus.globalFreeformFlag) { 1 -> "ENABLED (1)"; 0 -> "DISABLED (0)"; else -> "Hidden by OS" }}", fontSize = 10.5.sp, color = palette.textPrimary)
                            Text("• Force Resizable Flag: ${when (freeformStatus.forceResizableFlag) { 1 -> "ENABLED (1)"; 0 -> "DISABLED (0)"; else -> "Hidden by OS" }}", fontSize = 10.5.sp, color = palette.textPrimary)
                            Text("• Hidden Windowing API: ${if (freeformStatus.hiddenApiSetterAccessible) "Reachable" else "Blocked by Android ${telemetry.apiLevel}"}", fontSize = 10.5.sp, color = palette.textPrimary)
                            Text("• Connected Displays: ${freeformStatus.connectedDisplaysCount}", fontSize = 10.5.sp, color = palette.textPrimary)
                            if (lastLaunchResult != null) {
                                Text(
                                    "• Last Launch: ${lastLaunchResult.strategyUsed} — ${lastLaunchResult.note}",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.accentHex
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 3.dp))
                            Text(freeformStatus.manufacturerHint, fontSize = 10.5.sp, color = palette.textSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = onRefreshDiagnostics) {
                                    Text("Re-check", fontSize = 10.5.sp)
                                }
                                OutlinedButton(onClick = { SystemIntegration.openSystemSettings(context, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS) }) {
                                    Text("Dev Options", fontSize = 10.5.sp)
                                }
                                OutlinedButton(onClick = { SystemIntegration.openDefaultLauncherPicker(context) }) {
                                    Text("Default Home", fontSize = 10.5.sp)
                                }
                            }
                        }
                    }
                    item {
                        SectionTitle("Desktop Icon Size", palette)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconSizePreset.entries.forEach { sz ->
                                OutlinedButton(onClick = { onUpdateSettings { it.copy(iconSize = sz) } }) {
                                    Text(if (settings.iconSize == sz) "✓ ${sz.label}" else sz.label, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    item {
                        SectionTitle("Add Desktop Gadgets", palette)
                        OutlinedButton(onClick = { section = ControlSection.GADGETS }) {
                            Text("Open Gadgets Gallery", fontSize = 12.sp)
                        }
                    }
                    item {
                        OutlinedButton(onClick = { section = ControlSection.BACKUP }) {
                            Text("Backup / Import / Reset Settings", fontSize = 12.sp)
                        }
                    }
                }

                ControlSection.GADGETS -> {
                    item { SectionTitle("Tap any gadget to place it on your desktop", palette) }
                    items(GadgetType.entries.chunked(2)) { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { type ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(palette.sidebarBg)
                                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                                        .clickable { onAddGadget(type) }
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.Widgets, null, tint = palette.accentHex, modifier = Modifier.size(26.dp))
                                    Spacer(Modifier.height(4.dp))
                                    Text(type.label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                ControlSection.SYSTEM -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.sidebarBg)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Computer, null, tint = palette.accentHex, modifier = Modifier.size(44.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Aero7 Desktop Environment", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = palette.textPrimary)
                                Text("Version 3.0.0 (Build 3) · Windows 12 Horizon Edition", fontSize = 11.sp, color = palette.textSecondary)
                            }
                        }
                    }
                    item { InfoLine("Package ID", "com.aistudio.aero7desktop.qvxrmp", palette) }
                    item { InfoLine("Update Safety", "In-place updates · Non-destructive DB v2", palette) }
                    item { InfoLine("Language", settings.languageLabel, palette) }
                    item { InfoLine("Device Model", telemetry.deviceName, palette) }
                    item { InfoLine("Operating System", "${telemetry.androidVersion} (API ${telemetry.apiLevel})", palette) }
                    item { InfoLine("Processor", telemetry.processorInfo, palette) }
                    item { InfoLine("Installed Memory (RAM)", "${telemetry.totalRamMb} MB (${telemetry.availableRamMb} MB free)", palette) }
                    item { InfoLine("Internal Storage", "${String.format("%.1f", telemetry.freeStorageGb)} GB free / ${String.format("%.1f", telemetry.totalStorageGb)} GB", palette) }
                    item { InfoLine("Battery", "${telemetry.batteryPercent}% (${if (telemetry.isCharging) "Charging" else "Battery"}) · ${telemetry.batteryTempC}°C", palette) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { section = ControlSection.BACKUP }) { Text("Backup & Restore", fontSize = 12.sp) }
                            OutlinedButton(onClick = { SystemIntegration.openSystemSettings(context, Settings.ACTION_SETTINGS) }) {
                                Text("Android Settings", fontSize = 12.sp)
                            }
                        }
                    }
                }

                ControlSection.ACCOUNTS -> {
                    item {
                        var nameInput by remember(activeProfile.id) { mutableStateOf(activeProfile.displayName) }
                        var pinInput by remember { mutableStateOf("") }
                        var newProfName by remember { mutableStateOf("") }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionTitle("Active Launcher Profile", palette)
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text("Display Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { pinInput = it },
                                label = { Text("Optional Launcher PIN (blank clears lock)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(onClick = {
                                onUpdateProfile(nameInput, activeProfile.avatarKey, if (pinInput.isBlank()) "" else pinInput)
                                pinInput = ""
                            }) { Text("Save Profile Changes") }

                            HorizontalDivider()
                            SectionTitle("Switch or Create Profile", palette)
                            profiles.forEach { p ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (p.isActive) Color(0x333399FF) else palette.sidebarBg)
                                        .clickable { onSwitchProfile(p.id) }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Person, null, tint = palette.accentHex)
                                    Spacer(Modifier.width(8.dp))
                                    Text(p.displayName, fontSize = 13.sp, color = palette.textPrimary, modifier = Modifier.weight(1f))
                                    if (p.isActive) Text("Active", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accentHex)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newProfName,
                                    onValueChange = { newProfName = it },
                                    placeholder = { Text("New profile name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = {
                                    if (newProfName.isNotBlank()) {
                                        onCreateProfile(newProfName, "")
                                        newProfName = ""
                                    }
                                }) { Text("Add") }
                            }
                        }
                    }
                }

                ControlSection.BACKUP -> {
                    item {
                        var jsonBox by remember { mutableStateOf(onExportJson()) }
                        var status by remember { mutableStateOf("") }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionTitle("Export / Import Theme & Desktop Settings", palette)
                            OutlinedTextField(
                                value = jsonBox,
                                onValueChange = { jsonBox = it },
                                modifier = Modifier.fillMaxWidth().height(160.dp),
                                label = { Text("Configuration JSON") }
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onCopyBackup(jsonBox); status = "Copied JSON to clipboard" }) {
                                    Text("Copy Backup", fontSize = 11.sp)
                                }
                                OutlinedButton(onClick = {
                                    val ok = onImportJson(jsonBox)
                                    status = if (ok) "Settings imported successfully" else "Invalid JSON format"
                                }) {
                                    Text("Import", fontSize = 11.sp)
                                }
                                TextButton(onClick = { onResetDefaults(); jsonBox = onExportJson(); status = "Reset to Aero defaults" }) {
                                    Text("Reset", fontSize = 11.sp)
                                }
                            }
                            if (status.isNotEmpty()) Text(status, fontSize = 11.sp, color = palette.accentHex)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlCategoryRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    palette: AeroGlassPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(palette.sidebarBg)
            .border(0.8.dp, Color(0xFFD0DBE6), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(32.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontFamily = AeroSansFamily, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.accentHex)
            Text(subtitle, fontSize = 11.sp, color = palette.textSecondary)
        }
    }
}

@Composable
private fun SectionTitle(title: String, palette: AeroGlassPalette) {
    Text(
        text = title,
        fontFamily = AeroSansFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = palette.accentHex,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun WallpaperChoice(
    label: String,
    resId: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .border(if (selected) 2.dp else 1.dp, if (selected) Color(0xFF0284C7) else Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(resId),
            contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(4.dp))
        )
        Text(label, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    palette: AeroGlassPalette,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = palette.textPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun InfoLine(label: String, value: String, palette: AeroGlassPalette) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textSecondary, modifier = Modifier.width(136.dp))
        Text(value, fontSize = 12.sp, color = palette.textPrimary, modifier = Modifier.weight(1f))
    }
}
