package app.tabletlauncher.data;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Size;

import java.io.InputStream;

/** Loads the most recent gallery image as a small thumbnail for the Photos home widget. */
public final class PhotosRepository {
    private PhotosRepository() {
    }

    /** Blocking; invoke from a worker thread. Returns null when no permission or no photos exist. */
    public static Bitmap latestThumbnail(Context context, int maxSize) {
        try {
            ContentResolver resolver = context.getContentResolver();
            Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            Uri item = null;
            String[] projection = new String[]{MediaStore.Images.Media._ID};
            try (android.database.Cursor cursor = resolver.query(collection, projection, null, null,
                    MediaStore.Images.Media.DATE_ADDED + " DESC")) {
                if (cursor != null && cursor.moveToFirst()) {
                    long id = cursor.getLong(0);
                    item = ContentUris.withAppendedId(collection, id);
                }
            }
            if (item == null) {
                return null;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    return resolver.loadThumbnail(item, new Size(maxSize, maxSize), null);
                } catch (Exception ignored) {
                    // Fall back to a sampled decode below.
                }
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = resolver.openInputStream(item)) {
                if (in == null) {
                    return null;
                }
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= maxSize
                    && bounds.outHeight / (sample * 2) >= maxSize) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap decoded;
            try (InputStream in = resolver.openInputStream(item)) {
                if (in == null) {
                    return null;
                }
                decoded = BitmapFactory.decodeStream(in, null, options);
            }
            if (decoded == null) {
                return null;
            }
            int maxDimension = Math.max(decoded.getWidth(), decoded.getHeight());
            int cap = maxSize * 2;
            if (maxDimension > cap) {
                float scale = cap / (float) maxDimension;
                Bitmap scaled = Bitmap.createScaledBitmap(decoded,
                        Math.max(1, Math.round(decoded.getWidth() * scale)),
                        Math.max(1, Math.round(decoded.getHeight() * scale)), true);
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
}
