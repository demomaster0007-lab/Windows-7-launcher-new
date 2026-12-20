# Aero7 Desktop Launcher for Android

A native Kotlin + Jetpack Compose **Windows 11 26H2 Fluent & Classic Aero Desktop Environment Launcher** for Android smartphones and tablets. Works 100% offline using local Room persistence with zero required accounts, ads, root access, or ADB setup.

## What's New in v2.0.0 (Build 2)

- **Windows 11 26H2 Fluent Design**: New `Fluent Light` and `Fluent Dark` themes with **Bloom Light / Bloom Dark** wallpapers (all classic Windows 7 Aero themes remain available).
- **Modern Acrylic Taskbar**: Centered or left-aligned Start button, optional Search pill, All Apps button, Quick Settings cluster, combined Notification Center + Calendar flyout, Show Desktop sliver, long-press taskbar menu, and swipe-up gesture to launch the App Drawer.
- **Floating Windows 11 Start Menu**: Search bar, 4-column Pinned grid with reorder arrows, Recommended section, and All Apps list.
- **Bottom-Swipe All Apps Drawer**: Swipe up from the taskbar to browse all installed Android apps with instant search, `Recent`/`Frequent` usage tracking, categories, long-press pin to desktop, and optional native **Freeform floating launch**.
- **Android Freeform Caveat**: Freeform window launching uses standard Android `ActivityOptions` APIs without root or hidden services. Support varies by Android version and OEM; some manufacturers restrict third-party apps from floating unless enabled in **Developer Options**.
- **Upgraded Window Manager**: Rounded Fluent corners, 8-edge/corner resize handles, Snap Layouts picker, and Top/Bottom half snapping.
- **New Built-in Apps**: **PDF Viewer** (`PdfRenderer`), **Video Player** (`VideoView`), **Clock** (World Clock, Stopwatch, Timer), **Browser** shortcut, and **ZIP creation** in File Explorer.
- **Desktop Modes & Controls**: Switch between `Desktop (Win 11)`, `Tablet`, `Touch Friendly`, and `Professional` presets. Adjust window-level brightness right from Quick Settings without requesting `WRITE_SETTINGS`.

See [CHANGELOG.md](CHANGELOG.md) for the complete version history.

## Safe In-Place Updates (No Data Loss)

- `applicationId` stays **`com.aistudio.aero7desktop.qvxrmp`**.
- `versionCode` incremented to `2` (`versionName = "2.0.0"`).
- Room database uses an explicit, non-destructive **`MIGRATION_1_2`** (existing desktop icons, files, notes, gadgets, profiles, and settings are preserved).
- When building release APKs, always use the **same signing keystore** so Android installs updates cleanly over the existing app.

## Installing & Setting as Default Launcher

1. Build or download the APK from GitHub Actions Artifacts / Releases.
2. Install over your existing Aero7 Desktop build (or fresh install).
3. Open **Control Panel -> Taskbar -> Default Home App** (or Android **Settings -> Apps -> Default apps -> Home app**) and choose **Aero7 Desktop** (optional; also runs as a regular app).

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

Push to `main` or `master` to automatically build and upload `aero7-desktop-v2-debug-apk`. Push a version tag (e.g., `v2.0.0`) to publish a GitHub Release with attached APK files.

To enable signed release APK builds, configure these GitHub repository secrets (never commit keystores to the repo):
- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_PASSWORD`
