# Dependencies and licenses

## Runtime

The release APK contains **application code and resources only**. There are no third-party runtime dependencies:

- No AndroidX/Compose/Material runtime libraries.
- No networking, JSON, image-loading, analytics, ads or crash-reporting libraries.
- `org.json` comes from the Android platform at runtime (test JVM uses the test-only artifact below).

Platform APIs used include `LauncherApps`, `AppWidgetHost`, `AppWidgetManager`, `ShortcutManager` queries through `LauncherApps`, `ConnectivityManager`, `BatteryManager`, `StatFs`, `WallpaperManager`-independent Canvas drawing, `SharedPreferences` and standard Views.

## Build and test dependencies (not shipped in the release APK)

| Component | Version | Scope | License |
| --- | --- | --- | --- |
| Android Gradle Plugin (`com.android.tools.build:gradle`) | 9.5.3 | Build | Apache License 2.0 |
| Gradle wrapper | 9.6.0 | Build | Apache License 2.0 |
| Android SDK Platform 37.0 / Build Tools 36.0.0 | SDK packages | Compile | Android SDK License (not redistributed) |
| JUnit | 4.13.2 | `testImplementation` | Eclipse Public License 1.0 |
| org.json | 20240303 | `testImplementation` (JVM JSON implementation matching the Android API) | JSON License (public-domain-style with "Good, not Evil" clause) |
| AndroidX Test Core | 1.6.1 | `androidTestImplementation` | Apache License 2.0 |
| AndroidX Test Runner | 1.6.2 | `androidTestImplementation` | Apache License 2.0 |
| AndroidX Test Rules | 1.6.1 | `androidTestImplementation` | Apache License 2.0 |
| AndroidX Test Ext JUnit | 1.2.1 | `androidTestImplementation` | Apache License 2.0 |
| AndroidX Test UiAutomator | 2.3.0 | `androidTestImplementation` | Apache License 2.0 |

GitHub Actions uses `actions/checkout`, `actions/setup-java`, `android-actions/setup-android`, `gradle/actions/setup-gradle`, `actions/upload-artifact`, `actions/download-artifact` and `reactivecircus/android-emulator-runner` in CI only.

## Original artwork and asset provenance

All shipped visual assets were authored for this project and are covered by the repository's MIT `LICENSE`:

- **Wallpapers** (`ui/WallpaperRenderer.java`): Lake Dusk (reference-style alpine lake at sunset with snowy ridge, forest and reflections), Alpine Dawn, Mist Valley and Quiet Night — drawn procedurally as vectors at runtime, no bitmaps bundled.
- **Original icon theme** (`icons/ThemedIconRegistry.java`, `icons/ThemedCustomArt.java`, `icons/ThemedGlyphs.java`, `icons/ThemedIconDrawable.java`): rounded-square gradient/light icons with original symbols. Signature apps include Browser/compass, Gallery flower, Files folder, Calculator keys, Calendar month view, Clock face, Notes paper, Chrome-style compass wheel, YouTube play tile, Play Store-style triangle, Gmail-style envelope, Maps pin, Drive-style triangle, Google G, Messages bubble, Mail envelope, WhatsApp bubble, ChatGPT sparkle bubble, Firefox-style flame, Flip Diving diver, FX folder and a gamepad for Play Games.
- **App launcher icon** (`res/drawable/ic_launcher_foreground.xml`, adaptive icon background): original lake/sun/mountain mark.
- **UI glyphs** (`ic_search`, `ic_close`, `ic_add`, `ic_mic`, `ic_lens`): simple original vector paths.
- **Installed app icons**: loaded at runtime from each installed application via `LauncherActivityInfo` (`getBadgedIcon`/`getIcon`) or from a user-selected installed icon pack. None are bundled or redistributed.

No Apple proprietary assets, SF Symbols, Apple app icons, Google Play/Chrome/Gmail icon binaries, LineageOS/Arcticons artwork or other third-party image files are included. Trade names and package names are used only to choose or describe apps on the user's device.
