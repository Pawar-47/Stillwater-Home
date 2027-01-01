package app.tabletlauncher.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.text.format.DateFormat;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Custom iPadOS-style status line: time and date on the left, connectivity and battery on the right. */
public final class StatusHeaderView extends View {
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint batteryFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint batteryStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wifiPath = new Path();
    private final RectF rect = new RectF();
    private boolean showClockDate = true;
    private int topInset;
    private int leftInset;
    private int rightInset;
    private int batteryPercent = 100;
    private boolean charging;
    private int networkKind; // 0 none, 1 wifi/ethernet, 2 cellular

    public StatusHeaderView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        textPaint.setColor(0xFFFFFFFF);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textPaint.setShadowLayer(Ui.dp(context, 2), 0, Ui.dp(context, 1), 0x99000000);
        textPaint.setTextSize(spToPx(context, 15f));
        iconPaint.setColor(0xFFFFFFFF);
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
        batteryStroke.setStyle(Paint.Style.STROKE);
        batteryStroke.setColor(0xFFFFFFFF);
        batteryFill.setStyle(Paint.Style.FILL);
        batteryFill.setColor(0xFFFFFFFF);
    }

    private static float spToPx(Context context, float sp) {
        return sp * context.getResources().getDisplayMetrics().scaledDensity;
    }

    public void setInsets(int left, int top, int right) {
        leftInset = left;
        topInset = top;
        rightInset = right;
        requestLayout();
        invalidate();
    }

    public void setShowClockDate(boolean show) {
        if (showClockDate != show) {
            showClockDate = show;
            refresh();
        }
    }

    public int headerHeight() {
        Context context = getContext();
        return topInset + Ui.dp(context, 40);
    }

    public void refresh() {
        Context context = getContext();
        Date now = new Date();
        String time = new SimpleDateFormat(DateFormat.is24HourFormat(context) ? "HH:mm" : "h:mm a",
                Locale.getDefault()).format(now);
        String date = new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now);
        String leftText = showClockDate ? time + "  " + date : "";

        int pct = batteryPercent;
        boolean isCharging = charging;
        try {
            BatteryManager batteryManager = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            if (batteryManager != null) {
                pct = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (pct < 0 || pct > 100) {
                    pct = 0;
                }
            }
        } catch (Exception ignored) {
            // Keep previous value.
        }
        batteryPercent = pct;
        charging = isCharging;
        networkKind = readNetworkKind(context);
        StringBuilder description = new StringBuilder();
        if (showClockDate) {
            description.append(time).append(", ").append(date).append(". ");
        }
        description.append("Battery ").append(batteryPercent).append(" percent");
        if (charging) {
            description.append(", charging");
        }
        if (networkKind == 1) {
            description.append(". Wi-Fi connected");
        } else if (networkKind == 2) {
            description.append(". Mobile data");
        }
        description.append(". Tap for Control Center, long press for recent apps.");
        setContentDescription(description.toString());
        lastLeftText = leftText;
        if (batteryPercent != lastDrawnPercent || networkKind != lastDrawnNetwork
                || !leftText.equals(lastDrawnLeft)) {
            lastDrawnPercent = batteryPercent;
            lastDrawnNetwork = networkKind;
            lastDrawnLeft = leftText;
            invalidate();
        }
    }

    private String lastLeftText = "";
    private String lastDrawnLeft = "";
    private int lastDrawnPercent = -1;
    private int lastDrawnNetwork = -1;

    public void setCharging(boolean value) {
        charging = value;
    }

    private static int readNetworkKind(Context context) {
        try {
            ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager == null) {
                return 0;
            }
            Network network = manager.getActiveNetwork();
            if (network == null) {
                return 0;
            }
            NetworkCapabilities capabilities = manager.getNetworkCapabilities(network);
            if (capabilities == null) {
                return 0;
            }
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                return 1;
            }
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                return 2;
            }
            if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return 1;
            }
        } catch (Exception ignored) {
            // No permission or unavailable service.
        }
        return 0;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = headerHeight();
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Context context = getContext();
        float density = Ui.density(context);
        float baseline = topInset + Ui.dp(context, 25);
        float left = leftInset + Ui.dp(context, 18);
        if (showClockDate) {
            String value = lastLeftText.isEmpty() ? buildLeftText(context) : lastLeftText;
            canvas.drawText(value, left, baseline, textPaint);
        }
        // Right cluster, from the right edge inward: percentage, battery, connectivity.
        float right = getWidth() - rightInset - Ui.dp(context, 18);
        String percentText = batteryPercent + "%";
        float percentSize = spToPx(context, 14f);
        Paint percentPaint = new Paint(textPaint);
        percentPaint.setTextSize(percentSize);
        percentPaint.setTextAlign(Paint.Align.RIGHT);
        float percentWidth = percentPaint.measureText(percentText);
        canvas.drawText(percentText, right, baseline - Ui.dp(context, 1), percentPaint);

        float batteryRight = right - percentWidth - Ui.dp(context, 6);
        float batteryHeight = Ui.dp(context, 12.5f);
        float batteryWidth = Ui.dp(context, 25f);
        float batteryLeft = batteryRight - batteryWidth;
        float batteryTop = baseline - Ui.dp(context, 13.5f);
        rect.set(batteryLeft, batteryTop, batteryRight, batteryTop + batteryHeight);
        batteryStroke.setStrokeWidth(Math.max(1.4f * density, 1.6f));
        float corner = batteryHeight * 0.34f;
        canvas.drawRoundRect(rect, corner, corner, batteryStroke);
        rect.set(batteryRight + Ui.dp(context, 0.8f), batteryTop + batteryHeight * 0.30f,
                batteryRight + Ui.dp(context, 2.8f), batteryTop + batteryHeight * 0.70f);
        batteryFill.setAlpha(235);
        canvas.drawRoundRect(rect, 2f, 2f, batteryFill);
        float inset = Math.max(2f * density, 2.4f);
        float available = batteryWidth - inset * 2f;
        float fillWidth = Math.max(0f, available * (batteryPercent / 100f));
        if (fillWidth > 0f) {
            rect.set(batteryLeft + inset, batteryTop + inset,
                    batteryLeft + inset + fillWidth, batteryTop + batteryHeight - inset);
            batteryFill.setAlpha(255);
            canvas.drawRoundRect(rect, corner * 0.55f, corner * 0.55f, batteryFill);
        }
        if (charging) {
            Paint bolt = new Paint(batteryFill);
            bolt.setColor(0xFF162635);
            bolt.setStyle(Paint.Style.FILL);
            float cx = batteryLeft + batteryWidth * 0.5f;
            float cy = batteryTop + batteryHeight * 0.5f;
            Path path = new Path();
            path.moveTo(cx + 1.6f * density, cy - 4.2f * density);
            path.lineTo(cx - 2.2f * density, cy + 0.5f * density);
            path.lineTo(cx + 0.2f * density, cy + 0.5f * density);
            path.lineTo(cx - 1.4f * density, cy + 4.2f * density);
            path.lineTo(cx + 2.4f * density, cy - 0.8f * density);
            path.lineTo(cx, cy - 0.8f * density);
            path.close();
            canvas.drawPath(path, bolt);
        }

        float iconX = batteryLeft - Ui.dp(context, 17);
        float iconCenterY = batteryTop + batteryHeight * 0.52f;
        if (networkKind == 2) {
            drawCellular(canvas, density, iconX, iconCenterY);
        } else {
            drawWifi(canvas, density, iconX, iconCenterY, networkKind == 1 ? 255 : 110);
        }
    }

    private String buildLeftText(Context context) {
        Date now = new Date();
        String time = new SimpleDateFormat(DateFormat.is24HourFormat(context) ? "HH:mm" : "h:mm a",
                Locale.getDefault()).format(now);
        String date = new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now);
        return time + "  " + date;
    }

    private void drawWifi(Canvas canvas, float density, float cx, float cy, int alpha) {
        iconPaint.setAlpha(alpha);
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setStrokeWidth(1.9f * density);
        float baseY = cy + 4.8f * density;
        for (int i = 0; i < 3; i++) {
            float radius = (3.6f + i * 4.1f) * density;
            wifiPath.reset();
            wifiPath.moveTo(cx - radius * 0.62f, baseY - radius * 0.28f);
            wifiPath.quadTo(cx, baseY - radius * 0.95f, cx + radius * 0.62f, baseY - radius * 0.28f);
            canvas.drawPath(wifiPath, iconPaint);
        }
        iconPaint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, baseY, 1.5f * density, iconPaint);
        iconPaint.setAlpha(255);
    }

    private void drawCellular(Canvas canvas, float density, float cx, float cy) {
        iconPaint.setStyle(Paint.Style.FILL);
        iconPaint.setAlpha(255);
        float barWidth = 2.6f * density;
        float gap = 1.4f * density;
        float startX = cx - (barWidth * 4f + gap * 3f) / 2f;
        float bottom = cy + 5f * density;
        for (int i = 0; i < 4; i++) {
            float barHeight = (3f + i * 2.4f) * density;
            rect.set(startX + i * (barWidth + gap), bottom - barHeight,
                    startX + i * (barWidth + gap) + barWidth, bottom);
            canvas.drawRoundRect(rect, 1.2f * density, 1.2f * density, iconPaint);
        }
    }
}
