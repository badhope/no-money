# 没钱 No Money 0.1.23 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.23_x64-setup.exe` | NSIS 安装程序 | 3.09 MB | `ad21ec8b90e6e6cf557573cf4db28d37feb563135dd068e3a1c147db27219162` |
| `NoMoney_0.1.23_x64_zh-CN.msi` | MSI 安装包（简体中文） | 4.05 MB | `4b8c670cf6e086ad1f0971d7d40059bbb46494e7ddd3bc2a1ae325767f51dac0` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `51983070232`，tag `v0.1.23`（提交 `40ec287`）
- 版本：`0.1.23`
- 本版主要变化：按身份分流的第一课——首页先选「实习生 / 刚毕业 / 已就业 / 灵活就业 / 待业找工作」，再推对应常识、清单、5 条常见追问和 52 城官方入口；`/path` 新页面与 `/graduate` 角色切换；新增 3 条 L2、升级 3 条到 L2（共 44 条 L2 / 69 条目录）；向导身份扩到 6 种；怎么弄 9 类 33 条教程。详见 [`CHANGELOG.md`](../../CHANGELOG.md)。

## 安装

1. 下载 `NoMoney_0.1.23_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.23_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.23_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
