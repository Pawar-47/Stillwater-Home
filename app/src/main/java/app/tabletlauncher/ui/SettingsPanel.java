package app.tabletlauncher.ui;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.tabletlauncher.data.Prefs;

/** Complete Home Settings in a single lightweight, theme-aware floating panel. */
public final class SettingsPanel extends PanelDialog {
    public interface Listener {
        void onThemeSelected(String theme);

        void onShowClockChanged(boolean show);

        void onThemedIconsChanged(boolean themed);

        void onWallpaperOpen();

        void onManageDock();

        void onDockScaleChanged(float scale, boolean persist);

        void onDockOffsetChanged(int offsetDp, boolean persist);

        void onShowRecentsChanged(boolean show);

        void onAddPage();

        void onResetLayout();

        void onAddWidget();

        void onIconPacks();

        void onExportLayout();

        void onImportLayout();

        void onAccentSelected(String accent);

        void onShowHomeWidgetsChanged(boolean show);

        void onHomeWidgetPage();

        void onIconScaleChanged(float scale, boolean persist);

        void onOpenControlCenter();

        void onOpenAppSwitcher();

        void onHomeWidgetCardToggled(String cardId, boolean enabled);

        void onHomeWidgetScaleChanged(float scale, boolean persist);

        void onShowLabelsChanged(boolean show);

        void onEditPages();

        void onOpenAppSearch();
    }

    private final Prefs prefs;
    private final Listener listener;
    private final String versionName;

    public SettingsPanel(Activity activity, Prefs prefs, Listener listener) {
        super(activity, 560, 0.88f);
        setFillHeight(true);
        this.prefs = prefs;
        this.listener = listener;
        String version = "1.0.0";
        try {
            version = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
        } catch (Exception ignored) {
            // Keep fallback.
        }
        this.versionName = version == null ? "1.0.0" : version;
        rebuild();
    }

    public void rebuild() {
        body.removeAllViews();
        body.addView(PanelUi.header(activity, "Home Settings", "Done", this::dismiss));
        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 0, 0, Ui.dp(activity, 14));
        scroll.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        // ---------------- Appearance
        content.addView(PanelUi.sectionLabel(activity, "Appearance"));
        LinearLayout appearance = PanelUi.card(activity);
        appearance.addView(themeSelector());
        appearance.addView(PanelUi.divider(activity));
        appearance.addView(accentSelector());
        appearance.addView(PanelUi.divider(activity));
        appearance.addView(iconScaleRow());
        appearance.addView(PanelUi.divider(activity));
        appearance.addView(switchRow("Show time and date", "Understated status line on Home",
                prefs.showClock(), value -> {
                    listener.onShowClockChanged(value);
                }));
        appearance.addView(PanelUi.divider(activity));
        appearance.addView(switchRow("Show app labels", "Hide names under icons for a large-icon look",
                prefs.showLabels(), value -> listener.onShowLabelsChanged(value)));
        appearance.addView(PanelUi.divider(activity));
        appearance.addView(switchRow("Themed icons", "Original icons for supported apps when no icon pack is selected",
                prefs.themedIcons(), value -> {
                    listener.onThemedIconsChanged(value);
                }));
        appearance.addView(PanelUi.divider(activity));
        String wallpaperName = "custom".equals(prefs.wallpaper()) ? "Your photo"
                : WallpaperRenderer.displayName(prefs.wallpaper());
        appearance.addView(PanelUi.row(activity, "Wallpaper", wallpaperName, listener::onWallpaperOpen));
        content.addView(appearance);

        // ---------------- Dock
        content.addView(PanelUi.sectionLabel(activity, "Dock"));
        LinearLayout dock = PanelUi.card(activity);
        dock.addView(PanelUi.row(activity, "Pin or remove apps",
                "Choose favorites shown in the floating dock", listener::onManageDock));
        dock.addView(PanelUi.divider(activity));
        final TextView scaleValue = Ui.text(activity, Math.round(prefs.dockScale() * 100f) + "%", 13.5f,
                Ui.textSecondary(activity));
        SeekBar scaleBar = new SeekBar(activity);
        scaleBar.setMax(40);
        scaleBar.setProgress(Math.round((prefs.dockScale() - 0.8f) * 100f));
        scaleBar.setContentDescription("Dock size");
        scaleBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float scale = 0.8f + progress / 100f;
                scaleValue.setText(Math.round(scale * 100f) + "%");
                if (fromUser) {
                    listener.onDockScaleChanged(scale, false);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                listener.onDockScaleChanged(0.8f + seekBar.getProgress() / 100f, true);
            }
        });
        dock.addView(PanelUi.valueSliderRow(activity, "Dock size", scaleBar, scaleValue));
        dock.addView(PanelUi.divider(activity));
        final TextView offsetValue = Ui.text(activity, prefs.dockOffsetDp() + " dp", 13.5f,
                Ui.textSecondary(activity));
        SeekBar offsetBar = new SeekBar(activity);
        offsetBar.setMax(48);
        offsetBar.setProgress(prefs.dockOffsetDp());
        offsetBar.setContentDescription("Dock bottom position");
        offsetBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                offsetValue.setText(progress + " dp");
                if (fromUser) {
                    listener.onDockOffsetChanged(progress, false);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                listener.onDockOffsetChanged(seekBar.getProgress(), true);
            }
        });
        dock.addView(PanelUi.valueSliderRow(activity, "Bottom position", offsetBar, offsetValue));
        dock.addView(PanelUi.divider(activity));
        dock.addView(switchRow("Show recent apps", "Apps you opened from this launcher, kept only on this device",
                prefs.showRecents(), value -> listener.onShowRecentsChanged(value)));
        content.addView(dock);

        // ---------------- Home
        content.addView(PanelUi.sectionLabel(activity, "Home"));
        LinearLayout home = PanelUi.card(activity);
        home.addView(PanelUi.row(activity, "App Library and search",
                "Open all apps with the Search Apps field focused", listener::onOpenAppSearch));
        home.addView(PanelUi.divider(activity));
        home.addView(PanelUi.row(activity, "Control Center",
                "Connectivity, brightness, flashlight and quick actions", listener::onOpenControlCenter));
        home.addView(PanelUi.divider(activity));
        home.addView(PanelUi.row(activity, "App switcher",
                "Switch between or close recently opened apps", listener::onOpenAppSwitcher));
        home.addView(PanelUi.divider(activity));
        home.addView(PanelUi.row(activity, "Add page", "Create an empty page for arranging apps",
                listener::onAddPage));
        home.addView(PanelUi.divider(activity));
        home.addView(PanelUi.row(activity, "Edit pages",
                "Reorder, remove, or add home pages", listener::onEditPages));
        home.addView(PanelUi.divider(activity));
        home.addView(PanelUi.row(activity, "Reset home layout",
                "Restores default pages, folders and dock apps", () -> confirmReset()));
        content.addView(home);

        // ---------------- Widgets
        content.addView(PanelUi.sectionLabel(activity, "Widgets"));
        LinearLayout widgets = PanelUi.card(activity);
        widgets.addView(switchRow("Home widget row",
                "Clock, weather, calendar and photos on one page only",
                prefs.showHomeWidgets(), value -> listener.onShowHomeWidgetsChanged(value)));
        widgets.addView(PanelUi.divider(activity));
        java.util.Set<String> enabledWidgets = prefs.homeWidgetCards();
        widgets.addView(switchRow("Clock widget", "Live analog clock, tap to open the clock app",
                enabledWidgets.contains("clock"), value -> listener.onHomeWidgetCardToggled("clock", value)));
        widgets.addView(PanelUi.divider(activity));
        widgets.addView(switchRow("Weather widget", "Cached local weather, tap to refresh",
                enabledWidgets.contains("weather"), value -> listener.onHomeWidgetCardToggled("weather", value)));
        widgets.addView(PanelUi.divider(activity));
        widgets.addView(switchRow("Calendar widget", "Today's events when calendar access is allowed",
                enabledWidgets.contains("calendar"), value -> listener.onHomeWidgetCardToggled("calendar", value)));
        widgets.addView(PanelUi.divider(activity));
        widgets.addView(switchRow("Photos widget", "Latest gallery photo or wallpaper preview",
                enabledWidgets.contains("photos"), value -> listener.onHomeWidgetCardToggled("photos", value)));
        widgets.addView(PanelUi.divider(activity));
        widgets.addView(homeWidgetScaleRow());
        widgets.addView(PanelUi.divider(activity));
        int widgetPage = Math.min(prefs.homeWidgetPage(), 11);
        widgets.addView(PanelUi.row(activity, "Home widget page",
                "Page " + (widgetPage + 1), listener::onHomeWidgetPage));
        widgets.addView(PanelUi.divider(activity));
        widgets.addView(PanelUi.row(activity, "Add widget", "Place an Android widget on the current page",
                listener::onAddWidget));
        content.addView(widgets);

        // ---------------- Icons
        content.addView(PanelUi.sectionLabel(activity, "App icons"));
        LinearLayout icons = PanelUi.card(activity);
        String mode = prefs.iconMode();
        String modeLabel;
        if (mode.startsWith("pack:")) {
            modeLabel = "Icon pack: " + mode.substring("pack:".length());
        } else if ("original".equals(mode)) {
            modeLabel = "Original app icons";
        } else {
            modeLabel = prefs.themedIcons() ? "Themed + original fallback" : "Original app icons";
        }
        icons.addView(PanelUi.row(activity, "Icon style and packs", modeLabel, listener::onIconPacks));
        content.addView(icons);

        // ---------------- Backup
        content.addView(PanelUi.sectionLabel(activity, "Backup and restore"));
        LinearLayout backup = PanelUi.card(activity);
        backup.addView(PanelUi.row(activity, "Export layout",
                "Save pages, folders, dock and preferences to a file", listener::onExportLayout));
        backup.addView(PanelUi.divider(activity));
        backup.addView(PanelUi.row(activity, "Import layout",
                "Validate a backup file before replacing anything", listener::onImportLayout));
        content.addView(backup);

        // ---------------- About
        TextView about = Ui.text(activity,
                "Stillwater Home " + versionName + " · Offline-first. Weather uses a cached HTTPS lookup; everything else stays on this tablet.",
                12.5f, Ui.textSecondary(activity));
        about.setGravity(Gravity.CENTER);
        about.setPadding(Ui.dp(activity, 24), Ui.dp(activity, 12), Ui.dp(activity, 24), Ui.dp(activity, 12));
        content.addView(about);

        body.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        if (isShowing()) {
            refreshPanelAppearance();
            refreshPanelLayout();
        }
    }

    private View themeSelector() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 12), Ui.dp(activity, 16), Ui.dp(activity, 14));
        box.addView(Ui.text(activity, "Appearance", 16f, Ui.textPrimary(activity)));
        TextView sub = Ui.text(activity, "Panels, dock tint and App Library follow this choice",
                12.5f, Ui.textSecondary(activity));
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subParams.topMargin = Ui.dp(activity, 3);
        box.addView(sub, subParams);
        LinearLayout options = new LinearLayout(activity);
        options.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams optionsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        optionsParams.topMargin = Ui.dp(activity, 12);
        String current = prefs.theme();
        String[] values = {"auto", "light", "dark"};
        String[] labels = {"Auto", "Light", "Dark"};
        for (int i = 0; i < values.length; i++) {
            boolean selected = values[i].equals(current);
            TextView button = Ui.medium(activity, labels[i], 14.5f,
                    selected ? 0xFFFFFFFF : Ui.textPrimary(activity));
            button.setGravity(Gravity.CENTER);
            button.setMinHeight(Ui.dp(activity, 40));
            button.setBackground(selected ? Ui.pressable(activity, Ui.accent(activity), 20)
                    : Ui.pressable(activity, Ui.fieldColor(activity), 20));
            button.setClickable(true);
            button.setFocusable(true);
            button.setContentDescription(labels[i] + (selected ? ", selected" : ""));
            final String value = values[i];
            button.setOnClickListener(v -> {
                if (!value.equals(prefs.theme())) {
                    listener.onThemeSelected(value);
                    refreshPanelAppearance();
                    rebuild();
                }
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, Ui.dp(activity, 40), 1f);
            if (i > 0) {
                params.leftMargin = Ui.dp(activity, 8);
            }
            options.addView(button, params);
        }
        box.addView(options, optionsParams);
        return box;
    }

    private View accentSelector() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 12), Ui.dp(activity, 16), Ui.dp(activity, 14));
        box.addView(Ui.text(activity, "Accent color", 16f, Ui.textPrimary(activity)));
        TextView sub = Ui.text(activity, "Follows the wallpaper or pick a color for controls and highlights",
                12.5f, Ui.textSecondary(activity));
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subParams.topMargin = Ui.dp(activity, 3);
        box.addView(sub, subParams);
        LinearLayout swatches = new LinearLayout(activity);
        swatches.setOrientation(LinearLayout.HORIZONTAL);
        swatches.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = Ui.dp(activity, 12);
        String current = prefs.accent();
        for (String id : Ui.ACCENT_IDS) {
            boolean selected = id.equals(current);
            int fill;
            if ("auto".equals(id)) {
                String wallpaper = prefs.wallpaper();
                fill = WallpaperRenderer.accentFor("custom".equals(wallpaper) ? WallpaperRenderer.DEFAULT : wallpaper);
            } else {
                fill = Ui.accentBase(id);
            }
            View swatch = new View(activity);
            swatch.setBackground(Ui.roundedStroke(fill, Ui.dp(activity, 19),
                    selected ? Math.max(2, Ui.dp(activity, 3f)) : Math.max(1, Ui.dp(activity, 0.8f)),
                    selected ? Ui.textPrimary(activity) : 0x33FFFFFF));
            swatch.setContentDescription(Ui.accentLabel(id) + (selected ? ", selected" : ""));
            swatch.setClickable(true);
            swatch.setFocusable(true);
            swatch.setOnClickListener(v -> {
                if (!id.equals(prefs.accent())) {
                    listener.onAccentSelected(id);
                    rebuild();
                }
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(Ui.dp(activity, 38), Ui.dp(activity, 38));
            params.rightMargin = Ui.dp(activity, 8);
            swatches.addView(swatch, params);
        }
        box.addView(swatches, rowParams);
        return box;
    }

    private View iconScaleRow() {
        final TextView value = Ui.text(activity, Math.round(prefs.iconScale() * 100f) + "%", 13.5f,
                Ui.textSecondary(activity));
        SeekBar bar = new SeekBar(activity);
        bar.setMax(30);
        bar.setProgress(Math.round((prefs.iconScale() - 0.85f) * 100f));
        bar.setContentDescription("Icon size");
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float scale = 0.85f + progress / 100f;
                value.setText(Math.round(scale * 100f) + "%");
                if (fromUser) {
                    listener.onIconScaleChanged(scale, false);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                listener.onIconScaleChanged(0.85f + seekBar.getProgress() / 100f, true);
            }
        });
        return PanelUi.valueSliderRow(activity, "App icon size", bar, value);
    }

    private View homeWidgetScaleRow() {
        final TextView value = Ui.text(activity, Math.round(prefs.homeWidgetScale() * 100f) + "%", 13.5f,
                Ui.textSecondary(activity));
        SeekBar bar = new SeekBar(activity);
        bar.setMax(50);
        bar.setProgress(Math.round((prefs.homeWidgetScale() - 0.8f) * 100f));
        bar.setContentDescription("Home widget size");
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float scale = 0.8f + progress / 100f;
                value.setText(Math.round(scale * 100f) + "%");
                if (fromUser) {
                    listener.onHomeWidgetScaleChanged(scale, false);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                listener.onHomeWidgetScaleChanged(0.8f + seekBar.getProgress() / 100f, true);
            }
        });
        return PanelUi.valueSliderRow(activity, "Home widget size", bar, value);
    }

    private View switchRow(String title, String subtitle, boolean checked, SwitchCallback callback) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Ui.dp(activity, 58));
        row.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 10), Ui.dp(activity, 14), Ui.dp(activity, 10));
        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(Ui.text(activity, title, 16f, Ui.textPrimary(activity)));
        TextView sub = Ui.text(activity, subtitle, 12.5f, Ui.textSecondary(activity));
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subParams.topMargin = Ui.dp(activity, 2);
        texts.addView(sub, subParams);
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch toggle = new Switch(activity);
        toggle.setChecked(checked);
        toggle.setContentDescription(title);
        toggle.setThumbTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{0xFFFFFFFF, 0xFFFFFFFF}));
        toggle.setTrackTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{Ui.accent(activity), Ui.color(activity, 0x33000000, 0x44FFFFFF)}));
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> callback.onChanged(isChecked));
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.toggle());
        return row;
    }

    private void confirmReset() {
        List<ActionSheet.Action> actions = new ArrayList<>();
        actions.add(ActionSheet.Action.destructive("Reset layout", () -> listener.onResetLayout()));
        new ActionSheet(activity, null, "Reset home layout?",
                "Pages, folders and dock apps return to their defaults. Installed apps are not changed.",
                actions).show();
    }

    private interface SwitchCallback {
        void onChanged(boolean value);
    }
}
