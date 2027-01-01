package app.tabletlauncher.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.TextView;

import app.tabletlauncher.data.Prefs;

/** Shared visual tokens and small view helpers for the original Stillwater design language. */
public final class Ui {
    public static final int ACCENT = 0xFF3B82F6;
    public static final String[] ACCENT_IDS = {
            "auto", "blue", "purple", "pink", "orange", "green", "teal", "gold"
    };

    private Ui() {
    }

    public static int mix(int color, int other, float amount) {
        float t = Math.max(0f, Math.min(1f, amount));
        int r = Math.round(Color.red(color) * (1f - t) + Color.red(other) * t);
        int g = Math.round(Color.green(color) * (1f - t) + Color.green(other) * t);
        int b = Math.round(Color.blue(color) * (1f - t) + Color.blue(other) * t);
        return Color.rgb(r, g, b);
    }

    public static int lighten(int color, float amount) {
        return mix(color, 0xFFFFFFFF, amount);
    }

    public static int darken(int color, float amount) {
        return mix(color, 0xFF000000, amount);
    }

    /** Raw accent hue for a chosen accent id (used for swatches and pickers). */
    public static int accentBase(String id) {
        if ("purple".equals(id)) {
            return 0xFF8B5CF6;
        }
        if ("pink".equals(id)) {
            return 0xFFEC4899;
        }
        if ("orange".equals(id)) {
            return 0xFFF97316;
        }
        if ("green".equals(id)) {
            return 0xFF22C55E;
        }
        if ("teal".equals(id)) {
            return 0xFF14B8A6;
        }
        if ("gold".equals(id)) {
            return 0xFFEAB308;
        }
        return 0xFF2F7BF6;
    }

    public static String accentLabel(String id) {
        if ("purple".equals(id)) {
            return "Purple";
        }
        if ("pink".equals(id)) {
            return "Pink";
        }
        if ("orange".equals(id)) {
            return "Orange";
        }
        if ("green".equals(id)) {
            return "Green";
        }
        if ("teal".equals(id)) {
            return "Teal";
        }
        if ("gold".equals(id)) {
            return "Gold";
        }
        if ("blue".equals(id)) {
            return "Blue";
        }
        return "Wallpaper";
    }

    /** Resolves the active accent, following the wallpaper when set to auto. */
    public static int accent(Context c) {
        Prefs prefs = new Prefs(c);
        String choice = prefs.accent();
        int base;
        if ("auto".equals(choice)) {
            base = WallpaperRenderer.accentFor(prefs.wallpaper());
        } else {
            base = accentBase(choice);
        }
        if (isDark(c)) {
            return lighten(base, 0.22f);
        }
        return darken(base, 0.08f);
    }

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static float density(Context context) {
        return context.getResources().getDisplayMetrics().density;
    }

    public static boolean isDark(Context context) {
        String theme = new Prefs(context).theme();
        if ("dark".equals(theme)) {
            return true;
        }
        if ("light".equals(theme)) {
            return false;
        }
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    public static int color(Context context, int light, int dark) {
        return isDark(context) ? dark : light;
    }

    public static int panelColor(Context c) {
        return color(c, 0xFFF7F7FA, 0xFF1F2026);
    }

    public static int cardColor(Context c) {
        return color(c, 0xFFFFFFFF, 0xFF2A2C34);
    }

    public static int cardBorder(Context c) {
        return color(c, 0x14000000, 0x24FFFFFF);
    }

    public static int textPrimary(Context c) {
        return color(c, 0xFF17181C, 0xFFF4F5F7);
    }

    public static int textSecondary(Context c) {
        return color(c, 0xFF6C6F7A, 0xFFA7AAB5);
    }

    public static int destructive(Context c) {
        return color(c, 0xFFD92B2B, 0xFFFF6259);
    }

    public static int divider(Context c) {
        return color(c, 0x14000000, 0x1FFFFFFF);
    }

    public static int fieldColor(Context c) {
        return color(c, 0x0F000000, 0x1AFFFFFF);
    }

    public static int scrimColor(Context c) {
        return color(c, 0x66000000, 0x99000000);
    }

    public static int dockTint(Context c) {
        return color(c, 0xB0F4F5F8, 0xB0212329);
    }

    public static int dockBorder(Context c) {
        return color(c, 0x99FFFFFF, 0x2BFFFFFF);
    }

    public static int rippleColor(Context c) {
        return color(c, 0x1F000000, 0x33FFFFFF);
    }

    public static GradientDrawable rounded(int fill, float radiusPx) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fill);
        drawable.setCornerRadius(radiusPx);
        return drawable;
    }

    public static GradientDrawable roundedStroke(int fill, float radiusPx, int strokeWidthPx, int strokeColor) {
        GradientDrawable drawable = rounded(fill, radiusPx);
        drawable.setStroke(strokeWidthPx, strokeColor);
        return drawable;
    }

    public static Drawable pressable(Context c, int fillColor, float radiusDp) {
        Drawable content = rounded(fillColor, dp(c, radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(rippleColor(c)), content,
                rounded(0xFFFFFFFF, dp(c, radiusDp)));
    }

    public static Drawable pressableTransparent(Context c, float radiusDp) {
        return new RippleDrawable(ColorStateList.valueOf(rippleColor(c)), null,
                rounded(0xFFFFFFFF, dp(c, radiusDp)));
    }

    public static TextView text(Context c, CharSequence value, float sizeSp, int color) {
        TextView view = new TextView(c);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        return view;
    }

    public static TextView medium(Context c, CharSequence value, float sizeSp, int color) {
        TextView view = text(c, value, sizeSp, color);
        view.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        return view;
    }

    public static TextView semibold(Context c, CharSequence value, float sizeSp, int color) {
        TextView view = text(c, value, sizeSp, color);
        view.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        return view;
    }

    public static ViewGroup.LayoutParams lp(int width, int height) {
        return new ViewGroup.LayoutParams(width, height);
    }

    public static ViewGroup.MarginLayoutParams margins(int width, int height, int left, int top, int right, int bottom) {
        ViewGroup.MarginLayoutParams params = new ViewGroup.MarginLayoutParams(width, height);
        params.setMargins(left, top, right, bottom);
        return params;
    }

    public static int animDuration(Context context, int millis) {
        try {
            float scale = Settings.Global.getFloat(context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
            if (scale <= 0f) {
                return 0;
            }
        } catch (Exception ignored) {
            // Default to animations enabled.
        }
        return millis;
    }

    public static void animateIn(View view, boolean fromScale) {
        Context context = view.getContext();
        int duration = animDuration(context, 180);
        view.animate().cancel();
        view.setAlpha(0f);
        if (fromScale) {
            view.setScaleX(0.96f);
            view.setScaleY(0.96f);
        }
        view.setTranslationY(Ui.dp(context, 10));
        view.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setDuration(duration).setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }

    public static void animateOut(View view, Runnable end) {
        int duration = animDuration(view.getContext(), 130);
        view.animate().cancel();
        view.animate().alpha(0f).scaleX(0.97f).scaleY(0.97f)
                .setDuration(duration).withEndAction(end).start();
    }

    /** Applies edge-to-edge and transparent system bars; guarded for API 30. */
    @SuppressWarnings("deprecation")
    public static void configureWindow(Activity activity) {
        Window window = activity.getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setStatusBarContrastEnforced(false);
            window.setNavigationBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(lp);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            if (window.getInsetsController() != null) {
                window.getInsetsController().setSystemBarsAppearance(0,
                        android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        } else {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    /** Returns {left, top, right, bottom, imeBottom} system insets. */
    @SuppressWarnings("deprecation")
    public static int[] readInsets(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.graphics.Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime());
            return new int[]{bars.left, bars.top, bars.right, bars.bottom, ime.bottom};
        }
        int left = insets.getSystemWindowInsetLeft();
        int top = insets.getSystemWindowInsetTop();
        int right = insets.getSystemWindowInsetRight();
        int bottom = insets.getSystemWindowInsetBottom();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && insets.getDisplayCutout() != null) {
            android.view.DisplayCutout cutout = insets.getDisplayCutout();
            left = Math.max(left, cutout.getSafeInsetLeft());
            top = Math.max(top, cutout.getSafeInsetTop());
            right = Math.max(right, cutout.getSafeInsetRight());
            bottom = Math.max(bottom, cutout.getSafeInsetBottom());
        }
        return new int[]{left, top, right, bottom, 0};
    }

    public static void setVisible(View view, boolean visible) {
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
