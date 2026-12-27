package com.nomoney.app;

import android.graphics.Typeface;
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

/** 52 城本地官方入口：原生下拉选择 + 四类官方入口 + 全国入口与热线。 */
public class CityScreen {
    private final MainActivity act;
    public final ScrollView view;
    private final LinearLayout box;
    private final LinearLayout cityBox;
    private Spinner spinner;
    private boolean spinnerInit = false;

    public CityScreen(MainActivity a) {
        act = a;
        view = new ScrollView(a);
        view.setBackgroundColor(Ui.PAPER);
        view.setFillViewport(true);
        box = Ui.column(a);
        box.setPadding(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 16), Ui.dp(a, 28));
        view.addView(box);
        cityBox = Ui.column(a);
        build();
    }

    private void build() {
        box.removeAllViews();
        box.addView(Ui.text(act, "城市入口", 22, Ui.INK, true));
        box.addView(Ui.text(act, "社保、医保、公积金、就业服务，各去各的官方入口；只放官网首页/栏目页，选城市自动换。", 12f, Ui.TEXT_3, false));
        box.addView(Ui.space(act, 12));

        LinearLayout pick = Ui.card(act);
        LinearLayout pickHead = Ui.row(act);
        pickHead.addView(Ui.text(act, "你在哪个城市工作 / 参保？", 12.5f, Ui.INK, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        pickHead.addView(Ui.text(act, "点下面切换城市 ▾", 10.5f, Ui.SEAL_TEXT, false));
        pick.addView(pickHead);
        pick.addView(Ui.space(act, 7));
        final List<String> labels = new ArrayList<>();
        int selectedIndex = 0;
        for (int i = 0; i < act.data.cities.size(); i++) {
            AppData.City c = act.data.cities.get(i);
            labels.add(c.label + "（" + c.province + "）");
            if (c.city.equals(act.cityId)) selectedIndex = i;
        }
        spinner = new Spinner(act);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(act, android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(selectedIndex, false);
        spinner.setBackground(Ui.round(Ui.CARD, Ui.BORDER, 10, act));
        spinner.setPadding(Ui.dp(act, 8), Ui.dp(act, 4), Ui.dp(act, 8), Ui.dp(act, 4));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, android.view.View v, int position, long id) {
                if (!spinnerInit) return;
                if (position >= 0 && position < act.data.cities.size()) {
                    act.setCity(act.data.cities.get(position).city);
                    renderCity();
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        pick.addView(spinner, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        pick.addView(Ui.space(act, 5));
        pick.addView(Ui.text(act, "已核验 " + act.data.cities.size() + " 城本地官网 · 选城市只换入口，不改你的清单", 10.5f, Ui.TEXT_3, false));
        box.addView(pick);
        box.addView(Ui.space(act, 11));

        box.addView(cityBox);
        box.addView(Ui.space(act, 4));

        // 全国入口
        box.addView(Ui.kicker(act, "全国通用入口"));
        box.addView(Ui.space(act, 7));
        for (final AppData.NationalLink link : act.data.nationalLinks) {
            LinearLayout card = Ui.card(act);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout copy = Ui.column(act);
            copy.addView(Ui.text(act, link.name, 14, Ui.INK, true));
            copy.addView(Ui.text(act, link.forWho, 11.5f, Ui.TEXT_2, false));
            card.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView open = Ui.button(act, "打开 ↗", 1);
            open.setPadding(Ui.dp(act, 10), Ui.dp(act, 7), Ui.dp(act, 10), Ui.dp(act, 7));
            open.setMinHeight(Ui.dp(act, 36));
            open.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { Ui.openUrl(act, link.url); }
            });
            card.addView(open);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Ui.dp(act, 7);
            box.addView(card, lp);
        }

        LinearLayout hot = Ui.card(act, Ui.CARD_SOFT, Ui.BORDER);
        hot.addView(Ui.text(act, "记不住网址就打电话", 12.5f, Ui.INK, true));
        hot.addView(Ui.space(act, 5));
        StringBuilder hb = new StringBuilder();
        for (int i = 0; i < act.data.hotlines.size(); i++) {
            if (i > 0) hb.append(" · ");
            hb.append(act.data.hotlines.get(i));
        }
        hot.addView(Ui.text(act, hb.toString(), 12f, Ui.TEXT_2, false));
        box.addView(hot);
        box.addView(Ui.space(act, 12));
        TextView foot = Ui.text(act, "只放官方首页/栏目页，不放容易失效的办件深链；链接由系统浏览器打开。具体办理以当地最新文件为准。", 10.5f, Ui.TEXT_3, false);
        box.addView(foot);

        spinnerInit = true;
        renderCity();
    }

    private void renderCity() {
        cityBox.removeAllViews();
        AppData.City city = act.data.city(act.cityId);
        LinearLayout titleRow = Ui.row(act);
        titleRow.addView(Ui.text(act, city.label + " · 本地官方入口", 16, Ui.INK, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleRow.addView(Ui.text(act, "核验 " + (city.lastVerified == null ? "" : city.lastVerified), 10.5f, Ui.TEXT_3, false));
        cityBox.addView(titleRow);
        cityBox.addView(Ui.space(act, 7));
        String[] keys = {"social", "medical", "housing", "employment"};
        String[] names = {"社会保险", "医疗保险", "住房公积金", "就业服务"};
        for (int i = 0; i < keys.length; i++) {
            AppData.ServiceLink sv = city.services.get(keys[i]);
            if (sv == null) continue;
            LinearLayout card = Ui.card(act);
            card.addView(Ui.kicker(act, names[i]));
            TextView name = Ui.text(act, sv.name, 15, Ui.INK, true);
            name.setPadding(0, Ui.dp(act, 5), 0, Ui.dp(act, 2));
            card.addView(name);
            if (sv.note != null && !sv.note.isEmpty()) {
                card.addView(Ui.text(act, sv.note, 11.5f, Ui.TEXT_2, false));
            }
            String host = sv.url.replace("https://", "").replace("http://", "");
            if (host.endsWith("/")) host = host.substring(0, host.length() - 1);
            TextView url = Ui.text(act, host, 10.5f, Ui.TEXT_3, false);
            url.setPadding(0, Ui.dp(act, 2), 0, Ui.dp(act, 7));
            card.addView(url);
            TextView open = Ui.button(act, "打开官网 ↗", 0);
            open.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { Ui.openUrl(act, sv.url); }
            });
            card.addView(open, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Ui.dp(act, 8);
            cityBox.addView(card, lp);
        }
        LinearLayout hot = Ui.card(act, Ui.CARD_SOFT, Ui.BORDER);
        hot.addView(Ui.text(act, "本地热线", 12.5f, Ui.INK, true));
        hot.addView(Ui.text(act, city.hotlines, 12f, Ui.TEXT_2, false));
        cityBox.addView(hot);
    }

    public void refresh() {
        if (spinner == null) return;
        // 城市列表与其他页签无关，只需重新拉取可能被外部改变的选择
        spinnerInit = false;
        int idx = 0;
        for (int i = 0; i < act.data.cities.size(); i++) {
            if (act.data.cities.get(i).city.equals(act.cityId)) { idx = i; break; }
        }
        spinner.setSelection(idx, false);
        spinnerInit = true;
        renderCity();
    }
}
