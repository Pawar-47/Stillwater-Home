package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;
import java.util.List;

/** Frosted folder tile showing up to four live app-icon previews. */
public final class FolderIconDrawable extends Drawable {
    private final List<Drawable> previews = new ArrayList<>();
    private final Paint background = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Rect dest = new Rect();

    public FolderIconDrawable(Context context, List<Drawable> previewIcons, int count) {
        background.setColor(0xBF30333E);
        border.setStyle(Paint.Style.STROKE);
        border.setColor(0x4DFFFFFF);
        border.setStrokeWidth(Math.max(1f, Ui.density(context)));
        for (int i = 0; i < previewIcons.size() && i < 9; i++) {
            Drawable drawable = previewIcons.get(i);
            if (drawable != null) {
                previews.add(drawable.mutate());
            }
        }
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        float size = Math.min(bounds.width(), bounds.height());
        float left = bounds.left + (bounds.width() - size) / 2f;
        float top = bounds.top + (bounds.height() - size) / 2f;
        rect.set(left, top, left + size, top + size);
        float radius = size * 0.23f;
        canvas.drawRoundRect(rect, radius, radius, background);
        float inner = size * 0.76f;
        float cell = inner * 0.28f;
        float gap = inner * 0.08f;
        float originX = left + (size - inner + gap) / 2f;
        float originY = top + (size - inner + gap) / 2f;
        for (int i = 0; i < previews.size(); i++) {
            int col = i % 3;
            int row = i / 3;
            float x = originX + col * (cell + gap);
            float y = originY + row * (cell + gap);
            dest.set(Math.round(x), Math.round(y), Math.round(x + cell), Math.round(y + cell));
            Drawable drawable = previews.get(i);
            drawable.setBounds(dest);
            drawable.draw(canvas);
        }
        border.setStrokeWidth(Math.max(1f, size * 0.012f));
        rect.inset(border.getStrokeWidth() / 2f, border.getStrokeWidth() / 2f);
        canvas.drawRoundRect(rect, radius, radius, border);
    }

    @Override
    public void setAlpha(int alpha) {
        // Folder icons render at full opacity.
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        // Not color-filtered.
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public int getIntrinsicWidth() {
        return 108;
    }

    @Override
    public int getIntrinsicHeight() {
        return 108;
    }
}
