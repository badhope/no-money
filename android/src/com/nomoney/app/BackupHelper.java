package com.nomoney.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 换机备份：把本机进度、已懂、提醒导出为一个 JSON 文件；不导出 AI 密钥、材料照片。 */
public final class BackupHelper {
    private BackupHelper() {}
    private static final String PREFS = "nomoney_native";

    public static String buildBackup(Context ctx) throws Exception {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        JSONObject root = new JSONObject();
        root.put("app", "no-money-native");
        root.put("schema", 1);
        root.put("exportedAt", System.currentTimeMillis());
        root.put("role_last", sp.getString("role_last", "new-grad"));
        root.put("city_id", sp.getString("city_id", "guangzhou"));
        root.put("done_items", new JSONArray(new ArrayList<>(sp.getStringSet("done_items", new java.util.HashSet<>()))));
        root.put("saved_items", new JSONArray(new ArrayList<>(sp.getStringSet("saved_items", new java.util.HashSet<>()))));
        JSONObject understood = new JSONObject();
        for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
            if (e.getKey().startsWith("understood_") && e.getValue() instanceof java.util.Set) {
                understood.put(e.getKey(), new JSONArray(new ArrayList<>((java.util.Set<String>) e.getValue())));
            }
        }
        root.put("understood", understood);
        JSONArray rem = new JSONArray();
        for (Reminders.Reminder r : Reminders.list(ctx)) {
            JSONObject o = new JSONObject();
            o.put("title", r.title); o.put("note", r.note); o.put("time", r.time);
            o.put("itemId", r.itemId); o.put("role", r.role);
            rem.put(o);
        }
        root.put("reminders", rem);
        root.put("auto_update", sp.getBoolean("auto_update", true));
        return root.toString(2);
    }

    public static void exportToUri(Activity act, Uri uri) {
        try {
            String json = buildBackup(act);
            OutputStream os = act.getContentResolver().openOutputStream(uri);
            if (os == null) throw new Exception("无法写入所选文件");
            os.write(json.getBytes(StandardCharsets.UTF_8));
            os.flush();
            os.close();
            Toast.makeText(act, "备份已导出（不含材料照片与 AI 密钥）", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(act, "导出失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public static void importFromUri(Activity act, Uri uri) {
        try {
            InputStream in = act.getContentResolver().openInputStream(uri);
            if (in == null) throw new Exception("无法读取所选文件");
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n, total = 0;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > 2 * 1024 * 1024) throw new Exception("备份文件过大");
                bos.write(buf, 0, n);
            }
            in.close();
            JSONObject root = new JSONObject(new String(bos.toByteArray(), StandardCharsets.UTF_8));
            if (!"no-money-native".equals(root.optString("app"))) throw new Exception("不是「没钱」的备份文件");
            SharedPreferences sp = act.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            SharedPreferences.Editor ed = sp.edit();
            String role = root.optString("role_last", "new-grad");
            if (act instanceof MainActivity) {
                MainActivity m = (MainActivity) act;
                boolean validRole = false;
                for (AppData.RoleCard c : m.data.cards) if (c.id.equals(role)) { validRole = true; break; }
                if (validRole) ed.putString("role_last", role);
            }
            String city = root.optString("city_id", "");
            if (!city.isEmpty() && act instanceof MainActivity) {
                MainActivity m = (MainActivity) act;
                boolean ok = false;
                for (AppData.City c : m.data.cities) if (c.city.equals(city)) { ok = true; break; }
                if (ok) ed.putString("city_id", city);
            }
            ed.putStringSet("done_items", toStringSet(root.optJSONArray("done_items")));
            ed.putStringSet("saved_items", toStringSet(root.optJSONArray("saved_items")));
            for (String key : new ArrayList<>(sp.getAll().keySet())) {
                if (key.startsWith("understood_")) ed.remove(key);
            }
            JSONObject und = root.optJSONObject("understood");
            if (und != null) {
                for (java.util.Iterator<String> it = und.keys(); it.hasNext(); ) {
                    String k = it.next();
                    if (k.startsWith("understood_")) ed.putStringSet(k, toStringSet(und.optJSONArray(k)));
                }
            }
            ed.putBoolean("auto_update", root.optBoolean("auto_update", true));
            ed.apply();
            // 恢复提醒（先清空旧提醒再写入）
            for (Reminders.Reminder old : Reminders.list(act)) Reminders.remove(act, old.id);
            JSONArray rem = root.optJSONArray("reminders");
            if (rem != null) {
                for (int i = 0; i < rem.length(); i++) {
                    JSONObject o = rem.getJSONObject(i);
                    long t = o.optLong("time", 0);
                    if (t > System.currentTimeMillis()) Reminders.add(act, o.optString("title", "办事提醒"), o.optString("note", ""), t, o.optString("itemId", ""), o.optString("role", ""));
                }
            }
            if (act instanceof MainActivity) {
                MainActivity m = (MainActivity) act;
                m.reloadAfterRestore();
            }
            Toast.makeText(act, "备份已导入：清单、已懂、提醒已恢复（材料照片不随备份迁移）", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(act, "导入失败：" + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()), Toast.LENGTH_LONG).show();
        }
    }

    private static java.util.HashSet<String> toStringSet(JSONArray arr) {
        java.util.HashSet<String> set = new java.util.HashSet<>();
        if (arr != null) for (int i = 0; i < arr.length(); i++) set.add(arr.optString(i));
        return set;
    }
}
