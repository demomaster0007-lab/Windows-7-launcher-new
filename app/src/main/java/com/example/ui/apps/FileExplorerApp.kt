package com.example.ui.apps

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AeroGlassPalette
import com.example.data.DesktopAppId
import com.example.data.DesktopIconItem
import com.example.data.DeviceTelemetry
import com.example.data.ExplorerSortBy
import com.example.data.ExplorerViewMode
import com.example.data.FileClipboard
import com.example.data.SystemIntegration
import com.example.data.VirtualFileItem
import com.example.ui.desktop.FolderGlyphIcon
import com.example.ui.theme.AeroSansFamily

@Composable
fun FileExplorerApp(
    initialPath: String,
    isRecycleBinMode: Boolean,
    files: List<VirtualFileItem>,
    recycledIcons: List<DesktopIconItem>,
    clipboard: FileClipboard,
    telemetry: DeviceTelemetry,
    palette: AeroGlassPalette,
    onCreateFolder: (String, String) -> Unit,
    onRenameFile: (String, String) -> Unit,
    onDeleteFile: (String) -> Unit,
    onRestoreFile: (String) -> Unit,
    onRestoreIcon: (String) -> Unit,
    onEmptyRecycleBin: () -> Unit,
    onCopyCut: (List<String>, Boolean) -> Unit,
    onPaste: (String) -> Unit,
    onImportExternalFile: (Uri, String, String, String) -> Unit,
    onOpenInApp: (DesktopAppId, String, String?) -> Unit,
    onCreateZip: (List<String>, String) -> Unit = { _, _ -> },
    onExtractZip: (VirtualFileItem) -> Unit = {}
) {
    val context = LocalContext.current
    var currentPath by remember(initialPath, isRecycleBinMode) {
        mutableStateOf(if (isRecycleBinMode) "Recycle Bin" else initialPath)
    }
    val backStack = remember { mutableStateListOf<String>() }
    val forwardStack = remember { mutableStateListOf<String>() }
    var searchQuery by remember { mutableStateOf("") }
    var viewMode by remember { mutableStateOf(ExplorerViewMode.LARGE) }
    var sortBy by remember { mutableStateOf(ExplorerSortBy.NAME) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("New folder") }
    var renameTarget by remember { mutableStateOf<VirtualFileItem?>(null) }
    var renameText by remember { mutableStateOf("") }
    var propertiesTarget by remember { mutableStateOf<VirtualFileItem?>(null) }
    var viewMenuOpen by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            var displayName = "Imported File"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) displayName = cursor.getString(idx) ?: displayName
                }
            }
            val mime = context.contentResolver.getType(uri) ?: "*/*"
            val targetFolder = if (currentPath.startsWith("C:\\")) currentPath else "C:\\Users\\Aero\\Documents"
            onImportExternalFile(uri, displayName, mime, targetFolder)
        }
    }

    fun navigateTo(path: String) {
        if (path != currentPath) {
            backStack.add(currentPath)
            forwardStack.clear()
            currentPath = path
            selectedIds = emptySet()
            searchQuery = ""
        }
    }

    val displayedFiles = remember(files, currentPath, searchQuery, sortBy) {
        val base = when (currentPath) {
            "Recycle Bin" -> files.filter { it.inRecycleBin }
            "Recent" -> files.filter { !it.inRecycleBin && !it.isDirectory }.sortedByDescending { it.modifiedAt }.take(25)
            "Computer" -> emptyList()
            else -> {
                if (searchQuery.isNotBlank()) {
                    files.filter { !it.inRecycleBin && it.name.contains(searchQuery, ignoreCase = true) }
                } else {
                    files.filter { !it.inRecycleBin && it.parentPath.equals(currentPath, ignoreCase = true) }
                }
            }
        }
        when (sortBy) {
            ExplorerSortBy.NAME -> base.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
            ExplorerSortBy.DATE -> base.sortedWith(compareBy({ !it.isDirectory }, { -it.modifiedAt }))
            ExplorerSortBy.TYPE -> base.sortedWith(compareBy({ !it.isDirectory }, { it.mimeType }))
            ExplorerSortBy.SIZE -> base.sortedWith(compareBy({ !it.isDirectory }, { -it.sizeBytes }))
        }
    }

    val dividerColor = if (palette.isDark) Color(0xFF334155) else Color(0xFFD0DBE6)
    val toolbarBg = if (palette.isDark) Color(0xFF1E293B) else Color(0xFFEBF3FC)

    Column(modifier = Modifier.fillMaxSize().background(palette.contentBg)) {
        // --- Address & Navigation Bar ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(toolbarBg)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExplorerSmallButton(
                enabled = backStack.isNotEmpty(),
                contentDescription = "Back",
                onClick = {
                    val prev = backStack.removeAt(backStack.lastIndex)
                    forwardStack.add(currentPath)
                    currentPath = prev
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(16.dp), tint = if (backStack.isNotEmpty()) palette.accentHex else palette.textSecondary.copy(alpha = 0.4f))
            }
            ExplorerSmallButton(
                enabled = forwardStack.isNotEmpty(),
                contentDescription = "Forward",
                onClick = {
                    val next = forwardStack.removeAt(forwardStack.lastIndex)
                    backStack.add(currentPath)
                    currentPath = next
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp), tint = if (forwardStack.isNotEmpty()) palette.accentHex else palette.textSecondary.copy(alpha = 0.4f))
            }
            ExplorerSmallButton(
                enabled = currentPath.contains("\\"),
                contentDescription = "Up one level",
                onClick = {
                    val parent = currentPath.substringBeforeLast("\\", "Computer")
                    navigateTo(if (parent.length < 3) "Computer" else parent)
                }
            ) {
                Icon(Icons.Filled.ArrowUpward, null, modifier = Modifier.size(15.dp), tint = palette.textPrimary)
            }

            // Breadcrumb Address Bar
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (palette.isDark) Color(0xFF0F172A) else Color.White)
                    .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(3.dp))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Folder, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = currentPath.replace("\\", " ▸ "),
                    fontFamily = AeroSansFamily,
                    fontSize = 11.sp,
                    color = palette.textPrimary,
                    maxLines = 1
                )
            }

            // Search box
            Row(
                modifier = Modifier
                    .width(96.dp)
                    .height(30.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (palette.isDark) Color(0xFF0F172A) else Color.White)
                    .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(3.dp))
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text("Search", fontSize = 10.sp, color = palette.textSecondary)
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 11.sp, color = palette.textPrimary),
                        cursorBrush = SolidColor(palette.accentHex),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Icon(Icons.Filled.Search, null, tint = palette.textSecondary, modifier = Modifier.size(13.dp))
            }
        }

        // --- Command Toolbar ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (palette.isDark) Color(0xFF172030) else Color(0xFFF4F8FD))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentPath == "Recycle Bin") {
                ToolbarChip("Empty Recycle Bin", Icons.Filled.Delete, palette) { onEmptyRecycleBin() }
                if (selectedIds.isNotEmpty()) {
                    ToolbarChip("Restore", Icons.Filled.Restore, palette) {
                        selectedIds.forEach { onRestoreFile(it) }
                        selectedIds = emptySet()
                    }
                }
            } else {
                ToolbarChip("New folder", Icons.Filled.CreateNewFolder, palette) {
                    newFolderName = "New folder"
                    showNewFolderDialog = true
                }
                ToolbarChip("Import (SAF)", Icons.Filled.UploadFile, palette) {
                    filePicker.launch(arrayOf("*/*"))
                }
                if (selectedIds.isNotEmpty()) {
                    ToolbarChip("Copy", Icons.Filled.ContentCopy, palette) { onCopyCut(selectedIds.toList(), false) }
                    ToolbarChip("Cut", Icons.Filled.ContentCut, palette) { onCopyCut(selectedIds.toList(), true) }
                    ToolbarChip("Zip", Icons.Filled.FolderZip, palette) {
                        val firstName = displayedFiles.find { it.id in selectedIds }?.name?.substringBeforeLast('.') ?: "archive"
                        onCreateZip(selectedIds.toList(), "$firstName.zip")
                        selectedIds = emptySet()
                    }
                    ToolbarChip("Delete", Icons.Filled.Delete, palette) {
                        selectedIds.forEach { onDeleteFile(it) }
                        selectedIds = emptySet()
                    }
                    if (selectedIds.size == 1) {
                        val single = displayedFiles.find { it.id == selectedIds.first() }
                        if (single != null) {
                            if (single.mimeType == "application/zip" || single.name.endsWith(".zip", ignoreCase = true)) {
                                ToolbarChip("Extract", Icons.Filled.Unarchive, palette) {
                                    onExtractZip(single)
                                    selectedIds = emptySet()
                                }
                            }
                            ToolbarChip("Rename", Icons.Filled.DriveFileRenameOutline, palette) {
                                renameTarget = single
                                renameText = single.name
                            }
                            ToolbarChip("Properties", Icons.Filled.Info, palette) {
                                propertiesTarget = single
                            }
                            ToolbarChip("Share", Icons.Filled.Share, palette) {
                                SystemIntegration.shareText(context, single.name, single.content.ifBlank { single.name })
                            }
                        }
                    }
                }
                if (clipboard.fileIds.isNotEmpty() && currentPath.startsWith("C:\\")) {
                    ToolbarChip("Paste (${clipboard.fileIds.size})", Icons.Filled.ContentPaste, palette) {
                        onPaste(currentPath)
                    }
                }
            }

            Box {
                ToolbarChip("View: ${viewMode.label.split(" ").first()}", Icons.Filled.ViewList, palette) {
                    viewMenuOpen = true
                }
                DropdownMenu(expanded = viewMenuOpen, onDismissRequest = { viewMenuOpen = false }) {
                    ExplorerViewMode.entries.forEach { vm ->
                        DropdownMenuItem(
                            text = { Text(vm.label, fontSize = 12.sp) },
                            onClick = { viewMode = vm; viewMenuOpen = false }
                        )
                    }
                    HorizontalDivider()
                    ExplorerSortBy.entries.forEach { sb ->
                        DropdownMenuItem(
                            text = { Text("Sort by ${sb.label}", fontSize = 12.sp) },
                            onClick = { sortBy = sb; viewMenuOpen = false }
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = dividerColor)

        // --- Body: Sidebar + Main View ---
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Left Navigation Pane
            LazyColumn(
                modifier = Modifier
                    .width(114.dp)
                    .fillMaxHeight()
                    .background(palette.sidebarBg)
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                item { NavHeader("Quick Access", palette) }
                item { NavLink("Recent", Icons.Filled.History, currentPath == "Recent", palette) { navigateTo("Recent") } }
                item { Spacer(Modifier.height(4.dp)); NavHeader("Libraries", palette) }
                item { NavLink("Documents", Icons.Filled.Description, currentPath.endsWith("Documents"), palette) { navigateTo("C:\\Users\\Aero\\Documents") } }
                item { NavLink("Pictures", Icons.Filled.Image, currentPath.endsWith("Pictures"), palette) { navigateTo("C:\\Users\\Aero\\Pictures") } }
                item { NavLink("Music", Icons.Filled.MusicNote, currentPath.endsWith("Music"), palette) { navigateTo("C:\\Users\\Aero\\Music") } }
                item { NavLink("Videos", Icons.Filled.VideoFile, currentPath.endsWith("Videos"), palette) { navigateTo("C:\\Users\\Aero\\Videos") } }
                item { NavLink("Downloads", Icons.Filled.Download, currentPath.endsWith("Downloads"), palette) { navigateTo("C:\\Users\\Aero\\Downloads") } }
                item { Spacer(Modifier.height(6.dp)); NavHeader("This PC", palette) }
                item { NavLink("Drives", Icons.Filled.Computer, currentPath == "Computer", palette) { navigateTo("Computer") } }
                item { NavLink("Desktop", Icons.Filled.Folder, currentPath.endsWith("Desktop"), palette) { navigateTo("C:\\Users\\Aero\\Desktop") } }
                item { NavLink("Recycle Bin", Icons.Filled.Delete, currentPath == "Recycle Bin", palette) { navigateTo("Recycle Bin") } }
            }
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(dividerColor))

            // Main File View Area
            Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(8.dp)) {
                when {
                    currentPath == "Computer" -> {
                        val usedGb = (telemetry.totalStorageGb - telemetry.freeStorageGb).coerceAtLeast(0.1f)
                        val pct = (usedGb / telemetry.totalStorageGb.coerceAtLeast(1f)).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Hard Disk Drives (1)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = palette.accentHex)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(palette.sidebarBg)
                                    .border(1.dp, dividerColor, RoundedCornerShape(6.dp))
                                    .clickable { navigateTo("C:\\Users\\Aero\\Documents") }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Storage, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(34.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Local Disk (C:) · Internal Storage", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                    Spacer(Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        color = if (pct > 0.85f) Color(0xFFEF4444) else Color(0xFF0284C7),
                                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(3.dp))
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${String.format("%.1f", telemetry.freeStorageGb)} GB free of ${String.format("%.1f", telemetry.totalStorageGb)} GB",
                                        fontSize = 11.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Text("Devices & Libraries", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = palette.accentHex)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DriveQuickTile("Documents", palette) { navigateTo("C:\\Users\\Aero\\Documents") }
                                DriveQuickTile("Pictures", palette) { navigateTo("C:\\Users\\Aero\\Pictures") }
                                DriveQuickTile("Downloads", palette) { navigateTo("C:\\Users\\Aero\\Downloads") }
                            }
                        }
                    }

                    currentPath == "Recycle Bin" && displayedFiles.isEmpty() && recycledIcons.isEmpty() -> {
                        Text(
                            text = "This folder is empty.",
                            fontSize = 13.sp,
                            color = palette.textSecondary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    currentPath == "Recycle Bin" -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(recycledIcons) { icon ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(palette.sidebarBg)
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Shortcut: ${icon.name}", fontSize = 12.sp, color = palette.textPrimary, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { onRestoreIcon(icon.id) }) { Text("Restore", fontSize = 11.sp) }
                                }
                            }
                            items(displayedFiles) { file ->
                                ExplorerFileRow(file, file.id in selectedIds, palette, onClick = {
                                    selectedIds = if (file.id in selectedIds) selectedIds - file.id else selectedIds + file.id
                                }, onOpen = { onRestoreFile(file.id) })
                            }
                        }
                    }

                    displayedFiles.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.Folder, null, tint = palette.textSecondary.copy(alpha = 0.5f), modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("This folder is empty.", fontSize = 12.sp, color = palette.textSecondary)
                            TextButton(onClick = { filePicker.launch(arrayOf("*/*")) }) {
                                Text("Import real file from device", fontSize = 11.sp)
                            }
                        }
                    }

                    viewMode == ExplorerViewMode.LIST || viewMode == ExplorerViewMode.DETAILS -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            items(displayedFiles) { file ->
                                ExplorerFileRow(
                                    file = file,
                                    selected = file.id in selectedIds,
                                    palette = palette,
                                    showDetails = viewMode == ExplorerViewMode.DETAILS,
                                    onClick = {
                                        selectedIds = if (file.id in selectedIds) selectedIds - file.id else setOf(file.id)
                                    },
                                    onOpen = { openFile(file, context, ::navigateTo, onOpenInApp) }
                                )
                            }
                        }
                    }

                    else -> {
                        val iconSize = when (viewMode) {
                            ExplorerViewMode.EXTRA_LARGE -> 64.dp
                            ExplorerViewMode.LARGE -> 48.dp
                            else -> 32.dp
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = if (viewMode == ExplorerViewMode.SMALL) 72.dp else 88.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(displayedFiles) { file ->
                                val isSel = file.id in selectedIds
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isSel) Color(0x443399FF) else Color.Transparent)
                                        .border(
                                            if (isSel) 1.dp else 0.dp,
                                            if (isSel) Color(0xAA3399FF) else Color.Transparent,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .clickable {
                                            if (isSel) openFile(file, context, ::navigateTo, onOpenInApp)
                                            else selectedIds = setOf(file.id)
                                        }
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    FileThumbnail(file, iconSize)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = file.name,
                                        fontSize = 11.sp,
                                        color = palette.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Status Bar ---
        HorizontalDivider(color = dividerColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(toolbarBg)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${displayedFiles.size} item(s)" + if (selectedIds.isNotEmpty()) " · ${selectedIds.size} selected" else "",
                fontSize = 11.sp,
                color = palette.textSecondary
            )
            Text(
                text = "Tap twice to open",
                fontSize = 10.sp,
                color = palette.textSecondary
            )
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("New Folder") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("Folder name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onCreateFolder(if (currentPath.startsWith("C:\\")) currentPath else "C:\\Users\\Aero\\Documents", newFolderName)
                    showNewFolderDialog = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") } }
        )
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename") },
            text = { OutlinedTextField(value = renameText, onValueChange = { renameText = it }, singleLine = true) },
            confirmButton = {
                Button(onClick = { onRenameFile(target.id, renameText); renameTarget = null }) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } }
        )
    }

    propertiesTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { propertiesTarget = null },
            title = { Text("${target.name} Properties") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Type: ${if (target.isDirectory) "File folder" else target.mimeType}", fontSize = 12.sp)
                    Text("Location: ${target.parentPath}", fontSize = 12.sp)
                    Text("Size: ${SystemIntegration.formatBytes(target.sizeBytes)}", fontSize = 12.sp)
                    Text("Modified: ${SystemIntegration.formatDate(target.modifiedAt)}", fontSize = 12.sp)
                }
            },
            confirmButton = { Button(onClick = { propertiesTarget = null }) { Text("OK") } }
        )
    }
}

private fun openFile(
    file: VirtualFileItem,
    context: android.content.Context,
    navigateTo: (String) -> Unit,
    onOpenInApp: (DesktopAppId, String, String?) -> Unit
) {
    val lower = file.name.lowercase()
    when {
        file.isDirectory -> navigateTo("${file.parentPath}\\${file.name}")
        file.mimeType == "application/pdf" || lower.endsWith(".pdf") -> onOpenInApp(DesktopAppId.PDF_VIEWER, "${file.name} - PDF Viewer", file.id)
        file.mimeType.startsWith("video/") || lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") -> onOpenInApp(DesktopAppId.VIDEO_PLAYER, "${file.name} - Video Player", file.id)
        file.mimeType.startsWith("text/") -> onOpenInApp(DesktopAppId.NOTEPAD, "${file.name} - Notepad", file.id)
        file.mimeType.startsWith("image/") -> onOpenInApp(DesktopAppId.PHOTO_VIEWER, "${file.name} - Photo Viewer", file.id)
        file.mimeType.startsWith("audio/") -> onOpenInApp(DesktopAppId.MEDIA_PLAYER, "Media Player", file.id)
        file.mimeType == "application/zip" || lower.endsWith(".zip") -> onOpenInApp(DesktopAppId.NOTEPAD, "${file.name} (Archive)", file.id)
        file.externalUri != null -> SystemIntegration.openExternalUri(context, file.externalUri, file.mimeType)
        else -> onOpenInApp(DesktopAppId.NOTEPAD, file.name, file.id)
    }
}

@Composable
private fun FileThumbnail(file: VirtualFileItem, size: androidx.compose.ui.unit.Dp) {
    val lower = file.name.lowercase()
    when {
        file.isDirectory -> FolderGlyphIcon(size = size)
        file.drawableName == "img_win12_horizon_light" -> Image(painterResource(R.drawable.img_win12_horizon_light), null, contentScale = ContentScale.Crop, modifier = Modifier.size(size).clip(RoundedCornerShape(4.dp)))
        file.drawableName == "img_win12_horizon_dark" -> Image(painterResource(R.drawable.img_win12_horizon_dark), null, contentScale = ContentScale.Crop, modifier = Modifier.size(size).clip(RoundedCornerShape(4.dp)))
        file.drawableName == "img_win11_bloom_light" -> Image(painterResource(R.drawable.img_win11_bloom_light), null, contentScale = ContentScale.Crop, modifier = Modifier.size(size).clip(RoundedCornerShape(4.dp)))
        file.drawableName == "img_win11_bloom_dark" -> Image(painterResource(R.drawable.img_win11_bloom_dark), null, contentScale = ContentScale.Crop, modifier = Modifier.size(size).clip(RoundedCornerShape(4.dp)))
        file.drawableName == "img_wallpaper_aurora" -> Image(painterResource(R.drawable.img_wallpaper_aurora), null, contentScale = ContentScale.Crop, modifier = Modifier.size(size).clip(RoundedCornerShape(4.dp)))
        file.drawableName == "img_wallpaper_meadow" -> Image(painterResource(R.drawable.img_wallpaper_meadow), null, contentScale = ContentScale.Crop, modifier = Modifier.size(size).clip(RoundedCornerShape(4.dp)))
        file.drawableName == "img_wallpaper_twilight" -> Image(painterResource(R.drawable.img_wallpaper_twilight), null, contentScale = ContentScale.Crop, modifier = Modifier.size(size).clip(RoundedCornerShape(4.dp)))
        file.mimeType == "application/zip" || lower.endsWith(".zip") -> Icon(Icons.Filled.FolderZip, null, tint = Color(0xFFD97706), modifier = Modifier.size(size))
        file.mimeType == "application/pdf" || lower.endsWith(".pdf") -> Icon(Icons.Filled.PictureAsPdf, null, tint = Color(0xFFDC2626), modifier = Modifier.size(size))
        file.mimeType.startsWith("image/") -> Icon(Icons.Filled.Image, null, tint = Color(0xFF0284C7), modifier = Modifier.size(size))
        file.mimeType.startsWith("audio/") -> Icon(Icons.Filled.MusicNote, null, tint = Color(0xFFEA580C), modifier = Modifier.size(size))
        file.mimeType.startsWith("video/") -> Icon(Icons.Filled.VideoFile, null, tint = Color(0xFF7C3AED), modifier = Modifier.size(size))
        else -> Icon(Icons.Filled.Description, null, tint = Color(0xFF2563EB), modifier = Modifier.size(size))
    }
}

@Composable
private fun ExplorerFileRow(
    file: VirtualFileItem,
    selected: Boolean,
    palette: AeroGlassPalette,
    showDetails: Boolean = true,
    onClick: () -> Unit,
    onOpen: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(if (selected) Color(0x3D3399FF) else Color.Transparent)
            .clickable { if (selected) onOpen() else onClick() }
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FileThumbnail(file, 24.dp)
        Spacer(Modifier.width(8.dp))
        Text(file.name, fontSize = 12.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (showDetails) {
            Text(
                text = if (file.isDirectory) "Folder" else SystemIntegration.formatBytes(file.sizeBytes),
                fontSize = 10.sp,
                color = palette.textSecondary,
                modifier = Modifier.width(64.dp),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun NavHeader(text: String, palette: AeroGlassPalette) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = palette.accentHex,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp)
    )
}

@Composable
private fun NavLink(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    palette: AeroGlassPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(if (active) Color(0x443399FF) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (active) palette.accentHex else Color(0xFFD97706), modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 11.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DriveQuickTile(label: String, palette: AeroGlassPalette, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(palette.sidebarBg)
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        FolderGlyphIcon(size = 32.dp)
        Text(label, fontSize = 11.sp, color = palette.textPrimary)
    }
}

@Composable
private fun ToolbarChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    palette: AeroGlassPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = palette.accentHex, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, color = palette.textPrimary, maxLines = 1)
    }
}

@Composable
private fun ExplorerSmallButton(
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(enabled = enabled, onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
