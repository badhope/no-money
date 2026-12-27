# 没钱 No Money 0.1.27 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.27_x64-setup.exe` | NSIS 安装程序 | 4.06 MB | `e87fefdc0997b048d391aa2d7206bdf9d66b135c018ddffc5b0137c5f8c0c6d6` |
| `NoMoney_0.1.27_x64_zh-CN.msi` | MSI 安装包（简体中文） | 5.02 MB | `c6395d54022cfba3bf86cb3b6622b2e2427f4a7f1670c0c4a12921eaa572c7cc` |
| `NoMoney_0.1.27.1_android.apk` | Android APK（离线内置修复版） | 2.6 MB | `943c5ed964157ca6951035e04d191a972e9abdcca7b0c422413d6500a5970a76` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `52055146415`，tag `v0.1.27`（提交 `f7a3dfa`）
- 版本：`0.1.27`
- 本版主要变化：第一课模块深挖——3D 办事桌（纸/木/布/黄铜高清贴图、拖拽弹簧物理、拖印章盖章、状态联动）、动态纸墨背景、「下一步」建议、「已懂」盖章本机记录；无 WebGL 时回退 2D。安装包因内置 Three.js 懒加载块与离线贴图（jpg 进入 PWA 预缓存）比上一版大约 1 MB。详见 [`CHANGELOG.md`](../../CHANGELOG.md) 与 [`docs/FIRST-LESSON-MODULE.md`](../../docs/FIRST-LESSON-MODULE.md)。

## Android APK

- 适用系统：Android 8.0+（minSdk 26），targetSdk 34；包名 `com.nomoney.app`，版本 `0.1.27.1`（versionCode 1028）。
- 修复：启动地址必须是根路径 `/`；上一版写成了 `/index.html`，会被 Vue Router 当成不存在的路由，一打开就是「页面不存在」和错乱布局。本版 versionCode 1028，可直接覆盖安装旧版。
- 离线内置完整网页产物与 3D 纸/木/布/黄铜贴图（`assets/www`），断网也能看第一课、闪卡、3D 办事桌、52 城入口与清单；清单/已懂状态存本机 WebView localStorage。
- 外链（官方入口、tel:、mailto:）自动交给系统浏览器；APK 内不注册 Service Worker。
- 签名：RSA 2048，APK Signature Scheme v2 + v3，`apksigner verify` 通过；证书 SHA-256：`58:66:B2:9A:CF:BA:E6:12:80:AF:FE:FC:50:EB:6E:E8:11:AA:B1:1E:4C:74:CF:27:EF:29:A3:CA:3C:2D:A6:11`。后续升级必须用同一把私有 keystore 才能覆盖安装。
- 源码与构建脚本：[`android/`](../../android/README.md)。
- 已知边界：APK 内「导出清单/打印/分享」依赖浏览器下载或系统分享，WebView 中会提示改用手机浏览器；本轮未在真机/模拟器上安装验收（环境无 Android 模拟器），已做签名校验与离线资源完整性检查。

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
