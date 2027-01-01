package app.tabletlauncher.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import app.tabletlauncher.model.BackupCodec;
import app.tabletlauncher.model.LauncherLayout;

/** Personalization and atomic layout persistence in private SharedPreferences. */
public final class Prefs {
    private static final String FILE = "stillwater_home";
    private static final String LEGACY_FILE = "home";
    private static final String KEY_LAYOUT = "layout_json";
    private static final String KEY_LAYOUT_REVISION = "layout_revision";
    private static final int LAYOUT_REVISION = 2;
    private static final String KEY_THEME = "theme";
    private static final String KEY_WALLPAPER = "wallpaper_style";
    private static final String KEY_SHOW_CLOCK = "show_clock";
    private static final String KEY_THEMED_ICONS = "themed_icons";
    private static final String KEY_ICON_MODE = "icon_mode";
    private static final String KEY_DOCK_SCALE = "dock_scale";
    private static final String KEY_DOCK_OFFSET = "dock_offset_dp";
    private static final String KEY_SHOW_RECENTS = "show_recents";
    private static final String KEY_ACCENT = "accent";
    private static final String KEY_SHOW_HOME_WIDGETS = "show_home_widgets";
    private static final String KEY_HOME_WIDGET_PAGE = "home_widget_page";
    private static final String KEY_ICON_SCALE = "icon_scale";
    private static final String KEY_KNOWN_APPS = "known_apps";
    private static final String KEY_HOME_WIDGET_CARDS = "home_widget_cards";
    private static final String KEY_HOME_WIDGET_SCALE = "home_widget_scale";
    private static final String KEY_HOME_WIDGET_ORDER = "home_widget_order";
    private static final String KEY_SHOW_LABELS = "show_labels";
    public static final String[] HOME_WIDGET_IDS = {"clock", "weather", "calendar", "photos"};

    private final Context context;
    private final SharedPreferences preferences;

    public Prefs(Context context) {
        this.context = context.getApplicationContext();
        preferences = this.context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public LauncherLayout loadLayout() {
        if (preferences.getInt(KEY_LAYOUT_REVISION, 0) != LAYOUT_REVISION) {
            return null;
        }
        String json = preferences.getString(KEY_LAYOUT, null);
        if (json != null) {
            try {
                return LauncherLayout.parse(json);
            } catch (JSONException ignored) {
                // Corrupt local layout: reseed below.
            }
        }
        LauncherLayout migrated = migrateLegacy();
        if (migrated != null) {
            saveLayout(migrated);
            return migrated;
        }
        return null;
    }

    /** Atomic write: SharedPreferences persists through its backup-file rename. */
    public void saveLayout(LauncherLayout layout) {
        preferences.edit()
                .putInt(KEY_LAYOUT_REVISION, LAYOUT_REVISION)
                .putString(KEY_LAYOUT, layout.toJsonString(true))
                .apply();
    }

    public void clearLayout() {
        preferences.edit().remove(KEY_LAYOUT).apply();
    }

    public String theme() {
        String value = preferences.getString(KEY_THEME, "auto");
        if ("light".equals(value) || "dark".equals(value)) {
            return value;
        }
        return "auto";
    }

    public void setTheme(String value) {
        preferences.edit().putString(KEY_THEME, value).apply();
    }

    public String wallpaper() {
        return preferences.getString(KEY_WALLPAPER, "ipados17_lake");
    }

    public void setWallpaper(String value) {
        preferences.edit().putString(KEY_WALLPAPER, value).apply();
    }

    public boolean showClock() {
        return preferences.getBoolean(KEY_SHOW_CLOCK, true);
    }

    public void setShowClock(boolean value) {
        preferences.edit().putBoolean(KEY_SHOW_CLOCK, value).apply();
    }

    public boolean themedIcons() {
        return preferences.getBoolean(KEY_THEMED_ICONS, true);
    }

    public void setThemedIcons(boolean value) {
        preferences.edit().putBoolean(KEY_THEMED_ICONS, value).apply();
    }

    public String iconMode() {
        String value = preferences.getString(KEY_ICON_MODE, "auto");
        if ("original".equals(value) || (value.startsWith("pack:") && value.length() > 5)) {
            return value;
        }
        return "auto";
    }

    public void setIconMode(String value) {
        preferences.edit().putString(KEY_ICON_MODE, value).apply();
    }

    public float dockScale() {
        return clamp(preferences.getFloat(KEY_DOCK_SCALE, 1f), 0.8f, 1.2f);
    }

    public void setDockScale(float value) {
        preferences.edit().putFloat(KEY_DOCK_SCALE, clamp(value, 0.8f, 1.2f)).apply();
    }

    public int dockOffsetDp() {
        return Math.max(0, Math.min(48, preferences.getInt(KEY_DOCK_OFFSET, 0)));
    }

    public void setDockOffsetDp(int value) {
        preferences.edit().putInt(KEY_DOCK_OFFSET, Math.max(0, Math.min(48, value))).apply();
    }

    public boolean showRecents() {
        return preferences.getBoolean(KEY_SHOW_RECENTS, false);
    }

    public void setShowRecents(boolean value) {
        preferences.edit().putBoolean(KEY_SHOW_RECENTS, value).apply();
    }

    public String accent() {
        String value = preferences.getString(KEY_ACCENT, "auto");
        for (String allowed : app.tabletlauncher.model.BackupCodec.ACCENTS) {
            if (allowed.equals(value)) {
                return value;
            }
        }
        return "auto";
    }

    public void setAccent(String value) {
        preferences.edit().putString(KEY_ACCENT, value == null ? "auto" : value).apply();
    }

    public boolean showHomeWidgets() {
        return preferences.getBoolean(KEY_SHOW_HOME_WIDGETS, true);
    }

    public void setShowHomeWidgets(boolean value) {
        preferences.edit().putBoolean(KEY_SHOW_HOME_WIDGETS, value).apply();
    }

    public int homeWidgetPage() {
        return Math.max(0, Math.min(LauncherLayout.MAX_PAGES - 1, preferences.getInt(KEY_HOME_WIDGET_PAGE, 0)));
    }

    public void setHomeWidgetPage(int value) {
        preferences.edit().putInt(KEY_HOME_WIDGET_PAGE,
                Math.max(0, Math.min(LauncherLayout.MAX_PAGES - 1, value))).apply();
    }

    public float iconScale() {
        return clamp(preferences.getFloat(KEY_ICON_SCALE, 1f), 0.85f, 1.15f);
    }

    public void setIconScale(float value) {
        preferences.edit().putFloat(KEY_ICON_SCALE, clamp(value, 0.85f, 1.15f)).apply();
    }

    /** Home widget cards enabled by the user; all four are enabled on first run. */
    public java.util.Set<String> homeWidgetCards() {
        java.util.Set<String> result = new java.util.HashSet<>();
        if (!preferences.contains(KEY_HOME_WIDGET_CARDS)) {
            for (String id : HOME_WIDGET_IDS) {
                result.add(id);
            }
            return result;
        }
        String raw = preferences.getString(KEY_HOME_WIDGET_CARDS, "");
        if (raw != null) {
            for (String part : raw.split(",")) {
                String id = part.trim();
                for (String allowed : HOME_WIDGET_IDS) {
                    if (allowed.equals(id)) {
                        result.add(id);
                    }
                }
            }
        }
        return result;
    }

    public void setHomeWidgetCards(java.util.Set<String> cards) {
        StringBuilder builder = new StringBuilder();
        for (String id : HOME_WIDGET_IDS) {
            if (cards != null && cards.contains(id)) {
                if (builder.length() > 0) {
                    builder.append(',');
                }
                builder.append(id);
            }
        }
        preferences.edit().putString(KEY_HOME_WIDGET_CARDS, builder.toString()).apply();
    }

    public float homeWidgetScale() {
        return clamp(preferences.getFloat(KEY_HOME_WIDGET_SCALE, 1f), 0.8f, 1.3f);
    }

    public void setHomeWidgetScale(float value) {
        preferences.edit().putFloat(KEY_HOME_WIDGET_SCALE, clamp(value, 0.8f, 1.3f)).apply();
    }

    /** Display order of the four home widget cards; always contains every known widget id. */
    public java.util.List<String> homeWidgetOrder() {
        java.util.List<String> result = new java.util.ArrayList<>();
        String raw = preferences.getString(KEY_HOME_WIDGET_ORDER, "");
        if (raw != null && !raw.isEmpty()) {
            for (String part : raw.split(",")) {
                String id = part.trim();
                for (String allowed : HOME_WIDGET_IDS) {
                    if (allowed.equals(id) && !result.contains(id)) {
                        result.add(id);
                    }
                }
            }
        }
        for (String id : HOME_WIDGET_IDS) {
            if (!result.contains(id)) {
                result.add(id);
            }
        }
        return result;
    }

    public void setHomeWidgetOrder(java.util.List<String> order) {
        java.util.List<String> normalized = new java.util.ArrayList<>();
        if (order != null) {
            for (String part : order) {
                if (part == null) {
                    continue;
                }
                String id = part.trim();
                for (String allowed : HOME_WIDGET_IDS) {
                    if (allowed.equals(id) && !normalized.contains(id)) {
                        normalized.add(id);
                    }
                }
            }
        }
        for (String id : HOME_WIDGET_IDS) {
            if (!normalized.contains(id)) {
                normalized.add(id);
            }
        }
        StringBuilder builder = new StringBuilder();
        for (String id : normalized) {
            if (builder.length() > 0) {
                builder.append(',');
            }
            builder.append(id);
        }
        preferences.edit().putString(KEY_HOME_WIDGET_ORDER, builder.toString()).apply();
    }

    public boolean showLabels() {
        return preferences.getBoolean(KEY_SHOW_LABELS, true);
    }

    public void setShowLabels(boolean value) {
        preferences.edit().putBoolean(KEY_SHOW_LABELS, value).apply();
    }

    /** Previously discovered app keys, used to notice apps installed while the launcher was stopped. */
    public java.util.Set<String> knownApps() {
        java.util.Set<String> result = new java.util.HashSet<>();
        String raw = preferences.getString(KEY_KNOWN_APPS, "");
        if (raw != null && !raw.isEmpty()) {
            for (String key : raw.split("\n")) {
                if (!key.isEmpty()) {
                    result.add(key);
                }
            }
        }
        return result;
    }

    public void setKnownApps(java.util.Set<String> keys) {
        StringBuilder builder = new StringBuilder();
        if (keys != null) {
            for (String key : keys) {
                if (key != null && !key.isEmpty() && key.indexOf('\n') < 0) {
                    if (builder.length() > 0) {
                        builder.append('\n');
                    }
                    builder.append(key);
                }
            }
        }
        preferences.edit().putString(KEY_KNOWN_APPS, builder.toString()).apply();
    }

    public BackupCodec.Settings exportSettings() {
        BackupCodec.Settings settings = new BackupCodec.Settings();
        settings.theme = theme();
        settings.wallpaper = "custom".equals(wallpaper()) ? "custom" : wallpaper();
        settings.showClock = showClock();
        settings.themedIcons = themedIcons();
        settings.iconMode = iconMode();
        settings.dockScale = dockScale();
        settings.dockOffsetDp = dockOffsetDp();
        settings.showRecents = showRecents();
        settings.accent = accent();
        settings.showHomeWidgets = showHomeWidgets();
        settings.homeWidgetPage = homeWidgetPage();
        settings.iconScale = iconScale();
        settings.homeWidgetScale = homeWidgetScale();
        StringBuilder widgetIds = new StringBuilder();
        java.util.Set<String> cards = homeWidgetCards();
        for (String id : HOME_WIDGET_IDS) {
            if (cards.contains(id)) {
                if (widgetIds.length() > 0) {
                    widgetIds.append(',');
                }
                widgetIds.append(id);
            }
        }
        settings.homeWidgetCards = widgetIds.toString();
        StringBuilder widgetOrder = new StringBuilder();
        for (String id : homeWidgetOrder()) {
            if (widgetOrder.length() > 0) {
                widgetOrder.append(',');
            }
            widgetOrder.append(id);
        }
        settings.homeWidgetOrder = widgetOrder.toString();
        settings.showLabels = showLabels();
        return settings;
    }

    public void importSettings(BackupCodec.Settings settings) {
        preferences.edit()
                .putString(KEY_THEME, settings.theme)
                .putString(KEY_WALLPAPER, settings.wallpaper)
                .putBoolean(KEY_SHOW_CLOCK, settings.showClock)
                .putBoolean(KEY_THEMED_ICONS, settings.themedIcons)
                .putString(KEY_ICON_MODE, settings.iconMode)
                .putFloat(KEY_DOCK_SCALE, settings.dockScale)
                .putInt(KEY_DOCK_OFFSET, settings.dockOffsetDp)
                .putBoolean(KEY_SHOW_RECENTS, settings.showRecents)
                .putString(KEY_ACCENT, settings.accent)
                .putBoolean(KEY_SHOW_HOME_WIDGETS, settings.showHomeWidgets)
                .putInt(KEY_HOME_WIDGET_PAGE, settings.homeWidgetPage)
                .putFloat(KEY_ICON_SCALE, settings.iconScale)
                .putString(KEY_HOME_WIDGET_CARDS, settings.homeWidgetCards)
                .putFloat(KEY_HOME_WIDGET_SCALE, settings.homeWidgetScale)
                .putString(KEY_HOME_WIDGET_ORDER, settings.homeWidgetOrder)
                .putBoolean(KEY_SHOW_LABELS, settings.showLabels)
                .apply();
    }

    @SuppressWarnings("deprecation")
    private LauncherLayout migrateLegacy() {
        SharedPreferences legacy = context.getSharedPreferences(LEGACY_FILE, Context.MODE_PRIVATE);
        String oldItems = legacy.getString("items", null);
        if (oldItems == null) {
            return null;
        }
        try {
            org.json.JSONArray items = new org.json.JSONArray(oldItems);
            java.util.Map<String, java.util.List<String>> folders = new java.util.LinkedHashMap<>();
            java.util.List<String> topLevel = new java.util.ArrayList<>();
            org.json.JSONArray oldFavorites = new org.json.JSONArray(legacy.getString("favorites", "[]"));
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);
                String key = item.optString("key", "");
                if (key.isEmpty()) {
                    continue;
                }
                String folder = item.optString("folder", null);
                if (folder != null && !folder.isEmpty()) {
                    java.util.List<String> children = folders.get(folder);
                    if (children == null) {
                        children = new java.util.ArrayList<>();
                        folders.put(folder, children);
                        topLevel.add("folder:" + folder);
                    }
                    children.add(key);
                } else {
                    topLevel.add(key);
                }
            }
            int folderIndex = 0;
            // Rebuild via JSON so folder items can be inserted directly.
            JSONObject root = new JSONObject();
            org.json.JSONArray pages = new org.json.JSONArray();
            org.json.JSONArray page = new org.json.JSONArray();
            folderIndex = 0;
            for (String entry : topLevel) {
                if (entry.startsWith("folder:")) {
                    String oldId = entry.substring(7);
                    java.util.List<String> children = folders.get(oldId);
                    if (children != null && children.size() >= 2) {
                        JSONObject folderObject = new JSONObject();
                        folderObject.put("type", "folder");
                        folderObject.put("id", "migrated-folder-" + (folderIndex++));
                        folderObject.put("title", "Folder");
                        folderObject.put("children", new org.json.JSONArray(children));
                        page.put(folderObject);
                    } else if (children != null && children.size() == 1) {
                        page.put(new JSONObject().put("type", "app").put("key", children.get(0)));
                    }
                } else {
                    page.put(new JSONObject().put("type", "app").put("key", entry));
                }
            }
            pages.put(page);
            root.put("pages", pages);
            org.json.JSONArray favorites = new org.json.JSONArray();
            for (int i = 0; i < oldFavorites.length(); i++) {
                favorites.put(oldFavorites.getString(i));
            }
            root.put("favorites", favorites);
            return LauncherLayout.parse(root.toString());
        } catch (JSONException e) {
            return null;
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
