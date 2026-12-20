package com.example.data

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class DesktopAppId(val title: String, val category: String, val isBuiltIn: Boolean = true) {
    FILE_EXPLORER("File Explorer", "System"),
    COMPUTER("This PC", "System"),
    RECYCLE_BIN("Recycle Bin", "System"),
    NETWORK("Network", "System"),
    CONTROL_PANEL("Settings", "System"),
    PERSONALIZATION("Personalization", "System"),
    NOTEPAD("Notepad", "Accessories"),
    WORDPAD("Document Viewer", "Accessories"),
    CALCULATOR("Calculator", "Accessories"),
    PAINT("Paint", "Accessories"),
    STICKY_NOTES("Sticky Notes", "Accessories"),
    COMMAND_PROMPT("Terminal", "System Tools"),
    TASK_MANAGER("Task Manager", "System Tools"),
    MEDIA_PLAYER("Media Player", "Media"),
    VIDEO_PLAYER("Video Player", "Media"),
    PHOTO_VIEWER("Photos", "Media"),
    PDF_VIEWER("PDF Viewer", "Productivity"),
    BROWSER("Browser", "Internet"),
    SNIPPING_TOOL("Snipping Tool", "Accessories"),
    SOUND_RECORDER("Sound Recorder", "Accessories"),
    CHARACTER_MAP("Character Map", "System Tools"),
    MAGNIFIER("Display & Scale", "Ease of Access"),
    CALENDAR("Calendar", "Accessories"),
    CLOCK("Clock", "Accessories"),
    APPS_DRAWER("All Apps", "Programs"),
    SYSTEM_PROPERTIES("System Info", "System"),
    DEVICES_PRINTERS("Devices", "System"),
    HELP_SUPPORT("Tips & Help", "System"),
    DEFAULT_PROGRAMS("Default Apps", "System"),
    DESKTOP_GADGETS("Widgets", "System"),
    CLIPBOARD_VIEWER("Clipboard", "Accessories"),
    GAMES("Games", "Games")
}

enum class ThemePreset(val label: String, val isDark: Boolean = false, val isFluent: Boolean = false) {
    WIN12_LIGHT("Windows 12 Light", false, true),
    WIN12_DARK("Windows 12 Dark", true, true),
    FLUENT_LIGHT("Fluent Light (26H2)", false, true),
    FLUENT_DARK("Fluent Dark (26H2)", true, true),
    AERO("Classic Aero", false, false),
    BASIC("Basic Blue", false, false),
    CLASSIC("Legacy Classic", false, false),
    ULTIMATE_DARK("Obsidian Dark", true, true),
    EMERALD("Mica Emerald", false, true)
}

enum class DesktopMode(val label: String, val subtitle: String) {
    DESKTOP_WIN11("Desktop (Win 12)", "Next-gen Windows 12 Mica layout with floating windows"),
    TABLET("Tablet Mode", "Balanced spacing and larger touch targets"),
    TOUCH_FRIENDLY("Touch-Friendly", "Extra-large controls ideal for one-hand use"),
    PROFESSIONAL("Professional", "Compact high-density taskbar & crisp workspace")
}

enum class TaskbarAlignment(val label: String) {
    CENTER("Center"),
    LEFT("Left"),
    RIGHT("Right")
}

enum class AppLaunchMode(val label: String, val shortLabel: String) {
    FREEFORM("Freeform Floating Window", "Floating"),
    SPLIT_SCREEN("Side-by-Side Split Screen", "Split"),
    FULLSCREEN("Standard Fullscreen", "Full")
}

enum class WallpaperPreset(val label: String) {
    WIN12_LIGHT("Horizon Light (Win 12)"),
    WIN12_DARK("Horizon Dark (Win 12)"),
    BLOOM_LIGHT("Bloom Light (26H2)"),
    BLOOM_DARK("Bloom Dark (26H2)"),
    AURORA("Harmony Blue"),
    MEADOW("Alpine Meadow"),
    TWILIGHT("Twilight Aurora"),
    CUSTOM("Custom Image")
}

enum class WallpaperFit(val label: String) {
    FILL("Fill"),
    FIT("Fit"),
    CENTER("Center")
}

enum class TaskbarPosition(val label: String) {
    BOTTOM("Bottom"),
    TOP("Top"),
    LEFT("Left"),
    RIGHT("Right")
}

enum class IconSizePreset(val label: String, val dpSize: Float, val cellWidth: Float, val cellHeight: Float) {
    SMALL("Small", 36f, 76f, 80f),
    MEDIUM("Medium", 44f, 86f, 92f),
    LARGE("Large", 54f, 98f, 108f)
}

enum class IconSortMode(val label: String) {
    NAME("Name"),
    TYPE("Item Type"),
    CUSTOM("Custom Position")
}

enum class ExplorerViewMode(val label: String) {
    EXTRA_LARGE("Extra large icons"),
    LARGE("Large icons"),
    SMALL("Small icons"),
    LIST("List"),
    DETAILS("Details")
}

enum class ExplorerSortBy(val label: String) {
    NAME("Name"),
    DATE("Date modified"),
    TYPE("Type"),
    SIZE("Size")
}

enum class WindowSnapMode {
    NONE,
    LEFT,
    RIGHT,
    TOP_HALF,
    BOTTOM_HALF,
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    MAXIMIZED
}

enum class GadgetType(val label: String) {
    ANALOG_CLOCK("Analog Clock"),
    DIGITAL_CLOCK("Digital Clock"),
    CALENDAR("Calendar"),
    SYSTEM_MONITOR("CPU & RAM"),
    BATTERY("Battery Status"),
    WEATHER("Weather"),
    NOTES("Quick Notes"),
    SLIDESHOW("Photo Feed"),
    MUSIC("Media Controls"),
    COUNTDOWN("Focus Timer")
}

enum class PowerAction(val label: String) {
    LOCK("Lock"),
    SWITCH_USER("Switch profile"),
    SLEEP("Sleep"),
    RESTART("Restart"),
    SHUTDOWN("Shut down")
}

enum class SoundScheme(val label: String) {
    WINDOWS_DEFAULT("Fluent Chime"),
    SOFT_CHIME("Subtle"),
    SILENT("Silent")
}

data class DesktopWindow(
    val id: String = UUID.randomUUID().toString(),
    val appId: DesktopAppId,
    val title: String = appId.title,
    val initialPath: String? = null,
    val initialFileId: String? = null,
    val xDp: Float = 24f,
    val yDp: Float = 24f,
    val widthDp: Float = 360f,
    val heightDp: Float = 440f,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = false,
    val snapMode: WindowSnapMode = WindowSnapMode.NONE,
    val restoreX: Float = 24f,
    val restoreY: Float = 24f,
    val restoreW: Float = 360f,
    val restoreH: Float = 440f,
    val alwaysOnTop: Boolean = false,
    val zIndex: Int = 1,
    val workspace: Int = 0
)

data class DesktopIconItem(
    val id: String,
    val name: String,
    val kind: String, // "app", "folder", "android_app", "shortcut"
    val appId: DesktopAppId? = null,
    val targetPath: String? = null,
    val packageName: String? = null,
    val gridX: Float = 0f,
    val gridY: Float = 0f,
    val inRecycleBin: Boolean = false,
    val isSystem: Boolean = false
)

data class GadgetItem(
    val id: String = UUID.randomUUID().toString(),
    val type: GadgetType,
    val xDp: Float = 180f,
    val yDp: Float = 24f,
    val widthDp: Float = 160f,
    val heightDp: Float = 132f,
    val noteText: String = "Welcome to Aero7 (26H2)!\nSwipe up from the bottom bar for All Apps.",
    val cityLabel: String = "Offline"
)

data class VirtualFileItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val parentPath: String,
    val isDirectory: Boolean,
    val mimeType: String = "text/plain",
    val content: String = "",
    val sizeBytes: Long = 0L,
    val modifiedAt: Long = System.currentTimeMillis(),
    val externalUri: String? = null,
    val drawableName: String? = null,
    val inRecycleBin: Boolean = false
)

data class StickyNoteItem(
    val id: String = UUID.randomUUID().toString(),
    val content: String = "",
    val colorHex: Long = 0xFFFFF49EL,
    val updatedAt: Long = System.currentTimeMillis()
)

data class UserProfile(
    val id: String = "default",
    val displayName: String = "Aero User",
    val avatarKey: String = "butterfly",
    val pinHash: String = "",
    val isActive: Boolean = true
)

data class DesktopSettings(
    val themePreset: ThemePreset = ThemePreset.WIN12_LIGHT,
    val desktopMode: DesktopMode = DesktopMode.DESKTOP_WIN11,
    val taskbarAlignment: TaskbarAlignment = TaskbarAlignment.CENTER,
    val showTaskbarSearch: Boolean = true,
    val floatingTaskbarDock: Boolean = true,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.WIN12_LIGHT,
    val customWallpaperUri: String = "",
    val wallpaperFit: WallpaperFit = WallpaperFit.FILL,
    val wallpaperSlideshow: Boolean = false,
    val glassColorHex: Long = 0xFF0067C0L,
    val windowTransparency: Float = 0.88f,
    val taskbarTransparency: Float = 0.84f,
    val taskbarPosition: TaskbarPosition = TaskbarPosition.BOTTOM,
    val taskbarAutoHide: Boolean = false,
    val taskbarLocked: Boolean = true,
    val taskbarSmallIcons: Boolean = false,
    val taskbarGroupItems: Boolean = true,
    val showDesktopIcons: Boolean = true,
    val autoArrangeIcons: Boolean = true,
    val iconSize: IconSizePreset = IconSizePreset.MEDIUM,
    val iconSortMode: IconSortMode = IconSortMode.CUSTOM,
    val showAnimations: Boolean = true,
    val desktopScale: Float = 1.0f,
    val soundScheme: SoundScheme = SoundScheme.WINDOWS_DEFAULT,
    val screenSaverEnabled: Boolean = false,
    val powerPlan: String = "Balanced",
    val pinnedAppsCsv: String = listOf(
        DesktopAppId.FILE_EXPLORER.name,
        DesktopAppId.BROWSER.name,
        DesktopAppId.NOTEPAD.name,
        DesktopAppId.MEDIA_PLAYER.name,
        DesktopAppId.CONTROL_PANEL.name
    ).joinToString(","),
    val startMenuRecentCsv: String = listOf(
        DesktopAppId.FILE_EXPLORER.name,
        DesktopAppId.NOTEPAD.name,
        DesktopAppId.CALCULATOR.name,
        DesktopAppId.PDF_VIEWER.name,
        DesktopAppId.CONTROL_PANEL.name,
        DesktopAppId.TASK_MANAGER.name
    ).joinToString(","),
    val desktopResolutionLabel: String = "Native Auto",
    val cursorStyle: String = "Win 12 Fluent",
    val immersiveMode: Boolean = false,
    val launchAppsInFreeform: Boolean = true,
    val preferredLaunchMode: AppLaunchMode = AppLaunchMode.FREEFORM,
    val launchDisplayId: Int = 0,
    val swipeDrawerSensitivity: Float = 1.0f,
    val brightnessPercent: Int = 80,
    val languageLabel: String = "English (System)"
)

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val category: String = "Productivity",
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L
)

data class ConnectedDisplayInfo(
    val displayId: Int,
    val name: String,
    val widthPx: Int,
    val heightPx: Int,
    val isDefault: Boolean
)

data class FreeformSupportStatus(
    val hasHardwareFeature: Boolean,
    val sdkSupportsFreeform: Boolean,
    val isInMultiWindowMode: Boolean,
    val globalFreeformFlag: Int = -1,
    val forceResizableFlag: Int = -1,
    val hiddenApiSetterAccessible: Boolean = false,
    val connectedDisplaysCount: Int = 1,
    val manufacturerHint: String = "",
    val summary: String
)

data class AppLaunchResult(
    val launched: Boolean,
    val strategyUsed: String,
    val usedFreeformBounds: Boolean,
    val usedSplitScreen: Boolean,
    val note: String
)

data class DeviceTelemetry(
    val deviceName: String = "Android Device",
    val manufacturer: String = "",
    val androidVersion: String = "",
    val apiLevel: Int = 0,
    val processorInfo: String = "",
    val cpuCores: Int = 4,
    val totalRamMb: Long = 4096,
    val availableRamMb: Long = 2048,
    val usedRamPercent: Float = 0.5f,
    val totalStorageGb: Float = 64f,
    val freeStorageGb: Float = 32f,
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val batteryTempC: Float = 28f,
    val wifiConnected: Boolean = false,
    val cellularConnected: Boolean = false,
    val internetConnected: Boolean = false,
    val bluetoothEnabled: Boolean = false,
    val volumePercent: Int = 60,
    val wifiSsidHint: String = "Wireless Network"
)

data class NotificationEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val appId: DesktopAppId? = null
)

data class ClipboardEntry(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class FileClipboard(
    val fileIds: List<String> = emptyList(),
    val isCut: Boolean = false
)

data class ContextMenuState(
    val xDp: Float,
    val yDp: Float,
    val targetIconId: String? = null,
    val isDesktopMenu: Boolean = true,
    val isTaskbarMenu: Boolean = false
)

data class AeroGlassPalette(
    val accentHex: Color,
    val titleActive: Color,
    val titleInactive: Color,
    val border: Color,
    val contentBg: Color,
    val sidebarBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isClassic: Boolean,
    val isBasic: Boolean,
    val isDark: Boolean,
    val isFluent: Boolean
)

fun resolveGlassPalette(settings: DesktopSettings): AeroGlassPalette {
    val userTint = Color(settings.glassColorHex)
    return when (settings.themePreset) {
        ThemePreset.WIN12_LIGHT -> AeroGlassPalette(
            accentHex = userTint,
            titleActive = Color(0xFFF4F7FC).copy(alpha = settings.windowTransparency.coerceIn(0.76f, 0.98f)),
            titleInactive = Color(0xFFEAEFF7).copy(alpha = 0.88f),
            border = Color(0xFFFFFFFF).copy(alpha = 0.72f),
            contentBg = Color(0xFFFDFEFF),
            sidebarBg = Color(0xFFF1F5FB),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            isClassic = false,
            isBasic = false,
            isDark = false,
            isFluent = true
        )
        ThemePreset.WIN12_DARK -> AeroGlassPalette(
            accentHex = Color(0xFF60CDFF),
            titleActive = Color(0xFF1A1F2B).copy(alpha = settings.windowTransparency.coerceIn(0.76f, 0.98f)),
            titleInactive = Color(0xFF131722).copy(alpha = 0.90f),
            border = Color(0xFFFFFFFF).copy(alpha = 0.16f),
            contentBg = Color(0xFF171A21),
            sidebarBg = Color(0xFF11141B),
            textPrimary = Color(0xFFF1F5F9),
            textSecondary = Color(0xFF94A3B8),
            isClassic = false,
            isBasic = false,
            isDark = true,
            isFluent = true
        )
        ThemePreset.FLUENT_LIGHT -> AeroGlassPalette(
            accentHex = userTint,
            titleActive = Color(0xFFF3F6FA).copy(alpha = settings.windowTransparency.coerceIn(0.75f, 0.98f)),
            titleInactive = Color(0xFFE9EEF4).copy(alpha = 0.88f),
            border = Color(0xFF94A3B8).copy(alpha = 0.45f),
            contentBg = Color(0xFFFFFFFF),
            sidebarBg = Color(0xFFF3F5F8),
            textPrimary = Color(0xFF18181B),
            textSecondary = Color(0xFF52525B),
            isClassic = false,
            isBasic = false,
            isDark = false,
            isFluent = true
        )
        ThemePreset.FLUENT_DARK -> AeroGlassPalette(
            accentHex = Color(0xFF60CDFF),
            titleActive = Color(0xFF1E222A).copy(alpha = settings.windowTransparency.coerceIn(0.75f, 0.98f)),
            titleInactive = Color(0xFF181B22).copy(alpha = 0.90f),
            border = Color(0xFFFFFFFF).copy(alpha = 0.14f),
            contentBg = Color(0xFF202024),
            sidebarBg = Color(0xFF18181C),
            textPrimary = Color(0xFFF4F4F5),
            textSecondary = Color(0xFFA1A1AA),
            isClassic = false,
            isBasic = false,
            isDark = true,
            isFluent = true
        )
        ThemePreset.AERO -> AeroGlassPalette(
            accentHex = userTint,
            titleActive = userTint.copy(alpha = settings.windowTransparency.coerceIn(0.45f, 0.96f)),
            titleInactive = Color(0xFF6B85A1).copy(alpha = (settings.windowTransparency - 0.14f).coerceIn(0.35f, 0.85f)),
            border = userTint.copy(alpha = 0.85f),
            contentBg = Color(0xFFF7FAFE),
            sidebarBg = Color(0xFFEEF4FB),
            textPrimary = Color(0xFF111827),
            textSecondary = Color(0xFF4B5563),
            isClassic = false,
            isBasic = false,
            isDark = false,
            isFluent = false
        )
        ThemePreset.BASIC -> AeroGlassPalette(
            accentHex = Color(0xFF6D9CC8),
            titleActive = Color(0xFFB3CCE6),
            titleInactive = Color(0xFFD5E1EE),
            border = Color(0xFF6E8FAF),
            contentBg = Color(0xFFFFFFFF),
            sidebarBg = Color(0xFFF1F5F9),
            textPrimary = Color(0xFF111827),
            textSecondary = Color(0xFF475569),
            isClassic = false,
            isBasic = true,
            isDark = false,
            isFluent = false
        )
        ThemePreset.CLASSIC -> AeroGlassPalette(
            accentHex = Color(0xFF0A246A),
            titleActive = Color(0xFF0A246A),
            titleInactive = Color(0xFF808080),
            border = Color(0xFFD4D0C8),
            contentBg = Color(0xFFD4D0C8),
            sidebarBg = Color(0xFFE4E1D9),
            textPrimary = Color(0xFF000000),
            textSecondary = Color(0xFF404040),
            isClassic = true,
            isBasic = false,
            isDark = false,
            isFluent = false
        )
        ThemePreset.ULTIMATE_DARK -> AeroGlassPalette(
            accentHex = userTint,
            titleActive = Color(0xFF0F172A).copy(alpha = settings.windowTransparency.coerceIn(0.65f, 0.96f)),
            titleInactive = Color(0xFF1E293B).copy(alpha = 0.82f),
            border = Color(0xFF38BDF8).copy(alpha = 0.55f),
            contentBg = Color(0xFF111827),
            sidebarBg = Color(0xFF1A2233),
            textPrimary = Color(0xFFF1F5F9),
            textSecondary = Color(0xFF94A3B8),
            isClassic = false,
            isBasic = false,
            isDark = true,
            isFluent = true
        )
        ThemePreset.EMERALD -> AeroGlassPalette(
            accentHex = Color(0xFF0F766E),
            titleActive = Color(0xFFEBF7F4).copy(alpha = settings.windowTransparency.coerceIn(0.75f, 0.96f)),
            titleInactive = Color(0xFFDDECE8).copy(alpha = 0.85f),
            border = Color(0xFF0D9488).copy(alpha = 0.45f),
            contentBg = Color(0xFFF8FCFB),
            sidebarBg = Color(0xFFEDF6F3),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            isClassic = false,
            isBasic = false,
            isDark = false,
            isFluent = true
        )
    }
}

val GlassColorSwatches = listOf(
    "Fluent Blue" to 0xFF0067C0L,
    "Sky" to 0xFF2B7DC4L,
    "Indigo" to 0xFF4F46E5L,
    "Teal" to 0xFF0D9488L,
    "Emerald" to 0xFF059669L,
    "Amber" to 0xFFD97706L,
    "Crimson" to 0xFFC42B1CL,
    "Plum" to 0xFF7E22CEL,
    "Graphite" to 0xFF334155L
)

val StickyNoteColors = listOf(
    0xFFFFF49EL,
    0xFFC5F2C7L,
    0xFFC7E6FFL,
    0xFFFFD6E0L,
    0xFFE5D4FFL,
    0xFFF5F5F5L
)
