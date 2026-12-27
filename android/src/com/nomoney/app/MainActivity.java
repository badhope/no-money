package com.nomoney.app;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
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
import java.util.Set;

/** 没钱 · 原生 Android 主界面：底部四个原生页签，无 WebView。 */
public class MainActivity extends Activity {
    public AppData data;
    public SharedPreferences prefs;
    public String role = "new-grad";
    public String cityId = "guangzhou";

    public String pendingStageId = "";
    public String pendingItemId = "";

    private FrameLayout content;
    private final List<LinearLayout> navItems = new ArrayList<>();
    private final List<ImageView> navIcons = new ArrayList<>();
    private final List<TextView> navLabels = new ArrayList<>();
    private int currentTab = 0;
    private HomeScreen homeScreen;
    private LessonScreen lessonScreen;
    private ChecklistScreen checklistScreen;
    private CityScreen cityScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupWindow();
        try {
            data = AppData.load(getAssets().open("data/app-data.json"));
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
    }

    private void setupWindow() {
        Window window = getWindow();
        window.setStatusBarColor(Ui.PAPER);
        window.setNavigationBarColor(Ui.PAPER);
        int flags = window.getDecorView().getSystemUiVisibility();
        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        window.getDecorView().setSystemUiVisibility(flags);
    }

    private View buildBottomNav() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Ui.CARD);
        bar.setElevation(Ui.dp(this, 8));
        bar.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
        String[] labels = {"首页", "第一课", "我的清单", "城市入口"};
        int[] icons = {R.drawable.ic_home, R.drawable.ic_book, R.drawable.ic_list, R.drawable.ic_pin};
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
            item.setClickable(true);
            item.setBackground(Ui.ripple(Ui.round(Color.TRANSPARENT, 0, 12, this)));
            ImageView iv = new ImageView(this);
            iv.setImageResource(icons[i]);
            iv.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22)));
            TextView tv = new TextView(this);
            tv.setText(labels[i]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            tv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = Ui.dp(this, 2);
            item.addView(iv);
            item.addView(tv, tlp);
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectTab(idx);
                }
            });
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
            navLabels.get(i).setTypeface(Typeface.create(i == 0 ? "sans-serif-medium" : "sans-serif-medium", active ? Typeface.BOLD : Typeface.NORMAL));
        }
    }

    public void selectTab(int tab) {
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
        } else {
            if (cityScreen == null) cityScreen = new CityScreen(this);
            else cityScreen.refresh();
            setContent(cityScreen.view);
        }
        updateNavColors();
    }

    private void setContent(View v) {
        if (v.getParent() instanceof ViewGroup) ((ViewGroup) v.getParent()).removeView(v);
        content.removeAllViews();
        content.addView(v, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    public void openFirstLesson(String roleId) {
        role = roleId;
        prefs.edit().putString("role_last", role).apply();
        pendingStageId = "";
        pendingItemId = "";
        lessonScreen = null;
        selectTab(1);
    }

    public void openLessonAt(String roleId, String stageId, String itemId) {
        role = roleId;
        prefs.edit().putString("role_last", role).apply();
        pendingStageId = stageId == null ? "" : stageId;
        pendingItemId = itemId == null ? "" : itemId;
        lessonScreen = null;
        selectTab(1);
    }

    public void setRole(String roleId) {
        role = roleId;
        prefs.edit().putString("role_last", role).apply();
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

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (currentTab != 0) {
            selectTab(0);
            return;
        }
        super.onBackPressed();
    }
}
