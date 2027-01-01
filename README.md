# Stillwater Home

An original, offline-first **Android HOME launcher for tablets**, built in Java 17 with native Android Views and **zero third-party runtime libraries**. It targets Android 17 (API 37) / LineageOS 24 and is tuned for low-end 3 GB RAM tablets.

**Repository:** [Pawar-47/Stillwater-Home](https://github.com/Pawar-47/Stillwater-Home) (the earlier `Tablet-Launcher` repo is no longer available; `Home-launcher-` is a separate Kotlin/Compose project).

## Design — matched to the latest reference mockup

### Home screen
- Full-screen **iPadOS-style wallpapers** as real bundled photographs: iPadOS 17 Lake, Light and Dark, Desert Peak Day and Night, Lake Cliff Day and Night, and Lake Beach Day (sourced from the public [SniperGER/iOS-Wallpapers](https://github.com/SniperGER/iOS-Wallpapers) archive), plus any device photo via the system picker. Sizes adapt to 16:10 10-inch tablets such as the Amazon Fire HD 10 (11th generation, 1920×1200) on LineageOS 24, in both orientations.
- Understated top status line: time and date left, Wi-Fi/cellular and battery percentage right (system status bar hidden on Home). Tap it for **Control Center**, long-press for the **App Switcher**.
- **Widget row on its own page:** live analog Clock (opens the clock app), Weather (city, temperature, condition, H/L, weather glyph; cached offline, tap to refresh), Calendar (today's date plus real events from the on-device calendar when permission is granted; opens the calendar app) and Photos (latest gallery thumbnail when permission is granted, otherwise the wallpaper; tap opens gallery, long-press for widget options). Cards follow light/dark theme and the active accent color. Long-press a widget to drag and reorder the row or pinch with two fingers to resize it; the row lives only on the page chosen in Settings → Widgets (default Page 1) and swipes away with that page instead of staying fixed.
- **App grid:** up to 6 columns of real installed apps on a tablet (12 icons per page alongside the widget row), 86 dp adaptive/themed icons scaled by the icon-size setting, white labels, page dots, and additional pages that use the full screen area. Icons on the widget page shrink slightly in landscape so nothing is cut off, while other pages keep normal icon size. Newly installed apps are detected immediately and added to Home and the App Library; uninstalling from the launcher uses Android's package installer and refreshes the grid when done.
- **Floating frosted dock:** 5 favorite apps, separator, 3×3 App Library glass button; blur is one cached 64×40 swatch of the current wallpaper with a subtle glass sheen — no continuous blur. Pin/reorder/remove favorites, adjust dock size and bottom offset, and optionally show locally launched recents.
- Long-press actions, drag-and-drop reorder across pages (edge hover), drag-onto-icon folders, drag-to/from-dock, non-drag menu alternatives, and cancel-safe drag sessions.

### Control Center and App Switcher
- **Control Center** (tap the status line): glass panel over a blurred wallpaper backdrop with Wi-Fi, Bluetooth, Airplane mode, working flashlight torch, media shortcut, a brightness slider, and quick actions for App Switcher, auto-rotate, wallpaper, adding an Android widget, and Home settings.
- **App Switcher** (long-press the status line, or from Control Center): recent app cards with app icon, arched window preview, tap to switch, and **Close All**.

### App Library
- Frosted full-screen panel with a centered translucent **Search Apps** pill, subtle close button, 4-column × 2-row **category cards** (Suggestions, Productivity, Creativity, Entertainment, Social, Utilities, Games, Other), each showing a 2×2 app preview and label, plus the A–Z scrubber on the right.
- Tap an icon in a card to launch it; tap the card/label to open the category page with its complete alphabetical recycled grid, searchable offline and long-press actions (shortcuts, app info, uninstall where permitted, add/remove dock/home).
- Suggestions prefers Messages, Play Store, Browser, Mail/Gallery/Dialer — matching the reference where available.
- Original themed icons cover Browser, Calculator, Calendar, Camera, ChatGPT, Clock, Files, Firefox, Flip Diving, FX, Gallery, Google, Messages, Music, Notepad, Play Games, Play Store, Recorder, Settings, WhatsApp, YouTube and many LineageOS/AOSP and popular apps; every unmapped app keeps its real adaptive icon, and work-profile apps get a badge.

### Settings and extras
- Rounded panels for Appearance (Auto/Light/Dark, accent color — follows wallpaper or 7 fixed colors — app icon size and large-icon/no-label mode), time/date toggle, themed icons, wallpaper picker (bundled iPadOS photographs plus device image), dock management/size/offset/recents, Control Center and App Switcher shortcuts, home widget row with per-widget switches and size slider, add page, Edit pages (reorder/delete), reset layout, Android widgets via `AppWidgetHost` (user-approved binding, placement, resize with two-finger pinch, move, remove), icon packs (ADW `appfilter.xml` packs, original fallback, reset), and strict JSON backup export/import through the system document picker.
- Launcher settings are opened by long-pressing empty space on any page (the popup includes Add Android widget, home widgets, wallpaper, Edit pages, and launcher settings/themes), from the gear button in the App Library, from Control Center, or by long-pressing the dock's App Library button.

## Permissions and privacy

- `ACCESS_NETWORK_STATE` — custom status line connectivity glyph.
- `INTERNET` — **optional weather widget only**: one HTTPS request to `ipapi.co` (or `ipwho.is` fallback) and `api.open-meteo.com` when the cache is older than 30 minutes or the widget is tapped. Results are cached locally; failures are silent and offline use is unaffected.
- `REQUEST_DELETE_PACKAGES` — normal permission used to show Android's uninstall confirmation from the launcher.
- `READ_CALENDAR` — optional runtime permission requested only when tapping the Calendar widget; used to show today's events and never leaves the device.
- `READ_MEDIA_IMAGES` / `READ_MEDIA_VISUAL_USER_SELECTED` (Android 13+) and `READ_EXTERNAL_STORAGE` (≤ Android 12) — optional runtime permission requested only when tapping the Photos widget; used to show the latest photo thumbnail locally.
- No analytics, ads, Firebase, crash reporting, accounts, background services, alarms or polling. `allowBackup=false`; only `LauncherActivity` is exported.
- Remove the weather network calls if a strictly zero-network build is required: delete `WeatherRepository.fetch()` usage in `LauncherActivity.refreshWeatherIfNeeded` and the `INTERNET` permission; the widget then shows cached or placeholder weather.

## Install for testing

CI currently builds **only the debug APK** on request (`.github/workflows/android.yml`):

1. Open the [Actions page](https://github.com/Pawar-47/Stillwater-Home/actions) and open the latest **Android Debug APK** run.
2. Download the `stillwater-debug-apk` artifact zip and extract `app-debug.apk`.
3. **Uninstall any previous Stillwater Home / PadHome demo build first** (different signing keys cannot update over each other).
4. Open `app-debug.apk` to install it. Press Home → choose **Stillwater Home → Always**, or set it in Settings → Apps → Default apps → Home app.

The debug APK is debug-signed and is for testing only. A production-signed release is built with:

```bash
./gradlew assembleRelease
```

`app/build.gradle.kts` reads a project-managed signing configuration from `keystore.properties` (git-ignored) or `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`. Use `scripts/generate-release-keystore.sh` and `keystore.properties.example`. Earlier full CI runs passed 25 JVM unit tests, Android Lint (0 errors), debug/release assembly, and `apksigner` verification with a non-debug release certificate.

## Build and test locally

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
```

Requirements: JDK 17, Android SDK Platform `platforms;android-37.0`, Build Tools 36.0.0, Gradle 9.6.0 wrapper (AGP 9.5.3).

Unit tests cover layout/folder/dock/widget logic, backup validation, icon mappings and App Library categories. `app/src/androidTest/.../LauncherUiTest.java` and `scripts/verify-emulator.sh` are optional instrumented/emulator helpers (compiled earlier, not executed on a device).

Device audit and performance scripts for the real LineageOS tablet are in `scripts/device-audit.sh` and `scripts/device-performance.sh` (run with adb from a computer). No physical-device measurements are claimed yet.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Design system and reference mapping](docs/DESIGN.md)
- [Research and compatibility](RESEARCH.md)
- [Dependencies and licenses](docs/DEPENDENCIES_AND_LICENSES.md)
- [Testing status](docs/TESTING.md)
- [Performance](docs/PERFORMANCE.md)
- [Skill record](SKILLS.md)

## Known limitations

- Physical LineageOS 24 / Android 17 tablet verification is manual by the user; no device test has been run from this workspace.
- The App Switcher shows recent apps opened from this launcher and stylised preview cards, not live system screenshots.
- Control Center brightness and auto-rotate writes fall back to the launcher window or system display settings when `WRITE_SETTINGS` is not granted; Wi-Fi, Bluetooth and Airplane tiles open Android's own panels.
- Home widgets are embedded cards; they can be reordered by dragging, resized by pinching, hidden/removed, and moved between pages. They are not separate downloadable app widgets. Android widgets placed with Add widget appear in the per-page shelf above the grid, can be resized by pinching or via the ⋯ menu, and their ids are device-bound and not exported in backups.
- Bundled iPadOS wallpapers are AI-free stock images redistributed from a public archive for personal launcher use; replace them with your own licensed files if publishing commercially.
- Weather depends on public HTTPS endpoints; offline it shows cached or placeholder values.
- Category assignments are offline heuristics; some apps may land in "Other". Search and All category pages still list everything.
- Android widgets placed with Add widget sit in a per-page horizontal shelf next to the home widget row; widget ids are device-bound and not exported in backups. Shortcut rows use the app icon as fallback.
- Release signing in CI was ephemeral unless repository secrets are configured; the current workflow builds debug only.

## License

MIT — see [LICENSE](LICENSE). All wallpapers, themed icons and UI glyphs are original and drawn in code.
