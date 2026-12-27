/**
 * 52 城官方入口 HTTP 状态巡检（只查官方入口首页/栏目页是否可达，不做正文 hash）。
 *
 * 输出：public/data/city-link-status.json（可用 CITY_LINK_STATUS_OUT 覆盖）
 * 纪律：打不开不等于失效（不少政务站对机房 IP 返回 403/412/503，手机浏览器正常）；
 *       原生端把异常入口标黄并提示换手机网络重试或拨当地热线，不自动替换成非官方链接。
 */
import { existsSync, mkdirSync, writeFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { CITY_CHANNELS } from '../src/data/cityChannels'

const ROOT = resolve(import.meta.dirname ?? '.', '..')
const OUT = process.env.CITY_LINK_STATUS_OUT
  ? resolve(process.env.CITY_LINK_STATUS_OUT)
  : resolve(ROOT, 'public/data/city-link-status.json')
const TIMEOUT_MS = 12_000
const CONCURRENCY = 10

interface Target { url: string; label: string; city: string; service: string }
interface Unreachable { url: string; label: string; city: string; service: string; httpStatus?: number; error?: string }

const targets: Target[] = []
const seen = new Set<string>()
const labels: Record<string, string> = { social: '社会保险', medical: '医疗保险', housing: '住房公积金', employment: '就业服务' }
for (const city of CITY_CHANNELS) {
  for (const key of ['social', 'medical', 'housing', 'employment'] as const) {
    const sv = city.services[key]
    if (!sv?.url || !/^https?:\/\//i.test(sv.url)) continue
    const url = sv.url.trim()
    if (seen.has(url)) continue
    seen.add(url)
    targets.push({ url, label: `${city.label}·${labels[key]}`, city: city.city, service: key })
  }
}

async function probe(t: Target): Promise<{ ok: true; status: number } | { ok: false; status?: number; error: string }> {
  const controller = new AbortController()
  const timer = setTimeout(() => controller.abort(), TIMEOUT_MS)
  try {
    const res = await fetch(t.url, {
      redirect: 'follow',
      signal: controller.signal,
      headers: {
        'user-agent': 'Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126 Mobile Safari/537.36',
        accept: 'text/html,application/xhtml+xml,*/*;q=0.8',
        'accept-language': 'zh-CN,zh;q=0.9',
      },
    })
    try { await res.body?.cancel() } catch { /* 释放连接 */ }
    if (res.status >= 200 && res.status < 400) return { ok: true, status: res.status }
    return { ok: false, status: res.status, error: `HTTP ${res.status}` }
  } catch (e) {
    const msg = e instanceof Error ? (e.name === 'AbortError' ? `超时 ${TIMEOUT_MS}ms` : e.message) : String(e)
    return { ok: false, error: msg }
  } finally {
    clearTimeout(timer)
  }
}

async function main() {
  console.log(`城市官方入口巡检：${targets.length} 个唯一 URL，并发 ${CONCURRENCY}，单页超时 ${TIMEOUT_MS / 1000}s…`)
  const results: Array<{ t: Target; r: Awaited<ReturnType<typeof probe>> }> = new Array(targets.length)
  let cursor = 0
  async function worker() {
    while (cursor < targets.length) {
      const i = cursor++
      results[i] = { t: targets[i], r: await probe(targets[i]) }
    }
  }
  await Promise.all(Array.from({ length: Math.min(CONCURRENCY, targets.length) }, () => worker()))

  const unreachableTargets: Unreachable[] = []
  for (const { t, r } of results) {
    if (r.ok) continue
    unreachableTargets.push({
      url: t.url, label: t.label, city: t.city, service: t.service,
      ...(r.status ? { httpStatus: r.status } : {}),
      error: r.error,
    })
    console.log(`  ✗ ${t.label}  ${r.status ? `HTTP ${r.status}` : r.error}  ${t.url}`)
  }

  const status = {
    checkedAt: new Date().toISOString(),
    total: targets.length,
    ok: targets.length - unreachableTargets.length,
    unreachable: unreachableTargets.length,
    unreachableTargets,
  }
  if (!existsSync(dirname(OUT))) mkdirSync(dirname(OUT), { recursive: true })
  writeFileSync(OUT, JSON.stringify(status, null, 2) + '\n')
  console.log(`\n写入 ${OUT}：${status.ok}/${status.total} 正常，${status.unreachable} 个暂时打不开（原生端标黄提醒，不替换官方链接）`)
}

main().catch((e) => {
  console.error('城市入口巡检异常：', e)
  process.exit(1)
})
