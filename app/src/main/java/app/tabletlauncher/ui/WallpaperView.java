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
    private String style = WallpaperRenderer.LAKE_DUSK;
    private Bitmap customBitmap;

    public WallpaperView(Context context) {
        this(context, null);
    }

    public WallpaperView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void setWallpaper(String styleId, Bitmap custom) {
        this.style = styleId == null ? WallpaperRenderer.LAKE_DUSK : styleId;
        this.customBitmap = custom;
        invalidate();
    }

    public String style() {
        return style;
    }

    public Bitmap customBitmap() {
        return customBitmap;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int width = getWidth();
        int height = getHeight();
        if (width == 0 || height == 0) {
            return;
        }
        Bitmap bitmap = customBitmap;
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
