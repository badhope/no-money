/**
 * 对外链接可达性检查。
 *
 * 2026-12 仓库转入 badhope 之后，README / 官网 / SECURITY 里的 23 处链接仍指向旧账号，
 * 全部 404 却没有门禁发现——doctor 的「README 链接」只查仓库内相对 .md 路径。
 * 这里把真正对外暴露的 URL 抓出来逐个请求，任何一个 4xx/5xx 或超时都直接失败。
 *
 * 用法：
 *   npm run links:check
 *
 * 只扫描对外文档（README、SECURITY、官网单页），不扫 docs/ 里的历史记录与外部政策来源。
 */
import { readFileSync } from 'node:fs'
import { join, resolve } from 'node:path'

const ROOT = resolve(import.meta.dirname ?? '.', '..')
const FILES = ['README.md', 'README.zh-CN.md', 'SECURITY.md', 'SECURITY.zh-CN.md', 'site/index.html']

const TIMEOUT_MS = 15_000
const CONCURRENCY = 5

/** 文档里的示例地址与语义标识，不是真实入口，不请求。 */
const SKIP_HOSTS = new Set(['localhost', '127.0.0.1', 'example.com', 'www.example.com', 'schema.org'])

interface Target {
  url: string
  files: string[]
}

function extractTargets(): Target[] {
  const map = new Map<string, Set<string>>()
  for (const rel of FILES) {
    const text = readFileSync(join(ROOT, rel), 'utf8')
    for (const raw of text.match(/https?:\/\/[^\s"'<>`]+/g) ?? []) {
      const url = raw.replace(/[);.,]+$/, '')
      let parsed: URL
      try {
        parsed = new URL(url)
      } catch {
        continue
      }
      if (SKIP_HOSTS.has(parsed.hostname)) continue
      // 文档里的反例（如 https://legit.com@evil.com 钓鱼示例）带 userinfo，不请求
      if (parsed.username || parsed.password) continue
      if (!map.has(url)) map.set(url, new Set())
      map.get(url)!.add(rel)
    }
  }
  return [...map.entries()].map(([url, files]) => ({ url, files: [...files] }))
}

async function request(url: string, method: 'HEAD' | 'GET'): Promise<{ ok: boolean; status?: number; error?: string }> {
  const controller = new AbortController()
  const timer = setTimeout(() => controller.abort(), TIMEOUT_MS)
  try {
    const res = await fetch(url, {
      method,
      redirect: 'follow',
      signal: controller.signal,
      headers: { 'user-agent': 'no-money-link-check' },
    })
    try {
      await res.body?.cancel()
    } catch {
      // 只为释放连接，取消失败不影响结果
    }
    return { ok: res.status >= 200 && res.status < 400, status: res.status }
  } catch (e) {
    const message = e instanceof Error ? (e.name === 'AbortError' ? `超时 ${TIMEOUT_MS}ms` : e.message) : String(e)
    return { ok: false, error: message }
  } finally {
    clearTimeout(timer)
  }
}

async function probe(url: string): Promise<{ ok: boolean; detail: string }> {
  let last = await request(url, 'HEAD')
  // 有些站点不支持 HEAD（403/405/501），退回 GET 再试一次
  if (!last.ok && (last.status === 403 || last.status === 405 || last.status === 501)) {
    last = await request(url, 'GET')
  }
  if (last.ok) return { ok: true, detail: String(last.status) }
  return { ok: false, detail: last.status ? `HTTP ${last.status}` : (last.error ?? '请求失败') }
}

async function main() {
  const targets = extractTargets()
  console.log(`\n外链可达性检查：${targets.length} 个 URL（来自 ${FILES.join('、')}）\n`)

  const failures: { url: string; detail: string; files: string[] }[] = []
  let cursor = 0
  async function worker() {
    while (cursor < targets.length) {
      const target = targets[cursor++]
      const result = await probe(target.url)
      if (result.ok) console.log(`  ✓ ${result.detail.padEnd(8)} ${target.url}`)
      else {
        console.log(`  ✗ ${result.detail.padEnd(8)} ${target.url}`)
        failures.push({ url: target.url, detail: result.detail, files: target.files })
      }
    }
  }
  await Promise.all(Array.from({ length: Math.min(CONCURRENCY, targets.length) }, () => worker()))

  if (failures.length) {
    console.error(`\n${failures.length} 个外链不可达：`)
    for (const f of failures) console.error(`  - ${f.url}（${f.detail}；出现在 ${f.files.join('、')}）`)
    process.exitCode = 1
    return
  }
  console.log(`\n✓ 通过：${targets.length} 个外链全部 2xx/3xx\n`)
}

main().catch((e) => {
  console.error('外链检查异常：', e)
  process.exit(1)
})