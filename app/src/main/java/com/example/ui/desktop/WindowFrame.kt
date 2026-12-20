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
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
        else -> 8.dp
    }
    val shape = RoundedCornerShape(cornerRadius)
    val borderThickness = if (window.isMaximized) 0.dp else if (palette.isClassic) 2.dp else 4.dp
    val titleColor = if (isActive) palette.titleActive else palette.titleInactive
    val titleTextColor = if (palette.isBasic || (palette.isClassic && !isActive)) Color(0xFF111827) else Color.White

    var dragAbsX by remember { mutableFloatStateOf(0f) }
    var dragAbsY by remember { mutableFloatStateOf(0f) }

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
                elevation = if (window.isMaximized) 0.dp else if (isActive) 16.dp else 6.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.45f),
                spotColor = Color.Black.copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(titleColor)
            .border(
                width = if (window.isMaximized) 0.dp else 1.dp,
                color = if (isActive) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.35f),
                shape = shape
            )
            .pointerInput(window.id) {
                detectTapGestures(onPress = {
                    onFocus()
                    tryAwaitRelease()
                })
            }
    ) {
        // Subtle glossy diagonal Aero glass streak on title/border
        if (!palette.isClassic && !palette.isBasic) {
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
                    .height(44.dp)
                    .padding(start = 10.dp, end = 4.dp)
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
                AeroAppIcon(appId = window.appId, size = 20.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = window.title,
                    fontFamily = AeroSansFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = titleTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // Always-on-top Pin button (48dp touch area via minimumInteractiveComponentSize)
                WindowControlButton(
                    contentDescription = if (window.alwaysOnTop) "Unpin window" else "Keep always on top",
                    tint = titleTextColor,
                    bgColor = if (window.alwaysOnTop) Color.White.copy(alpha = 0.28f) else Color.Transparent,
                    testTag = "window_pin_${window.id}",
                    onClick = onToggleAlwaysOnTop
                ) {
                    Icon(
                        imageVector = if (window.alwaysOnTop) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = null,
                        tint = titleTextColor,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Aero Shake shortcut on wide/floating windows
                if (!window.isMaximized) {
                    WindowControlButton(
                        contentDescription = "Aero Shake minimize others",
                        tint = titleTextColor,
                        bgColor = Color.Transparent,
                        testTag = "window_shake_${window.id}",
                        onClick = onAeroShake
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Vibration,
                            contentDescription = null,
                            tint = titleTextColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Minimize
                WindowControlButton(
                    contentDescription = "Minimize window",
                    tint = titleTextColor,
                    bgColor = Color.White.copy(alpha = 0.14f),
                    testTag = "window_min_${window.id}",
                    onClick = onMinimize
                ) {
                    Icon(
                        imageVector = Icons.Filled.Minimize,
                        contentDescription = null,
                        tint = titleTextColor,
                        modifier = Modifier.size(16.dp).offset(y = (-3).dp)
                    )
                }

                // Maximize / Restore
                WindowControlButton(
                    contentDescription = if (window.isMaximized) "Restore window" else "Maximize window",
                    tint = titleTextColor,
                    bgColor = Color.White.copy(alpha = 0.14f),
                    testTag = "window_max_${window.id}",
                    onClick = onMaximizeRestore
                ) {
                    Icon(
                        imageVector = if (window.isMaximized) Icons.Filled.FilterNone else Icons.Filled.CropSquare,
                        contentDescription = null,
                        tint = titleTextColor,
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Iconic Windows 7 Red Close Button
                WindowControlButton(
                    contentDescription = "Close window",
                    tint = Color.White,
                    bgColor = if (isActive) AeroCloseRed.copy(alpha = 0.9f) else AeroCloseRed.copy(alpha = 0.55f),
                    testTag = "window_close_${window.id}",
                    onClick = onClose
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // --- Window Body Content ---
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = borderThickness, end = borderThickness, bottom = borderThickness)
                    .clip(RoundedCornerShape(if (palette.isClassic || window.isMaximized) 0.dp else 3.dp))
                    .background(palette.contentBg)
                    .border(
                        width = 1.dp,
                        color = if (palette.isClassic) Color(0xFF808080) else Color(0xFF2B4F72).copy(alpha = 0.45f),
                        shape = RoundedCornerShape(if (palette.isClassic || window.isMaximized) 0.dp else 3.dp)
                    )
            ) {
                content()

                // Resize corner grip (when floating)
                if (!window.isMaximized) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .minimumInteractiveComponentSize()
                            .size(26.dp)
                            .pointerInput(window.id) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val dw = with(density) { dragAmount.x.toDp().value }
                                    val dh = with(density) { dragAmount.y.toDp().value }
                                    onResize(dw, dh)
                                }
                            },
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Column(
                            modifier = Modifier.padding(3.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Box(Modifier.size(3.dp).background(palette.textSecondary.copy(alpha = 0.45f)))
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Box(Modifier.size(3.dp).background(palette.textSecondary.copy(alpha = 0.45f)))
                                Box(Modifier.size(3.dp).background(palette.textSecondary.copy(alpha = 0.65f)))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Box(Modifier.size(3.dp).background(palette.textSecondary.copy(alpha = 0.35f)))
                                Box(Modifier.size(3.dp).background(palette.textSecondary.copy(alpha = 0.55f)))
                                Box(Modifier.size(3.dp).background(palette.textSecondary.copy(alpha = 0.75f)))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WindowControlButton(
    contentDescription: String,
    tint: Color,
    bgColor: Color,
    testTag: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(34.dp)
            .height(28.dp)
            .padding(horizontal = 1.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(bgColor)
            .border(0.5.dp, Color.White.copy(alpha = if (bgColor == Color.Transparent) 0f else 0.3f), RoundedCornerShape(3.dp))
            .clickable(onClickLabel = contentDescription, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        iconContent()
    }
}

private fun detectSnapZone(absX: Float, absY: Float, vw: Float, vh: Float): WindowSnapMode {
    if (vw < 480f) {
        return if (absY < 26f) WindowSnapMode.MAXIMIZED else WindowSnapMode.NONE
    }
    val edge = 28f
    return when {
        absX < edge && absY < edge -> WindowSnapMode.TOP_LEFT
        absX > vw - edge && absY < edge -> WindowSnapMode.TOP_RIGHT
        absX < edge && absY > vh - 60f -> WindowSnapMode.BOTTOM_LEFT
        absX > vw - edge && absY > vh - 60f -> WindowSnapMode.BOTTOM_RIGHT
        absY < edge -> WindowSnapMode.MAXIMIZED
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
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x337DD3FC))
            .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
    )
}
