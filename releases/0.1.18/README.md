# 没钱 No Money 0.1.18 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.18_x64-setup.exe` | NSIS 安装程序 | 3.04 MB | `f6d0becc8c2c00911dd80e7944147122356692fe25dffd88d533e3ff9484836e` |
| `NoMoney_0.1.18_x64_zh-CN.msi` | MSI 安装包（简体中文） | 4.00 MB | `c78fbb53fd5d3f28c156b32b5e5f9e3c831c3298768bad632219e26a1a3b813e` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `51940670699`，tag `v0.1.18`（提交 `bcc7afc`）
- 版本：`0.1.18`
- 本版主要变化：数据口径修订——济南 12366 公开答复页面未标纳税人所属地，去掉「山东省税务局」归属；所得率仍为待核占位，不改变任何数值。功能承接 0.1.17：剩余 10 城深查结论、税务对照页「所得率试算」、移动端选完城市自动收起抽屉。详见 [`CHANGELOG.md`](../../CHANGELOG.md)。

## 安装

1. 下载 `NoMoney_0.1.18_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.18_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.18_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
