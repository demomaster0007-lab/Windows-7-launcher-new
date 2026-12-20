package com.example.ui.desktop

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.FilterNone
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AeroGlassPalette
import com.example.data.DesktopWindow
import com.example.data.WindowSnapMode
import com.example.ui.theme.AeroCloseRed
import com.example.ui.theme.AeroSansFamily
import kotlin.math.roundToInt

@Composable
fun AeroWindowFrame(
    window: DesktopWindow,
    isActive: Boolean,
    aeroPeek: Boolean,
    palette: AeroGlassPalette,
    viewportWidthDp: Float,
    viewportHeightDp: Float,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onMaximizeRestore: () -> Unit,
    onClose: () -> Unit,
    onMove: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    onSnap: (WindowSnapMode) -> Unit,
    onToggleAlwaysOnTop: () -> Unit,
    onAeroShake: () -> Unit,
    onSnapPreviewChanged: (WindowSnapMode) -> Unit,
    onResizeEdges: (Float, Float, Float, Float) -> Unit = { _, _, dw, dh -> onResize(dw, dh) },
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val alpha by animateFloatAsState(
        targetValue = if (aeroPeek) 0.14f else 1f,
        animationSpec = spring(stiffness = 500f),
        label = "aero_peek_alpha"
    )

    val cornerRadius = when {
        window.isMaximized -> 0.dp
        palette.isClassic -> 0.dp
        palette.isFluent -> 12.dp
        else -> 8.dp
    }
    val shape = RoundedCornerShape(cornerRadius)
    val borderThickness = when {
        window.isMaximized -> 0.dp
        palette.isClassic -> 2.dp
        palette.isFluent -> 1.dp
        else -> 4.dp
    }
    val titleColor = if (isActive) palette.titleActive else palette.titleInactive
    val titleTextColor = when {
        palette.isFluent && !palette.isDark -> Color(0xFF18181B)
        palette.isFluent && palette.isDark -> Color(0xFFF4F4F5)
        palette.isBasic || (palette.isClassic && !isActive) -> Color(0xFF111827)
        else -> Color.White
    }
    val outerBorderColor = when {
        palette.isFluent && palette.isDark -> if (isActive) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f)
        palette.isFluent && !palette.isDark -> if (isActive) Color(0xFF0F172A).copy(alpha = 0.16f) else Color(0xFF0F172A).copy(alpha = 0.08f)
        isActive -> Color.White.copy(alpha = 0.7f)
        else -> Color.White.copy(alpha = 0.35f)
    }

    var dragAbsX by remember { mutableFloatStateOf(0f) }
    var dragAbsY by remember { mutableFloatStateOf(0f) }
    var snapMenuOpen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    with(density) { window.xDp.dp.toPx() }.roundToInt(),
                    with(density) { window.yDp.dp.toPx() }.roundToInt()
                )
            }
            .width(window.widthDp.dp)
            .height(window.heightDp.dp)
            .alpha(alpha)
            .shadow(
                elevation = if (window.isMaximized) 0.dp else if (isActive) (if (palette.isFluent) 24.dp else 16.dp) else 8.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(titleColor)
            .border(
                width = if (window.isMaximized) 0.dp else 1.dp,
                color = outerBorderColor,
                shape = shape
            )
            .pointerInput(window.id) {
                detectTapGestures(onPress = {
                    onFocus()
                    tryAwaitRelease()
                })
            }
    ) {
        // Subtle glossy diagonal Aero glass streak (classic Aero only)
        if (!palette.isClassic && !palette.isBasic && !palette.isFluent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isActive) 0.28f else 0.12f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.12f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // --- Title Bar ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (palette.isFluent) 42.dp else 44.dp)
                    .padding(start = 12.dp, end = 4.dp)
                    .pointerInput(window.id, viewportWidthDp, viewportHeightDp) {
                        detectTapGestures(
                            onDoubleTap = { onMaximizeRestore() },
                            onTap = { onFocus() }
                        )
                    }
                    .pointerInput(window.id, viewportWidthDp, viewportHeightDp) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                onFocus()
                                dragAbsX = window.xDp + with(density) { offset.x.toDp().value }
                                dragAbsY = window.yDp + with(density) { offset.y.toDp().value }
                            },
                            onDragEnd = {
                                val targetSnap = detectSnapZone(dragAbsX, dragAbsY, viewportWidthDp, viewportHeightDp)
                                onSnapPreviewChanged(WindowSnapMode.NONE)
                                if (targetSnap != WindowSnapMode.NONE) {
                                    onSnap(targetSnap)
                                }
                            },
                            onDragCancel = {
                                onSnapPreviewChanged(WindowSnapMode.NONE)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val dxDp = with(density) { dragAmount.x.toDp().value }
                                val dyDp = with(density) { dragAmount.y.toDp().value }
                                dragAbsX += dxDp
                                dragAbsY += dyDp
                                onMove(dxDp, dyDp)
                                onSnapPreviewChanged(
                                    detectSnapZone(dragAbsX, dragAbsY, viewportWidthDp, viewportHeightDp)
                                )
                            }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                AeroAppIcon(appId = window.appId, size = 19.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = window.title,
                    fontFamily = AeroSansFamily,
                    fontWeight = if (palette.isFluent) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 12.5.sp,
                    color = titleTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                val btnBaseBg = if (palette.isFluent) Color.Transparent else Color.White.copy(alpha = 0.14f)

                // Always-on-top Pin button
                WindowControlButton(
                    contentDescription = if (window.alwaysOnTop) "Unpin window" else "Keep always on top",
                    bgColor = if (window.alwaysOnTop) palette.accentHex.copy(alpha = 0.24f) else Color.Transparent,
                    isFluent = palette.isFluent,
                    testTag = "window_pin_${window.id}",
                    onClick = onToggleAlwaysOnTop
                ) {
                    Icon(
                        imageVector = if (window.alwaysOnTop) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = null,
                        tint = if (window.alwaysOnTop) palette.accentHex else titleTextColor,
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Aero Shake shortcut on floating windows
                if (!window.isMaximized) {
                    WindowControlButton(
                        contentDescription = "Minimize other windows",
                        bgColor = Color.Transparent,
                        isFluent = palette.isFluent,
                        testTag = "window_shake_${window.id}",
                        onClick = onAeroShake
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Vibration,
                            contentDescription = null,
                            tint = titleTextColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Snap Layouts button + popup
                Box {
                    WindowControlButton(
                        contentDescription = "Snap layouts",
                        bgColor = if (snapMenuOpen) palette.accentHex.copy(alpha = 0.22f) else Color.Transparent,
                        isFluent = palette.isFluent,
                        testTag = "window_snap_${window.id}",
                        onClick = { snapMenuOpen = true }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GridView,
                            contentDescription = null,
                            tint = titleTextColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = snapMenuOpen,
                        onDismissRequest = { snapMenuOpen = false }
                    ) {
                        SnapLayoutsPicker(
                            palette = palette,
                            onPick = { mode ->
                                snapMenuOpen = false
                                onSnap(mode)
                            }
                        )
                    }
                }

                // Minimize
                WindowControlButton(
                    contentDescription = "Minimize window",
                    bgColor = btnBaseBg,
                    isFluent = palette.isFluent,
                    testTag = "window_min_${window.id}",
                    onClick = onMinimize
                ) {
                    Icon(
                        imageVector = Icons.Filled.Minimize,
                        contentDescription = null,
                        tint = titleTextColor,
                        modifier = Modifier.size(15.dp).offset(y = (-3).dp)
                    )
                }

                // Maximize / Restore
                WindowControlButton(
                    contentDescription = if (window.isMaximized) "Restore window" else "Maximize window",
                    bgColor = btnBaseBg,
                    isFluent = palette.isFluent,
                    testTag = "window_max_${window.id}",
                    onClick = onMaximizeRestore
                ) {
                    Icon(
                        imageVector = if (window.isMaximized) Icons.Filled.FilterNone else Icons.Filled.CropSquare,
                        contentDescription = null,
                        tint = titleTextColor,
                        modifier = Modifier.size(13.dp)
                    )
                }

                // Close Button
                WindowControlButton(
                    contentDescription = "Close window",
                    bgColor = when {
                        palette.isFluent && isActive -> Color(0xFFE81123).copy(alpha = 0.88f)
                        palette.isFluent -> Color.Transparent
                        isActive -> AeroCloseRed.copy(alpha = 0.9f)
                        else -> AeroCloseRed.copy(alpha = 0.55f)
                    },
                    isFluent = palette.isFluent,
                    testTag = "window_close_${window.id}",
                    onClick = onClose
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = null,
                        tint = if (palette.isFluent && !isActive) titleTextColor else Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // --- Window Body Content ---
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = borderThickness, end = borderThickness, bottom = borderThickness)
                    .clip(
                        RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 0.dp,
                            bottomStart = if (palette.isClassic || window.isMaximized) 0.dp else if (palette.isFluent) 11.dp else 3.dp,
                            bottomEnd = if (palette.isClassic || window.isMaximized) 0.dp else if (palette.isFluent) 11.dp else 3.dp
                        )
                    )
                    .background(palette.contentBg)
                    .then(
                        if (!palette.isFluent) {
                            Modifier.border(
                                width = 1.dp,
                                color = if (palette.isClassic) Color(0xFF808080) else Color(0xFF2B4F72).copy(alpha = 0.45f),
                                shape = RoundedCornerShape(if (palette.isClassic || window.isMaximized) 0.dp else 3.dp)
                            )
                        } else Modifier
                    )
            ) {
                content()
            }
        }

        // --- 8-Edge & Corner Resize Handles (floating windows only) ---
        if (!window.isMaximized) {
            val edgeThickness = 8.dp
            val cornerSize = 22.dp

            // Top edge
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = cornerSize)
                    .height(edgeThickness)
                    .pointerInput(window.id) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val dy = with(density) { drag.y.toDp().value }
                            onResizeEdges(0f, dy, 0f, -dy)
                        }
                    }
            )
            // Bottom edge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = cornerSize)
                    .height(edgeThickness)
                    .pointerInput(window.id) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val dh = with(density) { drag.y.toDp().value }
                            onResizeEdges(0f, 0f, 0f, dh)
                        }
                    }
            )
            // Left edge
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .padding(vertical = cornerSize)
                    .width(edgeThickness)
                    .pointerInput(window.id) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val dx = with(density) { drag.x.toDp().value }
                            onResizeEdges(dx, 0f, -dx, 0f)
                        }
                    }
            )
            // Right edge
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = cornerSize)
                    .width(edgeThickness)
                    .pointerInput(window.id) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val dw = with(density) { drag.x.toDp().value }
                            onResizeEdges(0f, 0f, dw, 0f)
                        }
                    }
            )
            // Top-Left corner
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(cornerSize)
                    .pointerInput(window.id) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val dx = with(density) { drag.x.toDp().value }
                            val dy = with(density) { drag.y.toDp().value }
                            onResizeEdges(dx, dy, -dx, -dy)
                        }
                    }
            )
            // Top-Right corner
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(cornerSize)
                    .pointerInput(window.id) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val dw = with(density) { drag.x.toDp().value }
                            val dy = with(density) { drag.y.toDp().value }
                            onResizeEdges(0f, dy, dw, -dy)
                        }
                    }
            )
            // Bottom-Left corner
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(cornerSize)
                    .pointerInput(window.id) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val dx = with(density) { drag.x.toDp().value }
                            val dh = with(density) { drag.y.toDp().value }
                            onResizeEdges(dx, 0f, -dx, dh)
                        }
                    }
            )
            // Bottom-Right corner (visible resize grip)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .minimumInteractiveComponentSize()
                    .size(26.dp)
                    .pointerInput(window.id) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val dw = with(density) { drag.x.toDp().value }
                            val dh = with(density) { drag.y.toDp().value }
                            onResizeEdges(0f, 0f, dw, dh)
                        }
                    },
                contentAlignment = Alignment.BottomEnd
            ) {
                Column(
                    modifier = Modifier.padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Box(Modifier.size(2.5.dp).background(palette.textSecondary.copy(alpha = 0.4f)))
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(Modifier.size(2.5.dp).background(palette.textSecondary.copy(alpha = 0.4f)))
                        Box(Modifier.size(2.5.dp).background(palette.textSecondary.copy(alpha = 0.6f)))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(Modifier.size(2.5.dp).background(palette.textSecondary.copy(alpha = 0.3f)))
                        Box(Modifier.size(2.5.dp).background(palette.textSecondary.copy(alpha = 0.5f)))
                        Box(Modifier.size(2.5.dp).background(palette.textSecondary.copy(alpha = 0.7f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapLayoutsPicker(
    palette: AeroGlassPalette,
    onPick: (WindowSnapMode) -> Unit
) {
    Column(
        modifier = Modifier
            .width(196.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Snap Layouts",
            fontFamily = AeroSansFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
        // Left / Right / Max
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            SnapTile("Left", palette, Modifier.weight(1f)) { onPick(WindowSnapMode.LEFT) }
            SnapTile("Right", palette, Modifier.weight(1f)) { onPick(WindowSnapMode.RIGHT) }
            SnapTile("Max", palette, Modifier.weight(1f)) { onPick(WindowSnapMode.MAXIMIZED) }
        }
        // Top / Bottom halves
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            SnapTile("Top Half", palette, Modifier.weight(1f)) { onPick(WindowSnapMode.TOP_HALF) }
            SnapTile("Bottom Half", palette, Modifier.weight(1f)) { onPick(WindowSnapMode.BOTTOM_HALF) }
        }
        // Quarters
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            SnapTile("TL", palette, Modifier.weight(1f)) { onPick(WindowSnapMode.TOP_LEFT) }
            SnapTile("TR", palette, Modifier.weight(1f)) { onPick(WindowSnapMode.TOP_RIGHT) }
            SnapTile("BL", palette, Modifier.weight(1f)) { onPick(WindowSnapMode.BOTTOM_LEFT) }
            SnapTile("BR", palette, Modifier.weight(1f)) { onPick(WindowSnapMode.BOTTOM_RIGHT) }
        }
    }
}

@Composable
private fun SnapTile(
    label: String,
    palette: AeroGlassPalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(34.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(palette.accentHex.copy(alpha = 0.14f))
            .border(1.dp, palette.accentHex.copy(alpha = 0.45f), RoundedCornerShape(5.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun WindowControlButton(
    contentDescription: String,
    bgColor: Color,
    isFluent: Boolean,
    testTag: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    val radius = if (isFluent) 5.dp else 3.dp
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(34.dp)
            .height(28.dp)
            .padding(horizontal = 1.dp)
            .clip(RoundedCornerShape(radius))
            .background(bgColor)
            .then(
                if (!isFluent && bgColor != Color.Transparent) {
                    Modifier.border(0.5.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(radius))
                } else Modifier
            )
            .clickable(onClickLabel = contentDescription, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        iconContent()
    }
}

private fun detectSnapZone(absX: Float, absY: Float, vw: Float, vh: Float): WindowSnapMode {
    if (vw < 480f) {
        return when {
            absY < 26f -> WindowSnapMode.MAXIMIZED
            absY > vh - 72f -> WindowSnapMode.BOTTOM_HALF
            else -> WindowSnapMode.NONE
        }
    }
    val edge = 28f
    return when {
        absX < edge && absY < edge -> WindowSnapMode.TOP_LEFT
        absX > vw - edge && absY < edge -> WindowSnapMode.TOP_RIGHT
        absX < edge && absY > vh - 60f -> WindowSnapMode.BOTTOM_LEFT
        absX > vw - edge && absY > vh - 60f -> WindowSnapMode.BOTTOM_RIGHT
        absY < edge -> WindowSnapMode.MAXIMIZED
        absY > vh - 60f -> WindowSnapMode.BOTTOM_HALF
        absX < edge -> WindowSnapMode.LEFT
        absX > vw - edge -> WindowSnapMode.RIGHT
        else -> WindowSnapMode.NONE
    }
}

@Composable
fun AeroSnapPreviewOverlay(
    snapMode: WindowSnapMode,
    vw: Float,
    vh: Float
) {
    if (snapMode == WindowSnapMode.NONE) return
    val halfW = vw / 2f
    val halfH = vh / 2f
    val (x, y, w, h) = when (snapMode) {
        WindowSnapMode.MAXIMIZED -> listOf(4f, 4f, vw - 8f, vh - 8f)
        WindowSnapMode.LEFT -> listOf(4f, 4f, halfW - 8f, vh - 8f)
        WindowSnapMode.RIGHT -> listOf(halfW + 4f, 4f, halfW - 8f, vh - 8f)
        WindowSnapMode.TOP_HALF -> listOf(4f, 4f, vw - 8f, halfH - 8f)
        WindowSnapMode.BOTTOM_HALF -> listOf(4f, halfH + 4f, vw - 8f, halfH - 8f)
        WindowSnapMode.TOP_LEFT -> listOf(4f, 4f, halfW - 8f, halfH - 8f)
        WindowSnapMode.TOP_RIGHT -> listOf(halfW + 4f, 4f, halfW - 8f, halfH - 8f)
        WindowSnapMode.BOTTOM_LEFT -> listOf(4f, halfH + 4f, halfW - 8f, halfH - 8f)
        WindowSnapMode.BOTTOM_RIGHT -> listOf(halfW + 4f, halfH + 4f, halfW - 8f, halfH - 8f)
        WindowSnapMode.NONE -> return
    }
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    with(density) { x.dp.toPx() }.roundToInt(),
                    with(density) { y.dp.toPx() }.roundToInt()
                )
            }
            .width(w.dp)
            .height(h.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x3360A5FA))
            .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
    )
}
