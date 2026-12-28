# 更新日志

All notable changes follow [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).
版本口径：`0.MINOR.PATCH` 三段式，默认只递增末段；架构/依赖边界级切换才升 MINOR；历史 `3.x` 标签保留。

## [Unreleased] — 2026-12-28 仓库收官（非商业许可与开源展示）

Web / Windows `0.1.27` 与 Android `0.4.2` 版本号不变；本轮做仓库级收官，不重建已发布安装包。

### Changed

- **许可证改为非商业**：根许可由 MIT 改为 PolyForm Noncommercial License 1.0.0（仅限学习与非商业用途，商用联系 `3383432254@qq.com`）；新增中文摘要 `LICENSE.zh-CN.md`；`package.json` / `Cargo.toml` / OpenAPI / 第三方声明 / 中英文 README 同步；第三方依赖仍按各自许可（6 个生产依赖：5 MIT + 1 Apache-2.0）。
- **文档与展示翻新**：重写 `README.md`、`README.zh-CN.md`（新版封面、本地徽章、六张 0.1.27 真实截图、Android 0.4.2 折叠详情、数据置信度、非商业许可）；重写 `TERMS.md`、`PRIVACY.md`；更新 `AGENTS.md`、`ARCHITECTURE.md`、`ROADMAP.md`、`docs/VERSIONING.md`、`docs/ENGINEERING.md` 当前基线；为 `docs/POSITIONING.md`、`docs/REALITY-AND-SCOPE.md`、`docs/AUDIT-2026-11-19.md` 加历史口径说明；`docs/DEPLOYMENT.md` 更新体积口径。
- **官网 `site/index.html`**：全部换为新版文案与统计口径（52 城、广东 21 市全核完、5 种身份第一课、44 条 L2、69 条权益与教程）；替换六张实拍图并删除旧图；下载区新增 Android 原生 APK 与网页版 / PWA 卡片、Android SHA-256 与未签名提示；页脚改非商业许可与当前版本。
- **网页版真正上线 `/no-money/app/`**：`pages.yml` 在部署官网时以 `VITE_BASE=/no-money/app/` 构建 Web / PWA 并放入 `site/app/`，`https://badhope.github.io/no-money/app/` 可直接打开；构建后的应用壳同时作为 `404.html` 兜底深链接（非 `/no-money/app/` 路径回官网）；README 网页版链接同步修正。
- **首屏与体积优化**：Three.js 独立为 `vendor-three` 按需块（125K gzip），3D 贴图压缩到约 280 KB 并移出 PWA 预缓存，PNG 图标与 OG 图量化压缩；`dist` 4.92 MB（新 OG 后约 5.2 MB，仍在 5 MB 二进制预算内），PWA 1.54 MB（预算 3 MB），首屏 195K gzip（预算 300K）。
- **仓库清理**：删除 `releases/0.1.2`–`0.1.26` 共 25 个历史发布包目录与全部旧截图，只保留 `releases/0.1.27`（3 个安装包）；`site/app/` 加入 `.gitignore`，由 Pages 工作流构建。

## [0.4.2] — 2026-12-28

Android 原生版 0.4.2：按 `docs/ANDROID-ROADMAP.md` 完成 0.4.2 清单（城市条款扩充、政策更新订阅、官方链接巡检）；数据版本升至 `2026.12.28.2`。

### Added / Changed

- **城市条款扩充**：导出脚本接入 `src/data/cityBenefits.ts` 与 `public/rules/*.json` 的 `medicalTiers`：17 城共 36 档医保缴费档位（`id/name/rate/baseMonthly/note` + 来源标题/URL/日期/置信度/文号/执行时间）；广东 21 市失业金标准按《广东省失业保险条例》第十九条（当地最低工资 × 90%）推导并标 `confidence=derived`，附最低工资文件与条例两份来源；广州/深圳/东莞/佛山/珠海/中山/惠州 7 城公积金贷款最高额度、最低首付与上浮说明（文号/有效期/官方原文）。其余城市导出 `collected=false`，原生端明确写「未收录（不猜数）」并给官方入口与 12329 / 12333。
- **城市页去密集**：基础政策速查卡只保留基数/费率/最低工资/计发基数与依据；医保档位、公积金贷款、失业金各自拆成独立卡片；两端都缺的城市合并成一张紧凑「未收录」卡与官方入口按钮；未单列医保档位的城市不额外堆说明。
- **官方链接巡检**：新增 `scripts/check-city-links.ts`（`npm run links:city`）并发检查 52 城 156 个唯一官方入口 URL 的 HTTP 状态，写 `public/data/city-link-status.json`；导出脚本合并 `source-watch-status.json`（政策依据 232 个）为 `linkHealth`（共 388 个：正常 328 / 暂时打不开 60；按状态区分 404/410 与 403/412/429/503/超时）。城市页入口卡片、依据按钮、医保原文按钮与缺失卡入口标黄并说明原因；页面底部与工具页显示巡检日期与数量；更新日志写入巡检摘要。`source-watch.yml` 增加巡检步骤并把 `city-link-status.json` 一并发布到 `data-status` 分支。
- **政策更新订阅**：`latest.json` 增加 `changeScope`（本轮涉及 31 城、`roles: "*"`）；`Updates` 解析来源范围并返回 `scoped/relevant`；`UpdateJobService` 在开启「只提醒我在意的城市与身份」且变化与当前 `city_id`/`role_last` 无关时静默落盘不通知（有新版本 App 仍提醒）；工具页新增开关与当前范围说明、更新信息增加关注范围与链接巡检行；换城市/身份自动跟随，无需账号。
- **版本**：Android `versionName 0.4.2` / `versionCode 4200`，`Updates.APP_VERSION_CODE=4200`；数据版本 `2026.12.28.2`、`publishedAt=2026-12-28`；APK 1,272,587 bytes，SHA-256 `887e777eea7905e269db34463d3b7032f9cfafb777159f1b9b4d9157d8bc6d79`；`site/android/latest.json` 的 `appVersionCode=4200`、`appVersionName=0.4.2`、`changeScope` 已写入。

### Verification

- 数据导出：`android/assets/data/app-data.json`、`site/android/app-data.json` 字节一致（350,391 bytes，SHA-256 `cc85c446d3546040674dbd87b00d6e455af5faf5f08883722fcdb5d721cbac4f`）；`latest.json` 的 `sha256`/`size` 一致；17 城 36 档医保、7 城公积金、21 城失业金、31 城 `changeScope`、388 项链接巡检（60 异常）与源文件一致。
- ECJ 全量编译、d8 单 dex、`apksigner verify` v2+v3 通过；权限仍仅 INTERNET / ACCESS_NETWORK_STATE / POST_NOTIFICATIONS / RECEIVE_BOOT_COMPLETED；无 WebView / LambdaMetafactory 残留；Manifest 组件齐全；`assets/data/app-data.json` 与 `site/android/app-data.json` 字节一致。
- `npm run check` 全量通过（含 vue-tsc、typecheck:test、依赖环、单测+覆盖、引擎自检、52 城新鲜度）。
- 三端推送 main；GitHub Actions CI 两项通过；GitHub Release v0.1.27 替换为 `NoMoney_0.4.2_android.apk` 并回读哈希一致；三镜像 `latest.json` 实测 `2026.12.28.2 / 4200 / 0.4.2` 且数据包 SHA 一致。
- 环境无 Android 模拟器 / adb / 真机，未做真机截图与交互验收；新增的独立条款卡片、链接标黄、关注范围开关与静默更新需真机验证。

## [0.4.1] — 2026-12-28

Android 原生版 0.4.1：按 `docs/ANDROID-ROADMAP.md` 完成 0.4.1 清单（通知栏标记已办、材料夹标签/压缩/多选、搜索同义词与相近建议、大字号、紧凑组件、无障碍）；数据版本维持 `2026.12.28.1`。

### Added / Changed

- **通知栏「标记已办」**：`Notify.reminder` 带 `itemId` 时添加 `MarkDoneReceiver` 广播操作按钮（新增 `ic_check` 图标）；`MarkDoneReceiver` 写入 `done_items` + `saved_items`、取消原提醒通知、弹出「已标记已办」确认通知、刷新桌面组件；`Reminders.schedule` Intent 补传 `itemId`。
- **材料夹增强**：`MaterialsStore` 新增标签存储（`materials_tags_v1`，5 类：证件/合同/工资条/回执/其他）、按标签筛选、删除同步清标签；`importUri` 与 `commitCapture` 自动压缩到最长边 2000px、JPEG 86 重编码、透明 PNG 填白底，去掉 EXIF 定位/设备元数据并限制采样内存；`MaterialsScreen` 新增标签筛选条、标签编辑对话框、多选管理/批量删除、空筛选提示与压缩说明。
- **搜索增强**：`SearchScreen` 增加 14 组常见说法同义词扩展；无结果时按共同汉字比例给出最多 4 条「你是不是想找」建议并可点击重搜。
- **大字号**：`MainActivity.attachBaseContext` 读取 `large_font` 并用 1.16 fontScale 创建配置上下文；工具页新增开关，切换后 `recreate()` 立即全局放大并持久化；`Updates.largeFontEnabled/setLargeFontEnabled`。
- **紧凑桌面组件**：新增 `res/layout/widget_next_compact.xml`（3×1 横向），`next_widget_info.xml` 最小 180×40dp、targetCell 3×1；`NextWidgetProvider` 读取 `OPTION_APPWIDGET_MIN_WIDTH`（<230dp 用紧凑布局）并重写 `onAppWidgetOptionsChanged`。
- **无障碍**：底部导航图标、材料缩略图/预览、组件根布局补 contentDescription。
- **版本**：Android `versionName 0.4.1` / `versionCode 4100`，`Updates.APP_VERSION_CODE=4100`；APK 1,256,203 bytes，SHA-256 `000a76751766127b19a6cc7a04c961cb349336a2f4f491ae3356ffbd4e038ac5`；`site/android/latest.json` 的 `appVersionCode=4100`、`appVersionName=0.4.1`，数据版本仍 `2026.12.28.1`。

### Verification

- ECJ 全量编译、d8 单 dex、`apksigner verify` v2+v3 通过；权限仍仅 INTERNET / ACCESS_NETWORK_STATE / POST_NOTIFICATIONS / RECEIVE_BOOT_COMPLETED；无 WebView / LambdaMetafactory 残留；Manifest 新增 `.MarkDoneReceiver`；`assets/data/app-data.json` 与 `site/android/app-data.json` 字节一致。
- 数据校验：`latest.json` 的 `dataVersion=2026.12.28.1`、`appVersionCode=4100`、`sha256`/`size` 与 `app-data.json` 一致。
- `npm run check` 通过；三端推送 main；GitHub Actions CI 两项通过；GitHub Release v0.1.27 替换为 `NoMoney_0.4.1_android.apk` 并回读哈希一致；三镜像 `latest.json` 实测可达。
- 环境无 Android 模拟器/adb/真机，未做真机截图与交互验收；通知操作按钮、标签筛选、多选删除、大字号与紧凑组件需真机验证。

## [0.4.0] — 2026-12-28

Android 原生版 0.4.0：首次启动引导、52 城本地政策速查与结构化本地问答（数据版本 `2026.12.28.1`）；同步补齐 Android 端路线图。

### Added

- **首次启动引导**：新增 `OnboardingScreen`：先选身份（5 种）与城市（52 城下拉），说明隐私与联网边界；「开始我的第一课」直接保存并进入对应第一课，或「先自己逛逛首页」；已有进度/身份/城市的老用户自动标记 onboarded，不重复打扰；引导期间暂缓启动自动更新检查。
- **52 城本地政策速查**：`export-android-native-data.ts` 从 `public/rules/*.json` 增导出 `hourlyWage`、`retirementBase` / `retirementBaseYear` 与 `quickSources`（养老 / 医保 / 最低工资 / 计发基数四类依据的标题、URL、日期、置信度、发布机关，52 城全部 ≥3 类）；`AppData.CityCalc` 解析；`CityScreen` 每城显示政策速查卡：养老/医保缴费基数上下限与灵活就业费率、月/非全日制最低工资、养老金计发基数（年度）、规则年度/核验日期、依据来源官方/推算计数与可点击原文按钮，注明“测算参考，不是个人待遇核定”。
- **结构化本地问答**：`SearchScreen.localAnswer` 对命中首条直接输出「先看这条 / 先做什么（最多 4 步）/ 要带什么 / 去哪办 / 什么时候办 / 注意 / 依据（L1/L2 + 核验日期）」及其他相关条目；非条目命中给出摘要与入口；无命中明说没有；全程离线、不编造。
- **路线图文档**：新增 `docs/ANDROID-ROADMAP.md`：0.2.0–0.4.0 已完成清单、0.4.1/0.4.2/0.5.0 待办（通知栏标记已办、材料夹标签与压缩、搜索同义词、大字号、更多城市条款、更新订阅、来源失效巡检、多城对比、进度备注、可选同步、自动发布流水线）与每次发版的完成定义；`ROADMAP.md` 首页链接到该文档。
- **版本**：Android `versionName 0.4.0` / `versionCode 4000`，`Updates.APP_VERSION_CODE=4000`；数据版本 `2026.12.28.1`、`publishedAt 2026-12-28`；APK 1,247,860 bytes，SHA-256 `496003a734f05fce9e1fb3abe414bffdb516ec909f21285b2220b515935e5f79`。

### Verification

- ECJ 全量编译、d8 单 dex、`apksigner verify` v2+v3 通过；权限仍仅 INTERNET / ACCESS_NETWORK_STATE / POST_NOTIFICATIONS / RECEIVE_BOOT_COMPLETED；无 WebView / LambdaMetafactory 残留；`assets/data/app-data.json` 与 `site/android/app-data.json` 字节一致。
- 数据校验：`latest.json` 的 `dataVersion=2026.12.28.1`、`appVersionCode=4000`、`sha256`/`size` 与 `app-data.json` 一致；52/52 城 `quickSources` 至少 3 类、`quickSources` URL/置信度齐全；8 情景包条目 ID 有效。
- `npm run check` 通过；三端推送 main；GitHub Actions CI 两项通过；GitHub Release v0.1.27 替换为 `NoMoney_0.4.0_android.apk` 并回读哈希一致；三镜像 `latest.json` 实测可达且数据包 SHA-256 一致。
- 环境无 Android 模拟器/adb/真机，未做真机截图与交互验收；首次引导、城市政策卡、结构化问答的排版与触控需真机验证。

## [0.3.1] — 2026-12-27

Android 原生版 0.3.1：在 0.3.0 基础上做可用性优化与联网链路完善（数据版本 `2026.12.27.2`）。

### Changed / Fixed

- **工具页去密集**：AI 设置、数据更新日志改为可展开卡片；情景包默认展示 4 个，提供「展开全部 8 个 / 收起」；重建内容时保留当前滚动位置，不再跳回顶部。
- **App 新版本提示**：`latest.json` 新增 `appVersionCode` / `appVersionName` / `appDownloadUrl`；`Updates` 比对当前 `APP_VERSION_CODE=3001`，远端更高时工具页显示下载横幅、手动/启动检查提示、后台 JobService 发通知（点击直达工具页）；`UpdateJobService` 在数据更新与 App 更新同时存在时合并通知。
- **提醒体验**：新增 `Reminders.pick`，先选日期再选时间（24 小时制，默认 09:00），第一课与情景包共用；过期时间拦截；未授权通知时提醒不再从列表丢失。
- **朗读体验**：第一课「朗读本页」可点击变为「停止朗读」，切换身份时停止朗读并重置状态；首次 TTS 初始化后自动朗读缓存文本。
- **计算器与数据可信度**：`cityCalc` 导出 `pensionSource*` / `medicalSource*`（标题、URL、置信度），灵活就业计算器显示「养老基数依据 ↗ / 医保依据 ↗」按钮；数据版本升到 `2026.12.27.2`。
- **联网设置与回退**：工具页显示系统通知是否开启；新增「启动时用网络 IP 猜城市」开关（可关闭，城市页仍可手动识别）；使用本机下载数据包时提供「回退到 APK 内置数据」；`loadData` 确认旧于内置版本的本机更新包会被清理，不会盖住新 APK 数据。
- **搜索问答**：AI 回答清理 Markdown 标题/加粗符号；重新解释时不再重复堆叠旧的 AI 段落；本地搜索仍优先本地资料。
- **版本**：Android `versionName 0.3.1` / `versionCode 3001`；APK 1,235,572 bytes，SHA-256 `8590d8ec75eb603bf06fb01ebe102e835a48eb82add54bad9df8010471f47b55`。

### Verification

- ECJ 全量编译、d8 单 dex、`apksigner verify` v2+v3 通过；Manifest 组件/权限与 0.3.0 一致（仅 4 项权限）；无 WebView/loadUrl/LambdaMetafactory 残留；`assets/data/app-data.json` 与 `site/android/app-data.json` 字节一致。
- `npm run check` 通过；三端推送 `main`；GitHub Actions CI 两项通过；GitHub Release v0.1.27 替换为 `NoMoney_0.3.1_android.apk` 并回读哈希一致；三镜像 `latest.json` 实测 `dataVersion=2026.12.27.2`、`appVersionCode=3001`。
- 环境无 Android 模拟器/adb/真机，未做真机截图与交互验收。

## [0.3.0] — 2026-12-27

Android 原生版 0.3.0：从离线手册升级为“离线优先 + 联网更新 + 会提醒 + 能算账 + 能答疑”的办事助手（Web 数据基线仍为 v0.1.27，数据版本 `2026.12.27.1`）。

### Added

- **联网增量更新**：新增 `Net` / `Updates` / `UpdateJobService` / `Notify`；启动时（距上次 >6 小时且开启自动更新）与 JobScheduler 每 12 小时巡检；GitHub Pages→Gitee raw→GitHub raw 三镜像兜底；校验 SHA-256/版本/数据完整性后原子落盘 `filesDir/update/app-data.json`；失败回退内置或已下载数据；旧本机更新包不会盖住新 APK 内置数据；工具页可手动检查、开关自动巡检、看检查结果与更新日志；后台发现更新发系统通知。
- **在线数据发布**：`scripts/export-android-native-data.ts` 扩展为同时生成 `site/android/app-data.json` 与 `site/android/latest.json`（含 `dataVersion`、`publishedAt`、`dataUrl`、`size`、`sha256`、`notes`），Pages workflow 随 `site/**` 自动部署；`AppData` 支持 schema 2（情景包/更新日志/52 城计算参数）。
- **城市识别与拨号**：`CityLocator` 用 pconline 网络 IP 归属地（GBK）粗定位，不申请定位权限；首页自动给建议条由用户确认，城市页有识别按钮；首页新增当前城市条/数据版本/检查更新条；城市页热线可点「拨 12333/12345/12329」用 `ACTION_DIAL` 打开拨号盘。
- **搜索与问答**：新增 `SearchScreen`：本地全库索引（69 权益 + 5 套课程/阶段/FAQ + 8 情景包 + 52 城），中文长查询补 2 字切片，结果直跳对应教程/情景包/城市；本地带来源问答卡；可选 `AiClient`（OpenAI 兼容接口，配置与密钥只存本机、不进备份）联网展开解释，回答与本地来源同屏。
- **情景办事包**：导出 8 个情景包（入职前 30 分钟、离职不踩坑、被辞退/欠薪留证据、跨城换工作、失业空窗期、毕业生补贴、实习、灵活就业），新增 `ScenarioDetailScreen` 支持按顺序查看、全部加入清单、已办、设提醒、导出 PNG/PDF、跳教程。
- **4 个原生计算器**（`CalcScreen`）：职工到手工资估算、灵活就业社保月缴（52 城养老/医保基数上下限与费率来自 `public/rules/*.json`，可改基数并显示最低/最高档）、离职补偿 N/N+1/2N、公积金贷款等额本息月供。
- **提醒与系统入口**：`Reminders` + `ReminderReceiver` + `BootReceiver`：条目/情景包可设日期提醒（上午 9:00），`AlarmManager.setAndAllowWhileIdle` 本机闹钟 + 通知；重启恢复；工具页管理；未授权通知时不丢提醒。`NextWidgetProvider` 桌面小组件显示当前身份下一件待办；`shortcuts.xml` 长按图标「我的清单」「查城市入口」；`MainActivity` 支持通知/快捷方式 intent 跳转。
- **导出与备份**：`ExportHelper` 用原生 Bitmap 生成清单 PNG 长图、`PdfDocument` 生成多页 PDF，`LocalFileProvider` + `ACTION_SEND` 分享；`BackupHelper` 通过 SAF 导出/导入 JSON 恢复身份/城市/清单/已办/已懂/提醒/自动更新开关（不含照片与 AI 密钥，过滤过期提醒）。
- **本机材料夹**：`MaterialsStore` / `MaterialsScreen` / `LocalFileProvider`：拍照（系统相机 + 授权输出 URI，不声明 CAMERA 权限）或 SAF 选图，存 `files/materials` 私有目录，可预览/分享/删除，不上传不自动外发。
- **第一课增强**：系统 TTS「朗读本页」；任意要办条目可设提醒；「报错/纠错」预填条目 ID/城市/数据版本到 GitHub Issue；条目显示 L1 常识 / L2 可办标签；新增第五页签「工具」（更新、搜索入口、情景包、计算器、提醒、材料夹、备份、AI 设置、日志、反馈）。
- **权限与版本**：Manifest 新增 INTERNET / ACCESS_NETWORK_STATE / POST_NOTIFICATIONS / RECEIVE_BOOT_COMPLETED（无定位/相机/存储/电话权限）；注册 JobService、Receivers、AppWidget、LocalFileProvider、shortcuts meta-data；versionCode 3000 / versionName 0.3.0。
- **构建**：新增 `android/ecj-jdk-stub.jar`（ECJ 在 Android bootclasspath 下编译 lambda 的 LambdaMetafactory 编译期桩，d8 负责脱糖），`build_apk.sh` 仅在 ECJ 路径加入。

### Verification

- ECJ 全量编译通过，d8 生成单 dex；`dexdump` 确认全部 Manifest 组件类在包内、无 WebView/loadUrl/LambdaMetafactory 残留。
- `apksigner verify` v2 + v3 通过（同一把发布 keystore）；`versionCode 3000 / versionName 0.3.0`。
- `aapt2 dump permissions` 仅上述 4 项；`aapt2 dump xmltree` 组件/元数据齐全；`unzip -l` 含更新数据、贴图、widget 布局/xml、shortcuts，无 `assets/www`。
- 数据校验：`site/android/latest.json` 的 sha256/size 与 `app-data.json` 字节一致；8 情景包条目 ID 全部有效；52 城 cityCalc 参数完整合理。
- APK：`releases/0.1.27/NoMoney_0.3.0_android.apk`，1,227,380 bytes，SHA-256 `9b4c15042a6a7c529d785525bc759b63d6afd7242529d14070e82c35efc4d17d`。
- 环境无 Android 模拟器/adb/真机，未做真机截图验收；网络更新/IP 定位/AI/通知/相机/小组件需真机验证。

## [0.2.0] — 2026-12-27

Android 端从 WebView 壳重写为**原生 Android 应用**（纯 Java + 原生 View + Canvas），不再套壳；Web 数据基线仍为 v0.1.27。

### Changed

- **原生重写（替换 0.1.27.1 WebView 壳）**：包名 `com.nomoney.app`，版本 `0.2.0`（versionCode 2000），minSdk 26 / targetSdk 34；APK 内无 WebView、无 `assets/www`、**不申请任何权限（没有 INTERNET）**，1.2 MB。
- **底部四页签全原生**：首页（品牌 / 主标语 / 数字 / 上次身份继续 / 5 张身份卡）、第一课（身份切换、纸墨办事桌、常识闪卡、分步清单、FAQ）、我的清单（阶段进度、打勾即存、全部加入、分享清单）、城市入口（52 城下拉、四类官方入口、本地热线、全国入口与热线）。
- **原生 Canvas 纸墨办事桌**：`PaperDeskView` 自绘胡桃木桌、墨绿桌垫、印泥、5 件纸质物件（随身卡 / 合同纸 / 工资条 / 档案袋 / 手册）与黄铜印章；复用 Web 版 7 张高清 JPEG 贴图并复制进 `android/assets/textures/first-lesson/`；拖动纸张带弹簧回位、倾斜、抬起；拖印章到纸上或点印章盖当前物件，五段动画 + 墨晕 + 纸面「已懂」章印；纸面按实际像素尺寸生成，文字不再缩成小字；点空白桌面不拦截页面滚动。
- **状态本机持久化**：`SharedPreferences("nomoney_native")` 保存 `role_last`、`city_id`、`done_items`、`saved_items`、`understood_<guideKey>`；外链走系统浏览器、分享走系统分享面板，应用本身不联网、不登录、不收集信息。
- **数据导出脚本**：新增 `scripts/export-android-native-data.ts`，从 `src/data/rights/*`、`src/data/cityChannels.ts`、`WORKBENCH_LESSON_IDS` 导出 `android/assets/data/app-data.json`（5 个身份指南、5 套办事桌映射、69 条权益、52 城入口、全国入口与热线）。
- **构建与文档**：`android/build_apk.sh` 改为打包原生 `assets/`（不再依赖 `dist/`），aapt2 + ECJ + d8 + zipalign + apksigner 全链通过；`android/README.md`、根 README、`releases/0.1.27/README.md` 同步原生版说明与哈希。

### Removed

- 移除 WebView 壳源码、`assets/www` 打包路径、INTERNET 权限与旧 `NoMoney_0.1.27.1_android.apk` 资产（仓库与 Release 均替换为 `NoMoney_0.2.0_android.apk`）。

### Verification

- ECJ 编译全部 9 个 Java 源文件通过；`aapt2 dump badging`：`com.nomoney.app` / `versionCode 2000` / `versionName 0.2.0` / `minSdk 26` / `targetSdk 34`。
- `apksigner verify` v2 + v3 通过（同一把私有 keystore 证书 SHA-256 `58:66:B2:...:A6:11`）；`aapt2 dump permissions` 无任何权限；`unzip -l` 无 `assets/www`；`dexdump` 无 `WebView` / `loadUrl` 引用。
- 导出 JSON 完整性校验：5 个指南的阶段 / 条目 / 工作台五件映射 / 52 城全部对应；APK SHA-256 `c371858c01fd6121666740cb0a6137fe74e3fe165b15b81add21020b0476cf10`。
- 环境无 Android 模拟器 / adb / 真机，未做真机安装截图验收。

## [0.1.27] — 2026-12-27

第一课模块深挖：3D 办事桌 + 高清贴图 + 动态背景 + 真实物理交互，并补上「下一步」与「已懂」两层反馈。

### Added

- **第一课 3D 办事桌**：`/graduate` 与 `/path` 新增 Three.js 真实 3D 场景（懒加载）：胡桃木书桌、墨绿桌垫、五件可交互物件（随身卡 / 合同纸 / 工资条 / 档案袋 / 布面手册）+ 黄铜印章、印泥、钢笔、硬币、状态牌。点物件与点闪卡 / 侧栏图例双向联动。
- **高清贴图**：`public/textures/first-lesson/` 7 张可平铺材质贴图（纸纤维、纸凹凸、胡桃木、木凹凸、墨绿亚麻、拉丝黄铜、牛皮纸），由 `scripts/gen-first-lesson-textures.py` 固定种子生成；纸张上的标题、卡面、工资条、手册封面用高分 CanvasTexture 随角色和常识实时绘制；PWA 离线缓存 `.jpg` 贴图。
- **物理与交互**：拖动纸张有抬起、惯性倾斜与弹簧回位；拖动黄铜印章松手自动找最近纸张落纸盖章（也可点印章盖当前物件）；盖章五段动画（抬起→平移→下落→按压回弹→归位）+ 朱砂墨晕扩散 + 已懂章印弹入 + 桌面微震；鼠标视差 + 暖光浮尘；`prefers-reduced-motion` 停止常驻动画。
- **动态纸墨背景**：新增纯 Canvas 2D 固定背景层，暖金 / 朱砂 / 青黛墨晕缓慢漂移，纸纤维浮尘上升并会被指针轻轻推开；离屏标签页自动停 RAF。
- **「下一步」建议**：路线卡底部按阶段顺序自动给出第一件没打勾的事，点击直达对应阶段；全办完给出收尾提示。
- **「已懂」盖章**：常识详情侧栏与 3D 侧栏都能盖章；闪卡显示「已懂」角标；按身份存本机 `nomoney_lesson_understood_v1`，与清单「已办」分开，支持撤销和刷新保留。
- **Android 离线 APK（历史，已由 0.2.0 原生版替代）**：新增零第三方依赖的原生 WebView 壳（`android/`），离线内置整个网站与 3D 贴图；包名 `com.nomoney.app`，minSdk 26 / targetSdk 34，版本 0.1.27.1（versionCode 1028），2.6 MB；修复启动地址：必须加载根路径 `/`（写 `/index.html` 会被 Vue Router 判为不存在的路由，打开显示「页面不存在」），并可直接覆盖安装旧版；`shouldInterceptRequest` 映射 `https://no-money.local/` 到 APK 资产，History 路由回退 `index.html`，外链交给系统浏览器；构建脚本 `android/build_apk.sh`，签名 keystore 仅存本机私有区。
- **模块文档**：新增 `docs/FIRST-LESSON-MODULE.md`：第一课应该有什么、v0.1.26 有什么、缺口清单、v0.1.27 落地内容与后续 P1/P2（情景自检、一图看懂工资条、分享卡片图、角色衔接）。
- **性能与降级**：软件光栅化（SwiftShader / llvmpipe）自动切换按需出帧 + 交互帧半分辨率 + 停手后高清补帧；正常 GPU 走自适应 30fps 细动效；静态阴影只更新一次；离屏 / 隐藏暂停；无 WebGL2 时回退 2D 插画，侧栏盖章仍可用。

### Verification

- 新增 10 条单测（桌面物件映射 / 已懂持久化 / 无 WebGL 回退与盖章交互 / 下一步建议）；新增 E2E 覆盖 3D 就绪、图例与闪卡联动、盖章与刷新保留、实习生主题标签、无横向溢出、桌面端真实拖印章落纸。
- `npm run check` 全量通过（81 文件 / 960 条单测）；E2E 179 条通过（含 1 条手机项目按设计跳过的桌面拖拽用例）。

## [0.1.26] — 2026-12-27

图文并茂：给第一课配上纸墨风主题插画，读起来不再只有字。

### Added

- **主题插画组件**：新增 `TopicIllustration`（纯内联 SVG，无外部图片请求，离线可用），覆盖 16 类主题：五险一金、劳动合同、社保、医保、公积金、工资条、个税、档案、实习、安全防骗、补贴、待业、灵活就业、维权、找工作、休假/加班。
- **路线卡配图**：`/graduate` 与 `/path` 首屏右侧「6 步路线 / 路线」卡顶部按身份配主题插画（刚毕业 / 实习生 / 已就业 / 灵活就业 / 待业各不相同）。
- **常识详情配图**：闪卡下方当前常识的侧栏加入对应主题插画，与标题、标签一起帮眼睛快速定位主题。
- **阶段卡配图**：分步步骤左侧的阶段铭牌加小插图（离校前→档案、签合同→合同、入职头月→五险一金……），每阶段一眼可辨。
- **实测**：加入插画后毕业第一课桌面整页 3628 px、手机 6145 px，仍比 0.1.25 之前的文字墙版（5344 / 11798 px）少约 32% / 48%；桌面与手机无横向溢出。

### Verification

- 新增 3 条插画单测（16 种插画、文字匹配、回退）；`npm run check` 全量通过（950 条单测）；E2E 174 条全过，第一课闪卡/步骤/导出交互均保持通过。

## [0.1.25] — 2026-12-27

视觉减负：第一课不再把文字一股脑铺开——常识变闪卡，步骤一次只看一步。

### Changed

- **「该懂的」改闪卡**：`/graduate` 与 `/path` 的常识区改成 4×2 卡片（手机 2 列），每张只露编号、标签、标题和两行钩子；点一张，下方纸卡一次只展开这一张的完整人话、「记住」和「多知道一点」。
- **「要办的」改分步视图**：步骤条常驻（手机可横向滑），一次只显示当前阶段的 1–3 条教程卡片，并给「上一阶段 / 下一阶段」按钮；未选中的阶段不再同时堆在页面上。
- **全国通用入口收进折叠**：「全国通用入口与求助热线（6 个入口 · 6 条热线）」默认收起，52 城本地四类官方入口保持常显。
- **实测减负**：毕业第一课桌面整页 5344 → 3459 px（约 −35%），手机 11798 → 5921 px（约 −50%）；实习生页手机 8753 → 5511 px；桌面与手机均无横向溢出。

### Verification

- `npm run check` 全量通过（947 条单测）；E2E 174 条全过（含闪卡切换、步骤切换与下一阶段）；首页与向导视觉基线保持通过。

## [0.1.24] — 2026-12-27

更细、更连贯：第一课会记住你、能从清单直达对应教程，毕业第一课也补上常见追问。

### Added

- **毕业第一课补 6 条常见追问**：三方协议违约金、试用期被辞退、公司说“转正再交社保”、毕业档案能不能自己拿、第一份工作辞职注意什么、刚毕业租房怎么防押金坑；页内导航新增「常见追问」，与四个角色页一致。
- **身份第一课可分享清单**：`/graduate` 与 `/path` 的清单操作新增「分享清单」，按身份生成分享文案（不含身份证/工资/城市），复制或调起系统分享。
- **记住上次看的身份**：只在本机存角色 id（不存城市/工资/姓名）；下次打开首页，身份快捷区出现「上次看的是「已就业」· 继续 →」，一点回到对应第一课。
- **向导直达完整第一课**：三步向导生成清单后，按所选身份给出「还有更细的完整第一课」入口（实习生 / 刚毕业 / 已就业 / 灵活就业 / 待业各对应自己的页面）。

### Verification

- `npm run check` 全量通过（947 条单测）；E2E 174 条全过（新增角色记忆与向导跳转断言）；首页与向导视觉基线保持通过。

## [0.1.23] — 2026-12-27

按身份分流的第一课：一进来先选「你现在是谁」，再推对应的常识、清单、常见追问和本地官方入口。

### Added

- **首页身份选择**：首屏新增「先选你是谁」5 个快捷身份（实习生 / 刚毕业 / 已就业 / 灵活就业 / 待业找工作），四入口前新增 5 张角色卡；点身份直接进入对应第一课。
- **新页面 `/path`**：按身份渲染专属第一课——实习生（6 个常识 / 4 步 5 件可办）、已就业（8 个常识 / 6 步 15 件可办）、灵活就业（6 个常识 / 5 步 11 件可办）、待业找工作（6 个常识 / 4 步 9 件可办）；每页都有步骤路线、可打勾清单、导出/打印、5 条常见追问、52 城本地官方入口、全国入口、热线和顺手工具。
- **角色可随时切换**：`/graduate` 与 `/path` 顶部新增身份切换条；切换身份只改 URL 参数，不丢操作。
- **3 条新 L2 教程**：实习协议怎么签、实习受伤/欠薪/被辞退怎么维权、在职社保对账；`right-overtime-pay`（加班费）、`right-resignation`（辞职/被迫解除）、`right-public-employment`（公共就业服务）升级为 L2，目录 L2 从 38 条增至 44 条（总 69 条）。
- **怎么弄扩到 9 类 33 条 L2**：新增实习生协议/维权、在职社保对账、公共就业服务等大白话搜索词。
- **向导新增两种身份**：身份选择扩为 6 项（实习生、刚毕业/第一次工作、已就业/企业职工、灵活就业、待业/找工作、不确定）；选实习生会优先推实习协议与维权教程。
- **更详细**：每个角色都有 5 条常见追问（实习有没有工资/算不算工伤、公司按最低基数交社保、主动辞职能领失业金吗等），点开即看。

### Verification

- `npm run check` 全量通过（新增 `tests/roles.spec.ts` 12 条，单测 943 条）；E2E 172 条全过（新增 `e2e/roles.spec.ts` 5 条 × 桌面/移动）；首页首屏与向导身份步骤视觉基线更新。

## [0.1.22] — 2026-12-26

「毕业第一课」：给刚毕业、第一次上班的人一套讲人话的入门教程、可打勾清单和本地官方路口。

### Added

- **新页面 `/graduate`**：8 个该懂的常识（五险一金、劳动合同、社保、医保、公积金、工资条、个税、档案与防骗），每张卡先给一句人话 + 「记住」，补充收进「多知道一点」折叠；6 步路线覆盖离校前 → 签合同 → 入职头月 → 第一笔工资 → 安顿下来 → 换工作/维权，共 13 件可办教程；支持全部加入我的清单、标记已办、刷新保留、导出 txt、打印。
- **52 城本地官方路口**：页面内选城市即切换社保/医保/公积金/就业四类本地官网；另附 6 个全国通用入口与 6 条热线（12333 / 12393 / 12329 / 12366 / 12348 / 12351）。
- **6 条新 L2 教程**：毕业档案与去向登记、签劳动合同、第一次交社保、医保电子凭证与异地就医、第一份工资条、个税 App 专项附加扣除；`right-probation`（试用期）与 `right-new-grad`（毕业生补贴）升级为 L2，目录 L2 从 30 条增至 38 条。
- **首页引导**：首屏新增「刚毕业第一次工作？先看毕业第一课」直达链接，四入口前新增横幅；向导新增「毕业第一份工作 · 新人清单」模板（8 类模板）；命令面板可搜「毕业」到达。
- **怎么弄**：新增「入职」分类（9 类 / 29 条 L2 教程），页头增加「毕业第一课 · 新人 6 步」入口；补入职相关大白话搜索词。
- **顺手工具**：一键跳工资条算到手、税务对照/养老规划、维权准备单、全部教程；问 AI 自动带入城市与毕业生问题。

### Verification

- `npm run check` 全量通过（新增 6 条毕业单测）；E2E 164 条全部通过（新增 `e2e/graduate.spec.ts` 5 条 × 桌面/移动）；首页首屏视觉基线更新。

## [0.1.21] — 2026-12-26

全站换新：把 v0.1.20 的纸墨账簿视觉铺到其余所有页面，不留旧版页面。

### Changed

- **统一页头**：`/dashboard`、`/scenario`、`/employee`、`/rights`、`/guides`、`/policy`、`/admin`、`/audit` 全部换成编辑式页头（细字幕、宋体大标题 + 朱砂重点词、导语、右侧信息胶囊），不再使用旧的圆角介绍卡或裸标题。
- **统一分段页签**：方案对比、维权、政策与数据、收入方案等 Naive 页签全局换成纸签分段样式（保留原 DOM/交互与测试选择器）。
- **统一卡片与按钮**：全站 `n-card` / 折叠卡 / 权益条目卡统一 16px 大圆角、宋体标题、纸墨边线与内边距；主按钮统一墨色；输入框圆角统一。
- **政策数据页**：概览数字卡放大为宋体大数字；页头来源徽标在未加载统计时不再显示 0/0。
- **指南页**：分类导览改为紧凑数字卡（9 类一屏排开），搜索框收进纸质面板；保留全部 18 条教程、分类筛选与无结果提示。
- **仪表盘**：去掉旧的窄带说明，换成「这份活，到手能剩多少？」编辑式页头，保留办事入口与按工资条算到手入口。
- **养老规划**：正文字号与行高、精算数值、对比卡与口径块同步新纸墨风格。
- **404 页**：改为纸墨 404 页，保留「回到总览」「返回上一页」出口。
- **移动端**：全部页面 390px 无横向溢出；分段页签横向可滚动不挤破；首页与税务页视觉基线保持通过。

### Verification

- `npm run check` 全量通过（917 条单测）；E2E 154 条全部通过（桌面 + 移动）；实拍 10 页 390px 首屏无横向溢出。

## [0.1.20] — 2026-12-26

界面改版：按确认的「纸墨账簿 / 办事手册」设计稿重构首页与算一算·税务对照页。

### Changed

- **首页 `/start`**：新首屏「该拿的钱，该办的事，先问清楚」+ 真实办事清单样张（有保存清单时显示自己的前 4 条）；四个入口改为 01–04 编号大卡片；新增数据凭条（52 城 / 60 条权益 / 30 条可办清单）；向导、我的清单、提醒、导出、遇到麻烦路径等旧功能全部保留在下方。
- **算一算 · 税务对照 `/planning`**：新页头（大标题 + 月均收入胶囊「调整参数」+ 税务对照/养老规划分段页签）；两张主卡改为「年度到手对照」与「本城核定所得率」；新增按当前所得率计算的「一年能多到手多少？」差额曲线；原预扣预缴、注册步骤与不同收入税负对比收进下方次级区。
- 税务对照页「所得率试算」升级为设计稿样式：大号输入框 + 5/10/15/20 快捷档 + 5%–20% 参考条动态标记 + 三步查到所得率；`n-alert` 结论条保留手填/推算/官方口径区分。
- 移动端：规划页「调整参数」可打开参数抽屉（`app:open-params` 事件），选完城市仍自动收起；首页与税务页 390px 无横向溢出。
- 更新首页首屏视觉回归基线两份。

### Verification

- `npm run check` 全量通过；E2E 154 条全部通过（桌面 + 移动）；真实页面截图 1440×1024 / 390×844 无横向溢出。

## [0.1.19] — 2026-12-26

未核城市的兜底更可操作：告诉用户去哪查自己的所得率，并补郑州官方附征率依据。

### Added

- `/planning` 税务对照页的「所得率试算」区新增折叠引导「不知道自己的所得率？三步查到」：电子税务局「我的信息 / 纳税人信息」→「核定信息 / 税费种认定」→ 12366 或主管税务机关；并说明财税〔2000〕91号全国幅度 5%–20%，不是固定税率。
- 郑州 `sources.soleItr` 补郑州市税务局公告2018年第1号（个体工商户个人所得税附征率）官方链接与说明：附征率不是应税所得率，不能换算；来源巡检 231 → 232。

### Changed

- `e2e/features.spec.ts` 手填所得率用例补验三步引导内容。
- 政策数据页巡检说明同步为 232 个 URL；`docs/DATA-VERIFICATION-SOLE-ITR-2026-12.md` 郑州行补官方依据。

## [0.1.18] — 2026-12-26

数据口径修订：修正一条 12366 公开答复的归属表述。

### Fixed

- 济南 `sources.soleItr.note` 与 `docs/DATA-VERIFICATION-SOLE-ITR-2026-12.md`：该 12366 公开答复页面未标纳税人所属地，去掉「山东省税务局」归属，改为「12366 纳税服务平台公开答复（2019-08，页面未标所属地）」；所得率仍为待核占位，不改变任何数值。

## [0.1.17] — 2026-12-26

补全兜底：剩下 10 城把「为什么核不到」讲清楚，并让用户拿到口径后能自己算。

### Added

- **税务对照页新增「所得率试算」**：未核到统一所得率的城市（上海、杭州、武汉、长沙、济南、沈阳、太原、拉萨、成都、郑州等），可把 12366 或主管税务机关告知的所得率临时填进来试算，页面标「手填试算」并提示「以主管税务机关认定为准」；只在本机计算、不保存、不上传，切换城市自动清空。
- **剩余 10 城深查结论与依据**：逐城重写 `sources.soleItr.note`，补上上海（财税〔2000〕91号 5%–20% 幅度）、杭州/武汉/济南 12366 答复、长沙 2018 年第 6 号已废止、沈阳 2021 年答复、拉萨 2012 年计征率口径、成都 2018 年第 10 号附征率等依据；新增 7 个官方/答复 URL，来源巡检 224 → 231。
- `docs/DATA-VERIFICATION-SOLE-ITR-2026-12.md` 增加「剩余 10 城深查结论」对照表与界面兜底说明。
- `e2e/features.spec.ts` 新增「未核所得率城市可用手填所得率试算」用例。

### Changed

- 移动端在抽屉里选完城市后自动收起参数抽屉，直接看到重算结果（`MainLayout.vue`）。
- 政策数据页巡检说明的 URL 数同步为 231。

## [0.1.16] — 2026-12-26

数据补全：把外省城市的个体户核定所得率尽量核完，核不动的继续明说。

### Added

- **外省 21 城个体户经营所得核定所得率补核**：按「交通运输业」统一口径逐城写入所得率、文号与来源 URL——官方 16 城（北京 5%、天津 5%、福州 5%、贵阳 5%、海口 10%、长春 5%、昆明 5%、南昌 5%、南宁 5%、呼和浩特 8%、乌鲁木齐 10%、银川 3%、合肥 6%、西安 9%、石家庄 10%、哈尔滨 5%），按官方文件口径推算 5 城（南京 5%、苏州 5%、西宁 5%、兰州 5%、重庆 5%）。
- **逐城核验台账** `docs/DATA-VERIFICATION-SOLE-ITR-2026-12.md`：列出 21 城依据、剩余 10 城（上海、杭州、武汉、长沙、济南、沈阳、太原、拉萨、成都、郑州）未核原因与查询 12366 提示。
- 税务对照页允许 `derived` 推算口径参与个体户估算，但保留「推算值」标记与「以主管税务机关认定为准」提示。

### Changed

- 全国 52 城 9 项政策参数完整度：已核完 21 → 42 城，437/468 → 458/468 项；541 条来源中官方 405 → 421、推算 53 → 58、待核验 83 → 62（其中平台计价 income 52 项仍由用户自填）。
- 政策数据页待核分组文案与 E2E 断言同步为 42 城已核完 / 10 城待核；剩余 10 城不硬填、不拿别城数字照搬。
- `docs/REALITY-AND-SCOPE.md`、`docs/REFERENCE-2026-12.md` 同步覆盖口径。

## [0.1.15] — 2026-12-26

功能补全：让遇到事的人先知道「下一步找谁、带什么」。

### Added

- **首页「遇到麻烦怎么办」五条行动路径**（`RightsPathPanel.vue` + `troublePaths.ts`）：被欠薪 / 突然被辞退 / 工伤 / 没签合同没社保 / 加班不给钱。每条给先做 3 件事、官方渠道、时限和坑，支持「加入我的清单」「算欠薪/补偿/工伤待遇/加班费」「先理清情况」。
- **权益页「情况梳理」首屏**（`RightsCasePrep.vue`）：本地填城市、入职/事发日期、月工资、合同/社保/通知情况与一段经过，自动生成《劳动维权情况梳理单》（基本信息、经过、先做步骤、证据清单、官方渠道、时限与提醒），支持复制、下载 .txt、加入清单；不写入 localStorage、不上传。
- **官方渠道补齐**（`officialChannels.ts`）：全国工会职工争议调解服务平台（`https://web.zytjfw.12351.cn/`，2026-11-16 上线，12351 / 职工之家 App）、全国人社政务服务平台在线调解（12333）、当地劳动人事争议仲裁委、12348 法援、广东官方劳动维权计算器（`ggfw.hrss.gd.gov.cn`）。
- 新增 `docs/REFERENCE-2026-12.md`，记录参考的同类工具（广东官方计算器、我不加班、Worker Rights CN、全总调解平台等）与采纳边界。
- 新增 `tests/troublePaths.spec.ts`（3 条）校验五条路径完整性、官方域名与关键入口。

### Changed

- 权益页签改为四段主链路并默认落在「情况梳理」：情况梳理 → 补偿计算 → 维权指南 → 文书生成；`/rights?tab=compensation&scene=wage|dismiss|injury|overwork` 可直接预选补偿场景。
- 维权指南去骑手化：劳动关系证明、申诉、工会卡片改成面向企业职工与灵活就业的通用表述，并补上 12351 与全国工会调解平台入口。
- 官网底栏测试数更新为 917 单测 · 152 E2E（原 914）。

## [0.1.14] — 2026-12-26

品牌资产补齐：让朱砂印章与纸墨风格覆盖到安装包、托盘、PWA、官网与分享封面。

### Changed

- **应用图标**：`public/icons/128|256|512`、`src-tauri/icons/` 全尺寸 PNG（32/128/256/512/1024 与 128@2x）、`icon.ico` 与 `tray-icon.png` 全部换成朱砂「没」字印章；`icon.svg`、`tray-icon.svg` 同步重画。Windows 安装包、任务栏与系统托盘不再显示旧青色闪电。
- **分享封面**：重做 `public/og-image.svg` 与 `public/og-image.png`、`site/assets/brand/og-cover.png`（1200×630）：暖纸细点阵、朱砂印章与宋体标题「先把该办的事，办对。」；文案含「劳动者权益导航」「该做什么 / 能拿什么 / 去哪办」。
- **官网实拍与文案**：`site/assets/screenshots/` 六张截图全部换成 0.1.13 新视觉实拍（首页浅色 / 深色、算一算、权益、税务规划、手机首页），更新图注、alt、设计故事文案与 `site/assets/brand/icon-256.png`；品牌图标投影改朱砂色。
- 视觉回归基线、单测与对比度门禁不变；`og-image.svg` 仍通过 doctor 的定位门禁。

## [0.1.13] — 2026-12-26

品牌视觉系统升级：从通用青色 SaaS 风换成自己的「工本 · 劳动者办事手册」。

### Changed

- **设计 token 重写**（`variables.css`）：浅色改为暖纸底（`#f3eddf` 页面 / `#fbf7ec` 卡片）加细点阵、墨绿主色（`#1e5b4a`）、朱砂印章强调（`#b23f2a`）；深色为墨夜绿（`#131b18` / `#19231f`）。圆角收小到 4/8/12/16px；标题使用宋体栈（Source Han Serif / Songti SC），数字改用 Georgia 衬线等宽数字，图表回退配色同步松绿 / 赭金 / 青黛。
- **品牌与顶栏**（`MainLayout.vue`）：闪电图标换成朱砂「没」字印章；品牌名改宋体，旁边加「劳动者办事手册」小字（<1180px 隐藏）；顶栏顶部一条朱砂细线，导航选中项改朱砂下划线，搜索框、城市徽章改纸面细描边，规则提示条改为朱砂「规则」戳 + 底部分隔线；移动端导航选中同样是朱砂下划线。
- **首页首屏**（`RightsStartView.vue`）：宋体大标题 `clamp(31px, 2.85vw, 39px)` 一行读完；步骤改为目录式 01 / 02 / 03 斜体大数字 + 细虚线分隔；主按钮改墨绿方块 + 朱砂偏移阴影；入口卡改为手册索引卡（选中卡朱砂图标 + 朱砂浅影）；首屏加「办」字水印，不抢正文；章节标题改宋体 + 朱砂竖线。
- **全局**（`global.css` / `NaiveShell.vue` / `index.html`）：所有标题改宋体、卡片加纸面细边与 3px 纸影、Naive UI 圆角 8/4px、页签下划线改朱砂；首帧壳换成纸墨底 + 朱砂「没」字印章，并把过时的「34 城 / 10 城」更新为「52 城 / 52 城本地入口」；`theme-color` 改 `#1e5b4a`，favicon 改朱砂印章；官网 `site/index.html` 强调色同步为墨绿体系。
- 对比度门禁 `tests/a11yContrast.spec.ts` 35 条全部通过（浅色 tertiary 最低 4.89:1、深色最低 6.06:1）。

### Tests

- 更新视觉回归基线（首页首屏与向导第二步，桌面 + 移动）；全量 `check` 与 E2E 结果见发布记录。

## [0.1.12] — 2026-12-26

数据溯源页视觉重排版：不是再塞一个组件，而是把默认视图彻底减负。

### Changed

- **阅读宽度与字号**：政策页整体收窄到 1120px 并居中；顶部「政策百科」大卡换成一行引导；说明文字 14–14.5px，关键数字 38px，标题 19px。顶部多余的项目符号说明卡、四宫格灰底统计块移除。
- **合并为一张双栏「城市数据可信度」卡**：左栏依次是「21 / 52 城政策参数已全部核完」大标题、一句说明、52 格完整度矩阵与图例、四个无底色大数字（政策参数已核 / 官方原文 / 官方口径推算 / 待核验）、广东全核完与本地官方入口两枚状态徽章、折叠的 52 城明细；右栏是「75% 来源可回溯官方原文」大标题、已读取 52/52 城、环形图与三行来源列表（官方原文 / 按口径推算 / 待核验），以及一行「待核 83 项 = 平台计价 52 + 个体户核定所得率 31」。
- **巡检卡片压成一条**：保留最近巡检时间、同步状态、正常/变化/不可达数量与「手动巡检 / 变化记录」两个链接；说明压成两行，更新日志仍折叠在底部。
- 去掉来源环图自动附带的保存图片小图标；52 城明细与城市按钮字号提到 14px、间距加大；「当前城市参数逐条溯源」说明缩成一句，标题点名当前城市（如「广州每项参数的出处与置信度」）。
- 桌面 1440 宽数据溯源页默认高度约 **2315px → 1945px**；手机 390 宽约 **3821px → 2912px**，无横向溢出；双栏在 900px 以下自动堆叠为单栏。

### Tests

- `e2e/rights-navigation.spec.ts` 适配新标题「城市数据可信度」、`看 52 城明细`、`.src-footnote` 与「共 N 项参数」断言；用例总数仍为 152 条。
- `typecheck`、`typecheck:test`、`build` 通过；全量 `check` 与 E2E 结果见发布记录。

## [0.1.11] — 2026-12-26

数据溯源页降噪与可视化优化版。

### Changed

- **城市完整度账本**：新增 52 格完整度矩阵（21 格绿色已核完 / 31 格黄色待核，当前城市描边）与图例，不展开明细也能一眼看清全国与广东的完整度；原平铺的 52 个状态胶囊拆成「已核完 · 21 城」「待核 · 31 城」两组，城市名不再重复写「待 1 项」，字号从 11.5px 提到 13px、内边距加大，并补充说明这 31 城缺的都是同一种参数「个体户核定所得率」（各地口径不同，未硬填）。
- **数据更新与巡检**：更新日志默认折叠为「查看更新日志 · 最新 vX」，卡片高度从约 829px 压到约 300px；巡检说明缩成一句并保留手动触发、issue 与 AI 助手口径。
- **52 城数据新鲜度总览**：删去与账本重复的 52 行城市明细列表（切城市统一在上方账本点选），保留来源构成环图、汇总与口径说明；新增一行拆解「83 项待核验 = 平台计价 income 52 项 + 个体户核定所得率 31 项」，讲清为什么与上方 9 项政策参数账本的 31 项不同。每城的来源登记日期保留在城市按钮的悬停提示里。
- 页面全高从约 2833px 降到约 2315px（桌面 1440 宽），手机 390 宽无横向溢出，矩阵自动换行。

### Tests

- `e2e/rights-navigation.spec.ts` 的数据溯源用例增加矩阵 52 点 / 待核 31 点、两组明细 21 与 31 城、当前城市广州的断言（不新增用例数，仍是 152 条）。
- `typecheck`、`typecheck:test`、`build` 通过；全量 `check` 与 E2E 结果见发布记录。

## [0.1.10] — 2026-12-26

全国 52 城本地官方入口全覆盖版。

### Added

- 新增 **23 城**四类本地官方入口：天津、南京、苏州、长沙、石家庄、太原、呼和浩特、沈阳、长春、哈尔滨、合肥、福州、南昌、济南、南宁、海口、贵阳、昆明、拉萨、兰州、西宁、银川、乌鲁木齐；`CITY_CHANNELS` 从 29 城扩到 **52 城**，收录城市全部有市级人社 / 医保 / 公积金 / 就业入口（各城 `lastVerified: 2026-12-26`）。
- 跨省统管或专栏型入口如实标注：海口公积金指向海南省住房公积金管理局、拉萨公积金指向西藏住房公积金网上服务大厅、哈尔滨人社/医保指向市政府门户机构专栏、乌鲁木齐指向市政府门户机构专栏、西宁医保指向青海省医保局西宁专栏。
- 城市完整度账本新增「本地官方入口 52 / 52 城」说明；52 城明细的每个城市标签改为可点击按钮，点一下直接切换到该城，当前城市带「（当前）」与描边标记。

### Changed

- `/start` 向导自动显示「52 城本地入口已核验」；`tests/cityChannels.spec.ts` 改为全注册表 52 城校验，并补充非 gov.cn 官方域名白名单（天津/西宁/呼和浩特/哈尔滨公积金等）。
- `e2e/rights-navigation.spec.ts` 的原「南宁回退省级」用例改为「乌鲁木齐显示四类本地入口」，因为收录城市已全部深核；省级回退仍由 `tests/cityChannels.spec.ts` 的省份级用例覆盖。
- `README.md` / `README.zh-CN.md` / `docs/REALITY-AND-SCOPE.md` / `docs/POSITIONING.md` / 官网首屏同步 52 城本地入口口径。

### Tests

- `typecheck`、`typecheck:test`、`cityChannels`（10 条）、`completeness`（4 条）通过；全量 `check` / E2E 结果见发布记录。

## [0.1.9] — 2026-12-25

巡检落地版：修掉「344 含办事首页在 CI 环境误报 + main 受保护分支推不进去」两个真实问题。

### Fixed

- 巡检范围从 344 个（含 29 城四类入口 / 省级政务与人社首页）收窄为 **204 个政策原文 URL**（规则来源 196 + 政策库 8）：办事首页有轮播图、访问量等动态内容，GitHub runner 上每次都报 6 处假变化；排除后只盯真正承载政策数值的原文页。
- `source-watch.yml` 不再尝试直推受保护的 `main`：巡检基线与最新状态写到独立 `data-status` 分支（首次自动初始化基线），每日 09:00 自动更新；`workflow_dispatch` 增加 `update_baseline` 选项，人工复核后可在 Actions 里刷新基线。
- 应用联网读取改为：`source-watch-status.json` 取 `data-status` 分支、`update-log.json` 取 `main`；离线 / localhost / 超时 3.5 秒回退内置快照，并显示来源标签。
- 基线合并改为只保留当前巡检目标（之前会把已移除的办事首页永久留在基线里），不可达条目保留旧 hash 不丢。

### Tests

- 巡检单测更新为 204 条基线（rule 196 / policy 8）；`typecheck`、`build`、`doctor`、`rights-navigation` E2E、`check` 沿用 0.1.7 结果并复跑本版门禁。

## [0.1.8] — 2026-12-25

让「最近巡检状态」不再冻结在安装包里。

### Added

- `/policy?tab=sources` 的「数据更新与巡检」卡在联网时优先读取仓库 `main` 分支上的最新 `source-watch-status.json` 与 `update-log.json`（超时 3.5 秒；离线、localhost 本地预览或读取失败时回退安装包内置快照），并标注「已同步仓库最新 / 内置快照 · 联网自动更新」。每日巡检 workflow 把最新状态提交回仓库，已安装的桌面端不用等下一版也能看到最近巡检时间、可达数量与变化。
- `public/data/update-log.json` 增加「桌面端联网读取最新巡检状态」说明。

### Tests

- 单测 74 文件 / 914 条、E2E 152 条沿用 0.1.7 全量结果；本版仅改 `/policy` 读取来源与文案，复跑 `typecheck`、`build`、`doctor` 与 `rights-navigation` E2E。

## [0.1.7] — 2026-12-25

把广东 21 市做透 + 数据更新机制版：先把数据补齐、把「实时」说老实，再谈界面。

### Added

- **广东 21 市补齐**：新增珠海、汕头、佛山、韶关、河源、梅州、惠州、汕尾、江门、阳江、湛江、茂名、肇庆、清远、中山、潮州、揭阳、云浮 18 市 `public/rules/*.json`，城市注册表 34 → 52 城；每城 10 个来源键齐全，医保基数 / 费率按 2026 年度各市通知填写（珠海 / 汕头 / 佛山 / 河源 / 惠州 / 潮州含多档医保 `medicalTiers`）。
- **广东 21 市 9 项政策参数全部核完**：养老基数统一 5521–27603（粤人社发〔2026〕24号）、计发基数 9493 / 2025（粤人社发〔2025〕32号）、最低工资按 2026 三类标准（粤府函〔2026〕188号）；个体户核定所得率逐城补官方来源（广州 6%、深圳 5%、东莞 5%、珠海 8%、汕头 5%、佛山 6%、韶关 10%、河源 7%、梅州 5%、惠州 10%、汕尾 6%、江门 10.5%、阳江 10%、湛江 10%、茂名 10%、肇庆 10%、清远 10%、中山 6%、潮州 7%、揭阳 7%、云浮 7%），广州 / 深圳 / 东莞旧的 10% unverified 占位清零。平台计价仍由用户自填，不计入政策参数分母。
- **市级四类入口 10 → 29 城**：广东 21 市人社 / 医保 / 公积金 / 就业入口全覆盖（新增东莞与 18 市），热线按各市区号；`CITY_CHANNELS` 与 `/policy` 办事入口随之生效。
- **官方来源巡检**：新增 `scripts/watch-sources.ts`（`npm run watch:sources`）：汇总规则库、政策库、省市渠道去重后 344 个官方 URL，抓取后去脚本 / 样式 / 标签归一化算 sha256，与 `public/data/source-watch.json` 基线比对；首次基线 294 个可达、50 个暂不可达（政府站拦机房 IP 不判失败），结果写 `public/data/source-watch-status.json`；`--update` 人工复核后刷新基线。
- **每日巡检工作流**：`.github/workflows/source-watch.yml` 每日 09:00（北京）跑巡检，状态文件回写仓库，发现页面正文变化时自动开 / 更新 `[数据源变化] 官方来源页面内容变化` issue，列出变化来源与复核步骤。
- **城市完整度账本**：新增 `src/utils/completeness.ts`，按 9 项政策参数统计 52 城，`/policy` 数据溯源新增账本卡（广东 21/21 城已核完、全国 21/52 城，437/468 项已核，31 项待核全部是非广东城市的个体户核定所得率），明细折叠；新增「数据更新与巡检」卡，展示最近巡检时间、可达 / 变化 / 暂不可达数量、更新日志与 AI 知识库口径。
- **数据更新日志**：`public/data/update-log.json` 记录 0.1.7 广东 21 市接入。
- **AI 助手诚实定位**：`ChatAssistant` 与系统提示词标注「知识截止：本地知识库（最近更新 2026-12-25），不联网查询最新政策」。

### Changed

- 政策库最低工资条（id 3）改为 2026 三类完整标准并换用 `hrss.gd.gov.cn` 原文，移除「东莞 18.9 待核实」过时 caveat。
- `/policy`、`/admin`、`/audit`、顶栏、命令面板、文书生成与文档的「34 城」口径统一为 52 城；知识库重导出 607 条（source 541 / policy 17 / guide 26 / reality 23）。
- `city-index.json` 重建为 52 城；`cityRuleLoadNotice` 的回退文案改为按注册表长度动态生成，不再手写城市数。
- `scripts/doctor.ts` 城市数量改为读取 `CITY_REGISTRY.length`；`tests/cities/cityRules/api/dedupe/kernel` 等统计断言更新为 541 条来源（official 405 / derived 53 / unverified 83）、核心 291/364。
- 官网首屏与 meta 改为「52 座城市 · 广东 21 市全核完」「每日来源巡检」。

### Tests

- 新增 `tests/completeness.spec.ts`（4 条）与 `tests/sourceWatch.spec.ts`（4 条）。
- 单测 74 文件 / 914 条全过（覆盖率 90.69 / 80.51 / 96.4 / 95）；E2E 152 条（桌面 + 手机）全过；`check`、`build`、`doctor`、`verify`、`freshness:check`、`kb:check` 全过。

### Docs

- `ROADMAP.md` 基线改为 0.1.7；`docs/VERSIONING.md` 历史补 0.1.7；`README.md` / `README.zh-CN.md` 数据说明补广东 21 市、每日巡检与「不是秒级实时」。

## [0.1.6] — 2026-12-25

全站去密集 + 可视化收尾版：把 0.1.5 没顾上的「能拿什么 / 怎么弄 / 政策与数据 / 算一算子页 / 工资条」一次改完，并补一项新功能「反推税前」。

### Added

- `/employee` 新增「反推税前」：在月度工资条结果下方填「想拿到的月到手」，按当前五险一金与专项附加扣除、同一年度汇算口径二分倒推最低税前月薪（`reverseEmployeeGross`，向上取到分）；`tests/employeePay.spec.ts` 增 3 条单测覆盖回代一致、非法输入与起征点以下零税。

### Changed

- `/guides`（怎么弄）：18 张长卡压成「标题 + 一句话 + 标签」紧凑卡（`RightsItemCard` 新增 `dense` 模式，`第一步 / 时限 / 去哪办` 收进「看步骤、时限、材料」折叠，点开仍是完整步骤与官方入口）；分类从药丸改成带数字与占比细条的 9 格小卡（点一下即筛选）；整页 3223 → 1692px，首屏从 3 张卡变成 8 张。
- `/rights`（能拿什么）：补偿结果新增「可直接主张 vs 条件项」占比条与按项目排序的横向条形图（条件项橙色、可直接主张青色），示例与已确认结果同步更新；按月给付仍单列、不混入一次性条形。
- `/policy`（政策与数据）：「政策原文」改为两列网格 + 顶部状态概览（17 份文件：已施行 15 / 试点扩围 1 / 待核实 1）；「数据溯源」新增 34 城参数来源构成环图（官方 225 / 推算 50 / 待核验 68，官方占 66%）与一句结论；顶部说明压成两行。
- `/planning`（算一算 → 税务优化）：「劳务报酬（当前）」与「个体工商户」两张表改成 3 个大数字摘要（全年税后、年度个税、应纳税所得额 / 年营业额、年度税费、经营所得个税），逐项减除收进「看计算过程」折叠；「预扣 vs 汇算」新增双柱对比图（平台全年预扣 ¥17,004 vs 年度汇算应缴 ¥751），逐项数字折叠。
- `/employee`（工资条到手）：月到手结果新增年度瀑布图（年税前 → 个人五险一金 → 年度个税 → 年税后）与「到手占税前 88.1%」，新毕业生第一年同样给瀑布图。
- `/scenario`（方案对比）：「方案净收入对比」柱状图从默认折叠的 FoldCard 提到页面顶部直接可见（最优方案主色、其余灰色 + 数值标签）；方案卡加一条与最高净收入成比例的迷你条。

### Tests

- 单测 72 文件 / 906 条全过（345s）；coverage 90.69 / 80.51 / 96.4 / 95。
- E2E 152 条（桌面 + 手机）全过；`check`、`build`、`doctor` 全过；首屏与向导视觉基线未动。

### Docs

- `ROADMAP.md` 基线改为 0.1.6；`docs/VERSIONING.md` 历史补 0.1.6；`docs/REALITY-AND-SCOPE.md` §6.8 补全站可视化一条。

## [0.1.5] — 2026-12-25

界面减法与可视化版：不改业务口径、数字与信息架构，只改「第一眼」——把首页和算一算从一屏小字改成能扫、能看出来。

### Changed

- `/start` 首屏重排：左边一句话 + 主按钮，右边一张「选城市 → 选身份 → 拿清单」三步流程图（`start-flow`），原来那段「这个平台把…一条条摊开」的说明文删掉、主文案压成一行、留白收紧（hero 360 → 310px）。
- 四个办事入口从「01 / 02 编号条」换成「图标 + 标题 + 一行短说明」的卡片：`ListChecksIcon`（我该做什么）、`WalletIcon`（我能拿什么）、`ShieldCheckIcon`（社保医保）、`AlertTriangleIcon`（遇到麻烦）；`RIGHTS_ENTRIES` 增加 `short` 字段（`desc` 仍用于 `title` 与读屏），选中入口整块描边 + 图标底色变实。
- `/start` 三步向导：进度条从三个小药丸改成三段式步骤条（当前段实心编号 + 描边、走过的段变绿）；「常见情况一键清单」压成更紧凑的四列卡；城市下拉 44px、按钮 40px 起。
- `/dashboard` 首屏删繁：「先办事，再算钱」大卡 + 口径块 + 分隔条（约 300px）收成一条两行小字的窄带（`dash-strip`），「当前只支持灵活就业 / 平台按单计价」原文保留。
- 「权益保障评估」改为 **SVG 评分环**（半径 52 按分数取弧长，中心 `50/100` + 等级），旁边是「保障缺口 N 项」；不再是 6px 横条。
- 「收支结构」饼图从默认收起的 FoldCard 搬出来，与评分环并排；环图取消外置引线标签（图例竖排 + tooltip），半栏宽不再糊成一团。
- 收入波动卡：4 行说明压成 2 行，新增「收入区间尺」（P10–P90 落在模拟区间整段轨道上，竖线是 P50），下面仍是 P10/P50/P90 与「不够覆盖成本月份占比」四格。
- 视觉基线 `start-first-screen` / `wizard-step-2`（桌面 + 手机）按新布局重录；`e2e/helpers.ts` 的 `dismissOnboarding` 先等首帧壳 `#boot` 摘掉再读页面，修掉 `/policy` 两条数据溯源用例并行时偶发读到「正在加载…」的问题。

### Tests

- 单测 72 文件 / 903 条全过（5m44s）；coverage 90.6 / 80.19 / 96.36 / 94.96（与 0.1.4 持平）。
- E2E 11 文件 / 152 条（桌面 + 手机）全过；`typecheck`、`typecheck:test`、`lint:cycles`、`verify`、`verify:reality`、`kb:check`、`freshness:check`、`build`、`doctor` 全过。
- 截图核对：1440×900 与 390×844 下 /start、/dashboard 无横向溢出，首屏可见主按钮与图表。

### Docs

- `ROADMAP.md` 基线改为 0.1.5；`docs/VERSIONING.md` 历史补 0.1.5；`docs/REALITY-AND-SCOPE.md` §6.8 补「首屏用图说话」一条。

## [0.1.4] — 2026-12-25

大白话文案与依赖升级版，不改业务口径、不改数字。把 §6.7 人话词典落到正文，补上文案门禁与真实用户测试物料；同时合入 0.1.3 之后积压的 4 个 dependabot 依赖 PR。

### Changed

- 人话词典（`docs/REALITY-AND-SCOPE.md` §6.7）里的术语第一次出现时补一句人话解释，官方说法留在括号里方便对照：
  - 失业金：`非因本人意愿中断就业` → 「不是自己主动辞职（官方叫「非因本人意愿中断就业」，比如被辞退、合同到期不续签、单位倒闭）」（`right-unemployment-claim`、`unemployment-insurance`）
  - `缴费基数` / `社平工资` → 「按哪个工资档交钱」/「当地公布的职工平均工资」（`how-to-pay`、`RELIEF_GUIDE`）
  - `封顶线` → 「最高报销额」、`统筹区` → 「按城市/地区分开的社保池子」、`视同缴费年限` → 「以前没实际交钱、但国家认的那段工龄」
  - `劳动能力鉴定` → 「看你的伤情能定几级伤残」、`经济补偿 N` → 「每干满 1 年补 1 个月工资」、`连续缴费` → 「中间不断缴」、`不完全符合确立劳动关系情形` → 「不属于标准劳动关系」
- 长句拆短：`rookie-penalty` 的「算法取中」加注、`medical-choose` 的 2024 标准说明、`rookie-contract` 加注合同性质说明。
- 依赖升级（dependabot）：`vue 3.5.44 → 3.5.48`、`cookie 0.18.2 → 0.18.4`、`tauri 2.12.7 → 2.13.1`、`tauri-build 2.7.6 → 2.8.1`；开发依赖 7 项：`@modelcontextprotocol/server 2.6.0`、`@playwright/test 1.66.1`、`@tauri-apps/cli 2.13.1`、`@types/node 26.6.12`、`dependency-cruiser 18.9.1`、`tsx 4.23.16`、`vue-tsc 3.4.4`。

### Added

- `tests/plainLanguage.spec.ts`（3 条）：承诺型禁用词（一键办理 / 内部渠道 / 必领 / 躺赚 / 最后机会 / 不转就亏）不得出现在 `src`；引用型词语（包过 / 月入过万）只能出现在警示或引用语境；人话词典术语出现时至少有一处同句带解释。
- `docs/USER-TEST-2026-12.md`：10 人真实用户测试方案（参与者配额、招募话术、5 个任务卡、记录表、合格线、归档流程）。**需要真人执行，尚未执行**；结果另存 `docs/USER-TEST-RESULTS-2026-12.md`。

### Tests

- 单测 72 文件 / 903 条全过（5m41s）；`typecheck`、`typecheck:test`、`lint:cycles`、`verify`、`verify:reality`、`kb:check`、`freshness:check`、`build`、`doctor` 全过。
- `kb:check` 409 条与数据源一致（已按新文案执行 `npm run kb:export`，`public/knowledge/kb.json` 同步）。

### Docs

- `ROADMAP.md` 基线改为 0.1.4；`docs/VERSIONING.md` 历史切换补 0.1.4；`docs/ENGINEERING.md` 基线数据更新。

## [0.1.3] — 2026-12-25

发布链路与门禁修复版，不改业务口径与信息架构。解决三件事：仓库转入 badhope 后官网与下载链接全部 404、`npm audit` 门禁因新公告变红、dependabot 自动合并工作流从 12-06 起 `startup_failure`。

### Fixed

- 对外链接全部改回当前仓库：`README.md`、`README.zh-CN.md`、`site/index.html`、`site/sitemap.xml`、`site/robots.txt`、`SECURITY.md`、`.github/workflows/pages.yml` 共 26 处 `Morningstar202604` 旧账号引用换成 `badhope`；`SECURITY.md` 删掉两条已 404 的旧账号漏洞上报入口。
- GitHub Pages 恢复：`pages.yml` 的 `if` 条件改为 `badhope/no-money`，仓库开启 Pages（Source: GitHub Actions），官网 `https://badhope.github.io/no-money/` 重新可访问；仓库 homepage 同步为同一地址。
- `npm audit --audit-level=high` 回绿：`overrides` 升级 `minimatch 11.0.1 → 11.0.23`、`glob 14.0.3 → 14.0.9`，新增 `ws 8.23.4`、`terser 5.51.4` 覆盖；**0 vulnerabilities**。
- `dependabot-auto-merge` 的 `startup_failure` 根因是 GitHub 自 2026-12-02 起对公开仓默认禁止 `pull_request_target` 触发。已加一条仓库级 Actions 事件策略，仅放行 `.github/workflows/dependabot-auto-merge.yml` 的 `pull_request_target`（`workflow_path` 限定，不影响其他工作流与事件）；工作流文件本身未改。

### Added

- `npm run links:check`（`scripts/check-links.ts`）：抓取 README / SECURITY / 官网单页里的 16 个对外 URL 逐个请求，4xx/5xx/超时即失败；已接入 CI 的 `Typecheck, test, build` job。
- `doctor` 新增「外链归属」检查：README / 官网 / SECURITY / Pages workflow 里的 `github.com/*/no-money` 与 `*.github.io/no-money` 必须指向 `badhope/no-money`；离线可查，防止旧账号回归。

### Tests

- 单测 71 文件 / 900 条全过（6m31s）；`typecheck`、`typecheck:test`、`lint:cycles`、`verify`、`verify:reality`、`kb:check`、`freshness:check`、`build`、`doctor` 全过。
- `links:check`：16 个外链全部 2xx/3xx。
- `npm audit --audit-level=high`：0 vulnerabilities。

### Docs

- `docs/SECURITY-EXCEPTIONS.md` 增加 2026-12-25 状态行（0 高危 / 0 中危 / 0 低危）。
- `docs/ENGINEERING.md`、`AGENTS.md` 补 `links:check` 与 Actions 事件策略说明。

### Release

- tag `v0.1.3` 与 GitHub Release 同日发布，附 Windows 安装包：`NoMoney_0.1.3_x64-setup.exe`（NSIS，3.08 MB）、`NoMoney_0.1.3_x64_zh-CN.msi`（MSI 简体中文，4.07 MB），由 `Desktop installers` workflow 在 tag 上构建（run `51699426478`）。GitCode / Gitee 镜像见 `releases/0.1.3/`，README 下载区同步指向 v0.1.3。

## [0.1.2] — 2026-11-22

视觉层级小版本，不改信息架构与业务口径。解决 0.1.1「颜色能看清了，但页面还是平」的问题：字号差太小、主操作不突出、首屏被提示条占满。

### Changed

- 字号体系整体上调并拉开层级：辅助 12 / 正文 14 / 次级正文 15 / 分区标题 22 / 页面主张 30–36 / KPI 主数字 32；卡片标题统一 20px。
- 页头 60 → 68px，Logo 36 → 40px，导航 12 → 14px，搜索框 32 → 36px；侧栏 296 → 288px，圆角 6/10/14/20 → 8/12/16/24。
- `/start` hero 放大到 36px 标题，加淡青径向光、主 CTA「3 步生成我的清单」与次 CTA；四个入口改成 54px 分段选择，选中态用渐变底和底部阴影。
- `/dashboard`「先办事，再算钱」升级为页面级 hero；KPI 第一张「月净收入」单独用淡青底和 32px 数字，其余三张降为支撑。
- `/rights`、`/planning` 增加页面主视觉；`/rights` 结果总额 20 → 30px，桌面结果栏 sticky；`/planning` 税务表行高 34 → 38px、表内文字 12 → 14px。
- 新增全局 `.page-intro` 主视觉与 `--hero-bg` / `--hero-border` / `--hero-shadow` 明暗主题 token。

### Fixed

- 顶部规则时效提示从整条横幅收成一行 `<details>`：桌面约 61 → 45px，手机一行；展开才显示完整来源与时效说明，保留 `role="status"`。
- `/dashboard` 两条黄色警告合并为一条「测算前提」折叠摘要，关键词「假设测算」「高强度方案 12h/天」保持外露；KPI 从约 645px 上移到 485px，月净收入进入首屏。
- `/rights` 两个前提折叠卡并排收进一张计算器卡，高度约 150 → 78px；侵权场景在首屏完整露出。
- 主色按钮继续使用 `--color-text-on-primary` 深色字，渐变只走 primary-500/600；未为了“好看”回退到低对比白字。

### Tests

- `tests/layoutOverlay.spec.ts` 的全局提示定位与 `role="status"` 契约同步到新的 `.rule-notice` 结构。
- 单测 71 文件 / 900 条全过（6m24s），覆盖率保持 90.6% / 80.19% / 96.36% / 94.96%。
- E2E 11 文件 / 152 条全过（首轮 144 条通过、8 条因新 CTA 文案导致选择器歧义；收紧为精确名称后 `rights-navigation` 32/32 通过）；4 张视觉基线按新布局重录。
- Lighthouse 12 移动端 `accessibility`：`/start`、`/dashboard`、`/employee`、`/guides`、`/scenario`、`/planning`、`/rights`、`/policy`、`/admin`、`/audit` **10/10 路由 1.00**；`aria-allowed-role` 曾因把 `role="status"` 挂在 `<details>` 上掉到 0.99，已改为外层容器承载。
- 版本五处统一为 `0.1.2`。

### Release

- 新增 `releases/0.1.2/`：NSIS 安装包 3,083,844 B、MSI 安装包 4,067,328 B，附 SHA-256、安装步骤与未签名 SmartScreen 说明；GitCode / Gitee 从仓库目录交付，GitHub 三仓从 Release 附件交付。
- `README.md` / `README.zh-CN.md` 增加 Windows 下载入口和 6 张 0.1.2 截图（首页浅色/深色、算一算、权益、税务规划、手机首页）。
- 新增 `site/` 官网与 `.github/workflows/pages.yml`：从 `main` 分支发布 GitHub Pages，中英 README 顶部加官网入口；官网包含首屏主张、四类能力、0.1.2 实拍、Windows 下载、数据边界与 FAQ。

## [0.1.1] — 2026-11-22

纯可访问性小版本，不新增业务功能。把 0.1.0 新信息架构里「能看但看不清、能点但读屏叫不出名字」的问题收口到可回归的门禁。

### Fixed

- 浅色语义文字色从 600 档降到 700 档：品牌色白底 3.74:1 → 5.47:1，成功色 3.30:1 → 5.02:1，警告色 3.19:1 → 4.84:1，危险色在浅红底 4.41:1 → 5.91:1；深色主题原本达标的 400/亮色档不动。
- `RightsItemCard`、`RightsWizard`、`DataMetricGrid`、`SourceTag`、`AdminView` 等直接把 600 档当文字色的位置改走语义 token，深色主题不再跟着浅色值走。
- naive-ui 补齐：`NCard` 的 `role="heading"` 补 `aria-level`；`NSlider` 按字段标签补名称；`NInputNumber` 加减按钮补“减少/增加数值”；`NModal` 的卡片对话框补标题；开关补 `aria-label`。
- `Tag` / `Tabs` / `Steps` / `Button` 的主题覆盖改到语义文字色：页签 2.37:1、标签 3.07:1、未激活步骤 1.78:1、text 按钮 2.48:1 均回到 4.5:1 以上。
- 正文内的品牌链接加下划线，不再只靠颜色与周围文字区分（WCAG 1.4.1）。
- 主色底上的白字统一改为 `--color-text-on-primary`：聊天用户气泡、地图选中城市、向导进度、结果总额等不再出现 2.48:1 的白字。

### Tests

- 新增 `tests/a11yContrast.spec.ts`：直接解析 `variables.css`、解开 `var()` 链并做 alpha 合成，锁浅色/深色语义文字对白底、浅品牌底、成功/警告/危险底的 4.5:1。
- 新增 `tests/naiveA11y.spec.ts` 与 `e2e/a11y.spec.ts`：标题层级、滑块、数字按钮、对话框、正文链接下划线在真实 DOM 里可验证。
- 单测 71 文件 / 900 条全过（5m39s）；E2E 11 文件 / 152 条全过（6.6 分钟），4 张视觉基线在既定容差内通过。
- Lighthouse 12 移动端 `accessibility`：`/start`、`/dashboard`、`/employee`、`/guides`、`/scenario`、`/planning`、`/rights`、`/policy`、`/admin`、`/audit` **10/10 路由 1.00**，`color-contrast`、`aria-*`、`button-name`、`link-in-text-block` 全部 0 失败。

### Docs

- `ROADMAP.md` 把「Accessibility and plain-language pass」拆开：可访问性已交付，白话改写仍开放；`naive-ui` 首屏拆分标记为 0.1.0 已完成。
- `docs/ENGINEERING.md` 记录 10 路 Lighthouse 结果、对比度门禁与 naive-ui ARIA 补齐层的边界。
- 版本五处统一为 `0.1.1`。

## [0.1.0] — 2026-11-22

首个 MINOR，只做一件事：把 naive-ui 从首屏静态依赖链里拆出去。首页不再为了一个主题容器下载 176K gzip 的组件库，4G 下先看到品牌页，进「算一算」才加载计算器需要的组件。

### Added

- `src/app/NaiveShell.vue`：主题与消息容器的异步外壳，只在需要 naive-ui 的页面/侧栏/AI 面板挂载；`App.vue` 不再持有全局 Provider。
- `src/components/ChatLauncher.vue`：原生悬浮按钮，点击后才 `defineAsyncComponent` 加载 AI 面板。
- `e2e/start-shell.spec.ts` 新增拆包断言：`/start` 的网络请求中不得出现 `naive-ui`，进入 `/dashboard` 后才出现。

### Changed

- `MainLayout` 不再静态导入 naive-ui；`ParamSidebar` 改为异步组件，`/start`、`/rights`、`/policy` 等页面既不挂侧栏也不下载组件库。
- `RightsWizard` 的城市选择、上一步/下一步/生成/导出/分享/打印按钮全部改为原生控件；`RightsStartView` 的「可能领到」提示条改为原生提示块。
- AI 悬浮按钮仍固定在右下角；向导按钮改为原生控件后，4 张视觉基线在既定容差内通过。

### Performance

- 首屏 JS（gzip）：**410K → 193K**；`naive-ui` 682K 原始 / 176K gzip 变为按需 chunk，不在入口 `modulepreload` 中。
- Lighthouse 12 移动端 `simulate` 连跑 5 次：FCP 2.2–2.3s、LCP 2.3s、CLS 0，TBT 中位数 50ms（0–333ms，5 次中 2 次超过 200ms），score 中位数 0.95（0.88–0.96）。
- Lighthouse 12 移动端 `devtools`（4G 150ms/1.6Mbps + 4x CPU）连跑 3 次：FCP/LCP 1.6s、CLS 0、TBT 约 600ms、score 0.83–0.84；**4x CPU 下 TBT 仍超 200ms**，不写成绿灯。
- 构建 23.14s；`dist` 3.50 MB（assets 2.60 MB）；PWA 75 条 / 2,849.51 KiB（约 2.78 MB）。

### Tests

- 单测 69 文件 / 861 条全过，5m33s；E2E 11 文件 / 146 条全过，6.3 分钟（新增拆包断言 1 条 × 桌面/移动 2 个项目）。
- E2E 的 `dismissOnboarding` 统一改为等待 `/dashboard` 的按需引导弹窗，避免页面 chunk 还没到就被当成“没有弹窗”。
- `doctor` 首屏预算收到 300K，并新增「echarts / naive-ui 不得进首屏」检查。

### Docs

- `docs/VERSIONING.md` 把版本口径从固定 `0.0.x` 改为 `0.MINOR.PATCH`：默认只加 PATCH，架构/依赖边界级切换才升 MINOR。
- `docs/ENGINEERING.md` 记录 410K→193K、两套 Lighthouse 口径与首屏门禁；`ROADMAP.md` 把 0.1.0 作为当前基线。
- 版本五处统一为 `0.1.0`。

## [0.0.45] — 2026-11-21

这一轮不新增业务功能，只修用户第一眼能感知的两件事：4G 下先看到品牌页，而不是几秒白屏；首页只留权益导航，不再挂「算一算」的骑手参数栏。

### Added

- `index.html` 首帧壳：HTML/CSS 到达即显示品牌、标题与「60 条权益 / 30 条可办清单 / 34 城政策规则 / 10 城本地入口」进度提示；Vue 首个路由渲染完成后整块移除，应用级错误兜底也会先移除它。
- `e2e/start-shell.spec.ts`：延迟入口 JS 1.2s，断言首帧壳先可见、路由就绪后被移除、首页没有参数栏、`/dashboard` 有参数栏。

### Changed

- 参数侧栏收口到「算一算」三个页面（`/dashboard`、`/scenario`、`/planning`）；`/start`、`/rights`、`/policy`、`/admin`、`/audit` 不再挂按单参数。移动端首页同时去掉「打开参数设置」汉堡按钮，切页时自动收起抽屉遮罩。
- 首页条目列表加 `content-visibility: auto` 与 `contain-intrinsic-size`，只先布局视口内卡片；下方卡片随滚动渲染。
- 视觉基线 4 张重新生成：首页桌面宽度变大、移动端去掉汉堡按钮，向导第二步同步变宽。

### Performance

- Lighthouse 12 移动端：`simulate` 下 FCP/LCP 3.6s、TBT 130ms、CLS 0；`devtools` 4G + 4x CPU 下 FCP/LCP 1.7s、TBT 700ms、CLS 0。LCP 2.5s 与 TBT 200ms 两个预算仍未达标，主因是 176K gzip 的 `naive-ui` 根级 chunk；本轮不把未达标指标写成绿灯。
- 首屏 JS 仍约 410K gzip；首帧壳只把「白屏等待」变成「可读的品牌页」，不减少下载量。

### Tests

- 单测 69 文件 / 858 条；E2E 11 文件 / 144 条（新增 1 个文件 1 条 × 桌面/移动 2 个项目），6.5 分钟全过。构建 24.51s；PWA 60 条 / 2,836.72 KiB。

### Docs

- `docs/ENGINEERING.md` 记录首帧壳、参数栏范围与两组 Lighthouse 实测；`ROADMAP.md` 把 0.0.45 作为当前基线，Lighthouse 仍未打勾。
- 版本五处统一为 `0.0.45`。

## [0.0.44] — 2026-11-21

这一轮不新增功能，补的是“工程绿灯之外还没有指标”的三件事：覆盖率门禁、循环依赖扫描、首页视觉回归。

### Added

- `npm run test:coverage`：只考核 `src/domain/**` 与 `src/application/**`，四项门槛均为 80%；HTML / JSON 报告输出到 `coverage/`。
- `npm run lint:cycles`：`dependency-cruiser` 扫描 `src`（含 `.vue`），0 环；配置在 `.dependency-cruiser.cjs`。
- `e2e/visual.spec.ts`：首页四入口首屏 + 向导第二步，桌面/移动共 4 张基线；桌面 4% / 移动 6% 像素容差；另锁 4 个入口、4 种身份、无横向溢出，向导截屏前固定滚动位置以避开固定导航。
- 新增 `tests/domain/shared/valueObjects.spec.ts`、`tests/domain/shared/result.spec.ts`、`tests/application/errors.spec.ts`，把分/税率的非法输入、Result 分支与错误工厂从“顺手覆盖”补成显式契约。

### Changed

- CI 的 `verify` job 改为跑覆盖率而不是裸 `npm test`：覆盖率低于门槛直接失败，并上传 `coverage/` 报告；新增循环依赖步骤。
- 覆盖率基线：语句 90.6% / 分支 80.19% / 函数 96.36% / 行 94.96%。补边界测试前分支为 77.38%，低于 80% 目标。

### Tests

- 新增 17 条边界测试，单测从 66 文件 / 841 条增至 69 文件 / 858 条。
- E2E 从 9 文件 / 138 条增至 10 文件 / 142 条（新增 4 条视觉回归），本轮全量 142 条 5.3 分钟全过。
- 构建 24.82s；`dist` 3.48 MB；首屏 410K gzip；PWA 60 条 / 2,832.17 KiB。

### Docs

- `docs/ENGINEERING.md` 增加覆盖率/循环依赖/视觉回归基线，风险登记 R9 从“无视觉回归”改为已接；`ROADMAP.md` 勾掉 P1 的覆盖率、视觉回归、循环依赖三项。
- 版本五处统一为 `0.0.44`。

## [0.0.43] — 2026-11-21

这一轮做两件事：删掉已经没人用的旧引擎，再把界面里比“页面”更小的重复单元收掉——加载状态机、指标卡、城市字段、页面派生值。不新增页面，也不改政策数值。

### Changed

- 删除 `src/engine`：`ScenarioEngine`、`IncomeEngine`、`TaxEngine`、`BenefitEngine` 与其 README 全部移除。0.0.42 曾以“对拍 oracle”为由保留，但旧实现已被新实现替代，不再作为长期基准。
- `TaxOptimizer.vue` 改走 `domain/tax`：`calcLaborAnnual` 与 `calcSoleProprietorship` 产出同一份 `TaxBreakdown`，税额、有效税率、税后收入不再从税额反推；个体户核定减除改为规则文件 `itrDeductionMonthly × 12`，不再写死 60000。
- `RetirementPlanner.vue` 改走 `domain/benefit` 的 `projectRetirement`：页面新增 `projectView()` 统一传当前年龄、退休年龄、个账月缴、缴费年限、收益率、缴费指数、计发基数，首屏、档次图、增长曲线、年限对比表共用同一条路径；`Result` 失败时返回 `null`，不再静默落到 0.6 下限。
- `src/utils/pensionSeries.ts` 改为直接调用 domain 纯函数，不再接收旧 engine 实例。
- `/policy` 的 34 城新鲜度总览改用 `useCityRules()`：删除页面内 `freshnessRules/freshnessLoading/freshnessError/freshnessRequested` 与手拼加载文案；composable 提供幂等 `load()` 与显式 `reload()`，加载失败后再次进入页签仍会重试。
- `/admin` 与 `/audit` 的 12 张指标卡改用 `DataMetricGrid.vue`，两页只提供指标数组；指标卡样式移入组件，`dataPage.css` 只保留页面骨架与表格。
- `/employee` 两种工资条模式（单月工资条、新毕业生第一年）共用一个参保城市字段，城市下拉不再复制两份。
- `scripts/verify-engines.ts` 只验生产路径 `ScenarioService`，删除旧引擎基准与对拍逻辑；`scripts/reality-check.ts` 的退休段改用 domain；`scripts/doctor.ts` 不再要求 `src/engine/README.md`。
- `src/domain/tax/rules.ts` 删除已无引用的 `TaxEngineConfig`；store 与 `ScenarioService` 注释改为“旧引擎已删除、单一生产路径”。

### Tests

- 删除 `tests/engines.spec.ts` 与 `tests/parity/`。
- 新增 `tests/ruleInvariants.spec.ts`：保留与实现无关的数据诚实/端点校验/退休边界断言（三城来源完整、官方参数、税率表、4000 元减除分支、计发基数、139 计发月数、0.6 下限等），共 42 条。
- `tests/dedupe.spec.ts` 新增 6 条 0.0.43 断言：`src/engine` 不存在、生产文件不引用 engine、Tax/Retirement 走 domain、三页共用 `useCityRules`、Admin/Audit 共用 `DataMetricGrid`、EmployeeView 只剩一个参保城市字段。
- `tests/architecture.spec.ts` 改为断言 `src/engine` 不存在且生产代码不得 import `engine/`；`tests/pensionSeries.spec.ts` 改为 domain 基准；`tests/uxDebt.spec.ts` 退休页契约改为 `projectView`。
- 全量：**66 文件 / 841 单测通过**（`npm run check` 360.56s）；E2E **9 文件 / 138 条通过**（桌面 + 移动，6.3m）。
- 构建 23.84s；`dist` 3.48 MB（assets 2.59 MB）；PWA 60 条 / 2,832.17 KiB；首屏 410K gzip；`doctor` 全部通过。

### Docs

- `ARCHITECTURE.md`、`AGENTS.md`、`CONTRIBUTING.zh-CN.md`、`docs/ENGINEERING.md` 删除旧引擎口径，改为“单一计算路径”。
- `docs/FRONTEND-CONSOLIDATION.md` 新增 0.0.43 已完成表与“审查后明确不合并”；`docs/AUDIT-2026-11-19.md` 新增第 51 节，并把旧“保留为 oracle”结论标注为已删除。
- `ROADMAP.md`、`docs/POSITIONING.md`、`docs/VERSIONING.md`、`docs/DATA-VERIFICATION-MEDICAL-2026-11-20.md` 同步到 0.0.43；五处版本号一致。

## [0.0.42] — 2026-11-21

这一轮做的是“重复实现审计”：不是看页面像不像，而是查同一份事实/同一套状态机/同一组默认值有没有被写了两遍。没有新增页面，也没有改政策数值。

### Changed

- 默认参数收口到 `src/domain/shared/defaults.ts`：store、内核、`scripts/verify-engines.ts` 共用同一份工作/成本/个人参数。此前 store 与 kernel 的 `DEFAULT_COSTS` 逐项不同（维护 200/150、餐饮 800/1200、保险 100/0……），只是总额碰巧都是 1950 元；部分传参时 CLI/API/MCP 会拼出与 Web 不同的成本结构。广州默认净收入仍为 **6843.7**。
- 34 城加载三页同源：`/admin`、`/audit` 改用 `useCityRules()`，`/policy` 的数据新鲜度总览也走 `loadCityRules()`；`/admin` 的“重新检查”复用已加载规则，不再把 34 份 JSON 重新下载一遍。
- `src/data/cityRules.ts` 删除本地 `CityRule`/`CityRuleSource`，直接使用 `src/types/index.ts` 的完整模型；置信度计数抽为 `countSourceConfidence()`，未知值一律算 `unverified`。
- 取消判断统一为 `src/utils/abort.ts` 的 `isAbortError()`，不再在 `rightsShare`、store、`useAIChat` 各写一套，也不再依赖 `DOMException` 构造器。
- 官方原文链接统一为 `src/components/OfficialLinks.vue`，替换 `GuideCard` / `KbResultCard` / `RealityList` 三套 `.gc-link` / `.kb-link` / `.rf-link` 样式。
- `/admin` 与 `/audit` 共用 `src/styles/dataPage.css`：指标卡、面板、提示条、表格、城市 id、数字列与 900/640px 断点只维护一份；指标网格改为 `auto-fit`。
- CLI / HTTP API / MCP 共用 `src/kernel/nodeRules.ts`（规则读取、城市清单、版本读取、缺失城市文案）与 `src/utils/output.ts`（金额格式化）。
- store 的 `scenarios` 改为直接取 `comparison.scenarios`：同一批 `ScenarioInput` 不再被 `runScenario` 跑两遍；卡片、排行榜、图表共用同一结果。
- `/dashboard` 删除与 `/scenario` 重复的“各方案净收入对比”柱图，只保留收支结构饼图；排行榜卡增加“方案对比实验室 →”入口，详细对比只留在 `/scenario`。
- 退休/贴现/记账利率默认值统一到 `domain/benefit/actuarial.ts` 的 `DEFAULT_ASSUMED_ANNUAL_RETURN` / `DEFAULT_DISCOUNT_RATE` / `DEFAULT_PENSION_ADJUST_RATE`；删除 store 的 `CITIES` 别名，页面直接读 `CITY_OPTIONS`。

### Tests

- 新增 `tests/dedupe.spec.ts` 6 条：默认参数同源与逐项成本口径、未知置信度计数、34 城加载提示、`scenarios === comparison.scenarios`、入口城市清单/缺失文案。
- `tests/cityRules.spec.ts` 改为从 `types` 取 `CityRule`。
- 全量：**68 文件 / 1,268 单测通过**（`npm run check` 361.09s）；E2E **9 文件 / 138 条通过**（桌面 + 移动，5.8m）。
- 构建 20.26s；`dist` 3.48 MB（assets 2.59 MB）；PWA 59 条 / 2,834.57 KiB；首屏 409K gzip。

### Data

- 政策数据零改动：343 条来源仍为 official 225 / derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。

### Docs

- CHANGELOG / ROADMAP / FRONTEND-CONSOLIDATION / POSITIONING / ENGINEERING / AUDIT / VERSIONING 同步；五处版本号统一为 `0.0.42`。
- `docs/FRONTEND-CONSOLIDATION.md` 新增“已完成（0.0.42）”清单与“审查后明确不合并”理由；`docs/AUDIT-2026-11-19.md` 新增第 50 节。

## [0.0.41] — 2026-11-21

把 `/admin` 与 `/audit` 各自维护的 34 城加载和“官方覆盖率”收口：两个页面现在用同一份统计，页面上的每个百分比都写明分子/分母。没有新增页面，也没有改政策数值。

### Changed

- 新增 `src/data/cityRules.ts`：统一加载 `city-index.json`、并行读取 34 份规则、记录缺失城市，并提供 `summarizeCityRules()`。
- 索引缺失或不完整时回退到 `CITY_REGISTRY` 的 34 城，不再使用 `/admin` 的 38 项数组和 `/audit` 的 8 项数组；后者在索引文件缺失时原来只会加载 7 城。
- `/admin` 的“官方来源占比”改为“全库条目官方占比”：**225 / 343 条 = 66%**，与全库置信度分布使用同一个分母。
- `/admin` 与 `/audit` 都显示“7 项核心字段官方率”：**186 / 238 格 = 78%**，对应 34 城 × 7 项核心字段矩阵。
- `/admin` 城市表列改为“全库条目官方率”，行内直接显示 `225/343 · 66%`；`/audit` 指标下标明 `186/238 格`。
- 34 份规则改为并行读取；索引或单城失败会在页面顶部提示，不再静默把城市数量变少。

### Tests

- 新增 `tests/cityRules.spec.ts` 4 条：真实数据 343/225/50/68 与核心 186/238、每城 7 项明细、索引缺失/8 城索引回退到 34 城、完整索引下单城失败只进 `missing`。
- 新增 `e2e/admin.spec.ts`：断言 34 行城市、66%/225/343 与 78%/186/238 两个分母；`e2e/audit.spec.ts` 改为断言 `7 项核心字段官方率` 与 `186 / 238 格`。
- 全量：**67 文件 / 1,262 单测通过**（`npm run check` 360.13s）；E2E **9 文件 / 138 条通过**（桌面 + 移动，5.7m）。
- 构建 19.89s；`dist` 3.48 MB（assets 2.59 MB）；PWA 56 条 / 2,835.51 KiB；首屏 409K gzip。

### Data

- 政策数据零改动：343 条来源仍为 official 225 / derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。

### Docs

- CHANGELOG / ROADMAP / FRONTEND-CONSOLIDATION / POSITIONING / ENGINEERING / AUDIT / VERSIONING 同步；五处版本号统一为 `0.0.41`。

## [0.0.40] — 2026-11-21

把 `/policy?tab=manual` 的 23 张全文卡收口：21 条只留入口，2 条手册独有概念保留正文。没有新增页面，也没有改政策数值。

### Changed

- 新增 `src/data/rights/manual.ts`：按 `RIGHTS_CATALOG`、`rightsForEntry` 与 `guidesForCategory` 的现有关系派生分流，不写死“21 条 / 2 条”。能落到办事入口或教程页的，`/policy` 只给入口；两边都没有的概念条目才保留正文。
- `/policy?tab=manual` 改为两块：`手册入口：21 条正文已去重` 给 21 个链接；`手册正文：仅 2 条站内无入口` 用 `GuideCard` 保留 `guide-retire-age`、`guide-ltc-insurance`。不再把 23 条正文铺一遍。
- 21 条里 20 条按第一个命中的四入口落到 `/start?entry=tasks|benefits|social`；`guide-pension-exit` 不在首页，落到 `/guides?cat=retire`。
- 知识库部分未动：`buildStaticKbEntries` 与 409 条 `/knowledge/kb.json` 的收录取数保持原样。

### Tests

- 新增 `tests/manualDedupe.spec.ts` 4 条：21/2 分流、条目唯一、`/start` 目标确实在该页签、`pension-exit` 落 `/guides?cat=retire`。
- 既有 E2E「政策页首屏只有四组」扩展：断言手册页只剩 2 张 `.guide-card`，并从“不想交了，能退多少钱？”点进 `/guides?cat=retire`；桌面 + 移动各跑一次，不新增 E2E 条数。
- 全量：**66 文件 / 1,258 单测通过**（`npm run check` 359.31s）；E2E **8 文件 / 136 条通过**（桌面 + 移动，5.2m）。
- 构建 23.08s；`dist` 3.48 MB（assets 2.59 MB）；PWA 55 条 / 2,832.59 KiB；首屏 409K gzip。

### Data

- 政策数据零改动：343 条来源仍为 official 225 / derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。

### Docs

- CHANGELOG / ROADMAP / FRONTEND-CONSOLIDATION / POSITIONING / ENGINEERING / AUDIT / VERSIONING 同步；五处版本号统一为 `0.0.40`。
- `/admin` 与 `/audit` 的 34 城加载/统计仍未抽共用模块，66% 与 78% 两个“官方覆盖”指标的分母标签仍未统一（P2）。

## [0.0.39] — 2026-11-21

先把前端去重的四个低风险口子收掉：页面标题单一来源、`/rights` 页签可深链、`/start` 补上首页没展开的 5 条 L2、`/scenario` 有站内入口。没有新增页面，也没有改政策数值。

### Fixed

- 新增 `src/app/pageTitles.ts`，`PAGE_TITLES` 覆盖 start / dashboard / employee / scenario / planning / rights / guides / policy / admin / audit / notfound 11 个页面；`router.ts` 的 `meta.title` 与 `PageHeading` 的 sr-only h1 都从这一张表取，不再逐字复制。
- `/rights` 改用 `useTabQuery`：`?tab=compensation|guide|document` 可深链，点页签写回 query，默认仍是补偿计算。
- `/start?entry=trouble` 三张快捷卡分别落到 `/rights?tab=compensation`、`?tab=guide`、`?tab=document`；点“维权指南”和“文书生成”不再都停在补偿计算。
- `/start?entry=social` 新增“还有 5 条：养老、失业与登记”：`guide-pension-exit`、`right-retire-process`、`right-unemployment-registration`、`right-flex-registration`、`right-pension-certification`。补位逻辑从 `RIGHTS_CATALOG` 与四入口实际覆盖集合派生，只给 `/guides?cat=` 入口，不复制全文。
- `/dashboard` 的“见方案对比页”改成可点的 `/scenario` 链接；`/scenario` 不再只有路由、没有站内入口。

### Tests

- `tests/uxDebt.spec.ts` 新增页面标题单一来源断言（11 个 key 必须齐全，`PageHeading` 不得复制标题字面量）和总览 `/scenario` 链接断言。
- `tests/components/RightsView.tabs.mount.spec.ts` 补真实 memory router，`useTabQuery` 在测试挂载时不再读到 `undefined` 路由。
- `e2e/rights-navigation.spec.ts` 新增 2 条：三个快捷入口各自落页签；社保入口补齐 5 条 L2 并可跳 `/guides?cat=retire`。
- 全量：**65 文件 / 1,254 单测通过**（`npm run check` 360.73s）；E2E **8 文件 / 136 条通过**（桌面 + 移动，6.4m）。
- 构建 23.82s；`dist` 3.48 MB（assets 2.59 MB）；PWA 54 条 / 2,830.24 KiB；首屏 409K gzip。

### Data

- 政策数据零改动：343 条来源仍为 official 225 / derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。

### Docs

- CHANGELOG / ROADMAP / FRONTEND-CONSOLIDATION / POSITIONING / ENGINEERING / AUDIT / VERSIONING 同步；五处版本号统一为 `0.0.39`。
- `/policy?tab=manual` 的 23 张全文卡仍未收口，留给 0.0.40；`/admin` 与 `/audit` 的分母标签（P2）仍未统一；0.0.41 已收口。

## [0.0.38] — 2026-11-21

给「我的清单」加一条不依赖后端的提醒路径：用户自己选日期，导出 `.ics` 到手机日历。没有新增政策数值，也没有假装平台会推送。

### Added

- 「我的清单」每条待办可设一个提醒日期；日期只存本机，和清单一样不保存城市、身份、工资。
- 新增 `src/utils/checklistCalendar.ts`：生成 RFC 5545 `.ics`，事件按中国时间 09:00 开始，日历在 3 天前和当天各提醒一次；已办条目、没设日期或日期非法的条目不写入。
- 我的清单新增「加入手机日历」；没有选日期时按钮禁用。生成后提示“打开文件后确认加入手机日历”，不承诺系统一定弹出提醒。

### Fixed

- `rightsChecklist` 的 `updatedAt` 从 UTC 日期改为本地日期，和 0.0.37 的导出/分享日期口径一致；凌晨操作不再写成前一天。
- 提醒日期做严格校验：`2026-02-30`、`2026-13-01`、非 `YYYY-MM-DD` 一律按无效处理，不会生成坏事件。

### Safety

- `.ics` 只包含用户选中的条目：标题、第一步、时限、去哪办、官方入口、核验日期；不含身份证、工资、城市或清单存储键。
- 不接系统推送、不接账号、不接云端日历；用户不导出文件就不会产生任何提醒。

### Tests

- 新增 `tests/checklistCalendar.spec.ts` 6 条：日期校验、只收未办条目、中国时间转 UTC、两次提醒、空清单、TEXT 转义与 UTF-8 折行。
- `tests/rightsChecklist.spec.ts` 新增 2 条：提醒日期持久化/非法清除、只写日期不写城市/工资/身份。
- `e2e/rights-navigation.spec.ts` 新增 1 条（桌面 + 移动各跑一次）：设日期、下载 `.ics`、检查事件内容、刷新后日期仍在。
- 全量：**65 文件 / 1,250 单测通过**，`npm run check` 362.36s；E2E **8 文件 / 132 条通过**（7.3m）。
- 构建 29.44s；`dist` 3.47 MB（assets 2.59 MB）；PWA 55 条 / 2,829.08 KiB；首屏 409K gzip。

### Data

- 政策数据零改动：343 条来源仍为 official 225 / derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。

### Docs

- CHANGELOG / ROADMAP / POSITIONING / ENGINEERING / AUDIT / VERSIONING 同步；五处版本号统一为 `0.0.38`。

## [0.0.37] — 2026-11-21

修 0.0.36 遗留的三个小问题：导出/分享日期按 UTC 切日、分享条数边界可能发空、分享提示定时器没在卸载时清理。政策数值、官方入口和置信度零改动。

### Fixed

- 新增 `src/utils/localDate.ts`：导出 txt、打印页和整张清单分享统一用本地日期，中国时区 00:00–08:00 不再写成前一天。
- `buildChecklistShareText` 的 `maxItems` 收敛为至少 1 件；传 `0`、负数或 `NaN` 时不会发出空清单或反向截掉末尾。
- 分享超过上限的提示从「打开 App」改为「回到「我的清单」看全清单」，不再假设用户装了客户端。
- `shareErrorMessage` 与 `shareRightsText` 改用 `name === 'AbortError'` 判断取消；没有 `DOMException` 构造函数的旧 WebView 也能静默处理取消，不再误报分享失败。
- `RightsItemCard` 在 `onUnmounted` 清理 3 秒分享提示定时器，避免卡片卸载后仍持有组件引用。
- 顶栏数据状态从“部分待核验”改为“官方 N/M 项”，悬停显示按官方口径推算几项、具体哪几项待核验；34 城 `verified` 标记本身不变，避免把平台单价缺失说成整城不可信。

### Tests

- 新增 `tests/localDate.spec.ts` 3 条：凌晨、跨年、月日补零。
- `tests/checklistExport.spec.ts` 新增 3 条：`0`/负数至少带 1 件、`NaN` 回退 8 件、截断提示不假设 App。
- `tests/rightsShare.spec.ts` 新增 2 条：取消信号不依赖 `DOMException` 构造函数、错误文案同样返回 null。
- 全量：**64 文件 / 1,242 单测通过**；E2E **8 文件 / 130 条通过**（顶栏覆盖率断言加在既有桌面用例里，不新增条数）。
- 构建 22.88s；`dist` 3.47 MB（assets 2.58 MB）；PWA 55 条 / 2,823.05 KiB；首屏 409K gzip。

### Data

- 政策数据零改动：343 条来源仍为 official 225 / derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。

### Docs

- CHANGELOG / ROADMAP / POSITIONING / ENGINEERING / AUDIT / VERSIONING 同步；五处版本号统一为 `0.0.37`。

## [0.0.36] — 2026-11-21

把「我的清单」和向导生成的清单变成一段能直接发给工友的文案。仍然不碰任何政策数值、入口或置信度。

### Added

- 「我的清单」新增「分享清单」；向导生成结果新增「分享这张清单」。手机优先系统分享，桌面或不支持时复制到剪贴板。
- 新增 `buildChecklistShareText`：一条消息最多带 8 件，逐条给出「待办/已办」、标题、第一步、时限、去哪办、官方入口和该条核验日期；超过 8 件时明确还剩几件。
- 分享文案固定带来源「没钱 No Money」和“金额、比例、截止日期以当地最新文件为准”；不含内部 id、城市、身份、身份证、工资或清单存储键。

### Changed

- `shareErrorMessage` 收口：用户取消系统分享返回空，不冒充成功；不支持分享或剪贴板失败时给一句能照做的中文。权益卡单条分享复用同一套判断。

### Data

- 政策数据零改动：343 条来源仍为 official 225（65.6%）/ derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。

### Tests

- `tests/rightsShare.spec.ts` 从 7 条扩到 **13 条**：整张清单的顺序、待办/已办、第一步、入口、核验日期、8 件截断、空清单、不泄露内部 id，以及取消/不支持两类错误文案。
- E2E 新增 1 条（桌面 + 移动各跑一次）：先加入工伤模板清单，再点「分享清单」，回读剪贴板断言整理日期、第一步、去哪办和来源。
- 全量：**63 文件 / 1,234 单测通过**；E2E **8 文件 / 130 条通过**。

### Docs

- ROADMAP / POSITIONING / ENGINEERING / AUDIT / README 中英文同步；`0.0.36` 仍固定前两段，只增末段。

## [0.0.35] — 2026-11-21

版本口径从 `3.10.1` 切到 `0.0.35`，后续只增末段；同时把单条权益卡变成可转发的办事文案。政策数值、官方入口和置信度零改动。

### Added

- 权益卡新增「分享这条」：手机优先调用系统分享，可直发微信；桌面或不支持系统分享时复制纯文本文案。
- 新增 `src/utils/rightsShare.ts`：分享文案只读 `RightsItem`，包含标题、一句话说明、能拿什么、最多 4 步、材料、时限、去哪办、官方入口、注意项、核验日期与来源。
- 分享文案末尾固定带「来自『没钱 No Money』」，转发后仍能看出出处与核验时间。

### Changed

- 版本号统一为 `0.0.x`：`package.json`、`package-lock.json`、`tauri.conf.json`、`Cargo.toml`、`Cargo.lock` 全部为 **0.0.35**；`docs/VERSIONING.md` 改为固定前两段、只增末段的发布规则。
- 历史 `v3.x` 标签保留，不重写、不删除；新 tag 从 `v0.0.35` 继续。

### Data

- 政策数据零改动：343 条来源仍为 official 225（65.6%）/ derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。
- 不新增权益条目、不改官方入口、不改 `lastVerified`。

### Tests

- 新增 `tests/rightsShare.spec.ts` 7 条：文案含步骤/入口/核验日期与来源、L2 带材料时限注意项、不含内部 id 或 null；系统分享成功、取消不降级、失败退剪贴板、两者不支持给人话错误。
- `e2e/rights-navigation.spec.ts` 新增 1 条（桌面 + 移动各跑一次）：点击「分享这条」后剪贴板拿到完整文案，含「来自『没钱 No Money』」「核验日期」「官方入口」。
- 全量：**63 文件 / 1,228 单测通过**；E2E **8 文件 / 128 条通过**。

### Docs

- `docs/VERSIONING.md` 重写为 `0.0.x` 规则；README 中英文「怎么弄」行补“可分享给工友”；CHANGELOG / ROADMAP / POSITIONING / ENGINEERING / AUDIT 同步。

## [3.10.1] — 2026-11-21


`/guides` 支持按用户原话搜索：输入“被辞退能领失业金吗”“异地看病怎么报销”这类说法，直接落到能照着办的 L2 教程；不新增政策内容，也不动任何数值或置信度。

### Added

- `/guides` 增加大白话搜索框，按用户原话匹配标题、一句话说明、步骤、材料与官方入口；无结果时给出三条常见说法，可直接点选再搜。
- 新增 `GUIDE_SEARCH_PHRASES`：为 18 条可办 L2 各维护至少一条口语别名，搜索只负责定位，教程正文仍只维护在 `RIGHTS_CATALOG`。
- 新增 `searchGuides`：排序为原话完全命中 > 原话包含 > 标题 > 一句话说明 > 正文关键词；空查询仍返回分类列表，分类筛选与搜索可叠加。

### Changed

- 教程页顶部计数改为全量可办教程数，不随搜索词变化；搜索时单独显示“找到 N 条相关教程”。
- 搜索无结果与“该分类没有内容”分开提示，不再用分类空状态误导用户。

### Data

- 政策数据零改动：343 条来源仍为 official 225（65.6%）/ derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。
- 不新增权益条目、不改官方入口、不改 `lastVerified`，只补搜索别名。

### Tests

- `tests/guides.spec.ts` 从 3 条扩到 **23 条**：18 条一条原话对应一条教程，另有每条教程必须有别名、无多余映射、空查询/无匹配/分类叠加 3 条。
- `e2e/rights-navigation.spec.ts` 新增 1 条（桌面 + 移动各跑一次）：搜“被辞退能领失业金吗”只剩失业金卡；搜不到时出现常见说法，点“异地看病怎么报销”回到异地就医卡。
- 全量：**62 文件 / 1,221 单测通过**；E2E **8 文件 / 126 条通过**。

### Docs

- README 中英文「怎么弄」行补大白话搜索；CHANGELOG / ROADMAP / POSITIONING / ENGINEERING / AUDIT 同步测试与体积基线。

## [3.10.0] — 2026-11-20

`/employee` 增加「新毕业生第一年」模式：把试用期和转正两段工资展开为 12 个月，按年度综合所得算第一年个税与到手。只改计算入口，不碰任何政策数值、费率或置信度。

### Added

- `/employee` 新增模式切换：「单月工资条」保持原口径；「新毕业生第一年」填试用期月薪、试用期月数、转正后月薪、个人五险一金/月、专项附加扣除/月。
- 新增 `calcWageAnnualFromMonths`：接受 12 个月的变额工资，逐月求和后算年度应纳税所得额、年税与年净收入；拒绝 11 个月或 13 个月的输入，不拿部分月份冒充全年。
- 新增 `NewGradPayService`：把试用期/转正两段工资展开为 12 个月，输出试用期月到手、转正后月到手、第一年个税和第一年到手；两段月到手按年度平均税负折算，并明确标注不是公司当月实际预扣。
- `public/sitemap.xml` 补上 `/start`、`/guides`、`/employee`。

### Changed

- 新毕业生模式把「试用期工资是否合法」留给用户和官方渠道判断：平台只做算术，不判断试用期长度、工资下限或合同类型。
- 没有试用期（0 个月）时不展示负数「试用期月到手」；没有转正段（12 个月）时同理。
- 个人五险一金仍由用户按工资条填写，不推断单位费率、不补地方社保费率。

### Data

- 政策数据零改动：343 条来源仍为 official 225（65.6%）/ derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。
- 居民 / 城乡居民计算模式仍未接：没有城市级居民缴费与待遇数据，不能拿全国参考值冒充本城规则。

### Tests

- `tests/wageTax.spec.ts` 新增 2 条：变额 12 个月的年度税与到手、必须正好 12 个月。
- `tests/employeePay.spec.ts` 新增 4 条：3 个月试用期 + 9 个月转正、0 个月试用期、非法月数、扣款超工资标记。
- `e2e/features.spec.ts` 新增 1 条（桌面 + 移动各跑一次）：切到新毕业生模式，填 8000/3 个月 + 10000/9 个月 + 五险一金 1000，断言试用期月到手 ¥6,882.11、转正月到手 ¥8,852.63、第一年个税 ¥1,680、第一年到手 ¥100,320。
- 全量：**62 文件 / 1,201 单测通过**；E2E **8 文件 / 124 条通过**（5.9m）。

### Docs

- README / CHANGELOG / ROADMAP / POSITIONING / ENGINEERING / AUDIT 同步新毕业生模式、测试与体积基线。

## [3.9.0] — 2026-11-20

主导航从六组平铺入口重排为一条劳动者路径，并把「怎么弄」拆成独立教程页；只改信息架构，不碰任何政策数值和置信度。

### Added

- 新增 `/guides`「怎么弄」独立页：只列 8 类（社保 / 医保 / 公积金 / 失业 / 生育 / 工伤 / 退休 / 补贴）范围内可直接照办的 18 条 L2 教程，按 `priority` 升序、同优先级按中文标题排序。
- 新增 `src/data/rights/guides.ts`：`guidesForCategory`、`guideFilters` 与 `GUIDE_CATEGORY_KEYS` 作为教程筛选唯一入口；高温、税优、维权不进入首屏，避免范围膨胀。
- 新增 `WalletIcon`、`ChatIcon`、`DatabaseIcon`，补齐「能拿什么 / 问一问 / 政策与数据」的导航图标。

### Changed

- 六段主导航：该做什么（`/start`）/ 能拿什么（`/start?entry=benefits`）/ 怎么弄（`/guides`）/ 算一算（`/dashboard`）/ 问一问（动作）/ 政策与数据（`/policy`）。
- `activeKey` 从直接取 `route.name` 改为映射：`Dashboard/Scenario/Planning` 统一高亮「算一算」；`Policy/Audit` 统一高亮「政策与数据」；`Start?entry=benefits` 高亮「能拿什么」。
- 「问一问」不新增路由，点击派发 `app:open-ai`，由 `ChatAssistant` 打开面板；命令面板复用同一组 `navItems` 和 `onNav`。
- 移动端新增独立文字导航条，六个标签在 390px 宽度内完整可见；教程页隐藏骑手参数栏。
- 分类中文标签从 `RightsItemCard` 本地常量抽到 `RIGHTS_CATEGORY_LABELS`，卡片与教程页共用一份。

### Data

- 政策数据零改动：343 条来源仍为 official 225（65.6%）/ derived 50 / unverified 68；养老金计发基数 official 27 / derived 7 / unverified 0；34 城 `verified` 仍全部 `false`。
- 七个 `derived` 计发基数保持原样：成都 8462、海口 8188、呼和浩特 8430、兰州 7746、乌鲁木齐 8744、武汉 9112、郑州 6738。没有为了导航改版顺手“升 official”。

### Tests

- 新增 `tests/guides.spec.ts` 3 条：只收 8 类内 L2 且排序稳定、每个分类只返回本类、筛选项计数与列表一致。
- `tests/wiring/app-wiring.spec.ts` 15→16 条：改为校验六段 key/path/高亮映射，并单独断言「问一问」派发 `app:open-ai`。
- `e2e/rights-navigation.spec.ts` 新增 1 条：桌面与移动都数到 6 个导航链接，点「怎么弄」进入 `/guides`，再按公积金筛出同类卡片。
- 全量：**62 文件 / 1,195 单测通过**；E2E **8 文件 / 122 条通过**（4.8m）。

### Docs

- CHANGELOG / ROADMAP / POSITIONING / ENGINEERING / AUDIT / README 同步六段导航、`/guides`、测试与体积基线。

## [3.8.9] — 2026-11-20

八城计发基数最后一轮原文复核：西安凭红头文件扫描件升 `official`，其余七城不为凑数硬升；郑州、武汉的来源与误引写清。

### Changed

- 西安 7881/2025 升 `official`：`陕人社函〔2025〕425号` 红头文件明确“我省2025年基本养老金计发基数为7881元/月”，文号、标题、印章齐全；省厅官网未检索到公开页，按原文扫描件定级。
- 成都 8462、海口 8188、呼和浩特 8430、兰州 7746、乌鲁木齐 8744、武汉 9112、郑州 6738 仍保留 `derived`，没有把缴费基数、平均工资或核定表参数冒充 `official`。
- 郑州来源换为上蔡县政府转发 `豫人社办〔2025〕73号` 文号页；该页附件扫描件实际错配为 67 号缴费基数文，6738 仍靠省社保核定表与多源汇编交叉核对，继续标 `derived`。
- 乌鲁木齐 `sources.retirement.title` 修正为 `关于明确2026年自治区城镇职工基本养老保险缴费基数的通知`，不再误写成“平均工资通知”。
- 武汉 note 记录市政府 2025-11-03 民生报道“7400→7510”与全省 9112 口径冲突，按报道误引处理，主口径仍取 9112。

### Data

- 来源总数仍 343：official 224→**225**（65.6%）/ derived 51→**50** / unverified **68**。
- 养老金计发基数：**official 26→27 / derived 8→7 / unverified 0**；34 城 `verified` 仍全部 `false`。
- 医保费率、医保基数、最低工资、养老缴费基数本轮均未动。

### Tests

- `tests/cities.spec.ts` 新增 5 条 3.8.9 回归：西安 7881/425号升 official、七城仍 derived、34 城 27/7/0、郑州 73 号页与附件错配、武汉 7510 误引。
- 该文件 26→**31** 条；全库单测 1,186→**1,191** 条。

### Docs

- `docs/DATA-VERIFICATION-RETIREMENT-2026-11-20.md` 更新为 3.8.9：结论、总表、西安逐城说明、未解决口径、验证计数全部同步。
- ROADMAP / ENGINEERING / POSITIONING / AUDIT 同步 3.8.9 与 225/50/68。

## [3.8.8] — 2026-11-20

医保遗留口径收口：西安费率从 `unverified` 升 `official`，郑州从 9% 修正为净 10%，石家庄到期费率降 `derived`，呼和浩特与乌鲁木齐把长护/大额附加折入月缴。

### Changed

- 西安 2026 医保：`市医保发〔2025〕38号` 固定基数 4990、`市医保发〔2025〕34号` 费率 9%→8%（2026-01 至 2026-12）；基本医保 399.2 + 大额 8 = **407.2 元/月**。`medicalRate` 升 `official`，补 `fixedMonthly: 8`。
- 郑州 2026 医保：官方解读写“基数 5201.6、月缴 521.6”，但 5201.6×10%=520.16，只有 5216×10%=521.6 与公布月缴一致；按 6520×80%=5216、净费率 10% 修正，月缴从 469.44 改为 **521.6**。`medical` / `medicalRate` 仍标 `derived`，note 写清 5201.6 是算术笔误。
- 石家庄：6.5% 原文只覆盖 2025-07-01 至 2026-06-30；2026-07 后无新费率文件，2026-10 本地指南仍写 6.5%。`medicalRate` 从 `official` 降为 `derived`，不让到期文件继续覆盖 2026 下半年。
- 呼和浩特：2026 官方只重发基数 6744，未重发费率；2025 口径统账 7.6%、单建 4.6%，2026-03-25 生育问答的 8.7%/5.7% 佐证基本费率未变。长护 0.4% + 大额 100 元/年折 `fixedMonthly: 35.31`，统账 547.85、单建 345.53；生育可选 1.1 个百分点只写入 note。
- 乌鲁木齐：2025 官方口径两类均含 0.5% 大额 + 0.1% 长护；2026-09 实际单建 503.62、统账 678.5，补 `fixedMonthly` 31.48/101.44，月缴与实收一致。统账 101.44 的构成官方未单列，不硬拆成费率。
- 武汉：note 拆开 7587 职工医保基数与 7496 养老基数；市页面 7496×4.8%+7=366.81 是跨险种误套，本规则仍取 7587、371.18。
- 北京仍保留 `derived`：官方只公布月缴 584.92，8.1667% 为按 7162 反推。

### Data

- 来源总数仍 343：official 224（65.3%）/ derived 50→**51** / unverified 69→**68**。
- 医保费率：official 27 / derived 6→**7** / unverified 1→**0**；医保基数仍 official 33 / derived 1（郑州）。
- 34 城 `verified` 仍全部 `false`；养老金计发基数仍 official 26 / derived 8 / unverified 0。

### Tests

- `tests/cities.spec.ts` 新增 7 条 3.8.8 回归：34 城费率无 `unverified`、西安 407.2、郑州 521.6、石家庄降 `derived`、呼和浩特 547.85、乌鲁木齐 503.62/678.5、武汉 7587/7496 拆口径。
- 单测 61 文件 / 1,179 → **1,186** 条。

### Docs

- `docs/DATA-VERIFICATION-MEDICAL-2026-11-20.md` 更新为 3.8.8：结论、总表、逐城说明、仍未解决、来源清单全部同步。
- ROADMAP / ENGINEERING / POSITIONING / AUDIT 同步 3.8.8 与 224/51/68。
- 验证：`npm run check` 61 文件 / 1,186 单测；`build` 22.96s、`dist` 3.44 MB（assets 2.56 MB）、PWA 2.73 MB；`doctor`、`kb:check`、`freshness:check` 全绿；E2E 8 文件 / 120 条通过。

## [3.8.7] — 2026-11-20

养老金计发基数二次复核：13 个 `derived` 中 5 城升 `official`，8 城保留 `derived`；兰州 7594/2025 的年份错配修正为 7746/2025，郑州 6401 归位 2023 年。

### Changed

- 重庆 8240 升 `official`：`渝人社发〔2025〕24号` 明确 2025 年新退休人员养老待遇计发基数 8240 元/月；人社局原文页未检索到，文号与原文经两份法院判决书逐字引用。
- 上海 12577 升 `official`：`沪人社规〔2026〕16号` 明确基础养老金以申领时上年度全口径月平均工资为基数，上海不另设独立计发基数。
- 太原 7253 升 `official`：太原市人社局热点问答引用 `晋人社厅发〔2025〕36号`，明确 2025 年度月计发养老金基数 7253 元；省厅网页原文尚未定位。
- 杭州 8537 升 `official`：浙江省人社厅政策解读直接写 `102446 元（8537 元/月）`，并明确作为计发基数用于计算当年新退休人员基本养老金。
- 贵阳 7376.75 升 `official`：`黔人社发〔2026〕7号` 明确 88521 元为 2026 年基本养老金计发基数依据，省政府通知明确月平均工资 7376.75 元。
- 兰州从 **7594/2025** 改为 **7746/2025**：7594 是 2024 年官方基数（甘人社通〔2024〕330号），2025 年按甘肃退休待遇核定表实拍参数 7746 修正；省厅专项文未检索到，仍标 `derived`。
- 郑州 **6401 元/月是 2023 年基数、6606 是 2024 年、6738 是 2025 年**，不再作为“2025 年两个值冲突”挂账；2025 年仍标 `derived`。
- 海口、呼和浩特、乌鲁木齐保留 `derived`，note 改写为“官方只给平均工资/缴费指数/待遇核定口径，未单列养老金计发基数”，不把 2026 平均工资 8254 冒充海口计发基数。
- 成都、武汉 note 补入 `川人社办发〔2025〕39号`、`鄂人社发〔2025〕28号` 只公布缴费基数的事实；西安 note 补入 2025 全口径月平均工资 7895 与 7881 不等的核对。

### Data

- 计发基数：34/34 城有值，**official 26 / derived 8 / unverified 0**；2026 年已公布 10 城不变，其余 24 城按 2025 年现行基数测算。
- 来源总数仍 343：official 219 → **224（65.3%）**、derived 55 → **50**、unverified 69、超 365 天 0。34 城 `verified` 仍全部 `false`。
- 仍为 `derived` 的 8 城：成都 8462、海口 8188、呼和浩特 8430、兰州 7746、乌鲁木齐 8744、武汉 9112、西安 7881、郑州 6738。

### Tests

- `tests/cities.spec.ts` 新增 3 条 3.8.7 回归断言：五城升 `official`、兰州 7746/2025、郑州 6401 归位 2023。
- 单测 61 文件 / 1,176 → **1,179** 条；其余门禁不变。

### Docs

- `docs/DATA-VERIFICATION-RETIREMENT-2026-11-20.md` 更新为 3.8.7 口径：结论、总表、逐城说明、8 城 `derived` 原因、验证统计全部同步。
- ROADMAP / ENGINEERING / POSITIONING / AUDIT 同步 3.8.7 与 224 official。
- 验证：`npm run check` 61 文件 / 1,179 单测；`build` 23.32s、`dist` 3.44 MB（assets 2.56 MB）、PWA 2.73 MB；`doctor`、`kb:check` 全绿；E2E 8 文件 / 120 条通过。

## [3.8.6] — 2026-11-20

养老金计发基数收口：34 城全部有可核对值，27 城 “8000/8600/7600/7900” 占位清零；新增 `benefitBaseYear`，把“2026 年已公布”与“2025 年现行预发”分开，不再把上一年度基数伪装成当年值。

### Changed

- `RetirementRule` 新增 `benefitBaseYear`：2026 表示当年已公布，2025 表示当年新基数未公布、按上一年度预发。34 城 JSON 全部写入，退休页据此显示年份；当年新基数未公布时明确提示“按 2025 年标准测算，实际以人社核定为准”。
- `AuditView` 从 6 列扩为 7 列：原 `pension` 列正名为“养老缴费基数”，新增独立的“养老金计发基数”列。此前把 `sources.pension`（缴费基数）标成“养老金计发基数”，与实际审计对象不符。
- 审计页不再把 `derived` 计入“待核实”：新增“官方推算字段”指标，`待核实字段`只统计 `unverified`；城市行显示“N 个待核实，M 个官方推算”，图例与副标题同步蓝/黄分色。
- `tests/cities.spec.ts`、`tests/rulesGate.spec.ts` 增加 `benefitBaseYear` 必须在 2025–2026、`sources.retirement` 不得为 `unverified` 的门禁；`e2e/audit.spec.ts` 改为 7 字段、9 表头、每行 7 个色块。

### Data

- 计发基数：34/34 城有值，**official 21 / derived 13 / unverified 0**；2026 年已公布 10 城（上海、长春、福州、贵阳、哈尔滨、杭州、呼和浩特、拉萨、乌鲁木齐、西宁），其余 24 城按 2025 年现行基数测算。
- 关键纠错：长沙旧值 6843 是 2026 年养老缴费基准值（只用于算缴费指数），不是计发基数；真正计发基数为 2025 年 **7694**。武汉 8300→**9112**、南京/苏州 8600→**8917**、郑州 7600→**6738**、南昌 8000→**7054**、太原 8000→**7253**、兰州 8000→**7594**、石家庄 8000→**7410**、济南 8000→**7831**、海口 8000→**8188**、合肥 8000→**7999**、沈阳 8000→**8390**、银川 8000→**8366** 等。
- 2026 年正式值：长春 8058、福州 8011、贵阳 7376.75、哈尔滨 7705、杭州 8537、呼和浩特 8430、拉萨 11954、上海 12577、乌鲁木齐 8744、西宁 9128。
- 来源总数仍 343：official 200 → **219（63.8%）**、derived 47 → **55**、unverified 96 → **69**、超 365 天 0。34 城 `verified` 仍全部 `false`。

### Tests

- 单测仍 61 文件 / **1,176** 条；新增的是同一批用例内的年份/置信度断言，不增加用例数。
- E2E 仍 8 文件 / 120 条，审计用例改为 7 字段矩阵。

### Docs

- 新增 `docs/DATA-VERIFICATION-RETIREMENT-2026-11-20.md`：34 城计发基数、年度、置信度、文号/原文、逐城说明与 10 条未解决口径。
- ROADMAP / ENGINEERING / POSITIONING / AUDIT 同步 3.8.6、343 来源与 219 official。

## [3.8.5] — 2026-11-20

医保基数/费率拆口径：34 城医保基数全部官方化或派生，26 城的 4500/22500/8% 占位被替换；费率从“一个 8% 套全国”改为逐城官方/派生/未核三档。

### Changed

- 新增 `sources.medicalRate`，把医保**费率**从 `sources.medical`（**基数**）中拆出。旧结构里成都、重庆、武汉、西安、郑州的 note 已写“8% 为占位”，整块却仍标 official；3.8.5 起基数与费率各自标置信度，`AuditView` 从 5 列扩为 6 列。
- 允许医保 `baseMin == baseMax`：长沙 4106、福州 4579、海口 8188、昆明 7339、兰州 7338、南昌 7912、沈阳 8076、杭州 4986、贵阳 7376.75、石家庄 5955.25、哈尔滨 7705、成都 6265、重庆 5175、武汉 7587 等固定基数城市不再被校验误判。
- `medicalTiers[]` 新增 `baseMonthly` 与 `fixedMonthly`：成都统账 6265 / 单建 7831；济南 7% 档加 10 元、9% 档不加；重庆一档 5%/二档 11%；西宁 8%/10%；太原 9%/10%；乌鲁木齐 9%/11%。
- 计算路径 `src/domain/benefit/calculator.ts`、`src/engine/BenefitEngine.ts` 同步固定附加费与分档基数；`dataQuality`、`sources.ts`、`cityRule`、`doctor` 必填来源键加入 `medicalRate`。

### Data

- 医保基数：34/34 城 official 33 / derived 1（郑州按 6520×80% 派生）；26 城占位清零。
- 医保费率：official 27 / derived 6（北京反推 8.1667%、长春按官方月缴折算 9.493%/6.264%、重庆按年缴折算 5%/11%、呼和浩特按 2025 月缴折算 7.6%/4.6%、南京按省口径派生 8%、郑州按 10% 阶段性降 1 点派生 9%）/ unverified 1（西安 8%）。
- 来源总数 309 → 343：official 200（58.3%）、derived 47、unverified 96、超 365 天 0。
- 关键修正：成都 4699–23493/8% → 6265（统账）/7831（单建）；重庆 4553–22765/8% → 5175 + 年缴 3105/6831；武汉 4498–22488/8% → 7587×4.8%+7；郑州 3912–19560/8% → 5216×9%；杭州 4812/8% → 4986×9.5%；上海 7460/8% → 7546–37731×10%；天津 8% → 8.5%+大额 21.67；南京/苏州 4879/8% → 5025×8%+10/5；济南 8% → 4573×7%+10 或 9%；合肥 8% → 4354×6%；西宁 8% → 5333×10%/8%；银川 8% → 5023–25113×10%+13；太原 8% → 4244×9%/10%；乌鲁木齐 8% → 5246×9%/11%；哈尔滨 8% → 7705×9.5%；石家庄 8% → 5955.25×6.5%；福州 8% → 4579×10%；长沙 4361/8% → 4106×8.7%+15；海口 8% → 8188×4.85%+14.74；贵阳 8% → 7376.75×3.4%/4.4%；昆明 8% → 7339×7%/5.2%+45.03；兰州 8% → 7338×5.4%；南昌 8% → 7912×8.8%；沈阳 8% → 8076×6%；长春 8% → 6209.65，按官方月缴 589.49/388.94 折算；拉萨 8% → 7172.4×10%+21.52；南宁 8% → 4204.8×8%。
- 34 城 `verified` 仍全部 `false`；`lastCheckedAt` 统一 `2026-11-20`；`public/knowledge/kb.json` 重导出 409 条（policy 17 / guide 26 / reality 23 / source 343）。

### Tests

- 新增 4 条医保分档用例：成都单建按 7831、成都含生育 10.3%、长沙 4106×8.7%+15、济南 9% 档覆盖全局 10 元。
- `dataQuality` 石家庄用例改为临时降 `medical` 置信度，只验证“来源置信度→缺失清单”映射，不再依赖真实占位。
- `rulesGate` 医保允许 `baseMax == baseMin`，养老仍要求严格递增。
- 单测 1,172 → 1,176。

### Docs

- 新增 `docs/DATA-VERIFICATION-MEDICAL-2026-11-20.md`：34 城基数/费率/月缴全量记录、26 城修正清单、未解决口径（西安、郑州、武汉、呼和浩特、乌鲁木齐、石家庄、北京）与逐城官方链接。

## [3.8.4] — 2026-11-20

最低工资字段收口：34 城全部升为 `official`，不再保留全国 2,000 元占位。

### Changed

- 剩余 21 城最低工资改为省级政府现行文件：北京 2,540/27.7、天津 2,510/26.6、上海 2,740/25、南京 2,660/25、苏州 2,660/25、杭州 2,660/25、济南 2,400/24、福州 2,195/23、南昌 2,240/22.4、长沙 2,200/22、长春 2,230/22、哈尔滨 2,270/21、沈阳 2,230/22、呼和浩特 2,380/23.5、石家庄 2,380/24、太原 2,350/25.3、贵阳 2,130/22.4、昆明 2,270/22、拉萨 2,360/23、兰州 2,200/22、乌鲁木齐 2,270/22.7。
- 修正三条错误占位：上海小时 26 → 25；北京小时 26.4 → 27.7；天津小时 24.4 → 26.6。
- 福州按实际适用档写入 2,195/23（福建第二档），不套用仅厦门执行的第一档 2,265/23.5。
- 21 城 `sources.minimumWage` 补齐标题、文号、发布机构、URL、执行日期、核对日期与适用区县；北京、乌鲁木齐官方页未单列文号，`docNo` 留空。
- `lastCheckedAt` 统一为 `2026-11-20`，重新导出 `public/knowledge/kb.json`。

### Unchanged

- `benefit.medical` 的基数与费率、`retirement.benefitBaseMonthly`、`sources.pensionRate` 维持原置信度；34 城 `verified` 仍为 `false`。
- 应用代码、依赖和界面不动。

### Data

- 来源条目仍为 309 条：official 127 → 148（47.9%）、derived 40 不变、unverified 142 → 121、超 365 天 0。
- `minimumWage`：34/34 城 `official`，本轮新增 21 城。
- 哈尔滨写当前有效的 2,270/21，并在 note 标明 2026-12-01 起新标准 2,350/23（黑政规〔2026〕2号），避免提前替换尚未生效的值。

### Docs

- `docs/DATA-VERIFICATION-MINWAGE-2026-11-20.md` 从 5 城扩为 34 城全量记录，含逐城适用档、文号、执行日期与原文链接。
- `docs/ENGINEERING.md`、`ROADMAP.md`、`docs/POSITIONING.md`、`docs/AUDIT-2026-11-19.md` 同步版本与统计。

### Tests

- 修正三处因数据变化失效的测试假设：广东一类小时标准断言限定到广东省；石家庄覆盖测试改为 `medical` 未核验、`minimumWage` 已 official；长春 `NAlert` 回归改为临时把 `minimumWage` 降为 unverified，避免最低工资 official 后提示不再出现。
- 把 `typecheck:test` 纳入 `npm run check`，避免测试文件类型错误只在 CI 暴露。
- `npm run check`：61 文件 / 1,172 单测通过；`build`、`doctor`、`freshness:check`、`kb:check` 全绿；E2E 120 条通过（1 条移动端用例首跑超时、重试通过）。

## [3.8.3] — 2026-11-20

5 城最低工资从全国量级占位值换成省级政府现行文件，给权益评级一个可信锚点。

### Changed

- 海口 2,250 元/月、20.0 元/小时，依据 琼人社规〔2025〕7号，2025-12-01 起；合肥 2,320 元/月、23 元/小时，依据 皖政办秘〔2025〕32号，2025-09-01 起；南宁 2,200 元/月、22.4 元/小时，依据 桂政发〔2025〕16号，2025-07-01 起；西宁 2,080 元/月、20 元/小时，依据 青政〔2025〕11号，2025-05-01 起；银川 2,350 元/月、23 元/小时，依据 宁政规发〔2026〕2号，2026-11-01 起。
- 5 城 `sources.minimumWage` 升为 `official`，补齐标题、文号、发布机构、URL、执行日期、核对日期和适用地区说明。
- `lastCheckedAt` 统一为 `2026-11-20`，重新导出 `public/knowledge/kb.json`。

### Unchanged

- `benefit.medical` 的基数与费率、`retirement.benefitBaseMonthly`、`sources.pensionRate` 维持原置信度；5 城 `verified` 仍为 `false`。
- 应用代码、依赖和界面不动；其余 29 城规则不动。

### Data

- 来源条目仍为 309 条：official 122 → 127（41.1%）、derived 40 不变、unverified 147 → 142、超 365 天 0。
- `minimumWage` 字段：13 城 official / 21 城 unverified；本轮只覆盖海口、合肥、南宁、西宁、银川 5 城。

### Docs

- 新增 `docs/DATA-VERIFICATION-MINWAGE-2026-11-20.md`，逐城记录月/小时标准、文号、执行日期、适用地区与原文链接。
- `docs/ENGINEERING.md`、`ROADMAP.md`、`docs/POSITIONING.md`、`docs/AUDIT-2026-11-19.md` 同步版本与统计。

### Tests

- `npm run check`：61 文件 / 1,172 单测通过；`build`、`doctor`、`freshness:check`、`kb:check` 全绿；E2E 120 条通过。

## [3.8.2] — 2026-11-20

剩余 15 城 2026 年养老缴费基数补齐，20 个原本 `pension` 待核验的城市全部清零。

### Changed

- 海口 4,952.4 / 24,762；合肥 4,354 / 21,772；呼和浩特 5,058 / 25,290；兰州 4,526 / 22,626；拉萨 7,172.4 / 35,862；南宁 4,204.8 / 21,024；沈阳 4,533 / 22,665；石家庄 4,076 / 20,382；太原 4,244 / 21,219；乌鲁木齐 5,246 / 26,231；西宁 5,333 / 26,664；银川 5,023 / 25,113。以上 12 城官方通知直接写明上下限，`sources.pension` 升为 `official`。
- 长春 4,488.9 / 22,444.5、贵阳 4,426.05 / 22,130.25、哈尔滨 4,623 / 23,115：官方原文只公布全口径年平均工资（89,778 / 88,521 / 92,460 元），上下限按国家统一 60%/300% 口径计算，`sources.pension` 标为 `derived`，note 写明计算过程，不冒充 `official`。
- 文号能确认的全部写入；乌鲁木齐官方页未单列文号、`docNo` 留空；石家庄采用遵化市政府对省文件的全文转载，未找到省人社厅原始页。
- 15 城 `lastCheckedAt` 统一为 `2026-11-20`，重新导出 `public/knowledge/kb.json`。

### Unchanged

- `benefit.medical`、`minimumWage`、`retirement.benefitBaseMonthly`、`sources.pensionRate` 维持原置信度；15 城 `verified` 仍为 `false`。
- 应用代码、依赖和界面不动；其余 19 城规则不动。

### Data

- 来源条目仍为 309 条：official 110 → 122（39.5%）、derived 37 → 40、unverified 162 → 147、超 365 天 0。
- 20 个原 `pension` 待核验城市全部处理完毕：17 城 `official`，3 城 `derived`；`pension` 字段不再有 `unverified`。

### Docs

- `docs/DATA-VERIFICATION-2026-11-20.md` 扩为 20 城记录，逐城写明数值、文号、执行时间、原文链接与置信度。
- `docs/ENGINEERING.md`、`ROADMAP.md`、`docs/POSITIONING.md`、`docs/AUDIT-2026-11-19.md` 同步版本与统计。

### Tests

- `npm run check`：61 文件 / 1,172 单测通过；`build`、`doctor`、`freshness:check`、`kb:check` 全绿；E2E 120 条通过。

## [3.8.1] — 2026-11-20

首批 5 城 2026 年养老缴费基数从占位值换成官方原文，数据口径不动别的字段。

### Changed

- 上海 `benefit.pension` 改为 7,546 / 37,731；济南 4,573 / 22,863；福州 4,579 / 22,893；南昌 3,990 / 19,947；昆明 4,403 / 22,017。
- 5 城 `sources.pension` 升为 `official`，补齐标题、发布机构、URL、执行日期和核对日期；济南、福州写入可确认的文号，上海、南昌、昆明官方页面未单列文号，`docNo` 留空，不用第三方转述补造。
- `lastCheckedAt` 统一为 `2026-11-20`，重新导出 `public/knowledge/kb.json`。

### Unchanged

- `benefit.medical`、`minimumWage`、`retirement.benefitBaseMonthly`、`sources.pensionRate` 维持原置信度；5 城 `verified` 仍为 `false`，因为城市级标志要求全部来源为官方。
- 应用代码、依赖和界面不动；其余 29 城规则不动。

### Docs

- 新增 `docs/DATA-VERIFICATION-2026-11-20.md`，逐城记录数值、文号、执行日期、原文链接与未改字段。
- `docs/ENGINEERING.md` 与 `docs/AUDIT-2026-11-19.md` 更新来源统计：官方 105 → 110，待核验 167 → 162。

### Tests

- `npm run check`：61 文件 / 1,172 单测通过；`build`、`doctor`、`freshness:check`、`kb:check` 全绿。数据定向测试 35 条通过。

## [3.8.0] — 2026-11-20

把七类高频办事场景做成不依赖 AI 的现成清单：打开就能看到先办哪件，能整张加入我的清单，也能导出/打印带走。

### Added

- `src/data/rights/templates.ts`：入职 7 天、离职交接、工伤 30 天、失业金、生育津贴、退休办理、欠薪取证七类模板。每类用显式 `itemIds` 定顺序，第一条就是最该先做的动作；条目不足 3 条时才用同身份/情境兜底，不硬凑。
- 向导顶部改为 7 个模板入口；结果页显示模板名、用途和一条交接/取证提醒。
- 结果页新增「全部加入我的清单」「导出这张清单」「打印」；导出/打印标题使用模板名，不再一律写“我的办事清单”。
- `docs/CONTENT-REVIEW.md`：每周新条目收集、每月链接/新鲜度检查、每季度政策复核、每年归档；新增条目的来源、置信度、审稿签收和模板顺序检查。
- `CONTRIBUTING.md` 增加“新增权益条目”流程；README 中英文文档索引补上内容复核入口。

### Changed

- `useRightsChecklistStore.saveMany()`：一张模板的条目一次加入，已收藏的不重复切换。
- `buildChecklistText()` / `buildChecklistHtml()` 增加可选标题参数；不传时仍是“我的办事清单”，旧调用不受影响。

### Tests

- 新增 `tests/rightsTemplates.spec.ts` 10 条：7 个模板、条目存在、3–7 条、无重复、第一条有动作、模板顺序不依赖 priority。
- 向导/清单/导出测试补 3 条；E2E 增加七模板批量加入与导出回归（桌面 + 移动）。
## [3.7.6] — 2026-11-20

把 Cargo 侧一条无兼容修复的 `glib` 安全告警记录下来，并停掉反复失败的 Dependabot security update。

### Changed

- `docs/SECURITY-EXCEPTIONS.md` 新增 `glib 0.18.5`（GHSA-wrw7-89jp-8q8g，medium）例外：说明依赖链、不可达路径、为什么 `0.20.0` 无法与 `tao 0.37` 的 `gtk 0.18` 共存，以及上游升级后的复查条件。
- GitHub 三个仓库的该条 Dependabot 告警标记为 `tolerable_risk`；告警保留可查，不再每次 push 触发一个注定失败的 security update job。

### Fixed

- 移动端参数栏底部留白从 16px 增至 40px，重置按钮不再贴着视口底边；E2E 先滚到参数栏底部再点重置，避免 CI 较矮视口下点击点被 `.ps-foot` 挡住。

### Tests

- 本地 `CI=1` 全量 E2E：8 文件 / 118 条通过；60 文件 / 1,159 单测沿用 3.7.5 基线。未改依赖版本或政策数据。

## [3.7.5] — 2026-11-20

修掉 GitHub Actions 上浏览器冒烟测试起不来的问题：Playwright 等 preview，preview 却只绑在
IPv6 的 localhost 上。现在显式绑定 127.0.0.1，CI 与本地用同一套地址。

### Fixed

- `vite.config.ts` 的 `preview.host` 固定为 `127.0.0.1`；`playwright.config.ts` 启动 preview 时也传 `--host 127.0.0.1`，避免 runner 上 `localhost` 解析到 `::1`、Playwright 连 IPv4 一直等到 120 秒超时。
- `npm run test:e2e` 在 CI 模式下全量 118 条通过；`Typecheck, test, build` 与 `Browser smoke test` 两条 required checks 都具备可执行路径。

### Tests

- 本地按 `CI=1` 跑完整 E2E：8 文件 / 118 条全部通过（3.5 分钟）。
- `npm run test:e2e` 仍先构建再跑 preview；没有新增依赖，没有改应用逻辑与政策数据。

## [3.7.4] — 2026-11-20

把仓库的对外展示和日常维护收干净：README 重写，五个托管平台统一同步。

### Changed

- `README.md` / `README.zh-CN.md` 改为英文主文档 + 中文可切换链接；删掉版本流水账、测试数量徽章和重复宣传，只保留用途、入口、数据口径、隐私、开发与文档索引。
- `package.json` 描述改成一句话办事平台口径，不再强调“收入精算工具”。
- 五个平台统一为同一条 `main` 历史、同一套 README、同一份仓库介绍与标签；旧分支清理，旧 main 用归档 tag 保留。
- GitHub 仓库开启 auto-merge、合并后删源分支、更新分支；新增 `dependabot-auto-merge.yml`，只自动合并开发依赖的 minor/patch。

### Tests

- `npm run doctor` 已适配精简 README：不再要求写死测试数量或覆盖率百分比，改为检查两版都说明 `official` / `derived` / `unverified`。
- 应用与政策数据未变；沿用 3.7.3 的 60 文件 / 1,159 单测、8 文件 / 118 E2E 基线。

## [3.7.3] — 2026-11-20

月度新鲜度失败不再只在 Actions 里红着：自动开 issue，已有 issue 就追加评论。

### Added

- `.github/workflows/freshness.yml` 增加 `issues: write`；检查失败时把输出写入 `freshness-report.txt`，用 `actions/github-script@v7` 创建标题为「[数据新鲜度] 34 城有来源超过 365 天」的 issue。
- 已有同名 open issue 时追加评论，不重复开新 issue；正文带报告尾部 50k 和本次 run 链接，读不到报告时明确提示查看 job 日志。

### Changed

- 检查步骤改用 `set -o pipefail` + `tee`：失败仍然让 job 失败，同时留下完整报告，不会为了拿输出把失败吞掉。

### Tests

- workflow YAML 解析通过，内联 JS `node --check` 通过；`npm run freshness:check` 通过。
- 未改应用代码或政策数据；60 文件 / 1,159 单测、8 文件 / 118 E2E 沿用 3.7.2 全绿基线。

## [3.7.2] — 2026-11-20

数据新鲜度从页面提示升级成可执行门禁：超过 365 天未复核就失败。

### Added

- `npm run freshness:check`：读 34 城规则文件，检查城市是否齐全、JSON 是否可读、`confidence` 是否合法、`retrievedAt` 是否可解析，以及是否有来源超过 365 天。
- 支持 `--now=YYYY-MM-DD`，用于本地复现和 CI 定时检查；输出按城市 + 字段列出超期来源，最多打印 20 条。
- `.github/workflows/freshness.yml`：每月 1 日 09:00（北京）自动跑一次，也可手动触发。
- `npm run check` 和主 CI 都加入 `freshness:check`；现有 `doctor`、测试和构建不重复扫描。

### Changed

- 检查只读 `public/rules/*.json`，不改金额、文号、置信度或日期；缺规则、坏日期和超期都直接失败，不把“没读到”当 0。
- 页面上的 34 城总览仍是查看视图；CI 是门禁视图，两者共用同一套 `summarizeSourceFreshness` / `summarizeCityFreshness` 规则。

### Tests

- 当前 34 / 34 城、309 项参数：官方 105 / 推算 37 / 待核验 167 / 超 365 天 0，检查通过。
- 用 `--now=2027-11-20` 复现：309 项全部判为超期，退出码 1，确认失败路径生效。
- 全量单测 60 文件 / 1,159 条、E2E 8 文件 / 118 条保持全绿；没有新增页面或政策数据。

## [3.7.1] — 2026-11-20

数据溯源页从「本城摘要」扩成「34 城总览」：先看哪里缺来源，再切到具体城市。

### Added

- `/policy?tab=sources` 新增 34 城数据新鲜度总览：已读取城市数、参数总数、官方 / 推算 / 待核验数量、超过 12 个月未复核数量；明细按城市列出官方、推算、待核验、最早登记日期和超期数量。
- 「切到此城」只切换当前测算城市，下面的「本城数据状态」随之刷新；不新增导航，不复制一套计算页。
- 34 城明细默认收在原生 `<details>` 里，避免一进政策页就看到 34 行；移动端按单行可换行布局。

### Changed

- 只汇总成功读取的规则文件；读取失败的城市单独列出并提示重试，**不用 0 值冒充已核对**。
- 总览按城市注册表顺序展示，不按金额或覆盖率排序；不新增金额、文号或官方链接。
- 本城逐条溯源、四组政策页签、知识库和「我的清单」均未改。

### Tests

- `tests/sourceFreshness.spec.ts` 新增 2 条：成功城市汇总、失败城市单列且不补 0；空规则与非法日期不产生假行。
- `e2e/rights-navigation.spec.ts` 在原有数据溯源用例内断言「已读取 34 / 34 城」、展开后 34 行、当前城市标记，E2E 用例数不变。

## [3.7.0] — 2026-11-20

企业职工不再套用骑手按单模型：有工资条的，直接按工资条算到手。

### Added

- `/employee` 企业职工工资条页：填税前月薪、个人五险一金合计、专项附加扣除/月，按年度综合所得口径算月到手、月均个税、年度个税、年度到手、年应纳税所得额和有效税率。
- `src/domain/tax/wage.ts` 的 `calcWageAnnual`：只做年度工资薪金个税，输入全部为分；年度应纳税所得额先扣个人五险一金、专项附加扣除和 6 万元基本减除，再套税率表。
- `src/application/employee/EmployeePayService.ts`：负责元/分边界、输入校验和“个人五险一金超过税前工资”标记；不推断企业缴费比例，不补地方社保费率。
- `/dashboard` 口径声明增加“有工资条的，直接按工资条算到手”入口。

### Changed

- `/employee` 隐藏骑手参数侧栏和移动端菜单按钮，页面只保留工资条三项输入；不新增顶级导航，四入口不变。
- 结果卡明确“月到手 = 年度税后 ÷ 12，公司每月实际预扣可能前低后高”，并声明不含年终奖、加班费、报销、补贴和单位缴费。
- 个人五险一金填 0 时提示结果会偏高；超过税前工资时提示核对工资条，不输出“正常月份”的假结论。

### Tests

- 新增 `tests/wageTax.spec.ts` 4 条：正常月薪、低于基本减除、专项附加扣除与超额扣款、非法输入。
- 新增 `tests/employeePay.spec.ts` 2 条：元/分不重复换算与超额扣款标记。
- `e2e/features.spec.ts` 新增企业职工用例，桌面和移动端都断言无 `#params-sidebar`、月到手 `¥8,810.00`、个人五险一金明细和返回总览链接。
- 既有“参数导出后可重新导入且数值不变”在移动端改为先 `scrollIntoViewIfNeeded()` 再点击，避免侧栏独立滚动容器的自动滚动停在 `.ps-foot`。

## [3.6.11] — 2026-11-20

算一算页先说明口径，政策溯源页先说明数据新不新。

### Added

- `/dashboard` 增加常驻口径声明：当前只支持灵活就业 / 平台按单计价；企业职工、城乡居民的工资条和单位缴费口径不同，不能直接套用。
- `/policy?tab=sources` 增加本城数据新鲜度摘要：参数总数、已核官方 / 推算口径 / 待核验数量、最早登记/核对日期、超过 12 个月未复核数量，以及待核验字段名。
- `src/utils/sourceFreshness.ts`：只读 `rule.sources` 计算摘要；非法日期不算过期，空规则返回零值。

### Changed

- 待核验字段仍按原样显示，不在 UI 里补数值、不改置信度，也不把推算口径说成官方。
- 口径声明和数据摘要都只陈述边界，不新增第七个入口或独立页面。

### Tests

- 新增 `tests/sourceFreshness.spec.ts` 2 条；E2E 在总览断言口径声明、在政策页断言本城数据状态，用例数不变。

## [3.6.10] — 2026-11-20

点「问 AI 材料/流程」不再弹出空面板：自动带入当前城市、第 1 件事和时限，预填一条可发送的问题。

### Added

- `src/utils/rightsAiPrompt.ts`：把城市、身份、情境、第 1 件标题与条目时限拼成一条问题；只负责措辞，不补政策事实。
- 问题明确要求 AI 写材料、线上/线下入口、时限、常见坑，并注明“金额、文号、电话或链接不确定就以当地最新公布为准，不要编”。
- `ChatAssistant` 打开面板后把问题写进输入框并聚焦；面板顶部显示“已带入当前清单，确认后点发送；可先改”，发送按钮补 `aria-label`。

### Changed

- `RightsWizard` 的 `ask-ai` 事件从无参数改为携带一条 prompt；`RightsStartView` 只做事件转发。
- 仍只有一个 AI 面板、一个悬浮入口；没有自动发送、没有新增第二个对话状态。

### Tests

- 向导挂载测试断言 prompt 含城市与第 1 件；AI 面板测试断言预填、聚焦；E2E 一键清单用例断言问题已带入。

## [3.6.9] — 2026-11-20

清单结果页补上“接下来”三个动作：算一算、问 AI、查政策原文。

### Added

- `RightsWizard` 结果页新增 `接下来：` 一行：`算一算到手多少` → `/dashboard`、`问 AI 材料/流程` → 打开现有 AI 面板、`查政策原文` → `/policy`。
- `ChatAssistant` 监听 `app:open-ai` 事件；办事页通过事件打开同一个面板，不复制悬浮按钮或第二套对话状态。
- 父页面 `RightsStartView` 只负责路由和事件转发，向导不直接依赖 router。

### Changed

- 保留四入口和 3–7 条结果清单；三个动作只在结果页出现，生成前不占位。
- 版本 3.6.9，PATCH；不改政策金额、文号、官方链接和计算口径。

### Tests

- 向导挂载测试新增 `calc` / `ask-ai` / `policy` 三个 emit 断言；E2E 一键清单用例新增打开 AI 面板断言。

## [3.6.8] — 2026-11-20

结果页不再把 3–7 张卡平铺；第 1 件高亮并标「先办这个」，其余按顺序编号。

### Changed

- `RightsItemCard` 新增可选 `rank`；向导结果按 `result` 原顺序传入 `1…n`，不重新排序、不改推荐逻辑。
- 第 1 件卡片使用品牌色边框并显示「第 1 件 · 先办这个」；后续卡片显示「第 2 件」「第 3 件」。
- 结果页文案从「先做前 3 条」改为「先办第 1 件，其余按顺序来；不用一次全做完」，减少一次面对 7 条的压力。
- 其他列表（`/start` 全部条目）不传 `rank`，视觉和契约不变。

### Tests

- `tests/rightsWizard.mount.spec.ts` 与 E2E 一键清单用例增加第 1 件/第 2 件断言。

## [3.6.7] — 2026-11-20

三步向导首步加「常见情况一键清单」：不选城市、身份、情境，点一个常见处境就直接出 3–7 条。

### Added

- **4 个一键入口**：刚入职 / 刚离职 / 换城市 / 被欠薪辞退；用当前测算城市作为参保地，直接生成清单。
- **`quickStart()`**：复用原有 `getRightsForSituation`，不另造一套推荐逻辑；「刚入职」按新毕业生身份过滤，其余按「不确定」给全量框架。
- **结果标题**：身份为「不确定」时不再显示「不确定 · …」，只显示情境，减少噪音。

### Changed

- 一键入口只在向导第 1 步显示；用户已经进入第 2/3 步时自动隐藏，避免和情境选项重名。
- 三步向导全部保留；一键只是快捷方式，不放宽身份/城市选择，也不改计算口径。

### Tests

- `tests/rightsWizard.mount.spec.ts` 增加“一键直达”挂载测试；E2E 增加一键出清单断言。

## [3.6.6] — 2026-11-19

目录补到 60 条；「我的清单」不再只是屏幕上的勾选，能导出、打印，并在打开时先提醒时限。

### Added

- **17 条 L1 补位权益**：未签书面合同、加班费、试用期、辞职/被迫解除、病假/医疗期、产假/陪产假、社保缴费记录、医保个人账户、劳动监察、劳动仲裁、法律援助、工时/休息休假、社保卡、公共就业服务、高校毕业生补贴、社保补缴、遗属待遇。
- **`src/utils/checklistExport.ts`**：纯文本与打印 HTML 的单一构建函数；HTML 对用户可见文本做转义，打印页自带 `@media print`。
- **「我的清单」导出/打印**：`导出清单` 下载 `没钱-我的清单-YYYY-MM-DD.txt`；`打印清单` 打开可另存 PDF 的打印页。导出的文件不含身份证、工资、城市信息。
- **截止项置顶**：清单顶部显示未办结、带 `deadline` 的条目；这是打开页面时的本机提示，不做系统推送、不申请通知权限。

### Changed

- `RIGHTS_CATALOG` 从 43 条扩到 60 条：23 条手册迁移 + 20 条既有新增 + 17 条 L1；仍保持 30 条 L2，不把 L1 冒充“拿来就能办”。
- `/start` 首屏事实自动显示 60 条；`/start?entry=benefits` 等入口列表自动纳入新条目。
- 版本三处同步到 **3.6.6**；不改政策数字、链接和计算口径。

### Tests

- 新增 `tests/checklistExport.spec.ts` 4 项；`tests/rightsCatalog.spec.ts` 增加 60 条/L1 补位契约；E2E 清单持久化用例增加 txt 下载断言。

## [3.6.5] — 2026-11-19

省市办事入口只走一个解析器，前端不再各拼一套判断；视觉层只抽三个真正重复的小原子。

### Changed

- **新增 `resolveServiceChannel(city)`**：10 个深核城市返回市级四类官网；其余已知省份回退省级；未知城市返回 `null`，不默认当成广东。
- **向导 / 城市入口卡 / 政策页**：统一使用这一解析结果；省级公积金没有直达链接时显示说明和 `12329`，不编死链。
- **省级回退**：`CityServiceLinks` 现在也展示省级四类卡，非深核城市不再只有一段文字。
- **视觉原子**：`.surface-card`、`.stack-sm`、`.link-brand` 三个全局工具类落地，不引入新 UI 框架。
- 版本三处同步到 **3.6.5**；不改政策数字、链接和计算口径。

## [3.6.4] — 2026-11-19

手册详情只维护一份：`/start` 的展开详情不再自己渲染一套步骤，直接复用 `/policy` 的手册卡。

### Changed

- **`RightsItemCard`**：迁移条目按 `guideId` 找回 `GuideItem`，展开详情渲染 `GuideCard`。
- **`/policy`**：民生手册仍用同一张 `GuideCard`；正文只在 `livingGuide.ts`。
- **非手册条目**：保留原有详情块，不强行套手册组件。
- **契约**：新增测试，防止 `RightsItemCard` 再手写第二套手册正文。
- 版本三处同步到 **3.6.4**；纯展示层去重，不改政策数字、链接和计算口径。

## [3.6.3] — 2026-11-19

政策页从八个数据页签压成四个用户页签，内容一块都没删。

### Changed

- **政策原文**：国家级、地方政策、本省核查清单三块合到一组。
- **数据溯源**：本城参数逐条出处保持独立。
- **现实与救济**：现实口径与权益救济合到一组。
- **手册与知识库**：民生手册与本地知识库/导出合到一组。
- **旧深链**：`?tab=national`、`guangdong`、`province`、`manual`、`kb`、`relief` 仍能打开对应组。
- 版本三处同步到 **3.6.3**；只调信息架构，不改政策数字、链接和计算口径。

## [3.6.2] — 2026-11-19

首页归位：办事入口只留一个默认首页，总览页不再复制第二套四入口。

### Changed

- **根路径**：`/` 从 `/dashboard` 改为 `/start`；品牌点击也回到 `/start`。
- **总览页**：删除重复的四入口卡，只保留一句“办事入口在另一页”，页面职责收窄为「算一算总览」。
- **办事页**：四个页签保持一屏可见；选中入口后显示一句说明，避免只有标题没有引导。
- **清理**：删除已无引用的 `RightsEntryGrid.vue`。
- 版本三处同步到 **3.6.2**；纯首页/UI 调整，按 PATCH 走。

### Not yet

- `/policy` 八页签压缩、民生手册单一来源、省市入口统一解析仍在 3.7.0。

## [3.6.1] — 2026-11-19

前端去重基线：不改页面行为，只把两处复制逻辑收成单一来源。

### Changed

- **四入口元数据**：`src/data/rights/entries.ts` 成为标题、序号、描述的唯一来源；`/start` 不再内联一份。
- **页签 URL 同步**：新增 `src/composables/useTabQuery.ts`，`/scenario`、`/planning`、`/policy` 共用同一套 `?tab=` 读写规则。
- **计划**：新增 `docs/FRONTEND-CONSOLIDATION.md`，记录下一步 P1 合并顺序（首页归位、民生手册单一来源、`/policy` 八页签压成四组）、明确不合并清单与移动端约束。
- 版本三处同步到 **3.6.1**；这是纯去重/小修，按 PATCH 走。

### Not yet

- `/start` 作为唯一办事首页、`/dashboard` 收窄、`/policy` 页签重排、省市入口统一解析仍在 3.7.0；本版不改变现有路由与首屏。

## [3.6.0] — 2026-11-19

P1 内容深度：把「知道有这件事」推进到「拿着材料能去办」，并把 10 个城市的四类入口摊开。

### Added

- **权益目录扩到 43 条**：23 条民生手册迁移 + 20 条新增高频权益；其中 **30 条 L2 可办**（10 条手册条目补材料/时限升级 + 20 条新增），13 条保留 L1 知道。
- **新增 11 条可执行权益**：社保转移、医保手工报销、公积金贷款资格、职业技能提升补贴、合同到期不续签补偿、职业病诊断、失业登记、生育医疗费报销、个税年度汇算、灵活就业登记、养老金领取资格认证。
- **10 城深核**：`src/data/cityChannels.ts` 收录北京/上海/广州/深圳/成都/重庆/武汉/西安/郑州/杭州，每城社保、医保、公积金、就业四类官方入口；只放官网首页/栏目页，标 `lastVerified`，未收录城市回退省级入口。
- **本地入口卡**：向导结果出现「本地官方入口」，四类官网一次摊开，标注站内路径与 12333/12393/12329 热线；不写城市级金额。
- **测试**：新增 `tests/cityChannels.spec.ts`（6 项）；`rightsCatalog.spec.ts` 把 9 条 L2 门禁改为 30 条，并增加 10 条手册升级断言；E2E 新增北京四类本地入口用例。

### Changed

- **L2 优先排序**：向导先给能直接照办的条目，L1 只做“知道有这件事”的兜底。
- **首屏事实**：`/start` 首屏显示「43 条权益 · 30 条可办清单 · 10 城本地入口已核验」；「我能拿什么」展示完整 20 条权益清单。
- **版本三处同步到 3.6.0**（`package.json` / `tauri.conf.json` / `Cargo.toml`）；这是 P1 里程碑，按 MINOR 走，不是日常小推送。
- README / ROADMAP / POSITIONING / REALITY / ENGINEERING / DEPLOYMENT / AUDIT 同步 30 条 L2、10 城与测试基线。

### Not yet

- 60+ 条 L1 覆盖、清单导出/打印、截止提醒、六段导航完全重排、计算模型按身份分流仍在 3.7.0。
- 城市入口只到官网首页/栏目页；具体办件入口由站内导航承接，不冒充“深链已核”。

## [3.5.1] — 2026-11-19

P1 第一刀：清单能留下来，条目能从“知道”展开到“照着办”。版本按 PATCH 走，不占用 MINOR。

### Added

- **我的清单**：条目可「加入清单 / 标记已办 / 清空已办状态」，保存在本机 `nomoney_rights_checklist_v1`；不保存城市、身份、工资，不上传，不需要账号。
- **清单进度**：`/start` 顶部显示已办/总数与进度条，刷新后仍在；空清单不显示。
- **L2 条目详情**：条目卡可展开完整步骤、材料、还能拿什么、依据与核验时间；新增 9 条高频权益标为 **L2 可办**，其余 23 条明确标 **L1 知道**，不冒充“拿来就能办”。
- **测试**：新增 `tests/rightsChecklist.spec.ts`（5 项）；`rightsCatalog.spec.ts` 增加 L1/L2 门禁；E2E 增加“加入清单→刷新→标记已办”跨刷新用例。

### Changed

- 版本三处同步到 **3.5.1**（`package.json` / `tauri.conf.json` / `Cargo.toml`）。
- README / ROADMAP / POSITIONING / REALITY / ENGINEERING / AUDIT 同步清单与 L1/L2 进度；当前为 **55 文件 / 1,125 单测**、**8 文件 / 108 E2E**。

### Not yet

- 30 条 L2 与 10 城深核仍在 3.6.0；本轮只把 9 条可执行权益做到 L2，其余保持 L1，不把“有步骤”当成“材料齐全”。

## [3.5.0] — 2026-11-19

权益导航 P0：平台从「收入测算工具」正式长出「办事入口」这一层。收入计算器保留，但不再占据首屏主线。

### Added

- **`/start` 办事入口**：四个入口「我该做什么 / 我能拿什么 / 社保医保怎么办 / 遇到麻烦怎么办」，首页首屏同步放四卡；导航新增「办事入口」。
- **3 步向导**：城市 → 身份/阶段 → 最近想解决的事，生成 3–7 条清单；不注册、不填身份证/工资，城市选择不改当前测算城市。
- **`RightsItem` 内容层**：现有 23 条民生手册全部迁移（保留 `guideId` 与官方链接），新增 9 条高频权益（公积金、生育津贴、高温津贴、灵活就业补贴、异地就医、退休办理、失业金、工伤认定、欠薪取证），共 32 条；每条含第一步、能拿什么、去哪办、时限、坑与核验时间。
- **内容纪律门禁**：`confidence=official` 必须有官方链接；新增条目不写具体金额；向导返回 3–7 条且不越出身份范围；四个入口各有内容。
- **组件测试与 E2E**：新增 `tests/rightsCatalog.spec.ts`、`tests/rightsWizard.mount.spec.ts`、`e2e/rights-navigation.spec.ts`；测试数 **54 文件 / 1,118 项**，E2E **8 文件 / 106 项**。

### Changed

- **对外定位统一为「中国劳动者权益导航与办事平台」**。`package.json` description、
  `index.html` 标题/描述/OG/Twitter、PWA manifest、`public/og-image.svg|png`、
  `README` 首屏、`AGENTS.md`、`ROADMAP.md`、`ARCHITECTURE.md`、MCP 工具描述与
  issue 模板全部改为权益导航口径；算钱明确为平台里的一个工具。OG 图不再出现
  演示金额或「权益评分」。
- **AI system prompt 改为权益导航办事助手**。旧版写死「面向灵活就业者（外卖骑手、网约车司机等）的决策助手」；新版先问城市/身份/要办的事，回答 1–3 条动作 + 第一步 + 官方入口 + 「以当地为准」，明确不编金额/文号/链接、不代办、不推荐贷款理财保险。
- **README 数据占比修正：38% → 34%**。309 条来源中 official 105 条（34.0%），
  与 `public/rules/*.json` 逐条统计一致；两处旧口径都已改。
- **子路径部署补齐 PWA/HTML 链路**。`VITE_BASE` 现在同时作用于 `base`、
  manifest `start_url`/`scope`、`navigateFallback`；`index.html` 的
  `canonical`/`apple-touch-icon`/`og:image` 改用 `%BASE_URL%`；
  `navigateFallbackDenylist` 去掉根路径锚定。
- **工程管理文档与门禁**：新增 `docs/ENGINEERING.md`（性能预算、加载策略、
  模块边界、发布清单、风险登记）、`src/engine/README.md`（旧引擎允许清单）、
  `tests/architecture.spec.ts`（domain/application/kernel/入口/旧引擎边界）；
  `doctor` 增加对外定位一致性与 README 数据一致性检查。
- **文档口径同步**：`ROADMAP.md` 从 2.x 重排到 3.4.1 → 3.5.0 权益导航 P0；
  `ARCHITECTURE.md` 改为 9 个视图、kernel 规则、旧引擎 deprecation；
  `docs/DEPLOYMENT.md` 更新为 dist 3.30 MB / assets 2.47 MB、API 示例版本 3.5.0；
  `CONTRIBUTING.md` 与 `docs/VERSIONING.md` 发布门禁加入 `verify:entrypoints` 与
  `doctor`；`docs/RESEARCH.md` 标注历史调研范围。

### Fixed

- **收入波动模型口径重构：以毛收入建模、输出净收入分位**。
  总览页此前把「月净收入」当作分布均值，再与固定成本比较：净收入恒为正，
  「收入不够覆盖成本的月份」永远统计为 0.0%，生存线指标形同虚设；
  应急储备建议又把固定成本同时计入「3 个月支出」和「最差月份缺口」，
  系统性高估（示例参数下 15,006 元 vs 正确口径 5,850 元）。
  现在模拟毛收入、逐月扣固定支出得到净收入分布，生存线按「毛收入 < 固定支出」判定，
  储备 = 3 个月固定支出 + 3 个月最差月份亏损补足。新增 5 项回归测试。
- **社保 vs 自助养老的领取年限错配**。`calcSelfFunded` 未显式传 `payoutYears`
  时固定按 60 岁（23 年）摊还，而社保侧按退休年龄算余命；50 岁退休时两侧
  差 7 年，自助方案的年领取额与现值被高估。现在 `compareSocialVsSelf`
  默认使用 `expectedPensionYears(retireAge)`，显式传参仍优先。新增 3 项测试。
- **方案对比「多跑2小时」在工时封顶后名不符实**。工时滑块上限为 14h，
  旧实现在 14h 时仍叫「多跑2小时」，实际一小时未加、甚至单量低于当前。
  现按 `按14小时产能校准` 如实命名。新增 2 项 store 回归测试。
- **0 天出勤被算出一个不存在的「有效时薪」**。旧实现用 `max(1, 工时)` 当分母，
  把 -1,950 元的净亏损除成「时薪 ¥-1,950.00」，再触发「低于最低工资」提示。
  无工时即无时薪，该提示已移除。新增 1 项测试。
- **峰时时段解析支持分钟内精度与跨零点**。旧实现只取 `HH` 前两位且 `end < start`
  直接记 0：`07:45-09:15` 被当成 2 小时，夜宵峰时 `22:00-02:00` 的补贴被静默抹掉。
  现在按分钟计算，跨零点视为次日，非法格式忽略。新增 4 项测试。
- **分享链接静默换口径**。链接白名单不含「我的计价/自选缴费基数」，
  但存在这些本地输入时分享后数字会与本人所见不同；现在复制时给出明确提示，
  不改动隐私白名单本身。

### Notes

- 测试数 1,088 → 1,102（新增 14 项回归），再加 5 项架构门禁，再加 P0 权益导航 11 项，当前 **54 文件 / 1,118 项**；E2E **8 文件 / 106 项**；
  `npm test`、`typecheck`、`verify`、`verify:reality`、`build`、`doctor` 全绿。

## 3.4.1 — 2026-11-08

发布收尾：安装包上传到 Release，README 给出一键下载入口。

### Added

- **Windows 安装包已上传到三个 GitHub Release**（v3.4.0 标签）：
  `NoMoney_3.4.0_x64-setup.exe`（NSIS，3.11MB）与
  `NoMoney_3.4.0_x64_zh-CN.msi`（MSI，4.08MB）。
  此前安装包只存在于本地 `src-tauri/target/`（被 gitignore 排除），
  删掉工作区就永久丢失；现在任何人可从 Releases 下载。
  文件大小与本地逐一核对一致（3184692 / 4177920 字节）。
- README 双语版补上直接下载链接与两个格式的适用场景
  （`setup.exe` 给普通用户，`.msi` 给企业批量部署）。

### Notes

- 安装包未做代码签名，Windows SmartScreen 首次运行会提示"未知发布者"。
  这是预期行为（无签名证书），不影响安装与使用。

## 3.4.0 — 2026-11-07

补齐对账文档里剩余的确定性项，并把数据缺口做成用户可见的页面。

### Added

- **数据核验对账页 `/audit`**：34 城 × 5 类政策字段的核验矩阵。
  绿色＝已核到官方原文，黄色＝占位待核实，一眼可辨。
  真实统计实测：官方覆盖 **38%**（64/170），**全核实城市 0/34**。
  页面还单列说明「平台计价为何永远无法官方化」——它是商业规则没有跨平台权威源，
  唯一可信做法是用户填入自己 APP 的真实单价。这是产品诚实承诺的可视化落地。
  从命令面板可直接到达（不占五主项导航）。
- **漏洞例外记录** `docs/SECURITY-EXCEPTIONS.md` + doctor 门禁。
  记录 deepmerge 传递依赖的三段式例外（影响评估/为何不修/复查触发条件），
  并验证 `dist/` 中不含该包。高危漏洞不允许记例外。
- **首屏 JS 预算门禁**：实测 406K gzip，预算 500K，超出即失败。

### Changed

- **vue-tsc 2.1 → 3.3.14**：大版本升级，类型检查零改动通过（1088 单测回归）。
- **vendor 分块细化**：`vendor-other` 424K 拆为 `vendor-util`(29.9K gzip)
  与 `vendor-misc`(117.6K gzip)，按"首屏是否需要"划分。
- `deepmerge` 加 `overrides` 尝试升级（确认 4.3.1 已是最新，advisory 无修复版本）。

### Testing

- 单测 1075 → **1088**
- E2E 92 → **100**（新增对账页 3 项 + a11y 覆盖 /audit）
- 三轮模拟用户确认：门禁全绿 → 对账页专项 → 全量回归
- doctor 检查项扩到 21 个文件 + 首屏预算 + 漏洞例外门禁

## 3.3.1 — 2026-11-07

落地执行收尾轮：竞品二轮深挖 + 全流程走查揪出的三处体验修复 + 文档时效性。

### Added

- **全局 `prefers-reduced-motion` 兜底**（`src/styles/global.css`）：
  AnimatedNumber/CommandPalette 等组件此前已各自处理，但 `animate-*`
  全局动画类与骨架屏 shimmer 没有兜底——系统开启"减少动态效果"后
  仍有不可关闭的动画。补齐后所有动画均可被系统设置关闭。
- `scripts/walkthrough.mjs`：用户视角全流程走查脚本（12 步截图，
  覆盖命令面板/各模块/分享/移动端/深色），供发版前人工复核。
- `docs/RESEARCH.md` 第二轮深挖：新增 6 个项目（Actual Budget/
  Firefly III/Pare/income-calc/MilkWind 养老金计算器/social-security-advisor），
  逐条核对吸收状态；总调研数 12 → 18。

### Fixed

- **分享链接复制无降级**（走查实测发现）：`ParamSidebar`/`FeedbackButton`
  直接裸调 `navigator.clipboard.writeText`，剪贴板权限被拒
  （http 局域网、老内核、无头环境）时只报错不降级。统一改走
  `copyText`（Clipboard API 失败自动回退 `execCommand`）。
- **ChartBox 双重 resize**：ResizeObserver 与 window resize 对同一次
  窗口变化各触发一次回调，改为 rAF 合并到下一帧。
- **AnimatedNumber 读屏噪音**：数字滚动对辅助技术是逐帧播报；
  容器加 `role="text"` + `aria-label`（最终值），中间帧 `aria-hidden`。
- README/README.zh-CN 时效漂移：桌面入口写死 2.4.0 安装包名、
  单测数 1041/1075、调研数 12 —— 全部更正并指向 Releases 页。

### 验证

- vue-tsc 全绿；全量单测 1088 通过；走查 12 步截图零控制台报错。

## 3.3.0 — 2026-11-07

数据可信度与 AI 隐私边界两块历史欠账（源自 2.1.0 接手分析切片 P2/P3），
外加一轮全量 debug。目标：把「可交付」补完整。

### Added

- **AI 出站脱敏开关**（`src/utils/redact.ts` + 设置面板）：启用后，
  月收入/净收入/时薪等精确金额在发送给第三方模型前替换为区间档位
  （月度量级按千元分档 ¥6,843.70 → ¥6000-6999；时薪按 5 元分档 ¥26.32 → ¥25-30），
  保住量级与相对关系、抹掉精确到分的颗粒度。默认关闭——脱敏会降低建议的数字精度，
  属于用户显式选择的隐私/效用取舍。5 项单测覆盖分档边界与替换完整性。
- **发送预览**（设置面板折叠面板）：展开即可看到「启用 AI 后到底会外发什么」——
  目标主机、模型、脱敏状态与完整 system prompt。预览与真实请求共用同一条
  构建管道（`buildSysPrompt`），保证**预览所见 = 实际所发**；
  endpoint 非法时预览如实标错，不给看似可用的目标。3 项单测含一致性断言。
- **规则数据快照与回滚**（`scripts/rules-snapshot.mjs`，切片 P2 落地）：
  34 城规则是唯一事实源，此前更新前没有任何本地安全点。现在：
  `npm run rules:snapshot` 生成快照 + sha256 manifest + latest 指针；
  `rules:verify` 检测改动/缺失/新增三类漂移（退出码 1，可进 CI）；
  `rules:rollback <city|all>` 单城或全量回滚（覆盖性操作须 `--yes` 确认，
  回滚后逐文件哈希校验）。4 项行为测试以真实子进程实跑 CLI 验证。
- doctor 关键文件清单 19 → 20 项（纳入快照工具）。

### Fixed

- **参数侧栏的规则提示整块不渲染**：`ParamSidebar.vue` 模板用了 `<n-alert>`，
  script 却没从 naive-ui 导入 `NAlert`——生产环境只在控制台告警，
  「本省参数未回溯官方原文」这个数据诚实性入口静默消失。
  补导入 + 真实挂载回归测试（修复前断言必红）。
- **分享链接静默丢失产能模型**：内核漏导出 `DEFAULT_CAPACITY`，
  esbuild 运行时拿到 undefined，`{...undefined}` 展开成空对象被编进分享 URL，
  对方打开后产能默认值悄然丢失。补内核统一出口 + 往返解码回归测试。
- **快照工具自身的一处设计缺陷**：`latest` 指针原在模块顶层急切解析，
  导致 `snapshot` 命令在没有历史快照时自己也跑不起来（先有鸡还是先有蛋）。
  改为 verify/rollback 按需解析。
- **依赖审计现状核实**：官方 registry 实跑 `npm audit` —— 0 critical/high，
  余 4 个 low（`vite-plugin-pwa → workbox-build → @rollup/plugin-node-resolve → deepmerge`
  原型污染链），修复需把 vite-plugin-pwa 降到 0.2.x（breaking），记录在案暂不动。
  此前接手分析记录的 8 项漏洞（happy-dom ≤20.14.6 链）已随 happy-dom 21 升级消除。

### Verified

- 单测 **1088**（1075 → 1088：脱敏 5 + 出站行为 3 + 快照工具 4 + 既有 1075 全绿）；
  `vue-tsc` 与 `typecheck:test` 通过；doctor 20 项全绿。

## 3.2.0 — 2026-11-07

三个新能力 + 一处架构改进，全部来自对 12 个同类项目的深度调研
（`docs/RESEARCH.md` 记录了「参考了谁、采纳了什么、为什么不采纳」）。

### Added

- **URL 方案分享**：侧边栏一键复制带参数的链接，发给同行/家人即可让对方
  看到一模一样的测算现场。URL-safe Base64（无 +/=，粘进微信不转义），
  默认参数下链接仅 814 字符；解码后走 `importParams` 的白名单夹取管道
  （分享链接是不可信输入）；消费后从地址栏移除 `s=`，刷新不重复应用；
  打开时显示「这是别人的参数」横幅。9 项编解码单测（篡改/截断/超长/白名单）
  + 2 项真实浏览器 E2E。
- **视图级错误边界**（`src/app/ViewOutlet.vue`）：此前任何一页渲染抛错都会
  触发全局 handler 整页白屏——违背「部分出错不影响整体」。现在错误只降级
  当前视图（保留侧边栏/导航/命令面板），提供重试与回总览出口。
  3 项单测含反证（正常子组件不误伤）。
- **容器化部署**：`Dockerfile`（web，nginx:1.27-alpine 运行时 <30MB，
  多阶段构建利用层缓存）、`docker/Dockerfile.api`（node:22-alpine，
  非 root + 只读文件系统 + 限流默认开启）、`docker-compose.yml`（web/api
  独立镜像——API 被打挂不连带网页）、`docker/nginx.conf`（SPA 回退 +
  分级缓存 + 安全头，与 docs/DEPLOYMENT.md 一致）。
- **README 演示动图**：命令面板切城 + KPI 滚动实拍（183KB，ffmpeg 双遍
  调色板压制），双语 README 顶部展示。
- `docs/RESEARCH.md`：12 个同类项目（Gigbox/FairFare/Gridwise/PolicyEngine/
  OpenFisca/HMRC/中文个税计算器等）的「采纳/不采纳/待做」对照表。

### Fixed

- **分享参数消费后不被移除**：vue-router 初始导航会等懒加载路由解析完，
  然后把它记录的初始地址（含 `?s=`）写回 history——`setTimeout` 双宏任务
  仍被覆盖（真实浏览器实测）。改为在 `router.isReady()` 后执行清理，
  这是 router 写回完成后的第一个确定性时机。

### Testing

- 单测 1063 → **1075**（分享 9 + 错误边界 3）
- E2E 88 → **92**（分享全链路 2 + 常规回归）
- doctor 检查文件清单扩到 19 项（容器/调研文档入位）

## 3.1.3 — 2026-11-07

修掉三个真实缺陷，并把 README 主次调整为英文优先。

### Fixed

- **API 与 MCP 对外报告的版本号是 `2.4.0`，而项目已到 3.1.2。**
  两处硬编码了版本字符串，`bump-version.mjs` 只管三个文件、管不到它们。
  `/health` 与 MCP `serverInfo` 都在对外撒谎。
  现在：`server/api.ts` / `mcp/server.ts` 从 `package.json` 读；
  前端通过 Vite `define` 注入 `__APP_VERSION__`；三处硬编码全部消除。
  `doctor` 新增「版本号无硬编码」检查，扫描 API/MCP/CLI/UI/store 五个文件，
  排除 OpenAPI 规范号这类技术标准版本。
- **总览 KPI 没有说明它显示的是「最优方案」而非左侧参数。**
  用户设 10h 却看到 12h 的钱（¥8,969.7 对应「多跑2小时」），
  会以为工具算错了。现在 KPI 上方明确标注方案名与强度
  （`多跑2小时 · 12h/天 · 45单/天 · 26天/月`），并提示当前方案见方案对比页。
- **移动端 4 个按钮高度只有 22px**，低于 WCAG 2.2 AA 的 24×24 要求
  （「在地图上选城市」「导出参数」「导入参数」「重置为默认参数」）。
  已抬到 32/36px。E2E 新增触控目标检查，实测从 4 个不达标降为 0。

### Changed

- **README 主次调整：英文为默认入口**（`README.md`），中文镜像为
  `README.zh-CN.md`。新增移动端与深色主题两张截图。

### Testing

- 单测 1063 保持
- E2E 84 → **88**（新增 KPI 归属标注、触控目标两项，桌面+移动各跑一遍）

## 3.1.2 — 2026-11-05

清理历史遗留，并纠正一处**错误的自我认知**。

### Fixed

- **`display-directive="show:lazy"` 的注释与测试描述了一个不存在的问题。**
  原注释称「默认 if 会在切页签时卸载组件，补偿面板重新挂载即把
  store.compensation 置空」。实测（真实浏览器 + 单测双向验证）证明：
  `calc()` 只由规则变更与用户输入触发，**不在 onMounted 里跑**，
  面板重挂载根本不会清空结果。改回 `if` 后金额依然保留。

  保留 `show:lazy` 的真正理由不是"防丢数据"，而是**省掉重复挂载表单与重算模型的开销**。
  注释已据实改写，避免后来者基于错误前提做决策。

- **源码正则假测试清理**：`tests/components/RightsView.tabs.mount.spec.ts`
  原先是 `readFileSync('src/views/RightsView.vue')` + 正则匹配属性字符串，
  改属性值就能通过、却验证不了任何运行时行为。重写为真实挂载断言
  （4 项：页签结构、顺序、切页签状态保留、跨视图重挂载状态保留）。
  并用「临时破坏 setCompensation → 2 项测试立即失败」反证过测试有效性。
- `tests/layoutOverlay.spec.ts` 的 `role="status"` 检查改为先真实挂载布局，
  再做静态契约断言（模板切换依赖 store 数据，该部分由 E2E 覆盖）。

### Changed

- **Dependabot 不再为 major 版本自动开 PR**（`.github/dependabot.yml`）。
  之前 vite 6→8、TypeScript 5→7、vue-router 4→5、actions 4→7 一次性开了
  9/9/10 个 PR，全挂在那里没人处理，分支越堆越多。
  现在 npm / cargo / actions 三类都限制 major，minor/patch 才自动提。
- 三个 GitHub 仓库的 28 个 Dependabot 分支与 PR 已全部关闭清理，现在各自只有 `main`。

### Testing

- 单测 1061 → **1063**
- E2E 84 保持全绿
- `doctor` 19 项全通过

## 3.1.1 — 2026-11-05

把「符合劳动人民诉求」落到具体一句话上。

### Added

- **有效时薪 vs 法定最低时薪的对比提示**。这是本轮最有价值的一项：
  月收入看起来不低时，用户很容易忽略"时薪已经低于法定标准"这个事实。
  实测广州 12h/天 × 28 天 → 月净收入 ¥7,322（比 10h 的 ¥6,844 高），
  但**有效时薪从 ¥26.32 掉到 ¥21.79，低于当地非全日制最低时薪 ¥25.40（低 14%）**。
  对骑手来说时薪才是能跟保安、进厂、跑网约车横向比较的尺度——
  月收入上涨掩盖了"多跑的那几小时在按低于法定标准的价格出售"。
  现在这条会直接出现在「保障缺口」里，带实际值、法定值与差距百分比。
- **`npm run doctor` 项目健康检查**：19 项跨切面断言，覆盖关键文件齐全、
  版本三处一致、34 城可算且来源键完整、四端基准值一致、页面语义标题、
  颜色 token 化、敏感文件、.gitignore、API 监听范围、README 链接有效性、
  PWA 产物、打包体积、首屏依赖。已接入 CI。
- 5 项回归测试锁定时薪提示（含"高时薪不误报"与"34 城都有法定时薪数据"）。

### Fixed

- **对拍测试因新增提示而失败**：旧引擎没有时薪能力，对拍比的是"迁移等价"
  而非"新功能是否更好"。改为对拍时排除新增条目，新条目由专门测试覆盖。
- **README 测试数字漂移**（声称 1041，实际 1061）：`doctor` 现在会检查这类不一致。

### Testing

- 单测 1056 → **1061**
- E2E 84 保持全绿
- `doctor` 19 项全通过

## 3.1.0 — 2026-11-04

上线就绪版本。补齐了"能给人用"与"能发布"之间缺的东西。

### Added

- **PWA / 离线可用**：安装到桌面后断网也能算。骑手在电梯、地下车库等单时没有信号，
  而"这个月到底能拿多少"恰恰是那时才想算的。规则 JSON 用 stale-while-revalidate，
  先给旧值保证可用，后台再更新。
- **隐私政策** `PRIVACY.md`：明确"没有服务器，所以没有我们的数据泄露这回事"，
  并说明 API Key 为何不做本地加密（假加密比说明真相更危险）。
- **服务条款** `TERMS.md`：明确结果不构成专业意见、数据可信度分级、责任限制。
- **第三方许可声明**：`scripts/gen-licenses.mjs` 自动从 node_modules 生成，
  带 `--check` 模式接入 CI，防止清单与依赖漂移。当前 5 个生产依赖全部为 MIT/Apache-2.0。
- **用户数据 schema 版本**：`SCHEMA_VERSION = 4` + 迁移函数。老用户升级后
  旧参数不会被默认值覆盖，损坏的 JSON 不会白屏。导出快照带版本号与时间戳。
- **应用内反馈入口**：三种反馈类型直达 GitHub Issue 预填链接，
  诊断信息只含版本/城市/浏览器，**不含任何收入与成本数据**。
- **OG 分享图**：1200×630 专用设计图（非界面截图），社交平台分享有正常卡片。
- **部署配置**：`vercel.json` / `netlify.toml` / `docs/DEPLOYMENT.md`（含 Nginx 与缓存头策略）。
- **上线就绪度测试**：7 项 E2E 覆盖 manifest、Service Worker、真实断网可用、
  分享元数据、反馈入口、诊断信息隐私边界。

### Fixed

- **反馈按钮被侧边栏「重置为默认参数」遮挡**：两者都争左下角，点击被拦截。
- **反馈按钮遮挡引导弹窗主按钮**（移动端 401px）：浮动按钮与模态弹窗的通用冲突，
  改为引导打开时隐藏所有浮动按钮。
- **OG 分享图标题溢出压住数据卡**：缩小字号并缩短文案。

### Testing

- 单测 1046 → **1056**（新增 schema 迁移 10 项）
- E2E 70 → **84**（新增上线就绪度 7 项 + 移动端覆盖）

## 3.0.0 — 2026-11-04

多入口版本。同一套计算内核，四种运行方式。

### Added

- **计算内核** `src/kernel/calculate.ts`：把「加载规则 → 归一化参数 → 调领域函数 →
  输出稳定 JSON」收成一条路径。CLI / MCP / HTTP API / Web 全部调它，
  不再各自拼装参数——避免「同一输入四个答案」。
- **CLI**：`calc` / `compare` / `cities` / `check` 四个命令，支持 `--json` 与表格输出。
  退出码 0/1/2 供脚本判断。
- **MCP Server**：4 个工具（calculate_income / compare_cities / list_cities /
  get_data_provenance），stdio 传输，可接入 Claude Desktop、Cursor、Zed 等任意 MCP 宿主。
- **HTTP API**：Node 原生 http，6 个端点，含 OpenAPI 3.1 规范、健康检查、
  令牌桶限流、请求体上限、SIGTERM 优雅退出。只读无状态，不存任何用户数据。
- **数据管理后台** `/admin`：34 城规则覆盖率统计、置信度分布图、逐城明细表、
  一键一致性检查（实测 34/34 通过）。
- **AGENTS.md**：面向 AI 编码代理的开发约定，含数据政策与内核规则。
- **入口一致性自检** `verify:entrypoints`：把 CLI/API/MCP/Web 的结果与固定基准对拍。

### Fixed

- **可访问性：所有页面都没有 `<h1>`**。五个页面的标题全是卡片内的 div/span，
  屏幕阅读器用户按 H 键跳标题时发现整站零标题。已补 sr-only 语义标题。
- **移动端 AI 悬浮按钮遮挡引导弹窗主按钮**。`z-index: 9999` 压在所有弹窗之上，
  401px 屏幕上正好盖住「开始调整参数」，用户点不到主 CTA。
- **首次进入时弹窗锁死整个界面**。naive-ui 的 modal 遮罩覆盖全视口连 header 一起拦，
  用户必须读完引导才能用搜索、切换主题、导航。现改为遮罩不接收指针事件。
- **命令面板在引导弹窗打开时拿不到焦点**。modal 的焦点陷阱持续抢回，
  按 Ctrl+K 后面板打开了却打不了字。改为打开面板前先收起引导。
- **CLI/API 缺少输入上限**。24 小时工时、999 单/日都能算出「结果」，
  但这些数字没有现实含义。已加 20 小时 / 200 单上限并给出可操作提示。
- **`public/rules/index.json` 污染规则目录**。后台需要城市索引，
  放在 rules/ 下会让「34 城」变成 35 个文件，7 个门禁测试全红。移到 `public/city-index.json`。
- **E2E 在每个 project 重复执行 build**。构建 20 秒 × 2 个 project 顶到 180 秒超时，
  表现为「移动端全红但页面其实是好的」。build 移到 test:e2e 脚本前置。

### Changed

- README 重写为中英双语，加入 Mermaid 架构图、算力入口对照表、数据覆盖率条形图。
- README 主文档改为中文（项目受众），英文版 `README.en.md`。
- E2E 从 50 项扩到 70 项，新增无障碍语义检查（h1、导航名称、按钮可访问名、
  纯键盘操作全流程、主题持久化）。
- 单测从 1018 项扩到 1046 项。

### Security

- API 限流默认 120 次/分钟/IP，可用 `RATE_LIMIT` 环境变量调整。
- 健康检查端点不参与限流（容器探针依赖它）。

## 2.4.0 — 2026-11-03

### Changed

- **默认主题改为浅色**。此前默认跟随系统 `prefers-color-scheme`，在系统深色模式下
  打开就是深色；但本产品主要在白天户外使用，强光下浅色可读性更好。改为：
  默认浅色，只有用户显式点过切换才变深色并持久化。深色仍完整保留。
- 首帧内联脚本同步调整，避免深色用户看到浅色闪烁（FOUC），反之亦然。

### Fixed

- **次要文字对比度不达标**（真实无障碍缺陷）：`--color-text-tertiary` 在亮色下
  仅 2.56:1、深色下 3.51:1，远低于 WCAG AA 的 4.5:1。亮色改为 `#5b6b80`
  （5.44:1），深色改为 `#7d8ea6`（5.12:1）。
- 侧边栏隐私提示使用 naive-ui `n-tag type="info"`，其自带配色不随设计 token 走，
  改为自定义样式后两套主题均达标。
- 五页截图全部按新的默认浅色重新生成。

### Testing

- 1018 单测 / 50 E2E 全绿；新增亮暗双主题对比度实测（亮色 28 项不达标 → 0 项，
  深色 27 项 → 0 项，排除彩色语义文字本身）。
- E2E 默认端口从 4173 改为 4273：4173 常被同机其他项目的 preview 占用，
  冲突时测试会连到别人的站点并全挂，却看不出原因。

## 2.3.0 — 2026-11-03

### Added

- **命令面板（⌘K / Ctrl+K）**：输入即可跳页面、切换 34 座城市、执行操作。
  模糊匹配按连续命中与起始位置加权；`aria-activedescendant` 同步、Tab 焦点锁定、
  关闭后焦点归还原元素
- **数字滚动动画**：拖滑块时 KPI 数值平滑过渡，让"哪个改动导致数字变化"可见；
  等宽数字避免滚动时整行抖动
- **加载骨架屏**：与真实布局同构，替代此前的空白页；带 `role=status` 供读屏播报
- **KPI 卡片视觉**：顶部强调条 + 悬停反馈，圆角与字号统一到设计 token
- **设计系统扩充**：surface 层次、毛玻璃、动效曲线、焦点环等 token 集中定义

### Fixed

- 命令面板被引导弹窗遮挡（`--z-modal` 500 vs naive-ui 的 2000），提升到 3000
- 命令面板执行后不关闭：`Teleport + Transition + v-if` 组合残留 `enter-from` 类名，
  导致遮罩透明但拦截点击；改用 CSS animation
- KPI 四舍五入成整数导致与正文 `¥8,969.7` 不一致，改为统一保留一位小数

### Testing

- 新增命令面板单测 9 项（匹配排序、分组、边界）
- 新增命令面板 E2E 6 项（快捷键、搜索执行、方向键、空态、焦点锁定、按钮入口）
- 全量：1018 单测 / 50 E2E 全绿

## 2.2.0 — 2026-11-02

### Added

- 城市规则运行时校验（`src/utils/cityRule.ts`）：字段形状、社保基数区间、税档连续性与来源一致性
  在加载阶段一次性拦截，避免损坏的规则文件静默算出错误金额
- AI 对话隐私控制：历史默认仅存标签页内存，显式勾选后才持久化最近 50 条
- API Key 默认不落盘，支持存储状态显示与一键清除
- 英文主 README，中文版同步维护（`README.md` / `README.zh-CN.md`）

### Fixed

- 320×640 窄屏下首次引导弹窗高 956px 超出视口，底部按钮不可见且无法滚动
- 320px 宽度下第五个导航项溢出视口 5px
- 深色主题下告警卡片浅底近白字造成的对比度不足

### Changed

- 主分支统一为 `main`，删除功能分支

## 2.1.0 — 2026-10-28

本轮聚焦「参数覆盖了 34 城、内容却只有广东」的结构性缺口，并修掉一批会产生错误金额与错误法条的缺陷。

### 修复（会算错 / 会误导）

- 默认/扁平按钮文字与背景同色（对比度 1:1）→ 移除全局 `Button.textColor` 覆盖，primary 用 `--color-text-on-primary`
- 产能校准参数刷新即丢（写入与读取不是同一 schema）→ `loadCapacity(saved.capacityModel)` 共用 `hydrateCapacity`
- 切换维权页签会卸载补偿面板、清空已确认金额 → `display-directive="show:lazy"`
- 「多跑2小时」生成按本工具产能卡都超载的方案并当选最优 → 两侧统一 `calcCapacity`（扣休息 + 疲劳折减），新增 `hoursForOrders`
- 重置参数后示例金额被标记为用户确认并写入文书 → `resetting` 守卫 + `flush: 'sync'`
- 补偿计算不读「本省法定参数」，2N 与工伤封顶用占位值 → 与主测算同源
- 所有城市都引用《广东省工伤保险条例》第 34 条 → `provinceOf()` 按省判定，非广东只给「以本省办法为准」
- 佛山/珠海/中山被当成外省（同属广东）→ 新增 `src/data/provinces.ts`
- 东莞非全日制小时最低工资 18.9 → **21.9**（原文核对，confidence 升为 official）
- 北京最低工资条目链接指向社保基数通知（正文不含最低工资）→ 删除链接并在 note 说明
- 1–4 级伤残「按月津贴」被计入一次性条件项合计 → `period: 'monthly'`，页面/文书/合计三处分离
- 默认产能参数（8min/18km/h/90min）使首屏 10h/35 单即超载 → 校准为 6min/20km/h/60min

### 新增

- 省级政策核查清单页签：31 省六类必查文件 + 检索路径 + 省人社厅/政务网入口
- 办事入口与法律援助按省切换（`src/data/provinceChannels.ts`，12348/12333/12351/12368 兜底）
- 个人养老金 12,000 / 税优健康险 2,400 额度接入全站测算；专项附加扣除上限 5,000 → 10,000
- 文书打印/另存 PDF（`@media print` 隐藏应用外壳 + A4 页边距）；图表「保存图片」
- 知识库新增失业保险、职业伤害保障 vs 工伤保险、带薪年假三条手册（375 条）
- AI 助手：本城溯源进入检索、意图优先、60 秒超时、Key 存储状态与一键清除、模型名可自定义
- 子路径部署支持（`base` + `assetUrl` + `createWebHistory(BASE_URL)`）；404/robots/sitemap/OG/noscript
- 组件挂载测试（happy-dom）：补偿首屏不写 store、改动后写入、文书金额与按月分段、页签配置
- 工程：CI 8 步、`tsconfig.test.json`（tests+scripts 0 error）、`kb:check` 同步门禁、生产 sourcemap 关闭
- 文档：`SECURITY.md` / `CONTRIBUTING.md` / `ARCHITECTURE.md` / `.editorconfig` / `.gitattributes` / `.nvmrc`

### 测试

- 912 个测试 / 33 文件（新增 6 例组件挂载、8 例省份映射、3 例法条按省、3 例数据质量覆盖）
- `npm run verify` 从「只打印」改为断言失败 exit 1，并对拍生产路径 `ScenarioService`

## 2.0.0 — 2026-10

### 首次发布

**核心能力**

- 34 座城市 / 31 个省级行政区的社保、医保、最低工资参数，逐条挂 `sources` 置信度
- 收入测算：计件 + 距离 + 峰时/雨天/节假日补贴 + 超重件加价
- 个税双口径：年度汇算（税率表一）与平台按次预扣（61 号公告预扣率表二）
- 社保与养老：缴费测算、退休月养老金、养老金精算（现值/回本年龄/投入产出倍数）
- 社保 vs 自助养老对照（含资金耗尽年龄）
- 权益补偿：欠薪、工伤、违法解约、算法争议、超时加班五类场景，含法律依据与文书生成
- 收入波动分析：P10–P90 分位数与应急储备建议
- AI 助手：OpenAI 兼容接口，离线时回落本地知识库

**数据诚实机制**

- 无官方来源的参数一律标 `unverified` 并在界面显著标注「假设测算」
- 用户可用「我的计价」覆盖平台计价、用「本省法定参数」覆盖省级社保基数
- 补偿金额分「可直接主张」与「条件项」两类，后者不计入合计
- 示例参数算出的金额不会进入文书

**工程**

- 898 个测试（含 363 例新旧引擎对拍 + 6 例组件挂载回归）
- 严格 TypeScript（strict + noUnusedLocals + noUnusedParameters）
- 零 npm 依赖漏洞
- 纯前端，无后端；桌面端 Tauri 不启用任何插件
