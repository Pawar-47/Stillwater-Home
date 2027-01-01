package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import app.tabletlauncher.data.WeatherRepository;

/** Compact Home widget row matching the reference: Clock, Weather, Calendar and Photos. */
public final class HomeWidgetStrip extends LinearLayout {
    public interface Host {
        void drawCurrentWallpaper(Canvas canvas, float width, float height);

        void openWallpaperPicker();

        void requestWeatherRefresh();
    }

    private final Host host;
    private WeatherRepository.Weather weather;
    private boolean wide;
    private ClockCard clockCard;
    private WeatherCard weatherCard;
    private CalendarCard calendarCard;
    private PhotosCard photosCard;

    public HomeWidgetStrip(Context context, Host host) {
        super(context);
        this.host = host;
        setOrientation(VERTICAL);
        setClipChildren(false);
        setClipToPadding(false);
        weather = WeatherRepository.cached(context);
        wide = isWide();
        rebuild();
    }

    private boolean isWide() {
        return getResources().getDisplayMetrics().widthPixels / Ui.density(getContext()) >= 600;
    }

    public void updateConfiguration() {
        boolean shouldWide = isWide();
        if (shouldWide != wide || getChildCount() == 0) {
            wide = shouldWide;
            rebuild();
        }
    }

    private void rebuild() {
        removeAllViews();
        Context context = getContext();
        clockCard = new ClockCard(context);
        weatherCard = new WeatherCard(context, weather);
        calendarCard = new CalendarCard(context);
        photosCard = new PhotosCard(context);
        if (wide) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            addCard(row, clockCard, 0.95f, 190);
            addCard(row, weatherCard, 1.85f, 190);
            addCard(row, calendarCard, 1.05f, 190);
            addCard(row, photosCard, 1.30f, 190);
            addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        } else {
            LinearLayout row1 = new LinearLayout(context);
            row1.setOrientation(HORIZONTAL);
            addCard(row1, clockCard, 1.0f, 128);
            addCard(row1, weatherCard, 1.65f, 128);
            addView(row1, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            LinearLayout row2 = new LinearLayout(context);
            row2.setOrientation(HORIZONTAL);
            addCard(row2, calendarCard, 1.15f, 120);
            addCard(row2, photosCard, 1.0f, 120);
            addView(row2, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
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

    private static final class ClockCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        ClockCard(Context context) {
            super(context);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            refresh();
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
            drawRoundedCard(canvas, w, h, radius, 0xE8ECF2FC, 0x80FFFFFF, Math.max(1f, Ui.dp(context, 0.8f)));
            float cx = w / 2f;
            float cy = h / 2f;
            float face = Math.min(w, h) * 0.43f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFF8FAFE);
            canvas.drawCircle(cx, cy, face, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.2f, face * 0.02f));
            paint.setColor(0xFFBCC8DE);
            canvas.drawCircle(cx, cy, face, paint);
            paint.setColor(0xFF121826);
            paint.setStrokeCap(Paint.Cap.ROUND);
            for (int i = 0; i < 60; i++) {
                int save = canvas.save();
                canvas.rotate(i * 6f, cx, cy);
                if (i % 5 == 0) {
                    paint.setStrokeWidth(Math.max(1.4f, face * 0.028f));
                    paint.setColor(0xFF121826);
                    canvas.drawLine(cx, cy - face * 0.93f, cx, cy - face * 0.82f, paint);
                } else {
                    paint.setStrokeWidth(Math.max(1f, face * 0.012f));
                    paint.setColor(0xFF9AA6BC);
                    canvas.drawLine(cx, cy - face * 0.95f, cx, cy - face * 0.89f, paint);
                }
                canvas.restoreToCount(save);
            }
            textPaint.setColor(0xFF121826);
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
            paint.setColor(0xFF121826);
            paint.setStrokeWidth(Math.max(2.2f, face * 0.075f));
            canvas.drawLine(cx, cy, cx, cy - face * 0.45f, paint);
            canvas.restoreToCount(save);
            save = canvas.save();
            canvas.rotate(-minuteAngle, cx, cy);
            paint.setColor(0xFF121826);
            paint.setStrokeWidth(Math.max(1.8f, face * 0.052f));
            canvas.drawLine(cx, cy, cx, cy - face * 0.66f, paint);
            canvas.restoreToCount(save);
            save = canvas.save();
            canvas.rotate(-secondAngle, cx, cy);
            paint.setColor(0xFFE53935);
            paint.setStrokeWidth(Math.max(1.2f, face * 0.024f));
            canvas.drawLine(cx, cy + face * 0.12f, cx, cy - face * 0.72f, paint);
            canvas.restoreToCount(save);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFE53935);
            canvas.drawCircle(cx, cy, Math.max(2f, face * 0.055f), paint);
        }
    }

    // ---------------------------------------------------------------- weather widget

    private final class WeatherCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path cloud = new Path();
        private WeatherRepository.Weather data;

        WeatherCard(Context context, WeatherRepository.Weather initial) {
            super(context);
            data = initial;
            setClickable(true);
            setFocusable(true);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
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
                        + ", low " + Math.round(data.lowC));
            }
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                performClick();
                host.requestWeatherRefresh();
                return true;
            }
            return super.onTouchEvent(event);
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
            paint.setShader(new LinearGradient(0, 0, w, h,
                    new int[]{0xFF2E55D4, 0xFF4A7CEF}, null, Shader.TileMode.CLAMP));
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, Ui.dp(context, 0.8f)));
            paint.setColor(0x40FFFFFF);
            rect.set(0.5f, 0.5f, w - 0.5f, h - 0.5f);
            canvas.drawRoundRect(rect, radius, radius, paint);

            float pad = Ui.dp(context, 14);
            text.setTextAlign(Paint.Align.LEFT);
            if (data == null) {
                text.setColor(0xFFFFFFFF);
                text.setTextSize(Ui.dp(context, 13f));
                canvas.drawText("Weather", pad, pad + Ui.dp(context, 15), text);
                text.setTextSize(Ui.dp(context, 30f));
                canvas.drawText("--°", pad, pad + Ui.dp(context, 48), text);
                text.setColor(0xCCFFFFFF);
                text.setTextSize(Ui.dp(context, 11f));
                canvas.drawText("Tap to update", pad, pad + Ui.dp(context, 66), text);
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
            text.setTextSize(Ui.dp(context, 31f));
            text.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            canvas.drawText(Math.round(data.temperatureC) + "°", pad, pad + Ui.dp(context, 49), text);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setColor(0xE6FFFFFF);
            text.setTextSize(Ui.dp(context, 11.5f));
            String condition = data.condition == null || data.condition.isEmpty() ? "Local Weather" : data.condition;
            canvas.drawText(TextUtils.ellipsize(condition, new android.text.TextPaint(text), maxCityWidth,
                    TextUtils.TruncateAt.END).toString(), pad, pad + Ui.dp(context, 66), text);
            text.setColor(0xCCFFFFFF);
            text.setTextSize(Ui.dp(context, 10.5f));
            canvas.drawText("H:" + Math.round(data.highC) + "° L:" + Math.round(data.lowC) + "°",
                    pad, pad + Ui.dp(context, 82), text);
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

    private static final class CalendarCard extends View {
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);

        CalendarCard(Context context) {
            super(context);
            refresh();
        }

        void refresh() {
            Calendar now = Calendar.getInstance();
            String weekday = new SimpleDateFormat("EEE", Locale.getDefault()).format(now.getTime()).replace(".", "");
            String full = new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now.getTime());
            setContentDescription(full + ". No more events today.");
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
            drawRoundedCard(canvas, w, h, Ui.dp(context, 24), 0xEBF2F3F8, 0x80FFFFFF,
                    Math.max(1f, Ui.dp(context, 0.8f)));
            Calendar now = Calendar.getInstance();
            float pad = Ui.dp(context, 15);
            text.setTextAlign(Paint.Align.LEFT);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setColor(0xFFE5332A);
            text.setTextSize(Ui.dp(context, 13.5f));
            String weekday = new SimpleDateFormat("EEE", Locale.getDefault()).format(now.getTime()).replace(".", "");
            canvas.drawText(weekday, pad, pad + Ui.dp(context, 14), text);
            text.setColor(0xFF1B2230);
            text.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            text.setTextSize(Ui.dp(context, 45f));
            canvas.drawText(String.valueOf(now.get(Calendar.DAY_OF_MONTH)), pad, pad + Ui.dp(context, 60), text);
            text.setColor(0xFF6A7282);
            text.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            text.setTextSize(Ui.dp(context, 11f));
            String note = "No more events today";
            float available = w - pad * 2;
            float size = Ui.dp(context, 11f);
            text.setTextSize(size);
            while (text.measureText(note) > available && size > Ui.dp(context, 8)) {
                size -= 0.8f;
                text.setTextSize(size);
            }
            canvas.drawText(TextUtils.ellipsize(note, new android.text.TextPaint(text), Math.max(10, available),
                    TextUtils.TruncateAt.END).toString(), pad, h - pad - Ui.dp(context, 4), text);
        }
    }

    // ---------------------------------------------------------------- photos widget

    private final class PhotosCard extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clip = new Path();
        private final RectF rect = new RectF();

        PhotosCard(Context context) {
            super(context);
            setClickable(true);
            setFocusable(true);
            setContentDescription("Photos, change wallpaper");
        }

        @Override
        public boolean performClick() {
            return super.performClick();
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
            host.drawCurrentWallpaper(canvas, w, h);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, Ui.dp(getContext(), 0.8f)));
            paint.setColor(0x55FFFFFF);
            rect.set(0.5f, 0.5f, w - 0.5f, h - 0.5f);
            canvas.drawRoundRect(rect, radius, radius, paint);
            canvas.restoreToCount(save);
        }
    }
}
