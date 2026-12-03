package com.zaidlh.chargescreen;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Shared Islamic-night theme helpers. */
public class Ui {
    public static final int BG_TOP = 0xFF0A3833, BG_MID = 0xFF062420, BG_BOT = 0xFF03120F;
    public static final int GLASS = 0xB8102A25, STROKE = 0x2478C8AA;
    public static final int GOLD = 0xFFE3C167, GOLD2 = 0xFFD8B25C;
    public static final int GREEN = 0xFF2ECC71, GREEN_D = 0xFF0E9F6E;
    public static final int TXT = 0xFFEAF6F0, SUB = 0xFFA8CBBE;

    public static float d(Context c) { return c.getResources().getDisplayMetrics().density; }

    public static GradientDrawable bg() {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{BG_TOP, BG_MID, BG_BOT});
    }

    public static GradientDrawable glass(Context c, boolean selected) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(GLASS);
        g.setCornerRadius(18 * d(c));
        if (selected) g.setStroke((int) (1.8f * d(c)), GREEN);
        else g.setStroke((int) (1 * d(c)), STROKE);
        return g;
    }

    public static GradientDrawable greenBtn(Context c) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{GREEN_D, GREEN});
        g.setCornerRadius(30 * d(c));
        return g;
    }

    public static GradientDrawable circle(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    public static TextView text(Context c, String s, int color, float sp, int gravity) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(sp);
        t.setGravity(gravity);
        return t;
    }

    /** Gold ornamental divider: line - ۩ - line */
    public static View divider(Context c) {
        float d = d(c);
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (26 * d), 0, (int) (26 * d), 0);
        View l1 = new View(c);
        l1.setBackgroundColor(GOLD2);
        l1.setAlpha(0.7f);
        row.addView(l1, new LinearLayout.LayoutParams(0, (int) (1 * d), 1f));
        TextView orn = text(c, "۩", GOLD2, 15, Gravity.CENTER);
        LinearLayout.LayoutParams oLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        oLp.leftMargin = oLp.rightMargin = (int) (10 * d);
        row.addView(orn, oLp);
        View l2 = new View(c);
        l2.setBackgroundColor(GOLD2);
        l2.setAlpha(0.7f);
        row.addView(l2, new LinearLayout.LayoutParams(0, (int) (1 * d), 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = lp.bottomMargin = (int) (12 * d);
        row.setLayoutParams(lp);
        return row;
    }

    /** Mosque header with title + optional back/settings button on the left. */
    public static FrameLayout header(Context c, String title, String sub,
                                     String btnText, View.OnClickListener btnListener, float heightDp) {
        float d = d(c);
        FrameLayout f = new FrameLayout(c);
        ImageView img = new ImageView(c);
        img.setImageResource(c.getResources().getIdentifier("mosque_header", "drawable", c.getPackageName()));
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        f.addView(img, new FrameLayout.LayoutParams(-1, -1));
        View fade = new View(c);
        fade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x26062420, 0x8C062420, 0xFF062420}));
        f.addView(fade, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout ttl = new LinearLayout(c);
        ttl.setOrientation(LinearLayout.VERTICAL);
        ttl.setGravity(Gravity.CENTER);
        TextView t1 = text(c, title, Color.WHITE, 27, Gravity.CENTER);
        t1.setShadowLayer(8, 0, 2, 0x99000000);
        ttl.addView(t1);
        if (sub != null) {
            TextView t2 = text(c, sub, 0xFFBFE0D2, 13, Gravity.CENTER);
            ttl.addView(t2);
        }
        FrameLayout.LayoutParams ttlLp = new FrameLayout.LayoutParams(-2, -2,
                Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        ttlLp.bottomMargin = (int) (14 * d);
        f.addView(ttl, ttlLp);
        if (btnText != null) {
            TextView btn = text(c, btnText, GOLD2, 19, Gravity.CENTER);
            GradientDrawable bb = new GradientDrawable();
            bb.setColor(0xB314322C);
            bb.setCornerRadius(12 * d);
            bb.setStroke((int) (1 * d), 0x4078C8AA);
            btn.setBackground(bb);
            FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams((int) (38 * d), (int) (38 * d),
                    Gravity.TOP | Gravity.LEFT);
            bLp.leftMargin = (int) (16 * d);
            bLp.topMargin = (int) (16 * d);
            f.addView(btn, bLp);
            if (btnListener != null) btn.setOnClickListener(btnListener);
        }
        f.setLayoutParams(new LinearLayout.LayoutParams(-1, (int) (heightDp * d)));
        return f;
    }

    public static TextView goldTitle(Context c, String s) {
        TextView t = text(c, s, GOLD, 19, Gravity.RIGHT);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = (int) (18 * d(c));
        lp.bottomMargin = (int) (10 * d(c));
        lp.rightMargin = (int) (24 * d(c));
        t.setLayoutParams(lp);
        return t;
    }

    public static TextView footer(Context c) {
        TextView t = text(c, "۩ ZA ID LH ۩", GOLD2, 13, Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = (int) (10 * d(c));
        lp.bottomMargin = (int) (22 * d(c));
        t.setLayoutParams(lp);
        return t;
    }
}
