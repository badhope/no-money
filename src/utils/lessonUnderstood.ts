/**
 * 第一课「已懂」盖章进度：只存本机 localStorage，按身份分开存，不上传。
 * 与「清单已办」分开：盖章表示这条常识看明白了，打勾表示这件事去办了。
 */
export const LESSON_UNDERSTOOD_KEY = 'nomoney_lesson_understood_v1'

type UnderstoodMap = Record<string, string[]>

function readMap(): UnderstoodMap {
  if (typeof localStorage === 'undefined') return {}
  try {
    const raw = localStorage.getItem(LESSON_UNDERSTOOD_KEY)
    if (!raw) return {}
    const parsed: unknown = JSON.parse(raw)
    if (!parsed || typeof parsed !== 'object') return {}
    const out: UnderstoodMap = {}
    for (const [k, v] of Object.entries(parsed as Record<string, unknown>)) {
      if (Array.isArray(v)) out[k] = v.filter((x): x is string => typeof x === 'string')
    }
    return out
  } catch {
    return {}
  }
}

export function loadUnderstood(roleKey: string): string[] {
  return readMap()[roleKey] ?? []
}

export function saveUnderstood(roleKey: string, ids: string[]): void {
  if (typeof localStorage === 'undefined') return
  try {
    const map = readMap()
    if (ids.length) map[roleKey] = Array.from(new Set(ids))
    else delete map[roleKey]
    localStorage.setItem(LESSON_UNDERSTOOD_KEY, JSON.stringify(map))
  } catch {
    // 隐私模式等场景写不进去时静默降级，不影响阅读
  }
}
