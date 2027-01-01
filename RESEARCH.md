# Tablet Launcher — technical research and compatibility report

## Starting point

The repository began empty except for an early Java HOME scaffold. No build wrapper, tests, assets or dependencies were preserved from upstream launchers. Android only. Target device is a 3 GB RAM tablet reported by the user as running LineageOS 24 / Android 17; no device bridge was available in this workspace, so measured device facts still need to be captured with `scripts/device-audit.sh`.

## Source review (license and reuse decisions)

| Project | Findings | Reuse decision |
| --- | --- | --- |
| [AOSP Launcher3](https://android.googlesource.com/platform/packages/apps/Launcher3) | Platform workspace launcher; Android 17 branches/tags exist. Platform-internal, huge, depends on SystemUI/privileged pieces. | Reference for `LauncherApps`/widget-host patterns only. No code copied. |
| [Murine Launcher](https://github.com/alesimula/Murine) | Repository URL returned HTTP 404 during research. | No conclusions, no reuse. |
| [Vulcan Launcher](https://github.com/krishnanunnir/vulcan-launcher) | MIT, Android 8+, offline grid/folders precedent, no third-party runtime libraries reported. | Design precedent only; no code copied. |
| [Lawnchair](https://github.com/LawnchairLauncher/lawnchair) | Large Compose/SystemUI project; avoid privileged Recents integration; license scope not confirmed. | Reference for configurable grids; no code copied. |
| [Neo Launcher](https://github.com/NeoApplications/Neo-Launcher) | GPLv3+ with AOSP base, Dagger/SystemUI trees. | Reference only; GPL code avoided to keep this project MIT. |
| [Still Launcher](https://github.com/akilfernando/still-launcher) | MIT, Android 9+, native Views, no reported runtime libraries; invalidates labels/icons on package changes and refreshes when visible. | Adopted the package-change invalidation pattern; no code copied. |
| [Arcticons](https://github.com/Arcticons-Team/Arcticons) | Icon pack (not launcher), GPLv3 software and CC BY-SA 4.0 artwork. | Independent vectors drawn for this project; no Arcticons artwork bundled. |

All runtime code and artwork in this repository is original and MIT-licensed. Icon packs previously installed on a device are loaded at runtime by the user's choice.

## Android 17 / API 37 findings applied

- **Build/toolchain**: AGP 9.5.3 supports up to API 37, requires Gradle ≥ 9.6.0 and JDK 17. The SDK platform package is `platforms;android-37.0` (Android 17, API level 37.0). The project uses AGP 9's `compileSdk { version = release(37) }`, `targetSdk = 37`, Java 17, R8 minification and resource shrinking for release. The Gradle wrapper is pinned to 9.6.0.
- **HOME registration**: `LauncherActivity` is exported with `MAIN`+`HOME`+`DEFAULT`, plus `MAIN`+`LAUNCHER` so it can be opened from another launcher. Home role is granted by the user or `cmd role add-role-holder`.
- **Package visibility**: Android 11+ filtering is handled with explicit `<queries>` for launcher activities, HOME, `APPWIDGET_UPDATE` receivers, package-archive `VIEW`, widget configure and ADW/Launcher icon-pack theme actions. Installed apps are enumerated through `LauncherApps` across `getProfiles()`.
- **Adaptive icons**: original icons use `LauncherActivityInfo.getBadgedIcon(density)` for current density, preserving adaptive masks and profile badges. Themed vector icons draw their own rounded-square shape and a work-profile badge.
- **App shortcuts**: `LauncherApps.ShortcutQuery` (`setPackage`, `setActivity`, `FLAG_MATCH_DYNAMIC|PINNED|MANIFEST`) and `LauncherApps.startShortcut(packageName, shortcutId, null, null, user)` are used; shortcut queries run on the worker.
- **Drag-and-drop**: `startDragAndDrop(ClipData, DragShadowBuilder, localState, flags)` with a `DragSource` local state. Drop targets queue mutations and execute them after `ACTION_DRAG_ENDED` confirms `event.getResult()`, preventing view-detach races; cancellation never mutates the model. Edge hover switches pages after 500 ms.
- **Widget hosting**: `AppWidgetHost` with a stable host id; listening starts/stops in `onStart`/`onStop`. Binding uses `bindAppWidgetIdIfAllowed`, else the official `ACTION_APPWIDGET_BIND` consent activity, then `ACTION_APPWIDGET_CONFIGURE`. Widget options are applied through layout params (host view updates size options), resizing/moving/removing are persisted; ids are deleted on removal/uninstall/reset.
- **Insets/edge-to-edge**: target 35+ enforces edge-to-edge. `Ui.configureWindow` disables decor fitting; `WindowInsets` (system bars, display cutout, IME) are consumed in a listener and applied to content/dock/App Library. The system status bar is hidden on Home so the custom status line can show time+date and connectivity/battery like the reference without duplication; dialogs also use fullscreen flags.
- **Predictive back**: API 33+ registers an `OnBackInvokedCallback` that closes the App Library, panel dialogs or returns to the first page. The legacy `onBackPressed` override is retained for API 26–32 and carries a lint suppression (`GestureBackNavigation`) with that explanation.
- **API guards**: `LauncherActivityInfo.getActivityInfo()` is API 31+, guarded in `AppEntry`; `WindowInsets.Type`, `WindowInsetsController`, `setDecorFitsSystemWindows` are API 30+ guarded; deprecated inset accessors are used below 30.
- **Storage access**: no storage permissions. Wallpapers and backups use `ACTION_OPEN_DOCUMENT` / `ACTION_CREATE_DOCUMENT`; custom wallpapers are copied/downsampled into `filesDir`, so persistable URI permission is not required.
- **Privacy/permissions**: only `ACCESS_NETWORK_STATE` (normal) for status-line network glyphs. No `INTERNET`; no network APIs are called. `allowBackup=false`; exported component is only `LauncherActivity`; `WidgetPickerActivity` is non-exported.
- **Widget category constant**: the filter uses the numeric `WIDGET_CATEGORY_HOME` value (1) because the constant was not resolvable under compileSdk 37's AndroidX/stub surface encountered in CI.

## Implementation roadmap status

The full nine-item roadmap was implemented across code and documentation:

1. Usable native HOME launcher with pager, adaptive grid, dock, all-apps button, persistence, package callbacks, wallpaper and bounded icon memory — code and CI build done; real-device HOME selection/return/rotation/reboot checks await the user's tablet run.
2. Dock customization (pin/reorder/remove, size, bottom offset, optional recents, cached blur, library separation, restrained motion) — implemented; unit tests cover dock logic; device gesture checks await user.
3. Original themed icons for requested apps and LineageOS/AOSP system apps with component/package/keyword mapping, original adaptive fallback and profile badges — implemented with original vector/custom art; mapping unit tests pass.
4. Searchable, alphabetic recycled App Library, app info/uninstall/shortcuts, long-press action panels — implemented and refactored into reference-style grouped categories/chips/cards.
5. Drag-and-drop folders, rename, add/remove/move out, reorder across pages, non-drag actions, cancel safety and persistence — implemented; model logic unit-tested; device drag gesture checks await user.
6. Four original scenic wallpapers + device image with downsampling, persistent selection, theme readability; documentation and signed release APK produced — implemented; signed APK published; physical measurements await user scripts.
7. `AppWidgetHost` widgets with user-approved bind, placement on pages, resize/move/remove, lifecycle-aware listening, cleanup — implemented; device widget flow awaits user.
8. Installed ADW-style icon packs with original fallback and reset, parsed off-main only for installed components — implemented; device pack test awaits user.
9. Backup export/import through system document picker with strict validation before replacing state and missing-app handling — implemented and unit-tested; system picker flow awaits user.

## Verification boundaries

CI verified compilation, JVM unit tests (25), lint (0 errors), debug/release APK assembly, release signing certificate (not debug) and publication of the signed release artifact. Per the user's later request, the workflow is currently narrowed to build only the debug APK. Device runtime behavior, performance and device-specific Android 17/LineageOS 24 compatibility are intentionally being verified manually by the user on the physical tablet.
