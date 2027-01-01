# Stillwater Home — technical architecture

## Shape of the app

- **One application module**, `app`, Java 17, native Android Views and platform APIs only.
- **Package** `app.tabletlauncher`; **minSdk 26**, **compileSdk/targetSdk 37** (Android 17, LineageOS 24 baseline), built with AGP 9.5.3 and Gradle 9.6.0.
- **No runtime libraries**: no AndroidX, Compose, WebView, database, networking client, analytics or Firebase. AndroidX Test libraries are used only by the instrumented test APK.
- **Permissions**: `ACCESS_NETWORK_STATE` (normal, install-time) is the only permission, used by the custom status line to draw Wi-Fi/mobile indicators. There is no `INTERNET` permission; the app cannot make network requests.
- **HOME integration**: `LauncherActivity` is exported with `MAIN` + `HOME` + `DEFAULT` and is `singleTask`, `resizeableActivity=true`, handling orientation, density, font scale, layout and night-mode configuration changes without recreation.
- **No services, no alarms, no polling.** The activity registers `LauncherApps.Callback`, `AppWidgetHost.startListening()` and a status broadcast receiver only between `onStart` and `onStop`. Discovery and decode work use a single worker thread that is shut down in `onDestroy`.

## Packages and responsibilities

| Path | Responsibility |
| --- | --- |
| `LauncherActivity.java` | HOME lifecycle, window insets, custom status line visibility, layout/dock/wallpaper state, drag session arbitration, context menus, App Library, settings, widgets, backup/restore, icon packs |
| `WidgetPickerActivity.java` | On-demand widget picker; binds with `AppWidgetManager.bindAppWidgetIdIfAllowed`, falls back to the official `ACTION_APPWIDGET_BIND` and `ACTION_APPWIDGET_CONFIGURE` user-approved flows |
| `apps/AppRepository.java`, `apps/AppEntry.java` | Background discovery over `LauncherApps.getProfiles()`/`getActivityList()`, locale-aware ordering, profile badges, stable keys (`ComponentName#userHash`), uninstall eligibility |
| `apps/AppCategories.java` | Offline heuristic categories for the grouped App Library (Communication, Entertainment, Tools, Google, Social, Productivity, Games, Media, Others) |
| `model/LauncherLayout.java`, `model/HomeItem.java`, `model/WidgetItem.java` | Pure Java layout model: pages, apps, folders, dock, widget placements; transactional edit operations (move, folder create/merge, dissolve, prune missing, widget page shifting); JSON persistence |
| `model/BackupCodec.java` | Strict backup schema v1 validation; parse and validate the whole document before any replacement; filters missing apps and counts them; clamps settings |
| `data/Prefs.java`, `data/RecentsStore.java`, `data/WallpaperStore.java` | Private `SharedPreferences` (atomic persistence through Android's backup-file rename), legacy scaffold migration, locally launched recents, downsampled custom wallpaper copy stored in `filesDir` |
| `icons/IconLoader.java`, `icons/IconThemeRegistry.java`, `icons/ThemedIconDrawable.java`, `icons/ThemedCustomArt.java`, `icons/ThemedGlyphs.java`, `icons/IconPackManager.java`, `icons/BadgeIconDrawable.java` | Bounded 16 MB constant-state icon cache, original vector icon theme, component/package/keyword mapping, original custom artwork for signature apps, optional ADW-style icon packs, work-profile badges, uncached original adaptive icons fallback |
| `ui/HomePager.java` | Lightweight horizontal pager: optional always-first dashboard page + lazy app-grid pages, fling/snap, edge-hover page switching during drag |
| `ui/DashboardView.java` | Built-in offline widget dashboard: local app search pill, live analog clock, browsable month calendar, battery ring, Quick Tools shortcuts, wallpaper preview, storage usage, recent apps |
| `ui/PageGridView.java`, `ui/AppTileView.java`, `ui/FolderGridView.java` | Adaptive columns/rows from measured window size, accessible tiles, lazy per-page tile construction, drag reorder, drop-on-app/folder, drag shadow source alpha, edge hover |
| `ui/DockView.java`, `ui/DockBackgroundDrawable.java`, `ui/BackdropCache.java` | Floating translucent dock: favorites, optional recent apps, separators, 3×3 library button; one cached 64×40 blurred swatch per wallpaper, tint overlay and border — no continuous RenderEffect blur |
| `ui/AppLibraryOverlay.java` | Frosted full-screen App Library: search pill, category chips, grouped 2×2 category cards, category pages, A–Z scrubber, recycled search grid |
| `ui/WallpaperRenderer.java`, `ui/WallpaperView.java` | Four original Canvas-drawn scenic wallpapers (Lake Dusk reference-style alpine lake, Alpine Dawn, Mist Valley, Quiet Night) + center-cropped custom photo |
| `ui/SettingsPanel.java`, `ui/PanelDialog.java`, `ui/PanelUi.java`, `ui/ActionSheet.java`, `ui/FolderPanel.java`, `ui/WallpaperPanel.java`, `ui/IconPackPanel.java`, `ui/ShortcutPanel.java`, `ui/TextPromptPanel.java`, `ui/MessagePanel.java` | Theme-aware rounded floating panels; one lightweight dialog implementation with short scale/fade transitions that respect system animator scale |
| `ui/StatusHeaderView.java` | Custom iPadOS-style status line drawn above the wallpaper (time/date left; connectivity and battery percentage right) while the system status bar is hidden; accessibility description updated on each refresh |

## Data flow

1. **Startup**: `onCreate` loads the persisted layout or marks first run, builds the root view and applies the wallpaper. `onStart` registers package callbacks, starts widget listening, registers the status receiver and launches discovery on the worker.
2. **Discovery**: `AppRepository` enumerates all profiles and launcher activities, deduplicates by key and sorts with `Collator`. Results return to the main thread; first run seeds up to three pages of primary-profile apps and up to five preferred dock apps; later runs prune missing keys from pages, folders, dock, recents and widgets, persist if changed, and rebuild the UI.
3. **Package changes**: `LauncherApps.Callback` events invalidate cached icons for the package, mark discovery dirty and re-run discovery while started. Removal dissolves one-child folders and removes stale widgets whose provider disappeared.
4. **Layout edits**: All page/folder/dock edits run against `LauncherLayout` on the main thread. Each change is persisted with `Prefs.saveLayout` (`SharedPreferences.apply`, atomic on disk) and the affected views rebuild from the model. Widget ids are deleted through `AppWidgetHost.deleteAppWidgetId` when their placements are removed or replaced by restore/reset.
5. **Drag and drop**: Long-press starts `startDragAndDrop` with a `DragSource` local state. Drop targets only queue an edit via `queueDrop`; the edit executes when `ACTION_DRAG_ENDED` confirms the drop, so a rebuild never detaches the view that is still receiving drag events. If the pointer never moved and no drop happened, the same gesture opens the accessible context panel (long-press actions) for non-drag users. Edge hovering for 500 ms switches pages.
6. **App Library**: Grouped cards are built from `AppCategories.group(allApps)` on the main thread (lists are small). Search filters by diacritic-normalized label or package name. Category pages reuse the same recycled `GridView` adapter.
7. **Widgets**: `AppWidgetHost(this, 0x5357)` is created once; ids are allocated by the launcher and bound in `WidgetPickerActivity`. Placed widgets live on model pages and appear in a horizontally scrollable shelf on their page. `WidgetCardView` wraps the host view with rounded clipping and an accessible options handle for resize/page-move/remove. Host views are cached per id and reattached when pages change.
8. **Wallpapers**: Presets are Canvas-drawn at display size; custom images are decoded off the main thread from the system document picker, downsampled to display pixels in RGB_565, saved to `filesDir/wallpaper.jpg` and optionally released on `TRIM_MEMORY_COMPLETE`.
9. **Backup**: Export serializes layout (pages/folders/favorites, without device-bound widgets) and settings. Import reads at most 2 MB off the main thread, validates format/version/bounds/uniqueness/folder sizes/dock size completely, removes apps not installed on this device and counts them, and only then replaces pages/favorites/settings and reconciles widgets.

## Memory and performance decisions

- **Icon memory**: `LruCache<String, Entry>` (16 MB cap, approximate KB sizes) stores `Drawable.ConstantState`s; icons are created once per density/mode and shared through `newDrawable()`. Cache is cleared on `TRIM_MEMORY_RUNNING_LOW`, `onLowMemory`, mode changes and package updates. Themed icons are small vector drawables.
- **Lazy grids**: Only the current page and its immediate neighbors keep tile views; other pages are released (`removeAllViews`) and rebuilt on demand. Library/category grid uses a recycled `GridView`.
- **Blur without cost**: `BackdropCache` renders one 64×40 ARGB bitmap per wallpaper change and blurs it with a small separable box blur. The dock and App Library stretch that swatch under a tint; no per-frame blur, RenderEffect or large overlay bitmaps.
- **No polling**: Clock/date/battery/network refresh comes from dynamic system broadcasts (`ACTION_TIME_TICK`, `ACTION_BATTERY_CHANGED`, connectivity) between `onStart` and `onStop`; dashboard card values refresh on those events and on `onStart`.
- **No permanent background work**: No foreground service, JobScheduler, alarm or network thread. The single executor is shut down in `onDestroy`.
- **Custom views**: `PageGridView`, `FolderGridView`, cards and status line are custom `View`/`ViewGroup`s using reused `Paint`/`RectF`/`Path` objects; icons and tiles are platform `ImageView`/`TextView` for native text scaling.
- **Reduced motion**: `Ui.animDuration()` checks `Settings.Global.ANIMATOR_DURATION_SCALE` and disables transitions when animations are off.

## System UI and insets

- Edge-to-edge is configured explicitly (`setDecorFitsSystemWindows(false)` on API 30+, layout flags below). The activity hides the status bar through `WindowInsetsController` (or immersive flags pre-30), displaying its own status line (time/date left, connectivity/battery right). Cutout and navigation-bar insets are read from `WindowInsets` and applied to the header, content column, dock and App Library (including IME bottom inset so search stays usable with the keyboard). Dialog windows also hide the status bar so the custom header is never duplicated.

## Persistence and privacy

- Local-only private preferences (`stillwater_home`, `stillwater_recents`) and `filesDir/wallpaper.jpg`. No analytics, logging of labels/identities or network I/O. `allowBackup=false` so cloud backup does not move a device-specific layout silently; backup/restore is explicit through the system document picker.
- Exported components: only `LauncherActivity` (HOME/LAUNCHER). `WidgetPickerActivity` is non-exported. No `FileProvider` or other provider.
- Backups are plain JSON created/restored only at the user's request and validated before replacing live state.
