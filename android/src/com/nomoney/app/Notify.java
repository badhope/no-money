package com.nomoney.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** 通知渠道与系统通知（提醒 / 数据更新）；权限被拒时不崩溃、静默跳过。 */
public final class Notify {
    public static final String CH_REMINDERS = "nomoney_reminders";
    public static final String CH_UPDATES = "nomoney_updates";
    private Notify() {}

    public static void ensureChannels(Context c) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel r = new NotificationChannel(CH_REMINDERS, "办事提醒", NotificationManager.IMPORTANCE_DEFAULT);
        r.setDescription("你给要办的事设定的本机提醒");
        nm.createNotificationChannel(r);
        NotificationChannel u = new NotificationChannel(CH_UPDATES, "政策数据更新", NotificationManager.IMPORTANCE_LOW);
        u.setDescription("应用每 12 小时检查一次，有变化时通知");
        nm.createNotificationChannel(u);
    }

    public static boolean notificationsEnabled(Context c) { return canNotify(c); }

    private static boolean canNotify(Context c) {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                if (c.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) return false;
            } catch (Exception e) { return false; }
        }
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        return nm != null && nm.areNotificationsEnabled();
    }

    public static void update(Context c, String title, String text) {
        update(c, title, text, false);
    }

    public static void update(Context c, String title, String text, boolean openTools) {
        if (!canNotify(c)) return;
        ensureChannels(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Intent i = new Intent(c, MainActivity.class);
        if (openTools) i.putExtra("shortcut", "tools");
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 7001, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? new Notification.Builder(c, CH_UPDATES) : new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_pin)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setShowWhen(true);
        nm.notify(7001, b.build());
    }

    public static boolean reminder(Context c, int id, String title, String text) {
        return reminder(c, id, title, text, "");
    }

    public static boolean reminder(Context c, int id, String title, String text, String itemId) {
        if (!canNotify(c)) return false;
        ensureChannels(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return false;
        Intent i = new Intent(c, MainActivity.class);
        i.putExtra("shortcut", "checklist");
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 7100 + id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? new Notification.Builder(c, CH_REMINDERS) : new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_list)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setShowWhen(true);
        if (itemId != null && !itemId.isEmpty()) {
            Intent mark = new Intent(c, MarkDoneReceiver.class);
            mark.setAction(MarkDoneReceiver.ACTION_MARK_DONE);
            mark.putExtra("id", id);
            mark.putExtra("itemId", itemId);
            mark.putExtra("title", title);
            PendingIntent mp = PendingIntent.getBroadcast(c, 7300 + id, mark, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            b.addAction(R.drawable.ic_check, "标记已办", mp);
        }
        try { nm.notify(7100 + id, b.build()); return true; } catch (Exception e) { return false; }
    }

    /** 通知栏点了“标记已办”后的确认通知。 */
    public static void doneConfirm(Context c, int id, String title) {
        if (!canNotify(c)) return;
        ensureChannels(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Intent i = new Intent(c, MainActivity.class);
        i.putExtra("shortcut", "checklist");
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 7400 + id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? new Notification.Builder(c, CH_REMINDERS) : new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_check)
                .setContentTitle("已标记已办")
                .setContentText(title == null || title.isEmpty() ? "已同步到我的清单" : title)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setShowWhen(true);
        try { nm.notify(7400 + id, b.build()); } catch (Exception ignored) {}
    }
}
