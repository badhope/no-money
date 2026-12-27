# 没钱 No Money 0.1.25 — Windows 安装包

本目录用于 GitCode / Gitee 这类没有独立 Release 附件区的平台：安装包直接放在仓库目录里。

## 文件

| 文件 | 类型 | 大小 | SHA-256 |
|---|---|---:|---|
| `NoMoney_0.1.25_x64-setup.exe` | NSIS 安装程序 | 3.09 MB | `3eb8da26d0cae6c38e0a9c78e53cdb86d1094a150015bd813cdf7bcbd6a30001` |
| `NoMoney_0.1.25_x64_zh-CN.msi` | MSI 安装包（简体中文） | 4.05 MB | `4a5d2a907ddda738c085cb19ebf9e79a820398c27a3d6bf042a176dace7b68bf` |

- 适用系统：Windows 10 / 11 x64
- 构建来源：Desktop installers workflow，run `52039919068`，tag `v0.1.25`（提交 `dff8327`）
- 版本：`0.1.25`
- 本版主要变化：第一课视觉减负——常识改闪卡（一次展开一张），步骤一次只看当前阶段并带上一阶段/下一阶段按钮，全国通用入口与热线折叠；毕业第一课整页高度桌面约减 35%、手机约减 50%。详见 [`CHANGELOG.md`](../../CHANGELOG.md)。

## 安装

1. 下载 `NoMoney_0.1.25_x64-setup.exe`，双击安装；或下载 `.msi` 交给系统安装器。
2. 安装包未做代码签名，Windows SmartScreen 可能提示“未知发布者”。请先核对上面的 SHA-256，再选择“更多信息 → 仍要运行”。
3. 首次启动需要系统自带 WebView2；Windows 10 21H2 及以上和 Windows 11 默认具备。

## 校验

PowerShell：

```powershell
Get-FileHash .\NoMoney_0.1.25_x64-setup.exe -Algorithm SHA256
Get-FileHash .\NoMoney_0.1.25_x64_zh-CN.msi -Algorithm SHA256
```

哈希与上表一致再安装。
