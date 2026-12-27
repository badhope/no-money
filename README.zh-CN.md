<div align="center">

# 没钱 No Money

给中国劳动者的一份说人话的权益与办事指南。

[English](README.md) · [**简体中文**](README.zh-CN.md) · [官网](https://badhope.github.io/no-money/)

<img src="docs/screenshots/demo.gif" alt="输入城市名，回车后数字随之更新" width="720" />

</div>

刚出社会，很多事没人讲清楚：社保怎么登记、医保断了会怎样、哪些钱本来可以领、老板不发工资该找谁。

没钱 No Money 把这些事排成一份有先后的清单：先做什么、可能能拿什么、去哪个官方入口办。算钱是清单里的工具，不是整个产品；AI 只是辅助，不编金额、文号或链接。

## 下载

Windows 10 / 11 · x64 · v0.1.27

- [NSIS 安装包](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.1.27_x64-setup.exe) · 4.06 MB
- [MSI 安装包](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.1.27_x64_zh-CN.msi) · 5.02 MB
- 国内镜像：[GitCode](https://gitcode.com/badhope/no-money/tree/main/releases/0.1.27) · [Gitee](https://gitee.com/badhope/no-money/tree/main/releases/0.1.27)

安装包未签名，Windows SmartScreen 可能提示“未知发布者”；运行前请先核对 [`releases/0.1.27/README.md`](releases/0.1.27/README.md) 里的 SHA-256。

### Android

Android 8.0+ · v0.4.2 原生版 · 离线优先 + 联网更新 · 1.3 MB

- [Android APK](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.4.2_android.apk) · SHA-256 `887e777eea7905e269db34463d3b7032f9cfafb777159f1b9b4d9157d8bc6d79`
- 国内镜像：[GitCode](https://gitcode.com/badhope/no-money/tree/main/releases/0.1.27) · [Gitee](https://gitee.com/badhope/no-money/tree/main/releases/0.1.27)
- 纯 Java + 原生 View（无 WebView）：首次启动引导（选身份与城市，只存本机）；五个原生页签（首页 / 第一课 / 我的清单 / 城市入口 / 工具）；52 城本地政策速查（最低工资、养老/医保基数与费率、养老金计发基数 + 官方依据链接），并扩充结构化条款（17 城医保缴费档位、7 城公积金贷款最高额度与上浮规则、广东 21 市失业金标准；缺数据城市明确写「未收录」并给官方入口与热线，不猜数）；结构化本地问答（先做什么/带什么/去哪办/时限/注意）；联网增量更新（三镜像 + SHA-256 校验 + 每 12 小时巡检 + App 新版本提示 + 可回退内置数据 + 可选「只提醒我在意的城市与身份」，无关更新静默落盘）、官方链接巡检（政策依据 232 个 + 52 城官方入口 156 个，异常入口在城市页标黄并写进更新日志）、网络 IP 猜城市（可关）、本地全库搜索与带来源问答（可选 OpenAI 兼容模型展开解释）、8 个情景办事包、4 个原生计算器（含 52 城养老/医保官方依据链接）、本机日期+时间提醒（通知栏可直接「标记已办」）与可缩放桌面小组件、清单导出 PNG/PDF、带标签筛选/压缩去 EXIF/多选删除的本机材料夹、换机备份、搜索同义词与相近问题建议、大字号模式、第一课朗读与纠错反馈；工具页折叠收纳，不再一次堆满。数据与 Web v0.1.27 同源；源码与构建见 [`android/`](android/README.md)。
## 截图

| 首页 · 浅色 | 算一算 |
|---|---|
| <img src="docs/screenshots/0.1.2/01-home-light-desktop.webp" alt="首页浅色模式" width="420" /> | <img src="docs/screenshots/0.1.2/02-dashboard-light-desktop.webp" alt="算一算页，第一张 KPI 卡突出" width="420" /> |
| **权益** | **税务规划** |
| <img src="docs/screenshots/0.1.2/03-rights-light-desktop.webp" alt="权益页，两个前提并排" width="420" /> | <img src="docs/screenshots/0.1.2/04-planning-light-desktop.webp" alt="税务规划表格，行高放宽" width="420" /> |
| **首页 · 深色** | **首页 · 手机** |
| <img src="docs/screenshots/0.1.2/05-home-dark-desktop.webp" alt="首页深色模式" width="420" /> | <img src="docs/screenshots/0.1.2/06-home-light-mobile.webp" alt="390 宽手机上的首页" width="220" /> |

## 它能帮你什么

- **找到下一步。** 首页先选你现在是谁（五种身份各有第一课），或走 3 步向导、直接打开八类现成清单；第 1 件事永远标在最前面。
- **看能主张什么。** 欠薪、工伤、辞退、未休年假等常见纠纷，列出可主张的项目和依据。
- **把账算明白。** 净收入、有效时薪、个税、养老缴费，以及新毕业生试用期到转正的第一年，每一步假设都摊开。
- **核对来源。** 每个政策数值都标官方、推算或待核验；没核到的就明说，不装作已核实。

## 里面有什么

| 区域 | 回答什么 |
|---|---|
| **该做什么** | 3 步向导 + 八类现成清单，生成后直达对应身份第一课；第 1 件事标在最前面 |
| **第一课（按身份）** | 首页先选「实习生 / 刚毕业 / 已就业 / 灵活就业 / 待业找工作」，每种身份各给专属常识、可打勾清单、5–6 条常见追问、52 城本地官方入口和顺手工具；会记住上次身份，下次一点继续；常识做成可点的闪卡，步骤一次只展开当前阶段；清单可加入/标记/导出/打印/分享，向导生成后也能直达对应第一课 |
| **能拿什么** | 权益与待遇，每条带依据和时限 |
| **怎么弄** | 9 类 33 条 L2 办事教程，材料、步骤、官方入口一条条写清；支持“被辞退能领失业金吗”这类大白话搜索；一条教程可直接分享给工友；整张清单也能一次转发 |
| **算一算** | 到手收入、有效时薪、个税与养老，新毕业生还能算试用期到转正的第一年 |
| **问一问** | 带上当前城市和第 1 件事，直接打开 AI 助手 |
| **政策与数据** | 本城社保基数、最低工资、税率，以及每个数值的来源与置信度 |

## 运行

```bash
npm ci
npm run dev        # 网页版
```

```bash
npm run cli -- calc --city guangzhou
npm run cli -- compare --cities guangzhou,shenzhen,dongguan
npm run cli -- check
```

也有 Windows 桌面版、HTTP API 和给 AI 助手用的 MCP 工具。四个入口共用同一个计算内核，详见 [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md)。

## 数据说明

政策数据不假装是最终真相。每个字段都带置信度：

- `official` — 能追到政府文件和来源链接
- `derived` — 由官方数字推算，不是直接公布
- `unverified` — 还没有权威来源，只作为假设展示，不当事实

平台按单计价永远是待核验，因为它是商业价格，不是公开政策。填自己的真实单价，结果才有意义。

覆盖范围：目前收录 52 城，其中广东 21 个地级市已全部做透——9 项政策参数（养老基数与办法、医保基数与费率、个税表、最低工资、计发基数、个体户增值税与核定所得率）全部核到官方原文或据官方口径推算，0 项待核验；市级人社、医保、公积金、就业四类官方入口覆盖全部 52 城（广东 21 市 + 31 个省会 / 重点城市）。

月度新鲜度检查会在任一来源超过一年时失败，并自动开 issue 列出城市和字段；每日还有一次官方来源巡检，抓取规则库与政策库里的 204 个政策原文 URL、比对正文 hash（办事首页轮播不在巡检范围，避免误报），页面变了会自动开 issue，等人工复核原文后才改规则。它是维护警报，不是“政策仍然有效”的证明，也不是秒级实时政策库。AI 助手只依据本地知识库与规则文件作答，不联网查询最新政策。

## 隐私

没有后端、没有账号、没有遥测、没有第三方 JavaScript。网页版装成 PWA 后可以离线打开。聊天记录和 API Key 默认只留在浏览器里，只有你主动勾选“记住”才会保存。AI 只把问题和计算上下文发给你自己配置的接口。

## 开发

```bash
npm test
npm run test:e2e
npm run typecheck
npm run verify
npm run verify:reality
npm run kb:check
npm run freshness:check
npm run build
npm run doctor
```

架构是单向的：`views → components → stores → application → domain`。所有入口都调用同一个计算内核。详见 [ARCHITECTURE.md](ARCHITECTURE.md) 和 [AGENTS.md](AGENTS.md)。

## 文档

| 文档 | 内容 |
|---|---|
| [docs/POSITIONING.md](docs/POSITIONING.md) | 产品定位与信息架构 |
| [docs/REALITY-AND-SCOPE.md](docs/REALITY-AND-SCOPE.md) | 现实约束与范围 |
| [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) | 网页、Docker、桌面、API 与缓存 |
| [docs/ENGINEERING.md](docs/ENGINEERING.md) | 本地检查、CI 与发布门禁 |
| [docs/CONTENT-REVIEW.md](docs/CONTENT-REVIEW.md) | 内容复核节奏、来源规则与审稿签收 |
| [docs/VERSIONING.md](docs/VERSIONING.md) | 版本与发布规则 |
| [ROADMAP.md](ROADMAP.md) | 已交付内容与下一步 |
| [CONTRIBUTING.zh-CN.md](CONTRIBUTING.zh-CN.md) | 贡献指南 |
| [SECURITY.zh-CN.md](SECURITY.zh-CN.md) | 安全模型与报告方式 |
| [PRIVACY.md](PRIVACY.md) · [TERMS.md](TERMS.md) | 隐私政策与服务条款 |

## License

[MIT](LICENSE)
