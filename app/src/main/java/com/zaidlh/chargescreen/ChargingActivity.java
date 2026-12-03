package com.zaidlh.chargescreen;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

/**
 * Charging screen: a transparent showWhenLocked activity. The wallpaper stays
 * visible behind it and the chosen ring is drawn exactly over the phone's
 * native lock-screen charging ring spot (center 50% of width, ~49% of height,
 * ring diameter ~42% of width) on an opaque black disc that covers the native
 * ring area. The window is not touchable so swipes fall through to the lock
 * screen below; finishes on unplug or unlock.
 */
public class ChargingActivity extends Activity {
    private ChargingRingView ring;

    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            boolean chg = status == BatteryManager.BATTERY_STATUS_CHARGING
                    || status == BatteryManager.BATTERY_STATUS_FULL;
            if (level >= 0 && ring != null) {
                ring.setPercent(Math.round(level * 100f / scale));
                ring.setCharging(chg);
            }
            if (!chg && !isFinishing()) finish();
        }
    };

    private final BroadcastReceiver unlockReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (!isFinishing()) finish();
        }
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        if (Prefs.keepOn(this)) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        // let touches fall through to the lock screen below
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.TRANSPARENT);

        // prefer the lock-screen wallpaper; the theme's windowShowWallpaper
        // (home wallpaper) is the fallback when there is no separate lock one
        try {
            android.app.WallpaperManager wpm = android.app.WallpaperManager.getInstance(this);
            android.graphics.drawable.Drawable lockWp = null;
            if (Build.VERSION.SDK_INT >= 24) {
                android.os.ParcelFileDescriptor pfd = null;
                try {
                    pfd = wpm.getWallpaperFile(android.app.WallpaperManager.FLAG_LOCK);
                    if (pfd != null) {
                        android.graphics.Bitmap bmp = android.graphics.BitmapFactory
                                .decodeFileDescriptor(pfd.getFileDescriptor());
                        if (bmp != null)
                            lockWp = new android.graphics.drawable.BitmapDrawable(getResources(), bmp);
                    }
                } catch (Exception ignored) {
                } finally {
                    try { if (pfd != null) pfd.close(); } catch (Exception ignored) {}
                }
            }
            if (lockWp != null) {
                android.widget.ImageView wpView = new android.widget.ImageView(this);
                wpView.setImageDrawable(lockWp);
                wpView.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                root.addView(wpView, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            }
        } catch (Exception ignored) {}

        ring = new ChargingRingView(this);
        ring.setStyle(Prefs.style(this));
        ring.setCompact(true);
        ring.setCharging(true);
        root.addView(ring, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(new LockOverlayView(this), new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);

        Intent bat = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (bat != null) batteryReceiver.onReceive(this, bat);
        registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        registerReceiver(unlockReceiver, new IntentFilter(Intent.ACTION_USER_PRESENT));
    }

    @Override protected void onResume() {
        super.onResume();
        if (ring != null) ring.setStyle(Prefs.style(this));
    }

    @Override protected void onDestroy() {
        try { unregisterReceiver(batteryReceiver); } catch (Exception ignored) {}
        try { unregisterReceiver(unlockReceiver); } catch (Exception ignored) {}
        super.onDestroy();
    }
}
