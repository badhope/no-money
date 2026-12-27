package com.nomoney.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** 没钱 · 原生 Android 主界面：底部五个原生页签 + 覆盖页（搜索/计算器/情景包/材料夹）。无 WebView。 */
public class MainActivity extends Activity {
    public AppData data;
    public SharedPreferences prefs;
    public String role = "new-grad";
    public String cityId = "guangzhou";

    public String pendingStageId = "";
    public String pendingItemId = "";
    public String pendingLessonId = "";

    public static final int REQ_EXPORT_BACKUP = 4001;
    public static final int REQ_IMPORT_BACKUP = 4002;
    public static final int REQ_TAKE_PHOTO = 4003;
    public static final int REQ_PICK_PHOTO = 4004;
    public static final int REQ_NOTIFY_PERM = 4005;

    public MaterialsScreen materialsScreen;

    private FrameLayout content;
    private final List<LinearLayout> navItems = new ArrayList<>();
    private final List<ImageView> navIcons = new ArrayList<>();
    private final List<TextView> navLabels = new ArrayList<>();
    private int currentTab = 0;
    private boolean overlayShown = false;
    private HomeScreen homeScreen;
    private LessonScreen lessonScreen;
    private ChecklistScreen checklistScreen;
    private CityScreen cityScreen;
    private ToolsScreen toolsScreen;

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean ttsInitStarted = false;

    @Override
    protected void attachBaseContext(Context newBase) {
        Context base = newBase;
        try {
            SharedPreferences sp = newBase.getSharedPreferences("nomoney_native", MODE_PRIVATE);
            if (sp.getBoolean("large_font", false)) {
                Configuration cfg = new Configuration(newBase.getResources().getConfiguration());
                cfg.fontScale = 1.16f;
                base = newBase.createConfigurationContext(cfg);
            }
        } catch (Exception ignored) {}
        super.attachBaseContext(base);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupWindow();
        try {
            data = Updates.loadData(this);
        } catch (Exception e) {
            Toast.makeText(this, "数据包读取失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        prefs = getSharedPreferences("nomoney_native", MODE_PRIVATE);
        String savedRole = prefs.getString("role_last", "new-grad");
        if (!TextUtils.isEmpty(savedRole)) role = savedRole;
        String savedCity = prefs.getString("city_id", "guangzhou");
        if (!TextUtils.isEmpty(savedCity)) cityId = savedCity;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.PAPER);

        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(buildBottomNav(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        selectTab(0);
        handleIntent(getIntent());
        maybeShowOnboarding();
        Notify.ensureChannels(this);
        if (Updates.autoUpdateEnabled(this)) UpdateJobService.schedule(this);
        NextWidgetProvider.updateAll(this);
        Updates.autoCheckOnLaunch(this);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        String shortcut = intent.getStringExtra("shortcut");
        if ("com.nomoney.app.SHORTCUT_CHECKLIST".equals(action) || "checklist".equals(shortcut)) selectTab(2);
        else if ("com.nomoney.app.SHORTCUT_CITY".equals(action) || "city".equals(shortcut)) selectTab(3);
        else if ("com.nomoney.app.SHORTCUT_TOOLS".equals(action) || "tools".equals(shortcut)) selectTab(4);
    }

    private void maybeShowOnboarding() {
        if (prefs.getBoolean("onboarded", false)) return;
        if (currentTab != 0 || overlayShown) return;
        boolean hasProgress = false;
        for (String key : prefs.getAll().keySet()) {
            if (key.startsWith("understood_") || key.equals("role_last") || key.equals("city_id")
                    || key.equals("done_items") || key.equals("saved_items") || key.equals("reminders_v1")) {
                hasProgress = true;
                break;
            }
        }
        if (hasProgress) {
            prefs.edit().putBoolean("onboarded", true).apply();
            return;
        }
        showOverlay(new OnboardingScreen(this).view);
    }

    /** 首次引导完成：保存身份与城市；toLesson=true 直接进第一课，否则回首页。 */
    public void finishOnboarding(String roleId, String cityId, boolean toLesson) {
        setRole(roleId);
        setCity(cityId);
        prefs.edit().putBoolean("onboarded", true).apply();
        if (toLesson) {
            openFirstLesson(roleId);
        } else {
            overlayShown = false;
            selectTab(0);
        }
    }

    private void setupWindow() {
        Window window = getWindow();
        window.setStatusBarColor(Ui.PAPER);
        window.setNavigationBarColor(Ui.PAPER);
        int flags = window.getDecorView().getSystemUiVisibility();
        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        window.getDecorView().setSystemUiVisibility(flags);
    }

    private View buildBottomNav() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Ui.CARD);
        bar.setElevation(Ui.dp(this, 8));
        bar.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        String[] labels = {"首页", "第一课", "我的清单", "城市入口", "工具"};
        int[] icons = {R.drawable.ic_home, R.drawable.ic_book, R.drawable.ic_list, R.drawable.ic_pin, R.drawable.ic_tool};
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            item.setClickable(true);
            item.setBackground(Ui.ripple(Ui.round(Color.TRANSPARENT, 0, 12, this)));
            ImageView iv = new ImageView(this);
            iv.setImageResource(icons[i]);
            iv.setContentDescription(labels[i]);
            iv.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 21), Ui.dp(this, 21)));
            TextView tv = new TextView(this);
            tv.setText(labels[i]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            tv.setGravity(Gravity.CENTER);
            tv.setSingleLine(true);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = Ui.dp(this, 2);
            item.addView(iv);
            item.addView(tv, tlp);
            item.setOnClickListener(v -> selectTab(idx));
            bar.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            navItems.add(item);
            navIcons.add(iv);
            navLabels.add(tv);
        }
        View topLine = new View(this);
        topLine.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        topLine.setBackgroundColor(Ui.BORDER);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(topLine);
        wrap.addView(bar);
        return wrap;
    }

    private void updateNavColors() {
        for (int i = 0; i < navItems.size(); i++) {
            boolean active = i == currentTab;
            int color = active ? Ui.SEAL : Ui.TEXT_3;
            navIcons.get(i).setColorFilter(color);
            navLabels.get(i).setTextColor(color);
            navLabels.get(i).setTypeface(Typeface.create("sans-serif-medium", active ? Typeface.BOLD : Typeface.NORMAL));
        }
    }

    public void selectTab(int tab) {
        overlayShown = false;
        if (tab < 0 || tab > 4) tab = 0;
        currentTab = tab;
        if (tab == 0) {
            if (homeScreen == null) homeScreen = new HomeScreen(this);
            else homeScreen.refresh();
            setContent(homeScreen.view);
        } else if (tab == 1) {
            if (lessonScreen == null) lessonScreen = new LessonScreen(this);
            else lessonScreen.onShown();
            setContent(lessonScreen.view);
        } else if (tab == 2) {
            if (checklistScreen == null) checklistScreen = new ChecklistScreen(this);
            else checklistScreen.refresh();
            setContent(checklistScreen.view);
        } else if (tab == 3) {
            if (cityScreen == null) cityScreen = new CityScreen(this);
            else cityScreen.refresh();
            setContent(cityScreen.view);
        } else {
            if (toolsScreen == null) toolsScreen = new ToolsScreen(this);
            else toolsScreen.refresh();
            setContent(toolsScreen.view);
        }
        updateNavColors();
    }

    /** 在当前页签内打开覆盖页（搜索、计算器、情景包、材料夹）；返回键回到当前页签。 */
    public void showOverlay(View v) {
        overlayShown = true;
        setContent(v);
        updateNavColors();
    }

    public boolean isOverlayShown() { return overlayShown; }

    public void closeOverlay() {
        overlayShown = false;
        materialsScreen = null;
        selectTab(currentTab);
    }

    private void setContent(View v) {
        if (v.getParent() instanceof ViewGroup) ((ViewGroup) v.getParent()).removeView(v);
        content.removeAllViews();
        content.addView(v, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void dropScreens() {
        homeScreen = null; lessonScreen = null; checklistScreen = null; cityScreen = null; toolsScreen = null;
    }

    /** 下载到新数据后立即生效（主线程调用）。 */
    public void applyUpdatedData(AppData d) {
        if (d == null) return;
        stopSpeak();
        data = d;
        dropScreens();
        if (overlayShown) closeOverlay(); else selectTab(currentTab);
        NextWidgetProvider.updateAll(this);
    }

    public void resetToBundledData() {
        stopSpeak();
        data = Updates.resetToBundled(this);
        dropScreens();
        if (overlayShown) closeOverlay(); else selectTab(currentTab);
        NextWidgetProvider.updateAll(this);
        Toast.makeText(this, "已回退到 APK 内置数据（" + data.dataVersion + "）", Toast.LENGTH_LONG).show();
    }

    public void checkUpdatesManually() {
        Toast.makeText(this, "正在检查更新…", Toast.LENGTH_SHORT).show();
        Updates.checkAsync(this, r -> {
            if (r.status == Updates.UPDATED && r.data != null) {
                applyUpdatedData(r.data);
                Toast.makeText(this, "数据已更新到 " + r.version, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, r.message, Toast.LENGTH_LONG).show();
                if (toolsScreen != null && currentTab == 4 && !overlayShown) toolsScreen.refresh();
                if (homeScreen != null && currentTab == 0 && !overlayShown) homeScreen.refresh();
            }
        });
    }

    public void openFirstLesson(String roleId) {
        role = roleId;
        prefs.edit().putString("role_last", role).apply();
        pendingStageId = "";
        pendingItemId = "";
        pendingLessonId = "";
        lessonScreen = null;
        selectTab(1);
    }

    public void openLessonAt(String roleId, String stageId, String itemId) {
        role = roleId;
        prefs.edit().putString("role_last", role).apply();
        pendingStageId = stageId == null ? "" : stageId;
        pendingItemId = itemId == null ? "" : itemId;
        pendingLessonId = "";
        lessonScreen = null;
        selectTab(1);
    }

    public void openLessonForRole(String roleId, String lessonId) {
        role = roleId;
        prefs.edit().putString("role_last", role).apply();
        pendingStageId = "";
        pendingItemId = "";
        pendingLessonId = lessonId == null ? "" : lessonId;
        lessonScreen = null;
        selectTab(1);
    }

    public void reloadAfterRestore() {
        role = prefs.getString("role_last", "new-grad");
        cityId = prefs.getString("city_id", "guangzhou");
        dropScreens();
        if (overlayShown) closeOverlay(); else selectTab(currentTab);
        NextWidgetProvider.updateAll(this);
        if (Updates.autoUpdateEnabled(this)) UpdateJobService.schedule(this);
    }

    public void setRole(String roleId) {
        role = roleId;
        prefs.edit().putString("role_last", role).apply();
        NextWidgetProvider.updateAll(this);
    }

    /** IP 城市识别回调后刷新首页，让建议条立即出现。 */
    public void refreshHomeIfVisible() {
        if (currentTab == 0 && !overlayShown && homeScreen != null) homeScreen.refresh();
    }

    public String lastRoleLabel() {
        String saved = prefs.getString("role_last", "");
        if (TextUtils.isEmpty(saved)) return "";
        AppData.RoleCard c = data.card(saved);
        return c.quickLabel;
    }

    public Set<String> understood(String guideKey) {
        Set<String> s = prefs.getStringSet("understood_" + guideKey, null);
        return s == null ? new HashSet<String>() : new HashSet<String>(s);
    }

    public boolean isUnderstood(String guideKey, String lessonId) {
        return understood(guideKey).contains(lessonId);
    }

    public void setUnderstood(String guideKey, String lessonId, boolean value) {
        Set<String> s = understood(guideKey);
        if (value) s.add(lessonId);
        else s.remove(lessonId);
        prefs.edit().putStringSet("understood_" + guideKey, s).apply();
    }

    public Set<String> doneItems() {
        Set<String> s = prefs.getStringSet("done_items", null);
        return s == null ? new HashSet<String>() : new HashSet<String>(s);
    }

    public Set<String> savedItems() {
        Set<String> s = prefs.getStringSet("saved_items", null);
        return s == null ? new HashSet<String>() : new HashSet<String>(s);
    }

    public boolean isDone(String itemId) {
        return doneItems().contains(itemId);
    }

    public boolean isSaved(String itemId) {
        return savedItems().contains(itemId) || isDone(itemId);
    }

    public void setDone(String itemId, boolean done) {
        Set<String> doneSet = doneItems();
        Set<String> savedSet = savedItems();
        if (done) { doneSet.add(itemId); savedSet.add(itemId); }
        else doneSet.remove(itemId);
        prefs.edit().putStringSet("done_items", doneSet).putStringSet("saved_items", savedSet).apply();
        NextWidgetProvider.updateAll(this);
    }

    public void setSaved(String itemId) {
        Set<String> savedSet = savedItems();
        savedSet.add(itemId);
        prefs.edit().putStringSet("saved_items", savedSet).apply();
    }

    public void saveMany(List<String> ids) {
        Set<String> savedSet = savedItems();
        savedSet.addAll(ids);
        prefs.edit().putStringSet("saved_items", savedSet).apply();
    }

    public void setCity(String id) {
        cityId = id;
        prefs.edit().putString("city_id", id).apply();
    }

    public String shareChecklistText(AppData.Guide g) {
        StringBuilder sb = new StringBuilder();
        sb.append(g.checklistTitle).append("\n");
        for (String id : g.itemIds) {
            AppData.CatalogItem it = data.catalog.get(id);
            if (it == null) continue;
            sb.append(isDone(id) ? "☑ " : "☐ ").append(it.title);
            AppData.Stage st = g.stageOfItem(id);
            if (st != null) sb.append("（").append(st.shortLabel).append("）");
            sb.append("\n");
        }
        sb.append("来自「没钱 · 劳动者办事手册」· 只存本机");
        return sb.toString();
    }

    // ---------------- 通知权限 / 朗读 ----------------

    public void ensureNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIFY_PERM);
            }
        }
    }

    public void speak(String text) {
        if (text == null || text.isEmpty()) return;
        if (!ttsInitStarted) {
            ttsInitStarted = true;
            pendingSpeak = text;
            tts = new TextToSpeech(this, status -> {
                ttsReady = status == TextToSpeech.SUCCESS;
                if (ttsReady) {
                    try { tts.setLanguage(Locale.CHINA); } catch (Exception ignored) {}
                    if (pendingSpeak != null && !pendingSpeak.isEmpty()) {
                        String first = pendingSpeak;
                        pendingSpeak = "";
                        try { tts.speak(first, TextToSpeech.QUEUE_FLUSH, null, "nomoney_read"); } catch (Exception ignored) {}
                    }
                    Toast.makeText(this, "正在朗读，再点一次停止", Toast.LENGTH_SHORT).show();
                } else Toast.makeText(this, "这台手机没有可用的朗读引擎", Toast.LENGTH_SHORT).show();
            });
            return;
        }
        if (tts != null && ttsReady) {
            tts.stop();
            tts.setLanguage(Locale.CHINA);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nomoney_read");
        } else {
            pendingSpeak = text;
            Toast.makeText(this, "朗读引擎还在准备，请再点一次", Toast.LENGTH_SHORT).show();
        }
    }

    private String pendingSpeak = "";

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_NOTIFY_PERM) {
            boolean granted = grantResults != null && grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED;
            Toast.makeText(this, granted ? "已开启通知：到点会发系统通知" : "未开启系统通知：提醒仍会保存在工具页列表，但到点可能收不到通知", Toast.LENGTH_LONG).show();
            if (toolsScreen != null && currentTab == 4) toolsScreen.refresh();
        }
    }

    public void stopSpeak() {
        try { if (tts != null) tts.stop(); } catch (Exception ignored) {}
    }

    @Override
    protected void onDestroy() {
        try { if (tts != null) { tts.stop(); tts.shutdown(); } } catch (Exception ignored) {}
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_EXPORT_BACKUP && resultCode == RESULT_OK && data != null && data.getData() != null) {
            BackupHelper.exportToUri(this, data.getData());
            if (toolsScreen != null && currentTab == 4) toolsScreen.refresh();
        } else if (requestCode == REQ_IMPORT_BACKUP && resultCode == RESULT_OK && data != null && data.getData() != null) {
            BackupHelper.importFromUri(this, data.getData());
        } else if ((requestCode == REQ_TAKE_PHOTO || requestCode == REQ_PICK_PHOTO) && materialsScreen != null) {
            materialsScreen.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (overlayShown) {
            closeOverlay();
            return;
        }
        if (currentTab != 0) {
            selectTab(0);
            return;
        }
        super.onBackPressed();
    }
}
