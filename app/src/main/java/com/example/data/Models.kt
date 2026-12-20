package com.example.data

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class DesktopAppId(val title: String, val category: String, val isBuiltIn: Boolean = true) {
    FILE_EXPLORER("Windows Explorer", "System"),
    COMPUTER("Computer", "System"),
    RECYCLE_BIN("Recycle Bin", "System"),
    NETWORK("Network", "System"),
    CONTROL_PANEL("Control Panel", "System"),
    PERSONALIZATION("Personalization", "System"),
    NOTEPAD("Notepad", "Accessories"),
    WORDPAD("WordPad", "Accessories"),
    CALCULATOR("Calculator", "Accessories"),
    PAINT("Paint", "Accessories"),
    STICKY_NOTES("Sticky Notes", "Accessories"),
    COMMAND_PROMPT("Command Prompt", "System Tools"),
    TASK_MANAGER("Task Manager", "System Tools"),
    MEDIA_PLAYER("Windows Media Player", "Media"),
    PHOTO_VIEWER("Photo Viewer", "Media"),
    SNIPPING_TOOL("Snipping Tool", "Accessories"),
    SOUND_RECORDER("Sound Recorder", "Accessories"),
    CHARACTER_MAP("Character Map", "System Tools"),
    MAGNIFIER("Magnifier", "Ease of Access"),
    CALENDAR("Calendar", "Accessories"),
    APPS_DRAWER("Installed Apps", "Programs"),
    SYSTEM_PROPERTIES("System Properties", "System"),
    DEVICES_PRINTERS("Devices and Printers", "System"),
    HELP_SUPPORT("Help and Support", "System"),
    DEFAULT_PROGRAMS("Default Programs", "System"),
    DESKTOP_GADGETS("Desktop Gadgets", "System"),
    CLIPBOARD_VIEWER("Clipboard History", "Accessories"),
    GAMES("Games", "Games")
}

enum class ThemePreset(val label: String, val isDark: Boolean = false) {
    AERO("Windows 7 Aero"),
    BASIC("Windows 7 Basic"),
    CLASSIC("Windows Classic"),
    ULTIMATE_DARK("Ultimate Dark", true),
    EMERALD("Aero Emerald")
}

enum class WallpaperPreset(val label: String) {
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
    MEDIUM("Medium", 46f, 88f, 94f),
    LARGE("Large", 58f, 102f, 110f)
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
    SYSTEM_MONITOR("CPU & RAM Meter"),
    BATTERY("Battery Monitor"),
    WEATHER("Weather"),
    NOTES("Sticky Note"),
    SLIDESHOW("Photo Slideshow"),
    MUSIC("Media Mini-Player"),
    COUNTDOWN("Countdown Timer")
}

enum class PowerAction(val label: String) {
    LOCK("Lock"),
    SWITCH_USER("Switch user"),
    SLEEP("Sleep"),
    RESTART("Restart"),
    SHUTDOWN("Shut down")
}

enum class SoundScheme(val label: String) {
    WINDOWS_DEFAULT("Windows Default"),
    SOFT_CHIME("Soft Chime"),
    SILENT("No Sounds")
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
    val widthDp: Float = 158f,
    val heightDp: Float = 158f,
    val noteText: String = "Welcome to Aero7!\nDouble-tap icons or use the Start orb.",
    val cityLabel: String = "Local Offline"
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
    val pinHash: String = "", // empty = no PIN lock
    val isActive: Boolean = true
)

data class DesktopSettings(
    val themePreset: ThemePreset = ThemePreset.AERO,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.AURORA,
    val customWallpaperUri: String = "",
    val wallpaperFit: WallpaperFit = WallpaperFit.FILL,
    val wallpaperSlideshow: Boolean = false,
    val glassColorHex: Long = 0xFF2B7DC4L,
    val windowTransparency: Float = 0.86f,
    val taskbarTransparency: Float = 0.82f,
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
        DesktopAppId.MEDIA_PLAYER.name,
        DesktopAppId.NOTEPAD.name,
        DesktopAppId.CALCULATOR.name,
        DesktopAppId.COMMAND_PROMPT.name
    ).joinToString(","),
    val startMenuRecentCsv: String = listOf(
        DesktopAppId.FILE_EXPLORER.name,
        DesktopAppId.NOTEPAD.name,
        DesktopAppId.PAINT.name,
        DesktopAppId.CALCULATOR.name,
        DesktopAppId.CONTROL_PANEL.name,
        DesktopAppId.TASK_MANAGER.name
    ).joinToString(","),
    val desktopResolutionLabel: String = "Native Auto",
    val cursorStyle: String = "Aero Default",
    val immersiveMode: Boolean = false
)

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val category: String = "Android App"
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
    val isDesktopMenu: Boolean = true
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
    val isDark: Boolean
)

fun resolveGlassPalette(settings: DesktopSettings): AeroGlassPalette {
    val userTint = Color(settings.glassColorHex)
    return when (settings.themePreset) {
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
            isDark = false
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
            isDark = false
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
            isDark = false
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
            isDark = true
        )
        ThemePreset.EMERALD -> AeroGlassPalette(
            accentHex = Color(0xFF0F766E),
            titleActive = Color(0xFF0F766E).copy(alpha = settings.windowTransparency.coerceIn(0.5f, 0.95f)),
            titleInactive = Color(0xFF476967).copy(alpha = 0.72f),
            border = Color(0xFF2DD4BF).copy(alpha = 0.7f),
            contentBg = Color(0xFFF4FBF9),
            sidebarBg = Color(0xFFE6F5F1),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            isClassic = false,
            isBasic = false,
            isDark = false
        )
    }
}

val GlassColorSwatches = listOf(
    "Sky" to 0xFF2B7DC4L,
    "Twilight" to 0xFF3F51B5L,
    "Sea" to 0xFF0D9488L,
    "Lime" to 0xFF4D9E2AL,
    "Sun" to 0xFFD97706L,
    "Ruby" to 0xFFC62828L,
    "Orchid" to 0xFF7B3FA0L,
    "Frost" to 0xFF546E7AL,
    "Slate" to 0xFF1F2937L
)

val StickyNoteColors = listOf(
    0xFFFFF49EL, // Yellow
    0xFFC5F2C7L, // Green
    0xFFC7E6FFL, // Blue
    0xFFFFD6E0L, // Pink
    0xFFE5D4FFL, // Purple
    0xFFF5F5F5L  // White
)
