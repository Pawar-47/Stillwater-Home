package app.tabletlauncher.icons;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Extensible original icon theme. Add a package or component mapping here; no other launcher code
 * needs to change. Unmapped user applications keep their original adaptive icons.
 */
public final class IconThemeRegistry {
    public static final class IconSpec {
        public final String id;
        public final int topColor;
        public final int bottomColor;
        public final String glyph;

        IconSpec(String id, int topColor, int bottomColor, String glyph) {
            this.id = id;
            this.topColor = topColor;
            this.bottomColor = bottomColor;
            this.glyph = glyph;
        }
    }

    private static final Map<String, IconSpec> BY_PACKAGE = new HashMap<>();
    private static final Map<String, IconSpec> BY_COMPONENT = new HashMap<>();

    private IconThemeRegistry() {
    }

    private static void add(IconSpec spec, String... packages) {
        for (String packageName : packages) {
            BY_PACKAGE.put(packageName, spec);
        }
    }

    static {
        IconSpec phone = spec("phone", 0xFF5FE08A, 0xFF1E9E58, "phone");
        IconSpec chat = spec("chat", 0xFF6BE0D2, 0xFF138C88, "chat");
        IconSpec message = spec("message", 0xFF63E184, 0xFF1DA552, "art:message");
        IconSpec contacts = spec("contacts", 0xFF5AA9FF, 0xFF1B66E0, "contacts");
        IconSpec camera = spec("camera", 0xFF6B7284, 0xFF2B2F3B, "camera");
        IconSpec gallery = spec("gallery", 0xFFFFFFFF, 0xFFF0F1F4, "art:gallery");
        IconSpec clock = spec("clock", 0xFFFFFFFF, 0xFFF0F1F4, "art:clock");
        IconSpec calendar = spec("calendar", 0xFFFFFFFF, 0xFFF0F1F4, "art:calendar");
        IconSpec calculator = spec("calculator", 0xFF3B3C46, 0xFF17181D, "art:calculator");
        IconSpec settings = spec("settings", 0xFFB8C0CC, 0xFF6E7888, "settings");
        IconSpec files = spec("files", 0xFFFFFFFF, 0xFFF0F1F4, "art:files");
        IconSpec music = spec("music", 0xFFFF6E9B, 0xFFE62E5C, "music");
        IconSpec browser = spec("browser", 0xFF63C7FF, 0xFF2463E0, "art:compass");
        IconSpec store = spec("store", 0xFF5EE0AE, 0xFF109B78, "store");
        IconSpec playstore = spec("playstore", 0xFFFFFFFF, 0xFFF0F1F4, "art:playstore");
        IconSpec video = spec("video", 0xFFFF7A78, 0xFFD41F35, "play");
        IconSpec youtube = spec("youtube", 0xFFFFFFFF, 0xFFF0F1F4, "art:youtube");
        IconSpec mail = spec("mail", 0xFF3E9BFF, 0xFF1765DD, "art:mail");
        IconSpec gmail = spec("gmail", 0xFFFFFFFF, 0xFFF0F1F4, "art:gmail");
        IconSpec maps = spec("maps", 0xFF8FD98A, 0xFF2C9B66, "maps");
        IconSpec gmaps = spec("gmaps", 0xFFFFFFFF, 0xFFF0F1F4, "art:maps");
        IconSpec notes = spec("notes", 0xFFFFFFFF, 0xFFF0F1F4, "art:notes");
        IconSpec weather = spec("weather", 0xFF72C9FF, 0xFF2A7EED, "weather");
        IconSpec recorder = spec("recorder", 0xFFFF9C8E, 0xFFD9413F, "mic");
        IconSpec radio = spec("radio", 0xFFB9A3FF, 0xFF6B4AE0, "radio");
        IconSpec tv = spec("tv", 0xFF7484A5, 0xFF2A334B, "tv");
        IconSpec backup = spec("backup", 0xFF8CD9D0, 0xFF247F8A, "backup");
        IconSpec update = spec("update", 0xFF7FD5FF, 0xFF2776C9, "update");
        IconSpec terminal = spec("terminal", 0xFF5B657A, 0xFF141821, "terminal");
        IconSpec shield = spec("shield", 0xFF72B5FF, 0xFF2B51C7, "shield");
        IconSpec wallpaper = spec("wallpaper", 0xFFF0A8D0, 0xFF9A4ED0, "gallery");
        IconSpec health = spec("health", 0xFFFF8DA8, 0xFFD93468, "health");
        IconSpec system = spec("system", 0xFF9BB2C9, 0xFF4D6079, "system");
        IconSpec books = spec("books", 0xFFFFC07A, 0xFFD26C2A, "books");
        IconSpec podcast = spec("podcast", 0xFFC58CFF, 0xFF6B2DD0, "podcast");
        IconSpec wallet = spec("wallet", 0xFF7EDBB5, 0xFF167A63, "wallet");
        IconSpec cloud = spec("cloud", 0xFF8BC9FF, 0xFF2F78DB, "cloud");
        IconSpec search = spec("search", 0xFF6FC6FF, 0xFF2B5FD9, "search");
        IconSpec sim = spec("sim", 0xFF8FD9A8, 0xFF2B8A5A, "sim");
        IconSpec emergency = spec("emergency", 0xFFFF8A8A, 0xFFD82C2C, "emergency");
        IconSpec pulse = spec("pulse", 0xFF7ED8D0, 0xFF1C808C, "pulse");
        IconSpec social = spec("social", 0xFF6AA9FF, 0xFF2454C7, "contacts");
        IconSpec lock = spec("lock", 0xFF9EABBF, 0xFF3B465E, "lock");
        IconSpec news = spec("news", 0xFFFF9D7A, 0xFFD4442A, "notes");
        IconSpec game = spec("game", 0xFF9B8CFF, 0xFF4C3BC7, "game");
        IconSpec playgames = spec("playgames", 0xFF6BE38B, 0xFF1A9F56, "game");
        IconSpec chrome = spec("chrome", 0xFFFFFFFF, 0xFFF0F1F4, "art:chrome");
        IconSpec drive = spec("drive", 0xFFFFFFFF, 0xFFF0F1F4, "art:drive");
        IconSpec chatgpt = spec("chatgpt", 0xFF343943, 0xFF111318, "chatgpt");
        IconSpec dive = spec("dive", 0xFF74DCFF, 0xFF1876D2, "dive");
        IconSpec firefox = spec("firefox", 0xFFFFB05E, 0xFF8B3FD9, "firefox");
        IconSpec fx = spec("fx", 0xFF65758B, 0xFF273246, "fx");
        IconSpec google = spec("google", 0xFFFFFFFF, 0xFFF0F1F4, "art:google");
        IconSpec notepad = spec("notepad", 0xFFFFFFFF, 0xFFF0F1F4, "art:notes");
        IconSpec whatsapp = spec("whatsapp", 0xFF6CE28D, 0xFF1E9E56, "whatsapp");
        IconSpec shopping = spec("shopping", 0xFFFFC46B, 0xFFD95B1E, "cart");
        IconSpec assistant = spec("assistant", 0xFF63D8FF, 0xFF1B6FE0, "assistant");
        IconSpec kids = spec("kids", 0xFF7EE8C8, 0xFF19A6A0, "star");

        add(phone, "com.android.dialer", "com.android.phone", "com.google.android.dialer",
                "org.lineageos.dialer", "org.lineageos.phone", "com.android.server.telecom");
        add(message, "com.android.messaging", "com.android.mms", "com.google.android.apps.messaging",
                "org.lineageos.messaging", "com.android.cellbroadcastreceiver",
                "com.android.cellbroadcastreceiver.module");
        add(chat, "com.whatsapp.w4b", "org.telegram.messenger",
                "org.telegram.messenger.web", "org.telegram.plus", "com.discord",
                "com.Slack", "com.slack", "org.thoughtcrime.securesms", "im.vector.app",
                "org.matrix.android", "com.facebook.orca", "jp.naver.line.android",
                "com.viber.voip", "com.google.android.apps.messaging.chat");
        BY_PACKAGE.put("com.whatsapp", whatsapp);
        add(contacts, "com.android.contacts", "com.google.android.contacts",
                "org.lineageos.contacts", "com.android.social");
        add(camera, "com.android.camera2", "com.android.camera", "org.lineageos.camera2",
                "org.lineageos.snap", "org.lineageos.aperture", "com.google.android.GoogleCamera",
                "com.google.android.apps.camera", "org.codeaurora.snapcam", "com.android.Mgc",
                "com.sec.android.app.camera", "com.oneplus.camera", "com.oppo.camera",
                "com.xiaomi.camera");
        add(gallery, "com.android.gallery3d", "org.lineageos.gallery", "org.lineageos.glimpse",
                "com.google.android.apps.photos", "com.simplemobiletools.gallery.pro",
                "com.miui.gallery", "com.sec.android.gallery3d", "com.coloros.gallery3d");
        add(clock, "com.android.deskclock", "com.google.android.deskclock",
                "org.lineageos.deskclock", "com.sec.android.app.clockpackage");
        add(calendar, "com.android.calendar", "com.google.android.calendar",
                "org.lineageos.calendar", "org.lineageos.etar", "com.etar.calendar",
                "com.samsung.android.calendar", "com.coloros.calendar");
        add(calculator, "com.android.calculator2", "com.android.calculator",
                "com.google.android.calculator", "org.lineageos.calculator",
                "com.simplemobiletools.calculator", "com.sec.android.app.popupcalculator",
                "com.coloros.calculator");
        add(settings, "com.android.settings", "com.android.settings.intelligence",
                "org.lineageos.lineagesettings", "org.lineageos.lineageparts",
                "org.lineageos.settings", "com.android.traceur");
        add(files, "com.android.documentsui", "com.google.android.documentsui",
                "org.lineageos.documentsui", "com.android.fileexplorer", "com.mixplorer",
                "com.mixplorer.silver", "com.marc.files", "me.zhanghai.android.files",
                "com.google.android.apps.nbu.files", "com.asus.filemanager",
                "com.sec.android.app.myfiles", "com.coloros.filemanager");
        add(music, "com.android.music", "org.lineageos.music", "org.lineageos.eleven",
                "org.lineageos.twelve", "com.google.android.apps.youtube.music",
                "com.spotify.music", "com.amazon.mp3", "com.apple.android.music",
                "com.samsung.android.app.music", "com.coloros.music");
        add(browser, "org.lineageos.jelly", "com.android.browser",
                "com.chrome.beta", "com.chrome.dev", "com.chrome.canary",
                "org.mozilla.fenix", "org.mozilla.focus", "com.brave.browser", "com.microsoft.emmx",
                "com.opera.browser", "com.opera.mini.native", "com.vivaldi.browser",
                "com.duckduckgo.mobile.android", "com.kiwibrowser.browser",
                "org.torproject.torbrowser", "com.ecosia.android", "com.qwant.liberty",
                "com.android.htmlviewer");
        add(chrome, "com.android.chrome", "org.chromium.chrome");
        add(firefox, "org.mozilla.firefox", "org.mozilla.firefox_beta", "org.mozilla.firefox.nightly");
        add(whatsapp, "com.whatsapp", "com.whatsapp.w4b");
        add(store, "org.fdroid.fdroid", "com.aurora.store",
                "com.aurora.store.nightly", "com.amazon.venezia", "com.sec.android.app.samsungapps",
                "com.xiaomi.market", "com.heytap.market", "com.huawei.appmarket");
        BY_PACKAGE.put("com.android.vending", playstore);
        add(video, "com.google.android.apps.youtube.kids", "com.netflix.mediaclient",
                "org.schabi.newpipe", "com.github.libretube", "org.videolan.vlc",
                "org.videolan.vlc.betav7neon", "com.disney.disneyplus", "com.prime.video",
                "com.hbo.hbonow", "tv.twitch.android.app", "com.zhiliaoapp.musically",
                "com.ss.android.ugc.trill", "us.zoom.videomeetings", "com.google.android.apps.meetings",
                "org.jitsi.meet", "com.skype.raider", "com.whatsapp.video");
        add(youtube, "com.google.android.youtube", "com.google.android.apps.youtube");
        BY_PACKAGE.put("com.google.android.gm", gmail);
        add(mail, "com.android.email", "org.lineageos.email",
                "com.microsoft.office.outlook", "me.proton.android.mail", "com.fsck.k9",
                "net.thunderbird.android", "com.yahoo.mobile.client.android.mail",
                "com.samsung.android.email.provider", "com.coloros.email");
        BY_PACKAGE.put("com.google.android.apps.maps", gmaps);
        add(maps, "net.osmand.plus", "app.organicmaps",
                "com.mapswithme.maps.pro", "ru.yandex.yandexmaps", "com.mapbox.mapbox",
                "com.autonavi.minimap", "com.baidu.BaiduMap");
        add(notes, "com.google.android.keep", "com.google.android.apps.docs.editors.docs",
                "com.google.android.apps.docs.editors.sheets", "com.google.android.apps.docs.editors.slides",
                "notion.id", "com.samsung.android.app.notes", "com.coloros.notepad",
                "com.miui.notes", "org.lineageos.notepad", "com.android.notepad",
                "com.simplemobiletools.notes.pro", "org.standardnotes.standardnotes");
        BY_PACKAGE.put("com.simplemobiletools.notes.pro", notepad);
        add(weather, "com.android.weather", "com.google.android.apps.weather",
                "org.lineageos.weather", "com.sec.android.daemonapp", "com.coloros.weather2");
        add(recorder, "org.lineageos.recorder", "com.android.soundrecorder",
                "com.google.android.apps.recorder", "com.sec.android.app.voicenote",
                "com.coloros.soundrecorder");
        add(radio, "org.lineageos.fmradio", "com.android.fmradio", "com.caf.fmradio",
                "com.google.android.apps.radios", "com.sec.android.app.fm");
        add(tv, "com.android.tv", "com.google.android.videos", "com.google.android.apps.tv.launcherx");
        add(backup, "com.stevesoltys.seedvault", "org.lineageos.seedvault", "com.google.android.apps.nbu.backup");
        add(update, "org.lineageos.updater", "com.android.updater", "com.google.android.gms.updater");
        add(terminal, "com.android.terminal", "com.termux", "com.termux.x11", "org.connectbot");
        add(shield, "org.torproject.android", "com.beemdevelopment.aegis",
                "com.x8bit.bitwarden", "com.kunzisoft.keepass.libre", "com.android.keychain",
                "com.bitwarden.mobile");
        add(wallpaper, "org.lineageos.backgrounds", "com.android.wallpaperpicker",
                "com.android.wallpaper.livepicker", "com.google.android.apps.wallpaper");
        add(health, "org.lineageos.health", "com.google.android.apps.fitness",
                "com.samsung.android.app.shealth", "com.coloros.health", "com.mi.health");
        add(books, "com.google.android.apps.books", "org.readera", "com.kindle",
                "com.amazon.kindle", "com.fbreader", "org.geometerplus.zlibrary.ui.android");
        add(podcast, "de.danoeh.antennapod", "com.google.android.apps.podcasts",
                "com.pocketcasts", "au.com.shiftyjelly.pocketcasts");
        add(wallet, "com.google.android.apps.walletnfcrel", "com.paypal.android.p2pmobile",
                "com.samsung.android.spay", "com.phonepe.app", "com.google.android.apps.nbu.paisa.user");
        add(cloud, "com.google.android.apps.docs", "com.microsoft.skydrive", "com.dropbox.android",
                "com.box.android", "com.nextcloud.client", "org.nextcloud");
        BY_PACKAGE.put("com.google.android.apps.docs", drive);
        BY_PACKAGE.put("com.google.android.apps.docs.drive", drive);
        add(search, "com.google.android.apps.searchlite",
                "com.android.quicksearchbox", "com.ecosia.android.search");
        BY_PACKAGE.put("com.google.android.googlequicksearchbox", google);
        add(chatgpt, "com.openai.chatgpt", "com.openai.chatgpt.dev");
        add(dive, "com.miniclip.flipdiving", "com.hutchgames.flipdiving",
                "com.miniclip.flipdiving2", "com.flipdiving.game");
        BY_PACKAGE.put("nextapp.fx", fx);
        BY_PACKAGE.put("nextapp.fx.r", fx);
        BY_PACKAGE.put("org.lineageos.notepad", notepad);
        BY_PACKAGE.put("com.android.notepad", notepad);
        add(sim, "com.android.stk", "com.android.stk2", "com.android.phone.sim");
        add(emergency, "com.android.emergency", "com.android.emergency.info");
        add(pulse, "com.android.traceur", "com.google.android.apps.healthdata",
                "com.sec.android.app.shealth.monitor");
        add(social, "com.facebook.katana", "com.facebook.lite", "com.instagram.android",
                "com.linkedin.android", "com.pinterest", "com.reddit.frontpage",
                "io.reddit.frontpage", "com.tumblr", "com.snapchat.android",
                "com.twitter.android", "com.x.android");
        add(lock, "com.android.vpndialogs", "com.android.managedprovisioning",
                "com.google.android.apps.authenticator2", "com.authy.authy");
        add(news, "com.google.android.apps.magazines", "com.android.news", "flipboard.app",
                "com.medium.reader", "com.reddit.frontpage.news");
        add(game, "com.android.game", "com.discord.games");
        BY_PACKAGE.put("com.google.android.play.games", playgames);
        add(system, "com.android.systemui", "com.android.launcher3", "org.lineageos.trebuchet",
                "com.google.android.apps.nexuslauncher", "com.android.providers",
                "com.android.captiveportallogin", "com.android.sharedstoragebackup");

        // Fire OS / Amazon apps found on Fire HD tablets.
        add(browser, "com.amazon.cloud9", "com.amazon.cloud9.kids");
        add(gallery, "com.amazon.photos", "com.amazon.drive");
        add(settings, "com.amazon.tv.settings", "com.amazon.tv.settings.v2", "com.amazon.settings");
        add(camera, "com.amazon.camera");
        add(books, "com.audible.application", "com.amazon.audible");
        add(music, "com.amazon.mp3", "com.amazon.music");
        add(video, "com.amazon.avod.thirdpartyclient", "com.amazon.avod", "com.amazon.firetv",
                "com.amazon.imdb", "com.amazon.imdb.tv.mobile.app");
        add(store, "com.amazon.venezia", "com.amazon.appstore", "com.amazon.appstore.kids");
        add(shopping, "com.amazon.mshop.android.shopping", "com.amazon.mshop.android.shopping.sandbox",
                "com.amazon.windowshop", "com.amazon.mShop.android.shopping");
        add(assistant, "com.amazon.dee.app", "com.amazon.dee.app.sandbox", "com.amazon.alexa");
        add(kids, "com.amazon.tahoe", "com.amazon.kids", "com.amazon.freetime");
        add(system, "com.amazon.firelauncher", "com.amazon.device.help", "com.amazon.dcp",
                "com.amazon.kindle.kso", "com.amazon.imp");

        // Component-specific overrides can be added here at any time.
        BY_COMPONENT.put("com.google.android.apps.photos/com.google.android.apps.photos.home.HomeActivity", gallery);
        BY_COMPONENT.put("com.google.android.apps.maps/com.google.android.maps.MapsActivity", maps);
    }

    private static IconSpec spec(String id, int top, int bottom, String glyph) {
        return new IconSpec(id, top, bottom, glyph);
    }

    public static IconSpec specFor(String packageName, String className) {
        if (packageName == null) {
            return null;
        }
        if (className != null) {
            IconSpec exact = BY_COMPONENT.get(packageName + "/" + className);
            if (exact != null) {
                return exact;
            }
        }
        IconSpec mapped = BY_PACKAGE.get(packageName);
        if (mapped != null) {
            return mapped;
        }
        String lower = packageName.toLowerCase(Locale.ROOT);
        // Keyword fallbacks keep the theme useful for renamed builds of the same popular apps.
        if (lower.contains("flipdiving") || lower.contains("flip.diving")) {
            return BY_PACKAGE.get("com.miniclip.flipdiving");
        }
        if (lower.contains("chatgpt")) {
            return BY_PACKAGE.get("com.openai.chatgpt");
        }
        if (lower.contains("notepad")) {
            return BY_PACKAGE.get("org.lineageos.notepad");
        }
        if (lower.equals("nextapp.fx") || lower.startsWith("nextapp.fx.")) {
            return BY_PACKAGE.get("nextapp.fx");
        }
        if (lower.startsWith("org.lineageos.")) {
            String rest = lower.substring("org.lineageos.".length());
            IconSpec byWord = specForWord(rest);
            return byWord != null ? byWord : BY_PACKAGE.get("org.lineageos.settings");
        }
        if (lower.startsWith("com.amazon.")) {
            IconSpec byWord = specForWord(lower.substring("com.amazon.".length()));
            return byWord != null ? byWord : byPackage("store");
        }
        if (lower.startsWith("com.android.")) {
            IconSpec byWord = specForWord(lower.substring("com.android.".length()));
            return byWord != null ? byWord : byPackage("system");
        }
        return null;
    }

    private static IconSpec byPackage(String id) {
        for (IconSpec spec : BY_PACKAGE.values()) {
            if (spec.id.equals(id)) {
                return spec;
            }
        }
        return null;
    }

    private static IconSpec specForWord(String word) {
        if (word.contains("camera") || word.contains("snap") || word.contains("aperture")) {
            return byPackage("camera");
        }
        if (word.contains("gallery") || word.contains("glimpse") || word.contains("photo")) {
            return byPackage("gallery");
        }
        if (word.contains("music") || word.contains("eleven") || word.contains("twelve") || word.contains("audio")) {
            return byPackage("music");
        }
        if (word.contains("calendar") || word.contains("etar")) {
            return byPackage("calendar");
        }
        if (word.contains("browser") || word.contains("jelly")) {
            return byPackage("browser");
        }
        if (word.contains("recorder") || word.contains("sound")) {
            return byPackage("recorder");
        }
        if (word.contains("radio") || word.contains("fm")) {
            return byPackage("radio");
        }
        if (word.contains("updater") || word.contains("update")) {
            return byPackage("update");
        }
        if (word.contains("backup") || word.contains("seedvault")) {
            return byPackage("backup");
        }
        if (word.contains("wallpaper") || word.contains("background")) {
            return byPackage("wallpaper");
        }
        if (word.contains("clock") || word.contains("deskclock")) {
            return byPackage("clock");
        }
        if (word.contains("calculator")) {
            return byPackage("calculator");
        }
        if (word.contains("message") || word.contains("sms") || word.contains("mms")) {
            return byPackage("message");
        }
        if (word.contains("dialer") || word.contains("phone") || word.contains("telecom")) {
            return byPackage("phone");
        }
        if (word.contains("contact")) {
            return byPackage("contacts");
        }
        if (word.contains("file") || word.contains("document")) {
            return byPackage("files");
        }
        if (word.contains("mail") || word.contains("email")) {
            return byPackage("mail");
        }
        if (word.contains("weather")) {
            return byPackage("weather");
        }
        if (word.contains("health") || word.contains("fitness")) {
            return byPackage("health");
        }
        if (word.contains("setting") || word.contains("parts")) {
            return byPackage("settings");
        }
        if (word.contains("terminal") || word.contains("shell")) {
            return byPackage("terminal");
        }
        if (word.contains("store") || word.contains("market")) {
            return byPackage("store");
        }
        if (word.contains("note")) {
            return byPackage("notes");
        }
        if (word.contains("kindle") || word.contains("book") || word.contains("read")) {
            return byPackage("books");
        }
        if (word.contains("shop")) {
            return byPackage("shopping");
        }
        if (word.contains("photo")) {
            return byPackage("gallery");
        }
        return null;
    }

    /** All distinct glyph names, used by unit tests and asset documentation. */
    public static java.util.Set<String> glyphNames() {
        java.util.Set<String> names = new java.util.HashSet<>();
        for (IconSpec spec : BY_PACKAGE.values()) {
            names.add(spec.glyph);
        }
        return names;
    }
}
