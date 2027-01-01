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
    public static final String SUNSET_BEACH = "sunset_beach";
    public static final String EMERALD_LAGOON = "emerald_lagoon";
    public static final String SAKURA_SKY = "sakura_sky";
    public static final String GOLDEN_DUNES = "golden_dunes";
    public static final String VIOLET_NEBULA = "violet_nebula";
    public static final String CRYSTAL_ICE = "crystal_ice";
    public static final String CORAL_REEF = "coral_reef";
    public static final String DEFAULT = AURORA;
    public static final String[] PRESETS = {
            AURORA, LAKE_DUSK, ALPINE_DAWN, MIST_VALLEY, QUIET_NIGHT,
            SUNSET_BEACH, EMERALD_LAGOON, SAKURA_SKY, GOLDEN_DUNES,
            VIOLET_NEBULA, CRYSTAL_ICE, CORAL_REEF
    };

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
        if (SUNSET_BEACH.equals(id)) {
            return "Sunset Beach";
        }
        if (EMERALD_LAGOON.equals(id)) {
            return "Emerald Lagoon";
        }
        if (SAKURA_SKY.equals(id)) {
            return "Sakura Sky";
        }
        if (GOLDEN_DUNES.equals(id)) {
            return "Golden Dunes";
        }
        if (VIOLET_NEBULA.equals(id)) {
            return "Violet Nebula";
        }
        if (CRYSTAL_ICE.equals(id)) {
            return "Crystal Ice";
        }
        if (CORAL_REEF.equals(id)) {
            return "Coral Reef";
        }
        if ("custom".equals(id)) {
            return "Your photo";
        }
        return "Aurora";
    }

    /** Vibrant accent matching each wallpaper, used for automatic theme color. */
    public static int accentFor(String id) {
        if (LAKE_DUSK.equals(id)) {
            return 0xFFF07167;
        }
        if (ALPINE_DAWN.equals(id)) {
            return 0xFFFF8A7A;
        }
        if (MIST_VALLEY.equals(id)) {
            return 0xFF2FB6A8;
        }
        if (QUIET_NIGHT.equals(id)) {
            return 0xFF7B8CFF;
        }
        if (SUNSET_BEACH.equals(id)) {
            return 0xFFFF7B54;
        }
        if (EMERALD_LAGOON.equals(id)) {
            return 0xFF14C2A3;
        }
        if (SAKURA_SKY.equals(id)) {
            return 0xFFF062A6;
        }
        if (GOLDEN_DUNES.equals(id)) {
            return 0xFFE59B2F;
        }
        if (VIOLET_NEBULA.equals(id)) {
            return 0xFF9566FF;
        }
        if (CRYSTAL_ICE.equals(id)) {
            return 0xFF44A9E8;
        }
        if (CORAL_REEF.equals(id)) {
            return 0xFF24BFD9;
        }
        return 0xFF3B82F6;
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
        if (SUNSET_BEACH.equals(id)) {
            drawSunsetBeach(canvas, w, h);
        } else if (EMERALD_LAGOON.equals(id)) {
            drawEmeraldLagoon(canvas, w, h);
        } else if (SAKURA_SKY.equals(id)) {
            drawSakuraSky(canvas, w, h);
        } else if (GOLDEN_DUNES.equals(id)) {
            drawGoldenDunes(canvas, w, h);
        } else if (VIOLET_NEBULA.equals(id)) {
            drawVioletNebula(canvas, w, h);
        } else if (CRYSTAL_ICE.equals(id)) {
            drawCrystalIce(canvas, w, h);
        } else if (CORAL_REEF.equals(id)) {
            drawCoralReef(canvas, w, h);
        } else if (ALPINE_DAWN.equals(id)) {
            drawAlpineDawn(canvas, w, h);
        } else if (MIST_VALLEY.equals(id)) {
            drawMistValley(canvas, w, h);
        } else if (QUIET_NIGHT.equals(id)) {
            drawQuietNight(canvas, w, h);
        } else if (LAKE_DUSK.equals(id)) {
            drawReferenceLake(canvas, w, h);
        } else {
            drawAurora(canvas, w, h);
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

    private static void drawSunsetBeach(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float horizon = h * 0.56f;
        paint.setShader(new LinearGradient(0, 0, 0, horizon,
                new int[]{0xFF2B1B5A, 0xFF7B2D7B, 0xFFE0557A, 0xFFFF9A5B, 0xFFFFD58A},
                new float[]{0f, 0.30f, 0.58f, 0.82f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        float sunX = w * 0.5f;
        float sunY = h * 0.52f;
        float sunR = Math.min(w, h) * 0.085f;
        paint.setShader(new RadialGradient(sunX, sunY, Math.min(w, h) * 0.62f,
                new int[]{0xCCFFE3B0, 0x55FFB585, 0x00FFB585}, new float[]{0f, 0.4f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(sunX, sunY, Math.min(w, h) * 0.62f, paint);
        paint.setShader(null);
        paint.setColor(0xFFFFF0CB);
        canvas.drawCircle(sunX, sunY, sunR, paint);
        paint.setColor(0x44FFD7C2);
        canvas.drawOval(new RectF(w * 0.06f, h * 0.19f, w * 0.42f, h * 0.235f), paint);
        canvas.drawOval(new RectF(w * 0.54f, h * 0.14f, w * 0.92f, h * 0.185f), paint);
        canvas.drawOval(new RectF(w * 0.24f, h * 0.30f, w * 0.66f, h * 0.34f), paint);
        // Distant island silhouette.
        Path island = new Path();
        island.moveTo(0, horizon);
        island.cubicTo(w * 0.10f, h * 0.50f, w * 0.17f, h * 0.50f, w * 0.24f, horizon);
        island.close();
        paint.setColor(0xCC2A1E46);
        canvas.drawPath(island, paint);
        // Ocean.
        paint.setShader(new LinearGradient(0, horizon, 0, h,
                new int[]{0xFFFFB27A, 0xFFE5678C, 0xFF7D4DA8, 0xFF27316F, 0xFF111B48},
                new float[]{0f, 0.18f, 0.44f, 0.74f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, horizon, w, h, paint);
        paint.setShader(null);
        for (int i = 0; i < 22; i++) {
            float t = i / 21f;
            float y = horizon + t * (h - horizon) * 0.95f;
            float half = w * (0.025f + t * 0.12f);
            float wobble = (float) Math.sin(i * 1.9f) * w * 0.012f;
            paint.setColor(t < 0.45f ? 0xFFFFE0AD : 0x99FFB6C8);
            paint.setAlpha((int) (120 * (1f - t * 0.6f)));
            canvas.drawRoundRect(new RectF(sunX + wobble - half, y, sunX + wobble + half, y + h * 0.005f),
                    h * 0.004f, h * 0.004f, paint);
        }
        paint.setAlpha(255);
        // Foamy shore in the foreground.
        paint.setColor(0x33FFFFFF);
        Path foam = new Path();
        foam.moveTo(0, h * 0.86f);
        foam.cubicTo(w * 0.22f, h * 0.80f, w * 0.38f, h * 0.92f, w * 0.58f, h * 0.86f);
        foam.cubicTo(w * 0.74f, h * 0.81f, w * 0.88f, h * 0.90f, w, h * 0.84f);
        foam.lineTo(w, h);
        foam.lineTo(0, h);
        foam.close();
        canvas.drawPath(foam, paint);
        paint.setColor(0x1AFFFFFF);
        canvas.drawOval(new RectF(w * 0.04f, h * 0.82f, w * 0.52f, h * 0.86f), paint);
        canvas.drawOval(new RectF(w * 0.48f, h * 0.89f, w * 0.98f, h * 0.93f), paint);
    }

    private static void drawEmeraldLagoon(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float horizon = h * 0.44f;
        paint.setShader(new LinearGradient(0, 0, 0, horizon,
                new int[]{0xFF2D8FE0, 0xFF6DC4F5, 0xFFB9E9F7, 0xFFE8FBF4},
                new float[]{0f, 0.45f, 0.80f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        paint.setShader(new RadialGradient(w * 0.84f, h * 0.12f, Math.min(w, h) * 0.44f,
                new int[]{0x99FFF6D0, 0x33FFF6D0, 0x00FFF6D0}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(w * 0.84f, h * 0.12f, Math.min(w, h) * 0.44f, paint);
        paint.setShader(null);
        paint.setColor(0x55FFFFFF);
        canvas.drawOval(new RectF(w * 0.08f, h * 0.14f, w * 0.38f, h * 0.18f), paint);
        canvas.drawOval(new RectF(w * 0.44f, h * 0.09f, w * 0.74f, h * 0.13f), paint);
        // Lush green cliffs.
        paint.setColor(0xFF1F7A6C);
        drawRidge(canvas, paint, w, h, 0.48f, 0.20f,
                new float[]{0.55f, 0.0f, 0.25f, 0.14f, 0.80f, 0.28f, 0.30f, 0.44f, 0.95f, 0.58f, 0.45f, 0.74f, 0.70f, 0.88f});
        paint.setColor(0xFF2EA88C);
        drawRidge(canvas, paint, w, h, 0.53f, 0.12f,
                new float[]{0.35f, 0.0f, 0.15f, 0.18f, 0.55f, 0.38f, 0.20f, 0.60f, 0.50f, 0.80f, 0.25f, 1.0f});
        // Turquoise lagoon.
        paint.setShader(new LinearGradient(0, horizon, 0, h,
                new int[]{0xFF9BF3E4, 0xFF34D5C2, 0xFF12A6B4, 0xFF0B6A8F, 0xFF073E64},
                new float[]{0f, 0.24f, 0.5f, 0.78f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, h * 0.50f, w, h, paint);
        paint.setShader(null);
        // Sandbar and shallow water shapes.
        paint.setColor(0x55FFF2C4);
        Path sand = new Path();
        sand.moveTo(w * 0.08f, h * 0.72f);
        sand.cubicTo(w * 0.24f, h * 0.66f, w * 0.38f, h * 0.74f, w * 0.52f, h * 0.70f);
        sand.cubicTo(w * 0.62f, h * 0.67f, w * 0.72f, h * 0.72f, w * 0.80f, h * 0.69f);
        sand.cubicTo(w * 0.70f, h * 0.78f, w * 0.40f, h * 0.82f, w * 0.08f, h * 0.78f);
        sand.close();
        canvas.drawPath(sand, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 5; i++) {
            paint.setColor(0x44FFFFFF);
            paint.setStrokeWidth(Math.max(1.5f, h * 0.003f));
            float y = h * (0.60f + i * 0.075f);
            Path wave = new Path();
            wave.moveTo(-w * 0.04f, y);
            wave.cubicTo(w * 0.18f, y - h * 0.025f, w * 0.30f, y + h * 0.025f, w * 0.50f, y);
            wave.cubicTo(w * 0.68f, y - h * 0.02f, w * 0.82f, y + h * 0.02f, w * 1.04f, y);
            canvas.drawPath(wave, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        // Palm fronds on the right foreground.
        paint.setColor(0xFF063B4A);
        Path frond = new Path();
        frond.moveTo(w * 0.98f, h * 0.98f);
        frond.cubicTo(w * 0.86f, h * 0.78f, w * 0.72f, h * 0.70f, w * 0.58f, h * 0.68f);
        frond.cubicTo(w * 0.74f, h * 0.74f, w * 0.86f, h * 0.84f, w * 0.92f, h);
        frond.close();
        canvas.drawPath(frond, paint);
        Path frond2 = new Path();
        frond2.moveTo(w * 1.02f, h * 0.90f);
        frond2.cubicTo(w * 0.86f, h * 0.84f, w * 0.72f, h * 0.86f, w * 0.60f, h * 0.92f);
        frond2.cubicTo(w * 0.76f, h * 0.90f, w * 0.88f, h * 0.94f, w * 0.96f, h);
        frond2.close();
        canvas.drawPath(frond2, paint);
    }

    private static void drawSakuraSky(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float horizon = h * 0.62f;
        paint.setShader(new LinearGradient(0, 0, w * 0.2f, horizon,
                new int[]{0xFF8AA6F0, 0xFFC2A6EE, 0xFFF6B4D2, 0xFFFFD7C4, 0xFFFFEAD1},
                new float[]{0f, 0.30f, 0.60f, 0.84f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        paint.setShader(new RadialGradient(w * 0.70f, h * 0.44f, Math.min(w, h) * 0.5f,
                new int[]{0xAAFFF3D6, 0x44FFE6CF, 0x00FFE6CF}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(w * 0.70f, h * 0.44f, Math.min(w, h) * 0.5f, paint);
        paint.setShader(null);
        paint.setColor(0xFFC5B8E8);
        drawRidge(canvas, paint, w, h, 0.66f, 0.20f,
                new float[]{0.35f, 0.0f, 0.60f, 0.14f, 0.42f, 0.30f, 0.85f, 0.46f, 0.50f, 0.62f, 0.70f, 0.80f, 0.30f, 1.0f});
        paint.setColor(0xFFA48CD4);
        drawRidge(canvas, paint, w, h, 0.70f, 0.11f,
                new float[]{0.50f, 0.0f, 0.22f, 0.22f, 0.44f, 0.44f, 0.18f, 0.66f, 0.30f, 0.86f, 0.12f, 1.0f});
        // Teal foreground hill.
        paint.setShader(new LinearGradient(0, h * 0.72f, 0, h,
                new int[]{0xFF4E8F92, 0xFF23555C, 0xFF133540}, null, Shader.TileMode.CLAMP));
        Path hill = new Path();
        hill.moveTo(0, h * 0.80f);
        hill.cubicTo(w * 0.24f, h * 0.68f, w * 0.46f, h * 0.80f, w * 0.66f, h * 0.84f);
        hill.cubicTo(w * 0.82f, h * 0.87f, w * 0.92f, h * 0.78f, w, h * 0.80f);
        hill.lineTo(w, h);
        hill.lineTo(0, h);
        hill.close();
        canvas.drawPath(hill, paint);
        paint.setShader(null);
        // Cherry blossom branch sweeping in from the top left.
        paint.setColor(0xFF3B2733);
        Path branch = new Path();
        branch.moveTo(-w * 0.02f, h * 0.05f);
        branch.cubicTo(w * 0.14f, h * 0.08f, w * 0.26f, h * 0.06f, w * 0.40f, h * 0.16f);
        branch.cubicTo(w * 0.28f, h * 0.12f, w * 0.14f, h * 0.14f, -w * 0.02f, h * 0.12f);
        branch.close();
        canvas.drawPath(branch, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(Math.max(2f, h * 0.006f));
        Path twig = new Path();
        twig.moveTo(w * 0.20f, h * 0.09f);
        twig.cubicTo(w * 0.26f, h * 0.18f, w * 0.30f, h * 0.22f, w * 0.36f, h * 0.26f);
        canvas.drawPath(twig, paint);
        paint.setStyle(Paint.Style.FILL);
        int[] blossom = {0xFFFFC1D9, 0xFFFF8FB8, 0xFFFFE0EC, 0xFFF76CA4};
        for (int i = 0; i < 46; i++) {
            float fx = ((i * 37 + 11) % 101) / 101f * 0.62f;
            float fy = (((i * 53 + 7) % 97) / 97f) * 0.34f + 0.02f;
            if (fx > 0.42f && fy > 0.24f) {
                continue;
            }
            float radius = Math.min(w, h) * (0.008f + (i % 4) * 0.0035f);
            paint.setColor(blossom[i % blossom.length]);
            for (int p = 0; p < 5; p++) {
                double angle = Math.PI * 2 * p / 5 + i;
                canvas.drawCircle(w * fx + (float) Math.cos(angle) * radius * 0.7f,
                        h * fy + (float) Math.sin(angle) * radius * 0.7f, radius * 0.62f, paint);
            }
            paint.setColor(0xFFFFF3F8);
            canvas.drawCircle(w * fx, h * fy, radius * 0.32f, paint);
        }
        // Floating petals.
        for (int i = 0; i < 26; i++) {
            float fx = ((i * 61 + 23) % 103) / 103f;
            float fy = 0.16f + (((i * 41 + 5) % 71) / 71f) * 0.66f;
            float r = Math.min(w, h) * 0.006f;
            paint.setColor(i % 2 == 0 ? 0xCCFFC6DE : 0x99FFE3EE);
            canvas.save();
            canvas.rotate(i * 37f, w * fx, h * fy);
            canvas.drawOval(new RectF(w * fx - r * 1.5f, h * fy - r * 0.7f, w * fx + r * 1.5f, h * fy + r * 0.7f), paint);
            canvas.restore();
        }
    }

    private static void drawGoldenDunes(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, 0, h * 0.60f,
                new int[]{0xFF6B2E6B, 0xFFC04D62, 0xFFF28A4B, 0xFFFFC46B, 0xFFFFE3A1},
                new float[]{0f, 0.28f, 0.56f, 0.82f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        float sunX = w * 0.68f;
        float sunY = h * 0.42f;
        paint.setShader(new RadialGradient(sunX, sunY, Math.min(w, h) * 0.55f,
                new int[]{0xCCFFF0C0, 0x55FFD98A, 0x00FFD98A}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(sunX, sunY, Math.min(w, h) * 0.55f, paint);
        paint.setShader(null);
        paint.setColor(0xFFFFF3CE);
        canvas.drawCircle(sunX, sunY, Math.min(w, h) * 0.10f, paint);
        // Layered sand dunes.
        int[] duneColors = {0xFFF0A64A, 0xFFE08A35, 0xFFC46B25, 0xFF9C4F1E, 0xFF6E3618};
        float[] bases = {0.56f, 0.64f, 0.73f, 0.83f, 0.93f};
        for (int i = 0; i < duneColors.length; i++) {
            paint.setShader(new LinearGradient(0, h * bases[i], 0, h,
                    new int[]{duneColors[i], mixDark(duneColors[i], 0.35f)}, null, Shader.TileMode.CLAMP));
            Path dune = new Path();
            float base = bases[i];
            dune.moveTo(0, h * base);
            dune.cubicTo(w * 0.20f, h * (base - 0.10f), w * 0.34f, h * (base + 0.05f), w * 0.54f, h * (base - 0.03f));
            dune.cubicTo(w * 0.72f, h * (base - 0.11f), w * 0.86f, h * (base + 0.08f), w, h * (base - 0.02f));
            dune.lineTo(w, h);
            dune.lineTo(0, h);
            dune.close();
            canvas.drawPath(dune, paint);
            paint.setShader(null);
            // Lit crest line.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(Math.max(1.5f, h * 0.004f));
            paint.setColor(0x55FFE9B8);
            Path crest = new Path();
            crest.moveTo(0, h * base);
            crest.cubicTo(w * 0.20f, h * (base - 0.10f), w * 0.34f, h * (base + 0.05f), w * 0.54f, h * (base - 0.03f));
            crest.cubicTo(w * 0.72f, h * (base - 0.11f), w * 0.86f, h * (base + 0.08f), w, h * (base - 0.02f));
            canvas.drawPath(crest, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    private static void drawVioletNebula(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, w, h,
                new int[]{0xFF060418, 0xFF1C0B45, 0xFF3B1168, 0xFF1A0A3D},
                new float[]{0f, 0.35f, 0.7f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        // Nebula clouds.
        paint.setShader(new RadialGradient(w * 0.28f, h * 0.36f, Math.min(w, h) * 0.62f,
                new int[]{0xCC8B3CFF, 0x66FF3EA5, 0x00FF3EA5}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(w * 0.28f, h * 0.36f, Math.min(w, h) * 0.62f, paint);
        paint.setShader(new RadialGradient(w * 0.72f, h * 0.60f, Math.min(w, h) * 0.58f,
                new int[]{0xBB2FD4FF, 0x556C4EFF, 0x00000000}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(w * 0.72f, h * 0.60f, Math.min(w, h) * 0.58f, paint);
        paint.setShader(new RadialGradient(w * 0.56f, h * 0.16f, Math.min(w, h) * 0.40f,
                new int[]{0x99FF7CE0, 0x33FF7CE0, 0x00FF7CE0}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(w * 0.56f, h * 0.16f, Math.min(w, h) * 0.40f, paint);
        paint.setShader(null);
        // Star field.
        for (int i = 0; i < 130; i++) {
            float fx = ((i * 71 + 13) % 997) / 997f;
            float fy = ((i * 43 + 29) % 613) / 613f;
            float radius = 0.5f + (i % 5) * 0.32f + (i % 11 == 0 ? 0.7f : 0f);
            int alpha = 80 + (i * 37) % 170;
            paint.setColor((alpha << 24) | 0xF2EEFF);
            canvas.drawCircle(w * fx, h * fy, radius, paint);
        }
        // Bright central star flare.
        float sx = w * 0.64f;
        float sy = h * 0.32f;
        paint.setShader(new RadialGradient(sx, sy, Math.min(w, h) * 0.16f,
                new int[]{0xFFFFFFFF, 0x88BFD4FF, 0x00BFD4FF}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(sx, sy, Math.min(w, h) * 0.16f, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.4f, h * 0.003f));
        paint.setColor(0x99FFFFFF);
        canvas.drawLine(sx - w * 0.07f, sy, sx + w * 0.07f, sy, paint);
        canvas.drawLine(sx, sy - w * 0.07f, sx, sy + w * 0.07f, paint);
        paint.setStyle(Paint.Style.FILL);
        // Dark planetary ridge at the bottom.
        paint.setColor(0xFF0B0620);
        drawRidge(canvas, paint, w, h, 0.90f, 0.14f,
                new float[]{0.50f, 0.0f, 0.22f, 0.16f, 0.70f, 0.38f, 0.30f, 0.60f, 0.55f, 0.80f, 0.20f, 1.0f});
    }

    private static void drawCrystalIce(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float horizon = h * 0.62f;
        paint.setShader(new LinearGradient(0, 0, 0, horizon,
                new int[]{0xFF0E3C74, 0xFF2C7FBE, 0xFF69C3E8, 0xFFBFE9F5},
                new float[]{0f, 0.40f, 0.76f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        // Soft polar light bands.
        paint.setColor(0x44B6FFE8);
        Path band = new Path();
        band.moveTo(0, h * 0.12f);
        band.cubicTo(w * 0.26f, h * 0.02f, w * 0.44f, h * 0.24f, w * 0.72f, h * 0.10f);
        band.cubicTo(w * 0.86f, h * 0.04f, w * 0.96f, h * 0.16f, w, h * 0.12f);
        band.lineTo(w, h * 0.20f);
        band.cubicTo(w * 0.78f, h * 0.30f, w * 0.50f, h * 0.12f, w * 0.24f, h * 0.24f);
        band.cubicTo(w * 0.12f, h * 0.30f, w * 0.04f, h * 0.22f, 0, h * 0.22f);
        band.close();
        canvas.drawPath(band, paint);
        // Glacier peaks.
        paint.setColor(0xFF7FB5DA);
        drawRidge(canvas, paint, w, h, 0.62f, 0.34f,
                new float[]{0.55f, 0.0f, 0.30f, 0.16f, 0.78f, 0.32f, 0.40f, 0.48f, 0.86f, 0.66f, 0.46f, 0.84f, 0.30f, 1.0f});
        paint.setColor(0xFFD9F1FB);
        snowCap(canvas, paint, w, h, 0.30f, 0.38f, 0.07f, 0.10f);
        snowCap(canvas, paint, w, h, 0.78f, 0.31f, 0.09f, 0.12f);
        paint.setColor(0xFF9CCCE9);
        drawRidge(canvas, paint, w, h, 0.66f, 0.18f,
                new float[]{0.50f, 0.0f, 0.18f, 0.20f, 0.40f, 0.44f, 0.16f, 0.70f, 0.32f, 0.90f, 0.10f, 1.0f});
        // Frozen lake.
        paint.setShader(new LinearGradient(0, horizon, 0, h,
                new int[]{0xFFA9E3F2, 0xFF4DAED4, 0xFF1E6B9C, 0xFF0D3E66},
                new float[]{0f, 0.30f, 0.66f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, horizon, w, h, paint);
        paint.setShader(null);
        // Ice sheet shards.
        paint.setColor(0x55FFFFFF);
        Path shard = new Path();
        shard.moveTo(0, h * 0.82f);
        shard.lineTo(w * 0.22f, h * 0.74f);
        shard.lineTo(w * 0.46f, h * 0.86f);
        shard.lineTo(w * 0.72f, h * 0.76f);
        shard.lineTo(w, h * 0.88f);
        shard.lineTo(w, h);
        shard.lineTo(0, h);
        shard.close();
        canvas.drawPath(shard, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, h * 0.002f));
        paint.setColor(0x88E9FBFF);
        for (int i = 0; i < 8; i++) {
            float y = horizon + (h - horizon) * (0.12f + i * 0.10f);
            canvas.drawLine(w * 0.06f * (i % 3), y, w * (0.34f + (i % 4) * 0.16f), y + h * 0.03f, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private static void drawCoralReef(Canvas canvas, float w, float h) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{0xFF63E4F2, 0xFF22B6D6, 0xFF0C7FB5, 0xFF063E79, 0xFF042250},
                new float[]{0f, 0.22f, 0.46f, 0.76f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        // Sun rays filtering from the surface.
        paint.setColor(0x1AFFFFFF);
        for (int i = 0; i < 6; i++) {
            float x = w * (0.08f + i * 0.17f);
            Path ray = new Path();
            ray.moveTo(x, 0);
            ray.lineTo(x + w * 0.09f, 0);
            ray.lineTo(x + w * 0.22f, h * 0.78f);
            ray.lineTo(x + w * 0.10f, h * 0.78f);
            ray.close();
            canvas.drawPath(ray, paint);
        }
        // Distant reef silhouettes.
        paint.setColor(0x33105E86);
        drawRidge(canvas, paint, w, h, 0.80f, 0.16f,
                new float[]{0.40f, 0.0f, 0.15f, 0.18f, 0.60f, 0.40f, 0.25f, 0.64f, 0.72f, 0.84f, 0.30f, 1.0f});
        // Sandy sea floor.
        paint.setColor(0x66FFE0A6);
        Path floor = new Path();
        floor.moveTo(0, h * 0.90f);
        floor.cubicTo(w * 0.24f, h * 0.84f, w * 0.46f, h * 0.94f, w * 0.68f, h * 0.88f);
        floor.cubicTo(w * 0.82f, h * 0.85f, w * 0.94f, h * 0.92f, w, h * 0.90f);
        floor.lineTo(w, h);
        floor.lineTo(0, h);
        floor.close();
        canvas.drawPath(floor, paint);
        // Coral clusters.
        int[] colors = {0xFFFF6F8E, 0xFFFF9A52, 0xFFB56CFF, 0xFFFFD166, 0xFF42E0C8};
        for (int i = 0; i < 9; i++) {
            float cx = w * (((i * 43 + 11) % 100) / 100f);
            float baseY = h * (0.90f + (i % 3) * 0.02f);
            paint.setColor(colors[i % colors.length]);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(Math.max(3f, w * 0.008f));
            for (int b = -2; b <= 2; b++) {
                Path branch = new Path();
                branch.moveTo(cx, baseY);
                branch.cubicTo(cx + b * w * 0.012f, baseY - h * 0.06f,
                        cx + b * w * 0.022f, baseY - h * 0.09f,
                        cx + b * w * 0.034f, baseY - h * (0.11f + (i % 3) * 0.025f));
                canvas.drawPath(branch, paint);
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(colors[(i + 2) % colors.length]);
            canvas.drawCircle(cx + w * 0.036f, baseY - h * 0.12f, Math.max(2f, w * 0.005f), paint);
        }
        // Bubbles.
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, h * 0.002f));
        paint.setColor(0x66FFFFFF);
        for (int i = 0; i < 14; i++) {
            float bx = w * (((i * 29 + 7) % 97) / 97f);
            float by = h * (0.30f + ((i * 53 + 3) % 60) / 100f);
            canvas.drawCircle(bx, by, Math.max(1.5f, w * (0.004f + (i % 3) * 0.0025f)), paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private static int mixDark(int color, float amount) {
        int r = Math.round(((color >> 16) & 0xFF) * (1f - amount));
        int g = Math.round(((color >> 8) & 0xFF) * (1f - amount));
        int b = Math.round((color & 0xFF) * (1f - amount));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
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
