package com.zaidlh.chargescreen;

import android.app.Notification;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.service.notification.StatusBarNotification;
import android.provider.Settings;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Snapshot of the active status-bar notifications for the charging lock screen. */
public class NotifCenter {
    public static class Entry {
        public String app;
        public Drawable icon;
        public String title;
        public String text;
        public long time;
    }

    private static List<Entry> entries = new ArrayList<>();
    private static final List<Runnable> listeners = new ArrayList<>();

    public static synchronized List<Entry> entries() { return new ArrayList<>(entries); }

    public static synchronized void addListener(Runnable r) { if (!listeners.contains(r)) listeners.add(r); }
    public static synchronized void removeListener(Runnable r) { listeners.remove(r); }

    private static void fire() {
        List<Runnable> ls;
        synchronized (NotifCenter.class) { ls = new ArrayList<>(listeners); }
        for (Runnable r : ls) r.run();
    }

    public static boolean accessEnabled(Context c) {
        String flat = Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
        return flat != null && flat.contains(c.getPackageName());
    }

    static synchronized void refresh(android.service.notification.NotificationListenerService svc) {
        List<Entry> out = new ArrayList<>();
        try {
            // Mirror the system lock screen's redaction rules exactly:
            // 1. "Don't show notifications at all" on the lock screen -> no cards.
            android.content.ContentResolver cr = svc.getContentResolver();
            boolean showOnLock = Settings.Secure.getInt(cr, "lock_screen_show_notifications", 1) == 1;
            if (!showOnLock) {
                entries = out;
                fire();
                return;
            }
            // 2. "Hide sensitive content": notifications whose effective lock-screen
            //    visibility is PRIVATE get redacted; SECRET never show at all.
            boolean allowPrivate = Settings.Secure.getInt(cr, "lock_screen_allow_private_notifications", 1) == 1;
            android.app.KeyguardManager km = (android.app.KeyguardManager) svc.getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null && !km.isDeviceSecure()) allowPrivate = true; // no secure lock: system shows all
            android.service.notification.NotificationListenerService.Ranking ranking =
                    new android.service.notification.NotificationListenerService.Ranking();
            PackageManager pm = svc.getPackageManager();
            for (StatusBarNotification sbn : svc.getActiveNotifications()) {
                if (sbn.getPackageName().equals(svc.getPackageName())) continue;
                Notification n = sbn.getNotification();
                if (n == null) continue;
                if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) continue;
                // 3. Effective visibility: the user's per-app/per-channel lock-screen
                //    override wins over the posting app's flag.
                int vis = n.visibility;
                try {
                    if (svc.getCurrentRanking().getRanking(sbn.getKey(), ranking)) {
                        android.app.NotificationChannel ch = ranking.getChannel();
                        if (ch != null) {
                            int ov = ch.getLockscreenVisibility();
                            if (ov != Notification.VISIBILITY_NO_OVERRIDE) vis = ov;
                        }
                    }
                } catch (Exception ignored) {}
                if (vis == Notification.VISIBILITY_SECRET) continue; // never on lock screen
                String pkg = sbn.getPackageName();
                String app;
                Drawable icon;
                try {
                    app = String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)));
                    icon = pm.getApplicationIcon(pkg);
                } catch (Exception e) {
                    app = pkg;
                    icon = null;
                }
                Entry en = new Entry();
                en.app = app;
                en.icon = icon;
                en.time = sbn.getPostTime();
                boolean redact = vis == Notification.VISIBILITY_PRIVATE && !allowPrivate;
                if (redact) {
                    en.title = app;
                    en.text = "محتوى مخفي";
                } else {
                    CharSequence t = n.extras != null ? n.extras.getCharSequence(Notification.EXTRA_TITLE) : null;
                    CharSequence x = n.extras != null ? n.extras.getCharSequence(Notification.EXTRA_TEXT) : null;
                    en.title = TextUtils.isEmpty(t) ? app : String.valueOf(t);
                    en.text = TextUtils.isEmpty(x) ? "" : String.valueOf(x);
                }
                out.add(en);
            }
        } catch (Exception ignored) {}
        Collections.sort(out, new Comparator<Entry>() {
            @Override public int compare(Entry a, Entry b) { return Long.compare(b.time, a.time); }
        });
        entries = out;
        fire();
    }
}
