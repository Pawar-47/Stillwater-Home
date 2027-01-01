package app.tabletlauncher.ui;

import android.app.Activity;
import android.content.pm.ShortcutInfo;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** Lists launcher shortcuts exposed by an application. */
public final class ShortcutPanel extends PanelDialog {
    public interface Launcher {
        void launchShortcut(ShortcutInfo shortcut);
    }

    public ShortcutPanel(Activity activity, Drawable fallbackIcon, String appLabel,
                         List<ShortcutInfo> shortcuts, Launcher launcher) {
        super(activity, 480, 0.82f);
        body.addView(PanelUi.header(activity, appLabel + " shortcuts", "Done", this::dismiss));
        if (shortcuts == null || shortcuts.isEmpty()) {
            body.addView(PanelUi.emptyState(activity, "No shortcuts available",
                    "This app does not expose any shortcuts right now."));
            return;
        }
        int density = activity.getResources().getDisplayMetrics().densityDpi;
        LinearLayout card = PanelUi.card(activity);
        for (int i = 0; i < shortcuts.size(); i++) {
            ShortcutInfo info = shortcuts.get(i);
            if (i > 0) {
                card.addView(PanelUi.divider(activity));
            }
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(Ui.dp(activity, 58));
            row.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 10), Ui.dp(activity, 16), Ui.dp(activity, 10));
            row.setBackground(Ui.pressableTransparent(activity, 0));
            row.setClickable(true);
            row.setFocusable(true);
            ImageView icon = new ImageView(activity);
            Drawable drawable = null;
            try {
                drawable = info.getIcon(density);
            } catch (Exception ignored) {
                // Fall back to app icon.
            }
            icon.setImageDrawable(drawable != null ? drawable : fallbackIcon);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                    Ui.dp(activity, 36), Ui.dp(activity, 36));
            iconParams.rightMargin = Ui.dp(activity, 14);
            row.addView(icon, iconParams);
            CharSequence label = info.getShortLabel();
            if (label == null || label.length() == 0) {
                label = info.getLongLabel();
            }
            if (label == null || label.length() == 0) {
                label = "Shortcut";
            }
            TextView text = Ui.text(activity, label, 16f, Ui.textPrimary(activity));
            row.addView(text, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.setContentDescription(label);
            row.setOnClickListener(v -> {
                dismissImmediately();
                launcher.launchShortcut(info);
            });
            card.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }
        body.addView(card);
        View spacer = new View(activity);
        body.addView(spacer, new LinearLayout.LayoutParams(1, Ui.dp(activity, 8)));
    }
}
