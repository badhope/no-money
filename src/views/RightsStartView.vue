<template>
  <div class="start">
    <PageHeading />

    <!-- 首屏：左边一句人话 + 主按钮，右边一张真实的清单样张（有保存清单时显示自己的） -->
    <section class="start-hero">
      <div class="start-hero-main">
        <span class="start-kicker">写给每一种刚开始打拼的你 · 覆盖 {{ CITY_CHANNELS.length }} 城</span>
        <h2 class="start-title">该拿的钱，<br>该办的事，<br><span class="start-title-mark">先问清楚。</span></h2>
        <p class="start-lead">查你能领的补贴、算真正到手的钱、找到本地官方入口。不注册、不填身份证，先弄清楚下一步做什么。</p>
        <div class="start-cta-row">
          <button type="button" class="start-cta" @click="startWizard">
            30 秒生成我的办事清单 <span aria-hidden="true">→</span>
          </button>
          <button type="button" class="start-cta-secondary" @click="setEntry('benefits')">先看看能拿什么</button>
        </div>
        <div class="start-role-quick" role="group" aria-label="按身份直接进入第一课">
          <span>先选你是谁：</span>
          <button
            v-for="role in ROLE_CARDS"
            :key="`quick-${role.id}`"
            type="button"
            @click="router.push(roleRoute(role.id))"
          >{{ role.quickLabel }}</button>
          <button
            v-if="lastRole"
            type="button"
            class="start-role-continue"
            @click="router.push(roleRoute(lastRole))"
          >上次看的是「{{ lastRoleLabel }}」· 继续 →</button>
        </div>
        <div class="start-trust" aria-label="数据与覆盖">
          <div class="start-trust-item"><b>{{ CITY_CHANNELS.length }}<em>城</em></b><span>本地官方入口</span></div>
          <div class="start-trust-item"><b>{{ RIGHTS_CATALOG.length }}<em>条</em></b><span>权益与办事条目</span></div>
          <div class="start-trust-item"><b>{{ l2Count }}<em>条</em></b><span>可办清单</span></div>
        </div>
        <p class="start-disclaimer">不注册、不填身份证/工资；不代办、不代缴。具体金额、比例、截止日期以当地最新文件为准。</p>
      </div>

      <div class="start-paper-stage" aria-label="办事清单样张">
        <div class="start-paper-back" aria-hidden="true"></div>
        <div class="start-paper">
          <div class="start-paper-head">
            <div>
              <div class="start-paper-title">{{ myItems.length ? '我的办事清单' : '办事清单 · 样张' }}</div>
              <div class="start-paper-sub">{{ myItems.length ? `已存 ${myItems.length} 条 · 已办 ${myDone} 条 · 只在本机` : '生成后按你的城市与身份列 3–7 条' }}</div>
            </div>
            <div class="start-paper-city">{{ cityLabel }} · {{ store.rule?.year || 2026 }}</div>
          </div>
          <ul class="start-paper-list">
            <li v-for="(item, idx) in heroList" :key="item.id">
              <span class="start-paper-check" :class="heroItemState(item, idx)" aria-hidden="true">{{ heroItemState(item, idx) === 'done' ? '✓' : heroItemState(item, idx) === 'doing' ? '!' : '' }}</span>
              <div class="start-paper-text">
                <b>{{ item.title }}</b>
                <span>{{ item.oneLiner }}</span>
              </div>
              <em>{{ heroItemTag(item, idx) }}</em>
            </li>
          </ul>
          <div class="start-paper-foot">
            <span>{{ myItems.length ? '不保存城市/工资 · 不上传' : '本机生成 · 不用登录 · 不上传' }}</span>
            <div class="start-mini-stamp">已核<br>{{ l2Count }} 条</div>
          </div>
        </div>
        <div class="start-float-note"><i></i><span>已把{{ cityLabel }} <b>官方入口</b> 排在前面</span></div>
      </div>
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

    <section class="start-roles" aria-label="按身份选第一课">
      <div class="start-roles-head">
        <div>
          <span class="start-roles-kicker">先选你现在是谁</span>
          <h3>五种身份，<em>五条不同的第一课</em>。</h3>
        </div>
        <span class="start-roles-note">点一张卡，直接给你对应的常识、清单和本地官方入口 ↓</span>
      </div>
      <div class="start-roles-grid">
        <button
          v-for="role in ROLE_CARDS"
          :key="role.id"
          type="button"
          class="start-role-card"
          :class="`role-${role.id}`"
          @click="router.push(roleRoute(role.id))"
        >
          <span class="src-top"><em>{{ role.index }}</em><i>{{ role.badge }}</i></span>
          <b>{{ role.cardTitle }}</b>
          <span class="src-hint">{{ role.cardHint }}</span>
          <span class="src-go">看我的第一课 →</span>
        </button>
      </div>
    </section>

    <div class="start-entries-head">
      <h2>你现在最想解决什么？</h2>
      <span>不用登录，点一个入口就能开始 ↓</span>
    </div>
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
        <span class="start-tab-index" aria-hidden="true">{{ tab.index }}</span>
        <span class="start-tab-icon" aria-hidden="true"><component :is="tab.icon" /></span>
        <span class="start-tab-body">
          <span class="start-tab-label">{{ tab.label }}</span>
          <span class="start-tab-desc">{{ tab.short }}</span>
        </span>
        <span class="start-tab-arrow" aria-hidden="true">↗</span>
      </button>
    </div>

    <section class="start-evidence" aria-label="数据说明">
      <div class="start-evidence-left">
        <div class="start-evidence-seal" aria-hidden="true">核</div>
        <div>
          <b>数据不是拍脑袋</b>
          <span>每条权益带官方来源与核验日期；查不到现行原文就写「待核验」，不拿别城数字凑。</span>
        </div>
      </div>
      <div class="start-evidence-nums">
        <div><b>{{ CITY_CHANNELS.length }}<em> 城</em></b><span>本地官方入口</span></div>
        <div><b>{{ RIGHTS_CATALOG.length }}<em> 条</em></b><span>权益与办事条目</span></div>
        <div><b>{{ l2Count }}<em> 条</em></b><span>可办清单</span></div>
      </div>
    </section>

    <section v-if="entry === 'tasks'" ref="wizardEl" class="start-section">
      <RightsWizard @browse="scrollToList" @calc="router.push('/dashboard')" @policy="router.push('/policy')" @ask-ai="openAi" @open-role="openRole" />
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
import { computed, nextTick, onMounted, ref, watch, type Component } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createPageHeading } from '../components/PageHeading'
import RightsWizard from '../components/RightsWizard.vue'
import RightsItemCard from '../components/RightsItemCard.vue'
import RightsPathPanel from '../components/RightsPathPanel.vue'
import { AlertTriangleIcon, ListChecksIcon, ShieldCheckIcon, WalletIcon } from '../components/icons'
import { RIGHTS_ENTRIES, type RightsEntryKey } from '../data/rights/entries'
import { RIGHTS_CATALOG, rightsForEntry, type RightsItem } from '../data/rights/catalog'
import { GRADUATE_ITEM_IDS } from '../data/rights/graduate'
import { ROLE_CARDS, roleRoute, type RoleId } from '../data/rights/roles'
import { readLastRole, roleLabelOf } from '../utils/roleMemory'
import { CITY_CHANNELS } from '../data/cityChannels'
import { useRightsChecklistStore } from '../stores/rightsChecklist'
import { useMainStore } from '../stores/main'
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
const entryTabs = RIGHTS_ENTRIES.map(({ key, index, title, desc, short }) => ({
  key,
  index,
  label: title,
  desc,
  short,
  icon: ENTRY_ICONS[key],
}))

const store = useMainStore()
const cityLabel = computed(() => store.rule?.cityName || '本城')
/** 首页右侧清单：没有保存清单时展示真实 L2 条目的样张；有保存清单时展示自己的前 4 条 */
const sampleHeroItems = computed(() => {
  const l2 = RIGHTS_CATALOG.filter(item => item.level === 'L2')
  const shortTitles = l2.filter(item => item.title.length <= 15)
  return (shortTitles.length >= 4 ? shortTitles : l2).slice(0, 4)
})
const heroList = computed<RightsItem[]>(() => (myItems.value.length ? myItems.value : sampleHeroItems.value).slice(0, 4))
function heroItemState(item: RightsItem, idx: number): 'done' | 'doing' | 'todo' {
  if (myItems.value.length) return checklist.isDone(item.id) ? 'done' : 'todo'
  if (idx === 0) return 'done'
  if (idx === 1) return 'doing'
  return 'todo'
}
function heroItemTag(item: RightsItem, idx: number): string {
  if (myItems.value.length) {
    if (checklist.isDone(item.id)) return '已办'
    if (checklist.remindAt(item.id)) return '已设提醒'
    return item.deadline ? '看时限' : '待办'
  }
  return idx === 0 ? '先办' : idx === 1 ? '待办' : idx === 2 ? '待办' : '备用'
}

/** 四个入口实际覆盖的 L2；用于把被高频截断挡在外面的条目补成入口，避免首页宣称 30 条却只能找到 25 条。 */
const coveredL2Ids = new Set(
  RIGHTS_ENTRIES.flatMap(({ key }) => rightsForEntry(key).map((item) => item.id)),
)
const ROLE_HIDDEN_IDS = new Set([
  ...GRADUATE_ITEM_IDS,
  'right-intern-agreement',
  'right-intern-safety',
  'right-employed-social-check',
  'right-overtime-pay',
  'right-resignation',
  'right-public-employment',
])
// 毕业新人/角色路线条目在各自专页成体系呈现，不在社保入口末尾堆成一大片卡片
const extraL2 = RIGHTS_CATALOG.filter((item) => item.level === 'L2' && !coveredL2Ids.has(item.id) && !ROLE_HIDDEN_IDS.has(item.id))

function readEntry(): EntryKey {
  const q = route.query.entry
  return typeof q === 'string' && RIGHTS_ENTRIES.some((item) => item.key === q) ? (q as EntryKey) : 'tasks'
}

const checklist = useRightsChecklistStore()
const lastRole = ref<RoleId | null>(null)
const lastRoleLabel = computed(() => (lastRole.value ? roleLabelOf(lastRole.value) : ''))
onMounted(() => { lastRole.value = readLastRole() })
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

function openRole(path: string) {
  void router.push(path)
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

/* ============================================================
   0.1.20 首页视觉改版（设计稿 v2）：纸墨封面 + 清单样张 + 四张入口
   旧样式在上方保留，给未动的交互区（清单操作/提醒/快捷卡）兜底。
   ============================================================ */
.start { max-width: 1240px; margin: 0 auto; gap: 20px; padding-bottom: 16px; }
.start-hero {
  display: grid; grid-template-columns: minmax(0, 1fr) 430px; align-items: center; gap: 44px;
  padding: 26px 30px 22px; overflow: hidden;
  background: var(--paper-dots) 0 0 / 16px 16px, var(--hero-bg);
  border: 1px solid var(--hero-border); border-radius: 20px;
  box-shadow: 0 14px 34px rgba(54, 44, 26, .07);
}
.start-hero::after { display: none; }
.start-hero-main { gap: 0; }
.start-kicker {
  font-family: var(--font-family-sans); font-size: 11.5px; font-weight: 600;
  letter-spacing: 1.6px; color: var(--color-text-tertiary);
}
.start-kicker::before { width: 26px; height: 1.5px; background: var(--color-seal); }
.start-title {
  margin: 14px 0 0; max-width: none;
  font-family: var(--font-family-display);
  font-size: clamp(38px, 3.9vw, 56px); font-weight: 700; line-height: 1.15; letter-spacing: -1px;
  color: var(--color-text-primary);
}
.start-title-mark { position: relative; display: inline-block; color: var(--color-seal); white-space: nowrap; z-index: 0; }
.start-title-mark::after {
  content: ""; position: absolute; left: 0; right: 0; bottom: 4px; height: 9px;
  background: var(--color-seal-soft); z-index: -1; border-radius: 2px;
}
.start-lead { margin: 14px 0 0; max-width: 560px; font-size: 15.5px; line-height: 1.75; color: var(--color-text-secondary); }
.start-cta-row { margin-top: 20px; gap: 12px; }
.start-cta {
  min-height: 50px; padding: 0 22px; border: 0; border-radius: 12px;
  background: var(--color-text-primary); color: var(--color-bg-primary);
  font-size: 15px; font-weight: 700; letter-spacing: .3px;
  box-shadow: 0 8px 18px rgba(24, 38, 31, .18);
}
.start-cta:hover { transform: translateY(-1px); box-shadow: 0 10px 22px rgba(24, 38, 31, .22); }
.start-cta-secondary {
  min-height: 50px; padding: 0 20px; border-radius: 12px;
  border: 1px solid var(--color-border-secondary); background: var(--color-bg-primary);
  color: var(--color-text-primary); font-size: 14px; font-weight: 600;
}
.start-cta-secondary:hover { background: var(--color-bg-secondary); border-color: var(--color-primary-700); }
.start-trust { display: flex; gap: 26px; margin-top: 20px; padding-top: 14px; border-top: 1px solid var(--color-border-primary); }
.start-trust-item { display: flex; flex-direction: column; gap: 2px; }
.start-trust-item b {
  font-family: var(--font-family-display); font-size: 20px; font-weight: 700; color: var(--color-text-primary);
  line-height: 1.25; font-variant-numeric: tabular-nums;
}
.start-trust-item b em {
  font-style: normal; font-family: var(--font-family-sans); font-size: 11.5px; font-weight: 600;
  color: var(--color-text-tertiary); margin-left: 2px;
}
.start-trust-item span { font-size: 11px; color: var(--color-text-tertiary); letter-spacing: .3px; }
.start-disclaimer {
  grid-column: auto; margin: 13px 0 0; padding-top: 9px;
  border-top: 1px dashed var(--color-border-primary);
  font-size: 10.5px; line-height: 1.6; color: var(--color-text-tertiary);
}

/* 右侧清单样张 */
.start-paper-stage { position: relative; height: 398px; min-width: 0; }
.start-paper-back {
  position: absolute; right: 4px; top: 18px; width: 292px; height: 350px; border-radius: 16px;
  background: var(--color-bg-tertiary); border: 1px solid var(--color-border-primary);
  transform: rotate(5deg); opacity: .85;
}
.start-paper-back::before { content: ""; position: absolute; inset: 16px; border: 1px dashed var(--color-border-primary); border-radius: 10px; opacity: .7; }
.start-paper {
  position: absolute; left: 8px; top: 6px; width: 328px; height: 372px; border-radius: 16px;
  background: var(--color-bg-primary); border: 1px solid var(--color-border-primary);
  transform: rotate(-2.2deg); box-shadow: 0 22px 44px rgba(54, 44, 26, .16);
  padding: 21px 21px 14px; display: flex; flex-direction: column;
}
.start-paper-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 8px; padding-bottom: 11px; border-bottom: 1px solid var(--color-border-primary); }
.start-paper-title { font-family: var(--font-family-display); font-size: 17px; font-weight: 700; letter-spacing: .4px; color: var(--color-text-primary); }
.start-paper-sub { margin-top: 3px; font-size: 10.5px; color: var(--color-text-tertiary); letter-spacing: .2px; }
.start-paper-city {
  flex: 0 0 auto; margin-top: 1px; padding: 3px 7px; border-radius: 6px;
  border: 1px solid var(--color-seal); background: var(--color-seal-soft);
  color: var(--color-seal-text); font-size: 10px; font-weight: 700; white-space: nowrap;
}
.start-paper-list { flex: 1; list-style: none; margin: 4px 0 0; padding: 0; display: flex; flex-direction: column; }
.start-paper-list li { display: flex; align-items: center; gap: 9px; padding: 9px 0; border-bottom: 1px solid var(--color-border-primary); min-width: 0; }
.start-paper-list li:last-child { border-bottom: 0; }
.start-paper-check {
  width: 18px; height: 18px; border-radius: 50%; flex: 0 0 auto;
  display: grid; place-items: center; font-size: 10px; font-weight: 800;
}
.start-paper-check.done { background: var(--accent-rights); color: var(--color-bg-primary); }
.start-paper-check.doing { background: var(--color-alert-bg-warning); color: var(--color-alert-title-warning); border: 1px solid var(--color-alert-border-warning); }
.start-paper-check.todo { border: 1.5px solid var(--color-border-secondary); }
.start-paper-text { min-width: 0; flex: 1; }
.start-paper-text b {
  display: block; font-size: 12.5px; font-weight: 700; line-height: 1.4; color: var(--color-text-primary);
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.start-paper-text span {
  display: block; margin-top: 1px; font-size: 10.5px; line-height: 1.45; color: var(--color-text-tertiary);
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.start-paper-list em { flex: 0 0 auto; font-style: normal; font-size: 10px; color: var(--color-text-tertiary); white-space: nowrap; }
.start-paper-foot { display: flex; align-items: center; justify-content: space-between; gap: 8px; padding-top: 8px; border-top: 1px dashed var(--color-border-secondary); }
.start-paper-foot > span { font-size: 10px; color: var(--color-text-tertiary); line-height: 1.4; }
.start-mini-stamp {
  width: 46px; height: 46px; flex: 0 0 auto; border-radius: 50%;
  border: 2px solid var(--color-seal); color: var(--color-seal-text);
  display: grid; place-items: center; text-align: center; line-height: 1.05;
  font-family: var(--font-family-display); font-size: 10px; font-weight: 700; transform: rotate(7deg);
  background: var(--color-bg-primary);
}
.start-float-note {
  position: absolute; left: -10px; bottom: 4px; display: flex; align-items: center; gap: 7px;
  padding: 8px 11px; border-radius: 10px; background: var(--color-text-primary); color: var(--color-bg-primary);
  font-size: 10.5px; line-height: 1.3; box-shadow: 0 10px 22px rgba(24, 38, 31, .22);
  transform: rotate(-1.2deg); max-width: calc(100% - 8px);
}
.start-float-note i { width: 6px; height: 6px; border-radius: 50%; background: var(--accent-income); flex: 0 0 auto; }
.start-float-note b { color: var(--color-seal-ink); font-weight: 700; }

/* 四入口标题与卡片 */
.start-entries-head { display: flex; align-items: baseline; justify-content: space-between; gap: 12px; margin-top: 6px; }
.start-entries-head h2 {
  margin: 0; font-family: var(--font-family-display); font-size: 25px; font-weight: 700;
  letter-spacing: .2px; color: var(--color-text-primary);
}
.start-entries-head span { font-size: 12px; color: var(--color-text-tertiary); }
.start-tabs { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; }
.start-tab {
  position: relative; overflow: hidden; display: flex; flex-direction: column; align-items: flex-start; gap: 0;
  min-height: 174px; padding: 17px 18px 14px; text-align: left; cursor: pointer;
  background: var(--color-bg-primary); border: 1px solid var(--color-border-primary);
  border-radius: 17px; box-shadow: 0 10px 24px rgba(54, 44, 26, .05);
  --tab-tint: var(--color-bg-tertiary);
  transition: transform var(--transition-fast), border-color var(--transition-fast), box-shadow var(--transition-fast);
}
.start-tab:nth-child(1) { --tab-tint: var(--color-seal-soft); }
.start-tab:nth-child(2) { --tab-tint: var(--color-alert-bg-warning); }
.start-tab:nth-child(3) { --tab-tint: var(--color-alert-bg-info); }
.start-tab:nth-child(4) { --tab-tint: var(--color-bg-tertiary); }
.start-tab::after {
  content: ""; position: absolute; right: -24px; top: -24px; width: 88px; height: 88px;
  border-radius: 50%; background: var(--tab-tint); opacity: .75; pointer-events: none;
}
.start-tab:hover { transform: translateY(-2px); border-color: var(--color-primary-700); }
.start-tab-index {
  font-family: var(--font-family-display); font-size: 12px; font-weight: 700; letter-spacing: 1px;
  color: var(--color-text-tertiary); line-height: 1.2;
}
.start-tab.active .start-tab-index { color: var(--color-seal-text); }
.start-tab-icon {
  position: relative; z-index: 1; width: 36px; height: 36px; margin-top: 12px; border-radius: 10px;
  display: inline-flex; align-items: center; justify-content: center;
  background: var(--tab-tint); border: 0; color: var(--color-text-secondary);
}
.start-tab-icon :deep(svg) { width: 19px; height: 19px; }
.start-tab-body { position: relative; z-index: 1; display: flex; flex-direction: column; gap: 4px; margin-top: 10px; min-width: 0; }
.start-tab-label {
  font-family: var(--font-family-display); font-size: 18.5px; font-weight: 700; line-height: 1.3;
  color: var(--color-text-primary); letter-spacing: .2px;
}
.start-tab-desc { font-size: 11.5px; line-height: 1.55; color: var(--color-text-secondary); padding-right: 14px; }
.start-tab-arrow { position: absolute; right: 15px; bottom: 13px; font-size: 15px; color: var(--color-text-tertiary); line-height: 1; }
.start-tab.active {
  border-color: var(--color-seal); background: linear-gradient(155deg, var(--color-bg-primary), var(--color-bg-secondary));
  box-shadow: 0 12px 26px rgba(54, 44, 26, .09);
  transform: none;
}
.start-tab.active .start-tab-icon { background: var(--color-seal); color: var(--color-seal-ink); }

/* 数据凭条 */
.start-evidence {
  display: flex; align-items: center; justify-content: space-between; gap: 18px; flex-wrap: wrap;
  min-height: 82px; padding: 14px 22px; border-radius: 16px;
  border: 1px solid var(--color-border-primary); background: var(--color-bg-secondary);
}
.start-evidence-left { display: flex; align-items: center; gap: 12px; min-width: 240px; flex: 1; }
.start-evidence-seal {
  width: 33px; height: 33px; flex: 0 0 auto; border-radius: 50%;
  border: 1.5px solid var(--accent-rights); color: var(--accent-rights);
  display: grid; place-items: center; font-size: 11px; font-weight: 800; letter-spacing: 0;
}
.start-evidence-left b { display: block; margin-bottom: 2px; font-family: var(--font-family-display); font-size: 14px; color: var(--color-text-primary); }
.start-evidence-left span { display: block; font-size: 11px; line-height: 1.55; color: var(--color-text-secondary); }
.start-evidence-nums { display: flex; gap: 30px; flex: 0 0 auto; }
.start-evidence-nums div { text-align: right; }
.start-evidence-nums b { display: block; font-family: var(--font-family-display); font-size: 21px; font-weight: 700; line-height: 1.2; color: var(--color-text-primary); font-variant-numeric: tabular-nums; }
.start-evidence-nums b em { font-style: normal; font-family: var(--font-family-sans); font-size: 11px; font-weight: 500; color: var(--color-text-tertiary); margin-left: 1px; }
.start-evidence-nums span { display: block; margin-top: 2px; font-size: 10px; color: var(--color-text-tertiary); letter-spacing: .4px; }

/* 我的清单（有内容时才出现）接上纸墨语言，但不改任何类名与操作 */
.start-mine {
  border: 1px solid var(--color-border-primary); border-left: 3px solid var(--color-success-500);
  border-radius: 16px; background: var(--color-bg-primary); padding: 16px 18px; gap: 9px;
}
.start-mine-title { font-family: var(--font-family-display); font-size: 18px; }

@media (max-width: 1000px) {
  .start-hero { grid-template-columns: 1fr; gap: 16px; }
  .start-paper-stage { width: 100%; max-width: 370px; margin: 0 auto; height: 360px; }
  .start-paper { left: 50%; transform: translateX(-50%) rotate(-2deg); }
  .start-paper-back { right: calc(50% - 156px); }
  .start-float-note { left: calc(50% - 176px); }
}
@media (max-width: 767px) {
  .start { gap: 16px; }
  .start-hero { padding: 20px 18px 18px; border-radius: 18px; }
  .start-title { font-size: 40px; line-height: 1.2; letter-spacing: -.5px; }
  .start-lead { font-size: 13.5px; line-height: 1.75; }
  .start-trust { gap: 18px; }
  .start-trust-item b { font-size: 18px; }
  .start-trust-item span { font-size: 10px; }
  .start-entries-head { flex-direction: column; gap: 3px; }
  .start-entries-head h2 { font-size: 22px; }
  .start-tabs { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px; }
  .start-tab { min-height: 154px; padding: 13px 12px 11px; border-radius: 15px; }
  .start-tab-desc { display: block; }
  .start-tab-index { font-size: 11px; }
  .start-tab-icon { width: 31px; height: 31px; margin-top: 8px; border-radius: 9px; }
  .start-tab-icon :deep(svg) { width: 17px; height: 17px; }
  .start-tab-body { margin-top: 8px; }
  .start-tab-label { font-size: 16px; }
  .start-tab-desc { font-size: 10.5px; padding-right: 8px; }
  .start-tab-arrow { right: 11px; bottom: 10px; font-size: 13px; }
  .start-evidence { flex-direction: column; align-items: flex-start; padding: 13px 14px; gap: 11px; }
  .start-evidence-nums { width: 100%; justify-content: space-between; gap: 8px; }
  .start-evidence-nums div { text-align: left; }
  .start-evidence-nums b { font-size: 18px; }
  .start-paper-stage { height: 352px; max-width: 100%; }
  .start-paper { width: 300px; height: 334px; padding: 17px 16px 12px; }
  .start-paper-back { width: 262px; height: 316px; right: calc(50% - 148px); top: 14px; }
  .start-float-note { left: 50%; transform: translateX(-155px) rotate(-1.2deg); bottom: 2px; }
  .start-paper-title { font-size: 15px; }
  .start-paper-list li { padding: 7px 0; }
  .start-paper-text b { font-size: 12px; }
  .start-paper-text span { font-size: 10px; }
  .start-mini-stamp { width: 40px; height: 40px; font-size: 9px; }
}
@media (max-width: 480px) {
  .start-hero { padding: 18px 16px 15px; }
  .start-title { font-size: 38px; }
  .start-cta, .start-cta-secondary { width: 100%; justify-content: center; min-height: 48px; }
  .start-cta-row { gap: 9px; margin-top: 16px; }
  .start-trust { gap: 14px; justify-content: space-between; }
  .start-trust-item b { font-size: 17px; }
  .start-trust-item span { font-size: 9.5px; }
  .start-disclaimer { font-size: 10px; }
  .start-paper { width: 280px; height: 326px; }
  .start-paper-check { width: 16px; height: 16px; font-size: 9px; }
  .start-paper-text b { font-size: 11.5px; }
  .start-paper-text span { font-size: 9.5px; }
  .start-paper-list em { font-size: 9px; }
  .start-paper-sub { font-size: 9.5px; }
  .start-paper-city { font-size: 9px; }
  .start-float-note { transform: translateX(-146px) rotate(-1.2deg); font-size: 9.5px; }
}

/* v0.1.23 先选你现在是谁：首屏一行快捷身份 + 四入口前五张角色卡 */
.start-role-quick {
  display: flex; align-items: center; flex-wrap: wrap; gap: 6px; margin-top: 10px;
}
.start-role-quick > span { font-size: 11.5px; font-weight: 700; color: var(--color-text-tertiary); margin-right: 2px; }
.start-role-quick button {
  min-height: 30px; padding: 0 10px; border-radius: 99px; cursor: pointer;
  border: 1px solid var(--color-border-secondary); background: var(--color-bg-primary);
  color: var(--color-text-primary); font-family: inherit; font-size: 11.5px; font-weight: 600;
  transition: border-color .15s ease, background .15s ease, color .15s ease;
}
.start-role-quick button:hover { border-color: var(--color-seal); background: var(--color-bg-secondary); color: var(--color-seal-text); }

.start-role-quick .start-role-continue {
  border-color: var(--color-seal); background: var(--color-seal-soft); color: var(--color-seal-text);
  margin-left: 4px;
}
.start-role-quick .start-role-continue:hover { background: var(--color-seal); color: var(--color-seal-ink); }

.start-roles {
  display: flex; flex-direction: column; gap: 12px;
  padding: 16px 18px 18px; border: 1px solid var(--color-border-primary); border-radius: 18px;
  background: linear-gradient(150deg, var(--color-bg-primary), var(--color-bg-secondary));
  box-shadow: var(--shadow-card);
}
.start-roles-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 16px; }
.start-roles-kicker { display: inline-flex; align-items: center; gap: 7px; font-size: 10.5px; font-weight: 700; letter-spacing: 1.2px; color: var(--color-seal-text); }
.start-roles-kicker::before { content: ''; width: 18px; height: 2px; background: var(--color-seal); }
.start-roles-head h3 { margin: 3px 0 0; font-family: var(--font-family-display); font-size: 22px; line-height: 1.3; font-weight: 700; color: var(--color-text-primary); }
.start-roles-head h3 em { font-style: normal; color: var(--color-seal); }
.start-roles-note { flex: none; font-size: 11.5px; color: var(--color-text-tertiary); padding-bottom: 3px; }
.start-roles-grid { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 9px; }
.start-role-card {
  display: flex; flex-direction: column; align-items: flex-start; gap: 4px; min-height: 132px;
  padding: 12px 12px 10px; text-align: left; cursor: pointer; color: var(--color-text-primary);
  border: 1px solid var(--color-border-primary); border-radius: 14px; background: var(--color-bg-primary);
  font-family: inherit; transition: transform .15s ease, border-color .15s ease, box-shadow .15s ease;
}
.start-role-card:hover { transform: translateY(-2px); border-color: var(--color-seal); box-shadow: 0 8px 18px rgba(54, 44, 26, .08); }
.src-top { display: flex; align-items: center; justify-content: space-between; gap: 6px; width: 100%; }
.src-top em { font-style: normal; font-family: var(--font-family-display); font-size: 13px; font-weight: 700; color: var(--color-seal-text); }
.src-top i { font-style: normal; font-size: 9.5px; font-weight: 700; padding: 2px 6px; border-radius: 99px; background: var(--color-bg-tertiary); color: var(--color-text-secondary); white-space: nowrap; }
.start-role-card > b { font-family: var(--font-family-display); font-size: 16px; line-height: 1.38; font-weight: 700; }
.src-hint { font-size: 11px; line-height: 1.55; color: var(--color-text-tertiary); }
.src-go { margin-top: auto; padding-top: 5px; font-size: 11px; font-weight: 700; color: var(--color-text-brand); }
.role-intern .src-top i { background: var(--color-alert-bg-info); color: var(--color-alert-text-info); }
.role-new-grad .src-top i { background: var(--color-seal-soft); color: var(--color-seal-text); }
.role-employed .src-top i { background: var(--color-primary-100); color: var(--color-text-brand); }
.role-flex .src-top i { background: var(--color-warning-50); color: var(--color-warning-700); }
.role-jobseeker .src-top i { background: var(--color-bg-tertiary); color: var(--color-text-secondary); }

@media (max-width: 1080px) {
  .start-roles-grid { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}
@media (max-width: 767px) {
  .start-roles { padding: 14px 13px; gap: 10px; }
  .start-roles-head { flex-direction: column; align-items: flex-start; gap: 4px; }
  .start-roles-head h3 { font-size: 20px; }
  .start-roles-note { padding-bottom: 0; }
  .start-roles-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; }
  .start-role-card { min-height: 122px; padding: 11px; }
  .start-role-card:last-child:nth-child(odd) { grid-column: 1 / -1; }
  .src-top { flex-direction: column; align-items: flex-start; gap: 3px; }
  .start-role-quick > span { width: 100%; }
}
</style>
