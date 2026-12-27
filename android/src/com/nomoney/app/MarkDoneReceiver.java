package com.nomoney.app;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/** 通知栏「标记已办」：直接写入本机已办与清单，并更新桌面组件。 */
public class MarkDoneReceiver extends BroadcastReceiver {
    public static final String ACTION_MARK_DONE = "com.nomoney.app.action.MARK_DONE";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        String itemId = intent.getStringExtra("itemId");
        int id = intent.getIntExtra("id", 0);
        String title = intent.getStringExtra("title");
        if (itemId == null || itemId.isEmpty()) return;
        try {
            SharedPreferences sp = context.getSharedPreferences("nomoney_native", Context.MODE_PRIVATE);
            Set<String> done = new HashSet<>(sp.getStringSet("done_items", new HashSet<>()));
            Set<String> saved = new HashSet<>(sp.getStringSet("saved_items", new HashSet<>()));
            done.add(itemId);
            saved.add(itemId);
            sp.edit().putStringSet("done_items", done).putStringSet("saved_items", saved).apply();
            try {
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) nm.cancel(7100 + id);
            } catch (Exception ignored) {}
            Notify.doneConfirm(context, id, title == null ? "" : title);
            NextWidgetProvider.updateAll(context);
        } catch (Exception ignored) {}
    }
}
