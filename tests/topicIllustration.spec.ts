// @vitest-environment happy-dom
import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import TopicIllustration from '../src/components/TopicIllustration.vue'

function classesFor(props: Record<string, string>) {
  const wrapper = mount(TopicIllustration, { props })
  const root = wrapper.find('.ti')
  expect(wrapper.find('svg').exists(), JSON.stringify(props)).toBe(true)
  return root.classes()
}

describe('第一课主题插画', () => {
  it('16 种插画都能渲染成内联 SVG（无外部图片请求）', () => {
    const kinds = ['insurance', 'contract', 'social', 'medical', 'fund', 'payslip', 'tax', 'archive', 'intern', 'safety', 'subsidy', 'unemployment', 'flex', 'rights', 'job', 'leave']
    for (const kind of kinds) {
      expect(classesFor({ kind })).toContain(`ti-kind-${kind}`)
    }
  })

  it('按文字能自动匹配到对应主题（常识 tag / 阶段标题）', () => {
    const cases: Array<[string, string]> = [
      ['五险一金 五险一金，到底是哪几样？', 'insurance'],
      ['劳动合同 签劳动合同', 'contract'],
      ['社保 第一次交社保', 'social'],
      ['医保 医保怎么用', 'medical'],
      ['公积金 公积金不是白扣', 'fund'],
      ['工资条 工资条上的应发和到手', 'payslip'],
      ['个税 个人所得税 App', 'tax'],
      ['档案与防骗 毕业档案和去向登记', 'archive'],
      ['实习协议 实习协议和劳动合同', 'intern'],
      ['安全与意外 实习受伤', 'safety'],
      ['补贴 补贴和证书', 'subsidy'],
      ['失业金 失业金不是自动到账', 'unemployment'],
      ['灵活就业 没有单位', 'flex'],
      ['维权 先留证据', 'rights'],
      ['找工作 免费公共就业服务', 'job'],
      ['休假与加班 年假和加班费', 'leave'],
    ]
    for (const [text, kind] of cases) expect(classesFor({ text }), text).toContain(`ti-kind-${kind}`)
  })

  it('未知主题回退到纸页插画，不报错', () => {
    expect(classesFor({ text: '随便写点什么' })).toContain('ti-kind-paper')
    expect(classesFor({ kind: 'insurance', size: 'sm' })).toContain('ti-sm')
  })
})
