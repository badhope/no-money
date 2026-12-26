/**
 * 记住用户上次看的身份（只存角色 id，不存城市、工资、姓名等任何个人信息）。
 * 用途：下次打开首页时给一个「上次你看的是「已就业」· 继续 →」的快捷入口。
 */
import { ROLE_CARDS, type RoleId } from '../data/rights/roles'

export const LAST_ROLE_STORAGE_KEY = 'nomoney_role_last_v1'

function isRoleId(value: unknown): value is RoleId {
  return typeof value === 'string' && ROLE_CARDS.some((card) => card.id === value)
}

export function readLastRole(): RoleId | null {
  if (typeof localStorage === 'undefined') return null
  try {
    const raw = localStorage.getItem(LAST_ROLE_STORAGE_KEY)
    return isRoleId(raw) ? raw : null
  } catch {
    return null
  }
}

export function saveLastRole(role: RoleId): void {
  if (typeof localStorage === 'undefined') return
  try {
    localStorage.setItem(LAST_ROLE_STORAGE_KEY, role)
  } catch {
    // 存储不可用时只影响“下次继续”，不影响当前页
  }
}

export function roleLabelOf(role: RoleId): string {
  return ROLE_CARDS.find((card) => card.id === role)?.quickLabel ?? ''
}
