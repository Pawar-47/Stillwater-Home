package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.tabletlauncher.data.CalendarRepository;
import app.tabletlauncher.data.Prefs;
import app.tabletlauncher.data.WeatherRepository;

/**
 * Home widget row matching the reference: a live clock linked to the clock app, cached weather,
 * today's calendar events and a gallery photo. Cards follow the launcher theme and accent.
 */
public final class HomeWidgetStrip extends LinearLayout {
    public interface Host {
        void drawCurrentWallpaper(Canvas canvas, float width, float height);

        void openWallpaperPicker();

        void requestWeatherRefresh();

        void clockCardTapped();

        void calendarCardTapped();

        void photosCardTapped();

        void homeWidgetLongPressed(String cardId);

        boolean hasCalendarPermission();

        boolean hasPhotosPermission();
    }

    private final Host host;
    private WeatherRepository.Weather weather;
    private List<CalendarRepository.Event> events = new ArrayList<>();
    private Bitmap photo;
    private boolean dark;
    private int accent = Ui.ACCENT;
    private boolean wide;
    private Set<String> enabled = new HashSet<>();
    private float scale = 1f;
    private ClockCard clockCard;
    private WeatherCard weatherCard;
    private CalendarCard calendarCard;
    private PhotosCard photosCard;

    public HomeWidgetStrip(Context context, Host host) {
        super(context);
        this.host = host;
        dark = Ui.isDark(context);
        accent = Ui.accent(context);
        setOrientation(VERTICAL);
        setClipChildren(false);
        setClipToPadding(false);
        weather = WeatherRepository.cached(context);
        wide = isWide();
        readSettings();
        rebuild();
    }

    private void readSettings() {
        Prefs prefs = new Prefs(getContext());
        enabled = prefs.homeWidgetCards();
        scale = prefs.homeWidgetScale();
    }

    private boolean isWide() {
        return getResources().getDisplayMetrics().widthPixels / Ui.density(getContext()) >= 600;
    }

    public void updateConfiguration() {
        boolean shouldWide = isWide();
        boolean shouldDark = Ui.isDark(getContext());
        int shouldAccent = Ui.accent(getContext());
        Prefs prefs = new Prefs(getContext());
        Set<String> shouldEnabled = prefs.homeWidgetCards();
        float shouldScale = prefs.homeWidgetScale();
        if (shouldWide != wide || shouldDark != dark || shouldAccent != accent
                || shouldScale != scale || !shouldEnabled.equals(enabled)
                || getChildCount() == 0) {
            wide = shouldWide;
            dark = shouldDark;
            accent = shouldAccent;
            enabled = shouldEnabled;
            scale = shouldScale;
            rebuild();
        }
    }

    public void setPalette(boolean isDark, int accentColor) {
        if (dark == isDark && accent == accentColor) {
            return;
        }
        dark = isDark;
        accent = accentColor;
        if (clockCard != null) {
            clockCard.invalidate();
        }
        if (calendarCard != null) {
            calendarCard.refresh();
        }
        if (weatherCard != null) {
            weatherCard.invalidate();
        }
        if (photosCard != null) {
            photosCard.invalidate();
        }
    }

    private void rebuild() {
        removeAllViews();
        Context context = getContext();
        clockCard = enabled.contains("clock") ? new ClockCard(context) : null;
        weatherCard = enabled.contains("weather") ? new WeatherCard(context, weather) : null;
        calendarCard = enabled.contains("calendar") ? new CalendarCard(context) : null;
        photosCard = enabled.contains("photos") ? new PhotosCard(context) : null;
        if (wide) {
            int heightDp = Math.round(getResources().getDisplayMetrics().heightPixels
                    / Ui.density(context));
            int baseHeight = Math.max(152, Math.min(190, Math.round(heightDp * 0.236f)));
            int cardHeightDp = Math.max(110, Math.round(baseHeight * scale));
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            boolean any = false;
            if (clockCard != null) {
                addCard(row, clockCard, 0.95f, cardHeightDp);
                any = true;
            }
            if (weatherCard != null) {
                addCard(row, weatherCard, 1.85f, cardHeightDp);
                any = true;
            }
            if (calendarCard != null) {
                addCard(row, calendarCard, 1.05f, cardHeightDp);
                any = true;
            }
            if (photosCard != null) {
                addCard(row, photosCard, 1.30f, cardHeightDp);
                any = true;
            }
            if (any) {
                addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            }
        } else {
            int firstRowHeight = Math.max(96, Math.round(128 * scale));
            int secondRowHeight = Math.max(92, Math.round(120 * scale));
            if (clockCard != null || weatherCard != null) {
                LinearLayout row1 = new LinearLayout(context);
                row1.setOrientation(HORIZONTAL);
                if (clockCard != null) {
                    addCard(row1, clockCard, 1.0f, firstRowHeight);
                }
                if (weatherCard != null) {
                    addCard(row1, weatherCard, 1.65f, firstRowHeight);
                }
                addView(row1, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            }
            if (calendarCard != null || photosCard != null) {
                LinearLayout row2 = new LinearLayout(context);
                row2.setOrientation(HORIZONTAL);
                if (calendarCard != null) {
                    addCard(row2, calendarCard, 1.15f, secondRowHeight);
                }
                if (photosCard != null) {
                    addCard(row2, photosCard, 1.0f, secondRowHeight);
                }
                addView(row2, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            }
        }
    }

    private void addCard(LinearLayout row, View card, float weight, int heightDp) {
        Context context = getContext();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, Ui.dp(context, heightDp), weight);
        params.setMargins(Ui.dp(context, 5), Ui.dp(context, 4), Ui.dp(context, 5), Ui.dp(context, 4));
        row.addView(card, params);
    }

    public void setWeather(WeatherRepository.Weather updated) {
        weather = updated;
        if (weatherCard != null) {
            weatherCard.setWeather(updated);
        }
    }

    public void setCalendarEvents(List<CalendarRepository.Event> updated) {
        events = updated == null ? new ArrayList<>() : new ArrayList<>(updated);
        if (calendarCard != null) {
            calendarCard.refresh();
        }
    }

    public void setPhoto(Bitmap bitmap) {
        photo = bitmap;
        if (photosCard != null) {
            photosCard.invalidate();
        }
    }

    public void refreshIcons() {
        refreshDynamic();
    }

    public void refreshDynamic() {
        if (clockCard != null) {
            clockCard.refresh();
        }
        if (calendarCard != null) {
            calendarCard.refresh();
        }
        if (weatherCard != null) {
            weatherCard.invalidate();
        }
        if (photosCard != null) {
            photosCard.updateDescription();
            photosCard.invalidate();
        }
    }

    private static void drawRoundedCard(Canvas canvas, float w, float h, float radius, int fill, int stroke, float strokeWidth) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        RectF rect = new RectF(0, 0, w, h);
        paint.setColor(fill);
        canvas.drawRoundRect(rect, radius, radius, paint);
        if (strokeWidth > 0) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokeWidth);
            paint.setColor(stroke);
            rect.inset(strokeWidth / 2f, strokeWidth / 2f);
            canvas.drawRoundRect(rect, radius, radius, paint);
        }
    }

    // ---------------------------------------------------------------- clock widget

    private final class ClockCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Runnable ticker = new Runnable() {
            @Override
            public void run() {
                refresh();
                long delay = 1000L - (System.currentTimeMillis() % 1000L);
                handler.postDelayed(this, Math.max(100L, delay));
            }
        };
        private boolean ticking;

        ClockCard(Context context) {
            super(context);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            setClickable(true);
            setFocusable(true);
            setLongClickable(true);
            setOnClickListener(v -> host.clockCardTapped());
            setOnLongClickListener(v -> {
                v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                host.homeWidgetLongPressed("clock");
                return true;
            });
            refresh();
        }

        void refresh() {
            String time = new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date());
            setContentDescription("Clock, " + time + ". Open clock app.");
            invalidate();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            startTicker();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopTicker();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            if (visibility == VISIBLE) {
                startTicker();
            } else {
                stopTicker();
            }
        }

        private void startTicker() {
            if (ticking) {
                return;
            }
            ticking = true;
            handler.postDelayed(ticker, 250L);
        }

        private void stopTicker() {
            ticking = false;
            handler.removeCallbacks(ticker);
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
            int cardFill = dark ? 0xE61E2230 : 0xE8ECF2FC;
            int cardStroke = dark ? 0x33FFFFFF : 0x80FFFFFF;
            drawRoundedCard(canvas, w, h, radius, cardFill, cardStroke, Math.max(1f, Ui.dp(context, 0.8f)));
            float cx = w / 2f;
            float cy = h / 2f;
            float face = Math.min(w, h) * 0.43f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xFF2B3145 : 0xFFF8FAFE);
            canvas.drawCircle(cx, cy, face, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.2f, face * 0.02f));
            paint.setColor(dark ? 0xFF4C587A : 0xFFBCC8DE);
            canvas.drawCircle(cx, cy, face, paint);
            paint.setStrokeCap(Paint.Cap.ROUND);
            int ink = dark ? 0xFFF3F6FF : 0xFF121826;
            int softTick = dark ? 0xFF8290B2 : 0xFF9AA6BC;
            for (int i = 0; i < 60; i++) {
                int save = canvas.save();
                canvas.rotate(i * 6f, cx, cy);
                if (i % 5 == 0) {
                    paint.setStrokeWidth(Math.max(1.4f, face * 0.028f));
                    paint.setColor(ink);
                    canvas.drawLine(cx, cy - face * 0.93f, cx, cy - face * 0.82f, paint);
                } else {
                    paint.setStrokeWidth(Math.max(1f, face * 0.012f));
                    paint.setColor(softTick);
                    canvas.drawLine(cx, cy - face * 0.95f, cx, cy - face * 0.89f, paint);
                }
                canvas.restoreToCount(save);
            }
            textPaint.setColor(ink);
            textPaint.setTextSize(face * 0.22f);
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
            paint.setColor(ink);
            paint.setStrokeWidth(Math.max(2.2f, face * 0.075f));
            canvas.drawLine(cx, cy, cx, cy - face * 0.45f, paint);
            canvas.restoreToCount(save);
            save = canvas.save();
            canvas.rotate(-minuteAngle, cx, cy);
            paint.setColor(ink);
            paint.setStrokeWidth(Math.max(1.8f, face * 0.052f));
            canvas.drawLine(cx, cy, cx, cy - face * 0.66f, paint);
            canvas.restoreToCount(save);
            save = canvas.save();
            canvas.rotate(-secondAngle, cx, cy);
            paint.setColor(accent);
            paint.setStrokeWidth(Math.max(1.2f, face * 0.024f));
            canvas.drawLine(cx, cy + face * 0.12f, cx, cy - face * 0.72f, paint);
            canvas.restoreToCount(save);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(accent);
            canvas.drawCircle(cx, cy, Math.max(2f, face * 0.055f), paint);
        }
    }

    // ---------------------------------------------------------------- weather widget

    private final class WeatherCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private WeatherRepository.Weather data;

        WeatherCard(Context context, WeatherRepository.Weather initial) {
            super(context);
            data = initial;
            setClickable(true);
            setFocusable(true);
            setLongClickable(true);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            setOnClickListener(v -> host.requestWeatherRefresh());
            setOnLongClickListener(v -> {
                v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                host.homeWidgetLongPressed("weather");
                return true;
            });
            updateDescription();
        }

        void setWeather(WeatherRepository.Weather updated) {
            data = updated;
            updateDescription();
            invalidate();
        }

        private void updateDescription() {
            if (data == null) {
                setContentDescription("Weather, tap to update");
            } else {
                setContentDescription("Weather in " + data.city + ", " + Math.round(data.temperatureC)
                        + " degrees, " + data.condition + ", high " + Math.round(data.highC)
                        + ", low " + Math.round(data.lowC) + ". Tap to update.");
            }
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
            int topColor = Ui.mix(0xFF2E55D4, accent, 0.22f);
            int bottomColor = Ui.mix(0xFF4A7CEF, Ui.lighten(accent, 0.15f), 0.22f);
            if (dark) {
                topColor = Ui.darken(topColor, 0.12f);
                bottomColor = Ui.darken(bottomColor, 0.06f);
            }
            paint.setShader(new LinearGradient(0, 0, w, h,
                    new int[]{topColor, bottomColor}, null, Shader.TileMode.CLAMP));
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, Ui.dp(context, 0.8f)));
            paint.setColor(0x40FFFFFF);
            rect.set(0.5f, 0.5f, w - 0.5f, h - 0.5f);
            canvas.drawRoundRect(rect, radius, radius, paint);

            float pad = Ui.dp(context, 14);
            float scale = Math.min(1f, h / Ui.dp(context, 172f));
            text.setTextAlign(Paint.Align.LEFT);
            if (data == null) {
                text.setColor(0xFFFFFFFF);
                text.setTextSize(Ui.dp(context, 13f) * Math.max(0.85f, scale));
                canvas.drawText("Weather", pad, pad + Ui.dp(context, 15), text);
                text.setTextSize(Ui.dp(context, 30f) * Math.max(0.8f, scale));
                canvas.drawText("--°", pad, pad + Ui.dp(context, 48) * Math.max(0.85f, scale), text);
                text.setColor(0xCCFFFFFF);
                text.setTextSize(Ui.dp(context, 11f));
                canvas.drawText("Tap to update", pad, pad + Ui.dp(context, 66) * Math.max(0.85f, scale), text);
                drawWeatherGlyph(canvas, w - pad - Ui.dp(context, 18), pad + Ui.dp(context, 22),
                        Ui.dp(context, 18), 1);
                return;
            }
            String city = data.city == null || data.city.isEmpty() ? "Local" : data.city;
            float maxCityWidth = w - pad * 2 - Ui.dp(context, 46);
            float citySize = Ui.dp(context, 14f);
            text.setTextSize(citySize);
            while (text.measureText(city) > maxCityWidth && citySize > Ui.dp(context, 9)) {
                citySize -= 1f;
                text.setTextSize(citySize);
            }
            text.setColor(0xFFFFFFFF);
            canvas.drawText(TextUtils.ellipsize(city, new android.text.TextPaint(text), maxCityWidth,
                    TextUtils.TruncateAt.END).toString(), pad, pad + Ui.dp(context, 15), text);
            text.setTextSize(Ui.dp(context, 31f) * Math.max(0.82f, scale));
            text.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            canvas.drawText(Math.round(data.temperatureC) + "°", pad, pad + Ui.dp(context, 49) * Math.max(0.85f, scale), text);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setColor(0xE6FFFFFF);
            text.setTextSize(Ui.dp(context, 11.5f));
            String condition = data.condition == null || data.condition.isEmpty() ? "Local Weather" : data.condition;
            canvas.drawText(TextUtils.ellipsize(condition, new android.text.TextPaint(text), maxCityWidth,
                    TextUtils.TruncateAt.END).toString(), pad, pad + Ui.dp(context, 66) * Math.max(0.85f, scale), text);
            text.setColor(0xCCFFFFFF);
            text.setTextSize(Ui.dp(context, 10.5f));
            canvas.drawText("H:" + Math.round(data.highC) + "° L:" + Math.round(data.lowC) + "°",
                    pad, pad + Ui.dp(context, 82) * Math.max(0.85f, scale), text);
            drawWeatherGlyph(canvas, w - pad - Ui.dp(context, 20), pad + Ui.dp(context, 22),
                    Ui.dp(context, 19), data.code);
        }

        private void drawWeatherGlyph(Canvas canvas, float cx, float cy, float size, int code) {
            boolean rainy = (code >= 51 && code <= 67) || (code >= 80 && code <= 82) || code >= 95;
            boolean snowy = (code >= 71 && code <= 77) || code == 85 || code == 86;
            boolean cloudy = code == 2 || code == 3 || code == 45 || code == 48 || rainy || snowy;
            boolean sunOnly = !cloudy || code == 2;
            if (sunOnly) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0xFFFFD447);
                canvas.drawCircle(cx + (cloudy ? size * 0.30f : 0),
                        cy - (cloudy ? size * 0.26f : 0), size * 0.48f, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeWidth(Math.max(1.4f, size * 0.13f));
                canvas.drawCircle(cx + (cloudy ? size * 0.30f : 0),
                        cy - (cloudy ? size * 0.26f : 0), size * 0.68f, paint);
                for (int i = 0; i < 8; i++) {
                    double angle = Math.PI * i / 4.0;
                    float ox = cloudy ? size * 0.30f : 0;
                    float oy = cloudy ? -size * 0.26f : 0;
                    canvas.drawLine(cx + ox + (float) Math.cos(angle) * size * 0.82f,
                            cy + oy + (float) Math.sin(angle) * size * 0.82f,
                            cx + ox + (float) Math.cos(angle) * size * 1.02f,
                            cy + oy + (float) Math.sin(angle) * size * 1.02f, paint);
                }
            }
            if (cloudy) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0xFFF4F7FF);
                float left = cx - size * 0.95f;
                float top = cy - size * 0.10f;
                rect.set(left, top, cx + size * 0.75f, top + size * 0.68f);
                canvas.drawRoundRect(rect, size * 0.34f, size * 0.34f, paint);
                canvas.drawCircle(cx - size * 0.42f, top + size * 0.10f, size * 0.40f, paint);
                canvas.drawCircle(cx + size * 0.10f, top - size * 0.04f, size * 0.48f, paint);
            }
            if (rainy || snowy) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0xFFBFE3FF);
                for (int i = -1; i <= 1; i++) {
                    if (snowy) {
                        canvas.drawCircle(cx + i * size * 0.42f, cy + size * 0.84f, size * 0.11f, paint);
                    } else {
                        canvas.drawRoundRect(new RectF(cx + i * size * 0.42f - size * 0.06f,
                                cy + size * 0.62f, cx + i * size * 0.42f + size * 0.06f,
                                cy + size * 1.02f), size * 0.06f, size * 0.06f, paint);
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- calendar widget

    private final class CalendarCard extends View {
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);

        CalendarCard(Context context) {
            super(context);
            setClickable(true);
            setFocusable(true);
            setLongClickable(true);
            setOnClickListener(v -> host.calendarCardTapped());
            setOnLongClickListener(v -> {
                v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                host.homeWidgetLongPressed("calendar");
                return true;
            });
            refresh();
        }

        void refresh() {
            Calendar now = Calendar.getInstance();
            String full = new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now.getTime());
            String summary;
            if (!host.hasCalendarPermission()) {
                summary = "Tap to show today's events";
            } else if (events.isEmpty()) {
                summary = "No more events today";
            } else {
                CalendarRepository.Event first = events.get(0);
                summary = (first.allDay ? "All day" : formatTime(first.begin)) + ", " + first.title;
            }
            setContentDescription(full + ". " + summary + ". Open calendar.");
            invalidate();
        }

        private String formatTime(long millis) {
            return new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date(millis));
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
            int fill = dark ? 0xE61E2230 : 0xEBF2F3F8;
            int stroke = dark ? 0x33FFFFFF : 0x80FFFFFF;
            drawRoundedCard(canvas, w, h, radius, fill, stroke, Math.max(1f, Ui.dp(context, 0.8f)));
            Calendar now = Calendar.getInstance();
            float pad = Ui.dp(context, 15);
            text.setTextAlign(Paint.Align.LEFT);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setColor(accent);
            text.setTextSize(Ui.dp(context, 13.5f));
            String weekday = new SimpleDateFormat("EEE", Locale.getDefault()).format(now.getTime()).replace(".", "");
            canvas.drawText(weekday, pad, pad + Ui.dp(context, 14), text);
            text.setColor(dark ? 0xFFF3F6FF : 0xFF1B2230);
            text.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            text.setTextSize(Ui.dp(context, 45f));
            canvas.drawText(String.valueOf(now.get(Calendar.DAY_OF_MONTH)), pad, pad + Ui.dp(context, 60), text);
            float available = w - pad * 2;
            if (!host.hasCalendarPermission()) {
                drawHint(canvas, "Tap to allow calendar", pad, h - pad - Ui.dp(context, 4), available);
                return;
            }
            if (events.isEmpty()) {
                drawHint(canvas, "No more events today", pad, h - pad - Ui.dp(context, 4), available);
                return;
            }
            CalendarRepository.Event first = events.get(0);
            text.setColor(dark ? 0xFFB3BACB : 0xFF6A7282);
            text.setTextSize(Ui.dp(context, 10.5f));
            String when = first.allDay ? "All day" : formatTime(first.begin);
            if (events.size() > 1) {
                when = when + " · +" + (events.size() - 1);
            }
            float whenBase = h - pad - Ui.dp(context, 21);
            canvas.drawText(when, pad, whenBase, text);
            text.setColor(dark ? 0xFFF3F6FF : 0xFF1B2230);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            float titleSize = Ui.dp(context, 12.5f);
            text.setTextSize(titleSize);
            String title = first.title;
            while (text.measureText(title) > available && titleSize > Ui.dp(context, 9)) {
                titleSize -= 0.6f;
                text.setTextSize(titleSize);
            }
            canvas.drawText(TextUtils.ellipsize(title, new android.text.TextPaint(text), Math.max(10, available),
                    TextUtils.TruncateAt.END).toString(), pad, h - pad - Ui.dp(context, 4), text);
            dot.setColor(accent);
            canvas.drawCircle(w - pad - Ui.dp(context, 4), pad + Ui.dp(context, 10), Ui.dp(context, 3.6f), dot);
        }

        private void drawHint(Canvas canvas, String hint, float x, float baseline, float available) {
            text.setColor(dark ? 0xFFB3BACB : 0xFF6A7282);
            text.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            float size = Ui.dp(getContext(), 11f);
            text.setTextSize(size);
            while (text.measureText(hint) > available && size > Ui.dp(getContext(), 8)) {
                size -= 0.8f;
                text.setTextSize(size);
            }
            canvas.drawText(TextUtils.ellipsize(hint, new android.text.TextPaint(text), Math.max(10, available),
                    TextUtils.TruncateAt.END).toString(), x, baseline, text);
        }
    }

    // ---------------------------------------------------------------- photos widget

    private final class PhotosCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clip = new Path();
        private final RectF rect = new RectF();
        private final Rect src = new Rect();
        private final Rect dst = new Rect();

        PhotosCard(Context context) {
            super(context);
            setClickable(true);
            setFocusable(true);
            setLongClickable(true);
            setOnClickListener(v -> host.photosCardTapped());
            setOnLongClickListener(v -> {
                v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                host.homeWidgetLongPressed("photos");
                return true;
            });
            label.setColor(0xFFFFFFFF);
            label.setTextSize(Ui.dp(context, 12f));
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            label.setShadowLayer(4f, 0f, 1.2f, 0xCC000000);
            updateDescription();
        }

        void updateDescription() {
            StringBuilder text = new StringBuilder("Photos");
            if (!host.hasPhotosPermission()) {
                text.append(", tap to allow access to your latest photo");
            } else {
                text.append(", tap to open gallery");
            }
            text.append(". Long press for widget options.");
            setContentDescription(text.toString());
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float radius = Ui.dp(getContext(), 24);
            rect.set(0, 0, w, h);
            clip.reset();
            clip.addRoundRect(rect, radius, radius, Path.Direction.CW);
            int save = canvas.save();
            canvas.clipPath(clip);
            Bitmap bitmap = photo;
            if (bitmap != null && !bitmap.isRecycled()) {
                int bw = bitmap.getWidth();
                int bh = bitmap.getHeight();
                float viewAspect = w / h;
                float bitmapAspect = bw / (float) bh;
                int cw;
                int ch;
                if (bitmapAspect > viewAspect) {
                    ch = bh;
                    cw = Math.max(1, Math.round(bh * viewAspect));
                } else {
                    cw = bw;
                    ch = Math.max(1, Math.round(bw / viewAspect));
                }
                int left = (bw - cw) / 2;
                int top = (bh - ch) / 2;
                src.set(left, top, left + cw, top + ch);
                dst.set(0, 0, Math.round(w), Math.round(h));
                canvas.drawBitmap(bitmap, src, dst, paint);
            } else {
                host.drawCurrentWallpaper(canvas, w, h);
            }
            paint.setShader(new LinearGradient(0, h * 0.62f, 0, h,
                    new int[]{0x00000000, 0x8C000000}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, h * 0.62f, w, h, paint);
            paint.setShader(null);
            canvas.drawText("Photos", Ui.dp(getContext(), 13), h - Ui.dp(getContext(), 13), label);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, Ui.dp(getContext(), 0.8f)));
            paint.setColor(0x55FFFFFF);
            rect.set(0.5f, 0.5f, w - 0.5f, h - 0.5f);
            canvas.drawRoundRect(rect, radius, radius, paint);
            canvas.restoreToCount(save);
        }
    }
}
