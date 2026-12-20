package com.example.ui.desktop

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.DesktopAppId
import com.example.data.SystemIntegration

/**
 * Clean, modern Fluent 4-square grid Start button inspired by Windows 11 26H2.
 * Original geometric mark — uses crisp gradient tiles without trademarked logos.
 */
@Composable
fun FluentStartButtonIcon(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp,
    isPressed: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val gap = w * 0.08f
        val tileW = (w - gap) / 2f
        val tileH = (h - gap) / 2f
        val rad = CornerRadius(w * 0.08f)

        val c1 = if (isPressed) Color(0xFF005FB8) else Color(0xFF2899F5)
        val c2 = if (isPressed) Color(0xFF0078D4) else Color(0xFF0078D4)
        val c3 = if (isPressed) Color(0xFF004C97) else Color(0xFF005FB8)
        val c4 = if (isPressed) Color(0xFF003B73) else Color(0xFF004E98)

        drawRoundRect(c1, Offset(0f, 0f), Size(tileW, tileH), rad)
        drawRoundRect(c2, Offset(tileW + gap, 0f), Size(tileW, tileH), rad)
        drawRoundRect(c3, Offset(0f, tileH + gap), Size(tileW, tileH), rad)
        drawRoundRect(c4, Offset(tileW + gap, tileH + gap), Size(tileW, tileH), rad)
    }
}

/**
 * Classic Windows 7 glossy Start Orb kept for Classic Aero theme users.
 */
@Composable
fun Windows7StartOrb(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    isPressed: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f

        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isPressed) {
                    listOf(Color(0xFF7DD3FC), Color(0xFF0284C7), Color(0xFF0A2444))
                } else {
                    listOf(Color(0xFF38BDF8), Color(0xFF0D4C8A), Color(0xFF071B33))
                },
                center = Offset(cx, cy),
                radius = r
            ),
            radius = r
        )
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF56B8F5), Color(0xFF0E6BA8), Color(0xFF062C54), Color(0xFF0E80C8)),
                startY = cy - r * 0.9f,
                endY = cy + r * 0.9f
            ),
            radius = r * 0.88f
        )
        val pw = r * 0.36f
        val ph = r * 0.32f
        val gap = r * 0.08f
        drawPane(Offset(cx - pw - gap * 0.5f, cy - ph - gap * 0.5f), pw, ph, Color(0xFFFF6D3A), Color(0xFFD63218))
        drawPane(Offset(cx + gap * 0.5f, cy - ph - gap * 0.5f + r * 0.04f), pw, ph, Color(0xFF8BE234), Color(0xFF3C9B14))
        drawPane(Offset(cx - pw - gap * 0.5f, cy + gap * 0.5f), pw, ph, Color(0xFF38C9FF), Color(0xFF0277BD))
        drawPane(Offset(cx + gap * 0.5f, cy + gap * 0.5f + r * 0.04f), pw, ph, Color(0xFFFFDD33), Color(0xFFF59E0B))
        drawArc(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.05f)),
                startY = cy - r * 0.88f,
                endY = cy
            ),
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = true,
            topLeft = Offset(cx - r * 0.76f, cy - r * 0.84f),
            size = Size(r * 1.52f, r * 0.9f)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPane(
    origin: Offset,
    w: Float,
    h: Float,
    topColor: Color,
    bottomColor: Color
) {
    val path = Path().apply {
        moveTo(origin.x, origin.y + h * 0.14f)
        quadraticTo(origin.x + w * 0.5f, origin.y - h * 0.1f, origin.x + w, origin.y + h * 0.1f)
        lineTo(origin.x + w, origin.y + h * 0.92f)
        quadraticTo(origin.x + w * 0.5f, origin.y + h * 0.74f, origin.x, origin.y + h)
        close()
    }
    drawPath(
        path = path,
        brush = Brush.verticalGradient(listOf(topColor, bottomColor), startY = origin.y, endY = origin.y + h)
    )
}

@Composable
fun AeroAppIcon(
    appId: DesktopAppId,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val (bgColors, icon) = remember(appId) { aeroIconStyle(appId) }
    val shape = RoundedCornerShape(size * 0.24f)
    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 2.dp, shape = shape, clip = false)
            .clip(shape)
            .background(Brush.verticalGradient(bgColors))
            .border(0.7.dp, Color.White.copy(alpha = 0.45f), shape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.24f),
                        0.45f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.14f)
                    )
                )
        )
        Icon(
            imageVector = icon,
            contentDescription = appId.title,
            tint = Color.White,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

private fun aeroIconStyle(appId: DesktopAppId): Pair<List<Color>, ImageVector> = when (appId) {
    DesktopAppId.FILE_EXPLORER -> listOf(Color(0xFFF5B82E), Color(0xFFD98A00)) to Icons.Filled.Folder
    DesktopAppId.COMPUTER -> listOf(Color(0xFF0EA5E9), Color(0xFF0369A1)) to Icons.Filled.Computer
    DesktopAppId.RECYCLE_BIN -> listOf(Color(0xFF64748B), Color(0xFF334155)) to Icons.Filled.Delete
    DesktopAppId.NETWORK -> listOf(Color(0xFF14B8A6), Color(0xFF0F766E)) to Icons.Filled.Language
    DesktopAppId.CONTROL_PANEL -> listOf(Color(0xFF475569), Color(0xFF1E293B)) to Icons.Filled.Settings
    DesktopAppId.PERSONALIZATION -> listOf(Color(0xFF8B5CF6), Color(0xFF5B21B6)) to Icons.Filled.Palette
    DesktopAppId.NOTEPAD -> listOf(Color(0xFF38BDF8), Color(0xFF0284C7)) to Icons.Filled.Description
    DesktopAppId.WORDPAD -> listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)) to Icons.Filled.EditNote
    DesktopAppId.CALCULATOR -> listOf(Color(0xFF475569), Color(0xFF1E293B)) to Icons.Filled.Calculate
    DesktopAppId.PAINT -> listOf(Color(0xFFEC4899), Color(0xFFBE185D)) to Icons.Filled.Brush
    DesktopAppId.STICKY_NOTES -> listOf(Color(0xFFFACC15), Color(0xFFCA8A04)) to Icons.Filled.StickyNote2
    DesktopAppId.COMMAND_PROMPT -> listOf(Color(0xFF27272A), Color(0xFF09090B)) to Icons.Filled.Terminal
    DesktopAppId.TASK_MANAGER -> listOf(Color(0xFF10B981), Color(0xFF047857)) to Icons.Filled.MonitorHeart
    DesktopAppId.MEDIA_PLAYER -> listOf(Color(0xFFF97316), Color(0xFFEA580C)) to Icons.Filled.PlayCircle
    DesktopAppId.VIDEO_PLAYER -> listOf(Color(0xFF6366F1), Color(0xFF4338CA)) to Icons.Filled.Movie
    DesktopAppId.PHOTO_VIEWER -> listOf(Color(0xFF0284C7), Color(0xFF1D4ED8)) to Icons.Filled.Image
    DesktopAppId.PDF_VIEWER -> listOf(Color(0xFFDC2626), Color(0xFF991B1B)) to Icons.Filled.PictureAsPdf
    DesktopAppId.BROWSER -> listOf(Color(0xFF0EA5E9), Color(0xFF0067C0)) to Icons.Filled.Public
    DesktopAppId.SNIPPING_TOOL -> listOf(Color(0xFF06B6D4), Color(0xFF0E7490)) to Icons.Filled.PhotoCamera
    DesktopAppId.SOUND_RECORDER -> listOf(Color(0xFFEF4444), Color(0xFF991B1B)) to Icons.Filled.Mic
    DesktopAppId.CHARACTER_MAP -> listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)) to Icons.Filled.TextFields
    DesktopAppId.MAGNIFIER -> listOf(Color(0xFF06B6D4), Color(0xFF0E7490)) to Icons.Filled.ZoomIn
    DesktopAppId.CALENDAR -> listOf(Color(0xFF2563EB), Color(0xFF1E40AF)) to Icons.Filled.CalendarMonth
    DesktopAppId.CLOCK -> listOf(Color(0xFF0F172A), Color(0xFF334155)) to Icons.Filled.AccessTime
    DesktopAppId.APPS_DRAWER -> listOf(Color(0xFF0284C7), Color(0xFF0369A1)) to Icons.Filled.Apps
    DesktopAppId.SYSTEM_PROPERTIES -> listOf(Color(0xFF3B82F6), Color(0xFF1E3A8A)) to Icons.Filled.Info
    DesktopAppId.DEVICES_PRINTERS -> listOf(Color(0xFF64748B), Color(0xFF334155)) to Icons.Filled.Devices
    DesktopAppId.HELP_SUPPORT -> listOf(Color(0xFF0EA5E9), Color(0xFF0284C7)) to Icons.Filled.Help
    DesktopAppId.DEFAULT_PROGRAMS -> listOf(Color(0xFF475569), Color(0xFF1E293B)) to Icons.Filled.Tune
    DesktopAppId.DESKTOP_GADGETS -> listOf(Color(0xFF0EA5E9), Color(0xFF0284C7)) to Icons.Filled.Widgets
    DesktopAppId.CLIPBOARD_VIEWER -> listOf(Color(0xFF14B8A6), Color(0xFF0D9488)) to Icons.Filled.ContentPaste
    DesktopAppId.GAMES -> listOf(Color(0xFF7C3AED), Color(0xFF4C1D95)) to Icons.Filled.SportsEsports
}

@Composable
fun AndroidPackageIcon(
    packageName: String,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap = remember(packageName) {
        val drawable: Drawable? = SystemIntegration.loadAppIcon(context, packageName)
        drawable?.let { d ->
            val w = d.intrinsicWidth.coerceIn(48, 128)
            val h = d.intrinsicHeight.coerceIn(48, 128)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = AndroidCanvas(bmp)
            d.setBounds(0, 0, canvas.width, canvas.height)
            d.draw(canvas)
            bmp.asImageBitmap()
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = packageName,
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.22f))
        )
    } else {
        AeroAppIcon(appId = DesktopAppId.APPS_DRAWER, size = size, modifier = modifier)
    }
}

@Composable
fun FolderGlyphIcon(size: Dp = 40.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFCD34D), Color(0xFFD98A00))),
            topLeft = Offset(w * 0.06f, h * 0.16f),
            size = Size(w * 0.42f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.07f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFB45309))),
            topLeft = Offset(w * 0.06f, h * 0.24f),
            size = Size(w * 0.88f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.09f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.92f),
            topLeft = Offset(w * 0.16f, h * 0.30f),
            size = Size(w * 0.68f, h * 0.40f),
            cornerRadius = CornerRadius(w * 0.03f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFD97706))),
            topLeft = Offset(w * 0.05f, h * 0.38f),
            size = Size(w * 0.90f, h * 0.50f),
            cornerRadius = CornerRadius(w * 0.09f)
        )
    }
}

@Composable
fun UserAvatarImage(
    drawableRes: Int,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(3.dp, RoundedCornerShape(size * 0.5f))
            .clip(RoundedCornerShape(size * 0.5f))
            .background(Color.White.copy(alpha = 0.5f))
            .padding(2.dp)
            .clip(RoundedCornerShape(size * 0.5f))
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "User profile picture",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
