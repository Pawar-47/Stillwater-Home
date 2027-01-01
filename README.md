# Stillwater Home

Reflects the current source tree; Android only.

## Purpose
A small offline HOME app that lists launcher activities, opens applications, persists a home selection and favorites, and offers an app search dialog.

## Components
| Component | Path | Responsibility |
| --- | --- | --- |
| HOME activity | `app/src/main/java/app/tabletlauncher/LauncherActivity.java` | Native Views, activity discovery, app launching, preferences, dock, dialogs, wallpaper selection and package callbacks |
| Android project | `settings.gradle.kts`, `app/build.gradle.kts` | One application module, Java 17, platform-only runtime |
| HOME declaration | `app/src/main/AndroidManifest.xml` | HOME and launcher entry filters plus package query declarations |

## Data flow
At activity creation, layout preferences are read, the native View hierarchy is built, and `LauncherApps.getActivityList` runs on a single worker. Results are label-sorted, shown on the UI thread, and package callbacks trigger rediscovery. Activity launches use `LauncherApps.startMainActivity`. Layout/favorite changes persist as JSON strings in private SharedPreferences.

## Decisions
- Java Views and Android APIs only; no third-party runtime dependencies or internet permission.
- Package visibility uses explicit launcher/HOME queries; verify actual Android 17 behavior on target before claiming completeness.
- App widget hosting and external icon packs are deliberately omitted from this first runtime to protect the 3 GB memory budget.
- Original vector-style lake scenery is drawn in Java instead of bundling large copyrighted or generated image assets.
- No signing secrets are checked in. Release builds are minified but unsigned until a local signing configuration is supplied.

## Build and install
Open the root Gradle project in Android Studio, sync, then run `assembleDebug`. Set “Stillwater Home” in system Settings → Default apps → Home app (wording varies). A release build requires a private project signing configuration not present here.

## Not verified / known limitations
No connected tablet or emulator was available in this session, and no Gradle execution tool is exposed here. Do not treat physical-device behavior, build success, RAM use, Android 17 compatibility or measurements as verified. Current implementation does not yet include icon theme mapping, true drag-and-drop placement/reordering, comprehensive folder editing, light/dark treatment, AppWidgetHost, icon pack selection, or backup/restore. The custom wallpaper path currently decodes in drawing and is not safely downsampled/cached; avoid selecting very large images until corrected. The underlying system picker can return a URI without persistable permission on some fallback routes. Release artifact and signing are not produced.
