package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;

/** Cheap frosted-glass backdrop: the cached blurred wallpaper swatch plus a dark scrim. */
public final class FrostedBackdropView extends View {
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    private final Paint scrim = new Paint();
    private final Rect src = new Rect();
    private final Rect dst = new Rect();
    private final Bitmap swatch;

    public FrostedBackdropView(Context context, Bitmap swatch) {
        super(context);
        this.swatch = swatch;
        scrim.setColor(0x990C1126);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        canvas.drawColor(0xFF101426);
        if (swatch != null && !swatch.isRecycled()) {
            int bw = swatch.getWidth();
            int bh = swatch.getHeight();
            if (bw > 0 && bh > 0) {
                float viewAspect = w / (float) h;
                float bitmapAspect = bw / (float) bh;
                int cw;
                int ch;
                if (bitmapAspect > viewAspect) {
                    ch = bh;
                    cw = Math.max(1, Math.round(bh * viewAspect));
                } else {
                    cw = bw;
                    ch = Math.max(1, Math.round(bw / viewAspect));
                }
                int left = (bw - cw) / 2;
                int top = (bh - ch) / 2;
                src.set(left, top, left + cw, top + ch);
                dst.set(0, 0, w, h);
                canvas.drawBitmap(swatch, src, dst, paint);
            }
        }
        canvas.drawRect(0, 0, w, h, scrim);
    }
}
