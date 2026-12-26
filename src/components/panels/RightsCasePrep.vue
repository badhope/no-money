<template>
  <div class="prep">
    <n-card class="card" title="先把你遇到的事说清楚">
      <p class="prep-lead">
        按顺序填几项，自动生成一张可复制、可下载的<b>《劳动维权情况梳理单》</b>。全部只在你的浏览器里计算，
        <b>不上传、不保存</b>；带去找工会、劳动监察、仲裁委或法律援助时，照着念、照着交就行。
      </p>
    </n-card>

    <div class="prep-grid">
      <n-card class="card" title="1 · 填情况">
        <div class="prep-form">
          <label class="prep-field">
            <span>遇到的是哪类事</span>
            <select v-model="topic">
              <option v-for="p in TROUBLE_PATHS" :key="p.id" :value="p.id">{{ p.label }}</option>
            </select>
          </label>
          <div class="prep-row">
            <label class="prep-field">
              <span>工作城市</span>
              <input type="text" :value="store.rule?.cityName || '未选择（先回首页选城市）'" readonly />
            </label>
            <label class="prep-field">
              <span>入职时间（大约即可）</span>
              <input v-model="startMonth" type="month" />
            </label>
            <label class="prep-field">
              <span>事发 / 离职日期</span>
              <input v-model="eventDate" type="date" />
            </label>
          </div>
          <div class="prep-row">
            <label class="prep-field">
              <span>月均工资（元，税前应发）</span>
              <input v-model.number="monthlyPay" type="number" min="0" step="100" placeholder="例如 6000" />
            </label>
            <label class="prep-field">
              <span>签了书面合同吗</span>
              <select v-model="contract">
                <option value="unknown">不确定 / 记不清</option>
                <option value="signed">签了</option>
                <option value="not">没签</option>
              </select>
            </label>
            <label class="prep-field">
              <span>单位缴社保了吗</span>
              <select v-model="insurance">
                <option value="unknown">不确定 / 没查过</option>
                <option value="paid">缴了</option>
                <option value="not">没缴 / 少缴</option>
              </select>
            </label>
          </div>
          <label class="prep-field">
            <span>单位给过书面通知吗（辞退通知 / 处罚单 / 解除协议等）</span>
            <select v-model="notice">
              <option value="na">不涉及 / 没有通知</option>
              <option value="written">有书面通知或盖章文件</option>
              <option value="chat">只有微信 / 短信 / 口头</option>
              <option value="none">什么都没给</option>
            </select>
          </label>
          <label class="prep-field">
            <span>用大白话写经过（什么时候、谁、发生了什么、你手上有哪些证据）</span>
            <textarea
              v-model="facts"
              rows="5"
              maxlength="600"
              placeholder="例：2025 年 3 月入职做仓管，月薪 6000，没签合同也没交社保。2026 年 11 月老板口头说不用来了，还欠 10、11 月工资。我有工资流水、工牌和微信排班记录。"
            ></textarea>
            <small>{{ facts.length }} / 600 字</small>
          </label>
        </div>
      </n-card>

      <n-card class="card" title="2 · 你的情况梳理单">
        <div class="prep-tools">
          <button type="button" class="prep-btn prep-btn-primary" @click="copySheet">复制情况单</button>
          <button type="button" class="prep-btn" @click="downloadSheet">下载 .txt</button>
          <button type="button" class="prep-btn" @click="toggleSave">{{ saved ? '已在「我的清单」✓' : '加入我的清单' }}</button>
          <span class="prep-status" role="status" aria-live="polite">{{ status }}</span>
        </div>
        <pre class="prep-sheet" aria-label="劳动维权情况梳理单预览">{{ sheetText }}</pre>
        <p class="prep-note">本单只帮你把事实、证据和官方渠道理清，不构成法律意见，也不替代律师或经办机构认定；带齐原件，复印件按对方要求准备。</p>
      </n-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { NCard } from 'naive-ui'
import { useMainStore } from '../../stores/main'
import { useRightsChecklistStore } from '../../stores/rightsChecklist'
import { TROUBLE_PATHS, type TroublePathId } from '../../data/rights/troublePaths'
import { OFFICIAL_CHANNELS } from '../../data/rights/officialChannels'
import { RIGHTS_CATALOG } from '../../data/rights/catalog'
import { localDateString } from '../../utils/localDate'
import { downloadTextFile } from '../../utils/download'

const store = useMainStore()
const checklist = useRightsChecklistStore()
const topic = ref<TroublePathId>('wage')
const startMonth = ref('')
const eventDate = ref('')
const monthlyPay = ref<number | null>(null)
const contract = ref<'signed' | 'not' | 'unknown'>('unknown')
const insurance = ref<'paid' | 'not' | 'unknown'>('unknown')
const notice = ref<'written' | 'chat' | 'none' | 'na'>('na')
const facts = ref('')
const status = ref('')

const path = computed(() => TROUBLE_PATHS.find((p) => p.id === topic.value) ?? TROUBLE_PATHS[0])
const saved = computed(() => checklist.isSaved(path.value.rightsItemId))
watch([topic, startMonth, eventDate, monthlyPay, contract, insurance, notice, facts], () => { status.value = '' })

const contractText = computed(() => ({ signed: '已签书面合同', not: '未签书面合同', unknown: '是否签合同待确认' }[contract.value]))
const insuranceText = computed(() => ({ paid: '单位已缴社保', not: '单位未缴 / 少缴社保', unknown: '社保缴纳待确认' }[insurance.value]))
const noticeText = computed(() => ({
  written: '有书面通知 / 盖章文件', chat: '只有微信 / 短信 / 口头通知', none: '单位没给任何通知', na: '不涉及',
}[notice.value]))

const topicEvidence = computed<Record<TroublePathId, string[]>>(() => ({
  wage: ['欠薪月份、应发与实发金额清单', '工资条、银行流水、催薪聊天记录或录音', '考勤 / 排班 / 工作量记录'],
  dismissed: ['书面解除通知或辞退聊天记录', '谈话录音（自己是对话一方可录）', '门禁 / 工号停用、工作群移出截图'],
  injury: ['病历、诊断证明、费用票据', '事故现场照片、排班表、同事联系方式', '工伤认定申请材料和劳动能力鉴定结论（如有）'],
  'no-contract': ['入职登记、工牌 / 工服 / 工作群记录', '工资流水、考勤或派单记录', '要求补签合同 / 补缴社保的书面记录'],
  overtime: ['考勤、打卡、排班表、加班审批', '工作群任务安排、工作成果发送记录', '劳动合同里的工时制条款'],
}))

const evidenceList = computed(() => [
  '劳动关系证明：劳动合同 / 平台协议、工牌、工服、工作群、考勤或派单记录',
  '工资证明：工资条、银行流水、微信 / 支付宝转账记录（截图带日期和对方身份）',
  '沟通记录：与负责人 / HR 的微信、短信、邮件、通话录音（保留原始载体，不要只留截图）',
  ...topicEvidence.value[topic.value],
])

function channelLines(): string[] {
  return path.value.channels.map((key) => {
    const c = OFFICIAL_CHANNELS[key]
    const parts: string[] = [c.name]
    if ('phone' in c && c.phone) parts.push(`电话 ${c.phone}`)
    if ('url' in c && c.url) parts.push(c.url)
    return `- ${parts.join(' · ')}：${c.how}`
  })
}

const sheetText = computed(() => {
  const city = store.rule?.cityName || '（未选择城市）'
  const pay = monthlyPay.value && monthlyPay.value > 0 ? `${monthlyPay.value} 元 / 月（税前应发）` : '（待填）'
  const lines = [
    '劳动维权情况梳理单（本机生成 · 未上传）',
    `生成日期：${localDateString()}`,
    '',
    '【基本信息】',
    `城市：${city}`,
    `事项：${path.value.label}`,
    `入职时间：${startMonth.value || '（待填）'}`,
    `事发 / 离职日期：${eventDate.value || '（待填）'}`,
    `月均工资：${pay}`,
    `合同：${contractText.value} ｜ 社保：${insuranceText.value} ｜ 通知：${noticeText.value}`,
    '',
    '【经过（本人陈述）】',
    facts.value.trim() || '（待补充：什么时候、谁、发生了什么、手上有哪些证据）',
    '',
    '【先做这几件事】',
    ...path.value.firstSteps.map((s, i) => `${i + 1}. ${s}`),
    '',
    '【先留这些证据】',
    ...evidenceList.value.map((s) => `- ${s}`),
    '',
    '【可以找的官方渠道】',
    ...channelLines(),
    '',
    '【时限与提醒】',
    `- 时限：${path.value.deadline}`,
    `- 别踩坑：${path.value.caution}`,
    '',
    '说明：本单只帮整理事实与材料，不构成法律意见；具体结果以经办机构、仲裁委或法院认定为准。',
  ]
  return lines.join('\n')
})

async function copyText(text: string): Promise<boolean> {
  try {
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(text)
      return true
    }
  } catch { /* 回退到 execCommand */ }
  try {
    const ta = document.createElement('textarea')
    ta.value = text
    ta.style.position = 'fixed'
    ta.style.opacity = '0'
    document.body.appendChild(ta)
    ta.select()
    const ok = document.execCommand('copy')
    document.body.removeChild(ta)
    return ok
  } catch {
    return false
  }
}

async function copySheet() {
  const ok = await copyText(sheetText.value)
  status.value = ok ? '已复制，可粘贴到微信或文档里。' : '复制失败，请手动选中下方文字复制。'
}

function downloadSheet() {
  downloadTextFile({ filename: `劳动维权情况梳理单-${localDateString()}.txt`, content: sheetText.value })
  status.value = '已生成 .txt 下载。'
}

function toggleSave() {
  if (!checklist.isSaved(path.value.rightsItemId)) checklist.toggleSaved(path.value.rightsItemId)
  const item = RIGHTS_CATALOG.find((r) => r.id === path.value.rightsItemId)
  status.value = `已加入「我的清单」：${item?.title ?? path.value.label}`
}
</script>

<style scoped>
.prep { display: flex; flex-direction: column; gap: 12px; }
.prep-lead { margin: 0; font-size: 14.5px; line-height: 1.8; color: var(--color-text-secondary); }
.prep-lead b { color: var(--color-text-primary); }
.prep-grid { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1.04fr); gap: 12px; align-items: start; }
.prep-form { display: flex; flex-direction: column; gap: 14px; }
.prep-row { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px; }
.prep-field { display: flex; flex-direction: column; gap: 6px; min-width: 0; font-size: 13.5px; color: var(--color-text-secondary); }
.prep-field > span { font-weight: 600; color: var(--color-text-primary); }
.prep-field input, .prep-field select, .prep-field textarea {
  width: 100%; padding: 9px 11px; border: 1px solid var(--color-border-secondary); border-radius: var(--radius-sm);
  background: var(--color-bg-primary); color: var(--color-text-primary); font: inherit; font-size: 14px; line-height: 1.6;
}
.prep-field textarea { resize: vertical; min-height: 112px; }
.prep-field input:focus, .prep-field select:focus, .prep-field textarea:focus {
  outline: none; border-color: var(--color-primary-600); box-shadow: 0 0 0 3px var(--color-bg-brand-light);
}
.prep-field small { align-self: flex-end; color: var(--color-text-tertiary); font-size: 12px; }
.prep-tools { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-bottom: 12px; }
.prep-btn {
  min-height: 38px; padding: 0 14px; border: 1px solid var(--color-border-secondary); border-radius: var(--radius-sm);
  background: transparent; color: var(--color-text-primary); font: inherit; font-size: 13.5px; font-weight: 600; cursor: pointer;
}
.prep-btn:hover { border-color: var(--color-primary-700); background: var(--color-bg-tertiary); }
.prep-btn-primary { background: var(--color-bg-brand); border-color: var(--color-bg-brand); color: var(--color-text-on-primary); }
.prep-btn-primary:hover { background: var(--color-bg-brand-hover); border-color: var(--color-bg-brand-hover); }
.prep-status { font-size: 12.5px; color: var(--color-text-success); }
.prep-sheet {
  margin: 0; padding: 16px; max-height: 520px; overflow: auto;
  border: 1px dashed var(--color-border-secondary); border-radius: var(--radius-sm); background: var(--color-bg-secondary);
  font-family: var(--font-family-sans); font-size: 13.5px; line-height: 1.8; color: var(--color-text-primary); white-space: pre-wrap; word-break: break-word;
}
.prep-note { margin: 10px 0 0; font-size: 12.5px; line-height: 1.7; color: var(--color-text-tertiary); }
@media (max-width: 980px) {
  .prep-grid { grid-template-columns: 1fr; }
}
@media (max-width: 640px) {
  .prep-row { grid-template-columns: 1fr; }
}
</style>
