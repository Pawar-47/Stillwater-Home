package app.tabletlauncher.ui;

import android.app.ActivityManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.BatteryManager;
import android.os.Environment;
import android.os.StatFs;
import android.text.format.Formatter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.tabletlauncher.R;
import app.tabletlauncher.apps.AppEntry;
import app.tabletlauncher.icons.IconLoader;

/**
 * Built-in offline home dashboard inspired by the widget mockup: search pill, analog clock,
 * month calendar, battery ring, quick tool shortcuts, wallpaper preview, storage and recents.
 * All values are live device values; no network or background service is involved.
 */
public final class DashboardView extends ScrollView {
    public interface Host {
        void openLibrarySearch();

        void openLibrary();

        void openWallpaperPicker();

        void launchApp(AppEntry app);

        AppEntry findInstalled(String... packages);

        List<AppEntry> recentApps(int limit);

        IconLoader icons();

        void drawCurrentWallpaper(Canvas canvas, float width, float height);
    }

    private final Host host;
    private final LinearLayout content;
    private boolean wide;
    private ClockCard clockCard;
    private CalendarCard calendarCard;
    private BatteryCard batteryCard;
    private QuickToolsCard quickToolsCard;
    private PhotosCard photosCard;
    private StorageCard storageCard;
    private RecentsCard recentsCard;

    public DashboardView(Context context, Host host) {
        super(context);
        this.host = host;
        setFillViewport(true);
        setVerticalScrollBarEnabled(false);
        setClipToPadding(false);
        setOverScrollMode(OVER_SCROLL_NEVER);
        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, Ui.dp(context, 6), 0, Ui.dp(context, 18));
        addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        wide = isWideLayout();
        rebuild();
    }

    private boolean isWideLayout() {
        Context context = getContext();
        int widthDp = Math.round(context.getResources().getDisplayMetrics().widthPixels / Ui.density(context));
        return widthDp >= 840;
    }

    /** Re-evaluates the wide/compact arrangement after rotation or resizing. */
    public void updateConfiguration() {
        boolean shouldBeWide = isWideLayout();
        if (shouldBeWide != wide || content.getChildCount() == 0) {
            wide = shouldBeWide;
            rebuild();
        }
    }

    public void rebuild() {
        content.removeAllViews();
        Context context = getContext();
        clockCard = new ClockCard(context);
        calendarCard = new CalendarCard(context);
        batteryCard = new BatteryCard(context);
        quickToolsCard = new QuickToolsCard(context);
        photosCard = new PhotosCard(context);
        storageCard = new StorageCard(context);
        recentsCard = new RecentsCard(context);

        LinearLayout searchRow = new LinearLayout(context);
        searchRow.setGravity(Gravity.CENTER_HORIZONTAL);
        searchRow.setPadding(0, 0, 0, Ui.dp(context, 4));
        SearchPillView pill = new SearchPillView(context);
        LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(
                wide ? Ui.dp(context, 760) : LinearLayout.LayoutParams.MATCH_PARENT,
                Ui.dp(context, 52));
        pill.setOnClickListener(v -> host.openLibrarySearch());
        searchRow.addView(pill, pillParams);
        content.addView(searchRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        if (wide) {
            addRow(142, new View[]{clockCard, calendarCard, batteryCard},
                    new float[]{1.05f, 2.05f, 1.05f});
            addRow(134, new View[]{quickToolsCard, photosCard},
                    new float[]{1.9f, 1.6f});
            addRow(132, new View[]{storageCard, recentsCard},
                    new float[]{1.15f, 1.85f});
        } else {
            addFull(168, clockCard);
            addFull(260, calendarCard);
            addFull(132, batteryCard);
            addFull(146, quickToolsCard);
            addFull(160, photosCard);
            addFull(132, storageCard);
            addFull(148, recentsCard);
        }
        refreshDynamic();
    }

    private void addRow(int heightDp, View[] cards, float[] weights) {
        Context context = getContext();
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        for (int i = 0; i < cards.length; i++) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, Ui.dp(context, heightDp), weights[i]);
            params.setMargins(Ui.dp(context, 6), Ui.dp(context, 5), Ui.dp(context, 6), Ui.dp(context, 5));
            row.addView(cards[i], params);
        }
        content.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private void addFull(int heightDp, View card) {
        Context context = getContext();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(context, heightDp));
        params.setMargins(Ui.dp(context, 6), Ui.dp(context, 5), Ui.dp(context, 6), Ui.dp(context, 5));
        content.addView(card, params);
    }

    public void refreshIcons() {
        if (quickToolsCard != null) {
            quickToolsCard.resetSignature();
        }
        if (recentsCard != null) {
            recentsCard.resetSignature();
        }
        refreshDynamic();
    }

    /** Refreshes live battery, clock, calendar, storage, recents and shortcuts. */
    public void refreshDynamic() {
        if (clockCard != null) {
            clockCard.refresh();
        }
        if (calendarCard != null) {
            calendarCard.refresh();
        }
        if (batteryCard != null) {
            batteryCard.refresh();
        }
        if (quickToolsCard != null) {
            quickToolsCard.refresh();
        }
        if (recentsCard != null) {
            recentsCard.refresh();
        }
        if (storageCard != null) {
            storageCard.refresh();
        }
        if (photosCard != null) {
            photosCard.invalidate();
        }
    }

    private static void drawCardBase(Canvas canvas, float w, float h, float radius, int fill, int stroke, float strokeWidth) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        RectF rect = new RectF(0, 0, w, h);
        p.setColor(fill);
        canvas.drawRoundRect(rect, radius, radius, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(strokeWidth);
        p.setColor(stroke);
        rect.inset(strokeWidth / 2f, strokeWidth / 2f);
        canvas.drawRoundRect(rect, radius, radius, p);
    }

    // ---------------------------------------------------------------- search pill

    private final class SearchPillView extends LinearLayout {
        SearchPillView(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable contentDrawable = Ui.roundedStroke(0xE6F4F5F9, Ui.dp(context, 26),
                    Math.max(1, Ui.dp(context, 0.7f)), 0x99FFFFFF);
            Drawable ripple = new RippleDrawable(ColorStateList.valueOf(0x33000000), contentDrawable,
                    Ui.rounded(0xFFFFFFFF, Ui.dp(context, 26)));
            setBackground(ripple);
            setClickable(true);
            setFocusable(true);
            setContentDescription("Search apps");
            setPadding(Ui.dp(context, 16), 0, Ui.dp(context, 12), 0);
            ColorGView g = new ColorGView(context);
            g.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(g, new LinearLayout.LayoutParams(Ui.dp(context, 24), Ui.dp(context, 24)));
            TextView hint = Ui.text(context, "Search apps…", 16f, 0xFF676E7D);
            hint.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            hintParams.leftMargin = Ui.dp(context, 12);
            addView(hint, hintParams);
            ImageView mic = new ImageView(context);
            mic.setImageResource(R.drawable.ic_mic);
            mic.setImageTintList(ColorStateList.valueOf(0xFF4285F4));
            mic.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams micParams = new LinearLayout.LayoutParams(Ui.dp(context, 23), Ui.dp(context, 23));
            micParams.rightMargin = Ui.dp(context, 12);
            addView(mic, micParams);
            ImageView lens = new ImageView(context);
            lens.setImageResource(R.drawable.ic_lens);
            lens.setImageTintList(ColorStateList.valueOf(0xFFEA4335));
            lens.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(lens, new LinearLayout.LayoutParams(Ui.dp(context, 23), Ui.dp(context, 23)));
        }
    }

    /** Small original four-color G mark used only inside the local app search pill. */
    private static final class ColorGView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();

        ColorGView(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float size = Math.min(w, h);
            float cx = w / 2f;
            float cy = h / 2f;
            float radius = size * 0.37f;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(size * 0.22f);
            p.setStrokeCap(Paint.Cap.BUTT);
            r.set(cx - radius, cy - radius, cx + radius, cy + radius);
            p.setColor(0xFFEA4335);
            canvas.drawArc(r, 200, 85, false, p);
            p.setColor(0xFFFBBC05);
            canvas.drawArc(r, 125, 80, false, p);
            p.setColor(0xFF34A853);
            canvas.drawArc(r, 42, 86, false, p);
            p.setColor(0xFF4285F4);
            canvas.drawArc(r, -23, 68, false, p);
            p.setStyle(Paint.Style.FILL);
            canvas.drawRect(cx + size * 0.02f, cy - size * 0.11f, cx + radius + size * 0.1f, cy + size * 0.11f, p);
        }
    }

    // ---------------------------------------------------------------- clock card

    private static final class ClockCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path check = new Path();

        ClockCard(Context context) {
            super(context);
            setContentDescription("Clock");
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }

        void refresh() {
            String time = new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date());
            setContentDescription("Clock, " + time);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Context context = getContext();
            float radius = Ui.dp(context, 24);
            drawCardBase(canvas, w, h, radius, 0xECF3F4F8, 0x99FFFFFF, Math.max(1f, Ui.dp(context, 0.8f)));
            float cx = w / 2f;
            float cy = h / 2f;
            float face = Math.min(w, h) * 0.38f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFFDFDFE);
            canvas.drawCircle(cx, cy, face, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.2f, face * 0.025f));
            paint.setColor(0xFFD7DAE2);
            canvas.drawCircle(cx, cy, face, paint);
            paint.setColor(0xFF1B2230);
            paint.setStrokeCap(Paint.Cap.ROUND);
            textPaint.setColor(0xFF1B2230);
            textPaint.setTextSize(face * 0.20f);
            for (int i = 0; i < 60; i++) {
                int save = canvas.save();
                canvas.rotate(i * 6f, cx, cy);
                if (i % 5 == 0) {
                    paint.setStrokeWidth(Math.max(1.5f, face * 0.028f));
                    canvas.drawLine(cx, cy - face * 0.92f, cx, cy - face * 0.82f, paint);
                } else {
                    paint.setStrokeWidth(Math.max(1f, face * 0.014f));
                    paint.setColor(0xFFA9AFBC);
                    canvas.drawLine(cx, cy - face * 0.94f, cx, cy - face * 0.88f, paint);
                    paint.setColor(0xFF1B2230);
                }
                canvas.restoreToCount(save);
            }
            // Upright hour numerals.
            textPaint.setColor(0xFF1B2230);
            textPaint.setTextSize(face * 0.19f);
            float numeralBase = -(textPaint.ascent() + textPaint.descent()) / 2f;
            for (int hour = 1; hour <= 12; hour++) {
                double angle = Math.toRadians(hour * 30.0);
                float nx = cx + (float) Math.sin(angle) * face * 0.68f;
                float ny = cy - (float) Math.cos(angle) * face * 0.68f;
                canvas.drawText(String.valueOf(hour), nx, ny + numeralBase, textPaint);
            }
            Calendar now = Calendar.getInstance();
            float hourAngle = (now.get(Calendar.HOUR) + now.get(Calendar.MINUTE) / 60f) * 30f;
            float minuteAngle = (now.get(Calendar.MINUTE) + now.get(Calendar.SECOND) / 60f) * 6f;
            float secondAngle = now.get(Calendar.SECOND) * 6f;
            int save = canvas.save();
            canvas.rotate(-hourAngle, cx, cy);
            paint.setColor(0xFF1B2230);
            paint.setStrokeWidth(Math.max(2.2f, face * 0.07f));
            canvas.drawLine(cx, cy, cx, cy - face * 0.46f, paint);
            canvas.restoreToCount(save);
            save = canvas.save();
            canvas.rotate(-minuteAngle, cx, cy);
            paint.setColor(0xFF1B2230);
            paint.setStrokeWidth(Math.max(1.8f, face * 0.05f));
            canvas.drawLine(cx, cy, cx, cy - face * 0.68f, paint);
            canvas.restoreToCount(save);
            save = canvas.save();
            canvas.rotate(-secondAngle, cx, cy);
            paint.setColor(0xFFE53935);
            paint.setStrokeWidth(Math.max(1.2f, face * 0.024f));
            canvas.drawLine(cx, cy + face * 0.12f, cx, cy - face * 0.74f, paint);
            canvas.restoreToCount(save);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFE53935);
            canvas.drawCircle(cx, cy, Math.max(2f, face * 0.055f), paint);
        }
    }

    // ---------------------------------------------------------------- calendar card

    private static final class CalendarCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF prevRect = new RectF();
        private final RectF nextRect = new RectF();
        private final RectF headerRect = new RectF();
        private int monthOffset;

        CalendarCard(Context context) {
            super(context);
            setClickable(true);
            setFocusable(true);
            setContentDescription("Calendar");
        }

        void refresh() {
            invalidate();
        }

        private Calendar shownMonth() {
            Calendar c = Calendar.getInstance();
            c.set(Calendar.DAY_OF_MONTH, 1);
            c.add(Calendar.MONTH, monthOffset);
            return c;
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Context context = getContext();
            drawCardBase(canvas, w, h, Ui.dp(context, 24), 0xECF3F4F8, 0x99FFFFFF,
                    Math.max(1f, Ui.dp(context, 0.8f)));
            Calendar month = shownMonth();
            Calendar today = Calendar.getInstance();
            boolean isCurrentMonth = month.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                    && month.get(Calendar.MONTH) == today.get(Calendar.MONTH);
            float pad = Math.min(Ui.dp(context, 14), w * 0.035f);
            float headerSize = Math.max(11f, Math.min(Ui.dp(context, 14), h * 0.105f));
            text.setTextAlign(Paint.Align.LEFT);
            text.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            text.setColor(0xFFE5332A);
            text.setTextSize(headerSize);
            String monthName = new SimpleDateFormat("MMMM", Locale.getDefault()).format(month.getTime());
            String year = String.valueOf(month.get(Calendar.YEAR));
            float headerBaseline = pad + headerSize;
            canvas.drawText(monthName, pad, headerBaseline, text);
            float monthWidth = text.measureText(monthName);
            text.setColor(0xFF222A38);
            canvas.drawText(" " + year, pad + monthWidth, headerBaseline, text);
            float arrowSize = Math.max(16f, Ui.dp(context, 22));
            prevRect.set(w - pad - arrowSize * 2.4f, pad * 0.4f, w - pad - arrowSize * 1.2f, pad * 0.4f + arrowSize);
            nextRect.set(w - pad - arrowSize, pad * 0.4f, w - pad, pad * 0.4f + arrowSize);
            text.setTextAlign(Paint.Align.CENTER);
            text.setColor(0xFF4A5262);
            text.setTextSize(arrowSize * 0.92f);
            float arrowBase = prevRect.centerY() - (text.ascent() + text.descent()) / 2f;
            canvas.drawText("‹", prevRect.centerX(), arrowBase, text);
            canvas.drawText("›", nextRect.centerX(), arrowBase, text);

            float gridTop = headerBaseline + headerSize * 0.55f;
            float gridHeight = h - gridTop - pad;
            float rowHeight = gridHeight / 7f;
            float colWidth = (w - pad * 2f) / 7f;
            String[] weekdays = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            float weekdaySize = Math.max(8f, Math.min(Ui.dp(context, 10), rowHeight * 0.48f));
            text.setTextSize(weekdaySize);
            for (int i = 0; i < 7; i++) {
                text.setColor(i == 0 || i == 6 ? 0xFF9AA1AE : 0xFF556074);
                canvas.drawText(weekdays[i], pad + colWidth * (i + 0.5f),
                        gridTop + rowHeight * 0.62f, text);
            }
            int firstDayOfWeek = month.get(Calendar.DAY_OF_WEEK);
            int daysInMonth = month.getActualMaximum(Calendar.DAY_OF_MONTH);
            int leading = firstDayOfWeek - Calendar.SUNDAY;
            float daySize = Math.max(8f, Math.min(Ui.dp(context, 10.5f), rowHeight * 0.56f));
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setTextSize(daySize);
            float circleRadius = Math.min(colWidth * 0.33f, rowHeight * 0.36f);
            for (int cell = 0; cell < 42; cell++) {
                int day = cell - leading + 1;
                if (day < 1 || day > daysInMonth) {
                    continue;
                }
                int row = cell / 7;
                int col = cell % 7;
                float cx = pad + colWidth * (col + 0.5f);
                float cy = gridTop + rowHeight * (row + 1.55f);
                boolean isToday = isCurrentMonth && day == today.get(Calendar.DAY_OF_MONTH);
                if (isToday) {
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(0xFFE5332A);
                    canvas.drawCircle(cx, cy, circleRadius, paint);
                }
                text.setColor(isToday ? 0xFFFFFFFF : (col == 0 || col == 6 ? 0xFF7C8594 : 0xFF1F2836));
                float baseline = cy - (text.ascent() + text.descent()) / 2f;
                canvas.drawText(String.valueOf(day), cx, baseline, text);
            }
            headerRect.set(pad, 0, w - pad, gridTop);
            setContentDescription("Calendar " + monthName + " " + year);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                return true;
            }
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                float x = event.getX();
                float y = event.getY();
                if (prevRect.contains(x, y)) {
                    monthOffset--;
                    invalidate();
                    performClick();
                    return true;
                }
                if (nextRect.contains(x, y)) {
                    monthOffset++;
                    invalidate();
                    performClick();
                    return true;
                }
                performClick();
                return true;
            }
            if (event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                return true;
            }
            return super.onTouchEvent(event);
        }
    }

    // ---------------------------------------------------------------- battery card

    private static final class BatteryCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private int percent = -1;
        private boolean charging;

        BatteryCard(Context context) {
            super(context);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }

        void refresh() {
            Context context = getContext();
            int pct = percent;
            boolean charge = charging;
            try {
                BatteryManager manager = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
                if (manager != null) {
                    int value = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                    if (value >= 0 && value <= 100) {
                        pct = value;
                    }
                    charge = manager.isCharging();
                }
            } catch (Exception ignored) {
                // Keep previous values.
            }
            if (pct < 0 || pct > 100) {
                pct = percent < 0 ? 100 : percent;
            }
            percent = pct;
            charging = charge;
            setContentDescription("Battery " + percent + " percent" + (charging ? ", charging" : ""));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Context context = getContext();
            drawCardBase(canvas, w, h, Ui.dp(context, 24), 0x66282B60, 0x3DFFFFFF,
                    Math.max(1f, Ui.dp(context, 0.8f)));
            if (percent < 0) {
                percent = 100;
            }
            float ringRadius = Math.min(h * 0.30f, w * 0.18f);
            float cx = Math.min(w * 0.28f, ringRadius + Ui.dp(context, 20));
            float cy = h / 2f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(Math.max(Ui.dp(context, 6), ringRadius * 0.24f));
            paint.setColor(0x33FFFFFF);
            canvas.drawCircle(cx, cy, ringRadius, paint);
            rect.set(cx - ringRadius, cy - ringRadius, cx + ringRadius, cy + ringRadius);
            paint.setColor(0xFF59E27B);
            canvas.drawArc(rect, -90, 360f * (percent / 100f), false, paint);
            paint.setStyle(Paint.Style.FILL);
            float batteryW = ringRadius * 0.46f;
            float batteryH = ringRadius * 0.78f;
            paint.setColor(0xFFFFFFFF);
            canvas.drawRoundRect(new RectF(cx - batteryW / 2, cy - batteryH / 2, cx + batteryW / 2, cy + batteryH / 2),
                    batteryW * 0.24f, batteryW * 0.24f, paint);
            canvas.drawRoundRect(new RectF(cx - batteryW * 0.22f, cy - batteryH / 2 - batteryW * 0.16f,
                    cx + batteryW * 0.22f, cy - batteryH / 2 + 1), batteryW * 0.12f, batteryW * 0.12f, paint);
            paint.setColor(0x66282B60);
            canvas.drawRoundRect(new RectF(cx - batteryW * 0.26f, cy - batteryH * 0.28f,
                    cx + batteryW * 0.26f, cy + batteryH * 0.28f), batteryW * 0.12f, batteryW * 0.12f, paint);

            float textX = cx + ringRadius + Ui.dp(context, 16);
            float available = w - textX - Ui.dp(context, 10);
            text.setTextAlign(Paint.Align.LEFT);
            text.setColor(0xFFFFFFFF);
            text.setTextSize(Math.min(Ui.dp(context, 30), Math.max(Ui.dp(context, 18), available * 0.28f)));
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            canvas.drawText(percent + "%", textX, cy + text.getTextSize() * 0.05f, text);
            text.setColor(0xCCFFFFFF);
            text.setTextSize(Ui.dp(context, 13));
            text.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            canvas.drawText("Battery", textX, cy + text.getTextSize() * 1.8f, text);
        }
    }

    // ---------------------------------------------------------------- quick tools card

    private final class QuickToolsCard extends LinearLayout {
        private final String[][] preferred = {
                {"com.android.camera2", "com.google.android.GoogleCamera", "org.lineageos.aperture", "com.android.camera"},
                {"com.android.calculator2", "com.google.android.calculator", "org.lineageos.calculator", "com.android.calculator"},
                {"com.android.documentsui", "com.google.android.documentsui", "org.lineageos.documentsui"},
                {"com.android.settings", "org.lineageos.lineagesettings"}
        };
        private final String[] labels = {"Camera", "Calculator", "Files", "Settings"};
        private final LinearLayout cells;
        private String signature = "";

        QuickToolsCard(Context context) {
            super(context);
            setOrientation(VERTICAL);
            setPadding(Ui.dp(context, 14), Ui.dp(context, 10), Ui.dp(context, 14), Ui.dp(context, 10));
            setBackground(Ui.roundedStroke(0xCCF1F2F7, Ui.dp(context, 24),
                    Math.max(1, Ui.dp(context, 0.8f)), 0x80FFFFFF));
            setClipToOutline(true);
            TextView title = Ui.semibold(context, "Quick Tools", 13.5f, 0xFF273145);
            title.setSingleLine(true);
            addView(title);
            cells = new LinearLayout(context);
            cells.setOrientation(HORIZONTAL);
            cells.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams cellsParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
            cellsParams.topMargin = Ui.dp(context, 4);
            addView(cells, cellsParams);
        }

        void resetSignature() {
            signature = "\u0000reset";
        }

        void refresh() {
            List<AppEntry> found = new ArrayList<>();
            StringBuilder sig = new StringBuilder();
            for (String[] packages : preferred) {
                AppEntry app = host.findInstalled(packages);
                if (app != null) {
                    found.add(app);
                    sig.append(app.key).append('|');
                }
            }
            if (sig.toString().equals(signature) && cells.getChildCount() > 0) {
                return;
            }
            signature = sig.toString();
            cells.removeAllViews();
            if (found.isEmpty()) {
                TextView empty = Ui.text(getContext(), "Open apps to add quick tools", 12f, 0xFF5A6272);
                cells.addView(empty);
                return;
            }
            Context context = getContext();
            for (int i = 0; i < found.size(); i++) {
                final AppEntry app = found.get(i);
                LinearLayout cell = new LinearLayout(context);
                cell.setOrientation(VERTICAL);
                cell.setGravity(Gravity.CENTER_HORIZONTAL);
                cell.setPadding(Ui.dp(context, 3), Ui.dp(context, 2), Ui.dp(context, 3), Ui.dp(context, 2));
                cell.setBackground(Ui.pressableTransparent(context, 14));
                cell.setClickable(true);
                cell.setFocusable(true);
                cell.setContentDescription("Open " + app.label);
                ImageView icon = new ImageView(context);
                icon.setImageDrawable(host.icons().iconFor(app));
                icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
                cell.addView(icon, new LinearLayout.LayoutParams(Ui.dp(context, 42), Ui.dp(context, 42)));
                TextView name = Ui.medium(context, app.label, 10.5f, 0xFF273145);
                name.setGravity(Gravity.CENTER);
                name.setMaxLines(1);
                name.setEllipsize(android.text.TextUtils.TruncateAt.END);
                name.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
                cell.addView(name);
                cell.setOnClickListener(v -> host.launchApp(app));
                cells.addView(cell, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            }
        }
    }

    // ---------------------------------------------------------------- photos card

    private final class PhotosCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clip = new Path();
        private final RectF rect = new RectF();

        PhotosCard(Context context) {
            super(context);
            setClickable(true);
            setFocusable(true);
            setContentDescription("Photos, choose wallpaper");
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setColor(0xFFFFFFFF);
            text.setShadowLayer(Ui.dp(context, 4), 0, Ui.dp(context, 1), 0xAA000000);
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Context context = getContext();
            float radius = Ui.dp(context, 24);
            rect.set(0, 0, w, h);
            clip.reset();
            clip.addRoundRect(rect, radius, radius, Path.Direction.CW);
            int save = canvas.save();
            canvas.clipPath(clip);
            host.drawCurrentWallpaper(canvas, w, h);
            paint.setShader(new LinearGradient(0, h * 0.45f, 0, h,
                    new int[]{0x00000000, 0xAA0B1524}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, h * 0.45f, w, h, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(0x55FFFFFF);
            paint.setStrokeWidth(Math.max(1f, Ui.dp(context, 0.8f)));
            rect.set(0.5f, 0.5f, w - 0.5f, h - 0.5f);
            canvas.drawRoundRect(rect, radius, radius, paint);
            canvas.restoreToCount(save);
            float pad = Ui.dp(context, 14);
            text.setTextAlign(Paint.Align.LEFT);
            text.setTextSize(Ui.dp(context, 15));
            canvas.drawText("Photos", pad, h - pad - Ui.dp(context, 2), text);
            text.setTextAlign(Paint.Align.RIGHT);
            text.setTextSize(Ui.dp(context, 12));
            canvas.drawText("View All ›", w - pad, h - pad - Ui.dp(context, 2), text);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                performClick();
                host.openWallpaperPicker();
                return true;
            }
            return super.onTouchEvent(event);
        }
    }

    // ---------------------------------------------------------------- storage card

    private final class StorageCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private long usedBytes;
        private long totalBytes;
        private int percent;

        StorageCard(Context context) {
            super(context);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }

        void refresh() {
            try {
                StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
                totalBytes = stat.getTotalBytes();
                long available = stat.getAvailableBytes();
                usedBytes = Math.max(0, totalBytes - available);
                percent = totalBytes > 0 ? Math.round(usedBytes * 100f / totalBytes) : 0;
            } catch (Exception ignored) {
                // Keep previous values.
            }
            Context context = getContext();
            setContentDescription("Storage " + percent + " percent used");
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Context context = getContext();
            drawCardBase(canvas, w, h, Ui.dp(context, 24), 0x66302E5E, 0x3DFFFFFF,
                    Math.max(1f, Ui.dp(context, 0.8f)));
            float pad = Ui.dp(context, 14);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFF5BA8FF);
            // Stacked storage glyph.
            float iconLeft = pad;
            float iconTop = pad + Ui.dp(context, 2);
            float iconW = Ui.dp(context, 22);
            paint.setColor(0xCCFFFFFF);
            canvas.drawRoundRect(new RectF(iconLeft, iconTop, iconLeft + iconW, iconTop + iconW * 0.22f),
                    iconW * 0.10f, iconW * 0.10f, paint);
            paint.setColor(0xFF7FC0FF);
            canvas.drawRoundRect(new RectF(iconLeft, iconTop + iconW * 0.28f, iconLeft + iconW, iconTop + iconW * 0.50f),
                    iconW * 0.10f, iconW * 0.10f, paint);
            paint.setColor(0xFFB8DCFF);
            canvas.drawRoundRect(new RectF(iconLeft, iconTop + iconW * 0.56f, iconLeft + iconW, iconTop + iconW * 0.78f),
                    iconW * 0.10f, iconW * 0.10f, paint);
            text.setTextAlign(Paint.Align.LEFT);
            text.setColor(0xFFFFFFFF);
            text.setTextSize(Ui.dp(context, 13.5f));
            canvas.drawText("Storage", pad + iconW + Ui.dp(context, 8), pad + Ui.dp(context, 15), text);
            text.setTextSize(Ui.dp(context, 12f));
            text.setColor(0xCCFFFFFF);
            String used = Formatter.formatFileSize(context, usedBytes);
            String total = Formatter.formatFileSize(context, totalBytes);
            canvas.drawText(used + " / " + total, pad, h * 0.54f, text);
            float barTop = h * 0.63f;
            float barHeight = Ui.dp(context, 8);
            rect.set(pad, barTop, w - pad, barTop + barHeight);
            paint.setColor(0x44FFFFFF);
            canvas.drawRoundRect(rect, barHeight / 2f, barHeight / 2f, paint);
            float fillWidth = (w - pad * 2f) * (percent / 100f);
            if (fillWidth > 0) {
                rect.set(pad, barTop, pad + Math.max(barHeight, fillWidth), barTop + barHeight);
                paint.setColor(0xFF4C9AFF);
                canvas.drawRoundRect(rect, barHeight / 2f, barHeight / 2f, paint);
            }
            text.setTextAlign(Paint.Align.RIGHT);
            text.setColor(0xFFFFFFFF);
            text.setTextSize(Ui.dp(context, 12f));
            canvas.drawText(percent + "%", w - pad, barTop - Ui.dp(context, 6), text);
        }
    }

    // ---------------------------------------------------------------- recents card

    private final class RecentsCard extends LinearLayout {
        private final LinearLayout cells;
        private String signature = "";

        RecentsCard(Context context) {
            super(context);
            setOrientation(VERTICAL);
            setPadding(Ui.dp(context, 14), Ui.dp(context, 10), Ui.dp(context, 14), Ui.dp(context, 10));
            setBackground(Ui.roundedStroke(0x66FFFFFF, Ui.dp(context, 24),
                    Math.max(1, Ui.dp(context, 0.8f)), 0x59FFFFFF));
            setClipToOutline(true);
            LinearLayout header = new LinearLayout(context);
            header.setOrientation(HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            TextView title = Ui.semibold(context, "Recent Apps", 13.5f, 0xFF20293A);
            header.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView more = Ui.medium(context, "›", 20f, 0xFF394458);
            more.setPadding(Ui.dp(context, 10), 0, Ui.dp(context, 2), 0);
            more.setContentDescription("Open App Library");
            more.setClickable(true);
            more.setOnClickListener(v -> host.openLibrary());
            header.addView(more);
            addView(header);
            cells = new LinearLayout(context);
            cells.setOrientation(HORIZONTAL);
            cells.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams cellsParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
            cellsParams.topMargin = Ui.dp(context, 4);
            addView(cells, cellsParams);
        }

        void resetSignature() {
            signature = "\u0000reset";
        }

        void refresh() {
            List<AppEntry> recent = host.recentApps(4);
            StringBuilder sig = new StringBuilder();
            for (AppEntry app : recent) {
                sig.append(app.key).append('|');
            }
            if (sig.toString().equals(signature) && cells.getChildCount() > 0) {
                return;
            }
            signature = sig.toString();
            cells.removeAllViews();
            Context context = getContext();
            if (recent.isEmpty()) {
                TextView empty = Ui.text(context, "Apps you open appear here", 12f, 0xFF4C5668);
                cells.addView(empty);
                return;
            }
            for (int i = 0; i < recent.size(); i++) {
                final AppEntry app = recent.get(i);
                LinearLayout cell = new LinearLayout(context);
                cell.setOrientation(VERTICAL);
                cell.setGravity(Gravity.CENTER_HORIZONTAL);
                cell.setPadding(Ui.dp(context, 3), Ui.dp(context, 2), Ui.dp(context, 3), Ui.dp(context, 2));
                cell.setBackground(Ui.pressableTransparent(context, 14));
                cell.setClickable(true);
                cell.setFocusable(true);
                cell.setContentDescription("Open " + app.label);
                ImageView icon = new ImageView(context);
                icon.setImageDrawable(host.icons().iconFor(app));
                icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
                cell.addView(icon, new LinearLayout.LayoutParams(Ui.dp(context, 44), Ui.dp(context, 44)));
                TextView name = Ui.medium(context, app.label, 10.5f, 0xFF20293A);
                name.setGravity(Gravity.CENTER);
                name.setMaxLines(1);
                name.setEllipsize(android.text.TextUtils.TruncateAt.END);
                name.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
                cell.addView(name);
                cell.setOnClickListener(v -> host.launchApp(app));
                cells.addView(cell, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            }
        }
    }
}
