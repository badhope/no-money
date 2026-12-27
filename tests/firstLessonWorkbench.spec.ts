// @vitest-environment happy-dom
import { beforeEach, describe, expect, it } from 'vitest'
import { GRADUATE_LESSONS, GRADUATE_STAGES } from '../src/data/rights/graduate'
import { ROLE_GUIDES } from '../src/data/rights/roles'
import {
  WORKBENCH_LESSON_IDS,
  WORKBENCH_OBJECTS,
  buildWorkbenchItems,
  nextUndoneStep,
  type FirstLessonRoleKey,
} from '../src/data/firstLesson/workbench'
import { LESSON_UNDERSTOOD_KEY, loadUnderstood, saveUnderstood } from '../src/utils/lessonUnderstood'

const roleLessons: Record<FirstLessonRoleKey, typeof GRADUATE_LESSONS> = {
  graduate: GRADUATE_LESSONS,
  intern: ROLE_GUIDES.intern.lessons,
  employed: ROLE_GUIDES.employed.lessons,
  flex: ROLE_GUIDES.flex.lessons,
  jobseeker: ROLE_GUIDES.jobseeker.lessons,
}

describe('第一课 3D 办事桌数据', () => {
  beforeEach(() => localStorage.clear())

  it('桌面五件物件固定为随身卡/合同纸/工资条/档案袋/布面手册', () => {
    expect(WORKBENCH_OBJECTS.map((o) => o.key)).toEqual(['card', 'contract', 'payslip', 'folder', 'handbook'])
    expect(WORKBENCH_OBJECTS.every((o) => o.shape && o.hint)).toBe(true)
  })

  it('五个身份都能把五件物件映射到本页真实存在且互不重复的常识', () => {
    for (const role of Object.keys(WORKBENCH_LESSON_IDS) as FirstLessonRoleKey[]) {
      const lessons = roleLessons[role]
      const ids = Object.values(WORKBENCH_LESSON_IDS[role])
      expect(new Set(ids).size, role).toBe(5)
      for (const id of ids) expect(lessons.some((l) => l.id === id), `${role}:${id}`).toBe(true)
      const items = buildWorkbenchItems(role, lessons, [])
      expect(items.length, role).toBe(5)
      for (const item of items) {
        expect(item.title).toBeTruthy()
        expect(item.plain).toBeTruthy()
        expect(item.understood).toBe(false)
      }
    }
  })

  it('已懂状态来自本机持久化集合，按 lessonId 标记', () => {
    const ids = [GRADUATE_LESSONS[1].id, GRADUATE_LESSONS[5].id]
    const items = buildWorkbenchItems('graduate', GRADUATE_LESSONS, ids)
    expect(items.filter((i) => i.understood).map((i) => i.lessonId)).toEqual(ids)
    expect(items.find((i) => i.key === 'contract')?.understood).toBe(true)
    expect(items.find((i) => i.key === 'card')?.understood).toBe(false)
  })

  it('nextUndoneStep 按阶段顺序返回第一件没打勾的事，全办完返回 null', () => {
    const first = nextUndoneStep(GRADUATE_STAGES, () => false)
    expect(first).not.toBeNull()
    expect(first?.stage.id).toBe(GRADUATE_STAGES[0].id)
    expect(first?.itemId).toBe(GRADUATE_STAGES[0].itemIds[0])
    const all = new Set(GRADUATE_STAGES.flatMap((s) => s.itemIds))
    expect(nextUndoneStep(GRADUATE_STAGES, (id) => all.has(id))).toBeNull()
    const skipFirst = (id: string) => id === GRADUATE_STAGES[0].itemIds[0]
    const second = nextUndoneStep(GRADUATE_STAGES, skipFirst)
    // 第一阶段只有 1 件；把它办完后应自动落到下一阶段的第一件
    expect(second?.stage.id).toBe(GRADUATE_STAGES[1].id)
    expect(second?.itemId).toBe(GRADUATE_STAGES[1].itemIds[0])
  })
})

describe('第一课「已懂」本机持久化', () => {
  beforeEach(() => localStorage.clear())

  it('按身份分开保存与读取，不存在的身份返回空数组', () => {
    expect(loadUnderstood('graduate')).toEqual([])
    saveUnderstood('graduate', ['lesson-contract', 'lesson-paycheck', 'lesson-contract'])
    saveUnderstood('intern', ['intern-lesson-agreement'])
    expect(loadUnderstood('graduate')).toEqual(['lesson-contract', 'lesson-paycheck'])
    expect(loadUnderstood('intern')).toEqual(['intern-lesson-agreement'])
    expect(loadUnderstood('flex')).toEqual([])
  })

  it('清空某个身份只删这个身份的记录，不碰其他身份', () => {
    saveUnderstood('graduate', ['lesson-contract'])
    saveUnderstood('employed', ['employed-lesson-tax'])
    saveUnderstood('graduate', [])
    expect(loadUnderstood('graduate')).toEqual([])
    expect(loadUnderstood('employed')).toEqual(['employed-lesson-tax'])
  })

  it('坏数据不抛错，静默回退空数组', () => {
    localStorage.setItem(LESSON_UNDERSTOOD_KEY, '{bad json')
    expect(loadUnderstood('graduate')).toEqual([])
    localStorage.setItem(LESSON_UNDERSTOOD_KEY, JSON.stringify({ graduate: [1, 'ok', null] }))
    expect(loadUnderstood('graduate')).toEqual(['ok'])
  })
})
