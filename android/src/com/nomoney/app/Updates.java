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
    /** 与 AndroidManifest.xml 的 versionCode 保持一致；用于提示 App 新版本。 */
    public static final int APP_VERSION_CODE = 4200;
    public static final String APP_VERSION_NAME = "0.4.2";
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
        public int appVersionCode = 0;
        public String appVersionName = "", appDownloadUrl = "";
        public boolean appNewer = false;
        /** 是否启用了「只提醒我在意的城市与身份」；relevant 表示本次数据变化是否命中关注范围。 */
        public boolean scoped = false, relevant = true;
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
                int appCode = m.optInt("appVersionCode", 0);
                String appName = m.optString("appVersionName", "");
                String appUrl = m.optString("appDownloadUrl", "https://github.com/badhope/no-money/releases/latest");
                boolean appNewer = appCode > APP_VERSION_CODE;
                saveAppInfo(ctx, appCode, appName, appUrl, appNewer);
                boolean scoped = scopedNotifyEnabled(ctx);
                boolean relevant = scopeMatches(m, ctx);
                if (!isNewer(remoteVersion, current.dataVersion)) {
                    Result ok = new Result();
                    ok.status = UP_TO_DATE;
                    ok.version = current.dataVersion;
                    ok.source = mirror;
                    ok.notes = notes;
                    ok.data = current;
                    ok.appVersionCode = appCode; ok.appVersionName = appName; ok.appDownloadUrl = appUrl; ok.appNewer = appNewer;
                    ok.scoped = scoped; ok.relevant = relevant;
                    ok.message = "已是最新数据（" + current.dataVersion + "）" + (appNewer ? "；发现新版本 App " + appName : "");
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
                String updatedMsg;
                if (scoped && !relevant) {
                    updatedMsg = "已静默更新到 " + remoteVersion + "（与当前城市/身份无关，不打扰）" + (appNewer ? "；发现新版本 App " + appName : "");
                } else {
                    updatedMsg = "数据已更新到 " + remoteVersion + (appNewer ? "；发现新版本 App " + appName : "");
                }
                saveCheckInfo(ctx, "updated", updatedMsg, mirror);
                SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                sp.edit().putString("update_notes", notes).putString("update_available_version", remoteVersion).apply();
                Result ok = new Result();
                ok.status = UPDATED;
                ok.version = remoteVersion;
                ok.source = mirror;
                ok.notes = notes;
                ok.data = next;
                ok.appVersionCode = appCode; ok.appVersionName = appName; ok.appDownloadUrl = appUrl; ok.appNewer = appNewer;
                ok.scoped = scoped; ok.relevant = relevant;
                ok.message = updatedMsg;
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

    /** 清单里的 changeScope 命中当前用户关注的城市/身份吗？没有范围信息时按「全量相关」处理。 */
    private static boolean scopeMatches(JSONObject manifest, Context ctx) {
        JSONObject scope = manifest.optJSONObject("changeScope");
        if (scope == null) return true;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String city = sp.getString("city_id", "guangzhou");
        String role = sp.getString("role_last", "new-grad");
        if ("new-grad".equals(role)) role = "graduate";
        return matchesScopeValue(scope.opt("cities"), city) && matchesScopeValue(scope.opt("roles"), role);
    }

    private static boolean matchesScopeValue(Object value, String current) {
        if (value == null || value == JSONObject.NULL) return true;
        if (value instanceof String) {
            String s = (String) value;
            return s.isEmpty() || "*".equals(s) || "all".equals(s) || s.equals(current);
        }
        if (value instanceof JSONArray) {
            JSONArray arr = (JSONArray) value;
            if (arr.length() == 0) return false;
            for (int i = 0; i < arr.length(); i++) {
                if (current.equals(arr.optString(i))) return true;
            }
            return false;
        }
        return true;
    }

    private static void saveAppInfo(Context ctx, int code, String name, String url, boolean newer) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putInt("remote_app_code", code)
                .putString("remote_app_name", name == null ? "" : name)
                .putString("remote_app_url", url == null ? "" : url)
                .putBoolean("remote_app_newer", newer)
                .apply();
    }

    public static boolean remoteAppNewer(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("remote_app_newer", false);
    }

    public static String remoteAppName(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("remote_app_name", "");
    }

    public static String remoteAppUrl(Context ctx) {
        String u = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("remote_app_url", "");
        return TextUtils.isEmpty(u) ? "https://github.com/badhope/no-money/releases/latest" : u;
    }

    /** 是否正在使用本机下载的数据包（而不是内置数据）。 */
    public static boolean usingDownloaded(Context ctx) {
        File f = new File(ctx.getFilesDir(), UPDATE_PATH);
        return f.exists() && f.length() > 1000;
    }

    /** 丢掉本机下载的数据包，回退到 APK 内置数据。 */
    public static AppData resetToBundled(Context ctx) {
        File f = new File(ctx.getFilesDir(), UPDATE_PATH);
        if (f.exists()) //noinspection ResultOfMethodCallIgnored
            f.delete();
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .remove("update_notes").remove("update_available_version")
                .putString("update_status", "reset").putString("update_message", "已回退到 APK 内置数据").apply();
        return loadData(ctx);
    }

    public static boolean ipSuggestEnabled(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("ip_suggest", true);
    }

    public static void setIpSuggestEnabled(Context ctx, boolean enabled) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("ip_suggest", enabled).apply();
    }

    public static boolean largeFontEnabled(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("large_font", false);
    }

    public static void setLargeFontEnabled(Context ctx, boolean enabled) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("large_font", enabled).apply();
    }

    /** 只提醒我在意的城市与身份（跟随当前 city_id / role_last，无需账号）。 */
    public static boolean scopedNotifyEnabled(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("watch_scope_mine", false);
    }

    public static void setScopedNotifyEnabled(Context ctx, boolean enabled) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("watch_scope_mine", enabled).apply();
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
        if (act.isOverlayShown()) return;
        if (!autoUpdateEnabled(act)) return;
        long last = lastCheckedAt(act);
        if (System.currentTimeMillis() - last < 6L * 3600L * 1000L) return;
        checkAsync(act, r -> {
            if (r.status == UPDATED) {
                act.applyUpdatedData(r.data);
                if (!r.scoped || r.relevant) {
                    Toast.makeText(act, "政策数据已更新到 " + r.version + (r.appNewer ? "；App 新版本 " + r.appVersionName + " 可在工具页下载" : ""), Toast.LENGTH_LONG).show();
                } else if (r.appNewer) {
                    Toast.makeText(act, "发现 App 新版本 " + r.appVersionName + "，可在工具页下载", Toast.LENGTH_LONG).show();
                }
            } else if (r.appNewer) {
                Toast.makeText(act, "发现 App 新版本 " + r.appVersionName + "，可在工具页下载", Toast.LENGTH_LONG).show();
            }
        });
    }
}
