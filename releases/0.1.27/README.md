# 没钱 No Money — Windows 0.1.27 安装包 / Android 0.4.0 原生版

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.27_x64-setup.exe` | NSIS 安装程序 | 4.06 MB | `e87fefdc0997b048d391aa2d7206bdf9d66b135c018ddffc5b0137c5f8c0c6d6` |
| `NoMoney_0.1.27_x64_zh-CN.msi` | MSI 安装包（简体中文） | 5.02 MB | `c6395d54022cfba3bf86cb3b6622b2e2427f4a7f1670c0c4a12921eaa572c7cc` |
| `NoMoney_0.4.0_android.apk` | Android APK（原生版 0.4.0：首次引导 / 52 城政策速查 / 结构化问答 + 联网更新/工具） | 1.2 MB | `496003a734f05fce9e1fb3abe414bffdb516ec909f21285b2220b515935e5f79` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `52055146415`，tag `v0.1.27`（提交 `f7a3dfa`）
- 版本：`0.1.27`
- 本版主要变化：第一课模块深挖——3D 办事桌（纸/木/布/黄铜高清贴图、拖拽弹簧物理、拖印章盖章、状态联动）、动态纸墨背景、「下一步」建议、「已懂」盖章本机记录；无 WebGL 时回退 2D。安装包因内置 Three.js 懒加载块与离线贴图（jpg 进入 PWA 预缓存）比上一版大约 1 MB。详见 [`CHANGELOG.md`](../../CHANGELOG.md) 与 [`docs/FIRST-LESSON-MODULE.md`](../../docs/FIRST-LESSON-MODULE.md)。

## Android APK（v0.4.0 原生版）

- 适用系统：Android 8.0+（minSdk 26），targetSdk 34；包名 `com.nomoney.app`，版本 `0.4.0`（versionCode 4000），1.2 MB；可直接覆盖安装 0.3.1 / 0.3.0 / 0.2.0 / 0.1.27.1 旧版（同一把 keystore，versionCode 更高）。
- **不是 WebView 壳**：纯 Java + 原生 View 重写，APK 内无 WebView、无 `assets/www`。
- **0.4.0 加强**：首次启动引导（5 种身份 + 52 城选择，只存本机，老用户不重复打扰）；52 城本地政策速查卡（月/非全日制最低工资、养老/医保基数上下限与灵活就业费率、养老金计发基数，4 类官方依据链接与置信度）；本地问答升级为结构化回答（先看哪条 / 先做什么 / 要带什么 / 去哪办 / 什么时候办 / 注意 / 依据）；数据版本 `2026.12.28.1`。
- **0.3.1 优化完善**：工具页折叠收纳 AI 设置/更新日志/情景包（默认 4 个可展开全部）、保留滚动位置；App 新版本联网提示（工具页横幅 + 通知 + 手动检查提示）；提醒改为先选日期再选时间（默认 09:00）；第一课朗读按钮可停止；灵活就业计算器附养老/医保官方依据链接；可关闭启动时 IP 猜城市；可一键回退到 APK 内置数据；通知权限状态可见；AI 回答清理 Markdown 符号。
- **0.3.0 功能**：
  - 联网增量更新：GitHub Pages / Gitee / GitHub 三镜像兜底，SHA-256 校验，JobScheduler 每 12 小时巡检，有变化通知；工具页可手动检查、开关自动巡检、看更新日志；断网/失败自动回退内置或已下载数据。
  - 城市：网络 IP 粗定位建议城市（首页确认、城市页按钮，不申请定位权限）、当前城市/数据版本条、本地热线一键打开拨号盘。
  - 搜索与问答：本地全库搜索 + 带来源本地问答；可选填任意 OpenAI 兼容的国内模型接口做联网 AI 解释（密钥只存本机、不进备份）。
  - 工具页：8 个情景办事包（入职/离职/被辞退欠薪/跨城/失业金/毕业生补贴/实习/灵活就业）、4 个原生计算器（到手工资、灵活就业社保月缴、离职补偿 N/N+1/2N、公积金月供）、本机办事提醒、本机材料夹（拍照/选图存私有目录）、换机备份导出/导入、数据更新日志与纠错入口。
  - 第一课新增系统 TTS 朗读本页、条目设提醒、报错纠错、L1/L2 标签；清单/情景包可原生导出 PNG 长图与 PDF 分享；桌面小组件显示下一件待办 + 长按图标快捷方式「我的清单」「查城市入口」。
- 权限：仅 INTERNET、ACCESS_NETWORK_STATE、POST_NOTIFICATIONS、RECEIVE_BOOT_COMPLETED；不申请定位/相机/存储/电话权限（拨号用 ACTION_DIAL，拍照交给系统相机，选图与备份用 SAF）。
- 签名：RSA 2048，APK Signature Scheme v2 + v3，`apksigner verify` 通过；证书 SHA-256：`58:66:B2:9A:CF:BA:E6:12:80:AF:FE:FC:50:EB:6E:E8:11:AA:B1:1E:4C:74:CF:27:EF:29:A3:CA:3C:2D:A6:11`。与旧版同一把私有 keystore。
- 旧资产已移除：`NoMoney_0.1.27.1_android.apk`、`NoMoney_0.2.0_android.apk`、`NoMoney_0.3.0_android.apk`、`NoMoney_0.3.1_android.apk` 均已从本目录与 Release 删除，只保留 `NoMoney_0.4.0_android.apk`。
- 源码、更新发布流程与构建见 [`android/README.md`](../../android/README.md)。
- 已知边界：当前环境没有 Android 模拟器 / adb / 真机，未做真机截图与交互验收；已做 ECJ 编译、d8/aapt2/apksigner 校验、权限/组件/资源/导出数据/更新清单哈希校验。IP 定位依赖 pconline 公开接口；计算器为估算并注明边界；AI 问答需自备兼容接口；真机 OEM 差异（相机、通知、桌面组件、拨号）请带机型与截图反馈。

## 安装

1. 下载 `NoMoney_0.1.27_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.27_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.27_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
