package app.tabletlauncher.data;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/** Stores a bounded, downsampled copy of a user-selected wallpaper in private storage. */
public final class WallpaperStore {
    private static final String FILE_NAME = "wallpaper.jpg";
    private static final String TEMP_NAME = "wallpaper.jpg.tmp";

    private WallpaperStore() {
    }

    public static File file(Context context) {
        return new File(context.getFilesDir(), FILE_NAME);
    }

    public static boolean hasCustom(Context context) {
        return file(context).exists();
    }

    public static boolean save(Context context, Bitmap bitmap) {
        File temp = new File(context.getFilesDir(), TEMP_NAME);
        File target = file(context);
        try (OutputStream out = new FileOutputStream(temp)) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)) {
                return false;
            }
            out.flush();
        } catch (Exception e) {
            //noinspection ResultOfMethodCallIgnored
            temp.delete();
            return false;
        }
        if (target.exists()) {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
        }
        return temp.renameTo(target);
    }

    public static Bitmap decodeFromUri(Context context, Uri uri, int maxWidth, int maxHeight) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                if (in == null) {
                    return null;
                }
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            int sample = 1;
            while ((bounds.outWidth / (sample * 2)) >= maxWidth
                    && (bounds.outHeight / (sample * 2)) >= maxHeight) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                if (in == null) {
                    return null;
                }
                Bitmap decoded = BitmapFactory.decodeStream(in, null, options);
                if (decoded == null) {
                    return null;
                }
                return limitToDisplay(decoded, maxWidth, maxHeight);
            }
        } catch (OutOfMemoryError | Exception e) {
            return null;
        }
    }

    public static Bitmap load(Context context, int maxWidth, int maxHeight) {
        File file = file(context);
        if (!file.exists()) {
            return null;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= maxWidth
                    && bounds.outHeight / (sample * 2) >= maxHeight) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap bitmap;
            try (FileInputStream in = new FileInputStream(file)) {
                bitmap = BitmapFactory.decodeStream(in, null, options);
            }
            return bitmap == null ? null : limitToDisplay(bitmap, maxWidth, maxHeight);
        } catch (OutOfMemoryError | Exception e) {
            return null;
        }
    }

    private static Bitmap limitToDisplay(Bitmap bitmap, int maxWidth, int maxHeight) {
        if (bitmap.getWidth() <= maxWidth && bitmap.getHeight() <= maxHeight) {
            return bitmap;
        }
        float scale = Math.min((float) maxWidth / bitmap.getWidth(),
                (float) maxHeight / bitmap.getHeight());
        int width = Math.max(1, Math.round(bitmap.getWidth() * scale));
        int height = Math.max(1, Math.round(bitmap.getHeight() * scale));
        Bitmap scaled = Bitmap.createScaledBitmap(bitmap, width, height, true);
        if (scaled != bitmap) {
            bitmap.recycle();
        }
        return scaled;
    }
}
