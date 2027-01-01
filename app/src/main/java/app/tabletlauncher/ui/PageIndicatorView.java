package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Understated page dots matching the reference composition. */
public final class PageIndicatorView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int pageCount = 1;
    private int currentPage;
    private final float dotRadius;
    private final float gap;

    public PageIndicatorView(Context context) {
        super(context);
        dotRadius = Ui.dp(context, 3.6f);
        gap = Ui.dp(context, 9f);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        setContentDescription("Home page");
        paint.setColor(0xFFFFFFFF);
    }

    public void setPage(int current, int count) {
        int safeCount = Math.max(1, count);
        int safeCurrent = Ui.clamp(current, 0, safeCount - 1);
        if (safeCount == pageCount && safeCurrent == currentPage) {
            return;
        }
        pageCount = safeCount;
        currentPage = safeCurrent;
        setContentDescription("Page " + (safeCurrent + 1) + " of " + safeCount);
        setVisibility(pageCount > 1 ? VISIBLE : INVISIBLE);
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int desiredHeight = Ui.dp(getContext(), 22);
        int height = resolveSize(desiredHeight, heightMeasureSpec);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (pageCount <= 1) {
            return;
        }
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float pitch = dotRadius * 2f + gap;
        float total = (pageCount - 1) * pitch;
        float start = centerX - total / 2f;
        for (int i = 0; i < pageCount; i++) {
            paint.setColor(i == currentPage ? 0xFFFFFFFF : 0x66FFFFFF);
            canvas.drawCircle(start + i * pitch, centerY, dotRadius, paint);
        }
    }
}
