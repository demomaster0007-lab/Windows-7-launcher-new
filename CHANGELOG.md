# Changelog

All notable changes to **Aero7 Desktop** are documented here.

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
