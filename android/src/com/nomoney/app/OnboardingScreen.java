package com.nomoney.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** 首次启动引导：选身份 + 城市，只存本机；随时可改。 */
public class OnboardingScreen {
    private final MainActivity act;
    public final ScrollView view;
    private final LinearLayout box;
    private String selectedRole;
    private String selectedCity;
    private boolean spinnerInit = false;

    public OnboardingScreen(MainActivity a) {
        act = a;
        selectedRole = a.role;
        selectedCity = a.cityId;
        view = new ScrollView(a);
        view.setBackgroundColor(Ui.PAPER);
        view.setFillViewport(true);
        box = Ui.column(a);
        box.setPadding(Ui.dp(a, 16), Ui.dp(a, 18), Ui.dp(a, 16), Ui.dp(a, 34));
        view.addView(box);
        build();
    }

    private void build() {
        box.removeAllViews();
        LinearLayout brand = Ui.row(act);
        TextView seal = Ui.text(act, "没", 22, Color.WHITE, true);
        seal.setGravity(Gravity.CENTER);
        seal.setBackground(Ui.round(Ui.SEAL, 0, 10, act));
        brand.addView(seal, new LinearLayout.LayoutParams(Ui.dp(act, 38), Ui.dp(act, 38)));
        LinearLayout bc = Ui.column(act);
        LinearLayout.LayoutParams bclp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bclp.leftMargin = Ui.dp(act, 9);
        bc.addView(Ui.text(act, "没钱", 20, Ui.INK, true));
        bc.addView(Ui.text(act, "劳动者办事手册", 10.5f, Ui.TEXT_3, false));
        brand.addView(bc, bclp);
        box.addView(brand);
        box.addView(Ui.space(act, 16));
        box.addView(Ui.styledTitle(act, "先认识你一下，\n", "只存本机", "。", 26f));
        box.addView(Ui.space(act, 6));
        box.addView(Ui.text(act, "不用注册、不填身份证或工资。选好身份和城市，我们直接把对应的第一课和本地入口放到你面前；之后随时能改。", 12.5f, Ui.TEXT_2, false));
        box.addView(Ui.space(act, 14));

        box.addView(Ui.kicker(act, "第 1 步 · 你现在是？"));
        box.addView(Ui.space(act, 7));
        for (final AppData.RoleCard c : act.data.cards) {
            boolean active = c.id.equals(selectedRole);
            LinearLayout card = Ui.card(act, active ? Ui.SEAL_SOFT : Ui.CARD, active ? Ui.SEAL : Ui.BORDER);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
            card.setClickable(true);
            card.setBackground(Ui.ripple(Ui.round(active ? Ui.SEAL_SOFT : Ui.CARD, active ? Ui.SEAL : Ui.BORDER, 15, act)));
            TextView num = Ui.text(act, c.index, 11, active ? Color.WHITE : Ui.SEAL_TEXT, true);
            num.setGravity(Gravity.CENTER);
            num.setBackground(Ui.round(active ? Ui.SEAL : Ui.CARD_SOFT, active ? Ui.SEAL : Ui.BORDER, 99, act));
            card.addView(num, new LinearLayout.LayoutParams(Ui.dp(act, 30), Ui.dp(act, 30)));
            LinearLayout copy = Ui.column(act);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.leftMargin = Ui.dp(act, 10);
            copy.addView(Ui.text(act, c.quickLabel + " · " + c.badge, 14.5f, Ui.INK, true));
            copy.addView(Ui.text(act, c.cardHint, 11.5f, Ui.TEXT_2, false));
            card.addView(copy, clp);
            if (active) card.addView(Ui.text(act, "已选 ✓", 11.5f, Ui.SEAL_TEXT, true));
            card.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    selectedRole = c.id;
                    build();
                    view.scrollTo(0, 0);
                }
            });
            box.addView(card, lpBottom(7));
        }

        box.addView(Ui.space(act, 8));
        box.addView(Ui.kicker(act, "第 2 步 · 你在哪座城市工作 / 参保？"));
        box.addView(Ui.space(act, 7));
        LinearLayout cityCard = Ui.card(act);
        final List<AppData.City> cities = act.data.cities;
        final List<String> labels = new ArrayList<>();
        int sel = 0;
        for (int i = 0; i < cities.size(); i++) {
            AppData.City c = cities.get(i);
            labels.add(c.label + "（" + c.province + "）");
            if (c.city.equals(selectedCity)) sel = i;
        }
        Spinner spinner = new Spinner(act);
        ArrayAdapter<String> ad = new ArrayAdapter<>(act, android.R.layout.simple_spinner_item, labels);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(ad);
        spinner.setSelection(sel, false);
        spinner.setBackground(Ui.round(Ui.CARD_SOFT, Ui.BORDER, 10, act));
        spinner.setPadding(Ui.dp(act, 8), Ui.dp(act, 4), Ui.dp(act, 8), Ui.dp(act, 4));
        spinnerInit = false;
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (!spinnerInit) return;
                if (position >= 0 && position < cities.size()) selectedCity = cities.get(position).city;
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        spinnerInit = true;
        cityCard.addView(spinner, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        cityCard.addView(Ui.text(act, "不确定就先默认当前城市；之后可以在首页顶部或城市入口随时切换，也可以联网按 IP 识别。", 10.5f, Ui.TEXT_3, false), lpTop(6));
        box.addView(cityCard, lpBottom(10));

        LinearLayout privacy = Ui.card(act, Ui.CARD_SOFT, Ui.BORDER);
        privacy.addView(Ui.text(act, "先说明白", 12.5f, Ui.INK, true));
        privacy.addView(Ui.text(act, "· 不注册、不登录、不填身份证/工资\n· 不联网也能用第一课、清单、情景包、计算器、材料夹\n· 联网只用于政策更新、城市 IP 建议、可选 AI 问答；都由你决定\n· 所有进度只存本机，卸载会清空，换机可在工具页备份", 11.5f, Ui.TEXT_2, false));
        box.addView(privacy);
        box.addView(Ui.space(act, 14));

        TextView start = Ui.button(act, "开始我的第一课 →", 0);
        start.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                act.finishOnboarding(selectedRole, selectedCity, true);
            }
        });
        box.addView(start, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(Ui.space(act, 6));
        TextView browse = Ui.button(act, "先自己逛逛首页", 3);
        browse.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                act.finishOnboarding(selectedRole, selectedCity, false);
            }
        });
        box.addView(browse);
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
}
