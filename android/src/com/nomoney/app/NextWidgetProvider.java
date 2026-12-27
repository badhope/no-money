package com.nomoney.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.os.Bundle;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import java.util.List;
import java.util.Set;

/** 桌面小组件：显示当前身份下一件没办的条目，点一下进清单。 */
public class NextWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) updateOne(context, appWidgetManager, id);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager, int appWidgetId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions);
        updateOne(context, appWidgetManager, appWidgetId);
    }

    public static void updateAll(Context context) {
        try {
            AppWidgetManager awm = AppWidgetManager.getInstance(context);
            if (awm == null) return;
            ComponentName cn = new ComponentName(context, NextWidgetProvider.class);
            int[] ids = awm.getAppWidgetIds(cn);
            if (ids == null) return;
            for (int id : ids) updateOne(context, awm, id);
        } catch (Exception ignored) {}
    }

    private static void updateOne(Context context, AppWidgetManager awm, int widgetId) {
        boolean compact = false;
        try {
            Bundle opts = awm.getAppWidgetOptions(widgetId);
            int minW = opts == null ? 0 : opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
            compact = minW > 0 && minW < 230;
        } catch (Exception ignored) {}
        RemoteViews rv = new RemoteViews(context.getPackageName(), compact ? R.layout.widget_next_compact : R.layout.widget_next);
        String title = "打开「没钱」看看下一步";
        String sub = "先选身份，领走第一课";
        try {
            AppData data = Updates.loadData(context);
            SharedPreferences sp = context.getSharedPreferences("nomoney_native", Context.MODE_PRIVATE);
            String role = sp.getString("role_last", "");
            if (role == null || role.isEmpty()) role = "new-grad";
            AppData.Guide g = data.guide(role);
            Set<String> done = sp.getStringSet("done_items", new java.util.HashSet<>());
            String nextId = "";
            for (String id : g.itemIds) {
                if (done == null || !done.contains(id)) { nextId = id; break; }
            }
            if (!nextId.isEmpty()) {
                AppData.CatalogItem it = data.catalog.get(nextId);
                if (it != null) {
                    title = it.title;
                    AppData.Stage st = g.stageOfItem(nextId);
                    int doneCount = 0;
                    for (String id : g.itemIds) if (done != null && done.contains(id)) doneCount++;
                    sub = (st == null ? "" : st.shortLabel + " · ") + doneCount + "/" + g.itemIds.size() + " 已办";
                }
            } else if (!g.itemIds.isEmpty()) {
                title = "「" + g.quickLabel + "」清单已全部办完";
                sub = "凭证记得留好 · 数据 " + data.dataVersion;
            }
        } catch (Exception ignored) {}
        rv.setTextViewText(R.id.widget_title, title);
        if (!compact) rv.setTextViewText(R.id.widget_sub, sub);
        Intent i = new Intent(context, MainActivity.class);
        i.setAction("com.nomoney.app.SHORTCUT_CHECKLIST");
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(context, 7200, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.widget_root, pi);
        rv.setOnClickPendingIntent(R.id.widget_action, pi);
        awm.updateAppWidget(widgetId, rv);
    }
}
