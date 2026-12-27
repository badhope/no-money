package com.nomoney.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 原生「纸墨办事桌」：不依赖 WebView / WebGL，用 Android Canvas 绘制高清纸/木/布/黄铜贴图，
 * 支持拖动纸张弹簧回位、拖印章到纸上盖章、墨晕扩散、已懂状态显示。
 */
public class PaperDeskView extends View {
    public static class DeskItem {
        public String key;
        public String lessonId;
        public String tag;
        public String title;
        public boolean understood;
    }

    public interface Listener {
        void onDeskSelect(String key, String lessonId);
        void onDeskStamp(String key, String lessonId);
    }

    private static class Obj {
        String key;
        DeskItem item;
        float homeX, homeY, w, h, rot, homeRot;
        float x, y, lift;
        float velX, velY;
        float dragOffX, dragOffY, dragStartX, dragStartY;
        boolean dragging, moved;
        Bitmap surface;
        String surfaceSig = "";
    }

    private static class SealAnim {
        String key;
        float startX, startY, targetX, targetY;
        long startedAt;
        long duration;
        boolean hit;
        boolean returningOnly = false;
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final Typeface serifBold = Typeface.create("serif", Typeface.BOLD);
    private final Typeface sans = Typeface.create("sans-serif", Typeface.NORMAL);
    private final Typeface sansBold = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private Bitmap texWood, texCloth, texPaper, texKraft, texBrass;
    private final List<Obj> objects = new ArrayList<>();
    private final Map<String, Obj> objByKey = new LinkedHashMap<>();
    private Listener listener;
    private String activeKey = "";
    private String draggedKey = "";
    private boolean draggingSeal = false;
    private float sealX = 0.88f, sealY = 0.74f, sealLift = 0f;
    private float sealDragOffX = 0f, sealDragOffY = 0f;
    private float sealDownX = 0f, sealDownY = 0f;
    private float sealVelX = 0f, sealVelY = 0f;
    private SealAnim sealAnim;
    private float rippleT = 1f, rippleX = 0f, rippleY = 0f;
    private long lastTick = 0L;
    private boolean tickPosted = false;


    public PaperDeskView(Context c) {
        super(c);
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        setContentDescription("第一课纸质办事桌：可拖动纸张，点物件看常识，把印章拖到纸上盖章");
        loadTextures();
    }

    /** 贴图懒加载：离开页面时释放，回来/重建时重新读入，避免用到已回收 Bitmap。 */
    private void loadTextures() {
        Context c = getContext();
        if (texWood == null || texWood.isRecycled()) texWood = loadTex(c, "wood.jpg");
        if (texCloth == null || texCloth.isRecycled()) texCloth = loadTex(c, "cloth.jpg");
        if (texPaper == null || texPaper.isRecycled()) texPaper = loadTex(c, "paper.jpg");
        if (texKraft == null || texKraft.isRecycled()) texKraft = loadTex(c, "kraft.jpg");
        if (texBrass == null || texBrass.isRecycled()) texBrass = loadTex(c, "brass.jpg");
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        loadTextures();
        invalidate();
    }

    private static Bitmap loadTex(Context c, String name) {
        try {
            InputStream in = c.getAssets().open("textures/first-lesson/" + name);
            Bitmap b = BitmapFactory.decodeStream(in);
            in.close();
            return b;
        } catch (Exception e) {
            return null;
        }
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void setItems(List<DeskItem> items) {
        String prevActive = activeKey;
        objects.clear(); // 旧纸面 Bitmap 交给 GC，不主动 recycle，避免硬件层仍引用导致崩溃
        objByKey.clear();
        String[] order = {"folder", "handbook", "contract", "payslip", "card"};
        for (String key : order) {
            DeskItem found = null;
            for (DeskItem it : items) if (key.equals(it.key)) { found = it; break; }
            if (found == null) continue;
            Obj o = new Obj();
            o.key = key;
            o.item = found;
            switch (key) {
                case "folder": o.homeX = 0.235f; o.homeY = 0.375f; o.w = 0.285f; o.h = 0.335f; o.homeRot = 4f; break;
                case "handbook": o.homeX = 0.775f; o.homeY = 0.345f; o.w = 0.235f; o.h = 0.34f; o.homeRot = -8f; break;
                case "contract": o.homeX = 0.50f; o.homeY = 0.40f; o.w = 0.25f; o.h = 0.37f; o.homeRot = 2f; break;
                case "payslip": o.homeX = 0.60f; o.homeY = 0.68f; o.w = 0.18f; o.h = 0.36f; o.homeRot = -3f; break;
                default: o.homeX = 0.245f; o.homeY = 0.735f; o.w = 0.31f; o.h = 0.215f; o.homeRot = 5f; break;
            }
            o.x = o.homeX; o.y = o.homeY; o.rot = o.homeRot;
            objects.add(o);
            objByKey.put(key, o);
        }
        activeKey = objByKey.containsKey(prevActive) ? prevActive : (objects.isEmpty() ? "" : objects.get(0).key);
        invalidate();
    }

    public void setActiveKey(String key) {
        if (key == null) key = "";
        activeKey = objByKey.containsKey(key) ? key : "";
        invalidate();
    }

    public void playStamp(String key) {
        if (key == null || !objByKey.containsKey(key)) return;
        beginStamp(key);
    }

    public void syncUnderstood(String key, boolean understood) {
        Obj o = objByKey.get(key);
        if (o != null) {
            o.item.understood = understood;
            invalidate();
        }
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        if (w == 0) w = Ui.dp(getContext(), 360);
        int hMode = MeasureSpec.getMode(heightSpec);
        int h;
        if (hMode == MeasureSpec.EXACTLY) {
            h = MeasureSpec.getSize(heightSpec);
        } else {
            h = Math.round(Math.min(w * 0.98f, Ui.dp(getContext(), 360)));
            h = Math.max(h, Ui.dp(getContext(), 300));
        }
        setMeasuredDimension(w, h);
    }

    // ---------------- 贴图与纸面内容 ----------------


    private List<String> wrap(Canvas c, Paint p, String text, float maxWidth, int maxLines) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char ch = chars[i];
            String next = line.toString() + ch;
            if (p.measureText(next) > maxWidth && line.length() > 0) {
                lines.add(line.toString());
                line.setLength(0);
                if (lines.size() == maxLines) break;
                line.append(ch);
            } else {
                line.append(ch);
            }
        }
        if (lines.size() < maxLines && line.length() > 0) {
            lines.add(line.toString());
        } else if (line.length() > 0 && lines.size() == maxLines) {
            String last = lines.get(maxLines - 1);
            while (last.length() > 1 && p.measureText(last + "…") > maxWidth) last = last.substring(0, last.length() - 1);
            lines.set(maxLines - 1, last + "…");
        }
        return lines;
    }

    private void fillTexture(Canvas c, Bitmap tex, float l, float t, float r, float b, int fallbackColor, float alpha) {
        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha((int) (alpha * 255));
        if (tex != null && !tex.isRecycled()) {
            BitmapShader sh = new BitmapShader(tex, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            Matrix m = new Matrix();
            float sx = (r - l) / tex.getWidth();
            float sy = (b - t) / tex.getHeight();
            m.setScale(sx, sy);
            sh.setLocalMatrix(m);
            paint.setShader(sh);
            c.drawRect(l, t, r, b, paint);
            paint.setShader(null);
        } else {
            paint.setColor(fallbackColor);
            c.drawRect(l, t, r, b, paint);
        }
        paint.setAlpha(255);
    }

    /** 画朱砂标签；自动缩到 maxWidth 内，返回标签高度（px）。 */
    private float drawTagPill(Canvas c, String tag, float anchorX, float top, float size, boolean center, float maxWidth) {
        textPaint.setTypeface(sansBold);
        textPaint.setTextSize(size);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(Color.parseColor("#fbf7ec"));
        float tw = textPaint.measureText(tag);
        float pw = tw + size * 1.1f;
        float ph = size * 1.6f;
        if (pw > maxWidth && pw > 0f) {
            float k = maxWidth / pw;
            size = size * k;
            ph = size * 1.6f;
            textPaint.setTextSize(size);
            tw = textPaint.measureText(tag);
            pw = tw + size * 1.1f;
        }
        float left = center ? anchorX - pw / 2 : anchorX;
        paint.setShader(null);
        paint.setColor(Ui.SEAL);
        rect.set(left, top, left + pw, top + ph);
        c.drawRoundRect(rect, ph / 2, ph / 2, paint);
        c.drawText(tag, left + pw / 2, top + ph * 0.73f, textPaint);
        textPaint.setTextAlign(Paint.Align.LEFT);
        return ph;
    }

    private void drawWrapped(Canvas c, String title, float x, float top, float maxWidth, float size, int maxLines, int color, Paint.Align align) {
        textPaint.setTypeface(serifBold);
        textPaint.setTextSize(size);
        textPaint.setColor(color);
        textPaint.setTextAlign(align);
        List<String> lines = wrap(c, textPaint, title, maxWidth, maxLines);
        float lh = size * 1.3f;
        float base = top + size;
        for (int i = 0; i < lines.size(); i++) c.drawText(lines.get(i), x, base + i * lh, textPaint);
        textPaint.setTextAlign(Paint.Align.LEFT);
    }

    private Bitmap buildSurface(Obj o) {
        int vw = getWidth(), vh = getHeight();
        if (vw <= 0) vw = Ui.dp(getContext(), 332);
        if (vh <= 0) vh = Ui.dp(getContext(), 330);
        int sw = Math.max(24, Math.round(o.w * vw));
        int sh = Math.max(24, Math.round(o.h * vh));
        String sig = o.item.tag + "|" + o.item.title + "|" + o.key + "|" + sw + "x" + sh;
        if (o.surface != null && o.surface.isRecycled()) o.surface = null;
        if (o.surface != null && sig.equals(o.surfaceSig)) return o.surface;
        o.surfaceSig = sig;
        Bitmap bmp = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Context ctx = getContext();
        float pad = Ui.dp(ctx, 4.5f);
        float maxW = sw - pad * 2;
        float tagSize = Ui.sp(ctx, 9.5f);
        float titleSize = Ui.sp(ctx, 10.5f);
        float bodySize = Ui.sp(ctx, 8.5f);
        float lineW = Math.max(1.5f, Ui.dp(ctx, 0.8f));

        if ("card".equals(o.key)) {
            fillTexture(c, texPaper, 0, 0, sw, sh, 0xFFf3ebd9, 1f);
            strokePaint.setStyle(Paint.Style.STROKE); strokePaint.setColor(0x552a241d); strokePaint.setStrokeWidth(lineW);
            rect.set(pad * 0.5f, pad * 0.5f, sw - pad * 0.5f, sh - pad * 0.5f); c.drawRoundRect(rect, Ui.dp(ctx, 7), Ui.dp(ctx, 7), strokePaint);
            float barW = Math.max(2f, Ui.dp(ctx, 1.6f));
            paint.setShader(null); paint.setColor(Ui.SEAL);
            rect.set(pad, pad * 1.4f, pad + barW, sh - pad * 2.4f); c.drawRoundRect(rect, barW / 2, barW / 2, paint);
            float tx = pad + barW + Ui.dp(ctx, 3f);
            float tagH = drawTagPill(c, o.item.tag, tx, pad, tagSize, false, sw - tx - pad);
            float titleTop = pad + tagH + Ui.dp(ctx, 2.5f);
            float reserve = Ui.dp(ctx, 13);
            int lines = Math.max(1, Math.min(3, (int) ((sh - titleTop - reserve) / (titleSize * 1.28f))));
            drawWrapped(c, o.item.title, tx, titleTop, sw - tx - pad, titleSize, lines, Ui.TEXT, Paint.Align.LEFT);
            paint.setShader(null); paint.setColor(0xFFd7b878);
            float chipW = Ui.dp(ctx, 15), chipH = Ui.dp(ctx, 10);
            rect.set(tx, sh - pad - chipH, tx + chipW, sh - pad); c.drawRoundRect(rect, chipH * 0.25f, chipH * 0.25f, paint);
            strokePaint.setColor(0xFFa6803f); strokePaint.setStrokeWidth(Math.max(1f, Ui.dp(ctx, 0.6f)));
            c.drawRoundRect(rect, chipH * 0.25f, chipH * 0.25f, strokePaint);
            float lx = tx + chipW + Ui.dp(ctx, 4f);
            paint.setColor(0x442a241d);
            while (lx + Ui.dp(ctx, 7) < sw - pad) {
                c.drawRect(lx, sh - pad - chipH * 0.55f, lx + Ui.dp(ctx, 4.5f), sh - pad - chipH * 0.3f, paint);
                lx += Ui.dp(ctx, 7);
            }
        } else if ("contract".equals(o.key)) {
            fillTexture(c, texPaper, 0, 0, sw, sh, 0xFFf6efdf, 1f);
            strokePaint.setStyle(Paint.Style.STROKE); strokePaint.setColor(0x889e2f24); strokePaint.setStrokeWidth(lineW);
            rect.set(pad * 0.6f, pad * 0.6f, sw - pad * 0.6f, sh - pad * 0.6f); c.drawRect(rect, strokePaint);
            float tagH = drawTagPill(c, o.item.tag, sw / 2f, pad * 1.2f, tagSize, true, maxW);
            float titleTop = pad * 1.2f + tagH + Ui.dp(ctx, 3f);
            float reserve = Ui.dp(ctx, 18);
            int lines = Math.max(1, Math.min(4, (int) ((sh - titleTop - reserve) / (titleSize * 1.28f))));
            drawWrapped(c, o.item.title, sw / 2f, titleTop, maxW, titleSize, lines, Ui.TEXT, Paint.Align.CENTER);
            // 底下几条“条款横线”作纸面装饰
            float ly = sh - Ui.dp(ctx, 14);
            strokePaint.setColor(0x442a241d); strokePaint.setStrokeWidth(Math.max(1f, Ui.dp(ctx, 0.7f)));
            for (int i = 0; i < 3; i++) {
                float yy = ly - i * Ui.dp(ctx, 3.5f);
                c.drawLine(pad, yy, i == 1 ? sw * 0.62f : sw - pad, yy, strokePaint);
            }
        } else if ("payslip".equals(o.key)) {
            fillTexture(c, texPaper, 0, 0, sw, sh, 0xFFfaf5e9, 1f);
            float tagH = drawTagPill(c, o.item.tag, pad, pad, tagSize, false, maxW);
            float y = pad + tagH + Ui.dp(ctx, 3f);
            float rowGap = Math.max(2f, Ui.dp(ctx, 2.4f));
            float rowH = Math.max(2f, Ui.dp(ctx, 2.2f));
            paint.setShader(null);
            float footerH = Ui.dp(ctx, 13);
            int rows = 0;
            float avail = sh - y - footerH - Ui.dp(ctx, 5f);
            while (y + rowH <= sh - footerH - Ui.dp(ctx, 5f) && rows < 10) {
                paint.setColor(rows % 2 == 0 ? 0x302a241d : 0x1c2a241d);
                float lw = maxW * ((rows % 3 == 0) ? 0.62f : 0.86f);
                c.drawRect(pad, y, pad + lw, y + rowH, paint);
                paint.setColor(0x552a241d);
                float rw = maxW * 0.24f;
                c.drawRect(sw - pad - rw, y, sw - pad, y + rowH, paint);
                y += rowH + rowGap;
                rows++;
            }
            paint.setColor(Ui.SUCCESS);
            rect.set(pad * 0.8f, sh - footerH - pad * 0.8f, sw - pad * 0.8f, sh - pad * 0.8f);
            c.drawRoundRect(rect, Ui.dp(ctx, 3), Ui.dp(ctx, 3), paint);
            textPaint.setTypeface(sansBold); textPaint.setTextSize(Math.max(8f, Ui.sp(ctx, 7.2f)));
            textPaint.setColor(0xFFf8f1e3); textPaint.setTextAlign(Paint.Align.CENTER);
            c.drawText("到手", sw / 2f, sh - pad * 0.8f - footerH * 0.26f, textPaint);
        } else if ("folder".equals(o.key)) {
            fillTexture(c, texKraft, 0, 0, sw, sh, 0xFFb18859, 1f);
            float tabW = sw * 0.42f, tabH = Ui.dp(ctx, 8);
            paint.setShader(null); paint.setColor(0xFFb58e60);
            rect.set(0, 0, tabW, tabH); c.drawRoundRect(rect, Ui.dp(ctx, 2), Ui.dp(ctx, 2), paint);
            float inset = pad * 2f;
            rect.set(inset, inset, sw - inset, sh - inset);
            strokePaint.setStyle(Paint.Style.STROKE); strokePaint.setColor(Ui.SEAL); strokePaint.setStrokeWidth(Math.max(2f, Ui.dp(ctx, 1.2f)));
            c.drawRoundRect(rect, Ui.dp(ctx, 3), Ui.dp(ctx, 3), strokePaint);
            paint.setColor(0xFFefe4ce); c.drawRoundRect(rect, Ui.dp(ctx, 3), Ui.dp(ctx, 3), paint);
            float tx = inset + Ui.dp(ctx, 4f);
            float tagH = drawTagPill(c, o.item.tag, tx, inset + Ui.dp(ctx, 4f), tagSize, false, sw - inset - tx - Ui.dp(ctx, 4f));
            float titleTop = inset + Ui.dp(ctx, 4f) + tagH + Ui.dp(ctx, 2.5f);
            float sealR = Ui.dp(ctx, 10);
            float reserve = sealR * 2 + Ui.dp(ctx, 2);
            int lines = Math.max(1, Math.min(3, (int) ((sh - inset - titleTop - reserve) / (titleSize * 1.28f))));
            drawWrapped(c, o.item.title, tx, titleTop, sw - inset * 2 - Ui.dp(ctx, 8f), titleSize, lines, Ui.TEXT, Paint.Align.LEFT);
            // 印章「档」
            strokePaint.setStyle(Paint.Style.STROKE); strokePaint.setColor(0xBB9e2f24); strokePaint.setStrokeWidth(Math.max(1.5f, Ui.dp(ctx, 1f)));
            float cx = sw - inset - sealR - Ui.dp(ctx, 4f), cy = sh - inset - sealR - Ui.dp(ctx, 4f);
            c.drawCircle(cx, cy, sealR, strokePaint);
            textPaint.setTypeface(serifBold); textPaint.setTextSize(sealR * 1.05f); textPaint.setColor(0xCC9e2f24); textPaint.setTextAlign(Paint.Align.CENTER);
            c.drawText("档", cx, cy + sealR * 0.36f, textPaint);
        } else {
            fillTexture(c, texCloth, 0, 0, sw, sh, Ui.DARK_GREEN, 1f);
            paint.setShader(null); paint.setColor(0x6621453a); c.drawRect(0, 0, sw, sh, paint);
            strokePaint.setStyle(Paint.Style.STROKE); strokePaint.setColor(0xFFc9a25e); strokePaint.setStrokeWidth(Math.max(1.5f, Ui.dp(ctx, 1f)));
            rect.set(pad * 0.6f, pad * 0.6f, sw - pad * 0.6f, sh - pad * 0.6f); c.drawRect(rect, strokePaint);
            strokePaint.setStrokeWidth(Math.max(1f, Ui.dp(ctx, 0.5f)));
            float inset = pad * 1.3f;
            rect.set(inset, inset, sw - inset, sh - inset); c.drawRect(rect, strokePaint);
            textPaint.setTypeface(sansBold); textPaint.setTextSize(Math.max(8f, Ui.sp(ctx, 6.8f))); textPaint.setColor(0xFFc9a25e); textPaint.setTextAlign(Paint.Align.CENTER);
            c.drawText("第一课 · 办事手册", sw / 2f, pad * 0.6f + Ui.sp(ctx, 6.8f) + Ui.dp(ctx, 2.5f), textPaint);
            float tagTop = pad * 0.6f + Ui.sp(ctx, 6.8f) + Ui.dp(ctx, 5f);
            float tagH = drawTagPill(c, o.item.tag, sw / 2f, tagTop, tagSize, true, maxW);
            float titleTop = tagTop + tagH + Ui.dp(ctx, 3f);
            float sealR = Ui.dp(ctx, 9);
            float reserve = sealR * 2 + Ui.dp(ctx, 4);
            int lines = Math.max(1, Math.min(4, (int) ((sh - titleTop - reserve) / (titleSize * 1.28f))));
            drawWrapped(c, o.item.title, sw / 2f, titleTop, maxW, titleSize, lines, 0xFFf3e7cf, Paint.Align.CENTER);
            strokePaint.setStyle(Paint.Style.STROKE); strokePaint.setColor(0xFFc9a25e); strokePaint.setStrokeWidth(Math.max(1.5f, Ui.dp(ctx, 0.9f)));
            float cx = sw / 2f, cy = sh - pad * 0.6f - sealR - Ui.dp(ctx, 2.5f);
            c.drawCircle(cx, cy, sealR, strokePaint);
            textPaint.setTypeface(serifBold); textPaint.setTextSize(sealR * 1.05f); textPaint.setColor(0xFFc9a25e); textPaint.setTextAlign(Paint.Align.CENTER);
            c.drawText("没", cx, cy + sealR * 0.36f, textPaint);
        }
        o.surface = bmp;
        return bmp;
    }

    private float stampOffsetX(Obj o) {
        if ("card".equals(o.key)) return o.w * 0.28f;
        if ("contract".equals(o.key)) return o.w * 0.22f;
        if ("payslip".equals(o.key)) return o.w * 0.1f;
        if ("folder".equals(o.key)) return o.w * 0.22f;
        return o.w * 0.2f;
    }

    private float stampOffsetY(Obj o) {
        if ("card".equals(o.key)) return o.h * 0.18f;
        if ("contract".equals(o.key)) return o.h * 0.12f;
        if ("payslip".equals(o.key)) return o.h * 0.25f;
        if ("folder".equals(o.key)) return -o.h * 0.16f;
        return o.h * 0.22f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        // 木桌背景
        fillTexture(canvas, texWood, 0, 0, w, h, 0xFF6b4b33, 1f);
        paint.setShader(null);
        paint.setColor(0x40140d08); canvas.drawRect(0, 0, w, h, paint);
        // 墨绿桌垫
        float matL = w * 0.055f, matT = h * 0.11f, matR = w * 0.945f, matB = h * 0.86f;
        paint.setColor(0x55000000); rect.set(matL + 3, matT + 5, matR + 3, matB + 5); canvas.drawRoundRect(rect, Ui.dp(getContext(), 10), Ui.dp(getContext(), 10), paint);
        paint.setShader(clothShader(matL, matT, matR - matL, matB - matT));
        canvas.drawRoundRect(new RectF(matL, matT, matR, matB), Ui.dp(getContext(), 8), Ui.dp(getContext(), 8), paint);
        paint.setShader(null);
        // 底部轻微压暗
        paint.setShader(new LinearGradient(0, h * 0.72f, 0, h, 0x00000000, 0x66000000, Shader.TileMode.CLAMP));
        canvas.drawRect(0, h * 0.72f, w, h, paint);
        paint.setShader(null);

        // 印泥
        float padX = w * 0.805f, padY = h * 0.625f, padR = w * 0.045f;
        paint.setColor(0x55000000); canvas.drawCircle(padX + 2, padY + 3, padR, paint);
        paint.setColor(0xFF4b3524); canvas.drawCircle(padX, padY, padR, paint);
        paint.setColor(Ui.SEAL); canvas.drawCircle(padX, padY, padR * 0.78f, paint);

        // 选中光晕
        Obj active = objByKey.get(activeKey);
        if (active != null && !active.dragging) {
            float ax = active.x * w, ay = active.y * h - active.lift;
            float pulse = 0.5f + 0.22f * (float) Math.sin(SystemClock.uptimeMillis() / 380.0);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setColor(Color.argb((int) (pulse * 255), 230, 189, 119));
            strokePaint.setStrokeWidth(Ui.dp(getContext(), 2.5f));
            rect.set(ax - active.w * w / 2 - 6, ay - active.h * h / 2 - 6, ax + active.w * w / 2 + 6, ay + active.h * h / 2 + 6);
            canvas.drawRoundRect(rect, Ui.dp(getContext(), 14), Ui.dp(getContext(), 14), strokePaint);
        }
        // 盖章墨晕
        if (rippleT < 1f) {
            float r = w * (0.03f + rippleT * 0.16f);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(Ui.dp(getContext(), 3f) * (1f - rippleT * 0.5f));
            strokePaint.setColor(Color.argb((int) (140 * (1 - rippleT)), 178, 63, 42));
            canvas.drawCircle(rippleX * w, rippleY * h, r, strokePaint);
        }

        // 绘制物件（非当前拖拽的按顺序，当前拖拽/选中的最后画）
        Obj draggingObj = objByKey.get(draggedKey);
        for (Obj o : objects) if (o != draggingObj && o != active) drawObj(canvas, o, w, h);
        if (active != null && active != draggingObj) drawObj(canvas, active, w, h);
        if (draggingObj != null) drawObj(canvas, draggingObj, w, h);

        // 印章
        drawSeal(canvas, w, h, active);
    }

    private Shader clothShader(float l, float t, float w, float h) {
        if (texCloth == null || texCloth.isRecycled()) return new LinearGradient(l, t, l + w, t + h, 0xFF21453a, 0xFF173329, Shader.TileMode.CLAMP);
        BitmapShader sh = new BitmapShader(texCloth, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        Matrix m = new Matrix();
        float sc = (w / texCloth.getWidth()) * 1.2f;
        m.setScale(sc, sc);
        sh.setLocalMatrix(m);
        return sh;
    }

    private void drawObj(Canvas canvas, Obj o, int w, int h) {
        float cx = o.x * w;
        float cy = o.y * h - o.lift;
        float ow = o.w * w, oh = o.h * h;
        Bitmap surface = buildSurface(o);
        canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(o.rot);
        float radius = Ui.dp(getContext(), "card".equals(o.key) ? 10 : 6);
        // 投影
        paint.setShader(null);
        paint.setColor(0x3a120b06);
        rect.set(-ow / 2 + 4, -oh / 2 + 7, ow / 2 + 4, oh / 2 + 7);
        canvas.drawRoundRect(rect, radius, radius, paint);
        // 纸面
        path.reset();
        rect.set(-ow / 2, -oh / 2, ow / 2, oh / 2);
        path.addRoundRect(rect, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(path);
        paint.setFilterBitmap(true);
        canvas.drawBitmap(surface, null, rect, paint);
        canvas.restore();
        // 描边
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setColor(0x332a241d);
        strokePaint.setStrokeWidth(1.5f);
        canvas.drawRoundRect(rect, radius, radius, strokePaint);
        // 已懂章印
        if (o.item.understood) {
            float sr = Math.min(ow, oh) * 0.23f;
            float sx = stampOffsetX(o) * w;
            float sy = stampOffsetY(o) * h;
            canvas.save();
            canvas.translate(sx, sy);
            canvas.rotate(-14f);
            strokePaint.setColor(0xDD9e2f24);
            strokePaint.setStrokeWidth(Math.max(2f, sr * 0.085f));
            canvas.drawCircle(0, 0, sr, strokePaint);
            strokePaint.setStrokeWidth(Math.max(1f, sr * 0.035f));
            canvas.drawCircle(0, 0, sr * 0.84f, strokePaint);
            textPaint.setTypeface(serifBold);
            textPaint.setTextSize(sr * 0.72f);
            textPaint.setColor(0xE69e2f24);
            textPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("已懂", 0, sr * 0.25f, textPaint);
            canvas.restore();
        }
        canvas.restore();
    }

    private float sealRadiusPx(int w) {
        return Math.max(Ui.dp(getContext(), 22), w * 0.066f);
    }

    private void drawSeal(Canvas canvas, int w, int h, Obj active) {
        float cx = sealX * w, cy = sealY * h - sealLift;
        float r = sealRadiusPx(w);
        paint.setShader(null);
        // 投影
        paint.setColor(0x55000000);
        rect.set(cx - r * 0.9f + 3, cy - r * 0.55f + 6, cx + r * 0.95f + 3, cy + r * 0.72f + 6);
        canvas.drawOval(rect, paint);
        // 黄铜底座
        paint.setColor(0xFFb08948);
        rect.set(cx - r, cy - r * 0.55f, cx + r, cy + r * 0.62f);
        canvas.drawOval(rect, paint);
        paint.setColor(0xFFd8b46d);
        rect.set(cx - r * 0.78f, cy - r * 0.62f, cx + r * 0.78f, cy + r * 0.36f);
        canvas.drawOval(rect, paint);
        // 木柄
        paint.setColor(0xFF4a2c18);
        canvas.drawCircle(cx, cy - r * 0.72f, r * 0.52f, paint);
        paint.setColor(0xFF6e4427);
        canvas.drawCircle(cx - r * 0.12f, cy - r * 0.86f, r * 0.32f, paint);
        paint.setColor(0xFFc9a25e);
        canvas.drawCircle(cx - r * 0.18f, cy - r * 0.96f, r * 0.12f, paint);
        // 选中提示小字
        if (draggingSeal) {
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setColor(0xCCE6BD77);
            strokePaint.setStrokeWidth(2f);
            canvas.drawCircle(cx, cy - r * 0.2f, r * 1.28f, strokePaint);
        }
    }

    // ---------------- 触摸交互 ----------------

    private boolean hitObject(float px, float py, int w, int h, Obj o) {
        float cx = o.x * w, cy = o.y * h - o.lift;
        float d = -o.rot * (float) Math.PI / 180f;
        float dx = px - cx, dy = py - cy;
        float lx = dx * (float) Math.cos(d) - dy * (float) Math.sin(d);
        float ly = dx * (float) Math.sin(d) + dy * (float) Math.cos(d);
        return Math.abs(lx) <= o.w * w / 2 && Math.abs(ly) <= o.h * h / 2;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return false;
        float px = e.getX(), py = e.getY();
        long now = SystemClock.uptimeMillis();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                lastTick = now;
                float sr = sealRadiusPx(w);
                float sx = sealX * w, sy = sealY * h - sealLift;
                if ((float) Math.hypot(px - sx, py - sy) <= sr * 1.25f) {
                    draggingSeal = true;
                    sealAnim = null;
                    sealDragOffX = sealX - px / w;
                    sealDragOffY = sealY - py / h;
                    sealDownX = px; sealDownY = py;
                    sealVelX = 0f; sealVelY = 0f;
                    return true;
                }
                // 从最上层开始命中：card / payslip / contract / handbook / folder
                String[] pick = {"card", "payslip", "contract", "handbook", "folder"};
                for (String key : pick) {
                    Obj o = objByKey.get(key);
                    if (o != null && hitObject(px, py, w, h, o)) {
                        draggedKey = key;
                        o.dragging = true;
                        o.moved = false;
                        o.dragOffX = o.x - px / w;
                        o.dragOffY = o.y - py / h;
                        o.dragStartX = px; o.dragStartY = py;
                        o.velX = 0f; o.velY = 0f;
                        activeKey = key;
                        if (listener != null) listener.onDeskSelect(o.item.key, o.item.lessonId);
                        invalidate();
                        return true;
                    }
                }
                // 没点到纸张/印章：不消费事件，让外层 ScrollView 正常滚动页面
                return false;
            }
            case MotionEvent.ACTION_MOVE: {
                if (draggingSeal) {
                    float nx = px / w + sealDragOffX;
                    float ny = py / h + sealDragOffY;
                    sealX = Math.max(0.06f, Math.min(0.94f, nx));
                    sealY = Math.max(0.1f, Math.min(0.92f, ny));
                    sealLift = Math.max(0.25f, sealLift + 0.15f);
                    sealVelX = (sealX - (sealDownX / w)) * 0.01f;
                    sealVelY = (sealY - (sealDownY / h)) * 0.01f;
                    invalidate();
                    return true;
                }
                Obj o = objByKey.get(draggedKey);
                if (o != null) {
                    float tx = px / w + o.dragOffX;
                    float ty = py / h + o.dragOffY;
                    float nx = Math.max(0.12f, Math.min(0.88f, tx));
                    float ny = Math.max(0.14f, Math.min(0.84f, ty));
                    o.velX = (nx - o.x) / 0.016f;
                    o.velY = (ny - o.y) / 0.016f;
                    o.x = nx; o.y = ny;
                    o.lift = Math.min(Ui.dp(getContext(), 12), o.lift + 2f);
                    o.rot = Math.max(-16f, Math.min(16f, o.rot - o.velX * 26f));
                    if ((float) Math.hypot(px - o.dragStartX, py - o.dragStartY) > Ui.dp(getContext(), 6)) o.moved = true;
                    invalidate();
                    return true;
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                if (draggingSeal) {
                    draggingSeal = false;
                    float moved = (float) Math.hypot(px - sealDownX, py - sealDownY);
                    Obj target = null;
                    if (moved <= Ui.dp(getContext(), 8)) {
                        target = objByKey.get(activeKey);
                    } else {
                        float best = 0.24f;
                        for (Obj o : objects) {
                            float d = (float) (float) Math.hypot(o.x - sealX, o.y - sealY);
                            if (d < best) { best = d; target = o; }
                        }
                    }
                    if (target != null) {
                        activeKey = target.key;
                        if (listener != null) listener.onDeskSelect(target.item.key, target.item.lessonId);
                        beginStamp(target.key);
                    } else {
                        returnSeal();
                    }
                    startTick();
                    return true;
                }
                Obj o = objByKey.get(draggedKey);
                if (o != null) {
                    o.dragging = false;
                    draggedKey = "";
                    startTick();
                    return true;
                }
                return true;
            }
        }
        return super.onTouchEvent(e);
    }

    private void beginStamp(String key) {
        Obj o = objByKey.get(key);
        if (o == null || sealAnim != null) return;
        SealAnim a = new SealAnim();
        a.key = key;
        a.startX = sealX; a.startY = sealY;
        a.targetX = o.x + stampOffsetX(o) * 0.25f;
        a.targetY = o.y + stampOffsetY(o) * 0.25f;
        a.startedAt = SystemClock.uptimeMillis();
        a.duration = 1250L;
        sealAnim = a;
        sealLift = 0f;
        startTick();
    }

    private void returnSeal() {
        if (sealAnim != null) return;
        SealAnim a = new SealAnim();
        a.key = "";
        a.returningOnly = true;
        a.startX = sealX; a.startY = sealY;
        a.startedAt = SystemClock.uptimeMillis();
        a.duration = 500L;
        a.hit = true;
        sealAnim = a;
        startTick();
    }

    private void startTick() {
        if (tickPosted) return;
        tickPosted = true;
        lastTick = SystemClock.uptimeMillis();
        postOnAnimation(new Runnable() {
            @Override
            public void run() {
                tickPosted = false;
                if (!isAttachedToWindow()) return;
                long now = SystemClock.uptimeMillis();
                float dt = Math.min(0.05f, Math.max(0.008f, (now - lastTick) / 1000f));
                lastTick = now;
                boolean moving = advance(dt, now);
                invalidate();
                if (moving) startTick();
            }
        });
    }

    private boolean advance(float dt, long now) {
        boolean moving = false;
        if (rippleT < 1f) {
            rippleT = Math.min(1f, rippleT + dt * 1.6f);
            moving = true;
        }
        for (Obj o : objects) {
            if (o.dragging) { moving = true; continue; }
            float dx = o.x - o.homeX, dy = o.y - o.homeY;
            if (Math.abs(dx) > 0.0005f || Math.abs(o.velX) > 0.004f) {
                o.velX += (-dx * 95f - o.velX * 15f) * dt;
                o.x += o.velX * dt;
                moving = true;
            } else {
                o.x = o.homeX; o.velX = 0f;
            }
            if (Math.abs(dy) > 0.0005f || Math.abs(o.velY) > 0.004f) {
                o.velY += (-dy * 95f - o.velY * 15f) * dt;
                o.y += o.velY * dt;
                moving = true;
            } else {
                o.y = o.homeY; o.velY = 0f;
            }
            float targetRot = o.homeRot;
            if (Math.abs(o.rot - targetRot) > 0.1f) {
                o.rot += (targetRot - o.rot) * Math.min(1f, dt * 10f);
                moving = true;
            } else {
                o.rot = targetRot;
            }
            if (o.lift > 0.1f) {
                o.lift = Math.max(0f, o.lift - dt * Ui.dp(getContext(), 55));
                moving = true;
            }
        }
        if (draggingSeal) {
            moving = true;
            return true;
        }
        if (sealAnim != null) {
            SealAnim a = sealAnim;
            float t = Math.min(1f, (now - a.startedAt) / (float) a.duration);
            if (a.returningOnly) {
                float k = t * t * (3 - 2 * t);
                sealX = a.startX + (0.88f - a.startX) * k;
                sealY = a.startY + (0.74f - a.startY) * k;
                sealLift = (float) Math.sin(k * Math.PI) * Ui.dp(getContext(), 8);
                if (t >= 0.999f) {
                    sealX = 0.88f; sealY = 0.74f; sealLift = 0f; sealAnim = null;
                }
                return true;
            }
            Obj o = objByKey.get(a.key);
            if (o != null) {
                float lift = Ui.dp(getContext(), 34);
                float x, y, liftPx;
                if (t < 0.24f) {
                    float k = easeInOut(t / 0.24f);
                    x = a.startX; y = a.startY; liftPx = sealLift + (lift - sealLift) * k;
                } else if (t < 0.5f) {
                    float k = easeInOut((t - 0.24f) / 0.26f);
                    x = a.startX + (a.targetX - a.startX) * k;
                    y = a.startY + (a.targetY - a.startY) * k;
                    liftPx = lift;
                } else if (t < 0.68f) {
                    float k = easeInOut((t - 0.5f) / 0.18f);
                    x = a.targetX; y = a.targetY; liftPx = lift * (1 - k);
                } else if (t < 0.8f) {
                    x = a.targetX; y = a.targetY; liftPx = 0f;
                } else {
                    float k = easeInOut((t - 0.8f) / 0.2f);
                    x = a.targetX + (0.88f - a.targetX) * k;
                    y = a.targetY + (0.74f - a.targetY) * k;
                    liftPx = (float) Math.sin(k * Math.PI) * Ui.dp(getContext(), 18);
                }
                sealX = x; sealY = y; sealLift = liftPx;
                if (!a.hit && t >= 0.68f) {
                    a.hit = true;
                    o.item.understood = true;
                    rippleT = 0f;
                    rippleX = a.targetX;
                    rippleY = a.targetY;
                    if (listener != null) listener.onDeskStamp(o.item.key, o.item.lessonId);
                }
                if (t >= 0.999f) {
                    sealX = 0.88f; sealY = 0.74f; sealLift = 0f; sealAnim = null;
                }
            } else {
                sealAnim = null;
            }
            return true;
        }
        return moving;
    }

    private static float easeInOut(float t) {
        float x = Math.max(0f, Math.min(1f, t));
        return x * x * (3 - 2 * x);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        // 只断开引用交给 GC，不主动 recycle：硬件层可能还短暂持有旧显示列表
        for (Obj o : objects) o.surface = null;
        texWood = null; texCloth = null; texPaper = null; texKraft = null; texBrass = null;
        tickPosted = false;
        dragKeyReset();
    }

    private void dragKeyReset() {
        draggedKey = "";
        draggingSeal = false;
        for (Obj o : objects) o.dragging = false;
        sealAnim = null;
    }
}
