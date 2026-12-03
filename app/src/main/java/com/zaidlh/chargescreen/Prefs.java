package com.zaidlh.chargescreen;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String FILE = "charge_prefs";
    public static final String K_STYLE = "style";
    public static final String K_AUTO = "auto_show";
    public static final String K_KEEP_ON = "keep_screen_on";
    public static final String K_LOCKED = "show_on_lock";
    public static final String K_OVERLAY = "overlay_mode";
    public static final String K_PERMS = "perms_done";

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
    public static int style(Context c) { return sp(c).getInt(K_STYLE, ChargingRingView.STYLE_AURORA); }
    public static void setStyle(Context c, int v) { sp(c).edit().putInt(K_STYLE, v).apply(); }
    public static boolean autoShow(Context c) { return sp(c).getBoolean(K_AUTO, false); }
    public static void setAutoShow(Context c, boolean v) { sp(c).edit().putBoolean(K_AUTO, v).apply(); }
    public static boolean keepOn(Context c) { return sp(c).getBoolean(K_KEEP_ON, true); }
    public static void setKeepOn(Context c, boolean v) { sp(c).edit().putBoolean(K_KEEP_ON, v).apply(); }
    public static boolean showOnLock(Context c) { return sp(c).getBoolean(K_LOCKED, true); }
    public static void setShowOnLock(Context c, boolean v) { sp(c).edit().putBoolean(K_LOCKED, v).apply(); }
    public static boolean overlayMode(Context c) { return sp(c).getBoolean(K_OVERLAY, true); }
    public static void setOverlayMode(Context c, boolean v) { sp(c).edit().putBoolean(K_OVERLAY, v).apply(); }
    public static boolean permsDone(Context c) { return sp(c).getBoolean(K_PERMS, false); }
    public static void setPermsDone(Context c, boolean v) { sp(c).edit().putBoolean(K_PERMS, v).apply(); }
}
