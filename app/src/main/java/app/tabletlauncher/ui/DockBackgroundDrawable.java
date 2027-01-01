package app.tabletlauncher.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** Frosted dock panel backed by one cached, blurred swatch and a translucent tint. */
public final class DockBackgroundDrawable extends Drawable {
    private final Paint swatchPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF rect = new RectF();
    private Bitmap swatch;
    private float radiusPx;
    private float borderWidthPx;

    public DockBackgroundDrawable() {
        borderPaint.setStyle(Paint.Style.STROKE);
    }

    public void setSwatch(Bitmap bitmap) {
        if (swatch == bitmap) {
            return;
        }
        swatch = bitmap;
        invalidateSelf();
    }

    public void setAppearance(int tintColor, int borderColor, float radiusPx, float borderWidthPx) {
        tintPaint.setColor(tintColor);
        borderPaint.setColor(borderColor);
        this.radiusPx = radiusPx;
        this.borderWidthPx = borderWidthPx;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        rect.set(getBounds());
        if (rect.isEmpty()) {
            return;
        }
        float radius = Math.max(0f, Math.min(radiusPx, Math.min(rect.width(), rect.height()) / 2f));
        if (swatch != null && !swatch.isRecycled()) {
            clipPath.reset();
            clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
            int save = canvas.save();
            canvas.clipPath(clipPath);
            canvas.drawBitmap(swatch, null, rect, swatchPaint);
            canvas.drawRoundRect(rect, radius, radius, tintPaint);
            sheenPaint.setShader(new android.graphics.LinearGradient(0, rect.top, 0, rect.top + rect.height() * 0.55f,
                    new int[]{0x2EFFFFFF, 0x00FFFFFF}, null, android.graphics.Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, sheenPaint);
            sheenPaint.setShader(null);
            canvas.restoreToCount(save);
        } else {
            canvas.drawRoundRect(rect, radius, radius, tintPaint);
        }
        if (borderWidthPx > 0f) {
            borderPaint.setStrokeWidth(borderWidthPx);
            rect.inset(borderWidthPx / 2f, borderWidthPx / 2f);
            canvas.drawRoundRect(rect, radius, radius, borderPaint);
        }
    }

    @Override
    public void setAlpha(int alpha) {
        tintPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        tintPaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
