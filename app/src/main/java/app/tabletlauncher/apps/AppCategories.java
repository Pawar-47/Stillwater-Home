package app.tabletlauncher.apps;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Local, offline heuristic categories used by the grouped App Library. */
public final class AppCategories {
    public static final String ALL = "All";
    public static final String COMMUNICATION = "Communication";
    public static final String ENTERTAINMENT = "Entertainment";
    public static final String TOOLS = "Tools";
    public static final String GOOGLE = "Google";
    public static final String SOCIAL = "Social";
    public static final String PRODUCTIVITY = "Productivity";
    public static final String GAMES = "Games";
    public static final String MEDIA = "Media";
    public static final String OTHERS = "Others";

    public static final String[] ORDER = {
            COMMUNICATION, ENTERTAINMENT, TOOLS, GOOGLE, SOCIAL,
            PRODUCTIVITY, GAMES, MEDIA, OTHERS
    };

    private AppCategories() {
    }

    public static String categoryFor(AppEntry app) {
        return categoryFor(app.packageName, app.label);
    }

    public static String categoryFor(String packageName, String label) {
        String pkg = packageName == null ? "" : packageName.toLowerCase(Locale.ROOT);
        String title = AppEntry.normalize(label == null ? "" : label);
        if (pkg.equals("com.google.android.play.games")
                || containsAny(pkg, "game", "flipdiving", "flip.diving", "minecraft", "roblox",
                "supercell", "pubg", "amongus", "chess", "solitaire", "sudoku")
                || containsAny(title, "game", "diving", "chess", "solitaire", "sudoku",
                "puzzle", "minecraft", "roblox")) {
            return GAMES;
        }
        if (pkg.equals("com.android.vending")) {
            return ENTERTAINMENT;
        }
        if (containsAny(pkg, "dialer", "phone", "messag", "mms", "contacts", "mail", "gmail",
                "outlook", "proton", "thunderbird", "fsck.k9", "whatsapp", "telegram", "signal",
                "discord", "slack", "zoom", "meetings", "teams", "messenger", "viber", "line.android")
                || containsAny(title, "phone", "messag", "contact", "mail", "whatsapp", "telegram",
                "signal", "slack", "discord", "zoom", "messenger")) {
            return COMMUNICATION;
        }
        if (containsAny(pkg, "youtube", "netflix", "spotify", "music", "eleven", "twelve", "video",
                "vlc", "twitch", "newpipe", "libretube", "podcast", "antenna", "radio", "fmradio",
                "disney", "prime.video", "hbo.", "soundcloud", "deezer", "tunein")
                || containsAny(title, "youtube", "netflix", "music", "spotify", "video", "podcast", "radio")) {
            return ENTERTAINMENT;
        }
        if (containsAny(pkg, "facebook", "instagram", "twitter", "x.android", "snapchat", "reddit",
                "linkedin", "pinterest", "musically", "trill", "threads", "tumblr", "mastodon", "bluesky")
                || containsAny(title, "facebook", "instagram", "twitter", "snapchat", "reddit",
                "linkedin", "tiktok", "threads")) {
            return SOCIAL;
        }
        if (containsAny(pkg, "camera", "gallery", "glimpse", "photos", "recorder", "soundrecorder",
                "screenrecord", "scanner")
                || containsAny(title, "camera", "gallery", "photo", "recorder")) {
            return MEDIA;
        }
        if (pkg.startsWith("com.google.") || pkg.startsWith("com.android.chrome")
                || pkg.startsWith("org.chromium.chrome")
                || containsAny(title, "google", "chrome")) {
            return GOOGLE;
        }
        if (containsAny(pkg, "notepad", "notes", "keep", "docs", "sheets", "slides", "notion",
                "calendar", "etar", "trello", "todo", "office", "word", "excel", "powerpoint",
                "evernote", "obsidian")
                || containsAny(title, "note", "calendar", "docs", "office", "chatgpt", "productivity")) {
            return PRODUCTIVITY;
        }
        if (containsAny(pkg, "settings", "documentsui", "files", "fileexplorer", "nextapp.fx",
                "calculator", "deskclock", "clock", "traceur", "updater", "seedvault", "stk",
                "terminal", "termux", "keyboard", "print", "bips", "weather", "wallpaper", "backup",
                "browser", "jelly", "firefox", "mozilla", "brave", "opera", "vivaldi", "duckduckgo")
                || containsAny(title, "setting", "calculator", "clock", "file", "terminal",
                "weather", "tool")) {
            return TOOLS;
        }
        return OTHERS;
    }

    /** Groups installed apps in the reference category order, keeping alphabetical order inside. */
    public static Map<String, List<AppEntry>> group(List<AppEntry> apps) {
        Map<String, List<AppEntry>> byCategory = new LinkedHashMap<>();
        for (String category : ORDER) {
            byCategory.put(category, new ArrayList<>());
        }
        if (apps != null) {
            for (AppEntry app : apps) {
                String category = categoryFor(app);
                if (!byCategory.containsKey(category)) {
                    category = OTHERS;
                }
                byCategory.get(category).add(app);
            }
        }
        Map<String, List<AppEntry>> result = new LinkedHashMap<>();
        for (String category : ORDER) {
            List<AppEntry> entries = byCategory.get(category);
            if (entries != null && !entries.isEmpty()) {
                result.put(category, entries);
            }
        }
        return result;
    }

    private static boolean containsAny(String haystack, String... needles) {
        for (String needle : needles) {
            if (haystack.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
