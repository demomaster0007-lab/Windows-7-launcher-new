# Changelog

All notable changes to **Aero7 Desktop** are documented here.

## [3.0.0] - Windows 12 Horizon Edition (versionCode 3)

### Fixed — Floating Window Launching (Android 15 / Multi-Window)
- **Removed conflicting launch flags**: Previously combined `Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT` with `WINDOWING_MODE_FREEFORM (5)` and `setLaunchBounds()`, which conflicts in `ActivityTaskManager` and caused OEM shells (such as Realme UI / ColorOS 15) to reject floating requests or fall back to fullscreen.
- **Isolated hidden API fallback**: Moved the `setLaunchWindowingMode(5)` reflection call into its own guarded block so hidden-API restrictions on Android 15–16+ never prevent public `ActivityOptions.setLaunchBounds(bounds)` from applying.
- **Added explicit multi-window manifest metadata**: Declared `android:resizeableActivity="true"`, `density` in `configChanges`, and default `<layout>` freeform dimensions (`960dp × 640dp`).
- **Official Split-Screen & External Display launch**: Added dedicated `SPLIT_SCREEN` launch mode using official Android 12L+ `FLAG_ACTIVITY_LAUNCH_ADJACENT | FLAG_ACTIVITY_MULTIPLE_TASK` plus selectable target display routing via `DisplayManager`.
- **Live Freeform Diagnostics**: Control Panel now reports live `Settings.Global` flags (`enable_freeform_support`, `force_resizable_activities`), hidden API reachability, connected display count, last launch strategy + result note, and OEM-specific hints (honestly noting Realme UI / ColorOS 15 unprivileged launcher limits).

### Fixed — Seamless In-Place APK Updates
- **Root cause**: GitHub Actions previously generated a brand-new random `debug.keystore` on every run when absent, causing `INSTALL_FAILED_UPDATE_INCOMPATIBLE` when updating over an earlier build.
- **Fix**: Updated `.github/workflows/build-apk.yml` to restore a persistent `debug.keystore` from GitHub Secret `DEBUG_KEYSTORE_BASE64`, print the signing certificate **SHA-256** fingerprint in build logs, job summary, and release notes, and emit an explicit warning if an ephemeral key is ever used.
- Preserved `applicationId` (`com.aistudio.aero7desktop.qvxrmp`), `signingConfigs`, and non-destructive Room DB migration (`MIGRATION_1_2`).

### Added — Windows 12 Horizon Design & Multitasking
- **Windows 12 Horizon Themes & Wallpapers**: Added `WIN12_LIGHT` and `WIN12_DARK` Mica/Acrylic themes paired with custom **Horizon Light** and **Horizon Dark** wallpapers (all Windows 11 26H2 and Windows 7 Aero themes remain available).
- **Floating Dock Taskbar**: Optional rounded floating dock taskbar with `Center`, `Left`, and `Right` alignment presets.
- **Task View / Desktop Overview**: New overlay displaying open windows in the current workspace, **Min All / Restore All**, quick close actions, and a 4-workspace switcher strip.
- **File Explorer ZIP Extraction**: Added Zip-Slip-safe **Extract** toolbar action for `.zip` archives alongside existing ZIP creation.
- **App Drawer Split-Screen Action**: Added **Open in Split Screen** to the installed app long-press menu.

## [2.0.0] - Windows 11 26H2 Fluent Upgrade (versionCode 2)

### Added
- **Windows 11 26H2 Fluent Design & Wallpapers**: Added `Fluent Light (26H2)` and `Fluent Dark (26H2)` themes alongside custom **Bloom Light** and **Bloom Dark** wallpapers. Classic Windows 7 Aero, Basic, Classic, Obsidian, and Emerald themes remain available.
- **Centered or Left-Aligned Taskbar**: Added Taskbar alignment toggle, optional Search pill, All Apps drawer button, Quick Settings tray cluster, taskbar long-press context menu, and vertical swipe-up gesture to open the App Drawer.
- **Windows 11 Start Menu**: Floating Acrylic Start Menu with top search bar, 4-column Pinned grid with reorder arrows, expandable All Apps view, Recommended strip, and direct shortcut to the full App Drawer.
- **Bottom-Swipe All Apps Drawer**: Full-screen overlay showing installed Android apps with instant search, alphabetical sorting, `Recent` / `Frequent` usage filters, auto-categorization, pull-down-to-close gesture, and long-press actions (Open Floating, Open Fullscreen, Pin to Desktop, App Info).
- **Android Freeform Windowing Support**: Requests native Android freeform floating bounds via `ActivityOptions` when enabled, paired with an honest device/OEM compatibility notice and a shortcut to Android Developer Options.
- **Upgraded Floating Window Manager**: Fluent rounded corners, crisp light/dark titlebars, 8-edge and corner resize handles, Snap Layouts picker button, and `TOP_HALF` / `BOTTOM_HALF` snap zones.
- **Acrylic Quick Settings & Notification Center**: Unified Quick Settings card with Wi-Fi, Bluetooth, Airplane Mode, Dark/Light Theme toggle, Freeform toggle, window-level Brightness slider (no `WRITE_SETTINGS` permission needed), Media Volume slider, and Battery/Power Plan readout. Combined Notification Center + Calendar flyout on Clock tap.
- **Desktop Modes**: One-tap presets for `Desktop (Win 11)`, `Tablet`, `Touch Friendly`, and `Professional`.
- **New Built-in Apps**:
  - **PDF Viewer** (native Android `PdfRenderer` with page navigation and zoom).
  - **Video Player** (native Android `VideoView` + `MediaController` via SAF picker).
  - **Clock** (World Clock, Stopwatch with laps, Countdown Timer).
  - **Browser** shortcut launching the user's default Android browser.
- **File Explorer Upgrades**: Quick Access `Recent` view, ZIP archive creation (`Zip` toolbar action), and direct routing for PDF and Video files.

### Changed / Data Safety
- Preserved `applicationId` (`com.aistudio.aero7desktop.qvxrmp`) and signing config structure for safe **in-place APK updates**.
- Upgraded Room database to `version = 2` with explicit non-destructive **`MIGRATION_1_2`** adding the `app_usage` table (removed `fallbackToDestructiveMigration`).
- Updated GitHub Actions workflow artifact names and release notes with keystore consistency instructions.

## [1.0.0] - Initial Windows 7 Aero Desktop Release (versionCode 1)
- Original Aero Glass desktop, taskbar, Start Menu, File Explorer, Control Panel, Gadgets, and built-in utilities.
