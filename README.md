# Aero7 Desktop Launcher for Android

A native Kotlin + Jetpack Compose **Windows 12 Horizon, Windows 11 26H2 Fluent & Classic Aero Desktop Environment Launcher** for Android smartphones and tablets. Works 100% offline using local Room persistence with zero required accounts, ads, root access, or ADB setup.

## What's New in v3.0.0 (Build 3 — Windows 12 Horizon Edition)

- **Windows 12 Horizon Design & Wallpapers**: New `Horizon Light` and `Horizon Dark` Mica/Acrylic themes and wallpapers (Windows 11 26H2 Bloom and Windows 7 Aero themes remain available).
- **Floating Dock Taskbar**: Optional rounded floating dock with `Center`, `Left`, or `Right` alignment plus a dedicated **Task View / Desktop Overview** button.
- **Task View / Desktop Overview**: View all open windows in the current workspace, restore or minimize all windows, close apps, and switch across 4 virtual workspaces.
- **Improved Android Multi-Window Launching**: Fixed conflicting `FLAG_ACTIVITY_LAUNCH_ADJACENT` + `WINDOWING_MODE_FREEFORM` launch flags, isolated hidden-API calls so public `ActivityOptions.setLaunchBounds()` always runs, added official **Split-Screen** launch mode, external display targeting via `DisplayManager`, and a **Live Freeform Diagnostics** panel in Control Panel.
- **File Explorer ZIP Extraction**: Extract `.zip` archives directly inside File Explorer (with Zip-Slip path safety) in addition to ZIP creation.

### Honest Note on Android 15 / Realme UI Freeform Windows
Aero7 Desktop uses official Android multi-window APIs without root, ADB, or intrusive Accessibility services. Even with **Developer Options → Enable freeform windows** turned on, some OEM skins (such as **Realme UI / ColorOS 15** on devices like the Realme P3x 5G) restrict unprivileged third-party launchers from forcing arbitrary external apps into floating freeform windows. When an OEM blocks third-party freeform, Aero7 Desktop reports the exact status in **Control Panel → Live Freeform Diagnostics** and supports official **Split-Screen** launch and full floating windows for all built-in desktop apps.

See [CHANGELOG.md](CHANGELOG.md) for the complete version history.

## Safe In-Place Updates (No Uninstall Required)

- `applicationId` stays **`com.aistudio.aero7desktop.qvxrmp`**.
- `versionCode` incremented to `3` (`versionName = "3.0.0"`).
- Room database keeps the explicit, non-destructive **`MIGRATION_1_2`** (existing desktop icons, files, notes, gadgets, profiles, and settings are preserved).
- **Why updates previously asked to uninstall**: GitHub Actions was generating a new temporary `debug.keystore` on every build. Configure **`DEBUG_KEYSTORE_BASE64`** (and/or release keystore secrets below) in GitHub Secrets so every APK uses the exact same signing certificate SHA-256.

## Installing & Setting as Default Launcher

1. Build or download the APK from GitHub Actions Artifacts / Releases.
2. Install over your existing Aero7 Desktop build (signed with the same key) or fresh install.
3. Open **Control Panel → Taskbar → Default Home App** (or Android **Settings → Apps → Default apps → Home app**) and choose **Aero7 Desktop** (optional; also runs as a regular app).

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

Push to `main` or `master` to automatically build and upload `aero7-desktop-v3-debug-apk`. Push a version tag (e.g., `v3.0.0`) to publish a GitHub Release with attached APK files and the exact signing SHA-256 fingerprint.

Configure these GitHub repository secrets (never commit keystores to the repo):
- `DEBUG_KEYSTORE_BASE64` (keeps debug CI APKs updatable in-place without uninstalling)
- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_PASSWORD`
