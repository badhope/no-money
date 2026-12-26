import { describe, expect, it } from 'vitest'
import { TROUBLE_PATHS } from '../src/data/rights/troublePaths'
import { OFFICIAL_CHANNELS } from '../src/data/rights/officialChannels'
import { RIGHTS_CATALOG } from '../src/data/rights/catalog'

describe('遇到麻烦 · 五条行动路径', () => {
  it('覆盖 5 类高频情况，每条都有 3 步先做、时限、坑和对应权益条目', () => {
    expect(TROUBLE_PATHS.map((p) => p.id)).toEqual(['wage', 'dismissed', 'injury', 'no-contract', 'overtime'])
    expect(new Set(TROUBLE_PATHS.map((p) => p.id)).size).toBe(5)
    for (const p of TROUBLE_PATHS) {
      expect(p.firstSteps, `${p.label} 应给 3 个先做的动作`).toHaveLength(3)
      expect(p.deadline.length, `${p.label} 缺时限`).toBeGreaterThan(8)
      expect(p.caution.length, `${p.label} 缺坑提醒`).toBeGreaterThan(8)
      expect(RIGHTS_CATALOG.some((item) => item.id === p.rightsItemId), `${p.label} 对应权益条目不存在`).toBe(true)
    }
  })

  it('每条路径都给出可用的官方渠道，链接只放官方域名', () => {
    const officialHost = /(\.gov\.cn|12351\.cn)$/
    for (const p of TROUBLE_PATHS) {
      expect(p.channels.length, `${p.label} 官方渠道太少`).toBeGreaterThanOrEqual(4)
      for (const key of p.channels) {
        const c = OFFICIAL_CHANNELS[key]
        expect(c, `未知官方渠道 ${key}`).toBeTruthy()
        if (c.url) {
          const host = new URL(c.url).hostname
          expect(host, `${c.name} 不是官方域名：${host}`).toMatch(officialHost)
        }
      }
    }
  })

  it('官方渠道里包含 12351 工会调解平台、12333、12348 与广东官方计算器', () => {
    expect(OFFICIAL_CHANNELS.union.url).toBe('https://web.zytjfw.12351.cn/')
    expect(OFFICIAL_CHANNELS.union.phone).toBe('12351')
    expect(OFFICIAL_CHANNELS.onlineMediation.phone).toBe('12333')
    expect(OFFICIAL_CHANNELS.legalAid.phone).toBe('12348')
    expect(OFFICIAL_CHANNELS.gdCalc.url).toMatch(/^https:\/\/ggfw\.hrss\.gd\.gov\.cn\//)
  })
})
