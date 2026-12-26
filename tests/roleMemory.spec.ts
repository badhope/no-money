// @vitest-environment happy-dom
import { beforeEach, describe, expect, it } from 'vitest'
import {
  LAST_ROLE_STORAGE_KEY,
  readLastRole,
  roleLabelOf,
  saveLastRole,
} from '../src/utils/roleMemory'

beforeEach(() => {
  localStorage.clear()
})

describe('上次看的身份（只存角色 id）', () => {
  it('空存储返回 null；写入后能读回并得到标签', () => {
    expect(readLastRole()).toBeNull()
    saveLastRole('employed')
    expect(readLastRole()).toBe('employed')
    expect(roleLabelOf('employed')).toBe('已就业')
    expect(localStorage.getItem(LAST_ROLE_STORAGE_KEY)).toBe('employed')
  })

  it('非法值不认：脏数据按 null 处理，不抛错', () => {
    localStorage.setItem(LAST_ROLE_STORAGE_KEY, 'admin')
    expect(readLastRole()).toBeNull()
    localStorage.setItem(LAST_ROLE_STORAGE_KEY, '')
    expect(readLastRole()).toBeNull()
    expect(roleLabelOf('intern')).toBe('实习生')
  })
})
