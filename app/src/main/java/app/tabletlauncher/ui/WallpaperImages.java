package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;

import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Decodes bundled wallpaper photographs on a worker thread with bounded memory. */
public final class WallpaperImages {
    public interface ThumbCallback {
        void onLoaded(Bitmap bitmap);
    }

    private static final LruCache<String, Bitmap> THUMBS = new LruCache<String, Bitmap>(6 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return Math.max(1, value.getByteCount() / 1024);
        }
    };
    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private WallpaperImages() {
    }

    /** Blocking decode for the full-screen wallpaper; call from a worker thread. */
    public static Bitmap load(Context context, String id, int maxWidth, int maxHeight) {
        if (context == null || !WallpaperRenderer.isPreset(id)) {
            return null;
        }
        try {
            String path = WallpaperRenderer.assetPath(id);
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = context.getAssets().open(path)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            int maxW = Math.max(1, maxWidth);
            int maxH = Math.max(1, maxHeight);
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= maxW && bounds.outHeight / (sample * 2) >= maxH) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap decoded;
            try (InputStream in = context.getAssets().open(path)) {
                decoded = BitmapFactory.decodeStream(in, null, options);
            }
            if (decoded == null) {
                return null;
            }
            int width = decoded.getWidth();
            int height = decoded.getHeight();
            if (width > maxW || height > maxH) {
                float scale = Math.min(maxW / (float) width, maxH / (float) height);
                Bitmap scaled = Bitmap.createScaledBitmap(decoded,
                        Math.max(1, Math.round(width * scale)),
                        Math.max(1, Math.round(height * scale)), true);
                if (scaled != decoded) {
                    decoded.recycle();
                }
                decoded = scaled;
            }
            return decoded;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Non-blocking cached thumbnail for wallpaper picker tiles. */
    public static void requestThumbnail(Context context, String id, int maxWidth, int maxHeight,
                                        ThumbCallback callback) {
        if (context == null || callback == null || !WallpaperRenderer.isPreset(id)) {
            callback.onLoaded(null);
            return;
        }
        final String key = id + ":" + maxWidth + "x" + maxHeight;
        Bitmap cached = THUMBS.get(key);
        if (cached != null && !cached.isRecycled()) {
            callback.onLoaded(cached);
            return;
        }
        final Context appContext = context.getApplicationContext();
        LOADER.execute(() -> {
            Bitmap loaded = load(appContext, id, maxWidth, maxHeight);
            if (loaded != null) {
                THUMBS.put(key, loaded);
            }
            final Bitmap result = loaded;
            MAIN.post(() -> callback.onLoaded(result));
        });
    }
}
