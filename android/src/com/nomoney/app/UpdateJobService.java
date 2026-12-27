package com.nomoney.app;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

/** 每 12 小时联网巡检一次数据更新；有变化时通知；失败静默，不打扰用户。 */
public class UpdateJobService extends JobService {
    private static final int JOB_ID = 30271;
    private static final long PERIOD_MS = 12L * 60L * 60L * 1000L;
    private volatile Thread worker;

    public static void schedule(Context c) {
        try {
            JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (js == null) return;
            JobInfo job = new JobInfo.Builder(JOB_ID, new ComponentName(c, UpdateJobService.class))
                    .setPeriodic(PERIOD_MS)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPersisted(true)
                    .build();
            js.schedule(job);
        } catch (Exception ignored) {}
    }

    public static void cancel(Context c) {
        try {
            JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (js != null) js.cancel(JOB_ID);
        } catch (Exception ignored) {}
    }

    @Override
    public boolean onStartJob(final JobParameters params) {
        worker = new Thread(() -> {
            try {
                AppData cur = Updates.loadData(this);
                Updates.Result r = Updates.checkAndDownload(this, cur);
                boolean silent = r.status == Updates.UPDATED && r.scoped && !r.relevant && !r.appNewer;
                if (silent) {
                    // 只提醒我在意的城市/身份：无关更新已静默落盘，不打扰
                } else if (r.status == Updates.UPDATED && r.appNewer) {
                    Notify.update(this, "政策数据已更新到 " + r.version + "，App 新版本 " + r.appVersionName + " 可下载",
                            (r.notes == null || r.notes.isEmpty() ? "" : r.notes + "\n") + "点开「工具」下载新版本 App。", true);
                } else if (r.status == Updates.UPDATED) {
                    Notify.update(this, "政策数据已更新到 " + r.version,
                            r.notes == null || r.notes.isEmpty() ? "打开「没钱」查看新内容。" : r.notes);
                } else if (r.appNewer) {
                    Notify.update(this, "「没钱」有新版本 " + r.appVersionName,
                            "新版本 App 已发布，点开工具页查看更新与下载。", true);
                }
            } catch (Exception ignored) {
            } finally {
                jobFinished(params, false);
            }
        }, "nomoney-update-job");
        worker.start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        if (worker != null) worker.interrupt();
        return false;
    }
}
