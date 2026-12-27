# 没钱 No Money — Android 原生版（v0.2.0）

不是 WebView 壳，也不是 PWA 套壳：用标准 Android SDK（Java + 原生 View + Canvas）重写的原生应用。包名 `com.nomoney.app`，minSdk 26（Android 8.0+）/ targetSdk 34，**不申请任何权限（没有 INTERNET）**。

数据与 Web 版 `v0.1.27` 同源：由脚本从 `src/data/rights/*`、`src/data/cityChannels.ts` 导出到 `assets/data/app-data.json`，生成后随 APK 离线可用。

## 现在能做什么

- **首页**：品牌、主标语、`52 城 / 69 条权益 / 44 条可办清单` 数字、上次身份继续入口、5 种身份卡（实习生 / 刚毕业 / 已就业 / 灵活就业 / 待业求职）。
- **第一课（原生纸墨办事桌）**：
  - 5 个身份各有自己的 6–8 条常识、4–6 个阶段、要办条目与 FAQ；切换身份滚到顶即可换一套。
  - 办事桌是**原生 Canvas 自绘**（不依赖 WebView / WebGL）：胡桃木桌 + 墨绿桌垫 + 5 件纸质物件（随身卡 / 合同纸 / 工资条 / 档案袋 / 手册）+ 黄铜印章 + 印泥；纸纤维、木纹、亚麻、牛皮纸、黄铜 5 张高清 JPEG 贴图打包在 `assets/textures/first-lesson/`。
  - 点纸张或拖动纸张：弹簧回位、倾斜、抬起；选中的物件高亮，下方「当前拿起」面板同步显示标题、大白话解释、盖「已懂」章 / 撤销。
  - 把黄铜印章拖到纸上（或点印章盖当前物件）：五段盖章动画 + 朱砂墨晕 + 纸面「已懂」章印；点空白桌面不拦截，页面可正常滑动。
  - 纸面文字按实际屏幕像素渲染，不随分辨率缩成小字；窄纸（工资条）只放标签与版式，完整标题与解释在下方原生面板里。
- **常识闪卡**：展开看「记住」句与「多知道一点」；已懂显示朱砂角标；「看对应教程」跳到阶段并展开对应条目；支持撤销与单条分享。
- **要办的（分步清单）**：阶段标签、进度条与「下一步」；每条含怎么做、可能拿到、要带材料、去哪办、时限、注意、官方入口；可加入我的清单、标记已办、看步骤、分享单条；「全部加入我的清单」；上一步 / 下一步阶段。
- **我的清单**：当前身份全部要办事项，打勾即存本机，今日进度条；全部加入 / 分享清单；点条目直接打开第一课对应阶段并展开。
- **城市入口**：52 城下拉选择（记住上次城市），每城四类官方入口（社保 / 医保 / 公积金 / 就业服务）+ 本地热线；全国通用入口与全国热线；外链交给系统浏览器打开（`ACTION_VIEW`，不需要本 App 联网）。
- **FAQ、复制问 AI 提示词、分享清单**：全部本机完成。
- **状态持久化**：`SharedPreferences("nomoney_native")`：`role_last`、`city_id`、`done_items`、`saved_items`、`understood_<guideKey>`；不上传、不注册、不收集个人信息。

## 源码结构

```
android/
├── AndroidManifest.xml              # 无权限、单 Activity、纸色主题
├── build_apk.sh                     # 零 Gradle 构建：aapt2 + ECJ + d8 + zipalign + apksigner
├── assets/
│   ├── data/app-data.json           # 导出脚本生成（不要手改）
│   └── textures/first-lesson/*.jpg  # 与 Web 版同一套高清贴图
├── res/                             # 图标（自适应 + 各密度 PNG）、4 个底部导航矢量图标、纸色主题
└── src/com/nomoney/app/
    ├── AppData.java                 # org.json 解析只读数据包
    ├── Ui.java                      # 纸墨色板 / 圆角卡片 / 按钮 / 分享 / 外链
    ├── MainActivity.java            # 单 Activity + 底部四页签 + SharedPreferences
    ├── HomeScreen.java              # 首页
    ├── LessonScreen.java            # 第一课：身份切换、办事桌、闪卡、分步清单、FAQ
    ├── PaperDeskView.java           # 原生 Canvas 纸墨办事桌（贴图、弹簧物理、拖拽、盖章）
    ├── ChecklistScreen.java         # 我的清单
    └── CityScreen.java              # 52 城城市入口
```

## 数据同步

Web 端数据是唯一来源。改完 `src/data/rights/*` 或 `src/data/cityChannels.ts` 后重跑：

```bash
npx tsx scripts/export-android-native-data.ts
```

会重写 `android/assets/data/app-data.json`（5 个身份指南、工作台五件映射、69 条权益条目、52 城入口、全国入口与热线）并打印字节数。Android 源码只读这份 JSON，不另外维护第二份文案。

## 构建

需要 Android SDK（build-tools 35.0.0 + platforms/android-35）、OpenJDK 11+。环境没有 `javac` 时用 Eclipse ECJ 编译器（从 Maven Central 下载 `org.eclipse.jdt:ecj:3.33.0` 到 `/tmp/ecj-3.33.0.jar`）。

```bash
# 1) 生成原生数据包
npx tsx scripts/export-android-native-data.ts

# 2) 打包并签名（keystore 只存本机私有区，绝不进公开仓）
ECJ_JAR=/tmp/ecj-3.33.0.jar \
NOMONEY_KS=/path/to/nomoney-android-release.keystore \
NOMONEY_KS_PASS="$(cat /path/to/nomoney-android-release.pass)" \
./android/build_apk.sh releases/0.1.27/NoMoney_0.2.0_android.apk
```

脚本步骤：`aapt2 compile` 资源 → `aapt2 link -A assets`（把 `assets/` 打进 APK）→ ECJ 编译全部 Java → `d8 --release --min-api 26` → 写入 `classes.dex` → `zipalign` → `apksigner`（v2 + v3，`--v4-signing-enabled false` 避免生成 `.idsig`）→ `aapt2 dump badging` 与 SHA-256。默认输出 `releases/0.1.27/NoMoney_0.2.0_android.apk`。

## 验收

本仓库环境没有 Android 模拟器 / adb / 真机，所以没有做真机截图验收；已做的是：

- ECJ 全量编译通过、d8 dex 生成成功；
- `apksigner verify` 通过（v2 + v3，证书 SHA-256 `58:66:B2:9A:CF:BA:E6:12:80:AF:FE:FC:50:EB:6E:E8:11:AA:B1:1E:4C:74:CF:27:EF:29:A3:CA:3C:2D:A6:11`，与旧版同一把 keystore，versionCode 2000 可直接覆盖 0.1.27.1 旧壳）；
- `aapt2 dump badging`：`package com.nomoney.app`、`versionCode 2000`、`versionName 0.2.0`、`minSdk 26`、`targetSdk 34`、label `没钱`；
- `aapt2 dump permissions`：无任何权限（没有 INTERNET）；
- `unzip -l`：只有 `classes.dex`、`assets/data/app-data.json`、`assets/textures/first-lesson/*.jpg`、图标与矢量图资源，无 `assets/www`；
- `dexdump`：只有 `com.nomoney.app.*` 类，无任何 `WebView` / `loadUrl` 引用；
- `python3` 校验导出 JSON：5 个指南的阶段、条目、工作台五件映射、52 城全部有对应记录。

真机安装后如果遇到机型相关的显示或手势问题，请带机型与截图反馈；这里没有真机无法替你判断 OEM 差异。
