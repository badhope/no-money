import { readFileSync } from 'node:fs'
import { describe, expect, it } from 'vitest'
import { normalizeHtml } from '../scripts/watch-sources'

describe('官方来源巡检', () => {
  it('正文归一化去掉脚本、样式、注释与标签，并解码常见实体', () => {
    const html = '<html><head><style>.x{color:red}</style><script>var t=1</script></head><body><!-- c --><h1>广东省&nbsp;最低工资</h1><p>2,680 元 &amp; 25.4 元/小时</p></body></html>'
    expect(normalizeHtml(html)).toBe('广东省 最低工资 2,680 元 & 25.4 元/小时')
  })

  it('纯动态内容变化会改变归一化结果', () => {
    expect(normalizeHtml('<p>2026 年标准：2,680 元</p>')).not.toBe(normalizeHtml('<p>2027 年标准：2,800 元</p>'))
  })

  it('基线覆盖 300+ 官方 URL，巡检状态结构完整', () => {
    const baseline = JSON.parse(readFileSync('public/data/source-watch.json', 'utf8')) as { generatedAt: string; targets: Record<string, { hash: string | null; label: string; group: string }> }
    const urls = Object.keys(baseline.targets)
    expect(urls.length).toBeGreaterThan(300)
    expect(baseline.generatedAt).toBeTruthy()
    const groups = new Set(Object.values(baseline.targets).map(t => t.group))
    expect(groups.has('rule')).toBe(true)
    expect(groups.has('policy')).toBe(true)
    expect(groups.has('city-channel')).toBe(true)

    const status = JSON.parse(readFileSync('public/data/source-watch-status.json', 'utf8')) as { checkedAt: string; total: number; ok: number; changed: number; unreachable: number; changes: unknown[]; unreachableTargets: unknown[] }
    expect(status.total).toBe(urls.length)
    expect(status.ok + status.unreachable).toBe(status.total)
    expect(status.changes.length).toBe(status.changed)
    expect(status.unreachableTargets.length).toBe(status.unreachable)
    expect(status.checkedAt).toMatch(/^\d{4}-\d{2}-\d{2}T/)
  })

  it('更新日志记录 0.1.7 广东 21 市接入', () => {
    const log = JSON.parse(readFileSync('public/data/update-log.json', 'utf8')) as { entries: Array<{ version: string; title: string; items: string[] }> }
    const entry = log.entries.find(e => e.version === '0.1.7')
    expect(entry).toBeTruthy()
    expect(entry!.title).toContain('广东 21 市')
    expect(entry!.items.join('\n')).toContain('18 市')
  })
})
