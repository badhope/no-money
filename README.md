<div align="center">

# No Money

A plain-language guide to rights navigation and benefits for workers in China.

[**English**](README.md) · [简体中文](README.zh-CN.md) · [官网](https://badhope.github.io/no-money/)

<img src="docs/screenshots/demo.gif" alt="Type a city name, press Enter, and the numbers update" width="720" />

</div>

Work starts with questions nobody explains: how to register for social insurance, what happens when medical insurance lapses, which benefits you can claim, and where to go when an employer stops paying.

No Money turns those questions into a short, ordered list. It tells you what to do first, what you may be owed, and which official channel to use. A calculator sits inside the guide as a tool, not the other way around. The assistant is optional and never invents an amount, document number, or link.

## Download

Windows 10 / 11 · x64 · v0.1.27

- [NSIS installer](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.1.27_x64-setup.exe) · 4.06 MB
- [MSI installer](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.1.27_x64_zh-CN.msi) · 5.02 MB
- Mirrors: [GitCode](https://gitcode.com/badhope/no-money/tree/main/releases/0.1.27) · [Gitee](https://gitee.com/badhope/no-money/tree/main/releases/0.1.27)

The installers are unsigned. Windows SmartScreen may warn about an unknown publisher; check the SHA-256 in [`releases/0.1.27/README.md`](releases/0.1.27/README.md) before running.

### Android

Android 8.0+ · v0.4.2 native · offline-first + online updates · 1.3 MB

- [Android APK](https://github.com/badhope/no-money/releases/download/v0.1.27/NoMoney_0.4.2_android.apk) · SHA-256 `887e777eea7905e269db34463d3b7032f9cfafb777159f1b9b4d9157d8bc6d79`
- Mirrors: [GitCode](https://gitcode.com/badhope/no-money/tree/main/releases/0.1.27) · [Gitee](https://gitee.com/badhope/no-money/tree/main/releases/0.1.27)
- Native Java + Android View rewrite (no WebView): five bottom tabs (Home / First Lesson / My Checklist / City Entry / Tools), first-run role + city onboarding, 52-city local policy quick-reference with official source links (expanded clauses: 17-city medical tiers, 7-city housing-fund loan limits, 21 Guangdong unemployment standards; missing cities clearly marked “not collected” with official entry & hotline), 156 city-entry / policy link health checks with yellow warnings and update log, structured local answers (what to do first / bring / where / deadline), Canvas paper-ink desk, 8 scenario packs, 4 native calculators, full-text search with cited local Q&A (optional OpenAI-compatible AI explanation), online data updates with SHA-256 verification across three mirrors, new-version App notice, scoped update alerts (“only my city / role”, silently applies unrelated updates), IP city suggestion (can be turned off), local reminders with date + time and a “mark done” notification action, tagged/compressed on-device material vault, search synonyms + near-match suggestions, large-font mode, resizable compact wallpaper widget, checklist export to PNG/PDF, private on-device material vault, transparent backup/restore, TTS. Data matches Web v0.1.27; source and build: [`android/`](android/README.md).
## Screenshots

| Home · light | Dashboard |
|---|---|
| <img src="docs/screenshots/0.1.2/01-home-light-desktop.webp" alt="Home page in light mode" width="420" /> | <img src="docs/screenshots/0.1.2/02-dashboard-light-desktop.webp" alt="Dashboard with the first KPI card highlighted" width="420" /> |
| **Rights** | **Tax planning** |
| <img src="docs/screenshots/0.1.2/03-rights-light-desktop.webp" alt="Rights page with two assumptions side by side" width="420" /> | <img src="docs/screenshots/0.1.2/04-planning-light-desktop.webp" alt="Tax planning table with roomier rows" width="420" /> |
| **Home · dark** | **Home · mobile** |
| <img src="docs/screenshots/0.1.2/05-home-dark-desktop.webp" alt="Home page in dark mode" width="420" /> | <img src="docs/screenshots/0.1.2/06-home-light-mobile.webp" alt="Home page on a 390px-wide phone" width="220" /> |

## What it helps with

- **Find the next step.** Pick who you are first (five roles, each with its own first lesson), or use the 3-step wizard / eight ready-made checklists; the first action is always highlighted.
- **Check what you may be owed.** Unpaid wages, injury, dismissal, unused leave, and other common disputes, with the legal basis shown.
- **Understand the numbers.** Net income, effective hourly pay, income tax, pension contributions, and a new grad’s first year across probation and regular pay, with every assumption visible.
- **Verify the source.** Each policy value is marked official, derived, or unverified. When a value is unverified, the result says so instead of pretending.

## Inside

| Area | What it answers |
|---|---|
| **What to do** | A 3-step wizard and eight ready-made checklists, first action highlighted |
| **First lesson by role** | Pick who you are first: intern / new graduate / employed / freelance-gig / job seeker — each gets its own plain-language basics, checkable checklist, 5–6 FAQs, 52-city official portals and tools; remembers your last role for one-tap continue; basics are clickable flashcards and the steps reveal one stage at a time; checklist supports add/mark/export/print/share; the wizard hands off to the matching first lesson. New-grad has 8 basics + 6-step 13-item track |
| **What to claim** | Benefits and rights, each with its legal basis and deadline |
| **How to do it** | 33 step-by-step L2 guides in 9 categories, with materials and official entry; plain-language search such as “can I get unemployment benefits after being laid off?”, one-tap sharing of a guide, and whole-checklist forwarding as one message |
| **Run the numbers** | Take-home pay, effective hourly wage, tax and pension, plus a new-grad probation-to-regular first year |
| **Ask** | Opens the assistant with your city and first checklist item prefilled |
| **Policy & data** | Local insurance bases, minimum wage, tax rates, and every value's provenance |

## Run it

```bash
npm ci
npm run dev        # web app
```

```bash
npm run cli -- calc --city guangzhou
npm run cli -- compare --cities guangzhou,shenzhen,dongguan
npm run cli -- check
```

Also available as a Windows desktop app, an HTTP API, and an MCP tool for AI assistants. The same calculation kernel powers all of them. See [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md).

## Data, in plain terms

Policy data is not presented as a finished truth. Every field carries a confidence level:

- `official` — traced to a government document and source link
- `derived` — calculated from official figures, not directly published
- `unverified` — no authoritative source yet; shown as an assumption, never as a fact

Platform per-order pay is always unverified because it is a commercial rate, not a published policy. Enter your own rate to get a useful result.

Coverage: 52 cities. All 21 prefecture-level cities in Guangdong are now complete: nine policy parameters per city (pension base and rules, medical base and rate, income-tax table, minimum wage, pension benefit base, sole-proprietor VAT and assessed income rate) are backed by official sources or derived from official figures, with zero pending items; all four local service channels (social insurance, medical insurance, housing fund, employment) are filled for all 52 cities (the 21 Guangdong cities plus 31 provincial capitals and major cities).

The monthly freshness check fails when a source is older than a year and opens an issue with the failing cities and fields. A daily source watch also fetches the 204 official policy-source URLs registered in the rule files and policy library (homepages and service channels are excluded because their banners change daily), hashes the normalised page text and opens an issue when a page changes; a human reviews the original before any number is updated. These are maintenance alarms, not a claim that the policy is current in real time. The assistant answers from the local knowledge base and rule files only and does not query the latest policy online.

## Privacy

No backend, no account, no telemetry, and no third-party JavaScript. The web app works offline once installed. Chat history and API keys stay in the browser unless you explicitly choose to remember them. The assistant only sends the question and calculation context to the endpoint you configure.

## Development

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

Architecture is one-way: `views → components → stores → application → domain`. Every entry point calls the same calculation kernel. See [ARCHITECTURE.md](ARCHITECTURE.md) and [AGENTS.md](AGENTS.md).

## Docs

| Document | Contents |
|---|---|
| [docs/POSITIONING.md](docs/POSITIONING.md) | Product direction and information architecture |
| [docs/REALITY-AND-SCOPE.md](docs/REALITY-AND-SCOPE.md) | Real-world constraints and scope |
| [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) | Web, Docker, desktop, API, and cache setup |
| [docs/ENGINEERING.md](docs/ENGINEERING.md) | Local checks, CI, and release gates |
| [docs/CONTENT-REVIEW.md](docs/CONTENT-REVIEW.md) | Content cadence, source rules, and reviewer sign-off |
| [docs/VERSIONING.md](docs/VERSIONING.md) | Version and release policy |
| [ROADMAP.md](ROADMAP.md) | What is shipped and what comes next |
| [CONTRIBUTING.md](CONTRIBUTING.md) | How to contribute |
| [SECURITY.md](SECURITY.md) | Security model and reporting |
| [PRIVACY.md](PRIVACY.md) · [TERMS.md](TERMS.md) | Privacy and terms |

## License

[MIT](LICENSE)
