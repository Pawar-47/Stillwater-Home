package app.tabletlauncher.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.tabletlauncher.R;
import app.tabletlauncher.apps.AppCategories;
import app.tabletlauncher.apps.AppEntry;
import app.tabletlauncher.icons.IconLoader;

/**
 * Frosted App Library matching the reference: centered search pill, 4-column grouped category
 * cards (Suggestions, Productivity, Creativity, Entertainment, Social, Utilities, Games, Other),
 * category pages with an alphabetical recycled grid and an A-Z scrubber.
 */
public final class AppLibraryOverlay extends FrameLayout {
    public enum Mode { BROWSE, PICK_FOLDER, PICK_DOCK }

    public interface Listener {
        void onLibraryClosed();

        void onLibraryAppTapped(AppEntry app, Mode mode);

        void onLibraryAppLongPressed(AppEntry app, Mode mode);

        void onLibrarySettings();
    }

    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_TEXT_SECONDARY = 0xC8FFFFFF;
    private static final int COLOR_GLASS = 0x30FFFFFF;
    private static final int COLOR_GLASS_BORDER = 0x4DFFFFFF;

    private final IconLoader icons;
    private final Listener listener;
    private final Mode mode;
    private final List<AppEntry> allApps = new ArrayList<>();
    private final List<AppEntry> gridApps = new ArrayList<>();
    private final List<AppEntry> suggestionApps = new ArrayList<>();
    private final Map<String, List<AppEntry>> groups = new LinkedHashMap<>();
    private final Map<String, List<AppEntry>> cardGroups = new LinkedHashMap<>();
    private final Map<String, View> cardViews = new HashMap<>();

    private final LinearLayout panel;
    private final EditText search;
    private final GridView grid;
    private final LinearLayout emptyView;
    private final TextView emptyTitle;
    private final TextView emptySubtitle;
    private final LinearLayout categoryHeaderRow;
    private final TextView categoryTitle;
    private final ScrollView cardsScroll;
    private final LinearLayout cardsContainer;
    private final FrameLayout contentArea;
    private final AlphabetIndexView alphabetIndex;
    private final AppAdapter adapter;
    private final int iconSize;
    private final int cardColumns;
    private final int denseColumns;
    private final int panelWidthPx;

    private String query = "";
    private String openCategory;
    private boolean closing;

    public AppLibraryOverlay(Context context, IconLoader icons, List<AppEntry> apps, Mode mode,
                             String title, Bitmap swatch, Listener listener) {
        super(context);
        this.icons = icons;
        this.listener = listener;
        this.mode = mode;
        setClickable(true);
        setFocusable(true);
        setBackgroundColor(0x55000000);
        setOnClickListener(v -> close());
        allApps.addAll(apps);

        float density = Ui.density(context);
        int widthDp = Math.round(context.getResources().getDisplayMetrics().widthPixels / density);
        int panelWidthDp = Math.max(320, widthDp - 32);
        panelWidthPx = Math.round(panelWidthDp * density);
        cardColumns = panelWidthDp >= 900 ? 4 : panelWidthDp >= 640 ? 3 : panelWidthDp >= 420 ? 2 : 1;
        denseColumns = panelWidthDp >= 1000 ? 7 : panelWidthDp >= 800 ? 6 : panelWidthDp >= 560 ? 5 : 4;
        iconSize = Ui.dp(context, panelWidthDp >= 840 ? 58f : 52f);

        panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true);
        panel.setElevation(Ui.dp(context, 16));
        DockBackgroundDrawable background = new DockBackgroundDrawable();
        background.setSwatch(swatch);
        background.setAppearance(0x99262B58, 0x45FFFFFF, Ui.dp(context, 32), Math.max(1f, density));
        panel.setBackground(background);
        panel.setPadding(Ui.dp(context, 20), Ui.dp(context, 8), Ui.dp(context, 16), Ui.dp(context, 10));
        addView(panel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // Top bar: centered translucent search pill + subtle close control.
        FrameLayout topBar = new FrameLayout(context);
        LinearLayout.LayoutParams topBarParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(context, 54));
        topBarParams.topMargin = Ui.dp(context, 4);
        topBarParams.bottomMargin = Ui.dp(context, 6);
        panel.addView(topBar, topBarParams);

        LinearLayout searchBox = new LinearLayout(context);
        searchBox.setOrientation(LinearLayout.HORIZONTAL);
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        searchBox.setBackground(Ui.roundedStroke(0x4D050A1C, Ui.dp(context, 25),
                Math.max(1, Ui.dp(context, 0.7f)), 0x45FFFFFF));
        searchBox.setPadding(Ui.dp(context, 16), 0, Ui.dp(context, 6), 0);
        ImageView searchIcon = new ImageView(context);
        searchIcon.setImageResource(R.drawable.ic_search);
        searchIcon.setImageTintList(ColorStateList.valueOf(COLOR_TEXT));
        searchIcon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        searchBox.addView(searchIcon, new LinearLayout.LayoutParams(Ui.dp(context, 20), Ui.dp(context, 20)));
        search = new EditText(context);
        search.setId(R.id.library_search);
        search.setBackground(null);
        search.setHint("Search Apps");
        search.setTextColor(COLOR_TEXT);
        search.setHintTextColor(COLOR_TEXT_SECONDARY);
        search.setTextSize(16.5f);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        search.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        search.setPadding(Ui.dp(context, 10), 0, Ui.dp(context, 6), 0);
        search.setContentDescription("Search Apps");
        searchBox.addView(search, new LinearLayout.LayoutParams(0, Ui.dp(context, 50), 1f));
        ImageView clear = new ImageView(context);
        clear.setImageResource(R.drawable.ic_close);
        clear.setImageTintList(ColorStateList.valueOf(COLOR_TEXT_SECONDARY));
        clear.setPadding(Ui.dp(context, 9), Ui.dp(context, 9), Ui.dp(context, 9), Ui.dp(context, 9));
        clear.setBackground(Ui.pressableTransparent(context, 18));
        clear.setContentDescription("Clear search");
        clear.setClickable(true);
        clear.setVisibility(GONE);
        searchBox.addView(clear, new LinearLayout.LayoutParams(Ui.dp(context, 36), Ui.dp(context, 36)));
        FrameLayout.LayoutParams searchParams;
        if (panelWidthDp >= 600) {
            int pillWidth = Math.min(Ui.dp(context, 720), Math.round(panelWidthPx * 0.68f));
            searchParams = new FrameLayout.LayoutParams(pillWidth, Ui.dp(context, 50), Gravity.CENTER);
        } else {
            searchParams = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, Ui.dp(context, 50), Gravity.CENTER_VERTICAL);
            searchParams.leftMargin = Ui.dp(context, 8);
            searchParams.rightMargin = Ui.dp(context, 98);
        }
        topBar.addView(searchBox, searchParams);

        ImageView settings = new ImageView(context);
        settings.setId(R.id.library_settings);
        settings.setImageResource(R.drawable.ic_settings);
        settings.setImageTintList(ColorStateList.valueOf(COLOR_TEXT));
        settings.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        settings.setPadding(Ui.dp(context, 10), Ui.dp(context, 10), Ui.dp(context, 10), Ui.dp(context, 10));
        settings.setBackground(Ui.pressableTransparent(context, 21));
        settings.setContentDescription("Launcher settings");
        settings.setClickable(true);
        settings.setFocusable(true);
        settings.setOnClickListener(v -> {
            if (listener != null) {
                listener.onLibrarySettings();
            }
        });
        FrameLayout.LayoutParams settingsParams = new FrameLayout.LayoutParams(
                Ui.dp(context, 42), Ui.dp(context, 42), Gravity.END | Gravity.CENTER_VERTICAL);
        settingsParams.rightMargin = Ui.dp(context, 46);
        topBar.addView(settings, settingsParams);

        ImageView close = new ImageView(context);
        close.setId(R.id.library_close);
        close.setImageResource(R.drawable.ic_close);
        close.setImageTintList(ColorStateList.valueOf(COLOR_TEXT));
        close.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        close.setPadding(Ui.dp(context, 10), Ui.dp(context, 10), Ui.dp(context, 10), Ui.dp(context, 10));
        close.setBackground(Ui.pressableTransparent(context, 21));
        close.setContentDescription("Close App Library");
        close.setClickable(true);
        close.setFocusable(true);
        close.setOnClickListener(v -> close());
        FrameLayout.LayoutParams closeParams = new FrameLayout.LayoutParams(
                Ui.dp(context, 42), Ui.dp(context, 42), Gravity.END | Gravity.CENTER_VERTICAL);
        topBar.addView(close, closeParams);

        // Category title row with back button, shown while a category page is open.
        categoryHeaderRow = new LinearLayout(context);
        categoryHeaderRow.setOrientation(LinearLayout.HORIZONTAL);
        categoryHeaderRow.setGravity(Gravity.CENTER_VERTICAL);
        categoryHeaderRow.setPadding(Ui.dp(context, 8), 0, Ui.dp(context, 8), Ui.dp(context, 8));
        categoryHeaderRow.setVisibility(GONE);
        TextView back = Ui.medium(context, "‹  App Library", 14.5f, COLOR_TEXT);
        back.setGravity(Gravity.CENTER);
        back.setMinHeight(Ui.dp(context, 42));
        back.setPadding(Ui.dp(context, 14), Ui.dp(context, 8), Ui.dp(context, 14), Ui.dp(context, 8));
        back.setBackground(glassPressable(context, 0x3DFFFFFF, 19, COLOR_GLASS_BORDER));
        back.setClickable(true);
        back.setFocusable(true);
        back.setOnClickListener(v -> {
            openCategory = null;
            refreshContent();
        });
        categoryHeaderRow.addView(back);
        categoryTitle = Ui.semibold(context, "", 23f, COLOR_TEXT);
        categoryTitle.setMaxLines(1);
        categoryTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.leftMargin = Ui.dp(context, 12);
        categoryHeaderRow.addView(categoryTitle, titleParams);
        panel.addView(categoryHeaderRow);

        // Content area: grouped cards, category/search grid, empty state and A-Z scrubber.
        contentArea = new FrameLayout(context);
        panel.addView(contentArea, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        cardsScroll = new ScrollView(context);
        cardsScroll.setVerticalScrollBarEnabled(false);
        cardsScroll.setClipToPadding(false);
        cardsScroll.setPadding(0, Ui.dp(context, 4), Ui.dp(context, 26), Ui.dp(context, 20));
        cardsContainer = new LinearLayout(context);
        cardsContainer.setOrientation(LinearLayout.VERTICAL);
        cardsScroll.addView(cardsContainer, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        contentArea.addView(cardsScroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        grid = new GridView(context);
        grid.setId(R.id.library_grid);
        grid.setNumColumns(denseColumns);
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setVerticalSpacing(Ui.dp(context, 2));
        grid.setHorizontalSpacing(0);
        grid.setSelector(new android.graphics.drawable.ColorDrawable(0));
        grid.setVerticalScrollBarEnabled(false);
        grid.setClipToPadding(false);
        grid.setPadding(Ui.dp(context, 2), Ui.dp(context, 4), Ui.dp(context, 24), Ui.dp(context, 14));
        grid.setVisibility(GONE);
        adapter = new AppAdapter();
        grid.setAdapter(adapter);
        contentArea.addView(grid, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        emptyView = new LinearLayout(context);
        emptyView.setId(R.id.library_empty);
        emptyView.setOrientation(LinearLayout.VERTICAL);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPadding(Ui.dp(context, 26), Ui.dp(context, 36), Ui.dp(context, 26), Ui.dp(context, 36));
        emptyView.setClickable(true);
        emptyView.setVisibility(GONE);
        emptyTitle = Ui.medium(context, "", 17.5f, COLOR_TEXT);
        emptyTitle.setGravity(Gravity.CENTER);
        emptyView.addView(emptyTitle);
        emptySubtitle = Ui.text(context, "", 14f, COLOR_TEXT_SECONDARY);
        emptySubtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = Ui.dp(context, 6);
        emptyView.addView(emptySubtitle, subtitleParams);
        contentArea.addView(emptyView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        alphabetIndex = new AlphabetIndexView(context, this::jumpToLetter);
        FrameLayout.LayoutParams indexParams = new FrameLayout.LayoutParams(
                Ui.dp(context, 28), FrameLayout.LayoutParams.MATCH_PARENT, Gravity.END | Gravity.TOP);
        contentArea.addView(alphabetIndex, indexParams);

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                clear.setVisibility(s.length() > 0 ? VISIBLE : GONE);
                query = AppEntry.normalize(s.toString());
                refreshContent();
            }
        });
        clear.setOnClickListener(v -> search.setText(""));
        rebuildAll();
    }

    private Drawable glassPressable(Context context, int fill, float radiusDp, int border) {
        GradientDrawable content = Ui.roundedStroke(fill, Ui.dp(context, radiusDp),
                Math.max(1, Ui.dp(context, 0.7f)), border);
        return new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), content,
                Ui.rounded(0xFFFFFFFF, Ui.dp(context, radiusDp)));
    }

    public Mode mode() {
        return mode;
    }

    /** Refreshes installed apps while preserving the current search and navigation. */
    public void setApps(List<AppEntry> apps) {
        allApps.clear();
        if (apps != null) {
            allApps.addAll(apps);
        }
        rebuildAll();
    }

    private void rebuildAll() {
        groups.clear();
        groups.putAll(AppCategories.group(allApps));
        suggestionApps.clear();
        suggestionApps.addAll(buildSuggestions());
        cardGroups.clear();
        if (!suggestionApps.isEmpty()) {
            cardGroups.put(AppCategories.SUGGESTIONS, suggestionApps);
        }
        cardGroups.putAll(groups);
        if (openCategory != null && !cardGroups.containsKey(openCategory)) {
            openCategory = null;
        }
        rebuildCards();
        refreshContent();
    }

    private List<AppEntry> buildSuggestions() {
        List<AppEntry> result = new ArrayList<>();
        String[][] priority = {
                {"com.android.messaging", "com.google.android.apps.messaging", "org.lineageos.messaging", "com.android.mms"},
                {"com.android.vending", "com.amazon.venezia"},
                {"org.lineageos.jelly", "com.amazon.cloud9", "com.android.browser", "com.android.chrome", "org.mozilla.firefox"},
                {"com.google.android.gm", "com.android.email", "org.lineageos.email", "com.microsoft.office.outlook"},
                {"com.android.gallery3d", "com.amazon.photos", "org.lineageos.glimpse", "org.lineageos.gallery", "com.google.android.apps.photos"},
                {"com.android.dialer", "com.google.android.dialer", "org.lineageos.dialer", "com.android.phone"},
                {"com.android.camera2", "com.amazon.camera", "org.lineageos.aperture", "com.android.camera"},
                {"com.android.documentsui", "org.lineageos.documentsui", "com.google.android.documentsui"},
                {"com.android.deskclock", "com.amazon.clock", "com.google.android.deskclock", "org.lineageos.deskclock"},
                {"com.android.calculator2", "com.amazon.calculator", "com.google.android.calculator", "org.lineageos.calculator"},
                {"com.android.settings", "com.amazon.tv.settings", "com.amazon.tv.settings.v2"}
        };
        for (String[] packages : priority) {
            if (result.size() >= 4) {
                break;
            }
            for (String pkg : packages) {
                AppEntry match = null;
                for (AppEntry app : allApps) {
                    if (app.packageName.equals(pkg)) {
                        match = app;
                        if (!app.workProfile) {
                            break;
                        }
                    }
                }
                if (match != null && !result.contains(match)) {
                    result.add(match);
                    break;
                }
            }
        }
        for (AppEntry app : allApps) {
            if (result.size() >= 4) {
                break;
            }
            if (!result.contains(app)) {
                result.add(app);
            }
        }
        return result;
    }

    private void rebuildCards() {
        Context context = getContext();
        cardsContainer.removeAllViews();
        cardViews.clear();
        List<Map.Entry<String, List<AppEntry>>> entries = new ArrayList<>(cardGroups.entrySet());
        int index = 0;
        while (index < entries.size()) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.TOP);
            for (int col = 0; col < cardColumns; col++) {
                LinearLayout.LayoutParams slot = new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                slot.setMargins(Ui.dp(context, 5), Ui.dp(context, 6), Ui.dp(context, 5), Ui.dp(context, 6));
                if (index < entries.size()) {
                    Map.Entry<String, List<AppEntry>> entry = entries.get(index++);
                    String category = entry.getKey();
                    View card = makeCategoryCard(category, entry.getValue());
                    cardViews.put(category, card);
                    row.addView(card, slot);
                } else {
                    View spacer = new View(context);
                    spacer.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
                    row.addView(spacer, slot);
                }
            }
            cardsContainer.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }
    }

    private List<AppEntry> previewApps(String category, List<AppEntry> entries) {
        String[] hints;
        if (AppCategories.SUGGESTIONS.equals(category)) {
            return new ArrayList<>(entries.subList(0, Math.min(4, entries.size())));
        } else if (AppCategories.PRODUCTIVITY.equals(category)) {
            hints = new String[]{"documentsui", "files", "notepad", "notes", "keep", "calendar", "docs", "drive", "mail"};
        } else if (AppCategories.CREATIVITY.equals(category)) {
            hints = new String[]{"gallery", "photos", "camera", "recorder", "sketch", "canva", "editor"};
        } else if (AppCategories.ENTERTAINMENT.equals(category)) {
            hints = new String[]{"youtube", "netflix", "spotify", "music", "video", "vlc", "podcast", "radio"};
        } else if (AppCategories.SOCIAL.equals(category)) {
            hints = new String[]{"whatsapp", "instagram", "telegram", "snapchat", "facebook", "twitter", "x.android", "signal", "discord"};
        } else if (AppCategories.UTILITIES.equals(category)) {
            hints = new String[]{"settings", "deskclock", "clock", "calculator", "maps", "weather", "cloud9", "dialer", "messaging"};
        } else if (AppCategories.GAMES.equals(category)) {
            hints = new String[]{"play.games", "game", "flipdiving", "diving", "minecraft", "roblox"};
        } else {
            hints = new String[]{"books", "kindle", "podcast", "chatgpt", "google", "chrome", "vending", "venezia", "store", "firefox"};
        }
        List<AppEntry> preview = new ArrayList<>();
        for (String hint : hints) {
            if (preview.size() >= 4) {
                break;
            }
            for (AppEntry app : entries) {
                String pkg = app.packageName.toLowerCase(Locale.ROOT);
                if ((pkg.contains(hint) || app.searchLabel.contains(hint)) && !preview.contains(app)) {
                    preview.add(app);
                    break;
                }
            }
        }
        for (AppEntry app : entries) {
            if (preview.size() >= 4) {
                break;
            }
            if (!preview.contains(app)) {
                preview.add(app);
            }
        }
        return preview;
    }

    private View makeCategoryCard(final String category, final List<AppEntry> entries) {
        final Context context = getContext();
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(Ui.dp(context, 11), Ui.dp(context, 11), Ui.dp(context, 11), Ui.dp(context, 12));
        card.setBackground(glassPressable(context, COLOR_GLASS, 22, COLOR_GLASS_BORDER));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription("Open " + category + " category, " + entries.size() + " apps");
        card.setOnClickListener(v -> {
            openCategory = category;
            refreshContent();
        });
        List<AppEntry> preview = previewApps(category, entries);
        int cellHeight = Ui.dp(context, 54);
        for (int rowIndex = 0; rowIndex < 2; rowIndex++) {
            LinearLayout iconRow = new LinearLayout(context);
            iconRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < 2; col++) {
                int appIndex = rowIndex * 2 + col;
                LinearLayout.LayoutParams cellParams = new LinearLayout.LayoutParams(0, cellHeight, 1f);
                if (appIndex < preview.size()) {
                    final AppEntry app = preview.get(appIndex);
                    ImageView icon = new ImageView(context);
                    icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    icon.setImageDrawable(icons.iconFor(app));
                    icon.setPadding(Ui.dp(context, 4), Ui.dp(context, 4), Ui.dp(context, 4), Ui.dp(context, 4));
                    icon.setBackground(Ui.pressableTransparent(context, 15));
                    icon.setContentDescription(app.label + ", open app");
                    icon.setClickable(true);
                    icon.setFocusable(true);
                    icon.setLongClickable(true);
                    icon.setOnClickListener(v -> handleAppTap(app));
                    icon.setOnLongClickListener(v -> handleAppLongPress(v, app));
                    iconRow.addView(icon, cellParams);
                } else {
                    View spacer = new View(context);
                    spacer.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
                    iconRow.addView(spacer, cellParams);
                }
            }
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (rowIndex == 0) {
                rowParams.bottomMargin = Ui.dp(context, 3);
            }
            card.addView(iconRow, rowParams);
        }
        TextView label = Ui.medium(context, category, 14f, COLOR_TEXT);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(1);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        label.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        labelParams.topMargin = Ui.dp(context, 8);
        card.addView(label, labelParams);
        return card;
    }

    private List<AppEntry> categoryEntries(String category) {
        if (AppCategories.SUGGESTIONS.equals(category)) {
            return suggestionApps;
        }
        List<AppEntry> entries = groups.get(category);
        return entries == null ? new ArrayList<>() : entries;
    }

    private void refreshContent() {
        boolean searching = !query.isEmpty();
        boolean inCategory = !searching && openCategory != null;

        if (allApps.isEmpty()) {
            categoryHeaderRow.setVisibility(GONE);
            cardsScroll.setVisibility(GONE);
            grid.setVisibility(GONE);
            alphabetIndex.setVisibility(GONE);
            showEmpty("No apps installed", "Applications installed on this tablet will appear here.");
            return;
        }

        categoryHeaderRow.setVisibility(inCategory ? VISIBLE : GONE);
        cardsScroll.setVisibility(searching || inCategory ? GONE : VISIBLE);

        if (searching) {
            gridApps.clear();
            for (AppEntry app : allApps) {
                if (app.searchLabel.contains(query)
                        || app.packageName.toLowerCase(Locale.ROOT).contains(query)) {
                    gridApps.add(app);
                }
            }
            adapter.notifyDataSetChanged();
            if (gridApps.isEmpty()) {
                grid.setVisibility(GONE);
                alphabetIndex.setVisibility(GONE);
                showEmpty("No apps found", "Try a different name.");
            } else {
                hideEmpty();
                grid.setVisibility(VISIBLE);
                alphabetIndex.setVisibility(VISIBLE);
                grid.setSelection(0);
            }
        } else if (inCategory) {
            categoryTitle.setText(openCategory);
            List<AppEntry> entries = categoryEntries(openCategory);
            gridApps.clear();
            gridApps.addAll(entries);
            adapter.notifyDataSetChanged();
            if (gridApps.isEmpty()) {
                grid.setVisibility(GONE);
                alphabetIndex.setVisibility(GONE);
                showEmpty("No apps in this category", "Try another category.");
            } else {
                hideEmpty();
                grid.setVisibility(VISIBLE);
                alphabetIndex.setVisibility(VISIBLE);
                grid.setSelection(0);
            }
        } else {
            grid.setVisibility(GONE);
            gridApps.clear();
            if (cardsContainer.getChildCount() == 0) {
                cardsScroll.setVisibility(GONE);
                alphabetIndex.setVisibility(GONE);
                showEmpty("No apps found", "No applications to group yet.");
            } else {
                hideEmpty();
                cardsScroll.setVisibility(VISIBLE);
                alphabetIndex.setVisibility(VISIBLE);
            }
        }
    }

    private void showEmpty(String title, String subtitle) {
        emptyTitle.setText(title);
        emptySubtitle.setText(subtitle);
        emptyView.setVisibility(VISIBLE);
    }

    private void hideEmpty() {
        emptyView.setVisibility(GONE);
    }

    private void handleAppTap(AppEntry app) {
        if (!closing && listener != null) {
            listener.onLibraryAppTapped(app, mode);
        }
    }

    private boolean handleAppLongPress(View view, AppEntry app) {
        if (closing || listener == null) {
            return false;
        }
        if (mode == Mode.BROWSE || mode == Mode.PICK_DOCK) {
            view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            listener.onLibraryAppLongPressed(app, mode);
            return true;
        }
        return false;
    }

    private char letterForIndex(int index) {
        if (index < 0 || index >= gridApps.size()) {
            return '#';
        }
        String label = gridApps.get(index).searchLabel;
        if (label.isEmpty()) {
            return '#';
        }
        char first = Character.toUpperCase(label.charAt(0));
        return first >= 'A' && first <= 'Z' ? first : '#';
    }

    private int indexForLetter(char letter) {
        for (int i = 0; i < gridApps.size(); i++) {
            if (letterForIndex(i) == letter) {
                return i;
            }
        }
        if (letter != '#') {
            for (char next = (char) (letter + 1); next <= 'Z'; next++) {
                for (int i = 0; i < gridApps.size(); i++) {
                    if (letterForIndex(i) == next) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    private void jumpToLetter(char letter) {
        if (grid.getVisibility() == VISIBLE) {
            int target = indexForLetter(letter);
            if (target >= 0) {
                grid.setSelection(target);
            }
            return;
        }
        if (cardsScroll.getVisibility() == VISIBLE) {
            String chosen = null;
            for (String category : cardGroups.keySet()) {
                if (!category.isEmpty() && Character.toUpperCase(category.charAt(0)) == letter) {
                    chosen = category;
                    break;
                }
            }
            if (chosen == null && letter != '#') {
                for (char next = (char) (letter + 1); next <= 'Z' && chosen == null; next++) {
                    for (String category : cardGroups.keySet()) {
                        if (!category.isEmpty() && Character.toUpperCase(category.charAt(0)) == next) {
                            chosen = category;
                            break;
                        }
                    }
                }
            }
            View card = chosen == null ? null : cardViews.get(chosen);
            if (card != null) {
                final int top = offsetInContainer(card);
                cardsScroll.post(() -> cardsScroll.smoothScrollTo(0, Math.max(0, top - Ui.dp(getContext(), 4))));
            }
        }
    }

    private int offsetInContainer(View view) {
        int top = 0;
        View current = view;
        while (current != null && current != cardsContainer) {
            top += current.getTop();
            android.view.ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return top;
    }

    public void setInsets(int left, int top, int right, int bottom, int imeBottom) {
        int horizontal = Ui.dp(getContext(), 8);
        setPadding(left + horizontal, top + horizontal, right + horizontal,
                Math.max(bottom, imeBottom) + horizontal);
        requestLayout();
    }

    public void showAndAnimate() {
        panel.setAlpha(0f);
        post(() -> Ui.animateIn(panel, true));
    }

    public void close() {
        if (closing) {
            return;
        }
        closing = true;
        Ui.animateOut(panel, () -> {
            if (listener != null) {
                listener.onLibraryClosed();
            }
        });
    }

    public boolean isClosing() {
        return closing;
    }

    public void focusSearch() {
        search.requestFocus();
        search.postDelayed(() -> {
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(search, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            }
        }, 120);
    }

    private final class AppAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return gridApps.size();
        }

        @Override
        public Object getItem(int position) {
            return gridApps.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            AppTileView tile;
            if (convertView instanceof AppTileView) {
                tile = (AppTileView) convertView;
            } else {
                tile = new AppTileView(getContext(), true);
                tile.setLayoutParams(new android.widget.AbsListView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            final AppEntry app = gridApps.get(position);
            tile.setIconSize(iconSize);
            tile.bindApp(app, icons.iconFor(app));
            tile.setOnClickListener(v -> handleAppTap(app));
            tile.setOnLongClickListener(v -> handleAppLongPress(v, app));
            return tile;
        }
    }

    private interface LetterListener {
        void onLetter(char letter);
    }

    /** Thin A-Z scrubber matching the reference; jumps within categories or app results. */
    private static final class AlphabetIndexView extends View {
        private static final String LETTERS = "#ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        private final LetterListener listener;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int active = -1;

        AlphabetIndexView(Context context, LetterListener listener) {
            super(context);
            this.listener = listener;
            paint.setTextAlign(Paint.Align.CENTER);
            bgPaint.setColor(0x55FFFFFF);
            setContentDescription("Alphabet index");
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float rowHeight = getHeight() / (float) LETTERS.length();
            if (rowHeight <= 0) {
                return;
            }
            float size = Math.min(Ui.dp(getContext(), 10.5f), rowHeight * 0.78f);
            paint.setTextSize(size);
            paint.setTypeface(android.graphics.Typeface.create("sans-serif-medium",
                    android.graphics.Typeface.NORMAL));
            if (active >= 0 && active < LETTERS.length()) {
                float cy = active * rowHeight + rowHeight / 2f;
                canvas.drawRoundRect(new RectF(2, cy - rowHeight * 0.46f,
                        getWidth() - 2, cy + rowHeight * 0.46f), rowHeight * 0.4f, rowHeight * 0.4f, bgPaint);
            }
            float baseOffset = -(paint.ascent() + paint.descent()) / 2f;
            for (int i = 0; i < LETTERS.length(); i++) {
                paint.setColor(i == active ? COLOR_TEXT : 0xAAFFFFFF);
                canvas.drawText(String.valueOf(LETTERS.charAt(i)), getWidth() / 2f,
                        i * rowHeight + rowHeight / 2f + baseOffset, paint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                float rowHeight = getHeight() / (float) LETTERS.length();
                if (rowHeight > 0) {
                    int index = Ui.clamp((int) (event.getY() / rowHeight), 0, LETTERS.length() - 1);
                    if (index != active) {
                        active = index;
                        invalidate();
                    }
                    listener.onLetter(LETTERS.charAt(index));
                }
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                active = -1;
                invalidate();
                if (action == MotionEvent.ACTION_UP) {
                    performClick();
                }
                return true;
            }
            return super.onTouchEvent(event);
        }
    }
}
