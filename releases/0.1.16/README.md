# 没钱 No Money 0.1.16 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.16_x64-setup.exe` | NSIS 安装程序 | 3.03 MB | `6521d5b53d889e9432770df8c937f690fead3b55f50381bac2e18110851c0cce` |
| `NoMoney_0.1.16_x64_zh-CN.msi` | MSI 安装包（简体中文） | 4.00 MB | `e41195a7e6847b1f5dfb647e685330809d9fafa8832df241fa145b8048c631ea` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `51924703576`，tag `v0.1.16`（提交 `a646042`）
- 版本：`0.1.16`
- 本版主要变化：外省 21 城个体户经营所得核定所得率补核（16 城官方、5 城推算），全国 42/52 城 9 项政策参数已核完；剩余 10 城保留待核，详见 [`CHANGELOG.md`](../../CHANGELOG.md) 与 [`docs/DATA-VERIFICATION-SOLE-ITR-2026-12.md`](../../docs/DATA-VERIFICATION-SOLE-ITR-2026-12.md)

## 安装

1. 下载 `NoMoney_0.1.16_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.16_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.16_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
