package app.tabletlauncher.ui;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;

/** Rounded floating panel dialog matching the home screen's frosted visual language. */
public class PanelDialog extends Dialog {
    protected final Activity activity;
    protected final LinearLayout body;
    private final int maxWidthDp;
    private final float maxHeightFraction;
    private boolean closing;
    private boolean bypassDismiss;
    private boolean fillHeight;

    public PanelDialog(Activity activity, int maxWidthDp, float maxHeightFraction) {
        super(activity);
        this.activity = activity;
        this.maxWidthDp = maxWidthDp;
        this.maxHeightFraction = maxHeightFraction;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        setCancelable(true);
        body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setBackground(Ui.roundedStroke(Ui.panelColor(activity), Ui.dp(activity, 28),
                Math.max(1, Ui.dp(activity, 0.8f)), Ui.cardBorder(activity)));
        body.setClipToOutline(true);
        body.setElevation(Ui.dp(activity, 18));
        setContentView(body);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND
                    | WindowManager.LayoutParams.FLAG_FULLSCREEN);
            window.setDimAmount(Ui.isDark(activity) ? 0.52f : 0.32f);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    protected LinearLayout body() {
        return body;
    }

    /** Re-applies theme colors after the user switches light/dark appearance. */
    public void refreshPanelAppearance() {
        body.setBackground(Ui.roundedStroke(Ui.panelColor(activity), Ui.dp(activity, 28),
                Math.max(1, Ui.dp(activity, 0.8f)), Ui.cardBorder(activity)));
        Window window = getWindow();
        if (window != null) {
            window.setDimAmount(Ui.isDark(activity) ? 0.52f : 0.32f);
        }
    }

    protected void setFillHeight(boolean fill) {
        fillHeight = fill;
    }

    @Override
    public void show() {
        super.show();
        Window window = getWindow();
        if (window == null) {
            return;
        }
        applyWindowSize(window, true);
        Ui.animateIn(body, true);
    }

    private void applyWindowSize(Window window, boolean initial) {
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int margin = Ui.dp(activity, 14);
        int width = Math.min(metrics.widthPixels - margin * 2, Ui.dp(activity, maxWidthDp));
        int maxHeight = Math.round(metrics.heightPixels * maxHeightFraction);
        int widthSpec = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY);
        int heightSpec = fillHeight
                ? View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.EXACTLY)
                : View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.AT_MOST);
        body.measure(widthSpec, heightSpec);
        int height = fillHeight ? maxHeight
                : Math.max(Ui.dp(activity, 72), Math.min(maxHeight, body.getMeasuredHeight()));
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = width;
        params.height = height;
        params.gravity = Gravity.CENTER;
        params.dimAmount = Ui.isDark(activity) ? 0.52f : 0.32f;
        window.setAttributes(params);
    }

    public void refreshPanelLayout() {
        Window window = getWindow();
        if (window == null || closing) {
            return;
        }
        applyWindowSize(window, false);
    }

    @Override
    public void dismiss() {
        if (closing) {
            return;
        }
        if (bypassDismiss || !isShowing() || Ui.animDuration(activity, 1) <= 0) {
            super.dismiss();
            return;
        }
        closing = true;
        Ui.animateOut(body, () -> {
            closing = false;
            try {
                if (isShowing()) {
                    PanelDialog.super.dismiss();
                }
            } catch (Exception ignored) {
                // Activity may already be finishing.
            }
        });
    }

    /** Closes without animation, e.g. when the owning activity is going away. */
    public void dismissImmediately() {
        bypassDismiss = true;
        closing = false;
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (Exception ignored) {
            // Already dismissed.
        }
        bypassDismiss = false;
    }
}
