# 没钱 No Money — Windows 0.1.27 安装包 / Android 0.2.0 原生版

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.27_x64-setup.exe` | NSIS 安装程序 | 4.06 MB | `e87fefdc0997b048d391aa2d7206bdf9d66b135c018ddffc5b0137c5f8c0c6d6` |
| `NoMoney_0.1.27_x64_zh-CN.msi` | MSI 安装包（简体中文） | 5.02 MB | `c6395d54022cfba3bf86cb3b6622b2e2427f4a7f1670c0c4a12921eaa572c7cc` |
| `NoMoney_0.2.0_android.apk` | Android APK（原生重写版，无 WebView） | 1.2 MB | `c371858c01fd6121666740cb0a6137fe74e3fe165b15b81add21020b0476cf10` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `52055146415`，tag `v0.1.27`（提交 `f7a3dfa`）
- 版本：`0.1.27`
- 本版主要变化：第一课模块深挖——3D 办事桌（纸/木/布/黄铜高清贴图、拖拽弹簧物理、拖印章盖章、状态联动）、动态纸墨背景、「下一步」建议、「已懂」盖章本机记录；无 WebGL 时回退 2D。安装包因内置 Three.js 懒加载块与离线贴图（jpg 进入 PWA 预缓存）比上一版大约 1 MB。详见 [`CHANGELOG.md`](../../CHANGELOG.md) 与 [`docs/FIRST-LESSON-MODULE.md`](../../docs/FIRST-LESSON-MODULE.md)。

## Android APK（v0.2.0 原生版）

- 适用系统：Android 8.0+（minSdk 26），targetSdk 34；包名 `com.nomoney.app`，版本 `0.2.0`（versionCode 2000）。
- **不是 WebView 壳**：纯 Java + 原生 View 重写，APK 内无 WebView、无 `assets/www`、不申请任何权限（没有 INTERNET）。
- 四个原生页签：首页 / 第一课 / 我的清单 / 城市入口；第一课含原生 Canvas 纸墨办事桌（高清纸/木/布/黄铜贴图、拖拽弹簧回位、拖印章盖章、纸面按实际像素渲染文字）、常识闪卡、分步清单与 FAQ；清单 / 已懂状态存本机 `SharedPreferences`。
- 内置 5 种身份第一课、69 条权益条目、52 城社保/医保/公积金/就业服务官方入口与全国热线；数据由 `scripts/export-android-native-data.ts` 从 Web 同一份数据导出，与 Web v0.1.27 对齐。
- 外链交给系统浏览器（`ACTION_VIEW`），分享用系统分享面板（`ACTION_SEND`）；应用本身不联网、不注册、不收集个人信息。
- 签名：RSA 2048，APK Signature Scheme v2 + v3，`apksigner verify` 通过；证书 SHA-256：`58:66:B2:9A:CF:BA:E6:12:80:AF:FE:FC:50:EB:6E:E8:11:AA:B1:1E:4C:74:CF:27:EF:29:A3:CA:3C:2D:A6:11`。与 0.1.27.1 旧壳同一把 keystore、versionCode 提升到 2000，可直接覆盖安装旧版。旧的 `NoMoney_0.1.27.1_android.apk` WebView 壳已移除。
- 源码与构建脚本：[`android/`](../../android/README.md)。
- 已知边界：当前环境没有 Android 模拟器 / adb / 真机，未做真机截图验收；已做 ECJ 编译、d8/aapt2/apksigner 校验、无权限与无 WebView 检查、资源清单与导出 JSON 完整性校验。真机安装后的 OEM 显示或手势问题请带机型与截图反馈。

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
