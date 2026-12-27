package com.nomoney.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** 首页：品牌、主标语、身份分流、进度入口。全原生 View。 */
public class HomeScreen {
    private final MainActivity act;
    public final ScrollView view;
    private final LinearLayout box;
    private View rolesAnchor;

    public HomeScreen(MainActivity a) {
        act = a;
        view = new ScrollView(a);
        view.setBackgroundColor(Ui.PAPER);
        view.setFillViewport(true);
        box = Ui.column(a);
        box.setPadding(Ui.dp(a, 16), Ui.dp(a, 14), Ui.dp(a, 16), Ui.dp(a, 28));
        view.addView(box);
        refresh();
    }

    public void refresh() {
        box.removeAllViews();
        buildBrand();
        box.addView(Ui.space(act, 12));
        buildHero();
        String lastLabel = act.lastRoleLabel();
        if (!lastLabel.isEmpty()) {
            box.addView(Ui.space(act, 10));
            buildContinue(lastLabel);
        }
        box.addView(Ui.space(act, 18));
        buildRoles();
        box.addView(Ui.space(act, 18));
        buildChecklistCard();
        box.addView(Ui.space(act, 16));
        TextView foot = Ui.text(act, "不注册、不填身份证/工资；不代办、不代缴；金额、比例以当地最新文件为准。", 10.5f, Ui.TEXT_3, false);
        foot.setGravity(Gravity.CENTER);
        box.addView(foot);
    }

    private void buildBrand() {
        LinearLayout row = Ui.row(act);
        TextView seal = Ui.text(act, "没", 23, Color.WHITE, true);
        seal.setGravity(Gravity.CENTER);
        seal.setBackground(Ui.round(Ui.SEAL, 0, 10, act));
        row.addView(seal, new LinearLayout.LayoutParams(Ui.dp(act, 40), Ui.dp(act, 40)));
        LinearLayout col = Ui.column(act);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = Ui.dp(act, 10);
        TextView name = Ui.text(act, "没钱", 23, Ui.INK, true);
        TextView sub = Ui.text(act, "劳动者办事手册 · 原生安卓版", 10.5f, Ui.TEXT_3, false);
        col.addView(name);
        col.addView(sub);
        row.addView(col, clp);
        View flex = new View(act);
        row.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));
        TextView ver = Ui.text(act, "离线 · 不联网", 10, Ui.SEAL_TEXT, false);
        ver.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        ver.setPadding(Ui.dp(act, 9), Ui.dp(act, 4), Ui.dp(act, 9), Ui.dp(act, 4));
        ver.setBackground(Ui.round(Ui.CARD, Ui.BORDER, 99, act));
        row.addView(ver);
        box.addView(row);
    }

    private void buildHero() {
        LinearLayout hero = Ui.card(act, Ui.CARD, Ui.BORDER);
        hero.setPadding(Ui.dp(act, 18), Ui.dp(act, 17), Ui.dp(act, 18), Ui.dp(act, 17));
        hero.setElevation(Ui.dp(act, 3));
        hero.addView(Ui.kicker(act, "写给每一种刚开始打拼的你 · 覆盖 " + act.data.statCities + " 城"));
        hero.addView(Ui.space(act, 10));
        TextView title = Ui.styledTitle(act, "该拿的钱，\n该办的事，\n", "先问清楚", "。", 30f);
        hero.addView(title);
        hero.addView(Ui.space(act, 8));
        TextView lede = Ui.text(act, "查你能领的补贴、算真正到手的钱、找到本地官方入口。不注册、不填身份证，先弄清楚下一步做什么。", 13f, Ui.TEXT_2, false);
        hero.addView(lede);
        hero.addView(Ui.space(act, 14));
        TextView primary = Ui.button(act, "先选你是谁 · 领走第一课 →", 0);
        primary.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (rolesAnchor != null) {
                    view.post(new Runnable() {
                        @Override public void run() {
                            view.smoothScrollTo(0, Math.max(0, rolesAnchor.getTop() - Ui.dp(act, 8)));
                        }
                    });
                }
            }
        });
        hero.addView(primary, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        hero.addView(Ui.space(act, 8));
        TextView secondary = Ui.button(act, "看看我的清单", 1);
        secondary.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { act.selectTab(2); }
        });
        hero.addView(secondary, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(hero);
        box.addView(Ui.space(act, 12));
        // 三个信任数字
        LinearLayout stats = Ui.card(act, Ui.CARD, Ui.BORDER);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.setPadding(Ui.dp(act, 10), Ui.dp(act, 14), Ui.dp(act, 10), Ui.dp(act, 14));
        addStat(stats, String.valueOf(act.data.statCities), "城", "本地官方入口");
        addStat(stats, String.valueOf(act.data.statCatalog), "条", "权益与办事条目");
        addStat(stats, String.valueOf(act.data.statL2), "条", "可办清单");
        box.addView(stats);
    }

    private void addStat(LinearLayout parent, String num, String unit, String label) {
        LinearLayout col = Ui.column(act);
        col.setGravity(Gravity.CENTER);
        LinearLayout row = Ui.row(act);
        row.setGravity(Gravity.CENTER);
        TextView n = Ui.text(act, num, 21, Ui.INK, true);
        TextView u = Ui.text(act, unit, 10.5f, Ui.TEXT_3, false);
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ulp.leftMargin = Ui.dp(act, 2);
        row.addView(n);
        row.addView(u, ulp);
        col.addView(row);
        TextView l = Ui.text(act, label, 10.5f, Ui.TEXT_3, false);
        l.setGravity(Gravity.CENTER);
        col.addView(l);
        parent.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
    }

    private void buildContinue(String label) {
        LinearLayout c = Ui.card(act, Ui.SEAL_SOFT, Ui.SEAL);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setPadding(Ui.dp(act, 14), Ui.dp(act, 10), Ui.dp(act, 14), Ui.dp(act, 10));
        TextView t = Ui.text(act, "上次看的是「" + label + "」· 继续 →", 12.5f, Ui.SEAL_TEXT, false);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        c.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        c.setClickable(true);
        c.setBackground(Ui.ripple(Ui.round(Ui.SEAL_SOFT, Ui.SEAL, 14, act)));
        c.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String saved = act.prefs.getString("role_last", "new-grad");
                act.openFirstLesson(saved);
            }
        });
        box.addView(c);
    }

    private void buildRoles() {
        rolesAnchor = Ui.kicker(act, "先选你是谁");
        box.addView(rolesAnchor);
        box.addView(Ui.space(act, 5));
        TextView sub = Ui.text(act, "五种身份各有各的第一课：先懂哪些常识、照着办哪几步、找哪个本地入口，都不一样。", 12f, Ui.TEXT_2, false);
        box.addView(sub);
        box.addView(Ui.space(act, 10));
        for (final AppData.RoleCard card : act.data.cards) {
            LinearLayout item = Ui.card(act);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(Ui.dp(act, 12), Ui.dp(act, 12), Ui.dp(act, 12), Ui.dp(act, 12));
            item.setClickable(true);
            item.setBackground(Ui.ripple(Ui.round(Ui.CARD, Ui.BORDER, 16, act)));

            TextView num = Ui.text(act, card.index, 11, Ui.SEAL_TEXT, true);
            num.setGravity(Gravity.CENTER);
            num.setBackground(Ui.round(Ui.CARD_SOFT, Ui.BORDER, 99, act));
            item.addView(num, new LinearLayout.LayoutParams(Ui.dp(act, 32), Ui.dp(act, 32)));

            LinearLayout col = Ui.column(act);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.leftMargin = Ui.dp(act, 10);
            LinearLayout top = Ui.row(act);
            TextView badge = Ui.text(act, card.badge, 10, Ui.SEAL_TEXT, false);
            badge.setBackground(Ui.round(Ui.SEAL_SOFT, 0, 99, act));
            badge.setPadding(Ui.dp(act, 7), Ui.dp(act, 2), Ui.dp(act, 7), Ui.dp(act, 2));
            top.addView(badge);
            TextView title = Ui.text(act, card.cardTitle, 16, Ui.INK, true);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = Ui.dp(act, 4);
            col.addView(top);
            col.addView(title, tlp);
            col.addView(Ui.text(act, card.cardHint, 11.5f, Ui.TEXT_3, false));
            item.addView(col, clp);
            TextView arrow = Ui.text(act, "›", 24, Ui.SEAL, false);
            item.addView(arrow);
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { act.openFirstLesson(card.id); }
            });
            box.addView(item);
            box.addView(Ui.space(act, 8));
        }
    }

    private void buildChecklistCard() {
        AppData.Guide g = act.data.guide(act.role);
        int done = 0;
        for (String id : g.itemIds) if (act.isDone(id)) done++;
        int understood = act.understood(AppData.guideKey(act.role)).size();
        box.addView(Ui.kicker(act, "我的清单 · " + g.quickLabel));
        box.addView(Ui.space(act, 8));
        LinearLayout c = Ui.card(act);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout col = Ui.column(act);
        TextView t1 = Ui.text(act, "已办 " + done + " / " + g.itemIds.size() + " 件", 16, Ui.INK, true);
        TextView t2 = Ui.text(act, "已懂 " + understood + " / " + g.lessons.size() + " 条常识 · 只存本机", 11.5f, Ui.TEXT_3, false);
        col.addView(t1);
        col.addView(t2);
        c.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView btn = Ui.button(act, "打开清单 →", 1);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { act.selectTab(2); }
        });
        c.addView(btn);
        box.addView(c);
    }
}
