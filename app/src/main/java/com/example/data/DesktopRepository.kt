package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

class DesktopRepository(
    private val context: Context,
    private val dao: DesktopDao
) {
    val icons: Flow<List<DesktopIconItem>> = dao.observeIcons().map { list ->
        list.map { it.toModel() }
    }

    val files: Flow<List<VirtualFileItem>> = dao.observeFiles().map { list ->
        list.map { it.toModel() }
    }

    val gadgets: Flow<List<GadgetItem>> = dao.observeGadgets().map { list ->
        list.mapNotNull { entity ->
            val type = runCatching { GadgetType.valueOf(entity.typeName) }.getOrNull() ?: return@mapNotNull null
            GadgetItem(
                id = entity.id,
                type = type,
                xDp = entity.xDp,
                yDp = entity.yDp,
                widthDp = entity.widthDp,
                heightDp = entity.heightDp,
                noteText = entity.noteText,
                cityLabel = entity.cityLabel
            )
        }
    }

    val notes: Flow<List<StickyNoteItem>> = dao.observeNotes().map { list ->
        list.map { StickyNoteItem(it.id, it.content, it.colorHex, it.updatedAt) }
    }

    val profiles: Flow<List<UserProfile>> = dao.observeProfiles().map { list ->
        list.map { UserProfile(it.id, it.displayName, it.avatarKey, it.pinHash, it.isActive) }
    }

    val settings: Flow<DesktopSettings> = dao.observeSettings().map { entries ->
        val map = entries.associate { it.key to it.value }
        decodeSettings(map["desktop_settings"])
    }

    val appUsage: Flow<List<AppUsageEntity>> = dao.observeAppUsage()

    suspend fun ensureSeeded() {
        val seeded = dao.getSetting("initialized")?.value
        if (seeded == "true") return

        // Create authentic app-scoped Windows-style folder structure on device storage
        val root = SystemIntegration.getDesktopRootDir(context)
        listOf("Documents", "Pictures", "Music", "Videos", "Downloads", "Desktop").forEach {
            File(root, it).mkdirs()
        }

        val defaultIcons = listOf(
            DesktopIconItem("sys_computer", "Computer", "app", DesktopAppId.COMPUTER, gridX = 0f, gridY = 0f, isSystem = true),
            DesktopIconItem("sys_user", "Aero User", "folder", DesktopAppId.FILE_EXPLORER, targetPath = "C:\\Users\\Aero", gridX = 0f, gridY = 1f, isSystem = true),
            DesktopIconItem("sys_recycle", "Recycle Bin", "app", DesktopAppId.RECYCLE_BIN, gridX = 0f, gridY = 2f, isSystem = true),
            DesktopIconItem("sys_network", "Network", "app", DesktopAppId.NETWORK, gridX = 0f, gridY = 3f, isSystem = true),
            DesktopIconItem("sys_control", "Control Panel", "app", DesktopAppId.CONTROL_PANEL, gridX = 0f, gridY = 4f, isSystem = true),
            DesktopIconItem("sys_explorer", "Documents", "folder", DesktopAppId.FILE_EXPLORER, targetPath = "C:\\Users\\Aero\\Documents", gridX = 1f, gridY = 0f),
            DesktopIconItem("sys_notepad", "Notepad", "app", DesktopAppId.NOTEPAD, gridX = 1f, gridY = 1f),
            DesktopIconItem("sys_media", "Media Player", "app", DesktopAppId.MEDIA_PLAYER, gridX = 1f, gridY = 2f),
            DesktopIconItem("sys_calc", "Calculator", "app", DesktopAppId.CALCULATOR, gridX = 1f, gridY = 3f),
            DesktopIconItem("sys_paint", "Paint", "app", DesktopAppId.PAINT, gridX = 1f, gridY = 4f)
        )
        dao.upsertIcons(defaultIcons.map { it.toEntity() })

        val now = System.currentTimeMillis()
        val defaultFiles = listOf(
            VirtualFileItem(
                id = "doc_welcome",
                name = "Welcome to Aero7.txt",
                parentPath = "C:\\Users\\Aero\\Documents",
                isDirectory = false,
                mimeType = "text/plain",
                content = "Welcome to Aero7 Desktop Launcher!\r\n\r\n" +
                    "Tips for getting started:\r\n" +
                    "- Tap or double-tap any desktop icon to open it in a floating Aero Glass window.\r\n" +
                    "- Drag window title bars to move them. Drag to the left or right edge to Aero Snap!\r\n" +
                    "- Drag the bottom-right corner handle to resize any floating window.\r\n" +
                    "- Long-press empty desktop space for the context menu (Refresh, Sort, New Folder, Personalize).\r\n" +
                    "- Open Start Menu -> All Programs -> Installed Apps to launch or pin real Android apps.\r\n" +
                    "- Everything runs 100% offline with local Room storage.",
                sizeBytes = 612L,
                modifiedAt = now
            ),
            VirtualFileItem(
                id = "doc_shortcuts",
                name = "Keyboard Shortcuts.txt",
                parentPath = "C:\\Users\\Aero\\Documents",
                isDirectory = false,
                mimeType = "text/plain",
                content = "Aero7 Desktop Keyboard Shortcuts:\r\n\r\n" +
                    "Alt + Tab       : Switch open windows\r\n" +
                    "Ctrl + C / X / V: Copy, Cut, Paste\r\n" +
                    "Ctrl + A        : Select all\r\n" +
                    "F2              : Rename selected icon\r\n" +
                    "Delete          : Move selected item to Recycle Bin\r\n" +
                    "Escape          : Close menus / exit fullscreen\r\n" +
                    "Meta / Win Key  : Toggle Start Menu",
                sizeBytes = 398L,
                modifiedAt = now - 86400_000L
            ),
            VirtualFileItem(
                id = "doc_folder_notes",
                name = "Project Notes",
                parentPath = "C:\\Users\\Aero\\Documents",
                isDirectory = true,
                mimeType = "inode/directory",
                modifiedAt = now - 172800_000L
            ),
            VirtualFileItem(
                id = "doc_todo",
                name = "Weekend Checklist.txt",
                parentPath = "C:\\Users\\Aero\\Documents\\Project Notes",
                isDirectory = false,
                mimeType = "text/plain",
                content = "[x] Set up Aero7 Desktop\r\n[ ] Customize wallpaper & glass tint\r\n[ ] Pin favorite Android apps to taskbar\r\n[ ] Try Paint & Command Prompt",
                sizeBytes = 148L,
                modifiedAt = now - 10000_000L
            ),
            VirtualFileItem(
                id = "pic_aurora",
                name = "Harmony Blue.jpg",
                parentPath = "C:\\Users\\Aero\\Pictures",
                isDirectory = false,
                mimeType = "image/jpeg",
                sizeBytes = 592_103L,
                drawableName = "img_wallpaper_aurora",
                modifiedAt = now
            ),
            VirtualFileItem(
                id = "pic_meadow",
                name = "Alpine Meadow.jpg",
                parentPath = "C:\\Users\\Aero\\Pictures",
                isDirectory = false,
                mimeType = "image/jpeg",
                sizeBytes = 1_100_835L,
                drawableName = "img_wallpaper_meadow",
                modifiedAt = now - 5000_000L
            ),
            VirtualFileItem(
                id = "pic_twilight",
                name = "Twilight Aurora.jpg",
                parentPath = "C:\\Users\\Aero\\Pictures",
                isDirectory = false,
                mimeType = "image/jpeg",
                sizeBytes = 639_047L,
                drawableName = "img_wallpaper_twilight",
                modifiedAt = now - 9000_000L
            ),
            VirtualFileItem(
                id = "dl_readme",
                name = "Release Notes.txt",
                parentPath = "C:\\Users\\Aero\\Downloads",
                isDirectory = false,
                mimeType = "text/plain",
                content = "Aero7 Desktop v1.0\r\n\r\nBuilt natively with Kotlin & Jetpack Compose.\r\nUse the Import / SAF button in Windows Explorer to browse real device folders and media.",
                sizeBytes = 185L,
                modifiedAt = now
            )
        )
        dao.upsertFiles(defaultFiles.map { it.toEntity() })

        val defaultGadgets = listOf(
            GadgetItem(
                id = "gadget_clock",
                type = GadgetType.ANALOG_CLOCK,
                xDp = 210f,
                yDp = 16f,
                widthDp = 148f,
                heightDp = 148f
            ),
            GadgetItem(
                id = "gadget_sys",
                type = GadgetType.SYSTEM_MONITOR,
                xDp = 210f,
                yDp = 176f,
                widthDp = 156f,
                heightDp = 132f
            )
        )
        dao.upsertGadgets(defaultGadgets.map { it.toEntity() })

        dao.upsertNote(
            StickyNoteEntity(
                id = "note_welcome",
                content = "Quick Tip:\nOpen Start -> Personalization to switch between Aero Glass, Basic, Classic & Ultimate Dark themes!",
                colorHex = 0xFFFFF49EL,
                updatedAt = now
            )
        )

        dao.upsertProfile(
            ProfileEntity(
                id = "default",
                displayName = "Aero User",
                avatarKey = "butterfly",
                pinHash = "",
                isActive = true
            )
        )

        saveSettings(DesktopSettings())
        dao.setSetting(SettingsKvEntity("initialized", "true"))
    }

    suspend fun upsertIcon(icon: DesktopIconItem) = dao.upsertIcon(icon.toEntity())
    suspend fun upsertIcons(icons: List<DesktopIconItem>) = dao.upsertIcons(icons.map { it.toEntity() })
    suspend fun deleteIconPermanently(id: String) = dao.deleteIcon(id)
    suspend fun emptyRecycledIcons() = dao.emptyRecycledIcons()

    suspend fun upsertFile(file: VirtualFileItem) = dao.upsertFile(file.toEntity())
    suspend fun deleteFilePermanently(id: String) = dao.deleteFile(id)
    suspend fun emptyRecycledFiles() = dao.emptyRecycledFiles()

    suspend fun upsertGadget(gadget: GadgetItem) = dao.upsertGadget(gadget.toEntity())
    suspend fun deleteGadget(id: String) = dao.deleteGadget(id)

    suspend fun upsertNote(note: StickyNoteItem) = dao.upsertNote(
        StickyNoteEntity(note.id, note.content, note.colorHex, note.updatedAt)
    )
    suspend fun deleteNote(id: String) = dao.deleteNote(id)

    suspend fun upsertProfile(profile: UserProfile) = dao.upsertProfile(
        ProfileEntity(profile.id, profile.displayName, profile.avatarKey, profile.pinHash, profile.isActive)
    )
    suspend fun deleteProfile(id: String) = dao.deleteProfile(id)

    suspend fun saveSettings(settings: DesktopSettings) {
        dao.setSetting(SettingsKvEntity("desktop_settings", encodeSettings(settings)))
    }

    suspend fun recordAppLaunch(packageName: String, label: String) {
        val existing = dao.getAppUsage(packageName)
        dao.upsertAppUsage(
            AppUsageEntity(
                packageName = packageName,
                label = label,
                launchCount = (existing?.launchCount ?: 0) + 1,
                lastLaunchedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveWindowSession(windows: List<DesktopWindow>) {
        val arr = JSONArray()
        windows.forEach { w ->
            arr.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("appId", w.appId.name)
                    put("title", w.title)
                    put("path", w.initialPath ?: "")
                    put("fileId", w.initialFileId ?: "")
                    put("x", w.xDp)
                    put("y", w.yDp)
                    put("w", w.widthDp)
                    put("h", w.heightDp)
                    put("min", w.isMinimized)
                    put("max", w.isMaximized)
                    put("snap", w.snapMode.name)
                    put("top", w.alwaysOnTop)
                    put("z", w.zIndex)
                    put("ws", w.workspace)
                }
            )
        }
        dao.setSetting(SettingsKvEntity("window_session", arr.toString()))
    }

    suspend fun loadWindowSession(): List<DesktopWindow> {
        val raw = dao.getSetting("window_session")?.value ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.getJSONObject(i)
                val appId = runCatching { DesktopAppId.valueOf(obj.getString("appId")) }.getOrNull()
                    ?: return@mapNotNull null
                DesktopWindow(
                    id = obj.optString("id", appId.name),
                    appId = appId,
                    title = obj.optString("title", appId.title),
                    initialPath = obj.optString("path").ifBlank { null },
                    initialFileId = obj.optString("fileId").ifBlank { null },
                    xDp = obj.optDouble("x", 16.0).toFloat(),
                    yDp = obj.optDouble("y", 16.0).toFloat(),
                    widthDp = obj.optDouble("w", 340.0).toFloat(),
                    heightDp = obj.optDouble("h", 440.0).toFloat(),
                    isMinimized = obj.optBoolean("min", false),
                    isMaximized = obj.optBoolean("max", false),
                    snapMode = runCatching { WindowSnapMode.valueOf(obj.optString("snap", "NONE")) }.getOrDefault(WindowSnapMode.NONE),
                    alwaysOnTop = obj.optBoolean("top", false),
                    zIndex = obj.optInt("z", i + 1),
                    workspace = obj.optInt("ws", 0)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun exportSettingsJson(settings: DesktopSettings): String = encodeSettings(settings)

    fun importSettingsJson(json: String): DesktopSettings? =
        runCatching {
            if (json.trim().startsWith("{")) decodeSettings(json) else null
        }.getOrNull()

    fun hashPin(pin: String): String {
        if (pin.isEmpty()) return ""
        val digest = MessageDigest.getInstance("SHA-256").digest("aero7:$pin".toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun encodeSettings(s: DesktopSettings): String {
        return JSONObject().apply {
            put("themePreset", s.themePreset.name)
            put("desktopMode", s.desktopMode.name)
            put("taskbarAlignment", s.taskbarAlignment.name)
            put("showTaskbarSearch", s.showTaskbarSearch)
            put("floatingTaskbarDock", s.floatingTaskbarDock)
            put("wallpaperPreset", s.wallpaperPreset.name)
            put("customWallpaperUri", s.customWallpaperUri)
            put("wallpaperFit", s.wallpaperFit.name)
            put("wallpaperSlideshow", s.wallpaperSlideshow)
            put("glassColorHex", s.glassColorHex)
            put("windowTransparency", s.windowTransparency.toDouble())
            put("taskbarTransparency", s.taskbarTransparency.toDouble())
            put("taskbarPosition", s.taskbarPosition.name)
            put("taskbarAutoHide", s.taskbarAutoHide)
            put("taskbarLocked", s.taskbarLocked)
            put("taskbarSmallIcons", s.taskbarSmallIcons)
            put("taskbarGroupItems", s.taskbarGroupItems)
            put("showDesktopIcons", s.showDesktopIcons)
            put("autoArrangeIcons", s.autoArrangeIcons)
            put("iconSize", s.iconSize.name)
            put("iconSortMode", s.iconSortMode.name)
            put("showAnimations", s.showAnimations)
            put("desktopScale", s.desktopScale.toDouble())
            put("soundScheme", s.soundScheme.name)
            put("screenSaverEnabled", s.screenSaverEnabled)
            put("powerPlan", s.powerPlan)
            put("pinnedAppsCsv", s.pinnedAppsCsv)
            put("startMenuRecentCsv", s.startMenuRecentCsv)
            put("desktopResolutionLabel", s.desktopResolutionLabel)
            put("cursorStyle", s.cursorStyle)
            put("immersiveMode", s.immersiveMode)
            put("launchAppsInFreeform", s.launchAppsInFreeform)
            put("preferredLaunchMode", s.preferredLaunchMode.name)
            put("launchDisplayId", s.launchDisplayId)
            put("swipeDrawerSensitivity", s.swipeDrawerSensitivity.toDouble())
            put("brightnessPercent", s.brightnessPercent)
            put("languageLabel", s.languageLabel)
        }.toString()
    }

    private fun decodeSettings(raw: String?): DesktopSettings {
        if (raw.isNullOrBlank()) return DesktopSettings()
        return runCatching {
            val o = JSONObject(raw)
            val d = DesktopSettings()
            DesktopSettings(
                themePreset = runCatching { ThemePreset.valueOf(o.optString("themePreset", d.themePreset.name)) }.getOrDefault(d.themePreset),
                desktopMode = runCatching { DesktopMode.valueOf(o.optString("desktopMode", d.desktopMode.name)) }.getOrDefault(d.desktopMode),
                taskbarAlignment = runCatching { TaskbarAlignment.valueOf(o.optString("taskbarAlignment", d.taskbarAlignment.name)) }.getOrDefault(d.taskbarAlignment),
                showTaskbarSearch = o.optBoolean("showTaskbarSearch", d.showTaskbarSearch),
                floatingTaskbarDock = o.optBoolean("floatingTaskbarDock", d.floatingTaskbarDock),
                wallpaperPreset = runCatching { WallpaperPreset.valueOf(o.optString("wallpaperPreset", d.wallpaperPreset.name)) }.getOrDefault(d.wallpaperPreset),
                customWallpaperUri = o.optString("customWallpaperUri", d.customWallpaperUri),
                wallpaperFit = runCatching { WallpaperFit.valueOf(o.optString("wallpaperFit", d.wallpaperFit.name)) }.getOrDefault(d.wallpaperFit),
                wallpaperSlideshow = o.optBoolean("wallpaperSlideshow", d.wallpaperSlideshow),
                glassColorHex = o.optLong("glassColorHex", d.glassColorHex),
                windowTransparency = o.optDouble("windowTransparency", d.windowTransparency.toDouble()).toFloat(),
                taskbarTransparency = o.optDouble("taskbarTransparency", d.taskbarTransparency.toDouble()).toFloat(),
                taskbarPosition = runCatching { TaskbarPosition.valueOf(o.optString("taskbarPosition", d.taskbarPosition.name)) }.getOrDefault(d.taskbarPosition),
                taskbarAutoHide = o.optBoolean("taskbarAutoHide", d.taskbarAutoHide),
                taskbarLocked = o.optBoolean("taskbarLocked", d.taskbarLocked),
                taskbarSmallIcons = o.optBoolean("taskbarSmallIcons", d.taskbarSmallIcons),
                taskbarGroupItems = o.optBoolean("taskbarGroupItems", d.taskbarGroupItems),
                showDesktopIcons = o.optBoolean("showDesktopIcons", d.showDesktopIcons),
                autoArrangeIcons = o.optBoolean("autoArrangeIcons", d.autoArrangeIcons),
                iconSize = runCatching { IconSizePreset.valueOf(o.optString("iconSize", d.iconSize.name)) }.getOrDefault(d.iconSize),
                iconSortMode = runCatching { IconSortMode.valueOf(o.optString("iconSortMode", d.iconSortMode.name)) }.getOrDefault(d.iconSortMode),
                showAnimations = o.optBoolean("showAnimations", d.showAnimations),
                desktopScale = o.optDouble("desktopScale", d.desktopScale.toDouble()).toFloat(),
                soundScheme = runCatching { SoundScheme.valueOf(o.optString("soundScheme", d.soundScheme.name)) }.getOrDefault(d.soundScheme),
                screenSaverEnabled = o.optBoolean("screenSaverEnabled", d.screenSaverEnabled),
                powerPlan = o.optString("powerPlan", d.powerPlan),
                pinnedAppsCsv = o.optString("pinnedAppsCsv", d.pinnedAppsCsv),
                startMenuRecentCsv = o.optString("startMenuRecentCsv", d.startMenuRecentCsv),
                desktopResolutionLabel = o.optString("desktopResolutionLabel", d.desktopResolutionLabel),
                cursorStyle = o.optString("cursorStyle", d.cursorStyle),
                immersiveMode = o.optBoolean("immersiveMode", d.immersiveMode),
                launchAppsInFreeform = o.optBoolean("launchAppsInFreeform", d.launchAppsInFreeform),
                preferredLaunchMode = runCatching { AppLaunchMode.valueOf(o.optString("preferredLaunchMode", d.preferredLaunchMode.name)) }.getOrDefault(d.preferredLaunchMode),
                launchDisplayId = o.optInt("launchDisplayId", d.launchDisplayId),
                swipeDrawerSensitivity = o.optDouble("swipeDrawerSensitivity", d.swipeDrawerSensitivity.toDouble()).toFloat(),
                brightnessPercent = o.optInt("brightnessPercent", d.brightnessPercent),
                languageLabel = o.optString("languageLabel", d.languageLabel)
            )
        }.getOrDefault(DesktopSettings())
    }

    private fun IconEntity.toModel() = DesktopIconItem(
        id = id,
        name = name,
        kind = kind,
        appId = appIdName?.let { runCatching { DesktopAppId.valueOf(it) }.getOrNull() },
        targetPath = targetPath,
        packageName = packageName,
        gridX = gridX,
        gridY = gridY,
        inRecycleBin = inRecycleBin,
        isSystem = isSystem
    )

    private fun DesktopIconItem.toEntity() = IconEntity(
        id = id,
        name = name,
        kind = kind,
        appIdName = appId?.name,
        targetPath = targetPath,
        packageName = packageName,
        gridX = gridX,
        gridY = gridY,
        inRecycleBin = inRecycleBin,
        isSystem = isSystem
    )

    private fun VirtualFileEntity.toModel() = VirtualFileItem(
        id = id,
        name = name,
        parentPath = parentPath,
        isDirectory = isDirectory,
        mimeType = mimeType,
        content = content,
        sizeBytes = sizeBytes,
        modifiedAt = modifiedAt,
        externalUri = externalUri,
        drawableName = drawableName,
        inRecycleBin = inRecycleBin
    )

    private fun VirtualFileItem.toEntity() = VirtualFileEntity(
        id = id,
        name = name,
        parentPath = parentPath,
        isDirectory = isDirectory,
        mimeType = mimeType,
        content = content,
        sizeBytes = sizeBytes,
        modifiedAt = modifiedAt,
        externalUri = externalUri,
        drawableName = drawableName,
        inRecycleBin = inRecycleBin
    )

    private fun GadgetItem.toEntity() = GadgetEntity(
        id = id,
        typeName = type.name,
        xDp = xDp,
        yDp = yDp,
        widthDp = widthDp,
        heightDp = heightDp,
        noteText = noteText,
        cityLabel = cityLabel
    )
}
