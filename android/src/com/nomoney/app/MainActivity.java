package com.nomoney.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 没钱 · 劳动者办事手册 Android 壳（零第三方依赖，离线内置 dist/www）。
 *
 * 通过 shouldInterceptRequest 把 https://no-money.local/ 映射到 APK 内的 assets/www：
 * - 断网可用，不依赖 GitHub Pages；
 * - History 路由回退到 index.html；
 * - 外部链接一律交给系统浏览器，不在 WebView 里漂走。
 */
public class MainActivity extends Activity {
    private static final String VIRTUAL_HOST = "no-money.local";
    // 必须用根路径启动：Vue Router 看到 /index.html 会把它当成不存在的路由（404 页面不存在）
    private static final String START_URL = "https://no-money.local/";
    private static final String PAPER = "#f7f2e7";

    private WebView webView;
    private LinearLayout splashView;
    private TextView splashNote;
    private boolean splashHidden = false;

    @SuppressLint({"SetJavaScriptEnabled", "SetJavaScriptCanOpenWindowsAutomatically"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupWindow();

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor(PAPER));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor(PAPER));
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        root.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        splashView = buildSplash();
        root.addView(splashView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setTextZoom(100);
        // 让 WebView 按 index.html 里的 viewport meta 以手机宽度渲染，避免旧 WebView 用桌面宽屏布局挤成一团
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(s.getUserAgentString() + " NoMoneyAndroid/" + appVersion());

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, false);

        WebView.setWebContentsDebuggingEnabled(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return request == null ? null : intercept(request.getUrl());
            }

            @Override
            @SuppressWarnings("deprecation")
            public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
                return intercept(Uri.parse(url));
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return request != null && handleUrl(request.getUrl());
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(Uri.parse(url));
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                Uri started = Uri.parse(url);
                if (isVirtualHost(started) && "/index.html".equals(started.getPath())) {
                    view.loadUrl(START_URL);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                hideSplash();
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    showLoadError();
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                // target="_blank" 的外部官网链接：交给系统浏览器打开
                WebView.HitTestResult result = view.getHitTestResult();
                String extra = result == null ? null : result.getExtra();
                if (!TextUtils.isEmpty(extra) && extra.startsWith("http")) {
                    openExternal(Uri.parse(extra));
                }
                return false;
            }
        });

        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition,
                                        String mimetype, long contentLength) {
                if (url != null && url.startsWith("http")) {
                    openExternal(Uri.parse(url));
                } else {
                    Toast.makeText(MainActivity.this,
                            "导出文件请在手机浏览器里打开本站操作", Toast.LENGTH_SHORT).show();
                }
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
            String restored = webView.getUrl();
            if (restored == null || restored.endsWith("/index.html")) {
                webView.loadUrl(START_URL);
            }
        } else {
            webView.loadUrl(START_URL);
        }
    }

    private void setupWindow() {
        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor(PAPER));
        window.setNavigationBarColor(Color.parseColor(PAPER));
        int flags = window.getDecorView().getSystemUiVisibility();
        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        window.getDecorView().setSystemUiVisibility(flags);
    }

    private LinearLayout buildSplash() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(Color.parseColor(PAPER));
        int pad = dp(28);
        box.setPadding(pad, pad, pad, pad);

        ImageView icon = new ImageView(this);
        icon.setImageResource(R.mipmap.ic_launcher);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(84), dp(84));
        box.addView(icon, iconLp);

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextColor(Color.parseColor("#1c2520"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        title.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.SERIF,
                android.graphics.Typeface.BOLD));
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(14);
        box.addView(title, titleLp);

        TextView sub = new TextView(this);
        sub.setText(R.string.app_subtitle);
        sub.setTextColor(Color.parseColor("#6a5f4e"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sub.setLetterSpacing(0.12f);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(4);
        box.addView(sub, subLp);

        splashNote = new TextView(this);
        splashNote.setText(R.string.splash_note);
        splashNote.setTextColor(Color.parseColor("#9a3322"));
        splashNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        splashNote.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteLp.topMargin = dp(22);
        box.addView(splashNote, noteLp);
        return box;
    }

    private void hideSplash() {
        if (splashHidden || splashView == null) {
            return;
        }
        splashHidden = true;
        splashView.animate().alpha(0f).setDuration(220).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (splashView != null) {
                    splashView.setVisibility(View.GONE);
                }
            }
        }).start();
    }

    private void showLoadError() {
        if (splashNote == null || splashView == null) {
            return;
        }
        splashHidden = false;
        splashView.setAlpha(1f);
        splashView.setVisibility(View.VISIBLE);
        splashNote.setText("页面没有加载出来。点这里重试；如果反复出现，请把手机型号告诉我。");
        splashView.setClickable(true);
        splashView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideSplash();
                webView.loadUrl(START_URL);
            }
        });
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private String appVersion() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName == null ? "unknown" : info.versionName;
        } catch (Exception e) {
            return "unknown";
        }
    }

    private boolean handleUrl(Uri uri) {
        if (uri == null) {
            return false;
        }
        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (isVirtualHost(uri)) {
            if ("https".equalsIgnoreCase(scheme)) {
                String path = uri.getPath();
                if (path == null || path.isEmpty() || "/index.html".equals(path)) {
                    String query = uri.getEncodedQuery();
                    webView.loadUrl("https://" + VIRTUAL_HOST + "/" + (query == null ? "" : "?" + query));
                    return true;
                }
                return false;
            }
            if ("http".equalsIgnoreCase(scheme)) {
                String rest = uri.getEncodedPath();
                if (rest == null || rest.isEmpty()) {
                    rest = "/index.html";
                }
                String query = uri.getEncodedQuery();
                webView.loadUrl("https://" + VIRTUAL_HOST + rest + (query == null ? "" : "?" + query));
                return true;
            }
        }
        // 外部官网、tel:、mailto: 等一律交给系统
        openExternal(uri);
        return true;
    }

    private boolean isVirtualHost(Uri uri) {
        return uri != null && VIRTUAL_HOST.equalsIgnoreCase(uri.getHost());
    }

    private void openExternal(Uri uri) {
        if (uri == null) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "没有可打开这个链接的应用", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "打不开这个链接，请复制到浏览器试试", Toast.LENGTH_SHORT).show();
        }
    }

    private WebResourceResponse intercept(Uri uri) {
        if (!isVirtualHost(uri) || !"https".equalsIgnoreCase(uri.getScheme())) {
            return null;
        }
        String rawPath = uri.getPath();
        if (rawPath == null || rawPath.isEmpty()) {
            rawPath = "/index.html";
        }
        // APK 内离线资源，不注册 Service Worker，避免和系统 WebView 的 SW 缓存打架
        if ("/sw.js".equals(rawPath) || rawPath.startsWith("/workbox-")) {
            return textResponse(404, "Not Found", "not found");
        }
        String path = Uri.decode(rawPath);
        while (path.startsWith("/")) {
            path = path.substring(1);
        }
        if (path.contains("..")) {
            return textResponse(403, "Forbidden", "forbidden");
        }
        String mime = guessMime(path);
        InputStream in = null;
        try {
            in = getAssets().open("www/" + path);
        } catch (IOException e) {
            in = null;
        }
        if (in == null) {
            String last = path.substring(path.lastIndexOf('/') + 1);
            boolean looksStatic = path.startsWith("assets/") || path.startsWith("data/")
                    || path.startsWith("rules/") || path.startsWith("icons/")
                    || path.startsWith("textures/") || path.startsWith("maps/")
                    || path.startsWith("knowledge/") || last.contains(".")
                    || path.equals("manifest.webmanifest");
            if (looksStatic) {
                return textResponse(404, "Not Found", "not found");
            }
            // Vue Router history 路由：没有扩展名的路径都回退到 index.html
            try {
                in = getAssets().open("www/index.html");
                mime = "text/html";
            } catch (IOException e) {
                return textResponse(404, "Not Found", "not found");
            }
        }
        boolean binary = isBinaryMime(mime);
        Map<String, String> headers = new HashMap<>();
        headers.put("Cache-Control", "no-cache");
        headers.put("Access-Control-Allow-Origin", "*");
        return new WebResourceResponse(mime, binary ? null : "utf-8", 200, "OK", headers, in);
    }

    private WebResourceResponse textResponse(int status, String reason, String body) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Cache-Control", "no-store");
        return new WebResourceResponse("text/plain", "utf-8", status, reason, headers,
                new ByteArrayInputStream(body.getBytes()));
    }

    private boolean isBinaryMime(String mime) {
        return mime.startsWith("image/") || mime.startsWith("font/")
                || mime.equals("application/octet-stream") || mime.equals("application/wasm");
    }

    private String guessMime(String path) {
        String lower = path.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".html") || lower.endsWith(".htm")) return "text/html";
        if (lower.endsWith(".js") || lower.endsWith(".mjs")) return "application/javascript";
        if (lower.endsWith(".css")) return "text/css";
        if (lower.endsWith(".json") || lower.endsWith(".map")) return "application/json";
        if (lower.endsWith(".webmanifest") || lower.endsWith(".manifest")) return "application/manifest+json";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".ico")) return "image/x-icon";
        if (lower.endsWith(".woff2")) return "font/woff2";
        if (lower.endsWith(".woff")) return "font/woff";
        if (lower.endsWith(".ttf")) return "font/ttf";
        if (lower.endsWith(".txt")) return "text/plain";
        if (lower.endsWith(".xml")) return "application/xml";
        if (lower.endsWith(".wasm")) return "application/wasm";
        return "application/octet-stream";
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (webView != null) {
            webView.saveState(outState);
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onPause() {
        if (webView != null) {
            webView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
