package com.nomoney.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** 本机办事提醒：SharedPreferences JSON + AlarmManager；不联网、不上传。 */
public final class Reminders {
    private Reminders() {}
    private static final String PREFS = "nomoney_native";
    private static final String KEY = "reminders_v1";

    public static class Reminder {
        public int id;
        public String title = "", note = "", itemId = "", role = "";
        public long time;
        public boolean isPast() { return time < System.currentTimeMillis(); }
    }

    public static List<Reminder> list(Context ctx) {
        List<Reminder> out = new ArrayList<>();
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Reminder r = new Reminder();
                r.id = o.optInt("id");
                r.title = o.optString("title");
                r.note = o.optString("note");
                r.itemId = o.optString("itemId");
                r.role = o.optString("role");
                r.time = o.optLong("time");
                out.add(r);
            }
        } catch (Exception ignored) {}
        Collections.sort(out, Comparator.comparingLong(a -> a.time));
        return out;
    }

    private static void save(Context ctx, List<Reminder> items) {
        JSONArray arr = new JSONArray();
        try {
            for (Reminder r : items) {
                JSONObject o = new JSONObject();
                o.put("id", r.id); o.put("title", r.title); o.put("note", r.note);
                o.put("itemId", r.itemId); o.put("role", r.role); o.put("time", r.time);
                arr.put(o);
            }
        } catch (Exception ignored) {}
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply();
    }

    public static Reminder add(Context ctx, String title, String note, long time, String itemId, String role) {
        List<Reminder> items = list(ctx);
        Reminder r = new Reminder();
        r.id = (int) ((System.currentTimeMillis() / 1000L) % 1000000000L) + items.size();
        boolean dup = true;
        while (dup) {
            dup = false;
            for (Reminder x : items) if (x.id == r.id) { r.id++; dup = true; break; }
        }
        r.title = title == null ? "" : title;
        r.note = note == null ? "" : note;
        r.itemId = itemId == null ? "" : itemId;
        r.role = role == null ? "" : role;
        r.time = time;
        items.add(r);
        save(ctx, items);
        schedule(ctx, r);
        NextWidgetProvider.updateAll(ctx);
        return r;
    }

    public static void remove(Context ctx, int id) {
        List<Reminder> items = list(ctx);
        List<Reminder> keep = new ArrayList<>();
        for (Reminder r : items) {
            if (r.id == id) cancel(ctx, r);
            else keep.add(r);
        }
        save(ctx, keep);
        NextWidgetProvider.updateAll(ctx);
    }

    public static void rescheduleAll(Context ctx) {
        long now = System.currentTimeMillis();
        for (Reminder r : list(ctx)) if (r.time > now) schedule(ctx, r);
    }

    public static void schedule(Context ctx, Reminder r) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(ctx, ReminderReceiver.class);
        i.putExtra("id", r.id);
        i.putExtra("title", r.title);
        i.putExtra("note", r.note);
        i.putExtra("itemId", r.itemId);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, r.id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, r.time, pi);
            else am.set(AlarmManager.RTC_WAKEUP, r.time, pi);
        } catch (Exception ignored) {}
    }

    private static void cancel(Context ctx, Reminder r) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(ctx, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, r.id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try { am.cancel(pi); } catch (Exception ignored) {}
    }

    public static Reminder nextUpcoming(Context ctx) {
        long now = System.currentTimeMillis();
        for (Reminder r : list(ctx)) if (r.time > now) return r;
        return null;
    }

    /** 选日期 → 选时间（默认明天 09:00）→ 保存并设闹钟。 */
    public static void pick(MainActivity act, final String title, final String note, final String itemId, final String roleId) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.add(java.util.Calendar.DAY_OF_YEAR, 1);
        new android.app.DatePickerDialog(act, (view, year, month, dayOfMonth) -> {
            final java.util.Calendar base = java.util.Calendar.getInstance();
            base.set(year, month, dayOfMonth, 9, 0, 0);
            base.set(java.util.Calendar.MILLISECOND, 0);
            new android.app.TimePickerDialog(act, (tv, hour, minute) -> {
                java.util.Calendar t = (java.util.Calendar) base.clone();
                t.set(java.util.Calendar.HOUR_OF_DAY, hour);
                t.set(java.util.Calendar.MINUTE, minute);
                if (t.getTimeInMillis() <= System.currentTimeMillis()) {
                    Toast.makeText(act, "这个时间已经过了，请选以后的时间", Toast.LENGTH_LONG).show();
                    return;
                }
                add(act, title, note, t.getTimeInMillis(), itemId, roleId);
                act.ensureNotificationPermission();
                Toast.makeText(act, "已设提醒：" + format(t.getTimeInMillis()) + "（工具 → 我的提醒 可查看/删除）", Toast.LENGTH_LONG).show();
            }, 9, 0, true).show();
        }, c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH)).show();
    }

    public static String format(long time) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(new Date(time));
    }
}
