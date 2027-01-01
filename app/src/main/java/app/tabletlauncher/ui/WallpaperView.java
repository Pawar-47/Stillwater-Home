package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;

/** Draws either an original scenic wallpaper or the user's downsampled photograph. */
public final class WallpaperView extends View {
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    private final Rect sourceRect = new Rect();
    private String style = WallpaperRenderer.DEFAULT;
    private Bitmap customBitmap;
    private Bitmap presetBitmap;

    public WallpaperView(Context context) {
        this(context, null);
    }

    public WallpaperView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void setWallpaper(String styleId, Bitmap custom) {
        this.style = styleId == null ? WallpaperRenderer.DEFAULT : styleId;
        this.customBitmap = custom;
        if (custom != null) {
            this.presetBitmap = null;
        }
        invalidate();
    }

    public void setPresetBitmap(Bitmap bitmap) {
        if (presetBitmap != bitmap) {
            presetBitmap = bitmap;
            invalidate();
        }
    }

    public String style() {
        return style;
    }

    public Bitmap customBitmap() {
        return customBitmap;
    }

    public Bitmap currentBitmap() {
        if (customBitmap != null && !customBitmap.isRecycled()) {
            return customBitmap;
        }
        if (presetBitmap != null && !presetBitmap.isRecycled()) {
            return presetBitmap;
        }
        return null;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int width = getWidth();
        int height = getHeight();
        if (width == 0 || height == 0) {
            return;
        }
        Bitmap bitmap = currentBitmap();
        if (bitmap != null && !bitmap.isRecycled()) {
            int bitmapWidth = bitmap.getWidth();
            int bitmapHeight = bitmap.getHeight();
            float viewAspect = width / (float) height;
            float bitmapAspect = bitmapWidth / (float) bitmapHeight;
            int cropWidth;
            int cropHeight;
            if (bitmapAspect > viewAspect) {
                cropHeight = bitmapHeight;
                cropWidth = Math.max(1, Math.round(bitmapHeight * viewAspect));
            } else {
                cropWidth = bitmapWidth;
                cropHeight = Math.max(1, Math.round(bitmapWidth / viewAspect));
            }
            int left = (bitmapWidth - cropWidth) / 2;
            int top = (bitmapHeight - cropHeight) / 2;
            sourceRect.set(left, top, left + cropWidth, top + cropHeight);
            canvas.drawBitmap(bitmap, sourceRect, new Rect(0, 0, width, height), bitmapPaint);
        } else {
            WallpaperRenderer.draw(canvas, width, height, style);
        }
    }
}
