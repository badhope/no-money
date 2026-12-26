# 没钱 No Money 0.1.20 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.20_x64-setup.exe` | NSIS 安装程序 | 3.05 MB | `b3e2e1f5a9739af2cdbe45f18970f01dcb30471ab4fe77596eb76490f9eea840` |
| `NoMoney_0.1.20_x64_zh-CN.msi` | MSI 安装包（简体中文） | 4.01 MB | `d58134c37c168986d28eb131516e7f0b5d59b64d472b0fce139c1c2aad147e7a` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `51950272098`，tag `v0.1.20`（提交 `9516c98`）
- 版本：`0.1.20`
- 本版主要变化：按确认的纸墨账簿设计稿改版首页 `/start` 与算一算·税务对照 `/planning`——新首屏与清单样张、01–04 四入口大卡、数据凭条；对照账簿、所得率试算快捷档位与参考条、「一年能多到手多少？」差额曲线、分段页签；旧功能全部保留。详见 [`CHANGELOG.md`](../../CHANGELOG.md)。

## 安装

1. 下载 `NoMoney_0.1.20_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.20_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.20_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
