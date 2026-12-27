package com.nomoney.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 原生端数据加载与在线增量更新：离线优先、多镜像、SHA-256 校验、失败自动回退内置数据。 */
public final class Updates {
    private Updates() {}

    /** 更新清单镜像（相对路径的数据包会跟随命中的镜像）。 */
    public static final String[] MIRRORS = {
            "https://badhope.github.io/no-money/android/latest.json",
            "https://gitee.com/badhope/no-money/raw/main/site/android/latest.json",
            "https://raw.githubusercontent.com/badhope/no-money/main/site/android/latest.json",
    };
    private static final String PREFS = "nomoney_native";
    private static final String UPDATE_PATH = "update/app-data.json";
    public static final int UP_TO_DATE = 0;
    public static final int UPDATED = 1;
    public static final int FAILED = 2;

    public static class Result {
        public int status = FAILED;
        public String message = "";
        public String version = "";
        public String source = "";
        public String notes = "";
        public AppData data;
    }

    public static AppData loadData(Context ctx) {
        AppData bundled = null;
        try (InputStream in = ctx.getAssets().open("data/app-data.json")) {
            bundled = AppData.load(in);
        } catch (Exception e) {
            throw new RuntimeException("内置数据包读取失败：" + e.getMessage());
        }
        File f = new File(ctx.getFilesDir(), UPDATE_PATH);
        if (f.exists() && f.length() > 1000) {
            try (InputStream in = new java.io.FileInputStream(f)) {
                AppData d = AppData.load(in);
                boolean valid = d.statCatalog > 0 && d.guides.size() >= 5 && !d.cities.isEmpty()
                        && d.dataVersion != null && !d.dataVersion.isEmpty();
                if (valid && bundled != null && isNewer(d.dataVersion, bundled.dataVersion)) return d;
                if (valid && bundled != null && d.dataVersion.equals(bundled.dataVersion)) return d;
                // 旧于内置版本或损坏：删掉本机更新包，避免旧数据盖住新 APK 的内置数据
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            } catch (Exception ignored) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
        if (bundled == null) throw new RuntimeException("内置数据包读取失败");
        return bundled;
    }

    public static boolean isNetworkAvailable(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        try {
            Network n = cm.getActiveNetwork();
            if (n == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(n);
            return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Exception e) {
            return false;
        }
    }

    public static String sha256(byte[] bytes) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] dig = md.digest(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : dig) sb.append(String.format("%02x", b & 0xff));
        return sb.toString();
    }

    /** 日期型版本号比较：2026.12.27.1 > 2026.12.27。非数字段忽略。 */
    public static boolean isNewer(String remote, String local) {
        if (TextUtils.isEmpty(remote)) return false;
        if (TextUtils.isEmpty(local)) return true;
        String[] a = remote.split("\\.");
        String[] b = local.split("\\.");
        int n = Math.max(a.length, b.length);
        for (int i = 0; i < n; i++) {
            int x = i < a.length ? parseIntSafe(a[i]) : 0;
            int y = i < b.length ? parseIntSafe(b[i]) : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    private static int parseIntSafe(String s) {
        try { return Integer.parseInt(s.replaceAll("[^0-9]", "")); } catch (Exception e) { return 0; }
    }

    public static Result checkAndDownload(Context ctx, AppData current) {
        Result fail = new Result();
        fail.status = FAILED;
        if (!isNetworkAvailable(ctx)) {
            fail.message = "当前没有网络，继续使用已内置 / 已下载的数据";
            saveCheckInfo(ctx, "failed", fail.message, "");
            return fail;
        }
        StringBuilder errors = new StringBuilder();
        for (String mirror : MIRRORS) {
            try {
                JSONObject m = Net.getJson(mirror, 6500, 8000, 256 * 1024);
                String remoteVersion = m.optString("dataVersion", m.optString("version", ""));
                if (TextUtils.isEmpty(remoteVersion)) throw new Exception("清单缺少 dataVersion");
                List<String> notesList = new ArrayList<>();
                JSONArray na = m.optJSONArray("notes");
                if (na != null) for (int i = 0; i < na.length(); i++) notesList.add(na.optString(i));
                String notes = TextUtils.join("\n", notesList);
                if (!isNewer(remoteVersion, current.dataVersion)) {
                    Result ok = new Result();
                    ok.status = UP_TO_DATE;
                    ok.version = current.dataVersion;
                    ok.source = mirror;
                    ok.notes = notes;
                    ok.data = current;
                    ok.message = "已是最新数据（" + current.dataVersion + "）";
                    saveCheckInfo(ctx, "ok", ok.message, mirror);
                    return ok;
                }
                String dataUrl = Net.resolve(mirror, m.optString("dataUrl", "app-data.json"));
                byte[] bytes = Net.getBytes(dataUrl, 9000, 18000, 4 * 1024 * 1024);
                String expected = m.optString("sha256", "");
                String actual = sha256(bytes);
                if (TextUtils.isEmpty(expected) || !expected.equalsIgnoreCase(actual)) {
                    throw new Exception("数据包 SHA-256 校验失败");
                }
                AppData next = AppData.load(new ByteArrayInputStream(bytes));
                if (!remoteVersion.equals(next.dataVersion) || next.statCatalog <= 0 || next.guides.size() < 5 || next.cities.isEmpty()) {
                    throw new Exception("数据包内容不完整");
                }
                File dir = new File(ctx.getFilesDir(), "update");
                if (!dir.exists() && !dir.mkdirs()) throw new Exception("无法写入更新目录");
                File tmp = new File(dir, "app-data.json.tmp");
                File dest = new File(dir, "app-data.json");
                FileOutputStream fos = new FileOutputStream(tmp);
                fos.write(bytes);
                fos.getFD().sync();
                fos.close();
                if (dest.exists()) //noinspection ResultOfMethodCallIgnored
                    dest.delete();
                if (!tmp.renameTo(dest)) throw new Exception("更新文件落盘失败");
                saveCheckInfo(ctx, "updated", "已更新到 " + remoteVersion, mirror);
                SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                sp.edit().putString("update_notes", notes).putString("update_available_version", remoteVersion).apply();
                Result ok = new Result();
                ok.status = UPDATED;
                ok.version = remoteVersion;
                ok.source = mirror;
                ok.notes = notes;
                ok.data = next;
                ok.message = "数据已更新到 " + remoteVersion;
                return ok;
            } catch (Exception e) {
                String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                if (errors.length() > 0) errors.append("；");
                errors.append(shortHost(mirror)).append(": ").append(msg);
            }
        }
        fail.message = "检查更新失败（已保留当前数据）：" + errors;
        saveCheckInfo(ctx, "failed", fail.message, "");
        return fail;
    }

    private static String shortHost(String url) {
        try { return new java.net.URL(url).getHost(); } catch (Exception e) { return url; }
    }

    private static void saveCheckInfo(Context ctx, String status, String message, String source) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit()
                .putLong("update_checked_at", System.currentTimeMillis())
                .putString("update_status", status)
                .putString("update_message", message)
                .putString("update_source", source)
                .apply();
    }

    public static long lastCheckedAt(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong("update_checked_at", 0L);
    }

    public static String lastMessage(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("update_message", "");
    }

    public static String lastSource(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("update_source", "");
    }

    public static String lastNotes(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("update_notes", "");
    }

    public static boolean autoUpdateEnabled(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("auto_update", true);
    }

    public static void setAutoUpdate(Context ctx, boolean enabled) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("auto_update", enabled).apply();
        if (enabled) UpdateJobService.schedule(ctx); else UpdateJobService.cancel(ctx);
    }

    public interface Callback {
        void onResult(Result r);
    }

    /** 后台线程检查更新，回调在主线程；供首页/工具页/启动时调用。 */
    public static void checkAsync(Activity act, Callback cb) {
        final Context app = act.getApplicationContext();
        new Thread(() -> {
            AppData cur = loadData(app);
            final Result r = checkAndDownload(app, cur);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (act.isFinishing()) return;
                if (cb != null) cb.onResult(r);
            });
        }, "nomoney-update").start();
    }

    /** 启动时静默检查：距上次超过 6 小时且开启自动更新才发请求；有更新只提示一次 Toast。 */
    public static void autoCheckOnLaunch(MainActivity act) {
        if (!autoUpdateEnabled(act)) return;
        long last = lastCheckedAt(act);
        if (System.currentTimeMillis() - last < 6L * 3600L * 1000L) return;
        checkAsync(act, r -> {
            if (r.status == UPDATED) {
                act.applyUpdatedData(r.data);
                Toast.makeText(act, "政策数据已更新到 " + r.version, Toast.LENGTH_LONG).show();
            }
        });
    }
}
