package com.zaidlh.chargescreen;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class Updater {
    public static final String UPDATE_URL =
            "https://raw.githubusercontent.com/zapks-cloud/charging-screen/main/update.json";

    public static class Info {
        public int versionCode;
        public String versionName = "";
        public String notes = "";
        public String apk = "";
    }

    public interface Callback {
        void onResult(Info info, Exception error);
    }

    public static void check(Callback cb) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(UPDATE_URL).openConnection();
                conn.setConnectTimeout(7000);
                conn.setReadTimeout(7000);
                conn.setUseCaches(false);
                conn.setRequestProperty("Cache-Control", "no-cache");
                InputStream in = conn.getInputStream();
                BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
                JSONObject o = new JSONObject(sb.toString());
                Info i = new Info();
                i.versionCode = o.optInt("versionCode", 0);
                i.versionName = o.optString("versionName", "");
                i.notes = o.optString("notes", "");
                i.apk = o.optString("apk", "");
                cb.onResult(i, null);
            } catch (Exception e) {
                cb.onResult(null, e);
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    public static boolean isNewer(Info i) {
        return i != null && i.versionCode > BuildConfig.VERSION_CODE && i.apk.startsWith("http");
    }
}
