# Testing and verification status

## What was actually run

Automated checks run in GitHub Actions on Ubuntu with JDK 17, Gradle 9.6.0 and Android SDK Platform 37.0 / Build Tools 36.0.0. The full pipeline ran during development; **as of this revision the workflow is narrowed to build only the debug APK on request**, so the table records the last full run and the debug artifact is the current CI output.

| Gate | Command / action | Result |
| --- | --- | --- |
| JVM unit tests | `./gradlew testDebugUnitTest` | **Passed** — 25 tests across `LauncherLayoutTest` (14), `BackupCodecTest` (5), `IconThemeRegistryTest` (4), `AppCategoriesTest` (2) |
| Android Lint | `./gradlew lintDebug` | **Passed** — 0 errors, 39 non-fatal warnings |
| Debug APK | `assembleDebug` | **Built** |
| Instrumented test APK compilation | `assembleDebugAndroidTest` | **Compiled** (tests not executed on a device) |
| Release APK (R8 minified + resource shrunk) | `assembleRelease` | **Built** |
| Release signature | `apksigner verify --verbose --print-certs`, rejects `CN=Android Debug` | **Passed** — signed with a generated release RSA-4096 key (ephemeral unless repository signing secrets are configured) |
| Release publication | GitHub Release `v1.0.0` with `StillwaterHome-1.0.0-release.apk` + `.sha256` | Published on `main` after the build gate passes |

Unit-test coverage includes:

- Seed layout/favorites, add/move across pages, empty-page removal, duplicate prevention.
- Folder creation by drop, add from picker, merge folder/app and folder/folder, capacity limits, rename, reorder, dissolve with spill, move out, one-child folder dissolution.
- Dock add/reorder/remove/limits; missing-app pruning (apps, folder contents/dissolution, dock); widget page shifting and backup replacement semantics.
- JSON round-trip for pages/folders/dock/widgets; backup export/restore, missing-app counting, strict rejection of malformed documents, settings clamping, and caller-state preservation on failed validation.
- Icon theme mappings for all requested apps plus LineageOS/AOSP packages, renamed keyword fallbacks, unmapped user-app fallback, custom-art scheme assignments.
- App Library category mapping for the reference categories and ordering.

## What was NOT run

- **No physical tablet test** was possible in this workspace (no device bridge). The user tests the signed APK manually on the LineageOS 24 / Android 17 tablet.
- **No emulator run** in CI (by request, device testing is manual). `app/src/androidTest/.../LauncherUiTest.java`, `scripts/verify-emulator.sh` and `scripts/ui_tap.py` are provided for optional local emulator testing and were compiled, but not executed. The debug APK now contains the same launcher UI as release (the earlier debug-only demo activities were removed).
- TalkBack, Accessibility Scanner, large-font visual inspection, real drag-and-drop gestures, real widget binding, real icon packs, real system document picker backup/restore, and actual Android 17/LineageOS 24 runtime compatibility are **unverified on hardware**.
- Performance numbers (cold/warm startup, idle PSS, frame timing) are **not measured**; see [PERFORMANCE.md](PERFORMANCE.md).

## Manual test checklist for the target tablet

Install `StillwaterHome-1.0.0-release.apk`, then verify:

1. Press Home: Android offers **Stillwater Home** as a HOME app; choose it as default (Settings → Apps → Default apps → Home app).
2. Pressing Home from any app returns to the launcher; the launcher's own app entry opens it from another launcher.
3. Cold-launch after reboot and confirm the saved layout, dock, folders, wallpapers and settings are restored and the launcher is still the default HOME app.
4. Open App Library: every installed app (including LineageOS/AOSP system apps and user apps) appears under All, categories or search and launches; verify app shortcuts, App info and Uninstall where permitted.
5. Install, update and uninstall a user app while the launcher is running: the new app appears in the library; updated labels/icons refresh; removed apps disappear from Home, folders, dock, recents and widgets.
6. Drag an app icon onto another app icon → folder is created; drag an app onto a folder → added; drag between grid positions/pages via edge hover; drag a folder/dock icon; cancel a drag by dropping outside → layout unchanged.
7. Folder panel: rename, add apps, edit-mode remove/move out, drag reorder, ungroup; reopen after a launcher restart and confirm persistence.
8. Dock: long-press for Remove/Move left/right/App info; long-press empty Home → Add page; settings → Pin or remove apps, Dock size slider, Bottom position slider, Show recent apps; restart and confirm persistence.
9. Rotate landscape ↔ portrait on Home, App Library, folder panel, settings and a widget page; confirm layout adapts and no content is cut off.
10. Switch Appearance Auto/Light/Dark; confirm panels, dock tint, App Library glass and system gesture contrast remain legible.
11. Repeatedly open/close App Library, folders, settings, wallpaper/icon panels, launch and return from apps; no crash or ANR.
12. Low memory: `adb shell am send-trim-memory app.tabletlauncher RUNNING_LOW`, then `MODERATE`/`COMPLETE`; icons/wallpaper reload on return without crash.
13. Add an Android widget: picker appears, binding asks for approval, widget is placed on the current page, options handle resizes/moves/removes it; widget survives reboot and is removed when its app is uninstalled.
14. Icon pack: install an ADW-compatible pack, choose it in Settings → App icons; mapped icons change, unmapped apps use original icons; Reset restores defaults.
15. Backup: export layout, change pages/dock, import the file; valid backup restores with confirmation, corrupted/wrong file is rejected without changing current Home.
16. Privacy/footprint: `adb shell dumpsys package app.tabletlauncher | grep permission` shows only `ACCESS_NETWORK_STATE`; `adb shell dumpsys activity services app.tabletlauncher` shows no running services; there is no INTERNET permission.

Record device facts and performance with:

```bash
bash scripts/device-audit.sh > device-audit.txt
bash scripts/device-performance.sh
```
