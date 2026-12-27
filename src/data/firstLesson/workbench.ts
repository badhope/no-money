import type { GraduateLesson, GraduateStage } from '../rights/graduate'

export type FirstLessonRoleKey = 'graduate' | 'intern' | 'employed' | 'flex' | 'jobseeker'
export type WorkbenchPropKey = 'card' | 'contract' | 'payslip' | 'folder' | 'handbook'

export interface WorkbenchObjectInfo {
  key: WorkbenchPropKey
  shape: string
  hint: string
}

/** 桌面上的五件真实办事物件。 */
export const WORKBENCH_OBJECTS: WorkbenchObjectInfo[] = [
  { key: 'card', shape: '随身卡', hint: '社保 / 医保 / 参保' },
  { key: 'contract', shape: '合同纸', hint: '劳动合同 / 实习协议' },
  { key: 'payslip', shape: '工资条', hint: '工资 / 收入 / 个税' },
  { key: 'folder', shape: '档案袋', hint: '档案 / 离职 / 转移' },
  { key: 'handbook', shape: '布面手册', hint: '手册 / 补贴 / 安全' },
]

/**
 * 每个身份把桌面上的五件物件映射到本页的哪一条常识。
 * 只映射真实存在的 lessonId；单测会校验覆盖是否完整。
 */
export const WORKBENCH_LESSON_IDS: Record<FirstLessonRoleKey, Record<WorkbenchPropKey, string>> = {
  graduate: {
    card: 'lesson-five-insurances',
    contract: 'lesson-contract',
    payslip: 'lesson-paycheck',
    folder: 'lesson-archive',
    handbook: 'lesson-medical',
  },
  intern: {
    card: 'intern-lesson-convert',
    contract: 'intern-lesson-agreement',
    payslip: 'intern-lesson-pay',
    folder: 'intern-lesson-school',
    handbook: 'intern-lesson-safety',
  },
  employed: {
    card: 'employed-lesson-social',
    contract: 'employed-lesson-contract',
    payslip: 'employed-lesson-paycheck',
    folder: 'employed-lesson-resign',
    handbook: 'employed-lesson-leave',
  },
  flex: {
    card: 'flex-lesson-insurances',
    contract: 'flex-lesson-base',
    payslip: 'flex-lesson-tax',
    folder: 'flex-lesson-transfer',
    handbook: 'flex-lesson-injury',
  },
  jobseeker: {
    card: 'jobseeker-lesson-medical',
    contract: 'jobseeker-lesson-rejoin',
    payslip: 'jobseeker-lesson-gap',
    folder: 'jobseeker-lesson-benefit',
    handbook: 'jobseeker-lesson-public',
  },
}

export interface WorkbenchLessonItem {
  key: WorkbenchPropKey
  lessonId: string
  index: string
  tag: string
  title: string
  plain: string
  itemId?: string
  understood: boolean
}

export function buildWorkbenchItems(
  roleKey: FirstLessonRoleKey,
  lessons: GraduateLesson[],
  understoodIds: Iterable<string>,
): WorkbenchLessonItem[] {
  const understood = new Set(understoodIds)
  const map = WORKBENCH_LESSON_IDS[roleKey]
  const byId = new Map(lessons.map((l) => [l.id, l]))
  const out: WorkbenchLessonItem[] = []
  for (const obj of WORKBENCH_OBJECTS) {
    const lesson = byId.get(map[obj.key]) ?? lessons[out.length]
    if (!lesson) continue
    out.push({
      key: obj.key,
      lessonId: lesson.id,
      index: lesson.index,
      tag: lesson.tag,
      title: lesson.title,
      plain: lesson.plain,
      itemId: lesson.itemId,
      understood: understood.has(lesson.id),
    })
  }
  return out
}

/** 找到清单里下一件还没打勾的事；全办完返回 null。 */
export function nextUndoneStep(
  stages: GraduateStage[],
  isDone: (itemId: string) => boolean,
): { stage: GraduateStage; itemId: string } | null {
  for (const stage of stages) {
    for (const itemId of stage.itemIds) {
      if (!isDone(itemId)) return { stage, itemId }
    }
  }
  return null
}
