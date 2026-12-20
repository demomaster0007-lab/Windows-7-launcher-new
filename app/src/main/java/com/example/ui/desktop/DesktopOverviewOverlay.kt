package com.example.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AeroGlassPalette
import com.example.data.DesktopWindow
import com.example.ui.theme.AeroSansFamily

/**
 * Windows 12 Task View / Desktop Overview showing open windows across the current workspace
 * plus quick switching between all 4 virtual desktops.
 */
@Composable
fun DesktopOverviewOverlay(
    windows: List<DesktopWindow>,
    currentWorkspace: Int,
    activeWindowId: String?,
    palette: AeroGlassPalette,
    onSwitchWorkspace: (Int) -> Unit,
    onFocusWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit,
    onMinimizeAll: () -> Unit,
    onRestoreAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val wsWindows = windows.filter { it.workspace == currentWorkspace }
    val surfaceBg = Color(0xCC0D121D)
    val cardBg = if (palette.isDark) Color(0xE01B2130) else Color(0xEBFFFFFF)
    val textMain = if (palette.isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val textSub = if (palette.isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .clickable(onClick = onDismiss)
            .padding(18.dp)
            .testTag("desktop_overview_overlay")
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Desktop Overview",
                    fontFamily = AeroSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Text(
                    text = "Desktop ${currentWorkspace + 1} · ${wsWindows.size} open window(s)",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onMinimizeAll) {
                    Icon(Icons.Filled.Minimize, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Min All", fontSize = 11.sp, color = Color.White)
                }
                Button(onClick = onRestoreAll) {
                    Icon(Icons.Filled.OpenInFull, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Restore All", fontSize = 11.sp)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close overview", tint = Color.White)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Open windows grid
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (wsWindows.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.DesktopWindows, null, tint = Color.White.copy(alpha = 0.45f), modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("No windows open on Desktop ${currentWorkspace + 1}", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(wsWindows, key = { it.id }) { win ->
                        val isActive = win.id == activeWindowId && !win.isMinimized
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(cardBg)
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) palette.accentHex else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    onFocusWindow(win.id)
                                    onDismiss()
                                }
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AeroAppIcon(win.appId, size = 20.dp)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = win.title,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textMain,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onCloseWindow(win.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Close ${win.title}", tint = textSub, modifier = Modifier.size(14.dp))
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.accentHex.copy(alpha = if (win.isMinimized) 0.08f else 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AeroAppIcon(win.appId, size = 34.dp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = when {
                                            win.isMinimized -> "Minimized"
                                            win.isMaximized -> "Maximized"
                                            else -> "Floating"
                                        },
                                        fontSize = 9.5.sp,
                                        color = textSub
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Virtual Desktops Strip
        Text(
            text = "Virtual Desktops",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items((0..3).toList()) { idx ->
                val count = windows.count { it.workspace == idx }
                val selected = idx == currentWorkspace
                Column(
                    modifier = Modifier
                        .width(126.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) palette.accentHex.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.10f))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) palette.accentHex else Color.White.copy(alpha = 0.24f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSwitchWorkspace(idx) }
                        .padding(10.dp)
                        .testTag("overview_workspace_$idx")
                ) {
                    Text(
                        text = "Desktop ${idx + 1}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = if (count == 0) "Empty" else "$count window(s)",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}
