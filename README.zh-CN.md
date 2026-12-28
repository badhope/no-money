<div align="center">

<img src="docs/assets/hero.png" alt="没钱 No Money — 该拿的钱，该办的事，先问清楚" width="100%" />

# 没钱 No Money

**给中国劳动者的一份说人话的权益导航与办事指南：该做什么、能拿什么、去哪办。**

[官网](https://badhope.github.io/no-money/) · [English](README.md) · [下载](#下载) · [许可证](#许可证)

<p>
  <img src="docs/assets/badges/license.svg" alt="License: PolyForm Noncommercial 1.0.0" height="28" />
  <img src="docs/assets/badges/web.svg" alt="Web / PWA v0.1.27" height="28" />
  <img src="docs/assets/badges/android.svg" alt="Android v0.4.2 native" height="28" />
  <img src="docs/assets/badges/data.svg" alt="52 cities, 541 sources" height="28" />
  <img src="docs/assets/badges/offline.svg" alt="Offline: PWA, Desktop, Mobile" height="28" />
</p>

</div>

---

刚出社会，很多事没人讲清楚：社保怎么登记、医保断了会怎样、试用期怎么算、哪些补贴能领、老板不发工资该找谁。

**没钱 No Money** 把这些事排成一份有先后的清单：先做什么、可能能拿什么、去哪个官方入口办、依据是什么。算钱是清单里的工具，不是整个产品；AI 只是辅助，不编金额、文号或链接。

## 它能帮你什么

- **先给下一步，不堆选项。** 首页先选「实习生 / 刚毕业 / 已就业 / 灵活就业 / 待业找工作」，每种身份有自己的第一课、可打勾清单、常见追问和本地官方入口；再用 3 步向导或 8 个情景包，把最先该办的事排出来。
- **把办事教程写到位。** 69 条权益与办事条目，其中 44 条 L2 步骤教程：材料、步骤、时限、坑点、官方入口一条条写清；支持大白话搜索，也能把单条教程或整张清单直接转给工友。
- **把账和权益算明白。** 到手收入、有效时薪、个税与养老、应届生试用期到转正的第一年、欠薪/辞退/工伤等补偿测算；每个假设都摊开给你看。
- **每条依据都能翻回去。** 每个政策参数标 `official` / `derived` / `unverified`；52 城都有本地官方入口，广东 21 市 9 项政策参数全部核完，未核到的明说，不硬填。

## 现在的样子

截图取自当前构建（2026-12-28），桌面视口 1440 × 900、手机视口 390 × 844，未使用概念图。

| 首页 · 先选身份 | 第一课 · 3D 办事桌 |
|---|---|
| <img src="docs/screenshots/0.1.27/01-home-light-desktop.webp" alt="首页：暖纸墨绿、宋体大标题、三种入口与五种身份" width="420" /> | <img src="docs/screenshots/0.1.27/02-workbench-light-desktop.webp" alt="毕业第一课 3D 办事桌：可拖动纸张与印章，右侧显示当前拿起的常识" width="420" /> |
| **算一算 · 收支与权益** | **政策与数据 · 52 城可追溯** |
| <img src="docs/screenshots/0.1.27/03-dashboard-light-desktop.webp" alt="算一算页：月净收入、权益评分与收支结构环图" width="420" /> | <img src="docs/screenshots/0.1.27/04-policy-sources-light-desktop.webp" alt="政策与数据页：52 城完整度矩阵、来源构成环图与置信度统计" width="420" /> |
| **首页 · 深色** | **首页 · 手机** |
| <img src="docs/screenshots/0.1.27/05-home-dark-desktop.webp" alt="深色模式首页：墨夜绿底与朱砂标题" width="420" /> | <img src="docs/screenshots/0.1.27/06-home-light-mobile.webp" alt="390 宽手机上的首页：纸墨封面、身份入口与大按钮" width="180" /> |

界面自有一套「工本 · 劳动者办事手册」视觉：暖纸底、墨绿主色、朱砂印章、宋体标题，深色模式完整适配；第一课还有可拖拽、可盖章的 3D 办事桌（无 WebGL 时自动回退 2D）。

## 下载

| 平台 | 版本 | 直接下载 | 说明 |
|---|---|---|---|
| **Windows 10 / 11 x64** | v0.1.27 | [NSIS 安装包](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.1.27_x64-setup.exe) · 4.06 MB<br>[MSI 安装包](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.1.27_x64_zh-CN.msi) · 5.02 MB | Tauri 2 桌面版；国内镜像：[GitCode](https://gitcode.com/badhope/no-money/tree/main/releases/0.1.27) · [Gitee](https://gitee.com/badhope/no-money/tree/main/releases/0.1.27) |
| **Android 8.0+** | v0.4.2 原生版 | [APK](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.4.2_android.apk) · 1.3 MB | 纯 Java + Android View，无 WebView；同样支持 [GitCode](https://gitcode.com/badhope/no-money/tree/main/releases/0.1.27) / [Gitee](https://gitee.com/badhope/no-money/tree/main/releases/0.1.27) 镜像 |
| **Web / PWA** | v0.1.27 | [打开网页版](https://badhope.github.io/no-money/app/) · [官网](https://badhope.github.io/no-money/) | 免安装直接使用；可装到桌面或手机主屏，装好后离线可用 |

Windows 安装包未签名，SmartScreen 可能提示“未知发布者”；运行前请核对 [`releases/0.1.27/README.md`](releases/0.1.27/README.md) 中的 SHA-256。

<details>
<summary><b>Android 0.4.2 原生版里有什么</b>（SHA-256：<code>887e777e…d79</code>，点击展开）</summary>

- **首次启动引导**：先选身份与城市，只存本机；底部五个原生页签：首页 / 第一课 / 我的清单 / 城市入口 / 工具。
- **52 城本地政策速查**：最低工资、养老/医保基数与费率、养老金计发基数 + 官方依据链接；另扩充 17 城 36 档医保缴费档位、7 城公积金贷款额度规则、广东 21 市失业金标准；没收录的城市明确写「未收录」并给官方入口与热线，不猜数。
- **本地问答与工具**：结构化本地答案（先做什么 / 带什么 / 去哪办 / 时限 / 注意）、8 个情景包、4 个原生计算器、全库搜索与带来源问答（可选 OpenAI 兼容模型）、Canvas 纸墨办事桌、第一课朗读。
- **联网但可关**：三镜像增量更新 + SHA-256 校验、新版本提示、按「只提醒我在意的城市与身份」过滤无关更新、网络 IP 猜城市（可关）、388 个政策依据与 52 城入口链接巡检（异常标黄并写进更新日志）。
- **本机生活工具**：日期 + 时间提醒（通知栏可直接「标记已办」）、可缩放桌面小组件、清单导出 PNG/PDF、带标签/压缩去 EXIF 的本机材料夹、换机备份、大字号模式、搜索同义词与相近问题建议。

完整说明见 [`android/README.md`](android/README.md)。

</details>

## 数据、依据与边界

政策数据不假装是最终真相。每个字段都带置信度：

- `official` — 能追到政府文件、官方公告或官方入口；
- `derived` — 由官方数字按明确口径推算，不是直接公布；
- `unverified` — 还没有权威来源，只作为假设或占位，不当事实。

覆盖范围：收录 52 城，市级人社、医保、公积金、就业四类官方入口全部覆盖；**广东 21 个地级市 9 项政策参数已全部核完（0 项待核验）**。其余城市逐项核对，尚未检索到现行有效依据的条目保留 `unverified`，并在界面里给出官方入口。平台按单计价永远是商业规则，需要你填自己的真实单价。

维护机制：每月检查一次来源是否超过 365 天，每日巡检政策原文 URL，页面变化或失效会自动开 issue 等人工复核后才改数据。**这是维护警报，不是秒级实时政策库**；AI 只依据本地知识库与规则文件作答，不联网编造最新政策。

## 四端入口

| 入口 | 技术 | 适合谁 |
|---|---|---|
| **Web / PWA** | Vue 3 + Vite + Pinia，纸墨账簿风格，离线可用 | 手机、电脑随手打开 |
| **Windows 桌面版** | Tauri 2（v0.1.27） | 想装进电脑、断网也能用 |
| **Android 原生版** | 纯 Java + Android View（独立版本 v0.4.2） | 手机上离线查政策、办清单、收提醒 |
| **CLI / HTTP API / MCP** | Node / TypeScript，与 Web 共用同一计算内核 | 自动化、自建只读服务、给 AI 助手调用 |

## 本地运行与开发

```bash
npm ci
npm run dev          # 网页版本地开发（端口 3000）
npm test             # 单元 / 组件 / 规则与架构门禁
npm run build        # 类型检查 + 生产构建
npm run doctor       # 体积、PWA、文档、外链归属、数据口径体检
npm run test:e2e     # Playwright 桌面 + 移动端流程
```

```bash
npm run cli -- calc --city guangzhou
npm run cli -- compare --cities guangzhou,shenzhen,dongguan
npm run cli -- check
npm run api          # 默认仅监听 127.0.0.1:8787
```

架构是单向的：`views → components → stores → application → domain`；所有入口调用同一个计算内核。开发约定、数据规则与性能预算见 [`AGENTS.md`](AGENTS.md)、[`ARCHITECTURE.md`](ARCHITECTURE.md)、[`docs/ENGINEERING.md`](docs/ENGINEERING.md) 和 [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md)。

## 隐私

**核心功能没有账号、没有埋点，也没有我们的后端。** 城市、身份、清单、提醒与材料默认只存在你的设备里。网页版不加载第三方 JavaScript；AI 助手默认关闭，只有你自己填端点并提问时才联网；Android 的 IP 猜城市与联网更新均可关闭。完整说明见 [`PRIVACY.md`](PRIVACY.md)。

## 文档

| 文档 | 内容 |
|---|---|
| [`docs/POSITIONING.md`](docs/POSITIONING.md) | 产品定位与信息架构 |
| [`docs/REALITY-AND-SCOPE.md`](docs/REALITY-AND-SCOPE.md) | 现实约束与范围边界 |
| [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md) | Web、Docker、桌面、API、MCP 与缓存 |
| [`docs/ENGINEERING.md`](docs/ENGINEERING.md) | 本地检查、CI 与发布门禁 |
| [`docs/CONTENT-REVIEW.md`](docs/CONTENT-REVIEW.md) | 内容复核节奏与来源规则 |
| [`docs/VERSIONING.md`](docs/VERSIONING.md) | 版本与发布规则 |
| [`docs/ANDROID-ROADMAP.md`](docs/ANDROID-ROADMAP.md) | Android 原生端完成记录 |
| [`ROADMAP.md`](ROADMAP.md) | 已交付内容与下一步 |
| [`CONTRIBUTING.zh-CN.md`](CONTRIBUTING.zh-CN.md) | 贡献指南 |
| [`SECURITY.zh-CN.md`](SECURITY.zh-CN.md) | 安全模型与报告方式 |
| [`PRIVACY.md`](PRIVACY.md) · [`TERMS.md`](TERMS.md) | 隐私政策与服务条款 |
| [`LICENSE.zh-CN.md`](LICENSE.zh-CN.md) · [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md) | 中文许可说明与第三方依赖许可 |

## 许可证

本项目以 **PolyForm Noncommercial License 1.0.0** 发布（源码公开，非商业许可）：

- ✅ 可以：个人学习、研究、实验、个人项目；教育机构、慈善组织、公共研究/卫生/安全机构、环保组织、政府机构等非营利组织使用；非商业目的下复制、修改、分发（需保留版权声明、许可文本与 `Required Notice`）。
- ❌ 不可以：**任何商业用途**，包括出售、收费服务、企业内部经营使用、集成进商业产品或商业分发。
- 💼 商业授权：必须事先取得书面授权，请联系 **3383432254@qq.com**（邮件标题建议：`No Money 商业授权`）。

完整法律文本以 [`LICENSE`](LICENSE) 为准；中文摘要见 [`LICENSE.zh-CN.md`](LICENSE.zh-CN.md)。第三方依赖仍按各自 MIT / Apache-2.0 等许可授权，见 [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md)。

> 本工具用于办事辅助，不构成法律、税务或财务意见；涉及重要决定，请再核对官方原文并咨询专业人士。