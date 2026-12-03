package com.zaidlh.chargescreen;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

public class SettingsActivity extends Activity {
    private float d;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        d = getResources().getDisplayMetrics().density;
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Ui.BG_BOT);
        w.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(Ui.bg());
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(col);

        col.addView(Ui.header(this, "الإعدادات", "التحكم في سلوك شاشة الشحن", "‹",
                v -> finish(), 150));
        col.addView(Ui.divider(this));

        col.addView(Ui.goldTitle(this, "سلوك الشحن ⚡"));
        col.addView(makeSwitch("◈", "وضع التراكب - فوق حلقة الشحن الأصلية",
                "يرسم النمط المختار فوق حلقة الشحن الخاصة بالهاتف مباشرة بدون فتح شاشة جديدة",
                Prefs.overlayMode(this), (b, on) -> {
                    Prefs.setOverlayMode(this, on);
                    if (on && !OverlayController.canDraw(this)) askOverlayPermission();
                }));
        col.addView(makeSwitch("⚡", "فتح شاشة الشحن الكاملة (الوضع القديم)",
                "يفتح شاشة مستقلة بملء الشاشة عند توصيل الكابل",
                Prefs.autoShow(this), (b, on) -> Prefs.setAutoShow(this, on)));
        col.addView(makeSwitch("🔒", "العرض فوق شاشة القفل",
                "إظهار الأنيميشن فوق شاشة القفل عندما يسمح النظام",
                Prefs.showOnLock(this), (b, on) -> Prefs.setShowOnLock(this, on)));
        col.addView(makeSwitch("☀", "إبقاء الشاشة مضاءة أثناء الشحن",
                "منع الشاشة من الانطفاء أثناء عرض الأنيميشن",
                Prefs.keepOn(this), (b, on) -> Prefs.setKeepOn(this, on)));

        col.addView(Ui.goldTitle(this, "عام ۩"));
        col.addView(makeNavRow("⟳", "التحديثات", "الإصدار الحالي 1.2 - التحقق من وجود تحديث",
                v -> startActivity(new Intent(this, UpdateActivity.class))));
        col.addView(makeNavRow("ℹ", "الملاحظات",
                "يمكنك من خلال هذا الخيار تخصيص تجربة الشحن حسب رغبتك", null));

        TextView btn = Ui.text(this, "✓  معاينة بملء الشاشة", Color.WHITE, 17, Gravity.CENTER);
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setBackground(Ui.greenBtn(this));
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(-1, (int) (52 * d));
        bLp.leftMargin = bLp.rightMargin = (int) (22 * d);
        bLp.topMargin = (int) (16 * d);
        btn.setLayoutParams(bLp);
        btn.setOnClickListener(v -> startActivity(new Intent(this, ChargingActivity.class)));
        col.addView(btn);

        col.addView(Ui.footer(this));
        setContentView(scroll);
    }

    private void askOverlayPermission() {
        try {
            startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            try { startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION)); }
            catch (Exception ignored) {}
        }
    }

    private View makeSwitch(String icon, String label, String desc, boolean initial,
                            CompoundButton.OnCheckedChangeListener listener) {
        LinearLayout row = baseRow(icon, label, desc);
        Switch sw = new Switch(this);
        sw.setChecked(initial);
        sw.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
        sw.setTrackTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{Ui.GREEN, 0x59788C96}));
        sw.setOnCheckedChangeListener(listener);
        row.addView(sw);
        row.setLayoutParams(rowLp());
        return row;
    }

    private View makeNavRow(String icon, String label, String desc, View.OnClickListener listener) {
        LinearLayout row = baseRow(icon, label, desc);
        if (listener != null) {
            TextView arrow = Ui.text(this, "‹", 0xFF7FA899, 20, Gravity.CENTER);
            row.addView(arrow);
            row.setOnClickListener(listener);
        }
        row.setLayoutParams(rowLp());
        return row;
    }

    private LinearLayout baseRow(String icon, String label, String desc) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (14 * d), (int) (12 * d), (int) (14 * d), (int) (12 * d));
        row.setBackground(Ui.glass(this, false));
        TextView ic = Ui.text(this, icon, Ui.GOLD2, 15, Gravity.CENTER);
        ic.setBackground(Ui.circle(0x24D8B25C));
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams((int) (34 * d), (int) (34 * d));
        icLp.rightMargin = (int) (12 * d);
        row.addView(ic, icLp);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(Ui.text(this, label, Ui.TXT, 14.5f, Gravity.RIGHT));
        texts.addView(Ui.text(this, desc, Ui.SUB, 11, Gravity.RIGHT));
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    private LinearLayout.LayoutParams rowLp() {
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, -2);
        rLp.leftMargin = rLp.rightMargin = (int) (18 * d);
        rLp.bottomMargin = (int) (10 * d);
        return rLp;
    }
}
