package com.nomoney.app;

import android.graphics.Typeface;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 原生小工具覆盖页：到手工资、灵活就业自缴、离职补偿、公积金月供试算。 */
public class CalcScreen {
    private final MainActivity act;
    public final ScrollView view;
    private final LinearLayout box;
    private final String type;
    private final DecimalFormat money = new DecimalFormat("#,##0.00");

    public CalcScreen(MainActivity a, String type) {
        act = a;
        this.type = type;
        view = new ScrollView(a);
        view.setBackgroundColor(Ui.PAPER);
        view.setFillViewport(true);
        box = Ui.column(a);
        box.setPadding(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 14), Ui.dp(a, 32));
        view.addView(box);
        build();
    }

    private void build() {
        LinearLayout top = Ui.row(act);
        TextView back = Ui.button(act, "← 返回工具", 3);
        back.setOnClickListener(v -> act.closeOverlay());
        top.addView(back);
        box.addView(top);
        box.addView(Ui.space(act, 4));
        if ("salary".equals(type)) buildSalary();
        else if ("flex".equals(type)) buildFlex();
        else if ("severance".equals(type)) buildSeverance();
        else buildFund();
    }

    private EditText field(String label, String hint, String def, boolean decimal) {
        TextView l = Ui.text(act, label, 12.5f, Ui.INK, true);
        l.setPadding(0, Ui.dp(act, 8), 0, Ui.dp(act, 4));
        box.addView(l);
        EditText e = new EditText(act);
        e.setHint(hint);
        e.setText(def);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        e.setTextColor(Ui.INK);
        e.setHintTextColor(Ui.TEXT_3);
        e.setSingleLine(true);
        e.setInputType(decimal ? InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL : InputType.TYPE_CLASS_NUMBER);
        e.setBackground(Ui.round(Ui.CARD, Ui.BORDER, 11, act));
        e.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
        box.addView(e, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return e;
    }

    private TextView resultCard() {
        TextView r = Ui.text(act, "", 13f, Ui.INK, false);
        r.setBackground(Ui.round(Ui.CARD_SOFT, Ui.BORDER, 14, act));
        r.setPadding(Ui.dp(act, 13), Ui.dp(act, 12), Ui.dp(act, 13), Ui.dp(act, 12));
        r.setTextIsSelectable(true);
        r.setLineSpacing(Ui.dp(act, 5), 1.0f);
        return r;
    }

    private double num(EditText e, double fallback) {
        try {
            String s = e.getText().toString().trim().replace(",", "");
            if (s.isEmpty()) return fallback;
            return Double.parseDouble(s);
        } catch (Exception ex) { return fallback; }
    }

    private String yuan(double v) { return "¥" + money.format(v); }

    // ---------------- 1. 职工到手工资 ----------------

    private void buildSalary() {
        box.addView(Ui.text(act, "到手工资估算", 22, Ui.INK, true));
        box.addView(Ui.text(act, "按常见职工个人比例估算：养老 8% + 医疗 2% + 失业 0.5%，公积金比例可改；结果仅供参考，以工资条为准。", 12f, Ui.TEXT_2, false));
        final EditText salary = field("税前月薪（元）", "例如 8000", "8000", true);
        final EditText fund = field("公积金个人缴存比例（%）", "5–12，填 0 表示不交", "7", true);
        final EditText special = field("专项附加扣除（元/月）", "租房、子女教育等合计，没有填 0", "0", true);
        TextView btn = Ui.button(act, "算一算到手多少", 0);
        box.addView(btn, lpTop(12));
        final TextView res = resultCard();
        box.addView(res, lpTop(10));
        btn.setOnClickListener(v -> {
            double s = num(salary, 0);
            if (s <= 0) { res.setText("请先填一个大于 0 的税前月薪。"); return; }
            double fr = Math.max(0, Math.min(30, num(fund, 7))) / 100.0;
            double sp = Math.max(0, num(special, 0));
            double pension = s * 0.08, medical = s * 0.02, unemp = s * 0.005, fundV = s * fr;
            double social = pension + medical + unemp;
            double taxableMonth = Math.max(0, s - social - fundV - 5000 - sp);
            double annual = taxableMonth * 12;
            double[][] brackets = {{36000, 0.03, 0}, {144000, 0.10, 2520}, {300000, 0.20, 16920}, {420000, 0.25, 31920}, {660000, 0.30, 52920}, {960000, 0.35, 85920}, {Double.MAX_VALUE, 0.45, 181920}};
            double annualTax = 0;
            for (double[] b : brackets) if (annual <= b[0]) { annualTax = Math.max(0, annual * b[1] - b[2]); break; }
            double tax = annualTax / 12.0;
            double net = s - social - fundV - tax;
            res.setText("估算到手：约 " + yuan(net) + " / 月\n\n"
                    + "养老 8%：" + yuan(pension) + "\n"
                    + "医疗 2%：" + yuan(medical) + "\n"
                    + "失业 0.5%：" + yuan(unemp) + "\n"
                    + "公积金 " + String.format(Locale.CHINA, "%.1f", fr * 100) + "%：" + yuan(fundV) + "\n"
                    + "估算个税：" + yuan(tax) + "\n"
                    + "————————————\n"
                    + "注意：实际按累计预扣预缴、当地医保/失业费率与缴费基数上下限计算，大病保险、补充公积金等未计入；工资条对不上时，先看工资条「应发、五险一金、个税」三项。");
        });
    }

    // ---------------- 2. 灵活就业自缴社保 ----------------

    private void buildFlex() {
        box.addView(Ui.text(act, "灵活就业社保月缴试算", 22, Ui.INK, true));
        box.addView(Ui.text(act, "用 52 城规则文件里的养老 / 医保缴费基数上下限和费率估算；基数可在上下限内自己改。", 12f, Ui.TEXT_2, false));
        box.addView(Ui.space(act, 10));
        final List<String> labels = new ArrayList<>();
        final List<AppData.City> cities = act.data.cities;
        int selected = 0;
        for (int i = 0; i < cities.size(); i++) {
            labels.add(cities.get(i).label + "（" + cities.get(i).province + "）");
            if (cities.get(i).city.equals(act.cityId)) selected = i;
        }
        final Spinner spinner = new Spinner(act);
        ArrayAdapter<String> ad = new ArrayAdapter<>(act, android.R.layout.simple_spinner_item, labels);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(ad);
        spinner.setSelection(selected, false);
        spinner.setBackground(Ui.round(Ui.CARD, Ui.BORDER, 11, act));
        spinner.setPadding(Ui.dp(act, 8), Ui.dp(act, 4), Ui.dp(act, 8), Ui.dp(act, 4));
        box.addView(spinner, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(Ui.text(act, "选城市后，下面两行会自动填当地最低基数，可手动改高。", 10.5f, Ui.TEXT_3, false));

        TextView pensionLabel = Ui.text(act, "养老缴费基数（元/月）", 12.5f, Ui.INK, true);
        pensionLabel.setPadding(0, Ui.dp(act, 8), 0, Ui.dp(act, 4));
        box.addView(pensionLabel);
        final EditText pensionBase = inputOnly("0");
        box.addView(pensionBase, lpFull());
        TextView medicalLabel = Ui.text(act, "医保缴费基数（元/月）", 12.5f, Ui.INK, true);
        medicalLabel.setPadding(0, Ui.dp(act, 8), 0, Ui.dp(act, 4));
        box.addView(medicalLabel);
        final EditText medicalBase = inputOnly("0");
        box.addView(medicalBase, lpFull());

        final TextView cityNote = Ui.text(act, "", 11f, Ui.TEXT_3, false);
        cityNote.setPadding(0, Ui.dp(act, 6), 0, 0);
        box.addView(cityNote);
        final LinearLayout sourceRow = Ui.row(act);
        box.addView(sourceRow);
        final TextView res = resultCard();
        final TextView btn = Ui.button(act, "算每月要交多少", 0);
        box.addView(btn, lpTop(12));
        box.addView(res, lpTop(10));

        final int[] idx = {selected};
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (position < 0 || position >= cities.size()) return;
                idx[0] = position;
                AppData.CityCalc c = act.data.calc(cities.get(position).city);
                sourceRow.removeAllViews();
                if (c == null) {
                    cityNote.setText("该城市暂无计算参数，请用官方入口或拨 12333 咨询。");
                    pensionBase.setText("0"); medicalBase.setText("0");
                } else {
                    cityNote.setText(c.name + " · 规则年度 " + c.year + " · 核验 " + c.lastCheckedAt
                            + "\n养老基数 " + Math.round(c.pensionMin) + "–" + Math.round(c.pensionMax) + "（费率 " + fmtPct(c.pensionRate) + "）"
                            + "；医保基数 " + Math.round(c.medicalMin) + "–" + Math.round(c.medicalMax) + "（费率 " + fmtPct(c.medicalRate) + "）"
                            + (c.minWage > 0 ? "\n当地月最低工资：" + Math.round(c.minWage) + " 元" : ""));
                    pensionBase.setText(String.valueOf(Math.round(c.pensionMin)));
                    medicalBase.setText(String.valueOf(Math.round(c.medicalMin)));
                    populateSources(sourceRow, c);
                }
                res.setText("");
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        btn.setOnClickListener(v -> {
            String city = cities.get(idx[0]).city;
            AppData.CityCalc c = act.data.calc(city);
            if (c == null) { res.setText("这个城市暂时没有计算参数，请到「城市入口」打开当地官网或拨 12333 咨询。"); return; }
            double pb = num(pensionBase, c.pensionMin), mb = num(medicalBase, c.medicalMin);
            double pbc = Math.max(c.pensionMin, Math.min(c.pensionMax, pb));
            double mbc = Math.max(c.medicalMin, Math.min(c.medicalMax, mb));
            double pAmt = pbc * c.pensionRate, mAmt = mbc * c.medicalRate;
            double minTotal = c.pensionMin * c.pensionRate + c.medicalMin * c.medicalRate;
            double maxTotal = c.pensionMax * c.pensionRate + c.medicalMax * c.medicalRate;
            StringBuilder sb = new StringBuilder();
            sb.append(c.name).append(" · 灵活就业自己交（估算）\n\n");
            sb.append("养老：基数 ").append(Math.round(pbc)).append(" × ").append(fmtPct(c.pensionRate)).append(" = ").append(yuan(pAmt)).append(" / 月");
            if (pb != pbc) sb.append("（基数超出范围，已按 ").append(Math.round(pbc)).append(" 算）");
            sb.append("\n医保：基数 ").append(Math.round(mbc)).append(" × ").append(fmtPct(c.medicalRate)).append(" = ").append(yuan(mAmt)).append(" / 月");
            if (mb != mbc) sb.append("（基数超出范围，已按 ").append(Math.round(mbc)).append(" 算）");
            sb.append("\n————————————\n合计：约 ").append(yuan(pAmt + mAmt)).append(" / 月\n")
                    .append("当地最低档约 ").append(yuan(minTotal)).append(" / 月；最高档约 ").append(yuan(maxTotal)).append(" / 月。\n\n")
                    .append("只算养老 + 医保，不含大病/补充险或失业保险（各地政策不同）；数据来自 public/rules/").append(city).append(".json，核验 ").append(c.lastCheckedAt).append("，具体以当地最新文件为准。");
            res.setText(sb.toString());
        });
        // 初次填充
        AppData.CityCalc c0 = act.data.calc(cities.get(idx[0]).city);
        if (c0 != null) {
            cityNote.setText(c0.name + " · 规则年度 " + c0.year + " · 核验 " + c0.lastCheckedAt
                    + "\n养老基数 " + Math.round(c0.pensionMin) + "–" + Math.round(c0.pensionMax) + "（费率 " + fmtPct(c0.pensionRate) + "）"
                    + "；医保基数 " + Math.round(c0.medicalMin) + "–" + Math.round(c0.medicalMax) + "（费率 " + fmtPct(c0.medicalRate) + "）"
                    + (c0.minWage > 0 ? "\n当地月最低工资：" + Math.round(c0.minWage) + " 元" : ""));
            pensionBase.setText(String.valueOf(Math.round(c0.pensionMin)));
            medicalBase.setText(String.valueOf(Math.round(c0.medicalMin)));
            populateSources(sourceRow, c0);
        }
    }

    private void populateSources(LinearLayout row, final AppData.CityCalc c) {
        row.removeAllViews();
        if (c == null) return;
        if (c.pensionSourceUrl != null && c.pensionSourceUrl.startsWith("http")) {
            row.addView(sourceBtn("养老基数依据 ↗", c.pensionSourceUrl, c.pensionSourceTitle));
        }
        if (c.medicalSourceUrl != null && c.medicalSourceUrl.startsWith("http")) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = Ui.dp(act, 6);
            lp.topMargin = Ui.dp(act, 6);
            row.addView(sourceBtn("医保依据 ↗", c.medicalSourceUrl, c.medicalSourceTitle), lp);
        }
    }

    private TextView sourceBtn(String label, final String url, final String title) {
        TextView b = Ui.button(act, label, 1);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        b.setMinHeight(Ui.dp(act, 32));
        b.setPadding(Ui.dp(act, 9), Ui.dp(act, 4), Ui.dp(act, 9), Ui.dp(act, 4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(act, 6);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> Ui.openUrl(act, url));
        return b;
    }

    private String fmtPct(double r) { return String.format(Locale.CHINA, "%.2f%%", r * 100); }

    private EditText inputOnly(String def) {
        EditText e = new EditText(act);
        e.setText(def);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        e.setTextColor(Ui.INK);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setBackground(Ui.round(Ui.CARD, Ui.BORDER, 11, act));
        e.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
        return e;
    }

    // ---------------- 3. 离职补偿 N / N+1 / 2N ----------------

    private void buildSeverance() {
        box.addView(Ui.text(act, "离职补偿试算（N / N+1 / 2N）", 22, Ui.INK, true));
        box.addView(Ui.text(act, "按《劳动合同法》常见口径估算；月平均工资指离职前 12 个月平均应得工资。", 12f, Ui.TEXT_2, false));
        final EditText wage = field("离职前 12 个月平均工资（元/月）", "例如 6000", "6000", true);
        final EditText years = field("在这家单位工作了多久（年）", "可填小数，如 2.5 表示 2 年 6 个月", "2", true);
        box.addView(Ui.text(act, "属于哪种情况？", 12.5f, Ui.INK, true), lpTop(10));
        final RadioGroup rg = new RadioGroup(act);
        rg.setOrientation(RadioGroup.VERTICAL);
        String[] opts = {"N：协商解除 / 合同到期单位不续签", "N+1：单位未提前 30 天书面通知就解除（代通知金）", "2N：单位违法解除劳动合同（赔偿金）"};
        for (int i = 0; i < opts.length; i++) {
            RadioButton rb = new RadioButton(act);
            rb.setId(8000 + i);
            rb.setText(opts[i]);
            rb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            rb.setTextColor(Ui.INK);
            rb.setPadding(0, Ui.dp(act, 3), 0, Ui.dp(act, 3));
            rg.addView(rb);
        }
        rg.check(8000);
        box.addView(rg, lpTop(4));
        TextView btn = Ui.button(act, "算一算能拿多少补偿", 0);
        box.addView(btn, lpTop(10));
        final TextView res = resultCard();
        box.addView(res, lpTop(10));
        btn.setOnClickListener(v -> {
            double w = num(wage, 0), y = num(years, 0);
            if (w <= 0 || y <= 0) { res.setText("请填写大于 0 的平均工资和工作年限。"); return; }
            int full = (int) Math.floor(y);
            double rem = y - full;
            double months = full + (rem >= 0.5 ? 1 : (rem > 0 ? 0.5 : 0));
            int mode = rg.getCheckedRadioButtonId() - 8000;
            double comp = w * months * (mode == 2 ? 2 : 1);
            double plus = mode == 1 ? w : 0;
            String[] names = {"N（经济补偿）", "N+1（经济补偿 + 代通知金）", "2N（违法解除赔偿金）"};
            res.setText("估算：约 " + yuan(comp + plus) + "\n\n"
                    + "计薪年限折算：" + y + " 年 → 按 " + fmtMonths(months) + " 个月工资计算\n"
                    + names[Math.max(0, Math.min(2, mode))] + "：" + yuan(comp) + (plus > 0 ? " + 代通知金 " + yuan(plus) : "") + "\n\n"
                    + "规则：每满 1 年支付 1 个月；6 个月以上不满 1 年按 1 年算；不满 6 个月支付半个月。\n"
                    + "注意：若你的月工资高于当地上年度职工月平均工资 3 倍，补偿标准按 3 倍封顶、年限最高 12 年；2N 与 N+1 不叠加。具体以当地口径和仲裁/判决为准。");
        });
    }

    private String fmtMonths(double m) { return m == Math.floor(m) ? String.valueOf((int) m) : String.valueOf(m); }

    // ---------------- 4. 公积金贷款月供 ----------------

    private void buildFund() {
        box.addView(Ui.text(act, "公积金贷款月供试算", 22, Ui.INK, true));
        box.addView(Ui.text(act, "按等额本息估算；利率可改，实际额度与利率以当地公积金中心为准。", 12f, Ui.TEXT_2, false));
        final EditText amount = field("贷款金额（万元）", "例如 50", "50", true);
        final EditText yearsEdit = field("贷款年限（年）", "例如 20", "20", true);
        final EditText rate = field("年利率（%）", "可改，例如 2.85；不确定就问 12329", "2.85", true);
        TextView btn = Ui.button(act, "算每月月供", 0);
        box.addView(btn, lpTop(12));
        final TextView res = resultCard();
        box.addView(res, lpTop(10));
        btn.setOnClickListener(v -> {
            double p = num(amount, 0) * 10000.0, y = num(yearsEdit, 0), r = num(rate, 0) / 100.0 / 12.0;
            if (p <= 0 || y <= 0) { res.setText("请填写大于 0 的贷款金额和年限。"); return; }
            int n = (int) Math.round(y * 12);
            if (n <= 0 || n > 600) { res.setText("贷款年限请填 1–50 年之间。"); return; }
            double m;
            if (Math.abs(r) < 1e-9) m = p / n;
            else {
                double pow = Math.pow(1 + r, n);
                m = p * r * pow / (pow - 1);
            }
            double total = m * n;
            res.setText("等额本息：每月约 " + yuan(m) + "\n\n"
                    + "贷款本金：" + yuan(p) + "\n"
                    + "总利息：约 " + yuan(total - p) + "\n"
                    + "连本带息合计：约 " + yuan(total) + "\n\n"
                    + "计算口径：年利率 " + String.format(Locale.CHINA, "%.3f", num(rate, 0)) + "% 按等额本息（月利率 = 年利率 ÷ 12）；不包含提前还款、利率调整与担保费。");
        });
    }

    private LinearLayout.LayoutParams lpTop(float dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(act, dp);
        return lp;
    }

    private LinearLayout.LayoutParams lpFull() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
}
