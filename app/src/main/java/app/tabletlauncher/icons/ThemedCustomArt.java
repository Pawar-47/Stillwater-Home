package app.tabletlauncher.icons;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Original artwork for the Apple-inspired icon theme. Drawn on a 100 x 100 grid. */
final class ThemedCustomArt {
    private static final Paint P = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint Q = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF R = new RectF();
    private static final Path PATH = new Path();
    private static final float[] PETAL_COLORS = {
            0xFFFF3B30, 0xFFFF9500, 0xFFFFCC00, 0xFF34C759,
            0xFF32C7C7, 0xFF007AFF, 0xFF5856D6, 0xFFAF52DE
    };

    private ThemedCustomArt() {
    }

    static void draw(Canvas c, String name) {
        switch (name) {
            case "gallery":
                drawGallery(c);
                break;
            case "files":
                drawFiles(c);
                break;
            case "calendar":
                drawCalendar(c);
                break;
            case "clock":
                drawClock(c);
                break;
            case "calculator":
                drawCalculator(c);
                break;
            case "notes":
                drawNotes(c);
                break;
            case "chrome":
                drawChrome(c);
                break;
            case "youtube":
                drawYouTube(c);
                break;
            case "playstore":
                drawPlayStore(c);
                break;
            case "gmail":
                drawGmail(c);
                break;
            case "maps":
                drawMaps(c);
                break;
            case "drive":
                drawDrive(c);
                break;
            case "google":
                drawGoogle(c);
                break;
            case "compass":
                drawCompass(c);
                break;
            case "message":
                drawMessage(c);
                break;
            case "mail":
                drawMail(c);
                break;
            default:
                P.setStyle(Paint.Style.FILL);
                P.setColor(0xFF1C1D22);
                c.drawCircle(50, 50, 26, P);
                break;
        }
    }

    private static void drawGallery(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 8; i++) {
            P.setColor(PETAL_COLORS[i]);
            int save = c.save();
            c.rotate(i * 45f, 50, 50);
            R.set(50, 40, 86, 60);
            c.drawOval(R, P);
            c.restoreToCount(save);
        }
        P.setColor(0xFFFFFFFF);
        c.drawCircle(50, 50, 6.5f, P);
    }

    private static void drawFiles(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(0xFF58B5FF);
        c.drawRoundRect(new RectF(26, 26, 63, 46), 7, 7, P);
        P.setColor(0xFF2E96FF);
        c.drawRoundRect(new RectF(20, 36, 80, 78), 11, 11, P);
        Q.setStyle(Paint.Style.FILL);
        Q.setColor(0xFF1A7FE5);
        c.drawRoundRect(new RectF(20, 64, 80, 78), 11, 11, Q);
        P.setColor(0x4DFFFFFF);
        c.drawRoundRect(new RectF(26, 42, 74, 45), 2, 2, P);
    }

    private static void drawCalendar(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setTextAlign(Paint.Align.CENTER);
        P.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        Calendar now = Calendar.getInstance();
        String weekday = new SimpleDateFormat("EEE", Locale.getDefault()).format(now.getTime())
                .replace(".", "").toUpperCase(Locale.getDefault());
        if (weekday.length() > 3) {
            weekday = weekday.substring(0, 3);
        }
        P.setColor(0xFFE5332A);
        P.setTextSize(16f);
        c.drawText(weekday, 50, 33, P);
        P.setColor(0xFF1B1C20);
        P.setTextSize(47f);
        c.drawText(String.valueOf(now.get(Calendar.DAY_OF_MONTH)), 50, 77, P);
    }

    private static void drawClock(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(0xFF16171C);
        c.drawCircle(50, 50, 37, P);
        P.setColor(0xFFFFFFFF);
        P.setStrokeCap(Paint.Cap.ROUND);
        P.setStyle(Paint.Style.STROKE);
        P.setStrokeWidth(2.4f);
        for (int i = 0; i < 12; i++) {
            int save = c.save();
            c.rotate(i * 30f, 50, 50);
            c.drawLine(50, 17, 50, 22, P);
            c.restoreToCount(save);
        }
        P.setStrokeWidth(3.6f);
        c.drawLine(50, 50, 50, 29, P);
        c.drawLine(50, 50, 65, 58, P);
        P.setStyle(Paint.Style.FILL);
        P.setColor(0xFFFF9F0A);
        c.drawCircle(50, 50, 3.2f, P);
    }

    private static void drawCalculator(Canvas c) {
        drawCalcKey(c, 13, 13, 0xFF5A5C67, "+");
        drawCalcKey(c, 56, 13, 0xFF5A5C67, "-");
        drawCalcKey(c, 13, 56, 0xFF5A5C67, "x");
        drawCalcKey(c, 56, 56, 0xFF2F7BF6, "=");
    }

    private static void drawCalcKey(Canvas c, float left, float top, int color, String symbol) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(color);
        c.drawRoundRect(new RectF(left, top, left + 31, top + 31), 8, 8, P);
        Q.setStyle(Paint.Style.STROKE);
        Q.setColor(0xFFFFFFFF);
        Q.setStrokeWidth(3.6f);
        Q.setStrokeCap(Paint.Cap.ROUND);
        float cx = left + 15.5f;
        float cy = top + 15.5f;
        if ("+".equals(symbol)) {
            c.drawLine(cx - 7, cy, cx + 7, cy, Q);
            c.drawLine(cx, cy - 7, cx, cy + 7, Q);
        } else if ("-".equals(symbol)) {
            c.drawLine(cx - 7, cy, cx + 7, cy, Q);
        } else if ("x".equals(symbol)) {
            c.drawLine(cx - 6, cy - 6, cx + 6, cy + 6, Q);
            c.drawLine(cx + 6, cy - 6, cx - 6, cy + 6, Q);
        } else {
            c.drawLine(cx - 7, cy - 4, cx + 7, cy - 4, Q);
            c.drawLine(cx - 7, cy + 4, cx + 7, cy + 4, Q);
        }
    }

    private static void drawNotes(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(0xFFFFD43B);
        c.drawRect(0, 0, 100, 34, P);
        P.setColor(0x2A000000);
        c.drawRect(0, 34, 100, 35.5f, P);
        Q.setColor(0xFFE3E5EA);
        for (int i = 0; i < 3; i++) {
            c.drawRoundRect(new RectF(24, 48 + i * 13, 76, 50.5f + i * 13), 1.5f, 1.5f, Q);
        }
    }

    private static void drawChrome(Canvas c) {
        P.setStyle(Paint.Style.STROKE);
        P.setStrokeWidth(15f);
        P.setStrokeCap(Paint.Cap.BUTT);
        R.set(21, 21, 79, 79);
        P.setColor(0xFFEA4335);
        c.drawArc(R, 190, 105, false, P);
        P.setColor(0xFFFBBC05);
        c.drawArc(R, 295, 78, false, P);
        P.setColor(0xFF34A853);
        c.drawArc(R, 13, 177, false, P);
        P.setStyle(Paint.Style.FILL);
        P.setColor(0xFFFFFFFF);
        c.drawCircle(50, 50, 21, P);
        P.setColor(0xFF4285F4);
        c.drawCircle(50, 50, 15.5f, P);
    }

    private static void drawYouTube(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(0xFFEA2B2B);
        c.drawRoundRect(new RectF(16, 28, 84, 72), 13, 13, P);
        PATH.reset();
        PATH.moveTo(43, 39);
        PATH.lineTo(43, 61);
        PATH.lineTo(63, 50);
        PATH.close();
        Q.setColor(0xFFFFFFFF);
        c.drawPath(PATH, Q);
    }

    private static void drawPlayStore(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        // Clip to the outer triangle by filling the four colored pieces directly.
        Q.setColor(0xFF00A0FF);
        PATH.reset();
        PATH.moveTo(25, 20);
        PATH.lineTo(43, 50);
        PATH.lineTo(25, 80);
        PATH.close();
        c.drawPath(PATH, Q);
        Q.setColor(0xFF00E676);
        PATH.reset();
        PATH.moveTo(25, 20);
        PATH.lineTo(76, 50);
        PATH.lineTo(55, 51);
        PATH.lineTo(43, 50);
        PATH.close();
        c.drawPath(PATH, Q);
        Q.setColor(0xFFFF3A44);
        PATH.reset();
        PATH.moveTo(25, 80);
        PATH.lineTo(43, 50);
        PATH.lineTo(55, 49);
        PATH.lineTo(76, 50);
        PATH.close();
        c.drawPath(PATH, Q);
        Q.setColor(0xFFFFC900);
        PATH.reset();
        PATH.moveTo(43, 50);
        PATH.lineTo(55, 49);
        PATH.lineTo(76, 50);
        PATH.lineTo(55, 51);
        PATH.close();
        c.drawPath(PATH, Q);
    }

    private static void drawGmail(Canvas c) {
        Q.setStyle(Paint.Style.STROKE);
        Q.setStrokeWidth(10f);
        Q.setStrokeCap(Paint.Cap.ROUND);
        Q.setStrokeJoin(Paint.Join.ROUND);
        Q.setColor(0xFF4285F4);
        c.drawLine(22, 74, 22, 32, Q);
        Q.setColor(0xFF34A853);
        c.drawLine(78, 32, 78, 74, Q);
        Q.setColor(0xFFEA4335);
        PATH.reset();
        PATH.moveTo(22, 34);
        PATH.lineTo(50, 56);
        PATH.lineTo(78, 34);
        c.drawPath(PATH, Q);
        Q.setColor(0xFFFBBC05);
        c.drawLine(22, 70, 38, 54, Q);
        Q.setColor(0xFF4285F4);
        c.drawLine(78, 70, 62, 54, Q);
    }

    private static void drawMaps(Canvas c) {
        PATH.reset();
        PATH.addCircle(50, 41, 24, Path.Direction.CW);
        PATH.moveTo(27, 52);
        PATH.lineTo(50, 84);
        PATH.lineTo(73, 52);
        PATH.close();
        int save = c.save();
        c.clipPath(PATH);
        P.setStyle(Paint.Style.FILL);
        P.setColor(0xFF4285F4);
        c.drawRect(10, 10, 50, 50, P);
        P.setColor(0xFFEA4335);
        c.drawRect(50, 10, 90, 50, P);
        P.setColor(0xFFFBBC05);
        c.drawRect(10, 50, 50, 90, P);
        P.setColor(0xFF34A853);
        c.drawRect(50, 50, 90, 90, P);
        c.restoreToCount(save);
        P.setColor(0xFFFFFFFF);
        c.drawCircle(50, 41, 9, P);
        P.setColor(0xFF1A73E8);
        c.drawCircle(50, 41, 4.5f, P);
    }

    private static void drawDrive(Canvas c) {
        Q.setStyle(Paint.Style.STROKE);
        Q.setStrokeWidth(13f);
        Q.setStrokeCap(Paint.Cap.ROUND);
        Q.setStrokeJoin(Paint.Join.ROUND);
        Q.setColor(0xFF00AC47);
        c.drawLine(50, 24, 22, 75, Q);
        Q.setColor(0xFF2684FC);
        c.drawLine(22, 75, 78, 75, Q);
        Q.setColor(0xFFFFBA00);
        c.drawLine(78, 75, 50, 24, Q);
    }

    private static void drawGoogle(Canvas c) {
        P.setStyle(Paint.Style.STROKE);
        P.setStrokeWidth(12f);
        P.setStrokeCap(Paint.Cap.BUTT);
        R.set(23, 23, 77, 77);
        P.setColor(0xFFEA4335);
        c.drawArc(R, 200, 85, false, P);
        P.setColor(0xFFFBBC05);
        c.drawArc(R, 125, 80, false, P);
        P.setColor(0xFF34A853);
        c.drawArc(R, 42, 86, false, P);
        P.setColor(0xFF4285F4);
        c.drawArc(R, -23, 68, false, P);
        Q.setStyle(Paint.Style.STROKE);
        Q.setStrokeWidth(12f);
        Q.setColor(0xFF4285F4);
        Q.setStrokeCap(Paint.Cap.BUTT);
        c.drawLine(51, 50, 78, 50, Q);
    }

    private static void drawCompass(Canvas c) {
        P.setStyle(Paint.Style.STROKE);
        P.setColor(0xFFFFFFFF);
        P.setStrokeWidth(5f);
        c.drawCircle(50, 50, 32, P);
        P.setStrokeWidth(2f);
        for (int i = 0; i < 16; i++) {
            int save = c.save();
            c.rotate(i * 22.5f, 50, 50);
            c.drawLine(50, 14, 50, i % 4 == 0 ? 22 : 18, P);
            c.restoreToCount(save);
        }
        int save = c.save();
        c.rotate(45f, 50, 50);
        P.setStyle(Paint.Style.FILL);
        P.setColor(0xFFFF453A);
        PATH.reset();
        PATH.moveTo(50, 18);
        PATH.lineTo(57, 50);
        PATH.lineTo(43, 50);
        PATH.close();
        c.drawPath(PATH, P);
        P.setColor(0xFFFFFFFF);
        PATH.reset();
        PATH.moveTo(50, 82);
        PATH.lineTo(57, 50);
        PATH.lineTo(43, 50);
        PATH.close();
        c.drawPath(PATH, P);
        c.restoreToCount(save);
        P.setColor(0xFFFFFFFF);
        c.drawCircle(50, 50, 3.5f, P);
    }

    private static void drawMessage(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(0xFFFFFFFF);
        c.drawRoundRect(new RectF(17, 22, 83, 65), 19, 19, P);
        PATH.reset();
        PATH.moveTo(30, 61);
        PATH.cubicTo(29, 69, 26, 76, 22, 81);
        PATH.cubicTo(33, 80, 42, 75, 47, 66);
        PATH.close();
        c.drawPath(PATH, P);
        Q.setColor(0xFF1DA552);
        c.drawCircle(35, 44, 4, Q);
        c.drawCircle(50, 44, 4, Q);
        c.drawCircle(65, 44, 4, Q);
    }

    private static void drawMail(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(0xFFFFFFFF);
        c.drawRoundRect(new RectF(16, 28, 84, 73), 11, 11, P);
        Q.setStyle(Paint.Style.STROKE);
        Q.setColor(0xFF1E72E8);
        Q.setStrokeWidth(4.2f);
        Q.setStrokeCap(Paint.Cap.ROUND);
        Q.setStrokeJoin(Paint.Join.ROUND);
        PATH.reset();
        PATH.moveTo(22, 34);
        PATH.lineTo(50, 54);
        PATH.lineTo(78, 34);
        c.drawPath(PATH, Q);
    }
}
