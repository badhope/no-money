package com.nomoney.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** 重启后恢复本机提醒、更新巡检与桌面小组件。 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null) return;
        try {
            Reminders.rescheduleAll(context);
            if (Updates.autoUpdateEnabled(context)) UpdateJobService.schedule(context);
            NextWidgetProvider.updateAll(context);
        } catch (Exception ignored) {}
    }
}
