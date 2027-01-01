package app.tabletlauncher.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Strict, self-contained backup format for home layout and personalization. */
public final class BackupCodec {
    public static final String FORMAT = "stillwater-home-backup";
    public static final int VERSION = 1;
    public static final String[] PRESET_WALLPAPERS = {
            "ipados17_lake", "ipados17_light", "ipados17_dark",
            "desert_peak_day", "desert_peak_night",
            "lake_cliff_day", "lake_cliff_night", "lake_beach_day"
    };
    public static final String[] ACCENTS = {
            "auto", "blue", "purple", "pink", "orange", "green", "teal", "gold"
    };

    public static final class BackupException extends Exception {
        public BackupException(String message) {
            super(message);
        }
    }

    public static final class Settings {
        public String theme = "auto";
        public String wallpaper = "ipados17_lake";
        public boolean showClock = true;
        public boolean themedIcons = true;
        public String iconMode = "auto";
        public float dockScale = 1f;
        public int dockOffsetDp = 0;
        public boolean showRecents = false;
        public String accent = "auto";
        public boolean showHomeWidgets = true;
        public int homeWidgetPage = 0;
        public float iconScale = 1f;
        public String homeWidgetCards = "clock,weather,calendar,photos";
        public float homeWidgetScale = 1f;
        public String homeWidgetOrder = "clock,weather,calendar,photos";
        public boolean showLabels = true;

        public JSONObject toJson() {
            JSONObject object = new JSONObject();
            try {
                object.put("theme", theme);
                object.put("wallpaper", wallpaper);
                object.put("showClock", showClock);
                object.put("themedIcons", themedIcons);
                object.put("iconMode", iconMode);
                object.put("dockScale", Math.round(dockScale * 100f) / 100f);
                object.put("dockOffsetDp", dockOffsetDp);
                object.put("showRecents", showRecents);
                object.put("accent", accent);
                object.put("showHomeWidgets", showHomeWidgets);
                object.put("homeWidgetPage", homeWidgetPage);
                object.put("iconScale", Math.round(iconScale * 100f) / 100f);
                object.put("homeWidgetCards", homeWidgetCards);
                object.put("homeWidgetScale", Math.round(homeWidgetScale * 100f) / 100f);
                object.put("homeWidgetOrder", homeWidgetOrder);
                object.put("showLabels", showLabels);
            } catch (JSONException ignored) {
                // Values are primitives and strings.
            }
            return object;
        }

        public static Settings fromJson(JSONObject object) {
            Settings settings = new Settings();
            if (object == null) {
                return settings;
            }
            String theme = object.optString("theme", "auto");
            if ("auto".equals(theme) || "light".equals(theme) || "dark".equals(theme)) {
                settings.theme = theme;
            }
            String wallpaper = object.optString("wallpaper", "ipados17_lake");
            for (String preset : PRESET_WALLPAPERS) {
                if (preset.equals(wallpaper)) {
                    settings.wallpaper = preset;
                    break;
                }
            }
            if ("custom".equals(wallpaper)) {
                settings.wallpaper = "custom";
            }
            settings.showClock = object.optBoolean("showClock", true);
            settings.themedIcons = object.optBoolean("themedIcons", true);
            String iconMode = object.optString("iconMode", "auto");
            if ("auto".equals(iconMode) || "original".equals(iconMode)
                    || ("pack:".equals(iconMode.substring(0, Math.min(5, iconMode.length())))
                    && iconMode.length() > 5 && iconMode.length() <= 260)) {
                settings.iconMode = iconMode;
            }
            double scale = object.optDouble("dockScale", 1.0);
            if (Double.isNaN(scale)) {
                scale = 1.0;
            }
            settings.dockScale = (float) Math.max(0.8, Math.min(1.2, scale));
            settings.dockOffsetDp = Math.max(0, Math.min(48, object.optInt("dockOffsetDp", 0)));
            settings.showRecents = object.optBoolean("showRecents", false);
            String accent = object.optString("accent", "auto");
            for (String allowed : ACCENTS) {
                if (allowed.equals(accent)) {
                    settings.accent = allowed;
                    break;
                }
            }
            settings.showHomeWidgets = object.optBoolean("showHomeWidgets", true);
            settings.homeWidgetPage = Math.max(0, Math.min(LauncherLayout.MAX_PAGES - 1,
                    object.optInt("homeWidgetPage", 0)));
            double iconScale = object.optDouble("iconScale", 1.0);
            if (Double.isNaN(iconScale)) {
                iconScale = 1.0;
            }
            settings.iconScale = (float) Math.max(0.85, Math.min(1.15, iconScale));
            String cardsRaw = object.optString("homeWidgetCards", "clock,weather,calendar,photos");
            Set<String> allowedCards = new HashSet<>();
            for (String allowed : new String[]{"clock", "weather", "calendar", "photos"}) {
                allowedCards.add(allowed);
            }
            Set<String> parsedCards = new HashSet<>();
            for (String part : cardsRaw.split(",")) {
                String id = part.trim();
                if (allowedCards.contains(id)) {
                    parsedCards.add(id);
                }
            }
            StringBuilder cardsBuilder = new StringBuilder();
            for (String id : new String[]{"clock", "weather", "calendar", "photos"}) {
                if (parsedCards.contains(id)) {
                    if (cardsBuilder.length() > 0) {
                        cardsBuilder.append(',');
                    }
                    cardsBuilder.append(id);
                }
            }
            settings.homeWidgetCards = cardsBuilder.toString();
            double widgetScale = object.optDouble("homeWidgetScale", 1.0);
            if (Double.isNaN(widgetScale)) {
                widgetScale = 1.0;
            }
            settings.homeWidgetScale = (float) Math.max(0.8, Math.min(1.3, widgetScale));
            String orderRaw = object.optString("homeWidgetOrder", "clock,weather,calendar,photos");
            Set<String> parsedOrder = new HashSet<>();
            java.util.List<String> orderList = new java.util.ArrayList<>();
            for (String part : orderRaw.split(",")) {
                String id = part.trim();
                if (allowedCards.contains(id) && parsedOrder.add(id)) {
                    orderList.add(id);
                }
            }
            for (String id : new String[]{"clock", "weather", "calendar", "photos"}) {
                if (!parsedOrder.contains(id)) {
                    orderList.add(id);
                }
            }
            StringBuilder orderBuilder = new StringBuilder();
            for (int i = 0; i < orderList.size(); i++) {
                if (i > 0) {
                    orderBuilder.append(',');
                }
                orderBuilder.append(orderList.get(i));
            }
            settings.homeWidgetOrder = orderBuilder.toString();
            settings.showLabels = object.optBoolean("showLabels", true);
            return settings;
        }
    }

    public static final class Restore {
        public final LauncherLayout layout;
        public final Settings settings;
        public final int missingApps;

        Restore(LauncherLayout layout, Settings settings, int missingApps) {
            this.layout = layout;
            this.settings = settings;
            this.missingApps = missingApps;
        }
    }

    private BackupCodec() {
    }

    public static String export(LauncherLayout layout, Settings settings) throws BackupException {
        try {
            JSONObject root = new JSONObject();
            root.put("format", FORMAT);
            root.put("version", VERSION);
            root.put("exportedAt", System.currentTimeMillis());
            root.put("layout", layout.toJson(false));
            root.put("settings", settings.toJson());
            return root.toString(2);
        } catch (JSONException e) {
            throw new BackupException("The layout could not be encoded.");
        }
    }

    /**
     * Validates the complete document first, then filters applications that are not installed.
     * The caller's layout is untouched when this method throws.
     */
    public static Restore parseAndValidate(String json, Set<String> installedKeys) throws BackupException {
        if (json == null || json.trim().isEmpty()) {
            throw new BackupException("The backup file is empty.");
        }
        if (json.length() > 2_000_000) {
            throw new BackupException("The backup file is too large.");
        }
        try {
            JSONObject root = new JSONObject(json);
            if (!FORMAT.equals(root.optString("format", ""))) {
                throw new BackupException("This is not a Stillwater Home backup.");
            }
            if (root.optInt("version", -1) != VERSION) {
                throw new BackupException("Unsupported backup version.");
            }
            JSONObject layoutObject = root.optJSONObject("layout");
            if (layoutObject == null) {
                throw new BackupException("The backup has no layout.");
            }
            JSONArray pagesArray = layoutObject.optJSONArray("pages");
            if (pagesArray == null || pagesArray.length() == 0) {
                throw new BackupException("The backup has no home pages.");
            }
            if (pagesArray.length() > LauncherLayout.MAX_PAGES) {
                throw new BackupException("The backup has too many pages.");
            }
            LauncherLayout parsed = new LauncherLayout();
            // Start with empty pages; parse into a temporary layout via JSON.
            JSONObject tempLayout = new JSONObject();
            tempLayout.put("pages", new JSONArray());
            JSONArray rebuiltPages = new JSONArray();
            Set<String> seenApps = new HashSet<>();
            Set<String> seenIds = new HashSet<>();
            int totalItems = 0;
            for (int p = 0; p < pagesArray.length(); p++) {
                JSONArray pageArray = pagesArray.optJSONArray(p);
                if (pageArray == null) {
                    throw new BackupException("Page " + (p + 1) + " is malformed.");
                }
                if (pageArray.length() > 500) {
                    throw new BackupException("Page " + (p + 1) + " has too many items.");
                }
                JSONArray rebuiltPage = new JSONArray();
                for (int i = 0; i < pageArray.length(); i++) {
                    JSONObject itemObject = pageArray.optJSONObject(i);
                    if (itemObject == null) {
                        throw new BackupException("An item on page " + (p + 1) + " is malformed.");
                    }
                    totalItems++;
                    if (totalItems > 3000) {
                        throw new BackupException("The backup has too many items.");
                    }
                    String type = itemObject.optString("type", "");
                    if ("app".equals(type)) {
                        String key = itemObject.optString("key", "");
                        if (!validKey(key)) {
                            throw new BackupException("An application entry is invalid.");
                        }
                        if (!seenApps.add(key)) {
                            throw new BackupException("An application appears more than once.");
                        }
                        JSONObject copy = new JSONObject();
                        copy.put("type", "app");
                        copy.put("key", key);
                        rebuiltPage.put(copy);
                    } else if ("folder".equals(type)) {
                        String id = itemObject.optString("id", "");
                        if (!validKey(id) || id.length() > 80 || !seenIds.add(id)) {
                            throw new BackupException("A folder identifier is invalid or duplicated.");
                        }
                        String title = itemObject.optString("title", "").trim();
                        if (title.isEmpty() || title.length() > 80) {
                            throw new BackupException("A folder name is missing or too long.");
                        }
                        if (title.length() > 40) {
                            title = title.substring(0, 40).trim();
                        }
                        JSONArray children = itemObject.optJSONArray("children");
                        if (children == null || children.length() < LauncherLayout.MIN_FOLDER_ITEMS
                                || children.length() > LauncherLayout.MAX_FOLDER_ITEMS) {
                            throw new BackupException("Folder \"" + title + "\" has an invalid number of apps.");
                        }
                        JSONArray rebuiltChildren = new JSONArray();
                        for (int c = 0; c < children.length(); c++) {
                            String key = children.optString(c, "");
                            if (!validKey(key)) {
                                throw new BackupException("Folder \"" + title + "\" has an invalid app entry.");
                            }
                            if (!seenApps.add(key)) {
                                throw new BackupException("An application appears more than once.");
                            }
                            rebuiltChildren.put(key);
                        }
                        JSONObject copy = new JSONObject();
                        copy.put("type", "folder");
                        copy.put("id", id);
                        copy.put("title", title);
                        copy.put("children", rebuiltChildren);
                        rebuiltPage.put(copy);
                    } else {
                        throw new BackupException("An item has an unknown type.");
                    }
                }
                rebuiltPages.put(rebuiltPage);
            }
            tempLayout.put("pages", rebuiltPages);
            JSONArray favoritesArray = layoutObject.optJSONArray("favorites");
            if (favoritesArray == null) {
                favoritesArray = new JSONArray();
            }
            if (favoritesArray.length() > LauncherLayout.MAX_DOCK_ITEMS) {
                throw new BackupException("The dock in this backup has too many apps.");
            }
            Set<String> seenFavorites = new HashSet<>();
            JSONArray rebuiltFavorites = new JSONArray();
            for (int i = 0; i < favoritesArray.length(); i++) {
                String key = favoritesArray.optString(i, "");
                if (!validKey(key)) {
                    throw new BackupException("A dock entry is invalid.");
                }
                if (!seenFavorites.add(key)) {
                    throw new BackupException("A dock app appears more than once.");
                }
                rebuiltFavorites.put(key);
            }
            tempLayout.put("favorites", rebuiltFavorites);
            tempLayout.put("widgets", new JSONArray());
            parsed = LauncherLayout.parse(tempLayout.toString());

            int referencesBefore = countReferences(parsed);
            Set<String> installed = installedKeys == null ? new HashSet<>() : installedKeys;
            parsed.pruneMissing(installed);
            int referencesAfter = countReferences(parsed);
            int missing = Math.max(0, referencesBefore - referencesAfter);
            Settings settings = Settings.fromJson(root.optJSONObject("settings"));
            return new Restore(parsed, settings, missing);
        } catch (JSONException e) {
            throw new BackupException("The backup file is not valid JSON for Stillwater Home.");
        }
    }

    private static boolean validKey(String key) {
        return key != null && !key.trim().isEmpty() && key.length() <= 512
                && key.indexOf('\n') < 0 && key.indexOf('\r') < 0;
    }

    private static int countReferences(LauncherLayout layout) {
        int count = 0;
        for (int p = 0; p < layout.pageCount(); p++) {
            for (HomeItem item : layout.pageItems(p)) {
                if (item.isApp()) {
                    count++;
                } else {
                    count += item.children.size();
                }
            }
        }
        count += layout.favorites().size();
        return count;
    }
}
