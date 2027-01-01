package app.tabletlauncher.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Choose one of the original scenic wallpapers or pick a device image. */
public final class WallpaperPanel extends PanelDialog {
    public interface Listener {
        void onPresetSelected(String wallpaperId);

        void onPickFromDevice();
    }

    private final Listener listener;
    private final Bitmap customBitmap;
    private String selected;
    private boolean closed;

    public WallpaperPanel(Activity activity, String currentStyle, Bitmap customBitmap, Listener listener) {
        super(activity, 600, 0.88f);
        setFillHeight(true);
        this.listener = listener;
        this.customBitmap = customBitmap;
        this.selected = WallpaperRenderer.isPreset(currentStyle) ? currentStyle : "custom";
        rebuild();
    }

    private void rebuild() {
        body.removeAllViews();
        LinearLayout header = PanelUi.header(activity, "Wallpaper", "Done", this::dismiss);
        body.addView(header);

        android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(Ui.dp(activity, 12), 0, Ui.dp(activity, 12), Ui.dp(activity, 4));
        int index = 0;
        for (int i = 0; i < WallpaperRenderer.PRESETS.length; i += 2) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < 2 && i + j < WallpaperRenderer.PRESETS.length; j++) {
                String id = WallpaperRenderer.PRESETS[i + j];
                View tile = makeTile(id, WallpaperRenderer.displayName(id), null, id.equals(selected));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(Ui.dp(activity, 6), Ui.dp(activity, 6), Ui.dp(activity, 6), Ui.dp(activity, 6));
                row.addView(tile, lp);
            }
            rows.addView(row);
        }
        if (customBitmap != null && !customBitmap.isRecycled()) {
            LinearLayout customRow = new LinearLayout(activity);
            View tile = makeTile("custom", "Your photo", customBitmap, "custom".equals(selected));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(activity, 6), Ui.dp(activity, 6), Ui.dp(activity, 6), Ui.dp(activity, 6));
            customRow.addView(tile, lp);
            View spacer = new View(activity);
            LinearLayout.LayoutParams spacerLp = new LinearLayout.LayoutParams(0, 1, 1f);
            spacerLp.setMargins(Ui.dp(activity, 6), 0, Ui.dp(activity, 6), 0);
            customRow.addView(spacer, spacerLp);
            rows.addView(customRow);
        }
        scroll.addView(rows, new android.widget.ScrollView.LayoutParams(
                android.widget.ScrollView.LayoutParams.MATCH_PARENT,
                android.widget.ScrollView.LayoutParams.WRAP_CONTENT));
        body.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        View device = PanelUi.row(activity, "Choose from device…",
                "Pick an image with Android's system picker", () -> {
                    closed = true;
                    dismissImmediately();
                    listener.onPickFromDevice();
                });
        LinearLayout.LayoutParams deviceParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        deviceParams.setMargins(Ui.dp(activity, 12), Ui.dp(activity, 4), Ui.dp(activity, 12), Ui.dp(activity, 14));
        body.addView(device, deviceParams);
        if (isShowing()) {
            refreshPanelLayout();
        }
    }

    private View makeTile(String id, String label, Bitmap bitmap, boolean isSelected) {
        LinearLayout tile = new LinearLayout(activity);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setBackground(Ui.pressableTransparent(activity, 18));
        tile.setPadding(Ui.dp(activity, 5), Ui.dp(activity, 5), Ui.dp(activity, 5), Ui.dp(activity, 7));
        tile.setContentDescription(label + (isSelected ? ", selected" : ""));
        tile.setClickable(true);
        tile.setFocusable(true);

        FrameLayout previewWrap = new FrameLayout(activity);
        previewWrap.setBackground(Ui.roundedStroke(0x00000000, Ui.dp(activity, 16),
                isSelected ? Ui.dp(activity, 2.5f) : Math.max(1, Ui.dp(activity, 0.8f)),
                isSelected ? Ui.accent(activity) : Ui.cardBorder(activity)));
        previewWrap.setPadding(Ui.dp(activity, 2), Ui.dp(activity, 2), Ui.dp(activity, 2), Ui.dp(activity, 2));
        WallpaperPreviewView preview = new WallpaperPreviewView(activity, id, bitmap);
        previewWrap.addView(preview, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, Ui.dp(activity, 104)));
        tile.addView(previewWrap, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView name = Ui.medium(activity, label, 13.5f,
                isSelected ? Ui.accent(activity) : Ui.textPrimary(activity));
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, Ui.dp(activity, 6), 0, 0);
        tile.addView(name);
        tile.setOnClickListener(v -> {
            if (WallpaperRenderer.isPreset(id)) {
                selected = id;
                listener.onPresetSelected(id);
                rebuild();
            }
        });
        return tile;
    }

    @Override
    public void dismiss() {
        closed = true;
        super.dismiss();
    }

    @Override
    public void dismissImmediately() {
        closed = true;
        super.dismissImmediately();
    }

    private static final class WallpaperPreviewView extends View {
        private final String styleId;
        private final Bitmap bitmap;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        private final Path clip = new Path();
        private final RectF rect = new RectF();
        private final android.graphics.Rect src = new android.graphics.Rect();
        private Bitmap thumbnail;
        private boolean requested;

        WallpaperPreviewView(Context context, String styleId, Bitmap bitmap) {
            super(context);
            this.styleId = styleId;
            this.bitmap = bitmap;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float radius = Ui.dp(getContext(), 13);
            rect.set(0, 0, w, h);
            clip.reset();
            clip.addRoundRect(rect, radius, radius, Path.Direction.CW);
            int save = canvas.save();
            canvas.clipPath(clip);
            Bitmap image = null;
            if ("custom".equals(styleId)) {
                image = bitmap;
            } else {
                image = thumbnail;
                if (image == null && !requested) {
                    requested = true;
                    final int targetW = Math.max(1, Math.round(w * 2f));
                    final int targetH = Math.max(1, Math.round(h * 2f));
                    WallpaperImages.requestThumbnail(getContext(), styleId, targetW, targetH, loaded -> {
                        thumbnail = loaded;
                        invalidate();
                    });
                }
            }
            if (image != null && !image.isRecycled()) {
                int bw = image.getWidth();
                int bh = image.getHeight();
                float targetAspect = w / h;
                float bmpAspect = bw / (float) bh;
                int cw;
                int ch;
                if (bmpAspect > targetAspect) {
                    ch = bh;
                    cw = Math.max(1, Math.round(bh * targetAspect));
                } else {
                    cw = bw;
                    ch = Math.max(1, Math.round(bw / targetAspect));
                }
                int left = (bw - cw) / 2;
                int top = (bh - ch) / 2;
                src.set(left, top, left + cw, top + ch);
                canvas.drawBitmap(image, src, rect, paint);
            } else {
                WallpaperRenderer.draw(canvas, w, h, styleId);
            }
            canvas.restoreToCount(save);
        }
    }
}
