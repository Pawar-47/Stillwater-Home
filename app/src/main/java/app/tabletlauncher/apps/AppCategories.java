package app.tabletlauncher.apps;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Local, offline heuristic categories used by the reference-style grouped App Library. */
public final class AppCategories {
    public static final String ALL = "All";
    public static final String SUGGESTIONS = "Suggestions";
    public static final String PRODUCTIVITY = "Productivity";
    public static final String CREATIVITY = "Creativity";
    public static final String ENTERTAINMENT = "Entertainment";
    public static final String SOCIAL = "Social";
    public static final String UTILITIES = "Utilities";
    public static final String GAMES = "Games";
    public static final String OTHER = "Other";

    /** Card order in the App Library (Suggestions is added first by the overlay). */
    public static final String[] ORDER = {
            PRODUCTIVITY, CREATIVITY, ENTERTAINMENT, SOCIAL, UTILITIES, GAMES, OTHER
    };

    private AppCategories() {
    }

    public static String categoryFor(AppEntry app) {
        return categoryFor(app.packageName, app.label);
    }

    public static String categoryFor(String packageName, String label) {
        String pkg = packageName == null ? "" : packageName.toLowerCase(Locale.ROOT);
        String title = AppEntry.normalize(label == null ? "" : label);

        // Games.
        if (pkg.equals("com.google.android.play.games")
                || containsAny(pkg, "game", "flipdiving", "flip.diving", "minecraft", "roblox",
                "supercell", "pubg", "amongus", "chess", "solitaire", "sudoku", "miniclip",
                "gamecircle", "amazon.kids")
                || containsAny(title, "game", "diving", "chess", "solitaire", "sudoku",
                "puzzle", "minecraft", "roblox")) {
            return GAMES;
        }

        // Social / messaging networks.
        if (containsAny(pkg, "facebook", "instagram", "twitter", "x.android", "snapchat", "reddit",
                "linkedin", "pinterest", "musically", "trill", "threads", "tumblr", "mastodon", "bluesky",
                "whatsapp", "telegram", "signal", "discord", "slack", "messenger", "viber", "line.android",
                "zoom", "meetings", "teams")
                || containsAny(title, "facebook", "instagram", "twitter", "snapchat", "reddit",
                "linkedin", "tiktok", "threads", "whatsapp", "telegram", "signal", "discord", "slack",
                "messenger", "zoom")) {
            return SOCIAL;
        }

        // Creativity: camera, photos, gallery, recording, drawing.
        if (containsAny(pkg, "camera", "gallery", "glimpse", "photos", "recorder", "soundrecorder",
                "screenrecord", "scanner", "sketch", "paint", "photo", "video.editor", "inshot", "canva", "capcut")
                || containsAny(title, "camera", "gallery", "photo", "recorder", "sketch", "drawing",
                "design", "canva", "editor")) {
            return CREATIVITY;
        }

        // Entertainment: video, music, podcasts, radio.
        if (containsAny(pkg, "youtube", "netflix", "spotify", "music", "eleven", "twelve", "video",
                "vlc", "twitch", "newpipe", "libretube", "podcast", "antenna", "radio", "fmradio",
                "disney", "prime.video", "hbo.", "soundcloud", "deezer", "tunein",
                "amazon.avod", "amazon.mp3", "audible", "amazon.firetv", "amazon.imdb")
                || containsAny(title, "youtube", "netflix", "music", "spotify", "video", "podcast",
                "radio", "cinema", "tv", "prime video", "audible")) {
            return ENTERTAINMENT;
        }

        // Productivity: files, notes, calendar, documents, mail, drives.
        if (containsAny(pkg, "documentsui", "fileexplorer", "filemanager", "nextapp.fx", "notepad", "notes", "keep",
                "docs", "sheets", "slides", "notion", "calendar", "etar", "trello", "todo", "office",
                "word", "excel", "powerpoint", "evernote", "obsidian", "reminder", "mail", "gmail",
                "outlook", "proton", "thunderbird", "fsck.k9", "skydrive", "dropbox", "box.android",
                "nextcloud", "drive")
                || containsAny(title, "note", "calendar", "docs", "office", "reminder", "mail",
                "drive", "files", "file", "productivity", "slack", "kindle", "notebook")) {
            return PRODUCTIVITY;
        }

        // Utilities: settings, clock, calculator, maps, phone basics, system tools.
        if (containsAny(pkg, "settings", "deskclock", "clock", "calculator", "weather", "maps",
                "osmand", "organicmaps", "mapswithme", "yandexmaps", "mapbox", "terminal", "termux",
                "traceur", "updater", "seedvault", "stk", "keyboard", "print", "bips", "wallpaper",
                "backup", "dialer", "phone", "messag", "mms", "contacts", "telecom", "files", "browser",
                "jelly", "chrome", "firefox", "mozilla", "brave", "opera", "vivaldi", "duckduckgo",
                "cloud9", "silk")
                || containsAny(title, "setting", "calculator", "clock", "file", "terminal", "weather",
                "maps", "phone", "messag", "contact", "browser", "chrome", "google", "tool",
                "silk", "internet")) {
            return UTILITIES;
        }

        // Store, search, AI assistants, books and everything else.
        return OTHER;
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
                    category = OTHER;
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
