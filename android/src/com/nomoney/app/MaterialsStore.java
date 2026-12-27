package com.nomoney.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.net.Uri;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** 本机材料夹：照片只存应用私有目录 files/materials，不上传；导入/拍照后压缩并去掉 EXIF 定位等元数据。 */
public final class MaterialsStore {
    private MaterialsStore() {}

    public static final String[] TAGS = {"证件", "合同", "工资条", "回执", "其他"};
    public static final String TAG_ALL = "全部";
    private static final String PREFS = "nomoney_native";
    private static final String TAG_KEY = "materials_tags_v1";
    private static final int MAX_SIDE = 2000;

    public static File dir(Context ctx) {
        File d = new File(ctx.getFilesDir(), "materials");
        if (!d.exists()) //noinspection ResultOfMethodCallIgnored
            d.mkdirs();
        return d;
    }

    public static File tempCapture(Context ctx) {
        File d = dir(ctx);
        File[] files = d.listFiles();
        if (files != null) for (File f : files) if (f.getName().startsWith(".")) //noinspection ResultOfMethodCallIgnored
            f.delete();
        return new File(d, ".capture.jpg");
    }

    public static File commitCapture(Context ctx) {
        File tmp = new File(dir(ctx), ".capture.jpg");
        if (!tmp.exists() || tmp.length() < 100) return null;
        String name = "m_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(new Date()) + ".jpg";
        File dest = new File(dir(ctx), name);
        int i = 1;
        while (dest.exists()) dest = new File(dir(ctx), "m_" + i++ + "_" + name);
        if (!tmp.renameTo(dest)) return null;
        compressFileInPlace(dest);
        return dest;
    }

    public static File importUri(Context ctx, Uri uri) throws Exception {
        File dest = new File(dir(ctx), "m_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(new Date()) + ".jpg");
        int i = 1;
        while (dest.exists()) dest = new File(dir(ctx), "m_" + i++ + "_" + dest.getName());
        // 先只读边界算采样，再解码，压缩到最长边 2000px、JPEG 86，同时去掉 EXIF（含定位/设备信息）
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        InputStream in0 = ctx.getContentResolver().openInputStream(uri);
        if (in0 == null) throw new Exception("无法读取图片");
        BitmapFactory.decodeStream(in0, null, bounds);
        in0.close();
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw new Exception("不是可识别的图片");
        int sample = 1;
        int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
        while ((maxDim / sample) > MAX_SIDE) sample *= 2;
        BitmapFactory.Options opt = new BitmapFactory.Options();
        opt.inSampleSize = sample;
        InputStream in = ctx.getContentResolver().openInputStream(uri);
        if (in == null) throw new Exception("无法读取图片");
        Bitmap bmp = BitmapFactory.decodeStream(in, null, opt);
        in.close();
        if (bmp == null) throw new Exception("图片解码失败");
        try {
            saveScaledJpeg(bmp, dest, MAX_SIDE);
        } catch (Exception e) {
            //noinspection ResultOfMethodCallIgnored
            dest.delete();
            throw e;
        }
        return dest;
    }

    private static void compressFileInPlace(File file) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return;
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while ((maxDim / sample) > MAX_SIDE) sample *= 2;
            BitmapFactory.Options opt = new BitmapFactory.Options();
            opt.inSampleSize = sample;
            Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath(), opt);
            if (bmp == null) return;
            File tmp = new File(file.getParentFile(), file.getName() + ".tmp");
            saveScaledJpeg(bmp, tmp, MAX_SIDE);
            //noinspection ResultOfMethodCallIgnored
            file.delete();
            if (!tmp.renameTo(file)) //noinspection ResultOfMethodCallIgnored
                tmp.delete();
        } catch (Exception ignored) {}
    }

    private static void saveScaledJpeg(Bitmap src, File dest, int maxSide) throws Exception {
        int w = src.getWidth(), h = src.getHeight();
        float scale = Math.min(1f, (float) maxSide / Math.max(w, h));
        int nw = Math.max(1, Math.round(w * scale)), nh = Math.max(1, Math.round(h * scale));
        Bitmap out = Bitmap.createBitmap(nw, nh, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(Color.WHITE); // PNG 透明底转白，避免变黑
        c.drawBitmap(src, null, new android.graphics.Rect(0, 0, nw, nh), null);
        FileOutputStream fos = new FileOutputStream(dest);
        out.compress(Bitmap.CompressFormat.JPEG, 86, fos);
        fos.close();
        out.recycle();
        if (src != null && !src.isRecycled()) src.recycle();
    }

    private static JSONObject tags(Context ctx) {
        try {
            return new JSONObject(ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(TAG_KEY, "{}"));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private static void saveTags(Context ctx, JSONObject o) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(TAG_KEY, o.toString()).apply();
    }

    public static String getTag(Context ctx, File f) {
        String t = tags(ctx).optString(f.getName(), "");
        for (String s : TAGS) if (s.equals(t)) return s;
        return "其他";
    }

    public static void setTag(Context ctx, File f, String tag) {
        JSONObject o = tags(ctx);
        try { o.put(f.getName(), tag); } catch (Exception ignored) {}
        saveTags(ctx, o);
    }

    private static void removeTag(Context ctx, File f) {
        JSONObject o = tags(ctx);
        o.remove(f.getName());
        saveTags(ctx, o);
    }

    public static List<File> list(Context ctx) {
        return list(ctx, TAG_ALL);
    }

    public static List<File> list(Context ctx, String filter) {
        File[] files = dir(ctx).listFiles();
        List<File> out = new ArrayList<>();
        if (files != null) for (File f : files) {
            if (!f.isFile() || f.getName().startsWith(".") || f.length() <= 0) continue;
            if (filter != null && !filter.isEmpty() && !TAG_ALL.equals(filter)) {
                if (!filter.equals(getTag(ctx, f))) continue;
            }
            out.add(f);
        }
        out.sort((a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        return out;
    }

    public static void delete(Context ctx, File f) {
        if (f != null && f.exists() && f.getParentFile() != null && f.getParentFile().equals(dir(ctx))) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
            removeTag(ctx, f);
        }
    }
}
