package com.nomoney.app;

import android.graphics.Typeface;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** 覆盖页：本地全库搜索 + 本地带来源问答 + 可选联网 AI 展开解释。 */
public class SearchScreen {
    private final MainActivity act;
    public final ScrollView view;
    private final LinearLayout box;
    private EditText input;
    private LinearLayout resultBox;
    private TextView answerView;
    private TextView aiBtnRef;
    private String lastQuery = "";
    private List<Hit> lastHits = new ArrayList<>();
    private static final String[][] SYNONYM_GROUPS = {
            {"五险一金", "社保", "五险"},
            {"社保", "社会保险"},
            {"医保", "医疗保险"},
            {"公积金", "住房公积金"},
            {"辞退", "解除", "裁员", "炒鱿鱼", "被辞退"},
            {"赔偿", "补偿", "经济补偿"},
            {"劳动合同", "合同"},
            {"住房公积金", "公积金"},
            {"失业金", "失业保险", "失业登记"},
            {"实习", "实习生", "实习协议"},
            {"兼职", "灵活就业", "自由职业"},
            {"工资条", "工资", "到手", "应发"},
            {"不交社保", "社保", "试用期"},
            {"受伤", "工伤", "意外"},
            {"拖欠", "欠薪", "不发工资"},
    };

    private static class Hit {
        int type; // 0 catalog, 1 lesson, 2 scenario, 3 city
        int score;
        String id = "", roleId = "", stageId = "", title = "", snippet = "", tag = "";
    }

    public SearchScreen(MainActivity a) {
        act = a;
        view = new ScrollView(a);
        view.setBackgroundColor(Ui.PAPER);
        view.setFillViewport(true);
        box = Ui.column(a);
        box.setPadding(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 14), Ui.dp(a, 32));
        view.addView(box);
        build();
    }

    private void build() {
        TextView back = Ui.button(act, "← 返回", 3);
        back.setOnClickListener(v -> act.closeOverlay());
        box.addView(back);
        box.addView(Ui.space(act, 4));
        box.addView(Ui.text(act, "搜一搜 · 问一问", 22, Ui.INK, true));
        box.addView(Ui.text(act, "查权益、办事步骤、情景包、城市入口；支持直接用输入法语音输入。答不出来会明说，不编。", 12f, Ui.TEXT_2, false));
        box.addView(Ui.space(act, 10));

        LinearLayout searchCard = Ui.card(act);
        input = new EditText(act);
        input.setHint("例如：试用期不交社保 / 被辞退 / 公积金提取");
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setTextColor(Ui.INK);
        input.setHintTextColor(Ui.TEXT_3);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setBackground(Ui.round(Ui.CARD_SOFT, Ui.BORDER, 11, act));
        input.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
        searchCard.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout btns = Ui.row(act);
        TextView search = Ui.button(act, "搜索", 0);
        search.setOnClickListener(v -> runSearch(input.getText().toString()));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        slp.topMargin = Ui.dp(act, 9);
        slp.rightMargin = Ui.dp(act, 7);
        btns.addView(search, slp);
        TextView ask = Ui.button(act, "问一问（本地）", 2);
        ask.setOnClickListener(v -> runSearch(input.getText().toString()));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        alp.topMargin = Ui.dp(act, 9);
        btns.addView(ask, alp);
        searchCard.addView(btns);
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                runSearch(input.getText().toString());
                return true;
            }
            return false;
        });
        box.addView(searchCard);

        box.addView(Ui.text(act, "常见问题", 11.5f, Ui.TEXT_3, false), lpTop(12));
        String[] hot = {"试用期不交社保", "被辞退", "欠薪", "医保断缴", "公积金提取", "实习受伤", "灵活就业补贴", "个税年度汇算", "毕业生补贴"};
        LinearLayout hotWrap = Ui.column(act);
        for (int i = 0; i < hot.length; i += 3) {
            LinearLayout row = Ui.row(act);
            for (int j = i; j < Math.min(i + 3, hot.length); j++) {
                final String q = hot[j];
                TextView chip = Ui.pill(act, q, false);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                chip.setSingleLine(true);
                chip.setOnClickListener(v -> { input.setText(q); runSearch(q); });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.rightMargin = Ui.dp(act, 6);
                lp.topMargin = Ui.dp(act, 6);
                row.addView(chip, lp);
            }
            hotWrap.addView(row);
        }
        box.addView(hotWrap);

        resultBox = Ui.column(act);
        box.addView(resultBox, lpTop(12));
    }

    private void runSearch(String raw) {
        String q = raw == null ? "" : raw.trim();
        if (q.isEmpty()) {
            Toast.makeText(act, "先输入一个词或一句话", Toast.LENGTH_SHORT).show();
            return;
        }
        lastQuery = q;
        lastHits = searchLocal(q);
        render();
    }

    private List<Hit> searchLocal(String query) {
        String q = query.toLowerCase(Locale.CHINA);
        String[] base = q.split("\\s+");
        java.util.LinkedHashSet<String> tokenSet = new java.util.LinkedHashSet<>();
        for (String b : base) {
            b = b.trim();
            if (b.isEmpty()) continue;
            tokenSet.add(b);
            // 中文不分词：长查询补 2 字切片，避免“公积金提取”匹配不到“公积金：…提取…”
            if (b.length() >= 3) {
                for (int i = 0; i + 2 <= b.length(); i++) tokenSet.add(b.substring(i, i + 2));
            }
        }
        // 常见说法映射：把用户口语一起纳入检索词（不改变原查询）
        for (String[] group : SYNONYM_GROUPS) {
            boolean matched = false;
            for (String g : group) if (q.contains(g)) { matched = true; break; }
            if (matched) for (String g : group) tokenSet.add(g);
        }
        String[] tokens = tokenSet.toArray(new String[0]);
        List<Hit> out = new ArrayList<>();
        // 1) 权益条目
        for (AppData.CatalogItem it : act.data.catalog.values()) {
            StringBuilder sb = new StringBuilder();
            sb.append(it.title).append(' ').append(it.oneLiner).append(' ').append(it.whereToGo).append(' ');
            for (String s : it.whatToDo) sb.append(s).append(' ');
            for (String s : it.whatToGet) sb.append(s).append(' ');
            for (String s : it.materials) sb.append(s).append(' ');
            sb.append(it.caution).append(' ').append(it.deadline);
            int sc = score(it.title + " " + it.oneLiner, sb.toString(), tokens);
            if (sc > 0) {
                Hit h = new Hit(); h.type = 0; h.id = it.id; h.title = it.title;
                h.snippet = it.oneLiner == null ? "" : it.oneLiner; h.tag = "L2".equals(it.level) ? "可办清单" : "权益常识"; h.score = sc;
                out.add(h);
            }
        }
        // 2) 第一课闪卡 + 阶段 + FAQ
        for (java.util.Map.Entry<String, AppData.Guide> e : act.data.guides.entrySet()) {
            String guideKey = e.getKey();
            String roleId = "graduate".equals(guideKey) ? "new-grad" : guideKey;
            AppData.Guide g = e.getValue();
            for (AppData.Lesson l : g.lessons) {
                String body = l.plain + " " + l.remember + " " + TextUtils.join(" ", l.details) + " " + g.quickLabel;
                int sc = score(l.title + " " + l.tag, body, tokens);
                if (sc > 0) {
                    Hit h = new Hit(); h.type = 1; h.id = l.id; h.roleId = roleId; h.title = l.title;
                    h.snippet = l.plain; h.tag = g.quickLabel + " · " + l.tag; h.score = sc + 1;
                    out.add(h);
                }
            }
            for (AppData.Stage st : g.stages) {
                StringBuilder names = new StringBuilder();
                for (String id : st.itemIds) {
                    AppData.CatalogItem it = act.data.catalog.get(id);
                    if (it != null) names.append(it.title).append(' ');
                }
                String body = st.lede + " " + st.tip + " " + names + " " + g.quickLabel;
                int sc = score(st.title + " " + st.shortLabel, body, tokens);
                if (sc > 0) {
                    Hit h = new Hit(); h.type = 1; h.id = st.itemIds.isEmpty() ? "" : st.itemIds.get(0); h.roleId = roleId;
                    h.stageId = st.id; h.title = g.quickLabel + " · " + st.shortLabel + "：" + st.title;
                    h.snippet = st.lede; h.tag = "第一课 · 阶段"; h.score = sc;
                    out.add(h);
                }
            }
            for (AppData.Faq f : g.faqs) {
                int sc = score(f.q, f.q + " " + f.a + " " + g.quickLabel, tokens);
                if (sc > 0) {
                    Hit h = new Hit(); h.type = 1; h.id = g.lessons.isEmpty() ? "" : g.lessons.get(0).id; h.roleId = roleId;
                    h.title = "问：" + f.q; h.snippet = f.a; h.tag = g.quickLabel + " · 常见追问"; h.score = sc;
                    out.add(h);
                }
            }
        }
        // 3) 情景包
        for (AppData.Scenario scn : act.data.scenarios) {
            StringBuilder body = new StringBuilder(scn.subtitle).append(' ').append(scn.kicker).append(' ').append(scn.roles);
            for (AppData.ScenarioItem si : scn.items) {
                AppData.CatalogItem it = act.data.catalog.get(si.id);
                if (it != null) body.append(' ').append(it.title).append(' ').append(it.oneLiner);
            }
            int sc = score(scn.title + " " + scn.kicker, body.toString(), tokens);
            if (sc > 0) {
                Hit h = new Hit(); h.type = 2; h.id = scn.id; h.title = scn.title; h.snippet = scn.subtitle; h.tag = "情景办事包"; h.score = sc + 2;
                out.add(h);
            }
        }
        // 4) 城市
        for (AppData.City c : act.data.cities) {
            String txt = c.label + " " + c.province + " " + c.hotlines;
            int sc = score(c.label + " " + c.province, txt, tokens);
            if (sc > 0) {
                Hit h = new Hit(); h.type = 3; h.id = c.city; h.title = c.label + "（" + c.province + "）城市入口"; h.snippet = "社保 / 医保 / 公积金 / 就业服务官方入口与热线"; h.tag = "城市入口"; h.score = sc;
                out.add(h);
            }
        }
        Collections.sort(out, (a, b) -> Integer.compare(b.score, a.score));
        if (out.size() > 12) out = new ArrayList<>(out.subList(0, 12));
        return out;
    }

    private int score(String title, String body, String[] tokens) {
        String t = title == null ? "" : title.toLowerCase(Locale.CHINA);
        String b = body == null ? "" : body.toLowerCase(Locale.CHINA);
        int sc = 0;
        for (String tok : tokens) {
            if (tok.isEmpty()) continue;
            if (t.contains(tok)) sc += 6;
            int idx = 0, count = 0;
            while ((idx = b.indexOf(tok, idx)) >= 0 && count < 6) { count++; idx += Math.max(1, tok.length()); }
            sc += count * 2;
        }
        return sc;
    }

    private String roleFor(String itemId) {
        for (java.util.Map.Entry<String, AppData.Guide> e : act.data.guides.entrySet()) {
            if (e.getValue().stageOfItem(itemId) != null) return "graduate".equals(e.getKey()) ? "new-grad" : e.getKey();
        }
        return act.role;
    }

    private String localAnswer(String q, List<Hit> hits) {
        if (hits.isEmpty()) {
            return "本地资料里没有直接匹配「" + q + "」的条目。可以换个更具体的说法（如：试用期、社保、医保、公积金、离职、欠薪、失业金、毕业生补贴），或到首页按你的身份领第一课。";
        }
        Hit top = hits.get(0);
        StringBuilder sb = new StringBuilder();
        if (top.type == 0) {
            AppData.CatalogItem it = act.data.catalog.get(top.id);
            if (it != null) {
                sb.append("先看这条：").append(it.title).append("\n");
                if (it.oneLiner != null && !it.oneLiner.isEmpty()) sb.append(it.oneLiner).append("\n");
                if (!it.whatToDo.isEmpty()) {
                    sb.append("\n先做什么：\n");
                    int n = Math.min(4, it.whatToDo.size());
                    for (int i = 0; i < n; i++) sb.append(i + 1).append(". ").append(clip(it.whatToDo.get(i), 90)).append("\n");
                }
                if (!it.materials.isEmpty()) {
                    sb.append("\n要带什么：");
                    int n = Math.min(4, it.materials.size());
                    for (int i = 0; i < n; i++) { if (i > 0) sb.append("；"); sb.append(clip(it.materials.get(i), 42)); }
                    if (it.materials.size() > n) sb.append(" 等 ").append(it.materials.size()).append(" 项");
                    sb.append("\n");
                }
                if (it.whereToGo != null && !it.whereToGo.isEmpty()) sb.append("\n去哪办：").append(clip(it.whereToGo, 100)).append("\n");
                if (it.deadline != null && !it.deadline.isEmpty()) sb.append("什么时候办：").append(clip(it.deadline, 100)).append("\n");
                if (it.caution != null && !it.caution.isEmpty()) sb.append("注意：").append(clip(it.caution, 110)).append("\n");
                sb.append("\n依据：").append("L2".equals(it.level) ? "L2 可办清单" : "L1 权益常识")
                        .append(" · 核验 ").append(it.lastVerified).append(" · 来自 App 内置资料");
                if (it.officialUrl != null && !it.officialUrl.isEmpty()) sb.append(" · 官方入口在展开的步骤里");
            }
        } else {
            sb.append("先看这条：").append(top.title).append("\n");
            if (top.snippet != null && !top.snippet.isEmpty()) sb.append(clip(top.snippet, 180)).append("\n");
            sb.append("\n分类：").append(top.tag).append(" · 点下面结果打开完整").append(top.type == 2 ? "情景包" : "教程").append("。");
        }
        if (hits.size() > 1) {
            sb.append("\n\n其他相关：");
            int n = Math.min(3, hits.size() - 1);
            for (int i = 1; i <= n; i++) sb.append("\n· ").append(hits.get(i).title);
        }
        return sb.toString();
    }

    private String clip(String s, int max) {
        if (s == null) return "";
        String t = s.replace("\n", " ").trim();
        return t.length() > max ? t.substring(0, max) + "…" : t;
    }

    private String buildContext(List<Hit> hits) {
        StringBuilder ctx = new StringBuilder();
        int n = Math.min(4, hits.size());
        for (int i = 0; i < n; i++) {
            Hit h = hits.get(i);
            ctx.append("[").append(i + 1).append("] ").append(h.title).append("（").append(h.tag).append("）\n");
            if (h.type == 0) {
                AppData.CatalogItem it = act.data.catalog.get(h.id);
                if (it != null) {
                    ctx.append("一句话：").append(it.oneLiner).append("\n");
                    ctx.append("怎么做：").append(join(it.whatToDo, "；")).append("\n");
                    ctx.append("材料：").append(join(it.materials, "；")).append("\n");
                    ctx.append("去哪办：").append(it.whereToGo).append("\n");
                    ctx.append("时限：").append(it.deadline).append("\n");
                    ctx.append("注意：").append(it.caution).append("\n");
                    ctx.append("核验：").append(it.lastVerified).append("\n");
                    if (it.officialUrl != null && !it.officialUrl.isEmpty()) ctx.append("官方入口：").append(it.officialUrl).append("\n");
                }
            } else {
                ctx.append(h.snippet).append("\n");
            }
            ctx.append("\n");
        }
        return ctx.toString();
    }

    private String join(List<String> arr, String sep) {
        StringBuilder sb = new StringBuilder();
        for (String s : arr) { if (sb.length() > 0) sb.append(sep); sb.append(s); }
        return sb.toString();
    }

    private void render() {
        resultBox.removeAllViews();
        // 问答卡
        LinearLayout qa = Ui.card(act, Ui.CARD_SOFT, Ui.BORDER);
        qa.addView(Ui.kicker(act, "本地问答 · 带来源"));
        qa.addView(Ui.space(act, 6));
        answerView = Ui.text(act, localAnswer(lastQuery, lastHits), 12.5f, Ui.INK, false);
        answerView.setTextIsSelectable(true);
        qa.addView(answerView);
        LinearLayout aiRow = Ui.row(act);
        TextView aiBtn = Ui.button(act, AiClient.ready(act) ? "联网 AI 展开解释（可选）" : "联网 AI 设置…", 1);
        aiBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        aiBtn.setMinHeight(Ui.dp(act, 36));
        aiBtn.setPadding(Ui.dp(act, 9), Ui.dp(act, 6), Ui.dp(act, 9), Ui.dp(act, 6));
        LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        al.topMargin = Ui.dp(act, 8);
        al.rightMargin = Ui.dp(act, 6);
        aiRow.addView(aiBtn, al);
        TextView copy = Ui.button(act, "复制回答", 1);
        copy.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        copy.setMinHeight(Ui.dp(act, 36));
        copy.setPadding(Ui.dp(act, 9), Ui.dp(act, 6), Ui.dp(act, 9), Ui.dp(act, 6));
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cl.topMargin = Ui.dp(act, 8);
        copy.setOnClickListener(v -> Ui.copyText(act, "没钱回答", answerView.getText().toString()));
        aiRow.addView(copy, cl);
        qa.addView(aiRow);
        qa.addView(Ui.text(act, "本地问答不联网；点“联网 AI 展开解释”会把问题与上面检索到的本地资料发给你配置的接口，不会发送身份证/工资等个人信息。", 10f, Ui.TEXT_3, false), lpTop(6));
        resultBox.addView(qa);
        resultBox.addView(Ui.space(act, 10));

        aiBtn.setOnClickListener(v -> {
            if (!AiClient.ready(act)) {
                showAiConfigDialog();
                return;
            }
            if (!Updates.isNetworkAvailable(act)) { Toast.makeText(act, "当前没有网络，先用本地问答", Toast.LENGTH_SHORT).show(); return; }
            aiBtn.setEnabled(false);
            aiBtn.setText("AI 正在解释…");
            AiClient.ask(act, lastQuery, buildContext(lastHits), new AiClient.Callback() {
                @Override public void onSuccess(String answer, String model) {
                    aiBtn.setEnabled(true);
                    aiBtn.setText("重新联网解释");
                    String shown = answerView.getText().toString();
                    int cut = shown.indexOf("\n\n【联网 AI 解释");
                    if (cut >= 0) shown = shown.substring(0, cut);
                    String clean = answer.replace("**", "").replace("###", "").replace("##", "").replace("#", "").trim();
                    String prefix = "【本地资料回答】\n" + shown + "\n\n【联网 AI 解释 · " + model + "（仅供参考，可能出错，请核对官方）】\n";
                    answerView.setText(prefix + clean + "\n\n依据仍是上面列出的本地条目；具体以当地最新官方文件为准。");
                }
                @Override public void onError(String message) {
                    aiBtn.setEnabled(true);
                    aiBtn.setText("联网 AI 展开解释（重试）");
                    Toast.makeText(act, "AI 解释失败：" + message, Toast.LENGTH_LONG).show();
                }
            });
        });

        if (lastHits.isEmpty()) {
            resultBox.addView(Ui.text(act, "没有匹配的本地条目。试试下面这些相近的问题，或首页身份第一课。", 12f, Ui.TEXT_3, false));
            List<String> sugs = suggestQueries(lastQuery);
            if (!sugs.isEmpty()) {
                resultBox.addView(Ui.text(act, "你是不是想找：", 12, Ui.SEAL_TEXT, true), lpTop(10));
                for (final String sg : sugs) {
                    TextView chip = Ui.pill(act, sg, false);
                    chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    chip.setSingleLine(true);
                    chip.setEllipsize(TextUtils.TruncateAt.END);
                    chip.setOnClickListener(v -> {
                        input.setText(sg);
                        runSearch(sg);
                    });
                    LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    slp.topMargin = Ui.dp(act, 6);
                    resultBox.addView(chip, slp);
                }
            }
            return;
        }
        resultBox.addView(Ui.kicker(act, "找到 " + lastHits.size() + " 条本地结果"));
        resultBox.addView(Ui.space(act, 6));
        for (final Hit h : lastHits) {
            LinearLayout card = Ui.card(act);
            card.setClickable(true);
            card.setBackground(Ui.ripple(Ui.round(Ui.CARD, Ui.BORDER, 15, act)));
            TextView tag = Ui.text(act, h.tag, 10, Ui.SEAL_TEXT, false);
            tag.setBackground(Ui.round(Ui.SEAL_SOFT, 0, 99, act));
            tag.setPadding(Ui.dp(act, 7), Ui.dp(act, 2), Ui.dp(act, 7), Ui.dp(act, 2));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.bottomMargin = Ui.dp(act, 5);
            card.addView(tag, tlp);
            card.addView(Ui.text(act, h.title, 15.5f, Ui.INK, true));
            if (h.snippet != null && !h.snippet.isEmpty()) {
                TextView sn = Ui.text(act, h.snippet, 11.5f, Ui.TEXT_2, false);
                sn.setMaxLines(3);
                sn.setEllipsize(TextUtils.TruncateAt.END);
                sn.setPadding(0, Ui.dp(act, 3), 0, 0);
                card.addView(sn);
            }
            TextView open = Ui.text(act, h.type == 0 ? "看完整步骤与官方入口 →" : (h.type == 1 ? "去第一课看这条 →" : (h.type == 2 ? "打开情景办事包 →" : "打开城市入口 →")), 11.5f, Ui.SEAL_TEXT, false);
            open.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            open.setPadding(0, Ui.dp(act, 6), 0, 0);
            card.addView(open);
            card.setOnClickListener(v -> {
                if (h.type == 0) {
                    String roleId = roleFor(h.id);
                    AppData.Guide g = act.data.guide(roleId);
                    AppData.Stage st = g.stageOfItem(h.id);
                    act.openLessonAt(roleId, st == null ? "" : st.id, h.id);
                } else if (h.type == 1) {
                    if (!TextUtils.isEmpty(h.stageId)) {
                        // 阶段结果：直达对应阶段第一件
                        AppData.Guide g = act.data.guide(h.roleId);
                        act.openLessonAt(h.roleId, h.stageId, h.id);
                    } else {
                        act.openLessonForRole(h.roleId, h.id);
                    }
                } else if (h.type == 2) {
                    act.showOverlay(new ScenarioDetailScreen(act, h.id).view);
                } else {
                    act.setCity(h.id);
                    act.selectTab(3);
                }
            });
            resultBox.addView(card, lpBottom(8));
        }
    }

    /** 无结果时的相近问题建议：按共同汉字比例从本地标题里找候选。 */
    private List<String> suggestQueries(String q) {
        List<String> out = new ArrayList<>();
        String nq = normalizeForSuggest(q);
        if (nq.length() < 2) return out;
        java.util.LinkedHashSet<Character> qset = new java.util.LinkedHashSet<>();
        for (int i = 0; i < nq.length(); i++) qset.add(nq.charAt(i));
        List<String> candidates = new ArrayList<>();
        for (AppData.CatalogItem it : act.data.catalog.values()) candidates.add(it.title.replace("？", "").replace("：", " "));
        for (AppData.Scenario sc : act.data.scenarios) candidates.add(sc.title);
        for (AppData.Guide g : act.data.guides.values()) for (AppData.Lesson l : g.lessons) candidates.add(l.title);
        List<String> scored = new ArrayList<>();
        List<Integer> scores = new ArrayList<>();
        for (String cand : candidates) {
            if (out.contains(cand)) continue;
            String nc = normalizeForSuggest(cand);
            int common = 0;
            for (Character ch : qset) if (nc.indexOf(ch) >= 0) common++;
            double ratio = common / (double) Math.max(1, qset.size());
            if (common >= 2 && ratio >= 0.34) {
                int idx = -1;
                for (int i = 0; i < scores.size(); i++) if (scores.get(i) < common) { idx = i; break; }
                if (idx < 0) { scored.add(cand); scores.add(common); }
                else { scored.add(idx, cand); scores.add(idx, common); }
            }
        }
        for (String s : scored) {
            if (out.size() >= 4) break;
            String shortTitle = s.length() > 22 ? s.substring(0, 22) + "…" : s;
            if (!out.contains(shortTitle)) out.add(shortTitle);
        }
        return out;
    }

    private String normalizeForSuggest(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        String lower = s.toLowerCase(Locale.CHINA);
        for (int i = 0; i < lower.length(); i++) {
            char ch = lower.charAt(i);
            if (Character.isLetterOrDigit(ch)) sb.append(ch);
        }
        return sb.toString();
    }

    private void showAiConfigDialog() {
        LinearLayout col = Ui.column(act);
        col.setPadding(Ui.dp(act, 20), Ui.dp(act, 10), Ui.dp(act, 20), Ui.dp(act, 4));
        col.addView(Ui.text(act, "可选：填任意 OpenAI 兼容的国内模型接口（DeepSeek / 豆包方舟 / 通义等）。不填也能用本地搜索与本地问答；密钥只存本机。", 11.5f, Ui.TEXT_2, false));
        final EditText url = dialogInput("接口地址，如 https://api.deepseek.com/chat/completions", AiClient.url(act));
        final EditText model = dialogInput("模型名，如 deepseek-chat", AiClient.model(act));
        final EditText key = dialogInput("API Key（本地网关可留空）", AiClient.key(act));
        col.addView(url); col.addView(model); col.addView(key);
        new android.app.AlertDialog.Builder(act)
                .setTitle("联网问答设置")
                .setView(col)
                .setPositiveButton("保存", (d, w) -> {
                    AiClient.save(act, url.getText().toString(), model.getText().toString(), key.getText().toString());
                    Toast.makeText(act, AiClient.ready(act) ? "已保存，再点一次即可联网解释" : "需要 https 接口地址与模型名", Toast.LENGTH_LONG).show();
                    render();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private EditText dialogInput(String hint, String value) {
        EditText e = new EditText(act);
        e.setHint(hint);
        e.setText(value == null ? "" : value);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        e.setTextColor(Ui.INK);
        e.setHintTextColor(Ui.TEXT_3);
        e.setSingleLine(true);
        e.setBackground(Ui.round(Ui.CARD, Ui.BORDER, 10, act));
        e.setPadding(Ui.dp(act, 10), Ui.dp(act, 8), Ui.dp(act, 10), Ui.dp(act, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(act, 8);
        e.setLayoutParams(lp);
        return e;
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
