/**
 * 大白话文案门禁（docs/REALITY-AND-SCOPE.md §6.7）
 *
 * 1. 承诺型禁用词（一键办理 / 内部渠道 / 必领 / 躺赚 / 最后机会 / 不转就亏）不得出现在 src 任何文案里。
 * 2. 引用型词语（包过 / 月入过万）只能出现在警示或引用语境里（同一行带「不要」「别」「？」或引号），
 *    不能被写成卖点或承诺。
 * 3. 人话词典里的术语在文案中出现时，至少有 1 处（同一条文案里）带着人话解释。
 */
import { describe, it, expect } from 'vitest'
import { readFileSync, readdirSync } from 'node:fs'
import { RIGHTS_CATALOG } from '../src/data/rights/catalog'
import { GUIDE_ITEMS } from '../src/utils/livingGuide'
import { RIGHTS_TEMPLATES } from '../src/data/rights/templates'
import { REALITY_FACTS } from '../src/utils/reality'
import { POLICIES, PROVINCE_POLICY_CHECKLIST, RELIEF_GUIDE } from '../src/data/policies'

function walk(dir: string, exts: string[]): string[] {
  const out: string[] = []
  for (const e of readdirSync(dir, { withFileTypes: true })) {
    const full = `${dir}/${e.name}`
    if (e.isDirectory()) out.push(...walk(full, exts))
    else if (exts.some((ext) => e.name.endsWith(ext))) out.push(full)
  }
  return out
}

const SRC_FILES = walk('src', ['.ts', '.vue'])

function collectStrings(value: unknown, out: string[] = []): string[] {
  if (typeof value === 'string') out.push(value)
  else if (Array.isArray(value)) for (const v of value) collectStrings(v, out)
  else if (value && typeof value === 'object') for (const v of Object.values(value)) collectStrings(v, out)
  return out
}

const CORPUS = collectStrings([
  RIGHTS_CATALOG,
  GUIDE_ITEMS,
  RIGHTS_TEMPLATES,
  REALITY_FACTS,
  POLICIES,
  PROVINCE_POLICY_CHECKLIST,
  RELIEF_GUIDE,
])

/** 承诺型禁用词：任何地方都不许出现。 */
const BANNED_PROMISES = ['一键办理', '内部渠道', '必领', '躺赚', '最后机会', '不转就亏']

/** 引用型词语：只能在警示 / 引用语境里出现。 */
const QUOTED_ONLY = ['包过', '月入过万']
const QUOTE_OR_WARNING = /不要|别|？|\?|「|」|“|”/

/** §6.7 人话词典：术语 → 同一条文案里应出现的人话说法。 */
const PLAIN_TERMS: Array<{ term: string; gloss: RegExp }> = [
  { term: '缴费基数', gloss: /工资档/ },
  { term: '社平工资', gloss: /平均工资/ },
  { term: '视同缴费年限', gloss: /国家认/ },
  { term: '统筹区', gloss: /社保池子/ },
  { term: '封顶线', gloss: /最高报销|最多报/ },
  { term: '连续缴费', gloss: /不断缴|中间断/ },
  { term: '非因本人意愿中断就业', gloss: /不是你自己主动辞职|不是自己主动辞职/ },
  { term: '不完全符合确立劳动关系情形', gloss: /标准劳动关系/ },
  { term: '劳动能力鉴定', gloss: /几级伤残/ },
  { term: '经济补偿', gloss: /1 个月工资/ },
]

describe('大白话文案门禁', () => {
  it('承诺型禁用词不出现在 src 任何文件里', () => {
    for (const file of SRC_FILES) {
      const text = readFileSync(file, 'utf8')
      for (const word of BANNED_PROMISES) {
        expect(text.includes(word), `${file} 出现禁用词「${word}」`).toBe(false)
      }
    }
  })

  it('包过 / 月入过万只出现在警示或引用语境里', () => {
    for (const file of SRC_FILES) {
      const lines = readFileSync(file, 'utf8').split('\n')
      for (const word of QUOTED_ONLY) {
        for (const line of lines) {
          if (!line.includes(word)) continue
          expect(
            QUOTE_OR_WARNING.test(line),
            `${file} 把「${word}」写成了卖点：${line.trim().slice(0, 80)}`,
          ).toBe(true)
        }
      }
    }
  })

  it('人话词典里的术语出现时，至少有一处带着人话解释', () => {
    for (const { term, gloss } of PLAIN_TERMS) {
      const hits = CORPUS.filter((s) => s.includes(term))
      if (hits.length === 0) continue
      expect(
        hits.some((s) => gloss.test(s)),
        `「${term}」在文案里出现 ${hits.length} 处，却没有任何一处带人话解释`,
      ).toBe(true)
    }
  })
})