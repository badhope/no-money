import { describe, expect, it } from 'vitest'
import { CITY_OPTIONS } from '../src/data/cities'
import { cityChannelOf, CITY_CHANNELS } from '../src/data/cityChannels'
import { RIGHTS_CATALOG } from '../src/data/rights/catalog'
import {
  GRADUATE_FAQS,
  GRADUATE_HOTLINES,
  GRADUATE_ITEM_IDS,
  GRADUATE_ITEMS,
  GRADUATE_LESSONS,
  GRADUATE_NATIONAL_LINKS,
  GRADUATE_STAGES,
  GRADUATE_TOOLS,
  graduateItemsOfStage,
  graduateStageOfItem,
} from '../src/data/rights/graduate'

describe('毕业第一课：内容完整性与路口可达', () => {
  const byId = new Map(RIGHTS_CATALOG.map((item) => [item.id, item]))

  it('8 个该懂的常识、6 个阶段、13 件可办，结构不残缺', () => {
    expect(GRADUATE_LESSONS).toHaveLength(8)
    expect(GRADUATE_STAGES).toHaveLength(6)
    expect(GRADUATE_ITEM_IDS).toHaveLength(13)
    expect(GRADUATE_ITEMS).toHaveLength(13)
    expect(new Set(GRADUATE_ITEM_IDS).size).toBe(GRADUATE_ITEM_IDS.length)
    expect(new Set(GRADUATE_STAGES.map((s) => s.id)).size).toBe(6)
    expect(new Set(GRADUATE_LESSONS.map((l) => l.id)).size).toBe(8)
  })

  it('每个阶段的条目都真实存在、是 L2，且有步骤/材料/时限/官方入口', () => {
    for (const stage of GRADUATE_STAGES) {
      expect(stage.itemIds.length, stage.id).toBeGreaterThan(0)
      expect(stage.title.trim(), stage.id).not.toBe('')
      expect(stage.lede.trim(), stage.id).not.toBe('')
      expect(stage.tip.trim(), stage.id).not.toBe('')
      expect(graduateItemsOfStage(stage).map((i) => i.id)).toEqual(stage.itemIds)
      for (const id of stage.itemIds) {
        const item = byId.get(id)
        expect(item, id).toBeTruthy()
        expect(item?.level, id).toBe('L2')
        expect(item?.whatToDo.length, id).toBeGreaterThanOrEqual(3)
        expect(item?.materials?.length, id).toBeGreaterThan(0)
        expect(item?.officialUrl, id).toMatch(/^https?:\/\//)
        expect(graduateStageOfItem(id)?.id).toBe(stage.id)
      }
    }
  })

  it('该懂的 8 件事覆盖毕业生最常问的关键词', () => {
    const text = GRADUATE_LESSONS.map((l) => [
      l.title, l.plain, l.remember, ...l.details,
    ].join(' ')).join(' ')
    for (const keyword of ['五险一金', '劳动合同', '试用期', '社保', '医保', '公积金', '工资条', '个税', '档案']) {
      expect(text, `8 个常识没有覆盖「${keyword}」`).toContain(keyword)
    }
  })

  it('每个常识都有正文、记住句、补充说明，且关联的教程 / 入口合法', () => {
    for (const lesson of GRADUATE_LESSONS) {
      expect(lesson.title.length, lesson.id).toBeGreaterThan(4)
      expect(lesson.plain.length, lesson.id).toBeGreaterThan(20)
      expect(lesson.remember.length, lesson.id).toBeGreaterThan(8)
      expect(lesson.details.length, lesson.id).toBeGreaterThanOrEqual(3)
      if (lesson.itemId) expect(byId.has(lesson.itemId), `${lesson.id} -> ${lesson.itemId}`).toBe(true)
      if (lesson.service) expect(['social', 'medical', 'housing', 'employment']).toContain(lesson.service)
    }
  })

  it('6 条常见追问覆盖三方协议、试用期、社保、档案、辞职、租房', () => {
    expect(GRADUATE_FAQS).toHaveLength(6)
    const text = GRADUATE_FAQS.map((f) => f.q + ' ' + f.a).join(' ')
    for (const keyword of ['三方协议', '试用期', '社保', '档案', '辞职', '租房']) {
      expect(text, `FAQ 未覆盖「${keyword}」`).toContain(keyword)
    }
    for (const faq of GRADUATE_FAQS) {
      expect(faq.q.length).toBeGreaterThan(6)
      expect(faq.a.length).toBeGreaterThan(30)
    }
  })

  it('52 城都有本地官方入口，全国入口和热线齐全', () => {
    expect(CITY_CHANNELS).toHaveLength(52)
    expect(CITY_OPTIONS).toHaveLength(52)
    for (const city of CITY_OPTIONS) {
      expect(cityChannelOf(city.value), city.label).toBeTruthy()
    }
    expect(GRADUATE_NATIONAL_LINKS.length).toBeGreaterThanOrEqual(5)
    for (const link of GRADUATE_NATIONAL_LINKS) {
      expect(link.name.length).toBeGreaterThan(2)
      expect(link.url).toMatch(/^https:\/\//)
      expect(link.for.length).toBeGreaterThan(4)
    }
    expect(GRADUATE_HOTLINES.join(' ')).toContain('12333')
    expect(GRADUATE_HOTLINES.join(' ')).toContain('12329')
  })

  it('4 个顺手工具都指向站内可用路径', () => {
    expect(GRADUATE_TOOLS.length).toBe(4)
    for (const tool of GRADUATE_TOOLS) {
      expect(tool.to.startsWith('/'), tool.to).toBe(true)
      expect(tool.desc.length, tool.title).toBeGreaterThan(10)
    }
    expect(GRADUATE_TOOLS.map((t) => t.to)).toEqual(expect.arrayContaining(['/employee', '/planning', '/rights?tab=prep', '/guides']))
  })
})
