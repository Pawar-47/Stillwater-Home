package app.tabletlauncher.ui;

import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

import app.tabletlauncher.apps.AppEntry;

/** Floating translucent dock: favorites, optional local recents, separators and App Library. */
public final class DockView extends LinearLayout {
    private final DockBackgroundDrawable background = new DockBackgroundDrawable();
    private final Paint gapPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF gapRect = new RectF();
    private UiHost host;
    private final List<String> favorites = new ArrayList<>();
    private final List<View> favoriteViews = new ArrayList<>();
    private int dropIndex = -1;
    private float anchorX = Float.NaN;
    private float anchorY = Float.NaN;
    private int touchSlop;
    private int iconSize;
    private int slotWidth;
    private int librarySize;
    private int paddingH;
    private int paddingV;
    private float radiusPx;
    private int availableWidth;

    public DockView(Context context) {
        super(context);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setWillNotDraw(false);
        setClipChildren(false);
        setClipToPadding(false);
        paddingH = Ui.dp(context, 18);
        paddingV = Ui.dp(context, 14);
        setPadding(paddingH, paddingV, paddingH, paddingV);
        background.setAppearance(Ui.dockTint(context), Ui.dockBorder(context),
                Ui.dp(context, 38), Math.max(1f, Ui.density(context)));
        setBackground(background);
        setElevation(Ui.dp(context, 8));
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
            }
        });
        gapPaint.setColor(0xE6FFFFFF);
        touchSlop = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
        setOnDragListener((view, event) -> handleDrag(event));
    }

    public void setUiHost(UiHost host) {
        this.host = host;
    }

    public void applyWallpaperSwatch(Bitmap swatch) {
        background.setSwatch(swatch);
    }

    public void applyTheme() {
        Context context = getContext();
        background.setAppearance(Ui.dockTint(context), Ui.dockBorder(context), radiusPx,
                Math.max(1f, Ui.density(context)));
        invalidate();
    }

    public float scaleValue() {
        return iconSize <= 0 ? 1f : Math.max(0.8f, Math.min(1.2f, iconSize / (float) Ui.dp(getContext(), 64)));
    }

    public void setData(List<String> favoriteKeys, List<String> recentKeys, float scale, int maxWidthPx) {
        favorites.clear();
        favorites.addAll(favoriteKeys);
        availableWidth = Math.max(Ui.dp(getContext(), 200), maxWidthPx);
        Context context = getContext();
        int count = Math.max(1, favorites.size());
        float clampedScale = Math.max(0.8f, Math.min(1.2f, scale));
        int baseIcon = Math.round(Ui.dp(context, 64) * clampedScale);
        int dividerSpace = Ui.dp(context, 19);
        int library = Math.round(baseIcon * 0.92f);
        int fixed = paddingH * 2 + dividerSpace + library + Ui.dp(context, 8);
        int recentCount = recentKeys == null ? 0 : Math.min(2, recentKeys.size());
        if (recentCount > 0) {
            fixed += dividerSpace + recentCount * Ui.dp(context, 58);
        }
        int maxSlot = baseIcon + Ui.dp(context, 26);
        int slot = Math.max(Ui.dp(context, 40), (availableWidth - fixed) / count);
        slot = Math.min(slot, maxSlot);
        iconSize = Math.min(baseIcon, Math.max(Ui.dp(context, 38), slot - Ui.dp(context, 12)));
        slotWidth = slot;
        librarySize = Math.max(Ui.dp(context, 44), Math.min(library, slot + Ui.dp(context, 4)));
        radiusPx = (iconSize + paddingV * 2) * 0.44f;
        setPadding(paddingH, paddingV, paddingH, paddingV);
        background.setAppearance(Ui.dockTint(context), Ui.dockBorder(context), radiusPx,
                Math.max(1f, Ui.density(context)));
        rebuild(recentKeys, recentCount);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
            }
        });
        invalidateOutline();
    }

    private void rebuild(List<String> recentKeys, int recentCount) {
        removeAllViews();
        favoriteViews.clear();
        if (host == null) {
            return;
        }
        Context context = getContext();
        for (int i = 0; i < favorites.size(); i++) {
            final String key = favorites.get(i);
            AppEntry app = host.app(key);
            if (app == null) {
                continue;
            }
            View item = makeDockIcon(app, DragSource.dockItem(key, app.label, i), true);
            addView(item, new LayoutParams(slotWidth, iconSize + Ui.dp(context, 8)));
            favoriteViews.add(item);
        }
        boolean hasRecents = recentCount > 0 && recentKeys != null;
        if (!favorites.isEmpty() || hasRecents) {
            addSeparator();
        }
        if (hasRecents) {
            int shown = 0;
            for (int i = 0; i < recentKeys.size() && shown < 2; i++) {
                String key = recentKeys.get(i);
                if (favorites.contains(key)) {
                    continue;
                }
                AppEntry app = host.app(key);
                if (app == null) {
                    continue;
                }
                int recentSlot = Math.max(Ui.dp(context, 44), iconSize + Ui.dp(context, 4));
                View item = makeDockIcon(app, DragSource.recentItem(key, app.label, shown), false);
                addView(item, new LayoutParams(recentSlot, iconSize + Ui.dp(context, 8)));
                shown++;
            }
            if (shown > 0) {
                addSeparator();
            }
        }
        LibraryButtonView libraryButton = new LibraryButtonView(context);
        libraryButton.setContentDescription("Open app library");
        libraryButton.setOnClickListener(v -> {
            if (host != null) {
                host.openLibrary();
            }
        });
        libraryButton.setOnLongClickListener(v -> {
            if (host != null) {
                host.openSettings();
                v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            }
            return true;
        });
        addView(libraryButton, new LayoutParams(librarySize, librarySize));
    }

    private View makeDockIcon(AppEntry app, DragSource source, boolean favorite) {
        Context context = getContext();
        ImageView icon = new ImageView(context);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImageDrawable(host.icons().iconFor(app));
        icon.setPadding(Ui.dp(context, 3), Ui.dp(context, 3), Ui.dp(context, 3), Ui.dp(context, 3));
        icon.setBackground(Ui.pressableTransparent(context, 18));
        icon.setContentDescription(app.label + (app.workProfile ? ", work profile" : ""));
        icon.setFocusable(true);
        icon.setClickable(true);
        icon.setLongClickable(true);
        icon.setOnClickListener(v -> host.launch(app));
        icon.setOnLongClickListener(v -> {
            host.startDrag(v, source);
            return true;
        });
        return icon;
    }

    private void addSeparator() {
        Context context = getContext();
        View separator = new View(context);
        separator.setBackground(Ui.rounded(0x66FFFFFF, Ui.dp(context, 1)));
        LayoutParams params = new LayoutParams(Math.max(1, Ui.dp(context, 1)), Math.max(Ui.dp(context, 28), iconSize - Ui.dp(context, 10)));
        params.setMargins(Ui.dp(context, 9), 0, Ui.dp(context, 9), 0);
        addView(separator, params);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(MeasureSpec.makeMeasureSpec(availableWidth > 0 ? availableWidth : MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.AT_MOST), heightMeasureSpec);
    }

    private boolean handleDrag(DragEvent event) {
        if (host == null) {
            return false;
        }
        Object local = event.getLocalState();
        if (!(local instanceof DragSource)) {
            return false;
        }
        DragSource source = (DragSource) local;
        switch (event.getAction()) {
            case DragEvent.ACTION_DRAG_STARTED:
                if ((source.kind == DragSource.Kind.HOME_ITEM && !source.folder)
                        || source.kind == DragSource.Kind.DOCK_ITEM
                        || source.kind == DragSource.Kind.RECENTS_ITEM) {
                    dropIndex = -1;
                    anchorX = Float.NaN;
                    anchorY = Float.NaN;
                    return true;
                }
                return false;
            case DragEvent.ACTION_DRAG_LOCATION:
                if (Float.isNaN(anchorX)) {
                    anchorX = event.getX();
                    anchorY = event.getY();
                } else if (Math.hypot(event.getX() - anchorX, event.getY() - anchorY) > touchSlop) {
                    host.markDragMoved();
                }
                updateDropIndex(event.getX());
                return true;
            case DragEvent.ACTION_DRAG_EXITED:
                dropIndex = -1;
                invalidate();
                return true;
            case DragEvent.ACTION_DROP:
                int index = dropIndex >= 0 ? dropIndex : favorites.size();
                boolean result = host.handleDropOnDock(source, index);
                dropIndex = -1;
                invalidate();
                return result;
            case DragEvent.ACTION_DRAG_ENDED:
                dropIndex = -1;
                invalidate();
                host.dragEnded(event.getResult());
                return true;
            default:
                return true;
        }
    }

    private void updateDropIndex(float x) {
        int index = 0;
        for (View child : favoriteViews) {
            float center = child.getLeft() + child.getWidth() / 2f;
            if (x > center) {
                index++;
            }
        }
        index = Ui.clamp(index, 0, favorites.size());
        if (index != dropIndex) {
            dropIndex = index;
            invalidate();
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (dropIndex < 0) {
            return;
        }
        float x;
        float top = paddingV + Ui.dp(getContext(), 2);
        float bottom = getHeight() - paddingV - Ui.dp(getContext(), 2);
        if (favoriteViews.isEmpty()) {
            x = paddingH;
        } else if (dropIndex == 0) {
            x = favoriteViews.get(0).getLeft() - Ui.dp(getContext(), 2);
        } else if (dropIndex >= favoriteViews.size()) {
            View last = favoriteViews.get(favoriteViews.size() - 1);
            x = last.getRight() + Ui.dp(getContext(), 2);
        } else {
            View before = favoriteViews.get(dropIndex - 1);
            View after = favoriteViews.get(dropIndex);
            x = (before.getRight() + after.getLeft()) / 2f;
        }
        float half = Ui.dp(getContext(), 1.8f);
        gapRect.set(x - half, top, x + half, bottom);
        canvas.drawRoundRect(gapRect, half, half, gapPaint);
    }

    /** 3 x 3 dot App Library glyph in a glass square, separated from favorites by a divider. */
    private static final class LibraryButtonView extends View {
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.drawable.Drawable ripple;

        LibraryButtonView(Context context) {
            super(context);
            setClickable(true);
            setFocusable(true);
            setLongClickable(true);
            ripple = Ui.pressableTransparent(context, 16);
            setBackground(ripple);
            dotPaint.setColor(Ui.isDark(context) ? 0xFFF4F5F7 : 0xFF263247);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float inset = w * 0.04f;
            float radius = w * 0.26f;
            bgPaint.setColor(Ui.isDark(getContext()) ? 0x40FFFFFF : 0x99FFFFFF);
            canvas.drawRoundRect(new RectF(inset, inset, w - inset, h - inset), radius, radius, bgPaint);
            float dot = w * 0.055f;
            float spacing = w * 0.21f;
            float centerX = w / 2f;
            float centerY = h / 2f;
            for (int row = -1; row <= 1; row++) {
                for (int col = -1; col <= 1; col++) {
                    canvas.drawCircle(centerX + col * spacing, centerY + row * spacing, dot, dotPaint);
                }
            }
        }
    }
}
