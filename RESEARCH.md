# Tablet Launcher — preliminary Android assessment

Empty Git repository: no build files, dependencies, tests or assets to preserve. Android only. No device bridge connected. The stated 3 GB and LineageOS 24 / Android 17 are user reports, not measurements.

## Source review
Public repository indexes and READMEs checked, not compiled. No upstream source or artwork selected.

- [Launcher3](https://android.googlesource.com/platform/packages/apps/Launcher3): main shows a 25Q1 merge; Android 17 tags also exist. Treat platform workspace behavior as reference, not a standalone SDK dependency. Verify file licenses separately before reuse.
- [Murine](https://github.com/alesimula/Murine): HTTP 404; no conclusions about implementation or license.
- [Vulcan](https://github.com/krishnanunnir/vulcan-launcher): main, MIT, Android 8+, released; reports no third-party libraries. Useful precedent for offline grids and folders.
- [Lawnchair](https://github.com/LawnchairLauncher/lawnchair): 16-dev, Android 16 beta, Compose and SystemUI modules; avoid privileged Recents integration. License scope not confirmed.
- [Neo](https://github.com/NeoApplications/Neo-Launcher): main, GPLv3+, AOSP Apache base, Android 16 work in progress; Dagger and SystemUI tree. Reference for configurable grid only.
- [Still](https://github.com/akilfernando/still-launcher): main, MIT, Android 9+, native Views, no reported third-party runtime libraries. Adopt the pattern of invalidating labels on package changes, refreshing when visible.
- [Arcticons](https://github.com/Arcticons-Team/Arcticons): main, icon pack not launcher; GPLv3 software, CC BY-SA 4.0 artwork. Use independent vectors and a component map instead.

## Progress notes

The first scaffold uses `compileSdk`/`targetSdk` 35 and `minSdk` 26 as an initial conservative baseline, with Java 17 and no runtime libraries. This is not evidence of Android 17 validation; API 37 compilation and behavior still require verification with a suitable SDK/device. Source-review completeness is limited to public README/repository pages and current information returned by those pages. The design description above is planning, not delivered behavior. A later status is recorded in README.md.

## Proposed design and checks
Java Views, one app module. HOME → paged grid → launch; dock → library → search/actions; folder → edit. Back dismisses overlays first. Reference: six columns and three rows when space permits, five favorites plus separate library control. Adapt to measured insets, window and font scale. Start with 8dp spacing, 48dp minimum targets, 14sp labels, 28dp dock corners, translucent light/dark surfaces, no elevation stack, 160ms optional transforms. Check loading, empty, unavailable, cancellation and restored states.

Use component and profile identity, scoped launcher queries, LauncherApps callbacks, background discovery, bounded icon cache and atomic local layout writes. Verify shortcut host access separately; defer widgets until core validation. No network or polling.

Before tuning: capture SDK, fingerprint, ABI, renderer, display modes, density, rotations, navigation mode, HOME holder and memory pressure privately on the tablet. Check Gradle debug build, unit tests, lint, emulator HOME selection, then real tablet relaunch, reboot, install/update/remove, rotation, TalkBack, large fonts, both themes, drag cancellation and memory trim. Record cold/warm launch, idle/peak PSS and frame timing separately. No results yet. Verify production certificate independently; keep signing secrets out of git.
