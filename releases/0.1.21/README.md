# 没钱 No Money 0.1.21 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.21_x64-setup.exe` | NSIS 安装程序 | 3.04 MB | `e9e4cbe6f28fae7f3b23e5b51122935d0a683d33d6a2088a7f1b7e09dc339331` |
| `NoMoney_0.1.21_x64_zh-CN.msi` | MSI 安装包（简体中文） | 4.01 MB | `82d9f342d01a9629004a31f7219bf70a47c2a66af4730cf23d8943237f1eb096` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `51956193052`，tag `v0.1.21`（提交 `2848380`）
- 版本：`0.1.21`
- 本版主要变化：全站换新——仪表盘、方案对比、企业职工、维权工具、怎么弄、政策与数据、数据后台、核验对账、404 全部统一为纸墨账簿页头、分段纸签、16px 大圆角卡片与宋体标题；旧版页面视觉清掉；全部页面 390px 无横向溢出。详见 [`CHANGELOG.md`](../../CHANGELOG.md)。

## 安装

1. 下载 `NoMoney_0.1.21_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.21_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.21_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
