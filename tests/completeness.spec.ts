import { describe, expect, it } from 'vitest'
import { CITY_REGISTRY } from '../src/data/cities'
import { loadAllRules } from './helpers/rules'
import { POLICY_PARAM_KEYS, summarizeCompleteness, cityCompleteness } from '../src/utils/completeness'

describe('城市完整度账本', () => {
  const rules = loadAllRules()
  const summary = summarizeCompleteness(CITY_REGISTRY, rules)

  it('广东 21 市全部完成 9 项政策参数核验，0 项待核', () => {
    expect(summary.guangdong.cities).toBe(21)
    expect(summary.guangdong.complete).toBe(21)
    expect(summary.guangdong.incomplete).toBe(0)
    expect(summary.guangdong.unverifiedParams).toBe(0)
    expect(summary.guangdong.totalParams).toBe(21 * POLICY_PARAM_KEYS.length)
    expect(summary.guangdong.derivedParams).toBe(3)
  })

  it('全国 52 城：21 城已核完，其余 31 城只缺个体户核定所得率', () => {
    expect(summary.totals.cities).toBe(52)
    expect(summary.totals.complete).toBe(21)
    expect(summary.totals.incomplete).toBe(31)
    expect(summary.totals.unverifiedParams).toBe(31)
    const incomplete = summary.rows.filter(r => !r.complete)
    expect(incomplete).toHaveLength(31)
    for (const row of incomplete) {
      expect(row.province).not.toBe('广东')
      expect(row.gaps).toEqual(['soleItr'])
    }
  })

  it('平台计价 income 不计入政策参数分母', () => {
    expect(POLICY_PARAM_KEYS).not.toContain('income')
    expect(summary.totals.totalParams).toBe(52 * 9)
  })

  it('规则缺失时整城计为待核，不补 0 冒充已核', () => {
    const row = cityCompleteness({ value: 'x', label: '测试', province: '广东' }, null)
    expect(row.loaded).toBe(false)
    expect(row.complete).toBe(false)
    expect(row.unverified).toBe(9)
    expect(row.gapLabels).toHaveLength(9)
  })
})
