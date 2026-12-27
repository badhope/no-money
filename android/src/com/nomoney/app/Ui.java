package com.nomoney.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** 原生纸墨风 UI 小工具：颜色、圆角卡片、文字、按钮、分享与外链。 */
public final class Ui {
    private Ui() {}

    public static final int PAPER = Color.parseColor("#f7f2e7");
    public static final int CARD = Color.parseColor("#fdfbf5");
    public static final int CARD_SOFT = Color.parseColor("#f1eadb");
    public static final int INK = Color.parseColor("#1c2520");
    public static final int TEXT = Color.parseColor("#2a241d");
    public static final int TEXT_2 = Color.parseColor("#51483a");
    public static final int TEXT_3 = Color.parseColor("#877a64");
    public static final int BORDER = Color.parseColor("#ddd3bf");
    public static final int SEAL = Color.parseColor("#b23f2a");
    public static final int SEAL_DARK = Color.parseColor("#963120");
    public static final int SEAL_SOFT = Color.parseColor("#f1ddd5");
    public static final int SEAL_TEXT = Color.parseColor("#9a3322");
    public static final int GOLD = Color.parseColor("#b8862e");
    public static final int SUCCESS = Color.parseColor("#2e7a5d");
    public static final int SUCCESS_SOFT = Color.parseColor("#e7f1ea");
    public static final int WARN = Color.parseColor("#b7791f");
    public static final int WARN_SOFT = Color.parseColor("#fbf1dd");
    public static final int DARK_GREEN = Color.parseColor("#21453a");

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    public static int sp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, c.getResources().getDisplayMetrics()));
    }

    public static GradientDrawable round(int fill, int stroke, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        if (stroke != 0) g.setStroke(dp(c, 1), stroke);
        return g;
    }

    public static Drawable ripple(Drawable bg) {
        return new RippleDrawable(ColorStateList.valueOf(0x22000000), bg, null);
    }

    public static TextView text(Context c, CharSequence s, float sizeSp, int color, boolean serifBold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        t.setTextColor(color);
        t.setLineSpacing(dp(c, 3), 1.0f);
        if (serifBold) t.setTypeface(Typeface.create("serif", Typeface.BOLD));
        return t;
    }

    public static TextView title(Context c, float sizeSp, String colorHex) {
        TextView t = text(c, "", sizeSp, Color.parseColor(colorHex), true);
        t.setLineSpacing(dp(c, 2), 1.04f);
        return t;
    }

    public static TextView styledTitle(Context c, String lead, String em, String tail, float sizeSp) {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        sb.append(lead == null ? "" : lead);
        int start = sb.length();
        sb.append(em == null ? "" : em);
        int end = sb.length();
        sb.append(tail == null ? "" : tail);
        if (end > start) sb.setSpan(new ForegroundColorSpan(SEAL), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView t = text(c, sb, sizeSp, INK, true);
        t.setLineSpacing(dp(c, 2), 1.05f);
        return t;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = column(c);
        l.setBackground(round(CARD, BORDER, 16, c));
        l.setPadding(dp(c, 14), dp(c, 13), dp(c, 14), dp(c, 13));
        l.setElevation(dp(c, 1.5f));
        return l;
    }

    public static LinearLayout card(Context c, int fill, int stroke) {
        LinearLayout l = column(c);
        l.setBackground(round(fill, stroke, 16, c));
        l.setPadding(dp(c, 14), dp(c, 13), dp(c, 14), dp(c, 13));
        l.setElevation(dp(c, 1.2f));
        return l;
    }

    public static View space(Context c, float dp) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, dp)));
        return v;
    }

    public static View gap(Context c, float dpWide) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(c, dpWide), 1));
        return v;
    }

    public static View divider(Context c) {
        View v = new View(c);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.8f)));
        lp.topMargin = dp(c, 8);
        lp.bottomMargin = dp(c, 8);
        v.setLayoutParams(lp);
        v.setBackgroundColor(Color.parseColor("#e7dfcf"));
        return v;
    }

    public static LinearLayout kicker(Context c, String label) {
        LinearLayout row = row(c);
        View line = new View(c);
        line.setLayoutParams(new LinearLayout.LayoutParams(dp(c, 18), dp(c, 2)));
        line.setBackgroundColor(SEAL);
        TextView t = text(c, label, 11, SEAL_TEXT, false);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.leftMargin = dp(c, 7);
        row.addView(line);
        row.addView(t, tlp);
        return row;
    }

    /** style: 0=墨色主按钮，1=纸色次按钮，2=朱砂按钮，3=文字按钮 */
    public static TextView button(Context c, String label, int style) {
        TextView b = new TextView(c);
        b.setText(label);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, style == 3 ? 12 : 13);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(c, 42));
        b.setPadding(dp(c, 14), dp(c, 9), dp(c, 14), dp(c, 9));
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setClickable(true);
        b.setFocusable(true);
        int fill, stroke, color;
        if (style == 0) { fill = INK; stroke = INK; color = PAPER; }
        else if (style == 2) { fill = SEAL; stroke = SEAL; color = Color.WHITE; }
        else if (style == 3) { fill = Color.TRANSPARENT; stroke = 0; color = SEAL_TEXT; b.setPadding(dp(c, 6), dp(c, 3), dp(c, 6), dp(c, 3)); b.setMinHeight(0); }
        else { fill = CARD; stroke = BORDER; color = TEXT; }
        Drawable bg = style == 3 ? null : ripple(round(fill, stroke, 11, c));
        b.setBackground(bg);
        b.setTextColor(color);
        return b;
    }

    public static TextView pill(Context c, String label, boolean active) {
        TextView t = text(c, label, 12, active ? Color.WHITE : TEXT_2, false);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 13), dp(c, 7), dp(c, 13), dp(c, 7));
        t.setBackground(ripple(round(active ? SEAL : CARD, active ? SEAL : BORDER, 99, c)));
        t.setClickable(true);
        return t;
    }

    public static void openUrl(Activity activity, String url) {
        if (url == null || url.isEmpty()) {
            Toast.makeText(activity, "这条没有官方链接", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            activity.startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(activity, "没有可打开链接的浏览器", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(activity, "打不开这个链接", Toast.LENGTH_SHORT).show();
        }
    }

    public static void shareText(Activity activity, String title, String text) {
        try {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_SUBJECT, title);
            i.putExtra(Intent.EXTRA_TEXT, text);
            activity.startActivity(Intent.createChooser(i, title));
        } catch (Exception e) {
            Toast.makeText(activity, "没有可分享的应用", Toast.LENGTH_SHORT).show();
        }
    }

    public static void marginTop(View v, Context c, float dp) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof LinearLayout.LayoutParams) ((LinearLayout.LayoutParams) lp).topMargin = dp(c, dp);
        v.setLayoutParams(lp);
    }

    public static void marginBottom(View v, Context c, float dp) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof LinearLayout.LayoutParams) ((LinearLayout.LayoutParams) lp).bottomMargin = dp(c, dp);
        v.setLayoutParams(lp);
    }
    public static void dial(Activity activity, String number) {
        if (number == null) number = "";
        String clean = number.replaceAll("[^0-9+\\-]", "");
        if (clean.isEmpty()) {
            Toast.makeText(activity, "没有可拨打的号码", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent i = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + clean));
            activity.startActivity(i);
        } catch (Exception e) {
            Toast.makeText(activity, "这台手机无法打开拨号盘", Toast.LENGTH_SHORT).show();
        }
    }

    public static void copyText(Activity activity, String label, String text) {
        try {
            android.content.ClipboardManager cm = (android.content.ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(android.content.ClipData.newPlainText(label, text));
            Toast.makeText(activity, "已复制", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(activity, "复制失败", Toast.LENGTH_SHORT).show();
        }
    }

}
