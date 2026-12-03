package com.zaidlh.chargescreen;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import java.util.Random;

public class ChargingRingView extends View {
    public static final int STYLE_AURORA = 0;
    public static final int STYLE_NEON = 1;
    public static final int STYLE_WAVE = 2;
    public static final int STYLE_PULSE = 3;
    public static final int STYLE_BOTTLE = 4;
    public static final int STYLE_COMET = 5;
    public static final int STYLE_LIGHTNING = 6;
    public static final int STYLE_SEGMENTS = 7;
    public static final int STYLE_GAUGE = 8;
    public static final int STYLE_SPHERE = 9;
    public static final int STYLE_ORBIT = 10;
    public static final int STYLE_DOTS = 11;
    public static final int STYLE_SQUARE = 12;
    public static final int STYLE_FILL = 13;
    public static final int STYLE_HEXAGON = 14;
    public static final int STYLE_SPIRAL = 15;
    public static final int STYLE_GRADIENT = 16;
    public static final int STYLE_TILT = 17;
    public static final int STYLE_PHONE = 18;
    public static final int STYLE_COUNT = 19;

    private int style = STYLE_AURORA;
    private boolean compact = false;
    private int percent = 88;
    private boolean charging = true;
    private boolean running = false;
    private long startMs = SystemClock.uptimeMillis();

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final Matrix matrix = new Matrix();
    private final Random rnd = new Random(7);
    private float density = 1f;

    // particle fields (normalized)
    private final float[] nx = new float[24];
    private final float[] ny = new float[24];
    private final float[] ph = new float[24];
    private final float[] sp = new float[24];

    public ChargingRingView(Context context) { super(context); init(); }
    public ChargingRingView(Context context, AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        density = getResources().getDisplayMetrics().density;
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        for (int i = 0; i < 24; i++) {
            nx[i] = rnd.nextFloat();
            ny[i] = rnd.nextFloat();
            ph[i] = rnd.nextFloat() * 360f;
            sp[i] = 20f + rnd.nextFloat() * 60f;
        }
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
    }

    public void setStyle(int s) { style = s; invalidate(); }
    /** Compact = small overlay window: ring fills the view, transparent background. */
    public void setCompact(boolean b) { compact = b; invalidate(); }
    public void setPercent(int v) { percent = Math.max(0, Math.min(100, v)); invalidate(); }
    public void setCharging(boolean c) { charging = c; invalidate(); }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (running) { invalidate(); postOnAnimation(this); }
        }
    };

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        running = true;
        postOnAnimation(tick);
    }

    @Override protected void onDetachedFromWindow() {
        running = false;
        removeCallbacks(tick);
        super.onDetachedFromWindow();
    }

    private float dp(float v) { return v * density; }

    private void drawBackground(Canvas c, int color) {
        // compact: background is handled by onDraw (transparent + black disc)
        if (!compact) c.drawColor(color);
    }

    private float time() { return (SystemClock.uptimeMillis() - startMs) / 1000f; }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float t = time();
        if (compact) {
            // Lock-screen mode: transparent background; an opaque black disc only
            // slightly larger than the native ring (~46% of width) at the native
            // ring's spot; the whole style scaled to fit inside the disc, with a
            // smooth fade into the disc edge so no effect is cut hard.
            float cx = w / 2f;
            float cy = h * 0.49f;
            float ringR = Math.min(w, h) * 0.21f;   // ring diameter ~42% of width
            float discR = ringR * 1.10f;            // disc diameter ~46% of width
            canvas.drawColor(Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR);
            p.setShader(null);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.BLACK);
            canvas.drawCircle(cx, cy, discR, p);
            android.graphics.Path clip = new android.graphics.Path();
            clip.addCircle(cx, cy, discR, android.graphics.Path.Direction.CW);
            // virtual square sized per style so every style's main shape lands at
            // ringR: sphere and hexagon compute their radius as 0.36*min(w,h)
            // internally, all other styles use the R they are passed (0.335*min)
            float factor = (style == STYLE_SPHERE || style == STYLE_HEXAGON) ? 0.36f : 0.335f;
            float S = ringR / factor;
            canvas.save();
            canvas.clipPath(clip);
            canvas.save();
            canvas.translate(cx - S / 2f, cy - S / 2f);
            drawStyle(canvas, S, S, S / 2f, S / 2f, S * 0.335f, t);
            canvas.restore();
            // fade only peripheral effects (beyond the main ring) into the disc edge
            Paint fade = new Paint(Paint.ANTI_ALIAS_FLAG);
            fade.setShader(new android.graphics.RadialGradient(cx, cy, discR,
                    new int[]{0x00000000, 0xFF000000}, new float[]{0.91f, 1.0f},
                    android.graphics.Shader.TileMode.CLAMP));
            canvas.drawRect(cx - discR, cy - discR, cx + discR, cy + discR, fade);
            canvas.restore();
            return;
        }
        drawStyle(canvas, w, h, w / 2f, h / 2f, Math.min(w, h) * 0.335f, t);
    }

    private void drawStyle(Canvas canvas, float w, float h, float cx, float cy, float R, float t) {
        switch (style) {
            case STYLE_NEON: drawNeon(canvas, w, h, cx, cy, R, t); break;
            case STYLE_WAVE: drawWave(canvas, w, h, cx, cy, R, t); break;
            case STYLE_PULSE: drawPulse(canvas, w, h, cx, cy, R, t); break;
            case STYLE_BOTTLE: drawBottle(canvas, w, h, cx, cy, R, t); break;
            case STYLE_COMET: drawCometRing(canvas, w, h, cx, cy, R, t); break;
            case STYLE_LIGHTNING: drawLightning(canvas, w, h, cx, cy, R, t); break;
            case STYLE_SEGMENTS: drawSegments(canvas, w, h, cx, cy, R, t); break;
            case STYLE_GAUGE: drawGauge(canvas, w, h, cx, cy, R, t); break;
            case STYLE_SPHERE: drawSphere(canvas, w, h, cx, cy, R, t); break;
            case STYLE_ORBIT: drawOrbit(canvas, w, h, cx, cy, R, t); break;
            case STYLE_DOTS: drawDotsRing(canvas, w, h, cx, cy, R, t); break;
            case STYLE_SQUARE: drawSquareWave(canvas, w, h, cx, cy, R, t); break;
            case STYLE_FILL: drawClassicFill(canvas, w, h, cx, cy, R, t); break;
            case STYLE_HEXAGON: drawHexagon(canvas, w, h, cx, cy, R, t); break;
            case STYLE_SPIRAL: drawSpiral(canvas, w, h, cx, cy, R, t); break;
            case STYLE_GRADIENT: drawGradRing(canvas, w, h, cx, cy, R, t); break;
            case STYLE_TILT: drawTiltBatt(canvas, w, h, cx, cy, R, t); break;
            case STYLE_PHONE: drawPhoneWave(canvas, w, h, cx, cy, R, t); break;
            default: drawAurora(canvas, w, h, cx, cy, R, t); break;
        }
    }

    // ---------- Style 1: Aurora (matches the lock-screen screenshots) ----------
    private void drawAurora(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF0B0C12);
        // faint dot pattern drifting slowly
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x0DFFFFFF);
        float step = dp(34);
        float drift = (t * dp(2)) % step;
        for (float y = -step + drift; y < h + step; y += step)
            for (float x = 0; x < w + step; x += step)
                c.drawCircle(x, y, dp(1), p);

        float sw = R * 0.23f;
        // track
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setMaskFilter(null);
        p.setColor(0x12FFFFFF);
        c.drawCircle(cx, cy, R, p);

        // gradient ring, slowly rotating
        int[] cols = {0xFFFF5E8A, 0xFFFF9A3D, 0xFFFFD93D, 0xFF3DDAD7, 0xFF4D7CFE, 0xFFB28DFF, 0xFFFF5E8A};
        SweepGradient sg = new SweepGradient(cx, cy, cols, null);
        matrix.setRotate((t * 12f) % 360f, cx, cy);
        sg.setLocalMatrix(matrix);
        p.setShader(sg);
        p.setStrokeWidth(sw);
        c.drawCircle(cx, cy, R, p);
        p.setShader(null);

        // blobby bulges travelling around the ring
        int[] blobCols = {0xFFFF5E8A, 0xFFFFD93D, 0xFF3DDAD7, 0xFFB28DFF};
        float[] speeds = {42f, -31f, 58f, -72f};
        for (int i = 0; i < 4; i++) {
            double ang = Math.toRadians(t * speeds[i] + i * 90f);
            float bx = cx + R * (float) Math.cos(ang);
            float by = cy + R * (float) Math.sin(ang);
            float br = sw * (0.95f + 0.25f * (float) Math.sin(t * 1.7f + i * 1.9f));
            RadialGradient glow = new RadialGradient(bx, by, br * 2.4f,
                    new int[]{withAlpha(blobCols[i], 110), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP);
            p.setStyle(Paint.Style.FILL);
            p.setShader(glow);
            c.drawCircle(bx, by, br * 2.4f, p);
            p.setShader(null);
            p.setColor(blobCols[i]);
            c.drawCircle(bx, by, br * 0.62f, p);
        }

        // floating dots
        int[] dotCols = {0xFFB28DFF, 0xFFFFE8C2, 0xFFFF7E67};
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 12; i++) {
            float dx = nx[i] * w + (float) Math.sin(t * 0.5f + i) * dp(7);
            float dy = ny[i] * h + (float) Math.cos(t * 0.42f + i * 1.3f) * dp(7);
            float rr = dp(2f) + (i % 3) * dp(1.4f);
            int a = 80 + (int) (90 * (0.5f + 0.5f * Math.sin(t * 1.6f + i * 2.1f)));
            p.setColor(withAlpha(dotCols[i % 3], a));
            c.drawCircle(dx, dy, rr, p);
        }

        drawCenterInfo(c, cx, cy, R, Color.WHITE, 0xFFCFD2DC, t);
    }

    // ---------- Style 2: Neon comets ----------
    private void drawNeon(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF05070D);
        // star field
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 18; i++) {
            float dx = nx[i] * w, dy = ny[i] * h;
            int a = 40 + (int) (70 * (0.5f + 0.5f * Math.sin(t * 2f + i * 1.7f)));
            p.setColor(withAlpha(i % 2 == 0 ? 0xFF00E5FF : 0xFFFFFFFF, a));
            c.drawCircle(dx, dy, dp(1.1f) + (i % 3) * dp(0.6f), p);
        }

        float sw = R * 0.10f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(sw);
        p.setColor(0x16FFFFFF);
        c.drawCircle(cx, cy, R, p);

        oval.set(cx - R, cy - R, cx + R, cy + R);

        // comet 1: cyan, fast
        float head1 = (t * 150f) % 360f;
        drawComet(c, cx, cy, sw, head1, 130f, 0xFF00E5FF);
        // comet 2: magenta, slower, opposite
        float head2 = (180f - t * 95f) % 360f;
        drawComet(c, cx, cy, sw, head2, 95f, 0xFFFF3DF0);

        // orbiting particles
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 14; i++) {
            double ang = Math.toRadians(t * sp[i] * (i % 2 == 0 ? 1 : -1) + ph[i]);
            float rr = R + ((i % 5) - 2) * dp(7);
            float bx = cx + rr * (float) Math.cos(ang);
            float by = cy + rr * (float) Math.sin(ang);
            int col = i % 3 == 0 ? 0xFFFF3DF0 : (i % 3 == 1 ? 0xFF00E5FF : 0xFFFFFFFF);
            int a = 70 + (int) (100 * (0.5f + 0.5f * Math.sin(t * 2.3f + i)));
            p.setColor(withAlpha(col, a));
            c.drawCircle(bx, by, dp(1.6f) + (i % 2) * dp(1), p);
        }

        drawCenterInfo(c, cx, cy, R, 0xFFEAFBFF, 0xFF9ADFE8, t);
    }

    private void drawComet(Canvas c, float cx, float cy, float sw, float head, float sweep, int color) {
        // glow underlay
        p.setShader(null);
        p.setMaskFilter(new BlurMaskFilter(sw * 1.4f, BlurMaskFilter.Blur.NORMAL));
        p.setColor(withAlpha(color, 170));
        p.setStrokeWidth(sw * 1.6f);
        c.drawArc(oval, head - sweep * 0.55f, sweep * 0.55f, false, p);
        p.setMaskFilter(null);
        // gradient tail
        SweepGradient sg = new SweepGradient(cx, cy, new int[]{Color.TRANSPARENT, color}, null);
        matrix.setRotate(head - sweep, cx, cy);
        sg.setLocalMatrix(matrix);
        p.setShader(sg);
        p.setStrokeWidth(sw);
        c.drawArc(oval, head - sweep, sweep, false, p);
        p.setShader(null);
        // bright head
        double rad = Math.toRadians(head);
        float hx = cx + oval.width() / 2f * (float) Math.cos(rad);
        float hy = cy + oval.height() / 2f * (float) Math.sin(rad);
        RadialGradient glow = new RadialGradient(hx, hy, sw * 3f,
                new int[]{withAlpha(color, 190), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(glow);
        c.drawCircle(hx, hy, sw * 3f, p);
        p.setShader(null);
        p.setColor(Color.WHITE);
        c.drawCircle(hx, hy, sw * 0.55f, p);
        p.setStyle(Paint.Style.STROKE);
    }

    // ---------- Style 3: Liquid wave ----------
    private void drawWave(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF071014);
        float sw = R * 0.09f;

        // bubbles rising behind
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);

        // outer ring + progress arc
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0x22FFFFFF);
        c.drawCircle(cx, cy, R, p);
        oval.set(cx - R, cy - R, cx + R, cy + R);
        p.setColor(0xFFA3E635);
        c.drawArc(oval, -90, 360f * percent / 100f, false, p);

        // clip to inner circle
        float Ri = R - sw * 1.2f;
        Path clip = new Path();
        clip.addCircle(cx, cy, Ri, Path.Direction.CW);
        c.save();
        c.clipPath(clip);

        float levelY = cy + Ri * (1f - 2f * percent / 100f);
        drawWaterLayer(c, cx, cy, Ri, levelY, dp(9), t * 2.1f, 0xCC2DD4BF, 0xCC0F766E, true);
        drawWaterLayer(c, cx, cy, Ri, levelY + dp(6), dp(13), -t * 1.5f + 2f, 0x99A3E635, 0x992DD4BF, false);

        // bubbles
        for (int i = 0; i < 8; i++) {
            float range = Ri * 1.6f;
            float byy = cy + Ri - ((t * sp[i] * 0.9f + ph[i] * 3f) % range);
            float bxx = cx + (nx[i] - 0.5f) * Ri * 1.5f + (float) Math.sin(t * 1.8f + i) * dp(4);
            if (byy > levelY + dp(6)) {
                p.setColor(withAlpha(0xFFFFFFFF, 60));
                c.drawCircle(bxx, byy, dp(1.8f) + (i % 3) * dp(1.2f), p);
            }
        }
        c.restore();

        // subtle rim highlight
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1.5f));
        p.setColor(0x33FFFFFF);
        c.drawCircle(cx, cy, Ri, p);

        drawCenterInfo(c, cx, cy, R, Color.WHITE, 0xFFD7F5EE, t);
    }

    private void drawWaterLayer(Canvas c, float cx, float cy, float Ri, float levelY,
                                float amp, float phase, int colTop, int colBottom, boolean gradient) {
        Path wave = new Path();
        float wl = Ri * 1.1f;
        wave.moveTo(cx - Ri, levelY + amp * (float) Math.sin(phase));
        for (float x = -Ri; x <= Ri; x += dp(3)) {
            wave.lineTo(cx + x, levelY + amp * (float) Math.sin((x / wl) * (float) Math.PI * 2f + phase));
        }
        wave.lineTo(cx + Ri, cy + Ri + dp(4));
        wave.lineTo(cx - Ri, cy + Ri + dp(4));
        wave.close();
        p.setStyle(Paint.Style.FILL);
        if (gradient) {
            LinearGradient lg = new LinearGradient(0, levelY - amp, 0, cy + Ri, colTop, colBottom, Shader.TileMode.CLAMP);
            p.setShader(lg);
        } else {
            p.setShader(null);
            p.setColor(colTop);
        }
        c.drawPath(wave, p);
        p.setShader(null);
    }

    // ---------- Style 4: Pulse dashes ----------
    private void drawPulse(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF0C0709);
        // embers
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 12; i++) {
            float dx = nx[i] * w + (float) Math.sin(t * 0.6f + i) * dp(6);
            float dy = ny[i] * h + (float) Math.cos(t * 0.5f + i * 0.8f) * dp(6);
            int a = 50 + (int) (80 * (0.5f + 0.5f * Math.sin(t * 1.9f + i * 1.3f)));
            p.setColor(withAlpha(i % 2 == 0 ? 0xFFFFB300 : 0xFFFF5E62, a));
            c.drawCircle(dx, dy, dp(1.4f) + (i % 3) * dp(0.8f), p);
        }

        int[] pal = {0xFFFFB300, 0xFFFF7A3D, 0xFFFF5E62, 0xFFFF5E8A, 0xFFB28DFF};
        int n = 60;
        float sw = R * 0.16f;
        float head = (t * 160f) % 360f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(dp(6f));
        for (int i = 0; i < n; i++) {
            float ang = i * (360f / n);
            float diff = (head - ang + 720f) % 360f;
            float bright = Math.max(0f, 1f - diff / 130f);
            bright = bright * bright;
            int col = pal[(i * pal.length) / n];
            int a = 122 + (int) (133 * bright);
            p.setColor(withAlpha(col, a));
            double rad = Math.toRadians(ang - 90);
            float r1 = R - sw / 2f, r2 = R + sw / 2f;
            c.drawLine(cx + r1 * (float) Math.cos(rad), cy + r1 * (float) Math.sin(rad),
                    cx + r2 * (float) Math.cos(rad), cy + r2 * (float) Math.sin(rad), p);
        }
        // halo following the head
        double hrad = Math.toRadians(head - 90);
        float hx = cx + R * (float) Math.cos(hrad);
        float hy = cy + R * (float) Math.sin(hrad);
        RadialGradient glow = new RadialGradient(hx, hy, sw * 2.2f,
                new int[]{withAlpha(0xFFFFB300, 120), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(glow);
        c.drawCircle(hx, hy, sw * 2.2f, p);
        p.setShader(null);

        float pulse = 1f + 0.035f * (float) Math.sin(t * 5f);
        c.save();
        c.scale(pulse, pulse, cx, cy);
        drawCenterInfo(c, cx, cy, R, 0xFFFFF6EC, 0xFFF3D9C2, t);
        c.restore();
    }

    // ---------- Shared helpers for the new styles ----------
    private final Path tmpPath = new Path();

    private void batteryPath(Path path, float x, float y, float w, float h, float capW, float capH) {
        path.reset();
        path.addRoundRect(new RectF(x, y, x + w, y + h), w * 0.14f, w * 0.14f, Path.Direction.CW);
        path.addRect(x + w / 2f - capW / 2f, y - capH, x + w / 2f + capW / 2f, y, Path.Direction.CW);
    }

    private void waterFill(Canvas c, Path clipPath, float levelY, float bottomY, float wl, float amp,
                           float phase, int colA, int colB, float w) {
        c.save();
        c.clipPath(clipPath);
        Path wave = new Path();
        wave.moveTo(0, levelY + amp * (float) Math.sin(phase));
        for (float x = 0; x <= w; x += dp(3))
            wave.lineTo(x, levelY + amp * (float) Math.sin((x / wl) * (float) Math.PI * 2f + phase));
        wave.lineTo(w, bottomY + dp(40));
        wave.lineTo(0, bottomY + dp(40));
        wave.close();
        p.setStyle(Paint.Style.FILL);
        LinearGradient lg = new LinearGradient(0, levelY - amp, 0, bottomY, colA, colB, Shader.TileMode.CLAMP);
        p.setShader(lg);
        c.drawPath(wave, p);
        p.setShader(null);
        c.restore();
    }

    private void progressBar(Canvas c, float x, float y, float w, float h, float ratio, float t, int colA, int colB) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x1AFFFFFF);
        c.drawRoundRect(new RectF(x, y, x + w, y + h), h / 2f, h / 2f, p);
        float fw = Math.max(h, w * ratio);
        c.save();
        c.clipRect(x, y, x + w, y + h);
        LinearGradient g = new LinearGradient(x, 0, x + w, 0, colA, colB, Shader.TileMode.CLAMP);
        p.setShader(g);
        c.drawRoundRect(new RectF(x, y, x + fw, y + h), h / 2f, h / 2f, p);
        p.setShader(null);
        float sx = x + ((t * dp(38)) % (w + dp(50))) - dp(25);
        LinearGradient sg = new LinearGradient(sx - dp(11), 0, sx + dp(11), 0,
                0x00FFFFFF, 0x59FFFFFF, Shader.TileMode.CLAMP);
        p.setShader(sg);
        c.drawRect(sx - dp(11), y, sx + dp(11), y + h, p);
        p.setShader(null);
        c.restore();
    }

    private void glowDot(Canvas c, float x, float y, float r, int color, int alpha) {
        RadialGradient g = new RadialGradient(x, y, r,
                new int[]{withAlpha(color, alpha), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(g);
        c.drawCircle(x, y, r, p);
        p.setShader(null);
    }

    private void percentBelow(Canvas c, float cx, float y, float sizeRatio, float R) {
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(R * sizeRatio);
        textPaint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        c.drawText(percent + "%", cx, y - (fm.ascent + fm.descent) / 2f, textPaint);
    }

    private void labelBelow(Canvas c, float cx, float y, float R, int subColor, float t) {
        String label = charging ? "جاري الشحن" : "غير متصل بالشاحن";
        textPaint.setTextSize(R * 0.14f);
        textPaint.setColor(subColor);
        float lw = textPaint.measureText(label);
        textPaint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float ty = y - (fm.ascent + fm.descent) / 2f;
        c.drawText(label, cx + R * 0.10f, ty, textPaint);
        if (charging) {
            float tw = 0.85f + 0.3f * (0.5f + 0.5f * (float) Math.sin(t * 4f));
            drawBolt(c, cx - lw / 2f - R * 0.12f, y, R * 0.11f * tw, 0xFFFFD93D);
        }
    }

    // ---------- Style 5: زجاجة (glass bottle + orbit) ----------
    private void drawBottle(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF04120F);
        cy = h / 2f - dp(12);
        float bw = w * 0.34f, bh = h * 0.42f, x = cx - bw / 2f, y = cy - bh / 2f;
        float capW = bw * 0.4f, capH = bh * 0.06f;
        // base glow
        c.save();
        c.translate(cx, y + bh + dp(16));
        c.scale(1f, 0.22f);
        glowDot(c, 0, 0, bw * 0.9f, 0xFF00FF96, 90);
        c.restore();
        // orbiting ellipse
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2));
        p.setColor(0x803CFFB4);
        RectF oe = new RectF(cx - bw * 0.95f, cy - bw * 0.30f, cx + bw * 0.95f, cy + bw * 0.30f);
        c.save();
        c.rotate(-20f, cx, cy);
        c.drawOval(oe, p);
        c.restore();
        double oa = t * 1.4;
        float ox = (float) (bw * 0.95 * Math.cos(oa));
        float oy = (float) (bw * 0.30 * Math.sin(oa));
        double tilt = Math.toRadians(-20);
        float px = cx + (float) (ox * Math.cos(tilt) - oy * Math.sin(tilt));
        float py = cy + (float) (ox * Math.sin(tilt) + oy * Math.cos(tilt));
        glowDot(c, px, py, dp(16), 0xFF3CFFB4, 200);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFDFFFF0);
        c.drawCircle(px, py, dp(3), p);
        // glass body
        batteryPath(tmpPath, x, y, bw, bh, capW, capH);
        LinearGradient gg = new LinearGradient(x, 0, x + bw, 0,
                new int[]{0x29FFFFFF, 0x08FFFFFF, 0x1AFFFFFF}, null, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(gg);
        c.drawPath(tmpPath, p);
        p.setShader(null);
        // liquid
        float levelY = y + bh * (1 - percent / 100f);
        batteryPath(tmpPath, x + dp(2.5f), y + dp(2.5f), bw - dp(5), bh - dp(5), capW, capH);
        waterFill(c, tmpPath, levelY + dp(2.5f), y + bh, dp(88), bh * 0.012f, t * 2.2f, 0xF234FFA0, 0xF2008C50, w);
        batteryPath(tmpPath, x + dp(2.5f), y + dp(2.5f), bw - dp(5), bh - dp(5), capW, capH);
        waterFill(c, tmpPath, levelY + dp(6), y + bh, dp(88), bh * 0.016f, -t * 1.7f + 2f, 0x8096FFD2, 0x6634FFA0, w);
        // bubbles
        c.save();
        batteryPath(tmpPath, x + dp(2.5f), y + dp(2.5f), bw - dp(5), bh - dp(5), capW, capH);
        c.clipPath(tmpPath);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 10; i++) {
            float range = bh * 0.95f;
            float byy = y + bh - dp(5) - ((t * sp[i] * 1.1f + ph[i] * 3f) % range);
            float bxx = x + dp(6) + nx[i] * (bw - dp(12)) + (float) Math.sin(t * 2f + i) * dp(2.5f);
            if (byy > levelY + dp(6)) {
                p.setColor(0x59FFFFFF);
                c.drawCircle(bxx, byy, dp(1.3f) + (i % 3) * dp(1), p);
            }
        }
        c.restore();
        // outline + highlight
        batteryPath(tmpPath, x, y, bw, bh, capW, capH);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1.6f));
        p.setColor(0xD9C8FFEB);
        c.drawPath(tmpPath, p);
        p.setStrokeWidth(dp(3));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0x59FFFFFF);
        c.drawLine(x + bw * 0.14f, y + bh * 0.10f, x + bw * 0.14f, y + bh * 0.55f, p);
        // bolt
        glowDot(c, cx, cy, bh * 0.36f, 0xFFE8FFF2, 110);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF8FFFCB);
        c.drawCircle(cx, cy, bh * 0.10f, p);
        drawBolt(c, cx, cy, bh * 0.13f, 0xFF0A3A26);
        percentBelow(c, cx, y + bh + dp(40), 0.42f, R);
        labelBelow(c, cx, y + bh + dp(70), R, 0xFFBFE8D8, t);
    }

    // ---------- Style 6: مذنب (comet ring) ----------
    private void drawCometRing(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF041008);
        float sw = R * 0.16f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(sw);
        p.setColor(0x14FFFFFF);
        c.drawCircle(cx, cy, R, p);
        oval.set(cx - R, cy - R, cx + R, cy + R);
        LinearGradient g = new LinearGradient(cx - R, cy, cx + R, cy, 0xFF0E9F6E, 0xFF6CFFB8, Shader.TileMode.CLAMP);
        p.setShader(g);
        c.drawArc(oval, -90, 360f * percent / 100f, false, p);
        p.setShader(null);
        float head = (t * 140f) % 360f;
        // tail
        p.setMaskFilter(new BlurMaskFilter(sw * 0.5f, BlurMaskFilter.Blur.NORMAL));
        p.setColor(0xB36CFFB8);
        p.setStrokeWidth(sw * 0.9f);
        c.drawArc(oval, head - 90 - 68, 68, false, p);
        p.setMaskFilter(null);
        double hr = Math.toRadians(head - 90);
        float hx = cx + R * (float) Math.cos(hr), hy = cy + R * (float) Math.sin(hr);
        glowDot(c, hx, hy, sw * 2.4f, 0xFF6CFFB8, 220);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        c.drawCircle(hx, hy, sw * 0.62f, p);
        for (int i = 0; i < 8; i++) {
            double a = (i / 8.0) * Math.PI * 2 + t * 0.3;
            int al = 64 + (int) (102 * (0.5f + 0.5f * Math.sin(t * 3f + i)));
            p.setColor(withAlpha(0xFFA0FFD2, al));
            c.drawCircle(cx + R * (float) Math.cos(a), cy + R * (float) Math.sin(a), dp(1.5f), p);
        }
        drawCenterInfo(c, cx, cy, R, Color.WHITE, 0xFFBDEBD6, t);
    }

    // ---------- Style 7: برق (lightning ring) ----------
    private void drawLightning(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF03140D);
        glowDot(c, cx, cy, R * 1.25f, 0xFF00BB33, 60);
        for (int k = 0; k < 3; k++) {
            float base = t * (60f + k * 25f) + k * 130f;
            float span = 70f + k * 20f;
            Path arc = new Path();
            int n = 14;
            for (int i = 0; i <= n; i++) {
                double a = Math.toRadians(base + i * (span / n) - 90);
                float jit = (float) Math.sin(t * 13f + k * 7f + i * 3.7f) * R * 0.06f
                        + (float) Math.sin(t * 29f + i * 9.1f) * R * 0.03f;
                float rr = R + jit;
                float px = cx + rr * (float) Math.cos(a), py = cy + rr * (float) Math.sin(a);
                if (i == 0) arc.moveTo(px, py); else arc.lineTo(px, py);
            }
            float fl = 0.55f + 0.45f * (float) Math.sin(t * (9f + k * 3f) + k * 2f);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2.2f) - k * dp(0.4f));
            p.setColor(withAlpha(0xFF50FFAA, (int) (255 * fl)));
            p.setMaskFilter(new BlurMaskFilter(dp(4), BlurMaskFilter.Blur.NORMAL));
            c.drawPath(arc, p);
            p.setMaskFilter(null);
        }
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 10; i++) {
            double a = Math.toRadians(nx[i] * 360f + t * sp[i] * 0.6f);
            float rr = R + ((i % 3) - 1) * R * 0.13f;
            int al = 77 + (int) (153 * (0.5f + 0.5f * Math.sin(t * 7f + i * 2.4f)));
            p.setColor(withAlpha(0xFFA0FFD7, al));
            c.drawCircle(cx + rr * (float) Math.cos(a), cy + rr * (float) Math.sin(a), dp(1.3f), p);
        }
        glowDot(c, cx, cy - R * 0.52f, R * 0.5f, 0xFFCFFFE5, 110);
        drawBolt(c, cx, cy - R * 0.52f, R * 0.24f, 0xFFCFFFE5);
        drawCenterInfo(c, cx, cy, R, Color.WHITE, 0xFFBDEBD6, t);
    }
    // ---------- Style 8: مقاطع (segmented battery) ----------
    private void drawSegments(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF04110D);
        cy = h / 2f - dp(25);
        float bw = w * 0.42f, bh = h * 0.34f, x = cx - bw / 2f, y = cy - bh / 2f;
        float capW = bw * 0.34f, capH = bh * 0.055f;
        glowDot(c, cx, cy, bw * 1.1f, 0xFF00BB55, 70);
        batteryPath(tmpPath, x, y, bw, bh, capW, capH);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2));
        p.setColor(0xE6BEFFE1);
        c.drawPath(tmpPath, p);
        LinearGradient gg = new LinearGradient(x, 0, x + bw, 0, 0x1AFFFFFF, 0x05FFFFFF, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(gg);
        c.drawPath(tmpPath, p);
        p.setShader(null);
        int N = 5;
        float pad = dp(6), gap = dp(5);
        float sh = (bh - 2 * pad - (N - 1) * gap) / N;
        float filled = percent / 100f * N;
        for (int i = 0; i < N; i++) {
            float sy = y + bh - pad - (i + 1) * sh - i * gap;
            boolean on = i < (int) filled;
            boolean active = (i == (int) filled) && percent < 100;
            float a = on ? 0.95f : 0.12f;
            if (active) a = 0.5f + 0.45f * (float) Math.sin(t * 5f);
            LinearGradient sgc = new LinearGradient(0, sy, 0, sy + sh,
                    withAlpha(0xFF78FFBE, (int) (255 * a)), withAlpha(0xFF00BE6E, (int) (255 * a)), Shader.TileMode.CLAMP);
            p.setStyle(Paint.Style.FILL);
            p.setShader(sgc);
            c.drawRoundRect(new RectF(x + pad, sy, x + bw - pad, sy + sh), dp(4), dp(4), p);
            p.setShader(null);
            if (on || active) {
                p.setMaskFilter(new BlurMaskFilter(dp(5), BlurMaskFilter.Blur.NORMAL));
                p.setColor(withAlpha(0xFF3CFFA0, (int) (128 * a)));
                c.drawRoundRect(new RectF(x + pad, sy, x + bw - pad, sy + sh), dp(4), dp(4), p);
                p.setMaskFilter(null);
            }
        }
        glowDot(c, cx, y - capH - dp(21), dp(30), 0xFF9DFFCE, 120);
        drawBolt(c, cx, y - capH - dp(21), dp(16), 0xFF9DFFCE);
        percentBelow(c, cx, y + bh + dp(42), 0.46f, R);
        progressBar(c, cx - w * 0.3f, y + bh + dp(65), w * 0.6f, dp(7.5f), percent / 100f, t, 0xFF0E9F6E, 0xFF6CFFB8);
        labelBelow(c, cx, y + bh + dp(97), R, 0xFFBFE8D8, t);
    }

    // ---------- Style 9: عداد (tick gauge) ----------
    private void drawGauge(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF040E0C);
        glowDot(c, cx, cy, R * 1.2f, 0xFF00AAFF, 50);
        int n = 72;
        p.setStyle(Paint.Style.STROKE);
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(i * (360f / n) - 90);
            boolean major = i % 6 == 0;
            float r1 = R * (major ? 0.94f : 0.97f), r2 = R * 1.03f;
            boolean prog = (float) i / n <= percent / 100f;
            float waveA = 0.5f + 0.5f * (float) Math.sin(t * 4f - i * 0.35f);
            p.setColor(prog ? withAlpha(0xFF5AF0FF, 140 + (int) (115 * waveA)) : 0x24FFFFFF);
            p.setStrokeWidth(major ? dp(2.5f) : dp(1.2f));
            c.drawLine(cx + r1 * (float) Math.cos(a), cy + r1 * (float) Math.sin(a),
                    cx + r2 * (float) Math.cos(a), cy + r2 * (float) Math.sin(a), p);
        }
        oval.set(cx - R * 0.84f, cy - R * 0.84f, cx + R * 0.84f, cy + R * 0.84f);
        p.setStrokeWidth(R * 0.07f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0x12FFFFFF);
        c.drawArc(oval, 0, 360, false, p);
        SweepGradient sg = new SweepGradient(cx, cy, new int[]{0xFF37E0FF, 0xFF8FFFE0, 0xFF37E0FF}, null);
        matrix.setRotate(-90, cx, cy);
        sg.setLocalMatrix(matrix);
        p.setShader(sg);
        c.drawArc(oval, -90, 360f * percent / 100f, false, p);
        p.setShader(null);
        double ma = Math.toRadians(-90 + 360 * percent / 100f);
        float mx = cx + R * 0.84f * (float) Math.cos(ma), my = cy + R * 0.84f * (float) Math.sin(ma);
        glowDot(c, mx, my, dp(16), 0xFF8FFFE0, 200);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        c.drawCircle(mx, my, dp(4), p);
        drawCenterInfo(c, cx, cy, R, Color.WHITE, 0xFFBDE8EB, t);
        // plug icon
        float py = cy + R * 0.72f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2));
        p.setColor(0xFF7FD8E8);
        c.drawRect(new RectF(cx - dp(5.6f), py - dp(7.5f), cx + dp(5.6f), py + dp(1.2f)), p);
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(cx - dp(3), py - dp(7.5f), cx - dp(3), py - dp(11), p);
        c.drawLine(cx + dp(3), py - dp(7.5f), cx + dp(3), py - dp(11), p);
        Path cord = new Path();
        cord.moveTo(cx, py + dp(1.2f));
        cord.quadTo(cx + dp(9), py + dp(10), cx + dp(1.2f), py + dp(16));
        c.drawPath(cord, p);
    }

    // ---------- Style 10: كرة (glass sphere) ----------
    private void drawSphere(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF03110E);
        cy = h / 2f - dp(12);
        R = Math.min(w, h) * 0.36f;
        glowDot(c, cx, cy, R * 1.7f, 0xFF00BB88, 80);
        RadialGradient sg = new RadialGradient(cx - R * 0.4f, cy - R * 0.45f, R * 1.6f,
                new int[]{0x33FFFFFF, 0x0D8CDCFF, 0x1F78FFDC}, null, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(sg);
        c.drawCircle(cx, cy, R, p);
        p.setShader(null);
        float levelY = cy + R * (1 - 2 * percent / 100f);
        tmpPath.reset();
        tmpPath.addCircle(cx, cy, R - dp(2.5f), Path.Direction.CW);
        waterFill(c, tmpPath, levelY, cy + R, R * 0.9f, R * 0.045f, t * 2.4f, 0xD93CEBFF, 0xE60096A0, w);
        tmpPath.reset();
        tmpPath.addCircle(cx, cy, R - dp(2.5f), Path.Direction.CW);
        waterFill(c, tmpPath, levelY + dp(5), cy + R, R * 0.9f, R * 0.06f, -t * 1.8f + 1f, 0x8C78FFDC, 0x663CEBFF, w);
        c.save();
        tmpPath.reset();
        tmpPath.addCircle(cx, cy, R - dp(2.5f), Path.Direction.CW);
        c.clipPath(tmpPath);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 9; i++) {
            float range = R * 1.9f;
            float byy = cy + R - dp(4) - ((t * sp[i] + ph[i] * 3f) % range);
            float bxx = cx + (nx[i] - 0.5f) * R * 1.5f + (float) Math.sin(t * 2.2f + i) * dp(3);
            if (byy > levelY + dp(5)) {
                p.setColor(0x66FFFFFF);
                c.drawCircle(bxx, byy, dp(1.3f) + (i % 3) * dp(1.1f), p);
            }
        }
        c.restore();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2));
        p.setColor(0x99C8FFF0);
        c.drawCircle(cx, cy, R, p);
        p.setStrokeWidth(dp(4.4f));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0x80FFFFFF);
        c.drawArc(new RectF(cx - R * 0.82f, cy - R * 0.82f, cx + R * 0.82f, cy + R * 0.82f), -137, 40, false, p);
        p.setStrokeWidth(dp(2.5f));
        c.drawArc(new RectF(cx - R * 0.86f, cy - R * 0.86f, cx + R * 0.86f, cy + R * 0.86f), -66, 11, false, p);
        drawBolt(c, cx, cy - R * 0.28f, R * 0.22f, 0xFFEFFFF9);
        percentBelow(c, cx, cy + R * 0.18f, 0.5f, R);
        c.save();
        c.translate(cx, cy + R + dp(18));
        c.scale(1f, 0.2f);
        glowDot(c, 0, 0, R * 0.9f, 0xFF00E6BE, 102);
        c.restore();
        labelBelow(c, cx, cy + R + dp(60), R, 0xFFBFE8D8, t);
    }

    // ---------- Style 11: مدار (orbiting rings battery) ----------
    private void drawOrbit(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF04110C);
        cy = h / 2f - dp(18);
        float bw = w * 0.30f, bh = h * 0.38f, x = cx - bw / 2f, y = cy - bh / 2f;
        float capW = bw * 0.36f, capH = bh * 0.055f;
        for (int k = 0; k < 3; k++) {
            float tiltDeg = -23f + k * 23f;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(1.6f));
            p.setColor(withAlpha(0xFF46FFB4, 77 + k * 31));
            c.save();
            c.rotate(tiltDeg, cx, cy);
            c.drawOval(new RectF(cx - bw * (1.15f + k * 0.22f), cy - bw * (0.34f + k * 0.10f),
                    cx + bw * (1.15f + k * 0.22f), cy + bw * (0.34f + k * 0.10f)), p);
            c.restore();
            double a = t * (1.2 + k * 0.5) + k * 2.1;
            float rx = bw * (1.15f + k * 0.22f), ry = bw * (0.34f + k * 0.10f);
            double tr = Math.toRadians(tiltDeg);
            float dx = rx * (float) Math.cos(a), dy = ry * (float) Math.sin(a);
            float px = cx + (float) (dx * Math.cos(tr) - dy * Math.sin(tr));
            float py = cy + (float) (dx * Math.sin(tr) + dy * Math.cos(tr));
            glowDot(c, px, py, dp(11), 0xFF3CFFB4, 180);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFE8FFF4);
            c.drawCircle(px, py, dp(2.5f), p);
        }
        batteryPath(tmpPath, x, y, bw, bh, capW, capH);
        LinearGradient gg = new LinearGradient(x, 0, x + bw, 0,
                new int[]{0x2EFFFFFF, 0x0AFFFFFF, 0x1AFFFFFF}, null, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(gg);
        c.drawPath(tmpPath, p);
        p.setShader(null);
        float levelY = y + bh * (1 - percent / 100f);
        batteryPath(tmpPath, x + dp(2.5f), y + dp(2.5f), bw - dp(5), bh - dp(5), capW, capH);
        waterFill(c, tmpPath, levelY + dp(2.5f), y + bh, dp(75), bh * 0.014f, t * 2.6f, 0xF248FFAA, 0xF200965A, w);
        batteryPath(tmpPath, x, y, bw, bh, capW, capH);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1.6f));
        p.setColor(0xE6BEFFE6);
        c.drawPath(tmpPath, p);
        p.setStrokeWidth(dp(2.5f));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0x4DFFFFFF);
        c.drawLine(x + bw * 0.15f, y + bh * 0.1f, x + bw * 0.15f, y + bh * 0.5f, p);
        drawBolt(c, cx, cy, bh * 0.14f, 0xFFEFFFF6);
        percentBelow(c, cx, y + bh + dp(37), 0.42f, R);
        labelBelow(c, cx, y + bh + dp(66), R, 0xFFBFE8D8, t);
    }
    // ---------- Style 12: نقاط (dotted ring) ----------
    private void drawDotsRing(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF040D12);
        glowDot(c, cx, cy, R * 1.2f, 0xFF0066CC, 60);
        int n = 40;
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(i * (360f / n) - 90);
            float frac = (float) i / n;
            int cr = (int) (56 + (90 - 56) * frac);
            int cg2 = (int) (240 + (110 - 240) * frac);
            int cb = 255;
            float waveA = 0.35f + 0.65f * (0.5f + 0.5f * (float) Math.sin(t * 3.2f - i * 0.42f));
            boolean prog = frac <= percent / 100f;
            float al = prog ? waveA : 0.15f;
            float rr = dp(2.2f) + dp(1.4f) * (0.5f + 0.5f * (float) Math.sin(t * 3.2f - i * 0.42f));
            int col = 0xFF000000 | (cr << 16) | (cg2 << 8) | cb;
            if (prog) glowDot(c, cx + R * (float) Math.cos(a), cy + R * (float) Math.sin(a), rr * 3f, col, (int) (120 * al));
            p.setColor(withAlpha(col, (int) (255 * al)));
            c.drawCircle(cx + R * (float) Math.cos(a), cy + R * (float) Math.sin(a), rr, p);
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1));
        p.setColor(0x14FFFFFF);
        c.drawCircle(cx, cy, R * 0.86f, p);
        drawCenterInfo(c, cx, cy, R, Color.WHITE, 0xFFBFD8EB, t);
    }

    // ---------- Style 13: مربع (square wave battery) ----------
    private void drawSquareWave(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF03120D);
        cy = h / 2f - dp(18);
        float s = Math.min(w, h) * 0.46f, x = cx - s / 2f, y = cy - s / 2f;
        glowDot(c, cx, cy, s, 0xFF00BB66, 70);
        glowDot(c, cx, y - dp(28), dp(30), 0xFF9DFFCE, 120);
        drawBolt(c, cx, y - dp(28), dp(16), 0xFF9DFFCE);
        tmpPath.reset();
        tmpPath.addRoundRect(new RectF(x, y, x + s, y + s), s * 0.18f, s * 0.18f, Path.Direction.CW);
        LinearGradient gg = new LinearGradient(x, y, x + s, y + s,
                new int[]{0x24FFFFFF, 0x08FFFFFF, 0x17FFFFFF}, null, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(gg);
        c.drawPath(tmpPath, p);
        p.setShader(null);
        float levelY = y + s * (1 - percent / 100f);
        tmpPath.reset();
        tmpPath.addRoundRect(new RectF(x + dp(3), y + dp(3), x + s - dp(3), y + s - dp(3)), s * 0.15f, s * 0.15f, Path.Direction.CW);
        waterFill(c, tmpPath, levelY + dp(3), y + s, s * 0.5f, s * 0.03f, t * 2.4f, 0xF234FF96, 0xF2009655, w);
        tmpPath.reset();
        tmpPath.addRoundRect(new RectF(x + dp(3), y + dp(3), x + s - dp(3), y + s - dp(3)), s * 0.15f, s * 0.15f, Path.Direction.CW);
        waterFill(c, tmpPath, levelY + dp(7), y + s, s * 0.5f, s * 0.045f, -t * 1.9f + 3f, 0x8096FFCD, 0x5934FF96, w);
        tmpPath.reset();
        tmpPath.addRoundRect(new RectF(x, y, x + s, y + s), s * 0.18f, s * 0.18f, Path.Direction.CW);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2));
        p.setColor(0xD9BEFFE6);
        c.drawPath(tmpPath, p);
        drawBolt(c, cx, cy, s * 0.13f, 0xFFEFFFF6);
        percentBelow(c, cx, y + s + dp(40), 0.46f, R);
        progressBar(c, cx - w * 0.3f, y + s + dp(63), w * 0.6f, dp(7.5f), percent / 100f, t, 0xFF0E9F6E, 0xFF6CFFB8);
        labelBelow(c, cx, y + s + dp(95), R, 0xFFBFE8D8, t);
    }

    // ---------- Style 14: تعبئة (classic fill battery) ----------
    private void drawClassicFill(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF04120C);
        cy = h / 2f - dp(18);
        float bw = w * 0.36f, bh = h * 0.36f, x = cx - bw / 2f, y = cy - bh / 2f;
        float capW = bw * 0.36f, capH = bh * 0.05f;
        glowDot(c, cx, cy, bw * 1.05f, 0xFF00AA55, 70);
        batteryPath(tmpPath, x, y, bw, bh, capW, capH);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2.2f));
        p.setColor(0xE6C8FFE6);
        c.drawPath(tmpPath, p);
        float fh = (bh - dp(6)) * percent / 100f;
        c.save();
        batteryPath(tmpPath, x + dp(3), y + dp(3), bw - dp(6), bh - dp(6), capW, capH);
        c.clipPath(tmpPath);
        LinearGradient fg = new LinearGradient(0, y + bh - dp(3) - fh, 0, y + bh - dp(3), 0xFF8CFFC8, 0xFF00A05A, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(fg);
        c.drawRect(x + dp(3), y + bh - dp(3) - fh, x + bw - dp(3), y + bh - dp(3), p);
        p.setShader(null);
        float shy = y + bh - dp(3) - fh;
        p.setColor(withAlpha(0xFFFFFFFF, 64 + (int) (38 * Math.sin(t * 3f))));
        c.drawOval(new RectF(cx - bw * 0.32f, shy - bh * 0.02f, cx + bw * 0.32f, shy + bh * 0.02f), p);
        for (int i = 0; i < 6; i++) {
            float sx = x + dp(9) + nx[i] * (bw - dp(18));
            float sy2 = y + bh - ((t * sp[i] * 1.6f + ph[i] * 4f) % bh);
            if (sy2 > shy) {
                p.setColor(0x47FFFFFF);
                c.drawRect(sx, sy2, sx + dp(2), sy2 + dp(6), p);
            }
        }
        c.restore();
        drawBolt(c, cx, y + bh * 0.30f, bh * 0.11f, 0xEBFFFFFF);
        percentBelow(c, cx, y + bh + dp(36), 0.42f, R);
        progressBar(c, cx - w * 0.28f, y + bh + dp(60), w * 0.56f, dp(7), percent / 100f, t, 0xFF0E9F6E, 0xFF6CFFB8);
        float da = 0.5f + 0.5f * (float) Math.sin(t * 4f);
        p.setStyle(Paint.Style.FILL);
        p.setColor(withAlpha(0xFF6CFFB8, 102 + (int) (153 * da)));
        c.drawCircle(cx - w * 0.14f, y + bh + dp(88), dp(3.2f), p);
        labelBelow(c, cx + dp(5), y + bh + dp(88), R, 0xFFBFE8D8, t);
    }

    // ---------- Style 15: سداسي (hexagon) ----------
    private void drawHexagon(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF03120E);
        cy = h / 2f - dp(12);
        R = Math.min(w, h) * 0.36f;
        glowDot(c, cx, cy, R * 1.5f, 0xFF00BB77, 80);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 5; i++) {
            float bx = cx + (i - 2) * R * 0.5f;
            float bh2 = R * (0.5f + 0.3f * (float) Math.sin(t * 2f + i * 1.7f));
            LinearGradient bg = new LinearGradient(0, cy - R, 0, cy - R - bh2, 0x4D50FFAA, 0x0050FFAA, Shader.TileMode.CLAMP);
            p.setShader(bg);
            c.drawRect(bx - dp(2), cy - R - bh2, bx + dp(2), cy - R, p);
            p.setShader(null);
        }
        Path hex = new Path();
        for (int i = 0; i < 6; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 3;
            float px = cx + R * (float) Math.cos(a), py = cy + R * (float) Math.sin(a);
            if (i == 0) hex.moveTo(px, py); else hex.lineTo(px, py);
        }
        hex.close();
        p.setStyle(Paint.Style.STROKE);
        p.setMaskFilter(new BlurMaskFilter(dp(6), BlurMaskFilter.Blur.NORMAL));
        p.setColor(0x993CFFA0);
        p.setStrokeWidth(dp(5));
        c.drawPath(hex, p);
        p.setMaskFilter(null);
        p.setColor(0xFF5CFFB0);
        p.setStrokeWidth(dp(2.2f));
        c.drawPath(hex, p);
        p.setColor(0xFFD8FFEC);
        p.setStrokeWidth(dp(3.2f));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setPathEffect(new android.graphics.DashPathEffect(new float[]{dp(38), dp(320)}, -t * dp(110)));
        c.drawPath(hex, p);
        p.setPathEffect(null);
        Path hex2 = new Path();
        for (int i = 0; i < 6; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 3;
            float px = cx + R * 0.82f * (float) Math.cos(a), py = cy + R * 0.82f * (float) Math.sin(a);
            if (i == 0) hex2.moveTo(px, py); else hex2.lineTo(px, py);
        }
        hex2.close();
        p.setColor(0x5978FFBE);
        p.setStrokeWidth(dp(1.3f));
        c.drawPath(hex2, p);
        drawBolt(c, cx, cy - R * 0.42f, R * 0.2f, 0xFFEFFFF6);
        percentBelow(c, cx, cy + R * 0.12f, 0.55f, R);
        c.save();
        c.translate(cx, cy + R * 1.15f);
        c.scale(1f, 0.2f);
        glowDot(c, 0, 0, R * 0.8f, 0xFF3CFFA0, 115);
        c.restore();
        p.setColor(0x9978FFBE);
        p.setStrokeWidth(dp(1.3f));
        c.drawOval(new RectF(cx - R * 0.55f, cy + R * 1.15f - R * 0.1f, cx + R * 0.55f, cy + R * 1.15f + R * 0.1f), p);
        labelBelow(c, cx, cy + R * 1.45f, R, 0xFFBFE8D8, t);
    }
    // ---------- Style 16: حلزون (spiral battery) ----------
    private void drawSpiral(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF040B14);
        cy = h / 2f - dp(18);
        float bw = w * 0.28f, bh = h * 0.36f, x = cx - bw / 2f, y = cy - bh / 2f;
        float capW = bw * 0.36f, capH = bh * 0.05f;
        glowDot(c, cx, cy, bw * 1.2f, 0xFF2266CC, 80);
        batteryPath(tmpPath, x, y, bw, bh, capW, capH);
        LinearGradient gg = new LinearGradient(x, 0, x + bw, 0, 0x29FFFFFF, 0x0DFFFFFF, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(gg);
        c.drawPath(tmpPath, p);
        p.setShader(null);
        float levelY = y + bh * (1 - percent / 100f);
        batteryPath(tmpPath, x + dp(2.5f), y + dp(2.5f), bw - dp(5), bh - dp(5), capW, capH);
        waterFill(c, tmpPath, levelY + dp(2.5f), y + bh, dp(69), bh * 0.014f, t * 2.2f, 0xE65AC8FF, 0xE6006EDC, w);
        batteryPath(tmpPath, x, y, bw, bh, capW, capH);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1.6f));
        p.setColor(0xE6BEEBFF);
        c.drawPath(tmpPath, p);
        drawBolt(c, cx, cy, bh * 0.13f, 0xFFEAF6FF);
        for (int k = 0; k < 4; k++) {
            float frac = (0.15f + k * 0.24f + t * 0.12f) % 1f;
            float sy = y + bh * (1 - frac);
            float swx = bw * (0.85f + 0.25f * (float) Math.sin(frac * Math.PI));
            p.setColor(withAlpha(0xFF6ED7FF, 64 + (int) (102 * Math.sin(frac * Math.PI))));
            p.setStrokeWidth(dp(1.6f));
            c.drawOval(new RectF(cx - swx, sy - bw * 0.16f, cx + swx, sy + bw * 0.16f), p);
            double da = t * 2 + k * 1.6;
            float px = cx + swx * (float) Math.cos(da), py = sy + bw * 0.16f * (float) Math.sin(da);
            glowDot(c, px, py, dp(9), 0xFF6ED7FF, 180);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFEAF6FF);
            c.drawCircle(px, py, dp(2.2f), p);
            p.setStyle(Paint.Style.STROKE);
        }
        p.setColor(0x806ED7FF);
        p.setStrokeWidth(dp(1.6f));
        c.drawOval(new RectF(cx - bw * 0.9f, y + bh + dp(16) - bw * 0.2f, cx + bw * 0.9f, y + bh + dp(16) + bw * 0.2f), p);
        percentBelow(c, cx, y + bh + dp(45), 0.42f, R);
        labelBelow(c, cx, y + bh + dp(74), R, 0xFFC2DCE8, t);
    }

    // ---------- Style 17: تدرج (gradient ring + wave) ----------
    private void drawGradRing(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF050814);
        float sw = R * 0.13f;
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 14; i++) {
            int a = 30 + (int) (60 * (0.5f + 0.5f * Math.sin(t * 1.8f + i * 1.9f)));
            p.setColor(withAlpha(i % 2 == 1 ? 0xFF9AA8FF : 0xFFFFFFFF, a));
            c.drawCircle(nx[i] * w, ny[i] * h, dp(0.9f) + (i % 3) * dp(0.5f), p);
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(sw);
        p.setColor(0x14FFFFFF);
        c.drawCircle(cx, cy, R, p);
        SweepGradient g = new SweepGradient(cx, cy, new int[]{0xFF38BDF8, 0xFF818CF8, 0xFFC084FC, 0xFF38BDF8}, null);
        matrix.setRotate(-90, cx, cy);
        g.setLocalMatrix(matrix);
        p.setShader(g);
        c.drawCircle(cx, cy, R, p);
        p.setShader(null);
        // shimmer
        SweepGradient g2 = new SweepGradient(cx, cy, new int[]{0x00FFFFFF, 0x73FFFFFF, 0x00FFFFFF, 0x00FFFFFF}, new float[]{0f, 0.08f, 0.16f, 1f});
        matrix.setRotate((t * 30f) % 360f, cx, cy);
        g2.setLocalMatrix(matrix);
        p.setShader(g2);
        c.drawCircle(cx, cy, R, p);
        p.setShader(null);
        double ha = Math.toRadians((t * 30f) % 360f);
        glowDot(c, cx + R * (float) Math.cos(ha), cy + R * (float) Math.sin(ha), sw * 1.6f, 0xFFC084FC, 160);
        drawCenterInfo(c, cx, cy, R, 0xFFF2F4FF, 0xFFB9C2E8, t);
        float wy = cy + R * 1.35f;
        p.setStyle(Paint.Style.STROKE);
        for (int k = 0; k < 3; k++) {
            Path wave = new Path();
            float amp = dp(6) + k * dp(4);
            float ph2 = t * (1.2f + k * 0.4f) + k * 1.3f;
            for (float x2 = 0; x2 <= w; x2 += dp(3)) {
                float yy = wy + amp * (float) Math.sin((x2 / dp(88)) * (float) Math.PI * 2f + ph2);
                if (x2 == 0) wave.moveTo(x2, yy); else wave.lineTo(x2, yy);
            }
            int cr = 130 + k * 30, cg3 = 140 + k * 20;
            p.setColor(withAlpha(0xFF000000 | (cr << 16) | (cg3 << 8) | 0xFF, 128 - k * 33));
            p.setStrokeWidth(dp(1.9f) - k * dp(0.4f));
            c.drawPath(wave, p);
        }
    }

    // ---------- Style 18: مائل (tilted battery) ----------
    private void drawTiltBatt(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF040D12);
        cy = h / 2f - dp(18);
        float bw = w * 0.30f, bh = h * 0.34f;
        glowDot(c, cx, cy, bw * 1.3f, 0xFF00AACC, 70);
        c.save();
        c.translate(cx, cy);
        c.rotate(-24f);
        float x = -bw / 2f, y = -bh / 2f;
        float capW = bw * 0.36f, capH = bh * 0.05f;
        p.setStyle(Paint.Style.STROKE);
        for (int k = 0; k < 2; k++) {
            p.setColor(withAlpha(0xFF5AE6FF, 89 + k * 51));
            p.setStrokeWidth(dp(1.6f));
            c.save();
            c.rotate(29f + k * 29f);
            c.drawOval(new RectF(-bw * (1.2f + k * 0.28f), -bw * (0.36f + k * 0.14f),
                    bw * (1.2f + k * 0.28f), bw * (0.36f + k * 0.14f)), p);
            c.restore();
        }
        batteryPath(tmpPath, x, y, bw, bh, capW, capH);
        LinearGradient gg = new LinearGradient(x, 0, x + bw, 0,
                new int[]{0x33FFFFFF, 0x0DFFFFFF, 0x1FFFFFFF}, null, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(gg);
        c.drawPath(tmpPath, p);
        p.setShader(null);
        float levelY = y + bh * (1 - percent / 100f);
        c.save();
        batteryPath(tmpPath, x + dp(2.5f), y + dp(2.5f), bw - dp(5), bh - dp(5), capW, capH);
        c.clipPath(tmpPath);
        Path wave = new Path();
        wave.moveTo(x, levelY + dp(4) * (float) Math.sin(t * 2.4f));
        for (float px2 = 0; px2 <= bw; px2 += dp(3))
            wave.lineTo(x + px2, levelY + dp(4) * (float) Math.sin(px2 / dp(25) + t * 2.4f));
        wave.lineTo(x + bw, y + bh);
        wave.lineTo(x, y + bh);
        wave.close();
        LinearGradient fg = new LinearGradient(0, levelY, 0, y + bh, 0xF26EEBFF, 0xF2008CE6, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(fg);
        c.drawPath(wave, p);
        p.setShader(null);
        c.restore();
        batteryPath(tmpPath, x, y, bw, bh, capW, capH);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1.6f));
        p.setColor(0xE6C8F0FF);
        c.drawPath(tmpPath, p);
        p.setStrokeWidth(dp(2.5f));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0x59FFFFFF);
        c.drawLine(x + bw * 0.15f, y + bh * 0.12f, x + bw * 0.15f, y + bh * 0.5f, p);
        drawBolt(c, 0, 0, bh * 0.13f, 0xFFF2FBFF);
        c.restore();
        double oa = t * 1.6;
        float ox = cx + bw * 1.2f * (float) Math.cos(oa), oy = cy + bw * 0.4f * (float) Math.sin(oa);
        glowDot(c, ox, oy, dp(11), 0xFF5AE6FF, 170);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        c.drawCircle(ox, oy, dp(2.2f), p);
        percentBelow(c, cx, cy + bh * 0.72f, 0.42f, R);
        int n = 7;
        float dw = w * 0.055f, gap = dp(5);
        float tw = n * dw + (n - 1) * gap;
        int filled = Math.round(percent / 100f * n);
        for (int i = 0; i < n; i++) {
            float dx = cx - tw / 2f + i * (dw + gap);
            boolean on = i < filled;
            boolean isA = i == filled;
            float a = on ? 0.9f : (isA ? 0.4f + 0.4f * (float) Math.sin(t * 5f) : 0.15f);
            p.setColor(withAlpha(0xFF6EEBFF, (int) (255 * a)));
            c.save();
            c.translate(dx + dw / 2f, cy + bh * 0.72f + dp(33));
            c.skew(-0.4f, 0);
            c.drawRoundRect(new RectF(-dw / 2f, -dp(4.4f), dw / 2f, dp(4.4f)), dp(2.5f), dp(2.5f), p);
            c.restore();
        }
        labelBelow(c, cx, cy + bh * 0.72f + dp(62), R, 0xFFC2DCE8, t);
    }

    // ---------- Style 19: هاتف (phone wave) ----------
    private void drawPhoneWave(Canvas c, float w, float h, float cx, float cy, float R, float t) {
        drawBackground(c, 0xFF040E14);
        cy = h / 2f - dp(18);
        float pw = w * 0.42f, ph2 = h * 0.46f, x = cx - pw / 2f, y = cy - ph2 / 2f;
        glowDot(c, cx, cy + ph2 * 0.3f, pw * 1.1f, 0xFF00AACC, 60);
        tmpPath.reset();
        tmpPath.addRoundRect(new RectF(x, y, x + pw, y + ph2), pw * 0.14f, pw * 0.14f, Path.Direction.CW);
        LinearGradient gg = new LinearGradient(x, y, x + pw, y + ph2, 0x1FFFFFFF, 0x08FFFFFF, Shader.TileMode.CLAMP);
        p.setStyle(Paint.Style.FILL);
        p.setShader(gg);
        c.drawPath(tmpPath, p);
        p.setShader(null);
        p.setColor(0x26FFFFFF);
        c.drawRoundRect(new RectF(cx - pw * 0.18f, y + dp(5), cx + pw * 0.18f, y + dp(11)), dp(3), dp(3), p);
        float levelY = y + ph2 * (1 - percent / 100f);
        tmpPath.reset();
        tmpPath.addRoundRect(new RectF(x + dp(3), y + dp(3), x + pw - dp(3), y + ph2 - dp(3)), pw * 0.11f, pw * 0.11f, Path.Direction.CW);
        waterFill(c, tmpPath, levelY + dp(3), y + ph2, pw * 0.7f, pw * 0.035f, t * 2.2f, 0xE638E0FF, 0xE60082DC, w);
        tmpPath.reset();
        tmpPath.addRoundRect(new RectF(x + dp(3), y + dp(3), x + pw - dp(3), y + ph2 - dp(3)), pw * 0.11f, pw * 0.11f, Path.Direction.CW);
        waterFill(c, tmpPath, levelY + dp(7), y + ph2, pw * 0.7f, pw * 0.05f, -t * 1.7f + 2f, 0x738CF0FF, 0x4D38E0FF, w);
        tmpPath.reset();
        tmpPath.addRoundRect(new RectF(x, y, x + pw, y + ph2), pw * 0.14f, pw * 0.14f, Path.Direction.CW);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2));
        p.setColor(0xD9BEF0FF);
        c.drawPath(tmpPath, p);
        drawBolt(c, cx, cy - ph2 * 0.18f, pw * 0.16f, 0xFFEAF9FF);
        percentBelow(c, cx, cy + ph2 * 0.05f, 0.55f, pw);
        textPaint.setTextSize(pw * 0.10f);
        textPaint.setColor(0xFFD8F2FA);
        textPaint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float ly = cy + ph2 * 0.22f;
        c.drawText(charging ? "جاري الشحن" : "غير متصل بالشاحن", cx, ly - (fm.ascent + fm.descent) / 2f, textPaint);
        c.save();
        c.translate(cx, y + ph2 + dp(15));
        c.scale(1f, 0.16f);
        glowDot(c, 0, 0, pw * 0.8f, 0xFF38E0FF, 128);
        c.restore();
    }

    // ---------- Shared center info ----------
    private void drawCenterInfo(Canvas c, float cx, float cy, float R, int mainColor, int subColor, float t) {
        // percent
        textPaint.setColor(mainColor);
        textPaint.setTextSize(R * 0.52f);
        textPaint.setShadowLayer(dp(3), 0, dp(1), 0x55000000);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textY = cy - R * 0.08f - (fm.ascent + fm.descent) / 2f;
        c.drawText(percent + "%", cx, textY, textPaint);
        textPaint.clearShadowLayer();

        // bolt + label row
        String label = charging ? "جاري الشحن" : "غير متصل بالشاحن";
        textPaint.setTextSize(R * 0.14f);
        textPaint.setColor(subColor);
        float labelW = textPaint.measureText(label);
        float bolt = R * 0.15f;
        float gap = dp(5);
        float total = bolt + gap + labelW;
        float startX = cx + total / 2f; // RTL: bolt on the right
        float rowY = cy + R * 0.42f;
        if (charging) {
            float tw = 0.85f + 0.3f * (0.5f + 0.5f * (float) Math.sin(t * 4f));
            drawBolt(c, startX - bolt / 2f, rowY - bolt * 0.15f, bolt * tw, 0xFFFFD93D);
        }
        textPaint.setTextAlign(Paint.Align.RIGHT);
        c.drawText(label, startX - bolt - gap, rowY + R * 0.05f, textPaint);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    private void drawBolt(Canvas c, float cx, float cy, float half, int color) {
        Path b = new Path();
        b.moveTo(cx + (13 - 12) / 12f * half, cy + (2 - 12) / 12f * half);
        b.lineTo(cx + (4 - 12) / 12f * half, cy + (14 - 12) / 12f * half);
        b.lineTo(cx + (10 - 12) / 12f * half, cy + (14 - 12) / 12f * half);
        b.lineTo(cx + (8 - 12) / 12f * half, cy + (22 - 12) / 12f * half);
        b.lineTo(cx + (18 - 12) / 12f * half, cy + (10 - 12) / 12f * half);
        b.lineTo(cx + (12 - 12) / 12f * half, cy + (10 - 12) / 12f * half);
        b.close();
        p.setStyle(Paint.Style.FILL);
        p.setShader(null);
        p.setColor(color);
        c.drawPath(b, p);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
    }
}
