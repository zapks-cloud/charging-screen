package com.zaidlh.chargescreen;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Draws the lock-screen chrome the native keyguard would have shown:
 * padlock, date, big clock, phone/camera corner glyphs, and the active
 * notifications as cards at the bottom.
 */
public class LockOverlayView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final float density = getResources().getDisplayMetrics().density;
    private List<NotifCenter.Entry> entries = new java.util.ArrayList<>();

    private final Handler handler = new Handler();
    private final Runnable tick = new Runnable() {
        @Override public void run() { invalidate(); handler.postDelayed(this, 20000); }
    };
    private final Runnable notifListener = new Runnable() {
        @Override public void run() {
            entries = NotifCenter.entries();
            invalidate();
        }
    };

    public LockOverlayView(Context c) {
        super(c);
        entries = NotifCenter.entries();
    }

    private float dp(float v) { return v * density; }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        NotifCenter.addListener(notifListener);
        handler.post(tick);
    }

    @Override protected void onDetachedFromWindow() {
        NotifCenter.removeListener(notifListener);
        handler.removeCallbacks(tick);
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        int gray = 0xFF9AA0A6;

        // padlock
        float lx = w / 2f, ly = h * 0.072f, ls = w * 0.020f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2.2f));
        p.setColor(gray);
        c.drawArc(new RectF(lx - ls * 0.7f, ly - ls * 1.5f, lx + ls * 0.7f, ly + ls * 0.3f),
                180, 180, false, p);
        p.setStyle(Paint.Style.FILL);
        c.drawRoundRect(new RectF(lx - ls, ly - ls * 0.15f, lx + ls, ly + ls * 1.15f), dp(2), dp(2), p);

        // date
        tp.setColor(gray);
        tp.setTextSize(w * 0.040f);
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        String date = new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(new Date());
        c.drawText(date, w / 2f, h * 0.128f, tp);

        // clock
        tp.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        tp.setTextSize(w * 0.24f);
        tp.setColor(0xFF9E9E9E);
        boolean h24 = android.text.format.DateFormat.is24HourFormat(getContext());
        String time = new SimpleDateFormat(h24 ? "HH:mm" : "h:mm", Locale.getDefault()).format(new Date());
        c.drawText(time, w / 2f, h * 0.235f, tp);

        // corner glyphs
        drawPhone(c, w * 0.095f, h * 0.957f, w * 0.030f, gray);
        drawCamera(c, w * 0.905f, h * 0.957f, w * 0.032f, gray);

        // notification cards, stacked upward from above the corner glyphs
        if (entries.isEmpty()) return;
        float cardH = dp(62), gap = dp(8), mx = dp(18);
        float bottom = h - dp(84);
        int max = 2;
        int count = Math.min(entries.size(), max);
        for (int i = 0; i < count; i++) {
            NotifCenter.Entry en = entries.get(i);
            float y1 = bottom - (count - 1 - i) * (cardH + gap);
            float y0 = y1 - cardH;
            drawCard(c, en, mx, y0, w - mx, y1);
        }
        if (entries.size() > max) {
            tp.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            tp.setTextSize(dp(12));
            tp.setColor(0xFF8A8F98);
            float topY = bottom - count * (cardH + gap);
            c.drawText("+" + (entries.size() - max), w / 2f, topY - dp(6), tp);
        }
    }

    private void drawCard(Canvas c, NotifCenter.Entry en, float x0, float y0, float x1, float y1) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xEB16181F);
        c.drawRoundRect(new RectF(x0, y0, x1, y1), dp(14), dp(14), p);
        float ic = dp(20);
        float icx = x0 + dp(16) + ic, icy = (y0 + y1) / 2f;
        if (en.icon != null) {
            en.icon.setBounds((int) (icx - ic), (int) (icy - ic), (int) (icx + ic), (int) (icy + ic));
            en.icon.draw(c);
        }
        float tx = x0 + dp(16) + ic * 2 + dp(12);
        float avail = x1 - tx - dp(56);
        tp.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        tp.setTextAlign(Paint.Align.LEFT);
        tp.setTextSize(dp(11));
        tp.setColor(0xFF9BA1AB);
        String app = TextUtils.ellipsize(en.app, tp, avail, TextUtils.TruncateAt.END).toString();
        c.drawText(app, tx, y0 + dp(20), tp);
        tp.setTextSize(dp(14));
        tp.setColor(0xFFEDEFF4);
        String line = en.title + (en.text.length() > 0 ? ": " + en.text : "");
        line = TextUtils.ellipsize(line, tp, avail, TextUtils.TruncateAt.END).toString();
        c.drawText(line, tx, y0 + dp(42), tp);
        // time
        tp.setTextSize(dp(11));
        tp.setColor(0xFF9BA1AB);
        tp.setTextAlign(Paint.Align.RIGHT);
        boolean h24 = android.text.format.DateFormat.is24HourFormat(getContext());
        String tm = new SimpleDateFormat(h24 ? "HH:mm" : "h:mm", Locale.getDefault())
                .format(new Date(en.time));
        c.drawText(tm, x1 - dp(14), y0 + dp(20), tp);
        tp.setTextAlign(Paint.Align.LEFT);
    }

    private void drawPhone(Canvas c, float x, float y, float r, int color) {
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * 0.42f);
        p.setStrokeCap(Paint.Cap.ROUND);
        Path handset = new Path();
        RectF oval = new RectF(x - r, y - r, x + r, y + r);
        handset.addArc(oval, 210, 120);
        c.drawPath(handset, p);
        p.setStyle(Paint.Style.FILL);
        double a1 = Math.toRadians(210), a2 = Math.toRadians(330);
        c.drawCircle((float) (x + r * Math.cos(a1)), (float) (y + r * Math.sin(a1)), r * 0.34f, p);
        c.drawCircle((float) (x + r * Math.cos(a2)), (float) (y + r * Math.sin(a2)), r * 0.34f, p);
    }

    private void drawCamera(Canvas c, float x, float y, float r, int color) {
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * 0.18f);
        c.drawRoundRect(new RectF(x - r, y - r * 0.7f, x + r, y + r * 0.7f), r * 0.25f, r * 0.25f, p);
        p.setStyle(Paint.Style.FILL);
        c.drawRect(x - r * 0.35f, y - r * 0.9f, x + r * 0.35f, y - r * 0.7f, p);
        c.drawCircle(x, y, r * 0.32f, p);
    }
}
