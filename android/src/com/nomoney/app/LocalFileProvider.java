package com.nomoney.app;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;

/** 极简本机文件 ContentProvider：只暴露 files/materials 与 cache/exports，用于分享、拍照输出与打印。 */
public class LocalFileProvider extends ContentProvider {
    public static final String AUTHORITY = "com.nomoney.app.files";

    public static Uri uri(String area, String name) {
        return new Uri.Builder().scheme("content").authority(AUTHORITY).appendPath(area).appendPath(name).build();
    }

    private File fileFor(Uri uri) {
        if (uri == null) return null;
        List<String> seg = uri.getPathSegments();
        if (seg == null || seg.size() < 2) return null;
        String area = seg.get(0), name = seg.get(1);
        if (name.contains("/") || name.contains("..")) return null;
        File base;
        if ("materials".equals(area)) base = new File(getContext().getFilesDir(), "materials");
        else if ("exports".equals(area)) base = new File(getContext().getCacheDir(), "exports");
        else return null;
        return new File(base, name);
    }

    @Override public boolean onCreate() { return true; }

    @Override
    public String getType(Uri uri) {
        String s = uri == null ? "" : uri.toString().toLowerCase();
        if (s.endsWith(".png")) return "image/png";
        if (s.endsWith(".jpg") || s.endsWith(".jpeg")) return "image/jpeg";
        if (s.endsWith(".webp")) return "image/webp";
        if (s.endsWith(".pdf")) return "application/pdf";
        if (s.endsWith(".json")) return "application/json";
        return "application/octet-stream";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        File f = fileFor(uri);
        if (f == null) return null;
        String[] cols = projection != null ? projection : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor c = new MatrixCursor(cols, 1);
        Object[] row = new Object[cols.length];
        for (int i = 0; i < cols.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) row[i] = f.getName();
            else if (OpenableColumns.SIZE.equals(cols[i])) row[i] = f.exists() ? f.length() : 0L;
            else row[i] = null;
        }
        c.addRow(row);
        return c;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File f = fileFor(uri);
        if (f == null) throw new FileNotFoundException("无效路径");
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        int m = (mode != null && (mode.contains("w") || mode.contains("t")))
                ? (ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_WRITE_ONLY | ParcelFileDescriptor.MODE_TRUNCATE)
                : ParcelFileDescriptor.MODE_READ_ONLY;
        return ParcelFileDescriptor.open(f, m);
    }

    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
}
