# 没钱 No Money 0.1.24 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.24_x64-setup.exe` | NSIS 安装程序 | 3.09 MB | `94215019d4a2689db5e4d7c3b2e79fad990a8cce6d5a7d6cb0c61c54745dacdd` |
| `NoMoney_0.1.24_x64_zh-CN.msi` | MSI 安装包（简体中文） | 4.05 MB | `be9ec41f6ad810abc739db78d9b069390c05df432f4ebb09b747ac7578c121ec` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `51986986364`，tag `v0.1.24`（提交 `a8f0967`）
- 版本：`0.1.24`
- 本版主要变化：第一课深化——毕业第一课补 6 条常见追问；`/graduate` 与 `/path` 清单可分享；首页记住上次看的身份并给「继续」入口；三步向导生成清单后直达对应身份完整第一课。详见 [`CHANGELOG.md`](../../CHANGELOG.md)。

## 安装

1. 下载 `NoMoney_0.1.24_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.24_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.24_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
