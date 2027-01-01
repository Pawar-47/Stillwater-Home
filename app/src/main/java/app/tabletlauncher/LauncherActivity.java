package app.tabletlauncher;

import android.Manifest;
import android.app.Activity;
import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.content.pm.LauncherApps.ShortcutQuery;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.provider.AlarmClock;
import android.provider.CalendarContract;
import android.provider.Settings;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONException;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.tabletlauncher.apps.AppEntry;
import app.tabletlauncher.apps.AppRepository;
import app.tabletlauncher.data.CalendarRepository;
import app.tabletlauncher.data.PhotosRepository;
import app.tabletlauncher.data.Prefs;
import app.tabletlauncher.data.RecentsStore;
import app.tabletlauncher.data.WallpaperStore;
import app.tabletlauncher.data.WeatherRepository;
import app.tabletlauncher.icons.IconLoader;
import app.tabletlauncher.icons.IconPackManager;
import app.tabletlauncher.model.BackupCodec;
import app.tabletlauncher.model.HomeItem;
import app.tabletlauncher.model.LauncherLayout;
import app.tabletlauncher.model.WidgetItem;
import app.tabletlauncher.ui.ActionSheet;
import app.tabletlauncher.ui.AppLibraryOverlay;
import app.tabletlauncher.ui.AppSwitcherOverlay;
import app.tabletlauncher.ui.BackdropCache;
import app.tabletlauncher.ui.ControlCenterOverlay;
import app.tabletlauncher.ui.DockView;
import app.tabletlauncher.ui.HomeWidgetStrip;
import app.tabletlauncher.ui.DragSource;
import app.tabletlauncher.ui.FolderPanel;
import app.tabletlauncher.ui.HomePager;
import app.tabletlauncher.ui.IconPackPanel;
import app.tabletlauncher.ui.MessagePanel;
import app.tabletlauncher.ui.PageGridView;
import app.tabletlauncher.ui.PageIndicatorView;
import app.tabletlauncher.ui.PanelDialog;
import app.tabletlauncher.ui.SettingsPanel;
import app.tabletlauncher.ui.ShortcutPanel;
import app.tabletlauncher.ui.StatusHeaderView;
import app.tabletlauncher.ui.TextPromptPanel;
import app.tabletlauncher.ui.Ui;
import app.tabletlauncher.ui.UiHost;
import app.tabletlauncher.ui.WallpaperImages;
import app.tabletlauncher.ui.WallpaperPanel;
import app.tabletlauncher.ui.WallpaperRenderer;
import app.tabletlauncher.ui.WallpaperView;
import app.tabletlauncher.ui.WidgetCardView;

/** Native, offline HOME activity: paged grid, dock, folders, App Library, widgets and backup. */
public final class LauncherActivity extends Activity implements UiHost, AppLibraryOverlay.Listener,
        SettingsPanel.Listener, WallpaperPanel.Listener, IconPackPanel.Listener, HomeWidgetStrip.Host,
        ControlCenterOverlay.Listener, AppSwitcherOverlay.Listener {

    private static final int WIDGET_HOST_ID = 0x5357;
    private static final int REQUEST_PICK_WALLPAPER = 4401;
    private static final int REQUEST_EXPORT = 4402;
    private static final int REQUEST_IMPORT = 4403;
    private static final int REQUEST_ADD_WIDGET = 4404;
    private static final int REQUEST_CALENDAR_PERMISSION = 4405;
    private static final int REQUEST_PHOTOS_PERMISSION = 4406;
    private static final String ACTION_UNINSTALL_STATUS = "app.tabletlauncher.action.UNINSTALL_STATUS";
    private static final String KEY_PAGE = "launcher_current_page";

    private Prefs prefs;
    private RecentsStore recents;
    private AppRepository appRepository;
    private LauncherApps launcherApps;
    private LauncherApps.Callback packageCallback;
    private AppWidgetHost appWidgetHost;
    private AppWidgetManager appWidgetManager;
    private IconLoader iconLoader;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private LauncherLayout layout = new LauncherLayout();
    private final List<AppEntry> apps = new ArrayList<>();
    private final Map<String, AppEntry> appIndex = new HashMap<>();
    private boolean appsLoaded;
    private boolean firstRun;
    private boolean started;
    private boolean destroyed;
    private boolean discoveryQueued;
    private boolean packageDirty;
    private boolean discoveryFailed;

    private FrameLayout root;
    private WallpaperView wallpaperView;
    private StatusHeaderView statusHeader;
    private LinearLayout contentColumn;
    private HomePager pager;
    private HomeWidgetStrip homeWidgetStrip;
    private PageIndicatorView pageIndicator;
    private DockView dockView;
    private int insetLeft;
    private int insetTop;
    private int insetRight;
    private int insetBottom;
    private int imeBottom;
    private int lastRootWidth;
    private int lastRootHeight;
    private int savedCurrentPage;

    private Bitmap customWallpaperBitmap;
    private Bitmap presetWallpaperBitmap;
    private String loadedPresetStyle;
    private String presetLoadingStyle;
    private Bitmap backdropSwatch;
    private boolean customWallpaperLoading;
    private boolean packLoadInFlight;
    private String packLoadingPackage;

    private float draftDockScale = 1f;
    private int draftDockOffsetDp;

    private AppLibraryOverlay libraryOverlay;
    private AppLibraryOverlay.Mode libraryModeCurrent;
    private String libraryFolderId;
    private boolean reopenSettingsAfterLibrary;
    private boolean reopenFolderAfterLibrary;

    private SettingsPanel settingsPanel;
    private FolderPanel folderPanel;
    private WallpaperPanel wallpaperPanel;
    private ControlCenterOverlay controlCenterOverlay;
    private AppSwitcherOverlay appSwitcherOverlay;
    private final Map<Integer, WidgetCardView> widgetCards = new HashMap<>();
    private int pendingWidgetId = -1;
    private int pendingWidgetPage;
    private BroadcastReceiver statusReceiver;
    private BroadcastReceiver uninstallReceiver;
    private int lastDayKey = -1;
    private boolean wallpaperPickerActive;
    private boolean weatherFetchInFlight;
    private boolean calendarLoadInFlight;
    private boolean photoLoadInFlight;
    private boolean calendarPermissionAsked;
    private boolean photosPermissionAsked;
    private final Set<String> knownAppKeys = new HashSet<>();
    private Bitmap photoWidgetBitmap;

    private static final class DragSession {
        final DragSource source;
        final View sourceView;
        boolean moved;
        boolean handled;
        Runnable pendingAction;

        DragSession(DragSource source, View sourceView) {
            this.source = source;
            this.sourceView = sourceView;
        }
    }

    private DragSession dragSession;

    // ---------------------------------------------------------------- lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        recents = new RecentsStore(this);
        iconLoader = new IconLoader(this);
        launcherApps = (LauncherApps) getSystemService(LAUNCHER_APPS_SERVICE);
        appRepository = new AppRepository(this);
        appWidgetHost = new AppWidgetHost(this, WIDGET_HOST_ID);
        appWidgetManager = AppWidgetManager.getInstance(this);
        registerPackageCallback();
        registerUninstallReceiver();
        knownAppKeys.addAll(prefs.knownApps());
        LauncherLayout loaded = prefs.loadLayout();
        if (loaded == null) {
            firstRun = true;
            layout = new LauncherLayout();
        } else {
            layout = loaded;
        }
        savedCurrentPage = savedInstanceState == null ? 0 : savedInstanceState.getInt(KEY_PAGE, 0);
        if (firstRun) {
            savedCurrentPage = 0;
        }
        draftDockScale = prefs.dockScale();
        draftDockOffsetDp = prefs.dockOffsetDp();
        lastDayKey = currentDayKey();
        buildRoot();
        Ui.configureWindow(this);
        hideSystemStatusBar();
        registerBackCallback();
        statusHeader.setShowClockDate(prefs.showClock());
        statusHeader.refresh();
        applyWallpaperInitial();
        rebuildHomeToPage(savedCurrentPage);
        updateDock();
    }

    private void buildRoot() {
        root = new FrameLayout(this);
        root.setId(R.id.home_root);
        root.setBackgroundColor(0xFF162635);

        wallpaperView = new WallpaperView(this);
        root.addView(wallpaperView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        View scrim = new View(this);
        scrim.setBackground(new ScrimDrawable());
        scrim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.addView(scrim, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        statusHeader = new StatusHeaderView(this);
        statusHeader.setId(R.id.status_header);
        FrameLayout.LayoutParams headerParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP);
        root.addView(statusHeader, headerParams);

        contentColumn = new LinearLayout(this);
        contentColumn.setOrientation(LinearLayout.VERTICAL);
        contentColumn.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(contentColumn, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        homeWidgetStrip = new HomeWidgetStrip(this, this);
        homeWidgetStrip.setId(R.id.home_widget_strip);

        pager = new HomePager(this);
        pager.setId(R.id.home_pager);
        pager.setHost(this);
        pager.setPageHeaderFactory(page -> buildPageHeader(page));
        pager.setOnPageChangedListener((page, count) -> {
            savedCurrentPage = page;
            if (pageIndicator != null) {
                pageIndicator.setPage(page, count);
            }
        });
        contentColumn.addView(pager, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        pageIndicator = new PageIndicatorView(this);
        pageIndicator.setId(R.id.page_indicator);
        LinearLayout.LayoutParams indicatorParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 22));
        indicatorParams.topMargin = Ui.dp(this, 2);
        indicatorParams.bottomMargin = Ui.dp(this, 8);
        contentColumn.addView(pageIndicator, indicatorParams);

        dockView = new DockView(this);
        dockView.setId(R.id.dock);
        dockView.setUiHost(this);
        LinearLayout.LayoutParams dockParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dockParams.gravity = Gravity.CENTER_HORIZONTAL;
        dockParams.bottomMargin = Ui.dp(this, draftDockOffsetDp);
        contentColumn.addView(dockView, dockParams);

        statusHeader.setClickable(true);
        statusHeader.setFocusable(true);
        statusHeader.setOnClickListener(v -> openControlCenter());
        statusHeader.setOnLongClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            openAppSwitcher();
            return true;
        });
        statusHeader.bringToFront();

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int[] values = Ui.readInsets(insets);
            insetLeft = values[0];
            insetTop = values[1];
            insetRight = values[2];
            insetBottom = values[3];
            imeBottom = values[4];
            applyInsetsToUi();
            return insets;
        });
        root.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int width = r - l;
            int height = b - t;
            if (width != lastRootWidth || height != lastRootHeight) {
                lastRootWidth = width;
                lastRootHeight = height;
                root.post(() -> {
                    if (!destroyed) {
                        updateDock();
                        if (libraryOverlay != null) {
                            libraryOverlay.setInsets(insetLeft, insetTop, insetRight, insetBottom, imeBottom);
                        }
                    }
                });
            }
        });
        setContentView(root);
        root.requestApplyInsets();
    }

    private void applyInsetsToUi() {
        if (root == null) {
            return;
        }
        int headerTop = Math.max(insetTop, Ui.dp(this, 8));
        statusHeader.setInsets(insetLeft, headerTop, insetRight);
        int width = lastRootWidth > 0 ? lastRootWidth : getResources().getDisplayMetrics().widthPixels;
        float density = Ui.density(this);
        int widthDp = Math.round((width - insetLeft - insetRight) / density);
        int horizontalPadding = widthDp >= 1000 ? 44 : widthDp >= 700 ? 34 : widthDp >= 600 ? 28 : 16;
        int topPadding = headerTop + Ui.dp(this, 50);
        contentColumn.setPadding(insetLeft + Ui.dp(this, horizontalPadding), topPadding,
                insetRight + Ui.dp(this, horizontalPadding), insetBottom + Ui.dp(this, 6));
        if (libraryOverlay != null) {
            libraryOverlay.setInsets(insetLeft, insetTop, insetRight, insetBottom, imeBottom);
        }
    }

    private void hideSystemStatusBar() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.view.WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.setSystemBarsBehavior(
                        android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(WindowInsets.Type.statusBars());
            }
        } else {
            View decor = window.getDecorView();
            decor.setSystemUiVisibility(decor.getSystemUiVisibility()
                    | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && !destroyed) {
            hideSystemStatusBar();
            if (statusHeader != null) {
                statusHeader.refresh();
            }
        }
    }

    private void registerBackCallback() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::handleBack);
        }
    }

    private void handleBack() {
        if (controlCenterOverlay != null && !controlCenterOverlay.isClosing()) {
            controlCenterOverlay.close();
            return;
        }
        if (appSwitcherOverlay != null && !appSwitcherOverlay.isClosing()) {
            appSwitcherOverlay.close();
            return;
        }
        if (libraryOverlay != null && !libraryOverlay.isClosing()) {
            libraryOverlay.close();
            return;
        }
        if (folderPanel != null && folderPanel.isShowing()) {
            folderPanel.dismiss();
            return;
        }
        if (settingsPanel != null && settingsPanel.isShowing()) {
            settingsPanel.dismiss();
            return;
        }
        if (pager != null && pager.currentPage() > 0) {
            pager.setCurrentPage(0, true);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    @SuppressLint("GestureBackNavigation") // API 33+ uses the registered OnBackInvokedCallback; this is the pre-33 path.
    public void onBackPressed() {
        handleBack();
    }

    @Override
    protected void onStart() {
        super.onStart();
        started = true;
        registerPackageCallback();
        try {
            appWidgetHost.startListening();
        } catch (Exception ignored) {
            // Host listening is best-effort.
        }
        registerStatusReceiver();
        statusHeader.refresh();
        if (homeWidgetStrip != null) {
            homeWidgetStrip.refreshDynamic();
        }
        packageDirty = false;
        discoveryFailed = false;
        startDiscovery();
        refreshHomeWidgetData();
        refreshWeatherIfNeeded(false);
        if (prefs.showRecents()) {
            updateDock();
        }
    }

    @Override
    protected void onStop() {
        started = false;
        try {
            appWidgetHost.stopListening();
        } catch (Exception ignored) {
            // Already stopped.
        }
        unregisterStatusReceiver();
        super.onStop();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_PAGE, pager == null ? savedCurrentPage : pager.currentPage());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        dismissOverlaysNow();
        if (libraryOverlay != null) {
            dismissLibraryNow();
            resetLibraryReturnFlags();
            return;
        }
        if (folderPanel != null && folderPanel.isShowing()) {
            folderPanel.dismissImmediately();
            return;
        }
        if (settingsPanel != null && settingsPanel.isShowing()) {
            settingsPanel.dismissImmediately();
            return;
        }
        if (pager != null && pager.currentPage() != 0) {
            pager.setCurrentPage(0, true);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (destroyed) {
            return;
        }
        if (root != null) {
            dismissOverlaysNow();
            if (libraryOverlay != null) {
                dismissLibraryNow();
                resetLibraryReturnFlags();
            }
            root.requestApplyInsets();
            root.post(() -> {
                if (destroyed) {
                    return;
                }
                statusHeader.setShowClockDate(prefs.showClock());
                statusHeader.refresh();
                if (homeWidgetStrip != null) {
                    homeWidgetStrip.updateConfiguration();
                    homeWidgetStrip.setPalette(Ui.isDark(this), Ui.accent(this));
                }
                applyThemeToUi(false);
                applyInsetsToUi();
                updateDock();
                rebuildHomeToPage(savedCurrentPage);
            });
        }
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_RUNNING_LOW && iconLoader != null) {
            iconLoader.clear();
        }
        if (level >= TRIM_MEMORY_MODERATE && pager != null) {
            pager.onTrimMemory();
        }
        if (level >= TRIM_MEMORY_COMPLETE) {
            releaseWallpaperMemory();
        }
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (iconLoader != null) {
            iconLoader.clear();
        }
        releaseWallpaperMemory();
    }

    private void releaseWallpaperMemory() {
        if ("custom".equals(wallpaperView.style()) && customWallpaperBitmap != null) {
            wallpaperView.setWallpaper(WallpaperRenderer.DEFAULT, null);
            customWallpaperBitmap.recycle();
            customWallpaperBitmap = null;
            Bitmap swatch = BackdropCache.fromStyle(WallpaperRenderer.DEFAULT);
            Bitmap old = backdropSwatch;
            backdropSwatch = swatch;
            if (dockView != null) {
                dockView.applyWallpaperSwatch(swatch);
            }
            if (old != null && old != swatch) {
                old.recycle();
            }
        }
    }

    @Override
    protected void onDestroy() {
        destroyed = true;
        dismissOverlaysNow();
        unregisterPackageCallback();
        unregisterUninstallReceiver();
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        if (folderPanel != null) {
            folderPanel.dismissImmediately();
            folderPanel = null;
        }
        if (wallpaperPanel != null) {
            wallpaperPanel.dismissImmediately();
            wallpaperPanel = null;
        }
        if (libraryOverlay != null) {
            dismissLibraryNow();
        }
        mainHandler.removeCallbacksAndMessages(null);
        worker.shutdownNow();
        widgetCards.clear();
        if (homeWidgetStrip != null) {
            homeWidgetStrip.setPhoto(null);
        }
        if (photoWidgetBitmap != null && !photoWidgetBitmap.isRecycled()) {
            photoWidgetBitmap.recycle();
        }
        photoWidgetBitmap = null;
        if (iconLoader != null) {
            iconLoader.clear();
        }
        if (wallpaperView != null) {
            wallpaperView.setPresetBitmap(null);
            wallpaperView.setWallpaper(WallpaperRenderer.DEFAULT, null);
        }
        if (customWallpaperBitmap != null && !customWallpaperBitmap.isRecycled()) {
            customWallpaperBitmap.recycle();
        }
        customWallpaperBitmap = null;
        if (presetWallpaperBitmap != null && !presetWallpaperBitmap.isRecycled()) {
            presetWallpaperBitmap.recycle();
        }
        presetWallpaperBitmap = null;
        loadedPresetStyle = null;
        if (backdropSwatch != null && !backdropSwatch.isRecycled()) {
            backdropSwatch.recycle();
        }
        backdropSwatch = null;
        super.onDestroy();
    }

    // ---------------------------------------------------------------- wallpaper

    private void applyWallpaperInitial() {
        String style = prefs.wallpaper();
        if ("custom".equals(style)) {
            if (WallpaperStore.hasCustom(this)) {
                setActiveWallpaper(WallpaperRenderer.DEFAULT, null);
                loadCustomWallpaperAsync();
            } else {
                prefs.setWallpaper(WallpaperRenderer.DEFAULT);
                setActiveWallpaper(WallpaperRenderer.DEFAULT, null);
                loadPresetWallpaperAsync(WallpaperRenderer.DEFAULT);
            }
        } else {
            if (!WallpaperRenderer.isPreset(style)) {
                style = WallpaperRenderer.DEFAULT;
                prefs.setWallpaper(style);
            }
            setActiveWallpaper(style, null);
            loadPresetWallpaperAsync(style);
        }
    }

    private void setActiveWallpaper(String style, Bitmap custom) {
        if (wallpaperView == null) {
            return;
        }
        wallpaperView.setWallpaper(style, custom);
        if (custom == null) {
            boolean matchesLoaded = presetWallpaperBitmap != null && style.equals(loadedPresetStyle);
            wallpaperView.setPresetBitmap(matchesLoaded ? presetWallpaperBitmap : null);
        }
        Bitmap swatch;
        if (custom != null) {
            swatch = BackdropCache.fromBitmap(custom);
        } else if (presetWallpaperBitmap != null && style.equals(loadedPresetStyle)) {
            swatch = BackdropCache.fromBitmap(presetWallpaperBitmap);
        } else {
            swatch = BackdropCache.fromStyle(style);
        }
        Bitmap old = backdropSwatch;
        backdropSwatch = swatch;
        if (dockView != null) {
            dockView.applyWallpaperSwatch(swatch);
        }
        if (old != null && old != swatch && !old.isRecycled()) {
            old.recycle();
        }
        if (homeWidgetStrip != null) {
            homeWidgetStrip.setPalette(Ui.isDark(this), Ui.accent(this));
            homeWidgetStrip.refreshDynamic();
        }
    }

    private void loadPresetWallpaperAsync(String style) {
        if (destroyed || !WallpaperRenderer.isPreset(style)) {
            return;
        }
        if (presetWallpaperBitmap != null && !presetWallpaperBitmap.isRecycled()
                && style.equals(loadedPresetStyle)) {
            return;
        }
        if (style.equals(presetLoadingStyle)) {
            return;
        }
        presetLoadingStyle = style;
        final int maxW = getResources().getDisplayMetrics().widthPixels;
        final int maxH = getResources().getDisplayMetrics().heightPixels;
        final Context appContext = getApplicationContext();
        worker.execute(() -> {
            final Bitmap loaded = WallpaperImages.load(appContext, style, maxW, maxH);
            mainHandler.post(() -> {
                if (style.equals(presetLoadingStyle)) {
                    presetLoadingStyle = null;
                }
                if (destroyed) {
                    if (loaded != null) {
                        loaded.recycle();
                    }
                    return;
                }
                if (loaded == null) {
                    return;
                }
                if ("custom".equals(prefs.wallpaper()) || !style.equals(prefs.wallpaper())) {
                    loaded.recycle();
                    return;
                }
                Bitmap oldPreset = presetWallpaperBitmap;
                presetWallpaperBitmap = loaded;
                loadedPresetStyle = style;
                if (wallpaperView != null) {
                    wallpaperView.setWallpaper(style, null);
                    wallpaperView.setPresetBitmap(loaded);
                }
                Bitmap swatch = BackdropCache.fromBitmap(loaded);
                if (swatch != null) {
                    Bitmap oldSwatch = backdropSwatch;
                    backdropSwatch = swatch;
                    if (dockView != null) {
                        dockView.applyWallpaperSwatch(swatch);
                    }
                    if (oldSwatch != null && oldSwatch != swatch && !oldSwatch.isRecycled()) {
                        oldSwatch.recycle();
                    }
                }
                if (oldPreset != null && oldPreset != loaded && !oldPreset.isRecycled()) {
                    oldPreset.recycle();
                }
                if (homeWidgetStrip != null) {
                    homeWidgetStrip.refreshDynamic();
                }
            });
        });
    }

    private void loadCustomWallpaperAsync() {
        if (customWallpaperLoading || destroyed) {
            return;
        }
        customWallpaperLoading = true;
        final int maxW = getResources().getDisplayMetrics().widthPixels;
        final int maxH = getResources().getDisplayMetrics().heightPixels;
        final Context appContext = getApplicationContext();
        worker.execute(() -> {
            final Bitmap bitmap = WallpaperStore.load(appContext, maxW, maxH);
            mainHandler.post(() -> {
                customWallpaperLoading = false;
                if (destroyed) {
                    if (bitmap != null) {
                        bitmap.recycle();
                    }
                    return;
                }
                if (bitmap == null) {
                    prefs.setWallpaper(WallpaperRenderer.DEFAULT);
                    setActiveWallpaper(WallpaperRenderer.DEFAULT, null);
                    loadPresetWallpaperAsync(WallpaperRenderer.DEFAULT);
                    return;
                }
                Bitmap old = customWallpaperBitmap;
                customWallpaperBitmap = bitmap;
                setActiveWallpaper("custom", bitmap);
                if (old != null && old != bitmap && !old.isRecycled()) {
                    old.recycle();
                }
            });
        });
    }

    private void selectPreset(String id) {
        if (!WallpaperRenderer.isPreset(id)) {
            return;
        }
        prefs.setWallpaper(id);
        setActiveWallpaper(id, null);
        loadPresetWallpaperAsync(id);
    }

    @Override
    public void onPresetSelected(String wallpaperId) {
        selectPreset(wallpaperId);
        if (wallpaperPanel != null && wallpaperPanel.isShowing()) {
            // The panel rebuilds its own selection state.
        }
    }

    private void pickWallpaperFromDevice() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            wallpaperPickerActive = true;
            startActivityForResult(intent, REQUEST_PICK_WALLPAPER);
        } catch (ActivityNotFoundException e) {
            try {
                Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
                fallback.addCategory(Intent.CATEGORY_OPENABLE);
                fallback.setType("image/*");
                wallpaperPickerActive = true;
                startActivityForResult(fallback, REQUEST_PICK_WALLPAPER);
            } catch (ActivityNotFoundException ignored) {
                wallpaperPickerActive = false;
                toast("No image picker is available.");
            }
        }
    }

    @Override
    public void onPickFromDevice() {
        pickWallpaperFromDevice();
    }

    private void handleWallpaperResult(int resultCode, Intent data) {
        wallpaperPickerActive = false;
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        final Uri uri = data.getData();
        final int maxW = getResources().getDisplayMetrics().widthPixels;
        final int maxH = getResources().getDisplayMetrics().heightPixels;
        final Context appContext = getApplicationContext();
        worker.execute(() -> {
            final Bitmap decoded = WallpaperStore.decodeFromUri(appContext, uri, maxW, maxH);
            if (decoded == null) {
                mainHandler.post(() -> {
                    if (!destroyed) {
                        toast("Could not read that image.");
                    }
                });
                return;
            }
            WallpaperStore.save(appContext, decoded);
            mainHandler.post(() -> {
                if (destroyed) {
                    decoded.recycle();
                    return;
                }
                prefs.setWallpaper("custom");
                Bitmap old = customWallpaperBitmap;
                customWallpaperBitmap = decoded;
                setActiveWallpaper("custom", decoded);
                if (old != null && old != decoded && !old.isRecycled()) {
                    old.recycle();
                }
                if (presetWallpaperBitmap != null && !presetWallpaperBitmap.isRecycled()) {
                    presetWallpaperBitmap.recycle();
                }
                presetWallpaperBitmap = null;
                loadedPresetStyle = null;
            });
        });
    }

    // ---------------------------------------------------------------- package discovery

    private void registerPackageCallback() {
        if (packageCallback != null || launcherApps == null) {
            return;
        }
        packageCallback = new LauncherApps.Callback() {
            @Override
            public void onPackageRemoved(String packageName, UserHandle user) {
                mainHandler.post(() -> onPackageEvent(packageName));
            }

            @Override
            public void onPackageAdded(String packageName, UserHandle user) {
                mainHandler.post(() -> onPackageEvent(packageName));
            }

            @Override
            public void onPackageChanged(String packageName, UserHandle user) {
                mainHandler.post(() -> onPackageEvent(packageName));
            }

            @Override
            public void onPackagesAvailable(String[] packageNames, UserHandle user, boolean replacing) {
                mainHandler.post(() -> {
                    for (String pkg : packageNames) {
                        if (iconLoader != null) {
                            iconLoader.invalidatePackage(pkg);
                        }
                    }
                    onPackageEvent(null);
                });
            }

            @Override
            public void onPackagesUnavailable(String[] packageNames, UserHandle user, boolean replacing) {
                mainHandler.post(() -> onPackageEvent(null));
            }
        };
        try {
            launcherApps.registerCallback(packageCallback);
        } catch (Exception e) {
            packageCallback = null;
        }
    }

    private void unregisterPackageCallback() {
        if (packageCallback == null || launcherApps == null) {
            return;
        }
        try {
            launcherApps.unregisterCallback(packageCallback);
        } catch (Exception ignored) {
            // Already unregistered.
        }
        packageCallback = null;
    }

    private void onPackageEvent(String packageName) {
        if (destroyed) {
            return;
        }
        if (packageName != null && iconLoader != null) {
            iconLoader.invalidatePackage(packageName);
        }
        packageDirty = true;
        if (started) {
            startDiscovery();
        }
    }

    private void startDiscovery() {
        if (discoveryQueued) {
            packageDirty = true;
            return;
        }
        discoveryQueued = true;
        worker.execute(() -> {
            final List<AppEntry> found = appRepository.discover();
            mainHandler.post(() -> {
                discoveryQueued = false;
                if (destroyed) {
                    return;
                }
                onAppsDiscovered(found);
                if (packageDirty) {
                    packageDirty = false;
                    if (started) {
                        startDiscovery();
                    }
                }
            });
        });
    }

    private void onAppsDiscovered(List<AppEntry> found) {
        boolean layoutExisted = !firstRun;
        List<AppEntry> newlyInstalled = new ArrayList<>();
        for (AppEntry app : found) {
            if (!knownAppKeys.contains(app.key)) {
                newlyInstalled.add(app);
            }
        }
        appsLoaded = true;
        apps.clear();
        apps.addAll(found);
        appIndex.clear();
        for (AppEntry app : apps) {
            appIndex.put(app.key, app);
        }
        Set<String> installedKeys = new HashSet<>(appIndex.keySet());
        if (firstRun) {
            layout = createSeededLayout();
            firstRun = false;
            savedCurrentPage = 0;
            persistLayout();
        } else {
            int removed = layout.pruneMissing(installedKeys);
            recents.prune(installedKeys);
            if (removed > 0) {
                persistLayout();
            }
        }
        if (layoutExisted && !newlyInstalled.isEmpty()) {
            boolean addedToHome = false;
            for (AppEntry app : newlyInstalled) {
                if (app.workProfile || app.packageName.equals(getPackageName())) {
                    continue;
                }
                if (layout.isAppOnHome(app.key) || layout.isAppInAnyFolder(app.key)
                        || layout.isAppInDock(app.key)) {
                    continue;
                }
                if (addNewAppToHome(app.key)) {
                    addedToHome = true;
                }
            }
            if (addedToHome) {
                persistLayout();
            }
        }
        knownAppKeys.clear();
        knownAppKeys.addAll(appIndex.keySet());
        prefs.setKnownApps(appIndex.keySet());
        pruneInvalidWidgets();
        if (libraryOverlay != null) {
            libraryOverlay.setApps(apps);
        }
        rebuildHomeToPage(savedCurrentPage);
        updateDock();
        startIconPackLoadIfNeeded();
        if (homeWidgetStrip != null) {
            homeWidgetStrip.refreshIcons();
        }
    }

    private boolean addNewAppToHome(String key) {
        for (int p = layout.pageCount() - 1; p >= 0; p--) {
            PageGridView grid = pager == null ? null : pager.gridAt(p);
            int capacity = grid != null && grid.capacity() > 0 ? grid.capacity() : 12;
            if (layout.pageItems(p).size() < capacity && layout.addAppToPage(key, p, Integer.MAX_VALUE)) {
                return true;
            }
        }
        if (layout.pageCount() < LauncherLayout.MAX_PAGES) {
            int page = layout.addPage();
            if (page >= 0 && layout.addAppToPage(key, page, Integer.MAX_VALUE)) {
                return true;
            }
        }
        return false;
    }

    private LauncherLayout createSeededLayout() {
        int pageCapacity = Math.min(12, Math.max(8, currentPageCapacity()));
        int firstCapacity = pageCapacity;
        List<String> homeKeys = new ArrayList<>();
        for (AppEntry app : apps) {
            if (app.packageName.equals(getPackageName()) || app.workProfile) {
                continue;
            }
            homeKeys.add(app.key);
        }
        LauncherLayout seeded = LauncherLayout.seed(homeKeys, firstCapacity, preferredFavoriteKeys(), 5);
        int next = Math.min(firstCapacity, homeKeys.size());
        for (int extra = 1; extra < 3 && next < homeKeys.size()
                && seeded.pageCount() < LauncherLayout.MAX_PAGES; extra++) {
            int page = seeded.addPage();
            for (int i = 0; i < pageCapacity && next < homeKeys.size(); i++, next++) {
                seeded.addAppToPage(homeKeys.get(next), page, Integer.MAX_VALUE);
            }
        }
        return seeded;
    }

    private List<String> preferredFavoriteKeys() {
        String[] priority = {
                "com.android.messaging", "com.google.android.apps.messaging", "org.lineageos.messaging",
                "com.android.mms", "com.android.dialer", "com.google.android.dialer", "org.lineageos.dialer",
                "org.lineageos.jelly", "com.android.browser", "com.android.chrome", "org.mozilla.firefox",
                "com.android.email", "com.google.android.gm", "org.lineageos.email",
                "com.android.gallery3d", "org.lineageos.gallery", "org.lineageos.glimpse",
                "com.google.android.apps.photos",
                "com.android.documentsui", "org.lineageos.documentsui", "com.google.android.documentsui",
                "com.android.camera2", "org.lineageos.aperture", "com.android.camera"
        };
        List<String> result = new ArrayList<>();
        for (String pkg : priority) {
            if (result.size() >= 5) {
                break;
            }
            for (AppEntry app : apps) {
                if (!app.workProfile && app.packageName.equals(pkg) && !result.contains(app.key)) {
                    result.add(app.key);
                    break;
                }
            }
        }
        // Fire HD tablets on LineageOS keep the same adaptive dock; fall back to any installed browser,
        // gallery, files and camera so the dock is still useful on unusual app sets.
        if (result.size() < 5) {
            String[] fallbackHints = {"browser", "jelly", "chrome", "firefox", "gallery", "photo",
                    "documentsui", "file", "camera", "settings"};
            for (String hint : fallbackHints) {
                if (result.size() >= 5) {
                    break;
                }
                for (AppEntry app : apps) {
                    if (app.workProfile || app.packageName.equals(getPackageName())
                            || result.contains(app.key)) {
                        continue;
                    }
                    String pkg = app.packageName.toLowerCase(java.util.Locale.ROOT);
                    if (pkg.contains(hint) || app.searchLabel.contains(hint)) {
                        result.add(app.key);
                        break;
                    }
                }
            }
        }
        return result;
    }

    private int currentPageCapacity() {
        int capacity = pager == null ? 18 : pager.capacity();
        if (capacity < 4) {
            capacity = 18;
        }
        return Math.min(capacity, 60);
    }

    private int availableContentWidthPx() {
        int width = lastRootWidth > 0 ? lastRootWidth : getResources().getDisplayMetrics().widthPixels;
        int widthDp = Math.round((width - insetLeft - insetRight) / Ui.density(this));
        int horizontalPadding = widthDp >= 1000 ? 44 : widthDp >= 700 ? 34 : widthDp >= 600 ? 28 : 16;
        return Math.max(1, width - insetLeft - insetRight - Ui.dp(this, horizontalPadding * 2));
    }

    private int maxFavoritesForWidth() {
        int widthDp = Math.round(availableContentWidthPx() / Ui.density(this));
        int max = Math.max(4, Math.min(LauncherLayout.MAX_DOCK_ITEMS, (widthDp - 120) / 62));
        return max;
    }

    private void persistLayout() {
        prefs.saveLayout(layout);
    }

    // ---------------------------------------------------------------- icon packs

    private void startIconPackLoadIfNeeded() {
        String mode = prefs.iconMode();
        if (!mode.startsWith("pack:")) {
            if (iconLoader.activePackPackage() != null) {
                iconLoader.setActivePack(null);
            }
            return;
        }
        final String packPackage = mode.substring("pack:".length());
        if (packPackage.equals(iconLoader.activePackPackage()) || packPackage.equals(packLoadingPackage)) {
            return;
        }
        packLoadingPackage = packPackage;
        packLoadInFlight = true;
        final List<String> components = new ArrayList<>();
        for (AppEntry app : apps) {
            components.add(app.packageName + "/" + app.className);
        }
        worker.execute(() -> {
            final IconPackManager.LoadedPack pack = iconLoader.packManager().loadPack(
                    packPackage, IconPackManager.wantedComponents(components));
            mainHandler.post(() -> {
                packLoadInFlight = false;
                if (packPackage.equals(packLoadingPackage)) {
                    packLoadingPackage = null;
                }
                if (destroyed || !prefs.iconMode().equals("pack:" + packPackage)) {
                    return;
                }
                boolean changed = iconLoader.setActivePack(pack);
                if (changed) {
                    rebuildHomeToPage(savedCurrentPage);
                    if (pack.mappedCount() == 0) {
                        toast("This icon pack has no icons for installed apps; original icons are shown.");
                    }
                }
            });
        });
    }

    @Override
    public void onSelectIconMode(String iconMode) {
        prefs.setIconMode(iconMode);
        iconLoader.clear();
        if (!iconMode.startsWith("pack:")) {
            iconLoader.setActivePack(null);
        }
        rebuildHomeToPage(savedCurrentPage);
        if (iconMode.startsWith("pack:")) {
            toast("Loading icon pack…");
            startIconPackLoadIfNeeded();
        } else if (homeWidgetStrip != null) {
            homeWidgetStrip.refreshIcons();
        }
    }

    @Override
    public void onResetIcons() {
        prefs.setIconMode("auto");
        prefs.setThemedIcons(true);
        iconLoader.setActivePack(null);
        iconLoader.clear();
        rebuildHomeToPage(savedCurrentPage);
        if (homeWidgetStrip != null) {
            homeWidgetStrip.refreshIcons();
        }
        toast("Default icons restored.");
    }

    // ---------------------------------------------------------------- home UI

    private void rebuildHome() {
        rebuildHomeToPage(savedCurrentPage);
    }

    private void rebuildHomeToPage(int requestedPage) {
        if (pager == null) {
            return;
        }
        List<List<HomeItem>> pages = new ArrayList<>();
        for (int p = 0; p < layout.pageCount(); p++) {
            pages.add(new ArrayList<>(layout.pageItems(p)));
        }
        int totalPages = pages.size() + pager.dashboardOffset();
        int page = Ui.clamp(requestedPage, 0, Math.max(0, totalPages - 1));
        savedCurrentPage = page;
        pager.setPages(pages, page);
    }

    private int pagerPageForLayout(int layoutPage) {
        return Ui.clamp(layoutPage, 0, Math.max(0, layout.pageCount() - 1)) + pager.dashboardOffset();
    }

    private int currentLayoutPage() {
        if (pager == null) {
            return 0;
        }
        int layoutPage = pager.currentPage() - pager.dashboardOffset();
        return Ui.clamp(layoutPage, 0, Math.max(0, layout.pageCount() - 1));
    }

    private int shelfLayoutPage() {
        if (pager == null) {
            return -1;
        }
        if (pager.hasDashboard() && pager.currentPage() == 0) {
            return -1;
        }
        return pager.currentPage() - pager.dashboardOffset();
    }

    private void updateDock() {
        if (dockView == null) {
            return;
        }
        List<String> favoriteKeys = new ArrayList<>();
        for (String key : layout.favorites()) {
            if (appIndex.containsKey(key)) {
                favoriteKeys.add(key);
            }
        }
        List<String> recentKeys = new ArrayList<>();
        if (prefs.showRecents()) {
            for (String key : recents.recents()) {
                if (appIndex.containsKey(key)) {
                    recentKeys.add(key);
                }
            }
        }
        int maxWidth = Math.max(Ui.dp(this, 220), availableContentWidthPx());
        dockView.setData(favoriteKeys, recentKeys, draftDockScale, maxWidth);
        updateDockBottomMargin();
    }

    private void updateDockBottomMargin() {
        if (dockView == null) {
            return;
        }
        ViewGroup.LayoutParams raw = dockView.getLayoutParams();
        if (raw instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) raw;
            params.gravity = Gravity.CENTER_HORIZONTAL;
            params.bottomMargin = Ui.dp(this, draftDockOffsetDp);
            dockView.setLayoutParams(params);
        }
    }

    private void updateWidgetShelf() {
        if (pager != null) {
            rebuildHomeToPage(savedCurrentPage);
        }
    }

    private int effectiveHomeWidgetPage() {
        int count = Math.max(1, layout.pageCount());
        return Ui.clamp(prefs.homeWidgetPage(), 0, count - 1);
    }

    /** Per-page header: the home widget row on its chosen page, plus any Android widgets on that page. */
    private View buildPageHeader(int layoutPage) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        boolean hasContent = false;
        if (prefs.showHomeWidgets() && !prefs.homeWidgetCards().isEmpty()
                && layoutPage == effectiveHomeWidgetPage()) {
            if (homeWidgetStrip.getParent() instanceof ViewGroup) {
                ((ViewGroup) homeWidgetStrip.getParent()).removeView(homeWidgetStrip);
            }
            homeWidgetStrip.setPalette(Ui.isDark(this), Ui.accent(this));
            header.addView(homeWidgetStrip, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            hasContent = true;
        }
        List<WidgetItem> widgets = layout.widgetsOnPage(layoutPage);
        if (!widgets.isEmpty()) {
            LinearLayout shelfRow = new LinearLayout(this);
            shelfRow.setOrientation(LinearLayout.HORIZONTAL);
            shelfRow.setGravity(Gravity.CENTER_VERTICAL);
            for (WidgetItem item : widgets) {
                AppWidgetProviderInfo info = null;
                try {
                    info = appWidgetManager.getAppWidgetInfo(item.widgetId);
                } catch (Exception ignored) {
                    // Handled as missing below.
                }
                if (info == null) {
                    continue;
                }
                WidgetCardView card = widgetCards.get(item.widgetId);
                if (card == null) {
                    String label = "Widget";
                    try {
                        CharSequence loaded = info.loadLabel(getPackageManager());
                        if (loaded != null && loaded.length() > 0) {
                            label = loaded.toString();
                        }
                    } catch (Exception ignored) {
                        // Keep generic label.
                    }
                    card = new WidgetCardView(this, appWidgetHost, info, item.widgetId, label,
                            Ui.dp(this, item.widthDp), Ui.dp(this, item.heightDp), widgetOptionsListener());
                    widgetCards.put(item.widgetId, card);
                }
                card.updateSize(Ui.dp(this, item.widthDp), Ui.dp(this, item.heightDp));
                if (card.getParent() instanceof ViewGroup) {
                    ((ViewGroup) card.getParent()).removeView(card);
                }
                shelfRow.addView(card);
            }
            if (shelfRow.getChildCount() > 0) {
                HorizontalScrollView shelf = new HorizontalScrollView(this);
                shelf.setHorizontalScrollBarEnabled(false);
                shelf.setVerticalScrollBarEnabled(false);
                shelf.setClipToPadding(false);
                shelf.setPadding(Ui.dp(this, 2), Ui.dp(this, 2), Ui.dp(this, 2), Ui.dp(this, 6));
                shelf.addView(shelfRow, new HorizontalScrollView.LayoutParams(
                        HorizontalScrollView.LayoutParams.WRAP_CONTENT,
                        HorizontalScrollView.LayoutParams.WRAP_CONTENT));
                header.addView(shelf, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                hasContent = true;
            }
        }
        return hasContent ? header : null;
    }

    private void removeWidgetCard(int widgetId) {
        WidgetCardView card = widgetCards.remove(widgetId);
        if (card != null && card.getParent() instanceof ViewGroup) {
            ((ViewGroup) card.getParent()).removeView(card);
        }
    }

    private void clearWidgetCards() {
        for (WidgetCardView card : widgetCards.values()) {
            if (card.getParent() instanceof ViewGroup) {
                ((ViewGroup) card.getParent()).removeView(card);
            }
        }
        widgetCards.clear();
    }

    private void safeDeleteWidgetId(int widgetId) {
        try {
            appWidgetHost.deleteAppWidgetId(widgetId);
        } catch (Exception ignored) {
            // Nothing else to clean.
        }
    }

    private void pruneInvalidWidgets() {
        boolean changed = false;
        for (WidgetItem item : new ArrayList<>(layout.widgets())) {
            AppWidgetProviderInfo info = null;
            try {
                info = appWidgetManager.getAppWidgetInfo(item.widgetId);
            } catch (Exception ignored) {
                // Treat as invalid.
            }
            if (info == null) {
                layout.removeWidget(item.widgetId);
                safeDeleteWidgetId(item.widgetId);
                removeWidgetCard(item.widgetId);
                changed = true;
            }
        }
        if (changed) {
            persistLayout();
            updateWidgetShelf();
        }
    }

    private void applyThemeToUi(boolean rebuildWidgets) {
        if (dockView != null) {
            dockView.applyTheme();
        }
        if (rebuildWidgets) {
            clearWidgetCards();
        }
        if (homeWidgetStrip != null && !rebuildWidgets) {
            homeWidgetStrip.updateConfiguration();
        }
        rebuildHomeToPage(savedCurrentPage);
        updateDock();
        if (homeWidgetStrip != null) {
            homeWidgetStrip.setPalette(Ui.isDark(this), Ui.accent(this));
            homeWidgetStrip.updateConfiguration();
            homeWidgetStrip.refreshDynamic();
        }
    }

    // ---------------------------------------------------------------- window insets / status receiver

    private void registerStatusReceiver() {
        if (statusReceiver != null) {
            return;
        }
        statusReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent == null ? null : intent.getAction();
                if (Intent.ACTION_BATTERY_CHANGED.equals(action)) {
                    int level = intent.getIntExtra("level", -1);
                    int scale = intent.getIntExtra("scale", 100);
                    int status = intent.getIntExtra("status", 0);
                    int plugged = intent.getIntExtra("plugged", 0);
                    if (level >= 0 && scale > 0) {
                        statusHeader.setCharging(plugged != 0 || status == android.os.BatteryManager.BATTERY_STATUS_CHARGING
                                || status == android.os.BatteryManager.BATTERY_STATUS_FULL);
                    }
                    statusHeader.refresh();
                    if (homeWidgetStrip != null) {
                        homeWidgetStrip.refreshDynamic();
                    }
                } else if (Intent.ACTION_TIME_TICK.equals(action)) {
                    int dayKey = currentDayKey();
                    if (dayKey != lastDayKey) {
                        lastDayKey = dayKey;
                        if (iconLoader != null) {
                            iconLoader.clear();
                        }
                        refreshHomeWidgetData();
                        rebuildHomeToPage(savedCurrentPage);
                    }
                    statusHeader.refresh();
                    if (homeWidgetStrip != null) {
                        homeWidgetStrip.refreshDynamic();
                    }
                } else {
                    statusHeader.refresh();
                }
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_TIME_TICK);
        filter.addAction(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        filter.addAction(Intent.ACTION_BATTERY_CHANGED);
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(statusReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(statusReceiver, filter);
            }
        } catch (Exception e) {
            statusReceiver = null;
        }
    }

    private void unregisterStatusReceiver() {
        if (statusReceiver == null) {
            return;
        }
        try {
            unregisterReceiver(statusReceiver);
        } catch (Exception ignored) {
            // Already unregistered.
        }
        statusReceiver = null;
    }

    private static int currentDayKey() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(Calendar.YEAR) * 1000 + calendar.get(Calendar.DAY_OF_YEAR);
    }

    // ---------------------------------------------------------------- UiHost: apps and folders

    @Override
    public IconLoader icons() {
        return iconLoader;
    }

    @Override
    public AppEntry app(String key) {
        return appIndex.get(key);
    }

    @Override
    public void launch(AppEntry app) {
        if (app == null || launcherApps == null) {
            return;
        }
        try {
            launcherApps.startMainActivity(app.info.getComponentName(), app.user, null, null);
            recents.record(app.key);
            if (prefs.showRecents()) {
                updateDock();
            }
            if (homeWidgetStrip != null) {
                homeWidgetStrip.refreshDynamic();
            }
        } catch (Exception e) {
            toast("App is unavailable.");
        }
    }

    @Override
    public void openFolder(String folderId) {
        if (folderId == null || !layout.folderExists(folderId)) {
            return;
        }
        if (folderPanel != null) {
            folderPanel.dismissImmediately();
            folderPanel = null;
        }
        FolderPanel panel = new FolderPanel(this, this, folderId);
        panel.setOnDismissListener(dialog -> {
            if (folderPanel == panel) {
                folderPanel = null;
            }
        });
        folderPanel = panel;
        try {
            panel.show();
        } catch (Exception e) {
            folderPanel = null;
        }
    }

    @Override
    public String folderTitle(String folderId) {
        return layout.folderTitle(folderId);
    }

    @Override
    public List<String> folderChildren(String folderId) {
        return layout.folderChildrenList(folderId);
    }

    @Override
    public void renameFolder(String folderId, String title) {
        if (layout.renameFolder(folderId, title)) {
            persistLayout();
            rebuildHome();
        }
    }

    @Override
    public void ungroupFolder(String folderId) {
        if (layout.dissolveFolder(folderId, currentPageCapacity())) {
            persistLayout();
            rebuildHome();
        }
    }

    @Override
    public void moveAppOutOfFolder(String folderId, String appKey) {
        if (layout.moveAppOutOfFolder(folderId, appKey, currentPageCapacity())) {
            persistLayout();
            rebuildHome();
        }
    }

    @Override
    public void reorderFolderChild(String folderId, String appKey, int toIndex) {
        if (layout.reorderFolderChild(folderId, appKey, toIndex)) {
            persistLayout();
        }
    }

    @Override
    public void pickAppsForFolder(String folderId) {
        openLibraryOverlay(AppLibraryOverlay.Mode.PICK_FOLDER, folderId, false, true);
    }

    // ---------------------------------------------------------------- UiHost: menus

    @Override
    public void openAppMenu(String appKey, String folderId) {
        final AppEntry app = appIndex.get(appKey);
        if (app == null) {
            return;
        }
        List<ActionSheet.Action> actions = new ArrayList<>();
        actions.add(ActionSheet.Action.of("Open", () -> launch(app)));
        if (folderId != null) {
            actions.add(ActionSheet.Action.of("Move out of Folder", () -> {
                moveAppOutOfFolder(folderId, appKey);
                if (folderPanel != null && folderPanel.isShowing()) {
                    if (layout.folderExists(folderId)) {
                        folderPanel.rebuild();
                    } else {
                        folderPanel.dismiss();
                    }
                }
            }));
        }
        if (layout.isAppInDock(appKey)) {
            actions.add(ActionSheet.Action.of("Remove from Dock", () -> {
                if (layout.removeFavorite(appKey)) {
                    persistLayout();
                    updateDock();
                }
            }));
        } else {
            actions.add(ActionSheet.Action.of("Add to Dock", () -> addFavoriteWithFeedback(appKey, -1)));
        }
        if (folderId == null) {
            if (layout.isAppOnHome(appKey) && !layout.isAppInAnyFolder(appKey)) {
                actions.add(ActionSheet.Action.of("Move to page…", () -> choosePageForNode(appKey, app.label, false)));
                actions.add(ActionSheet.Action.of("Remove from Home", () -> {
                    if (layout.removeAppFromHome(appKey)) {
                        persistLayout();
                        rebuildHome();
                    }
                }));
            } else if (!layout.isAppOnHome(appKey)) {
                actions.add(ActionSheet.Action.of("Add to Home", () -> addAppToHomeFromMenu(app)));
            }
        }
        actions.add(ActionSheet.Action.of("Shortcuts", () -> loadShortcuts(app)));
        actions.add(ActionSheet.Action.of("App info", () -> openAppDetails(app)));
        if (app.uninstallable) {
            actions.add(ActionSheet.Action.destructive("Uninstall", () -> uninstallApp(app)));
        }
        String subtitle = app.packageName + (app.workProfile ? " · Work profile" : "");
        new ActionSheet(this, iconLoader.iconFor(app), app.label, subtitle, actions).show();
    }

    private void addAppToHomeFromMenu(AppEntry app) {
        int page = currentLayoutPage();
        int capacity = currentPageCapacity();
        int targetPage = page;
        if (layout.pageItems(page).size() >= capacity) {
            int found = -1;
            for (int p = 0; p < layout.pageCount(); p++) {
                if (p != page && layout.pageItems(p).size() < capacity) {
                    found = p;
                    break;
                }
            }
            if (found >= 0) {
                targetPage = found;
            } else if (layout.pageCount() < LauncherLayout.MAX_PAGES) {
                targetPage = layout.addPage();
            } else {
                toast("All pages are full.");
                return;
            }
        }
        if (layout.addAppToPage(app.key, targetPage, Integer.MAX_VALUE)) {
            persistLayout();
            rebuildHomeToPage(pagerPageForLayout(targetPage));
            toast("Added to Home.");
        } else {
            toast("This app is already on Home.");
        }
    }

    @Override
    public void openFolderMenu(String folderId) {
        final String title = layout.folderTitle(folderId);
        if (title == null) {
            return;
        }
        List<String> children = layout.folderChildrenList(folderId);
        List<Drawable> previews = new ArrayList<>();
        int resolved = 0;
        for (String key : children) {
            AppEntry child = appIndex.get(key);
            if (child != null) {
                resolved++;
                if (previews.size() < 9) {
                    previews.add(iconLoader.iconFor(child));
                }
            }
        }
        Drawable icon = new app.tabletlauncher.ui.FolderIconDrawable(this, previews, Math.max(children.size(), resolved));
        List<ActionSheet.Action> actions = new ArrayList<>();
        actions.add(ActionSheet.Action.of("Open", () -> openFolder(folderId)));
        actions.add(ActionSheet.Action.of("Rename", () -> new TextPromptPanel(this, "Rename folder", title,
                "Folder name", 40, text -> {
            renameFolder(folderId, text);
        }).show()));
        actions.add(ActionSheet.Action.of("Add apps", () -> pickAppsForFolder(folderId)));
        actions.add(ActionSheet.Action.of("Move to page…", () -> choosePageForNode(folderId, title, true)));
        actions.add(ActionSheet.Action.of("Ungroup folder", () -> ungroupFolder(folderId)));
        new ActionSheet(this, icon, title, children.size() + " apps", actions).show();
    }

    private void choosePageForNode(String nodeId, String label, boolean folder) {
        List<ActionSheet.Action> actions = new ArrayList<>();
        for (int p = 0; p < layout.pageCount() && p < LauncherLayout.MAX_PAGES; p++) {
            final int target = p;
            actions.add(ActionSheet.Action.of("Page " + (p + 1), () -> {
                if (layout.moveNodeToPage(nodeId, target, Integer.MAX_VALUE)) {
                    persistLayout();
                    rebuildHomeToPage(pagerPageForLayout(target));
                }
            }));
        }
        if (layout.pageCount() < LauncherLayout.MAX_PAGES) {
            actions.add(ActionSheet.Action.of("New page", () -> {
                if (layout.moveNodeToNewPage(nodeId)) {
                    persistLayout();
                    rebuildHomeToPage(pagerPageForLayout(layout.pageCount() - 1));
                }
            }));
        }
        new ActionSheet(this, null, "Move " + label, folder ? "Folder" : "App", actions).show();
    }

    @Override
    public void openEmptyMenu(int page) {
        List<ActionSheet.Action> actions = new ArrayList<>();
        actions.add(ActionSheet.Action.of("Home settings", this::openSettingsPanel));
        actions.add(ActionSheet.Action.of("Add page", () -> {
            int index = layout.addPage();
            if (index < 0) {
                toast("Maximum number of pages reached.");
                return;
            }
            persistLayout();
            rebuildHomeToPage(pagerPageForLayout(index));
        }));
        actions.add(ActionSheet.Action.of("Choose wallpaper", this::openWallpaperPanel));
        new ActionSheet(this, null, "Home", "Page " + (page + 1), actions).show();
    }

    @Override
    public void openCustomizeMenu(int page) {
        List<ActionSheet.Action> actions = new ArrayList<>();
        actions.add(ActionSheet.Action.of("Add Android widget", this::startAddWidgetPicker));
        actions.add(ActionSheet.Action.of("Add or manage home widgets", () -> openSettingsPanel()));
        actions.add(ActionSheet.Action.of("Change wallpaper", this::openWallpaperPanel));
        actions.add(ActionSheet.Action.of("Edit pages", this::onEditPages));
        actions.add(ActionSheet.Action.of("Add page", () -> {
            int index = layout.addPage();
            if (index < 0) {
                toast("Maximum number of pages reached.");
                return;
            }
            persistLayout();
            rebuildHomeToPage(pagerPageForLayout(index));
        }));
        actions.add(ActionSheet.Action.of("Launcher settings & themes", this::openSettingsPanel));
        new ActionSheet(this, null, "Customize Home", "Page " + (page + 1), actions).show();
    }

    @Override
    public void openLibrary() {
        openLibraryOverlay(AppLibraryOverlay.Mode.BROWSE, null, false, false);
    }

    @Override
    public void openSettings() {
        openSettingsPanel();
    }

    private void openWallpaperPanel() {
        if (wallpaperPanel != null && wallpaperPanel.isShowing()) {
            return;
        }
        WallpaperPanel panel = new WallpaperPanel(this, prefs.wallpaper(), customWallpaperBitmap, this);
        panel.setOnDismissListener(d -> {
            if (wallpaperPanel == panel) {
                wallpaperPanel = null;
            }
        });
        wallpaperPanel = panel;
        panel.show();
    }

    private void openSettingsPanel() {
        if (settingsPanel != null && settingsPanel.isShowing()) {
            settingsPanel.rebuild();
            return;
        }
        draftDockScale = prefs.dockScale();
        draftDockOffsetDp = prefs.dockOffsetDp();
        SettingsPanel panel = new SettingsPanel(this, prefs, this);
        panel.setOnDismissListener(d -> {
            if (settingsPanel == panel) {
                settingsPanel = null;
                draftDockScale = prefs.dockScale();
                draftDockOffsetDp = prefs.dockOffsetDp();
                updateDock();
            }
        });
        settingsPanel = panel;
        panel.show();
    }

    private void loadShortcuts(final AppEntry app) {
        worker.execute(() -> {
            List<ShortcutInfo> found = new ArrayList<>();
            try {
                ShortcutQuery query = new ShortcutQuery();
                query.setPackage(app.packageName);
                query.setActivity(app.info.getComponentName());
                query.setQueryFlags(ShortcutQuery.FLAG_MATCH_DYNAMIC
                        | ShortcutQuery.FLAG_MATCH_PINNED | ShortcutQuery.FLAG_MATCH_MANIFEST);
                List<ShortcutInfo> result = launcherApps.getShortcuts(query, app.user);
                if (result != null) {
                    for (ShortcutInfo info : result) {
                        if (info != null && info.isEnabled()) {
                            found.add(info);
                        }
                    }
                }
            } catch (Exception ignored) {
                // Empty list handled below.
            }
            final List<ShortcutInfo> shortcuts = found;
            mainHandler.post(() -> {
                if (destroyed) {
                    return;
                }
                if (shortcuts.isEmpty()) {
                    toast("No shortcuts available for " + app.label + ".");
                    return;
                }
                new ShortcutPanel(LauncherActivity.this, iconLoader.iconFor(app), app.label, shortcuts,
                        shortcut -> launchShortcut(app, shortcut)).show();
            });
        });
    }

    private void launchShortcut(AppEntry app, ShortcutInfo shortcut) {
        try {
            launcherApps.startShortcut(app.packageName, shortcut.getId(), null, null, app.user);
            recents.record(app.key);
            if (prefs.showRecents()) {
                updateDock();
            }
        } catch (Exception e) {
            toast("Could not open shortcut.");
        }
    }

    private void openAppDetails(AppEntry app) {
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + app.packageName));
            startActivity(intent);
        } catch (Exception e) {
            toast("App info is unavailable.");
        }
    }

    private void uninstallApp(AppEntry app) {
        boolean requested = false;
        try {
            PackageInstaller installer = getPackageManager().getPackageInstaller();
            Intent status = new Intent(ACTION_UNINSTALL_STATUS).setPackage(getPackageName());
            PendingIntent pending = PendingIntent.getBroadcast(this,
                    app.packageName.hashCode() & 0x7FFFFFFF, status,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            installer.uninstall(app.packageName, pending.getIntentSender());
            requested = true;
        } catch (Exception ignored) {
            requested = false;
        }
        if (requested) {
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_UNINSTALL_PACKAGE,
                    Uri.parse("package:" + app.packageName)));
            return;
        } catch (Exception ignored) {
            // Fall through to the generic delete action.
        }
        try {
            startActivity(new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + app.packageName)));
        } catch (Exception e) {
            toast("Uninstall is unavailable.");
        }
    }

    private void registerUninstallReceiver() {
        if (uninstallReceiver != null) {
            return;
        }
        uninstallReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent == null) {
                    return;
                }
                int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS,
                        PackageInstaller.STATUS_FAILURE);
                String pkg = intent.getStringExtra(PackageInstaller.EXTRA_PACKAGE_NAME);
                if (status == PackageInstaller.STATUS_SUCCESS) {
                    if (pkg != null && iconLoader != null) {
                        iconLoader.invalidatePackage(pkg);
                    }
                    packageDirty = true;
                    if (started) {
                        startDiscovery();
                    }
                } else if (status != PackageInstaller.STATUS_FAILURE_ABORTED) {
                    toast("Could not uninstall that app.");
                }
            }
        };
        IntentFilter filter = new IntentFilter(ACTION_UNINSTALL_STATUS);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(uninstallReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(uninstallReceiver, filter);
            }
        } catch (Exception e) {
            uninstallReceiver = null;
        }
    }

    private void unregisterUninstallReceiver() {
        if (uninstallReceiver == null) {
            return;
        }
        try {
            unregisterReceiver(uninstallReceiver);
        } catch (Exception ignored) {
            // Already unregistered.
        }
        uninstallReceiver = null;
    }

    // ---------------------------------------------------------------- UiHost: drag and dock

    @Override
    public void startDrag(View sourceView, DragSource source) {
        if (sourceView == null || source == null || dragSession != null) {
            return;
        }
        DragSession session = new DragSession(source, sourceView);
        dragSession = session;
        sourceView.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
        sourceView.setAlpha(0.35f);
        ClipData data = ClipData.newPlainText("stillwater", source.nodeId == null ? "item" : source.nodeId);
        boolean started = sourceView.startDragAndDrop(data, new View.DragShadowBuilder(sourceView), source, 0);
        if (!started) {
            dragSession = null;
            sourceView.setAlpha(1f);
        }
    }

    @Override
    public void queueDrop(Runnable action) {
        if (dragSession != null) {
            dragSession.pendingAction = action;
            dragSession.handled = true;
        } else if (action != null) {
            action.run();
        }
    }

    @Override
    public void markDragMoved() {
        if (dragSession != null) {
            dragSession.moved = true;
        }
    }

    @Override
    public void dragEnded(boolean handled) {
        if (dragSession == null) {
            return;
        }
        final DragSession session = dragSession;
        dragSession = null;
        if (session.sourceView != null) {
            session.sourceView.setAlpha(1f);
        }
        if (handled && session.handled && session.pendingAction != null) {
            mainHandler.post(session.pendingAction);
        } else if (!handled && !session.moved) {
            final DragSource source = session.source;
            mainHandler.post(() -> showIdleMenu(source));
        }
    }

    private void showIdleMenu(DragSource source) {
        if (source == null || destroyed) {
            return;
        }
        if (source.kind == DragSource.Kind.HOME_ITEM) {
            if (source.folder) {
                openFolderMenu(source.nodeId);
            } else {
                openAppMenu(source.appKey, null);
            }
        } else if (source.kind == DragSource.Kind.FOLDER_ITEM) {
            openAppMenu(source.appKey, source.folderId);
        } else {
            openDockAppMenu(source.appKey);
        }
    }

    private void openDockAppMenu(String appKey) {
        AppEntry app = appIndex.get(appKey);
        if (app == null) {
            return;
        }
        int index = layout.favorites().indexOf(appKey);
        List<ActionSheet.Action> actions = new ArrayList<>();
        actions.add(ActionSheet.Action.of("Open", () -> launch(app)));
        if (index > 0) {
            actions.add(ActionSheet.Action.of("Move left", () -> {
                if (layout.moveFavoriteLeft(appKey)) {
                    persistLayout();
                    updateDock();
                }
            }));
        }
        if (index >= 0 && index < layout.favorites().size() - 1) {
            actions.add(ActionSheet.Action.of("Move right", () -> {
                if (layout.moveFavoriteRight(appKey)) {
                    persistLayout();
                    updateDock();
                }
            }));
        }
        actions.add(ActionSheet.Action.of("App info", () -> openAppDetails(app)));
        actions.add(ActionSheet.Action.destructive("Remove from Dock", () -> {
            if (layout.removeFavorite(appKey)) {
                persistLayout();
                updateDock();
            }
        }));
        new ActionSheet(this, iconLoader.iconFor(app), app.label, "Dock", actions).show();
    }

    private void addFavoriteWithFeedback(String appKey, int atIndex) {
        if (layout.isAppInDock(appKey)) {
            return;
        }
        int max = maxFavoritesForWidth();
        if (layout.addFavorite(appKey, max)) {
            if (atIndex >= 0) {
                int last = layout.favorites().size() - 1;
                layout.moveFavorite(last, Math.min(atIndex, last));
            }
            persistLayout();
            updateDock();
        } else {
            toast("Dock is full (" + max + " apps maximum).");
        }
    }

    @Override
    public boolean handleDropOnPage(DragSource source, int pageIndex, int insertIndex) {
        if (dragSession == null) {
            return false;
        }
        queueDrop(() -> {
            boolean changed = false;
            if (source.kind == DragSource.Kind.DOCK_ITEM) {
                changed = layout.addAppToPage(source.appKey, pageIndex, insertIndex);
                if (changed) {
                    layout.removeFavorite(source.appKey);
                } else if (layout.isAppOnHome(source.appKey)) {
                    changed = layout.removeFavorite(source.appKey);
                }
            } else if (source.kind == DragSource.Kind.RECENTS_ITEM) {
                changed = layout.addAppToPage(source.appKey, pageIndex, insertIndex);
            } else {
                changed = layout.moveNodeToPage(source.nodeId, pageIndex, insertIndex);
            }
            if (changed) {
                persistLayout();
                rebuildHomeToPage(pager.currentPage());
            } else {
                toast("That item could not be moved there.");
            }
        });
        return true;
    }

    @Override
    public boolean handleDropOnNode(DragSource source, String targetNodeId) {
        if (dragSession == null) {
            return false;
        }
        queueDrop(() -> {
            boolean changed = layout.dropNodeOnNode(source.nodeId, targetNodeId);
            if (changed) {
                persistLayout();
                rebuildHomeToPage(pager.currentPage());
                root.announceForAccessibility("Moved");
            } else {
                toast("These items could not be combined.");
            }
        });
        return true;
    }

    @Override
    public boolean handleDropOnFolder(DragSource source, String folderId, int index) {
        if (dragSession == null) {
            return false;
        }
        queueDrop(() -> {
            if (layout.reorderFolderChild(folderId, source.appKey, index)) {
                persistLayout();
                if (folderPanel != null && folderPanel.isShowing() && folderId.equals(folderPanel.folderId())) {
                    folderPanel.rebuild();
                }
            }
        });
        return true;
    }

    @Override
    public boolean handleDropOnDock(DragSource source, int index) {
        if (dragSession == null) {
            return false;
        }
        queueDrop(() -> {
            boolean changed = false;
            if (source.kind == DragSource.Kind.DOCK_ITEM) {
                int from = layout.favorites().indexOf(source.appKey);
                if (from >= 0) {
                    int target = Math.max(0, Math.min(index, layout.favorites().size() - 1));
                    changed = layout.moveFavorite(from, target);
                }
            } else if (source.appKey != null) {
                if (layout.isAppInDock(source.appKey)) {
                    int from = layout.favorites().indexOf(source.appKey);
                    changed = layout.moveFavorite(from, Math.max(0, Math.min(index, layout.favorites().size() - 1)));
                } else {
                    int max = maxFavoritesForWidth();
                    if (layout.addFavorite(source.appKey, max)) {
                        int last = layout.favorites().size() - 1;
                        if (index < last) {
                            layout.moveFavorite(last, Math.max(0, index));
                        }
                        changed = true;
                    } else {
                        toast("Dock is full (" + max + " apps maximum).");
                    }
                }
            }
            if (changed) {
                persistLayout();
                updateDock();
            }
        });
        return true;
    }

    @Override
    public boolean switchPageForDrag(int direction) {
        if (pager == null) {
            return false;
        }
        return pager.switchForDrag(direction);
    }

    // ---------------------------------------------------------------- library overlay

    private void openLibraryOverlay(AppLibraryOverlay.Mode mode, String folderId,
                                    boolean reopenSettings, boolean reopenFolder) {
        if (libraryOverlay != null) {
            return;
        }
        if (!appsLoaded && apps.isEmpty()) {
            toast("Still loading apps…");
            return;
        }
        libraryModeCurrent = mode;
        libraryFolderId = folderId;
        reopenSettingsAfterLibrary = reopenSettings;
        reopenFolderAfterLibrary = reopenFolder;
        String title = mode == AppLibraryOverlay.Mode.PICK_FOLDER ? "Add apps"
                : mode == AppLibraryOverlay.Mode.PICK_DOCK ? "Add to Dock" : "App Library";
        AppLibraryOverlay overlay = new AppLibraryOverlay(this, iconLoader, apps, mode, title,
                backdropSwatch, this);
        overlay.setId(R.id.library_overlay);
        libraryOverlay = overlay;
        root.addView(overlay, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        overlay.setInsets(insetLeft, insetTop, insetRight, insetBottom, imeBottom);
        overlay.showAndAnimate();
    }

    private void dismissLibraryNow() {
        if (libraryOverlay != null) {
            View overlay = libraryOverlay;
            libraryOverlay = null;
            if (overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
        }
    }

    private void resetLibraryReturnFlags() {
        reopenSettingsAfterLibrary = false;
        reopenFolderAfterLibrary = false;
        libraryFolderId = null;
    }

    @Override
    public void onLibraryClosed() {
        if (libraryOverlay == null) {
            return;
        }
        AppLibraryOverlay.Mode mode = libraryModeCurrent;
        String folder = libraryFolderId;
        boolean backToSettings = reopenSettingsAfterLibrary;
        boolean backToFolder = reopenFolderAfterLibrary;
        dismissLibraryNow();
        resetLibraryReturnFlags();
        if (mode == AppLibraryOverlay.Mode.PICK_FOLDER && backToFolder && folder != null
                && layout.folderExists(folder)) {
            openFolder(folder);
        } else if (backToSettings) {
            openSettingsPanel();
        }
    }

    @Override
    public void onLibraryAppTapped(AppEntry app, AppLibraryOverlay.Mode mode) {
        if (app == null) {
            return;
        }
        if (mode == AppLibraryOverlay.Mode.BROWSE) {
            dismissLibraryNow();
            resetLibraryReturnFlags();
            launch(app);
        } else if (mode == AppLibraryOverlay.Mode.PICK_FOLDER) {
            String folder = libraryFolderId;
            dismissLibraryNow();
            resetLibraryReturnFlags();
            boolean added = layout.addAppToFolder(folder, app.key);
            if (added) {
                persistLayout();
                rebuildHomeToPage(pager.currentPage());
            } else {
                toast("Couldn't add app: the folder is full or already has it.");
            }
            if (folder != null && layout.folderExists(folder)) {
                openFolder(folder);
            }
        } else {
            if (layout.isAppInDock(app.key)) {
                toast(app.label + " is already in the Dock.");
            } else {
                int max = maxFavoritesForWidth();
                if (layout.addFavorite(app.key, max)) {
                    persistLayout();
                    updateDock();
                    toast("Added " + app.label + " to the Dock.");
                } else {
                    toast("Dock is full (" + max + " apps maximum).");
                }
            }
        }
    }

    @Override
    public void onLibraryAppLongPressed(AppEntry app, AppLibraryOverlay.Mode mode) {
        if (app != null) {
            openAppMenu(app.key, null);
        }
    }

    @Override
    public void onLibrarySettings() {
        if (libraryOverlay == null) {
            return;
        }
        reopenSettingsAfterLibrary = true;
        libraryOverlay.close();
    }

    // ---------------------------------------------------------------- settings callbacks

    @Override
    public void onThemeSelected(String theme) {
        prefs.setTheme(theme);
        applyThemeToUi(true);
    }

    @Override
    public void onShowClockChanged(boolean show) {
        prefs.setShowClock(show);
        statusHeader.setShowClockDate(show);
        statusHeader.refresh();
    }

    @Override
    public void onThemedIconsChanged(boolean themed) {
        prefs.setThemedIcons(themed);
        iconLoader.clear();
        rebuildHomeToPage(savedCurrentPage);
    }

    @Override
    public void onWallpaperOpen() {
        openWallpaperPanel();
    }

    @Override
    public void onAccentSelected(String accent) {
        prefs.setAccent(accent);
        applyThemeToUi(true);
        if (statusHeader != null) {
            statusHeader.refresh();
        }
    }

    @Override
    public void onShowHomeWidgetsChanged(boolean show) {
        prefs.setShowHomeWidgets(show);
        rebuildHomeToPage(savedCurrentPage);
    }

    @Override
    public void onHomeWidgetPage() {
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        List<ActionSheet.Action> actions = new ArrayList<>();
        int current = effectiveHomeWidgetPage();
        for (int p = 0; p < layout.pageCount() && p < LauncherLayout.MAX_PAGES; p++) {
            final int target = p;
            actions.add(ActionSheet.Action.of("Page " + (p + 1) + (p == current ? " · current" : ""), () -> {
                prefs.setHomeWidgetPage(target);
                savedCurrentPage = pagerPageForLayout(target);
                rebuildHomeToPage(savedCurrentPage);
                toast("Home widgets moved to Page " + (target + 1) + ".");
            }));
        }
        new ActionSheet(this, null, "Home widget page",
                "The home widget row lives only on this page", actions).show();
    }

    @Override
    public void onIconScaleChanged(float scale, boolean persist) {
        if (persist) {
            prefs.setIconScale(scale);
            rebuildHomeToPage(savedCurrentPage);
        }
    }

    @Override
    public void onOpenControlCenter() {
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        openControlCenter();
    }

    @Override
    public void onOpenAppSwitcher() {
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        openAppSwitcher();
    }

    @Override
    public void onHomeWidgetCardToggled(String cardId, boolean enabled) {
        Set<String> cards = new HashSet<>(prefs.homeWidgetCards());
        if (enabled) {
            cards.add(cardId);
        } else {
            cards.remove(cardId);
        }
        prefs.setHomeWidgetCards(cards);
        applyHomeWidgetPreferences();
    }

    @Override
    public void onHomeWidgetScaleChanged(float scale, boolean persist) {
        if (persist) {
            prefs.setHomeWidgetScale(scale);
            applyHomeWidgetPreferences();
        }
    }

    @Override
    public void onShowLabelsChanged(boolean show) {
        prefs.setShowLabels(show);
        rebuildHomeToPage(savedCurrentPage);
    }

    @Override
    public void onEditPages() {
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        List<ActionSheet.Action> actions = new ArrayList<>();
        int pageCount = layout.pageCount();
        for (int p = 0; p < pageCount; p++) {
            final int page = p;
            if (p > 0) {
                actions.add(ActionSheet.Action.of("Move Page " + (p + 1) + " left", () -> {
                    if (layout.movePage(page, page - 1)) {
                        persistLayout();
                        savedCurrentPage = pagerPageForLayout(page - 1);
                        rebuildHomeToPage(savedCurrentPage);
                    }
                }));
            }
            if (p < pageCount - 1) {
                actions.add(ActionSheet.Action.of("Move Page " + (p + 1) + " right", () -> {
                    if (layout.movePage(page, page + 1)) {
                        persistLayout();
                        savedCurrentPage = pagerPageForLayout(page + 1);
                        rebuildHomeToPage(savedCurrentPage);
                    }
                }));
            }
            if (pageCount > 1) {
                actions.add(ActionSheet.Action.destructive("Delete Page " + (p + 1), () -> {
                    if (layout.removePage(page)) {
                        persistLayout();
                        savedCurrentPage = pagerPageForLayout(Math.min(page, layout.pageCount() - 1));
                        rebuildHomeToPage(savedCurrentPage);
                        toast("Page removed. Its apps are in the App Library.");
                    }
                }));
            }
        }
        if (layout.pageCount() < LauncherLayout.MAX_PAGES) {
            actions.add(ActionSheet.Action.of("Add new page", () -> {
                int index = layout.addPage();
                if (index >= 0) {
                    persistLayout();
                    savedCurrentPage = pagerPageForLayout(index);
                    rebuildHomeToPage(savedCurrentPage);
                }
            }));
        }
        new ActionSheet(this, null, "Edit Pages",
                layout.pageCount() + (layout.pageCount() == 1 ? " home page" : " home pages"), actions).show();
    }

    @Override
    public void onOpenAppSearch() {
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        openLibrary();
        if (libraryOverlay != null) {
            libraryOverlay.focusSearch();
        }
    }

    @Override
    public void onManageDock() {
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        openLibraryOverlay(AppLibraryOverlay.Mode.PICK_DOCK, null, true, false);
    }

    @Override
    public void onDockScaleChanged(float scale, boolean persist) {
        draftDockScale = Math.max(0.8f, Math.min(1.2f, scale));
        if (persist) {
            prefs.setDockScale(draftDockScale);
        }
        updateDock();
    }

    @Override
    public void onDockOffsetChanged(int offsetDp, boolean persist) {
        draftDockOffsetDp = Math.max(0, Math.min(48, offsetDp));
        if (persist) {
            prefs.setDockOffsetDp(draftDockOffsetDp);
        }
        updateDockBottomMargin();
    }

    @Override
    public void onShowRecentsChanged(boolean show) {
        prefs.setShowRecents(show);
        updateDock();
    }

    @Override
    public void onAddPage() {
        int index = layout.addPage();
        if (index < 0) {
            toast("Maximum number of pages reached.");
            return;
        }
        persistLayout();
        rebuildHomeToPage(pagerPageForLayout(index));
        toast("Page added.");
    }

    @Override
    public void onResetLayout() {
        for (WidgetItem widget : new ArrayList<>(layout.widgets())) {
            safeDeleteWidgetId(widget.widgetId);
            removeWidgetCard(widget.widgetId);
        }
        layout = createSeededLayout();
        persistLayout();
        savedCurrentPage = 0;
        rebuildHomeToPage(0);
        updateDock();
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        toast("Home layout reset.");
    }

    @Override
    public void onAddWidget() {
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        startAddWidgetPicker();
    }

    @Override
    public void onIconPacks() {
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        worker.execute(() -> {
            final List<IconPackManager.PackInfo> packs = iconLoader.packManager().listInstalledPacks();
            mainHandler.post(() -> {
                if (destroyed) {
                    return;
                }
                new IconPackPanel(LauncherActivity.this, prefs.iconMode(), packs, LauncherActivity.this).show();
            });
        });
    }

    @Override
    public void onExportLayout() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "stillwater-home-backup.json");
        try {
            startActivityForResult(intent, REQUEST_EXPORT);
        } catch (ActivityNotFoundException e) {
            toast("No document picker is available.");
        }
    }

    @Override
    public void onImportLayout() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "application/json", "text/json", "text/plain", "application/octet-stream"});
        try {
            startActivityForResult(intent, REQUEST_IMPORT);
        } catch (ActivityNotFoundException e) {
            toast("No document picker is available.");
        }
    }

    // ---------------------------------------------------------------- widgets

    private void startAddWidgetPicker() {
        if (layout.widgets().size() >= LauncherLayout.MAX_WIDGETS) {
            toast("Widget limit reached (" + LauncherLayout.MAX_WIDGETS + ").");
            return;
        }
        int id;
        try {
            id = appWidgetHost.allocateAppWidgetId();
        } catch (Exception e) {
            toast("Could not create a widget slot.");
            return;
        }
        if (id < 0) {
            toast("Could not create a widget slot.");
            return;
        }
        pendingWidgetId = id;
        pendingWidgetPage = currentLayoutPage();
        Intent intent = new Intent(this, WidgetPickerActivity.class);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        intent.putExtra(WidgetPickerActivity.EXTRA_PAGE, pendingWidgetPage);
        try {
            startActivityForResult(intent, REQUEST_ADD_WIDGET);
        } catch (Exception e) {
            pendingWidgetId = -1;
            safeDeleteWidgetId(id);
            toast("Widget picker is unavailable.");
        }
    }

    private void handleAddWidgetResult(int resultCode, Intent data) {
        int id = pendingWidgetId;
        int page = pendingWidgetPage;
        pendingWidgetId = -1;
        if (id < 0) {
            return;
        }
        if (resultCode == RESULT_OK && data != null) {
            int returnedId = data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            if (returnedId >= 0) {
                id = returnedId;
            }
            AppWidgetProviderInfo info = null;
            try {
                info = appWidgetManager.getAppWidgetInfo(id);
            } catch (Exception ignored) {
                // Resolve below.
            }
            if (info == null) {
                String flat = data.getStringExtra(WidgetPickerActivity.EXTRA_PROVIDER);
                ComponentName component = flat == null ? null : ComponentName.unflattenFromString(flat);
                if (component != null) {
                    try {
                        for (AppWidgetProviderInfo candidate : appWidgetManager.getInstalledProviders()) {
                            if (candidate.provider != null && candidate.provider.equals(component)) {
                                info = candidate;
                                break;
                            }
                        }
                    } catch (Exception ignored) {
                        // Still unresolved.
                    }
                }
            }
            if (info == null) {
                safeDeleteWidgetId(id);
                toast("Widget could not be placed.");
                return;
            }
            int widthDp = info.minWidth > 0 ? info.minWidth : 250;
            int heightDp = info.minHeight > 0 ? info.minHeight : 150;
            widthDp = Math.max(widthDp, 240);
            heightDp = Math.max(heightDp, 140);
            int contentWidthDp = Math.round(availableContentWidthPx() / Ui.density(this));
            widthDp = Math.min(widthDp, Math.max(LauncherLayout.MIN_WIDGET_WIDTH_DP, contentWidthDp - 16));
            widthDp = Math.max(LauncherLayout.MIN_WIDGET_WIDTH_DP,
                    Math.min(LauncherLayout.MAX_WIDGET_WIDTH_DP, widthDp));
            heightDp = Math.max(LauncherLayout.MIN_WIDGET_HEIGHT_DP,
                    Math.min(LauncherLayout.MAX_WIDGET_HEIGHT_DP, heightDp));
            int targetPage = Ui.clamp(page, 0, layout.pageCount() - 1);
            if (layout.addWidget(id, targetPage, widthDp, heightDp)) {
                persistLayout();
                savedCurrentPage = pagerPageForLayout(targetPage);
                rebuildHomeToPage(savedCurrentPage);
            } else {
                safeDeleteWidgetId(id);
                toast("Widget limit reached.");
            }
        } else {
            int canceledId = data == null ? id : data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            safeDeleteWidgetId(canceledId >= 0 ? canceledId : id);
        }
    }

    private WidgetCardView.OptionsListener widgetOptionsListener() {
        return new WidgetCardView.OptionsListener() {
            @Override
            public void onWidgetOptions(int widgetId) {
                LauncherActivity.this.onWidgetOptions(widgetId);
            }

            @Override
            public void onWidgetResize(int widgetId, int widthPx, int heightPx, boolean persist) {
                LauncherActivity.this.onWidgetResize(widgetId, widthPx, heightPx, persist);
            }
        };
    }

    private void onWidgetResize(int widgetId, int widthPx, int heightPx, boolean persist) {
        if (!persist) {
            return;
        }
        float density = Ui.density(this);
        int widthDp = Math.max(1, Math.round(widthPx / density));
        int heightDp = Math.max(1, Math.round(heightPx / density));
        if (layout.resizeWidget(widgetId, widthDp, heightDp)) {
            persistLayout();
            if (root != null) {
                root.post(() -> rebuildHomeToPage(savedCurrentPage));
            }
        }
    }

    private void onWidgetOptions(int widgetId) {
        WidgetItem item = layout.findWidget(widgetId);
        if (item == null) {
            return;
        }
        AppWidgetProviderInfo info = null;
        try {
            info = appWidgetManager.getAppWidgetInfo(widgetId);
        } catch (Exception ignored) {
            // Use defaults.
        }
        String label = "Widget";
        Drawable icon = null;
        if (info != null) {
            try {
                CharSequence loaded = info.loadLabel(getPackageManager());
                if (loaded != null && loaded.length() > 0) {
                    label = loaded.toString();
                }
                icon = info.loadIcon(LauncherActivity.this, getResources().getDisplayMetrics().densityDpi);
            } catch (Exception ignored) {
                // Keep defaults.
            }
        }
        final int currentWidgetId = widgetId;
        final int minWidth = info != null && info.minWidth > 0 ? Math.max(LauncherLayout.MIN_WIDGET_WIDTH_DP, info.minWidth) : 200;
        List<ActionSheet.Action> actions = new ArrayList<>();
        if (item.widthDp > Math.max(LauncherLayout.MIN_WIDGET_WIDTH_DP, minWidth)) {
            actions.add(ActionSheet.Action.of("Make narrower", () -> resizeWidget(currentWidgetId,
                    Math.max(LauncherLayout.MIN_WIDGET_WIDTH_DP, item.widthDp - 60), item.heightDp)));
        }
        if (item.widthDp < LauncherLayout.MAX_WIDGET_WIDTH_DP) {
            actions.add(ActionSheet.Action.of("Make wider", () -> resizeWidget(currentWidgetId,
                    Math.min(LauncherLayout.MAX_WIDGET_WIDTH_DP, item.widthDp + 60), item.heightDp)));
        }
        if (item.heightDp > LauncherLayout.MIN_WIDGET_HEIGHT_DP) {
            actions.add(ActionSheet.Action.of("Make shorter", () -> resizeWidget(currentWidgetId,
                    item.widthDp, Math.max(LauncherLayout.MIN_WIDGET_HEIGHT_DP, item.heightDp - 40))));
        }
        if (item.heightDp < LauncherLayout.MAX_WIDGET_HEIGHT_DP) {
            actions.add(ActionSheet.Action.of("Make taller", () -> resizeWidget(currentWidgetId,
                    item.widthDp, Math.min(LauncherLayout.MAX_WIDGET_HEIGHT_DP, item.heightDp + 40))));
        }
        if (item.page > 0) {
            actions.add(ActionSheet.Action.of("Move to previous page",
                    () -> moveWidget(currentWidgetId, item.page - 1)));
        }
        if (item.page < layout.pageCount() - 1) {
            actions.add(ActionSheet.Action.of("Move to next page",
                    () -> moveWidget(currentWidgetId, item.page + 1)));
        }
        actions.add(ActionSheet.Action.destructive("Remove widget", () -> removeWidget(currentWidgetId)));
        new ActionSheet(this, icon, label, "Widget size " + item.widthDp + " × " + item.heightDp + " dp", actions).show();
    }

    private void resizeWidget(int widgetId, int widthDp, int heightDp) {
        if (layout.resizeWidget(widgetId, widthDp, heightDp)) {
            persistLayout();
            updateWidgetShelf();
        }
    }

    private void moveWidget(int widgetId, int page) {
        if (layout.moveWidgetToPage(widgetId, page)) {
            persistLayout();
            updateWidgetShelf();
        }
    }

    private void removeWidget(int widgetId) {
        if (layout.removeWidget(widgetId) != null) {
            safeDeleteWidgetId(widgetId);
            removeWidgetCard(widgetId);
            persistLayout();
            updateWidgetShelf();
        }
    }

    // ---------------------------------------------------------------- backup and activity results

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_WALLPAPER) {
            handleWallpaperResult(resultCode, data);
        } else if (requestCode == REQUEST_EXPORT) {
            handleExportResult(resultCode, data);
        } else if (requestCode == REQUEST_IMPORT) {
            handleImportResult(resultCode, data);
        } else if (requestCode == REQUEST_ADD_WIDGET) {
            handleAddWidgetResult(resultCode, data);
        }
    }

    private void handleExportResult(int resultCode, Intent data) {
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        final Uri uri = data.getData();
        final String json;
        try {
            json = BackupCodec.export(layout, prefs.exportSettings());
        } catch (BackupCodec.BackupException e) {
            toast("Could not create the backup.");
            return;
        }
        final Context appContext = getApplicationContext();
        worker.execute(() -> {
            boolean ok = false;
            try (OutputStream out = appContext.getContentResolver().openOutputStream(uri, "wt")) {
                if (out != null) {
                    out.write(json.getBytes(StandardCharsets.UTF_8));
                    out.flush();
                    ok = true;
                }
            } catch (Exception ignored) {
                ok = false;
            }
            final boolean success = ok;
            mainHandler.post(() -> {
                if (!destroyed) {
                    toast(success ? "Backup saved." : "Could not save the backup file.");
                }
            });
        });
    }

    private void handleImportResult(int resultCode, Intent data) {
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        final Uri uri = data.getData();
        final Set<String> installedKeys = new HashSet<>(appIndex.keySet());
        final Context appContext = getApplicationContext();
        worker.execute(() -> {
            BackupCodec.Restore restore = null;
            String error = null;
            try (InputStream in = appContext.getContentResolver().openInputStream(uri)) {
                if (in == null) {
                    error = "The selected file could not be opened.";
                } else {
                    java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
                    byte[] chunk = new byte[8192];
                    int total = 0;
                    int read;
                    while ((read = in.read(chunk)) != -1) {
                        total += read;
                        if (total > 2_100_000) {
                            break;
                        }
                        buffer.write(chunk, 0, read);
                    }
                    String json = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
                    restore = BackupCodec.parseAndValidate(json, installedKeys);
                }
            } catch (BackupCodec.BackupException e) {
                error = e.getMessage();
            } catch (Exception e) {
                error = "The selected file could not be read.";
            }
            final BackupCodec.Restore result = restore;
            final String failure = error;
            mainHandler.post(() -> {
                if (destroyed) {
                    return;
                }
                if (result == null) {
                    new MessagePanel(LauncherActivity.this, "Backup not restored",
                            failure == null ? "The backup file is not valid." : failure, "Done").show();
                } else {
                    applyRestore(result);
                }
            });
        });
    }

    private void applyRestore(BackupCodec.Restore restore) {
        if (settingsPanel != null) {
            settingsPanel.dismissImmediately();
            settingsPanel = null;
        }
        if (folderPanel != null) {
            folderPanel.dismissImmediately();
            folderPanel = null;
        }
        List<Integer> removedWidgetIds = layout.replaceFromBackup(restore.layout);
        for (Integer id : removedWidgetIds) {
            if (id != null) {
                safeDeleteWidgetId(id);
                removeWidgetCard(id);
            }
        }
        prefs.importSettings(restore.settings);
        if ("custom".equals(restore.settings.wallpaper) && !WallpaperStore.hasCustom(this)) {
            prefs.setWallpaper(WallpaperRenderer.DEFAULT);
        }
        draftDockScale = prefs.dockScale();
        draftDockOffsetDp = prefs.dockOffsetDp();
        savedCurrentPage = 0;
        statusHeader.setShowClockDate(prefs.showClock());
        statusHeader.refresh();
        if (dockView != null) {
            dockView.applyTheme();
        }
        clearWidgetCards();
        persistLayout();
        applyWallpaperInitial();
        iconLoader.clear();
        iconLoader.setActivePack(null);
        if (homeWidgetStrip != null) {
            homeWidgetStrip.updateConfiguration();
            homeWidgetStrip.setPalette(Ui.isDark(this), Ui.accent(this));
        }
        rebuildHomeToPage(0);
        updateDock();
        startIconPackLoadIfNeeded();
        String message = restore.missingApps > 0
                ? "Pages, folders, dock and preferences were restored. "
                + restore.missingApps + (restore.missingApps == 1
                ? " app that is not installed was omitted." : " apps that are not installed were omitted.")
                : "Pages, folders, dock and preferences were restored.";
        new MessagePanel(this, "Backup restored", message, "Done").show();
    }

    // ---------------------------------------------------------------- home widget strip host

    @Override
    public void openWallpaperPicker() {
        dismissControlCenterNow();
        openWallpaperPanel();
    }

    @Override
    public void requestWeatherRefresh() {
        refreshWeatherIfNeeded(true);
    }

    private void applyHomeWidgetPreferences() {
        if (homeWidgetStrip != null) {
            homeWidgetStrip.updateConfiguration();
        }
        rebuildHomeToPage(savedCurrentPage);
    }

    @Override
    public void homeWidgetReordered(List<String> order) {
        prefs.setHomeWidgetOrder(order);
        if (root != null) {
            root.post(this::applyHomeWidgetPreferences);
        } else {
            applyHomeWidgetPreferences();
        }
    }

    @Override
    public void commitHomeWidgetScale(float scale) {
        prefs.setHomeWidgetScale(scale);
    }

    @Override
    public void homeWidgetLongPressed(String cardId) {
        if (cardId == null) {
            return;
        }
        final String title;
        if ("clock".equals(cardId)) {
            title = "Clock widget";
        } else if ("weather".equals(cardId)) {
            title = "Weather widget";
        } else if ("calendar".equals(cardId)) {
            title = "Calendar widget";
        } else if ("photos".equals(cardId)) {
            title = "Photos widget";
        } else {
            return;
        }
        final String id = cardId;
        final float currentScale = prefs.homeWidgetScale();
        List<ActionSheet.Action> actions = new ArrayList<>();
        if ("photos".equals(cardId)) {
            actions.add(ActionSheet.Action.of("Change wallpaper", this::openWallpaperPanel));
        }
        if (currentScale > 0.8001f) {
            actions.add(ActionSheet.Action.of("Make smaller", () -> {
                prefs.setHomeWidgetScale(currentScale - 0.1f);
                applyHomeWidgetPreferences();
            }));
        }
        if (currentScale < 1.2999f) {
            actions.add(ActionSheet.Action.of("Make larger", () -> {
                prefs.setHomeWidgetScale(currentScale + 0.1f);
                applyHomeWidgetPreferences();
            }));
        }
        actions.add(ActionSheet.Action.of("Move widget row to page…", this::onHomeWidgetPage));
        actions.add(ActionSheet.Action.of("Add or restore widgets", () -> openSettingsPanel()));
        actions.add(ActionSheet.Action.destructive("Remove widget", () -> {
            Set<String> cards = new HashSet<>(prefs.homeWidgetCards());
            cards.remove(id);
            prefs.setHomeWidgetCards(cards);
            applyHomeWidgetPreferences();
            toast("Widget removed. Add it again in Settings → Widgets.");
        }));
        new ActionSheet(this, null, title,
                "Home widget · " + Math.round(currentScale * 100) + "% size", actions).show();
    }

    private boolean launchFirstInstalled(String... packages) {
        for (String pkg : packages) {
            for (AppEntry app : apps) {
                if (!app.workProfile && app.packageName.equals(pkg)) {
                    launch(app);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void clockCardTapped() {
        if (launchFirstInstalled("com.android.deskclock", "com.google.android.deskclock",
                "org.lineageos.deskclock", "com.sec.android.app.clockpackage", "com.android.clock")) {
            return;
        }
        try {
            startActivity(new Intent(AlarmClock.ACTION_SHOW_ALARMS));
        } catch (Exception e) {
            toast("No clock app is installed.");
        }
    }

    @Override
    public void calendarCardTapped() {
        if (hasCalendarPermission()) {
            openCalendarApp();
            return;
        }
        boolean canAsk = !calendarPermissionAsked
                || shouldShowRequestPermissionRationale(Manifest.permission.READ_CALENDAR);
        if (canAsk) {
            calendarPermissionAsked = true;
            requestPermissions(new String[]{Manifest.permission.READ_CALENDAR}, REQUEST_CALENDAR_PERMISSION);
        } else {
            openCalendarApp();
        }
    }

    private void openCalendarApp() {
        if (launchFirstInstalled("com.android.calendar", "com.google.android.calendar",
                "org.lineageos.etar", "org.lineageos.calendar", "com.etar.calendar",
                "com.simplemobiletools.calendar.pro")) {
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, CalendarContract.CONTENT_URI));
        } catch (Exception e) {
            toast("No calendar app is installed.");
        }
    }

    @Override
    public void photosCardTapped() {
        if (hasPhotosPermission()) {
            openPhotosApp();
            return;
        }
        String permission = photosPermissionName();
        boolean canAsk = !photosPermissionAsked || shouldShowRequestPermissionRationale(permission);
        if (canAsk) {
            photosPermissionAsked = true;
            requestPermissions(new String[]{permission}, REQUEST_PHOTOS_PERMISSION);
        } else {
            openPhotosApp();
        }
    }

    private void openPhotosApp() {
        if (launchFirstInstalled("com.android.gallery3d", "com.google.android.apps.photos",
                "org.lineageos.glimpse", "org.lineageos.gallery", "com.simplemobiletools.gallery.pro")) {
            return;
        }
        openWallpaperPanel();
    }

    @Override
    public boolean hasCalendarPermission() {
        return checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED;
    }

    private String photosPermissionName() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return Manifest.permission.READ_MEDIA_IMAGES;
        }
        return Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    @Override
    public boolean hasPhotosPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
                    || checkSelfPermission("android.permission.READ_MEDIA_VISUAL_USER_SELECTED")
                    == PackageManager.PERMISSION_GRANTED;
        }
        return checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void refreshHomeWidgetData() {
        if (hasCalendarPermission()) {
            loadCalendarEvents();
        }
        if (hasPhotosPermission()) {
            loadLatestPhoto();
        }
    }

    private void loadCalendarEvents() {
        if (calendarLoadInFlight || destroyed) {
            return;
        }
        calendarLoadInFlight = true;
        final Context appContext = getApplicationContext();
        worker.execute(() -> {
            final List<CalendarRepository.Event> loaded = CalendarRepository.today(appContext, 4);
            mainHandler.post(() -> {
                calendarLoadInFlight = false;
                if (destroyed) {
                    return;
                }
                if (homeWidgetStrip != null) {
                    homeWidgetStrip.setCalendarEvents(loaded);
                    homeWidgetStrip.refreshDynamic();
                }
            });
        });
    }

    private void loadLatestPhoto() {
        if (photoLoadInFlight || destroyed) {
            return;
        }
        photoLoadInFlight = true;
        final Context appContext = getApplicationContext();
        worker.execute(() -> {
            final Bitmap loaded = PhotosRepository.latestThumbnail(appContext, 480);
            mainHandler.post(() -> {
                photoLoadInFlight = false;
                if (destroyed) {
                    if (loaded != null) {
                        loaded.recycle();
                    }
                    return;
                }
                Bitmap old = photoWidgetBitmap;
                photoWidgetBitmap = loaded;
                if (homeWidgetStrip != null) {
                    homeWidgetStrip.setPhoto(loaded);
                }
                if (old != null && old != loaded && !old.isRecycled()) {
                    old.recycle();
                }
            });
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALENDAR_PERMISSION) {
            if (hasCalendarPermission()) {
                loadCalendarEvents();
            } else {
                if (homeWidgetStrip != null) {
                    homeWidgetStrip.setCalendarEvents(new ArrayList<>());
                }
                toast("Calendar access was not granted.");
            }
            if (homeWidgetStrip != null) {
                homeWidgetStrip.refreshDynamic();
            }
        } else if (requestCode == REQUEST_PHOTOS_PERMISSION) {
            if (hasPhotosPermission()) {
                loadLatestPhoto();
            } else {
                toast("Photo access was not granted.");
            }
            if (homeWidgetStrip != null) {
                homeWidgetStrip.refreshDynamic();
            }
        }
    }

    // ---------------------------------------------------------------- control center and app switcher

    private void openControlCenter() {
        if (controlCenterOverlay != null) {
            return;
        }
        if (libraryOverlay != null) {
            dismissLibraryNow();
            resetLibraryReturnFlags();
        }
        if (folderPanel != null && folderPanel.isShowing()) {
            folderPanel.dismissImmediately();
            folderPanel = null;
        }
        ControlCenterOverlay overlay = new ControlCenterOverlay(this, backdropSwatch, this);
        overlay.setId(R.id.overlay_control_center);
        controlCenterOverlay = overlay;
        root.addView(overlay, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
    }

    @Override
    public void openAppSwitcher() {
        if (appSwitcherOverlay != null) {
            return;
        }
        if (controlCenterOverlay != null) {
            dismissControlCenterNow();
        }
        if (libraryOverlay != null) {
            dismissLibraryNow();
            resetLibraryReturnFlags();
        }
        List<AppEntry> recentApps = new ArrayList<>();
        for (String key : recents.recents()) {
            AppEntry app = appIndex.get(key);
            if (app != null && !recentApps.contains(app)) {
                recentApps.add(app);
            }
        }
        AppSwitcherOverlay overlay = new AppSwitcherOverlay(this, recentApps, iconLoader,
                backdropSwatch, this);
        overlay.setId(R.id.overlay_app_switcher);
        appSwitcherOverlay = overlay;
        root.addView(overlay, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        overlay.showAndAnimate();
    }

    private void dismissControlCenterNow() {
        if (controlCenterOverlay != null) {
            ControlCenterOverlay overlay = controlCenterOverlay;
            controlCenterOverlay = null;
            overlay.dismissNow();
            if (overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
        }
    }

    private void dismissAppSwitcherNow() {
        if (appSwitcherOverlay != null) {
            AppSwitcherOverlay overlay = appSwitcherOverlay;
            appSwitcherOverlay = null;
            overlay.dismissNow();
            if (overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
        }
    }

    private void dismissOverlaysNow() {
        dismissControlCenterNow();
        dismissAppSwitcherNow();
    }

    @Override
    public void onControlCenterClosed() {
        dismissControlCenterNow();
    }

    @Override
    public void onSwitcherClosed() {
        dismissAppSwitcherNow();
    }

    @Override
    public void openSystemPanel(String panel) {
        dismissControlCenterNow();
        try {
            Intent intent;
            if ("wifi".equals(panel)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    intent = new Intent(Settings.Panel.ACTION_WIFI);
                } else {
                    intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
                }
            } else if ("bluetooth".equals(panel)) {
                intent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
            } else if ("airplane".equals(panel)) {
                intent = new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS);
            } else if ("display".equals(panel)) {
                intent = new Intent(Settings.ACTION_DISPLAY_SETTINGS);
            } else {
                intent = new Intent(Settings.ACTION_SETTINGS);
            }
            startActivity(intent);
        } catch (Exception e) {
            toast("Settings are unavailable.");
        }
    }

    @Override
    public void openHomeSettings() {
        dismissControlCenterNow();
        openSettingsPanel();
    }

    @Override
    public void openAddWidget() {
        dismissControlCenterNow();
        startAddWidgetPicker();
    }

    @Override
    public void openMusicApp() {
        dismissControlCenterNow();
        if (!launchFirstInstalled("com.android.music", "org.lineageos.music", "org.lineageos.eleven",
                "org.lineageos.twelve", "com.google.android.apps.youtube.music", "com.spotify.music",
                "com.apple.android.music")) {
            toast("No music app is installed.");
        }
    }

    @Override
    public void showToast(String message) {
        toast(message);
    }

    @Override
    public void onSwitchToApp(AppEntry app) {
        dismissAppSwitcherNow();
        launch(app);
    }

    @Override
    public void onCloseAllRecents() {
        recents.clear();
        if (appSwitcherOverlay != null) {
            appSwitcherOverlay.setRecents(new ArrayList<>());
        }
        if (prefs.showRecents()) {
            updateDock();
        }
    }

    private void refreshWeatherIfNeeded(boolean force) {
        WeatherRepository.Weather cached = WeatherRepository.cached(this);
        if (!force && !WeatherRepository.isStale(cached)) {
            if (cached != null && homeWidgetStrip != null) {
                homeWidgetStrip.setWeather(cached);
            }
            return;
        }
        if (weatherFetchInFlight) {
            return;
        }
        weatherFetchInFlight = true;
        final Context appContext = getApplicationContext();
        worker.execute(() -> {
            final WeatherRepository.Weather fetched = WeatherRepository.fetch();
            if (fetched != null) {
                WeatherRepository.save(appContext, fetched);
            }
            mainHandler.post(() -> {
                weatherFetchInFlight = false;
                if (destroyed) {
                    return;
                }
                if (fetched != null) {
                    if (homeWidgetStrip != null) {
                        homeWidgetStrip.setWeather(fetched);
                    }
                } else if (force) {
                    toast("Weather is unavailable right now.");
                }
            });
        });
    }

    @Override
    public void drawCurrentWallpaper(Canvas canvas, float width, float height) {
        Bitmap custom = wallpaperView == null ? null : wallpaperView.currentBitmap();
        if (custom != null && !custom.isRecycled()) {
            int bw = custom.getWidth();
            int bh = custom.getHeight();
            float viewAspect = width / Math.max(1f, height);
            float bitmapAspect = bw / (float) bh;
            int cw;
            int ch;
            if (bitmapAspect > viewAspect) {
                ch = bh;
                cw = Math.max(1, Math.round(bh * viewAspect));
            } else {
                cw = bw;
                ch = Math.max(1, Math.round(bw / viewAspect));
            }
            int left = (bw - cw) / 2;
            int top = (bh - ch) / 2;
            Rect src = new Rect(left, top, left + cw, top + ch);
            Rect dst = new Rect(0, 0, Math.max(1, Math.round(width)), Math.max(1, Math.round(height)));
            Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
            canvas.drawBitmap(custom, src, dst, paint);
        } else {
            WallpaperRenderer.draw(canvas, width, height,
                    wallpaperView == null ? WallpaperRenderer.DEFAULT : wallpaperView.style());
        }
    }

    // ---------------------------------------------------------------- small helpers

    private void toast(String message) {
        if (!destroyed) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    private static final class ScrimDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        @Override
        public void draw(Canvas canvas) {
            int width = getBounds().width();
            int height = getBounds().height();
            if (width <= 0 || height <= 0) {
                return;
            }
            paint.setShader(new LinearGradient(0, 0, 0, height * 0.18f,
                    new int[]{0x66040A18, 0x00040A18}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, width, height * 0.18f, paint);
            paint.setShader(new LinearGradient(0, height * 0.68f, 0, height,
                    new int[]{0x00040A18, 0x5513263A}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, height * 0.68f, width, height, paint);
            paint.setShader(null);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
