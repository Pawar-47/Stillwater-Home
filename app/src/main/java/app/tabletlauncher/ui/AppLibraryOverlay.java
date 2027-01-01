package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.tabletlauncher.R;
import app.tabletlauncher.apps.AppEntry;
import app.tabletlauncher.icons.IconLoader;

/** Full-screen frosted App Library with offline search, alphabet jump and recycled grid. */
public final class AppLibraryOverlay extends FrameLayout {
    public enum Mode { BROWSE, PICK_FOLDER, PICK_DOCK }

    public interface Listener {
        void onLibraryClosed();

        void onLibraryAppTapped(AppEntry app, Mode mode);

        void onLibraryAppLongPressed(AppEntry app, Mode mode);
    }

    private final IconLoader icons;
    private final Listener listener;
    private final Mode mode;
    private final List<AppEntry> allApps = new ArrayList<>();
    private final List<AppEntry> filtered = new ArrayList<>();
    private final LinearLayout panel;
    private final EditText search;
    private final GridView grid;
    private final LinearLayout emptyView;
    private final TextView subtitle;
    private final AlphabetIndexView alphabetIndex;
    private final AppAdapter adapter;
    private final int iconSize;
    private final int denseColumns;
    private boolean closing;

    public AppLibraryOverlay(Context context, IconLoader icons, List<AppEntry> apps, Mode mode,
                             String title, Bitmap swatch, Listener listener) {
        super(context);
        this.icons = icons;
        this.listener = listener;
        this.mode = mode;
        setClickable(true);
        setFocusable(true);
        setBackgroundColor(0x66000000);
        setOnClickListener(v -> close());
        allApps.addAll(apps);
        filtered.addAll(apps);
        float density = Ui.density(context);
        int widthDp = Math.round(context.getResources().getDisplayMetrics().widthPixels / density);
        denseColumns = widthDp >= 1000 ? 7 : widthDp >= 840 ? 6 : widthDp >= 600 ? 5 : 4;
        iconSize = Ui.dp(context, widthDp >= 840 ? 62f : 56f);

        panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true);
        panel.setFocusable(false);
        panel.setElevation(Ui.dp(context, 16));
        DockBackgroundDrawable background = new DockBackgroundDrawable();
        background.setSwatch(swatch);
        background.setAppearance(Ui.isDark(context) ? 0xE61C1E24 : 0xE6F3F4F8,
                Ui.isDark(context) ? 0x2EFFFFFF : 0x99FFFFFF,
                Ui.dp(context, 30), Math.max(1f, density));
        panel.setBackground(background);
        panel.setPadding(Ui.dp(context, 22), Ui.dp(context, 12), Ui.dp(context, 16), Ui.dp(context, 8));
        addView(panel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // Header.
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, Ui.dp(context, 4), 0, Ui.dp(context, 6));
        LinearLayout titleBox = new LinearLayout(context);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = Ui.semibold(context, title, 28f, Ui.textPrimary(context));
        titleBox.addView(titleView);
        subtitle = Ui.text(context, allApps.size() + " apps", 13f, Ui.textSecondary(context));
        titleBox.addView(subtitle);
        header.addView(titleBox, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        ImageView close = new ImageView(context);
        close.setId(R.id.library_close);
        close.setImageResource(R.drawable.ic_close);
        close.setImageTintList(android.content.res.ColorStateList.valueOf(Ui.textPrimary(context)));
        close.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        close.setPadding(Ui.dp(context, 11), Ui.dp(context, 11), Ui.dp(context, 11), Ui.dp(context, 11));
        close.setBackground(Ui.pressableTransparent(context, 22));
        close.setContentDescription("Close app library");
        close.setClickable(true);
        close.setFocusable(true);
        close.setOnClickListener(v -> close());
        header.addView(close, new LinearLayout.LayoutParams(Ui.dp(context, 44), Ui.dp(context, 44)));
        panel.addView(header);

        // Search pill.
        LinearLayout searchBox = new LinearLayout(context);
        searchBox.setOrientation(LinearLayout.HORIZONTAL);
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        searchBox.setBackground(Ui.rounded(Ui.fieldColor(context), Ui.dp(context, 23)));
        searchBox.setPadding(Ui.dp(context, 14), 0, Ui.dp(context, 6), 0);
        ImageView searchIcon = new ImageView(context);
        searchIcon.setImageResource(R.drawable.ic_search);
        searchIcon.setImageTintList(android.content.res.ColorStateList.valueOf(Ui.textSecondary(context)));
        searchIcon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        searchBox.addView(searchIcon, new LinearLayout.LayoutParams(Ui.dp(context, 19), Ui.dp(context, 19)));
        search = new EditText(context);
        search.setId(R.id.library_search);
        search.setBackground(null);
        search.setHint("Search apps");
        search.setTextColor(Ui.textPrimary(context));
        search.setHintTextColor(Ui.textSecondary(context));
        search.setTextSize(16f);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        search.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        search.setPadding(Ui.dp(context, 10), 0, Ui.dp(context, 6), 0);
        search.setContentDescription("Search apps");
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(0, Ui.dp(context, 46), 1f);
        searchBox.addView(search, searchLp);
        ImageView clear = new ImageView(context);
        clear.setImageResource(R.drawable.ic_close);
        clear.setImageTintList(android.content.res.ColorStateList.valueOf(Ui.textSecondary(context)));
        clear.setPadding(Ui.dp(context, 9), Ui.dp(context, 9), Ui.dp(context, 9), Ui.dp(context, 9));
        clear.setBackground(Ui.pressableTransparent(context, 18));
        clear.setContentDescription("Clear search");
        clear.setClickable(true);
        clear.setVisibility(GONE);
        searchBox.addView(clear, new LinearLayout.LayoutParams(Ui.dp(context, 36), Ui.dp(context, 36)));
        LinearLayout.LayoutParams searchBoxParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(context, 46));
        searchBoxParams.topMargin = Ui.dp(context, 6);
        searchBoxParams.bottomMargin = Ui.dp(context, 8);
        searchBoxParams.rightMargin = Ui.dp(context, 6);
        panel.addView(searchBox, searchBoxParams);

        // Grid + index + empty state.
        FrameLayout gridArea = new FrameLayout(context);
        grid = new GridView(context);
        grid.setId(R.id.library_grid);
        grid.setNumColumns(denseColumns);
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setVerticalSpacing(Ui.dp(context, 2));
        grid.setHorizontalSpacing(0);
        grid.setSelector(new android.graphics.drawable.ColorDrawable(0));
        grid.setVerticalScrollBarEnabled(false);
        grid.setClipToPadding(false);
        grid.setPadding(Ui.dp(context, 2), Ui.dp(context, 6), Ui.dp(context, 20), Ui.dp(context, 12));
        adapter = new AppAdapter();
        grid.setAdapter(adapter);
        gridArea.addView(grid, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        emptyView = PanelUi.emptyState(context, "No apps found", "Try a different name.");
        emptyView.setId(R.id.library_empty);
        emptyView.setVisibility(GONE);
        emptyView.setClickable(true);
        gridArea.addView(emptyView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        alphabetIndex = new AlphabetIndexView(context, grid, filtered);
        alphabetIndex.setVisibility(allApps.isEmpty() ? GONE : VISIBLE);
        gridArea.addView(alphabetIndex, new FrameLayout.LayoutParams(
                Ui.dp(context, 30), FrameLayout.LayoutParams.MATCH_PARENT, Gravity.END));
        panel.addView(gridArea, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                clear.setVisibility(s.length() > 0 ? VISIBLE : GONE);
                filter(s.toString());
            }
        });
        clear.setOnClickListener(v -> {
            search.setText("");
        });
        grid.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(android.widget.AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(android.widget.AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                alphabetIndex.setActiveLetter(letterForIndex(firstVisibleItem));
            }
        });
        filter("");
    }

    public Mode mode() {
        return mode;
    }

    /** Refreshes installed apps while preserving the current search query. */
    public void setApps(List<AppEntry> apps) {
        allApps.clear();
        if (apps != null) {
            allApps.addAll(apps);
        }
        String query = search.getText() == null ? "" : search.getText().toString();
        filter(query);
    }

    public void setInsets(int left, int top, int right, int bottom, int imeBottom) {
        int horizontal = Ui.dp(getContext(), 8);
        setPadding(left + horizontal, top + horizontal, right + horizontal,
                Math.max(bottom, imeBottom) + horizontal);
        requestLayout();
    }

    public void showAndAnimate() {
        panel.setAlpha(0f);
        post(() -> Ui.animateIn(panel, true));
    }

    public void close() {
        if (closing) {
            return;
        }
        closing = true;
        Ui.animateOut(panel, () -> {
            if (listener != null) {
                listener.onLibraryClosed();
            }
        });
    }

    public boolean isClosing() {
        return closing;
    }

    public void focusSearch() {
        search.requestFocus();
    }

    private void filter(String rawQuery) {
        String query = AppEntry.normalize(rawQuery);
        filtered.clear();
        if (query.isEmpty()) {
            filtered.addAll(allApps);
        } else {
            for (AppEntry app : allApps) {
                if (app.searchLabel.contains(query)
                        || app.packageName.toLowerCase(Locale.ROOT).contains(query)) {
                    filtered.add(app);
                }
            }
        }
        adapter.notifyDataSetChanged();
        if (query.isEmpty()) {
            subtitle.setText(allApps.size() + " apps");
        } else {
            subtitle.setText(filtered.size() + " of " + allApps.size() + " apps");
        }
        boolean empty = filtered.isEmpty();
        emptyView.setVisibility(empty ? VISIBLE : GONE);
        grid.setVisibility(empty ? INVISIBLE : VISIBLE);
        alphabetIndex.setVisibility(query.isEmpty() && !empty ? VISIBLE : GONE);
        alphabetIndex.setActiveLetter(-1);
        if (!filtered.isEmpty()) {
            grid.setSelection(0);
        }
    }

    private char letterForIndex(int index) {
        if (index < 0 || index >= filtered.size()) {
            return '#';
        }
        String label = filtered.get(index).searchLabel;
        if (label.isEmpty()) {
            return '#';
        }
        char first = Character.toUpperCase(label.charAt(0));
        return first >= 'A' && first <= 'Z' ? first : '#';
    }

    private int indexForLetter(char letter) {
        for (int i = 0; i < filtered.size(); i++) {
            if (letterForIndex(i) == letter) {
                return i;
            }
        }
        // Find the next available letter after the requested one.
        if (letter != '#') {
            for (char c = (char) (letter + 1); c <= 'Z'; c++) {
                for (int i = 0; i < filtered.size(); i++) {
                    if (letterForIndex(i) == c) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    private final class AppAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return filtered.size();
        }

        @Override
        public Object getItem(int position) {
            return filtered.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            AppTileView tile;
            if (convertView instanceof AppTileView) {
                tile = (AppTileView) convertView;
            } else {
                tile = new AppTileView(getContext(), false);
                tile.setLayoutParams(new android.widget.AbsListView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            final AppEntry app = filtered.get(position);
            tile.setIconSize(iconSize);
            tile.bindApp(app, icons.iconFor(app));
            tile.setOnClickListener(v -> {
                if (!closing && listener != null) {
                    listener.onLibraryAppTapped(app, mode);
                }
            });
            tile.setOnLongClickListener(v -> {
                if (closing || listener == null) {
                    return false;
                }
                if (mode == Mode.BROWSE || mode == Mode.PICK_DOCK) {
                    v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                    listener.onLibraryAppLongPressed(app, mode);
                    return true;
                }
                return false;
            });
            return tile;
        }
    }

    /** Thin A-Z scrubber that jumps the grid to the first app for a letter. */
    private final class AlphabetIndexView extends View {
        private static final String LETTERS = "#ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        private final GridView targetGrid;
        private final List<AppEntry> data;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int active = -1;

        AlphabetIndexView(Context context, GridView gridView, List<AppEntry> data) {
            super(context);
            this.targetGrid = gridView;
            this.data = data;
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(Ui.dp(context, 9.5f) * 0.85f);
            bgPaint.setColor(Ui.accent(context));
            bgPaint.setAlpha(40);
            setContentDescription("Alphabet index");
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void setActiveLetter(int index) {
            if (data.isEmpty() || index < 0) {
                if (active != -1) {
                    active = -1;
                    invalidate();
                }
                return;
            }
            char letter = letterForIndex(index);
            int next = LETTERS.indexOf(letter);
            if (next != active) {
                active = next;
                invalidate();
            }
        }

        private float rowHeight() {
            return getHeight() / (float) LETTERS.length();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float rowHeight = rowHeight();
            if (rowHeight <= 0) {
                return;
            }
            float size = Math.min(Ui.dp(getContext(), 10.5f), rowHeight * 0.80f);
            paint.setTextSize(size);
            if (active >= 0 && active < LETTERS.length()) {
                float cy = active * rowHeight + rowHeight / 2f;
                canvas.drawRoundRect(new android.graphics.RectF(2, cy - rowHeight * 0.46f,
                        getWidth() - 2, cy + rowHeight * 0.46f), rowHeight * 0.4f, rowHeight * 0.4f, bgPaint);
            }
            float baseOffset = -(paint.ascent() + paint.descent()) / 2f;
            for (int i = 0; i < LETTERS.length(); i++) {
                paint.setColor(i == active ? Ui.accent(getContext()) : Ui.textSecondary(getContext()));
                paint.setTypeface(i == active
                        ? android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
                        : android.graphics.Typeface.DEFAULT);
                canvas.drawText(String.valueOf(LETTERS.charAt(i)), getWidth() / 2f,
                        i * rowHeight + rowHeight / 2f + baseOffset, paint);
            }
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent event) {
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_DOWN
                    || event.getActionMasked() == android.view.MotionEvent.ACTION_MOVE) {
                float rowHeight = rowHeight();
                if (rowHeight > 0) {
                    int index = Ui.clamp((int) (event.getY() / rowHeight), 0, LETTERS.length() - 1);
                    active = index;
                    invalidate();
                    int target = indexForLetter(LETTERS.charAt(index));
                    if (target >= 0) {
                        targetGrid.setSelection(target);
                    }
                }
                return true;
            }
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_UP
                    || event.getActionMasked() == android.view.MotionEvent.ACTION_CANCEL) {
                targetGrid.setSelection(targetGrid.getFirstVisiblePosition());
                return true;
            }
            return super.onTouchEvent(event);
        }
    }
}
