package com.nomoney.app;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** 第一课（全原生）：身份切换、纸墨办事桌、常识闪卡、分步清单、FAQ、本机盖章/已办。 */
public class LessonScreen {
    private final MainActivity act;
    public final ScrollView view;
    private final LinearLayout box;

    private String roleId;
    private String guideKey;
    private AppData.Guide g;
    private String activeLessonId = "";
    private String activeStageId = "";
    private String expandedItemId = "";
    private int expandedFaq = -1;

    private PaperDeskView desk;
    private LinearLayout deskPanelBox;
    private LinearLayout deskLegendBox;
    private LinearLayout lessonListBox;
    private LinearLayout stageChipsBox;
    private LinearLayout stageBox;
    private LinearLayout faqBox;
    private LinearLayout mapListBox;
    private LinearLayout nextBox;
    private TextView mapCountText;
    private ProgressBar progressBar;
    private final List<PaperDeskView.DeskItem> deskItems = new ArrayList<>();

    public LessonScreen(MainActivity a) {
        act = a;
        roleId = a.role;
        guideKey = AppData.guideKey(roleId);
        g = a.data.guide(roleId);
        if (g.lessons.isEmpty()) {
            activeLessonId = "";
        } else {
            activeLessonId = g.lessons.get(0).id;
        }
        activeStageId = g.stages.isEmpty() ? "" : g.stages.get(0).id;
        if (!a.pendingStageId.isEmpty()) {
            activeStageId = a.pendingStageId;
            expandedItemId = a.pendingItemId;
        }
        if (!a.pendingLessonId.isEmpty() && g.lesson(a.pendingLessonId) != null) {
            activeLessonId = a.pendingLessonId;
        }
        view = new ScrollView(a);
        view.setBackgroundColor(Ui.PAPER);
        view.setFillViewport(true);
        box = Ui.column(a);
        box.setPadding(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 14), Ui.dp(a, 30));
        view.addView(box);
        buildAll();
        boolean jumpStage = !a.pendingStageId.isEmpty();
        a.pendingStageId = "";
        a.pendingItemId = "";
        a.pendingLessonId = "";
        if (jumpStage) {
            scrollToChildDelayed(stageChipsBox);
        }
    }

    public void onShown() {
        // 从别的页签回来：刷新本机状态
        updateAllInPlace();
    }

    private void loadRole(String newRole) {
        if (newRole.equals(roleId)) return;
        act.setRole(newRole);
        roleId = newRole;
        guideKey = AppData.guideKey(roleId);
        g = act.data.guide(roleId);
        activeLessonId = g.lessons.isEmpty() ? "" : g.lessons.get(0).id;
        activeStageId = g.stages.isEmpty() ? "" : g.stages.get(0).id;
        expandedItemId = "";
        expandedFaq = -1;
        buildAll();
        view.scrollTo(0, 0);
    }

    private void buildAll() {
        box.removeAllViews();
        buildHeader();
        buildRoleSwitcher();
        buildHero();
        buildDeskSection();
        buildLessonSection();
        buildStepsSection();
        buildFaqSection();
        buildFooter();
    }

    private void updateAllInPlace() {
        syncDeskItems();
        if (desk != null) desk.setItems(deskItems);
        updateHero();
        updateDeskPanel();
        updateLessonList();
        updateStage();
        updateFaq();
    }

    // ---------------- 顶部与身份切换 ----------------

    private void buildHeader() {
        LinearLayout row = Ui.row(act);
        row.addView(Ui.text(act, "第一课", 22, Ui.INK, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView read = Ui.button(act, "🔊 朗读本页", 1);
        read.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        read.setMinHeight(Ui.dp(act, 34));
        read.setPadding(Ui.dp(act, 10), Ui.dp(act, 6), Ui.dp(act, 10), Ui.dp(act, 6));
        read.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { act.speak(buildReadText()); }
        });
        row.addView(read);
        box.addView(row);
        box.addView(Ui.text(act, "按你现在是谁来教：先懂该懂的，再照着办。", 12f, Ui.TEXT_3, false));
        box.addView(Ui.space(act, 10));
    }

    private String buildReadText() {
        StringBuilder sb = new StringBuilder();
        AppData.Lesson l = g.lesson(activeLessonId);
        if (l != null) {
            sb.append(l.title).append("。").append(l.plain).append(" 记住：").append(l.remember).append("。");
        }
        AppData.Stage st = g.stage(activeStageId);
        if (st != null) {
            sb.append(" 第").append(st.index).append("步，").append(st.shortLabel).append("。").append(st.lede).append(" 先记住：").append(st.tip).append("。");
            for (String id : st.itemIds) {
                AppData.CatalogItem it = act.data.catalog.get(id);
                if (it != null) sb.append(" ").append(it.title).append("。");
            }
        }
        sb.append(" 可以在「没钱」第一课里继续查看步骤。");
        return sb.toString();
    }

    private void buildRoleSwitcher() {
        HorizontalScrollView hs = new HorizontalScrollView(act);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = Ui.row(act);
        TextView lead = Ui.text(act, "你现在是：", 11.5f, Ui.TEXT_3, false);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.rightMargin = Ui.dp(act, 7);
        row.addView(lead, llp);
        for (final AppData.RoleCard c : act.data.cards) {
            TextView pill = Ui.pill(act, c.quickLabel, c.id.equals(roleId));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = Ui.dp(act, 6);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { loadRole(c.id); }
            });
            row.addView(pill, lp);
        }
        hs.addView(row);
        box.addView(hs);
        box.addView(Ui.space(act, 10));
    }

    // ---------------- Hero + 路线 ----------------

    private void buildHero() {
        LinearLayout card = Ui.card(act, Ui.CARD, Ui.BORDER);
        card.setPadding(Ui.dp(act, 16), Ui.dp(act, 15), Ui.dp(act, 16), Ui.dp(act, 15));
        card.addView(Ui.text(act, g.crumb, 10.5f, Ui.TEXT_3, false));
        card.addView(Ui.space(act, 5));
        card.addView(Ui.styledTitle(act, g.titleLead, g.titleEm, g.titleTail, 23f));
        card.addView(Ui.space(act, 6));
        card.addView(Ui.text(act, g.lede, 12.5f, Ui.TEXT_2, false));
        card.addView(Ui.space(act, 11));

        LinearLayout map = Ui.column(act);
        map.setBackground(Ui.round(Ui.CARD_SOFT, Ui.BORDER, 14, act));
        map.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
        LinearLayout head = Ui.row(act);
        TextView mTitle = Ui.text(act, g.mapTitle, 14, Ui.INK, true);
        head.addView(mTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        mapCountText = Ui.text(act, "", 11.5f, Ui.SEAL_TEXT, false);
        mapCountText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        head.addView(mapCountText);
        map.addView(head);
        progressBar = new ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(1);
        progressBar.setProgressTintList(ColorStateList.valueOf(Ui.SUCCESS));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(act, 12));
        plp.topMargin = Ui.dp(act, 4);
        map.addView(progressBar, plp);
        mapListBox = Ui.column(act);
        map.addView(mapListBox);
        nextBox = Ui.column(act);
        map.addView(nextBox);
        card.addView(map);

        card.addView(Ui.space(act, 8));
        TextView foot = Ui.text(act, g.mapFoot, 10.5f, Ui.TEXT_3, false);
        foot.setGravity(Gravity.CENTER);
        card.addView(foot);
        box.addView(card);
        box.addView(Ui.space(act, 12));
        updateHero();
    }

    private void updateHero() {
        int done = doneCount();
        int total = g.itemIds.size();
        mapCountText.setText(done + " / " + total + " 已办");
        progressBar.setMax(Math.max(1, total));
        progressBar.setProgress(done);
        mapListBox.removeAllViews();
        for (final AppData.Stage st : g.stages) {
            LinearLayout row = Ui.row(act);
            row.setPadding(0, Ui.dp(act, 6), 0, Ui.dp(act, 6));
            row.setClickable(true);
            row.setBackground(Ui.ripple(Ui.round(Color.TRANSPARENT, 0, 8, act)));
            TextView num = Ui.text(act, st.index, 11, Ui.SEAL_TEXT, true);
            num.setGravity(Gravity.CENTER);
            num.setBackground(Ui.round(Ui.CARD, Ui.BORDER, 99, act));
            row.addView(num, new LinearLayout.LayoutParams(Ui.dp(act, 27), Ui.dp(act, 27)));
            LinearLayout copy = Ui.column(act);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.leftMargin = Ui.dp(act, 9);
            copy.addView(Ui.text(act, st.shortLabel, 12.5f, Ui.INK, true));
            copy.addView(Ui.text(act, st.title, 10.5f, Ui.TEXT_3, false));
            row.addView(copy, clp);
            int sd = stageDone(st);
            row.addView(Ui.text(act, sd + "/" + st.itemIds.size(), 10.5f, sd == st.itemIds.size() && sd > 0 ? Ui.SUCCESS : Ui.TEXT_3, false));
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { selectStage(st.id, true); }
            });
            mapListBox.addView(row);
            if (st != g.stages.get(g.stages.size() - 1)) {
                View line = new View(act);
                line.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
                line.setBackgroundColor(Color.parseColor("#eee5d4"));
                mapListBox.addView(line);
            }
        }
        buildNextBox();
    }

    private void buildNextBox() {
        nextBox.removeAllViews();
        AppData.Stage nextStage = null;
        String nextItemId = "";
        for (AppData.Stage st : g.stages) {
            for (String id : st.itemIds) {
                if (!act.isDone(id)) { nextStage = st; nextItemId = id; break; }
            }
            if (nextStage != null) break;
        }
        if (nextStage == null) {
            TextView done = Ui.text(act, "清单已全部办完，凭证记得留好。", 11, Ui.SUCCESS, false);
            done.setPadding(0, Ui.dp(act, 7), 0, Ui.dp(act, 2));
            nextBox.addView(done);
            return;
        }
        final AppData.Stage fs = nextStage;
        AppData.CatalogItem it = act.data.catalog.get(nextItemId);
        String label = "下一步：" + nextStage.shortLabel + " · " + (it == null ? "去办这一件" : it.title) + " →";
        TextView btn = Ui.text(act, label, 11.5f, Ui.INK, false);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btn.setSingleLine(true);
        btn.setEllipsize(android.text.TextUtils.TruncateAt.END);
        btn.setPadding(Ui.dp(act, 10), Ui.dp(act, 8), Ui.dp(act, 10), Ui.dp(act, 8));
        btn.setBackground(Ui.ripple(Ui.round(Ui.SEAL_SOFT, Ui.SEAL_SOFT, 10, act)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(act, 7);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { selectStage(fs.id, true); }
        });
        nextBox.addView(btn, lp);
    }

    private int stageDone(AppData.Stage st) {
        int n = 0;
        for (String id : st.itemIds) if (act.isDone(id)) n++;
        return n;
    }

    private int doneCount() {
        int n = 0;
        for (String id : g.itemIds) if (act.isDone(id)) n++;
        return n;
    }

    // ---------------- 纸墨办事桌 ----------------

    private void syncDeskItems() {
        deskItems.clear();
        java.util.Map<String, String> map = act.data.workbench.get(guideKey);
        if (map == null) map = new java.util.LinkedHashMap<>();
        String[] order = {"card", "contract", "payslip", "folder", "handbook"};
        Set<String> understood = act.understood(guideKey);
        for (String key : order) {
            String lid = map.get(key);
            if (lid == null) continue;
            AppData.Lesson l = g.lesson(lid);
            if (l == null) continue;
            PaperDeskView.DeskItem it = new PaperDeskView.DeskItem();
            it.key = key; it.lessonId = l.id; it.tag = l.tag; it.title = l.title;
            it.understood = understood.contains(l.id);
            deskItems.add(it);
        }
    }

    private PaperDeskView.DeskItem deskItem(String key) {
        for (PaperDeskView.DeskItem it : deskItems) if (it.key.equals(key)) return it;
        return null;
    }

    private PaperDeskView.DeskItem deskItemByLesson(String lessonId) {
        for (PaperDeskView.DeskItem it : deskItems) if (it.lessonId.equals(lessonId)) return it;
        return null;
    }

    private void buildDeskSection() {
        box.addView(Ui.kicker(act, "第一课 · 办事桌"));
        box.addView(Ui.space(act, 3));
        box.addView(Ui.styledTitle(act, "桌上有五件东西，", "拿起来看就懂了", "。", 20f));
        box.addView(Ui.space(act, 3));
        box.addView(Ui.text(act, "原生纸墨办事桌：拖动纸张，点社保卡 / 合同纸 / 工资条 / 档案袋 / 手册换一条常识；把黄铜印章拖到纸上，盖个「已懂」章。", 11.5f, Ui.TEXT_2, false));
        box.addView(Ui.space(act, 8));
        // 每次重建页面都新建 Canvas 桌：旧桌 detach 时释放贴图，新桌重新加载，避免复用已回收 Bitmap / 旧 parent
        desk = new PaperDeskView(act);
        desk.setListener(new PaperDeskView.Listener() {
            @Override public void onDeskSelect(String key, String lessonId) {
                activeLessonId = lessonId;
                updateDeskPanel();
                updateLessonList();
            }
            @Override public void onDeskStamp(String key, String lessonId) {
                act.setUnderstood(guideKey, lessonId, true);
                updateDeskPanel();
                updateLessonList();
            }
        });
        syncDeskItems();
        desk.setItems(deskItems);
        LinearLayout frame = Ui.column(act);
        frame.setBackground(Ui.round(Color.parseColor("#241a12"), Color.parseColor("#3a2c20"), 16, act));
        frame.setPadding(Ui.dp(act, 1), Ui.dp(act, 1), Ui.dp(act, 1), Ui.dp(act, 1));
        frame.addView(desk, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(act, 330)));
        box.addView(frame);
        box.addView(Ui.space(act, 7));
        deskLegendBox = Ui.column(act);
        box.addView(deskLegendBox);
        box.addView(Ui.space(act, 7));
        deskPanelBox = Ui.column(act);
        box.addView(deskPanelBox);
        updateDeskPanel();
        box.addView(Ui.space(act, 14));
    }

    private void updateDeskPanel() {
        if (desk == null) return;
        PaperDeskView.DeskItem active = deskItemByLesson(activeLessonId);
        desk.setActiveKey(active == null ? "" : active.key);

        // 图例
        deskLegendBox.removeAllViews();
        HorizontalScrollView hs = new HorizontalScrollView(act);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout legRow = Ui.row(act);
        for (final PaperDeskView.DeskItem it : deskItems) {
            boolean isActive = active != null && active.key.equals(it.key);
            String label = it.tag + (it.understood ? " ✓" : "");
            TextView chip = Ui.text(act, label, 11, isActive ? Color.WHITE : (it.understood ? Ui.SUCCESS : Ui.TEXT_2), false);
            chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            chip.setPadding(Ui.dp(act, 10), Ui.dp(act, 5), Ui.dp(act, 10), Ui.dp(act, 5));
            chip.setBackground(Ui.ripple(Ui.round(isActive ? Ui.SEAL : (it.understood ? Ui.SUCCESS_SOFT : Ui.CARD), isActive ? Ui.SEAL : (it.understood ? Ui.SUCCESS : Ui.BORDER), 99, act)));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = Ui.dp(act, 6);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    activeLessonId = it.lessonId;
                    updateDeskPanel();
                    updateLessonList();
                }
            });
            legRow.addView(chip, clp);
        }
        hs.addView(legRow);
        deskLegendBox.addView(hs);

        // 当前面板
        deskPanelBox.removeAllViews();
        LinearLayout panel = Ui.card(act, Ui.CARD, Ui.BORDER);
        if (active == null) {
            panel.addView(Ui.kicker(act, "桌外常识"));
            TextView t = Ui.text(act, "这条常识在下方闪卡里。", 16, Ui.INK, true);
            t.setPadding(0, Ui.dp(act, 5), 0, 0);
            panel.addView(t);
            panel.addView(Ui.text(act, "桌上的五件是精选：点桌上的物件，或点上面五个小标签拿起来看。", 12f, Ui.TEXT_2, false));
            deskPanelBox.addView(panel);
            return;
        }
        AppData.Lesson lesson = g.lesson(active.lessonId);
        if (lesson == null) return;
        panel.addView(Ui.text(act, "当前拿起 · " + lesson.tag, 10.5f, Ui.SEAL_TEXT, false));
        TextView title = Ui.text(act, lesson.title, 18, Ui.INK, true);
        title.setPadding(0, Ui.dp(act, 4), 0, Ui.dp(act, 4));
        panel.addView(title);
        panel.addView(Ui.text(act, lesson.plain, 12.5f, Ui.TEXT_2, false));
        panel.addView(Ui.space(act, 9));
        LinearLayout actions = Ui.row(act);
        TextView stampBtn = Ui.button(act, active.understood ? "已盖章 ✓ 再盖一次" : "我看懂了 · 盖章", active.understood ? 2 : 0);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blp.rightMargin = Ui.dp(act, 7);
        stampBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!act.isUnderstood(guideKey, active.lessonId)) {
                    act.setUnderstood(guideKey, active.lessonId, true);
                    active.understood = true;
                    desk.syncUnderstood(active.key, true);
                    desk.playStamp(active.key);
                    updateDeskPanel();
                    updateLessonList();
                } else {
                    desk.playStamp(active.key);
                }
            }
        });
        actions.addView(stampBtn, blp);
        TextView openBtn = Ui.button(act, "看完整解释 ↓", 1);
        openBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { scrollToChildDelayed(lessonListBox); }
        });
        actions.addView(openBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(actions);
        if (active.understood) {
            TextView undo = Ui.button(act, "撤销这枚「已懂」章", 3);
            undo.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    act.setUnderstood(guideKey, active.lessonId, false);
                    active.understood = false;
                    desk.syncUnderstood(active.key, false);
                    updateDeskPanel();
                    updateLessonList();
                }
            });
            panel.addView(undo);
        }
        deskPanelBox.addView(panel);
    }

    // ---------------- 常识闪卡 ----------------

    private void buildLessonSection() {
        box.addView(Ui.kicker(act, g.lessonsKicker.isEmpty() ? "该懂的" : g.lessonsKicker));
        box.addView(Ui.space(act, 3));
        box.addView(Ui.styledTitle(act, "先懂这 " + g.lessons.size() + " 件事，", g.lessonsTitleEm, "。", 20f));
        if (!g.lessonsLede.isEmpty()) {
            box.addView(Ui.space(act, 3));
            box.addView(Ui.text(act, g.lessonsLede, 11.5f, Ui.TEXT_2, false));
        }
        box.addView(Ui.space(act, 8));
        lessonListBox = Ui.column(act);
        box.addView(lessonListBox);
        updateLessonList();
        box.addView(Ui.space(act, 14));
    }

    private void updateLessonList() {
        if (lessonListBox == null) return;
        lessonListBox.removeAllViews();
        final Set<String> understood = act.understood(guideKey);
        for (final AppData.Lesson l : g.lessons) {
            boolean active = l.id.equals(activeLessonId);
            boolean und = understood.contains(l.id);
            LinearLayout card = Ui.card(act, active ? Ui.CARD : Ui.CARD, active ? Ui.SEAL : Ui.BORDER);
            if (active) card.setElevation(Ui.dp(act, 3));
            final boolean isActive = active;
            card.setClickable(true);
            card.setBackground(Ui.ripple(Ui.round(Ui.CARD, active ? Ui.SEAL : Ui.BORDER, 16, act)));
            LinearLayout top = Ui.row(act);
            TextView num = Ui.text(act, l.index, 11, active ? Color.WHITE : Ui.SEAL_TEXT, true);
            num.setGravity(Gravity.CENTER);
            num.setBackground(Ui.round(active ? Ui.SEAL : Ui.CARD_SOFT, active ? Ui.SEAL : Ui.BORDER, 99, act));
            top.addView(num, new LinearLayout.LayoutParams(Ui.dp(act, 27), Ui.dp(act, 27)));
            View flex = new View(act);
            top.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));
            if (und) {
                TextView badge = Ui.text(act, "已懂", 9.5f, Color.WHITE, false);
                badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                badge.setBackground(Ui.round(Ui.SEAL, 0, 99, act));
                badge.setPadding(Ui.dp(act, 6), Ui.dp(act, 1), Ui.dp(act, 6), Ui.dp(act, 1));
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.rightMargin = Ui.dp(act, 5);
                top.addView(badge, blp);
            }
            TextView tag = Ui.text(act, l.tag, 10, Ui.SEAL_TEXT, false);
            tag.setBackground(Ui.round(Ui.SEAL_SOFT, 0, 99, act));
            tag.setPadding(Ui.dp(act, 7), Ui.dp(act, 2), Ui.dp(act, 7), Ui.dp(act, 2));
            top.addView(tag);
            card.addView(top);
            TextView title = Ui.text(act, l.title, 16, Ui.INK, true);
            title.setPadding(0, Ui.dp(act, 6), 0, Ui.dp(act, 2));
            card.addView(title);
            TextView hook = Ui.text(act, l.plain, 11.5f, Ui.TEXT_3, false);
            if (!active) {
                hook.setMaxLines(2);
                hook.setEllipsize(android.text.TextUtils.TruncateAt.END);
            }
            card.addView(hook);
            if (!active) {
                TextView openHint = Ui.text(act, "点开看 ↓", 10.5f, Ui.SEAL_TEXT, false);
                openHint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                hlp.topMargin = Ui.dp(act, 5);
                card.addView(openHint, hlp);
                card.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        activeLessonId = l.id;
                        updateDeskPanel();
                        updateLessonList();
                    }
                });
            } else {
                // 记住句
                TextView remember = Ui.text(act, "记住：" + l.remember, 12f, Ui.INK, false);
                remember.setBackground(Ui.round(Ui.CARD_SOFT, 0, 10, act));
                remember.setPadding(Ui.dp(act, 10), Ui.dp(act, 8), Ui.dp(act, 10), Ui.dp(act, 8));
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.topMargin = Ui.dp(act, 8);
                card.addView(remember, rlp);
                // 细节
                if (!l.details.isEmpty()) {
                    card.addView(Ui.divider(act));
                    card.addView(Ui.text(act, "多知道一点", 12, Ui.SEAL_TEXT, true));
                    for (String d : l.details) {
                        TextView line = Ui.text(act, "· " + d, 11.5f, Ui.TEXT_2, false);
                        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        dlp.topMargin = Ui.dp(act, 4);
                        card.addView(line, dlp);
                    }
                }
                // 操作
                card.addView(Ui.space(act, 9));
                LinearLayout actions = Ui.row(act);
                TextView stamp = Ui.button(act, und ? "已懂 ✓" : "我看懂了 · 盖章", und ? 2 : 0);
                stamp.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        toggleUnderstood(l.id);
                    }
                });
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                slp.rightMargin = Ui.dp(act, 6);
                actions.addView(stamp, slp);
                if (l.itemId != null && !l.itemId.isEmpty()) {
                    TextView go = Ui.button(act, "看对应教程 ↓", 1);
                    go.setPadding(Ui.dp(act, 9), Ui.dp(act, 9), Ui.dp(act, 9), Ui.dp(act, 9));
                    go.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) { goLessonItem(l.itemId); }
                    });
                    actions.addView(go);
                }
                card.addView(actions);
                if (und) {
                    TextView undo = Ui.button(act, "撤销这枚「已懂」章", 3);
                    undo.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) { toggleUnderstood(l.id); }
                    });
                    LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    ulp.topMargin = Ui.dp(act, 2);
                    card.addView(undo, ulp);
                }
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Ui.dp(act, 8);
            lessonListBox.addView(card, lp);
        }
    }

    private void toggleUnderstood(String lessonId) {
        boolean now = !act.isUnderstood(guideKey, lessonId);
        act.setUnderstood(guideKey, lessonId, now);
        PaperDeskView.DeskItem di = deskItemByLesson(lessonId);
        if (di != null) {
            di.understood = now;
            if (desk != null) {
                desk.syncUnderstood(di.key, now);
                if (now) desk.playStamp(di.key);
            }
        }
        updateDeskPanel();
        updateLessonList();
    }

    // ---------------- 分步清单 ----------------

    private void buildStepsSection() {
        box.addView(Ui.kicker(act, "要办的"));
        box.addView(Ui.space(act, 3));
        box.addView(Ui.styledTitle(act, g.stepsTitleLead, g.stepsTitleEm, "。", 20f));
        if (!g.stepsLede.isEmpty()) {
            box.addView(Ui.space(act, 3));
            box.addView(Ui.text(act, g.stepsLede, 11.5f, Ui.TEXT_2, false));
        }
        box.addView(Ui.space(act, 8));
        stageChipsBox = Ui.column(act);
        box.addView(stageChipsBox);
        box.addView(Ui.space(act, 8));
        stageBox = Ui.column(act);
        box.addView(stageBox);
        box.addView(Ui.space(act, 14));
        rebuildStageChips();
        updateStage();
    }

    private void rebuildStageChips() {
        if (stageChipsBox == null) return;
        stageChipsBox.removeAllViews();
        HorizontalScrollView hs = new HorizontalScrollView(act);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = Ui.row(act);
        for (final AppData.Stage st : g.stages) {
            boolean active = st.id.equals(activeStageId);
            int sd = stageDone(st);
            boolean done = sd == st.itemIds.size() && sd > 0;
            String label = st.index + " " + st.shortLabel + "  " + sd + "/" + st.itemIds.size();
            TextView chip = Ui.text(act, label, 11.5f, active ? Ui.INK : (done ? Ui.SUCCESS : Ui.TEXT_2), false);
            chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            chip.setPadding(Ui.dp(act, 11), Ui.dp(act, 8), Ui.dp(act, 11), Ui.dp(act, 8));
            chip.setBackground(Ui.ripple(Ui.round(active ? Ui.CARD_SOFT : (done ? Ui.SUCCESS_SOFT : Ui.CARD), active ? Ui.SEAL : (done ? Ui.SUCCESS : Ui.BORDER), 11, act)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = Ui.dp(act, 6);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { selectStage(st.id, false); }
            });
            row.addView(chip, lp);
        }
        hs.addView(row);
        stageChipsBox.addView(hs);
    }

    private void selectStage(String stageId, boolean scroll) {
        activeStageId = stageId;
        rebuildStageChips();
        updateStage();
        if (scroll) scrollToChildDelayed(stageChipsBox);
    }

    private void updateStage() {
        if (stageBox == null) return;
        stageBox.removeAllViews();
        AppData.Stage st = g.stage(activeStageId);
        if (st == null) return;
        LinearLayout card = Ui.card(act, Ui.CARD, Ui.BORDER);
        LinearLayout top = Ui.row(act);
        top.setGravity(Gravity.TOP);
        TextView idx = Ui.text(act, st.index, 28, Ui.SEAL, true);
        idx.setTypeface(Typeface.create("serif", Typeface.BOLD_ITALIC));
        top.addView(idx);
        LinearLayout copy = Ui.column(act);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = Ui.dp(act, 9);
        copy.addView(Ui.text(act, st.kicker, 10.5f, Ui.TEXT_3, false));
        copy.addView(Ui.text(act, st.title, 19, Ui.INK, true));
        top.addView(copy, clp);
        card.addView(top);
        card.addView(Ui.space(act, 4));
        card.addView(Ui.text(act, st.lede, 12.5f, Ui.TEXT_2, false));
        card.addView(Ui.space(act, 7));
        TextView tip = Ui.text(act, "先记住：" + st.tip, 11.5f, Ui.INK, false);
        tip.setBackground(Ui.round(Ui.CARD_SOFT, 0, 10, act));
        tip.setPadding(Ui.dp(act, 9), Ui.dp(act, 7), Ui.dp(act, 9), Ui.dp(act, 7));
        card.addView(tip);
        card.addView(Ui.space(act, 8));
        LinearLayout tools = Ui.row(act);
        TextView saveAll = Ui.button(act, "全部加入我的清单", 1);
        saveAll.setPadding(Ui.dp(act, 10), Ui.dp(act, 7), Ui.dp(act, 10), Ui.dp(act, 7));
        saveAll.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                act.saveMany(g.itemIds);
                Toast.makeText(act, "已把 " + g.itemIds.size() + " 件加入我的清单，下次打开还在", Toast.LENGTH_SHORT).show();
                updateStage();
            }
        });
        tools.addView(saveAll);
        View flex = new View(act);
        tools.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));
        tools.addView(Ui.text(act, "已办 " + stageDone(st) + " / " + st.itemIds.size(), 11.5f, Ui.TEXT_3, false));
        card.addView(tools);
        card.addView(Ui.divider(act));

        for (String itemId : st.itemIds) {
            AppData.CatalogItem it = act.data.catalog.get(itemId);
            if (it == null) continue;
            card.addView(buildItemCard(it, st), wrapTop(act, 8));
        }

        // 上一阶段 / 下一阶段
        int idxStage = g.stages.indexOf(st);
        LinearLayout nav = Ui.row(act);
        if (idxStage > 0) {
            final AppData.Stage prev = g.stages.get(idxStage - 1);
            TextView b = Ui.button(act, "← 上一阶段：" + prev.shortLabel, 1);
            b.setPadding(Ui.dp(act, 9), Ui.dp(act, 7), Ui.dp(act, 9), Ui.dp(act, 7));
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { selectStage(prev.id, false); }
            });
            nav.addView(b);
        }
        View flex2 = new View(act);
        nav.addView(flex2, new LinearLayout.LayoutParams(0, 1, 1f));
        nav.addView(Ui.text(act, "第 " + st.index + " / " + g.stages.size() + " 步", 10.5f, Ui.TEXT_3, false));
        if (idxStage < g.stages.size() - 1) {
            final AppData.Stage next = g.stages.get(idxStage + 1);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = Ui.dp(act, 6);
            TextView b = Ui.button(act, "下一阶段：" + next.shortLabel + " →", 0);
            b.setPadding(Ui.dp(act, 10), Ui.dp(act, 7), Ui.dp(act, 10), Ui.dp(act, 7));
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { selectStage(next.id, false); }
            });
            nav.addView(b, lp);
        }
        card.addView(nav);
        stageBox.addView(card);
    }

    private LinearLayout.LayoutParams wrapTop(Context c, float dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, dp);
        return lp;
    }

    private LinearLayout buildItemCard(final AppData.CatalogItem it, final AppData.Stage st) {
        final boolean done = act.isDone(it.id);
        final boolean saved = act.isSaved(it.id);
        final boolean expanded = it.id.equals(expandedItemId);
        LinearLayout card = Ui.column(act);
        card.setBackground(Ui.round(done ? Ui.SUCCESS_SOFT : Ui.CARD, done ? Ui.SUCCESS : Ui.BORDER, 13, act));
        card.setPadding(Ui.dp(act, 11), Ui.dp(act, 10), Ui.dp(act, 11), Ui.dp(act, 10));
        LinearLayout head = Ui.row(act);
        head.setGravity(Gravity.TOP);
        LinearLayout copy = Ui.column(act);
        TextView title = Ui.text(act, it.title, 15, Ui.INK, true);
        title.setPaintFlags(title.getPaintFlags() | (done ? android.graphics.Paint.STRIKE_THRU_TEXT_FLAG : 0));
        copy.addView(title);
        if (it.oneLiner != null && !it.oneLiner.isEmpty()) {
            TextView ol = Ui.text(act, it.oneLiner, 11.5f, Ui.TEXT_3, false);
            ol.setPadding(0, Ui.dp(act, 2), 0, 0);
            copy.addView(ol);
        }
        head.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView lv = Ui.text(act, "L2".equals(it.level) ? "L2 可办" : "L1 常识", 9.5f, Ui.TEXT_3, false);
        lv.setBackground(Ui.round(Ui.CARD_SOFT, 0, 99, act));
        lv.setPadding(Ui.dp(act, 6), Ui.dp(act, 2), Ui.dp(act, 6), Ui.dp(act, 2));
        LinearLayout.LayoutParams lvlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lvlp.rightMargin = Ui.dp(act, 5);
        lvlp.leftMargin = Ui.dp(act, 4);
        head.addView(lv, lvlp);
        if (done) {
            TextView db = Ui.text(act, "已办", 10, Color.WHITE, false);
            db.setBackground(Ui.round(Ui.SUCCESS, 0, 99, act));
            db.setPadding(Ui.dp(act, 7), Ui.dp(act, 2), Ui.dp(act, 7), Ui.dp(act, 2));
            head.addView(db);
        } else if (saved) {
            TextView sb = Ui.text(act, "已加入", 10, Ui.SUCCESS, false);
            sb.setBackground(Ui.round(Ui.SUCCESS_SOFT, Ui.SUCCESS, 99, act));
            sb.setPadding(Ui.dp(act, 7), Ui.dp(act, 2), Ui.dp(act, 7), Ui.dp(act, 2));
            head.addView(sb);
        }
        card.addView(head);
        if (expanded) {
            if (!it.whatToDo.isEmpty()) {
                card.addView(Ui.space(act, 7));
                card.addView(Ui.text(act, "怎么办", 11.5f, Ui.SEAL_TEXT, true));
                for (int i = 0; i < it.whatToDo.size(); i++) {
                    TextView line = Ui.text(act, (i + 1) + ". " + it.whatToDo.get(i), 11.5f, Ui.TEXT_2, false);
                    line.setPadding(0, Ui.dp(act, 3), 0, 0);
                    card.addView(line);
                }
            }
            if (!it.whatToGet.isEmpty()) {
                card.addView(Ui.space(act, 6));
                card.addView(Ui.text(act, "可能能拿到", 11.5f, Ui.SEAL_TEXT, true));
                for (String s : it.whatToGet) {
                    TextView line = Ui.text(act, "· " + s, 11.5f, Ui.TEXT_2, false);
                    line.setPadding(0, Ui.dp(act, 3), 0, 0);
                    card.addView(line);
                }
            }
            if (!it.materials.isEmpty()) {
                card.addView(Ui.space(act, 6));
                card.addView(Ui.text(act, "要带的材料", 11.5f, Ui.SEAL_TEXT, true));
                for (String s : it.materials) {
                    TextView line = Ui.text(act, "· " + s, 11.5f, Ui.TEXT_2, false);
                    line.setPadding(0, Ui.dp(act, 3), 0, 0);
                    card.addView(line);
                }
            }
            if (it.whereToGo != null && !it.whereToGo.isEmpty()) {
                card.addView(Ui.space(act, 6));
                card.addView(Ui.text(act, "去哪办：" + it.whereToGo, 11.5f, Ui.TEXT_2, false));
            }
            if (it.deadline != null && !it.deadline.isEmpty()) {
                TextView dl = Ui.text(act, "时限：" + it.deadline, 11.5f, Ui.SEAL_TEXT, false);
                dl.setPadding(0, Ui.dp(act, 4), 0, 0);
                card.addView(dl);
            }
            if (it.caution != null && !it.caution.isEmpty()) {
                TextView cu = Ui.text(act, "注意：" + it.caution, 11.5f, Ui.SEAL_TEXT, false);
                cu.setBackground(Ui.round(Ui.SEAL_SOFT, 0, 8, act));
                cu.setPadding(Ui.dp(act, 8), Ui.dp(act, 6), Ui.dp(act, 8), Ui.dp(act, 6));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.topMargin = Ui.dp(act, 6);
                card.addView(cu, clp);
            }
            if (it.officialUrl != null && !it.officialUrl.isEmpty()) {
                TextView url = Ui.text(act, "打开官方入口 ↗", 12, Ui.SEAL_TEXT, false);
                url.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                url.setPadding(0, Ui.dp(act, 8), 0, Ui.dp(act, 2));
                url.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { Ui.openUrl(act, it.officialUrl); }
                });
                card.addView(url);
            }
            if (it.lastVerified != null && !it.lastVerified.isEmpty()) {
                card.addView(Ui.text(act, "核验：" + it.lastVerified + " · 具体以当地最新文件为准", 10f, Ui.TEXT_3, false));
            }
        }
        // 操作按钮
        LinearLayout actions = Ui.row(act);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = Ui.dp(act, 8);
        TextView saveBtn = Ui.button(act, saved ? "已加入清单" : "加入清单", 1);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        saveBtn.setMinHeight(Ui.dp(act, 36));
        saveBtn.setPadding(Ui.dp(act, 6), Ui.dp(act, 7), Ui.dp(act, 6), Ui.dp(act, 7));
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                act.setSaved(it.id);
                Toast.makeText(act, "已加入我的清单", Toast.LENGTH_SHORT).show();
                updateStage();
            }
        });
        final LinearLayout.LayoutParams third = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.85f);
        third.rightMargin = Ui.dp(act, 5);
        actions.addView(saveBtn, third);

        TextView doneBtn = Ui.button(act, done ? "已办 ✓" : "标记已办", done ? 2 : 1);
        doneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        doneBtn.setMinHeight(Ui.dp(act, 36));
        doneBtn.setPadding(Ui.dp(act, 5), Ui.dp(act, 7), Ui.dp(act, 5), Ui.dp(act, 7));
        doneBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                act.setDone(it.id, !act.isDone(it.id));
                updateStage();
                updateHero();
                rebuildStageChips();
            }
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.85f);
        dlp.rightMargin = Ui.dp(act, 5);
        actions.addView(doneBtn, dlp);

        TextView detailBtn = Ui.button(act, expanded ? "收起 ↑" : "看步骤 ↓", 1);
        detailBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        detailBtn.setMinHeight(Ui.dp(act, 36));
        detailBtn.setPadding(Ui.dp(act, 6), Ui.dp(act, 7), Ui.dp(act, 6), Ui.dp(act, 7));
        detailBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                expandedItemId = expanded ? "" : it.id;
                updateStage();
            }
        });
        final LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f);
        actions.addView(detailBtn, flp);
        card.addView(actions, alp);
        if (expanded) {
            LinearLayout extra = Ui.row(act);
            TextView remind = Ui.button(act, "设个提醒", 1);
            remind.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            remind.setMinHeight(Ui.dp(act, 36));
            remind.setPadding(Ui.dp(act, 10), Ui.dp(act, 6), Ui.dp(act, 10), Ui.dp(act, 6));
            remind.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { openReminderDialog(it); }
            });
            LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            rlp2.rightMargin = Ui.dp(act, 6);
            rlp2.topMargin = Ui.dp(act, 5);
            extra.addView(remind, rlp2);
            TextView report = Ui.button(act, "报错 / 纠错", 1);
            report.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            report.setMinHeight(Ui.dp(act, 36));
            report.setPadding(Ui.dp(act, 10), Ui.dp(act, 6), Ui.dp(act, 10), Ui.dp(act, 6));
            report.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { openFeedback(it); }
            });
            LinearLayout.LayoutParams rep = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            rep.topMargin = Ui.dp(act, 5);
            extra.addView(report, rep);
            card.addView(extra);
            TextView share = Ui.button(act, "分享这条给朋友", 3);
            share.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Ui.shareText(act, it.title, it.title + "\n" + it.oneLiner + "\n" + (it.whereToGo == null ? "" : it.whereToGo) + "\n（来自「没钱 · 劳动者办事手册」）");
                }
            });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = Ui.dp(act, 2);
            card.addView(share, slp);
        }
        return card;
    }

    private void openReminderDialog(final AppData.CatalogItem it) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.add(java.util.Calendar.DAY_OF_YEAR, 1);
        android.app.DatePickerDialog dlg = new android.app.DatePickerDialog(act, new android.app.DatePickerDialog.OnDateSetListener() {
            @Override public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                java.util.Calendar t = java.util.Calendar.getInstance();
                t.set(year, month, dayOfMonth, 9, 0, 0);
                t.set(java.util.Calendar.MILLISECOND, 0);
                if (t.getTimeInMillis() <= System.currentTimeMillis()) {
                    Toast.makeText(act, "这个时间已经过了，请选今天以后", Toast.LENGTH_SHORT).show();
                    return;
                }
                String note = (it.oneLiner == null ? "" : it.oneLiner) + (it.deadline == null || it.deadline.isEmpty() ? "" : "\n时限：" + it.deadline);
                Reminders.add(act, it.title, note, t.getTimeInMillis(), it.id, roleId);
                act.ensureNotificationPermission();
                Toast.makeText(act, "已设提醒：" + Reminders.format(t.getTimeInMillis()) + "（工具 → 我的提醒 可查看/删除）", Toast.LENGTH_LONG).show();
            }
        }, c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH));
        dlg.setTitle("哪一天提醒你办这件？默认上午 9:00");
        dlg.show();
    }

    private void openFeedback(final AppData.CatalogItem it) {
        try {
            String title = "数据纠错：" + it.title;
            String body = "条目 ID：" + it.id + "\n城市：" + act.cityId + "\n数据版本：" + act.data.dataVersion + "\n\n问题描述（请写清哪一句过期/链接打不开）：\n";
            String url = "https://github.com/badhope/no-money/issues/new?title=" + android.net.Uri.encode(title) + "&body=" + android.net.Uri.encode(body);
            Ui.openUrl(act, url);
        } catch (Exception e) {
            Toast.makeText(act, "打不开反馈页面", Toast.LENGTH_SHORT).show();
        }
    }

    private void goLessonItem(String itemId) {
        AppData.Stage st = g.stageOfItem(itemId);
        if (st == null) return;
        activeStageId = st.id;
        expandedItemId = itemId;
        rebuildStageChips();
        updateStage();
        scrollToChildDelayed(stageChipsBox);
    }

    // ---------------- FAQ ----------------

    private void buildFaqSection() {
        box.addView(Ui.kicker(act, "更详细"));
        box.addView(Ui.space(act, 3));
        box.addView(Ui.styledTitle(act, "还有这些问题，", "再讲细一点", "。", 20f));
        box.addView(Ui.space(act, 3));
        box.addView(Ui.text(act, "点开看条件和例外；具体办理以你当地最新文件为准。", 11.5f, Ui.TEXT_2, false));
        box.addView(Ui.space(act, 8));
        faqBox = Ui.column(act);
        box.addView(faqBox);
        updateFaq();
    }

    private void updateFaq() {
        if (faqBox == null) return;
        faqBox.removeAllViews();
        for (int i = 0; i < g.faqs.size(); i++) {
            final int index = i;
            final AppData.Faq f = g.faqs.get(i);
            boolean open = i == expandedFaq;
            LinearLayout card = Ui.column(act);
            card.setBackground(Ui.ripple(Ui.round(Ui.CARD, open ? Ui.SEAL : Ui.BORDER, 13, act)));
            card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
            LinearLayout row = Ui.row(act);
            row.setGravity(Gravity.TOP);
            TextView q = Ui.text(act, f.q, 13.5f, Ui.INK, true);
            row.addView(q, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(Ui.text(act, open ? "收起 ↑" : "展开 ↓", 11, Ui.SEAL_TEXT, false));
            card.addView(row);
            if (open) {
                TextView a = Ui.text(act, f.a, 12f, Ui.TEXT_2, false);
                a.setPadding(0, Ui.dp(act, 6), 0, 0);
                card.addView(a);
            }
            card.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    expandedFaq = expandedFaq == index ? -1 : index;
                    updateFaq();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Ui.dp(act, 7);
            faqBox.addView(card, lp);
        }
    }

    private void buildFooter() {
        box.addView(Ui.divider(act));
        LinearLayout row = Ui.row(act);
        TextView share = Ui.button(act, "分享我的清单", 1);
        share.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Ui.shareText(act, g.checklistTitle, act.shareChecklistText(g));
            }
        });
        row.addView(share, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        View gap = new View(act);
        row.addView(gap, new LinearLayout.LayoutParams(Ui.dp(act, 8), 1));
        TextView city = Ui.button(act, "查本地官方入口 →", 1);
        city.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { act.selectTab(3); }
        });
        row.addView(city, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(row);
        box.addView(Ui.space(act, 8));
        TextView copyAi = Ui.button(act, "复制问 AI 的提示词", 3);
        copyAi.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("第一课提示词", g.aiPrompt));
                Toast.makeText(act, "已复制，可粘贴给任意 AI 助手", Toast.LENGTH_SHORT).show();
            }
        });
        box.addView(copyAi);
        TextView foot = Ui.text(act, "本页只做办事教程与官方入口导航：不代办、不代缴、不收任何费用；不保存身份证、工资；所有内容核验至 " + act.data.version + "，金额、比例、时限以当地最新文件为准。", 10.5f, Ui.TEXT_3, false);
        foot.setPadding(0, Ui.dp(act, 8), 0, 0);
        box.addView(foot);
    }

    private void scrollToChildDelayed(final View child) {
        if (child == null) return;
        view.post(new Runnable() {
            @Override public void run() {
                int y = child.getTop();
                ViewParentHelper.scrollTo(view, Math.max(0, y - Ui.dp(act, 8)));
            }
        });
    }

    /** 计算子 View 在 ScrollView 内容里的绝对纵坐标。 */
    private static class ViewParentHelper {
        static void scrollTo(ScrollView sv, int y) {
            sv.smoothScrollTo(0, y);
        }
    }
}
