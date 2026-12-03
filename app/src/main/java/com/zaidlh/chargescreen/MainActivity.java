package com.zaidlh.chargescreen;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String[] NAMES = {
            "أورورا", "تيفون", "موجة", "نبض", "زجاجة", "مذنب", "برق", "مقاطع", "عداد", "كرة",
            "مدار", "نقاط", "مربع", "تعبئة", "سداسي", "حلزون", "تدرج", "مائل", "هاتف"
    };
    private static final String[] DESCS = {
            "خلفية مميزة مع الألوان المتدرجة تمنحك تجربة شحن فريدة",
            "مؤثرات متحركة بتأثيرات نيون تجعل شحن هاتفك أكثر روعة",
            "سريان طاقة خضراء مع لمسات هادئة مناسبة لجميع الأذواق",
            "شاشة متفاعلة بتأثير نبضات ديناميكية",
            "زجاجة زجاجية يملؤها سائل متوهج مع فقاعات صاعدة",
            "حلقة مضيئة يطاردها مذنب سريع بذيل متوهج",
            "حلقة من شرارات البرق الكهربائية المتموجة",
            "بطارية بمقاطع مضيئة تمتلئ تدريجياً",
            "عداد دقيق بعلامات مضيئة يشير إلى مستوى الشحن",
            "كرة زجاجية يتموج داخلها سائل الطاقة",
            "بطارية تدور حولها حلقات طاقة بيضاوية",
            "حلقة من النقاط المتلألئة بتدرج لوني ساحر",
            "بطارية مربعة يملؤها سائل متموج",
            "بطارية كلاسيكية تمتلئ بلون أخضر متدرج",
            "إطار سداسي بأعمدة ضوئية متوهجة",
            "بطارية تحيط بها حلقات حلزونية زرقاء",
            "حلقة بتدرج أزرق وبنفسجي مع موجة سفلية",
            "بطارية ثلاثية الأبعاد مائلة بحلقات دوارة",
            "هاتف يمتلئ بموجة طاقة من الأسفل"
    };
    private final LinearLayout[] cards = new LinearLayout[ChargingRingView.STYLE_COUNT];
    private final TextView[] checks = new TextView[ChargingRingView.STYLE_COUNT];
    private float d;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        d = getResources().getDisplayMetrics().density;
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Ui.BG_BOT);
        w.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        startService(new Intent(this, ChargingService.class));
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(Ui.bg());
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(col);

        col.addView(Ui.header(this, "شاشة الشحن", "اختر نمط خلفية الشحن المتحركة", "⚙",
                v -> startActivity(new Intent(this, SettingsActivity.class)), 190));
        col.addView(Ui.divider(this));

        int pad = (int) (18 * d);
        for (int i = 0; i < ChargingRingView.STYLE_COUNT; i++) {
            final int idx = i;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding((int) (12 * d), (int) (12 * d), (int) (12 * d), (int) (12 * d));
            cards[i] = card;

            TextView check = new TextView(this);
            check.setText("✓");
            check.setTextColor(Color.WHITE);
            check.setTextSize(14);
            check.setGravity(Gravity.CENTER);
            checks[i] = check;
            LinearLayout.LayoutParams chkLp = new LinearLayout.LayoutParams((int) (26 * d), (int) (26 * d));
            chkLp.rightMargin = (int) (10 * d);
            card.addView(check, chkLp);

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams textsLp = new LinearLayout.LayoutParams(0, -2, 1f);
            TextView name = Ui.text(this, NAMES[i], Color.WHITE, 17, Gravity.RIGHT);
            name.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView desc = Ui.text(this, DESCS[i], Ui.SUB, 11.5f, Gravity.RIGHT);
            texts.addView(name);
            texts.addView(desc);
            card.addView(texts, textsLp);

            ChargingRingView preview = new ChargingRingView(this);
            preview.setStyle(i);
            preview.setPercent(88);
            preview.setCharging(true);
            int ps = (int) (74 * d);
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(ps, ps);
            pLp.leftMargin = (int) (12 * d);
            card.addView(preview, pLp);

            card.setOnClickListener(v -> {
                Prefs.setStyle(this, idx);
                refreshCards();
            });
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-1, -2);
            cLp.leftMargin = cLp.rightMargin = pad;
            cLp.bottomMargin = (int) (12 * d);
            col.addView(card, cLp);
        }
        refreshCards();

        col.addView(Ui.divider(this));
        col.addView(makeNavRow("⚙", "الإعدادات", "التحكم في سلوك الشاشة أثناء الشحن",
                v -> startActivity(new Intent(this, SettingsActivity.class))));
        col.addView(makePreviewBtn());
        col.addView(Ui.footer(this));

        setContentView(scroll);
        autoCheckUpdate();
    }

    private void autoCheckUpdate() {
        Updater.check((info, err) -> runOnUiThread(() -> {
            if (err != null || !Updater.isNewer(info) || isFinishing()) return;
            showUpdateDialog(info);
        }));
    }

    private void showUpdateDialog(Updater.Info info) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * d);
        box.setPadding(pad, pad, pad, pad);
        box.setBackground(Ui.glass(this, false));

        TextView title = Ui.text(this, "تحديث جديد متاح", Ui.GOLD, 19, Gravity.RIGHT);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        box.addView(title);

        String txt = "الإصدار " + info.versionName + " جاهز للتحميل";
        if (info.notes != null && !info.notes.isEmpty()) txt += "\n" + info.notes;
        TextView body = Ui.text(this, txt, Ui.SUB, 14, Gravity.RIGHT);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(-1, -2);
        bLp.topMargin = (int) (8 * d);
        box.addView(body, bLp);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, -2);
        rLp.topMargin = (int) (16 * d);
        row.setLayoutParams(rLp);

        TextView later = Ui.text(this, "لاحقاً", Ui.SUB, 15, Gravity.CENTER);
        row.addView(later, new LinearLayout.LayoutParams(0, (int) (46 * d), 1f));

        TextView update = Ui.text(this, "تحديث", Color.WHITE, 15, Gravity.CENTER);
        update.setBackground(Ui.greenBtn(this));
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(0, (int) (46 * d), 1f);
        uLp.leftMargin = (int) (10 * d);
        row.addView(update, uLp);
        box.addView(row);

        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this).setView(box).create();
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        later.setOnClickListener(v -> dialog.dismiss());
        update.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, UpdateActivity.class));
        });
        dialog.show();
    }

    private View makeNavRow(String icon, String label, String desc, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (14 * d), (int) (12 * d), (int) (14 * d), (int) (12 * d));
        row.setBackground(Ui.glass(this, false));

        TextView ic = Ui.text(this, icon, Ui.GOLD2, 16, Gravity.CENTER);
        ic.setBackground(Ui.circle(0x24D8B25C));
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams((int) (34 * d), (int) (34 * d));
        icLp.rightMargin = (int) (12 * d);
        row.addView(ic, icLp);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = Ui.text(this, label, Ui.TXT, 14.5f, Gravity.RIGHT);
        TextView ds = Ui.text(this, desc, Ui.SUB, 11, Gravity.RIGHT);
        texts.addView(t);
        texts.addView(ds);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView arrow = Ui.text(this, "‹", 0xFF7FA899, 20, Gravity.CENTER);
        row.addView(arrow);
        row.setOnClickListener(listener);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, -2);
        rLp.leftMargin = rLp.rightMargin = (int) (18 * d);
        rLp.bottomMargin = (int) (10 * d);
        row.setLayoutParams(rLp);
        return row;
    }

    private View makePreviewBtn() {
        TextView btn = Ui.text(this, "✓  معاينة بملء الشاشة", Color.WHITE, 17, Gravity.CENTER);
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setBackground(Ui.greenBtn(this));
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(-1, (int) (52 * d));
        bLp.leftMargin = bLp.rightMargin = (int) (22 * d);
        bLp.topMargin = (int) (14 * d);
        btn.setLayoutParams(bLp);
        btn.setOnClickListener(v -> startActivity(new Intent(this, ChargingActivity.class)));
        return btn;
    }

    private void refreshCards() {
        int selected = Prefs.style(this);
        for (int i = 0; i < ChargingRingView.STYLE_COUNT; i++) {
            cards[i].setBackground(Ui.glass(this, i == selected));
            GradientDrawable ck = Ui.circle(i == selected ? Ui.GREEN : 0x00000000);
            if (i != selected) ck.setStroke((int) (2 * d), 0x66A0C8B4);
            checks[i].setBackground(ck);
            checks[i].setTextColor(i == selected ? Color.WHITE : Color.TRANSPARENT);
        }
    }
}
