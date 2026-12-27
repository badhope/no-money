# 没钱 No Money — Android 原生版（v0.4.2）

不是 WebView 壳，也不是 PWA 套壳：用标准 Android SDK（Java + 原生 View + Canvas + 系统组件）写的原生应用。包名 `com.nomoney.app`，minSdk 26（Android 8.0+）/ targetSdk 34。

数据与 Web 版 `v0.1.27` 同源：由 `scripts/export-android-native-data.ts` 从 `src/data/rights/*`、`src/data/cityChannels.ts`、`public/rules/*.json` 导出；内置一份，同时发布到 `site/android/` 供联网增量更新。

## 0.4.2 现在能做什么

**0.4.2 路线图落地（数据更细更准）**：
- **城市条款扩充（独立卡片，不再把速查卡塞成长文）**：17 城医保缴费档位（36 档，费率 / 月缴 / 含生育与个人账户说明 + 官方来源与核验日期）；广东 21 市失业金标准（按《广东省失业保险条例》第十九条、当地最低工资 × 90% 推算，标注「推算 · 90%」并附最低工资文件 + 条例两份来源）；广州 / 深圳 / 东莞 / 佛山 / 珠海 / 中山 / 惠州 7 城公积金贷款最高额度、最低首付与上浮规则（含文号/有效期/官方原文按钮）。
- **缺数据不猜数**：其余城市的公积金贷款、失业金明确显示「未收录」，给官方入口按钮与 12329 / 12333 热线；本地规则未单列医保档位时不额外堆文字。
- **官方链接巡检（自动）**：`npm run links:city`（`scripts/check-city-links.ts`）检查 52 城四类官方入口 HTTP 状态；合并 `source-watch` 政策依据结果后导出 `linkHealth`（本轮 388 个：政策依据 232 + 52 城入口 156；正常 328 / 暂时打不开 60）。城市页对应入口卡片标黄并说明原因（常见 403/412 防爬或机房网络，不等于失效），依据按钮标「巡检异常」，更新日志写入巡检摘要；工作流每日巡检后随 `data-status` 分支发布。
- **政策更新订阅（无账号）**：工具页新增「只提醒我在意的城市与身份（当前：城市 · 身份）」开关；清单 `changeScope` 标明本次变化涉及的城市/身份（本轮 31 城、全身份），开启后后台发现无关更新仍静默落盘但不发系统通知/不弹提示，命中关注范围才提醒；换城市或身份自动跟随。
- 数据版本 `2026.12.28.2`；当前待办只余 0.5.0（多城对比、进度备注、可选云端同步、自动发布流水线），见 [`docs/ANDROID-ROADMAP.md`](../docs/ANDROID-ROADMAP.md)。

**0.4.1 路线图落地**：
- **通知栏「标记已办」**：办事提醒通知带「标记已办」按钮（`MarkDoneReceiver`），点一下直接写入本机已办+清单、更新桌面组件、弹出确认通知，不用先打开 App。
- **材料夹增强**：支持 5 类标签（证件 / 合同 / 工资条 / 回执 / 其他）筛选与编辑；多选批量删除；拍照/选图自动压缩到最长边 2000px 并 JPEG 重编码，去掉 EXIF 定位/设备等元数据；存储失败/大图采样更稳（解码不超过 2000px）。
- **搜索同义词与相近建议**：常见说法映射（五险一金/社保/五险、医保/医疗保险、公积金/住房公积金、辞退/解除/裁员/炒鱿鱼、赔偿/补偿、合同/劳动合同、失业金/失业保险/失业登记、实习/实习生/实习协议、兼职/灵活就业/自由职业、工资条/工资/到手/应发、不交社保/试用期、受伤/工伤/意外、拖欠/欠薪/不发工资）；无结果时按共同汉字给出“你是不是想找”建议，点一下重搜。
- **大字号**：工具页开关，整体字体放大 16%（`attachBaseContext` 覆盖 fontScale），切换后重建界面立即生效，持久保存。
- **紧凑桌面组件**：新增 3×1 横向紧凑布局，随小组件尺寸自动切换（`onAppWidgetOptionsChanged`），最小 180×40dp。
- **无障碍**：底部导航图标、材料缩略图/预览、桌面组件补 contentDescription。
- 后续待办：0.5.0（多城对比、进度备注、可选同步、自动发布流水线），见 [`docs/ANDROID-ROADMAP.md`](../docs/ANDROID-ROADMAP.md)。

**0.4.0 加强**：
- **首次启动引导**：首次打开先选身份 + 城市（只存本机；老用户已有进度不重复打扰）；直接进入对应第一课，也可先逛首页；之后随时能改。
- **52 城本地政策速查**：城市入口每城新增政策卡——月/非全日制最低工资、养老/医保缴费基数上下限与灵活就业费率、养老金计发基数（含年度）、规则年度与核验日期，以及养老 / 医保 / 最低工资 / 计发基数四类依据链接与置信度（官方 / 推算 / 待核验）；全部来自 `public/rules/*.json` 导出，不全的字段不展示也不猜。
- **结构化本地问答**：搜索页「带来源本地问答」对命中条目直接给出「先看这条 / 先做什么 / 要带什么 / 去哪办 / 什么时候办 / 注意 / 依据（L1/L2、核验日期）」以及其他相关条目；无命中明说没有，不编。
- 后续计划见 [`docs/ANDROID-ROADMAP.md`](../docs/ANDROID-ROADMAP.md)：0.5.0 多城对比 / 进度备注 / 可选云端同步 / 自动发布流水线。

**0.3.1 优化完善**：工具页把 AI 设置、更新日志、情景包收纳为可展开卡片（默认只显示 4 个情景包，可展开全部 8 个；刷新保留滚动位置）；联网检查同时读取 App 新版本号，在工具页显示「发现新版本 App」下载横幅并可发通知；提醒改为先选日期再选时间（默认上午 9:00）；第一课朗读按钮可再次点击停止；灵活就业计算器附养老/医保官方依据链接；设置里可关闭启动时 IP 猜城市；可一键回退到 APK 内置数据；工具页显示系统通知是否开启；AI 回答清理 Markdown 符号；旧于内置版本的本机更新包会被清理。

- **五个原生页签**：首页 / 第一课 / 我的清单 / 城市入口 / 工具；覆盖页（搜索问答、计算器、情景包、材料夹）有独立返回逻辑。
- **联网更新（离线优先）**：
  - 启动时（距上次检查 > 6 小时且开启自动更新）与每 12 小时 JobScheduler 巡检 `site/android/latest.json`。
  - 三个地址自动兜底：GitHub Pages → Gitee raw → GitHub raw；相对 `dataUrl` 跟随命中的镜像下载。
  - 下载后校验 SHA-256 与数据完整性（`schema` / 版本 / 5 套指南 / 城市数），原子落盘 `filesDir/update/app-data.json`；失败继续用当前内置或已下载版本。
  - 更新了就立即在应用内生效；后台巡检发现变化发系统通知（需通知权限）。工具页显示数据版本、内容核验日期、上次检查时间与结果、系统通知是否开启，可手动「立即检查更新」、开关自动巡检（折叠查看更新日志）、开关「启动时用网络 IP 猜城市」、在用过下载包时一键「回退到 APK 内置数据」。
  - 同时读取更新清单里的 `appVersionCode`/`appVersionName`/`appDownloadUrl`，远端 App 版本更高时在工具页显示下载横幅并可在后台通知提醒（本次 0.3.1 已对齐 3001）。
  - 本机下载的旧版本数据包不会盖住新 APK 内置的新数据。
- **城市识别**：首页与城市入口支持联网按网络 IP 粗定位（`whois.pconline.com.cn/ipJson.jsp`，GBK），只给出建议城市由你确认；不申请定位权限、不保存轨迹；识别失败可手选。首页顶部有当前城市条与数据版本/检查更新入口。
- **城市入口增强**：52 城四类官方入口 + 本地热线「拨 12333 / 12345 / 12329」直接打开系统拨号盘（`ACTION_DIAL`，不需要电话权限）。
- **搜索 + 问答**：
  - 本地全库搜索（69 条权益、5 套第一课闪卡/阶段/FAQ、8 个情景包、52 城），中文长查询自动补 2 字切片；按相关度排序；点结果直达对应教程/情景包/城市。
  - 本地带来源问答：先给「先看这几条（来自 App 内置资料）」并标注分类、核验日期、去哪办；没有结果就明说没有。
  - 可选联网 AI 解释：在工具页折叠的「联网 AI 展开解释」里填任意 **OpenAI 兼容** 的国内模型接口（完整 https 地址、模型名、API Key，可留空用于本地网关），搜索页可把问题与本地检索到的资料发给它展开解释；回答始终与本地来源同屏展示（自动去掉 Markdown 符号），提示仅供参考。密钥只存本机 SharedPreferences，不进备份、不进日志。
- **8 个情景办事包**：入职前 30 分钟、离职不踩坑、被辞退/欠薪留证据、跨城换工作、失业空窗期、毕业生补贴、实习前谈清 5 件事、灵活就业自己交社保领补贴；按先后顺序列条目，支持全部加入清单、标记已办、设提醒、导出图片/PDF、跳对应教程；工具页默认展示 4 个，点「展开全部 8 个情景包」看全部。
- **4 个原生计算器**：
  - 到手工资估算（税前月薪 → 养老 8% + 医疗 2% + 失业 0.5% + 公积金自选比例 + 估算个税）。
  - 灵活就业社保月缴：52 城规则文件里的养老/医保基数上下限与费率，基数可改，自动夹在上下限内并显示当地最低/最高档；附养老基数 / 医保官方依据文件链接。
  - 离职补偿 N / N+1 / 2N：按法定折算（满 1 年 1 个月、6 个月以上按 1 年、不满 6 个月按半个月；2N 不叠加 N+1）；注明 3 倍封顶例外。
  - 公积金贷款月供（等额本息）：金额/年限/利率可改，提示以当地公积金中心为准。
- **办证提醒**：第一课任意要办条目或情景包条目可「设个提醒」先选日期、再选时间（默认上午 9:00），`AlarmManager` 本机闹钟 + 通知；`BootReceiver` 重启恢复；工具页「我的提醒」可查看/删除；未授权通知时提醒仍保留在列表、不丢失。
- **清单导出**：清单页与情景包可原生生成 PNG 长图、PDF（`PdfDocument`，多页自动分页）并通过 `ACTION_SEND` + 本机 `LocalFileProvider` 分享给微信/QQ/打印。
- **本机材料夹**：拍照（`ACTION_IMAGE_CAPTURE` + 自有 ContentProvider 输出 URI）或从相册选择（SAF）存进应用私有目录 `files/materials`；可查看、分享、删除；不申请相机/存储权限（不声明 CAMERA，拍照交给系统相机）；不联网不上传；卸载即清除。
- **换机备份**：工具页导出/导入 JSON（SAF `ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`），恢复当前身份、城市、清单、已办、已懂、提醒、自动更新开关；不包含材料照片与 AI 密钥；不导入已过期提醒。
- **桌面与系统入口**：桌面小组件显示当前身份下一件没办的事（点击进清单）；长按图标快捷方式「我的清单」「查城市入口」。
- **第一课增强**：L1 常识 / L2 可办标签、系统 TTS「朗读本页 / 停止朗读」、条目「设个提醒」、条目「报错 / 纠错」（预填条目 ID、城市、数据版本到 GitHub Issue）。

## 权限与隐私

| 权限 | 用途 | 拒绝/关闭会怎样 |
|---|---|---|
| `INTERNET` | 检查下载数据更新、IP 粗定位、可选 AI 问答、打开官方外链交给浏览器（浏览器自身联网） | 全部离线功能照常可用 |
| `ACCESS_NETWORK_STATE` | 判断有没有网络，避免无网时白等 | 无法判断，检查更新会报失败 |
| `POST_NOTIFICATIONS` | 办事提醒与数据更新通知（Android 13+ 需运行时授权） | 提醒仍在工具页列表，但到点不弹系统通知 |
| `RECEIVE_BOOT_COMPLETED` | 重启后恢复提醒闹钟与 12 小时巡检任务 | 重启后已有提醒不再响，直到重新打开 App |

**没有申请**：定位（ACCESS_FINE/COARSE_LOCATION）、相机（CAMERA）、存储读写、通讯录、短信、电话（拨号用 ACTION_DIAL 由用户确认）、后台常驻。数据默认全部存本机（SharedPreferences + 应用私有目录），不注册、不上传身份/工资信息。IP 定位会把当前网络出口 IP 发给 pconline 的公开归属地接口；可选 AI 问答会把你输入的问题和本地检索到的资料发给你自己配置的接口。

## 联网更新怎么发布新数据

1. 修改 `scripts/export-android-native-data.ts` 里的 `DATA_VERSION`（日期序号，例如 `2026.12.28.1`）、`PUBLISHED_AT` 和 `changelog`。
2. 执行 `npx tsx scripts/export-android-native-data.ts`，生成：
   - `android/assets/data/app-data.json`（随 APK 内置）
   - `site/android/app-data.json`（在线数据包）
   - `site/android/latest.json`（更新清单：`dataVersion` / `publishedAt` / `dataUrl: "app-data.json"` / `size` / `sha256` / `notes` / `appVersionCode` / `appVersionName` / `appDownloadUrl`）
3. 提交并推送 `site/android/**`，GitHub Pages workflow（`on.push.paths: site/**`）自动部署；Gitee / GitHub raw 同步从 main 读取。
4. 客户端下次巡检或手动检查时拉取 `latest.json`，版本号更大才下载并校验 SHA-256；脚本同时更新 `android/assets` 供下次 APK 发版内置。

镜像顺序在 `Updates.MIRRORS`：`https://badhope.github.io/no-money/android/latest.json` → `https://gitee.com/badhope/no-money/raw/main/site/android/latest.json` → `https://raw.githubusercontent.com/badhope/no-money/main/site/android/latest.json`。

## 源码结构

```
android/
├── AndroidManifest.xml              # 权限、MainActivity、UpdateJobService、Receivers、Widget、LocalFileProvider、shortcut meta-data
├── build_apk.sh                     # aapt2 + ECJ + d8 + zipalign + apksigner（零 Gradle）
├── ecj-jdk-stub.jar                 # 仅编译期 LambdaMetafactory 桩（d8 负责 lambda 脱糖）
├── assets/
│   ├── data/app-data.json           # 导出脚本生成（schema 2：指南/条目/52 城/8 情景包/52 城计算参数/更新日志）
│   └── textures/first-lesson/*.jpg  # 7 张高清贴图
├── res/                             # 图标、导航矢量图、纸色主题、widget_next 布局、next_widget_info、shortcuts
└── src/com/nomoney/app/
    ├── AppData.java                 # 解析只读数据包（含情景包 / 更新日志 / cityCalc）
    ├── Ui.java                      # 纸墨色板 / 卡片 / 按钮 / 分享 / 外链 / 拨号 / 复制
    ├── MainActivity.java            # 五个页签 + 覆盖页 + 更新回调 + TTS + SAF/相机结果 + 通知权限
    ├── Net.java                     # HttpURLConnection GET/POST；无第三方库
    ├── Updates.java                 # 内置/更新包加载、三镜像检查、SHA-256、落盘、后台检查
    ├── UpdateJobService.java        # JobScheduler 每 12 小时巡检 + 更新通知
    ├── Notify.java                  # 通知渠道（提醒 / 更新）
    ├── CityLocator.java             # pconline 网络 IP 粗定位（GBK）
    ├── HomeScreen.java              # 首页 + 城市条 + IP 建议 + 搜索/工具入口 + 身份卡
    ├── LessonScreen.java            # 第一课（办事桌/闪卡/分步清单/FAQ/朗读/提醒/纠错）
    ├── PaperDeskView.java           # 原生 Canvas 纸墨办事桌（贴图/弹簧/拖章）
    ├── ChecklistScreen.java         # 我的清单 + PNG/PDF 导出
    ├── CityScreen.java              # 52 城入口 + 本地拨号 + IP 定位按钮
    ├── ToolsScreen.java             # 工具：搜索入口/更新/情景包/计算器/提醒/材料夹/备份/AI 设置/日志
    ├── SearchScreen.java            # 本地全库搜索 + 本地带来源问答 + 可选联网 AI
    ├── AiClient.java                # OpenAI 兼容 Chat Completions 客户端（配置仅本机）
    ├── CalcScreen.java              # 4 个原生计算器
    ├── ScenarioDetailScreen.java    # 情景包详情
    ├── Reminders.java / ReminderReceiver.java / BootReceiver.java
    ├── ExportHelper.java            # 清单 PNG 长图 + 原生 PdfDocument
    ├── BackupHelper.java            # 换机备份导出/导入
    ├── MaterialsStore.java / MaterialsScreen.java
    ├── LocalFileProvider.java       # 仅暴露 materials/ 与 exports/ 的最小 ContentProvider
    └── NextWidgetProvider.java      # 桌面小组件
```

## 构建

需要 Android SDK（build-tools 35.0.0 + platforms/android-35）、OpenJDK 11+；没有 `javac` 时用 Eclipse ECJ（`org.eclipse.jdt:ecj:3.33.0` 下载到 `/tmp/ecj-3.33.0.jar`）。

```bash
npx tsx scripts/export-android-native-data.ts

ECJ_JAR=/tmp/ecj-3.33.0.jar \
NOMONEY_KS=/path/to/nomoney-android-release.keystore \
NOMONEY_KS_PASS="$(cat /path/to/nomoney-android-release.pass)" \
./android/build_apk.sh releases/0.1.27/NoMoney_0.4.2_android.apk
```

脚本流程：`aapt2 compile` → `aapt2 link -A assets` → ECJ（bootclasspath = android.jar + `ecj-jdk-stub.jar`，仅为编译 lambda）→ `d8 --release --min-api 26` → 写入 `classes.dex` → `zipalign` → `apksigner`（v2 + v3，`--v4-signing-enabled false`）→ `aapt2 dump badging` + SHA-256。

## 验收（0.4.2）

本环境没有 Android 模拟器 / adb / 真机，未做真机截图验收；以下是可复现的静态与工具链验收：

- ECJ 全量编译通过，d8 生成 `classes.dex`；`dexdump` 检查所有 Manifest 组件类存在，无 `WebView` / `loadUrl` / `LambdaMetafactory` 残留引用。
- `apksigner verify` v2 + v3 通过（同一把发布 keystore 证书 SHA-256 `58:66:B2:...:A6:11`）；versionCode 4200 / versionName 0.4.2，可直接覆盖 0.4.1 / 0.4.0 / 0.3.1 / 0.3.0 / 0.2.0。
- `aapt2 dump permissions`：仅 INTERNET、ACCESS_NETWORK_STATE、POST_NOTIFICATIONS、RECEIVE_BOOT_COMPLETED；无定位/相机/存储/电话权限。
- `aapt2 dump xmltree`：`UpdateJobService`、`ReminderReceiver`、`BootReceiver`、`NextWidgetProvider`、`LocalFileProvider`、`shortcuts` meta-data 均注册。
- `unzip -l`：`assets/data/app-data.json`、`assets/textures/first-lesson/*.jpg`、`res/layout/widget_next.xml`、`res/xml/{next_widget_info,shortcuts}.xml`、`classes.dex`；无 `assets/www`。
- 导出数据校验：`site/android/latest.json` 的 `sha256`/`size` 与 `app-data.json` 字节一致、`appVersionCode=4200`、`appVersionName=0.4.2`、`dataVersion=2026.12.28.2`；8 个情景包引用的条目 ID 全部存在；52 城 `cityCalc` 上下限/费率/最低工资/计发基数完整且合理、四类 `quickSources` 依据链接齐全；17 城 36 档医保档位、7 城公积金、21 城失业金（含来源/核验日期）结构完整，缺数据城市 `collected=false`；`linkHealth` 388 项/60 个异常与源巡检状态一致；`changeScope.cities` 31 城、`roles=*`。
- 占位提示：网络更新、IP 定位、AI 接口、相机/相册、通知、桌面组件等依赖真机系统环境，静态检查不能替代真机操作；装到手机后如有 OEM 差异请带机型与日志/截图反馈。
