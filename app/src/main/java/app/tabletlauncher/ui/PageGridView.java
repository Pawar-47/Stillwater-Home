package app.tabletlauncher.ui;

import android.content.ClipData;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.DragEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import java.util.ArrayList;
import java.util.List;

import app.tabletlauncher.apps.AppEntry;
import app.tabletlauncher.data.Prefs;
import app.tabletlauncher.model.HomeItem;

/** Recycled-per-page grid of apps and folders with drag-to-reorder, folder drops and page edges. */
public final class PageGridView extends android.view.ViewGroup {
    private UiHost host;
    private int pageIndex;
    private final List<HomeItem> items = new ArrayList<>();
    private final List<AppTileView> tiles = new ArrayList<>();
    private boolean built;

    private int columns = 6;
    private int rows = 3;
    private int capacity = 18;
    private int cellWidth;
    private int cellHeight;
    private int iconSize;
    private int gridTop;
    private int gridLeft;
    private int scrollOffset;
    private int maxScroll;
    private float touchDownX;
    private float touchDownY;
    private float touchLastY;
    private boolean touchMoved;
    private int touchSlop;

    private int highlightIndex = -1;
    private boolean highlightNode;
    private String highlightNodeId;
    private final Paint highlightFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint highlightStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF highlightRect = new RectF();
    private float anchorX = Float.NaN;
    private float anchorY = Float.NaN;
    private int edgeDirection;
    private long edgeStart;
    private boolean edgeTriggered;
    private final Handler longPressHandler = new Handler(Looper.getMainLooper());
    private boolean longPressFired;
    private final Runnable longPressRunnable = new Runnable() {
        @Override
        public void run() {
            if (host != null) {
                longPressFired = true;
                performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                host.openCustomizeMenu(pageIndex);
            }
        }
    };

    public PageGridView(Context context) {
        super(context);
        setWillNotDraw(false);
        setClipChildren(true);
        setClipToPadding(true);
        setOnDragListener((view, event) -> handleDrag(event));
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        float density = Ui.density(context);
        highlightFill.setColor(0x33FFFFFF);
        highlightStroke.setStyle(Paint.Style.STROKE);
        highlightStroke.setColor(0xCCFFFFFF);
        highlightStroke.setStrokeWidth(Math.max(2f, 2f * density));
    }

    public void setHost(UiHost host) {
        this.host = host;
    }

    public void setPage(int pageIndex, List<HomeItem> newItems) {
        this.pageIndex = pageIndex;
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        built = false;
        scrollOffset = 0;
        maxScroll = 0;
        removeAllViews();
        tiles.clear();
        requestLayout();
        invalidate();
    }

    public int pageIndex() {
        return pageIndex;
    }

    public List<HomeItem> items() {
        return items;
    }

    public boolean isBuilt() {
        return built;
    }

    /** Builds tiles for the visible/adjacent page only. */
    public void ensureBuilt() {
        if (built || host == null) {
            return;
        }
        built = true;
        removeAllViews();
        tiles.clear();
        Context context = getContext();
        boolean labelsVisible = new Prefs(context).showLabels();
        for (int i = 0; i < items.size(); i++) {
            HomeItem item = items.get(i);
            AppTileView tile = new AppTileView(context, true);
            tile.setLabelsVisible(labelsVisible);
            if (item.isApp()) {
                AppEntry app = host.app(item.key);
                if (app != null) {
                    tile.bindApp(app, host.icons().iconFor(app));
                    final AppEntry target = app;
                    tile.setOnClickListener(v -> host.launch(target));
                    final DragSource source = DragSource.homeItem(item.key, false, app.label, pageIndex, i);
                    tile.setOnLongClickListener(v -> beginDrag(v, source));
                } else {
                    Drawable fallback = context.getDrawable(android.R.drawable.sym_def_app_icon);
                    tile.setIconSize(iconSize);
                    tile.bindFolder("Unavailable", 0, fallback);
                    tile.setContentDescription("Unavailable app");
                    tile.setClickable(false);
                    tile.setLongClickable(false);
                    tile.setAlpha(0.65f);
                }
            } else {
                List<Drawable> previews = new ArrayList<>();
                int resolved = 0;
                for (String childKey : item.children) {
                    AppEntry child = host.app(childKey);
                    if (child != null) {
                        resolved++;
                        if (previews.size() < 9) {
                            previews.add(host.icons().iconFor(child));
                        }
                    }
                }
                int count = Math.max(item.children.size(), 0);
                Drawable folderIcon = new FolderIconDrawable(context, previews, count);
                tile.bindFolder(item.title, count, folderIcon);
                final String folderId = item.key;
                tile.setOnClickListener(v -> host.openFolder(folderId));
                final DragSource source = DragSource.homeItem(item.key, true, item.title, pageIndex, i);
                tile.setOnLongClickListener(v -> beginDrag(v, source));
            }
            tile.setIconSize(iconSize);
            if (!item.isApp() || host.app(item.key) == null) {
                tile.setIconSize(iconSize);
            }
            addView(tile);
            tiles.add(tile);
        }
    }

    private boolean beginDrag(View view, DragSource source) {
        if (host == null) {
            return false;
        }
        host.startDrag(view, source);
        return true;
    }

    /** Drops lazily built tiles for pages outside the current neighborhood. */
    public void release() {
        if (!built) {
            return;
        }
        built = false;
        removeAllViews();
        tiles.clear();
    }

    public int capacity() {
        return capacity;
    }

    public int columns() {
        return columns;
    }

    public int gridTop() {
        return gridTop;
    }

    public int cellHeight() {
        return cellHeight;
    }

    public int gridLeft() {
        return gridLeft;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        Context context = getContext();
        float density = Ui.density(context);
        float scaledDensity = context.getResources().getDisplayMetrics().scaledDensity;
        int widthDp = Math.round(width / density);
        columns = columnsForWidthDp(widthDp);
        cellWidth = Math.max(1, width / columns);
        boolean labelsVisible = new Prefs(context).showLabels();
        int baseIcon = Ui.dp(context, widthDp >= 840 ? 86f : widthDp >= 600 ? 76f : 62f);
        float iconScale = new Prefs(context).iconScale();
        int requestedIcon = Math.round(baseIcon * iconScale * (labelsVisible ? 1f : 1.12f));
        iconSize = Math.min(requestedIcon, Math.max(Ui.dp(context, 44), Math.round(cellWidth * 0.52f)));
        int lineHeight = Math.round(13f * scaledDensity * 1.2f);
        int labelArea = labelsVisible
                ? lineHeight * 2 + Ui.dp(context, 6) + Ui.dp(context, 10)
                : Ui.dp(context, 4);
        int normalCellHeight = iconSize + Ui.dp(context, 8) + labelArea;
        int rowsThatFit = Math.max(1, height / Math.max(1, normalCellHeight));
        boolean wideLandscape = width > height && widthDp >= 600;
        int designRows = wideLandscape ? 3 : 5;
        rows = Math.max(1, (items.size() + columns - 1) / columns);
        cellHeight = normalCellHeight;
        if (rows > rowsThatFit) {
            // A page with a widget header (or many apps) has less vertical room: shrink its cells and
            // icons just enough to fit every row instead of clipping or overlapping them.
            int fittedCell = Math.max(Ui.dp(context, 48), height / rows);
            int fittedIcon = fittedCell - labelArea - Ui.dp(context, 8);
            if (fittedIcon < iconSize) {
                iconSize = Math.max(Ui.dp(context, 28), fittedIcon);
            }
            cellHeight = Math.max(fittedCell, iconSize + Ui.dp(context, 8) + labelArea);
        }
        capacity = columns * Math.min(Math.max(1, rowsThatFit), designRows);
        int gridHeight = rows * cellHeight;
        gridTop = 0;
        gridLeft = 0;
        maxScroll = Math.max(0, gridHeight - height);
        if (scrollOffset > maxScroll) {
            scrollOffset = maxScroll;
        }
        if (maxScroll <= 0) {
            scrollOffset = 0;
        }

        int exactWidth = MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY);
        int exactHeight = MeasureSpec.makeMeasureSpec(cellHeight, MeasureSpec.EXACTLY);
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child instanceof AppTileView) {
                ((AppTileView) child).setIconSize(iconSize);
            }
            child.measure(exactWidth, exactHeight);
        }
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        layoutChildren();
    }

    private void layoutChildren() {
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            int col = i % columns;
            int row = i / columns;
            int left = gridLeft + col * cellWidth;
            int top = gridTop - scrollOffset + row * cellHeight;
            child.layout(left, top, left + cellWidth, top + cellHeight);
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (highlightIndex >= 0) {
            int col = highlightIndex % columns;
            int row = highlightIndex / columns;
            drawCellHighlight(canvas, col, row, highlightNode);
        }
    }

    private void drawCellHighlight(Canvas canvas, int col, int row, boolean node) {
        float inset = Ui.dp(getContext(), 4);
        highlightRect.set(gridLeft + col * cellWidth + inset,
                gridTop - scrollOffset + row * cellHeight + inset,
                gridLeft + (col + 1) * cellWidth - inset,
                gridTop - scrollOffset + (row + 1) * cellHeight - inset);
        float radius = Ui.dp(getContext(), 22);
        highlightFill.setAlpha(node ? 0x40 : 0x28);
        canvas.drawRoundRect(highlightRect, radius, radius, highlightFill);
        highlightStroke.setAlpha(node ? 0xFF : 0x99);
        canvas.drawRoundRect(highlightRect, radius, radius, highlightStroke);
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
                if (source.kind == DragSource.Kind.HOME_ITEM || source.kind == DragSource.Kind.DOCK_ITEM
                        || source.kind == DragSource.Kind.RECENTS_ITEM) {
                    clearDragState();
                    anchorX = Float.NaN;
                    anchorY = Float.NaN;
                    return true;
                }
                return false;
            case DragEvent.ACTION_DRAG_ENTERED:
                return true;
            case DragEvent.ACTION_DRAG_LOCATION:
                onDragLocation(source, event.getX(), event.getY());
                return true;
            case DragEvent.ACTION_DRAG_EXITED:
                clearHighlight();
                resetEdge();
                return true;
            case DragEvent.ACTION_DROP:
                return onDrop(source, event.getX(), event.getY());
            case DragEvent.ACTION_DRAG_ENDED:
                clearDragState();
                host.dragEnded(event.getResult());
                return true;
            default:
                return true;
        }
    }

    private void onDragLocation(DragSource source, float x, float y) {
        if (Float.isNaN(anchorX)) {
            anchorX = x;
            anchorY = y;
        } else if (Math.hypot(x - anchorX, y - anchorY) > touchSlop) {
            host.markDragMoved();
        }
        updateHighlight(source, x, y);
        updateEdgeHover(x);
    }

    private void updateEdgeHover(float x) {
        float width = getWidth();
        if (width <= 0) {
            return;
        }
        int direction = 0;
        if (x < width * 0.10f) {
            direction = -1;
        } else if (x > width * 0.90f) {
            direction = 1;
        }
        long now = SystemClock.uptimeMillis();
        if (direction == 0) {
            resetEdge();
            return;
        }
        if (edgeDirection != direction) {
            edgeDirection = direction;
            edgeStart = now;
            edgeTriggered = false;
        } else if (!edgeTriggered && now - edgeStart >= 500L) {
            edgeTriggered = true;
            clearHighlight();
            host.switchPageForDrag(direction);
        }
    }

    private void resetEdge() {
        edgeDirection = 0;
        edgeTriggered = false;
        edgeStart = 0L;
    }

    private void clearDragState() {
        clearHighlight();
        resetEdge();
        anchorX = Float.NaN;
        anchorY = Float.NaN;
    }

    private void clearHighlight() {
        if (highlightIndex >= 0 || highlightNodeId != null) {
            highlightIndex = -1;
            highlightNode = false;
            highlightNodeId = null;
            invalidate();
        }
    }

    private void updateHighlight(DragSource source, float x, float y) {
        if (cellWidth <= 0 || cellHeight <= 0) {
            return;
        }
        int col = Ui.clamp((int) (x / cellWidth), 0, columns - 1);
        int row = Ui.clamp((int) ((y - gridTop + scrollOffset) / cellHeight), 0, rows - 1);
        int raw = row * columns + col;
        int newIndex;
        boolean node = false;
        String nodeId = null;
        if (raw < items.size()) {
            HomeItem over = items.get(raw);
            if (source.kind == DragSource.Kind.HOME_ITEM && !over.key.equals(source.nodeId)) {
                node = true;
                nodeId = over.key;
                newIndex = raw;
            } else {
                float offset = x - col * cellWidth;
                newIndex = raw + (offset > cellWidth / 2f ? 1 : 0);
            }
        } else {
            newIndex = Math.min(items.size(), raw);
        }
        if (newIndex != highlightIndex || node != highlightNode
                || (nodeId == null ? highlightNodeId != null : !nodeId.equals(highlightNodeId))) {
            highlightIndex = newIndex;
            highlightNode = node;
            highlightNodeId = nodeId;
            invalidate();
        }
    }

    private boolean onDrop(DragSource source, float x, float y) {
        updateHighlight(source, x, y);
        boolean handled;
        if (highlightNode && highlightNodeId != null) {
            handled = host.handleDropOnNode(source, highlightNodeId);
        } else {
            int index = highlightIndex >= 0 ? Math.min(highlightIndex, items.size()) : items.size();
            handled = host.handleDropOnPage(source, pageIndex, index);
        }
        clearHighlight();
        resetEdge();
        return handled;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchDownX = event.getX();
                touchDownY = event.getY();
                touchLastY = touchDownY;
                touchMoved = false;
                longPressFired = false;
                longPressHandler.removeCallbacks(longPressRunnable);
                longPressHandler.postDelayed(longPressRunnable, ViewConfiguration.getLongPressTimeout());
                return true;
            case MotionEvent.ACTION_MOVE:
                float dy = event.getY() - touchDownY;
                float dx = event.getX() - touchDownX;
                if (!touchMoved && Math.hypot(dx, dy) > touchSlop) {
                    longPressHandler.removeCallbacks(longPressRunnable);
                    touchMoved = true;
                }
                if (touchMoved && maxScroll > 0 && Math.abs(dy) >= Math.abs(dx)) {
                    float delta = touchLastY - event.getY();
                    int target = Ui.clamp(Math.round(scrollOffset + delta), 0, maxScroll);
                    if (target != scrollOffset) {
                        scrollOffset = target;
                        layoutChildren();
                        invalidate();
                    }
                }
                touchLastY = event.getY();
                return true;
            case MotionEvent.ACTION_UP:
                longPressHandler.removeCallbacks(longPressRunnable);
                if (!longPressFired && !touchMoved) {
                    performClick();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                longPressHandler.removeCallbacks(longPressRunnable);
                return true;
            default:
                return true;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        longPressHandler.removeCallbacks(longPressRunnable);
        super.onDetachedFromWindow();
    }

    public static int columnsForWidthDp(int widthDp) {
        if (widthDp >= 840) {
            return 6;
        }
        if (widthDp >= 600) {
            return 5;
        }
        return 4;
    }

    public static int designRowsFor(int widthPx, int heightPx, Context context) {
        int widthDp = Math.round(widthPx / Ui.density(context));
        return (widthPx > heightPx && widthDp >= 600) ? 3 : 5;
    }
}
