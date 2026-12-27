package com.nomoney.app;

import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/** 情景办事包详情：一个处境下的先后顺序、一键加入清单、设提醒、导出与跳对应教程。 */
public class ScenarioDetailScreen {
    private final MainActivity act;
    public final ScrollView view;
    private final LinearLayout box;
    private final AppData.Scenario sc;
    private LinearLayout listBox;
    private TextView progressText;

    public ScenarioDetailScreen(MainActivity a, String scenarioId) {
        act = a;
        sc = a.data.scenario(scenarioId);
        view = new ScrollView(a);
        view.setBackgroundColor(Ui.PAPER);
        view.setFillViewport(true);
        box = Ui.column(a);
        box.setPadding(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 14), Ui.dp(a, 32));
        view.addView(box);
        build();
    }

    private void build() {
        TextView back = Ui.button(act, "← 返回工具", 3);
        back.setOnClickListener(v -> act.closeOverlay());
        box.addView(back);
        box.addView(Ui.space(act, 4));
        if (sc == null) {
            box.addView(Ui.text(act, "这个情景包不存在", 18, Ui.INK, true));
            return;
        }
        box.addView(Ui.kicker(act, sc.kicker));
        box.addView(Ui.space(act, 4));
        box.addView(Ui.text(act, sc.title, 24, Ui.INK, true));
        box.addView(Ui.space(act, 4));
        box.addView(Ui.text(act, sc.subtitle, 13f, Ui.TEXT_2, false));
        TextView roles = Ui.text(act, "适合：" + sc.roles, 11f, Ui.SEAL_TEXT, false);
        roles.setBackground(Ui.round(Ui.SEAL_SOFT, 0, 99, act));
        roles.setPadding(Ui.dp(act, 9), Ui.dp(act, 3), Ui.dp(act, 9), Ui.dp(act, 3));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(act, 7);
        box.addView(roles, rlp);
        box.addView(Ui.space(act, 11));

        LinearLayout sum = Ui.card(act);
        progressText = Ui.text(act, "", 12.5f, Ui.INK, true);
        sum.addView(progressText);
        sum.addView(Ui.text(act, "按顺序办，不必一次全办完；点条目可看步骤、材料、时限和官方入口。", 11.5f, Ui.TEXT_2, false), lpTop(4));
        LinearLayout actRow = Ui.row(act);
        TextView addAll = Ui.button(act, "全部加入我的清单", 0);
        addAll.setMinHeight(Ui.dp(act, 38));
        addAll.setPadding(Ui.dp(act, 7), Ui.dp(act, 7), Ui.dp(act, 7), Ui.dp(act, 7));
        addAll.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        addAll.setOnClickListener(v -> {
            List<String> ids = itemIds();
            act.saveMany(ids);
            Toast.makeText(act, "已把 " + ids.size() + " 件加入我的清单", Toast.LENGTH_SHORT).show();
            rebuildList();
        });
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        alp.topMargin = Ui.dp(act, 8);
        alp.rightMargin = Ui.dp(act, 5);
        actRow.addView(addAll, alp);
        TextView png = Ui.button(act, "导出图片", 1);
        png.setMinHeight(Ui.dp(act, 38));
        png.setPadding(Ui.dp(act, 6), Ui.dp(act, 7), Ui.dp(act, 6), Ui.dp(act, 7));
        png.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        png.setOnClickListener(v -> ExportHelper.shareChecklistPng(act, act.data, sc.title, sc.subtitle + " · 数据核验 " + act.data.dataVersion, itemIds(), true));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.75f);
        plp.topMargin = Ui.dp(act, 8);
        plp.rightMargin = Ui.dp(act, 5);
        actRow.addView(png, plp);
        TextView pdf = Ui.button(act, "PDF", 1);
        pdf.setMinHeight(Ui.dp(act, 38));
        pdf.setPadding(Ui.dp(act, 6), Ui.dp(act, 7), Ui.dp(act, 6), Ui.dp(act, 7));
        pdf.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        pdf.setOnClickListener(v -> ExportHelper.shareChecklistPdf(act, act.data, sc.title, sc.subtitle + " · 数据核验 " + act.data.dataVersion, itemIds(), true));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.55f);
        dlp.topMargin = Ui.dp(act, 8);
        actRow.addView(pdf, dlp);
        sum.addView(actRow);
        box.addView(sum);
        box.addView(Ui.space(act, 10));
        listBox = Ui.column(act);
        box.addView(listBox);
        rebuildList();
    }

    private List<String> itemIds() {
        List<String> ids = new ArrayList<>();
        if (sc != null) for (AppData.ScenarioItem it : sc.items) ids.add(it.id);
        return ids;
    }

    private void rebuildList() {
        listBox.removeAllViews();
        if (sc == null) return;
        int done = 0, saved = 0;
        for (AppData.ScenarioItem si : sc.items) {
            if (act.isDone(si.id)) done++;
            if (act.isSaved(si.id)) saved++;
        }
        progressText.setText("共 " + sc.items.size() + " 件 · 已加入 " + saved + " · 已办 " + done);
        int index = 0;
        for (final AppData.ScenarioItem si : sc.items) {
            index++;
            final AppData.CatalogItem it = act.data.catalog.get(si.id);
            if (it == null) continue;
            final boolean isDone = act.isDone(si.id);
            boolean isSaved = act.isSaved(si.id);
            LinearLayout card = Ui.card(act, isDone ? Ui.SUCCESS_SOFT : Ui.CARD, isDone ? Ui.SUCCESS : Ui.BORDER);
            card.setPadding(Ui.dp(act, 11), Ui.dp(act, 10), Ui.dp(act, 11), Ui.dp(act, 10));
            LinearLayout top = Ui.row(act);
            top.setGravity(Gravity.TOP);
            TextView num = Ui.text(act, String.valueOf(index), 12, isDone ? android.graphics.Color.WHITE : Ui.SEAL_TEXT, true);
            num.setGravity(Gravity.CENTER);
            num.setBackground(Ui.round(isDone ? Ui.SUCCESS : Ui.SEAL_SOFT, 0, 99, act));
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(Ui.dp(act, 27), Ui.dp(act, 27));
            nlp.rightMargin = Ui.dp(act, 8);
            top.addView(num, nlp);
            LinearLayout copy = Ui.column(act);
            TextView when = Ui.text(act, si.when, 10.5f, Ui.SEAL_TEXT, false);
            when.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            copy.addView(when);
            TextView title = Ui.text(act, it.title, 15, Ui.INK, true);
            writeStrike(title, isDone);
            title.setPadding(0, Ui.dp(act, 2), 0, 0);
            copy.addView(title);
            if (it.oneLiner != null && !it.oneLiner.isEmpty()) {
                TextView ol = Ui.text(act, it.oneLiner, 11.5f, Ui.TEXT_3, false);
                ol.setPadding(0, Ui.dp(act, 2), 0, 0);
                copy.addView(ol);
            }
            String meta = ("L2".equals(it.level) ? "L2 可办" : "L1 常识") + " · 核验 " + it.lastVerified + (isSaved ? " · 已加入清单" : "");
            TextView mt = Ui.text(act, meta, 10f, Ui.TEXT_3, false);
            mt.setPadding(0, Ui.dp(act, 3), 0, 0);
            copy.addView(mt);
            top.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(top);
            LinearLayout row = Ui.row(act);
            LinearLayout.LayoutParams rowlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowlp.topMargin = Ui.dp(act, 7);
            TextView check = Ui.button(act, isDone ? "已办 ✓（点取消）" : "标记已办", isDone ? 2 : 1);
            check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            check.setMinHeight(Ui.dp(act, 36));
            check.setPadding(Ui.dp(act, 6), Ui.dp(act, 6), Ui.dp(act, 6), Ui.dp(act, 6));
            check.setOnClickListener(v -> {
                act.setDone(si.id, !act.isDone(si.id));
                rebuildList();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.rightMargin = Ui.dp(act, 5);
            row.addView(check, clp);
            TextView remind = Ui.button(act, "设提醒", 1);
            remind.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            remind.setMinHeight(Ui.dp(act, 36));
            remind.setPadding(Ui.dp(act, 6), Ui.dp(act, 6), Ui.dp(act, 6), Ui.dp(act, 6));
            remind.setOnClickListener(v -> openReminderDialog(it));
            LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f);
            rlp2.rightMargin = Ui.dp(act, 5);
            row.addView(remind, rlp2);
            TextView open = Ui.button(act, "看教程 →", 1);
            open.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            open.setMinHeight(Ui.dp(act, 36));
            open.setPadding(Ui.dp(act, 6), Ui.dp(act, 6), Ui.dp(act, 6), Ui.dp(act, 6));
            open.setOnClickListener(v -> openItem(si.id));
            row.addView(open, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));
            card.addView(row, rowlp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Ui.dp(act, 8);
            listBox.addView(card, lp);
        }
    }

    private void writeStrike(TextView v, boolean strike) {
        if (strike) v.setPaintFlags(v.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        else v.setPaintFlags(v.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
    }

    private void openItem(String itemId) {
        for (java.util.Map.Entry<String, AppData.Guide> e : act.data.guides.entrySet()) {
            AppData.Stage st = e.getValue().stageOfItem(itemId);
            if (st != null) {
                String guideKey = e.getKey();
                String roleId = "graduate".equals(guideKey) ? "new-grad" : guideKey;
                act.openLessonAt(roleId, st.id, itemId);
                return;
            }
        }
        Toast.makeText(act, "没有找到对应教程", Toast.LENGTH_SHORT).show();
    }

    private void openReminderDialog(final AppData.CatalogItem it) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.add(java.util.Calendar.DAY_OF_YEAR, 1);
        new android.app.DatePickerDialog(act, (view, year, month, dayOfMonth) -> {
            java.util.Calendar t = java.util.Calendar.getInstance();
            t.set(year, month, dayOfMonth, 9, 0, 0);
            t.set(java.util.Calendar.MILLISECOND, 0);
            if (t.getTimeInMillis() <= System.currentTimeMillis()) {
                Toast.makeText(act, "这个时间已经过了，请选今天以后", Toast.LENGTH_SHORT).show();
                return;
            }
            Reminders.add(act, it.title, it.oneLiner == null ? "" : it.oneLiner, t.getTimeInMillis(), it.id, act.role);
            act.ensureNotificationPermission();
            Toast.makeText(act, "已设提醒：" + Reminders.format(t.getTimeInMillis()) + "（可在 工具 → 我的提醒 查看）", Toast.LENGTH_LONG).show();
        }, c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH)).show();
    }

    private LinearLayout.LayoutParams lpTop(float dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(act, dp);
        return lp;
    }
}
