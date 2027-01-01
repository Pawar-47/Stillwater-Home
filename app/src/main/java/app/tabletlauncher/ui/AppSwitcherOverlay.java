package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import app.tabletlauncher.apps.AppEntry;
import app.tabletlauncher.icons.IconLoader;

/** Multitasking view matching the reference: recent app cards and Close All. */
public final class AppSwitcherOverlay extends FrameLayout {
    public interface Listener {
        void onSwitcherClosed();

        void onSwitchToApp(AppEntry app);

        void onCloseAllRecents();
    }

    private final Listener listener;
    private final IconLoader icons;
    private final int accent;
    private final boolean dark;
    private final LinearLayout cardsRow;
    private final HorizontalScrollView scroller;
    private final TextView emptyLabel;
    private final View closeAll;
    private final LinearLayout content;
    private boolean closing;

    public AppSwitcherOverlay(Context context, List<AppEntry> recents, IconLoader icons,
                              Bitmap swatch, Listener listener) {
        super(context);
        this.listener = listener;
        this.icons = icons;
        this.accent = Ui.accent(context);
        this.dark = Ui.isDark(context);
        setClickable(true);
        setFocusable(true);
        setOnClickListener(v -> close());
        addView(new FrostedBackdropView(context, swatch), new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setClickable(true);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        addView(content, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        TextView title = Ui.semibold(context, "Recent Apps", 22f, 0xFFFFFFFF);
        title.setShadowLayer(4f, 0, 1.5f, 0x99000000);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = Ui.dp(context, 26);
        titleParams.bottomMargin = Ui.dp(context, 10);
        content.addView(title, titleParams);

        scroller = new HorizontalScrollView(context);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setClipToPadding(false);
        scroller.setOverScrollMode(OVER_SCROLL_NEVER);
        scroller.setPadding(Ui.dp(context, 36), 0, Ui.dp(context, 36), 0);
        cardsRow = new LinearLayout(context);
        cardsRow.setOrientation(LinearLayout.HORIZONTAL);
        cardsRow.setGravity(Gravity.CENTER_VERTICAL);
        scroller.addView(cardsRow, new HorizontalScrollView.LayoutParams(
                HorizontalScrollView.LayoutParams.WRAP_CONTENT,
                HorizontalScrollView.LayoutParams.MATCH_PARENT));
        content.addView(scroller, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        emptyLabel = Ui.medium(context, "No recent apps", 18f, 0xE6FFFFFF);
        emptyLabel.setGravity(Gravity.CENTER);
        emptyLabel.setVisibility(GONE);
        content.addView(emptyLabel, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        closeAll = makePill(context, "Close All");
        closeAll.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCloseAllRecents();
            }
        });
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(context, 44));
        closeParams.topMargin = Ui.dp(context, 6);
        closeParams.bottomMargin = Ui.dp(context, 28);
        content.addView(closeAll, closeParams);

        setRecents(recents);

        setOnApplyWindowInsetsListener((v, insets) -> {
            int[] values = Ui.readInsets(insets);
            setPadding(values[0], values[1], values[2], values[3]);
            return insets;
        });
        requestApplyInsets();
    }

    public void setRecents(List<AppEntry> recents) {
        Context context = getContext();
        cardsRow.removeAllViews();
        boolean empty = recents == null || recents.isEmpty();
        emptyLabel.setVisibility(empty ? VISIBLE : GONE);
        scroller.setVisibility(empty ? GONE : VISIBLE);
        closeAll.setVisibility(empty ? GONE : VISIBLE);
        if (empty) {
            return;
        }
        int widthDp = Math.round(context.getResources().getDisplayMetrics().widthPixels / Ui.density(context));
        int cardWidth = Math.min(Ui.dp(context, 330), Math.round(context.getResources().getDisplayMetrics().widthPixels * 0.42f));
        if (widthDp < 600) {
            cardWidth = Math.round(context.getResources().getDisplayMetrics().widthPixels * 0.72f);
        }
        for (final AppEntry app : recents) {
            if (app == null) {
                continue;
            }
            LinearLayout column = new LinearLayout(context);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setClickable(true);
            column.setFocusable(true);
            column.setContentDescription(app.label + ", recent app, open");
            column.setBackground(Ui.pressableTransparent(context, 26));
            column.setPadding(Ui.dp(context, 4), Ui.dp(context, 4), Ui.dp(context, 4), Ui.dp(context, 4));
            column.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSwitchToApp(app);
                }
            });

            LinearLayout header = new LinearLayout(context);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(Ui.dp(context, 6), 0, Ui.dp(context, 6), Ui.dp(context, 8));
            android.widget.ImageView icon = new android.widget.ImageView(context);
            icon.setImageDrawable(icons.iconFor(app));
            icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            header.addView(icon, new LinearLayout.LayoutParams(Ui.dp(context, 30), Ui.dp(context, 30)));
            TextView name = Ui.medium(context, app.label, 14.5f, 0xFFFFFFFF);
            name.setMaxLines(1);
            name.setEllipsize(TextUtils.TruncateAt.END);
            name.setShadowLayer(3f, 0, 1f, 0x99000000);
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            nameParams.leftMargin = Ui.dp(context, 8);
            header.addView(name, nameParams);
            column.addView(header, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            AppPreviewView preview = new AppPreviewView(context, app, icons.iconFor(app), accent, dark);
            preview.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            column.addView(preview, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

            LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(
                    cardWidth, LinearLayout.LayoutParams.MATCH_PARENT);
            columnParams.setMargins(Ui.dp(context, 10), Ui.dp(context, 16), Ui.dp(context, 10), Ui.dp(context, 30));
            cardsRow.addView(column, columnParams);
        }
    }

    private View makePill(Context context, String text) {
        TextView pill = Ui.medium(context, text, 15f, 0xFFFFFFFF);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(Ui.dp(context, 24), Ui.dp(context, 10), Ui.dp(context, 24), Ui.dp(context, 10));
        pill.setMinHeight(Ui.dp(context, 44));
        pill.setBackground(Ui.roundedStroke(0x66151A2E, Ui.dp(context, 22),
                Math.max(1, Ui.dp(context, 0.8f)), 0x4DFFFFFF));
        pill.setClickable(true);
        pill.setFocusable(true);
        return pill;
    }

    public void showAndAnimate() {
        content.setAlpha(0f);
        post(() -> Ui.animateIn(content, true));
    }

    public void close() {
        if (closing) {
            return;
        }
        closing = true;
        Ui.animateOut(content, () -> {
            if (listener != null) {
                listener.onSwitcherClosed();
            }
        });
    }

    public void dismissNow() {
        closing = true;
    }

    public boolean isClosing() {
        return closing;
    }

    /** Stylised window preview: app icon, label and a soft accent gradient instead of a screenshot. */
    private static final class AppPreviewView extends View {
        private final AppEntry app;
        private final Drawable icon;
        private final int accent;
        private final boolean dark;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path clip = new Path();

        AppPreviewView(Context context, AppEntry app, Drawable icon, int accent, boolean dark) {
            super(context);
            this.app = app;
            this.icon = icon;
            this.accent = accent;
            this.dark = dark;
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setTextAlign(Paint.Align.CENTER);
            line.setColor(dark ? 0x1FFFFFFF : 0x14000000);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float radius = Ui.dp(getContext(), 26);
            rect.set(0, 0, w, h);
            clip.reset();
            clip.addRoundRect(rect, radius, radius, Path.Direction.CW);
            int outer = canvas.save();
            canvas.clipPath(clip);
            paint.setShader(new LinearGradient(0, 0, w, h,
                    new int[]{Ui.mix(accent, 0xFF101426, 0.35f), Ui.mix(accent, 0xFF0A0E1C, 0.62f)},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRect(rect, paint);
            paint.setShader(null);

            // Inner "window" surface.
            float inset = Ui.dp(getContext(), 16);
            float sheetTop = inset + Ui.dp(getContext(), 34);
            RectF sheet = new RectF(inset, sheetTop, w - inset, h - inset);
            paint.setColor(dark ? 0xFF222734 : 0xFFF6F7FB);
            canvas.drawRoundRect(sheet, Ui.dp(getContext(), 18), Ui.dp(getContext(), 18), paint);
            // Header strip inside the window.
            paint.setColor(dark ? 0x33FFFFFF : 0x12000000);
            canvas.drawRoundRect(new RectF(sheet.left + Ui.dp(getContext(), 14),
                    sheet.top + Ui.dp(getContext(), 14),
                    sheet.left + Ui.dp(getContext(), 14) + Ui.dp(getContext(), 48),
                    sheet.top + Ui.dp(getContext(), 22)), 4, 4, paint);
            // Skeleton lines.
            float lineTop = sheet.top + Ui.dp(getContext(), 40);
            for (int i = 0; i < 4; i++) {
                float widthFactor = i == 0 ? 0.78f : i == 1 ? 0.62f : i == 2 ? 0.70f : 0.46f;
                float lineHeight = Ui.dp(getContext(), 10);
                float y = lineTop + i * Ui.dp(getContext(), 22);
                if (y + lineHeight > sheet.bottom - Ui.dp(getContext(), 12)) {
                    break;
                }
                line.setColor(dark ? 0x24FFFFFF : 0x12000000);
                canvas.drawRoundRect(new RectF(sheet.left + Ui.dp(getContext(), 14), y,
                        sheet.left + Ui.dp(getContext(), 14) + (sheet.width() - Ui.dp(getContext(), 28)) * widthFactor,
                        y + lineHeight), 5, 5, line);
            }
            // App icon centred in the window.
            float iconSize = Math.min(w, h) * 0.26f;
            if (icon != null) {
                float cx = w / 2f;
                float cy = sheet.centerY() + Ui.dp(getContext(), 8);
                icon.setBounds(Math.round(cx - iconSize / 2f), Math.round(cy - iconSize / 2f),
                        Math.round(cx + iconSize / 2f), Math.round(cy + iconSize / 2f));
                icon.draw(canvas);
            }
            canvas.restoreToCount(outer);

            // App name inside the window header.
            text.setColor(dark ? 0xFFF3F6FF : 0xFF1B2230);
            text.setTextSize(Ui.dp(getContext(), 13.5f));
            canvas.drawText(TextUtils.ellipsize(app.label, new android.text.TextPaint(text),
                    w - inset * 2 - Ui.dp(getContext(), 30), TextUtils.TruncateAt.END).toString(),
                    w / 2f, inset + Ui.dp(getContext(), 21), text);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, Ui.dp(getContext(), 0.9f)));
            paint.setColor(0x40FFFFFF);
            rect.set(0.5f, 0.5f, w - 0.5f, h - 0.5f);
            canvas.drawRoundRect(rect, radius, radius, paint);
        }
    }
}
