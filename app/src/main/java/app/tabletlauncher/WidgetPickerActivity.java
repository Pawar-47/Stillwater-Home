package app.tabletlauncher;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.tabletlauncher.ui.PanelUi;
import app.tabletlauncher.ui.Ui;

/** Separate, on-demand widget picker. Binding is completed with Android's user-approved flow. */
public final class WidgetPickerActivity extends Activity {
    public static final String EXTRA_PAGE = "app.tabletlauncher.extra.PAGE";
    public static final String EXTRA_PROVIDER = "app.tabletlauncher.extra.PROVIDER";
    private static final int REQUEST_BIND = 3101;
    private static final int REQUEST_CONFIGURE = 3102;
    private AppWidgetManager widgetManager;
    private int allocatedId = -1;
    private boolean resultSet;
    private boolean bindingInProgress;
    private AppWidgetProviderInfo bindingInfo;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN
                | WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(Ui.isDark(this) ? 0.35f : 0.25f);
        widgetManager = AppWidgetManager.getInstance(this);
        allocatedId = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1);
        int page = getIntent().getIntExtra(EXTRA_PAGE, 0) + 1;

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0x88000000);
        root.setOnClickListener(v -> finish());
        root.setClickable(true);

        float density = Ui.density(this);
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        int cardWidth = Math.min(screenWidth - Ui.dp(this, 28), Ui.dp(this, 520));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.roundedStroke(Ui.panelColor(this), Ui.dp(this, 28),
                Math.max(1, Math.round(density * 0.8f)), Ui.cardBorder(this)));
        card.setElevation(Ui.dp(this, 18));
        card.setClipToOutline(true);
        card.setClickable(true);
        card.setOnClickListener(v -> {
            // Consume taps so the card does not dismiss itself.
        });

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(Ui.dp(this, 22), Ui.dp(this, 20), Ui.dp(this, 16), Ui.dp(this, 12));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(Ui.semibold(this, "Add widget", 22f, Ui.textPrimary(this)));
        TextView sub = Ui.text(this, "Choose a widget for page " + page, 13f, Ui.textSecondary(this));
        titles.addView(sub);
        header.addView(titles, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView cancel = PanelUi.pillButton(this, "Cancel", false);
        cancel.setOnClickListener(v -> finish());
        header.addView(cancel);
        card.addView(header);
        card.addView(PanelUi.divider(this));

        List<AppWidgetProviderInfo> providers = loadProviders();
        if (providers.isEmpty()) {
            card.addView(PanelUi.emptyState(this, "No widgets available",
                    "No installed app offers an Android home-screen widget."));
        } else {
            ScrollView scroll = new ScrollView(this);
            scroll.setVerticalScrollBarEnabled(false);
            LinearLayout list = new LinearLayout(this);
            list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 10));
            for (AppWidgetProviderInfo info : providers) {
                list.addView(makeRow(info));
            }
            scroll.addView(list, new ScrollView.LayoutParams(
                    ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
            int maxHeight = Math.min(Math.round(screenHeight * 0.58f), providers.size() * Ui.dp(this, 62) + Ui.dp(this, 16));
            card.addView(scroll, new LinearLayout.LayoutParams(cardWidth, maxHeight));
        }

        FrameLayout.LayoutParams cardParams = new FrameLayout.LayoutParams(cardWidth,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(card, cardParams);
        setContentView(root);
        Ui.animateIn(card, true);
    }

    private List<AppWidgetProviderInfo> loadProviders() {
        List<AppWidgetProviderInfo> result = new ArrayList<>();
        try {
            List<AppWidgetProviderInfo> installed = widgetManager.getInstalledProviders();
            if (installed != null) {
                for (AppWidgetProviderInfo info : installed) {
                    if (info == null || info.provider == null) {
                        continue;
                    }
                    if (info.widgetCategory != 0
                            && (info.widgetCategory & 1) == 0) { // WIDGET_CATEGORY_HOME = 1
                        continue;
                    }
                    result.add(info);
                }
            }
        } catch (Exception ignored) {
            // Empty list below.
        }
        final Collator collator = Collator.getInstance();
        Collections.sort(result, (a, b) -> collator.compare(labelOf(a), labelOf(b)));
        return result;
    }

    private String labelOf(AppWidgetProviderInfo info) {
        try {
            CharSequence label = info.loadLabel(getPackageManager());
            if (label != null && label.length() > 0) {
                return label.toString();
            }
        } catch (Exception ignored) {
            // Fall through.
        }
        return info.provider.getPackageName();
    }

    private View makeRow(AppWidgetProviderInfo info) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Ui.dp(this, 62));
        row.setPadding(Ui.dp(this, 18), Ui.dp(this, 10), Ui.dp(this, 18), Ui.dp(this, 10));
        row.setBackground(Ui.pressableTransparent(this, 0));
        row.setClickable(true);
        row.setFocusable(true);
        ImageView icon = new ImageView(this);
        Drawable drawable = null;
        try {
            drawable = info.loadIcon(this, getResources().getDisplayMetrics().densityDpi);
        } catch (Exception ignored) {
            // Use default icon.
        }
        if (drawable == null) {
            drawable = getDrawable(android.R.drawable.sym_def_app_icon);
        }
        icon.setImageDrawable(drawable);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(Ui.dp(this, 38), Ui.dp(this, 38));
        iconParams.rightMargin = Ui.dp(this, 14);
        row.addView(icon, iconParams);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        String label = labelOf(info);
        texts.addView(Ui.text(this, label, 16.5f, Ui.textPrimary(this)));
        texts.addView(Ui.text(this, info.provider.getPackageName(), 12f, Ui.textSecondary(this)));
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.setContentDescription(label);
        row.setOnClickListener(v -> beginBind(info));
        return row;
    }

    private void beginBind(AppWidgetProviderInfo info) {
        if (bindingInProgress) {
            return;
        }
        if (allocatedId < 0) {
            finish();
            return;
        }
        bindingInProgress = true;
        bindingInfo = info;
        boolean allowed = false;
        try {
            allowed = widgetManager.bindAppWidgetIdIfAllowed(allocatedId, info.provider);
        } catch (Exception ignored) {
            // Fall back to the system bind approval dialog.
        }
        if (allowed) {
            configureOrFinish(allocatedId, info);
        } else {
            Intent bind = new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND);
            bind.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, allocatedId);
            bind.putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider);
            try {
                startActivityForResult(bind, REQUEST_BIND);
            } catch (Exception e) {
                bindingInProgress = false;
                finish();
            }
        }
    }

    private void configureOrFinish(int id, AppWidgetProviderInfo info) {
        if (info.configure != null) {
            Intent configure = new Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE);
            configure.setComponent(info.configure);
            configure.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            try {
                startActivityForResult(configure, REQUEST_CONFIGURE);
            } catch (Exception e) {
                finishWithResult(id, info);
            }
        } else {
            finishWithResult(id, info);
        }
    }

    private void finishWithResult(int id, AppWidgetProviderInfo info) {
        resultSet = true;
        Intent out = new Intent();
        out.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        out.putExtra(EXTRA_PROVIDER, info.provider.flattenToString());
        setResult(RESULT_OK, out);
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_BIND) {
            if (resultCode == RESULT_OK) {
                int id = data == null ? allocatedId
                        : data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, allocatedId);
                AppWidgetProviderInfo info = widgetManager.getAppWidgetInfo(id);
                if (info == null) {
                    info = bindingInfo;
                }
                if (info != null) {
                    configureOrFinish(id, info);
                    return;
                }
            }
            bindingInProgress = false;
            finish();
        } else if (requestCode == REQUEST_CONFIGURE) {
            if (resultCode == RESULT_OK) {
                AppWidgetProviderInfo info = bindingInfo;
                if (info == null) {
                    info = widgetManager.getAppWidgetInfo(allocatedId);
                }
                if (info != null) {
                    finishWithResult(allocatedId, info);
                    return;
                }
            }
            finish();
        }
    }

    @Override
    public void finish() {
        if (!resultSet && allocatedId >= 0) {
            resultSet = true;
            Intent out = new Intent();
            out.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, allocatedId);
            setResult(RESULT_CANCELED, out);
        }
        super.finish();
    }
}
