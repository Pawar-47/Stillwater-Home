package app.tabletlauncher.icons;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.util.LruCache;

import java.util.Map;

import app.tabletlauncher.apps.AppEntry;
import app.tabletlauncher.data.Prefs;

/**
 * Loads icons lazily and keeps a bounded constant-state cache shared by every visible tile.
 * Cache entries are measured in approximate kilobytes and cleared on low-memory callbacks.
 */
public final class IconLoader {
    private static final int CACHE_KB = 16 * 1024;
    private final Context context;
    private final PackageManager packageManager;
    private final Prefs prefs;
    private final IconPackManager packManager;
    private final android.util.DisplayMetrics displayMetrics;
    private final LruCache<String, Entry> cache;
    private IconPackManager.LoadedPack activePack;

    private static final class Entry {
        final Drawable.ConstantState state;
        final int sizeKb;

        Entry(Drawable.ConstantState state, int sizeKb) {
            this.state = state;
            this.sizeKb = sizeKb;
        }
    }

    public IconLoader(Context context) {
        this.context = context.getApplicationContext();
        this.packageManager = this.context.getPackageManager();
        this.prefs = new Prefs(this.context);
        this.packManager = new IconPackManager(this.context);
        this.displayMetrics = this.context.getResources().getDisplayMetrics();
        this.cache = new LruCache<String, Entry>(CACHE_KB) {
            @Override
            protected int sizeOf(String key, Entry value) {
                return value.sizeKb;
            }
        };
    }

    public IconPackManager packManager() {
        return packManager;
    }

    /** Sets the active pack loaded on a worker. Returns true when the active pack changed. */
    public boolean setActivePack(IconPackManager.LoadedPack pack) {
        String current = activePack == null ? null : activePack.packageName;
        String incoming = pack == null ? null : pack.packageName;
        if ((current == null && incoming == null) || (current != null && current.equals(incoming))) {
            activePack = pack;
            return false;
        }
        activePack = pack;
        cache.evictAll();
        return true;
    }

    public String activePackPackage() {
        return activePack == null ? null : activePack.packageName;
    }

    public Drawable iconFor(AppEntry app) {
        String mode = prefs.iconMode();
        if (mode.startsWith("pack:")) {
            String packPackage = mode.substring("pack:".length());
            if (activePack != null && activePack.packageName.equals(packPackage)) {
                Drawable packed = packedIcon(app, activePack);
                if (packed != null) {
                    return packed;
                }
            }
            return originalIcon(app);
        }
        if ("auto".equals(mode) && prefs.themedIcons()) {
            IconThemeRegistry.IconSpec spec = IconThemeRegistry.specFor(app.packageName, app.className);
            if (spec != null) {
                return themedIcon(spec, app.workProfile);
            }
        }
        return originalIcon(app);
    }

    private Drawable themedIcon(IconThemeRegistry.IconSpec spec, boolean badged) {
        String key = "themed:" + spec.id + ":" + badged;
        Drawable.ConstantState state = stateFromCache(key);
        if (state != null) {
            Drawable drawable = state.newDrawable(context.getResources());
            if (drawable != null) {
                return drawable;
            }
        }
        ThemedIconDrawable drawable = new ThemedIconDrawable(spec, badged);
        putState(key, drawable.getConstantState(), 2);
        return drawable;
    }

    private Drawable originalIcon(AppEntry app) {
        String key = "orig:" + app.key + ":" + displayMetrics.densityDpi;
        Drawable.ConstantState state = stateFromCache(key);
        if (state != null) {
            Drawable drawable = state.newDrawable(context.getResources());
            if (drawable != null) {
                return drawable;
            }
        }
        Drawable drawable;
        try {
            drawable = app.info.getBadgedIcon(displayMetrics.densityDpi);
        } catch (Exception | OutOfMemoryError e) {
            drawable = null;
        }
        if (drawable == null) {
            try {
                drawable = packageManager.getDefaultActivityIcon();
            } catch (Exception e) {
                drawable = context.getDrawable(android.R.drawable.sym_def_app_icon);
            }
        }
        if (drawable == null) {
            drawable = context.getDrawable(android.R.drawable.sym_def_app_icon);
        }
        putState(key, drawable.getConstantState(), estimateKb(drawable, 24));
        return drawable;
    }

    private Drawable packedIcon(AppEntry app, IconPackManager.LoadedPack pack) {
        String component = app.packageName + "/" + app.className;
        String key = "pack:" + pack.packageName + ":" + component + ":" + displayMetrics.densityDpi;
        Drawable.ConstantState state = stateFromCache(key);
        Drawable base = null;
        if (state != null) {
            base = state.newDrawable(context.getResources());
        }
        if (base == null) {
            Drawable loaded = pack.loadDrawable(component);
            if (loaded == null) {
                return null;
            }
            base = loaded;
            putState(key, base.getConstantState(), estimateKb(base, 12));
        }
        if (app.workProfile) {
            return new BadgeIconDrawable(base);
        }
        return base;
    }

    private Drawable.ConstantState stateFromCache(String key) {
        Entry entry = cache.get(key);
        return entry == null ? null : entry.state;
    }

    private void putState(String key, Drawable.ConstantState state, int sizeKb) {
        if (state != null) {
            cache.put(key, new Entry(state, Math.max(1, sizeKb)));
        }
    }

    private static int estimateKb(Drawable drawable, int fallbackKb) {
        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();
        if (width <= 0 || height <= 0) {
            return fallbackKb;
        }
        int maxDimension = Math.max(width, height);
        // Avoid counting absurd intrinsic sizes from malformed drawables.
        int clamped = Math.min(maxDimension, 512);
        return Math.max(fallbackKb, (clamped * clamped * 4) / 1024);
    }

    /** Removes cached entries associated with a package (after update or removal). */
    public void invalidatePackage(String packageName) {
        if (packageName == null) {
            return;
        }
        String needle = packageName + "/";
        Map<String, Entry> snapshot = cache.snapshot();
        for (String key : snapshot.keySet()) {
            if (key.contains(needle)) {
                cache.remove(key);
            }
        }
    }

    public void clear() {
        cache.evictAll();
    }
}
