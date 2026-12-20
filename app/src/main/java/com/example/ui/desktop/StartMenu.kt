package com.example.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AeroGlassPalette
import com.example.data.DesktopAppId
import com.example.data.DesktopSettings
import com.example.data.InstalledAppInfo
import com.example.data.PowerAction
import com.example.data.UserProfile
import com.example.ui.theme.AeroSansFamily

@Composable
fun Windows7StartMenu(
    settings: DesktopSettings,
    palette: AeroGlassPalette,
    profile: UserProfile,
    installedApps: List<InstalledAppInfo>,
    onOpenApp: (DesktopAppId, String?) -> Unit,
    onLaunchAndroidApp: (InstalledAppInfo) -> Unit,
    onPinAndroidToDesktop: (InstalledAppInfo) -> Unit,
    onPowerAction: (PowerAction) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAllPrograms by remember { mutableStateOf(false) }
    var expandedFolder by remember { mutableStateOf<String?>(null) }
    var powerMenuExpanded by remember { mutableStateOf(false) }

    val recentApps = remember(settings.startMenuRecentCsv) {
        val parsed = settings.startMenuRecentCsv.split(",").mapNotNull {
            runCatching { DesktopAppId.valueOf(it) }.getOrNull()
        }
        parsed.ifEmpty {
            listOf(
                DesktopAppId.FILE_EXPLORER,
                DesktopAppId.NOTEPAD,
                DesktopAppId.PAINT,
                DesktopAppId.CALCULATOR,
                DesktopAppId.MEDIA_PLAYER,
                DesktopAppId.COMMAND_PROMPT,
                DesktopAppId.TASK_MANAGER
            )
        }
    }

    val filteredBuiltIn = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else DesktopAppId.entries.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
        }
    }
    val filteredAndroid = remember(searchQuery, installedApps) {
        if (searchQuery.isBlank()) emptyList()
        else installedApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    val glassFrameColor = if (palette.isClassic) Color(0xFFD4D0C8)
    else Color(settings.glassColorHex).copy(alpha = 0.90f)

    Box(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth(0.95f)
            .height(500.dp)
            .padding(top = 26.dp) // Room for floating overlapping avatar
    ) {
        // Main Start Menu Shell
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .shadow(24.dp, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (palette.isClassic) Brush.verticalGradient(listOf(Color(0xFFD4D0C8), Color(0xFFC0BCB2)))
                    else Brush.verticalGradient(
                        listOf(
                            glassFrameColor.copy(alpha = 0.94f),
                            Color(0xFF0B2340).copy(alpha = 0.96f)
                        )
                    )
                )
                .border(1.2.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .padding(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                // --- LEFT PANE (White Programs List + Search Bar) ---
                Column(
                    modifier = Modifier
                        .weight(1.28f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (palette.isDark) Color(0xFF141C2B) else Color.White)
                        .border(0.8.dp, Color(0xFF94A3B8).copy(alpha = 0.5f), RoundedCornerShape(5.dp))
                        .padding(6.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (searchQuery.isNotBlank()) {
                            item {
                                Text(
                                    text = "Programs (${filteredBuiltIn.size + filteredAndroid.size})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF2563EB),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                            items(filteredBuiltIn) { app ->
                                StartMenuItemRow(
                                    label = app.title,
                                    isDark = palette.isDark,
                                    icon = { AeroAppIcon(app, size = 24.dp) },
                                    onClick = { onOpenApp(app, null) }
                                )
                            }
                            items(filteredAndroid) { app ->
                                StartMenuItemRow(
                                    label = app.label,
                                    subtitle = "Android App",
                                    isDark = palette.isDark,
                                    icon = { AndroidPackageIcon(app.packageName, size = 24.dp) },
                                    onClick = { onLaunchAndroidApp(app) }
                                )
                            }
                            if (filteredBuiltIn.isEmpty() && filteredAndroid.isEmpty()) {
                                item {
                                    Text(
                                        text = "No programs matched \"$searchQuery\"",
                                        fontSize = 12.sp,
                                        color = if (palette.isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        } else if (showAllPrograms) {
                            val categories = listOf("Accessories", "System Tools", "Media", "Games", "System", "Android Apps")
                            items(categories) { cat ->
                                val isExpanded = expandedFolder == cat
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable { expandedFolder = if (isExpanded) null else cat }
                                        .padding(horizontal = 6.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Folder,
                                        contentDescription = null,
                                        tint = Color(0xFFF59E0B),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = cat,
                                        fontFamily = AeroSansFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (palette.isDark) Color.White else Color(0xFF111827),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Filled.ArrowDropDown else Icons.AutoMirrored.Filled.ArrowRight,
                                        contentDescription = null,
                                        tint = if (palette.isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (isExpanded) {
                                    if (cat == "Android Apps") {
                                        Column(modifier = Modifier.padding(start = 16.dp)) {
                                            if (installedApps.isEmpty()) {
                                                Text(
                                                    text = "No external apps discovered",
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF64748B),
                                                    modifier = Modifier.padding(6.dp)
                                                )
                                            }
                                            installedApps.forEach { app ->
                                                StartMenuItemRow(
                                                    label = app.label,
                                                    isDark = palette.isDark,
                                                    icon = { AndroidPackageIcon(app.packageName, size = 20.dp) },
                                                    onClick = { onLaunchAndroidApp(app) }
                                                )
                                            }
                                        }
                                    } else {
                                        val appsInCat = DesktopAppId.entries.filter { it.category == cat }
                                        Column(modifier = Modifier.padding(start = 16.dp)) {
                                            appsInCat.forEach { app ->
                                                StartMenuItemRow(
                                                    label = app.title,
                                                    isDark = palette.isDark,
                                                    icon = { AeroAppIcon(app, size = 20.dp) },
                                                    onClick = { onOpenApp(app, null) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Classic Pinned Top Slots + Separator + Recently Opened
                            items(listOf(DesktopAppId.FILE_EXPLORER, DesktopAppId.MEDIA_PLAYER)) { app ->
                                StartMenuItemRow(
                                    label = app.title,
                                    isDark = palette.isDark,
                                    bold = true,
                                    icon = { AeroAppIcon(app, size = 28.dp) },
                                    onClick = { onOpenApp(app, null) }
                                )
                            }
                            item {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 6.dp),
                                    color = if (palette.isDark) Color(0xFF334155) else Color(0xFFE2E8F0)
                                )
                            }
                            items(recentApps.take(8)) { app ->
                                StartMenuItemRow(
                                    label = app.title,
                                    isDark = palette.isDark,
                                    icon = { AeroAppIcon(app, size = 26.dp) },
                                    onClick = { onOpenApp(app, null) }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = if (palette.isDark) Color(0xFF334155) else Color(0xFFE2E8F0))

                    // All Programs / Back toggle row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable {
                                searchQuery = ""
                                showAllPrograms = !showAllPrograms
                            }
                            .padding(horizontal = 8.dp)
                            .testTag("start_all_programs_toggle"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showAllPrograms) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = Color(0xFF0284C7),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Back",
                                fontFamily = AeroSansFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (palette.isDark) Color.White else Color(0xFF111827)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowRight,
                                contentDescription = null,
                                tint = Color(0xFF0284C7),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "All Programs",
                                fontFamily = AeroSansFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (palette.isDark) Color.White else Color(0xFF111827)
                            )
                        }
                    }

                    // Search programs and files input box
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (palette.isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC))
                            .border(1.dp, Color(0xFF64748B).copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search programs and files",
                                    fontFamily = AeroSansFamily,
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = AeroSansFamily,
                                    fontSize = 12.sp,
                                    color = if (palette.isDark) Color.White else Color(0xFF111827)
                                ),
                                cursorBrush = SolidColor(Color(0xFF0284C7)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("start_search_input")
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // --- RIGHT PANE (Dark Translucent Glass Links + Power Button) ---
                Column(
                    modifier = Modifier
                        .weight(0.96f)
                        .fillMaxHeight()
                        .padding(top = 34.dp, bottom = 4.dp, end = 2.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = profile.displayName,
                            fontFamily = AeroSansFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        RightPaneLink("Documents") { onOpenApp(DesktopAppId.FILE_EXPLORER, "C:\\Users\\Aero\\Documents") }
                        RightPaneLink("Pictures") { onOpenApp(DesktopAppId.FILE_EXPLORER, "C:\\Users\\Aero\\Pictures") }
                        RightPaneLink("Music") { onOpenApp(DesktopAppId.MEDIA_PLAYER, null) }
                        RightPaneLink("Games") { onOpenApp(DesktopAppId.GAMES, null) }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.22f), modifier = Modifier.padding(vertical = 3.dp, horizontal = 4.dp))
                        RightPaneLink("Computer") { onOpenApp(DesktopAppId.COMPUTER, null) }
                        RightPaneLink("Control Panel") { onOpenApp(DesktopAppId.CONTROL_PANEL, null) }
                        RightPaneLink("Devices & Printers") { onOpenApp(DesktopAppId.DEVICES_PRINTERS, null) }
                        RightPaneLink("Default Programs") { onOpenApp(DesktopAppId.DEFAULT_PROGRAMS, null) }
                        RightPaneLink("Installed Apps") { onOpenApp(DesktopAppId.APPS_DRAWER, null) }
                        RightPaneLink("Help and Support") { onOpenApp(DesktopAppId.HELP_SUPPORT, null) }
                    }

                    // Split Shut down button with dropdown arrow
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.12f))
                                    )
                                )
                                .border(0.8.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(4.dp)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { onPowerAction(PowerAction.SHUTDOWN) }
                                    .padding(horizontal = 8.dp)
                                    .testTag("start_shutdown_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PowerSettingsNew,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Shut down",
                                    fontFamily = AeroSansFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(Color.White.copy(alpha = 0.35f))
                            )
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .fillMaxHeight()
                                    .clickable { powerMenuExpanded = true }
                                    .testTag("start_power_dropdown"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowRight,
                                    contentDescription = "Power options",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = powerMenuExpanded,
                            onDismissRequest = { powerMenuExpanded = false }
                        ) {
                            PowerAction.entries.forEach { act ->
                                DropdownMenuItem(
                                    text = { Text(act.label, fontFamily = AeroSansFamily, fontSize = 13.sp) },
                                    onClick = {
                                        powerMenuExpanded = false
                                        onPowerAction(act)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Overlapping iconic Windows 7 User Account Avatar at top-right edge
        UserAvatarImage(
            drawableRes = R.drawable.img_user_avatar,
            size = 54.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-42).dp, y = (-22).dp)
                .clickable { onOpenApp(DesktopAppId.CONTROL_PANEL, null) }
        )
    }
}

@Composable
private fun StartMenuItemRow(
    label: String,
    isDark: Boolean,
    subtitle: String? = null,
    bold: Boolean = false,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = AeroSansFamily,
                fontSize = 12.sp,
                fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF111827),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                )
            }
        }
    }
}

@Composable
private fun RightPaneLink(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontFamily = AeroSansFamily,
            fontSize = 11.5.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
