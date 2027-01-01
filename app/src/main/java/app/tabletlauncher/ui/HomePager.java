package app.tabletlauncher.ui;

import android.content.Context;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.Scroller;

import java.util.ArrayList;
import java.util.List;

import app.tabletlauncher.model.HomeItem;

/** Lightweight horizontal pager: optional dashboard page + lazy app-grid pages. */
public final class HomePager extends ViewGroup {
    public interface OnPageChangedListener {
        void onPageChanged(int page, int pageCount);
    }

    /** Builds an optional per-page header (home widgets or Android widget shelf) above a grid. */
    public interface PageHeaderFactory {
        View headerForPage(int layoutPage);
    }

    private final List<View> pages = new ArrayList<>();
    private final List<PageGridView> grids = new ArrayList<>();
    private PageHeaderFactory headerFactory;
    private final Scroller scroller;
    private final int touchSlop;
    private final int minimumVelocity;
    private final int maximumVelocity;
    private UiHost host;
    private OnPageChangedListener listener;
    private View dashboardPage;
    private int currentPage;
    private int pageWidth;
    private boolean dragging;
    private float downX;
    private float downY;
    private float lastX;
    private VelocityTracker velocityTracker;

    public HomePager(Context context) {
        super(context);
        setClipChildren(true);
        setClipToPadding(true);
        scroller = new Scroller(context);
        ViewConfiguration configuration = ViewConfiguration.get(context);
        touchSlop = configuration.getScaledTouchSlop();
        minimumVelocity = Math.max(configuration.getScaledMinimumFlingVelocity(), Ui.dp(context, 120));
        maximumVelocity = configuration.getScaledMaximumFlingVelocity();
    }

    public void setHost(UiHost host) {
        this.host = host;
    }

    public void setOnPageChangedListener(OnPageChangedListener listener) {
        this.listener = listener;
    }

    public void setPageHeaderFactory(PageHeaderFactory factory) {
        this.headerFactory = factory;
    }

    /** Sets the always-first dashboard page (null removes it). Call before setPages. */
    public void setDashboardPage(View view) {
        dashboardPage = view;
    }

    public boolean hasDashboard() {
        return dashboardPage != null;
    }

    public void setPages(List<List<HomeItem>> newPages, int requestedPage) {
        removeAllViews();
        pages.clear();
        grids.clear();
        if (dashboardPage != null) {
            if (dashboardPage.getParent() instanceof ViewGroup) {
                ((ViewGroup) dashboardPage.getParent()).removeView(dashboardPage);
            }
            addView(dashboardPage);
            pages.add(dashboardPage);
            grids.add(null);
        }
        for (int i = 0; i < newPages.size(); i++) {
            PageGridView grid = new PageGridView(getContext());
            grid.setHost(host);
            grid.setPage(i, newPages.get(i));
            View header = headerFactory == null ? null : headerFactory.headerForPage(i);
            if (header != null) {
                if (header.getParent() instanceof ViewGroup) {
                    ((ViewGroup) header.getParent()).removeView(header);
                }
                android.widget.LinearLayout container = new android.widget.LinearLayout(getContext());
                container.setOrientation(android.widget.LinearLayout.VERTICAL);
                container.addView(header, new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT));
                container.addView(grid, new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
                addView(container);
                pages.add(container);
            } else {
                addView(grid);
                pages.add(grid);
            }
            grids.add(grid);
        }
        currentPage = Ui.clamp(requestedPage, 0, Math.max(0, pages.size() - 1));
        ensureAround(currentPage);
        if (pageWidth > 0) {
            scrollTo(currentPage * pageWidth, 0);
        }
        if (listener != null) {
            listener.onPageChanged(currentPage, pages.size());
        }
        requestLayout();
    }

    public int pageCount() {
        return pages.size();
    }

    public int dashboardOffset() {
        return dashboardPage != null ? 1 : 0;
    }

    public int currentPage() {
        return currentPage;
    }

    public PageGridView currentGrid() {
        return gridAt(currentPage);
    }

    public PageGridView gridAt(int index) {
        if (index < 0 || index >= grids.size()) {
            return null;
        }
        return grids.get(index);
    }

    public int capacity() {
        for (PageGridView grid : grids) {
            if (grid != null && grid.capacity() > 0) {
                return grid.capacity();
            }
        }
        return 18;
    }

    public int desiredRows() {
        return PageGridView.designRowsFor(Math.max(1, pageWidth), Math.max(1, getHeight()), getContext());
    }

    public void ensureAround(int page) {
        for (int i = 0; i < grids.size(); i++) {
            PageGridView grid = grids.get(i);
            if (grid == null) {
                continue;
            }
            if (Math.abs(i - page) <= 1) {
                grid.ensureBuilt();
            } else if (grid.isBuilt()) {
                grid.release();
            }
        }
    }

    public boolean switchForDrag(int direction) {
        int target = currentPage + direction;
        if (target < 0 || target >= pages.size() || pageWidth <= 0) {
            return false;
        }
        setCurrentPage(target, true);
        return true;
    }

    public void setCurrentPage(int page, boolean smooth) {
        if (pages.isEmpty()) {
            return;
        }
        int target = Ui.clamp(page, 0, pages.size() - 1);
        boolean changed = target != currentPage;
        currentPage = target;
        ensureAround(target);
        if (listener != null && changed) {
            listener.onPageChanged(currentPage, pages.size());
        }
        if (pageWidth <= 0) {
            return;
        }
        int destination = target * pageWidth;
        if (smooth && Ui.animDuration(getContext(), 1) > 0) {
            scroller.abortAnimation();
            int dx = destination - getScrollX();
            scroller.startScroll(getScrollX(), 0, dx, 0, 260);
            postInvalidateOnAnimation();
        } else {
            scroller.abortAnimation();
            scrollTo(destination, 0);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        pageWidth = width;
        int exactWidth = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY);
        int exactHeight = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY);
        for (View page : pages) {
            page.measure(exactWidth, exactHeight);
        }
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int height = b - t;
        for (int i = 0; i < pages.size(); i++) {
            pages.get(i).layout(i * pageWidth, 0, (i + 1) * pageWidth, height);
        }
        if (!dragging && !scroller.isFinished()) {
            scroller.abortAnimation();
        }
        if (!dragging) {
            scrollTo(currentPage * pageWidth, 0);
        }
    }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            scrollTo(scroller.getCurrX(), 0);
            postInvalidateOnAnimation();
        }
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (pages.size() <= 1) {
            return false;
        }
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                lastX = downX;
                dragging = false;
                if (!scroller.isFinished()) {
                    scroller.abortAnimation();
                    dragging = true;
                    return true;
                }
                return false;
            case MotionEvent.ACTION_MOVE:
                float x = event.getX();
                float dx = x - downX;
                float dy = event.getY() - downY;
                if (!dragging && Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.15f) {
                    dragging = true;
                    lastX = x;
                    return true;
                }
                return dragging;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                return false;
            default:
                return dragging;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (pages.size() <= 1) {
            return super.onTouchEvent(event);
        }
        int action = event.getActionMasked();
        if (velocityTracker == null) {
            velocityTracker = VelocityTracker.obtain();
        }
        velocityTracker.addMovement(event);
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                lastX = downX;
                if (!scroller.isFinished()) {
                    scroller.abortAnimation();
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                float x = event.getX();
                if (!dragging) {
                    float dx = x - downX;
                    float dy = event.getY() - downY;
                    if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.15f) {
                        dragging = true;
                        lastX = x;
                    }
                    return true;
                }
                float delta = lastX - x;
                int maxScroll = Math.max(0, (pages.size() - 1) * pageWidth);
                int target = Ui.clamp(getScrollX() + Math.round(delta), 0, maxScroll);
                if (getScrollX() + delta < 0) {
                    delta *= 0.35f;
                    target = 0;
                } else if (getScrollX() + delta > maxScroll) {
                    delta *= 0.35f;
                    target = maxScroll;
                }
                scrollTo(target, 0);
                lastX = x;
                return true;
            case MotionEvent.ACTION_UP:
                if (dragging && velocityTracker != null) {
                    velocityTracker.computeCurrentVelocity(1000, maximumVelocity);
                    float velocityX = velocityTracker.getXVelocity();
                    int targetPage;
                    if (Math.abs(velocityX) > minimumVelocity) {
                        targetPage = currentPage + (velocityX < 0 ? 1 : -1);
                    } else {
                        targetPage = Math.round((getScrollX() + pageWidth * 0.5f) / (float) pageWidth);
                    }
                    dragging = false;
                    setCurrentPage(targetPage, true);
                }
                recycleVelocityTracker();
                return true;
            case MotionEvent.ACTION_CANCEL:
                if (dragging) {
                    dragging = false;
                    setCurrentPage(currentPage, true);
                }
                recycleVelocityTracker();
                return true;
            default:
                return true;
        }
    }

    private void recycleVelocityTracker() {
        if (velocityTracker != null) {
            velocityTracker.recycle();
            velocityTracker = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        recycleVelocityTracker();
        super.onDetachedFromWindow();
    }

    public void onTrimMemory() {
        for (int i = 0; i < grids.size(); i++) {
            PageGridView grid = grids.get(i);
            if (grid != null && Math.abs(i - currentPage) > 1) {
                grid.release();
            }
        }
    }
}
