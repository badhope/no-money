package com.nomoney.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.util.ArrayList;
import java.util.List;

/** 接收本机提醒闹钟：发系统通知并从待提醒列表移除。 */
public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        int id = intent.getIntExtra("id", 0);
        String title = intent.getStringExtra("title");
        String note = intent.getStringExtra("note");
        if (title == null || title.isEmpty()) title = "没钱 · 办事提醒";
        if (note == null) note = "";
        String itemId = intent.getStringExtra("itemId");
        boolean posted = Notify.reminder(context, id, title, note, itemId);
        if (posted && id != 0) {
            List<Reminders.Reminder> items = Reminders.list(context);
            List<Reminders.Reminder> keep = new ArrayList<>();
            for (Reminders.Reminder r : items) if (r.id != id) keep.add(r);
            try {
                org.json.JSONArray arr = new org.json.JSONArray();
                for (Reminders.Reminder r : keep) {
                    org.json.JSONObject o = new org.json.JSONObject();
                    o.put("id", r.id); o.put("title", r.title); o.put("note", r.note);
                    o.put("itemId", r.itemId); o.put("role", r.role); o.put("time", r.time);
                    arr.put(o);
                }
                context.getSharedPreferences("nomoney_native", Context.MODE_PRIVATE).edit().putString("reminders_v1", arr.toString()).apply();
            } catch (Exception ignored) {}
        }
        NextWidgetProvider.updateAll(context);
    }
}
