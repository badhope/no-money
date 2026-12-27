package com.nomoney.app;

import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** 工具页：搜索问答、情景包、计算器、提醒、材料夹、备份换机、联网更新与 AI 设置。 */
public class ToolsScreen {
    private final MainActivity act;
    public final ScrollView view;
    private final LinearLayout box;
    private boolean showAiForm = false;
    private boolean showChangelog = false;
    private boolean showAllScenarios = false;

    public ToolsScreen(MainActivity a) {
        act = a;
        view = new ScrollView(a);
        view.setBackgroundColor(Ui.PAPER);
        view.setFillViewport(true);
        box = Ui.column(a);
        box.setPadding(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 14), Ui.dp(a, 32));
        view.addView(box);
        refresh();
    }

    public void refresh() {
        final int keepY = view.getScrollY();
        box.removeAllViews();
        box.addView(Ui.text(act, "工具", 22, Ui.INK, true));
        box.addView(Ui.text(act, "联网更新、城市识别、算一算、办事提醒、材料夹与换机备份，都在这里。", 12f, Ui.TEXT_3, false));
        box.addView(Ui.space(act, 10));
        buildSearchAndUpdate();
        box.addView(Ui.space(act, 14));
        buildScenarios();
        box.addView(Ui.space(act, 14));
        buildCalcs();
        box.addView(Ui.space(act, 14));
        buildReminders();
        box.addView(Ui.space(act, 14));
        buildMaterialsAndBackup();
        box.addView(Ui.space(act, 14));
        buildAiSettings();
        box.addView(Ui.space(act, 14));
        buildChangelog();
        box.addView(Ui.space(act, 12));
        buildFooter();
        if (keepY > 0) view.post(() -> view.scrollTo(0, keepY));
    }

    // ---------------- 搜索 + 联网更新 ----------------

    private void buildSearchAndUpdate() {
        LinearLayout search = Ui.card(act, Ui.SEAL_SOFT, Ui.SEAL);
        search.setClickable(true);
        search.setBackground(Ui.ripple(Ui.round(Ui.SEAL_SOFT, Ui.SEAL, 16, act)));
        search.addView(Ui.text(act, "🔍 搜一搜 · 问一问", 17, Ui.INK, true));
        search.addView(Ui.text(act, "输入“试用期不交社保”“被辞退”“公积金提取”，先看本地带来源回答，联网时可让 AI 展开解释。", 11.5f, Ui.TEXT_2, false));
        search.setOnClickListener(v -> act.showOverlay(new SearchScreen(act).view));
        box.addView(search);
        box.addView(Ui.space(act, 10));

        LinearLayout upd = Ui.card(act);
        LinearLayout head = Ui.row(act);
        head.addView(Ui.text(act, "联网更新与数据", 15, Ui.INK, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView ver = Ui.text(act, "数据 " + act.data.dataVersion, 10.5f, Ui.SEAL_TEXT, false);
        ver.setBackground(Ui.round(Ui.SEAL_SOFT, 0, 99, act));
        ver.setPadding(Ui.dp(act, 7), Ui.dp(act, 2), Ui.dp(act, 7), Ui.dp(act, 2));
        head.addView(ver);
        upd.addView(head);
        long checked = Updates.lastCheckedAt(act);
        String checkedStr = checked > 0 ? new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(new Date(checked)) : "还没检查过";
        StringBuilder info = new StringBuilder();
        info.append("内容核验至 ").append(TextUtils.isEmpty(act.data.publishedAt) ? act.data.dataVersion : act.data.publishedAt)
                .append(" · ").append(act.data.statCities).append(" 城 / ").append(act.data.statCatalog).append(" 条权益 / ").append(act.data.scenarios.size()).append(" 个情景包\n")
                .append("上次检查：").append(checkedStr);
        String msg = Updates.lastMessage(act);
        if (!TextUtils.isEmpty(msg)) info.append("\n结果：").append(msg.length() > 120 ? msg.substring(0, 120) + "…" : msg);
        info.append("\n系统通知：").append(Notify.notificationsEnabled(act) ? "已开启" : "未开启（可点右侧按钮开启）");
        info.append("\n更新提醒：").append(Updates.scopedNotifyEnabled(act)
                ? "只提醒我在意的（" + currentCityLabel() + " · " + currentRoleLabel() + "）"
                : "全部数据变化都提醒");
        AppData.LinkHealth lh = act.data.linkHealth;
        if (lh.total > 0) {
            String day = lh.checkedAt.length() >= 10 ? lh.checkedAt.substring(0, 10) : lh.checkedAt;
            info.append("\n链接巡检 ").append(day).append("：共 ").append(lh.total).append(" 个（政策依据 ").append(lh.sourceTotal)
                    .append(" + 52 城入口 ").append(lh.cityTotal).append("），正常 ").append(lh.ok).append(" / 暂时打不开 ").append(lh.unreachable)
                    .append("（城市页已标黄）");
        }
        if (Updates.usingDownloaded(act)) info.append("\n当前使用：本机下载的数据包");
        TextView infoV = Ui.text(act, info.toString(), 11.5f, Ui.TEXT_2, false);
        infoV.setPadding(0, Ui.dp(act, 6), 0, 0);
        upd.addView(infoV);

        if (Updates.remoteAppNewer(act)) {
            final String appVer = Updates.remoteAppName(act);
            final String appUrl = Updates.remoteAppUrl(act);
            LinearLayout appCard = Ui.card(act, Ui.SEAL_SOFT, Ui.SEAL);
            appCard.addView(Ui.text(act, "发现新版本 App " + appVer + "（当前 " + Updates.APP_VERSION_NAME + "）", 13.5f, Ui.INK, true));
            appCard.addView(Ui.text(act, "新版本可能包含新功能与修复；下载 APK 后可直接覆盖安装，清单与已懂记录会保留。", 11f, Ui.TEXT_2, false));
            TextView go = Ui.button(act, "去下载新版本 ↗", 2);
            go.setOnClickListener(v -> Ui.openUrl(act, appUrl));
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            glp.topMargin = Ui.dp(act, 7);
            appCard.addView(go, glp);
            LinearLayout.LayoutParams allp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            allp.topMargin = Ui.dp(act, 8);
            upd.addView(appCard, allp);
        }

        LinearLayout row = Ui.row(act);
        TextView check = Ui.button(act, "立即检查更新", 0);
        check.setOnClickListener(v -> act.checkUpdatesManually());
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.topMargin = Ui.dp(act, 8);
        clp.rightMargin = Ui.dp(act, 8);
        row.addView(check, clp);
        TextView notify = Ui.button(act, "开启通知", 1);
        notify.setOnClickListener(v -> {
            act.ensureNotificationPermission();
            Toast.makeText(act, "通知权限用于「办事提醒」与「数据更新提醒」；拒绝也能在应用内看到提醒。", Toast.LENGTH_LONG).show();
        });
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(act, 8);
        row.addView(notify, nlp);
        upd.addView(row);

        Switch sw = new Switch(act);
        sw.setText("自动更新：每 12 小时检查一次");
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sw.setTextColor(Ui.INK);
        sw.setChecked(Updates.autoUpdateEnabled(act));
        sw.setPadding(0, Ui.dp(act, 9), 0, 0);
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Updates.setAutoUpdate(act, isChecked);
            if (isChecked) {
                act.ensureNotificationPermission();
                Toast.makeText(act, "已开启自动巡检：需要联网，有变化时通知", Toast.LENGTH_SHORT).show();
            } else Toast.makeText(act, "已关闭自动巡检；仍可手动检查更新", Toast.LENGTH_SHORT).show();
        });
        upd.addView(sw);

        Switch scopeSw = new Switch(act);
        scopeSw.setText("只提醒我在意的城市与身份（当前：" + currentCityLabel() + " · " + currentRoleLabel() + "）");
        scopeSw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        scopeSw.setTextColor(Ui.INK);
        scopeSw.setChecked(Updates.scopedNotifyEnabled(act));
        scopeSw.setPadding(0, Ui.dp(act, 7), 0, 0);
        scopeSw.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked == Updates.scopedNotifyEnabled(act)) return;
            Updates.setScopedNotifyEnabled(act, isChecked);
            if (isChecked) {
                act.ensureNotificationPermission();
                Toast.makeText(act, "已开启：只在「" + currentCityLabel() + " · " + currentRoleLabel() + "」相关数据变化时通知；换城市/身份后自动跟随。", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(act, "已关闭：所有政策数据有变化都会通知。", Toast.LENGTH_SHORT).show();
            }
            view.post(this::refresh);
        });
        upd.addView(scopeSw);
        upd.addView(Ui.text(act, "开启后，与你当前城市无关的数据更新仍会在后台静默落盘，只是不发通知、不打扰；换城市或身份后自动按新的关注范围提醒。", 10.5f, Ui.TEXT_3, false), lpTop(2));

        Switch ipSw = new Switch(act);
        ipSw.setText("启动时用网络 IP 猜城市（不申请定位）");
        ipSw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        ipSw.setTextColor(Ui.INK);
        ipSw.setChecked(Updates.ipSuggestEnabled(act));
        ipSw.setPadding(0, Ui.dp(act, 7), 0, 0);
        ipSw.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Updates.setIpSuggestEnabled(act, isChecked);
            if (isChecked) HomeScreen.resetIpTried();
            Toast.makeText(act, isChecked ? "已开启：首页会按网络 IP 给出城市建议，可点「不用」" : "已关闭：仍可在城市页手动点「联网识别」", Toast.LENGTH_SHORT).show();
        });
        upd.addView(ipSw);

        Switch fontSw = new Switch(act);
        fontSw.setText("大字号（整体放大 16%，适合长辈/看不清小字）");
        fontSw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        fontSw.setTextColor(Ui.INK);
        fontSw.setChecked(Updates.largeFontEnabled(act));
        fontSw.setPadding(0, Ui.dp(act, 7), 0, 0);
        fontSw.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked == Updates.largeFontEnabled(act)) return;
            Updates.setLargeFontEnabled(act, isChecked);
            Toast.makeText(act, isChecked ? "已开启大字号，正在刷新界面…" : "已恢复标准字号，正在刷新界面…", Toast.LENGTH_SHORT).show();
            buttonView.post(() -> act.recreate());
        });
        upd.addView(fontSw);

        if (Updates.usingDownloaded(act)) {
            TextView reset = Ui.button(act, "回退到 APK 内置数据", 3);
            reset.setOnClickListener(v -> act.resetToBundledData());
            upd.addView(reset);
        }
        upd.addView(Ui.text(act, "更新走 GitHub Pages / Gitee / GitHub 三个地址自动兜底，数据包先做 SHA-256 校验再落盘；失败继续用当前内置或已下载版本。", 10.5f, Ui.TEXT_3, false), lpTop(4));
        box.addView(upd);
    }

    // ---------------- 情景包 ----------------

    private void buildScenarios() {
        box.addView(Ui.kicker(act, "情景办事包 · 按你遇到的事办"));
        box.addView(Ui.space(act, 6));
        if (act.data.scenarios.isEmpty()) {
            box.addView(Ui.text(act, "当前数据包没有情景包；联网检查更新后再看。", 12f, Ui.TEXT_3, false));
            return;
        }
        int shown = 0;
        for (final AppData.Scenario sc : act.data.scenarios) {
            if (!showAllScenarios && shown >= 4) break;
            shown++;
            LinearLayout card = Ui.card(act);
            card.setClickable(true);
            card.setBackground(Ui.ripple(Ui.round(Ui.CARD, Ui.BORDER, 15, act)));
            LinearLayout top = Ui.row(act);
            TextView kick = Ui.text(act, sc.kicker, 10, Ui.SEAL_TEXT, false);
            kick.setBackground(Ui.round(Ui.SEAL_SOFT, 0, 99, act));
            kick.setPadding(Ui.dp(act, 7), Ui.dp(act, 2), Ui.dp(act, 7), Ui.dp(act, 2));
            top.addView(kick);
            View fl = new View(act);
            top.addView(fl, new LinearLayout.LayoutParams(0, 1, 1f));
            String scJsonDeadline = ""; // 仅用于布局留白
            top.addView(Ui.text(act, sc.items.size() + " 件 · 看详情 →", 11f, Ui.SEAL_TEXT, false));
            card.addView(top);
            TextView title = Ui.text(act, sc.title, 16.5f, Ui.INK, true);
            title.setPadding(0, Ui.dp(act, 5), 0, 0);
            card.addView(title);
            card.addView(Ui.text(act, sc.subtitle, 11.5f, Ui.TEXT_2, false));
            card.setOnClickListener(v -> act.showOverlay(new ScenarioDetailScreen(act, sc.id).view));
            box.addView(card, lpBottom(7));
        }
        if (act.data.scenarios.size() > 4) {
            TextView toggle = Ui.button(act, showAllScenarios ? "收起情景包 ↑" : "展开全部 " + act.data.scenarios.size() + " 个情景包 ↓", 3);
            toggle.setOnClickListener(v -> {
                showAllScenarios = !showAllScenarios;
                refresh();
            });
            box.addView(toggle);
        }
    }

    // ---------------- 算一算 ----------------

    private void buildCalcs() {
        box.addView(Ui.kicker(act, "算一算 · 原生离线计算器"));
        box.addView(Ui.space(act, 6));
        addCalc("到手工资估算", "税前月薪 → 扣五险一金和个税后大概到手多少，公积金比例可改。", "salary");
        addCalc("灵活就业社保月缴", "选 52 城之一，按当地养老 / 医保基数上下限与费率估算每月自缴。", "flex");
        addCalc("离职补偿 N / N+1 / 2N", "填平均工资与工作年限，按常见法定口径折算。", "severance");
        addCalc("公积金贷款月供", "等额本息月供与总利息，利率可手动改。", "fund");
    }

    private void addCalc(String title, String desc, final String type) {
        LinearLayout card = Ui.card(act);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setClickable(true);
        card.setBackground(Ui.ripple(Ui.round(Ui.CARD, Ui.BORDER, 15, act)));
        LinearLayout copy = Ui.column(act);
        copy.addView(Ui.text(act, title, 15, Ui.INK, true));
        copy.addView(Ui.text(act, desc, 11f, Ui.TEXT_2, false));
        card.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(Ui.text(act, "›", 22, Ui.SEAL, false));
        card.setOnClickListener(v -> act.showOverlay(new CalcScreen(act, type).view));
        box.addView(card, lpBottom(7));
    }

    // ---------------- 我的提醒 ----------------

    private void buildReminders() {
        box.addView(Ui.kicker(act, "我的提醒 · 本机闹钟"));
        box.addView(Ui.space(act, 6));
        List<Reminders.Reminder> list = Reminders.list(act);
        if (list.isEmpty()) {
            LinearLayout empty = Ui.card(act, Ui.CARD_SOFT, Ui.BORDER);
            empty.addView(Ui.text(act, "还没有提醒", 14, Ui.INK, true));
            empty.addView(Ui.text(act, "在第一课展开任意要办的事，点「设个提醒」选一天，到点由系统通知你（不需要账号、不联网）。", 11.5f, Ui.TEXT_2, false), lpTop(3));
            box.addView(empty);
            return;
        }
        for (final Reminders.Reminder r : list) {
            LinearLayout card = Ui.card(act, r.isPast() ? Ui.CARD_SOFT : Ui.CARD, r.isPast() ? Ui.BORDER : Ui.SEAL);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout copy = Ui.column(act);
            copy.addView(Ui.text(act, r.title, 14, r.isPast() ? Ui.TEXT_3 : Ui.INK, true));
            copy.addView(Ui.text(act, Reminders.format(r.time) + (r.isPast() ? " · 已过时间" : ""), 11.5f, r.isPast() ? Ui.TEXT_3 : Ui.SEAL_TEXT, true));
            if (!TextUtils.isEmpty(r.note)) {
                TextView note = Ui.text(act, r.note.replace("\n", " "), 10.5f, Ui.TEXT_3, false);
                note.setMaxLines(2);
                note.setEllipsize(android.text.TextUtils.TruncateAt.END);
                copy.addView(note);
            }
            card.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView del = Ui.button(act, "删除", 3);
            del.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            del.setOnClickListener(v -> {
                Reminders.remove(act, r.id);
                refresh();
            });
            card.addView(del);
            box.addView(card, lpBottom(7));
        }
    }

    // ---------------- 材料夹 + 备份 ----------------

    private void buildMaterialsAndBackup() {
        box.addView(Ui.kicker(act, "材料夹与换机备份"));
        box.addView(Ui.space(act, 6));
        LinearLayout mat = Ui.card(act);
        mat.setOrientation(LinearLayout.HORIZONTAL);
        mat.setGravity(Gravity.CENTER_VERTICAL);
        mat.setClickable(true);
        mat.setBackground(Ui.ripple(Ui.round(Ui.CARD, Ui.BORDER, 15, act)));
        LinearLayout mcopy = Ui.column(act);
        mcopy.addView(Ui.text(act, "📁 我的材料夹", 15, Ui.INK, true));
        mcopy.addView(Ui.text(act, "已存 " + MaterialsStore.list(act).size() + " 张 · 拍照/选图存本机私有目录，不上传", 11f, Ui.TEXT_2, false));
        mat.addView(mcopy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        mat.addView(Ui.text(act, "›", 22, Ui.SEAL, false));
        mat.setOnClickListener(v -> {
            MaterialsScreen ms = new MaterialsScreen(act);
            act.materialsScreen = ms;
            act.showOverlay(ms.view);
        });
        box.addView(mat, lpBottom(8));

        LinearLayout backup = Ui.card(act);
        backup.addView(Ui.text(act, "换机备份（清单 / 已懂 / 提醒）", 14, Ui.INK, true));
        backup.addView(Ui.text(act, "导出成一个 JSON 文件保存到网盘或发给自己；新手机导入即可恢复。不包含材料照片和 AI 密钥。", 11f, Ui.TEXT_2, false));
        LinearLayout row = Ui.row(act);
        TextView exp = Ui.button(act, "导出备份", 1);
        exp.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_TITLE, "no-money-backup-" + new SimpleDateFormat("yyyyMMdd", Locale.CHINA).format(new Date()) + ".json");
            try { act.startActivityForResult(i, MainActivity.REQ_EXPORT_BACKUP); }
            catch (Exception e) { Toast.makeText(act, "没有可用的文件选择器", Toast.LENGTH_SHORT).show(); }
        });
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        elp.topMargin = Ui.dp(act, 8);
        elp.rightMargin = Ui.dp(act, 7);
        row.addView(exp, elp);
        TextView imp = Ui.button(act, "导入备份", 0);
        imp.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain", "application/octet-stream"});
            try { act.startActivityForResult(i, MainActivity.REQ_IMPORT_BACKUP); }
            catch (Exception e) { Toast.makeText(act, "没有可用的文件选择器", Toast.LENGTH_SHORT).show(); }
        });
        row.addView(imp, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        backup.addView(row);
        box.addView(backup);
    }

    // ---------------- 联网问答 AI 设置 ----------------

    private void buildAiSettings() {
        box.addView(Ui.kicker(act, "联网问答设置（可选）"));
        box.addView(Ui.space(act, 6));
        String configured = AiClient.ready(act) ? "已配置：" + AiClient.model(act) : "未配置 · 只用本地问答";
        if (!showAiForm) {
            LinearLayout card = Ui.card(act);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setClickable(true);
            card.setBackground(Ui.ripple(Ui.round(Ui.CARD, Ui.BORDER, 15, act)));
            LinearLayout copy = Ui.column(act);
            copy.addView(Ui.text(act, "联网 AI 展开解释", 14.5f, Ui.INK, true));
            copy.addView(Ui.text(act, configured + " · 填任意 OpenAI 兼容的国内模型接口即可启用", 11f, Ui.TEXT_2, false));
            card.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(Ui.text(act, "设置 ›", 12, Ui.SEAL_TEXT, true));
            card.setOnClickListener(v -> {
                showAiForm = true;
                refresh();
            });
            box.addView(card);
            return;
        }
        LinearLayout card = Ui.card(act);
        LinearLayout head = Ui.row(act);
        head.addView(Ui.text(act, "联网 AI 展开解释", 14.5f, Ui.INK, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView collapse = Ui.button(act, "收起 ↑", 3);
        collapse.setOnClickListener(v -> {
            showAiForm = false;
            refresh();
        });
        head.addView(collapse);
        card.addView(head);
        card.addView(Ui.text(act, configured + "。不填也能用本地搜索和本地问答；接口地址与密钥只存本机，不写入备份、不上传别处。", 11.5f, Ui.TEXT_2, false));
        final EditText url = aiInput("接口完整地址（https），如 https://api.deepseek.com/chat/completions", AiClient.url(act), false);
        final EditText model = aiInput("模型名，如 deepseek-chat", AiClient.model(act), false);
        final EditText key = aiInput("API Key（本地网关可留空）", AiClient.key(act), true);
        card.addView(url); card.addView(model); card.addView(key);
        LinearLayout row = Ui.row(act);
        TextView save = Ui.button(act, "保存联网问答设置", 0);
        save.setOnClickListener(v -> {
            String u = url.getText().toString().trim();
            if (!u.isEmpty() && !u.startsWith("https://")) {
                Toast.makeText(act, "接口地址必须是 https:// 开头", Toast.LENGTH_LONG).show();
                return;
            }
            AiClient.save(act, u, model.getText().toString(), key.getText().toString());
            Toast.makeText(act, AiClient.ready(act) ? "已保存；去「搜一搜 · 问一问」试试" : "已保存（不完整仍用本地问答）", Toast.LENGTH_LONG).show();
            showAiForm = false;
            refresh();
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        slp.topMargin = Ui.dp(act, 8);
        slp.rightMargin = Ui.dp(act, 7);
        row.addView(save, slp);
        TextView clear = Ui.button(act, "清空", 1);
        clear.setOnClickListener(v -> {
            AiClient.save(act, "", "", "");
            showAiForm = false;
            Toast.makeText(act, "已清空联网问答设置", Toast.LENGTH_SHORT).show();
            refresh();
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = Ui.dp(act, 8);
        row.addView(clear, clp);
        card.addView(row);
        card.addView(Ui.text(act, "调用 AI 时会把你的问题和本地检索到的资料发给该接口；不要在里面写身份证号、手机号、银行卡或工资明细。", 10f, Ui.TEXT_3, false), lpTop(6));
        box.addView(card);
    }

    private EditText aiInput(String hint, String value, boolean password) {
        EditText e = new EditText(act);
        e.setHint(hint);
        e.setText(value == null ? "" : value);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        e.setTextColor(Ui.INK);
        e.setHintTextColor(Ui.TEXT_3);
        e.setSingleLine(true);
        e.setInputType(password ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD) : InputType.TYPE_CLASS_TEXT);
        e.setBackground(Ui.round(Ui.CARD_SOFT, Ui.BORDER, 10, act));
        e.setPadding(Ui.dp(act, 10), Ui.dp(act, 9), Ui.dp(act, 10), Ui.dp(act, 9));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(act, 8);
        e.setLayoutParams(lp);
        return e;
    }

    // ---------------- 更新日志 ----------------

    private void buildChangelog() {
        box.addView(Ui.kicker(act, "数据更新日志"));
        box.addView(Ui.space(act, 6));
        if (!showChangelog) {
            LinearLayout card = Ui.card(act);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setClickable(true);
            card.setBackground(Ui.ripple(Ui.round(Ui.CARD, Ui.BORDER, 15, act)));
            LinearLayout copy = Ui.column(act);
            copy.addView(Ui.text(act, "当前数据 " + act.data.dataVersion + " · " + act.data.publishedAt, 13.5f, Ui.INK, true));
            copy.addView(Ui.text(act, act.data.changelog.isEmpty() ? "看看这次更新了什么" : "最近：" + act.data.changelog.get(0).changes.get(0), 11f, Ui.TEXT_2, false));
            card.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(Ui.text(act, "查看日志 ↓", 11.5f, Ui.SEAL_TEXT, true));
            card.setOnClickListener(v -> {
                showChangelog = true;
                refresh();
            });
            box.addView(card);
            return;
        }
        LinearLayout card = Ui.card(act, Ui.CARD_SOFT, Ui.BORDER);
        LinearLayout head = Ui.row(act);
        head.addView(Ui.text(act, "数据更新日志", 13.5f, Ui.INK, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView collapse = Ui.button(act, "收起 ↑", 3);
        collapse.setOnClickListener(v -> {
            showChangelog = false;
            refresh();
        });
        head.addView(collapse);
        card.addView(head);
        if (act.data.changelog.isEmpty()) {
            card.addView(Ui.text(act, "当前数据版本 " + act.data.dataVersion + "（" + act.data.publishedAt + "）", 12f, Ui.TEXT_2, false));
        } else {
            for (AppData.ChangelogEntry ce : act.data.changelog) {
                card.addView(Ui.text(act, ce.version + " · " + ce.date, 13f, Ui.INK, true), lpTop(4));
                for (String c : ce.changes) {
                    TextView line = Ui.text(act, "· " + c, 11.5f, Ui.TEXT_2, false);
                    line.setPadding(0, Ui.dp(act, 3), 0, 0);
                    card.addView(line);
                }
            }
        }
        String dynamicNotes = Updates.lastNotes(act);
        if (!TextUtils.isEmpty(dynamicNotes)) {
            card.addView(Ui.divider(act));
            card.addView(Ui.text(act, "最近一次联网下载的更新说明", 12, Ui.SEAL_TEXT, true));
            card.addView(Ui.text(act, dynamicNotes, 11.5f, Ui.TEXT_2, false), lpTop(3));
        }
        box.addView(card);
    }

    private void buildFooter() {
        TextView feedback = Ui.button(act, "发现数据过期 / 链接打不开？去 GitHub 报错", 1);
        feedback.setOnClickListener(v -> {
            try {
                String url = "https://github.com/badhope/no-money/issues/new?title=" + Uri.encode("数据纠错（Android " + act.data.dataVersion + "）")
                        + "&body=" + Uri.encode("城市：" + act.cityId + "\n条目 / 页面：\n问题描述（哪一句过期、链接打不开或步骤不对）：\n");
                Ui.openUrl(act, url);
            } catch (Exception e) { Toast.makeText(act, "打不开反馈页面", Toast.LENGTH_SHORT).show(); }
        });
        box.addView(feedback);
        box.addView(Ui.space(act, 8));
        TextView foot = Ui.text(act, "本应用只做办事教程、官方入口导航与估算工具：不代办、不代缴、不收任何费用；不保存身份证、工资；所有金额/比例/时限以当地最新官方文件为准。", 10.5f, Ui.TEXT_3, false);
        box.addView(foot);
    }

    private LinearLayout.LayoutParams lpTop(float dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(act, dp);
        return lp;
    }

    private LinearLayout.LayoutParams lpBottom(float dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(act, dp);
        return lp;
    }

    private String currentCityLabel() {
        AppData.City c = act.data.city(act.cityId);
        return c == null || c.label == null || c.label.isEmpty() ? act.cityId : c.label;
    }

    private String currentRoleLabel() {
        String label = act.lastRoleLabel();
        return label == null || label.isEmpty() ? act.role : label;
    }
}
