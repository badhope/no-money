<template>
  <div class="start">
    <PageHeading />

    <!-- 首屏只干一件事：让人 3 秒看懂「这里能干什么」。
         左边一句人话 + 主按钮，右边一张三步流程图，底部一行小字交代边界。 -->
    <section class="start-hero">
      <div class="start-hero-main">
        <span class="start-kicker">劳动者权益导航 · 办事入口</span>
        <h2 class="start-title">刚出社会，没人告诉你这些事该先办哪件</h2>
        <p class="start-lead">选城市、选身份、选想做的事，3 步给你一张 3–7 条的办事清单。</p>
        <div class="start-cta-row">
          <button type="button" class="start-cta" @click="startWizard">
            3 步生成我的清单 <span aria-hidden="true">→</span>
          </button>
          <button type="button" class="start-cta-secondary" @click="setEntry('benefits')">先看我能领什么</button>
          <span class="start-cta-meta">不注册 · 约 3 分钟 · 只存本机</span>
        </div>
        <p class="start-facts">
          {{ RIGHTS_CATALOG.length }} 条权益 · {{ l2Count }} 条可办清单 · {{ CITY_CHANNELS.length }} 城本地入口已核验
        </p>
      </div>

      <ol class="start-flow" aria-label="三步生成我的清单">
        <li v-for="(s, i) in flowSteps" :key="s.title" class="start-flow-step">
          <span class="start-flow-num" aria-hidden="true">{{ String(i + 1).padStart(2, '0') }}</span>
          <span class="start-flow-text">
            <b>{{ s.title }}</b>
            <span>{{ s.desc }}</span>
          </span>
        </li>
      </ol>

      <p class="start-disclaimer">
        不注册、不填身份证/工资；不代办、不代缴。具体金额、比例、截止日期以当地最新文件为准。
      </p>
    </section>

    <section v-if="myItems.length" class="start-mine" aria-label="我的清单">
      <div class="start-mine-head">
        <div>
          <span class="start-mine-kicker">保存在本机 · 不注册</span>
          <h3 class="start-mine-title">我的清单</h3>
        </div>
        <span class="start-mine-count">{{ myDone }} / {{ myItems.length }} 已办</span>
      </div>
      <div
        class="start-mine-progress"
        role="progressbar"
        aria-label="我的清单完成进度"
        aria-valuemin="0"
        aria-valuemax="100"
        :aria-valuenow="myPct"
      ><i :style="{ width: `${myPct}%` }"></i></div>
      <p class="start-mine-desc">下次打开还在；不保存城市、身份、工资，也不上传。</p>
      <p v-if="deadlineItems.length" class="start-mine-deadline">
        <b>先看时限：</b>{{ deadlinePreview }}
      </p>
      <div class="start-mine-list">
        <span
          v-for="item in myItems"
          :key="item.id"
          class="start-mine-chip"
          :class="{ done: checklist.isDone(item.id) }"
        >
          <span class="start-mine-check">{{ checklist.isDone(item.id) ? '✓' : '○' }}</span>
          {{ item.title }}
        </span>
      </div>
      <div class="start-mine-actions">
        <button v-if="myDone" type="button" class="start-mine-btn" @click="checklist.clearDone()">清空已办状态</button>
        <button type="button" class="start-mine-btn" @click="scrollToList">继续看全部条目</button>
        <button type="button" class="start-mine-btn" @click="exportChecklist">导出清单</button>
        <button type="button" class="start-mine-btn" :disabled="sharingChecklist" @click="shareChecklist">
          {{ sharingChecklist ? '分享中…' : '分享清单' }}
        </button>
        <button type="button" class="start-mine-btn" @click="printChecklist">打印清单</button>
      </div>
      <div v-if="myUndone.length" class="start-remind">
        <div class="start-remind-head">
          <b>手机日历提醒</b>
          <span>可选 · 只写进你的日历</span>
        </div>
        <p class="start-remind-desc">给要办的条目选一个日期，导出 .ics；日历会在 3 天前和当天 9:00 提醒。</p>
        <div class="start-remind-list">
          <label v-for="item in myUndone" :key="item.id" class="start-remind-row">
            <span class="start-remind-item">{{ item.title }}</span>
            <input
              class="start-remind-input"
              type="date"
              :min="today"
              :value="checklist.remindAt(item.id) ?? ''"
              :aria-label="`${item.title} 的提醒日期`"
              @change="onReminderChange(item.id, $event)"
            />
          </label>
        </div>
        <div class="start-remind-actions">
          <button
            type="button"
            class="start-mine-btn"
            :disabled="!reminderItems.length"
            @click="exportCalendar"
          >加入手机日历</button>
          <button v-if="reminderItems.length" type="button" class="start-mine-btn" @click="clearReminders">清除全部提醒</button>
          <span v-if="!reminderItems.length" class="start-remind-hint">选了日期才能导出</span>
        </div>
      </div>
      <p v-if="actionNote" class="start-mine-note" role="status">{{ actionNote }}</p>
    </section>

    <div class="start-tabs" role="tablist" aria-label="四个办事入口">
      <button
        v-for="tab in entryTabs"
        :key="tab.key"
        type="button"
        role="tab"
        class="start-tab"
        :class="{ active: entry === tab.key }"
        :aria-selected="entry === tab.key"
        :title="tab.desc"
        @click="setEntry(tab.key)"
      >
        <span class="start-tab-icon" aria-hidden="true"><component :is="tab.icon" /></span>
        <span class="start-tab-body">
          <span class="start-tab-label">{{ tab.label }}</span>
          <span class="start-tab-desc">{{ tab.short }}</span>
        </span>
      </button>
    </div>

    <section v-if="entry === 'tasks'" ref="wizardEl" class="start-section">
      <RightsWizard @browse="scrollToList" @calc="router.push('/dashboard')" @policy="router.push('/policy')" @ask-ai="openAi" />
      <div ref="listEl" class="start-list-head">
        <h3 class="start-section-title">全部待办条目</h3>
        <p class="start-section-desc">按高频优先列；不是让你一次全办，先挑和你现在最相关的 1–2 条。</p>
      </div>
      <div class="start-list">
        <RightsItemCard v-for="item in list" :key="item.id" :item="item" />
      </div>
    </section>

    <section v-else-if="entry === 'benefits'" class="start-section">
      <div class="start-list-head">
        <h3 class="start-section-title">可能能领到的钱</h3>
        <p class="start-section-desc">先确认自己是否符合条件，再看当地标准。没有官方原文的条目不进来；金额一律写“按当地标准”。</p>
      </div>
      <div class="start-note start-note-info" role="note">
        这些是“可能领到”，不是“人人都有”。先打 12333 或当地经办机构确认资格，再准备材料。
      </div>
      <div class="start-list">
        <RightsItemCard v-for="item in list" :key="item.id" :item="item" />
      </div>
    </section>

    <section v-else-if="entry === 'social'" class="start-section">
      <div class="start-list-head">
        <h3 class="start-section-title">社保医保：先查状态，再办业务</h3>
        <p class="start-section-desc">参保、断缴、转移、异地就医、退休年限——先看自己缺哪一步，再点官方入口。</p>
      </div>
      <div class="start-quick">
        <button type="button" class="start-quick-card" @click="router.push('/policy?tab=manual')">
          <b>权益速查</b><span>{{ RIGHTS_CATALOG.length }} 条权益 + 官方原文</span>
        </button>
        <button type="button" class="start-quick-card" @click="router.push('/planning')">
          <b>养老测算</b><span>职工/灵活就业缴费与养老金对比</span>
        </button>
        <button type="button" class="start-quick-card" @click="router.push('/policy?tab=province')">
          <b>省级入口</b><span>31 省政务/人社/医保入口</span>
        </button>
      </div>
      <div class="start-list">
        <RightsItemCard v-for="item in list" :key="item.id" :item="item" />
      </div>

      <!-- 四个入口按高频截断，但“30 条可办清单”不能有 5 条在首页找不到。
           这里只补入口，不复制全文：点进去由 /guides 的分类页展示完整教程。 -->
      <div v-if="extraL2.length" class="start-extra">
        <div class="start-list-head">
          <h4 class="start-sub-title">还有 {{ extraL2.length }} 条：养老、失业与登记</h4>
          <p class="start-section-desc">这 {{ extraL2.length }} 条被四个入口的高频截断挡在外面，完整教程在「怎么弄」；点一条直接到对应分类。</p>
        </div>
        <div class="start-extra-grid">
          <button
            v-for="item in extraL2"
            :key="item.id"
            type="button"
            class="start-quick-card start-extra-card"
            @click="router.push(`/guides?cat=${item.category}`)"
          >
            <b>{{ item.title }}</b>
            <span>去「怎么弄」看完整步骤 →</span>
          </button>
        </div>
      </div>
    </section>

    <section v-else class="start-section">
      <div class="start-list-head">
        <h3 class="start-section-title">遇到麻烦：先留证据，再走流程</h3>
        <p class="start-section-desc">欠薪、辞退、工伤、扣款——不要只和对方口头拉扯；先把证据固定下来，再找对部门。</p>
      </div>
      <div class="start-quick start-quick-4">
        <button type="button" class="start-quick-card" @click="router.push('/rights?tab=prep')">
          <b>说清情况</b><span>3 分钟生成可打印准备单</span>
        </button>
        <button type="button" class="start-quick-card" @click="router.push('/rights?tab=compensation')">
          <b>补偿计算</b><span>经济补偿/赔偿金试算</span>
        </button>
        <button type="button" class="start-quick-card" @click="router.push('/rights?tab=guide')">
          <b>维权指南</b><span>5 步流程 + 12351 工会调解</span>
        </button>
        <button type="button" class="start-quick-card" @click="router.push('/rights?tab=document')">
          <b>文书生成</b><span>仲裁申请书/被迫解除通知等</span>
        </button>
      </div>
      <RightsPathPanel />
      <div class="start-list">
        <RightsItemCard v-for="item in list" :key="item.id" :item="item" />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, ref, watch, type Component } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createPageHeading } from '../components/PageHeading'
import RightsWizard from '../components/RightsWizard.vue'
import RightsItemCard from '../components/RightsItemCard.vue'
import RightsPathPanel from '../components/RightsPathPanel.vue'
import { AlertTriangleIcon, ListChecksIcon, ShieldCheckIcon, WalletIcon } from '../components/icons'
import { RIGHTS_ENTRIES, type RightsEntryKey } from '../data/rights/entries'
import { RIGHTS_CATALOG, rightsForEntry, type RightsItem } from '../data/rights/catalog'
import { CITY_CHANNELS } from '../data/cityChannels'
import { useRightsChecklistStore } from '../stores/rightsChecklist'
import { downloadTextFile } from '../utils/download'
import { buildChecklistIcs } from '../utils/checklistCalendar'
import { buildChecklistHtml, buildChecklistShareText, buildChecklistText } from '../utils/checklistExport'
import { localDateString } from '../utils/localDate'
import { shareErrorMessage, shareRightsText } from '../utils/rightsShare'

const PageHeading = createPageHeading('start')

type EntryKey = RightsEntryKey

const router = useRouter()
const route = useRoute()

/** 四个入口各配一个图标：纯文字的四张卡看不出区别，用形状先把「该做什么 / 能拿什么 / 社保 / 麻烦」分开 */
const ENTRY_ICONS: Record<EntryKey, Component> = {
  tasks: ListChecksIcon,
  benefits: WalletIcon,
  social: ShieldCheckIcon,
  trouble: AlertTriangleIcon,
}
const entryTabs = RIGHTS_ENTRIES.map(({ key, title, desc, short }) => ({
  key,
  label: title,
  desc,
  short,
  icon: ENTRY_ICONS[key],
}))

/** 首屏右侧的三步流程图：把原来要读一段话才懂的流程，变成三个能一眼扫完的节点 */
const flowSteps = [
  { title: '选城市', desc: '按你工作 / 参保的城市，给本地官方入口' },
  { title: '选身份', desc: '在职、灵活就业、刚毕业，点一下就行' },
  { title: '拿清单', desc: '3–7 条该办的事：第一步、时限、去哪办' },
]

/** 四个入口实际覆盖的 L2；用于把被高频截断挡在外面的条目补成入口，避免首页宣称 30 条却只能找到 25 条。 */
const coveredL2Ids = new Set(
  RIGHTS_ENTRIES.flatMap(({ key }) => rightsForEntry(key).map((item) => item.id)),
)
const extraL2 = RIGHTS_CATALOG.filter((item) => item.level === 'L2' && !coveredL2Ids.has(item.id))

function readEntry(): EntryKey {
  const q = route.query.entry
  return typeof q === 'string' && RIGHTS_ENTRIES.some((item) => item.key === q) ? (q as EntryKey) : 'tasks'
}

const checklist = useRightsChecklistStore()
const entry = ref<EntryKey>(readEntry())
const listEl = ref<HTMLElement | null>(null)
const wizardEl = ref<HTMLElement | null>(null)
const list = computed<RightsItem[]>(() => rightsForEntry(entry.value))
const l2Count = computed(() => RIGHTS_CATALOG.filter((item) => item.level === 'L2').length)
const myItems = computed<RightsItem[]>(() =>
  RIGHTS_CATALOG.filter((item) => checklist.isSaved(item.id) || checklist.isDone(item.id)),
)
const myDone = computed(() => myItems.value.filter((item) => checklist.isDone(item.id)).length)
const myUndone = computed(() => myItems.value.filter((item) => !checklist.isDone(item.id)))
const myPct = computed(() => (myItems.value.length ? Math.round((myDone.value / myItems.value.length) * 100) : 0))
const today = computed(() => localDateString())
const reminderItems = computed(() => myUndone.value.filter((item) => checklist.remindAt(item.id)))
const deadlineItems = computed(() => myItems.value.filter((item) => item.deadline && !checklist.isDone(item.id)))
const deadlinePreview = computed(() => {
  const shown = deadlineItems.value.slice(0, 3).map((item) => `${item.title}（${item.deadline}）`)
  return deadlineItems.value.length > shown.length ? `${shown.join('；')} 等 ${deadlineItems.value.length} 条` : shown.join('；')
})
const actionNote = ref('')
const sharingChecklist = ref(false)

watch(() => route.query.entry, () => { entry.value = readEntry() })

function setEntry(key: EntryKey) {
  entry.value = key
  void router.replace({ path: '/start', query: key === 'tasks' ? {} : { entry: key } })
}

function scrollToList() {
  void nextTick(() => listEl.value?.scrollIntoView({ behavior: 'smooth', block: 'start' }))
}

function startWizard() {
  setEntry('tasks')
  void nextTick(() => wizardEl.value?.scrollIntoView({ behavior: 'smooth', block: 'start' }))
}

function openAi(prompt: string) {
  window.dispatchEvent(new CustomEvent('app:open-ai', { detail: { prompt } }))
}

async function shareChecklist() {
  if (!myItems.value.length || sharingChecklist.value) return
  sharingChecklist.value = true
  try {
    const mode = await shareRightsText(
      '我的办事清单',
      buildChecklistShareText(myItems.value, {
        done: checklist.isDone,
        date: localDateString(),
      }),
    )
    actionNote.value = mode === 'shared' ? '已打开系统分享，可直接发给工友。' : '已复制整张清单，可直接发给工友。'
  } catch (error) {
    const message = shareErrorMessage(error)
    if (message) actionNote.value = message
  } finally {
    sharingChecklist.value = false
  }
}

function exportChecklist() {
  const date = localDateString()
  const ok = downloadTextFile({
    filename: `没钱-我的清单-${date}.txt`,
    content: buildChecklistText(myItems.value, checklist.isDone, date),
  })
  actionNote.value = ok ? '已导出 txt，可打印或发给家人；不含身份证/工资。' : '当前浏览器不支持下载，可改用「打印清单」。'
}

function printChecklist() {
  const win = window.open('', '_blank')
  if (!win) {
    actionNote.value = '浏览器拦截了打印窗口，请允许弹窗，或先「导出清单」。'
    return
  }
  win.document.write(buildChecklistHtml(myItems.value, checklist.isDone))
  win.document.close()
  win.opener = null
  win.focus()
  window.setTimeout(() => win.print(), 200)
  actionNote.value = '已打开打印页；在打印窗口选「另存为 PDF」。'
}

function onReminderChange(id: string, event: Event) {
  const value = (event.target as HTMLInputElement).value
  const saved = checklist.setReminder(id, value)
  actionNote.value = saved
    ? `已设提醒：${saved}；导出日历后生效。`
    : '已清除这条提醒。'
}

function exportCalendar() {
  const content = buildChecklistIcs(myUndone.value, {
    remindAt: checklist.remindAt,
    done: checklist.isDone,
    generatedAt: new Date(),
  })
  if (!content) {
    actionNote.value = '先给至少一条要办的条目选日期，再导出日历。'
    return
  }
  const date = localDateString()
  const ok = downloadTextFile({
    filename: `没钱-办事提醒-${date}.ics`,
    content,
    mimeType: 'text/calendar;charset=utf-8',
  })
  actionNote.value = ok
    ? '已生成 .ics；打开文件后确认加入手机日历。'
    : '当前浏览器不支持下载，可换手机自带浏览器再试。'
}

function clearReminders() {
  for (const item of myUndone.value) checklist.setReminder(item.id, null)
  actionNote.value = '已清除本清单的全部提醒。'
}
</script>

<style scoped>
.start { display: flex; flex-direction: column; gap: 20px; padding-bottom: 8px; }
/* 首屏两栏：左边一句话 + 按钮，右边三步流程图；底部一行免责声明横跨两栏。
   文字不再铺满整行，右侧留一块视觉锚点，眼睛有地方落。 */
.start-hero {
  position: relative; overflow: hidden;
  display: grid;
  grid-template-columns: minmax(0, 1.12fr) minmax(300px, .88fr);
  align-items: center;
  gap: 18px 48px;
  padding: 32px 36px 22px;
  background: var(--paper-dots) 0 0 / 16px 16px, var(--hero-bg);
  border: 1px solid var(--hero-border);
  border-left: 4px solid var(--color-primary-700);
  border-radius: var(--radius-md);
  box-shadow: var(--hero-shadow);
}
.start-hero::after {
  content: '办'; position: absolute; right: 12px; bottom: -64px;
  font-family: var(--font-family-display); font-size: 280px; font-weight: 700; line-height: 1;
  color: var(--hero-border); opacity: .2; transform: rotate(-5deg);
  pointer-events: none;
}
.start-hero > * { position: relative; z-index: 1; }
.start-hero-main { display: flex; flex-direction: column; gap: 14px; min-width: 0; }
.start-kicker {
  display: inline-flex; align-items: center; gap: 9px; align-self: flex-start;
  font-family: var(--font-family-display); font-size: var(--font-size-sm); font-weight: 700;
  color: var(--color-seal-text); letter-spacing: .16em;
}
.start-kicker::before { content: ''; width: 20px; height: 2px; background: var(--color-seal); }
.start-title {
  margin: 0; max-width: 720px;
  font-family: var(--font-family-display);
  max-width: 780px;
  font-size: clamp(31px, 2.85vw, 39px); font-weight: 700; line-height: 1.35; letter-spacing: .015em;
  color: var(--color-text-primary); text-wrap: balance;
}
.start-lead { margin: 0; max-width: 560px; font-size: var(--font-size-lg); line-height: 1.75; color: var(--color-text-secondary); }
.start-cta-row { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; margin-top: 4px; }
.start-cta {
  min-height: 46px; display: inline-flex; align-items: center; gap: 10px; padding: 0 22px;
  border: 1px solid var(--color-bg-brand-hover); border-radius: var(--radius-sm); cursor: pointer;
  background: var(--color-bg-brand);
  color: var(--color-text-on-primary); font-size: var(--font-size-md); font-weight: 700;
  box-shadow: 3px 3px 0 var(--color-seal);
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}
.start-cta:hover { transform: translate(-1px, -1px); box-shadow: 4px 4px 0 var(--color-seal); }
.start-cta span { font-size: var(--font-size-lg); line-height: 1; }
.start-cta-secondary {
  min-height: 46px; padding: 0 20px; border-radius: var(--radius-sm); cursor: pointer;
  background: transparent; border: 1px solid var(--color-border-secondary);
  color: var(--color-text-primary); font-size: var(--font-size-sm); font-weight: 600;
  transition: border-color var(--transition-fast), background var(--transition-fast);
}
.start-cta-secondary:hover { border-color: var(--color-primary-700); background: var(--color-bg-tertiary); }
.start-cta-meta { font-size: var(--font-size-xs); color: var(--color-text-tertiary); }
.start-facts { margin: 2px 0 0; font-size: var(--font-size-sm); font-weight: 600; color: var(--color-text-brand); letter-spacing: .01em; }
.start-disclaimer {
  grid-column: 1 / -1; margin: 0;
  font-size: var(--font-size-xs); line-height: 1.65; color: var(--color-text-tertiary);
  border-top: 1px dashed var(--color-border-secondary); padding-top: 12px;
}

/* 三步流程：手册目录式编号 + 细虚线分隔，不用发光圆点 */
.start-flow {
  list-style: none; margin: 0; padding: 2px 0 2px 22px;
  border-left: 1px solid var(--color-border-secondary);
  display: flex; flex-direction: column; gap: 0;
}
.start-flow-step { position: relative; display: flex; align-items: baseline; gap: 14px; padding: 13px 0; }
.start-flow-step:not(:last-child) { border-bottom: 1px dashed var(--color-border-primary); }
.start-flow-num {
  flex: none; width: 38px;
  color: var(--color-seal-text); font-family: var(--font-family-display);
  font-size: 25px; font-weight: 700; font-style: italic; line-height: 1.1;
  font-variant-numeric: tabular-nums;
}
.start-flow-text { display: flex; flex-direction: column; gap: 2px; min-width: 0; }
.start-flow-text b { font-family: var(--font-family-display); font-size: 19px; font-weight: 700; color: var(--color-text-primary); line-height: 1.4; }
.start-flow-text span { font-size: var(--font-size-sm); line-height: 1.6; color: var(--color-text-secondary); }

.start-note {
  margin-bottom: 10px; padding: 9px 12px;
  border: 1px solid var(--color-border-primary); border-radius: var(--radius-sm);
  font-size: var(--font-size-xs); line-height: 1.6; color: var(--color-text-secondary);
  background: var(--color-bg-secondary);
}
.start-note-info { border-color: var(--color-alert-border-info); background: var(--color-alert-bg-info); color: var(--color-alert-text-info); }
/* 入口卡：图标 + 标题 + 一句话说明，四张并排；选中的那张描边 + 图标底色变实 */
.start-tabs { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px; }
.start-tab {
  display: flex; align-items: flex-start; gap: 12px; min-height: 92px; padding: 16px; cursor: pointer;
  background: var(--color-bg-primary); border: 1px solid var(--color-border-primary);
  border-radius: var(--radius-md); color: var(--color-text-secondary);
  text-align: left; box-shadow: var(--shadow-card);
  transition: transform var(--transition-fast), border-color var(--transition-fast), box-shadow var(--transition-fast);
}
.start-tab:hover { transform: translate(-1px, -1px); border-color: var(--color-primary-700); }
.start-tab-icon {
  flex: none; width: 40px; height: 40px; border-radius: var(--radius-sm);
  display: inline-flex; align-items: center; justify-content: center;
  background: transparent; border: 1px solid var(--color-border-secondary); color: var(--color-text-secondary);
  transition: background var(--transition-fast), color var(--transition-fast), border-color var(--transition-fast);
}
.start-tab-icon :deep(svg) { width: 22px; height: 22px; }
.start-tab-body { display: flex; flex-direction: column; gap: 4px; min-width: 0; }
.start-tab-label { font-family: var(--font-family-display); font-size: 19px; font-weight: 700; line-height: 1.35; color: var(--color-text-primary); }
.start-tab-desc { font-size: var(--font-size-xs); line-height: 1.55; color: var(--color-text-tertiary); }
.start-tab.active {
  border-color: var(--color-primary-700);
  background: var(--color-bg-primary);
  box-shadow: 4px 4px 0 var(--color-seal-soft);
  transform: translate(-1px, -1px);
}
.start-tab.active .start-tab-icon { background: var(--color-seal); border-color: var(--color-seal); color: var(--color-seal-ink); }
.start-section { display: flex; flex-direction: column; gap: 12px; }
.start-list-head { display: flex; flex-direction: column; gap: 5px; margin-top: 6px; scroll-margin-top: 84px; }
.start-section-title {
  margin: 0; padding-left: 14px; border-left: 4px solid var(--color-seal);
  font-family: var(--font-family-display);
  font-size: var(--font-size-3xl); font-weight: 700; line-height: 1.3; color: var(--color-text-primary);
}
.start-section-desc { margin: 0; font-size: var(--font-size-base); line-height: 1.65; color: var(--color-text-secondary); }
.start-list { display: flex; flex-direction: column; gap: 12px; }
/* 首屏只渲染视口内卡片；下方卡片交给浏览器按需布局，减少 4G 手机上的首屏样式/布局开销。
   contain-intrinsic-size 给未渲染卡片一个接近真实的高度，滚动条不会先短后长。 */
.start-list > * { content-visibility: auto; contain-intrinsic-size: auto 190px; }
.start-sub-title { margin: 0; font-size: var(--font-size-lg); font-weight: 650; color: var(--color-text-primary); }
.start-extra {
  display: flex; flex-direction: column; gap: 8px;
  margin-top: 6px; padding-top: 12px;
  border-top: 1px dashed var(--color-border-primary);
}
.start-extra-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; }
.start-extra-card b { font-size: var(--font-size-sm); }
.start-extra-card span { color: var(--color-text-brand); }
.start-quick { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 10px; }
.start-quick.start-quick-4 { grid-template-columns: repeat(4, minmax(0, 1fr)); }
.start-quick-card {
  display: flex; flex-direction: column; align-items: flex-start; gap: 5px;
  padding: 15px 16px; text-align: left; cursor: pointer;
  background: var(--color-bg-primary); border: 1px solid var(--color-border-primary); border-radius: var(--radius-md);
  transition: transform var(--transition-fast), border-color var(--transition-fast), box-shadow var(--transition-fast);
}
.start-quick-card b { font-size: var(--font-size-md); color: var(--color-text-primary); }
.start-quick-card span { font-size: var(--font-size-sm); line-height: 1.55; color: var(--color-text-tertiary); }
.start-quick-card:hover { transform: translateY(-1px); border-color: var(--color-primary-500); box-shadow: var(--color-shadow-sm); }
.start-mine {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 14px 16px;
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-success-500);
  border-radius: var(--radius-lg);
}
.start-mine-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 10px; }
.start-mine-kicker { font-size: 10px; color: var(--color-text-tertiary); }
.start-mine-title { margin: 0; font-size: var(--font-size-md); color: var(--color-text-primary); }
.start-mine-count { font-size: var(--font-size-xs); color: var(--color-success-700); font-weight: 650; }
.start-mine-progress { height: 6px; background: var(--color-bg-primary); border-radius: var(--radius-full); overflow: hidden; }
.start-mine-progress i { display: block; height: 100%; background: var(--color-success-500); border-radius: inherit; transition: width .2s; }
.start-mine-desc { margin: 0; font-size: var(--font-size-xs); color: var(--color-text-tertiary); line-height: 1.5; }
.start-mine-deadline {
  margin: 0; padding: 7px 9px; border: 1px solid var(--color-warning-500);
  border-radius: var(--radius-md); background: var(--color-bg-primary);
  font-size: var(--font-size-xs); line-height: 1.6; color: var(--color-text-secondary);
}
.start-mine-deadline b { color: var(--color-warning-700); }
.start-mine-note { margin: 0; font-size: var(--font-size-xs); color: var(--color-success-700); }
.start-mine-list { display: flex; flex-wrap: wrap; gap: 6px; }
.start-mine-chip {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  max-width: 100%;
  padding: 4px 8px;
  border: 1px solid var(--color-border-primary);
  border-radius: var(--radius-full);
  background: var(--color-bg-primary);
  font-size: var(--font-size-xs);
  line-height: 1.5;
  color: var(--color-text-secondary);
}
.start-mine-chip.done { border-color: var(--color-success-500); color: var(--color-success-700); }
.start-mine-check { font-size: 10px; }
.start-mine-actions { display: flex; gap: 8px; flex-wrap: wrap; }
.start-mine-btn {
  min-height: 36px;
  padding: 0 10px;
  border: 1px solid var(--color-border-primary);
  border-radius: var(--radius-full);
  background: var(--color-bg-primary);
  color: var(--color-text-secondary);
  font-size: var(--font-size-xs);
  cursor: pointer;
}
.start-mine-btn:hover { border-color: var(--color-primary-500); color: var(--color-text-brand); }
.start-mine-btn:disabled { opacity: .55; cursor: wait; }
.start-remind {
  display: flex; flex-direction: column; gap: 8px;
  padding: 10px 12px;
  border: 1px dashed var(--color-border-primary);
  border-radius: var(--radius-md);
  background: var(--color-bg-primary);
}
.start-remind-head { display: flex; align-items: baseline; justify-content: space-between; gap: 8px; }
.start-remind-head b { font-size: var(--font-size-xs); color: var(--color-text-primary); }
.start-remind-head span { font-size: 10px; color: var(--color-text-tertiary); }
.start-remind-desc { margin: 0; font-size: var(--font-size-xs); line-height: 1.6; color: var(--color-text-tertiary); }
.start-remind-list { display: flex; flex-direction: column; gap: 6px; }
.start-remind-row {
  display: grid; grid-template-columns: minmax(0, 1fr) 150px; gap: 8px; align-items: center;
  font-size: var(--font-size-xs);
}
.start-remind-item { min-width: 0; color: var(--color-text-secondary); line-height: 1.5; }
.start-remind-input {
  width: 100%; min-height: 32px; padding: 0 8px;
  border: 1px solid var(--color-border-primary); border-radius: var(--radius-sm);
  background: var(--color-bg-secondary); color: var(--color-text-secondary);
  font: inherit;
}
.start-remind-input:focus { outline: 2px solid var(--color-primary-500); outline-offset: 1px; }
.start-remind-actions { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; }
.start-remind-hint { font-size: 10px; color: var(--color-text-tertiary); }

@media (max-width: 900px) {
  /* 窄屏：流程图从右侧竖排改成三列横排，仍是一眼能扫完的三个节点 */
  .start-hero { grid-template-columns: 1fr; gap: 18px; }
  .start-flow { flex-direction: row; gap: 10px; padding: 12px 0 0; border-left: 0; border-top: 1px solid var(--color-border-secondary); }
  .start-flow-step { flex: 1; flex-direction: column; align-items: flex-start; gap: 4px; padding: 0; }
  .start-flow-step:not(:last-child) { border-bottom: 0; border-right: 1px dashed var(--color-border-primary); padding-right: 8px; }
  .start-flow-num { width: auto; font-size: 20px; }
  .start-flow-text b { font-size: var(--font-size-md); }
  .start-flow-text span { font-size: var(--font-size-xs); }
}
@media (max-width: 700px) {
  .start-tabs { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .start-tab { min-height: 0; padding: 12px; gap: 10px; }
  .start-tab-icon { width: 34px; height: 34px; }
  .start-tab-icon :deep(svg) { width: 18px; height: 18px; }
  .start-tab-label { font-size: var(--font-size-md); }
  .start-quick { grid-template-columns: 1fr; }
  .start-quick.start-quick-4 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .start-extra-grid { grid-template-columns: 1fr; }
}
@media (max-width: 480px) {
  .start-hero { padding: 24px 20px 18px; }
  .start-hero::after { font-size: 190px; bottom: -48px; right: 4px; }
  .start-lead { font-size: var(--font-size-base); }
  .start-cta-row { gap: 10px; }
  .start-cta, .start-cta-secondary { width: 100%; justify-content: center; }
  .start-cta-meta { width: 100%; text-align: center; }
  /* 手机上先保住形状：步骤标题、入口标题够大，说明句藏起来（入口的说明仍在 title 里） */
  .start-flow-text span { display: none; }
  .start-tab-desc { display: none; }
  .start-remind-row { grid-template-columns: 1fr; gap: 2px; }
}
</style>
