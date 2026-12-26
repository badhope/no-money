# 没钱 No Money 0.1.17 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.17_x64-setup.exe` | NSIS 安装程序 | 3.04 MB | `3a9869e6c0510e9b37072126a305608bd2091a9ec824e481b044c2da1a5d3cfa` |
| `NoMoney_0.1.17_x64_zh-CN.msi` | MSI 安装包（简体中文） | 4.00 MB | `856e6ad81cc281983af3b951294ba2904cf6c10600ff86a98f3c6214d63cb1d9` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `51939220684`，tag `v0.1.17`（提交 `1731196`）
- 版本：`0.1.17`
- 本版主要变化：剩余 10 城补写深查结论与官方依据（不硬填）；`/planning` 税务对照页新增「所得率试算」，未核城市可临时填入 12366 告知的所得率试算；移动端选完城市自动收起参数抽屉。详见 [`CHANGELOG.md`](../../CHANGELOG.md) 与 [`docs/DATA-VERIFICATION-SOLE-ITR-2026-12.md`](../../docs/DATA-VERIFICATION-SOLE-ITR-2026-12.md)

## 安装

1. 下载 `NoMoney_0.1.17_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.17_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.17_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
