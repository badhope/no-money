# 没钱 No Money 0.1.22 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.22_x64-setup.exe` | NSIS 安装程序 | 3.06 MB | `af8720714e4f2b87be97bd8d819ed4b6a88b04b9f7fd2e2ac9a48cdeca032b7e` |
| `NoMoney_0.1.22_x64_zh-CN.msi` | MSI 安装包（简体中文） | 4.03 MB | `e0106add3c7d62b15f271fef060908140e222cdcf577f44024fc72089698a267` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `51964172486`，tag `v0.1.22`（提交 `d4616f0`）
- 版本：`0.1.22`
- 本版主要变化：「毕业第一课」上线——8 个该懂的常识、6 步 13 件可办教程、52 城本地官方路口与顺手工具；新增 6 条 L2 教程并升级试用期/毕业生补贴，共 38 条 L2；首页/怎么弄/向导/命令面板均加入口。详见 [`CHANGELOG.md`](../../CHANGELOG.md)。

## 安装

1. 下载 `NoMoney_0.1.22_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.22_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.22_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
