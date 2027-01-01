# Performance report

## Measured values

**No device measurements have been run yet.** CI compiles and statically verifies the app and runs JVM logic tests only. The target LineageOS 24 / Android 17 tablet is tested manually by the user; no cold/warm startup, PSS, frame timing or memory-pressure numbers are claimed here.

Run `scripts/device-performance.sh` on a computer with adb connected to the tablet to record:

- Cold start (`am force-stop` then `am start -W` for the HOME intent) → `TotalTime` / `WaitTime`.
- Warm start (HOME intent with process alive).
- Idle memory: `dumpsys meminfo app.tabletlauncher` (`TOTAL PSS` / `TOTAL RSS`).
- Idle frame timing: `dumpsys gfxinfo app.tabletlauncher` janky frames/percentiles.
- Services and permissions footprint.

`scripts/verify-emulator.sh` contains the same style of measurements for an emulator run.

## Performance-by-design decisions (implemented; not yet measured on hardware)

| Area | Measure |
| --- | --- |
| App discovery | Single background worker; `LauncherApps.getActivityList` per profile; one rebuild after results; no discovery on every resume unless dirty or first load |
| Icon memory | `LruCache` capped at 16 MB of approximate KB for `Drawable.ConstantState`s; shared `newDrawable()`; cleared on `TRIM_MEMORY_RUNNING_LOW`, `onLowMemory`, icon mode changes and package updates; themed icons are vector |
| Home pages | Only current + adjacent pages keep tile views; distant pages released; `GridView` recycling in App Library/category/search grids |
| Wallpaper | Original wallpapers are Canvas vectors (no bitmaps); custom images decoded off-main, downsampled to display pixels, RGB_565, stored once; blur swatch is 64×40 (~10 KB) per wallpaper |
| Blur | Cached swatch + translucent tint for dock and App Library; no RenderEffect, no per-frame blur |
| Status/dashboard updates | Dynamic system broadcasts only between `onStart`/`onStop` (`ACTION_TIME_TICK`, `ACTION_BATTERY_CHANGED`, connectivity); no timers/polling/services |
| Animation | Only short ViewPropertyAnimator scale/fade and Scroller page movement; respects system animator scale (instant when disabled) |
| Threading | One executor for discovery/wallpaper/icon-pack parsing/backup I/O, shut down in `onDestroy`; UI work on main thread |
| Widgets | `AppWidgetHost.startListening()` only while started; host views cached per widget id and reattached on page changes; no widget polling |
| APK footprint | No third-party runtime libraries, native libraries, WebView, Compose runtime or databases |

## Risks to watch on a 3 GB tablet

- Many high-resolution bitmap adaptive icons can exceed the 16 MB cache; eviction reloads icons on scroll — expected and bounded, but frame drops may be visible during fast library scrolling.
- The dashboard cards draw vector/Canvas content each frame only while visible and animating; they are static otherwise. Custom wallpaper Photos card re-renders its wallpaper on dashboard redraw.
- Large custom wallpapers are capped to display pixel dimensions; if the tablet reports a very high pixel resolution, RGB_565 memory is roughly `width × height × 2` bytes.
- App Library category building and filtering run on the main thread over the installed-app list (typically tens to low hundreds of apps).
- Widgets are supplied by third-party apps; their own memory/update behavior is outside the launcher's control.
