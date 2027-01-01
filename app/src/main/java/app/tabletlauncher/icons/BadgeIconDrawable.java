package app.tabletlauncher.icons;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** Draws an icon-pack icon and a consistent work-profile badge for secondary profiles. */
final class BadgeIconDrawable extends Drawable {
    private final Drawable base;
    private final Paint badgeFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeInk = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeRim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path handle = new Path();

    BadgeIconDrawable(Drawable base) {
        this.base = base.mutate();
        badgeFill.setColor(0xFFF7F8FA);
        badgeInk.setColor(0xFF2B303C);
        badgeStroke.setStyle(Paint.Style.STROKE);
        badgeStroke.setColor(0xFF2B303C);
        badgeStroke.setStrokeCap(Paint.Cap.ROUND);
        badgeStroke.setStrokeJoin(Paint.Join.ROUND);
        badgeRim.setStyle(Paint.Style.STROKE);
        badgeRim.setColor(0x55FFFFFF);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        base.setBounds(bounds);
        base.draw(canvas);
        float size = Math.min(bounds.width(), bounds.height());
        float cx = bounds.left + bounds.width() * 0.80f;
        float cy = bounds.top + bounds.height() * 0.80f;
        float radius = size * 0.17f;
        badgeRim.setStrokeWidth(Math.max(1f, size * 0.02f));
        canvas.drawCircle(cx, cy, radius * 1.08f, badgeRim);
        canvas.drawCircle(cx, cy, radius, badgeFill);
        int save = canvas.save();
        canvas.translate(cx - radius, cy - radius);
        canvas.scale(radius * 2f / 100f, radius * 2f / 100f);
        badgeStroke.setStrokeWidth(9f);
        canvas.drawRoundRect(new RectF(20, 40, 80, 80), 10, 10, badgeInk);
        handle.reset();
        handle.moveTo(36, 42);
        handle.cubicTo(36, 20, 64, 20, 64, 42);
        canvas.drawPath(handle, badgeStroke);
        canvas.restoreToCount(save);
    }

    @Override
    public int getIntrinsicWidth() {
        return base.getIntrinsicWidth() > 0 ? base.getIntrinsicWidth() : 108;
    }

    @Override
    public int getIntrinsicHeight() {
        return base.getIntrinsicHeight() > 0 ? base.getIntrinsicHeight() : 108;
    }

    @Override
    public void setAlpha(int alpha) {
        base.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        base.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
