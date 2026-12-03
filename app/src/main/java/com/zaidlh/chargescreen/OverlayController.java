package com.zaidlh.chargescreen;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.BatteryManager;
import android.os.Build;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

/**
 * Primary display method: a TYPE_APPLICATION_OVERLAY window placed exactly over
 * the phone's native lock-screen charging ring (centered horizontally, ring
 * center ~49% of screen height, ring diameter ~42% of screen width), with a
 * fully transparent background outside the ring so the clock, wallpaper and
 * notifications stay untouched. No activity, touches pass through, removed on
 * unplug. Drawing above the keyguard is OEM-dependent; the full-screen
 * showWhenLocked activity mode remains as the reliable fallback.
 */
public class OverlayController {
    private static View overlayView;
    private static BroadcastReceiver batteryRx;

    public static boolean canDraw(Context c) {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(c);
    }

    public static synchronized void show(Context ctx) {
        final Context c = ctx.getApplicationContext();
        if (overlayView != null || !canDraw(c)) return;
        WindowManager wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);

        int screenW, screenH;
        if (Build.VERSION.SDK_INT >= 30) {
            Rect b = wm.getCurrentWindowMetrics().getBounds();
            screenW = b.width();
            screenH = b.height();
        } else {
            DisplayMetrics dm = new DisplayMetrics();
            wm.getDefaultDisplay().getRealMetrics(dm);
            screenW = dm.widthPixels;
            screenH = dm.heightPixels;
        }
        // window is a square around the ring: ring diameter 42% of width + glow margin
        final int D = (int) (screenW * 0.56f);

        final ChargingRingView ring = new ChargingRingView(c);
        ring.setStyle(Prefs.style(c));
        ring.setCharging(true);
        ring.setCompact(true);
        int pct = ChargingService.batteryPercent(c);
        ring.setPercent(Math.max(pct, 0));

        int flags = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
        if (Prefs.keepOn(c)) flags |= WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                D, D, type, flags, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        lp.x = screenW / 2 - D / 2;                 // ring center at 50% of width
        lp.y = (int) (screenH * 0.49f) - D / 2;     // ring center at ~49% of height
        if (Build.VERSION.SDK_INT >= 28)
            lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        try {
            wm.addView(ring, lp);
        } catch (Exception e) {
            return;
        }
        overlayView = ring;

        batteryRx = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                boolean chg = status == BatteryManager.BATTERY_STATUS_CHARGING
                        || status == BatteryManager.BATTERY_STATUS_FULL;
                if (level >= 0) {
                    ring.setPercent(Math.round(level * 100f / scale));
                    ring.setCharging(chg);
                }
                if (!chg) hide(context);
            }
        };
        c.registerReceiver(batteryRx, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    public static synchronized void hide(Context ctx) {
        Context c = ctx.getApplicationContext();
        if (batteryRx != null) {
            try { c.unregisterReceiver(batteryRx); } catch (Exception ignored) {}
            batteryRx = null;
        }
        if (overlayView != null) {
            WindowManager wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
            try { wm.removeView(overlayView); } catch (Exception ignored) {}
            overlayView = null;
        }
    }

    public static synchronized void refreshStyle(Context ctx) {
        if (overlayView instanceof ChargingRingView)
            ((ChargingRingView) overlayView).setStyle(Prefs.style(ctx));
    }
}
