# 没钱 No Money 0.1.6 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.6_x64-setup.exe` | NSIS 安装程序 | 3.08 MB | `f78f4c662f978755b6a27ef62bf13a2fd9acd39817ae1de6b4266fd49bfdaab9` |
| `NoMoney_0.1.6_x64_zh-CN.msi` | MSI 安装包（简体中文） | 4.03 MB | `9c70d0b54585af5ff4cedbe5bf3718dd4816404384600f4a85cadef0f83f2ed0` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `51731946569`，tag `v0.1.6`（提交 `4157e2e`）
- 版本：`0.1.6`

## 安装

1. 下载 `NoMoney_0.1.6_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.6_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.6_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
