package com.zaidlh.chargescreen;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class SplashActivity extends Activity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Ui.BG_BOT);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        float d = getResources().getDisplayMetrics().density;
        FrameLayout root = new FrameLayout(this);
        root.setBackground(Ui.bg());

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);

        TextView crescent = Ui.text(this, "☾", Ui.GOLD, 44, Gravity.CENTER);
        center.addView(crescent);

        TextView logo = Ui.text(this, "⚡", Color.WHITE, 52, Gravity.CENTER);
        GradientDrawable lg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Ui.GREEN_D, Ui.GREEN});
        lg.setCornerRadius(30 * d);
        logo.setBackground(lg);
        LinearLayout.LayoutParams lgLp = new LinearLayout.LayoutParams((int) (110 * d), (int) (110 * d));
        lgLp.topMargin = (int) (16 * d);
        center.addView(logo, lgLp);

        TextView name = Ui.text(this, "شاشة الشحن", Color.WHITE, 32, Gravity.CENTER);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(-2, -2);
        nLp.topMargin = (int) (20 * d);
        center.addView(name, nLp);

        center.addView(Ui.text(this, "خلفيات شحن متحركة بتصميم رائع", Ui.SUB, 13, Gravity.CENTER));
        center.addView(Ui.divider(this));

        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        root.addView(center, cLp);

        TextView credit = Ui.text(this, "۩ ZA ID LH ۩", Ui.GOLD2, 13, Gravity.CENTER);
        FrameLayout.LayoutParams crLp = new FrameLayout.LayoutParams(-2, -2,
                Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        crLp.bottomMargin = (int) (34 * d);
        root.addView(credit, crLp);

        setContentView(root);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(this, Prefs.permsDone(this) ? MainActivity.class : PermissionsActivity.class));
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 1600);
    }
}
