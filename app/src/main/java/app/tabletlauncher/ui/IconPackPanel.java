package app.tabletlauncher.ui;

import android.app.Activity;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import app.tabletlauncher.icons.IconPackManager;

/** Select original themed icons, plain app icons, an installed icon pack, or reset. */
public final class IconPackPanel extends PanelDialog {
    public interface Listener {
        void onSelectIconMode(String iconMode);

        void onResetIcons();
    }

    public IconPackPanel(Activity activity, String currentMode, List<IconPackManager.PackInfo> packs,
                         Listener listener) {
        super(activity, 520, 0.86f);
        body.addView(PanelUi.header(activity, "App icons", "Done", this::dismiss));
        TextView intro = Ui.text(activity,
                "Stillwater's original icon theme covers supported system and popular apps. Unmapped apps keep their own adaptive icons.",
                13f, Ui.textSecondary(activity));
        intro.setPadding(Ui.dp(activity, 22), 0, Ui.dp(activity, 22), Ui.dp(activity, 8));
        body.addView(intro);

        LinearLayout general = PanelUi.card(activity);
        addOption(general, "Themed + original", "Original styled icons where available; app icons elsewhere",
                "auto".equals(currentMode), () -> {
                    dismissImmediately();
                    listener.onSelectIconMode("auto");
                });
        general.addView(PanelUi.divider(activity));
        addOption(general, "Original app icons", "Every app uses its own icon, including work profile badges",
                "original".equals(currentMode), () -> {
                    dismissImmediately();
                    listener.onSelectIconMode("original");
                });
        body.addView(general);

        body.addView(PanelUi.sectionLabel(activity, "Installed icon packs"));
        if (packs == null || packs.isEmpty()) {
            TextView none = Ui.text(activity,
                    "No icon packs found. Install an ADW-compatible icon pack from your app store, then reopen this panel.",
                    13.5f, Ui.textSecondary(activity));
            none.setPadding(Ui.dp(activity, 22), Ui.dp(activity, 4), Ui.dp(activity, 22), Ui.dp(activity, 10));
            body.addView(none);
        } else {
            LinearLayout packCard = PanelUi.card(activity);
            for (int i = 0; i < packs.size(); i++) {
                IconPackManager.PackInfo pack = packs.get(i);
                if (i > 0) {
                    packCard.addView(PanelUi.divider(activity));
                }
                addOption(packCard, pack.label, pack.packageName,
                        ("pack:" + pack.packageName).equals(currentMode), () -> {
                            dismissImmediately();
                            listener.onSelectIconMode("pack:" + pack.packageName);
                        });
            }
            body.addView(packCard);
        }
        TextView reset = PanelUi.textButton(activity, "Reset to default icons", false, () -> {
            dismissImmediately();
            listener.onResetIcons();
        });
        LinearLayout.LayoutParams resetParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        resetParams.setMargins(Ui.dp(activity, 12), Ui.dp(activity, 4), Ui.dp(activity, 12), Ui.dp(activity, 12));
        body.addView(reset, resetParams);
    }

    private void addOption(LinearLayout parent, String title, String subtitle, boolean selected, Runnable onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Ui.dp(activity, 58));
        row.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 10), Ui.dp(activity, 16), Ui.dp(activity, 10));
        row.setBackground(Ui.pressableTransparent(activity, 0));
        row.setClickable(true);
        row.setFocusable(true);
        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = Ui.medium(activity, title, 16f,
                selected ? Ui.accent(activity) : Ui.textPrimary(activity));
        texts.addView(titleView);
        TextView sub = Ui.text(activity, subtitle, 12.5f, Ui.textSecondary(activity));
        sub.setMaxLines(2);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subParams.topMargin = Ui.dp(activity, 2);
        texts.addView(sub, subParams);
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        if (selected) {
            TextView check = Ui.semibold(activity, "✓", 19f, Ui.accent(activity));
            check.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams checkParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            checkParams.leftMargin = Ui.dp(activity, 10);
            row.addView(check, checkParams);
        }
        row.setContentDescription(title + ", " + subtitle + (selected ? ", selected" : ""));
        row.setOnClickListener(v -> onClick.run());
        parent.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }
}
