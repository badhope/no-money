// @vitest-environment happy-dom
import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import { nextTick } from 'vue'
import FirstLessonWorkbench from '../src/components/first-lesson/FirstLessonWorkbench.vue'

type Item = {
  key: 'card' | 'contract' | 'payslip' | 'folder' | 'handbook'
  lessonId: string
  index: string
  tag: string
  title: string
  plain: string
  itemId?: string
  understood: boolean
}

const items: Item[] = [
  { key: 'card', lessonId: 'l-card', index: '01', tag: '五险一金', title: '五险一金是什么', plain: '一句人话', itemId: 'right-x', understood: false },
  { key: 'contract', lessonId: 'l-contract', index: '02', tag: '劳动合同', title: '签合同看什么', plain: '一句人话', understood: false },
  { key: 'payslip', lessonId: 'l-pay', index: '03', tag: '工资条', title: '工资条怎么算', plain: '一句人话', itemId: 'right-pay', understood: true },
  { key: 'folder', lessonId: 'l-folder', index: '04', tag: '档案与防骗', title: '档案去哪', plain: '一句人话', understood: false },
  { key: 'handbook', lessonId: 'l-handbook', index: '05', tag: '医保', title: '医保怎么用', plain: '一句人话', understood: false },
]

describe('第一课 3D 办事桌组件（无 WebGL 时回退）', () => {
  it('不支持 WebGL2 时显示 2D 回退说明，但五件物品图例仍可点并联动常识', async () => {
    const wrapper = mount(FirstLessonWorkbench, {
      props: { roleKey: 'graduate', lessonsCount: 8, items, activeKey: 'card', done: 2, total: 13 },
    })
    await nextTick()
    await new Promise((r) => setTimeout(r, 10))
    await nextTick()
    expect(wrapper.findAll('.flw-legend-item')).toHaveLength(5)
    expect(wrapper.text()).toContain('当前设备没开 3D')
    expect(wrapper.find('.flw-panel h4').text()).toContain('五险一金是什么')
    await wrapper.findAll('.flw-legend-item')[1].trigger('click')
    expect(wrapper.emitted('select')?.[0]).toEqual(['contract'])
  })

  it('侧栏盖章按钮 emit stamp；已懂时按钮显示已盖章；撤销按钮 emit unstamp', async () => {
    const wrapper = mount(FirstLessonWorkbench, {
      props: { roleKey: 'graduate', lessonsCount: 8, items, activeKey: 'payslip', done: 2, total: 13 },
    })
    await nextTick()
    const stamp = wrapper.find('[data-testid="flw-stamp"]')
    expect(stamp.text()).toContain('已盖章')
    await stamp.trigger('click')
    // 无 WebGL 回退时没有 controller；已懂状态下点主按钮只提示不再 emit
    expect(wrapper.emitted('stamp')).toBeFalsy()
    await wrapper.setProps({ items: items.map((i) => i.key === 'card' ? { ...i, understood: false } : i), activeKey: 'card' })
    await wrapper.find('[data-testid="flw-stamp"]').trigger('click')
    expect(wrapper.emitted('stamp')?.[0]).toEqual(['card'])
    await wrapper.setProps({ activeKey: 'payslip' })
    await wrapper.find('.flw-undo').trigger('click')
    expect(wrapper.emitted('unstamp')?.[0]).toEqual(['payslip'])
    await wrapper.find('[data-testid="flw-open-item"]').trigger('click')
    expect(wrapper.emitted('openItem')?.[0]).toEqual(['l-pay'])
  })

  it('选中非桌面五件常识时侧栏提示它在下方闪卡里', async () => {
    const wrapper = mount(FirstLessonWorkbench, {
      props: { roleKey: 'graduate', lessonsCount: 8, items, activeKey: null, done: 0, total: 13 },
    })
    await nextTick()
    expect(wrapper.find('.flw-panel').text()).toContain('这条常识在下方闪卡里')
    expect(wrapper.findAll('.flw-legend-item')).toHaveLength(5)
  })
})
