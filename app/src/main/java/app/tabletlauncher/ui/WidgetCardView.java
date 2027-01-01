package app.tabletlauncher.ui;

import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

/** Rounded card wrapping a live AppWidgetHostView with a small accessible options handle. */
public final class WidgetCardView extends FrameLayout {
    private final AppWidgetHostView hostView;
    private final int widgetId;
    private final String providerPackage;
    private final int radius;
    private final OptionsListener optionsListener;
    private int currentWidthPx;
    private int currentHeightPx;
    private float scaleStartWidth;
    private float scaleStartHeight;
    private final ScaleGestureDetector scaleDetector;

    public interface OptionsListener {
        void onWidgetOptions(int widgetId);

        void onWidgetResize(int widgetId, int widthPx, int heightPx, boolean persist);
    }

    public WidgetCardView(final Context context, AppWidgetHost host, AppWidgetProviderInfo info,
                          int widgetId, String label, int widthPx, int heightPx,
                          OptionsListener optionsListener) {
        super(context);
        this.widgetId = widgetId;
        this.optionsListener = optionsListener;
        this.currentWidthPx = widthPx;
        this.currentHeightPx = heightPx;
        this.providerPackage = info.provider == null ? "" : info.provider.getPackageName();
        radius = Ui.dp(context, 24);
        setBackground(Ui.roundedStroke(Ui.color(context, 0x33000000, 0x33FFFFFF), radius,
                Math.max(1, Ui.dp(context, 0.8f)), Ui.cardBorder(context)));
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScaleBegin(ScaleGestureDetector detector) {
                scaleStartWidth = currentWidthPx;
                scaleStartHeight = currentHeightPx;
                return true;
            }

            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                float factor = detector.getScaleFactor();
                int newWidth = Math.max(Ui.dp(context, 140), Math.min(Ui.dp(context, 900),
                        Math.round(scaleStartWidth * factor)));
                int newHeight = Math.max(Ui.dp(context, 100), Math.min(Ui.dp(context, 700),
                        Math.round(scaleStartHeight * factor)));
                if (newWidth != currentWidthPx || newHeight != currentHeightPx) {
                    currentWidthPx = newWidth;
                    currentHeightPx = newHeight;
                    updateSize(newWidth, newHeight);
                    if (WidgetCardView.this.optionsListener != null) {
                        WidgetCardView.this.optionsListener.onWidgetResize(widgetId, newWidth, newHeight, false);
                    }
                }
                return true;
            }

            @Override
            public void onScaleEnd(ScaleGestureDetector detector) {
                if (WidgetCardView.this.optionsListener != null) {
                    WidgetCardView.this.optionsListener.onWidgetResize(widgetId,
                            currentWidthPx, currentHeightPx, true);
                }
            }
        });
        hostView = host.createView(context, widgetId, info);
        hostView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        addView(hostView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        OptionsButton options = new OptionsButton(context);
        options.setContentDescription("Widget options for " + label);
        options.setOnClickListener(v -> optionsListener.onWidgetOptions(widgetId));
        FrameLayout.LayoutParams optionsParams = new FrameLayout.LayoutParams(Ui.dp(context, 40), Ui.dp(context, 40));
        optionsParams.gravity = Gravity.TOP | Gravity.END;
        optionsParams.topMargin = Ui.dp(context, 2);
        optionsParams.rightMargin = Ui.dp(context, 2);
        addView(options, optionsParams);

        setLongClickable(true);
        setOnLongClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            optionsListener.onWidgetOptions(widgetId);
            return true;
        });
        hostView.setOnLongClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            optionsListener.onWidgetOptions(widgetId);
            return true;
        });
    }

    public void updateSize(int widthPx, int heightPx) {
        currentWidthPx = widthPx;
        currentHeightPx = heightPx;
        android.view.ViewGroup.LayoutParams params = getLayoutParams();
        if (!(params instanceof android.widget.LinearLayout.LayoutParams)) {
            params = new android.widget.LinearLayout.LayoutParams(widthPx, heightPx);
            ((android.widget.LinearLayout.LayoutParams) params).rightMargin = Ui.dp(getContext(), 12);
        } else {
            params.width = widthPx;
            params.height = heightPx;
        }
        setLayoutParams(params);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getPointerCount() > 1) {
            cancelLongPress();
        }
        if (scaleDetector != null) {
            scaleDetector.onTouchEvent(event);
        }
        return super.dispatchTouchEvent(event);
    }

    public int widgetId() {
        return widgetId;
    }

    public String providerPackage() {
        return providerPackage;
    }

    public AppWidgetHostView hostView() {
        return hostView;
    }

    private static final class OptionsButton extends View {
        private final Paint circle = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dots = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.drawable.Drawable ripple;

        OptionsButton(Context context) {
            super(context);
            setClickable(true);
            setFocusable(true);
            ripple = Ui.pressableTransparent(context, 20);
            setBackground(ripple);
            circle.setColor(Ui.isDark(context) ? 0x99202228 : 0x99FFFFFF);
            dots.setColor(Ui.isDark(context) ? 0xFFF4F5F7 : 0xFF263247);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float centerX = w / 2f;
            float centerY = h / 2f;
            float radius = w * 0.31f;
            canvas.drawCircle(centerX, centerY, radius, circle);
            float dot = w * 0.037f;
            float spacing = w * 0.115f;
            canvas.drawCircle(centerX - spacing, centerY, dot, dots);
            canvas.drawCircle(centerX, centerY, dot, dots);
            canvas.drawCircle(centerX + spacing, centerY, dot, dots);
        }
    }
}
