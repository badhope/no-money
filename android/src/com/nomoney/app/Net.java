package com.nomoney.app;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** 轻量 HTTPS 工具：只用系统 HttpURLConnection，不引第三方网络库。 */
public final class Net {
    private Net() {}

    public static final String UA = "NoMoney-Android/0.3.0";

    public static byte[] getBytes(String url, int connectMs, int readMs, int maxBytes) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(connectMs);
        conn.setReadTimeout(readMs);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("User-Agent", UA);
        conn.setRequestProperty("Accept-Encoding", "identity");
        int code = conn.getResponseCode();
        InputStream in;
        if (code >= 200 && code < 300) {
            in = conn.getInputStream();
        } else {
            in = conn.getErrorStream();
            String err = readAll(in, 4096, StandardCharsets.UTF_8);
            conn.disconnect();
            throw new Exception("HTTP " + code + (err.isEmpty() ? "" : " " + err.substring(0, Math.min(80, err.length()))));
        }
        try {
            return readAllBytes(in, maxBytes);
        } finally {
            try { in.close(); } catch (Exception ignored) {}
            conn.disconnect();
        }
    }

    public static String getText(String url, Charset charset, int connectMs, int readMs, int maxBytes) throws Exception {
        return new String(getBytes(url, connectMs, readMs, maxBytes), charset);
    }

    public static String getUtf8(String url, int connectMs, int readMs, int maxBytes) throws Exception {
        return getText(url, StandardCharsets.UTF_8, connectMs, readMs, maxBytes);
    }

    public static JSONObject getJson(String url, int connectMs, int readMs, int maxBytes) throws Exception {
        return new JSONObject(getUtf8(url, connectMs, readMs, maxBytes));
    }

    public static String postJson(String url, JSONObject body, Map<String, String> headers, int connectMs, int readMs, int maxBytes) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(connectMs);
        conn.setReadTimeout(readMs);
        conn.setDoOutput(true);
        conn.setInstanceFollowRedirects(false);
        conn.setRequestProperty("User-Agent", UA);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        if (headers != null) {
            for (Map.Entry<String, String> e : headers.entrySet()) conn.setRequestProperty(e.getKey(), e.getValue());
        }
        byte[] out = body.toString().getBytes(StandardCharsets.UTF_8);
        conn.setFixedLengthStreamingMode(out.length);
        OutputStream os = conn.getOutputStream();
        os.write(out);
        os.close();
        int code = conn.getResponseCode();
        InputStream in = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
        String text = readAll(in, maxBytes, StandardCharsets.UTF_8);
        conn.disconnect();
        if (code < 200 || code >= 300) throw new Exception("HTTP " + code + " " + text.substring(0, Math.min(120, text.length())));
        return text;
    }

    private static byte[] readAllBytes(InputStream in, int maxBytes) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            bos.write(buf, 0, n);
            if (bos.size() > maxBytes) throw new Exception("响应过大");
        }
        return bos.toByteArray();
    }

    private static String readAll(InputStream in, int maxBytes, Charset cs) {
        if (in == null) return "";
        try {
            return new String(readAllBytes(in, maxBytes), cs);
        } catch (Exception e) {
            return "";
        } finally {
            try { in.close(); } catch (Exception ignored) {}
        }
    }

    public static String resolve(String base, String relative) {
        if (relative == null || relative.isEmpty()) return base;
        if (relative.startsWith("http://") || relative.startsWith("https://")) return relative;
        int slash = base.lastIndexOf('/');
        String dir = slash >= 0 ? base.substring(0, slash + 1) : base + "/";
        if (relative.startsWith("/")) {
            try {
                URL u = new URL(base);
                return u.getProtocol() + "://" + u.getHost() + relative;
            } catch (Exception e) { return dir + relative.substring(1); }
        }
        return dir + relative;
    }
}
