# Aero7 Desktop Launcher for Android

A native Kotlin + Jetpack Compose **Windows 7-style Aero Glass Desktop Environment Launcher** for Android smartphones and tablets. Works 100% offline using local Room persistence with zero required online accounts or root access.

## Features

- **Authentic Windows 7 Desktop**: Harmony Blue, Alpine Meadow, Twilight Aurora, and custom photo picker wallpapers; movable & sortable desktop icons; multi-select; Rename, New Folder, New Shortcut; Recycle Bin with Restore & Empty; right-click / long-press desktop context menus; 4 virtual desktop workspaces.
- **Aero Glass Window Manager**: Real floating multitasking windows with glossy Aero Glass borders, Minimize, Maximize/Restore, Close, Always-on-Top Pin, Aero Shake, Aero Peek, draggable title bar with **Aero Snap** zones (left/right/corners/top maximize), resizable bottom-right grip, Alt+Tab switcher, and session save/restore.
- **Windows 7 Taskbar**: Gleaming 4-pane Start Orb, pinned & running app buttons, grouped thumbnail preview strip, Quick Launch / Hidden Icons tray, real Android Wi-Fi / Volume / Battery status flyouts, live Clock & Calendar popup, far-right Show Desktop / Aero Peek button, and customizable Bottom/Top/Left/Right positions.
- **Two-Pane Start Menu**: Overlapping user avatar, pinned & recently opened apps, expandable All Programs tree (including discovered Android apps), live Search bar, library links, and split Power menu (Shut down, Restart, Sleep, Lock, Switch User).
- **Windows Explorer & System Tools**: Breadcrumb address bar, Back/Forward/Up navigation, view modes (Extra Large / Large / Small / List / Details), sort by Name/Date/Type/Size, Android SAF file import, Computer drive gauge, Control Panel, Personalization Center, JSON Backup/Restore, User Accounts with optional local launcher PIN lock, and interactive Desktop Gadgets.
- **Built-in Apps**: Notepad, WordPad, Sticky Notes, Command Prompt (`dir`, `cd`, `mkdir`, `type`, `systeminfo`, `ipconfig`, `tasklist`, `apps`, `calc`, `notepad`, `color`, `cls`), Standard/Scientific Calculator, Paint (saves PNG to Pictures), Photo Viewer, Snipping Tool, Sound Recorder (`RECORD_AUDIO` runtime permission), Windows Media Player (`MediaPlayer` + SAF audio picker), Task Manager, Network Center, Character Map, Calendar, Clipboard History, Magnifier, Devices & Printers, Games (Minesweeper), Help & Support, and Installed Android Apps Drawer.

## Installing & Setting as Default Launcher

1. Build or download `app-debug.apk` from GitHub Actions Artifacts / Releases.
2. Install the APK on Android 10+ (supports Android 15).
3. Open **Android Settings -> Apps -> Default apps -> Home app** and choose **Aero7 Desktop** (optional; also launches directly as a normal app).

## Hardware Keyboard Shortcuts

| Shortcut | Action |
|---|---|
| `Meta / Win` | Toggle Start Menu |
| `Alt + Tab` | Window Switcher |
| `Escape` | Close Menus & Overlays |
| `F2` | Rename Selected Desktop Icon |
| `Delete` | Move Selected Desktop Icon to Recycle Bin |
| `Ctrl + A` | Select All Desktop Icons |

## GitHub Actions APK Build

Push to `main` or `master` to automatically build and upload `aero7-desktop-debug-apk`. Push a version tag (e.g., `v1.0.0`) to publish a GitHub Release with attached APK files.

To enable signed release APK builds, add these GitHub repository secrets:
- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_PASSWORD`
