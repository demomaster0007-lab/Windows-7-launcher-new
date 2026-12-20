package com.example.ui.desktop

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DesktopAppId
import com.example.data.DesktopIconItem
import com.example.data.DesktopWindow
import com.example.data.IconSizePreset
import com.example.data.IconSortMode
import com.example.data.SystemIntegration
import com.example.data.TaskbarAlignment
import com.example.data.TaskbarPosition
import com.example.data.ThemePreset
import com.example.data.UserProfile
import com.example.data.WallpaperPreset
import com.example.data.WindowSnapMode
import com.example.data.resolveGlassPalette
import com.example.ui.apps.AppsDrawerApp
import com.example.ui.apps.CalculatorApp
import com.example.ui.apps.CalendarApp
import com.example.ui.apps.CharacterMapApp
import com.example.ui.apps.ClipboardHistoryApp
import com.example.ui.apps.ClockApp
import com.example.ui.apps.CommandPromptApp
import com.example.ui.apps.ControlPanelApp
import com.example.ui.apps.ControlSection
import com.example.ui.apps.DevicesPrintersApp
import com.example.ui.apps.FileExplorerApp
import com.example.ui.apps.GamesMinesweeperApp
import com.example.ui.apps.HelpSupportApp
import com.example.ui.apps.MagnifierApp
import com.example.ui.apps.MediaPlayerApp
import com.example.ui.apps.NetworkCenterApp
import com.example.ui.apps.NotepadApp
import com.example.ui.apps.PaintApp
import com.example.ui.apps.PdfViewerApp
import com.example.ui.apps.PhotoViewerApp
import com.example.ui.apps.SnippingToolApp
import com.example.ui.apps.SoundRecorderApp
import com.example.ui.apps.StickyNotesApp
import com.example.ui.apps.TaskManagerApp
import com.example.ui.apps.VideoPlayerApp
import com.example.ui.apps.WordPadApp
import com.example.ui.theme.AeroSansFamily
import com.example.viewmodel.DesktopViewModel
import com.example.viewmodel.PowerOverlayState
import com.example.viewmodel.TrayFlyout
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopScreen(viewModel: DesktopViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val icons by viewModel.icons.collectAsStateWithLifecycle()
    val files by viewModel.files.collectAsStateWithLifecycle()
    val gadgets by viewModel.gadgets.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val windows by viewModel.windows.collectAsStateWithLifecycle()
    val activeWindowId by viewModel.activeWindowId.collectAsStateWithLifecycle()
    val selectedIconIds by viewModel.selectedIconIds.collectAsStateWithLifecycle()
    val startMenuOpen by viewModel.startMenuOpen.collectAsStateWithLifecycle()
    val trayFlyout by viewModel.trayFlyout.collectAsStateWithLifecycle()
    val contextMenu by viewModel.contextMenu.collectAsStateWithLifecycle()
    val aeroPeek by viewModel.aeroPeekActive.collectAsStateWithLifecycle()
    val altTabVisible by viewModel.altTabVisible.collectAsStateWithLifecycle()
    val currentWorkspace by viewModel.currentWorkspace.collectAsStateWithLifecycle()
    val powerOverlay by viewModel.powerOverlay.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val clipboardHistory by viewModel.clipboardHistory.collectAsStateWithLifecycle()
    val fileClipboard by viewModel.fileClipboard.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val renameDialogTarget by viewModel.renameIconDialog.collectAsStateWithLifecycle()
    val newFolderDialogOpen by viewModel.newFolderDialogOpen.collectAsStateWithLifecycle()
    val newShortcutDialogOpen by viewModel.newShortcutDialogOpen.collectAsStateWithLifecycle()
    val slideshowIndex by viewModel.slideshowIndex.collectAsStateWithLifecycle()
    val appDrawerOpen by viewModel.appDrawerOpen.collectAsStateWithLifecycle()
    val appUsage by viewModel.appUsage.collectAsStateWithLifecycle()
    val desktopOverviewOpen by viewModel.desktopOverviewOpen.collectAsStateWithLifecycle()
    val freeformStatus by viewModel.freeformStatusFlow.collectAsStateWithLifecycle()
    val connectedDisplays by viewModel.connectedDisplays.collectAsStateWithLifecycle()
    val lastLaunchResult by viewModel.lastLaunchResult.collectAsStateWithLifecycle()

    val palette = remember(settings) { resolveGlassPalette(settings) }
    val activeProfile = remember(profiles) { profiles.find { it.isActive } ?: profiles.firstOrNull() ?: UserProfile() }
    val density = LocalDensity.current
    val context = LocalContext.current

    var snapPreview by remember { mutableStateOf(WindowSnapMode.NONE) }
    var previewAppId by remember { mutableStateOf<DesktopAppId?>(null) }

    LaunchedEffect(settings.brightnessPercent) {
        (context as? Activity)?.let { SystemIntegration.applyWindowBrightness(it, settings.brightnessPercent) }
    }

    // Android Back button acts naturally inside the desktop shell
    BackHandler(enabled = desktopOverviewOpen || appDrawerOpen || startMenuOpen || trayFlyout != TrayFlyout.NONE || contextMenu != null || altTabVisible || activeWindowId != null) {
        when {
            contextMenu != null -> viewModel.hideContextMenu()
            desktopOverviewOpen -> viewModel.closeDesktopOverview()
            appDrawerOpen -> viewModel.closeAppDrawer()
            startMenuOpen || trayFlyout != TrayFlyout.NONE || altTabVisible -> viewModel.dismissOverlays()
            previewAppId != null -> previewAppId = null
            activeWindowId != null -> viewModel.minimizeWindow(activeWindowId!!)
        }
    }

    val wallpaperRes = when (viewModel.getWallpaperDrawableName()) {
        "img_win12_horizon_light" -> R.drawable.img_win12_horizon_light
        "img_win12_horizon_dark" -> R.drawable.img_win12_horizon_dark
        "img_win11_bloom_light" -> R.drawable.img_win11_bloom_light
        "img_win11_bloom_dark" -> R.drawable.img_win11_bloom_dark
        "img_wallpaper_meadow" -> R.drawable.img_wallpaper_meadow
        "img_wallpaper_twilight" -> R.drawable.img_wallpaper_twilight
        else -> R.drawable.img_wallpaper_aurora
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // --- 1. Full-Bleed Desktop Wallpaper Layer ---
        if (settings.wallpaperPreset == WallpaperPreset.CUSTOM && settings.customWallpaperUri.isNotBlank() && !settings.wallpaperSlideshow) {
            AsyncImage(
                model = Uri.parse(settings.customWallpaperUri),
                contentDescription = "Desktop wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(wallpaperRes),
                contentDescription = "Desktop wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Subtle vignette for crisp white icon label readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (palette.isDark) 0.25f else 0.08f))
        )

        // --- 2. Main Desktop Shell (respects Taskbar Position) ---
        val workspaceContent: @Composable (Modifier) -> Unit = { mod ->
            BoxWithConstraints(
                modifier = mod
                    .then(if (settings.taskbarPosition != TaskbarPosition.TOP) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                viewModel.clearSelection()
                                viewModel.dismissOverlays()
                                previewAppId = null
                            },
                            onLongPress = { offset ->
                                val xDp = with(density) { offset.x.toDp().value }
                                val yDp = with(density) { offset.y.toDp().value }
                                viewModel.showContextMenu(xDp, yDp, null)
                            }
                        )
                    }
            ) {
                val vwDp = maxWidth.value
                val vhDp = maxHeight.value
                LaunchedEffect(vwDp, vhDp) {
                    viewModel.updateViewportSize(vwDp, vhDp)
                }

                // --- Desktop Icons Layer ---
                if (settings.showDesktopIcons) {
                    val activeIcons = remember(icons) { icons.filter { !it.inRecycleBin } }
                    val cellW = settings.iconSize.cellWidth
                    val cellH = settings.iconSize.cellHeight
                    val maxRows = ((vhDp - 16f) / cellH).toInt().coerceAtLeast(3)

                    activeIcons.forEachIndexed { idx, icon ->
                        val fallbackCol = (idx / maxRows).toFloat()
                        val fallbackRow = (idx % maxRows).toFloat()
                        val gx = if (settings.autoArrangeIcons) fallbackCol else icon.gridX
                        val gy = if (settings.autoArrangeIcons) fallbackRow else icon.gridY
                        val xDp = (gx * cellW + 8f).coerceIn(4f, (vwDp - cellW).coerceAtLeast(4f))
                        val yDp = (gy * cellH + 8f).coerceIn(4f, (vhDp - cellH).coerceAtLeast(4f))
                        val isSelected = icon.id in selectedIconIds

                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        with(density) { xDp.dp.toPx() }.roundToInt(),
                                        with(density) { yDp.dp.toPx() }.roundToInt()
                                    )
                                }
                                .width((cellW - 4f).dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSelected) Color(0x553399FF) else Color.Transparent)
                                .border(
                                    if (isSelected) 1.dp else 0.dp,
                                    if (isSelected) Color(0xCC93C5FD) else Color.Transparent,
                                    RoundedCornerShape(4.dp)
                                )
                                .combinedClickable(
                                    onClick = {
                                        if (isSelected) viewModel.openIcon(icon)
                                        else viewModel.selectIcon(icon.id)
                                    },
                                    onDoubleClick = { viewModel.openIcon(icon) },
                                    onLongClick = {
                                        viewModel.selectIcon(icon.id)
                                        viewModel.showContextMenu(xDp + 16f, yDp + 24f, icon.id)
                                    }
                                )
                                .pointerInput(icon.id, settings.autoArrangeIcons) {
                                    if (!settings.autoArrangeIcons) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            val dx = with(density) { dragAmount.x.toDp().value } / cellW
                                            val dy = with(density) { dragAmount.y.toDp().value } / cellH
                                            viewModel.moveIcon(icon.id, icon.gridX + dx, icon.gridY + dy)
                                        }
                                    }
                                }
                                .padding(vertical = 6.dp, horizontal = 3.dp)
                                .testTag("desktop_icon_${icon.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                when {
                                    icon.kind == "android_app" && !icon.packageName.isNullOrBlank() ->
                                        AndroidPackageIcon(icon.packageName, size = settings.iconSize.dpSize.dp)
                                    icon.kind == "folder" ->
                                        FolderGlyphIcon(size = settings.iconSize.dpSize.dp)
                                    else ->
                                        AeroAppIcon(icon.appId ?: DesktopAppId.FILE_EXPLORER, size = settings.iconSize.dpSize.dp)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = icon.name,
                                    style = TextStyle(
                                        fontFamily = AeroSansFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White,
                                        shadow = Shadow(
                                            color = Color.Black.copy(alpha = 0.85f),
                                            offset = androidx.compose.ui.geometry.Offset(0f, 1.5f),
                                            blurRadius = 3f
                                        )
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // --- Floating Interactive Desktop Gadgets Layer ---
                gadgets.forEach { gadget ->
                    DesktopGadgetCard(
                        gadget = gadget,
                        telemetry = telemetry,
                        slideshowIndex = slideshowIndex,
                        onMove = { dx, dy -> viewModel.moveGadget(gadget.id, dx, dy) },
                        onResize = { dw, dh -> viewModel.resizeGadget(gadget.id, dw, dh) },
                        onUpdateNote = { text -> viewModel.updateGadgetNote(gadget.id, text) },
                        onRemove = { viewModel.removeGadget(gadget.id) }
                    )
                }

                // --- Subtle Workspace indicator badge when on Desktop 2-4 ---
                if (currentWorkspace > 0) {
                    Text(
                        text = "Desktop ${currentWorkspace + 1}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .clickable { viewModel.switchWorkspace(0) }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // --- Aero Snap Preview Zone ---
                AeroSnapPreviewOverlay(snapPreview, vwDp, vhDp)

                // --- Floating Multitasking Windows Layer ---
                val visibleWindows = remember(windows, currentWorkspace) {
                    windows
                        .filter { it.workspace == currentWorkspace && !it.isMinimized }
                        .sortedWith(compareBy({ it.alwaysOnTop }, { it.zIndex }))
                }
                visibleWindows.forEach { win ->
                    AeroWindowFrame(
                        window = win,
                        isActive = win.id == activeWindowId,
                        aeroPeek = aeroPeek,
                        palette = palette,
                        viewportWidthDp = vwDp,
                        viewportHeightDp = vhDp,
                        onFocus = { viewModel.focusWindow(win.id) },
                        onMinimize = { viewModel.minimizeWindow(win.id) },
                        onMaximizeRestore = { viewModel.maximizeOrRestoreWindow(win.id) },
                        onClose = { viewModel.closeWindow(win.id) },
                        onMove = { dx, dy -> viewModel.moveWindow(win.id, dx, dy) },
                        onResize = { dw, dh -> viewModel.resizeWindow(win.id, dw, dh) },
                        onResizeEdges = { dx, dy, dw, dh -> viewModel.resizeWindowFromEdges(win.id, dx, dy, dw, dh) },
                        onSnap = { mode -> viewModel.snapWindow(win.id, mode) },
                        onToggleAlwaysOnTop = { viewModel.toggleAlwaysOnTop(win.id) },
                        onAeroShake = { viewModel.aeroShake(win.id) },
                        onSnapPreviewChanged = { snapPreview = it }
                    ) {
                        RenderWindowApp(
                            window = win,
                            viewModel = viewModel,
                            palette = palette,
                            files = files,
                            recycledIcons = icons.filter { it.inRecycleBin },
                            notes = notes,
                            profiles = profiles,
                            activeProfile = activeProfile,
                            windows = windows.filter { it.workspace == currentWorkspace },
                            installedApps = installedApps,
                            telemetry = telemetry,
                            settings = settings,
                            clipboardHistory = clipboardHistory,
                            fileClipboard = fileClipboard,
                            freeformStatus = freeformStatus,
                            connectedDisplays = connectedDisplays,
                            lastLaunchResult = lastLaunchResult
                        )
                    }
                }

                // --- Start Menu Popup ---
                val startAlign = when {
                    settings.taskbarPosition == TaskbarPosition.TOP && settings.taskbarAlignment == TaskbarAlignment.CENTER -> Alignment.TopCenter
                    settings.taskbarPosition == TaskbarPosition.TOP -> Alignment.TopStart
                    settings.taskbarAlignment == TaskbarAlignment.CENTER -> Alignment.BottomCenter
                    else -> Alignment.BottomStart
                }
                AnimatedVisibility(
                    visible = startMenuOpen,
                    enter = fadeIn() + slideInVertically { it / 8 },
                    exit = fadeOut() + slideOutVertically { it / 8 },
                    modifier = Modifier
                        .align(startAlign)
                        .padding(start = 6.dp, end = 6.dp, bottom = 6.dp, top = 6.dp)
                ) {
                    Windows7StartMenu(
                        settings = settings,
                        palette = palette,
                        profile = activeProfile,
                        installedApps = installedApps,
                        onOpenApp = { appId, path -> viewModel.openWindow(appId, initialPath = path) },
                        onLaunchAndroidApp = { viewModel.launchAndroidApp(it) },
                        onPinAndroidToDesktop = { viewModel.addAndroidAppToDesktop(it) },
                        onPowerAction = { viewModel.performPowerAction(it) },
                        onDismiss = { viewModel.dismissOverlays() },
                        onReorderPinned = { appId, moveLeft -> viewModel.reorderPinnedApp(appId, moveLeft) },
                        onOpenAllAppsDrawer = { viewModel.openAppDrawer() }
                    )
                }

                // --- System Tray Flyout Popup ---
                AnimatedVisibility(
                    visible = trayFlyout != TrayFlyout.NONE,
                    enter = fadeIn() + slideInVertically { it / 8 },
                    exit = fadeOut() + slideOutVertically { it / 8 },
                    modifier = Modifier
                        .align(
                            if (settings.taskbarPosition == TaskbarPosition.TOP) Alignment.TopEnd
                            else Alignment.BottomEnd
                        )
                        .padding(end = 8.dp, bottom = 6.dp, top = 6.dp)
                ) {
                    TrayFlyoutCard(
                        flyout = trayFlyout,
                        telemetry = telemetry,
                        settings = settings,
                        notifications = notifications,
                        onVolumeChange = { viewModel.setVolumePercent(it) },
                        onPowerPlanChange = { plan -> viewModel.updateSettings { it.copy(powerPlan = plan) } },
                        onOpenApp = { viewModel.openWindow(it) },
                        onClearNotifications = { viewModel.clearNotifications() },
                        onDismiss = { viewModel.dismissOverlays() },
                        palette = palette,
                        onBrightnessChange = { pct -> viewModel.updateSettings { it.copy(brightnessPercent = pct) } },
                        onToggleTheme = {
                            viewModel.updateSettings {
                                val nextDark = !palette.isDark
                                it.copy(
                                    themePreset = if (nextDark) ThemePreset.WIN12_DARK else ThemePreset.WIN12_LIGHT,
                                    wallpaperPreset = when (it.wallpaperPreset) {
                                        WallpaperPreset.WIN12_LIGHT, WallpaperPreset.WIN12_DARK ->
                                            if (nextDark) WallpaperPreset.WIN12_DARK else WallpaperPreset.WIN12_LIGHT
                                        WallpaperPreset.BLOOM_LIGHT, WallpaperPreset.BLOOM_DARK ->
                                            if (nextDark) WallpaperPreset.BLOOM_DARK else WallpaperPreset.BLOOM_LIGHT
                                        else -> it.wallpaperPreset
                                    }
                                )
                            }
                        },
                        onToggleFreeform = {
                            viewModel.updateSettings { it.copy(launchAppsInFreeform = !it.launchAppsInFreeform) }
                        }
                    )
                }

                // --- Taskbar Grouped Window Thumbnail Strip ---
                previewAppId?.let { appId ->
                    val matching = windows.filter { it.appId == appId && it.workspace == currentWorkspace }
                    if (matching.isNotEmpty()) {
                        LazyRow(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp, start = 12.dp, end = 12.dp)
                                .shadow(16.dp, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xDD10263F))
                                .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(matching) { w ->
                                Column(
                                    modifier = Modifier
                                        .width(126.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .clickable {
                                            viewModel.focusWindow(w.id)
                                            previewAppId = null
                                        }
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AeroAppIcon(w.appId, size = 30.dp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(w.title, fontSize = 10.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // --- Right-Click / Long-Press Context Menu ---
                contextMenu?.let { cm ->
                    val menuX = cm.xDp.coerceIn(8f, (vwDp - 208f).coerceAtLeast(8f))
                    val menuY = cm.yDp.coerceIn(8f, (vhDp - 290f).coerceAtLeast(8f))
                    val targetIcon = cm.targetIconId?.let { id -> icons.find { it.id == id } }
                    Column(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    with(density) { menuX.dp.toPx() }.roundToInt(),
                                    with(density) { menuY.dp.toPx() }.roundToInt()
                                )
                            }
                            .width(198.dp)
                            .shadow(16.dp, RoundedCornerShape(4.dp))
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFF6F8FA))
                            .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(4.dp))
                            .padding(vertical = 4.dp)
                    ) {
                        if (cm.isTaskbarMenu) {
                            ContextMenuItem("Taskbar Settings") {
                                viewModel.openWindow(DesktopAppId.DEFAULT_PROGRAMS)
                                viewModel.hideContextMenu()
                            }
                            ContextMenuItem(
                                when (settings.taskbarAlignment) {
                                    TaskbarAlignment.CENTER -> "Align Taskbar Left"
                                    TaskbarAlignment.LEFT -> "Align Taskbar Right"
                                    TaskbarAlignment.RIGHT -> "Align Taskbar Center"
                                }
                            ) {
                                viewModel.updateSettings {
                                    val next = when (it.taskbarAlignment) {
                                        TaskbarAlignment.CENTER -> TaskbarAlignment.LEFT
                                        TaskbarAlignment.LEFT -> TaskbarAlignment.RIGHT
                                        TaskbarAlignment.RIGHT -> TaskbarAlignment.CENTER
                                    }
                                    it.copy(taskbarAlignment = next)
                                }
                                viewModel.hideContextMenu()
                            }
                            ContextMenuItem(if (settings.floatingTaskbarDock) "Classic Full-Width Bar" else "Floating Dock Style") {
                                viewModel.updateSettings { it.copy(floatingTaskbarDock = !it.floatingTaskbarDock) }
                                viewModel.hideContextMenu()
                            }
                            ContextMenuItem(if (settings.showTaskbarSearch) "Hide Search Pill" else "Show Search Pill") {
                                viewModel.updateSettings { it.copy(showTaskbarSearch = !it.showTaskbarSearch) }
                                viewModel.hideContextMenu()
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            ContextMenuItem("Desktop Overview") {
                                viewModel.hideContextMenu()
                                viewModel.toggleDesktopOverview()
                            }
                            ContextMenuItem("All Apps Drawer") {
                                viewModel.hideContextMenu()
                                viewModel.openAppDrawer()
                            }
                            ContextMenuItem("Task Manager") {
                                viewModel.openWindow(DesktopAppId.TASK_MANAGER)
                                viewModel.hideContextMenu()
                            }
                            ContextMenuItem("Show Desktop") {
                                viewModel.showDesktop()
                                viewModel.hideContextMenu()
                            }
                        } else if (targetIcon != null) {
                            ContextMenuItem("Open") { viewModel.openIcon(targetIcon) }
                            ContextMenuItem("Rename (F2)") { viewModel.requestRenameIcon(targetIcon) }
                            if (targetIcon.appId != null) {
                                ContextMenuItem("Pin / Unpin Taskbar") { viewModel.togglePinApp(targetIcon.appId) }
                            }
                            if (!targetIcon.isSystem) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                                ContextMenuItem("Delete to Recycle Bin") { viewModel.deleteIconToRecycleBin(targetIcon.id) }
                            }
                        } else {
                            ContextMenuItem("Refresh") { viewModel.refreshDesktop() }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            ContextMenuItem("New Folder") { viewModel.openNewFolderDialog() }
                            ContextMenuItem("New Shortcut") { viewModel.openNewShortcutDialog() }
                            ContextMenuItem("All Apps Drawer") { viewModel.hideContextMenu(); viewModel.openAppDrawer() }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            ContextMenuItem("Sort by Name") { viewModel.sortIcons(IconSortMode.NAME); viewModel.hideContextMenu() }
                            ContextMenuItem("Sort by Type") { viewModel.sortIcons(IconSortMode.TYPE); viewModel.hideContextMenu() }
                            ContextMenuItem(if (settings.showDesktopIcons) "Hide desktop icons" else "Show desktop icons") {
                                viewModel.updateSettings { it.copy(showDesktopIcons = !it.showDesktopIcons) }
                                viewModel.hideContextMenu()
                            }
                            ContextMenuItem("Icons: ${settings.iconSize.label} (cycle)") {
                                val next = when (settings.iconSize) {
                                    IconSizePreset.SMALL -> IconSizePreset.MEDIUM
                                    IconSizePreset.MEDIUM -> IconSizePreset.LARGE
                                    IconSizePreset.LARGE -> IconSizePreset.SMALL
                                }
                                viewModel.updateSettings { it.copy(iconSize = next) }
                                viewModel.hideContextMenu()
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            ContextMenuItem("Gadgets") { viewModel.openWindow(DesktopAppId.DESKTOP_GADGETS) }
                            ContextMenuItem("Next Desktop (${currentWorkspace + 1}/4)") {
                                viewModel.switchWorkspace((currentWorkspace + 1) % 4)
                            }
                            ContextMenuItem("Screen Scaling") { viewModel.openWindow(DesktopAppId.MAGNIFIER) }
                            ContextMenuItem("Personalize") { viewModel.openWindow(DesktopAppId.PERSONALIZATION) }
                        }
                    }
                }

                // --- Alt+Tab Window Switcher Overlay ---
                if (altTabVisible) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)).clickable { viewModel.dismissOverlays() },
                        contentAlignment = Alignment.Center
                    ) {
                        LazyRow(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xDD10263F))
                                .border(1.5.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(windows.filter { it.workspace == currentWorkspace }) { w ->
                                Column(
                                    modifier = Modifier
                                        .width(104.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (w.id == activeWindowId) Color(0x5538BDF8) else Color.White.copy(alpha = 0.1f))
                                        .clickable {
                                            viewModel.focusWindow(w.id)
                                            viewModel.dismissOverlays()
                                        }
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AeroAppIcon(w.appId, size = 34.dp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(w.title, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // --- Transient Toast Notification ---
                AnimatedVisibility(
                    visible = toastMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xDD0F172A))
                            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(toastMessage ?: "", color = Color.White, fontSize = 12.sp, fontFamily = AeroSansFamily)
                    }
                }
            }
        }

        val taskbarComposable: @Composable (Modifier) -> Unit = { mod ->
            Windows7Taskbar(
                settings = settings,
                palette = palette,
                windows = windows,
                activeWindowId = activeWindowId,
                currentWorkspace = currentWorkspace,
                startMenuOpen = startMenuOpen,
                telemetry = telemetry,
                notificationCount = notifications.size,
                onStartClick = { viewModel.toggleStartMenu() },
                onTaskbarAppClick = { viewModel.onTaskbarAppClick(it) },
                onWindowSelect = { viewModel.focusWindow(it) },
                onTrayClick = { viewModel.toggleTrayFlyout(it) },
                onShowDesktopClick = { viewModel.showDesktop() },
                onAeroPeekToggle = { viewModel.setAeroPeek(!aeroPeek) },
                onShowWindowPreviews = { previewAppId = if (previewAppId == it) null else it },
                onSwipeUpAppDrawer = { viewModel.openAppDrawer() },
                onTaskbarLongPress = {
                    viewModel.showContextMenu(16f, 200f, targetIconId = null, isTaskbarMenu = true)
                },
                onOpenOverview = { viewModel.toggleDesktopOverview() },
                modifier = mod
            )
        }

        when (settings.taskbarPosition) {
            TaskbarPosition.BOTTOM -> Column(modifier = Modifier.fillMaxSize()) {
                workspaceContent(Modifier.weight(1f).fillMaxWidth())
                taskbarComposable(Modifier.fillMaxWidth())
            }
            TaskbarPosition.TOP -> Column(modifier = Modifier.fillMaxSize()) {
                taskbarComposable(Modifier.fillMaxWidth())
                workspaceContent(Modifier.weight(1f).fillMaxWidth())
            }
            TaskbarPosition.LEFT -> Row(modifier = Modifier.fillMaxSize()) {
                taskbarComposable(Modifier.fillMaxHeight())
                workspaceContent(Modifier.weight(1f).fillMaxHeight())
            }
            TaskbarPosition.RIGHT -> Row(modifier = Modifier.fillMaxSize()) {
                workspaceContent(Modifier.weight(1f).fillMaxHeight())
                taskbarComposable(Modifier.fillMaxHeight())
            }
        }

        // --- 3. Bottom-Swipe All Apps Drawer ---
        AnimatedVisibility(
            visible = appDrawerOpen,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.fillMaxSize()
        ) {
            AllAppsDrawerOverlay(
                installedApps = installedApps,
                appUsage = appUsage,
                freeformStatus = freeformStatus,
                palette = palette,
                onLaunchApp = { app, preferFreeform -> viewModel.launchAndroidApp(app, preferFreeform) },
                onLaunchWithMode = { app, mode -> viewModel.launchAndroidAppWithMode(app, mode) },
                onPinToDesktop = { viewModel.addAndroidAppToDesktop(it) },
                onRefresh = { viewModel.refreshInstalledApps() },
                onDismiss = { viewModel.closeAppDrawer() }
            )
        }

        // --- 3b. Windows 12 Task View / Desktop Overview ---
        AnimatedVisibility(
            visible = desktopOverviewOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            DesktopOverviewOverlay(
                windows = windows,
                currentWorkspace = currentWorkspace,
                activeWindowId = activeWindowId,
                palette = palette,
                onSwitchWorkspace = { viewModel.switchWorkspace(it) },
                onFocusWindow = { viewModel.focusWindow(it) },
                onCloseWindow = { viewModel.closeWindow(it) },
                onMinimizeAll = { viewModel.showDesktop() },
                onRestoreAll = { viewModel.restoreAllWindows() },
                onDismiss = { viewModel.closeDesktopOverview() }
            )
        }

        // --- 4. Welcome / Logon / PIN Lock / Power / Screen Saver Overlay ---
        PowerAndWelcomeOverlay(
            state = powerOverlay,
            profiles = profiles,
            activeProfile = activeProfile,
            onSelectProfile = { viewModel.switchProfile(it) },
            onVerifyPin = { prof, pin -> viewModel.verifyPin(prof, pin) },
            onUnlock = { viewModel.unlockDesktop() },
            onWake = { viewModel.wakeFromOverlay() }
        )
    }

    // --- Dialogs ---
    renameDialogTarget?.let { target ->
        var text by remember(target.id) { mutableStateOf(target.name) }
        AlertDialog(
            onDismissRequest = { viewModel.dismissRenameDialog() },
            title = { Text("Rename Shortcut") },
            text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true) },
            confirmButton = { Button(onClick = { viewModel.confirmRenameIcon(target.id, text) }) { Text("Rename") } },
            dismissButton = { TextButton(onClick = { viewModel.dismissRenameDialog() }) { Text("Cancel") } }
        )
    }

    if (newFolderDialogOpen) {
        var name by remember { mutableStateOf("New folder") }
        AlertDialog(
            onDismissRequest = { viewModel.dismissNewFolderDialog() },
            title = { Text("Create Desktop Folder") },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true) },
            confirmButton = { Button(onClick = { viewModel.createDesktopFolder(name) }) { Text("Create") } },
            dismissButton = { TextButton(onClick = { viewModel.dismissNewFolderDialog() }) { Text("Cancel") } }
        )
    }

    if (newShortcutDialogOpen) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissNewShortcutDialog() },
            title = { Text("Add Desktop Shortcut") },
            text = {
                LazyColumn(modifier = Modifier.height(260.dp)) {
                    items(DesktopAppId.entries) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.addAppToDesktop(app) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AeroAppIcon(app, size = 26.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(app.title, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { viewModel.dismissNewShortcutDialog() }) { Text("Close") } }
        )
    }
}

@Composable
private fun ContextMenuItem(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(text = label, fontFamily = AeroSansFamily, fontSize = 12.sp, color = Color(0xFF111827))
    }
}

@Composable
private fun RenderWindowApp(
    window: DesktopWindow,
    viewModel: DesktopViewModel,
    palette: com.example.data.AeroGlassPalette,
    files: List<com.example.data.VirtualFileItem>,
    recycledIcons: List<DesktopIconItem>,
    notes: List<com.example.data.StickyNoteItem>,
    profiles: List<UserProfile>,
    activeProfile: UserProfile,
    windows: List<DesktopWindow>,
    installedApps: List<com.example.data.InstalledAppInfo>,
    telemetry: com.example.data.DeviceTelemetry,
    settings: com.example.data.DesktopSettings,
    clipboardHistory: List<com.example.data.ClipboardEntry>,
    fileClipboard: com.example.data.FileClipboard,
    freeformStatus: com.example.data.FreeformSupportStatus,
    connectedDisplays: List<com.example.data.ConnectedDisplayInfo>,
    lastLaunchResult: com.example.data.AppLaunchResult?
) {
    when (window.appId) {
        DesktopAppId.FILE_EXPLORER, DesktopAppId.COMPUTER, DesktopAppId.RECYCLE_BIN -> FileExplorerApp(
            initialPath = when (window.appId) {
                DesktopAppId.COMPUTER -> "Computer"
                DesktopAppId.RECYCLE_BIN -> "Recycle Bin"
                else -> window.initialPath ?: "C:\\Users\\Aero\\Documents"
            },
            isRecycleBinMode = window.appId == DesktopAppId.RECYCLE_BIN,
            files = files,
            recycledIcons = recycledIcons,
            clipboard = fileClipboard,
            telemetry = telemetry,
            palette = palette,
            onCreateFolder = { p, n -> viewModel.createVirtualFolder(p, n) },
            onRenameFile = { id, n -> viewModel.renameFile(id, n) },
            onDeleteFile = { id -> viewModel.moveFileToRecycleBin(id) },
            onRestoreFile = { id -> viewModel.restoreFile(id) },
            onRestoreIcon = { id -> viewModel.restoreIconFromRecycleBin(id) },
            onEmptyRecycleBin = { viewModel.emptyRecycleBin() },
            onCopyCut = { ids, cut -> viewModel.copyFilesToClipboard(ids, cut) },
            onPaste = { target -> viewModel.pasteFilesInto(target) },
            onImportExternalFile = { uri, name, mime, folder -> viewModel.addExternalMediaFile(uri, name, mime, folder) },
            onOpenInApp = { appId, title, fid -> viewModel.openWindow(appId, title, initialFileId = fid) },
            onCreateZip = { ids, archiveName -> viewModel.createZipArchiveFromFiles(ids, archiveName) },
            onExtractZip = { file -> viewModel.extractZipArchiveFile(file) }
        )

        DesktopAppId.CONTROL_PANEL,
        DesktopAppId.PERSONALIZATION,
        DesktopAppId.SYSTEM_PROPERTIES,
        DesktopAppId.DESKTOP_GADGETS,
        DesktopAppId.DEFAULT_PROGRAMS -> ControlPanelApp(
            initialSection = when (window.appId) {
                DesktopAppId.PERSONALIZATION -> ControlSection.PERSONALIZATION
                DesktopAppId.SYSTEM_PROPERTIES -> ControlSection.SYSTEM
                DesktopAppId.DESKTOP_GADGETS -> ControlSection.GADGETS
                DesktopAppId.DEFAULT_PROGRAMS -> ControlSection.TASKBAR
                else -> ControlSection.HOME
            },
            settings = settings,
            palette = palette,
            telemetry = telemetry,
            profiles = profiles,
            activeProfile = activeProfile,
            onUpdateSettings = { viewModel.updateSettings(it) },
            onUpdateProfile = { name, av, pin -> viewModel.updateActiveProfile(name, av, pin) },
            onCreateProfile = { name, pin -> viewModel.createProfile(name, pin) },
            onSwitchProfile = { viewModel.switchProfile(it) },
            onAddGadget = { viewModel.addGadget(it) },
            onLaunchScreenSaver = { viewModel.launchScreenSaver() },
            onOpenApp = { viewModel.openWindow(it) },
            onExportJson = { viewModel.exportBackupJson() },
            onImportJson = { viewModel.importBackupJson(it) },
            onResetDefaults = { viewModel.resetSettingsToDefaults() },
            onCopyBackup = { viewModel.copyTextToClipboard(it, "Aero7 Backup") },
            freeformStatus = freeformStatus,
            onApplyDesktopMode = { viewModel.applyDesktopMode(it) },
            connectedDisplays = connectedDisplays,
            lastLaunchResult = lastLaunchResult,
            onRefreshDiagnostics = { viewModel.refreshFreeformStatus(); viewModel.showToast("Refreshed diagnostics") }
        )

        DesktopAppId.NOTEPAD -> NotepadApp(
            initialFile = window.initialFileId?.let { id -> files.find { it.id == id } },
            palette = palette,
            onSave = { id, name, path, content -> viewModel.saveTextFile(id, name, path, content) },
            onTitleChanged = { viewModel.updateWindowTitle(window.id, it) },
            onNotify = { viewModel.showToast(it) }
        )

        DesktopAppId.WORDPAD -> WordPadApp(
            palette = palette,
            onSave = { id, name, path, content -> viewModel.saveTextFile(id, name, path, content) },
            onNotify = { viewModel.showToast(it) }
        )

        DesktopAppId.STICKY_NOTES -> StickyNotesApp(
            notes = notes,
            onAdd = { viewModel.addStickyNote(it) },
            onUpdate = { viewModel.updateStickyNote(it) },
            onDelete = { viewModel.deleteStickyNote(it) }
        )

        DesktopAppId.COMMAND_PROMPT -> CommandPromptApp(
            files = files,
            windows = windows,
            telemetry = telemetry,
            installedApps = installedApps,
            onCreateFolder = { p, n -> viewModel.createVirtualFolder(p, n) },
            onOpenApp = { viewModel.openWindow(it) }
        )

        DesktopAppId.CALCULATOR -> CalculatorApp(palette = palette)
        DesktopAppId.PAINT -> PaintApp(palette = palette, onNotify = { viewModel.showToast(it) })
        DesktopAppId.PHOTO_VIEWER -> PhotoViewerApp(
            files = files,
            initialFileId = window.initialFileId,
            palette = palette,
            onSetWallpaperUri = { uri ->
                viewModel.updateSettings { it.copy(wallpaperPreset = WallpaperPreset.CUSTOM, customWallpaperUri = uri, wallpaperSlideshow = false) }
            },
            onImportImage = { uri, name ->
                viewModel.addExternalMediaFile(uri, name, "image/jpeg", "C:\\Users\\Aero\\Pictures")
            },
            onNotify = { viewModel.showToast(it) }
        )
        DesktopAppId.SNIPPING_TOOL -> SnippingToolApp(palette = palette, onNotify = { viewModel.showToast(it) })
        DesktopAppId.SOUND_RECORDER -> SoundRecorderApp(palette = palette, onNotify = { viewModel.showToast(it) })
        DesktopAppId.MEDIA_PLAYER -> MediaPlayerApp(palette = palette, onNotify = { viewModel.showToast(it) })
        DesktopAppId.CHARACTER_MAP -> CharacterMapApp(palette = palette, onCopy = { viewModel.copyTextToClipboard(it) })
        DesktopAppId.CALENDAR -> CalendarApp(palette = palette)
        DesktopAppId.CLIPBOARD_VIEWER -> ClipboardHistoryApp(clipboardHistory, palette, onCopy = { viewModel.copyTextToClipboard(it) })
        DesktopAppId.GAMES -> GamesMinesweeperApp(palette = palette)
        DesktopAppId.TASK_MANAGER -> TaskManagerApp(
            windows = windows,
            telemetry = telemetry,
            installedApps = installedApps,
            palette = palette,
            onFocusWindow = { viewModel.focusWindow(it) },
            onCloseWindow = { viewModel.closeWindow(it) },
            onLaunchAndroidApp = { viewModel.launchAndroidApp(it) }
        )
        DesktopAppId.NETWORK -> NetworkCenterApp(telemetry = telemetry, palette = palette)
        DesktopAppId.APPS_DRAWER -> AppsDrawerApp(
            installedApps = installedApps,
            palette = palette,
            onRefresh = { viewModel.refreshInstalledApps() },
            onLaunch = { viewModel.launchAndroidApp(it) },
            onPinToDesktop = { viewModel.addAndroidAppToDesktop(it) }
        )
        DesktopAppId.DEVICES_PRINTERS -> DevicesPrintersApp(telemetry = telemetry, palette = palette)
        DesktopAppId.MAGNIFIER -> MagnifierApp(
            settingsScale = settings.desktopScale,
            onScaleChange = { sc -> viewModel.updateSettings { it.copy(desktopScale = sc) } },
            palette = palette
        )
        DesktopAppId.HELP_SUPPORT -> HelpSupportApp(palette = palette)
        DesktopAppId.PDF_VIEWER -> PdfViewerApp(
            files = files,
            initialFileId = window.initialFileId,
            palette = palette,
            onNotify = { viewModel.showToast(it) }
        )
        DesktopAppId.VIDEO_PLAYER -> VideoPlayerApp(
            files = files,
            initialFileId = window.initialFileId,
            palette = palette,
            onNotify = { viewModel.showToast(it) }
        )
        DesktopAppId.CLOCK -> ClockApp(palette = palette)
        DesktopAppId.BROWSER -> {
            val ctx = LocalContext.current
            Column(
                modifier = Modifier.fillMaxSize().background(palette.contentBg).padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AeroAppIcon(DesktopAppId.BROWSER, size = 48.dp)
                Spacer(Modifier.height(10.dp))
                Text("Microsoft Edge / Default Browser", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = palette.textPrimary)
                Spacer(Modifier.height(10.dp))
                Button(onClick = { SystemIntegration.openDefaultBrowser(ctx) }) {
                    Text("Open Default Browser", fontSize = 12.sp)
                }
            }
        }
    }
}
