# 没钱 No Money 0.1.27 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.27_x64-setup.exe` | NSIS 安装程序 | 4.06 MB | `e87fefdc0997b048d391aa2d7206bdf9d66b135c018ddffc5b0137c5f8c0c6d6` |
| `NoMoney_0.1.27_x64_zh-CN.msi` | MSI 安装包（简体中文） | 5.02 MB | `c6395d54022cfba3bf86cb3b6622b2e2427f4a7f1670c0c4a12921eaa572c7cc` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `52055146415`，tag `v0.1.27`（提交 `f7a3dfa`）
- 版本：`0.1.27`
- 本版主要变化：第一课模块深挖——3D 办事桌（纸/木/布/黄铜高清贴图、拖拽弹簧物理、拖印章盖章、状态联动）、动态纸墨背景、「下一步」建议、「已懂」盖章本机记录；无 WebGL 时回退 2D。安装包因内置 Three.js 懒加载块与离线贴图（jpg 进入 PWA 预缓存）比上一版大约 1 MB。详见 [`CHANGELOG.md`](../../CHANGELOG.md) 与 [`docs/FIRST-LESSON-MODULE.md`](../../docs/FIRST-LESSON-MODULE.md)。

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
