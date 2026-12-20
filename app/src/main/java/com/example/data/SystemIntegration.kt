package com.example.data

import android.app.Activity
import android.app.ActivityManager
import android.app.ActivityOptions
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Display
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object SystemIntegration {

    // Android WindowConfiguration.WINDOWING_MODE_FREEFORM
    private const val WINDOWING_MODE_FREEFORM = 5

    fun getDesktopRootDir(context: Context): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        return File(base, "AeroDesktop").apply { mkdirs() }
    }

    fun getConnectedDisplays(context: Context): List<ConnectedDisplayInfo> {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager ?: return emptyList()
        return runCatching {
            dm.displays.map { disp ->
                val metrics = DisplayMetrics()
                @Suppress("DEPRECATION")
                disp.getRealMetrics(metrics)
                ConnectedDisplayInfo(
                    displayId = disp.displayId,
                    name = if (disp.displayId == Display.DEFAULT_DISPLAY) "Built-in Display" else disp.name.ifBlank { "Display ${disp.displayId}" },
                    widthPx = metrics.widthPixels,
                    heightPx = metrics.heightPixels,
                    isDefault = disp.displayId == Display.DEFAULT_DISPLAY
                )
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Live real-time diagnostics for Android 12–15+ Freeform / Multi-Window support.
     * Reads Settings.Global flags (readable without special permissions) and checks hidden API reachability.
     */
    fun getFreeformSupportStatus(context: Context): FreeformSupportStatus {
        val pm = context.packageManager
        val hasFeature = pm.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)
        val sdkOk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
        val inMultiWindow = (context as? Activity)?.isInMultiWindowMode == true

        val freeformFlag = runCatching {
            Settings.Global.getInt(context.contentResolver, "enable_freeform_support", -1)
        }.getOrDefault(-1)

        val forceResizableFlag = runCatching {
            Settings.Global.getInt(context.contentResolver, "force_resizable_activities", -1)
        }.getOrDefault(-1)

        val hiddenSetterAccessible = runCatching {
            ActivityOptions::class.java.getMethod("setLaunchWindowingMode", Int::class.javaPrimitiveType)
            true
        }.getOrDefault(false)

        val displays = getConnectedDisplays(context).size.coerceAtLeast(1)
        val mfg = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val isRestrictedOem = mfg.contains("Realme", true) || mfg.contains("Oppo", true) ||
            mfg.contains("OnePlus", true) || mfg.contains("Vivo", true) || mfg.contains("Xiaomi", true)

        val manufacturerHint = when {
            isRestrictedOem -> "$mfg UI (Android ${Build.VERSION.RELEASE}) restricts unprivileged launchers from forcing third-party apps into floating freeform windows. Use Side-by-Side Split Screen, an external display, or $mfg Flexible Windows / Smart Sidebar for 3rd-party apps."
            hasFeature -> "Device advertises native Android freeform windowing."
            else -> "Standard Android ${Build.VERSION.RELEASE} shell restricts third-party launcher freeform control unless granted privileged system permissions."
        }

        val summary = buildString {
            append("Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · ")
            append(if (freeformFlag == 1) "freeform flag=ON" else if (freeformFlag == 0) "freeform flag=OFF" else "freeform flag=hidden")
            append(" · ")
            append(if (forceResizableFlag == 1) "force_resizable=ON" else if (forceResizableFlag == 0) "force_resizable=OFF" else "force_resizable=hidden")
            append(" · ")
            append(if (hiddenSetterAccessible) "windowingMode API reachable" else "windowingMode API blocked by OS")
            if (isRestrictedOem) {
                append(". Note: $mfg restricts launcher-initiated freeform for arbitrary apps; Split-Screen mode is recommended for reliable side-by-side multitasking.")
            }
        }

        return FreeformSupportStatus(
            hasHardwareFeature = hasFeature,
            sdkSupportsFreeform = sdkOk,
            isInMultiWindowMode = inMultiWindow,
            globalFreeformFlag = freeformFlag,
            forceResizableFlag = forceResizableFlag,
            hiddenApiSetterAccessible = hiddenSetterAccessible,
            connectedDisplaysCount = displays,
            manufacturerHint = manufacturerHint,
            summary = summary
        )
    }

    fun queryInstalledApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val selfPkg = context.packageName
        return runCatching {
            val resolved = pm.queryIntentActivities(intent, 0)
            resolved
                .filter { it.activityInfo.packageName != selfPkg }
                .map { ri ->
                    val pkg = ri.activityInfo.packageName
                    val cat = classifyAppCategory(ri.activityInfo.applicationInfo, pkg)
                    InstalledAppInfo(
                        packageName = pkg,
                        label = ri.loadLabel(pm).toString(),
                        category = cat
                    )
                }
                .distinctBy { it.packageName }
                .sortedBy { it.label.lowercase(Locale.getDefault()) }
        }.getOrDefault(emptyList())
    }

    private fun classifyAppCategory(info: ApplicationInfo?, pkg: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && info != null) {
            return when (info.category) {
                ApplicationInfo.CATEGORY_GAME -> "Games"
                ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> "Media"
                ApplicationInfo.CATEGORY_IMAGE -> "Photos & Design"
                ApplicationInfo.CATEGORY_SOCIAL -> "Social"
                ApplicationInfo.CATEGORY_NEWS -> "News"
                ApplicationInfo.CATEGORY_MAPS -> "Navigation"
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Productivity"
                else -> inferCategoryFromPackage(pkg)
            }
        }
        return inferCategoryFromPackage(pkg)
    }

    private fun inferCategoryFromPackage(pkg: String): String {
        val p = pkg.lowercase(Locale.US)
        return when {
            p.contains("chrome") || p.contains("browser") || p.contains("firefox") || p.contains("edge") -> "Internet"
            p.contains("camera") || p.contains("photo") || p.contains("gallery") || p.contains("music") || p.contains("video") || p.contains("youtube") || p.contains("spotify") -> "Media"
            p.contains("mail") || p.contains("doc") || p.contains("office") || p.contains("calendar") || p.contains("note") || p.contains("drive") -> "Productivity"
            p.contains("whatsapp") || p.contains("telegram") || p.contains("message") || p.contains("phone") || p.contains("contact") || p.contains("dialer") -> "Social"
            p.contains("game") || p.contains("play.games") -> "Games"
            p.contains("setting") || p.contains("clock") || p.contains("calc") || p.contains("file") -> "Utilities"
            else -> "Apps"
        }
    }

    fun loadAppIcon(context: Context, packageName: String): Drawable? =
        runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()

    /**
     * Multi-strategy Android app launcher fixing the previous conflicting FLAG_ACTIVITY_LAUNCH_ADJACENT
     * + WINDOWING_MODE_FREEFORM bug and isolating hidden API calls so public setLaunchBounds() always runs.
     */
    fun launchAndroidAppAdvanced(
        context: Context,
        packageName: String,
        mode: AppLaunchMode,
        targetDisplayId: Int = Display.DEFAULT_DISPLAY,
        cascadeOffsetIndex: Int = 0
    ): AppLaunchResult {
        val baseIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return AppLaunchResult(false, "None", false, false, "App has no launchable activity.")

        val useExternalDisplay = targetDisplayId != Display.DEFAULT_DISPLAY &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            getConnectedDisplays(context).any { it.displayId == targetDisplayId }

        when (mode) {
            AppLaunchMode.SPLIT_SCREEN -> {
                // Official Android 12L–16+ adjacent split-screen launch (no conflicting freeform mode!)
                val splitIntent = Intent(baseIntent).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
                    addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                }
                val opts = ActivityOptions.makeBasic().apply {
                    if (useExternalDisplay && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        launchDisplayId = targetDisplayId
                    }
                }
                val ok = runCatching {
                    context.startActivity(splitIntent, opts.toBundle())
                    true
                }.getOrDefault(false)
                if (ok) {
                    return AppLaunchResult(
                        launched = true,
                        strategyUsed = "Split-Screen Adjacent",
                        usedFreeformBounds = false,
                        usedSplitScreen = true,
                        note = "Requested adjacent split-screen task on Android ${Build.VERSION.RELEASE}."
                    )
                }
            }

            AppLaunchMode.FREEFORM -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    val dm = context.resources.displayMetrics
                    val isLandscape = dm.widthPixels > dm.heightPixels
                    val w = if (isLandscape) (dm.widthPixels * 0.56f).toInt() else (dm.widthPixels * 0.80f).toInt()
                    val h = if (isLandscape) (dm.heightPixels * 0.78f).toInt() else (dm.heightPixels * 0.62f).toInt()
                    val cascade = (cascadeOffsetIndex % 5) * 32
                    val left = ((dm.widthPixels - w) / 2 + cascade).coerceIn(16, (dm.widthPixels - w - 16).coerceAtLeast(16))
                    val top = ((dm.heightPixels - h) / 2 + cascade).coerceIn(48, (dm.heightPixels - h - 48).coerceAtLeast(48))
                    val bounds = Rect(left, top, left + w, top + h)

                    // Important: Do NOT combine FLAG_ACTIVITY_LAUNCH_ADJACENT with freeform bounds!
                    val freeformIntent = Intent(baseIntent).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                    }

                    // Strategy 1: Public setLaunchBounds() + isolated optional hidden setLaunchWindowingMode(5)
                    val opts = ActivityOptions.makeBasic()
                    opts.launchBounds = bounds
                    if (useExternalDisplay && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        opts.launchDisplayId = targetDisplayId
                    }
                    val appliedHiddenMode = runCatching {
                        val setMode = ActivityOptions::class.java.getMethod(
                            "setLaunchWindowingMode",
                            Int::class.javaPrimitiveType
                        )
                        setMode.invoke(opts, WINDOWING_MODE_FREEFORM)
                        true
                    }.getOrDefault(false)

                    val strategy1Ok = runCatching {
                        context.startActivity(freeformIntent, opts.toBundle())
                        true
                    }.getOrDefault(false)

                    if (strategy1Ok) {
                        val hasNative = context.packageManager.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)
                        val note = when {
                            hasNative -> "Launched with native freeform bounds (${w}×${h}px)."
                            appliedHiddenMode -> "Sent freeform bounds + mode 5. If it opened fullscreen, your OEM shell (${Build.MANUFACTURER}) overrides third-party launcher freeform."
                            else -> "Sent public launchBounds (Android blocked hidden windowing mode setter on API ${Build.VERSION.SDK_INT})."
                        }
                        return AppLaunchResult(
                            launched = true,
                            strategyUsed = if (appliedHiddenMode) "Freeform Bounds + Mode 5" else "Public LaunchBounds",
                            usedFreeformBounds = true,
                            usedSplitScreen = false,
                            note = note
                        )
                    }

                    // Strategy 2: Retry WITHOUT FLAG_ACTIVITY_MULTIPLE_TASK (some singleTask apps reject it)
                    val simpleFreeformIntent = Intent(baseIntent).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                    }
                    val opts2 = ActivityOptions.makeBasic().apply {
                        launchBounds = bounds
                    }
                    val strategy2Ok = runCatching {
                        context.startActivity(simpleFreeformIntent, opts2.toBundle())
                        true
                    }.getOrDefault(false)
                    if (strategy2Ok) {
                        return AppLaunchResult(
                            launched = true,
                            strategyUsed = "SingleTask LaunchBounds",
                            usedFreeformBounds = true,
                            usedSplitScreen = false,
                            note = "Launched with public launchBounds fallback."
                        )
                    }
                }
            }

            AppLaunchMode.FULLSCREEN -> Unit
        }

        // Standard fullscreen launch
        val fullIntent = Intent(baseIntent).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opts = ActivityOptions.makeBasic().apply {
            if (useExternalDisplay && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                launchDisplayId = targetDisplayId
            }
        }
        val ok = runCatching {
            context.startActivity(fullIntent, opts.toBundle())
            true
        }.getOrElse {
            runCatching {
                context.startActivity(fullIntent)
                true
            }.getOrDefault(false)
        }
        return AppLaunchResult(
            launched = ok,
            strategyUsed = "Standard Fullscreen",
            usedFreeformBounds = false,
            usedSplitScreen = false,
            note = if (ok) "Launched fullscreen." else "Failed to launch $packageName."
        )
    }

    /** Backwards-compatible wrapper */
    fun launchAndroidApp(
        context: Context,
        packageName: String,
        preferFreeform: Boolean = false
    ): Pair<Boolean, Boolean> {
        val result = launchAndroidAppAdvanced(
            context = context,
            packageName = packageName,
            mode = if (preferFreeform) AppLaunchMode.FREEFORM else AppLaunchMode.FULLSCREEN
        )
        val hasNative = context.packageManager.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)
        return result.launched to (result.usedFreeformBounds && hasNative)
    }

    fun openDefaultBrowser(context: Context): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(context: Context, packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openSystemSettings(context: Context, action: String) {
        runCatching {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun openDefaultLauncherPicker(context: Context) {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            openSystemSettings(context, Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
        }
    }

    fun shareText(context: Context, title: String, text: String) {
        runCatching {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(
                Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openExternalUri(context: Context, uriString: String, mimeType: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(uriString), mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    /**
     * Safe real window-level brightness control requiring zero WRITE_SETTINGS permission.
     */
    fun applyWindowBrightness(activity: Activity?, percent: Int) {
        activity ?: return
        runCatching {
            val attrs = activity.window.attributes
            attrs.screenBrightness = (percent.coerceIn(5, 100) / 100f)
            activity.window.attributes = attrs
        }
    }

    fun readDeviceTelemetry(context: Context): DeviceTelemetry {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRamMb = (memInfo.totalMem / (1024 * 1024)).coerceAtLeast(1L)
        val availRamMb = (memInfo.availMem / (1024 * 1024)).coerceAtLeast(0L)
        val usedRamPct = ((totalRamMb - availRamMb).toFloat() / totalRamMb.toFloat()).coerceIn(0f, 1f)

        val stat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val totalStorageGb = if (stat != null) stat.totalBytes / (1024f * 1024f * 1024f) else 64f
        val freeStorageGb = if (stat != null) stat.availableBytes / (1024f * 1024f * 1024f) else 32f

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
        val batteryPct = (level * 100) / scale
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 280) ?: 280

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val caps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val wifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val cell = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val internet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        val btEnabled = runCatching {
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            bm?.adapter?.isEnabled == true
        }.getOrDefault(false)

        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val volMax = audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        val volCur = audio?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8
        val volPct = ((volCur.toFloat() / volMax.toFloat()) * 100f).toInt().coerceIn(0, 100)

        val abis = Build.SUPPORTED_ABIS?.joinToString(", ") ?: "ARM64"
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)

        return DeviceTelemetry(
            deviceName = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            apiLevel = Build.VERSION.SDK_INT,
            processorInfo = "$cores-Core ($abis)",
            cpuCores = cores,
            totalRamMb = totalRamMb,
            availableRamMb = availRamMb,
            usedRamPercent = usedRamPct,
            totalStorageGb = totalStorageGb,
            freeStorageGb = freeStorageGb,
            batteryPercent = batteryPct,
            isCharging = isCharging,
            batteryTempC = tempTenths / 10f,
            wifiConnected = wifi,
            cellularConnected = cell,
            internetConnected = internet,
            bluetoothEnabled = btEnabled,
            volumePercent = volPct,
            wifiSsidHint = if (wifi) "Wi-Fi Connected" else if (cell) "Mobile Data" else "No Internet Access"
        )
    }

    fun setMediaVolumePercent(context: Context, percent: Int) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt().coerceIn(0, max)
        runCatching { audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) }
    }

    fun saveBitmapToPictures(context: Context, bitmap: Bitmap, prefix: String): File? {
        return runCatching {
            val dir = File(getDesktopRootDir(context), "Pictures").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(dir, "${prefix}_$stamp.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            file
        }.getOrNull()
    }

    fun createZipArchive(context: Context, archiveName: String, entries: List<Pair<String, String>>): File? {
        return runCatching {
            val dir = File(getDesktopRootDir(context), "Documents").apply { mkdirs() }
            val cleanName = if (archiveName.endsWith(".zip", ignoreCase = true)) archiveName else "$archiveName.zip"
            val zipFile = File(dir, cleanName)
            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                entries.forEach { (name, content) ->
                    val safeName = File(name).name.ifBlank { "entry.txt" }
                    zos.putNextEntry(ZipEntry(safeName))
                    zos.write(content.toByteArray(Charsets.UTF_8))
                    zos.closeEntry()
                }
            }
            zipFile
        }.getOrNull()
    }

    /**
     * Safely reads text entries out of a ZIP archive (protects against Zip Slip path traversal).
     */
    fun extractZipTextEntries(file: File): List<Pair<String, String>> {
        if (!file.exists()) return emptyList()
        return runCatching {
            val out = mutableListOf<Pair<String, String>>()
            ZipInputStream(FileInputStream(file)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null && out.size < 40) {
                    if (!entry.isDirectory) {
                        val safeName = File(entry.name).name
                        val text = zis.readBytes().take(65_536).toByteArray().toString(Charsets.UTF_8)
                        out.add(safeName to text)
                    }
                    entry = zis.nextEntry
                }
            }
            out
        }.getOrDefault(emptyList())
    }

    fun listZipEntries(file: File): List<String> {
        return runCatching {
            val names = mutableListOf<String>()
            ZipInputStream(FileInputStream(file)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    names.add(File(entry.name).name)
                    entry = zis.nextEntry
                }
            }
            names
        }.getOrDefault(emptyList())
    }

    fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024f)
            bytes < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
            else -> String.format(Locale.US, "%.2f GB", bytes / (1024f * 1024f * 1024f))
        }
    }

    fun formatDate(millis: Long): String =
        SimpleDateFormat("M/d/yyyy h:mm a", Locale.getDefault()).format(Date(millis))
}
