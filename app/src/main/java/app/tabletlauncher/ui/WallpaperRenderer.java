package app.tabletlauncher.ui;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

/** Original, vector-drawn lakeside wallpapers. No photographs or bundled bitmaps are required. */
public final class WallpaperRenderer {
    public static final String AURORA = "aurora";
    public static final String LAKE_DUSK = "lake_dusk";
    public static final String ALPINE_DAWN = "alpine_dawn";
    public static final String MIST_VALLEY = "mist_valley";
    public static final String QUIET_NIGHT = "quiet_night";
    public static final String DEFAULT = AURORA;
    public static final String[] PRESETS = {AURORA, LAKE_DUSK, ALPINE_DAWN, MIST_VALLEY, QUIET_NIGHT};

    private WallpaperRenderer() {
    }

    public static String displayName(String id) {
        if (AURORA.equals(id)) {
            return "Aurora";
        }
        if (LAKE_DUSK.equals(id)) {
            return "Lake Dusk";
        }
        if (ALPINE_DAWN.equals(id)) {
            return "Alpine Dawn";
        }
        if (MIST_VALLEY.equals(id)) {
            return "Mist Valley";
        }
        if (QUIET_NIGHT.equals(id)) {
            return "Quiet Night";
        }
        if ("custom".equals(id)) {
            return "Your photo";
        }
        return "Aurora";
    }

    public static boolean isPreset(String id) {
        for (String preset : PRESETS) {
            if (preset.equals(id)) {
                return true;
            }
        }
        return false;
    }

    public static void draw(Canvas canvas, float w, float h, String id) {
        if (w <= 0 || h <= 0) {
            return;
        }
        if (AURORA.equals(id) || id == null || (!LAKE_DUSK.equals(id) && !ALPINE_DAWN.equals(id)
                && !MIST_VALLEY.equals(id) && !QUIET_NIGHT.equals(id))) {
            drawAurora(canvas, w, h);
        } else if (ALPINE_DAWN.equals(id)) {
            drawAlpineDawn(canvas, w, h);
        } else if (MIST_VALLEY.equals(id)) {
            drawMistValley(canvas, w, h);
        } else if (QUIET_NIGHT.equals(id)) {
            drawQuietNight(canvas, w, h);
        } else {
            drawReferenceLake(canvas, w, h);
        }
        drawVignette(canvas, w, h);
    }

    /** Default wallpaper: soft flowing blue, violet, coral and amber light, inspired by iPadOS 26. */
    private static void drawAurora(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, w, h,
                new int[]{0xFF2A63E6, 0xFF2548D8, 0xFF3B3AC8, 0xFF5D3AC2},
                new float[]{0f, 0.38f, 0.72f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        // Deep cobalt mass in the upper left.
        paint.setShader(new RadialGradient(w * 0.12f, h * 0.08f, Math.max(w, h) * 0.72f,
                new int[]{0xFF2D6BF0, 0xFF2A55DC, 0x002345D0}, new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);

        // Warm amber/coral bloom rising from the lower left.
        paint.setShader(new RadialGradient(w * 0.05f, h * 0.92f, Math.max(w, h) * 0.84f,
                new int[]{0xFFFFB45A, 0xE8FF8A5E, 0x99F26F7E, 0x33C95A9A, 0x00C95A9A},
                new float[]{0f, 0.24f, 0.48f, 0.74f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);

        // Soft coral/rose ribbon sweeping through the bottom right.
        paint.setShader(new RadialGradient(w * 0.86f, h * 1.04f, Math.max(w, h) * 0.72f,
                new int[]{0xF2FF8F6C, 0xCCF26588, 0x669E4BD0, 0x33955FD8, 0x00955FD8},
                new float[]{0f, 0.22f, 0.5f, 0.76f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);

        // Violet haze on the right.
        paint.setShader(new RadialGradient(w * 0.96f, h * 0.28f, Math.max(w, h) * 0.62f,
                new int[]{0xAA8749E8, 0x668B4BDB, 0x00462FBA}, new float[]{0f, 0.42f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);

        // Glossy peach highlight arc in the upper right corner.
        paint.setShader(new RadialGradient(w * 0.98f, h * -0.02f, Math.min(w, h) * 0.52f,
                new int[]{0x99FFE1C8, 0x55FFC0B0, 0x00FFC0B0}, new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawCircle(w * 0.98f, h * -0.02f, Math.min(w, h) * 0.52f, paint);

        // Broad translucent curves that give the impression of folded glass.
        Path fold = new Path();
        fold.moveTo(-w * 0.05f, h * 0.74f);
        fold.cubicTo(w * 0.20f, h * 0.58f, w * 0.36f, h * 0.72f, w * 0.54f, h * 0.56f);
        fold.cubicTo(w * 0.70f, h * 0.42f, w * 0.86f, h * 0.50f, w * 1.05f, h * 0.28f);
        fold.lineTo(w * 1.05f, h * 1.05f);
        fold.lineTo(-w * 0.05f, h * 1.05f);
        fold.close();
        paint.setShader(new LinearGradient(w * 0.1f, h * 0.55f, w, h,
                new int[]{0x55FFB070, 0x44F56C8A, 0x448C49D8, 0x22412BBE},
                new float[]{0f, 0.4f, 0.75f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawPath(fold, paint);
        paint.setShader(null);

        // Very subtle bright bloom near the top center.
        paint.setShader(new RadialGradient(w * 0.52f, h * 0.02f, Math.min(w, h) * 0.42f,
                new int[]{0x4D9DBEFF, 0x00000000}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(w * 0.52f, h * 0.02f, Math.min(w, h) * 0.42f, paint);
    }

    /** Default wallpaper: a pastel alpine lake at sunset with snowy peaks and pine forest. */
    private static void drawReferenceLake(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float horizon = h * 0.54f;
        paint.setShader(new LinearGradient(0, 0, 0, horizon,
                new int[]{0xFF6E94CA, 0xFF93B3DD, 0xFFC5BEDC, 0xFFF1C6B8, 0xFFFFD6A6},
                new float[]{0f, 0.30f, 0.58f, 0.82f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        // Warm sun glow just above the ridge.
        float sunX = w * 0.47f;
        float sunY = h * 0.50f;
        paint.setShader(new RadialGradient(sunX, sunY, Math.min(w, h) * 0.62f,
                new int[]{0x99FFE6C4, 0x44FFD0A6, 0x00FFD0A6}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(sunX, sunY, Math.min(w, h) * 0.62f, paint);
        paint.setShader(null);

        // Soft layered sunset clouds.
        paint.setColor(0x55FFE1D2);
        canvas.drawOval(new RectF(w * 0.04f, h * 0.20f, w * 0.36f, h * 0.245f), paint);
        canvas.drawOval(new RectF(w * 0.28f, h * 0.14f, w * 0.62f, h * 0.19f), paint);
        canvas.drawOval(new RectF(w * 0.58f, h * 0.23f, w * 0.94f, h * 0.28f), paint);
        canvas.drawOval(new RectF(w * 0.12f, h * 0.32f, w * 0.50f, h * 0.365f), paint);
        canvas.drawOval(new RectF(w * 0.56f, h * 0.35f, w * 0.99f, h * 0.40f), paint);
        paint.setColor(0x33F7A98E);
        canvas.drawOval(new RectF(w * 0.20f, h * 0.24f, w * 0.52f, h * 0.285f), paint);
        canvas.drawOval(new RectF(w * 0.64f, h * 0.15f, w * 0.99f, h * 0.205f), paint);

        // Distant snowy range.
        Path far = new Path();
        far.moveTo(0, h * 0.60f);
        far.lineTo(w * 0.07f, h * 0.46f);
        far.lineTo(w * 0.16f, h * 0.52f);
        far.lineTo(w * 0.27f, h * 0.38f);
        far.lineTo(w * 0.37f, h * 0.50f);
        far.lineTo(w * 0.48f, h * 0.36f);
        far.lineTo(w * 0.58f, h * 0.49f);
        far.lineTo(w * 0.70f, h * 0.41f);
        far.lineTo(w * 0.82f, h * 0.51f);
        far.lineTo(w * 0.93f, h * 0.44f);
        far.lineTo(w, h * 0.50f);
        far.lineTo(w, h * 0.64f);
        far.lineTo(0, h * 0.64f);
        far.close();
        paint.setColor(0xFF7284AE);
        canvas.drawPath(far, paint);

        // Snow fields resting on the peaks.
        paint.setColor(0xD9F4F2F7);
        snowCap(canvas, paint, w, h, 0.27f, 0.38f, 0.055f, 0.075f);
        snowCap(canvas, paint, w, h, 0.48f, 0.36f, 0.06f, 0.085f);
        snowCap(canvas, paint, w, h, 0.70f, 0.41f, 0.045f, 0.065f);
        snowCap(canvas, paint, w, h, 0.07f, 0.46f, 0.035f, 0.05f);
        snowCap(canvas, paint, w, h, 0.93f, 0.44f, 0.035f, 0.05f);

        // Near mountain faces in cool shadow with rocky facets.
        Path near = new Path();
        near.moveTo(0, h * 0.66f);
        near.lineTo(w * 0.14f, h * 0.53f);
        near.lineTo(w * 0.26f, h * 0.60f);
        near.lineTo(w * 0.43f, h * 0.48f);
        near.lineTo(w * 0.60f, h * 0.61f);
        near.lineTo(w * 0.76f, h * 0.52f);
        near.lineTo(w * 0.90f, h * 0.62f);
        near.lineTo(w, h * 0.56f);
        near.lineTo(w, h * 0.70f);
        near.lineTo(0, h * 0.70f);
        near.close();
        paint.setColor(0xFF425A7C);
        canvas.drawPath(near, paint);
        paint.setColor(0x55415E86);
        facetedSlope(canvas, paint, w, h, 0.43f, 0.48f, 0.60f, 0.61f, 0.52f, 0.70f);
        facetedSlope(canvas, paint, w, h, 0.76f, 0.52f, 0.90f, 0.62f, 0.83f, 0.70f);
        facetedSlope(canvas, paint, w, h, 0.14f, 0.53f, 0.26f, 0.60f, 0.20f, 0.70f);

        // Dense evergreen forest along the shoreline.
        paint.setColor(0xFF1D3B3F);
        drawShoreline(canvas, paint, w, h * 0.655f, w, h * 0.030f, 0.9f);
        paint.setColor(0xFF153138);
        drawShoreline(canvas, paint, w, h * 0.675f, w, h * 0.034f, 1.3f);
        paint.setColor(0xFF0F272C);
        canvas.drawRect(0, h * 0.685f, w, h * 0.705f, paint);

        // Lake with mirrored sunset colors.
        paint.setShader(new LinearGradient(0, h * 0.68f, 0, h,
                new int[]{0xFFD9B1A8, 0xFF9EABC8, 0xFF5F82A5, 0xFF33566F, 0xFF203E55},
                new float[]{0f, 0.20f, 0.46f, 0.76f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, h * 0.68f, w, h, paint);
        paint.setShader(null);

        // Reflected tree line and mountain shadows in the water.
        paint.setColor(0x55304B60);
        Path reflection = new Path();
        reflection.moveTo(0, h * 0.68f);
        reflection.lineTo(w * 0.14f, h * 0.80f);
        reflection.lineTo(w * 0.30f, h * 0.73f);
        reflection.lineTo(w * 0.48f, h * 0.82f);
        reflection.lineTo(w * 0.66f, h * 0.74f);
        reflection.lineTo(w * 0.86f, h * 0.81f);
        reflection.lineTo(w, h * 0.73f);
        reflection.lineTo(w, h * 0.68f);
        reflection.close();
        canvas.drawPath(reflection, paint);

        // Warm sunlight reflected in broken ripples.
        for (int i = 0; i < 20; i++) {
            float t = i / 19f;
            float y = h * (0.70f + t * 0.28f);
            float wobble = (float) Math.sin(i * 1.7f) * w * 0.015f;
            float half = w * (0.025f + t * 0.085f);
            paint.setColor(0xFFFFD9B5);
            paint.setAlpha((int) (84 * (1f - t * 0.55f)));
            canvas.drawRoundRect(new RectF(sunX + wobble - half, y, sunX + wobble + half, y + h * 0.0042f),
                    h * 0.004f, h * 0.004f, paint);
        }
        paint.setAlpha(255);
        for (int i = 0; i < 26; i++) {
            float fx = ((i * 61 + 17) % 101) / 101f;
            float fy = 0.705f + ((i * 43 + 9) % 100) / 100f * 0.27f;
            float len = w * (0.018f + ((i * 11) % 5) * 0.006f);
            paint.setColor(0x20FFFFFF);
            canvas.drawRoundRect(new RectF(w * fx - len, h * fy, w * fx + len, h * fy + h * 0.0028f),
                    2, 2, paint);
        }

        // Soft dark-blue tint toward the bottom so the dock and labels stay legible.
        paint.setShader(new LinearGradient(0, h * 0.78f, 0, h,
                new int[]{0x000B2238, 0x5513263A}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, h * 0.78f, w, h, paint);
        paint.setShader(null);
    }

    private static void snowCap(Canvas canvas, Paint paint, float w, float h,
                                float centerFraction, float peakFraction, float halfWidthFraction, float depthFraction) {
        float cx = w * centerFraction;
        float peak = h * peakFraction;
        float half = w * halfWidthFraction;
        float depth = h * depthFraction;
        Path cap = new Path();
        cap.moveTo(cx, peak);
        cap.lineTo(cx + half, peak + depth * 0.8f);
        cap.lineTo(cx + half * 0.45f, peak + depth * 0.55f);
        cap.lineTo(cx + half * 0.18f, peak + depth * 0.86f);
        cap.lineTo(cx - half * 0.06f, peak + depth * 0.48f);
        cap.lineTo(cx - half * 0.40f, peak + depth * 0.78f);
        cap.lineTo(cx - half * 0.78f, peak + depth * 0.82f);
        cap.lineTo(cx - half, peak + depth * 0.7f);
        cap.close();
        canvas.drawPath(cap, paint);
    }

    private static void facetedSlope(Canvas canvas, Paint paint, float w, float h,
                                     float x1, float y1, float x2, float y2, float x3, float y3) {
        Path facet = new Path();
        facet.moveTo(w * x1, h * y1);
        facet.lineTo(w * x2, h * y2);
        facet.lineTo(w * x3, h * y3);
        facet.close();
        canvas.drawPath(facet, paint);
    }

    private static void drawShoreline(Canvas canvas, Paint paint, float w, float baseline,
                                      float fullWidth, float treeHeight, float phase) {
        Path trees = new Path();
        trees.moveTo(0, baseline);
        float step = fullWidth / 84f;
        for (int i = 0; i < 88; i++) {
            float x = i * step;
            float variation = 0.55f + 0.45f * (float) Math.abs(Math.sin(i * 2.17f * phase + phase));
            float top = baseline - treeHeight * variation;
            float half = step * 0.72f;
            trees.lineTo(x - half, baseline);
            trees.lineTo(x, top);
            trees.lineTo(x + half, baseline);
        }
        trees.lineTo(fullWidth, baseline + treeHeight * 0.25f);
        trees.lineTo(0, baseline + treeHeight * 0.25f);
        trees.close();
        canvas.drawPath(trees, paint);
    }

    private static void drawLakeDuskLegacy(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, 0, h * 0.64f,
                new int[]{0xFF11203A, 0xFF32456F, 0xFF9A6584, 0xFFF0A383},
                new float[]{0f, 0.46f, 0.80f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        float sunX = w * 0.69f;
        float sunY = h * 0.555f;
        float sunR = Math.min(w, h) * 0.072f;
        paint.setShader(new RadialGradient(sunX, sunY, sunR * 5.5f,
                new int[]{0x99FFE2C4, 0x44FFCFA8, 0x00FFCFA8}, new float[]{0f, 0.35f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(sunX, sunY, sunR * 5.5f, paint);
        paint.setShader(null);
        paint.setColor(0xFFFFEAD2);
        canvas.drawCircle(sunX, sunY, sunR, paint);

        // Soft, low clouds.
        paint.setColor(0x1FFFD9C2);
        canvas.drawOval(new RectF(w * 0.10f, h * 0.24f, w * 0.44f, h * 0.275f), paint);
        canvas.drawOval(new RectF(w * 0.52f, h * 0.19f, w * 0.88f, h * 0.225f), paint);
        paint.setColor(0x14FFFFFF);
        canvas.drawOval(new RectF(w * 0.24f, h * 0.35f, w * 0.60f, h * 0.38f), paint);

        // Layered mountains with atmospheric perspective.
        Path far = new Path();
        far.moveTo(0, h * 0.60f);
        far.lineTo(w * 0.10f, h * 0.44f);
        far.lineTo(w * 0.21f, h * 0.52f);
        far.lineTo(w * 0.36f, h * 0.36f);
        far.lineTo(w * 0.49f, h * 0.50f);
        far.lineTo(w * 0.61f, h * 0.41f);
        far.lineTo(w * 0.75f, h * 0.53f);
        far.lineTo(w * 0.89f, h * 0.43f);
        far.lineTo(w, h * 0.52f);
        far.lineTo(w, h * 0.66f);
        far.lineTo(0, h * 0.66f);
        far.close();
        paint.setColor(0xFF3D4B6C);
        canvas.drawPath(far, paint);

        Path mid = new Path();
        mid.moveTo(0, h * 0.64f);
        mid.lineTo(w * 0.14f, h * 0.52f);
        mid.lineTo(w * 0.27f, h * 0.58f);
        mid.lineTo(w * 0.43f, h * 0.47f);
        mid.lineTo(w * 0.58f, h * 0.58f);
        mid.lineTo(w * 0.78f, h * 0.50f);
        mid.lineTo(w * 0.94f, h * 0.60f);
        mid.lineTo(w, h * 0.57f);
        mid.lineTo(w, h * 0.66f);
        mid.lineTo(0, h * 0.66f);
        mid.close();
        paint.setColor(0xFF263A56);
        canvas.drawPath(mid, paint);

        // Lake.
        paint.setShader(new LinearGradient(0, h * 0.62f, 0, h,
                new int[]{0xFF667C9D, 0xFF385273, 0xFF1B344A, 0xFF0E2231},
                new float[]{0f, 0.35f, 0.72f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, h * 0.62f, w, h, paint);
        paint.setShader(null);

        // Warm reflection track under the sun.
        paint.setColor(0x55FFD7B0);
        for (int i = 0; i < 12; i++) {
            float t = i / 11f;
            float y = h * (0.635f + t * 0.30f);
            float half = w * (0.018f + t * 0.075f);
            float thickness = h * (0.0035f + t * 0.004f);
            paint.setAlpha((int) (70 * (1f - t * 0.55f)));
            canvas.drawRoundRect(new RectF(sunX - half, y, sunX + half, y + thickness), thickness, thickness, paint);
        }
        paint.setAlpha(255);
        paint.setColor(0x22FFFFFF);
        for (int i = 0; i < 16; i++) {
            float frac = ((i * 37) % 100) / 100f;
            float y = h * (0.66f + frac * 0.30f);
            float x = w * (((i * 53) % 100) / 100f);
            float len = w * (0.03f + ((i * 17) % 7) * 0.008f);
            paint.setAlpha(18 + (i % 4) * 9);
            canvas.drawRoundRect(new RectF(x - len, y, x + len, y + h * 0.003f), 2, 2, paint);
        }
        paint.setAlpha(255);

        // Foreground shore and pines.
        paint.setColor(0xFF122234);
        Path shore = new Path();
        shore.moveTo(0, h * 0.84f);
        shore.cubicTo(w * 0.12f, h * 0.80f, w * 0.20f, h * 0.88f, w * 0.34f, h * 0.86f);
        shore.lineTo(w * 0.30f, h);
        shore.lineTo(0, h);
        shore.close();
        canvas.drawPath(shore, paint);
        Path shoreRight = new Path();
        shoreRight.moveTo(w, h * 0.88f);
        shoreRight.cubicTo(w * 0.88f, h * 0.82f, w * 0.78f, h * 0.90f, w * 0.64f, h * 0.88f);
        shoreRight.lineTo(w * 0.70f, h);
        shoreRight.lineTo(w, h);
        shoreRight.close();
        canvas.drawPath(shoreRight, paint);

        paint.setColor(0xFF0B1927);
        drawPine(canvas, paint, w * 0.07f, h * 1.03f, h * 0.35f);
        drawPine(canvas, paint, w * 0.14f, h * 0.99f, h * 0.26f);
        drawPine(canvas, paint, w * 0.20f, h * 1.02f, h * 0.19f);
        drawPine(canvas, paint, w * 0.93f, h * 1.04f, h * 0.37f);
        drawPine(canvas, paint, w * 0.86f, h * 0.99f, h * 0.25f);
        drawPine(canvas, paint, w * 0.79f, h * 1.02f, h * 0.18f);
    }

    private static void drawAlpineDawn(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, 0, h * 0.62f,
                new int[]{0xFF1D3560, 0xFF5A5A92, 0xFFD5899B, 0xFFFFD3AE},
                new float[]{0f, 0.40f, 0.78f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        float sunX = w * 0.30f;
        float sunY = h * 0.58f;
        float sunR = Math.min(w, h) * 0.065f;
        paint.setShader(new RadialGradient(sunX, sunY, sunR * 5f,
                new int[]{0xBBFFE5C2, 0x55FFBFA0, 0x00FFBFA0}, new float[]{0f, 0.4f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(sunX, sunY, sunR * 5f, paint);
        paint.setShader(null);
        paint.setColor(0xFFFFE9C9);
        canvas.drawCircle(sunX, sunY, sunR, paint);

        // High wispy clouds.
        paint.setColor(0x26FFFFFF);
        canvas.drawOval(new RectF(w * 0.42f, h * 0.20f, w * 0.94f, h * 0.24f), paint);
        canvas.drawOval(new RectF(w * 0.08f, h * 0.29f, w * 0.52f, h * 0.325f), paint);
        paint.setColor(0x1AFFE4D0);
        canvas.drawOval(new RectF(w * 0.55f, h * 0.33f, w * 0.99f, h * 0.37f), paint);

        // Far snow-capped peaks.
        Path far = new Path();
        far.moveTo(0, h * 0.62f);
        far.lineTo(w * 0.12f, h * 0.40f);
        far.lineTo(w * 0.24f, h * 0.50f);
        far.lineTo(w * 0.42f, h * 0.27f);
        far.lineTo(w * 0.59f, h * 0.47f);
        far.lineTo(w * 0.72f, h * 0.34f);
        far.lineTo(w * 0.87f, h * 0.50f);
        far.lineTo(w, h * 0.41f);
        far.lineTo(w, h * 0.66f);
        far.lineTo(0, h * 0.66f);
        far.close();
        paint.setColor(0xFF7275A0);
        canvas.drawPath(far, paint);

        paint.setColor(0xE8F8E9E6);
        Path cap1 = new Path();
        cap1.moveTo(w * 0.42f, h * 0.27f);
        cap1.lineTo(w * 0.35f, h * 0.37f);
        cap1.lineTo(w * 0.40f, h * 0.35f);
        cap1.lineTo(w * 0.43f, h * 0.39f);
        cap1.lineTo(w * 0.46f, h * 0.34f);
        cap1.lineTo(w * 0.50f, h * 0.38f);
        cap1.close();
        canvas.drawPath(cap1, paint);
        Path cap2 = new Path();
        cap2.moveTo(w * 0.72f, h * 0.34f);
        cap2.lineTo(w * 0.66f, h * 0.42f);
        cap2.lineTo(w * 0.73f, h * 0.40f);
        cap2.lineTo(w * 0.78f, h * 0.43f);
        cap2.close();
        canvas.drawPath(cap2, paint);

        // Mid ridge.
        Path mid = new Path();
        mid.moveTo(0, h * 0.68f);
        mid.lineTo(w * 0.16f, h * 0.56f);
        mid.lineTo(w * 0.31f, h * 0.63f);
        mid.lineTo(w * 0.49f, h * 0.52f);
        mid.lineTo(w * 0.67f, h * 0.64f);
        mid.lineTo(w * 0.82f, h * 0.55f);
        mid.lineTo(w, h * 0.65f);
        mid.lineTo(w, h * 0.80f);
        mid.lineTo(0, h * 0.80f);
        mid.close();
        paint.setColor(0xFF3A4B72);
        canvas.drawPath(mid, paint);

        // Mist in the valley.
        paint.setShader(new LinearGradient(0, h * 0.63f, 0, h * 0.76f,
                new int[]{0x00FFFFFF, 0x66FFE9DF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, h * 0.63f, w, h * 0.77f, paint);
        paint.setShader(null);

        // Warm foreground hills.
        paint.setColor(0xFF182D3F);
        Path hills = new Path();
        hills.moveTo(0, h * 0.76f);
        hills.cubicTo(w * 0.18f, h * 0.69f, w * 0.34f, h * 0.77f, w * 0.52f, h * 0.82f);
        hills.cubicTo(w * 0.68f, h * 0.86f, w * 0.82f, h * 0.78f, w, h * 0.80f);
        hills.lineTo(w, h);
        hills.lineTo(0, h);
        hills.close();
        canvas.drawPath(hills, paint);

        paint.setColor(0xFF102232);
        drawPine(canvas, paint, w * 0.05f, h * 1.02f, h * 0.27f);
        drawPine(canvas, paint, w * 0.11f, h * 0.98f, h * 0.19f);
        drawPine(canvas, paint, w * 0.90f, h * 1.03f, h * 0.30f);
        drawPine(canvas, paint, w * 0.96f, h * 1.0f, h * 0.21f);

        // Small birds.
        paint.setColor(0x66152133);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.5f, h * 0.0028f));
        drawBird(canvas, paint, w * 0.58f, h * 0.24f, w * 0.018f);
        drawBird(canvas, paint, w * 0.64f, h * 0.20f, w * 0.013f);
        drawBird(canvas, paint, w * 0.70f, h * 0.25f, w * 0.011f);
        paint.setStyle(Paint.Style.FILL);
    }

    private static void drawMistValley(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, 0, h * 0.62f,
                new int[]{0xFF7FA7BA, 0xFFB7D0D4, 0xFFE3ECE6, 0xFFF4F1E4},
                new float[]{0f, 0.45f, 0.82f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        float sunX = w * 0.24f;
        float sunY = h * 0.20f;
        paint.setShader(new RadialGradient(sunX, sunY, Math.min(w, h) * 0.55f,
                new int[]{0x80FFF9E8, 0x22FFF9E8, 0x00FFF9E8}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(sunX, sunY, Math.min(w, h) * 0.55f, paint);
        paint.setShader(null);

        paint.setColor(0xFFA6BEBE);
        drawRidge(canvas, paint, w, h, 0.58f, 0.10f, new float[]{0.25f, 0.0f, 0.55f, 0.22f, 0.22f, 0.42f, 0.68f, 0.64f, 0.30f, 0.84f, 0.52f, 1.0f});
        paint.setShader(new LinearGradient(0, h * 0.52f, 0, h * 0.68f,
                new int[]{0x00FFFFFF, 0x88FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, h * 0.50f, w, h * 0.68f, paint);
        paint.setShader(null);

        paint.setColor(0xFF7C9C9B);
        drawRidge(canvas, paint, w, h, 0.65f, 0.12f, new float[]{0.55f, 0.0f, 0.20f, 0.18f, 0.75f, 0.42f, 0.25f, 0.64f, 0.60f, 0.84f, 0.35f, 1.0f});
        paint.setShader(new LinearGradient(0, h * 0.58f, 0, h * 0.76f,
                new int[]{0x00FFFFFF, 0x66FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, h * 0.56f, w, h * 0.76f, paint);
        paint.setShader(null);

        paint.setColor(0xFF4F7978);
        drawRidge(canvas, paint, w, h, 0.73f, 0.14f, new float[]{0.50f, 0.0f, 0.25f, 0.22f, 0.60f, 0.48f, 0.30f, 0.70f, 0.55f, 0.90f, 0.40f, 1.0f});

        // Valley floor and winding river.
        paint.setShader(new LinearGradient(0, h * 0.74f, 0, h,
                new int[]{0xFF40696A, 0xFF1D3F43, 0xFF142D32}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, h * 0.73f, w, h, paint);
        paint.setShader(null);

        Path river = new Path();
        river.moveTo(w * 0.54f, h * 0.73f);
        river.cubicTo(w * 0.48f, h * 0.80f, w * 0.66f, h * 0.86f, w * 0.50f, h * 0.94f);
        river.cubicTo(w * 0.46f, h * 0.97f, w * 0.44f, h * 0.99f, w * 0.42f, h);
        river.lineTo(w * 0.60f, h);
        river.cubicTo(w * 0.62f, h * 0.93f, w * 0.78f, h * 0.86f, w * 0.59f, h * 0.80f);
        river.cubicTo(w * 0.55f, h * 0.78f, w * 0.55f, h * 0.75f, w * 0.58f, h * 0.73f);
        river.close();
        paint.setShader(new LinearGradient(0, h * 0.73f, 0, h,
                new int[]{0xFFD5E7E3, 0xFF9FC4C2, 0xFF6F9E9E}, null, Shader.TileMode.CLAMP));
        canvas.drawPath(river, paint);
        paint.setShader(null);

        paint.setColor(0xFF0E262B);
        drawPine(canvas, paint, w * 0.04f, h * 1.03f, h * 0.42f);
        drawPine(canvas, paint, w * 0.11f, h * 1.0f, h * 0.30f);
        drawPine(canvas, paint, w * 0.17f, h * 1.04f, h * 0.22f);
        drawPine(canvas, paint, w * 0.88f, h * 1.02f, h * 0.38f);
        drawPine(canvas, paint, w * 0.95f, h * 1.05f, h * 0.44f);
        drawPine(canvas, paint, w * 0.82f, h * 0.99f, h * 0.24f);
    }

    private static void drawQuietNight(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, 0, h * 0.66f,
                new int[]{0xFF050B1A, 0xFF0D1A35, 0xFF1B3154, 0xFF2A4568},
                new float[]{0f, 0.45f, 0.82f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        // Deterministic star field (no random allocation or time-based twinkle).
        for (int i = 0; i < 90; i++) {
            float fx = ((i * 73 + 19) % 997) / 997f;
            float fy = ((i * 37 + 11) % 613) / 613f * 0.58f;
            float radius = 0.55f + (i % 5) * 0.32f + (i % 7 == 0 ? 0.6f : 0f);
            int alpha = 70 + (i * 23) % 130;
            paint.setColor((alpha << 24) | 0xE8F0FF);
            canvas.drawCircle(w * fx, h * fy, radius, paint);
        }

        float moonX = w * 0.75f;
        float moonY = h * 0.24f;
        float moonR = Math.min(w, h) * 0.062f;
        paint.setShader(new RadialGradient(moonX, moonY, moonR * 5f,
                new int[]{0x55CFE0FF, 0x18CFE0FF, 0x00CFE0FF}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(moonX, moonY, moonR * 5f, paint);
        paint.setShader(null);
        Path moon = new Path();
        moon.addCircle(moonX, moonY, moonR, Path.Direction.CW);
        Path moonCut = new Path();
        moonCut.addCircle(moonX + moonR * 0.48f, moonY - moonR * 0.18f, moonR * 0.94f, Path.Direction.CW);
        moon.op(moonCut, Path.Op.DIFFERENCE);
        paint.setColor(0xFFF3F0DE);
        canvas.drawPath(moon, paint);

        // Faint reflected glow in the upper sky.
        paint.setColor(0x18A9C7FF);
        canvas.drawOval(new RectF(w * 0.08f, h * 0.30f, w * 0.46f, h * 0.47f), paint);

        paint.setColor(0xFF0B172B);
        drawRidge(canvas, paint, w, h, 0.62f, 0.10f, new float[]{0.55f, 0.0f, 0.20f, 0.18f, 0.70f, 0.40f, 0.30f, 0.62f, 0.60f, 0.82f, 0.35f, 1.0f});

        paint.setShader(new LinearGradient(0, h * 0.63f, 0, h,
                new int[]{0xFF1B3557, 0xFF0E223D, 0xFF07152A}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, h * 0.63f, w, h, paint);
        paint.setShader(null);

        // Moon path on the water.
        for (int i = 0; i < 10; i++) {
            float t = i / 9f;
            float y = h * (0.65f + t * 0.27f);
            float half = w * (0.015f + t * 0.055f);
            paint.setColor(0x3ACFE0FF);
            paint.setAlpha((int) (70 * (1f - t * 0.6f)));
            canvas.drawRoundRect(new RectF(moonX - half, y, moonX + half, y + h * 0.0035f), 3, 3, paint);
        }
        paint.setAlpha(255);
        paint.setColor(0x12BFD7FF);
        for (int i = 0; i < 18; i++) {
            float fx = ((i * 47 + 13) % 100) / 100f;
            float fy = 0.66f + ((i * 29 + 7) % 100) / 100f * 0.28f;
            canvas.drawCircle(w * fx, h * fy, 0.8f + (i % 3) * 0.4f, paint);
        }

        paint.setColor(0xFF050F1E);
        Path right = new Path();
        right.moveTo(w, h * 0.80f);
        right.cubicTo(w * 0.88f, h * 0.78f, w * 0.78f, h * 0.88f, w * 0.64f, h * 0.90f);
        right.lineTo(w * 0.72f, h);
        right.lineTo(w, h);
        right.close();
        canvas.drawPath(right, paint);
        drawPine(canvas, paint, w * 0.94f, h * 1.04f, h * 0.36f);
        drawPine(canvas, paint, w * 0.87f, h * 1.0f, h * 0.24f);
        drawPine(canvas, paint, w * 0.06f, h * 1.03f, h * 0.30f);
        drawPine(canvas, paint, w * 0.12f, h * 1.0f, h * 0.20f);
    }

    private static void drawRidge(Canvas canvas, Paint paint, float w, float h, float baseY, float maxRise, float[] points) {
        Path ridge = new Path();
        ridge.moveTo(0, h * baseY);
        for (int i = 0; i + 1 < points.length; i += 2) {
            float x = w * points[i + 1];
            float y = h * (baseY - maxRise * points[i]);
            ridge.lineTo(x, y);
        }
        ridge.lineTo(w, h * baseY);
        ridge.lineTo(w, h);
        ridge.lineTo(0, h);
        ridge.close();
        canvas.drawPath(ridge, paint);
    }

    private static void drawPine(Canvas canvas, Paint paint, float baseX, float baseY, float height) {
        float width = height * 0.32f;
        // Trunk.
        canvas.drawRect(baseX - width * 0.08f, baseY - height * 0.24f, baseX + width * 0.08f, baseY, paint);
        // Three overlapping triangular tiers.
        Path tier = new Path();
        int tiers = 4;
        for (int i = 0; i < tiers; i++) {
            float t = i / (float) (tiers - 1);
            float bottom = baseY - height * (0.16f + t * 0.56f);
            float top = bottom - height * 0.32f;
            float half = width * (0.50f - t * 0.26f);
            tier.reset();
            tier.moveTo(baseX, top);
            tier.lineTo(baseX + half, bottom);
            tier.lineTo(baseX - half, bottom);
            tier.close();
            canvas.drawPath(tier, paint);
        }
    }

    private static void drawBird(Canvas canvas, Paint paint, float x, float y, float size) {
        Path wing = new Path();
        wing.moveTo(x - size, y);
        wing.quadTo(x - size * 0.4f, y - size * 0.7f, x, y);
        wing.quadTo(x + size * 0.4f, y - size * 0.7f, x + size, y);
        canvas.drawPath(wing, paint);
    }

    private static void drawVignette(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new RadialGradient(w * 0.5f, h * 0.45f, Math.max(w, h) * 0.78f,
                new int[]{0x00000000, 0x00000000, 0x55040A12},
                new float[]{0f, 0.62f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
    }
}
