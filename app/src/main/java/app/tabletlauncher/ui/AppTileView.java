package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.tabletlauncher.apps.AppEntry;

/** Accessible icon + label tile shared by home pages, folders and the application library. */
public final class AppTileView extends LinearLayout {
    private final FrameLayout iconWrap;
    private final ImageView iconView;
    private final TextView labelView;
    private final View removeBadge;
    private final boolean onWallpaper;
    private AppEntry app;
    private boolean editMode;

    public AppTileView(Context context, boolean onWallpaper) {
        super(context);
        this.onWallpaper = onWallpaper;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setPadding(Ui.dp(context, 4), Ui.dp(context, 4), Ui.dp(context, 4), Ui.dp(context, 4));
        setBackground(Ui.pressableTransparent(context, 18));
        setFocusable(true);
        setClickable(true);
        setLongClickable(true);
        setContentDescription("");

        iconWrap = new FrameLayout(context);
        iconWrap.setClipChildren(false);
        iconWrap.setClipToPadding(false);
        addView(iconWrap, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        iconView = new ImageView(context);
        iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iconView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        iconWrap.addView(iconView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        removeBadge = new RemoveBadgeView(context);
        FrameLayout.LayoutParams badgeParams = new FrameLayout.LayoutParams(
                Ui.dp(context, 24), Ui.dp(context, 24));
        badgeParams.gravity = Gravity.TOP | Gravity.START;
        badgeParams.leftMargin = -Ui.dp(context, 4);
        badgeParams.topMargin = -Ui.dp(context, 4);
        removeBadge.setVisibility(GONE);
        removeBadge.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        iconWrap.addView(removeBadge, badgeParams);

        labelView = new TextView(context);
        labelView.setGravity(Gravity.CENTER);
        labelView.setMaxLines(2);
        labelView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        labelView.setIncludeFontPadding(false);
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        labelView.setLineSpacing(Ui.dp(context, 1), 1f);
        labelView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (onWallpaper) {
            labelView.setTextColor(0xFFFFFFFF);
            labelView.setShadowLayer(4f, 0f, 1.5f, 0xCC000000);
        } else {
            labelView.setTextColor(Ui.textPrimary(context));
        }
        LayoutParams labelParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        labelParams.topMargin = Ui.dp(context, 6);
        addView(labelView, labelParams);
    }

    public void setIconSize(int sizePx) {
        LayoutParams params = (LayoutParams) iconWrap.getLayoutParams();
        if (params.width != sizePx || params.height != sizePx) {
            params.width = sizePx;
            params.height = sizePx;
            iconWrap.setLayoutParams(params);
        }
    }

    public void setLabelsVisible(boolean visible) {
        labelView.setVisibility(visible ? VISIBLE : GONE);
    }

    public void bindApp(AppEntry app, Drawable icon) {
        this.app = app;
        iconView.setImageDrawable(icon);
        labelView.setText(app.label);
        String description = app.label + (app.workProfile ? ", work profile" : "");
        setContentDescription(description);
        iconView.setVisibility(VISIBLE);
        updateBadge();
    }

    public void bindFolder(String title, int count, Drawable icon) {
        this.app = null;
        iconView.setImageDrawable(icon);
        labelView.setText(title);
        setContentDescription(title + ", folder, " + count + (count == 1 ? " app" : " apps"));
        iconView.setVisibility(VISIBLE);
        updateBadge();
    }

    public AppEntry app() {
        return app;
    }

    public void setEditMode(boolean editing) {
        if (editMode == editing) {
            return;
        }
        editMode = editing;
        updateBadge();
    }

    public boolean isEditMode() {
        return editMode;
    }

    public void setEditDescription(String description) {
        setContentDescription(description);
    }

    private void updateBadge() {
        removeBadge.setVisibility(editMode ? VISIBLE : GONE);
    }

    public void setLabelShadowForPanels() {
        labelView.setShadowLayer(0f, 0f, 0f, 0);
        labelView.setTextColor(Ui.textPrimary(getContext()));
    }

    public TextView labelView() {
        return labelView;
    }

    private static final class RemoveBadgeView extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        RemoveBadgeView(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float radius = Math.min(w, h) * 0.5f;
            paint.setColor(0xFFE5484D);
            canvas.drawCircle(w / 2f, h / 2f, radius, paint);
            paint.setColor(0xFFFFFFFF);
            paint.setStrokeWidth(Math.max(2f, radius * 0.22f));
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            float arm = radius * 0.42f;
            canvas.drawLine(w / 2f - arm, h / 2f, w / 2f + arm, h / 2f, paint);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setColor(0x66FFFFFF);
            paint.setStrokeWidth(Math.max(1f, radius * 0.1f));
            canvas.drawCircle(w / 2f, h / 2f, radius - paint.getStrokeWidth() / 2f, paint);
            paint.setStyle(android.graphics.Paint.Style.FILL);
        }
    }
}
