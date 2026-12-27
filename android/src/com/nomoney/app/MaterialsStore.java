package com.nomoney.app;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** 本机材料夹：照片只存应用私有目录 files/materials，不上传、不自动外发。 */
public final class MaterialsStore {
    private MaterialsStore() {}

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
        return dest;
    }

    public static File importUri(Context ctx, Uri uri) throws Exception {
        InputStream in = ctx.getContentResolver().openInputStream(uri);
        if (in == null) throw new Exception("无法读取图片");
        String ext = ".jpg";
        String type = ctx.getContentResolver().getType(uri);
        if (type != null && type.contains("png")) ext = ".png";
        else if (type != null && (type.contains("webp"))) ext = ".webp";
        String name = "m_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(new Date()) + ext;
        File dest = new File(dir(ctx), name);
        int i = 1;
        while (dest.exists()) dest = new File(dir(ctx), "m_" + i++ + "_" + name);
        FileOutputStream fos = new FileOutputStream(dest);
        byte[] buf = new byte[8192];
        int n, total = 0;
        while ((n = in.read(buf)) > 0) {
            total += n;
            if (total > 20 * 1024 * 1024) { in.close(); fos.close(); //noinspection ResultOfMethodCallIgnored
                dest.delete(); throw new Exception("图片超过 20MB"); }
            fos.write(buf, 0, n);
        }
        fos.close();
        in.close();
        return dest;
    }

    public static List<File> list(Context ctx) {
        File[] files = dir(ctx).listFiles();
        List<File> out = new ArrayList<>();
        if (files != null) for (File f : files) {
            if (f.isFile() && !f.getName().startsWith(".") && f.length() > 0) out.add(f);
        }
        out.sort((a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        return out;
    }

    public static void delete(Context ctx, File f) {
        if (f != null && f.exists() && f.getParentFile() != null && f.getParentFile().equals(dir(ctx))) //noinspection ResultOfMethodCallIgnored
            f.delete();
    }
}
