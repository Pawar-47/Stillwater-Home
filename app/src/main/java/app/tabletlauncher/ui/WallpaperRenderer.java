package app.tabletlauncher.ui;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;

/**
 * Catalogue of bundled iPadOS-style wallpapers. Real images live in assets/wallpapers; this class
 * provides names, fallback gradients while an image loads, and the automatic accent colour.
 */
public final class WallpaperRenderer {
    public static final String IPADOS17_LAKE = "ipados17_lake";
    public static final String IPADOS17_LIGHT = "ipados17_light";
    public static final String IPADOS17_DARK = "ipados17_dark";
    public static final String DESERT_PEAK_DAY = "desert_peak_day";
    public static final String DESERT_PEAK_NIGHT = "desert_peak_night";
    public static final String LAKE_CLIFF_DAY = "lake_cliff_day";
    public static final String LAKE_CLIFF_NIGHT = "lake_cliff_night";
    public static final String LAKE_BEACH_DAY = "lake_beach_day";
    public static final String DEFAULT = IPADOS17_LAKE;
    public static final String[] PRESETS = {
            IPADOS17_LAKE, IPADOS17_LIGHT, IPADOS17_DARK,
            DESERT_PEAK_DAY, DESERT_PEAK_NIGHT,
            LAKE_CLIFF_DAY, LAKE_CLIFF_NIGHT, LAKE_BEACH_DAY
    };

    private WallpaperRenderer() {
    }

    public static String displayName(String id) {
        if (IPADOS17_LAKE.equals(id)) {
            return "iPadOS Lake";
        }
        if (IPADOS17_LIGHT.equals(id)) {
            return "iPadOS Light";
        }
        if (IPADOS17_DARK.equals(id)) {
            return "iPadOS Dark";
        }
        if (DESERT_PEAK_DAY.equals(id)) {
            return "Desert Peak Day";
        }
        if (DESERT_PEAK_NIGHT.equals(id)) {
            return "Desert Peak Night";
        }
        if (LAKE_CLIFF_DAY.equals(id)) {
            return "Lake Cliff Day";
        }
        if (LAKE_CLIFF_NIGHT.equals(id)) {
            return "Lake Cliff Night";
        }
        if (LAKE_BEACH_DAY.equals(id)) {
            return "Lake Beach Day";
        }
        if ("custom".equals(id)) {
            return "Your photo";
        }
        return "iPadOS Lake";
    }

    public static String assetPath(String id) {
        String safe = isPreset(id) ? id : DEFAULT;
        return "wallpapers/" + safe + ".heic";
    }

    public static int accentFor(String id) {
        if (IPADOS17_LIGHT.equals(id)) {
            return 0xFF5B8DEF;
        }
        if (IPADOS17_DARK.equals(id)) {
            return 0xFF7C6BFF;
        }
        if (DESERT_PEAK_DAY.equals(id) || DESERT_PEAK_NIGHT.equals(id)) {
            return 0xFFFF8A4C;
        }
        if (LAKE_CLIFF_DAY.equals(id) || LAKE_CLIFF_NIGHT.equals(id)) {
            return 0xFF2AA7C9;
        }
        if (LAKE_BEACH_DAY.equals(id)) {
            return 0xFFE8A857;
        }
        return 0xFF4F8CFF;
    }

    /** Fallback colours used before the image is decoded and for tiny blurred swatches. */
    public static int[] fallbackColors(String id) {
        if (IPADOS17_LIGHT.equals(id)) {
            return new int[]{0xFF9CC4F2, 0xFFF2E3D5};
        }
        if (IPADOS17_DARK.equals(id)) {
            return new int[]{0xFF111730, 0xFF3A3470};
        }
        if (DESERT_PEAK_DAY.equals(id)) {
            return new int[]{0xFFE7A768, 0xFF7D4B37};
        }
        if (DESERT_PEAK_NIGHT.equals(id)) {
            return new int[]{0xFF1A2037, 0xFF5C3A54};
        }
        if (LAKE_CLIFF_DAY.equals(id)) {
            return new int[]{0xFF3F95BD, 0xFF1E4D60};
        }
        if (LAKE_CLIFF_NIGHT.equals(id)) {
            return new int[]{0xFF0D1A2E, 0xFF2C4962};
        }
        if (LAKE_BEACH_DAY.equals(id)) {
            return new int[]{0xFF7FB6D8, 0xFFD9B88A};
        }
        return new int[]{0xFF1D4FC2, 0xFF7458E0};
    }

    public static boolean isPreset(String id) {
        for (String preset : PRESETS) {
            if (preset.equals(id)) {
                return true;
            }
        }
        return false;
    }

    /** Gradient placeholder drawn until the bundled photograph is decoded. */
    public static void draw(Canvas canvas, float w, float h, String id) {
        if (w <= 0 || h <= 0) {
            return;
        }
        int[] colors = fallbackColors(id);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, w, h, new int[]{colors[0], colors[1]}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(new RadialGradient(w * 0.78f, h * 0.16f, Math.max(w, h) * 0.55f,
                new int[]{0x55FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(w * 0.78f, h * 0.16f, Math.max(w, h) * 0.55f, paint);
        paint.setShader(null);
    }
}
