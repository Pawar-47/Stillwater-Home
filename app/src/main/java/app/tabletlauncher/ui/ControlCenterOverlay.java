package app.tabletlauncher.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** iPadOS-style Control Center with working connectivity, torch, brightness and quick actions. */
public final class ControlCenterOverlay extends FrameLayout {
    public interface Listener {
        void onControlCenterClosed();

        void openSystemPanel(String panel);

        void openAppSwitcher();

        void openHomeSettings();

        void openWallpaperPicker();

        void openAddWidget();

        void openMusicApp();

        void showToast(String message);
    }

    private final Activity activity;
    private final Listener listener;
    private final LinearLayout panel;
    private final int accentColor;
    private final boolean dark;
    private final CameraManager cameraManager;
    private String torchCameraId;
    private boolean torchOn;
    private TileView flashlightTile;
    private TileView rotationTile;
    private boolean closing;

    public ControlCenterOverlay(Activity activity, Bitmap swatch, Listener listener) {
        super(activity);
        this.activity = activity;
        this.listener = listener;
        this.accentColor = Ui.accent(activity);
        this.dark = Ui.isDark(activity);
        setClickable(true);
        setFocusable(true);
        setOnClickListener(v -> close());
        addView(new FrostedBackdropView(activity, swatch), new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        cameraManager = (CameraManager) activity.getSystemService(Context.CAMERA_SERVICE);
        torchCameraId = findTorchCamera();

        float density = Ui.density(activity);
        int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
        int panelWidth = Math.min(screenWidth - Ui.dp(activity, 24), Ui.dp(activity, 430));

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true);
        panel.setPadding(Ui.dp(activity, 14), Ui.dp(activity, 12), Ui.dp(activity, 14), Ui.dp(activity, 14));
        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                panelWidth, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.CENTER_VERTICAL);
        addView(panel, panelParams);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(Ui.dp(activity, 6), 0, 0, Ui.dp(activity, 10));
        TextView title = Ui.semibold(activity, "Control Center", 20f, 0xFFFFFFFF);
        title.setShadowLayer(4f, 0, 1.5f, 0x99000000);
        header.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView done = Ui.medium(activity, "Done", 14.5f, 0xFFFFFFFF);
        done.setGravity(Gravity.CENTER);
        done.setMinHeight(Ui.dp(activity, 36));
        done.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 8), Ui.dp(activity, 16), Ui.dp(activity, 8));
        done.setBackground(glass(0x55202436, 18));
        done.setClickable(true);
        done.setFocusable(true);
        done.setOnClickListener(v -> close());
        header.addView(done);
        panel.addView(header, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Connectivity and torch toggles.
        LinearLayout toggleCard = card();
        LinearLayout toggleRow1 = new LinearLayout(activity);
        toggleRow1.setOrientation(LinearLayout.HORIZONTAL);
        TileView wifi = new TileView(activity, "wifi", "Wi-Fi", true, true);
        wifi.setOnClickListener(v -> {
            listener.openSystemPanel("wifi");
            close();
        });
        TileView bluetooth = new TileView(activity, "bluetooth", "Bluetooth", true, true);
        bluetooth.setOnClickListener(v -> {
            listener.openSystemPanel("bluetooth");
            close();
        });
        toggleRow1.addView(wifi, tileParams(activity));
        toggleRow1.addView(bluetooth, tileParams(activity));
        toggleCard.addView(toggleRow1);
        LinearLayout toggleRow2 = new LinearLayout(activity);
        toggleRow2.setOrientation(LinearLayout.HORIZONTAL);
        TileView airplane = new TileView(activity, "airplane", "Airplane mode", true, true);
        airplane.setOnClickListener(v -> {
            listener.openSystemPanel("airplane");
            close();
        });
        flashlightTile = new TileView(activity, "flash", "Flashlight", true, true);
        flashlightTile.setOnClickListener(v -> toggleTorch());
        toggleRow2.addView(airplane, tileParams(activity));
        toggleRow2.addView(flashlightTile, tileParams(activity));
        toggleCard.addView(toggleRow2);
        panel.addView(toggleCard, cardParams(activity));

        // Media card.
        LinearLayout media = card();
        media.setOrientation(LinearLayout.HORIZONTAL);
        media.setGravity(Gravity.CENTER_VERTICAL);
        media.setClickable(true);
        media.setFocusable(true);
        media.setContentDescription("Media, open music app");
        media.setOnClickListener(v -> {
            listener.openMusicApp();
            close();
        });
        TileView musicGlyph = new TileView(activity, "music", "Media", true, false);
        media.addView(musicGlyph, new LinearLayout.LayoutParams(Ui.dp(activity, 58), Ui.dp(activity, 58)));
        LinearLayout mediaTexts = new LinearLayout(activity);
        mediaTexts.setOrientation(LinearLayout.VERTICAL);
        mediaTexts.setPadding(Ui.dp(activity, 8), 0, 0, 0);
        mediaTexts.addView(Ui.medium(activity, "Media", 15.5f, 0xFFFFFFFF));
        mediaTexts.addView(Ui.text(activity, "Not playing · Tap to open music", 12f, 0xB3FFFFFF));
        media.addView(mediaTexts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TileView playGlyph = new TileView(activity, "play", "Play", true, false);
        media.addView(playGlyph, new LinearLayout.LayoutParams(Ui.dp(activity, 46), Ui.dp(activity, 46)));
        panel.addView(media, cardParams(activity));

        // Brightness card.
        LinearLayout brightness = card();
        brightness.setOrientation(LinearLayout.HORIZONTAL);
        brightness.setGravity(Gravity.CENTER_VERTICAL);
        TileView sunGlyph = new TileView(activity, "sun", "Brightness", true, false);
        brightness.addView(sunGlyph, new LinearLayout.LayoutParams(Ui.dp(activity, 42), Ui.dp(activity, 42)));
        SeekBar bar = new SeekBar(activity);
        bar.setMax(100);
        bar.setProgress(readBrightnessPercent());
        bar.setContentDescription("Brightness");
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accentColor));
        bar.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0x44FFFFFF));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    applyBrightness(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                0, Ui.dp(activity, 44), 1f);
        barParams.leftMargin = Ui.dp(activity, 6);
        brightness.addView(bar, barParams);
        panel.addView(brightness, cardParams(activity));

        // Quick actions row.
        LinearLayout quick = card();
        quick.setOrientation(LinearLayout.HORIZONTAL);
        TileView switcher = new TileView(activity, "apps", "App switcher", true, true);
        switcher.setOnClickListener(v -> {
            listener.openAppSwitcher();
            close();
        });
        rotationTile = new TileView(activity, "rotate", "Auto-rotate", true, true);
        rotationTile.setSelectedState(isAutoRotateEnabled());
        rotationTile.setOnClickListener(v -> toggleRotation());
        TileView wallpaper = new TileView(activity, "wallpaper", "Wallpaper", true, true);
        wallpaper.setOnClickListener(v -> {
            listener.openWallpaperPicker();
            close();
        });
        TileView widgets = new TileView(activity, "widgets", "Add Android widget", true, true);
        widgets.setOnClickListener(v -> {
            listener.openAddWidget();
            close();
        });
        TileView settings = new TileView(activity, "settings", "Home settings", true, true);
        settings.setOnClickListener(v -> {
            listener.openHomeSettings();
            close();
        });
        for (TileView tile : new TileView[]{switcher, rotationTile, wallpaper, widgets, settings}) {
            quick.addView(tile, tileParams(activity));
        }
        panel.addView(quick, cardParams(activity));

        setOnApplyWindowInsetsListener((v, insets) -> {
            int[] values = Ui.readInsets(insets);
            setPadding(values[0] + Ui.dp(activity, 8), values[1] + Ui.dp(activity, 8),
                    values[2] + Ui.dp(activity, 8), values[3] + Ui.dp(activity, 12));
            return insets;
        });
        requestApplyInsets();
        if (density <= 0) {
            // Density is only used to keep lint quiet about unused local on some toolchains.
            panel.setAlpha(1f);
        }
    }

    private LinearLayout.LayoutParams tileParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, Ui.dp(context, 76), 1f);
        params.setMargins(Ui.dp(context, 2), Ui.dp(context, 2), Ui.dp(context, 2), Ui.dp(context, 2));
        return params;
    }

    private LinearLayout.LayoutParams cardParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = Ui.dp(context, 10);
        return params;
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(Ui.dp(activity, 8), Ui.dp(activity, 8), Ui.dp(activity, 8), Ui.dp(activity, 8));
        card.setBackground(glass(dark ? 0x66202436 : 0x55FFFFFF, 26));
        return card;
    }

    private android.graphics.drawable.Drawable glass(int fill, float radiusDp) {
        return Ui.roundedStroke(fill, Ui.dp(activity, radiusDp), Math.max(1, Ui.dp(activity, 0.7f)), 0x33FFFFFF);
    }

    private String findTorchCamera() {
        if (cameraManager == null) {
            return null;
        }
        try {
            for (String id : cameraManager.getCameraIdList()) {
                CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(id);
                Boolean flash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (flash != null && flash) {
                    return id;
                }
            }
        } catch (Exception ignored) {
            // No accessible camera.
        }
        return null;
    }

    private void toggleTorch() {
        if (torchCameraId == null || cameraManager == null) {
            listener.showToast("Flashlight is unavailable on this tablet.");
            return;
        }
        try {
            torchOn = !torchOn;
            cameraManager.setTorchMode(torchCameraId, torchOn);
            if (flashlightTile != null) {
                flashlightTile.setSelectedState(torchOn);
            }
        } catch (Exception e) {
            torchOn = !torchOn;
            listener.showToast("Flashlight could not be changed.");
        }
    }

    private int readBrightnessPercent() {
        try {
            Window window = activity.getWindow();
            if (window != null) {
                float value = window.getAttributes().screenBrightness;
                if (value >= 0f) {
                    return Math.max(1, Math.min(100, Math.round(value * 100f)));
                }
            }
        } catch (Exception ignored) {
            // Fall through to the system setting.
        }
        try {
            int value = Settings.System.getInt(activity.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, 128);
            return Math.max(1, Math.min(100, Math.round(value * 100f / 255f)));
        } catch (Exception ignored) {
            return 60;
        }
    }

    private void applyBrightness(int percent) {
        int clamped = Math.max(1, Math.min(100, percent));
        try {
            Settings.System.putInt(activity.getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
            Settings.System.putInt(activity.getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS, Math.round(clamped * 255f / 100f));
        } catch (Exception ignored) {
            // Writing system settings needs WRITE_SETTINGS; the window brightness below still works.
        }
        try {
            Window window = activity.getWindow();
            if (window != null) {
                WindowManager.LayoutParams params = window.getAttributes();
                params.screenBrightness = Math.max(0.01f, clamped / 100f);
                window.setAttributes(params);
            }
        } catch (Exception ignored) {
            // Ignore window brightness failures.
        }
    }

    private boolean isAutoRotateEnabled() {
        try {
            return Settings.System.getInt(activity.getContentResolver(),
                    Settings.System.ACCELEROMETER_ROTATION, 0) == 1;
        } catch (Exception ignored) {
            return true;
        }
    }

    private void toggleRotation() {
        try {
            boolean enabled = isAutoRotateEnabled();
            Settings.System.putInt(activity.getContentResolver(),
                    Settings.System.ACCELEROMETER_ROTATION, enabled ? 0 : 1);
            if (rotationTile != null) {
                rotationTile.setSelectedState(!enabled);
            }
        } catch (Exception ignored) {
            listener.openSystemPanel("display");
            close();
        }
    }

    public void close() {
        if (closing) {
            return;
        }
        closing = true;
        Ui.animateOut(panel, () -> {
            if (listener != null) {
                listener.onControlCenterClosed();
            }
        });
    }

    public void dismissNow() {
        closing = true;
    }

    public boolean isClosing() {
        return closing;
    }

    /** Round control tile with original glyph artwork. */
    private final class TileView extends View {
        private final String glyph;
        private final String label;
        private final boolean circle;
        private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path path = new Path();
        private boolean selected;

        TileView(Context context, String glyph, String label, boolean circle, boolean interactive) {
            super(context);
            this.glyph = glyph;
            this.label = label;
            this.circle = circle;
            setContentDescription(label);
            if (interactive) {
                setClickable(true);
                setFocusable(true);
                setBackground(Ui.pressableTransparent(context, 24));
            } else {
                setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
            icon.setStyle(Paint.Style.STROKE);
            icon.setStrokeCap(Paint.Cap.ROUND);
            icon.setStrokeJoin(Paint.Join.ROUND);
            border.setStyle(Paint.Style.STROKE);
        }

        void setSelectedState(boolean value) {
            if (selected != value) {
                selected = value;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float size = Math.min(w, h);
            if (size <= 0) {
                return;
            }
            float pad = size * 0.07f;
            float left = (w - size) / 2f + pad;
            float top = (h - size) / 2f + pad;
            float right = (w + size) / 2f - pad;
            float bottom = (h + size) / 2f - pad;
            rect.set(left, top, right, bottom);
            float radius = circle ? (right - left) / 2f : (right - left) * 0.28f;
            bg.setColor(selected ? accentColor : 0x66202436);
            canvas.drawRoundRect(rect, radius, radius, bg);
            border.setStrokeWidth(Math.max(1f, size * 0.014f));
            border.setColor(0x33FFFFFF);
            rect.inset(border.getStrokeWidth() / 2f, border.getStrokeWidth() / 2f);
            canvas.drawRoundRect(rect, radius, radius, border);
            icon.setColor(0xFFFFFFFF);
            icon.setStrokeWidth(Math.max(2f, size * 0.055f));
            drawGlyph(canvas, w / 2f, h / 2f, size * 0.24f);
        }

        private void drawGlyph(Canvas canvas, float cx, float cy, float r) {
            switch (glyph) {
                case "wifi":
                    for (int i = 0; i < 3; i++) {
                        float radius = r * (0.45f + i * 0.34f);
                        RectF oval = new RectF(cx - radius, cy + r * 0.15f - radius,
                                cx + radius, cy + r * 0.15f + radius);
                        canvas.drawArc(oval, 215f, 110f, false, icon);
                    }
                    icon.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(cx, cy + r * 0.48f, r * 0.14f, icon);
                    icon.setStyle(Paint.Style.STROKE);
                    break;
                case "bluetooth":
                    canvas.drawLine(cx, cy - r, cx, cy + r, icon);
                    path.reset();
                    path.moveTo(cx, cy - r);
                    path.lineTo(cx + r * 0.62f, cy - r * 0.46f);
                    path.lineTo(cx - r * 0.58f, cy + r * 0.36f);
                    canvas.drawPath(path, icon);
                    path.reset();
                    path.moveTo(cx, cy + r);
                    path.lineTo(cx + r * 0.62f, cy + r * 0.46f);
                    path.lineTo(cx - r * 0.58f, cy - r * 0.36f);
                    canvas.drawPath(path, icon);
                    break;
                case "airplane":
                    path.reset();
                    path.moveTo(cx, cy - r);
                    path.lineTo(cx + r * 0.24f, cy - r * 0.18f);
                    path.lineTo(cx + r, cy + r * 0.26f);
                    path.lineTo(cx + r, cy + r * 0.48f);
                    path.lineTo(cx + r * 0.2f, cy + r * 0.22f);
                    path.lineTo(cx, cy + r);
                    path.lineTo(cx - r * 0.2f, cy + r * 0.22f);
                    path.lineTo(cx - r, cy + r * 0.48f);
                    path.lineTo(cx - r, cy + r * 0.26f);
                    path.lineTo(cx - r * 0.24f, cy - r * 0.18f);
                    path.close();
                    icon.setStyle(Paint.Style.FILL);
                    canvas.drawPath(path, icon);
                    icon.setStyle(Paint.Style.STROKE);
                    break;
                case "flash":
                    path.reset();
                    path.moveTo(cx + r * 0.2f, cy - r);
                    path.lineTo(cx - r * 0.48f, cy + r * 0.08f);
                    path.lineTo(cx + r * 0.02f, cy + r * 0.08f);
                    path.lineTo(cx - r * 0.18f, cy + r);
                    path.lineTo(cx + r * 0.52f, cy - r * 0.14f);
                    path.lineTo(cx + r * 0.04f, cy - r * 0.14f);
                    path.close();
                    icon.setStyle(Paint.Style.FILL);
                    canvas.drawPath(path, icon);
                    icon.setStyle(Paint.Style.STROKE);
                    break;
                case "apps":
                    for (int i = 0; i < 3; i++) {
                        float offset = (i - 1) * r * 0.26f;
                        RectF box = new RectF(cx - r * 0.72f + offset, cy - r * 0.72f + offset,
                                cx + r * 0.72f + offset, cy + r * 0.72f + offset);
                        canvas.drawRoundRect(box, r * 0.22f, r * 0.22f, icon);
                    }
                    break;
                case "rotate":
                    RectF oval = new RectF(cx - r, cy - r, cx + r, cy + r);
                    canvas.drawArc(oval, -160f, 120f, false, icon);
                    canvas.drawArc(oval, 20f, 120f, false, icon);
                    canvas.drawLine(cx, cy - r, cx - r * 0.34f, cy - r * 0.66f, icon);
                    canvas.drawLine(cx, cy - r, cx + r * 0.34f, cy - r * 0.66f, icon);
                    canvas.drawLine(cx, cy + r, cx - r * 0.34f, cy + r * 0.66f, icon);
                    canvas.drawLine(cx, cy + r, cx + r * 0.34f, cy + r * 0.66f, icon);
                    break;
                case "wallpaper":
                    canvas.drawRoundRect(new RectF(cx - r, cy - r * 0.78f, cx + r, cy + r * 0.82f),
                            r * 0.28f, r * 0.28f, icon);
                    icon.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(cx - r * 0.4f, cy - r * 0.3f, r * 0.17f, icon);
                    path.reset();
                    path.moveTo(cx - r * 0.72f, cy + r * 0.52f);
                    path.lineTo(cx - r * 0.16f, cy - r * 0.04f);
                    path.lineTo(cx + r * 0.16f, cy + r * 0.3f);
                    path.lineTo(cx + r * 0.42f, cy + r * 0.08f);
                    path.lineTo(cx + r * 0.78f, cy + r * 0.52f);
                    canvas.drawPath(path, icon);
                    icon.setStyle(Paint.Style.STROKE);
                    break;
                case "widgets":
                    canvas.drawRoundRect(new RectF(cx - r, cy - r, cx + r, cy + r), r * 0.3f, r * 0.3f, icon);
                    canvas.drawLine(cx - r * 0.48f, cy, cx + r * 0.48f, cy, icon);
                    canvas.drawLine(cx, cy - r * 0.48f, cx, cy + r * 0.48f, icon);
                    break;
                case "settings":
                    canvas.drawCircle(cx, cy, r * 0.48f, icon);
                    for (int i = 0; i < 8; i++) {
                        double angle = Math.PI * i / 4.0;
                        float x1 = (float) (cx + Math.cos(angle) * r * 0.78f);
                        float y1 = (float) (cy + Math.sin(angle) * r * 0.78f);
                        float x2 = (float) (cx + Math.cos(angle) * r);
                        float y2 = (float) (cy + Math.sin(angle) * r);
                        canvas.drawLine(x1, y1, x2, y2, icon);
                    }
                    break;
                case "sun":
                    icon.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(cx, cy, r * 0.42f, icon);
                    icon.setStyle(Paint.Style.STROKE);
                    for (int i = 0; i < 8; i++) {
                        double angle = Math.PI * i / 4.0;
                        canvas.drawLine((float) (cx + Math.cos(angle) * r * 0.64f),
                                (float) (cy + Math.sin(angle) * r * 0.64f),
                                (float) (cx + Math.cos(angle) * r * 0.9f),
                                (float) (cy + Math.sin(angle) * r * 0.9f), icon);
                    }
                    break;
                case "music":
                    canvas.drawLine(cx - r * 0.2f, cy + r * 0.55f, cx - r * 0.2f, cy - r * 0.6f, icon);
                    canvas.drawLine(cx + r * 0.5f, cy + r * 0.35f, cx + r * 0.5f, cy - r * 0.8f, icon);
                    canvas.drawLine(cx - r * 0.2f, cy - r * 0.6f, cx + r * 0.5f, cy - r * 0.8f, icon);
                    icon.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(cx - r * 0.42f, cy + r * 0.55f, r * 0.24f, icon);
                    canvas.drawCircle(cx + r * 0.28f, cy + r * 0.35f, r * 0.24f, icon);
                    icon.setStyle(Paint.Style.STROKE);
                    break;
                case "play":
                    path.reset();
                    path.moveTo(cx - r * 0.5f, cy - r * 0.72f);
                    path.lineTo(cx - r * 0.5f, cy + r * 0.72f);
                    path.lineTo(cx + r * 0.72f, cy);
                    path.close();
                    icon.setStyle(Paint.Style.FILL);
                    canvas.drawPath(path, icon);
                    icon.setStyle(Paint.Style.STROKE);
                    break;
                default:
                    canvas.drawCircle(cx, cy, r * 0.7f, icon);
                    break;
            }
        }
    }
}
