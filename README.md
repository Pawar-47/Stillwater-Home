# Stillwater Home

An original, offline, ultra-lightweight **Android HOME launcher for tablets**, designed to make an inexpensive 3 GB RAM tablet running LineageOS 24 / Android 17 feel like a premium iPadOS/macOS-inspired device. It is a real native launcher, not a mockup: installed apps are discovered and launched through Android's `LauncherApps` APIs, layouts are persistent, package changes are observed, folders/dock/widgets/icon packs/backups are functional.

- **No runtime dependencies** — Java 17, native Android Views and platform APIs only.
- **No internet permission** — no network calls, analytics, ads, Firebase, crash reporting or background services.
- **Only one normal permission**: `ACCESS_NETWORK_STATE`, used to draw the Wi-Fi/mobile status glyph.
- **Release-signed APK** published on the [Releases page](https://github.com/Pawar-47/Tablet-Launcher/releases) once the CI build, unit tests, lint and signature verification pass. Device testing is manual on the target LineageOS 24 / Android 17 tablet.

## Design

Two interface references drove the visual direction:

1. **Home with widgets:** a scenic pastel alpine-lake wallpaper, understated status line (time/date left, Wi-Fi/battery percentage right), translucent search pill, live offline widget dashboard (analog clock, browsable month calendar, battery ring, Quick Tools shortcuts, wallpaper preview, storage usage, recent apps), floating frosted dock, page dots, and an app-grid page for every home page of icons.
2. **Grouped All Apps screen:** full-screen frosted App Library with a search pill, category chips (All, Communication, Entertainment, Tools, Google, Social, Productivity, Games, Media, Others), grouped 2×2 category cards, category pages with an alphabetical grid, and an A–Z scrubber.

The original first-reference layout — full-screen wallpaper with a spacious six-column icon grid, labels, page indicators and floating dock — is the app page you reach by swiping left from the dashboard. Every installed app, including all LineageOS/AOSP system apps and user-installed apps, is shown with its real Android icon by default; the original themed icons apply to supported system and popular apps (Browser, Calculator, Calendar, Camera, ChatGPT, Clock, Files, Firefox, Flip Diving, FX, Gallery, Google, Messages, Music, Notepad, Play Games, Play Store, Recorder, Settings, WhatsApp, YouTube and more) and fall back to original adaptive icons for unmapped apps.

All icons, wallpapers and UI glyphs are original artworks drawn in code. No Apple or third-party icon files are bundled.

## Features

- Native HOME activity (`MAIN`/`HOME`/`DEFAULT`) with correct app launching, package-added/removed/changed handling, adaptive icon rendering, profile badges for secondary users, shortcuts, app info and uninstall where permitted.
- Persistent home pages seeded from installed apps; adaptive grid based on measured window size (6 columns landscape tablet, 5 portrait tablet, 4 compact).
- Drag-and-drop: reorder icons, drag across pages via edge hover, drop an app onto another app to create a folder, drop onto a folder to add, merge folders, drag apps out of the dock, reorder dock favorites. Non-drag alternatives are in the accessible long-press action panels ("Move to page…", "Move out of Folder", "Move left/right", "Add to Home/Dock", etc.). Cancelled drags never mutate the layout.
- Folders: floating editor with rename, add apps, move out, ungroup, drag reorder, tap-to-move-out edit mode, persisted contents.
- Dock: pin/reorder/remove favorites (up to 8, adapts to width), adjustable size (80–120%) and bottom offset (0–48 dp), optional locally launched recents, separators, integrated 3×3 App Library button. The dock tint uses one cached 64×40 blurred swatch per wallpaper with a translucent overlay — never continuous blur.
- Wallpapers: four original Canvas-drawn scenic wallpapers plus a device image from the system document picker. Custom images are downsampled off the main thread (RGB_565), saved privately and never require a long-lived URI permission.
- Settings panel: appearance (Auto/Light/Dark), time/date status line toggle, themed-icon toggle, wallpaper picker, dock pinning/size/offset/recents, add page, reset layout, add Android widget, icon style/packs, backup export/import.
- Android widgets (`AppWidgetHost`): user-approved binding, placement on the current page, resize, move between pages, removal, lifecycle-aware listening only while started, cleanup on uninstall/reset/restore.
- Icon packs: installed ADW-compatible icon packs are discovered locally, parsed off the main thread only for installed components, applied with original-icon fallback, with a reset action.
- Backup/restore: JSON through the system document picker; strict validation of the entire document before replacing anything; missing apps are omitted and counted; widgets are device-specific and not exported.
- Accessibility: descriptive content descriptions, 44–48 dp touch targets, TalkBack-friendly menu panels, live announcements for moves, reduced-motion support, hardware keyboard-focusable controls where implemented.
- Memory: bounded 16 MB icon cache cleared on low-memory callbacks, lazy page tiles, recycled library grids, one small worker thread stopped in `onDestroy`, no polling, no foreground service, no database.

## Requirements and compatibility

| Item | Value |
| --- | --- |
| Minimum Android | 8.0 (API 26) |
| Target / compile SDK | Android 17 / API 37 |
| Baseline tablet | LineageOS 24 / Android 17, 3 GB RAM |
| Build tooling | AGP 9.5.3, Gradle 9.6.0, JDK 17 |
| Architecture | Universal Java/bytecode APK (no native libraries) |
| Permissions | `ACCESS_NETWORK_STATE` only |
| App id | `app.tabletlauncher` |
| Version | 1.0.0 (`versionCode 1`) |

The app is built and validated by CI (compilation, JVM tests, Android Lint, debug/test APK assembly and release-signature verification). **Device testing is manual on your physical LineageOS tablet**; no physical tablet or emulator was run in this workspace. See [docs/TESTING.md](docs/TESTING.md) and [docs/PERFORMANCE.md](docs/PERFORMANCE.md) for exactly what was and was not verified.

## Install and set as default launcher

### From GitHub Releases

1. Open the [Releases page](https://github.com/Pawar-47/Tablet-Launcher/releases) on the tablet and download `StillwaterHome-1.0.0-release.apk` (direct link: [StillwaterHome-1.0.0-release.apk](https://github.com/Pawar-47/Tablet-Launcher/releases/download/v1.0.0/StillwaterHome-1.0.0-release.apk); SHA-256 checksum is attached as `.sha256`).
2. **If you previously installed the debug test artifact showing "Demo Alpha"**, uninstall "Stillwater Home" first — it was debug-signed and contained temporary demo entries. Release and debug builds have different signing certificates, so Android requires uninstalling one before installing the other.
3. Open the downloaded release APK (Files/Downloads) and allow installing unknown apps for that app when prompted.
4. Press Home. Choose **Stillwater Home** and tap **Always**; or set it in **Settings → Apps → Default apps → Home app → Stillwater Home** (wording varies by ROM).
5. Optionally open Home settings: long-press the dock's 3×3 library icon; or long-press empty Home → Home settings.

The latest debug APK is also available as the `stillwater-debug-apk` artifact of the latest **Android Debug APK** workflow run; the debug APK now contains the same launcher UI without any demo entries.

### With adb (from a computer)

```bash
adb install -r StillwaterHome-1.0.0-release.apk
adb shell cmd role add-role-holder --user 0 android.app.role.HOME app.tabletlauncher
adb shell input keyevent KEYCODE_HOME
```

If `cmd role` is unavailable on an older ROM: `adb shell cmd package set-home-activity app.tabletlauncher/.LauncherActivity`.

## Using Stillwater Home

- **Swipe left** from the widget dashboard to reach app-grid pages; swipe right to return. The page dots show the current position.
- **Search pill** on the dashboard opens the App Library with the search field focused.
- **Dock library button** (3×3 dots) opens the grouped App Library; long-press it for Home settings.
- **Long-press an app or folder** (or hold, lift without dragging) to open its action panel: Open, Move out of Folder, Add/Remove Dock, Add to Home / Move to page… / Remove from Home, Shortcuts, App info, Uninstall where permitted.
- **Long-press empty space on an app page** for Add page, Choose wallpaper, Home settings.
- **Long-press a widget card's top-right "•••" handle** to resize, move between pages or remove it.
- **App Library:** category chips filter cards; tap an icon in a card to launch the app, tap the card/label to open the category page with its full alphabetical grid; A–Z scrubber jumps within categories or search/category results.

## Build from source

```bash
./gradlew assembleDebug            # debug APK (same launcher UI/branding, debug-signed)
./gradlew assembleRelease          # signed if keystore.properties/env is configured
./gradlew testDebugUnitTest lintDebug
```

Open the project root in Android Studio (JDK 17, Android SDK Platform 37.0 and Build Tools 36.0.0 installed) and run `app`.

### Release signing

`app/build.gradle.kts` reads a project-managed signing configuration from `keystore.properties` in the project root (git-ignored) or these environment variables: `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`.

```bash
bash scripts/generate-release-keystore.sh signing/release.jks stillwater 'choose-a-strong-password'
cp keystore.properties.example keystore.properties   # then edit values
./gradlew assembleRelease
```

CI signs every release build with a real release key, never the debug key (the workflow verifies the certificate is not `CN=Android Debug`). If repository secrets `RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD` are not configured, CI generates an **ephemeral** release key per run so the published APK is still release-signed; configure those secrets for a stable signing identity across upgrades. Signing secrets are never committed. No keystore is present in this repository.

## Verification

GitHub Actions (`.github/workflows/android.yml`) currently builds **only the debug APK** (`assembleDebug`) and uploads it as the `stillwater-debug-apk` workflow artifact, for quick manual device testing. Unit tests, lint and signed release builds are still available locally via Gradle; earlier CI runs executed unit tests (25 passing), lint (0 errors) and release-signature verification before the workflow was narrowed to debug-only on request.

The signed release APK already published at [v1.0.0](https://github.com/Pawar-47/Tablet-Launcher/releases/tag/v1.0.0) is `StillwaterHome-1.0.0-release.apk` (release-signed, no demo entries).

The instrumented tests (`app/src/androidTest/.../LauncherUiTest.java`) and emulator helper scripts are included for optional local testing on an emulator; they were not executed in CI because device testing is manual on your real tablet.

Run device audit and performance scripts on your physical LineageOS tablet from a computer with adb:

```bash
bash scripts/device-audit.sh > device-audit.txt        # SDK/fingerprint/CPU/display/RAM/nav/HOME facts
bash scripts/device-performance.sh                     # cold/warm launch, idle PSS, frame stats
```

There is also an optional `scripts/verify-emulator.sh` for emulator runs.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Research and compatibility findings](RESEARCH.md)
- [Dependencies and licenses](docs/DEPENDENCIES_AND_LICENSES.md)
- [Design, icon catalogue and reference mapping](docs/DESIGN.md)
- [Testing evidence](docs/TESTING.md)
- [Performance report](docs/PERFORMANCE.md)
- [Skill activation and compliance record](SKILLS.md)

## Known limitations

- Device behavior, startup timing, memory use and Android 17/LineageOS 24 compatibility have not been exercised by CI on a real device; you test the signed APK manually on the physical tablet. Run `scripts/device-audit.sh` and `scripts/device-performance.sh` with adb if you want recorded measurements, and report any ROM-specific issues.
- Category assignments in the App Library are local heuristics from package/label keywords; some third-party apps can land in "Others". The "All" chip and search remain complete.
- The custom status line is drawn by the launcher while the system status bar is hidden on Home. Transient system bars appear when swiped from the top; dialogs also hide the status bar so the header is not duplicated.
- Weather and streaming "now playing" widgets from the visual mockup are not faked: the dashboard shows only live offline widgets (clock, calendar, battery, storage, recents, Quick Tools, wallpaper preview). No weather data is fetched because the launcher has no network permission.
- Android widget placement uses a per-page horizontal shelf rather than free-form resizing on a cell grid. Widget ids are device-bound and are not exported in backups; reset or restore may remove widgets on pages that no longer exist.
- Icon packs must follow the ADW `appfilter.xml` mapping convention; adaptive/themed pack features vary by pack. Only installed components are parsed.
- Shortcut rows use the app icon as a fallback rather than per-shortcut icons.
- When the widget data changes or packages change while the App Library is open, the library list refreshes; category navigation resets on rotation.
- Release APK signing in CI is ephemeral unless the documented repository secrets are set, so an APK from one run may not upgrade-install over an APK from another run without uninstalling first.
- First-run home pages seed up to three pages of primary-profile apps; work-profile apps are available in the App Library and can be added to Home manually.

## License

MIT — see [LICENSE](LICENSE). Original vector artwork is part of this project. Installed app icons are read at runtime from the device and are not redistributed.
