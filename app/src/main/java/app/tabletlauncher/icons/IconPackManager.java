package app.tabletlauncher.icons;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.drawable.Drawable;

import org.xmlpull.v1.XmlPullParser;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Optional ADW-style icon packs, parsed only when the user selects one. */
public final class IconPackManager {
    private static final String[] PACK_ACTIONS = {
            "org.adw.launcher.THEMES",
            "org.adw.launcher.icons.ACTION_PICK_ICON",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME",
            "com.teslacoilsw.launcher.THEME",
            "com.gau.go.launcherex.theme"
    };

    private final Context context;
    private final PackageManager packageManager;

    public IconPackManager(Context context) {
        this.context = context.getApplicationContext();
        this.packageManager = this.context.getPackageManager();
    }

    public static final class PackInfo {
        public final String packageName;
        public final String label;

        PackInfo(String packageName, String label) {
            this.packageName = packageName;
            this.label = label;
        }
    }

    public static final class LoadedPack {
        public final String packageName;
        public final String label;
        private final Resources resources;
        private final Map<String, String> componentDrawables;

        LoadedPack(String packageName, String label, Resources resources,
                   Map<String, String> componentDrawables) {
            this.packageName = packageName;
            this.label = label;
            this.resources = resources;
            this.componentDrawables = componentDrawables;
        }

        public int mappedCount() {
            return componentDrawables.size();
        }

        Drawable loadDrawable(String componentString) {
            String name = componentDrawables.get(componentString);
            if (name == null || name.isEmpty()) {
                return null;
            }
            try {
                int id = resources.getIdentifier(name, "drawable", packageName);
                if (id == 0) {
                    id = resources.getIdentifier(name, "mipmap", packageName);
                }
                if (id == 0) {
                    return null;
                }
                Drawable drawable = resources.getDrawable(id, null);
                return drawable == null ? null : drawable.mutate();
            } catch (Exception | OutOfMemoryError e) {
                return null;
            }
        }
    }

    /** Called off the main thread. */
    public List<PackInfo> listInstalledPacks() {
        Map<String, String> byPackage = new HashMap<>();
        for (String action : PACK_ACTIONS) {
            try {
                Intent intent = new Intent(action);
                List<ResolveInfo> results = packageManager.queryIntentActivities(intent, 0);
                for (ResolveInfo info : results) {
                    if (info.activityInfo == null) {
                        continue;
                    }
                    String pkg = info.activityInfo.packageName;
                    if (pkg.equals(context.getPackageName()) || byPackage.containsKey(pkg)) {
                        continue;
                    }
                    String label = null;
                    try {
                        ApplicationInfo appInfo = packageManager.getApplicationInfo(pkg, 0);
                        CharSequence text = packageManager.getApplicationLabel(appInfo);
                        label = text == null ? null : text.toString();
                    } catch (Exception ignored) {
                        // Use activity label or package name below.
                    }
                    if (label == null || label.trim().isEmpty()) {
                        label = info.loadLabel(packageManager).toString();
                    }
                    byPackage.put(pkg, label);
                }
            } catch (Exception ignored) {
                // Try the next icon-pack intent.
            }
        }
        List<PackInfo> packs = new ArrayList<>();
        for (Map.Entry<String, String> entry : byPackage.entrySet()) {
            packs.add(new PackInfo(entry.getKey(), entry.getValue()));
        }
        final Collator collator = Collator.getInstance();
        Collections.sort(packs, (a, b) -> collator.compare(a.label, b.label));
        return packs;
    }

    /** Called off the main thread. Only mappings for wanted components are retained. */
    public LoadedPack loadPack(String packageName, Set<String> wantedComponents) {
        String label = packageName;
        Resources resources;
        try {
            ApplicationInfo appInfo = packageManager.getApplicationInfo(packageName, 0);
            label = packageManager.getApplicationLabel(appInfo).toString();
            resources = packageManager.getResourcesForApplication(appInfo);
        } catch (Exception e) {
            return new LoadedPack(packageName, label, null, new HashMap<>());
        }
        Map<String, String> mapping = new HashMap<>();
        if (resources == null) {
            return new LoadedPack(packageName, label, null, mapping);
        }
        XmlResourceParser parser = null;
        try {
            int id = resources.getIdentifier("appfilter", "xml", packageName);
            if (id != 0) {
                parser = resources.getXml(id);
                int event = parser.getEventType();
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && "item".equals(parser.getName())) {
                        String component = parser.getAttributeValue(null, "component");
                        String drawable = parser.getAttributeValue(null, "drawable");
                        if (component != null && drawable != null) {
                            String normalized = normalizeComponent(component);
                            if (!normalized.isEmpty()
                                    && (wantedComponents == null || wantedComponents.contains(normalized))) {
                                mapping.put(normalized, drawable);
                            }
                        }
                    }
                    event = parser.next();
                }
            }
        } catch (Exception | OutOfMemoryError ignored) {
            // Treat as an icon pack with no usable map.
        } finally {
            if (parser != null) {
                try {
                    parser.close();
                } catch (Exception ignored) {
                    // Nothing to do.
                }
            }
        }
        return new LoadedPack(packageName, label, resources, mapping);
    }

    public static Set<String> wantedComponents(List<String> componentStrings) {
        return new HashSet<>(componentStrings);
    }

    static String normalizeComponent(String raw) {
        String value = raw.trim();
        if (value.startsWith("ComponentInfo{") && value.endsWith("}")) {
            value = value.substring("ComponentInfo{".length(), value.length() - 1);
        }
        return value.replace(' ', '\0').replace("\0", "");
    }
}
