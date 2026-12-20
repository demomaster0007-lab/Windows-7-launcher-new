package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.desktop.DesktopScreen
import com.example.ui.theme.Aero7Theme
import com.example.viewmodel.DesktopViewModel

class MainActivity : ComponentActivity() {
    private val desktopViewModel: DesktopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by desktopViewModel.settings.collectAsStateWithLifecycle()
            Aero7Theme(darkTheme = settings.themePreset.isDark) {
                DesktopScreen(viewModel = desktopViewModel)
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_META_LEFT, KeyEvent.KEYCODE_META_RIGHT -> {
                    desktopViewModel.toggleStartMenu()
                    return true
                }
                KeyEvent.KEYCODE_TAB -> {
                    if (event.isAltPressed) {
                        desktopViewModel.toggleAltTab()
                        return true
                    }
                }
                KeyEvent.KEYCODE_ESCAPE -> {
                    desktopViewModel.dismissOverlays()
                    return true
                }
                KeyEvent.KEYCODE_F2 -> {
                    val sel = desktopViewModel.selectedIconIds.value.firstOrNull()
                    val icon = sel?.let { id -> desktopViewModel.icons.value.find { it.id == id } }
                    if (icon != null) {
                        desktopViewModel.requestRenameIcon(icon)
                        return true
                    }
                }
                KeyEvent.KEYCODE_FORWARD_DEL -> {
                    if (desktopViewModel.selectedIconIds.value.isNotEmpty() && desktopViewModel.activeWindowId.value == null) {
                        desktopViewModel.deleteSelectedIcons()
                        return true
                    }
                }
                KeyEvent.KEYCODE_A -> {
                    if (event.isCtrlPressed && desktopViewModel.activeWindowId.value == null) {
                        desktopViewModel.selectAllIcons()
                        return true
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
}
