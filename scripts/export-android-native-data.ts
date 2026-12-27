/**
 * 导出原生 Android 版使用的数据包：
 *   - android/assets/data/app-data.json（随 APK 内置）
 *   - site/android/app-data.json + site/android/latest.json（GitHub Pages 在线增量更新）
 * 数据单一来源仍是 src/data/rights/*、src/data/cityChannels.ts、public/rules/*.json，
 * 避免原生端与 Web 端文案/条目/计算参数漂移。
 *
 * 发新版数据：把 DATA_VERSION 改成新的日期序号，重跑本脚本，提交 site/android 与 android/assets。
 */
import { createHash } from 'node:crypto'
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs'
import { resolve } from 'node:path'
import {
  GRADUATE_FAQS,
  GRADUATE_HOTLINES,
  GRADUATE_LESSONS,
  GRADUATE_NATIONAL_LINKS,
  GRADUATE_STAGES,
  GRADUATE_TOOLS,
} from '../src/data/rights/graduate'
import { ROLE_CARDS, ROLE_GUIDES } from '../src/data/rights/roles'
import { RIGHTS_CATALOG } from '../src/data/rights/catalog'
import { CITY_CHANNELS } from '../src/data/cityChannels'
import { WORKBENCH_LESSON_IDS } from '../src/data/firstLesson/workbench'

const DATA_VERSION = '2026.12.28.1'
const PUBLISHED_AT = '2026-12-28'
const APP_VERSION_CODE = 4100
const APP_VERSION_NAME = '0.4.1'
const APP_DOWNLOAD_URL = 'https://github.com/badhope/no-money/releases/latest'

const graduate = {
  id: 'graduate',
  quickLabel: '刚毕业',
  badge: '第一次工作',
  crumb: '毕业第一课 / 第一次上班',
  kicker: '写给刚毕业、第一次上班的你',
  titleLead: '第一次走进社会，',
  titleEm: '先把这几件事弄明白',
  titleTail: '。',
  lede: '写给刚毕业、第一次上班的你：先用大白话讲清五险一金、劳动合同、医保、公积金、工资条、个税和档案，再给你一张能打勾的清单，和 52 个城市的本地官方入口。',
  mapTitle: '6 步路线',
  mapFoot: '本机打勾 · 只存本机 · 不上传',
  lessonsKicker: '该懂的',
  lessonsTitleEm: '听不懂术语也没关系',
  lessonsLede: '每张卡先给一句人话；点开“多知道一点”再看补充，不用一次背完。',
  stepsTitleLead: '照着这 6 步走，',
  stepsTitleEm: `${GRADUATE_STAGES.flatMap((s) => s.itemIds).length} 件事都有教程`,
  stepsLede: '每条都写了步骤、材料、时限和官方入口；先办当前最相关的一步，不用一次全办完。',
  checklistTitle: '毕业第一课 · 新人清单',
  lessons: GRADUATE_LESSONS,
  stages: GRADUATE_STAGES,
  faqs: GRADUATE_FAQS,
  tools: GRADUATE_TOOLS,
  aiPrompt: '我是刚毕业的大学生，第一次工作什么都不懂。请按顺序告诉我：离校前、签劳动合同、入职交社保医保公积金、第一份工资和个税，分别要注意什么、带什么材料、去哪里办。只写有官方依据的内容。',
}

const catalogIds = new Set(RIGHTS_CATALOG.map((i) => i.id))

type ScenarioSeed = { id: string; kicker: string; title: string; subtitle: string; roles: string; items: [string, string][] }
const SCENARIO_SEEDS: ScenarioSeed[] = [
  {
    id: 'onboard',
    kicker: '第一次入职',
    title: '入职前 30 分钟',
    subtitle: '签合同、试用期、社保、工资条、档案：一次看全，少被坑一遍。',
    roles: '刚毕业 / 实习生 / 第一次工作',
    items: [
      ['right-grad-contract', '签字前'],
      ['right-probation', '入职前'],
      ['right-grad-social', '入职 30 日内'],
      ['right-grad-paycheck', '第一个发薪日'],
      ['right-grad-tax-app', '每年 12 月确认次年'],
      ['right-grad-archive', '离校前'],
    ],
  },
  {
    id: 'resign',
    kicker: '离职当天',
    title: '离职不踩坑',
    subtitle: '通知怎么写、记录怎么查、失业金和社保怎么接，按顺序办。',
    roles: '已就业 / 换工作',
    items: [
      ['right-resignation', '提离职前'],
      ['right-social-record', '离职前对账'],
      ['right-contract-renewal', '合同到期前'],
      ['right-unemployment-registration', '解除后尽快'],
      ['right-unemployment-claim', '解除后尽快'],
      ['right-social-transfer', '新参保后'],
    ],
  },
  {
    id: 'fired',
    kicker: '被辞退 / 欠薪',
    title: '先留证据，再走流程',
    subtitle: '欠薪、乱扣款、没合同、加班费：从当天取证到监察、仲裁、法援。',
    roles: '所有劳动者',
    items: [
      ['right-wage-arrears', '发现欠薪当天'],
      ['right-overtime-pay', '在职期间尽早'],
      ['right-written-contract', '知道权利受损后'],
      ['right-labor-inspection', '违法行为 2 年内'],
      ['right-arbitration', '离职后 1 年内'],
      ['right-legal-aid', '越早咨询越好'],
      ['right-injury-report', '单位 30 日内 / 个人 1 年内'],
    ],
  },
  {
    id: 'transfer',
    kicker: '跨城换工作',
    title: '社保医保怎么跟着走',
    subtitle: '换城市前查记录，新参保后办转移，异地就医先备案。',
    roles: '已就业 / 跨城流动',
    items: [
      ['right-social-record', '转移前先对账'],
      ['right-social-transfer', '新参保后尽快'],
      ['right-medical-cross-city', '就医前先备案'],
      ['right-medical-reimburse', '就医后按当地时限'],
      ['right-housing-fund-loan', '交定金前先预审'],
      ['right-unemployment-registration', '解除后尽快'],
    ],
  },
  {
    id: 'unemployment',
    kicker: '失业空窗期',
    title: '把失业金和医保接上',
    subtitle: '先登记、再申领，医保别断，免费公共就业服务也用起来。',
    roles: '待业求职 / 被辞退 / 换工作',
    items: [
      ['right-unemployment-registration', '解除后尽快'],
      ['right-unemployment-claim', '解除后尽快'],
      ['right-grad-medical', '离职后尽快'],
      ['right-public-employment', '失业 / 换工作后'],
      ['right-vocational-subsidy', '证书核发后'],
      ['right-flex-registration', '参保 / 申请补贴前'],
    ],
  },
  {
    id: 'grad-subsidy',
    kicker: '毕业生补贴',
    title: '该查的补贴和优惠',
    subtitle: '就业补贴、见习补贴、技能提升补贴、租房提取与个税扣除，别错过申报期。',
    roles: '刚毕业 / 毕业两年内',
    items: [
      ['right-new-grad', '毕业 / 入职后按申报期'],
      ['right-vocational-subsidy', '证书核发后'],
      ['right-grad-archive', '离校前'],
      ['right-flex-subsidy', '符合条件按当地申报期'],
      ['right-grad-tax-app', '每年 12 月确认次年'],
      ['right-housing-fund', '租房 / 装修按当地时限'],
    ],
  },
  {
    id: 'intern',
    kicker: '实习生',
    title: '实习前先谈清这 5 件事',
    subtitle: '协议、报酬、意外险、留用条件和受伤找谁：先说清再干活。',
    roles: '在校实习生',
    items: [
      ['right-intern-agreement', '实习开始前'],
      ['right-probation', '留用入职前'],
      ['right-intern-safety', '受伤 / 欠薪当天'],
      ['right-grad-paycheck', '每次发报酬后'],
      ['right-wage-arrears', '欠薪越早取证越好'],
    ],
  },
  {
    id: 'flex',
    kicker: '灵活就业',
    title: '自己交社保与领补贴',
    subtitle: '先登记参保，选对医保和缴费档位，符合条件别错过社保补贴。',
    roles: '灵活就业 / 自由职业 / 骑手',
    items: [
      ['right-flex-registration', '参保 / 申请补贴前'],
      ['right-flex-subsidy', '按当地集中申报期'],
      ['right-grad-medical', '参保后尽快'],
      ['right-tax-annual', '次年 3–6 月'],
      ['right-vocational-subsidy', '证书核发后'],
      ['right-injury-report', '单位 30 日内 / 个人 1 年内'],
    ],
  },
]

for (const s of SCENARIO_SEEDS) {
  for (const [id] of s.items) if (!catalogIds.has(id)) throw new Error(`scenario ${s.id} references missing catalog item ${id}`)
}
const scenarios = SCENARIO_SEEDS.map((s) => ({
  id: s.id,
  kicker: s.kicker,
  title: s.title,
  subtitle: s.subtitle,
  roles: s.roles,
  items: s.items.map(([id, when]) => ({ id, when })),
}))

interface CityCalc {
  city: string
  name: string
  year: number
  lastCheckedAt: string
  pensionMin: number
  pensionMax: number
  pensionRate: number
  medicalMin: number
  medicalMax: number
  medicalRate: number
  minWage: number
  pensionSourceTitle: string
  pensionSourceUrl: string
  pensionSourceConfidence: string
  medicalSourceTitle: string
  medicalSourceUrl: string
  medicalSourceConfidence: string
  hourlyWage: number
  retirementBase: number
  retirementBaseYear: number
  quickSources: Array<{ key: string; label: string; title: string; url: string; date: string; confidence: string; issuedBy: string }>
}
const cityCalc: Record<string, CityCalc> = {}
for (const c of CITY_CHANNELS) {
  const raw = JSON.parse(readFileSync(resolve(process.cwd(), `public/rules/${c.city}.json`), 'utf8')) as {
    cityName?: string
    year?: number
    lastCheckedAt?: string
    benefit?: { pension?: { baseMin?: number; baseMax?: number; rate?: number }; medical?: { baseMin?: number; baseMax?: number; rate?: number } }
    minimumWage?: { monthly?: number; nonFullTimeHourly?: number }
    retirement?: { benefitBaseMonthly?: number; benefitBaseYear?: number }
    sources?: Record<string, { title?: string; url?: string; confidence?: string; retrievedAt?: string; issuedBy?: string }>
  }
  const p = raw.benefit?.pension
  const m = raw.benefit?.medical
  if (!p || !m || !(p.baseMin && p.baseMax && p.rate && m.baseMin && m.baseMax && m.rate)) {
    throw new Error(`city rule missing pension/medical calc params: ${c.city}`)
  }
  cityCalc[c.city] = {
    city: c.city,
    name: c.label,
    year: raw.year ?? 0,
    lastCheckedAt: raw.lastCheckedAt ?? '',
    pensionMin: p.baseMin,
    pensionMax: p.baseMax,
    pensionRate: p.rate,
    medicalMin: m.baseMin,
    medicalMax: m.baseMax,
    medicalRate: m.rate,
    minWage: raw.minimumWage?.monthly ?? 0,
    pensionSourceTitle: raw.sources?.pension?.title ?? '',
    pensionSourceUrl: raw.sources?.pension?.url ?? '',
    pensionSourceConfidence: raw.sources?.pension?.confidence ?? '',
    medicalSourceTitle: raw.sources?.medical?.title ?? '',
    medicalSourceUrl: raw.sources?.medical?.url ?? '',
    medicalSourceConfidence: raw.sources?.medical?.confidence ?? '',
    hourlyWage: raw.minimumWage?.nonFullTimeHourly ?? 0,
    retirementBase: raw.retirement?.benefitBaseMonthly ?? 0,
    retirementBaseYear: raw.retirement?.benefitBaseYear ?? 0,
    quickSources: [
      ['pension', '养老基数'],
      ['medical', '医保'],
      ['minimumWage', '最低工资'],
      ['retirement', '养老金计发基数'],
    ].flatMap(([key, label]) => {
      const src = raw.sources?.[key]
      if (!src || !src.url) return []
      return [{
        key,
        label,
        title: src.title ?? '',
        url: src.url,
        date: src.retrievedAt ?? '',
        confidence: src.confidence ?? '',
        issuedBy: src.issuedBy ?? '',
      }]
    }),
  }
}

const changelog = [
  {
    version: DATA_VERSION,
    date: PUBLISHED_AT,
    changes: [
      '首次启动引导：先选身份与城市，只存本机，随时可改。',
      '52 城本地政策速查：最低工资、养老/医保基数与费率、养老金计发基数及官方依据链接。',
      '本地问答升级为结构化回答：先做什么、带什么、去哪办、时限与注意。',
      '保留情景包、计算器、联网更新、提醒、导出、材料夹与桌面组件等全部功能。',
    ],
  },
]

const payload = {
  schema: 2,
  dataVersion: DATA_VERSION,
  publishedAt: PUBLISHED_AT,
  version: DATA_VERSION,
  changelog,
  stats: {
    cities: CITY_CHANNELS.length,
    catalog: RIGHTS_CATALOG.length,
    l2: RIGHTS_CATALOG.filter((i) => i.level === 'L2').length,
  },
  cards: ROLE_CARDS,
  guides: { graduate, intern: ROLE_GUIDES.intern, employed: ROLE_GUIDES.employed, flex: ROLE_GUIDES.flex, jobseeker: ROLE_GUIDES.jobseeker },
  workbench: WORKBENCH_LESSON_IDS,
  catalog: RIGHTS_CATALOG.map((i) => ({
    id: i.id,
    title: i.title,
    oneLiner: i.oneLiner,
    whatToDo: i.whatToDo,
    whatToGet: i.whatToGet,
    whereToGo: i.whereToGo,
    officialUrl: i.officialUrl ?? '',
    deadline: i.deadline ?? '',
    materials: i.materials ?? [],
    caution: i.caution ?? '',
    lastVerified: i.lastVerified,
    level: i.level,
  })),
  cities: CITY_CHANNELS,
  nationalLinks: GRADUATE_NATIONAL_LINKS,
  hotlines: GRADUATE_HOTLINES,
  scenarios,
  cityCalc,
}

const json = JSON.stringify(payload)
const sha256 = createHash('sha256').update(json, 'utf8').digest('hex')
const androidOut = resolve(process.cwd(), 'android/assets/data/app-data.json')
const siteDir = resolve(process.cwd(), 'site/android')
mkdirSync(resolve(process.cwd(), 'android/assets/data'), { recursive: true })
mkdirSync(siteDir, { recursive: true })
writeFileSync(androidOut, json)
writeFileSync(resolve(siteDir, 'app-data.json'), json)
const manifest = {
  schema: 2,
  dataVersion: DATA_VERSION,
  publishedAt: PUBLISHED_AT,
  appVersionName: APP_VERSION_NAME,
  appVersionCode: APP_VERSION_CODE,
  appDownloadUrl: APP_DOWNLOAD_URL,
  dataUrl: 'app-data.json',
  size: Buffer.byteLength(json, 'utf8'),
  sha256,
  notes: changelog[0].changes,
}
writeFileSync(resolve(siteDir, 'latest.json'), JSON.stringify(manifest, null, 2) + '\n')
console.log('wrote', androidOut, 'bytes=', info(json.length), 'sha256=', sha256)
console.log('wrote', resolve(siteDir, 'app-data.json'), 'and latest.json')
function info(n: number) { return n }
