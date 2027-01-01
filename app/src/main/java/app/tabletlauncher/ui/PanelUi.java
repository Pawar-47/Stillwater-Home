package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Reusable panel building blocks: headers, grouped cards, rows, buttons and switches. */
public final class PanelUi {
    private PanelUi() {
    }

    public static View dragHandle(Context context) {
        View view = new View(context);
        view.setBackground(Ui.rounded(Ui.color(context, 0x22000000, 0x33FFFFFF), Ui.dp(context, 2.5f)));
        return view;
    }

    public static LinearLayout header(Context context, String title, String actionLabel, Runnable action) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.dp(context, 22), Ui.dp(context, 18), Ui.dp(context, 16), Ui.dp(context, 12));
        TextView titleView = Ui.semibold(context, title, 22f, Ui.textPrimary(context));
        row.addView(titleView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        if (actionLabel != null) {
            TextView button = pillButton(context, actionLabel, true);
            button.setOnClickListener(v -> {
                if (action != null) {
                    action.run();
                }
            });
            row.addView(button);
        }
        return row;
    }

    public static TextView pillButton(Context context, String text, boolean primary) {
        TextView button = Ui.medium(context, text, 15f, primary ? 0xFFFFFFFF : Ui.accent(context));
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(Ui.dp(context, 40));
        button.setPadding(Ui.dp(context, 16), Ui.dp(context, 9), Ui.dp(context, 16), Ui.dp(context, 9));
        if (primary) {
            button.setBackground(Ui.pressable(context, Ui.accent(context), 20));
        } else {
            button.setBackground(Ui.pressable(context, Ui.fieldColor(context), 20));
        }
        button.setClickable(true);
        button.setFocusable(true);
        return button;
    }

    public static TextView textButton(Context context, String text, boolean destructive, Runnable onClick) {
        TextView button = Ui.medium(context, text, 15f,
                destructive ? Ui.destructive(context) : Ui.accent(context));
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(Ui.dp(context, 44));
        button.setPadding(Ui.dp(context, 14), Ui.dp(context, 10), Ui.dp(context, 14), Ui.dp(context, 10));
        button.setBackground(Ui.pressableTransparent(context, 16));
        button.setOnClickListener(v -> onClick.run());
        return button;
    }

    public static TextView sectionLabel(Context context, String text) {
        TextView view = Ui.semibold(context, text, 13f, Ui.textSecondary(context));
        view.setPadding(Ui.dp(context, 22), Ui.dp(context, 14), Ui.dp(context, 22), Ui.dp(context, 6));
        return view;
    }

    public static LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.roundedStroke(Ui.cardColor(context), Ui.dp(context, 18),
                Math.max(1, Ui.dp(context, 0.7f)), Ui.cardBorder(context)));
        card.setClipToOutline(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(Ui.dp(context, 16), Ui.dp(context, 4), Ui.dp(context, 16), Ui.dp(context, 6));
        card.setLayoutParams(params);
        return card;
    }

    public static LinearLayout row(Context context, String title, String subtitle, Runnable onClick) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Ui.dp(context, 56));
        row.setPadding(Ui.dp(context, 16), Ui.dp(context, 11), Ui.dp(context, 16), Ui.dp(context, 11));
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = Ui.text(context, title, 16f, Ui.textPrimary(context));
        texts.addView(titleView);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = Ui.text(context, subtitle, 12.5f, Ui.textSecondary(context));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Ui.dp(context, 3);
            texts.addView(sub, lp);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        if (onClick != null) {
            row.setBackground(Ui.pressableTransparent(context, 0));
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(v -> onClick.run());
            TextView chevron = Ui.text(context, "›", 24f, Ui.textSecondary(context));
            chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams arrowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            arrowParams.leftMargin = Ui.dp(context, 10);
            row.addView(chevron, arrowParams);
        }
        return row;
    }

    public static View divider(Context context) {
        View divider = new View(context);
        divider.setBackgroundColor(Ui.divider(context));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(context, 0.6f)));
        params.setMargins(Ui.dp(context, 16), 0, Ui.dp(context, 16), 0);
        divider.setLayoutParams(params);
        return divider;
    }

    public static LinearLayout valueSliderRow(Context context, String title, android.widget.SeekBar seekBar,
                                              TextView valueView) {
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(Ui.dp(context, 16), Ui.dp(context, 10), Ui.dp(context, 16), Ui.dp(context, 4));
        LinearLayout top = new LinearLayout(context);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(Ui.text(context, title, 15.5f, Ui.textPrimary(context)),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        valueView.setTextColor(Ui.textSecondary(context));
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        top.addView(valueView);
        container.addView(top);
        seekBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Ui.accent(context)));
        seekBar.setThumbTintList(android.content.res.ColorStateList.valueOf(Ui.accent(context)));
        seekBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Ui.fieldColor(context)));
        LinearLayout.LayoutParams sliderParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(context, 40));
        sliderParams.topMargin = Ui.dp(context, 2);
        container.addView(seekBar, sliderParams);
        return container;
    }

    public static TextView label(Context context, String text, float sizeSp, int color) {
        TextView view = Ui.text(context, text, sizeSp, color);
        view.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        return view;
    }

    public static LinearLayout emptyState(Context context, String title, String subtitle) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(Ui.dp(context, 28), Ui.dp(context, 36), Ui.dp(context, 28), Ui.dp(context, 36));
        TextView titleView = Ui.medium(context, title, 17f, Ui.textPrimary(context));
        titleView.setGravity(Gravity.CENTER);
        box.addView(titleView);
        if (subtitle != null) {
            TextView sub = Ui.text(context, subtitle, 14f, Ui.textSecondary(context));
            sub.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Ui.dp(context, 6);
            box.addView(sub, lp);
        }
        return box;
    }
}
