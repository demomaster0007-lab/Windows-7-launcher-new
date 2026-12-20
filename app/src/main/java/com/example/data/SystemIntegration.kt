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
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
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

    // Android hidden constant for WindowConfiguration.WINDOWING_MODE_FREEFORM
    private const val WINDOWING_MODE_FREEFORM = 5

    fun getDesktopRootDir(context: Context): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        return File(base, "AeroDesktop").apply { mkdirs() }
    }

    fun getFreeformSupportStatus(context: Context): FreeformSupportStatus {
        val pm = context.packageManager
        val hasFeature = pm.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)
        val sdkOk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
        val inMultiWindow = (context as? Activity)?.isInMultiWindowMode == true
        val summary = when {
            hasFeature -> "Freeform windowing supported on this device."
            sdkOk -> "Android supports requesting freeform bounds, though your phone OEM may require enabling 'Freeform windows' in Developer Options."
            else -> "Requires Android 7.0+ for freeform multi-window."
        }
        return FreeformSupportStatus(
            hasHardwareFeature = hasFeature,
            sdkSupportsFreeform = sdkOk,
            isInMultiWindowMode = inMultiWindow,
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
     * Launches a real Android app, requesting Android Freeform window bounds when enabled
     * and supported by the platform. Returns a Pair(launched, usedFreeformRequest).
     */
    fun launchAndroidApp(
        context: Context,
        packageName: String,
        preferFreeform: Boolean = false
    ): Pair<Boolean, Boolean> {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return false to false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        if (preferFreeform && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val dm = context.resources.displayMetrics
            val w = (dm.widthPixels * 0.72f).toInt().coerceAtLeast(520)
            val h = (dm.heightPixels * 0.68f).toInt().coerceAtLeast(640)
            val left = ((dm.widthPixels - w) / 2).coerceAtLeast(24)
            val top = ((dm.heightPixels - h) / 2).coerceAtLeast(64)
            val bounds = Rect(left, top, left + w, top + h)

            val freeformOptions = runCatching {
                val opts = ActivityOptions.makeBasic()
                opts.launchBounds = bounds
                // Invoke official hidden setter on Android P+ when available (no root/ADB required)
                val setMode = ActivityOptions::class.java.getMethod(
                    "setLaunchWindowingMode",
                    Int::class.javaPrimitiveType
                )
                setMode.invoke(opts, WINDOWING_MODE_FREEFORM)
                opts
            }.getOrNull()

            if (freeformOptions != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                val launchedFreeform = runCatching {
                    context.startActivity(launchIntent, freeformOptions.toBundle())
                    true
                }.getOrDefault(false)
                if (launchedFreeform) {
                    val hasNative = context.packageManager.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)
                    return true to hasNative
                }
            }
        }

        val ok = runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
        return ok to false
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

    /**
     * Real ZIP archive creation helper for File Explorer virtual text files & folders.
     */
    fun createZipArchive(context: Context, archiveName: String, entries: List<Pair<String, String>>): File? {
        return runCatching {
            val dir = File(getDesktopRootDir(context), "Documents").apply { mkdirs() }
            val cleanName = if (archiveName.endsWith(".zip", ignoreCase = true)) archiveName else "$archiveName.zip"
            val zipFile = File(dir, cleanName)
            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                entries.forEach { (name, content) ->
                    zos.putNextEntry(ZipEntry(name))
                    zos.write(content.toByteArray(Charsets.UTF_8))
                    zos.closeEntry()
                }
            }
            zipFile
        }.getOrNull()
    }

    fun listZipEntries(file: File): List<String> {
        return runCatching {
            val names = mutableListOf<String>()
            ZipInputStream(FileInputStream(file)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    names.add(entry.name)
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
