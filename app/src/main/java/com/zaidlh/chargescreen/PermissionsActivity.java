package com.zaidlh.chargescreen;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class PermissionsActivity extends Activity {
    private float d;
    private TextView notifStatus, overlayStatus, batteryStatus;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        d = getResources().getDisplayMetrics().density;
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(0xFF0B0C12);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(Ui.bg());
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * d);
        col.setPadding(pad, (int) (44 * d), pad, pad);
        scroll.addView(col);

        col.addView(tv("الأذونات", Color.WHITE, 26));
        TextView sub = tv("نحتاج هذه الأذونات ليحل الأنيميشن محل أنيميشن النظام ويبقى يعمل", 0xFFA8CBBE, 14);
        LinearLayout.LayoutParams subLp = lp();
        subLp.bottomMargin = (int) (16 * d);
        col.addView(sub, subLp);

        notifStatus = statusView();
        col.addView(permRow("الإشعارات",
                "ضروري لعرض شاشة الشحن فوق شاشة القفل عند توصيل الشاحن",
                notifStatus, v -> askNotifications()));

        overlayStatus = statusView();
        col.addView(permRow("العرض فوق التطبيقات",
                "ضروري حتى يظهر الأنيميشن فوق أنيميشن الشحن الخاص بالهاتف",
                overlayStatus, v -> askOverlay()));

        batteryStatus = statusView();
        col.addView(permRow("تجاوز توفير البطارية",
                "مستحسن حتى لا يوقف النظام خدمة شاشة الشحن في الخلفية",
                batteryStatus, v -> askBattery()));

        TextView cont = new TextView(this);
        cont.setText("متابعة");
        cont.setTextColor(Color.WHITE);
        cont.setTextSize(16);
        cont.setGravity(Gravity.CENTER);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(0xFF2ECC71);
        btnBg.setCornerRadius(14 * d);
        cont.setBackground(btnBg);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (52 * d));
        bLp.topMargin = (int) (18 * d);
        col.addView(cont, bLp);
        cont.setOnClickListener(v -> {
            Prefs.setPermsDone(this, true);
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        setContentView(scroll);
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        boolean notif = Build.VERSION.SDK_INT < 33
                || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        setStatus(notifStatus, notif);
        setStatus(overlayStatus, OverlayController.canDraw(this));
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        setStatus(batteryStatus, pm.isIgnoringBatteryOptimizations(getPackageName()));
    }

    private void askNotifications() {
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 9);
        }
    }

    private void askOverlay() {
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)); }
            catch (Exception ignored) {}
        }
    }

    private void askBattery() {
        try {
            startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        } catch (Exception ignored) {}
    }

    private TextView statusView() {
        TextView t = new TextView(this);
        t.setTextSize(13);
        t.setGravity(Gravity.CENTER);
        int p = (int) (10 * d);
        t.setPadding(p, (int) (6 * d), p, (int) (6 * d));
        return t;
    }

    private void setStatus(TextView t, boolean granted) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(10 * d);
        if (granted) {
            t.setText("مفعّل ✓");
            t.setTextColor(0xFF2ECC71);
            bg.setColor(0x332ECC71);
        } else {
            t.setText("تفعيل");
            t.setTextColor(Color.WHITE);
            bg.setColor(0xFF2ECC71);
        }
        t.setBackground(bg);
    }

    private View permRow(String title, String desc, TextView status, View.OnClickListener action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (14 * d);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xB8102A25);
        bg.setCornerRadius(18 * d);
        card.setBackground(bg);
        LinearLayout.LayoutParams cLp = lp();
        cLp.bottomMargin = (int) (12 * d);
        card.setLayoutParams(cLp);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = tv(title, Color.WHITE, 16);
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        top.addView(t, tLp);
        status.setOnClickListener(action);
        top.addView(status);
        card.addView(top);

        TextView ds = tv(desc, 0xFFA8CBBE, 13);
        LinearLayout.LayoutParams dLp = lp();
        dLp.topMargin = (int) (6 * d);
        card.addView(ds, dLp);
        return card;
    }

    private TextView tv(String text, int color, float sp) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(color);
        t.setTextSize(sp);
        t.setGravity(Gravity.RIGHT);
        t.setLayoutParams(lp());
        return t;
    }

    private LinearLayout.LayoutParams lp() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }
}
