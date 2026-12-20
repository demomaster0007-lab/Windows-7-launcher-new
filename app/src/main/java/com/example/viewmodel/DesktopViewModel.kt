package com.example.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLaunchMode
import com.example.data.AppLaunchResult
import com.example.data.AppUsageEntity
import com.example.data.ClipboardEntry
import com.example.data.ConnectedDisplayInfo
import com.example.data.ContextMenuState
import com.example.data.DesktopAppId
import com.example.data.DesktopDatabase
import com.example.data.DesktopMode
import com.example.data.FreeformSupportStatus
import com.example.data.TaskbarAlignment
import com.example.data.DesktopIconItem
import com.example.data.DesktopRepository
import com.example.data.DesktopSettings
import com.example.data.DesktopWindow
import com.example.data.DeviceTelemetry
import com.example.data.FileClipboard
import com.example.data.GadgetItem
import com.example.data.GadgetType
import com.example.data.IconSizePreset
import com.example.data.IconSortMode
import com.example.data.InstalledAppInfo
import com.example.data.NotificationEntry
import com.example.data.PowerAction
import com.example.data.StickyNoteItem
import com.example.data.SystemIntegration
import com.example.data.TaskbarPosition
import com.example.data.ThemePreset
import com.example.data.UserProfile
import com.example.data.VirtualFileItem
import com.example.data.WallpaperFit
import com.example.data.WallpaperPreset
import com.example.data.WindowSnapMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class PowerOverlayState {
    NONE,
    WELCOME_LOCK,
    LOGGING_ON,
    RESTARTING,
    SLEEPING,
    SHUTDOWN,
    SCREENSAVER
}

enum class TrayFlyout {
    NONE,
    QUICK_SETTINGS,
    VOLUME,
    NETWORK,
    BATTERY,
    CLOCK,
    NOTIFICATIONS,
    HIDDEN_ICONS
}

class DesktopViewModel(application: Application) : AndroidViewModel(application) {
    private val context: Context = application.applicationContext
    private val db = DesktopDatabase.getInstance(context)
    val repository = DesktopRepository(context, db.desktopDao())

    val icons: StateFlow<List<DesktopIconItem>> = repository.icons
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val files: StateFlow<List<VirtualFileItem>> = repository.files
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val gadgets: StateFlow<List<GadgetItem>> = repository.gadgets
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val notes: StateFlow<List<StickyNoteItem>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val profiles: StateFlow<List<UserProfile>> = repository.profiles
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val settings: StateFlow<DesktopSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, DesktopSettings())

    private val _windows = MutableStateFlow<List<DesktopWindow>>(emptyList())
    val windows: StateFlow<List<DesktopWindow>> = _windows.asStateFlow()

    private val _activeWindowId = MutableStateFlow<String?>(null)
    val activeWindowId: StateFlow<String?> = _activeWindowId.asStateFlow()

    private val _selectedIconIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedIconIds: StateFlow<Set<String>> = _selectedIconIds.asStateFlow()

    private val _startMenuOpen = MutableStateFlow(false)
    val startMenuOpen: StateFlow<Boolean> = _startMenuOpen.asStateFlow()

    private val _appDrawerOpen = MutableStateFlow(false)
    val appDrawerOpen: StateFlow<Boolean> = _appDrawerOpen.asStateFlow()

    val appUsage: StateFlow<List<AppUsageEntity>> = repository.appUsage
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _freeformStatus = MutableStateFlow(SystemIntegration.getFreeformSupportStatus(context))
    val freeformStatusFlow: StateFlow<FreeformSupportStatus> = _freeformStatus.asStateFlow()
    val freeformStatus: FreeformSupportStatus get() = _freeformStatus.value

    private val _connectedDisplays = MutableStateFlow(SystemIntegration.getConnectedDisplays(context))
    val connectedDisplays: StateFlow<List<ConnectedDisplayInfo>> = _connectedDisplays.asStateFlow()

    private val _lastLaunchResult = MutableStateFlow<AppLaunchResult?>(null)
    val lastLaunchResult: StateFlow<AppLaunchResult?> = _lastLaunchResult.asStateFlow()

    private val _desktopOverviewOpen = MutableStateFlow(false)
    val desktopOverviewOpen: StateFlow<Boolean> = _desktopOverviewOpen.asStateFlow()

    private var androidLaunchCascade = 0

    private val _trayFlyout = MutableStateFlow(TrayFlyout.NONE)
    val trayFlyout: StateFlow<TrayFlyout> = _trayFlyout.asStateFlow()

    private val _contextMenu = MutableStateFlow<ContextMenuState?>(null)
    val contextMenu: StateFlow<ContextMenuState?> = _contextMenu.asStateFlow()

    private val _aeroPeekActive = MutableStateFlow(false)
    val aeroPeekActive: StateFlow<Boolean> = _aeroPeekActive.asStateFlow()

    private val _altTabVisible = MutableStateFlow(false)
    val altTabVisible: StateFlow<Boolean> = _altTabVisible.asStateFlow()

    private val _currentWorkspace = MutableStateFlow(0)
    val currentWorkspace: StateFlow<Int> = _currentWorkspace.asStateFlow()

    private val _powerOverlay = MutableStateFlow(PowerOverlayState.LOGGING_ON)
    val powerOverlay: StateFlow<PowerOverlayState> = _powerOverlay.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _telemetry = MutableStateFlow(SystemIntegration.readDeviceTelemetry(context))
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationEntry>>(
        listOf(
            NotificationEntry(
                title = "Aero7 Desktop 26H2",
                message = "Upgraded safely with all user data preserved. Swipe up from bottom bar for All Apps.",
                appId = DesktopAppId.CONTROL_PANEL
            )
        )
    )
    val notifications: StateFlow<List<NotificationEntry>> = _notifications.asStateFlow()

    private val _clipboardHistory = MutableStateFlow<List<ClipboardEntry>>(emptyList())
    val clipboardHistory: StateFlow<List<ClipboardEntry>> = _clipboardHistory.asStateFlow()

    private val _fileClipboard = MutableStateFlow(FileClipboard())
    val fileClipboard: StateFlow<FileClipboard> = _fileClipboard.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _renameIconDialog = MutableStateFlow<DesktopIconItem?>(null)
    val renameIconDialog: StateFlow<DesktopIconItem?> = _renameIconDialog.asStateFlow()

    private val _newShortcutDialogOpen = MutableStateFlow(false)
    val newShortcutDialogOpen: StateFlow<Boolean> = _newShortcutDialogOpen.asStateFlow()

    private val _newFolderDialogOpen = MutableStateFlow(false)
    val newFolderDialogOpen: StateFlow<Boolean> = _newFolderDialogOpen.asStateFlow()

    private val _desktopViewportWidthDp = MutableStateFlow(412f)
    private val _desktopViewportHeightDp = MutableStateFlow(760f)

    private val _slideshowIndex = MutableStateFlow(0)
    val slideshowIndex: StateFlow<Int> = _slideshowIndex.asStateFlow()

    private var zCounter = 10
    private var prePeekMinimizedSnapshot: Map<String, Boolean> = emptyMap()

    init {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.ensureSeeded()
            }
            refreshInstalledApps()
            // Restore previous session windows gently without locking desktop
            val restored = withContext(Dispatchers.IO) { repository.loadWindowSession() }
            if (restored.isNotEmpty()) {
                _windows.value = restored
                zCounter = (restored.maxOfOrNull { it.zIndex } ?: 10) + 1
                _activeWindowId.value = restored.filter { !it.isMinimized }.maxByOrNull { it.zIndex }?.id
            }
            // Brief authentic Windows 7 Welcome boot animation
            delay(850)
            if (_powerOverlay.value == PowerOverlayState.LOGGING_ON) {
                _powerOverlay.value = PowerOverlayState.NONE
            }
        }

        // Periodic live device telemetry polling (RAM, battery, network, volume)
        viewModelScope.launch {
            while (true) {
                _telemetry.value = withContext(Dispatchers.IO) {
                    SystemIntegration.readDeviceTelemetry(context)
                }
                delay(4000)
            }
        }

        // Wallpaper slideshow ticker
        viewModelScope.launch {
            while (true) {
                delay(12_000)
                if (settings.value.wallpaperSlideshow) {
                    _slideshowIndex.update { (it + 1) % 3 }
                }
            }
        }
    }

    fun updateViewportSize(widthDp: Float, heightDp: Float) {
        if (widthDp > 100f && heightDp > 100f) {
            _desktopViewportWidthDp.value = widthDp
            _desktopViewportHeightDp.value = heightDp
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) {
                SystemIntegration.queryInstalledApps(context)
            }
            _installedApps.value = apps
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
        viewModelScope.launch {
            delay(2600)
            if (_toastMessage.value == msg) _toastMessage.value = null
        }
    }

    fun dismissOverlays() {
        _startMenuOpen.value = false
        _appDrawerOpen.value = false
        _desktopOverviewOpen.value = false
        _trayFlyout.value = TrayFlyout.NONE
        _contextMenu.value = null
        _altTabVisible.value = false
    }

    fun toggleDesktopOverview() {
        _startMenuOpen.value = false
        _appDrawerOpen.value = false
        _trayFlyout.value = TrayFlyout.NONE
        _contextMenu.value = null
        _altTabVisible.value = false
        _desktopOverviewOpen.update { !it }
    }

    fun closeDesktopOverview() {
        _desktopOverviewOpen.value = false
    }

    fun refreshFreeformStatus() {
        _freeformStatus.value = SystemIntegration.getFreeformSupportStatus(context)
        _connectedDisplays.value = SystemIntegration.getConnectedDisplays(context)
    }

    fun toggleStartMenu() {
        _appDrawerOpen.value = false
        _desktopOverviewOpen.value = false
        _trayFlyout.value = TrayFlyout.NONE
        _contextMenu.value = null
        _altTabVisible.value = false
        _startMenuOpen.update { !it }
    }

    fun openAppDrawer() {
        _startMenuOpen.value = false
        _desktopOverviewOpen.value = false
        _trayFlyout.value = TrayFlyout.NONE
        _contextMenu.value = null
        _appDrawerOpen.value = true
    }

    fun closeAppDrawer() {
        _appDrawerOpen.value = false
    }

    fun toggleTrayFlyout(flyout: TrayFlyout) {
        _startMenuOpen.value = false
        _appDrawerOpen.value = false
        _desktopOverviewOpen.value = false
        _contextMenu.value = null
        _trayFlyout.update { if (it == flyout) TrayFlyout.NONE else flyout }
    }

    fun showContextMenu(xDp: Float, yDp: Float, targetIconId: String? = null, isTaskbarMenu: Boolean = false) {
        _startMenuOpen.value = false
        _appDrawerOpen.value = false
        _trayFlyout.value = TrayFlyout.NONE
        _contextMenu.value = ContextMenuState(xDp, yDp, targetIconId, targetIconId == null && !isTaskbarMenu, isTaskbarMenu)
    }

    fun hideContextMenu() {
        _contextMenu.value = null
    }

    fun openWindow(
        appId: DesktopAppId,
        title: String = appId.title,
        initialPath: String? = null,
        initialFileId: String? = null
    ) {
        dismissOverlays()
        _aeroPeekActive.value = false

        if (appId == DesktopAppId.BROWSER) {
            val ok = SystemIntegration.openDefaultBrowser(context)
            if (!ok) showToast("No web browser app found")
            return
        }
        if (appId == DesktopAppId.APPS_DRAWER) {
            openAppDrawer()
            return
        }

        // Record in Start Menu recent apps
        updateSettings { cur ->
            val list = cur.startMenuRecentCsv.split(",").filter { it.isNotBlank() }.toMutableList()
            list.remove(appId.name)
            list.add(0, appId.name)
            cur.copy(startMenuRecentCsv = list.take(8).joinToString(","))
        }

        // Focus existing non-explorer single-instance apps if already open on current workspace
        val allowMultiple = appId == DesktopAppId.FILE_EXPLORER || appId == DesktopAppId.NOTEPAD || appId == DesktopAppId.PHOTO_VIEWER
        if (!allowMultiple) {
            val existing = _windows.value.find { it.appId == appId && it.workspace == _currentWorkspace.value }
            if (existing != null) {
                focusWindow(existing.id)
                return
            }
        }

        val vw = _desktopViewportWidthDp.value
        val vh = _desktopViewportHeightDp.value
        val isCompact = vw < 600f
        val offset = ((_windows.value.size % 5) * 18f)
        val targetW = if (isCompact) (vw - 16f).coerceIn(280f, 540f) else when (appId) {
            DesktopAppId.CALCULATOR -> 320f
            DesktopAppId.STICKY_NOTES -> 290f
            DesktopAppId.CHARACTER_MAP -> 390f
            DesktopAppId.CONTROL_PANEL, DesktopAppId.FILE_EXPLORER, DesktopAppId.PERSONALIZATION -> (vw * 0.68f).coerceIn(480f, 760f)
            DesktopAppId.PAINT, DesktopAppId.MEDIA_PLAYER, DesktopAppId.PHOTO_VIEWER -> (vw * 0.64f).coerceIn(460f, 720f)
            else -> (vw * 0.56f).coerceIn(380f, 640f)
        }
        val targetH = if (isCompact) (vh - 20f).coerceIn(320f, 680f) else when (appId) {
            DesktopAppId.CALCULATOR -> 430f
            DesktopAppId.STICKY_NOTES -> 340f
            else -> (vh * 0.72f).coerceIn(380f, 580f)
        }
        val startX = if (isCompact) 8f else ((vw - targetW) / 2f + offset - 30f).coerceIn(8f, (vw - targetW).coerceAtLeast(8f))
        val startY = if (isCompact) 8f else ((vh - targetH) / 2f + offset - 20f).coerceIn(8f, (vh - targetH).coerceAtLeast(8f))

        zCounter += 1
        val newWindow = DesktopWindow(
            appId = appId,
            title = title,
            initialPath = initialPath,
            initialFileId = initialFileId,
            xDp = startX,
            yDp = startY,
            widthDp = targetW,
            heightDp = targetH,
            restoreX = startX,
            restoreY = startY,
            restoreW = targetW,
            restoreH = targetH,
            isMaximized = isCompact && appId != DesktopAppId.CALCULATOR && appId != DesktopAppId.STICKY_NOTES && appId != DesktopAppId.MAGNIFIER,
            snapMode = if (isCompact && appId != DesktopAppId.CALCULATOR && appId != DesktopAppId.STICKY_NOTES && appId != DesktopAppId.MAGNIFIER) WindowSnapMode.MAXIMIZED else WindowSnapMode.NONE,
            zIndex = zCounter,
            workspace = _currentWorkspace.value
        )
        _windows.update { it + newWindow }
        _activeWindowId.value = newWindow.id
        persistSession()
    }

    fun focusWindow(windowId: String) {
        zCounter += 1
        _windows.update { list ->
            list.map { w ->
                if (w.id == windowId) w.copy(isMinimized = false, zIndex = zCounter) else w
            }
        }
        _activeWindowId.value = windowId
        persistSession()
    }

    fun onTaskbarAppClick(appId: DesktopAppId) {
        val matching = _windows.value.filter { it.appId == appId && it.workspace == _currentWorkspace.value }
        if (matching.isEmpty()) {
            openWindow(appId)
        } else {
            val active = matching.find { it.id == _activeWindowId.value && !it.isMinimized }
            if (active != null) {
                minimizeWindow(active.id)
            } else {
                val target = matching.maxByOrNull { it.zIndex } ?: matching.first()
                focusWindow(target.id)
            }
        }
    }

    fun minimizeWindow(windowId: String) {
        _windows.update { list ->
            list.map { w -> if (w.id == windowId) w.copy(isMinimized = true) else w }
        }
        if (_activeWindowId.value == windowId) {
            _activeWindowId.value = _windows.value
                .filter { !it.isMinimized && it.workspace == _currentWorkspace.value }
                .maxByOrNull { it.zIndex }?.id
        }
        persistSession()
    }

    fun maximizeOrRestoreWindow(windowId: String) {
        val vw = _desktopViewportWidthDp.value
        val vh = _desktopViewportHeightDp.value
        zCounter += 1
        _windows.update { list ->
            list.map { w ->
                if (w.id != windowId) w
                else if (w.isMaximized || w.snapMode != WindowSnapMode.NONE) {
                    w.copy(
                        isMaximized = false,
                        snapMode = WindowSnapMode.NONE,
                        xDp = w.restoreX,
                        yDp = w.restoreY,
                        widthDp = w.restoreW.coerceAtMost(vw - 12f),
                        heightDp = w.restoreH.coerceAtMost(vh - 12f),
                        zIndex = zCounter
                    )
                } else {
                    w.copy(
                        restoreX = w.xDp,
                        restoreY = w.yDp,
                        restoreW = w.widthDp,
                        restoreH = w.heightDp,
                        isMaximized = true,
                        snapMode = WindowSnapMode.MAXIMIZED,
                        xDp = 0f,
                        yDp = 0f,
                        widthDp = vw,
                        heightDp = vh,
                        isMinimized = false,
                        zIndex = zCounter
                    )
                }
            }
        }
        _activeWindowId.value = windowId
        persistSession()
    }

    fun snapWindow(windowId: String, mode: WindowSnapMode) {
        val vw = _desktopViewportWidthDp.value
        val vh = _desktopViewportHeightDp.value
        val halfW = (vw / 2f).coerceAtLeast(180f)
        val halfH = (vh / 2f).coerceAtLeast(220f)
        zCounter += 1
        _windows.update { list ->
            list.map { w ->
                if (w.id != windowId) w
                else {
                    val saveRestore = w.snapMode == WindowSnapMode.NONE && !w.isMaximized
                    val rx = if (saveRestore) w.xDp else w.restoreX
                    val ry = if (saveRestore) w.yDp else w.restoreY
                    val rw = if (saveRestore) w.widthDp else w.restoreW
                    val rh = if (saveRestore) w.heightDp else w.restoreH
                    when (mode) {
                        WindowSnapMode.MAXIMIZED -> w.copy(
                            restoreX = rx, restoreY = ry, restoreW = rw, restoreH = rh,
                            isMaximized = true, snapMode = mode, xDp = 0f, yDp = 0f, widthDp = vw, heightDp = vh, zIndex = zCounter
                        )
                        WindowSnapMode.LEFT -> w.copy(
                            restoreX = rx, restoreY = ry, restoreW = rw, restoreH = rh,
                            isMaximized = false, snapMode = mode, xDp = 0f, yDp = 0f, widthDp = halfW, heightDp = vh, zIndex = zCounter
                        )
                        WindowSnapMode.RIGHT -> w.copy(
                            restoreX = rx, restoreY = ry, restoreW = rw, restoreH = rh,
                            isMaximized = false, snapMode = mode, xDp = halfW, yDp = 0f, widthDp = vw - halfW, heightDp = vh, zIndex = zCounter
                        )
                        WindowSnapMode.TOP_LEFT -> w.copy(
                            restoreX = rx, restoreY = ry, restoreW = rw, restoreH = rh,
                            isMaximized = false, snapMode = mode, xDp = 0f, yDp = 0f, widthDp = halfW, heightDp = halfH, zIndex = zCounter
                        )
                        WindowSnapMode.TOP_RIGHT -> w.copy(
                            restoreX = rx, restoreY = ry, restoreW = rw, restoreH = rh,
                            isMaximized = false, snapMode = mode, xDp = halfW, yDp = 0f, widthDp = vw - halfW, heightDp = halfH, zIndex = zCounter
                        )
                        WindowSnapMode.BOTTOM_LEFT -> w.copy(
                            restoreX = rx, restoreY = ry, restoreW = rw, restoreH = rh,
                            isMaximized = false, snapMode = mode, xDp = 0f, yDp = halfH, widthDp = halfW, heightDp = vh - halfH, zIndex = zCounter
                        )
                        WindowSnapMode.BOTTOM_RIGHT -> w.copy(
                            restoreX = rx, restoreY = ry, restoreW = rw, restoreH = rh,
                            isMaximized = false, snapMode = mode, xDp = halfW, yDp = halfH, widthDp = vw - halfW, heightDp = vh - halfH, zIndex = zCounter
                        )
                        WindowSnapMode.TOP_HALF -> w.copy(
                            restoreX = rx, restoreY = ry, restoreW = rw, restoreH = rh,
                            isMaximized = false, snapMode = mode, xDp = 0f, yDp = 0f, widthDp = vw, heightDp = halfH, zIndex = zCounter
                        )
                        WindowSnapMode.BOTTOM_HALF -> w.copy(
                            restoreX = rx, restoreY = ry, restoreW = rw, restoreH = rh,
                            isMaximized = false, snapMode = mode, xDp = 0f, yDp = halfH, widthDp = vw, heightDp = vh - halfH, zIndex = zCounter
                        )
                        WindowSnapMode.NONE -> w.copy(
                            isMaximized = false, snapMode = WindowSnapMode.NONE, xDp = rx, yDp = ry, widthDp = rw, heightDp = rh, zIndex = zCounter
                        )
                    }
                }
            }
        }
        _activeWindowId.value = windowId
        persistSession()
    }

    fun moveWindow(windowId: String, deltaXDp: Float, deltaYDp: Float) {
        val vw = _desktopViewportWidthDp.value
        val vh = _desktopViewportHeightDp.value
        _windows.update { list ->
            list.map { w ->
                if (w.id != windowId) w
                else {
                    val baseW = if (w.isMaximized || w.snapMode != WindowSnapMode.NONE) w.restoreW.coerceAtMost(vw - 24f) else w.widthDp
                    val baseH = if (w.isMaximized || w.snapMode != WindowSnapMode.NONE) w.restoreH.coerceAtMost(vh - 24f) else w.heightDp
                    val nx = (w.xDp + deltaXDp).coerceIn(-baseW + 80f, (vw - 80f).coerceAtLeast(0f))
                    val ny = (w.yDp + deltaYDp).coerceIn(0f, (vh - 48f).coerceAtLeast(0f))
                    w.copy(
                        xDp = nx,
                        yDp = ny,
                        widthDp = baseW,
                        heightDp = baseH,
                        isMaximized = false,
                        snapMode = WindowSnapMode.NONE
                    )
                }
            }
        }
    }

    fun resizeWindow(windowId: String, deltaWDp: Float, deltaHDp: Float) {
        val vw = _desktopViewportWidthDp.value
        val vh = _desktopViewportHeightDp.value
        _windows.update { list ->
            list.map { w ->
                if (w.id != windowId) w
                else w.copy(
                    isMaximized = false,
                    snapMode = WindowSnapMode.NONE,
                    widthDp = (w.widthDp + deltaWDp).coerceIn(250f, vw.coerceAtLeast(280f)),
                    heightDp = (w.heightDp + deltaHDp).coerceIn(200f, vh.coerceAtLeast(240f))
                )
            }
        }
    }

    fun resizeWindowFromEdges(
        windowId: String,
        deltaX: Float,
        deltaY: Float,
        deltaW: Float,
        deltaH: Float
    ) {
        val vw = _desktopViewportWidthDp.value
        val vh = _desktopViewportHeightDp.value
        _windows.update { list ->
            list.map { w ->
                if (w.id != windowId) w
                else {
                    val newW = (w.widthDp + deltaW).coerceIn(250f, vw.coerceAtLeast(280f))
                    val newH = (w.heightDp + deltaH).coerceIn(200f, vh.coerceAtLeast(240f))
                    val actualDx = if (deltaX != 0f) w.widthDp - newW else 0f
                    val actualDy = if (deltaY != 0f) w.heightDp - newH else 0f
                    w.copy(
                        isMaximized = false,
                        snapMode = WindowSnapMode.NONE,
                        xDp = (w.xDp + actualDx).coerceIn(0f, (vw - 120f).coerceAtLeast(0f)),
                        yDp = (w.yDp + actualDy).coerceIn(0f, (vh - 60f).coerceAtLeast(0f)),
                        widthDp = newW,
                        heightDp = newH
                    )
                }
            }
        }
    }

    fun toggleAlwaysOnTop(windowId: String) {
        _windows.update { list ->
            list.map { w -> if (w.id == windowId) w.copy(alwaysOnTop = !w.alwaysOnTop) else w }
        }
        persistSession()
    }

    fun aeroShake(keepWindowId: String) {
        val othersVisible = _windows.value.any { it.id != keepWindowId && !it.isMinimized && it.workspace == _currentWorkspace.value }
        _windows.update { list ->
            list.map { w ->
                if (w.workspace != _currentWorkspace.value || w.id == keepWindowId) w
                else w.copy(isMinimized = othersVisible)
            }
        }
        showToast(if (othersVisible) "Aero Shake: Minimized background windows" else "Aero Shake: Restored windows")
    }

    fun closeWindow(windowId: String) {
        _windows.update { it.filterNot { w -> w.id == windowId } }
        if (_activeWindowId.value == windowId) {
            _activeWindowId.value = _windows.value
                .filter { !it.isMinimized && it.workspace == _currentWorkspace.value }
                .maxByOrNull { it.zIndex }?.id
        }
        persistSession()
    }

    fun closeAllWindows() {
        _windows.update { it.filterNot { w -> w.workspace == _currentWorkspace.value } }
        _activeWindowId.value = null
        persistSession()
    }

    fun showDesktop() {
        dismissOverlays()
        val wsWindows = _windows.value.filter { it.workspace == _currentWorkspace.value }
        val anyVisible = wsWindows.any { !it.isMinimized }
        if (anyVisible) {
            prePeekMinimizedSnapshot = wsWindows.associate { it.id to it.isMinimized }
            _windows.update { list ->
                list.map { w ->
                    if (w.workspace == _currentWorkspace.value) w.copy(isMinimized = true) else w
                }
            }
            _activeWindowId.value = null
        } else {
            _windows.update { list ->
                list.map { w ->
                    if (w.workspace == _currentWorkspace.value) {
                        val wasMin = prePeekMinimizedSnapshot[w.id] ?: false
                        w.copy(isMinimized = wasMin)
                    } else w
                }
            }
            _activeWindowId.value = _windows.value
                .filter { !it.isMinimized && it.workspace == _currentWorkspace.value }
                .maxByOrNull { it.zIndex }?.id
        }
    }

    fun restoreAllWindows() {
        dismissOverlays()
        _windows.update { list ->
            list.map { w ->
                if (w.workspace == _currentWorkspace.value) w.copy(isMinimized = false) else w
            }
        }
        _activeWindowId.value = _windows.value
            .filter { !it.isMinimized && it.workspace == _currentWorkspace.value }
            .maxByOrNull { it.zIndex }?.id
        persistSession()
    }

    fun setAeroPeek(active: Boolean) {
        _aeroPeekActive.value = active
    }

    fun toggleAltTab() {
        if (_windows.value.any { it.workspace == _currentWorkspace.value }) {
            _altTabVisible.update { !it }
        }
    }

    fun switchWorkspace(index: Int) {
        _currentWorkspace.value = index.coerceIn(0, 3)
        dismissOverlays()
        _activeWindowId.value = _windows.value
            .filter { !it.isMinimized && it.workspace == _currentWorkspace.value }
            .maxByOrNull { it.zIndex }?.id
        showToast("Switched to Desktop ${index + 1}")
    }

    fun updateWindowTitle(windowId: String, title: String) {
        _windows.update { list -> list.map { w -> if (w.id == windowId) w.copy(title = title) else w } }
    }

    // --- Desktop Icons ---
    fun selectIcon(iconId: String, multiSelect: Boolean = false) {
        _contextMenu.value = null
        _startMenuOpen.value = false
        _selectedIconIds.update { cur ->
            if (multiSelect) {
                if (iconId in cur) cur - iconId else cur + iconId
            } else setOf(iconId)
        }
    }

    fun clearSelection() {
        _selectedIconIds.value = emptySet()
    }

    fun selectAllIcons() {
        _selectedIconIds.value = icons.value.filter { !it.inRecycleBin }.map { it.id }.toSet()
    }

    fun openIcon(icon: DesktopIconItem) {
        dismissOverlays()
        when (icon.kind) {
            "android_app" -> {
                val pkg = icon.packageName
                if (!pkg.isNullOrBlank()) {
                    launchAndroidApp(InstalledAppInfo(pkg, icon.name))
                }
            }
            "folder" -> {
                openWindow(DesktopAppId.FILE_EXPLORER, icon.name, initialPath = icon.targetPath ?: "C:\\Users\\Aero\\Documents")
            }
            else -> {
                val app = icon.appId ?: DesktopAppId.FILE_EXPLORER
                openWindow(app, icon.name, initialPath = icon.targetPath)
            }
        }
    }

    fun moveIcon(iconId: String, gridX: Float, gridY: Float) {
        viewModelScope.launch {
            val existing = icons.value.find { it.id == iconId } ?: return@launch
            repository.upsertIcon(existing.copy(gridX = gridX.coerceAtLeast(0f), gridY = gridY.coerceAtLeast(0f)))
        }
    }

    fun sortIcons(mode: IconSortMode) {
        updateSettings { it.copy(iconSortMode = mode) }
        viewModelScope.launch {
            val active = icons.value.filter { !it.inRecycleBin }
            val sorted = when (mode) {
                IconSortMode.NAME -> active.sortedBy { it.name.lowercase() }
                IconSortMode.TYPE -> active.sortedWith(compareBy({ !it.isSystem }, { it.kind }, { it.name.lowercase() }))
                IconSortMode.CUSTOM -> active
            }
            val rearranged = sorted.mapIndexed { idx, item ->
                val col = (idx / 5).toFloat()
                val row = (idx % 5).toFloat()
                item.copy(gridX = col, gridY = row)
            }
            repository.upsertIcons(rearranged)
        }
    }

    fun requestRenameIcon(icon: DesktopIconItem) {
        _contextMenu.value = null
        _renameIconDialog.value = icon
    }

    fun dismissRenameDialog() {
        _renameIconDialog.value = null
    }

    fun confirmRenameIcon(iconId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val existing = icons.value.find { it.id == iconId } ?: return@launch
            repository.upsertIcon(existing.copy(name = clean))
            _renameIconDialog.value = null
        }
    }

    fun deleteIconToRecycleBin(iconId: String) {
        viewModelScope.launch {
            val existing = icons.value.find { it.id == iconId } ?: return@launch
            if (existing.isSystem) {
                showToast("System icons can be hidden in Desktop Settings")
                return@launch
            }
            repository.upsertIcon(existing.copy(inRecycleBin = true))
            _selectedIconIds.update { it - iconId }
            showToast("Moved '${existing.name}' to Recycle Bin")
        }
    }

    fun deleteSelectedIcons() {
        val targets = _selectedIconIds.value.toList()
        targets.forEach { deleteIconToRecycleBin(it) }
    }

    fun restoreIconFromRecycleBin(iconId: String) {
        viewModelScope.launch {
            val existing = icons.value.find { it.id == iconId } ?: return@launch
            repository.upsertIcon(existing.copy(inRecycleBin = false))
            showToast("Restored '${existing.name}'")
        }
    }

    fun openNewFolderDialog() {
        _contextMenu.value = null
        _newFolderDialogOpen.value = true
    }

    fun dismissNewFolderDialog() {
        _newFolderDialogOpen.value = false
    }

    fun createDesktopFolder(name: String) {
        val clean = name.trim().ifBlank { "New folder" }
        viewModelScope.launch {
            val targetPath = "C:\\Users\\Aero\\Desktop\\$clean"
            val count = icons.value.count { !it.inRecycleBin }
            repository.upsertFile(
                VirtualFileItem(
                    name = clean,
                    parentPath = "C:\\Users\\Aero\\Desktop",
                    isDirectory = true,
                    mimeType = "inode/directory"
                )
            )
            repository.upsertIcon(
                DesktopIconItem(
                    id = "folder_${UUID.randomUUID()}",
                    name = clean,
                    kind = "folder",
                    appId = DesktopAppId.FILE_EXPLORER,
                    targetPath = targetPath,
                    gridX = (count / 5).toFloat(),
                    gridY = (count % 5).toFloat()
                )
            )
            _newFolderDialogOpen.value = false
            showToast("Created folder '$clean'")
        }
    }

    fun openNewShortcutDialog() {
        _contextMenu.value = null
        _newShortcutDialogOpen.value = true
    }

    fun dismissNewShortcutDialog() {
        _newShortcutDialogOpen.value = false
    }

    fun addAppToDesktop(appId: DesktopAppId, label: String = appId.title) {
        viewModelScope.launch {
            val count = icons.value.count { !it.inRecycleBin }
            repository.upsertIcon(
                DesktopIconItem(
                    id = "sc_${UUID.randomUUID()}",
                    name = label,
                    kind = "app",
                    appId = appId,
                    gridX = (count / 5).toFloat(),
                    gridY = (count % 5).toFloat()
                )
            )
            _newShortcutDialogOpen.value = false
            showToast("Added '$label' shortcut to desktop")
        }
    }

    fun addAndroidAppToDesktop(app: InstalledAppInfo) {
        viewModelScope.launch {
            val count = icons.value.count { !it.inRecycleBin }
            repository.upsertIcon(
                DesktopIconItem(
                    id = "android_${app.packageName}",
                    name = app.label,
                    kind = "android_app",
                    packageName = app.packageName,
                    gridX = (count / 5).toFloat(),
                    gridY = (count % 5).toFloat()
                )
            )
            _newShortcutDialogOpen.value = false
            showToast("Pinned '${app.label}' to Desktop")
        }
    }

    fun launchAndroidApp(app: InstalledAppInfo, forceFreeform: Boolean? = null) {
        val mode = when (forceFreeform) {
            true -> AppLaunchMode.FREEFORM
            false -> AppLaunchMode.FULLSCREEN
            null -> settings.value.preferredLaunchMode
        }
        launchAndroidAppWithMode(app, mode)
    }

    fun launchAndroidAppWithMode(app: InstalledAppInfo, mode: AppLaunchMode) {
        dismissOverlays()
        val result = SystemIntegration.launchAndroidAppAdvanced(
            context = context,
            packageName = app.packageName,
            mode = mode,
            targetDisplayId = settings.value.launchDisplayId,
            cascadeOffsetIndex = androidLaunchCascade++
        )
        _lastLaunchResult.value = result
        refreshFreeformStatus()
        if (!result.launched) {
            showToast("Cannot open ${app.label}")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.recordAppLaunch(app.packageName, app.label)
        }
        when {
            result.usedSplitScreen -> showToast("${app.label} → Split-Screen request sent")
            result.usedFreeformBounds -> showToast("${app.label} → ${result.strategyUsed}")
            else -> showToast("Opened ${app.label}")
        }
    }

    fun extractZipArchiveFile(file: VirtualFileItem) {
        viewModelScope.launch {
            val zipFile = java.io.File(SystemIntegration.getDesktopRootDir(context), "Documents/${file.name}")
            val extracted = withContext(Dispatchers.IO) {
                SystemIntegration.extractZipTextEntries(zipFile)
            }
            if (extracted.isEmpty()) {
                showToast("Archive contents not found on local disk")
                return@launch
            }
            val folderName = file.name.removeSuffix(".zip") + " (Extracted)"
            val targetPath = "${file.parentPath}\\$folderName"
            repository.upsertFile(
                VirtualFileItem(
                    name = folderName,
                    parentPath = file.parentPath,
                    isDirectory = true,
                    mimeType = "inode/directory",
                    modifiedAt = System.currentTimeMillis()
                )
            )
            extracted.forEach { (entryName, text) ->
                repository.upsertFile(
                    VirtualFileItem(
                        name = entryName,
                        parentPath = targetPath,
                        isDirectory = false,
                        mimeType = "text/plain",
                        content = text,
                        sizeBytes = text.toByteArray(Charsets.UTF_8).size.toLong(),
                        modifiedAt = System.currentTimeMillis()
                    )
                )
            }
            showToast("Extracted ${extracted.size} file(s) to $folderName")
        }
    }

    fun applyDesktopMode(mode: DesktopMode) {
        updateSettings { cur ->
            when (mode) {
                DesktopMode.DESKTOP_WIN11 -> cur.copy(
                    desktopMode = mode,
                    taskbarAlignment = TaskbarAlignment.CENTER,
                    taskbarSmallIcons = false,
                    iconSize = IconSizePreset.MEDIUM,
                    showTaskbarSearch = true
                )
                DesktopMode.TABLET -> cur.copy(
                    desktopMode = mode,
                    taskbarAlignment = TaskbarAlignment.CENTER,
                    taskbarSmallIcons = false,
                    iconSize = IconSizePreset.LARGE,
                    showTaskbarSearch = false
                )
                DesktopMode.TOUCH_FRIENDLY -> cur.copy(
                    desktopMode = mode,
                    taskbarAlignment = TaskbarAlignment.LEFT,
                    taskbarSmallIcons = false,
                    iconSize = IconSizePreset.LARGE,
                    showTaskbarSearch = true
                )
                DesktopMode.PROFESSIONAL -> cur.copy(
                    desktopMode = mode,
                    taskbarAlignment = TaskbarAlignment.LEFT,
                    taskbarSmallIcons = true,
                    iconSize = IconSizePreset.SMALL,
                    showTaskbarSearch = true
                )
            }
        }
        showToast("Switched to ${mode.label}")
    }

    fun reorderPinnedApp(appId: DesktopAppId, moveLeft: Boolean) {
        updateSettings { cur ->
            val list = cur.pinnedAppsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
            val idx = list.indexOf(appId.name)
            if (idx >= 0) {
                val target = if (moveLeft) idx - 1 else idx + 1
                if (target in list.indices) {
                    val item = list.removeAt(idx)
                    list.add(target, item)
                }
            }
            cur.copy(pinnedAppsCsv = list.joinToString(","))
        }
    }

    fun createZipArchiveFromFiles(fileIds: List<String>, archiveName: String) {
        viewModelScope.launch {
            val targets = files.value.filter { it.id in fileIds && !it.isDirectory }
            if (targets.isEmpty()) {
                showToast("Select one or more files to zip")
                return@launch
            }
            val zip = withContext(Dispatchers.IO) {
                SystemIntegration.createZipArchive(
                    context,
                    archiveName,
                    targets.map { it.name to it.content.ifBlank { "Archived metadata for ${it.name}" } }
                )
            }
            if (zip != null) {
                repository.upsertFile(
                    VirtualFileItem(
                        name = zip.name,
                        parentPath = targets.first().parentPath,
                        isDirectory = false,
                        mimeType = "application/zip",
                        content = "ZIP archive containing: ${targets.joinToString { it.name }}",
                        sizeBytes = zip.length(),
                        modifiedAt = System.currentTimeMillis()
                    )
                )
                showToast("Created ${zip.name}")
            } else {
                showToast("Failed to create ZIP archive")
            }
        }
    }

    // --- Recycle Bin & Files ---
    fun createVirtualFolder(parentPath: String, name: String) {
        val clean = name.trim().ifBlank { "New folder" }
        viewModelScope.launch {
            repository.upsertFile(
                VirtualFileItem(
                    name = clean,
                    parentPath = parentPath,
                    isDirectory = true,
                    mimeType = "inode/directory"
                )
            )
        }
    }

    fun saveTextFile(existingId: String?, name: String, parentPath: String, content: String): String {
        val id = existingId ?: UUID.randomUUID().toString()
        val cleanName = if (name.contains(".")) name.trim() else "${name.trim().ifBlank { "Untitled" }}.txt"
        val item = VirtualFileItem(
            id = id,
            name = cleanName,
            parentPath = parentPath,
            isDirectory = false,
            mimeType = "text/plain",
            content = content,
            sizeBytes = content.toByteArray().size.toLong(),
            modifiedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertFile(item)
            withContext(Dispatchers.IO) {
                runCatching {
                    val dir = File(SystemIntegration.getDesktopRootDir(context), "Documents").apply { mkdirs() }
                    File(dir, cleanName).writeText(content)
                }
            }
        }
        return id
    }

    fun addExternalMediaFile(uri: Uri, name: String, mimeType: String, folderPath: String) {
        viewModelScope.launch {
            repository.upsertFile(
                VirtualFileItem(
                    name = name,
                    parentPath = folderPath,
                    isDirectory = false,
                    mimeType = mimeType,
                    externalUri = uri.toString(),
                    modifiedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun renameFile(fileId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val f = files.value.find { it.id == fileId } ?: return@launch
            repository.upsertFile(f.copy(name = clean, modifiedAt = System.currentTimeMillis()))
        }
    }

    fun moveFileToRecycleBin(fileId: String) {
        viewModelScope.launch {
            val f = files.value.find { it.id == fileId } ?: return@launch
            repository.upsertFile(f.copy(inRecycleBin = true))
            showToast("Moved '${f.name}' to Recycle Bin")
        }
    }

    fun restoreFile(fileId: String) {
        viewModelScope.launch {
            val f = files.value.find { it.id == fileId } ?: return@launch
            repository.upsertFile(f.copy(inRecycleBin = false))
            showToast("Restored '${f.name}'")
        }
    }

    fun copyFilesToClipboard(ids: List<String>, isCut: Boolean) {
        _fileClipboard.value = FileClipboard(ids, isCut)
        showToast("${if (isCut) "Cut" else "Copied"} ${ids.size} item(s)")
    }

    fun pasteFilesInto(targetPath: String) {
        val clip = _fileClipboard.value
        if (clip.fileIds.isEmpty()) return
        viewModelScope.launch {
            clip.fileIds.forEach { id ->
                val f = files.value.find { it.id == id } ?: return@forEach
                if (clip.isCut) {
                    repository.upsertFile(f.copy(parentPath = targetPath, modifiedAt = System.currentTimeMillis()))
                } else {
                    repository.upsertFile(
                        f.copy(
                            id = UUID.randomUUID().toString(),
                            name = if (f.parentPath == targetPath) "Copy of ${f.name}" else f.name,
                            parentPath = targetPath,
                            modifiedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
            if (clip.isCut) _fileClipboard.value = FileClipboard()
            showToast("Pasted into $targetPath")
        }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch {
            repository.emptyRecycledIcons()
            repository.emptyRecycledFiles()
            showToast("Recycle Bin emptied")
        }
    }

    // --- Sticky Notes ---
    fun addStickyNote(colorHex: Long = 0xFFFFF49EL) {
        viewModelScope.launch {
            repository.upsertNote(StickyNoteItem(content = "", colorHex = colorHex))
        }
    }

    fun updateStickyNote(note: StickyNoteItem) {
        viewModelScope.launch {
            repository.upsertNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteStickyNote(id: String) {
        viewModelScope.launch { repository.deleteNote(id) }
    }

    // --- Gadgets ---
    fun addGadget(type: GadgetType) {
        viewModelScope.launch {
            val idx = gadgets.value.size
            val size = when (type) {
                GadgetType.ANALOG_CLOCK -> 148f to 148f
                GadgetType.DIGITAL_CLOCK -> 168f to 84f
                GadgetType.CALENDAR -> 168f to 156f
                GadgetType.SYSTEM_MONITOR -> 160f to 132f
                GadgetType.BATTERY -> 156f to 112f
                GadgetType.WEATHER -> 162f to 124f
                GadgetType.NOTES -> 168f to 138f
                GadgetType.SLIDESHOW -> 174f to 132f
                GadgetType.MUSIC -> 182f to 108f
                GadgetType.COUNTDOWN -> 164f to 118f
            }
            repository.upsertGadget(
                GadgetItem(
                    type = type,
                    xDp = (180f - (idx % 3) * 28f).coerceAtLeast(16f),
                    yDp = (24f + (idx % 4) * 32f),
                    widthDp = size.first,
                    heightDp = size.second
                )
            )
            showToast("Added ${type.label} gadget")
        }
    }

    fun moveGadget(id: String, deltaX: Float, deltaY: Float) {
        viewModelScope.launch {
            val g = gadgets.value.find { it.id == id } ?: return@launch
            val vw = _desktopViewportWidthDp.value
            val vh = _desktopViewportHeightDp.value
            repository.upsertGadget(
                g.copy(
                    xDp = (g.xDp + deltaX).coerceIn(0f, (vw - g.widthDp).coerceAtLeast(0f)),
                    yDp = (g.yDp + deltaY).coerceIn(0f, (vh - g.heightDp).coerceAtLeast(0f))
                )
            )
        }
    }

    fun resizeGadget(id: String, deltaW: Float, deltaH: Float) {
        viewModelScope.launch {
            val g = gadgets.value.find { it.id == id } ?: return@launch
            repository.upsertGadget(
                g.copy(
                    widthDp = (g.widthDp + deltaW).coerceIn(112f, 280f),
                    heightDp = (g.heightDp + deltaH).coerceIn(78f, 260f)
                )
            )
        }
    }

    fun updateGadgetNote(id: String, text: String) {
        viewModelScope.launch {
            val g = gadgets.value.find { it.id == id } ?: return@launch
            repository.upsertGadget(g.copy(noteText = text))
        }
    }

    fun removeGadget(id: String) {
        viewModelScope.launch {
            repository.deleteGadget(id)
        }
    }

    // --- Settings & Personalization ---
    fun updateSettings(transform: (DesktopSettings) -> DesktopSettings) {
        viewModelScope.launch {
            val updated = transform(settings.value)
            repository.saveSettings(updated)
        }
    }

    fun togglePinApp(appId: DesktopAppId) {
        updateSettings { cur ->
            val list = cur.pinnedAppsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
            if (appId.name in list) {
                list.remove(appId.name)
                showToast("Unpinned ${appId.title} from taskbar")
            } else {
                list.add(appId.name)
                showToast("Pinned ${appId.title} to taskbar")
            }
            cur.copy(pinnedAppsCsv = list.joinToString(","))
        }
    }

    fun setVolumePercent(percent: Int) {
        SystemIntegration.setMediaVolumePercent(context, percent)
        _telemetry.update { it.copy(volumePercent = percent.coerceIn(0, 100)) }
    }

    fun copyTextToClipboard(text: String, label: String = "Aero7") {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        _clipboardHistory.update { list ->
            (listOf(ClipboardEntry(text = text)) + list.filterNot { it.text == text }).take(25)
        }
        showToast("Copied to clipboard")
    }

    fun addNotification(title: String, message: String, appId: DesktopAppId? = null) {
        _notifications.update { (listOf(NotificationEntry(title = title, message = message, appId = appId)) + it).take(30) }
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    // --- Profiles & Lock / Power ---
    fun updateActiveProfile(displayName: String, avatarKey: String, newPin: String? = null) {
        viewModelScope.launch {
            val active = profiles.value.find { it.isActive } ?: profiles.value.firstOrNull() ?: UserProfile()
            val updated = active.copy(
                displayName = displayName.trim().ifBlank { "Aero User" },
                avatarKey = avatarKey,
                pinHash = if (newPin != null) repository.hashPin(newPin) else active.pinHash
            )
            repository.upsertProfile(updated)
            showToast("User account updated")
        }
    }

    fun createProfile(displayName: String, pin: String = "") {
        viewModelScope.launch {
            repository.upsertProfile(
                UserProfile(
                    id = "prof_${UUID.randomUUID()}",
                    displayName = displayName.trim().ifBlank { "Guest" },
                    avatarKey = "globe",
                    pinHash = repository.hashPin(pin),
                    isActive = false
                )
            )
            showToast("Created profile '$displayName'")
        }
    }

    fun switchProfile(profileId: String) {
        viewModelScope.launch {
            profiles.value.forEach { p ->
                repository.upsertProfile(p.copy(isActive = p.id == profileId))
            }
        }
    }

    fun verifyPin(profile: UserProfile, pin: String): Boolean {
        if (profile.pinHash.isEmpty()) return true
        return repository.hashPin(pin) == profile.pinHash
    }

    fun performPowerAction(action: PowerAction) {
        dismissOverlays()
        when (action) {
            PowerAction.LOCK, PowerAction.SWITCH_USER -> _powerOverlay.value = PowerOverlayState.WELCOME_LOCK
            PowerAction.SLEEP -> _powerOverlay.value = PowerOverlayState.SLEEPING
            PowerAction.RESTART -> {
                _powerOverlay.value = PowerOverlayState.RESTARTING
                viewModelScope.launch {
                    delay(1700)
                    _powerOverlay.value = PowerOverlayState.LOGGING_ON
                    delay(900)
                    _powerOverlay.value = PowerOverlayState.NONE
                }
            }
            PowerAction.SHUTDOWN -> _powerOverlay.value = PowerOverlayState.SHUTDOWN
        }
    }

    fun unlockDesktop() {
        _powerOverlay.value = PowerOverlayState.LOGGING_ON
        viewModelScope.launch {
            delay(550)
            _powerOverlay.value = PowerOverlayState.NONE
        }
    }

    fun launchScreenSaver() {
        dismissOverlays()
        _powerOverlay.value = PowerOverlayState.SCREENSAVER
    }

    fun wakeFromOverlay() {
        if (_powerOverlay.value == PowerOverlayState.SLEEPING || _powerOverlay.value == PowerOverlayState.SCREENSAVER) {
            _powerOverlay.value = PowerOverlayState.WELCOME_LOCK
        } else if (_powerOverlay.value == PowerOverlayState.SHUTDOWN) {
            _powerOverlay.value = PowerOverlayState.LOGGING_ON
            viewModelScope.launch {
                delay(900)
                _powerOverlay.value = PowerOverlayState.NONE
            }
        }
    }

    fun triggerHaptic(view: View) {
        runCatching { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    }

    fun refreshDesktop() {
        dismissOverlays()
        refreshInstalledApps()
        viewModelScope.launch {
            _telemetry.value = withContext(Dispatchers.IO) {
                SystemIntegration.readDeviceTelemetry(context)
            }
        }
        showToast("Desktop refreshed")
    }

    fun exportBackupJson(): String = repository.exportSettingsJson(settings.value)

    fun importBackupJson(json: String): Boolean {
        val parsed = repository.importSettingsJson(json) ?: return false
        updateSettings { parsed }
        showToast("Theme & desktop settings restored")
        return true
    }

    fun resetSettingsToDefaults() {
        updateSettings { DesktopSettings() }
        showToast("Restored Windows 12 defaults")
    }

    fun getWallpaperDrawableName(): String {
        val s = settings.value
        return if (s.wallpaperSlideshow) {
            when (_slideshowIndex.value % 7) {
                0 -> "img_win12_horizon_light"
                1 -> "img_win12_horizon_dark"
                2 -> "img_win11_bloom_light"
                3 -> "img_win11_bloom_dark"
                4 -> "img_wallpaper_aurora"
                5 -> "img_wallpaper_meadow"
                else -> "img_wallpaper_twilight"
            }
        } else {
            when (s.wallpaperPreset) {
                WallpaperPreset.WIN12_LIGHT -> "img_win12_horizon_light"
                WallpaperPreset.WIN12_DARK -> "img_win12_horizon_dark"
                WallpaperPreset.BLOOM_LIGHT -> "img_win11_bloom_light"
                WallpaperPreset.BLOOM_DARK -> "img_win11_bloom_dark"
                WallpaperPreset.AURORA -> "img_wallpaper_aurora"
                WallpaperPreset.MEADOW -> "img_wallpaper_meadow"
                WallpaperPreset.TWILIGHT -> "img_wallpaper_twilight"
                WallpaperPreset.CUSTOM -> if (s.themePreset.isDark) "img_win12_horizon_dark" else "img_win12_horizon_light"
            }
        }
    }

    private fun persistSession() {
        val snapshot = _windows.value
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveWindowSession(snapshot)
        }
    }
}
