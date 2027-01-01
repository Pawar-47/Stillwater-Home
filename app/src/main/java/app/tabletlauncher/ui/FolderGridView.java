package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.DragEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

import app.tabletlauncher.apps.AppEntry;

/** Grid used inside a folder panel: tap to launch/remove, long-press drag to reorder. */
public final class FolderGridView extends ViewGroup {
    private final UiHost host;
    private final String folderId;
    private final List<String> children = new ArrayList<>();
    private final List<AppTileView> tiles = new ArrayList<>();
    private final Runnable onChanged;
    private final int columns = 4;
    private int cellWidth;
    private int cellHeight;
    private int iconSize;
    private final Paint highlightFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint highlightStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final int touchSlop;
    private int highlightIndex = -1;
    private boolean editMode;
    private float anchorX = Float.NaN;
    private float anchorY = Float.NaN;

    public FolderGridView(Context context, UiHost host, String folderId, List<String> keys,
                          boolean editMode, Runnable onChanged) {
        super(context);
        this.host = host;
        this.folderId = folderId;
        this.editMode = editMode;
        this.onChanged = onChanged;
        children.addAll(keys);
        setWillNotDraw(false);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        cellWidth = Ui.dp(context, 100);
        iconSize = Ui.dp(context, 58);
        cellHeight = iconSize + Ui.dp(context, 54);
        highlightFill.setColor(0x1F000000);
        highlightStroke.setStyle(Paint.Style.STROKE);
        highlightStroke.setStrokeWidth(Math.max(2f, Ui.density(context) * 2f));
        highlightStroke.setColor(Ui.accent(context));
        buildTiles();
        setOnDragListener((v, event) -> handleDrag(event));
    }

    private void buildTiles() {
        removeAllViews();
        tiles.clear();
        Context context = getContext();
        for (int i = 0; i < children.size(); i++) {
            final String key = children.get(i);
            final AppEntry app = host.app(key);
            if (app == null) {
                continue;
            }
            AppTileView tile = new AppTileView(context, false);
            tile.setIconSize(iconSize);
            tile.bindApp(app, host.icons().iconFor(app));
            tile.setEditMode(editMode);
            if (editMode) {
                tile.setEditDescription("Move " + app.label + " out of folder");
                tile.setOnClickListener(v -> {
                    host.moveAppOutOfFolder(folderId, key);
                    if (onChanged != null) {
                        onChanged.run();
                    }
                });
                tile.setOnLongClickListener(null);
                tile.setLongClickable(false);
            } else {
                tile.setOnClickListener(v -> host.launch(app));
                final DragSource source = DragSource.folderItem(folderId, key, app.label, i);
                tile.setOnLongClickListener(v -> {
                    host.startDrag(v, source);
                    return true;
                });
            }
            addView(tile);
            tiles.add(tile);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        Context context = getContext();
        int width = MeasureSpec.getSize(widthMeasureSpec);
        if (width <= 0) {
            width = Ui.dp(context, 420);
        }
        cellWidth = Math.max(Ui.dp(context, 64), width / columns);
        int measuredWidth = cellWidth * columns;
        iconSize = Math.min(Ui.dp(context, 64), Math.max(Ui.dp(context, 48), Math.round(cellWidth * 0.48f)));
        cellHeight = iconSize + Ui.dp(context, 54);
        int specWidth = MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY);
        int specHeight = MeasureSpec.makeMeasureSpec(cellHeight, MeasureSpec.EXACTLY);
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child instanceof AppTileView) {
                ((AppTileView) child).setIconSize(iconSize);
            }
            child.measure(specWidth, specHeight);
        }
        int rows = Math.max(1, (getChildCount() + columns - 1) / columns);
        setMeasuredDimension(measuredWidth, rows * cellHeight);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int index = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            int col = index % columns;
            int row = index / columns;
            int left = col * cellWidth;
            int top = row * cellHeight;
            child.layout(left, top, left + cellWidth, top + cellHeight);
            index++;
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (highlightIndex >= 0 && getChildCount() > 0) {
            int clamped = Ui.clamp(highlightIndex, 0, getChildCount() - 1);
            int col = clamped % columns;
            int row = clamped / columns;
            float inset = Ui.dp(getContext(), 4);
            rect.set(col * cellWidth + inset, row * cellHeight + inset,
                    (col + 1) * cellWidth - inset, (row + 1) * cellHeight - inset);
            float radius = Ui.dp(getContext(), 18);
            canvas.drawRoundRect(rect, radius, radius, highlightFill);
            canvas.drawRoundRect(rect, radius, radius, highlightStroke);
        }
    }

    private boolean handleDrag(DragEvent event) {
        Object local = event.getLocalState();
        if (!(local instanceof DragSource)) {
            return false;
        }
        DragSource source = (DragSource) local;
        switch (event.getAction()) {
            case DragEvent.ACTION_DRAG_STARTED:
                if (source.kind == DragSource.Kind.FOLDER_ITEM && folderId.equals(source.folderId)) {
                    highlightIndex = -1;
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
                updateHighlight(event.getX(), event.getY());
                return true;
            case DragEvent.ACTION_DRAG_EXITED:
                highlightIndex = -1;
                invalidate();
                return true;
            case DragEvent.ACTION_DROP:
                updateHighlight(event.getX(), event.getY());
                int target = highlightIndex;
                boolean accepted = false;
                if (getChildCount() > 0 && target >= 0) {
                    int clamped = Ui.clamp(target, 0, getChildCount() - 1);
                    if (clamped != source.originIndex) {
                        host.queueDrop(() -> {
                            host.reorderFolderChild(folderId, source.appKey, clamped);
                            if (onChanged != null) {
                                onChanged.run();
                            }
                        });
                    }
                    accepted = true;
                }
                highlightIndex = -1;
                invalidate();
                return accepted;
            case DragEvent.ACTION_DRAG_ENDED:
                highlightIndex = -1;
                invalidate();
                host.dragEnded(event.getResult());
                return true;
            default:
                return true;
        }
    }

    private void updateHighlight(float x, float y) {
        int col = Ui.clamp((int) (x / cellWidth), 0, columns - 1);
        int row = Math.max(0, (int) (y / cellHeight));
        int index = row * columns + col;
        if (index >= getChildCount()) {
            index = getChildCount() - 1;
        }
        if (index != highlightIndex) {
            highlightIndex = index;
            invalidate();
        }
    }
}
