/**
 * 城市完整度账本：按「政策参数」统计每城是否已核完。
 *
 * 口径：
 * - 9 项政策参数 = 养老基数 / 养老费率办法 / 医保基数 / 医保费率 / 个税税率表 /
 *   最低工资 / 养老金计发基数 / 个体户增值税 / 个体户核定所得率。
 * - `income`（平台计价）不纳入：它需要用户用自己 APP 的流水覆盖，不是政府政策参数。
 * - official 与 derived 都算「已核」；unverified 或缺失算「待核」。
 */
import type { CityRule, SourceRef } from '../types'

export const POLICY_PARAM_KEYS = [
  'pension',
  'pensionRate',
  'medical',
  'medicalRate',
  'tax',
  'minimumWage',
  'retirement',
  'soleVat',
  'soleItr',
] as const

export type PolicyParamKey = typeof POLICY_PARAM_KEYS[number]

export const POLICY_PARAM_LABELS: Record<PolicyParamKey, string> = {
  pension: '养老缴费基数',
  pensionRate: '养老缴费办法',
  medical: '医保缴费基数',
  medicalRate: '医保缴费费率',
  tax: '个税税率表',
  minimumWage: '最低工资',
  retirement: '养老金计发基数',
  soleVat: '个体户增值税',
  soleItr: '个体户核定所得率',
}

export interface CityCompleteness {
  city: string
  name: string
  province: string
  loaded: boolean
  total: number
  official: number
  derived: number
  unverified: number
  /** 待核验的参数 key 列表 */
  gaps: PolicyParamKey[]
  /** 待核验参数的中文标签 */
  gapLabels: string[]
  complete: boolean
}

export interface CompletenessTotals {
  cities: number
  loaded: number
  complete: number
  incomplete: number
  totalParams: number
  verifiedParams: number
  officialParams: number
  derivedParams: number
  unverifiedParams: number
}

export interface CompletenessSummary {
  rows: CityCompleteness[]
  totals: CompletenessTotals
  /** 广东 21 市的范围统计（省级做透的验收口径） */
  guangdong: CompletenessTotals
  /** 广东以外城市统计 */
  elsewhere: CompletenessTotals
}

type CityLike = { value: string; label: string; province: string }

function confidenceOf(rule: CityRule, key: PolicyParamKey): SourceRef['confidence'] | 'missing' {
  const src = (rule.sources as Record<string, { confidence?: string } | undefined>)?.[key]
  const c = src?.confidence
  return c === 'official' || c === 'derived' || c === 'unverified' ? c : 'missing'
}

export function cityCompleteness(city: CityLike, rule: CityRule | null | undefined): CityCompleteness {
  const gaps: PolicyParamKey[] = []
  let official = 0
  let derived = 0
  let unverified = 0
  if (!rule) {
    for (const key of POLICY_PARAM_KEYS) gaps.push(key)
    unverified = POLICY_PARAM_KEYS.length
  } else {
    for (const key of POLICY_PARAM_KEYS) {
      const c = confidenceOf(rule, key)
      if (c === 'official') official++
      else if (c === 'derived') derived++
      else {
        unverified++
        gaps.push(key)
      }
    }
  }
  return {
    city: city.value,
    name: rule?.cityName || city.label,
    province: city.province,
    loaded: Boolean(rule),
    total: POLICY_PARAM_KEYS.length,
    official,
    derived,
    unverified,
    gaps,
    gapLabels: gaps.map((k) => POLICY_PARAM_LABELS[k]),
    complete: gaps.length === 0,
  }
}

function emptyTotals(): CompletenessTotals {
  return { cities: 0, loaded: 0, complete: 0, incomplete: 0, totalParams: 0, verifiedParams: 0, officialParams: 0, derivedParams: 0, unverifiedParams: 0 }
}

function addRow(t: CompletenessTotals, row: CityCompleteness) {
  t.cities++
  if (row.loaded) t.loaded++
  if (row.complete) t.complete++
  else t.incomplete++
  t.totalParams += row.total
  t.verifiedParams += row.official + row.derived
  t.officialParams += row.official
  t.derivedParams += row.derived
  t.unverifiedParams += row.unverified
}

export function summarizeCompleteness(
  cities: CityLike[],
  rulesByCity: Record<string, CityRule | null | undefined>,
): CompletenessSummary {
  const rows = cities.map((city) => cityCompleteness(city, rulesByCity[city.value]))
  const totals = emptyTotals()
  const guangdong = emptyTotals()
  const elsewhere = emptyTotals()
  for (const row of rows) {
    addRow(totals, row)
    addRow(row.province === '广东' ? guangdong : elsewhere, row)
  }
  return { rows, totals, guangdong, elsewhere }
}
