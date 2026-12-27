package com.nomoney.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/** 可选的联网 AI 解释：OpenAI 兼容 Chat Completions 接口，配置与密钥只存本机。 */
public final class AiClient {
    private AiClient() {}
    private static final String PREFS = "nomoney_native";

    public static String url(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("ai_url", ""); }
    public static String model(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("ai_model", ""); }
    public static String key(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("ai_key", ""); }
    public static boolean ready(Context c) {
        String u = url(c).trim();
        return u.startsWith("https://") && !TextUtils.isEmpty(model(c).trim());
    }
    public static void save(Context c, String url, String model, String key) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("ai_url", url == null ? "" : url.trim())
                .putString("ai_model", model == null ? "" : model.trim())
                .putString("ai_key", key == null ? "" : key.trim())
                .apply();
    }

    public interface Callback {
        void onSuccess(String answer, String model);
        void onError(String message);
    }

    public static void ask(final Context ctx, final String question, final String localContext, final Callback cb) {
        final String endpoint = url(ctx).trim(), m = model(ctx).trim(), k = key(ctx).trim();
        if (!ready(ctx)) { cb.onError("还没配置联网 AI 接口（工具 → 联网问答设置）"); return; }
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("model", m);
                JSONArray msgs = new JSONArray();
                JSONObject sys = new JSONObject();
                sys.put("role", "system");
                sys.put("content", "你是「没钱 No Money」劳动者办事手册的辅助解释员。规则：1) 只根据下面提供的本地资料回答，不编造金额、比例、文号、链接；资料不足就直说没有查到，并建议看官方入口或拨 12333/12345。2) 用大白话、按步骤说清先做什么、带什么、去哪办，不超过 350 字。3) 结尾提醒：具体以当地最新官方文件为准。4) 不要推荐任何收费代办。");
                msgs.put(sys);
                JSONObject usr = new JSONObject();
                usr.put("role", "user");
                usr.put("content", "用户问题：" + question + "\n\n本地检索到的资料（可能不完整）：\n" + localContext);
                msgs.put(usr);
                body.put("messages", msgs);
                body.put("temperature", 0.2);
                body.put("stream", false);
                Map<String, String> headers = new HashMap<>();
                if (!k.isEmpty()) headers.put("Authorization", "Bearer " + k);
                String text = Net.postJson(endpoint, body, headers, 9000, 30000, 256 * 1024);
                JSONObject resp = new JSONObject(text);
                JSONArray choices = resp.optJSONArray("choices");
                String answer = "";
                if (choices != null && choices.length() > 0) {
                    JSONObject msg = choices.getJSONObject(0).optJSONObject("message");
                    if (msg != null) answer = msg.optString("content", "");
                }
                if (answer == null || answer.trim().isEmpty()) {
                    String err = resp.optString("error", "");
                    throw new Exception(err.isEmpty() ? "接口返回为空" : err);
                }
                final String finalAnswer = answer.trim();
                new Handler(Looper.getMainLooper()).post(() -> cb.onSuccess(finalAnswer, m));
            } catch (Exception e) {
                final String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                new Handler(Looper.getMainLooper()).post(() -> cb.onError(msg));
            }
        }, "nomoney-ai").start();
    }
}
