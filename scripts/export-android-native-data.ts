/**
 * 导出原生 Android 版使用的数据包（assets/data/app-data.json）。
 * 数据单一来源仍是 src/data/rights/*，避免原生端与 Web 端文案/条目漂移。
 */
import { mkdirSync, writeFileSync } from 'node:fs'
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

const payload = {
  version: '0.1.27',
  generatedAt: new Date().toISOString().slice(0, 10),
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
}

const out = resolve(process.cwd(), 'android/assets/data/app-data.json')
mkdirSync(resolve(process.cwd(), 'android/assets/data'), { recursive: true })
writeFileSync(out, JSON.stringify(payload))
console.log('wrote', out, 'bytes=', JSON.stringify(payload).length)
