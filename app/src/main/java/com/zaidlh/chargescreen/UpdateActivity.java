package com.zaidlh.chargescreen;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class UpdateActivity extends Activity {
    private TextView latestValue, status, notes;
    private TextView actionBtn;
    private ProgressBar progress;
    private Updater.Info info;
    private File apkFile;
    private float d;
    private boolean downloading = false;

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

        TextView title = tv("التحديث", Color.WHITE, 26);
        col.addView(title);
        TextView sub = tv("تحديث التطبيق من داخل التطبيق مباشرة", 0xFFA8CBBE, 14);
        LinearLayout.LayoutParams subLp = lp();
        subLp.bottomMargin = (int) (16 * d);
        col.addView(sub, subLp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(pad, (int) (14 * d), pad, (int) (14 * d));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0xB8102A25);
        cardBg.setCornerRadius(18 * d);
        card.setBackground(cardBg);
        col.addView(card, lp());

        card.addView(infoRow("الإصدار الحالي", BuildConfig.VERSION_NAME));
        latestValue = tv("…", 0xFFEAF6F0, 15);
        latestValue.setGravity(Gravity.LEFT);
        LinearLayout latestRow = infoRow("أحدث إصدار", null);
        latestRow.addView(latestValue);
        card.addView(latestRow);

        status = tv("جارِ التحقق من التحديثات…", 0xFFA8CBBE, 14);
        LinearLayout.LayoutParams sLp = lp();
        sLp.topMargin = (int) (14 * d);
        col.addView(status, sLp);

        notes = tv("", 0xFFEAF6F0, 14);
        notes.setVisibility(View.GONE);
        LinearLayout.LayoutParams nLp = lp();
        nLp.topMargin = (int) (8 * d);
        col.addView(notes, nLp);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setVisibility(View.GONE);
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        pLp.topMargin = (int) (12 * d);
        col.addView(progress, pLp);

        actionBtn = new TextView(this);
        actionBtn.setTextColor(Color.WHITE);
        actionBtn.setTextSize(16);
        actionBtn.setGravity(Gravity.CENTER);
        actionBtn.setVisibility(View.GONE);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(0xFF2ECC71);
        btnBg.setCornerRadius(14 * d);
        actionBtn.setBackground(btnBg);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (52 * d));
        bLp.topMargin = (int) (18 * d);
        col.addView(actionBtn, bLp);

        setContentView(scroll);
        check();
    }

    private LinearLayout infoRow(String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rLp.bottomMargin = (int) (8 * d);
        row.setLayoutParams(rLp);
        TextView l = tv(label, 0xFFA8CBBE, 14);
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(l, lLp);
        if (value != null) {
            TextView v = tv(value, 0xFFEAF6F0, 15);
            v.setGravity(Gravity.LEFT);
            row.addView(v);
        }
        return row;
    }

    private TextView tv(String text, int color, float sp) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(color);
        t.setTextSize(sp);
        t.setGravity(Gravity.RIGHT);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        t.setLayoutParams(lp);
        return t;
    }

    private LinearLayout.LayoutParams lp() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private void check() {
        Updater.check((i, err) -> runOnUiThread(() -> {
            if (err != null) {
                latestValue.setText("—");
                status.setText("تعذّر التحقق — تحقق من الاتصال بالإنترنت");
                actionBtn.setText("إعادة المحاولة");
                actionBtn.setVisibility(View.VISIBLE);
                actionBtn.setOnClickListener(v -> {
                    status.setText("جارِ التحقق من التحديثات…");
                    actionBtn.setVisibility(View.GONE);
                    check();
                });
                return;
            }
            info = i;
            latestValue.setText(i.versionName);
            if (Updater.isNewer(i)) {
                status.setText("يتوفر إصدار جديد!");
                status.setTextColor(0xFF2ECC71);
                if (!i.notes.isEmpty()) {
                    notes.setText(i.notes);
                    notes.setVisibility(View.VISIBLE);
                }
                actionBtn.setText("تحميل التحديث");
                actionBtn.setVisibility(View.VISIBLE);
                actionBtn.setOnClickListener(v -> startDownload());
            } else {
                status.setText("أنت على أحدث إصدار ✓");
                status.setTextColor(0xFF2ECC71);
            }
        }));
    }

    private void startDownload() {
        if (downloading) return;
        downloading = true;
        actionBtn.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);
        status.setText("جارِ التحميل…");
        status.setTextColor(0xFFA8CBBE);
        apkFile = new File(getFilesDir(), "update.apk");
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(info.apk).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);
                conn.setInstanceFollowRedirects(true);
                int total = conn.getContentLength();
                InputStream in = conn.getInputStream();
                FileOutputStream out = new FileOutputStream(apkFile);
                byte[] buf = new byte[8192];
                int read, done = 0;
                while ((read = in.read(buf)) != -1) {
                    out.write(buf, 0, read);
                    done += read;
                    if (total > 0) {
                        int pct = (int) (done * 100L / total);
                        runOnUiThread(() -> progress.setProgress(pct));
                    }
                }
                out.close();
                in.close();
                runOnUiThread(this::readyToInstall);
            } catch (Exception e) {
                runOnUiThread(() -> {
                    downloading = false;
                    progress.setVisibility(View.GONE);
                    status.setText("فشل التحميل — حاول مرة أخرى");
                    actionBtn.setText("إعادة المحاولة");
                    actionBtn.setVisibility(View.VISIBLE);
                    actionBtn.setOnClickListener(v -> startDownload());
                });
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private void readyToInstall() {
        downloading = false;
        progress.setVisibility(View.GONE);
        status.setText("اكتمل التحميل ✓");
        status.setTextColor(0xFF2ECC71);
        actionBtn.setText("تثبيت");
        actionBtn.setVisibility(View.VISIBLE);
        actionBtn.setOnClickListener(v -> install());
    }

    private void install() {
        if (Build.VERSION.SDK_INT >= 26
                && !getPackageManager().canRequestPackageInstalls()) {
            startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName())));
            status.setText("فعّل السماح بالتثبيت ثم اضغط تثبيت");
            return;
        }
        Uri uri = FileProvider.getUriForFile(this,
                "com.zaidlh.chargescreen.fileprovider", apkFile);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }
}
