package com.nomoney.app;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Set;

/** 我的清单：原生 checklist，已办/已懂都存在 SharedPreferences。 */
public class ChecklistScreen {
    private final MainActivity act;
    public final ScrollView view;
    private final LinearLayout box;

    public ChecklistScreen(MainActivity a) {
        act = a;
        view = new ScrollView(a);
        view.setBackgroundColor(Ui.PAPER);
        view.setFillViewport(true);
        box = Ui.column(a);
        box.setPadding(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 16), Ui.dp(a, 28));
        view.addView(box);
        refresh();
    }

    private int doneCountNow(AppData.Guide g) {
        int n = 0;
        for (String id : g.itemIds) if (act.isDone(id)) n++;
        return n;
    }

    public void refresh() {
        box.removeAllViews();
        AppData.Guide g = act.data.guide(act.role);
        String guideKey = AppData.guideKey(act.role);
        Set<String> understood = act.understood(guideKey);
        int done = 0;
        for (String id : g.itemIds) if (act.isDone(id)) done++;

        box.addView(Ui.text(act, "我的清单", 22, Ui.INK, true));
        box.addView(Ui.text(act, g.quickLabel + " · 全部要办事项 · 打勾即存本机、不上传", 12f, Ui.TEXT_3, false));
        box.addView(Ui.space(act, 11));

        LinearLayout summary = Ui.card(act);
        LinearLayout head = Ui.row(act);
        head.addView(Ui.text(act, g.checklistTitle, 15, Ui.INK, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(Ui.text(act, done + " / " + g.itemIds.size() + " 已办", 13, Ui.SEAL_TEXT, true));
        summary.addView(head);
        ProgressBar bar = new ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(Math.max(1, g.itemIds.size()));
        bar.setProgress(done);
        bar.setProgressTintList(ColorStateList.valueOf(Ui.SUCCESS));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(act, 14));
        blp.topMargin = Ui.dp(act, 7);
        summary.addView(bar, blp);
        summary.addView(Ui.space(act, 5));
        summary.addView(Ui.text(act, "已懂 " + understood.size() + " / " + g.lessons.size() + " 条常识（在第一课里点桌面物件或闪卡盖章）", 11.5f, Ui.TEXT_2, false));
        summary.addView(Ui.space(act, 9));
        LinearLayout actions = Ui.row(act);
        TextView saveAll = Ui.button(act, "全部加入我的清单", 0);
        saveAll.setMinHeight(Ui.dp(act, 38));
        saveAll.setPadding(Ui.dp(act, 8), Ui.dp(act, 8), Ui.dp(act, 8), Ui.dp(act, 8));
        saveAll.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                act.saveMany(g.itemIds);
                refresh();
            }
        });
        actions.addView(saveAll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        View gap = new View(act);
        actions.addView(gap, new LinearLayout.LayoutParams(Ui.dp(act, 7), 1));
        TextView share = Ui.button(act, "分享清单", 1);
        share.setMinHeight(Ui.dp(act, 38));
        share.setPadding(Ui.dp(act, 8), Ui.dp(act, 8), Ui.dp(act, 8), Ui.dp(act, 8));
        share.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { Ui.shareText(act, g.checklistTitle, act.shareChecklistText(g)); }
        });
        actions.addView(share, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        summary.addView(actions);
        LinearLayout export = Ui.row(act);
        TextView png = Ui.button(act, "导出清单图片", 1);
        png.setMinHeight(Ui.dp(act, 38));
        png.setPadding(Ui.dp(act, 8), Ui.dp(act, 8), Ui.dp(act, 8), Ui.dp(act, 8));
        png.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                ExportHelper.shareChecklistPng(act, act.data, g.checklistTitle,
                        g.quickLabel + " · 数据核验 " + act.data.dataVersion + " · 已完成 " + doneCountNow(g) + "/" + g.itemIds.size(),
                        g.itemIds, true);
            }
        });
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        elp.topMargin = Ui.dp(act, 6);
        elp.rightMargin = Ui.dp(act, 7);
        export.addView(png, elp);
        TextView pdf = Ui.button(act, "导出清单 PDF", 1);
        pdf.setMinHeight(Ui.dp(act, 38));
        pdf.setPadding(Ui.dp(act, 8), Ui.dp(act, 8), Ui.dp(act, 8), Ui.dp(act, 8));
        pdf.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                ExportHelper.shareChecklistPdf(act, act.data, g.checklistTitle,
                        g.quickLabel + " · 数据核验 " + act.data.dataVersion + " · 已完成 " + doneCountNow(g) + "/" + g.itemIds.size(),
                        g.itemIds, true);
            }
        });
        LinearLayout.LayoutParams plp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        plp2.topMargin = Ui.dp(act, 6);
        export.addView(pdf, plp2);
        summary.addView(export);
        TextView switchRole = Ui.button(act, "去第一课切换身份 / 看教程 →", 3);
        switchRole.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { act.selectTab(1); }
        });
        summary.addView(switchRole);
        box.addView(summary);
        box.addView(Ui.space(act, 14));

        // 阶段分组展示全部可办条目
        for (final AppData.Stage st : g.stages) {
            box.addView(Ui.kicker(act, st.index + " · " + st.shortLabel));
            box.addView(Ui.space(act, 5));
            for (final String id : st.itemIds) {
                AppData.CatalogItem it = act.data.catalog.get(id);
                if (it == null) continue;
                LinearLayout card = Ui.card(act);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.TOP);
                card.setPadding(Ui.dp(act, 11), Ui.dp(act, 10), Ui.dp(act, 10), Ui.dp(act, 10));

                final boolean doneItem = act.isDone(id);
                TextView check = Ui.text(act, doneItem ? "✓" : "○", 15, doneItem ? Color.WHITE : Ui.TEXT_3, true);
                check.setGravity(Gravity.CENTER);
                check.setBackground(Ui.round(doneItem ? Ui.SUCCESS : Ui.CARD, doneItem ? Ui.SUCCESS : Ui.BORDER, 99, act));
                check.setClickable(true);
                check.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        act.setDone(id, !act.isDone(id));
                        refresh();
                    }
                });
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(Ui.dp(act, 30), Ui.dp(act, 30));
                clp.rightMargin = Ui.dp(act, 9);
                card.addView(check, clp);

                LinearLayout copy = Ui.column(act);
                TextView title = Ui.text(act, it.title, 14, Ui.INK, true);
                copy.addView(title);
                if (it.oneLiner != null && !it.oneLiner.isEmpty()) {
                    TextView ol = Ui.text(act, it.oneLiner, 11.5f, Ui.TEXT_3, false);
                    ol.setPadding(0, Ui.dp(act, 2), 0, Ui.dp(act, 2));
                    copy.addView(ol);
                }
                boolean saved = act.isSaved(id);
                TextView state = Ui.text(act, doneItem ? "已办 ✓" : (saved ? "已加入清单 · 点圆圈标记已办" : "未加入 · 点这行看教程并加入"), 10.5f, doneItem ? Ui.SUCCESS : Ui.SEAL_TEXT, false);
                copy.addView(state);
                card.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                card.setClickable(true);
                card.setBackground(Ui.ripple(Ui.round(doneItem ? Ui.SUCCESS_SOFT : Ui.CARD, doneItem ? Ui.SUCCESS : Ui.BORDER, 15, act)));
                card.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        act.setSaved(id);
                        act.openLessonAt(act.role, st.id, id);
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = Ui.dp(act, 7);
                box.addView(card, lp);
            }
            box.addView(Ui.space(act, 8));
        }

        // 已懂清单
        box.addView(Ui.kicker(act, "已懂常识 · " + g.quickLabel));
        box.addView(Ui.space(act, 6));
        LinearLayout undCard = Ui.card(act);
        int undCount = 0;
        for (AppData.Lesson l : g.lessons) {
            boolean u = understood.contains(l.id);
            if (u) undCount++;
            TextView line = Ui.text(act, (u ? "✓ " : "○ ") + l.index + " " + l.tag + " · " + l.title, 12f, u ? Ui.SUCCESS : Ui.TEXT_3, false);
            line.setPadding(0, Ui.dp(act, 4), 0, Ui.dp(act, 4));
            undCard.addView(line);
        }
        if (undCount == 0) {
            box.addView(Ui.text(act, "还没盖过章：去第一课点桌面物件或闪卡，点「我看懂了 · 盖章」。", 11.5f, Ui.TEXT_3, false));
        }
        box.addView(undCard);
    }
}
