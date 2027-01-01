package app.tabletlauncher.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

/** Produces a tiny, heavily downsampled and blurred swatch once per wallpaper change. */
public final class BackdropCache {
    private static final int WIDTH = 64;
    private static final int HEIGHT = 40;
    private static final int BLUR_RADIUS = 5;

    private BackdropCache() {
    }

    public static Bitmap fromStyle(String styleId) {
        Bitmap small = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(small);
        WallpaperRenderer.draw(canvas, WIDTH, HEIGHT, styleId);
        Bitmap blurred = blur(small);
        small.recycle();
        return blurred;
    }

    public static Bitmap fromBitmap(Bitmap source) {
        if (source == null || source.isRecycled()) {
            return null;
        }
        Bitmap small = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(small);
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        int sw = source.getWidth();
        int sh = source.getHeight();
        float targetAspect = WIDTH / (float) HEIGHT;
        float sourceAspect = sw / (float) sh;
        int cw;
        int ch;
        if (sourceAspect > targetAspect) {
            ch = sh;
            cw = Math.max(1, Math.round(sh * targetAspect));
        } else {
            cw = sw;
            ch = Math.max(1, Math.round(sw / targetAspect));
        }
        int left = (sw - cw) / 2;
        int top = (sh - ch) / 2;
        canvas.drawBitmap(source, new Rect(left, top, left + cw, top + ch),
                new Rect(0, 0, WIDTH, HEIGHT), paint);
        Bitmap blurred = blur(small);
        small.recycle();
        return blurred;
    }

    private static Bitmap blur(Bitmap source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int[] pixels = new int[width * height];
        source.getPixels(pixels, 0, width, 0, 0, width, height);
        int[] horizontal = new int[pixels.length];
        int[] output = new int[pixels.length];
        int radius = BLUR_RADIUS;
        int window = radius * 2 + 1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                for (int k = -radius; k <= radius; k++) {
                    int xx = Math.max(0, Math.min(width - 1, x + k));
                    int color = pixels[y * width + xx];
                    a += (color >>> 24) & 0xFF;
                    r += (color >> 16) & 0xFF;
                    g += (color >> 8) & 0xFF;
                    b += color & 0xFF;
                }
                horizontal[y * width + x] = ((a / window) << 24) | ((r / window) << 16)
                        | ((g / window) << 8) | (b / window);
            }
        }
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                for (int k = -radius; k <= radius; k++) {
                    int yy = Math.max(0, Math.min(height - 1, y + k));
                    int color = horizontal[yy * width + x];
                    a += (color >>> 24) & 0xFF;
                    r += (color >> 16) & 0xFF;
                    g += (color >> 8) & 0xFF;
                    b += color & 0xFF;
                }
                output[y * width + x] = (0xFF << 24) | ((r / window) << 16)
                        | ((g / window) << 8) | (b / window);
            }
        }
        Bitmap result = Bitmap.createBitmap(output, width, height, Bitmap.Config.ARGB_8888);
        result.setHasAlpha(false);
        return result;
    }
}
