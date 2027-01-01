package app.tabletlauncher.icons;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Original vector glyph drawings on a 100 x 100 grid. None are traced from vendor artwork. */
final class ThemedGlyphs {
    private ThemedGlyphs() {
    }

    static void draw(Canvas c, String glyph, Paint stroke, Paint fill, Paint cut) {
        switch (glyph == null ? "" : glyph) {
            case "phone":
                phone(c, fill);
                break;
            case "message":
                bubble(c, 50, 46, 52, 36, stroke, fill, true);
                break;
            case "chat":
                bubble(c, 42, 41, 44, 30, stroke, fill, false);
                bubble(c, 58, 58, 42, 28, stroke, fill, true);
                break;
            case "contacts":
                c.drawCircle(50, 36, 13, fill);
                c.drawRoundRect(new RectF(25, 55, 75, 88), 24, 24, fill);
                break;
            case "camera":
                c.drawRoundRect(new RectF(34, 24, 66, 40), 6, 6, fill);
                c.drawRoundRect(new RectF(18, 34, 82, 78), 13, 13, fill);
                c.drawCircle(50, 56, 15, cut);
                c.drawCircle(50, 56, 9, fill);
                c.drawCircle(72, 43, 3, cut);
                break;
            case "gallery":
            case "wallpaper":
                c.drawRoundRect(new RectF(20, 25, 80, 76), 12, 12, stroke);
                c.drawCircle(36, 41, 6, fill);
                Path mountain = new Path();
                mountain.moveTo(27, 67);
                mountain.lineTo(44, 49);
                mountain.lineTo(54, 59);
                mountain.lineTo(63, 48);
                mountain.lineTo(74, 64);
                c.drawPath(mountain, stroke);
                break;
            case "clock":
                c.drawCircle(50, 50, 27, stroke);
                c.drawLine(50, 50, 50, 32, stroke);
                c.drawLine(50, 50, 64, 58, stroke);
                c.drawCircle(50, 50, 4, fill);
                break;
            case "calendar":
                c.drawRoundRect(new RectF(22, 28, 78, 82), 10, 10, stroke);
                c.drawRoundRect(new RectF(22, 28, 78, 47), 10, 10, fill);
                c.drawLine(36, 19, 36, 32, stroke);
                c.drawLine(64, 19, 64, 32, stroke);
                for (int row = 0; row < 2; row++) {
                    for (int col = 0; col < 3; col++) {
                        float x = 33 + col * 17;
                        float y = 56 + row * 14;
                        c.drawCircle(x, y, 3.4f, fill);
                    }
                }
                break;
            case "calculator":
                c.drawRoundRect(new RectF(27, 16, 73, 84), 11, 11, stroke);
                c.drawRoundRect(new RectF(36, 26, 64, 37), 4, 4, fill);
                for (int row = 0; row < 2; row++) {
                    for (int col = 0; col < 3; col++) {
                        c.drawCircle(37 + col * 13, 52 + row * 15, 3.6f, fill);
                    }
                }
                c.drawCircle(63, 73, 3.6f, fill);
                break;
            case "settings":
                c.drawCircle(50, 50, 20, stroke);
                for (int i = 0; i < 8; i++) {
                    double angle = Math.PI * i / 4.0;
                    float x1 = (float) (50 + Math.cos(angle) * 25);
                    float y1 = (float) (50 + Math.sin(angle) * 25);
                    float x2 = (float) (50 + Math.cos(angle) * 33);
                    float y2 = (float) (50 + Math.sin(angle) * 33);
                    c.drawLine(x1, y1, x2, y2, stroke);
                }
                c.drawCircle(50, 50, 7, fill);
                break;
            case "files":
                c.drawRoundRect(new RectF(40, 26, 70, 42), 6, 6, fill);
                c.drawRoundRect(new RectF(19, 34, 81, 78), 11, 11, fill);
                c.drawLine(27, 47, 73, 47, cut);
                break;
            case "music":
                c.drawLine(40, 36, 40, 67, stroke);
                c.drawLine(64, 30, 64, 61, stroke);
                c.drawLine(40, 36, 64, 30, stroke);
                c.save();
                c.rotate(-22, 35, 69);
                c.drawOval(new RectF(25, 62, 44, 76), fill);
                c.restore();
                c.save();
                c.rotate(-22, 59, 63);
                c.drawOval(new RectF(49, 56, 68, 70), fill);
                c.restore();
                break;
            case "browser":
                c.drawCircle(50, 50, 27, stroke);
                c.drawOval(new RectF(37, 23, 63, 77), stroke);
                c.drawLine(24, 50, 76, 50, stroke);
                break;
            case "store":
                {
                    Path handle = new Path();
                    handle.moveTo(38, 40);
                    handle.cubicTo(38, 18, 62, 18, 62, 40);
                    c.drawPath(handle, stroke);
                    c.drawRoundRect(new RectF(24, 36, 76, 84), 10, 10, fill);
                    c.drawCircle(50, 60, 6, cut);
                }
                break;
            case "play":
                c.drawRoundRect(new RectF(18, 26, 82, 74), 16, 16, fill);
                {
                    Path triangle = new Path();
                    triangle.moveTo(43, 38);
                    triangle.lineTo(43, 62);
                    triangle.lineTo(64, 50);
                    triangle.close();
                    c.drawPath(triangle, cut);
                }
                break;
            case "mail":
                c.drawRoundRect(new RectF(18, 30, 82, 74), 10, 10, stroke);
                c.drawLine(22, 36, 50, 55, stroke);
                c.drawLine(78, 36, 50, 55, stroke);
                break;
            case "maps":
                {
                    c.drawCircle(50, 40, 18, fill);
                    Path pin = new Path();
                    pin.moveTo(34, 52);
                    pin.lineTo(50, 82);
                    pin.lineTo(66, 52);
                    pin.close();
                    c.drawPath(pin, fill);
                    c.drawCircle(50, 40, 7.5f, cut);
                }
                break;
            case "notes":
            case "news":
                c.drawRoundRect(new RectF(26, 18, 74, 82), 10, 10, stroke);
                c.drawLine(36, 38, 64, 38, stroke);
                c.drawLine(36, 51, 64, 51, stroke);
                c.drawLine(36, 64, 54, 64, stroke);
                break;
            case "weather":
                c.drawCircle(38, 38, 11, fill);
                for (int i = 0; i < 8; i++) {
                    double angle = Math.PI * i / 4.0;
                    float x1 = (float) (38 + Math.cos(angle) * 16);
                    float y1 = (float) (38 + Math.sin(angle) * 16);
                    float x2 = (float) (38 + Math.cos(angle) * 21);
                    float y2 = (float) (38 + Math.sin(angle) * 21);
                    c.drawLine(x1, y1, x2, y2, stroke);
                }
                c.drawRoundRect(new RectF(32, 56, 78, 78), 11, 11, fill);
                c.drawCircle(45, 56, 11, fill);
                c.drawCircle(61, 52, 14, fill);
                break;
            case "mic":
            case "recorder":
                c.drawRoundRect(new RectF(40, 18, 60, 58), 10, 10, fill);
                c.drawArc(new RectF(29, 34, 71, 72), 0, 180, false, stroke);
                c.drawLine(50, 74, 50, 83, stroke);
                c.drawLine(37, 83, 63, 83, stroke);
                break;
            case "radio":
                c.drawRoundRect(new RectF(19, 36, 81, 78), 10, 10, stroke);
                c.drawLine(31, 36, 69, 20, stroke);
                c.drawCircle(35, 57, 8, fill);
                c.drawLine(52, 53, 70, 53, stroke);
                c.drawLine(52, 64, 65, 64, stroke);
                break;
            case "tv":
                c.drawRoundRect(new RectF(20, 30, 80, 70), 10, 10, stroke);
                c.drawLine(40, 21, 50, 31, stroke);
                c.drawLine(60, 21, 50, 31, stroke);
                c.drawLine(42, 78, 38, 85, stroke);
                c.drawLine(58, 78, 62, 85, stroke);
                break;
            case "backup":
                c.drawArc(new RectF(24, 24, 76, 76), 30, 280, false, stroke);
                c.drawLine(50, 64, 50, 40, stroke);
                c.drawLine(39, 50, 50, 39, stroke);
                c.drawLine(61, 50, 50, 39, stroke);
                break;
            case "update":
                c.drawLine(50, 20, 50, 58, stroke);
                c.drawLine(36, 45, 50, 59, stroke);
                c.drawLine(64, 45, 50, 59, stroke);
                c.drawLine(24, 66, 24, 80, stroke);
                c.drawLine(24, 80, 76, 80, stroke);
                c.drawLine(76, 80, 76, 66, stroke);
                break;
            case "terminal":
                c.drawRoundRect(new RectF(17, 23, 83, 77), 11, 11, stroke);
                c.drawLine(31, 41, 44, 50, stroke);
                c.drawLine(44, 50, 31, 59, stroke);
                c.drawLine(52, 59, 69, 59, stroke);
                break;
            case "shield":
                {
                    Path shield = new Path();
                    shield.moveTo(50, 18);
                    shield.lineTo(77, 27);
                    shield.lineTo(77, 49);
                    shield.cubicTo(77, 65, 65, 76, 50, 83);
                    shield.cubicTo(35, 76, 23, 65, 23, 49);
                    shield.lineTo(23, 27);
                    shield.close();
                    c.drawPath(shield, fill);
                    Path check = new Path();
                    check.moveTo(38, 51);
                    check.lineTo(47, 60);
                    check.lineTo(64, 42);
                    c.drawPath(check, cut);
                }
                break;
            case "health":
                {
                    Path heart = new Path();
                    heart.moveTo(50, 80);
                    heart.cubicTo(20, 59, 21, 33, 38, 33);
                    heart.cubicTo(45, 33, 50, 39, 50, 45);
                    heart.cubicTo(50, 39, 55, 33, 62, 33);
                    heart.cubicTo(79, 33, 80, 59, 50, 80);
                    heart.close();
                    c.drawPath(heart, fill);
                }
                break;
            case "system":
                c.drawRoundRect(new RectF(22, 22, 78, 78), 14, 14, stroke);
                c.drawRoundRect(new RectF(33, 33, 45, 45), 3, 3, fill);
                c.drawRoundRect(new RectF(55, 33, 67, 45), 3, 3, fill);
                c.drawRoundRect(new RectF(33, 55, 45, 67), 3, 3, fill);
                c.drawRoundRect(new RectF(55, 55, 67, 67), 3, 3, fill);
                break;
            case "books":
                {
                    Path open = new Path();
                    open.moveTo(50, 32);
                    open.cubicTo(40, 24, 28, 24, 19, 28);
                    open.lineTo(19, 72);
                    open.cubicTo(28, 68, 40, 69, 50, 77);
                    open.cubicTo(60, 69, 72, 68, 81, 72);
                    open.lineTo(81, 28);
                    open.cubicTo(72, 24, 60, 24, 50, 32);
                    c.drawPath(open, stroke);
                    c.drawLine(50, 33, 50, 76, stroke);
                }
                break;
            case "podcast":
                c.drawCircle(50, 50, 6, fill);
                c.drawArc(new RectF(34, 34, 66, 66), -42, 84, false, stroke);
                c.drawArc(new RectF(34, 34, 66, 66), 138, 84, false, stroke);
                c.drawArc(new RectF(23, 23, 77, 77), -42, 84, false, stroke);
                c.drawArc(new RectF(23, 23, 77, 77), 138, 84, false, stroke);
                break;
            case "wallet":
                c.drawRoundRect(new RectF(18, 31, 82, 77), 11, 11, stroke);
                c.drawRoundRect(new RectF(50, 46, 84, 64), 7, 7, fill);
                c.drawCircle(65, 55, 4, cut);
                break;
            case "cloud":
                c.drawRoundRect(new RectF(24, 48, 78, 76), 14, 14, fill);
                c.drawCircle(39, 48, 13, fill);
                c.drawCircle(56, 42, 16, fill);
                c.drawCircle(69, 52, 11, fill);
                break;
            case "search":
                c.drawCircle(43, 43, 19, stroke);
                c.drawLine(57, 57, 76, 76, stroke);
                break;
            case "sim":
                {
                    Path card = new Path();
                    card.moveTo(29, 20);
                    card.lineTo(60, 20);
                    card.lineTo(74, 34);
                    card.lineTo(74, 80);
                    card.lineTo(29, 80);
                    card.close();
                    c.drawPath(card, stroke);
                    c.drawRoundRect(new RectF(40, 43, 61, 65), 5, 5, stroke);
                    c.drawLine(50, 43, 50, 65, stroke);
                }
                break;
            case "emergency":
            case "add":
                c.drawRoundRect(new RectF(43, 22, 57, 78), 6, 6, fill);
                c.drawRoundRect(new RectF(22, 43, 78, 57), 6, 6, fill);
                break;
            case "pulse":
                {
                    Path line = new Path();
                    line.moveTo(20, 54);
                    line.lineTo(36, 54);
                    line.lineTo(44, 34);
                    line.lineTo(54, 69);
                    line.lineTo(62, 54);
                    line.lineTo(80, 54);
                    c.drawPath(line, stroke);
                }
                break;
            case "lock":
                c.drawRoundRect(new RectF(27, 45, 73, 82), 10, 10, fill);
                c.drawArc(new RectF(35, 18, 65, 60), 180, 180, false, stroke);
                c.drawLine(35, 39, 35, 46, stroke);
                c.drawLine(65, 39, 65, 46, stroke);
                c.drawCircle(50, 60, 4.5f, cut);
                c.drawRoundRect(new RectF(48, 62, 52, 71), 2, 2, cut);
                break;
            case "game":
                c.drawRoundRect(new RectF(14, 35, 86, 68), 16, 16, fill);
                c.drawRoundRect(new RectF(32, 48, 44, 54), 3, 3, cut);
                c.drawRoundRect(new RectF(35, 45, 41, 57), 3, 3, cut);
                c.drawCircle(66, 48, 4, cut);
                c.drawCircle(73, 56, 4, cut);
                break;
            case "chatgpt":
                c.drawRoundRect(new RectF(20, 24, 80, 68), 16, 16, stroke);
                c.drawLine(33, 68, 29, 82, stroke);
                c.drawLine(29, 82, 45, 69, stroke);
                {
                    Path spark = new Path();
                    spark.moveTo(50, 32);
                    spark.lineTo(55, 44);
                    spark.lineTo(68, 48);
                    spark.lineTo(55, 52);
                    spark.lineTo(50, 64);
                    spark.lineTo(45, 52);
                    spark.lineTo(32, 48);
                    spark.lineTo(45, 44);
                    spark.close();
                    c.drawPath(spark, fill);
                }
                break;
            case "dive":
                c.drawCircle(64, 30, 6.5f, fill);
                c.drawLine(58, 35, 48, 48, stroke);
                c.drawLine(48, 48, 36, 42, stroke);
                c.drawLine(48, 48, 42, 58, stroke);
                {
                    Path wave = new Path();
                    wave.moveTo(18, 74);
                    wave.cubicTo(28, 66, 36, 82, 46, 74);
                    wave.cubicTo(56, 66, 64, 82, 74, 74);
                    wave.cubicTo(80, 70, 84, 70, 88, 72);
                    c.drawPath(wave, stroke);
                    Path wave2 = new Path();
                    wave2.moveTo(22, 86);
                    wave2.cubicTo(32, 79, 40, 92, 50, 85);
                    wave2.cubicTo(60, 78, 68, 92, 78, 85);
                    c.drawPath(wave2, stroke);
                }
                break;
            case "firefox":
                {
                    Path flame = new Path();
                    flame.moveTo(52, 16);
                    flame.cubicTo(62, 30, 80, 42, 76, 62);
                    flame.cubicTo(73, 78, 60, 86, 50, 86);
                    flame.cubicTo(32, 86, 22, 69, 28, 50);
                    flame.cubicTo(32, 59, 39, 61, 41, 51);
                    flame.cubicTo(43, 39, 47, 27, 52, 16);
                    flame.close();
                    c.drawPath(flame, stroke);
                    Path core = new Path();
                    core.moveTo(52, 68);
                    core.cubicTo(44, 62, 47, 49, 55, 43);
                    core.cubicTo(61, 54, 65, 62, 52, 68);
                    core.close();
                    c.drawPath(core, fill);
                }
                break;
            case "fx":
                c.drawRoundRect(new RectF(38, 25, 70, 42), 6, 6, stroke);
                c.drawRoundRect(new RectF(19, 35, 81, 79), 11, 11, stroke);
                c.drawLine(31, 54, 69, 54, stroke);
                c.drawLine(45, 53, 45, 67, stroke);
                c.drawLine(45, 67, 58, 67, stroke);
                c.drawCircle(36, 67, 5, fill);
                break;
            case "notepad":
                c.drawRoundRect(new RectF(25, 17, 71, 83), 9, 9, stroke);
                c.drawLine(35, 37, 61, 37, stroke);
                c.drawLine(35, 49, 61, 49, stroke);
                c.drawLine(35, 61, 53, 61, stroke);
                c.drawLine(55, 75, 78, 52, stroke);
                c.drawCircle(80, 50, 4.5f, fill);
                break;
            case "whatsapp":
                c.drawCircle(50, 49, 27, stroke);
                {
                    Path tail = new Path();
                    tail.moveTo(29, 66);
                    tail.lineTo(23, 82);
                    tail.lineTo(40, 75);
                    tail.close();
                    c.drawPath(tail, fill);
                    int save = c.save();
                    c.translate(27, 27);
                    c.scale(0.46f, 0.46f);
                    phone(c, fill);
                    c.restoreToCount(save);
                }
                break;
            case "cart":
                c.drawLine(20, 28, 31, 28, stroke);
                c.drawLine(31, 28, 38, 62, stroke);
                c.drawLine(38, 62, 74, 62, stroke);
                c.drawLine(40, 38, 79, 38, stroke);
                c.drawLine(79, 38, 74, 62, stroke);
                c.drawCircle(43, 76, 6.5f, fill);
                c.drawCircle(69, 76, 6.5f, fill);
                break;
            case "assistant":
                c.drawCircle(50, 50, 27, stroke);
                c.drawCircle(50, 50, 10, fill);
                c.drawArc(new RectF(31, 31, 69, 69), -52, 104, false, stroke);
                c.drawArc(new RectF(31, 31, 69, 69), 128, 104, false, stroke);
                break;
            case "star":
                {
                    Path star = new Path();
                    for (int i = 0; i < 10; i++) {
                        double angle = -Math.PI / 2 + Math.PI * i / 5.0;
                        float radius = i % 2 == 0 ? 31f : 14f;
                        float x = 50 + (float) Math.cos(angle) * radius;
                        float y = 52 + (float) Math.sin(angle) * radius;
                        if (i == 0) {
                            star.moveTo(x, y);
                        } else {
                            star.lineTo(x, y);
                        }
                    }
                    star.close();
                    c.drawPath(star, fill);
                }
                break;
            default:
                c.drawRoundRect(new RectF(24, 24, 76, 76), 14, 14, stroke);
                c.drawCircle(50, 50, 9, fill);
                break;
        }
    }

    private static void phone(Canvas c, Paint fill) {
        Path handset = new Path();
        handset.moveTo(30, 21);
        handset.cubicTo(38, 19, 45, 22, 47, 29);
        handset.lineTo(42, 38);
        handset.cubicTo(40, 44, 44, 52, 50, 57);
        handset.cubicTo(55, 61, 60, 62, 64, 58);
        handset.lineTo(71, 53);
        handset.cubicTo(77, 54, 81, 60, 79, 68);
        handset.cubicTo(76, 77, 63, 81, 51, 77);
        handset.cubicTo(34, 72, 21, 55, 21, 38);
        handset.cubicTo(21, 30, 24, 23, 30, 21);
        c.drawPath(handset, fill);
    }

    private static void bubble(Canvas c, float cx, float cy, float w, float h,
                               Paint stroke, Paint fill, boolean withDots) {
        float left = cx - w / 2f;
        float top = cy - h / 2f;
        float right = cx + w / 2f;
        float bottom = cy + h / 2f;
        RectF rect = new RectF(left, top, right, bottom);
        c.drawRoundRect(rect, 13, 13, stroke);
        Path tail = new Path();
        tail.moveTo(left + w * 0.22f, bottom - 2);
        tail.lineTo(left + w * 0.18f, bottom + 12);
        tail.lineTo(left + w * 0.42f, bottom - 2);
        c.drawPath(tail, stroke);
        if (withDots) {
            c.drawCircle(cx - w * 0.22f, cy, 3.2f, fill);
            c.drawCircle(cx, cy, 3.2f, fill);
            c.drawCircle(cx + w * 0.22f, cy, 3.2f, fill);
        }
    }
}
