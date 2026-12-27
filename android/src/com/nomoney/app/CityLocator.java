package com.nomoney.app;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONObject;

import java.nio.charset.Charset;

/** 用网络 IP 粗定位到城市（不申请定位权限、不记轨迹），失败就让用户手选。 */
public final class CityLocator {
    private CityLocator() {}
    public interface Callback { void onCity(String cityId, String cityLabel, String raw); }
    private static final String URL = "https://whois.pconline.com.cn/ipJson.jsp?json=true";

    public static void detect(Activity act, Callback cb) {
        final AppData data = ((MainActivity) act).data;
        new Thread(() -> {
            String cityId = "";
            String label = "";
            String raw = "";
            try {
                String text = Net.getText(URL, Charset.forName("GBK"), 6000, 6000, 64 * 1024);
                int a = text.indexOf('{'), b = text.lastIndexOf('}');
                if (a >= 0 && b > a) text = text.substring(a, b + 1);
                JSONObject o = new JSONObject(text);
                raw = o.optString("city", "");
                String norm = normalize(raw);
                for (AppData.City c : data.cities) {
                    if (c.label.equals(raw) || c.label.equals(norm) || norm.startsWith(c.label) || raw.startsWith(c.label)) {
                        cityId = c.city; label = c.label; break;
                    }
                }
            } catch (Exception e) {
                raw = e.getMessage() == null ? "网络不可用" : e.getMessage();
            }
            final String fCity = cityId, fLabel = label, fRaw = raw;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (act.isFinishing()) return;
                if (cb != null) cb.onCity(fCity, fLabel, fRaw);
            });
        }, "nomoney-city").start();
    }

    private static String normalize(String s) {
        if (s == null) return "";
        s = s.trim();
        String[] suffixes = {"特别行政区", "自治州", "地区", "市", "盟"};
        for (String suf : suffixes) if (s.endsWith(suf) && s.length() > suf.length()) return s.substring(0, s.length() - suf.length());
        return s;
    }
}
