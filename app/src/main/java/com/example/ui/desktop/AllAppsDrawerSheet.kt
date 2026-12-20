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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AeroGlassPalette
import com.example.data.AppLaunchMode
import com.example.data.AppUsageEntity
import com.example.data.FreeformSupportStatus
import com.example.data.InstalledAppInfo
import com.example.data.SystemIntegration
import com.example.ui.theme.AeroSansFamily

/**
 * Native-feeling Bottom-Swipe All Apps Drawer inside the Windows 11 26H2 desktop shell.
 * Supports instant search, alphabetical sorting, Recent/Frequent tabs, categories,
 * long-press pin to desktop, and freeform floating-window launch requests.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AllAppsDrawerOverlay(
    installedApps: List<InstalledAppInfo>,
    appUsage: List<AppUsageEntity>,
    freeformStatus: FreeformSupportStatus,
    palette: AeroGlassPalette,
    onLaunchApp: (InstalledAppInfo, Boolean) -> Unit,
    onPinToDesktop: (InstalledAppInfo) -> Unit,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
    onLaunchWithMode: (InstalledAppInfo, AppLaunchMode) -> Unit = { app, mode ->
        onLaunchApp(app, mode == AppLaunchMode.FREEFORM)
    }
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var menuForPackage by remember { mutableStateOf<String?>(null) }
    var downDrag by remember { mutableFloatStateOf(0f) }

    val usageMap = remember(appUsage) { appUsage.associateBy { it.packageName } }
    val categories = remember(installedApps) {
        val cats = installedApps.map { it.category }.distinct().sorted()
        listOf("All", "Recent", "Frequent") + cats
    }

    val filteredApps = remember(installedApps, usageMap, query, selectedFilter) {
        val searched = if (query.isBlank()) installedApps
        else installedApps.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
        when (selectedFilter) {
            "All" -> searched.sortedBy { it.label.lowercase() }
            "Recent" -> searched
                .filter { (usageMap[it.packageName]?.lastLaunchedAt ?: 0L) > 0L }
                .sortedByDescending { usageMap[it.packageName]?.lastLaunchedAt ?: 0L }
            "Frequent" -> searched
                .filter { (usageMap[it.packageName]?.launchCount ?: 0) > 0 }
                .sortedByDescending { usageMap[it.packageName]?.launchCount ?: 0 }
            else -> searched.filter { it.category == selectedFilter }.sortedBy { it.label.lowercase() }
        }
    }

    val bgBrush = if (palette.isDark) {
        Brush.verticalGradient(listOf(Color(0xF0151820), Color(0xF60F1117)))
    } else {
        Brush.verticalGradient(listOf(Color(0xEEF2F5FA), Color(0xF6E8EDF5)))
    }
    val textMain = if (palette.isDark) Color(0xFFF4F4F5) else Color(0xFF18181B)
    val textSub = if (palette.isDark) Color(0xFFA1A1AA) else Color(0xFF52525B)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { downDrag = 0f },
                    onVerticalDrag = { _, dy ->
                        downDrag += dy
                        if (downDrag > 80f) {
                            downDrag = 0f
                            onDismiss()
                        }
                    }
                )
            }
            .testTag("all_apps_drawer_overlay")
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
            // Pull-down handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 10.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(textSub.copy(alpha = 0.45f))
            )

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "All Apps",
                        fontFamily = AeroSansFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textMain
                    )
                    Text(
                        "${installedApps.size} installed apps · Long-press to pin or float",
                        fontSize = 11.sp,
                        color = textSub
                    )
                }
                Row {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh apps", tint = textMain)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close app drawer", tint = textMain)
                    }
                }
            }

            // Freeform support status banner (honest OEM detection)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.accentHex.copy(alpha = if (palette.isDark) 0.16f else 0.10f))
                    .border(0.7.dp, palette.accentHex.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.PictureInPictureAlt, null, tint = palette.accentHex, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(freeformStatus.summary, fontSize = 10.5.sp, color = textMain, lineHeight = 14.sp)
            }

            // Search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(if (palette.isDark) Color(0xFF1F2430) else Color.White)
                    .border(1.dp, if (palette.isDark) Color(0xFF3F3F46) else Color(0xFFD4D4D8), RoundedCornerShape(21.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Search, null, tint = palette.accentHex, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("Search installed apps...", fontSize = 13.sp, color = textSub)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(fontFamily = AeroSansFamily, fontSize = 13.sp, color = textMain),
                        cursorBrush = SolidColor(palette.accentHex),
                        modifier = Modifier.fillMaxWidth().testTag("app_drawer_search_input")
                    )
                }
            }

            // Category / Recent / Frequent Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val active = selectedFilter == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) palette.accentHex else if (palette.isDark) Color(0xFF232834) else Color.White)
                            .border(0.8.dp, if (active) palette.accentHex else Color(0xFF94A3B8).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .clickable { selectedFilter = cat }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            cat,
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) Color.White else textMain
                        )
                    }
                }
            }

            // Apps Grid
            if (filteredApps.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = when {
                            selectedFilter == "Recent" -> "Launch apps from the drawer to see recently used ones here."
                            selectedFilter == "Frequent" -> "Most frequently opened apps will appear here."
                            else -> "No installed apps matched \"$query\"."
                        },
                        fontSize = 13.sp,
                        color = textSub,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 82.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        Box {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .combinedClickable(
                                        onClick = { onLaunchApp(app, true) },
                                        onLongClick = { menuForPackage = app.packageName }
                                    )
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                            ) {
                                AndroidPackageIcon(app.packageName, size = 46.dp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = app.label,
                                    fontFamily = AeroSansFamily,
                                    fontSize = 11.sp,
                                    color = textMain,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 13.sp
                                )
                            }

                            DropdownMenu(
                                expanded = menuForPackage == app.packageName,
                                onDismissRequest = { menuForPackage = null }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Open in Floating Window", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Filled.PictureInPictureAlt, null, modifier = Modifier.size(16.dp)) },
                                    onClick = { menuForPackage = null; onLaunchWithMode(app, AppLaunchMode.FREEFORM) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Open in Split Screen", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Filled.Splitscreen, null, modifier = Modifier.size(16.dp)) },
                                    onClick = { menuForPackage = null; onLaunchWithMode(app, AppLaunchMode.SPLIT_SCREEN) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Open Fullscreen", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Filled.OpenInNew, null, modifier = Modifier.size(16.dp)) },
                                    onClick = { menuForPackage = null; onLaunchWithMode(app, AppLaunchMode.FULLSCREEN) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Pin to Desktop", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Filled.AddToHomeScreen, null, modifier = Modifier.size(16.dp)) },
                                    onClick = { menuForPackage = null; onPinToDesktop(app) }
                                )
                                DropdownMenuItem(
                                    text = { Text("App Info", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Filled.Info, null, modifier = Modifier.size(16.dp)) },
                                    onClick = { menuForPackage = null; SystemIntegration.openAppInfo(context, app.packageName) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
