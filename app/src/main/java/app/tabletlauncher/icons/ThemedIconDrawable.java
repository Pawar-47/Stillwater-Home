package app.tabletlauncher.icons;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/** Original rounded-square thematic icon rendered as scalable vectors at any density. */
public final class ThemedIconDrawable extends Drawable {
    private final IconThemeRegistry.IconSpec spec;
    private final boolean badged;
    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyphFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyphStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyphCut = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeInk = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeInkStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path clipPath = new Path();
    private final Path badgeHandle = new Path();
    private Shader baseShader;
    private Shader highlightShader;
    private Shader shadeShader;
    private int cachedWidth;
    private int cachedHeight;

    public ThemedIconDrawable(IconThemeRegistry.IconSpec spec, boolean badged) {
        this.spec = spec;
        this.badged = badged;
        glyphFill.setStyle(Paint.Style.FILL);
        glyphFill.setColor(Color.WHITE);
        glyphStroke.setStyle(Paint.Style.STROKE);
        glyphStroke.setColor(Color.WHITE);
        glyphStroke.setStrokeCap(Paint.Cap.ROUND);
        glyphStroke.setStrokeJoin(Paint.Join.ROUND);
        glyphCut.setStyle(Paint.Style.FILL);
        glyphCut.setColor(darken(spec.bottomColor, 0.86f));
        badgeFill.setStyle(Paint.Style.FILL);
        badgeFill.setColor(0xFFF7F8FA);
        badgeInk.setStyle(Paint.Style.FILL);
        badgeInk.setColor(0xFF2B303C);
        badgeInkStroke.setStyle(Paint.Style.STROKE);
        badgeInkStroke.setColor(0xFF2B303C);
        badgeInkStroke.setStrokeCap(Paint.Cap.ROUND);
        badgeInkStroke.setStrokeJoin(Paint.Join.ROUND);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setColor(0x38FFFFFF);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        int width = bounds.width();
        int height = bounds.height();
        ensureShaders(width, height);
        rect.set(bounds);
        float radius = Math.min(width, height) * 0.23f;
        basePaint.setShader(baseShader);
        canvas.drawRoundRect(rect, radius, radius, basePaint);
        basePaint.setShader(null);

        highlightPaint.setShader(highlightShader);
        canvas.drawRoundRect(rect, radius, radius, highlightPaint);
        highlightPaint.setShader(null);

        shadePaint.setShader(shadeShader);
        canvas.drawRoundRect(rect, radius, radius, shadePaint);
        shadePaint.setShader(null);

        float size = Math.min(width, height);
        rect.set(bounds.left + 0.6f, bounds.top + 0.6f, bounds.right - 0.6f, bounds.bottom - 0.6f);
        rimPaint.setStrokeWidth(Math.max(1f, size * 0.014f));
        canvas.drawRoundRect(rect, radius, radius, rimPaint);

        if (spec.glyph.startsWith("art:")) {
            clipPath.reset();
            clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
            int save = canvas.save();
            canvas.clipPath(clipPath);
            canvas.translate(bounds.left, bounds.top);
            canvas.scale(width / 100f, height / 100f);
            ThemedCustomArt.draw(canvas, spec.glyph.substring("art:".length()));
            canvas.restoreToCount(save);
        } else {
            int save = canvas.save();
            canvas.translate(bounds.left, bounds.top);
            canvas.scale(width / 100f, height / 100f);
            glyphStroke.setStrokeWidth(6.4f);
            ThemedGlyphs.draw(canvas, spec.glyph, glyphStroke, glyphFill, glyphCut);
            canvas.restoreToCount(save);
        }

        if (badged) {
            drawProfileBadge(canvas, bounds);
        }
    }

    private void drawProfileBadge(Canvas canvas, Rect bounds) {
        float size = Math.min(bounds.width(), bounds.height());
        float cx = bounds.left + bounds.width() * 0.80f;
        float cy = bounds.top + bounds.height() * 0.80f;
        float radius = size * 0.17f;
        canvas.drawCircle(cx, cy, radius * 1.08f, rimPaint);
        canvas.drawCircle(cx, cy, radius, badgeFill);
        int save = canvas.save();
        canvas.translate(cx - radius, cy - radius);
        canvas.scale(radius * 2f / 100f, radius * 2f / 100f);
        badgeInkStroke.setStrokeWidth(9f);
        canvas.drawRoundRect(new RectF(20, 40, 80, 80), 10, 10, badgeInk);
        badgeHandle.reset();
        badgeHandle.moveTo(36, 42);
        badgeHandle.cubicTo(36, 20, 64, 20, 64, 42);
        canvas.drawPath(badgeHandle, badgeInkStroke);
        canvas.restoreToCount(save);
    }

    private void ensureShaders(int width, int height) {
        if (baseShader != null && width == cachedWidth && height == cachedHeight) {
            return;
        }
        cachedWidth = width;
        cachedHeight = height;
        baseShader = new LinearGradient(0, 0, 0, height, spec.topColor, spec.bottomColor, Shader.TileMode.CLAMP);
        highlightShader = new RadialGradient(width * 0.24f, height * 0.10f, width * 0.85f,
                new int[]{0x30FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP);
        shadeShader = new LinearGradient(0, height * 0.45f, 0, height,
                new int[]{0x00000000, 0x1F000000}, null, Shader.TileMode.CLAMP);
    }

    private static int darken(int color, float factor) {
        return Color.rgb(Math.round(Color.red(color) * factor),
                Math.round(Color.green(color) * factor),
                Math.round(Color.blue(color) * factor));
    }

    @Override
    public int getIntrinsicWidth() {
        return 108;
    }

    @Override
    public int getIntrinsicHeight() {
        return 108;
    }

    @Override
    public void setAlpha(int alpha) {
        // Alpha is not animated for themed icons.
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        // Unused.
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public ConstantState getConstantState() {
        return new State(spec, badged);
    }

    private static final class State extends ConstantState {
        private final IconThemeRegistry.IconSpec spec;
        private final boolean badged;

        State(IconThemeRegistry.IconSpec spec, boolean badged) {
            this.spec = spec;
            this.badged = badged;
        }

        @Override
        public Drawable newDrawable() {
            return new ThemedIconDrawable(spec, badged);
        }

        @Override
        public int getChangingConfigurations() {
            return 0;
        }
    }
}
