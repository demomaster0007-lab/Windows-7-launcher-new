package com.example.ui.desktop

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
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
    onReorderPinned: (DesktopAppId, Boolean) -> Unit = { _, _ -> },
    onOpenAllAppsDrawer: () -> Unit = {},
    onPowerAction: (PowerAction) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAllApps by remember { mutableStateOf(false) }
    var reorderMode by remember { mutableStateOf(false) }
    var powerMenuExpanded by remember { mutableStateOf(false) }

    val pinnedApps = remember(settings.pinnedAppsCsv) {
        val list = settings.pinnedAppsCsv.split(",").mapNotNull {
            runCatching { DesktopAppId.valueOf(it) }.getOrNull()
        }
        (list + listOf(
            DesktopAppId.FILE_EXPLORER,
            DesktopAppId.BROWSER,
            DesktopAppId.NOTEPAD,
            DesktopAppId.CALCULATOR,
            DesktopAppId.PDF_VIEWER,
            DesktopAppId.VIDEO_PLAYER,
            DesktopAppId.PHOTO_VIEWER,
            DesktopAppId.MEDIA_PLAYER,
            DesktopAppId.PAINT,
            DesktopAppId.COMMAND_PROMPT,
            DesktopAppId.TASK_MANAGER,
            DesktopAppId.CONTROL_PANEL
        )).distinct()
    }

    val recentApps = remember(settings.startMenuRecentCsv) {
        settings.startMenuRecentCsv.split(",").mapNotNull {
            runCatching { DesktopAppId.valueOf(it) }.getOrNull()
        }
    }

    val filteredBuiltIn = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else DesktopAppId.entries.filter {
            it.title.contains(searchQuery, ignoreCase = true) || it.category.contains(searchQuery, ignoreCase = true)
        }
    }
    val filteredAndroid = remember(searchQuery, installedApps) {
        if (searchQuery.isBlank()) emptyList()
        else installedApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    val panelBg = when {
        palette.isDark -> Brush.verticalGradient(listOf(Color(0xF0222630), Color(0xF2181B22)))
        else -> Brush.verticalGradient(listOf(Color(0xF2F7F9FC), Color(0xF4EDF1F7)))
    }
    val borderCol = if (palette.isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.85f)
    val textMain = if (palette.isDark) Color(0xFFF4F4F5) else Color(0xFF18181B)
    val textSub = if (palette.isDark) Color(0xFFA1A1AA) else Color(0xFF52525B)

    Column(
        modifier = modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth(0.95f)
            .height(504.dp)
            .shadow(28.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(panelBg)
            .border(1.dp, borderCol, RoundedCornerShape(14.dp))
    ) {
        // --- Top Search Pill ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(if (palette.isDark) Color(0xFF13161C) else Color.White)
                .border(1.dp, if (palette.isDark) Color(0xFF3F3F46) else Color(0xFFD4D4D8), RoundedCornerShape(19.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = palette.accentHex, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search for apps, settings, and documents",
                        fontFamily = AeroSansFamily,
                        fontSize = 12.sp,
                        color = textSub
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(fontFamily = AeroSansFamily, fontSize = 12.5.sp, color = textMain),
                    cursorBrush = SolidColor(palette.accentHex),
                    modifier = Modifier.fillMaxWidth().testTag("start_search_input")
                )
            }
        }

        // --- Body Content ---
        Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp)) {
            when {
                searchQuery.isNotBlank() -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        item {
                            Text(
                                "Best match (${filteredBuiltIn.size + filteredAndroid.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.accentHex,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        items(filteredBuiltIn) { app ->
                            StartResultRow(app.title, app.category, textMain, textSub, { AeroAppIcon(app, 28.dp) }) {
                                onOpenApp(app, null)
                            }
                        }
                        items(filteredAndroid) { app ->
                            StartResultRow(app.label, "Android App · ${app.category}", textMain, textSub, { AndroidPackageIcon(app.packageName, 28.dp) }) {
                                onLaunchAndroidApp(app)
                            }
                        }
                        if (filteredBuiltIn.isEmpty() && filteredAndroid.isEmpty()) {
                            item {
                                Text(
                                    "No results for \"$searchQuery\"",
                                    fontSize = 12.sp,
                                    color = textSub,
                                    modifier = Modifier.padding(vertical = 20.dp)
                                )
                            }
                        }
                    }
                }

                showAllApps -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("All apps", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = textMain)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (palette.isDark) Color(0xFF2E3440) else Color.White)
                                    .border(0.8.dp, Color(0xFF94A3B8).copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                    .clickable { showAllApps = false }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = textMain, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Back", fontSize = 11.sp, color = textMain)
                            }
                        }
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            items(DesktopAppId.entries.sortedBy { it.title }) { app ->
                                StartResultRow(app.title, app.category, textMain, textSub, { AeroAppIcon(app, 26.dp) }) {
                                    onOpenApp(app, null)
                                }
                            }
                            if (installedApps.isNotEmpty()) {
                                item {
                                    Text(
                                        "Installed Android Apps (${installedApps.size})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.accentHex,
                                        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                                    )
                                }
                                items(installedApps) { app ->
                                    StartResultRow(app.label, app.category, textMain, textSub, { AndroidPackageIcon(app.packageName, 26.dp) }) {
                                        onLaunchAndroidApp(app)
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pinned", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = textMain)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (reorderMode) palette.accentHex.copy(alpha = 0.2f) else Color.Transparent)
                                        .clickable { reorderMode = !reorderMode }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(if (reorderMode) "Done" else "Reorder", fontSize = 11.sp, color = palette.accentHex)
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (palette.isDark) Color(0xFF2E3440) else Color.White)
                                        .border(0.8.dp, Color(0xFF94A3B8).copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                        .clickable { showAllApps = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("start_all_programs_toggle"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("All apps", fontSize = 11.sp, color = textMain)
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = textMain, modifier = Modifier.size(14.dp))
                                }
                            }
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.height(216.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(pinnedApps.take(12)) { app ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { if (!reorderMode) onOpenApp(app, null) }
                                        .padding(vertical = 6.dp, horizontal = 2.dp)
                                ) {
                                    AeroAppIcon(app, size = 34.dp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        app.title,
                                        fontSize = 10.sp,
                                        color = textMain,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    if (reorderMode) {
                                        Row {
                                            IconButton(onClick = { onReorderPinned(app, true) }, modifier = Modifier.size(22.dp)) {
                                                Icon(Icons.Filled.ArrowBackIosNew, null, tint = palette.accentHex, modifier = Modifier.size(10.dp))
                                            }
                                            IconButton(onClick = { onReorderPinned(app, false) }, modifier = Modifier.size(22.dp)) {
                                                Icon(Icons.Filled.ArrowForwardIos, null, tint = palette.accentHex, modifier = Modifier.size(10.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Recommended", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = textMain)
                            Text(
                                "Swipe-up Drawer ▸",
                                fontSize = 11.sp,
                                color = palette.accentHex,
                                modifier = Modifier.clickable(onClick = onOpenAllAppsDrawer)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            recentApps.take(2).forEach { app ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenApp(app, null) }
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AeroAppIcon(app, size = 28.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(app.title, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = textMain, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Recently opened", fontSize = 9.5.sp, color = textSub)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Footer: Profile + Power Menu ---
        HorizontalDivider(color = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFD4D4D8))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (palette.isDark) Color(0xFF161921) else Color(0xFFE9EDF4))
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenApp(DesktopAppId.CONTROL_PANEL, null) }
                    .padding(end = 10.dp)
            ) {
                UserAvatarImage(R.drawable.img_user_avatar, size = 34.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    profile.displayName,
                    fontFamily = AeroSansFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = textMain
                )
            }
            Box {
                IconButton(
                    onClick = { powerMenuExpanded = true },
                    modifier = Modifier.testTag("start_shutdown_button")
                ) {
                    Icon(Icons.Filled.PowerSettingsNew, contentDescription = "Power options", tint = textMain, modifier = Modifier.size(20.dp))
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

@Composable
private fun StartResultRow(
    title: String,
    subtitle: String,
    textMain: Color,
    textSub: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, fontFamily = AeroSansFamily, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = textMain, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 10.sp, color = textSub)
        }
    }
}
