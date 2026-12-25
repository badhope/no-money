#!/usr/bin/env tsx
/**
 * 官方来源巡检：自动抓取规则库 / 政策库 / 办事入口里登记的官方 URL，
 * 对正文做归一化 hash，与基线比较，发现「原文页面内容变了」就标出来。
 *
 * 它不能替人判断新政策怎么算，但能保证：
 * 1. 来源变了会被发现（每日定时跑 + 手动触发）；
 * 2. 哪些页面打不开、哪些正常，有账可查；
 * 3. 应用内「数据溯源」直接读取巡检状态，不假装实时秒级刷新。
 *
 * 用法：
 *   npm run watch:sources            # 巡检；发现变化退出码 1（CI 用它开 issue）
 *   npm run watch:sources -- --update  # 人工复核后刷新基线
 *
 * 状态文件：
 *   public/data/source-watch.json        基线（url → hash / lastSeenAt）
 *   public/data/source-watch-status.json 最近一次巡检结果（应用 UI 读取）
 */
import { createHash } from 'node:crypto'
import { existsSync, mkdirSync, readFileSync, readdirSync, writeFileSync } from 'node:fs'
import { join, resolve } from 'node:path'
import { CITY_REGISTRY } from '../src/data/cities'
import { CITY_CHANNELS, CITY_SERVICE_LABELS, CITY_SERVICE_ORDER } from '../src/data/cityChannels'
import { PROVINCE_CHANNELS } from '../src/data/provinceChannels'
import { POLICIES } from '../src/data/policies'

const ROOT = resolve(import.meta.dirname ?? '.', '..')
const RULES_DIR = join(ROOT, 'public', 'rules')
const DATA_DIR = join(ROOT, 'public', 'data')
const BASELINE = join(DATA_DIR, 'source-watch.json')
const STATUS = join(DATA_DIR, 'source-watch-status.json')
const TIMEOUT_MS = 15_000
const CONCURRENCY = 8

export function normalizeHtml(html: string): string {
  return html
    .replace(/<!--[\s\S]*?-->/g, ' ')
    .replace(/<(script|style|noscript)[^>]*>[\s\S]*?<\/\1>/gi, ' ')
    .replace(/<[^>]+>/g, ' ')
    .replace(/&nbsp;/gi, ' ')
    .replace(/&amp;/gi, '&')
    .replace(/&lt;/gi, '<')
    .replace(/&gt;/gi, '>')
    .replace(/&quot;/gi, '"')
    .replace(/&#39;/g, "'")
    .replace(/&#x([0-9a-f]+);/gi, (_, hex) => String.fromCodePoint(parseInt(hex, 16)))
    .replace(/&#(\d+);/g, (_, dec) => String.fromCodePoint(Number(dec)))
    .replace(/\s+/g, ' ')
    .trim()
}

function sha256(text: string): string {
  return createHash('sha256').update(text).digest('hex')
}

interface Target { url: string; label: string; group: 'rule' | 'policy' | 'city-channel' | 'province-channel' }
interface BaselineEntry { hash: string | null; label: string; group: string; lastSeenAt: string; httpStatus?: number }
interface Baseline { generatedAt: string; targets: Record<string, BaselineEntry> }
interface WatchStatus {
  checkedAt: string
  total: number
  ok: number
  changed: number
  unreachable: number
  changes: Array<{ url: string; label: string; before: string; after: string }>
  unreachableTargets: Array<{ url: string; label: string; httpStatus?: number }>
}

function isHttpUrl(url: unknown): url is string {
  return typeof url === 'string' && /^https?:\/\//i.test(url)
}

function collectTargets(): Target[] {
  const map = new Map<string, Target>()
  const add = (url: unknown, label: string, group: Target['group']) => {
    if (!isHttpUrl(url)) return
    const clean = url.trim()
    if (!map.has(clean)) map.set(clean, { url: clean, label, group })
  }

  const cityName = new Map(CITY_REGISTRY.map(c => [c.value, c.label]))
  const files = readdirSync(RULES_DIR).filter(f => f.endsWith('.json')).sort()
  for (const file of files) {
    const rule = JSON.parse(readFileSync(join(RULES_DIR, file), 'utf8')) as {
      cityName?: string
      sources?: Record<string, { url?: string }>
    }
    const name = cityName.get(file.replace('.json', '')) || rule.cityName || file.replace('.json', '')
    for (const [key, src] of Object.entries(rule.sources ?? {})) add(src?.url, `${name}·${key}`, 'rule')
  }
  for (const policy of [...POLICIES.national, ...POLICIES.guangdong]) {
    add(policy.url, `政策·${policy.title}`, 'policy')
  }
  for (const channel of CITY_CHANNELS) {
    for (const key of CITY_SERVICE_ORDER) {
      add(channel.services[key]?.url, `${channel.label}·${CITY_SERVICE_LABELS[key]}`, 'city-channel')
    }
  }
  for (const pc of PROVINCE_CHANNELS) {
    add(pc.portalUrl, `${pc.province}·${pc.portalName}`, 'province-channel')
    add(pc.hrssUrl, `${pc.province}·${pc.hrssName}`, 'province-channel')
  }
  return [...map.values()].sort((a, b) => a.label.localeCompare(b.label, 'zh-CN'))
}

async function fetchOne(target: Target): Promise<{ target: Target; ok: boolean; hash: string | null; httpStatus?: number }> {
  try {
    const res = await fetch(target.url, {
      redirect: 'follow',
      signal: AbortSignal.timeout(TIMEOUT_MS),
      headers: {
        'user-agent': 'Mozilla/5.0 (compatible; NoMoneySourceWatch/1.0; +https://github.com/badhope/no-money)',
        accept: 'text/html,application/xhtml+xml,application/pdf;q=0.8,*/*;q=0.5',
        'accept-language': 'zh-CN,zh;q=0.9',
      },
    })
    if (!res.ok) return { target, ok: false, hash: null, httpStatus: res.status }
    const body = await res.text()
    if (body.length < 40) return { target, ok: false, hash: null, httpStatus: res.status }
    return { target, ok: true, hash: sha256(normalizeHtml(body)) }
  } catch {
    return { target, ok: false, hash: null }
  }
}

async function runPool<T, R>(items: T[], limit: number, worker: (item: T) => Promise<R>): Promise<R[]> {
  const results: R[] = new Array(items.length)
  let next = 0
  const runners = Array.from({ length: Math.min(limit, items.length) }, async () => {
    while (true) {
      const i = next++
      if (i >= items.length) return
      results[i] = await worker(items[i])
    }
  })
  await Promise.all(runners)
  return results
}

async function main() {
  const update = process.argv.includes('--update')
  const targets = collectTargets()
  if (!existsSync(DATA_DIR)) mkdirSync(DATA_DIR, { recursive: true })
  const hasBaseline = existsSync(BASELINE)
  let baseline: Baseline = { generatedAt: '', targets: {} }
  if (hasBaseline) {
    try {
      baseline = JSON.parse(readFileSync(BASELINE, 'utf8')) as Baseline
    } catch {
      console.error('基线文件损坏，请检查 public/data/source-watch.json')
      process.exit(1)
    }
  }

  console.log(`来源巡检：${targets.length} 个官方 URL，并发 ${CONCURRENCY}，单页超时 ${TIMEOUT_MS / 1000}s…`)
  const results = await runPool(targets, CONCURRENCY, fetchOne)
  const checkedAt = new Date().toISOString()
  const changes: WatchStatus['changes'] = []
  const unreachableTargets: WatchStatus['unreachableTargets'] = []
  const nextTargets: Record<string, BaselineEntry> = { ...baseline.targets }

  for (const r of results) {
    const prev = baseline.targets[r.target.url]
    if (!r.ok) {
      unreachableTargets.push({ url: r.target.url, label: r.target.label, ...(r.httpStatus ? { httpStatus: r.httpStatus } : {}) })
      if (!prev) {
        nextTargets[r.target.url] = { hash: null, label: r.target.label, group: r.target.group, lastSeenAt: '', ...(r.httpStatus ? { httpStatus: r.httpStatus } : {}) }
      }
      continue
    }
    if (prev?.hash && r.hash && prev.hash !== r.hash) {
      changes.push({ url: r.target.url, label: r.target.label, before: prev.hash, after: r.hash })
    }
    const same = Boolean(prev && prev.hash === r.hash)
    nextTargets[r.target.url] = {
      hash: r.hash,
      label: r.target.label,
      group: r.target.group,
      lastSeenAt: same && prev ? prev.lastSeenAt : checkedAt,
      httpStatus: r.httpStatus,
    }
  }

  const status: WatchStatus = {
    checkedAt,
    total: targets.length,
    ok: results.filter(r => r.ok).length,
    changed: changes.length,
    unreachable: unreachableTargets.length,
    changes,
    unreachableTargets,
  }
  writeFileSync(STATUS, `${JSON.stringify(status, null, 2)}\n`)

  if (update || !hasBaseline) {
    const merged: Baseline = { generatedAt: checkedAt, targets: nextTargets }
    writeFileSync(BASELINE, `${JSON.stringify(merged, null, 2)}\n`)
  }

  console.log(`巡检完成：正常 ${status.ok} / ${status.total}，变化 ${status.changed}，暂不可达 ${status.unreachable}`)
  for (const c of changes) console.log(`  ⚠ 内容变化：${c.label} ${c.url}`)
  if (changes.length && !update) {
    console.error('发现官方来源页面内容变化，请人工复核对应规则后运行 npm run watch:sources -- --update 刷新基线。')
    process.exit(1)
  }
  if (update) console.log('已刷新基线 public/data/source-watch.json')
}

if (process.argv[1] && /watch-sources\.ts$/.test(process.argv[1])) {
  await main()
}
