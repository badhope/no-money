import { describe, expect, it } from 'vitest'
import { CITY_OPTIONS } from '../src/data/cities'
import { cityChannelOf } from '../src/data/cityChannels'
import {
  IDENTITY_OPTIONS,
  RIGHTS_CATALOG,
  getRightsForSituation,
} from '../src/data/rights/catalog'
import {
  PATH_ROLE_IDS,
  ROLE_CARDS,
  ROLE_GUIDES,
  ROLE_GUIDE_ENTRY_IDS,
  resolvePathRole,
  roleRoute,
  stageOfItem,
} from '../src/data/rights/roles'

describe('多身份第一课：角色数据完整性', () => {
  const byId = new Map(RIGHTS_CATALOG.map((item) => [item.id, item]))

  it('首页五张角色卡 + 六种向导身份，实习生和待业都能选', () => {
    expect(ROLE_CARDS).toHaveLength(5)
    expect(new Set(ROLE_CARDS.map((r) => r.id)).size).toBe(5)
    expect(ROLE_CARDS.map((r) => r.id)).toEqual(['intern', 'new-grad', 'employed', 'flex', 'jobseeker'])
    for (const card of ROLE_CARDS) {
      expect(card.cardTitle.length, card.id).toBeGreaterThan(2)
      expect(card.cardHint.length, card.id).toBeGreaterThan(8)
      expect(card.route.startsWith('/'), card.id).toBe(true)
    }
    expect(IDENTITY_OPTIONS.map((o) => o.value)).toEqual(['intern', 'new-grad', 'employee', 'flex', 'jobseeker', 'unsure'])
    expect(roleRoute('new-grad')).toBe('/graduate')
    expect(roleRoute('intern')).toBe('/path?role=intern')
    expect(resolvePathRole('employed')).toBe('employed')
    expect(resolvePathRole('new-grad')).toBe('intern')
    expect(resolvePathRole(undefined)).toBe('intern')
  })

  it.each(PATH_ROLE_IDS)('%s 角色有完整常识卡、步骤、FAQ、工具和 AI 提示', (role) => {
    const guide = ROLE_GUIDES[role]
    expect(guide.lessons.length, role).toBeGreaterThanOrEqual(6)
    expect(guide.stages.length, role).toBeGreaterThanOrEqual(4)
    expect(guide.faqs.length, role).toBeGreaterThanOrEqual(5)
    expect(guide.tools.length, role).toBeGreaterThanOrEqual(4)
    expect(guide.aiPrompt.length, role).toBeGreaterThan(40)
    expect(guide.titleEm.length, role).toBeGreaterThan(3)
    expect(guide.checklistTitle, role).toContain('第一课')

    for (const lesson of guide.lessons) {
      expect(lesson.title.length, lesson.id).toBeGreaterThan(4)
      expect(lesson.plain.length, lesson.id).toBeGreaterThan(20)
      expect(lesson.remember.length, lesson.id).toBeGreaterThan(8)
      expect(lesson.details.length, lesson.id).toBeGreaterThanOrEqual(3)
    }
    for (const faq of guide.faqs) {
      expect(faq.q.length, role).toBeGreaterThan(4)
      expect(faq.a.length, role).toBeGreaterThan(20)
    }
    for (const tool of guide.tools) {
      expect(tool.to.startsWith('/') || tool.to.startsWith('__'), `${role}/${tool.title}`).toBe(true)
      expect(tool.desc.length, tool.title).toBeGreaterThan(8)
    }
  })

  it.each(PATH_ROLE_IDS)('%s 的步骤条目全部存在且是 L2，去重后与清单一致', (role) => {
    const guide = ROLE_GUIDES[role]
    const ids = new Set<string>()
    for (const stage of guide.stages) {
      expect(stage.itemIds.length, `${role}/${stage.id}`).toBeGreaterThan(0)
      expect(stage.title.trim(), `${role}/${stage.id}`).not.toBe('')
      expect(stage.lede.trim(), `${role}/${stage.id}`).not.toBe('')
      expect(stage.tip.trim(), `${role}/${stage.id}`).not.toBe('')
      for (const id of stage.itemIds) {
        const item = byId.get(id)
        expect(item, `${role}/${stage.id}/${id}`).toBeTruthy()
        expect(item?.level, `${role}/${id}`).toBe('L2')
        expect(item?.whatToDo.length, id).toBeGreaterThanOrEqual(3)
        expect(item?.materials?.length, id).toBeGreaterThan(0)
        expect(item?.deadline, id).toBeTruthy()
        expect(item?.officialUrl, id).toMatch(/^https?:\/\//)
        expect(stageOfItem(guide.stages, id)?.id).toBe(stage.id)
        ids.add(id)
      }
    }
    expect(Array.from(ids)).toEqual(ROLE_GUIDE_ENTRY_IDS[role])
    for (const lesson of guide.lessons) {
      if (!lesson.itemId) continue
      expect(byId.has(lesson.itemId), `${role}/${lesson.id} -> ${lesson.itemId}`).toBe(true)
      expect(ids.has(lesson.itemId), `${role}/${lesson.id} 对应条目未出现在任何阶段`).toBe(true)
    }
  })

  it('每种角色的常识覆盖该群体最关键的问题', () => {
    const must: Record<(typeof PATH_ROLE_IDS)[number], string[]> = {
      intern: ['实习协议', '报酬', '意外险', '转正', '押'],
      employed: ['工资条', '社保', '公积金', '个税', '合同', '经济补偿'],
      flex: ['养老', '医保', '补贴', '职业伤害', '个税'],
      jobseeker: ['失业金', '医保', '公共就业', '灵活就业', '重新'],
    }
    for (const role of PATH_ROLE_IDS) {
      const text = ROLE_GUIDES[role].lessons.map((l) => [l.title, l.plain, l.remember, ...l.details].join(' ')).join(' ')
      for (const kw of must[role]) expect(text, `${role} 缺「${kw}」`).toContain(kw)
    }
  })

  it('52 城入口在角色页仍全部可用', () => {
    expect(CITY_OPTIONS).toHaveLength(52)
    for (const c of CITY_OPTIONS) expect(cityChannelOf(c.value), c.label).toBeTruthy()
  })

  it('向导按新身份能推对应条目（实习生 / 待业）', () => {
    const intern = getRightsForSituation('guangzhou', 'intern', 'first-job')
    expect(intern.length).toBeGreaterThanOrEqual(3)
    expect(intern.length).toBeLessThanOrEqual(7)
    expect(intern.map((i) => i.id)).toContain('right-intern-agreement')
    expect(intern.every((i) => i.audience.includes('all') || i.audience.includes('intern'))).toBe(true)

    const jobseeker = getRightsForSituation('guangzhou', 'jobseeker', 'unemployment')
    expect(jobseeker.length).toBeGreaterThanOrEqual(3)
    expect(jobseeker.length).toBeLessThanOrEqual(7)
    expect(jobseeker.every((i) => i.audience.includes('all') || i.audience.includes('jobseeker'))).toBe(true)
    expect(jobseeker.map((i) => i.id)).toContain('right-unemployment-claim')
  })
})
