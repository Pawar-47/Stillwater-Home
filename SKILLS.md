# Skill activation and compliance record

## Skills actually loaded and read in this session

- `freemilk-skill-orchestration` — used its plan/discover/apply/verify workflow and final audit requirement.
- `agent-verification-gates` — separated verified-by-running, verified-by-reading and not-verified; gates: unit tests, lint, debug/release builds, release signature verification, device manual checklist.
- `android-repo-exploration` — inspected build files and existing scaffold before replacing it.
- `android-feature-implementation` — layered implementation (pure model → data → icons → UI → activity), tests per layer, platform-edge cases (rotation, low memory, package changes, missing apps).
- `android-accessibility` — content descriptions, 48 dp/44 dp targets, descriptive action labels, TalkBack-oriented menu fallbacks, announcements, contrast/shadows; TalkBack manual pass remains with the user.
- `android-adaptive-layouts` — measured-window grid columns/rows, responsive dashboard (wide vs compact), pager/config-change persistence, IME/insets handling. Compose-specific guidance was mapped to Views.
- `android-api-compatibility` — guarded API 30/31/33+ calls; lint NewApi/ObsoleteSdkInt clean.
- `android-gradle-expert` — Kotlin DSL build, Gradle wrapper pinned, R8 + resource shrinking for release, project-managed signing config, version constants.
- `agp-9-upgrade` (main + AGP 9 release notes reference) — used AGP 9 built-in DSL (`compileSdk { version = release(37) }`), no legacy applicationVariants, no Kotlin plugin.
- `android-performance-audit` — bounded icon cache, background discovery, lazy pages, cached blur swatch, no services/polling, low-memory callbacks, static Paint/Rect reuse.
- `android-privacy-compliance` — data inventory (private prefs, recents, wallpaper file), only normal network-state permission, no logs of personal data, `allowBackup=false`, exported components limited.
- `android-test-strategy` — JVM unit tests for pure rules/backup/categories/icons; instrumented UI tests written for optional device/emulator run; slow tests kept out of current debug-only CI.
- `android-hardware-testing` — UIAutomator-based test class uses `UiDevice` waits/rotation; actual run not executed (manual tablet testing).
- `agent-regression-analysis` — reviewed callers and persisted format when changing layout model, preferences, icon resolver and pager page mapping; unit tests cover persisted JSON, backup replacement and page/widget shifts.
- `ios-oem-design` — translated Apple design principles into original Android UI; no Apple assets/frameworks; original wallpapers/icons; theme and font-scale notes.
- `ui-ux-pro-max` — loaded; its search script could not be executed (no shell), so general priority guidance (contrast, 44–48 px targets, semantic labels, motion restraint) was applied from the skill document as fallback.
- `android-build-verification` — repeated debug/release builds, unit tests and lint via GitHub Actions; failures were fixed and rerun.
- Additional Android/Compose-specific skills listed in earlier project notes were considered; Compose-only, Compose-test, Room/DataStore, Hilt, Retrofit and similar skills were not applied because this project deliberately uses zero-dependency native Views.

## Concrete contribution of each skill to the code

| Area | Skill-derived requirement | Implementation |
| --- | --- | --- |
| Backlog/insets | `android-api-compatibility`, edge-to-edge target behavior | `Ui.configureWindow`, `Ui.readInsets`, guarded insets/API-31 icon info |
| Memory | `android-performance-audit` | `LruCache` 16 MB icon cache, `onTrimMemory`/`onLowMemory`, single executor shutdown, no polling/services |
| Accessibility | `android-accessibility`, `ios-oem-design` | Content descriptions on tiles/cards/actions, 44–48 dp controls, destructive colour + text labels, reduced motion |
| Persistence integrity | `agent-regression-analysis`, `android-feature-implementation` | Pure `LauncherLayout` with unit-tested operations, strict `BackupCodec` validation before replacement, SharedPreferences atomic writes |
| Device changes | `android-privacy-compliance`, `android-test-strategy` | Only `ACCESS_NETWORK_STATE`, no INTERNET, `allowBackup=false`, UIAutomator tests and ADB verification scripts |
| Build/release | `android-gradle-expert`, `agp-9-upgrade` | AGP 9.5.3 DSL, Gradle 9.6.0 wrapper, R8 release, signing config from keystore.properties/env, CI apksigner check |
| Design | `ios-oem-design`, `ui-ux-pro-max` | Original tokens, glass panels, typography, spacing, reference-style wallpapers/icons/dashboard/App Library |

## Compliance status

| Requirement | Status | Evidence |
| --- | --- | --- |
| Compiles, unit tests, lint, debug/release APKs, release signature | PASS (executed in CI runs before workflow narrowed to debug-only) | GitHub Actions jobs `164615611868`/`164617970775` passed; 25 unit tests, lint 0 errors; apksigner accepted non-debug certificate; release job `164618390954` published `v1.0.0` assets |
| Current CI builds debug APK only | PASS (latest commit's workflow) | `.github/workflows/android.yml` debug-only job |
| HOME selection/return/rotation/reboot on device | IMPLEMENTED, NOT VERIFIED ON DEVICE | Code + `scripts/verify-emulator.sh` + manual checklist; user tests on physical tablet |
| TalkBack / Accessibility Scanner / large-font visual pass | IMPLEMENTED, NOT VERIFIED ON DEVICE | Manual checklist in `docs/TESTING.md` |
| Performance measurements | NOT VERIFIED | No device run; `docs/PERFORMANCE.md` and `scripts/device-performance.sh` |
| UIAutomator instrumented run | COMPILED, NOT EXECUTED | `LauncherUiTest.java` compiled in CI; emulator job removed at user's request |
| LeakCanary debug check (performance skill) | NOT ADOPTED | Kept zero runtime/test debug dependencies to preserve the lightweight requirement; memory leaks mitigated by lifecycle-scoped callbacks and single executor shutdown |
| ui-ux-pro-max searchable script | NOT EXECUTED | No shell in workspace; fallback guidance applied and disclosed |
