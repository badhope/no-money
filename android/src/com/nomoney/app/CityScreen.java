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
import android.widget.Toast;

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
        TextView locate = Ui.button(act, "🌐 联网识别我在哪（按网络 IP 粗定位）", 1);
        locate.setMinHeight(Ui.dp(act, 38));
        locate.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Toast.makeText(act, "正在按网络 IP 识别城市…", Toast.LENGTH_SHORT).show();
                CityLocator.detect(act, new CityLocator.Callback() {
                    @Override public void onCity(String cityId, String label, String raw) {
                        if (cityId == null || cityId.isEmpty()) {
                            Toast.makeText(act, "没识别出城市（" + (raw == null ? "" : raw) + "），请直接手选", Toast.LENGTH_LONG).show();
                            return;
                        }
                        act.setCity(cityId);
                        spinnerInit = false;
                        for (int i = 0; i < act.data.cities.size(); i++) {
                            if (act.data.cities.get(i).city.equals(cityId)) { spinner.setSelection(i, false); break; }
                        }
                        spinnerInit = true;
                        renderCity();
                        Toast.makeText(act, "识别到你大概在「" + label + "」，已切换（不对可手动改）", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(act, 7);
        pick.addView(locate, llp);
        pick.addView(Ui.text(act, "只把当前网络 IP 发给归属地查询服务（pconline），不申请定位权限、不保存轨迹。", 10f, Ui.TEXT_3, false));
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
        buildPolicyCard(city);
        String[] keys = {"social", "medical", "housing", "employment"};
        String[] names = {"社会保险", "医疗保险", "住房公积金", "就业服务"};
        StringBuilder badSvc = new StringBuilder();
        int badSvcCount = 0;
        for (String key : keys) {
            AppData.ServiceLink sv = city.services.get(key);
            if (sv == null || sv.url == null || sv.url.isEmpty()) continue;
            AppData.LinkIssue issue = act.data.linkHealth.issueFor(sv.url);
            if (issue != null) {
                if (badSvcCount > 0) badSvc.append("、");
                badSvc.append(sv.name).append("（").append(issue.httpStatus > 0 ? "HTTP " + issue.httpStatus : "超时/失败").append("）");
                badSvcCount++;
            }
        }
        if (badSvcCount > 0) {
            LinearLayout banner = Ui.card(act, Ui.WARN_SOFT, Ui.WARN);
            banner.addView(Ui.text(act, "⚠ 本城 " + badSvcCount + " 个官方入口巡检暂时打不开（已标黄）", 12.5f, Ui.WARN, true));
            banner.addView(Ui.text(act, badSvc + "。打不开不等于失效（常见于防爬/网络波动），可直接点开重试；仍不行先拨本地热线。", 11f, Ui.TEXT_2, false), lpTop(3));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.bottomMargin = Ui.dp(act, 8);
            cityBox.addView(banner, blp);
        }
        for (int i = 0; i < keys.length; i++) {
            AppData.ServiceLink sv = city.services.get(keys[i]);
            if (sv == null) continue;
            AppData.LinkIssue issue = act.data.linkHealth.issueFor(sv.url);
            LinearLayout card = issue == null ? Ui.card(act) : Ui.card(act, Ui.WARN_SOFT, Ui.WARN);
            card.addView(Ui.kicker(act, names[i] + (issue == null ? "" : " · 巡检异常")));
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
            if (issue != null) {
                TextView warn = Ui.text(act, "⚠ 巡检异常：" + issue.reason() + "。仍可点开重试，或先拨本地热线。", 10.5f, Ui.WARN, false);
                warn.setPadding(0, 0, 0, Ui.dp(act, 6));
                card.addView(warn);
            }
            TextView open = Ui.button(act, issue == null ? "打开官网 ↗" : "再试打开官网 ↗", 0);
            open.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { Ui.openUrl(act, sv.url); }
            });
            card.addView(open, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Ui.dp(act, 8);
            cityBox.addView(card, lp);
        }
        LinearLayout hot = Ui.card(act, Ui.CARD_SOFT, Ui.BORDER);
        hot.addView(Ui.text(act, "本地热线 · 点号码直接打开拨号盘", 12.5f, Ui.INK, true));
        String[] terms = (city.hotlines == null || city.hotlines.isEmpty()) ? new String[]{"12333", "12345"} : city.hotlines.split("/");
        android.widget.HorizontalScrollView hs = new android.widget.HorizontalScrollView(act);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout hr = Ui.row(act);
        for (String t : terms) {
            final String num = t.trim();
            if (num.isEmpty()) continue;
            String shown = num.length() > 12 ? num.substring(Math.max(0, num.length() - 8)) : num;
            if (shown.contains("-")) shown = shown.substring(shown.lastIndexOf('-') + 1);
            TextView call = Ui.button(act, "拨 " + shown, 1);
            call.setMinHeight(Ui.dp(act, 34));
            call.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 11.5f);
            call.setPadding(Ui.dp(act, 10), Ui.dp(act, 5), Ui.dp(act, 10), Ui.dp(act, 5));
            call.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { Ui.dial(act, num); }
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = Ui.dp(act, 6);
            clp.topMargin = Ui.dp(act, 6);
            hr.addView(call, clp);
        }
        hs.addView(hr);
        hot.addView(hs);
        hot.addView(Ui.text(act, city.hotlines, 11.5f, Ui.TEXT_2, false));
        cityBox.addView(hot);
        AppData.LinkHealth lh = act.data.linkHealth;
        if (lh.total > 0) {
            String day = lh.checkedAt.length() >= 10 ? lh.checkedAt.substring(0, 10) : lh.checkedAt;
            TextView foot = Ui.text(act, "官方链接巡检 " + day + "：共 " + lh.total + " 个（政策依据 " + lh.sourceTotal + " + 52 城入口 " + lh.cityTotal + "），正常 " + lh.ok + " · 暂时打不开 " + lh.unreachable + "（已标黄，不替换为第三方链接）。", 10.5f, Ui.TEXT_3, false);
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.topMargin = Ui.dp(act, 7);
            cityBox.addView(foot, flp);
        }
    }

    private void buildPolicyCard(final AppData.City city) {
        final AppData.CityCalc cc = act.data.calc(city.city);
        if (cc == null) return;
        LinearLayout card = Ui.card(act, Ui.CARD_SOFT, Ui.BORDER);
        LinearLayout head = Ui.row(act);
        head.addView(Ui.text(act, "本地政策速查（" + cc.year + " 规则年度）", 13.5f, Ui.INK, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(Ui.text(act, "核验 " + cc.lastCheckedAt, 10f, Ui.TEXT_3, false));
        card.addView(head);
        card.addView(Ui.text(act, "缴费与测算参考，不是个人待遇核定；具体以当地最新文件和经办审核为准。", 10f, Ui.TEXT_3, false), lpTop(3));
        addKeyVal(card, "职工养老缴费基数", Math.round(cc.pensionMin) + "–" + Math.round(cc.pensionMax) + " 元/月 · 灵活就业费率 " + fmtPct(cc.pensionRate));
        addKeyVal(card, "职工医保缴费基数", Math.round(cc.medicalMin) + "–" + Math.round(cc.medicalMax) + " 元/月 · 灵活就业费率 " + fmtPct(cc.medicalRate));
        if (cc.minWage > 0) addKeyVal(card, "月最低工资", Math.round(cc.minWage) + " 元/月" + (cc.hourlyWage > 0 ? " · 非全日制 " + trimNum(cc.hourlyWage) + " 元/小时" : ""));
        if (cc.retirementBase > 0) addKeyVal(card, "养老金计发基数", Math.round(cc.retirementBase) + " 元/月" + (cc.retirementBaseYear > 0 ? "（" + cc.retirementBaseYear + " 年）" : ""));

        if (!cc.quickSources.isEmpty()) {
            int official = 0, derived = 0, other = 0;
            for (AppData.CitySource cs : cc.quickSources) {
                if ("official".equals(cs.confidence)) official++;
                else if ("derived".equals(cs.confidence)) derived++;
                else other++;
            }
            TextView conf = Ui.text(act, "依据来源：官方 " + official + " · 推算 " + derived + (other > 0 ? " · 待核验 " + other : ""), 10.5f, official == cc.quickSources.size() ? Ui.SUCCESS : Ui.SEAL_TEXT, true);
            LinearLayout.LayoutParams cflp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cflp.topMargin = Ui.dp(act, 6);
            card.addView(conf, cflp);
            android.widget.HorizontalScrollView hs = new android.widget.HorizontalScrollView(act);
            hs.setHorizontalScrollBarEnabled(false);
            LinearLayout sr = Ui.row(act);
            for (final AppData.CitySource cs : cc.quickSources) {
                if (cs.url == null || !cs.url.startsWith("http")) continue;
                String label = cs.label + "依据" + ("official".equals(cs.confidence) ? "" : ("derived".equals(cs.confidence) ? "（推算）" : "（待核验）")) + " ↗";
                TextView b = Ui.button(act, label, 1);
                b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 10.5f);
                b.setMinHeight(Ui.dp(act, 32));
                b.setPadding(Ui.dp(act, 8), Ui.dp(act, 4), Ui.dp(act, 8), Ui.dp(act, 4));
                b.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { Ui.openUrl(act, cs.url); }
                });
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.rightMargin = Ui.dp(act, 6);
                blp.topMargin = Ui.dp(act, 5);
                sr.addView(b, blp);
            }
            hs.addView(sr);
            card.addView(hs);
            card.addView(Ui.text(act, "点依据可打开官方原文 / 原文转述；推算项已标注，办理前请再向当地 12333 核实。", 10f, Ui.TEXT_3, false), lpTop(3));
            StringBuilder flagged = new StringBuilder();
            int flaggedCount = 0;
            for (AppData.CitySource cs : cc.quickSources) {
                AppData.LinkIssue li = act.data.linkHealth.issueFor(cs.url);
                if (li != null) {
                    if (flaggedCount > 0) flagged.append("、");
                    flagged.append(cs.label).append("依据（").append(li.httpStatus > 0 ? "HTTP " + li.httpStatus : "超时/失败").append("）");
                    flaggedCount++;
                }
            }
            if (flaggedCount > 0) {
                TextView fw = Ui.text(act, "⚠ 依据链接巡检异常：" + flagged + "。已保留原链接，可点开重试或拨 12333；打不开不代表政策失效。", 10.5f, Ui.WARN, false);
                fw.setBackground(Ui.round(Ui.WARN_SOFT, 0, 8, act));
                fw.setPadding(Ui.dp(act, 8), Ui.dp(act, 6), Ui.dp(act, 8), Ui.dp(act, 6));
                LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                flp.topMargin = Ui.dp(act, 6);
                card.addView(fw, flp);
            }
        }
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(act, 8);
        cityBox.addView(card, clp);
        buildCityExtras(city);
    }

    /** 额外条款拆成独立卡片（医保档位 / 公积金贷款 / 失业金），避免把一张速查卡塞成密密麻麻的长文。 */
    private void buildCityExtras(AppData.City city) {
        AppData.CityCalc cc = act.data.calc(city.city);
        if (cc == null) return;
        if (!cc.medicalTiers.isEmpty()) {
            LinearLayout c = Ui.card(act);
            renderMedicalTiers(c, cc);
            addExtraCard(c);
        }
        boolean hfMissing = !cc.housingFund.collected;
        boolean unMissing = !cc.unemployment.collected;
        if (hfMissing && unMissing) {
            LinearLayout c = Ui.card(act, Ui.WARN_SOFT, Ui.WARN);
            renderMissingBoth(c, city);
            addExtraCard(c);
            return;
        }
        if (!hfMissing) {
            LinearLayout c = Ui.card(act);
            renderHousingFund(c, cc);
            addExtraCard(c);
        } else {
            LinearLayout c = Ui.card(act, Ui.WARN_SOFT, Ui.WARN);
            renderMissingOne(c, city, "公积金贷款规则", "未收录本地最高额度、首付比例与上浮条件（不猜数）；点官方入口或拨 12329 看最新口径。", "housing", "打开公积金官方入口 ↗");
            addExtraCard(c);
        }
        if (!unMissing) {
            LinearLayout c = Ui.card(act);
            renderUnemployment(c, cc);
            addExtraCard(c);
        } else {
            LinearLayout c = Ui.card(act, Ui.WARN_SOFT, Ui.WARN);
            renderMissingOne(c, city, "失业金标准", "未收录本地发放标准（不猜数）；点官方入口或拨 12333 看最新口径。全国通行条件：失业保险累计缴满 1 年、非因本人意愿中断就业、已办失业登记并有求职要求。", "employment", "打开人社 / 就业官方入口 ↗");
            addExtraCard(c);
        }
    }

    private void addExtraCard(LinearLayout c) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(act, 8);
        cityBox.addView(c, lp);
    }

    private void addGroupTitle(LinearLayout card, String title, String badge, boolean warn) {
        LinearLayout row = Ui.row(act);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(act, card.getChildCount() == 0 ? 0 : 10);
        row.addView(Ui.text(act, title, 12.5f, Ui.INK, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (badge != null && !badge.isEmpty()) {
            TextView b = Ui.text(act, badge, 9.5f, warn ? Ui.WARN : Ui.SUCCESS, false);
            b.setBackground(Ui.round(warn ? Ui.WARN_SOFT : Ui.SUCCESS_SOFT, 0, 99, act));
            b.setPadding(Ui.dp(act, 7), Ui.dp(act, 2), Ui.dp(act, 7), Ui.dp(act, 2));
            row.addView(b);
        }
        card.addView(row, rlp);
    }

    private void addBenefitSourceButtons(LinearLayout card, List<AppData.BenefitSource> sources) {
        if (sources == null || sources.isEmpty()) return;
        android.widget.HorizontalScrollView hs = new android.widget.HorizontalScrollView(act);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout sr = Ui.row(act);
        StringBuilder titles = new StringBuilder();
        int shown = 0;
        for (final AppData.BenefitSource src : sources) {
            if (src == null) continue;
            if (!titles.toString().isEmpty()) titles.append("；");
            titles.append(src.title);
            if (src.docNo != null && !src.docNo.isEmpty()) titles.append("（").append(src.docNo).append("）");
            if (src.url == null || !src.url.startsWith("http")) continue;
            AppData.LinkIssue li = act.data.linkHealth.issueFor(src.url);
            String date = src.date != null && src.date.length() >= 10 ? src.date.substring(0, 10) : (src.date == null ? "" : src.date);
            String label = (date.isEmpty() ? "官方原文" : date + " 原文") + (li != null ? "（巡检异常）" : "") + " ↗";
            TextView b = Ui.button(act, label, 1);
            b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 10.5f);
            b.setMinHeight(Ui.dp(act, 32));
            b.setPadding(Ui.dp(act, 8), Ui.dp(act, 4), Ui.dp(act, 8), Ui.dp(act, 4));
            if (li != null) {
                b.setBackground(Ui.round(Ui.WARN_SOFT, Ui.WARN, 11, act));
                b.setTextColor(Ui.WARN);
            }
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { Ui.openUrl(act, src.url); }
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.rightMargin = Ui.dp(act, 6);
            blp.topMargin = Ui.dp(act, 5);
            sr.addView(b, blp);
            shown++;
        }
        if (shown > 0) { hs.addView(sr); card.addView(hs); }
        if (titles.length() > 0) card.addView(Ui.text(act, "来源：" + titles, 10f, Ui.TEXT_3, false), lpTop(3));
    }

    private void renderMedicalTiers(LinearLayout card, AppData.CityCalc cc) {
        if (cc.medicalTiers.isEmpty()) return;
        addGroupTitle(card, "医保缴费档位（灵活就业）", cc.medicalTiers.size() + " 档", false);
        for (AppData.MedicalTier t : cc.medicalTiers) {
            String head = "· " + t.name + "：" + fmtPct(t.rate);
            if (t.baseMonthly > 0) {
                double monthly = Math.round(t.baseMonthly * t.rate * 100.0) / 100.0;
                head += " · 基数 " + trimNum(t.baseMonthly) + " 元/月 · 月缴约 " + trimNum(monthly) + " 元";
            }
            TextView h = Ui.text(act, head, 11.5f, Ui.INK, true);
            h.setPadding(0, Ui.dp(act, 5), 0, 0);
            card.addView(h);
            if (t.note != null && !t.note.isEmpty()) card.addView(Ui.text(act, t.note, 10.5f, Ui.TEXT_2, false), lpTop(1));
        }
        AppData.MedicalTier first = cc.medicalTiers.get(0);
        String srcLine = "来源：" + first.sourceTitle + " · 核验 " + first.sourceDate + " · " + ("official".equals(first.sourceConfidence) ? "官方" : ("derived".equals(first.sourceConfidence) ? "官方数值折算（推算）" : "待核验"));
        if (first.sourceIssuedBy != null && !first.sourceIssuedBy.isEmpty()) srcLine += " · " + first.sourceIssuedBy;
        card.addView(Ui.text(act, srcLine, 10f, Ui.TEXT_3, false), lpTop(3));
        if (first.sourceUrl != null && first.sourceUrl.startsWith("http")) {
            AppData.LinkIssue li = act.data.linkHealth.issueFor(first.sourceUrl);
            TextView b = Ui.button(act, li == null ? "看医保档位官方原文 ↗" : "看医保档位官方原文（巡检异常，重试）↗", 1);
            b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 10.5f);
            b.setMinHeight(Ui.dp(act, 32));
            b.setPadding(Ui.dp(act, 8), Ui.dp(act, 4), Ui.dp(act, 8), Ui.dp(act, 4));
            if (li != null) { b.setBackground(Ui.round(Ui.WARN_SOFT, Ui.WARN, 11, act)); b.setTextColor(Ui.WARN); }
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { Ui.openUrl(act, first.sourceUrl); }
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = Ui.dp(act, 5);
            card.addView(b, blp);
        }
    }

    private void renderMissingBoth(LinearLayout card, AppData.City city) {
        addGroupTitle(card, "公积金贷款 · 失业金", "未收录", true);
        card.addView(Ui.text(act, "这两项本地数值未收录，不猜数；点官方入口或拨 12329 / 12333 查最新口径。全国通行失业金条件：失业保险累计缴满 1 年、非因本人意愿中断就业、已办失业登记并有求职要求。", 11f, Ui.TEXT_2, false), lpTop(3));
        LinearLayout row = Ui.row(act);
        addSmallLinkButton(row, city, "housing", "公积金官方入口 ↗");
        addSmallLinkButton(row, city, "employment", "人社 / 就业入口 ↗");
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(act, 6);
        card.addView(row, rlp);
    }

    private void renderMissingOne(LinearLayout card, AppData.City city, String title, String desc, String serviceKey, String btnLabel) {
        addGroupTitle(card, title, "未收录", true);
        card.addView(Ui.text(act, desc, 11f, Ui.TEXT_2, false), lpTop(3));
        LinearLayout row = Ui.row(act);
        addSmallLinkButton(row, city, serviceKey, btnLabel);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(act, 6);
        card.addView(row, rlp);
    }

    private void addSmallLinkButton(LinearLayout row, AppData.City city, String serviceKey, String label) {
        AppData.ServiceLink sv = city.services.get(serviceKey);
        if (sv == null && "employment".equals(serviceKey)) sv = city.services.get("social");
        if (sv == null || sv.url == null || !sv.url.startsWith("http")) return;
        final String url = sv.url;
        AppData.LinkIssue li = act.data.linkHealth.issueFor(url);
        TextView b = Ui.button(act, label + (li != null ? "（巡检异常）" : ""), 1);
        b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 11f);
        b.setMinHeight(Ui.dp(act, 34));
        b.setPadding(Ui.dp(act, 10), Ui.dp(act, 5), Ui.dp(act, 10), Ui.dp(act, 5));
        if (li != null) { b.setBackground(Ui.round(Ui.WARN_SOFT, Ui.WARN, 11, act)); b.setTextColor(Ui.WARN); }
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { Ui.openUrl(act, url); }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blp.rightMargin = Ui.dp(act, 6);
        row.addView(b, blp);
    }

    private void renderHousingFund(LinearLayout card, AppData.CityCalc cc) {
        AppData.HousingFund hf = cc.housingFund;
        addGroupTitle(card, "公积金贷款最高额度", "已核验", false);
        addKeyVal(card, "单人申请", trimNum(hf.singleMax) + " 万元");
        addKeyVal(card, "双人 / 家庭", trimNum(hf.familyMax) + " 万元");
        if (hf.minDownPaymentPct > 0) addKeyVal(card, "最低首付", hf.minDownPaymentPct + "%");
        if (hf.note != null && !hf.note.isEmpty()) card.addView(Ui.text(act, hf.note, 11f, Ui.TEXT_2, false), lpTop(4));
        card.addView(Ui.text(act, "核验 " + hf.verifiedAt + " · 阶段性政策，以当地公积金中心审核为准。", 10f, Ui.TEXT_3, false), lpTop(3));
        addBenefitSourceButtons(card, hf.sources);
    }

    private void renderUnemployment(LinearLayout card, AppData.CityCalc cc) {
        AppData.Unemployment un = cc.unemployment;
        boolean derived = "derived".equals(un.confidence);
        addGroupTitle(card, "失业金标准", derived ? "推算 · 90%" : "已核验", false);
        addKeyVal(card, "参考标准", trimNum(un.monthly) + " 元/月");
        if (un.formulaBase > 0 && un.rate > 0) {
            addKeyVal(card, "计算方式", "最低工资 " + trimNum(un.formulaBase) + " 元 × " + Math.round(un.rate * 100) + "%");
        }
        if (un.note != null && !un.note.isEmpty()) card.addView(Ui.text(act, un.note, 11f, Ui.TEXT_2, false), lpTop(4));
        card.addView(Ui.text(act, "核验 " + un.verifiedAt + " · 以社保经办核定为准。", 10f, Ui.TEXT_3, false), lpTop(3));
        addBenefitSourceButtons(card, un.sources);
    }

    private void addKeyVal(LinearLayout parent, String key, String value) {
        LinearLayout row = Ui.row(act);
        row.setGravity(android.view.Gravity.TOP);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(act, 5);
        TextView k = Ui.text(act, key, 11.5f, Ui.TEXT_3, false);
        k.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 104), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(k);
        TextView v = Ui.text(act, value, 12f, Ui.INK, true);
        row.addView(v, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        parent.addView(row, rlp);
    }

    private String fmtPct(double r) { return String.format(java.util.Locale.CHINA, "%.2f%%", r * 100); }

    private String trimNum(double v) { return v == Math.floor(v) ? String.valueOf((int) v) : String.valueOf(Math.round(v * 100.0) / 100.0); }

    private LinearLayout.LayoutParams lpTop(float dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(act, dp);
        return lp;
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
