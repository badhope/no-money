<div align="center">

<img src="docs/assets/hero.png" alt="No Money — what you are owed, what to do, ask first" width="100%" />

# No Money

**A plain-language rights navigation and public-service guide for workers in China: what to do, what you may be owed, and where to go.**

[Website](https://badhope.github.io/no-money/) · [简体中文](README.zh-CN.md) · [Download](#download) · [License](#license)

<p>
  <img src="docs/assets/badges/license.svg" alt="License: PolyForm Noncommercial 1.0.0" height="28" />
  <img src="docs/assets/badges/web.svg" alt="Web / PWA v0.1.27" height="28" />
  <img src="docs/assets/badges/android.svg" alt="Android v0.4.2 native" height="28" />
  <img src="docs/assets/badges/data.svg" alt="52 cities, 541 sources" height="28" />
  <img src="docs/assets/badges/offline.svg" alt="Offline: PWA, Desktop, Mobile" height="28" />
</p>

</div>

---

Work starts with questions nobody explains: how to register for social insurance, what happens when medical insurance lapses, how probation pay works, which subsidies you can claim, and where to go when an employer stops paying.

**No Money** turns those questions into an ordered checklist: what to do first, what you may be owed, which official channel handles it, and where the rule comes from. The calculator is a tool inside the guide, not the whole product. The assistant is optional and never invents an amount, document number, or link.

## What it helps with

- **Give the next step first.** Pick who you are — intern, new graduate, employed, freelance/gig, or job seeker — and get a first lesson, a checkable list, FAQs, and local official portals built for that role. A 3-step wizard and 8 scenario packs turn "I don't know where to start" into the first few things to do.
- **Make how-to guides concrete.** 69 rights and how-to entries, including 44 L2 step-by-step guides with materials, steps, deadlines, pitfalls, and official links. Plain-language search, one-tap guide sharing, and whole-checklist forwarding included.
- **Make the numbers visible.** Take-home pay, effective hourly wage, income tax and pension, a new grad's first year across probation and regular pay, and compensation estimates for unpaid wages, dismissal, injury, and more — with assumptions shown.
- **Keep every claim traceable.** Every policy value is marked `official`, `derived`, or `unverified`; all 52 cities have local official portals, and all 21 Guangdong cities have all 9 policy parameters verified. If a value is not verified, the app says so instead of pretending.

## Current screenshots

Captured from the current build on 2026-12-28 at a 1440 × 900 desktop viewport and a 390 × 844 phone viewport — no concept art.

| Home · pick your role | First lesson · 3D workbench |
|---|---|
| <img src="docs/screenshots/0.1.27/01-home-light-desktop.webp" alt="Home page with warm paper and ink-green palette, serif headline, and five role entries" width="420" /> | <img src="docs/screenshots/0.1.27/02-workbench-light-desktop.webp" alt="First lesson 3D workbench with draggable paper objects and a seal, plus the selected lesson panel" width="420" /> |
| **Run the numbers** | **Policy & data · 52-city provenance** |
| <img src="docs/screenshots/0.1.27/03-dashboard-light-desktop.webp" alt="Calculator dashboard with monthly net income, rights score, and a donut chart" width="420" /> | <img src="docs/screenshots/0.1.27/04-policy-sources-light-desktop.webp" alt="Policy provenance page with a 52-city completeness grid and source composition chart" width="420" /> |
| **Home · dark** | **Home · mobile** |
| <img src="docs/screenshots/0.1.27/05-home-dark-desktop.webp" alt="Dark mode home page" width="420" /> | <img src="docs/screenshots/0.1.27/06-home-light-mobile.webp" alt="Home page on a 390px-wide phone" width="180" /> |

The interface has its own "workbook" visual language: warm paper, ink green, a cinnabar seal, serif headlines, and a full dark theme. The first lesson includes a draggable, stampable 3D desk (with an automatic 2D fallback when WebGL is unavailable).

## Download

| Platform | Version | Direct download | Notes |
|---|---|---|---|
| **Windows 10 / 11 x64** | v0.1.27 | [NSIS installer](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.1.27_x64-setup.exe) · 4.06 MB<br>[MSI installer](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.1.27_x64_zh-CN.msi) · 5.02 MB | Tauri 2 desktop app; mirrors: [GitCode](https://gitcode.com/badhope/no-money/tree/main/releases/0.1.27) · [Gitee](https://gitee.com/badhope/no-money/tree/main/releases/0.1.27) |
| **Android 8.0+** | v0.4.2 native | [APK](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.4.2_android.apk) · 1.3 MB | Pure Java + Android View, no WebView; mirrors: [GitCode](https://gitcode.com/badhope/no-money/tree/main/releases/0.1.27) · [Gitee](https://gitee.com/badhope/no-money/tree/main/releases/0.1.27) |
| **Web / PWA** | v0.1.27 | [Open the web app](https://badhope.github.io/no-money/app/) · [Website](https://badhope.github.io/no-money/) | No install needed; installable on desktop or phone home screen, works offline after first load |

The Windows installers are unsigned. SmartScreen may warn about an unknown publisher; check the SHA-256 in [`releases/0.1.27/README.md`](releases/0.1.27/README.md) before running.

<details>
<summary><b>What's inside Android 0.4.2</b> (SHA-256: <code>887e777e…d79</code>)</summary>

- **First-run onboarding**: choose a role and city, stored on-device only; five native bottom tabs — Home / First Lesson / My Checklist / City Portal / Tools.
- **52-city offline policy lookup**: minimum wage, pension and medical bases/rates, pension benefit base, and official source links; expanded clauses for 17 cities' 36 medical tiers, 7 cities' housing-fund loan rules, and all 21 Guangdong cities' unemployment standards; uncollected cities are clearly marked and linked to official portals instead of guessed.
- **Local Q&A and tools**: structured answers (what to do first / bring / where / deadline / cautions), 8 scenario packs, 4 native calculators, full-text search with cited local answers (optional OpenAI-compatible endpoint), a Canvas paper-ink desk, and first-lesson read-aloud.
- **Online, but optional**: incremental updates from three mirrors with SHA-256 verification, new-version notices, scoped alerts ("only my city and role"), opt-out IP city suggestion, and link health checks for 388 policy sources and city portals (failing links are highlighted and logged).
- **On-device utilities**: date + time reminders with a "mark done" notification action, resizable home-screen widgets, checklist export to PNG/PDF, a tagged compressed material vault with EXIF stripping, backup/restore, large-font mode, and search synonyms with near-match suggestions.

Full details: [`android/README.md`](android/README.md).

</details>

## Data, provenance, and limits

Policy data is not presented as a finished truth. Every field carries a confidence level:

- `official` — traced to a government document, official notice, or official portal;
- `derived` — calculated from official figures with a stated method, not directly published;
- `unverified` — no authoritative source yet; shown as an assumption or placeholder, never as a fact.

Coverage: 52 cities, with all four local service channels (social insurance, medical insurance, housing fund, employment) filled for every city. **All 21 prefecture-level cities in Guangdong have all 9 policy parameters verified (0 pending).** For other cities, items without a current authoritative source remain `unverified` and link to the official portal. Platform per-order pay is always a commercial term — enter your own real rate.

Maintenance: a monthly check flags sources older than 365 days, and a daily watch checks official policy-source URLs. Changes or failures open an issue and wait for human review before any rule changes. **These are maintenance alarms, not a real-time policy database.** The assistant answers only from the local knowledge base and rule files.

## Four entry points

| Entry point | Stack | Best for |
|---|---|---|
| **Web / PWA** | Vue 3 + Vite + Pinia, paper-and-ink design, offline-capable | Opening on a phone or desktop |
| **Windows desktop** | Tauri 2 (v0.1.27) | Installing locally and working offline |
| **Android native** | Pure Java + Android View (independent v0.4.2) | Offline policy lookup, checklists, and reminders on a phone |
| **CLI / HTTP API / MCP** | Node / TypeScript, sharing the same calculation kernel | Automation, self-hosted read-only API, AI assistant tools |

## Run it locally

```bash
npm ci
npm run dev          # web app on port 3000
npm test             # unit / component / rule and architecture gates
npm run build        # typecheck + production build
npm run doctor       # bundle, PWA, docs, link ownership, and data checks
npm run test:e2e     # Playwright desktop + mobile flows
```

```bash
npm run cli -- calc --city guangzhou
npm run cli -- compare --cities guangzhou,shenzhen,dongguan
npm run cli -- check
npm run api          # listens on 127.0.0.1:8787 by default
```

Architecture is one-way: `views → components → stores → application → domain`. Every entry point calls the same calculation kernel. See [`AGENTS.md`](AGENTS.md), [`ARCHITECTURE.md`](ARCHITECTURE.md), [`docs/ENGINEERING.md`](docs/ENGINEERING.md), and [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md).

## Privacy

**Core features have no account, no telemetry, and no backend of ours.** City, role, checklists, reminders, and materials stay on your device. The web app loads no third-party JavaScript. The AI assistant is off by default and only contacts the endpoint you configure. Android's IP city suggestion and online updates can both be turned off. Details: [`PRIVACY.md`](PRIVACY.md).

## Docs

| Document | Contents |
|---|---|
| [`docs/POSITIONING.md`](docs/POSITIONING.md) | Product direction and information architecture |
| [`docs/REALITY-AND-SCOPE.md`](docs/REALITY-AND-SCOPE.md) | Real-world constraints and scope |
| [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md) | Web, Docker, desktop, API, MCP, and caching |
| [`docs/ENGINEERING.md`](docs/ENGINEERING.md) | Local checks, CI, and release gates |
| [`docs/CONTENT-REVIEW.md`](docs/CONTENT-REVIEW.md) | Content cadence and source rules |
| [`docs/VERSIONING.md`](docs/VERSIONING.md) | Versioning and release policy |
| [`docs/ANDROID-ROADMAP.md`](docs/ANDROID-ROADMAP.md) | Android native delivery record |
| [`ROADMAP.md`](ROADMAP.md) | What is shipped and what comes next |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) | How to contribute |
| [`SECURITY.md`](SECURITY.md) | Security model and reporting |
| [`PRIVACY.md`](PRIVACY.md) · [`TERMS.md`](TERMS.md) | Privacy policy and terms |
| [`LICENSE.zh-CN.md`](LICENSE.zh-CN.md) · [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md) | Chinese license summary and third-party notices |

## License

This project is released under the **PolyForm Noncommercial License 1.0.0** (source-available, noncommercial):

- ✅ Allowed: personal study, research, experiments, hobby projects; use by educational institutions, charities, public research/health/safety organizations, environmental organizations, and government institutions; copying, modifying, and distributing for noncommercial purposes with copyright, license, and `Required Notice` preserved.
- ❌ Not allowed: **any commercial use**, including selling, paid services, use in business operations, or integration into commercial products or commercial distribution.
- 💼 Commercial licensing: prior written permission is required. Contact **3383432254@qq.com** (subject: `No Money commercial license`).

The binding legal text is [`LICENSE`](LICENSE); a Chinese summary is in [`LICENSE.zh-CN.md`](LICENSE.zh-CN.md). Third-party dependencies remain under their own licenses (MIT / Apache-2.0, etc.), listed in [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md).

> This tool is for navigation and planning, not legal, tax, or financial advice. Before any important decision, verify the official source and consult a qualified professional.