# Stillwater Home — design system and reference mapping

## Design principles

Clarity, restraint, generous spacing, soft translucency, crisp original vector symbols, direct manipulation and accessible fallbacks. The interface is Android-native — no fake iOS status bar APIs, no Apple assets — while reflecting the reference mockups' composition and calm visual hierarchy.

## Screen inventory

| Screen | Job | Composition |
| --- | --- | --- |
| Home dashboard (page 0) | At-a-glance device info and quick access | Wallpaper, custom status line, white-glass search pill, live widget cards (clock, calendar, battery, Quick Tools, wallpaper preview, storage, recent apps), page dots, floating frosted dock with library button |
| Home app pages (page 1+) | Organize and launch installed apps in the reference grid style | Full-screen wallpaper, 6-column landscape / 5-column portrait grid, 74 dp max icons (adaptive), white labels with shadow, page dots, same dock |
| App Library | Find and launch any installed app | Frosted dark-indigo glass panel, search pill, category chips, grouped 2×2 category cards, category pages with alphabetical grid, A–Z scrubber, close button |
| App action panel | Context actions for an app/folder/dock icon | Rounded floating card with icon, label, package, scrollable actions, cancel |
| Folder panel | Launch, edit and organize a folder | Rounded floating card, title, Edit/Done pill, Rename/Add apps/Ungroup toolbar, 4-column folder grid, edit-mode remove badges |
| Settings panel | Change launcher behavior | Scrollable grouped cards: Appearance, Dock, Home, Widgets, App icons, Backup and restore, About |
| Wallpaper panel | Choose a scenic wallpaper or device image | 2-column preview grid with selection ring, "Choose from device…" row |
| Icon pack panel | Pick themed/original/pack icons | Segmented list of modes and installed packs, reset action |
| Widget picker activity | Authenticate and place an Android widget | Centered rounded card over dimmed Home, provider list with icons/labels |
| Shortcut panel | Launch app shortcuts | Rounded card listing shortcut labels |
| Text prompt / message panels | Rename, confirmations, restore results | Compact rounded cards with clear primary action |

## Reference mapping

### Reference A — app grid home

- Full-screen scenic sunset lake wallpaper with snowy mountains, forest band and reflections → default **Lake Dusk**.
- Top-left time/date and top-right Wi-Fi/battery percentage → **StatusHeaderView** while the system status bar is hidden on Home.
- Six-column icon grid with large rounded-square icons and white labels → `PageGridView` (74 dp icons when width permits, 6 columns at ≥840 dp width, 3 rows in landscape unless more items need space).
- Grouped mini-icon folders → `FolderIconDrawable` 3×3 preview grid on dark frosted rounded square.
- Page dots → `PageIndicatorView`.
- Translucent pill dock with favorite icons, vertical divider and 3×3 App Library button → `DockView`.
- App icons: original theme for mapped apps, original Android adaptive icons elsewhere.

### Reference B — widget home + grouped All Apps

- Search pill with four-color G mark, "Search apps…", microphone/lens glyphs → `DashboardView.SearchPillView` (tapping opens local App Library search).
- Analog clock widget with numerals, minute ticks and red second hand → `ClockCard` (live time, updated by `ACTION_TIME_TICK`).
- Calendar widget with red month name, weekday headings, month navigation arrows and red today circle → `CalendarCard` (real month grid, browsable with ‹ ›, resets to current month on rebuild).
- Battery ring card with green progress ring and percentage → `BatteryCard` (live `BatteryManager` values).
- Quick Tools white card with four shortcut icons/labels (Camera, Calculator, Files, Settings preferred packages) → `QuickToolsCard` (launches the installed apps; only shows installed ones).
- Photos image card with "Photos" / "View All ›" → `PhotosCard` (shows the current wallpaper and opens the wallpaper panel).
- Storage purple glass card with usage bar and percentage → `StorageCard` (computed live from `StatFs`).
- Recent Apps light glass card → `RecentsCard` (locally launched apps only, up to 4, opens App Library from its chevron).
- Right screen: frosted indigo glass, search pill "Search apps…", chips (All, categories), 3-column category cards (2×2 icons + category label), A–Z scrubber → `AppLibraryOverlay`.
- Weather and media-player widgets from the mockup are intentionally omitted rather than faked, because the launcher has no network permission and no notification-listener service.

## Design tokens

### Colour

| Token | Light | Dark |
| --- | --- | --- |
| Panel background | `#F7F7FA` | `#1F2026` |
| Card surface | `#FFFFFF` | `#2A2C34` |
| Card border | `#14000000` | `#24FFFFFF` |
| Primary text | `#17181C` | `#F4F5F7` |
| Secondary text | `#6C6F7A` | `#A7AAB5` |
| Accent | `#1E6FE8` | `#74A9FF` |
| Destructive | `#D92B2B` | `#FF6259` |
| Field fill | `#0F000000` | `#1AFFFFFF` |
| Dock tint | `#B0F4F5F8` | `#B0212329` |
| Dock border | `#99FFFFFF` | `#2BFFFFFF` |
| App Library glass tint | `#D92A3059` (always) | `#D92A3059` (always) |
| App Library card | `#24FFFFFF` | `#24FFFFFF` |
| On-wallpaper label | `#FFFFFF` + shadow `#CC000000` | same |

Icons use individual gradients defined in `IconThemeRegistry`; exact sampled values are visible there.

### Type

- Platform sans-serif (`sans-serif`, `sans-serif-medium`, bold for page titles).
- Status line 15 sp medium; app labels 13 sp regular, max 2 lines; dock/tile labels 10.5–13.5 sp semibold/medium; panel titles 19–28 sp semibold; body 16 sp; secondary 12–14 sp; section labels 13 sp semibold.
- All text uses `sp` and wraps or ellipsizes; tiles reserve two label lines in grid measurement so large font scales grow row height.

### Spacing, shape, elevation

- Spacing scale: 4, 6, 8, 10, 12, 14, 16, 18, 22, 24 dp; grid/section paddings 44 dp on wide tablets, 34 dp medium, 28 dp at 600 dp, 16 dp compact.
- Corner radii: dock capsule ≈ 44% of height; panels 28 dp; cards 18–24 dp; folder/category cards 22 dp; icon shape ≈ 23% radius (squircle-like); buttons 20 dp pills.
- Elevation: dock 8 dp, panels 16–18 dp, widget cards none/glass borders. Shadows are restrained depth cues.

### Motion

- Panel enter: 180 ms decelerate fade + scale 0.96 → 1 + 10 dp rise; exit 130 ms.
- Pager fling/settle: 260 ms scroller; page transition standard.
- Tile/folder open: native ripple + platform drag shadow; source tile alpha 0.35 while dragging.
- All animations check system animator duration scale and become instantaneous when animations are disabled.

## Icon theme catalogue

Mapping architecture: `IconThemeRegistry` holds explicit component overrides (`BY_COMPONENT`), package mappings (`BY_PACKAGE`), LineageOS/AOSP keyword and generic fallbacks, and popular-app keyword fallbacks. Adding an icon is one map entry or one keyword; no launcher code changes. `ThemedIconDrawable` renders original gradient/light rounded squares from `ThemedCustomArt` (signature artwork) or `ThemedGlyphs` (generic vector glyphs). Work profiles receive a consistent briefcase badge.

Requested applications covered explicitly: Browser (LineageOS Jelly/compass; Chrome; Firefox; other browsers), Calculator, Calendar, Camera, ChatGPT, Clock, Files, Firefox, Flip Diving, FX File Explorer, Gallery/Photos, Google, Messages, Music, Notepad/Notes, Play Games, Play Store, Recorder, Settings, WhatsApp, YouTube. Also mapped: Phone/Dialer, Contacts, Mail/Gmail/Outlook/Proton, Maps, Drive, Calendar, Meet/Zoom, Slack/Discord/Signal/Telegram, Spotify/Netflix/Twitch/VLC/NewPipe, F-Droid/Aurora Store, Seedvault backup, LineageOS Updater, FM Radio, Backgrounds, Terminal/Termux, Shields/password managers, Books, Podcasts, Wallet apps, Cloud storage, SIM Toolkit, Emergency, Health and more. All AOSP/LineageOS packages receive a keyword-based themed icon or a generic themed system icon; unmapped user apps keep their own adaptive icon as required.

## Accessibility notes

- Every tile exposes the app name (plus "work profile") and folder count; tiles are clickable, long-clickable and focusable.
- App Library cards expose "Open <Category> category, N apps"; inner icons expose "<App>, open app".
- Dock library button exposes "Open app library"; long press opens Settings and TalkBack's long-click gesture reaches it.
- Status line describes time/date, battery percent/charging and Wi-Fi/mobile state.
- Move completion announces "Moved" via the root view.
- Destructive actions are coloured and separated; confirmations only for reset/import results.
- Minimum touch targets: 44 dp icon button, 48 dp rows/pills, 44–52 dp dock/tile icons, 48 dp recommended where space permits.
- Contrast: light panels use dark text, dark panels light text; on-wallpaper labels use shadows and top/bottom scrims.
- Hardware keyboard: focusable controls; full spatial navigation is not exhaustively tested.
