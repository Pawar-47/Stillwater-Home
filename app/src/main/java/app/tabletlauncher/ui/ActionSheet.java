package app.tabletlauncher.ui;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/** Contextual menu presented as a floating rounded panel. */
public final class ActionSheet extends PanelDialog {
    public static final class Action {
        public final String label;
        public final boolean destructive;
        public final Runnable run;

        public Action(String label, boolean destructive, Runnable run) {
            this.label = label;
            this.destructive = destructive;
            this.run = run;
        }

        public static Action of(String label, Runnable run) {
            return new Action(label, false, run);
        }

        public static Action destructive(String label, Runnable run) {
            return new Action(label, true, run);
        }
    }

    public ActionSheet(Activity activity, Drawable icon, String title, String subtitle, List<Action> actions) {
        super(activity, 460, 0.88f);
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(Ui.dp(activity, 20), Ui.dp(activity, 18), Ui.dp(activity, 20), Ui.dp(activity, 14));
        if (icon != null) {
            ImageView image = new ImageView(activity);
            image.setImageDrawable(icon);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(Ui.dp(activity, 52), Ui.dp(activity, 52));
            iconParams.rightMargin = Ui.dp(activity, 14);
            header.addView(image, iconParams);
        }
        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = Ui.semibold(activity, title, 19f, Ui.textPrimary(activity));
        titleView.setMaxLines(2);
        titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(titleView);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = Ui.text(activity, subtitle, 12.5f, Ui.textSecondary(activity));
            LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            subParams.topMargin = Ui.dp(activity, 3);
            texts.addView(sub, subParams);
        }
        header.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(header);
        body.addView(PanelUi.divider(activity));

        ScrollView scroll = new ScrollView(activity) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int max = Math.round(getResources().getDisplayMetrics().heightPixels * 0.55f);
                super.onMeasure(widthMeasureSpec,
                        MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST));
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, Ui.dp(activity, 6), 0, Ui.dp(activity, 6));
        for (int i = 0; i < actions.size(); i++) {
            Action action = actions.get(i);
            TextView row = Ui.text(activity, action.label, 16.5f,
                    action.destructive ? Ui.destructive(activity) : Ui.textPrimary(activity));
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinHeight(Ui.dp(activity, 52));
            row.setPadding(Ui.dp(activity, 22), Ui.dp(activity, 12), Ui.dp(activity, 22), Ui.dp(activity, 12));
            row.setBackground(Ui.pressableTransparent(activity, 0));
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(v -> {
                dismissImmediately();
                if (action.run != null) {
                    action.run.run();
                }
            });
            list.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            if (i < actions.size() - 1) {
                bodyDivider(list, activity);
            }
        }
        scroll.addView(list, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        body.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        body.addView(PanelUi.divider(activity));
        TextView cancel = Ui.semibold(activity, "Cancel", 16.5f, Ui.accent(activity));
        cancel.setGravity(Gravity.CENTER);
        cancel.setMinHeight(Ui.dp(activity, 54));
        cancel.setBackground(Ui.pressableTransparent(activity, 0));
        cancel.setClickable(true);
        cancel.setFocusable(true);
        cancel.setOnClickListener(v -> dismiss());
        body.addView(cancel, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private static void bodyDivider(LinearLayout parent, Activity activity) {
        View view = new View(activity);
        view.setBackgroundColor(Ui.divider(activity));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(activity, 0.6f)));
        params.setMargins(Ui.dp(activity, 22), 0, Ui.dp(activity, 22), 0);
        parent.addView(view, params);
    }
}
