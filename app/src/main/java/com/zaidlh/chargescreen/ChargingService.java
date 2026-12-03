package com.zaidlh.chargescreen;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.os.IBinder;

public class ChargingService extends Service {
    private static final String CH_BG = "charge_bg";
    private static final String CH_SCREEN = "charge_screen";
    private static final int ID_BG = 1;
    private static final int ID_FSI = 2;

    private final BroadcastReceiver powerReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            String a = intent.getAction();
            if (Intent.ACTION_POWER_CONNECTED.equals(a)) {
                if (Prefs.overlayMode(context)) {
                    wakeScreen(context);
                    OverlayController.show(context);
                }
                if (Prefs.autoShow(context)) showChargingScreen(context);
                updateBgNotification(context);
            } else if (Intent.ACTION_POWER_DISCONNECTED.equals(a)) {
                OverlayController.hide(context);
                NotificationManager nm = (NotificationManager) context.getSystemService(NOTIFICATION_SERVICE);
                nm.cancel(ID_FSI);
                updateBgNotification(context);
            } else if (Intent.ACTION_SCREEN_ON.equals(a)) {
                if (isCharging(context) && Prefs.overlayMode(context)) OverlayController.show(context);
                if (isCharging(context) && Prefs.autoShow(context)) showChargingScreen(context);
            }
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel bg = new NotificationChannel(CH_BG, "خدمة شاشة الشحن", NotificationManager.IMPORTANCE_MIN);
            bg.setDescription("تبقي شاشة الشحن جاهزة عند توصيل الشاحن");
            nm.createNotificationChannel(bg);
            NotificationChannel scr = new NotificationChannel(CH_SCREEN, "شاشة الشحن", NotificationManager.IMPORTANCE_HIGH);
            scr.setDescription("تعرض شاشة الشحن المتحركة عند توصيل الشاحن");
            scr.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(scr);
        }
        startForeground(ID_BG, buildBgNotification(this));
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_POWER_CONNECTED);
        f.addAction(Intent.ACTION_POWER_DISCONNECTED);
        f.addAction(Intent.ACTION_SCREEN_ON);
        registerReceiver(powerReceiver, f);
    }

    static boolean isCharging(Context c) {
        Intent bat = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (bat == null) return false;
        int status = bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        return status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;
    }

    static int batteryPercent(Context c) {
        Intent bat = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (bat == null) return -1;
        int level = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        return level < 0 ? -1 : Math.round(level * 100f / scale);
    }

    private Notification buildBgNotification(Context c) {
        Intent open = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, CH_BG) : new Notification.Builder(c);
        int pct = batteryPercent(c);
        String text = isCharging(c)
                ? (pct >= 0 ? "يُشحن الآن · " + pct + "%" : "يُشحن الآن")
                : "جاهزة — تظهر عند توصيل الشاحن";
        Intent prev = new Intent(c, ChargingActivity.class);
        PendingIntent prevPi = PendingIntent.getActivity(c, 2, prev,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Action previewAction = new Notification.Action.Builder(
                null, "معاينة", prevPi).build();
        return b.setSmallIcon(R.drawable.ic_stat_bolt)
                .setContentTitle("شاشة الشحن تعمل")
                .setContentText(text)
                .setContentIntent(pi)
                .addAction(previewAction)
                .setOngoing(true)
                .build();
    }

    private void updateBgNotification(Context c) {
        NotificationManager nm = (NotificationManager) c.getSystemService(NOTIFICATION_SERVICE);
        nm.notify(ID_BG, buildBgNotification(c));
    }

    private void showChargingScreen(Context c) {
        Intent full = new Intent(c, ChargingActivity.class);
        full.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 1, full,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, CH_SCREEN) : new Notification.Builder(c);
        Notification n = b.setSmallIcon(R.drawable.ic_stat_bolt)
                .setContentTitle("يُشحن الآن")
                .setContentText("المس لعرض شاشة الشحن")
                .setContentIntent(pi)
                .setFullScreenIntent(pi, true)
                .setAutoCancel(true)
                .setCategory(Notification.CATEGORY_ALARM)
                .build();
        NotificationManager nm = (NotificationManager) c.getSystemService(NOTIFICATION_SERVICE);
        nm.notify(ID_FSI, n);
    }

    @SuppressWarnings("deprecation")
    private void wakeScreen(Context context) {
        if (!Prefs.showOnLock(context)) return;
        try {
            android.os.PowerManager pm = (android.os.PowerManager) context.getSystemService(POWER_SERVICE);
            android.os.PowerManager.WakeLock wl = pm.newWakeLock(
                    android.os.PowerManager.SCREEN_BRIGHT_WAKE_LOCK
                            | android.os.PowerManager.ACQUIRE_CAUSES_WAKEUP
                            | android.os.PowerManager.ON_AFTER_RELEASE, "chargescreen:wake");
            wl.acquire(3000);
            wl.release();
        } catch (Exception ignored) {}
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        updateBgNotification(this);
        return START_STICKY;
    }
}
