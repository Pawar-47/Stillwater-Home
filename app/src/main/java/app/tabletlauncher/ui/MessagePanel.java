package app.tabletlauncher.ui;

import android.app.Activity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Simple rounded message panel used for restore results and important confirmations. */
public final class MessagePanel extends PanelDialog {
    public MessagePanel(Activity activity, String title, String message, String buttonLabel) {
        super(activity, 420, 0.7f);
        int pad = Ui.dp(activity, 22);
        TextView titleView = Ui.semibold(activity, title, 20f, Ui.textPrimary(activity));
        titleView.setPadding(pad, Ui.dp(activity, 20), pad, Ui.dp(activity, 8));
        body.addView(titleView);
        TextView messageView = Ui.text(activity, message, 14.5f, Ui.textSecondary(activity));
        messageView.setLineSpacing(Ui.dp(activity, 2), 1f);
        messageView.setPadding(pad, 0, pad, Ui.dp(activity, 14));
        body.addView(messageView);
        LinearLayout row = new LinearLayout(activity);
        row.setPadding(0, 0, Ui.dp(activity, 14), Ui.dp(activity, 14));
        row.setGravity(android.view.Gravity.END);
        TextView done = PanelUi.pillButton(activity, buttonLabel == null ? "Done" : buttonLabel, true);
        done.setOnClickListener(v -> dismiss());
        row.addView(done);
        body.addView(row);
    }
}
