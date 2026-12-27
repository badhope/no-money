package com.nomoney.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** 清单导出：原生 Bitmap 分享图 + 原生 PdfDocument PDF，不需要 WebView 或第三方库。 */
public final class ExportHelper {
    private ExportHelper() {}

    private static class Row {
        String stage = "", title = "", state = "";
        boolean done;
    }

    private static List<Row> rows(Context ctx, AppData data, List<String> itemIds, boolean showStage) {
        Set<String> done = ctx.getSharedPreferences("nomoney_native", Context.MODE_PRIVATE).getStringSet("done_items", new HashSet<>());
        List<Row> out = new ArrayList<>();
        String lastStage = null;
        for (String id : itemIds) {
            AppData.CatalogItem it = data.catalog.get(id);
            if (it == null) continue;
            Row r = new Row();
            r.title = it.title;
            r.done = done != null && done.contains(id);
            r.state = r.done ? "已办" : "";
            if (showStage) {
                String st = stageFor(data, id);
                if (st != null && !st.isEmpty() && !st.equals(lastStage)) {
                    r.stage = st;
                    lastStage = st;
                }
            }
            out.add(r);
        }
        return out;
    }

    private static String stageFor(AppData data, String itemId) {
        for (AppData.Guide g : data.guides.values()) {
            AppData.Stage st = g.stageOfItem(itemId);
            if (st != null) return st.shortLabel;
        }
        return "";
    }

    private static StaticLayout layout(Context ctx, String text, TextPaint tp, int width, int maxLines) {
        StaticLayout.Builder b = StaticLayout.Builder.obtain(text, 0, text.length(), tp, Math.max(40, width))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4f, 1.0f)
                .setIncludePad(false)
                .setMaxLines(Math.max(1, maxLines))
                .setEllipsize(TextUtils.TruncateAt.END);
        return b.build();
    }

    private static File exportsDir(Context ctx) {
        File d = new File(ctx.getCacheDir(), "exports");
        if (!d.exists()) //noinspection ResultOfMethodCallIgnored
            d.mkdirs();
        return d;
    }

    private static void share(Activity act, File f, String mime, String chooserTitle) {
        Uri uri = LocalFileProvider.uri("exports", f.getName());
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType(mime);
        i.putExtra(Intent.EXTRA_STREAM, uri);
        i.putExtra(Intent.EXTRA_SUBJECT, chooserTitle);
        i.setClipData(android.content.ClipData.newRawUri("清单", uri));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        act.startActivity(Intent.createChooser(i, chooserTitle));
    }

    // ---------------- PNG 长图 ----------------

    public static void shareChecklistPng(Activity act, AppData data, String title, String subtitle, List<String> itemIds, boolean showStage) {
        try {
            File f = buildChecklistPng(act, data, title, subtitle, itemIds, showStage);
            share(act, f, "image/png", "分享清单图片");
        } catch (Exception e) {
            Toast.makeText(act, "生成图片失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static File buildChecklistPng(Context ctx, AppData data, String title, String subtitle, List<String> itemIds, boolean showStage) throws Exception {
        int W = 1080, padding = 72, textW = W - padding * 2;
        List<Row> rows = rows(ctx, data, itemIds, showStage);
        TextPaint titleTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); titleTp.setTypeface(Typeface.create("serif", Typeface.BOLD)); titleTp.setColor(Ui.INK); titleTp.setTextSize(60f);
        TextPaint subTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); subTp.setColor(Ui.TEXT_2); subTp.setTextSize(30f);
        TextPaint stageTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); stageTp.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL)); stageTp.setColor(Ui.SEAL_TEXT); stageTp.setTextSize(30f);
        TextPaint itemTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); itemTp.setColor(Ui.INK); itemTp.setTextSize(38f);
        TextPaint doneTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); doneTp.setColor(0xFF8f8473); doneTp.setTextSize(38f); doneTp.setStrikeThruText(true);
        TextPaint footTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); footTp.setColor(Ui.TEXT_3); footTp.setTextSize(26f);
        TextPaint stateTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); stateTp.setColor(Ui.SUCCESS); stateTp.setTextSize(28f); stateTp.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

        StaticLayout titleLayout = layout(ctx, title, titleTp, textW, 3);
        StaticLayout subLayout = layout(ctx, subtitle, subTp, textW, 3);
        List<StaticLayout> itemLayouts = new ArrayList<>();
        List<StaticLayout> stageLayouts = new ArrayList<>();
        int height = padding + titleLayout.getHeight() + 24 + subLayout.getHeight() + 42 + 70;
        for (Row r : rows) {
            StaticLayout sl = layout(ctx, r.title, r.done ? doneTp : itemTp, textW - 86, 3);
            itemLayouts.add(sl);
            if (r.stage != null && !r.stage.isEmpty()) {
                StaticLayout stl = layout(ctx, "▍" + r.stage, stageTp, textW, 1);
                stageLayouts.add(stl);
                height += stl.getHeight() + 20;
            } else stageLayouts.add(null);
            height += Math.max(52, sl.getHeight()) + 34;
        }
        height += 150;
        height = Math.max(900, Math.min(12000, height));
        Bitmap bmp = Bitmap.createBitmap(W, height, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(Ui.PAPER);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // 顶部朱砂线 + 标题
        p.setColor(Ui.SEAL); c.drawRect(padding, padding - 26, padding + 96, padding - 18, p);
        int y = padding;
        c.save(); c.translate(padding, y); titleLayout.draw(c); c.restore(); y += titleLayout.getHeight() + 24;
        c.save(); c.translate(padding, y); subLayout.draw(c); c.restore(); y += subLayout.getHeight() + 36;
        p.setColor(0xFFDDD3BF); c.drawRect((float) padding, (float) y, (float) (W - padding), (float) (y + 2), p); y += 34;

        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            StaticLayout stl = stageLayouts.get(i);
            if (stl != null) {
                c.save(); c.translate(padding, y); stl.draw(c); c.restore();
                y += stl.getHeight() + 20;
            }
            float box = 44f;
            RectF rf = new RectF(padding, y + 6, padding + box, y + 6 + box);
            if (r.done) {
                p.setStyle(Paint.Style.FILL); p.setColor(Ui.SUCCESS); c.drawRoundRect(rf, 9, 9, p);
                p.setColor(Color.WHITE); p.setStrokeWidth(5f); p.setStyle(Paint.Style.STROKE);
                c.drawLine(padding + 10, y + 29, padding + 19, y + 38, p);
                c.drawLine(padding + 19, y + 38, padding + 34, y + 19, p);
                p.setStyle(Paint.Style.FILL);
            } else {
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3f); p.setColor(0xFFC9BBA4); c.drawRoundRect(rf, 9, 9, p);
                p.setStyle(Paint.Style.FILL);
            }
            StaticLayout sl = itemLayouts.get(i);
            c.save(); c.translate(padding + 70, y); sl.draw(c); c.restore();
            if (r.done) c.drawText("已办 ✓", W - padding - 150, y + 38, stateTp);
            y += Math.max(52, sl.getHeight()) + 34;
        }
        // 页脚
        p.setColor(0xFFDDD3BF); c.drawRect((float) padding, (float) y, (float) (W - padding), (float) (y + 2), p); y += 34;
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(new Date());
        StaticLayout foot = layout(ctx, "只存本机 · 数据核验 " + data.dataVersion + " · 生成于 " + date + "\n来自「没钱 No Money」· 劳动者办事手册", footTp, textW, 3);
        c.save(); c.translate(padding, y); foot.draw(c); c.restore();
        // 朱砂印章
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5f); p.setColor(0xCC9E2F24);
        float cx = W - padding - 66, cy = height - padding - 66;
        c.drawCircle(cx, cy, 54, p);
        p.setStyle(Paint.Style.FILL); p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.create("serif", Typeface.BOLD)); p.setTextSize(46f);
        c.drawText("没", cx, cy + 16, p);
        File f = new File(exportsDir(ctx), "checklist_" + System.currentTimeMillis() + ".png");
        FileOutputStream fos = new FileOutputStream(f);
        bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        fos.close();
        bmp.recycle();
        return f;
    }

    // ---------------- PDF ----------------

    public static void shareChecklistPdf(Activity act, AppData data, String title, String subtitle, List<String> itemIds, boolean showStage) {
        try {
            File f = buildChecklistPdf(act, data, title, subtitle, itemIds, showStage);
            share(act, f, "application/pdf", "分享清单 PDF");
        } catch (Exception e) {
            Toast.makeText(act, "生成 PDF 失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static File buildChecklistPdf(Context ctx, AppData data, String title, String subtitle, List<String> itemIds, boolean showStage) throws Exception {
        int PW = 595, PH = 842, margin = 40, textW = PW - margin * 2;
        PdfDocument doc = new PdfDocument();
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        TextPaint titleTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); titleTp.setTypeface(Typeface.create("serif", Typeface.BOLD)); titleTp.setColor(Ui.INK); titleTp.setTextSize(21f);
        TextPaint subTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); subTp.setColor(Ui.TEXT_2); subTp.setTextSize(10.5f);
        TextPaint stageTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); stageTp.setColor(Ui.SEAL_TEXT); stageTp.setTextSize(11f); stageTp.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        TextPaint itemTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); itemTp.setColor(Ui.INK); itemTp.setTextSize(12f);
        TextPaint doneTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); doneTp.setColor(0xFF8f8473); doneTp.setTextSize(12f); doneTp.setStrikeThruText(true);
        TextPaint footTp = new TextPaint(Paint.ANTI_ALIAS_FLAG); footTp.setColor(Ui.TEXT_3); footTp.setTextSize(8.5f);

        int pageNo = 1, y = 0;
        PdfDocument.Page page = null;
        Canvas c = null;
        // 开第一页
        page = doc.startPage(new PdfDocument.PageInfo.Builder(PW, PH, pageNo).create());
        c = page.getCanvas();
        c.drawColor(Ui.PAPER);
        p.setColor(Ui.SEAL); c.drawRect(margin, margin - 8, margin + 42, margin - 5, p);
        y = margin;
        StaticLayout tl = layout(ctx, title, titleTp, textW, 3); c.save(); c.translate(margin, y); tl.draw(c); c.restore(); y += tl.getHeight() + 8;
        StaticLayout sl = layout(ctx, subtitle, subTp, textW, 3); c.save(); c.translate(margin, y); sl.draw(c); c.restore(); y += sl.getHeight() + 16;

        List<Row> rows = rows(ctx, data, itemIds, showStage);
        for (Row r : rows) {
            int extraStage = 0;
            StaticLayout stageL = null;
            if (r.stage != null && !r.stage.isEmpty()) {
                stageL = layout(ctx, "▍" + r.stage, stageTp, textW, 1);
                extraStage = stageL.getHeight() + 6;
            }
            StaticLayout il = layout(ctx, r.title, r.done ? doneTp : itemTp, textW - 30, 4);
            int need = extraStage + Math.max(20, il.getHeight()) + 10;
            if (y + need > PH - margin - 26) {
                // 页脚
                c.drawText("没钱 No Money · 第 " + pageNo + " 页 · 只存本机", margin, PH - margin + 8, footTp);
                doc.finishPage(page);
                pageNo++;
                page = doc.startPage(new PdfDocument.PageInfo.Builder(PW, PH, pageNo).create());
                c = page.getCanvas();
                c.drawColor(Ui.PAPER);
                y = margin;
            }
            if (stageL != null) { c.save(); c.translate(margin, y); stageL.draw(c); c.restore(); y += stageL.getHeight() + 6; }
            float box = 13f;
            RectF rf = new RectF(margin, y + 2, margin + box, y + 2 + box);
            if (r.done) {
                p.setStyle(Paint.Style.FILL); p.setColor(Ui.SUCCESS); c.drawRoundRect(rf, 3, 3, p);
            } else {
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1f); p.setColor(0xFFC9BBA4); c.drawRoundRect(rf, 3, 3, p); p.setStyle(Paint.Style.FILL);
            }
            c.save(); c.translate(margin + 24, y); il.draw(c); c.restore();
            y += Math.max(20, il.getHeight()) + 10;
        }
        y += 10;
        if (y + 50 > PH - margin - 26) {
            c.drawText("没钱 No Money · 第 " + pageNo + " 页 · 只存本机", margin, PH - margin + 8, footTp);
            doc.finishPage(page);
            pageNo++;
            page = doc.startPage(new PdfDocument.PageInfo.Builder(PW, PH, pageNo).create());
            c = page.getCanvas(); c.drawColor(Ui.PAPER); y = margin;
        }
        p.setColor(0xFFDDD3BF); c.drawRect((float) margin, (float) y, (float) (PW - margin), (float) (y + 1), p); y += 16;
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(new Date());
        StaticLayout foot = layout(ctx, "只存本机 · 数据核验 " + data.dataVersion + " · 生成于 " + date + " · 来自「没钱 No Money」", footTp, textW, 2);
        c.save(); c.translate(margin, y); foot.draw(c); c.restore();
        c.drawText("没钱 No Money · 第 " + pageNo + " 页 · 只存本机", margin, PH - margin + 8, footTp);
        doc.finishPage(page);
        File f = new File(exportsDir(ctx), "checklist_" + System.currentTimeMillis() + ".pdf");
        FileOutputStream fos = new FileOutputStream(f);
        doc.writeTo(fos);
        fos.close();
        doc.close();
        return f;
    }
}
