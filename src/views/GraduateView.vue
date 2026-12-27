<template>
  <div class="grad">
    <PaperInkBackdrop />
    <PageHeading />
    <RoleSwitcher active="new-grad" />

    <section class="ux-page-head grad-hero">
      <div class="ux-head-copy">
        <div class="ux-crumb">毕业第一课 <span>/</span> 第一次上班</div>
        <h2 class="ux-title">第一次走进社会，<em>先把这几件事弄明白</em>。</h2>
        <p class="ux-lede">
          写给刚毕业、第一次上班的你：先用大白话讲清五险一金、劳动合同、医保、公积金、工资条、个税和档案，再给你一张能打勾的清单，和 {{ CITY_OPTIONS.length }} 个城市的本地官方入口。
        </p>
        <div class="grad-hero-actions">
          <button type="button" class="grad-btn grad-btn-main" @click="scrollToId('grad-steps')">看 6 步办事清单 <span aria-hidden="true">→</span></button>
          <button type="button" class="grad-btn" @click="scrollToId('grad-city')">查我城市的官方入口</button>
        </div>
        <p class="grad-hero-note">不注册、不填身份证/工资；不代办、不代缴；金额、比例以当地最新文件为准。</p>
      </div>

      <aside class="grad-map" aria-label="毕业第一课 6 步路线">
        <div class="grad-map-art"><TopicIllustration kind="insurance" size="md" /></div>
        <div class="grad-map-head">
          <span>6 步路线</span>
          <b>{{ doneCount }} / {{ GRADUATE_ITEM_IDS.length }} 已办</b>
        </div>
        <ol class="grad-map-list">
          <li v-for="stage in GRADUATE_STAGES" :key="stage.id" :class="{ done: stageDoneCount(stage) === stage.itemIds.length }">
            <button type="button" @click="openStage(stage.id)">
              <span class="gm-num">{{ stage.index }}</span>
              <span class="gm-copy">
                <b>{{ stage.short }}</b>
                <small>{{ stage.title }}</small>
              </span>
              <em>{{ stageDoneCount(stage) }}/{{ stage.itemIds.length }}</em>
            </button>
          </li>
        </ol>
        <p class="grad-map-foot">本机打勾 · 只存本机 · 不上传</p>
        <button v-if="nextStep" type="button" class="grad-next" data-testid="grad-next" @click="openNextStep">
          <span>下一步</span><b>{{ nextStepTitle }}</b><em>→</em>
        </button>
        <p v-else class="grad-next-done">清单已全部办完，凭证记得留好。</p>
      </aside>
    </section>

    <nav class="grad-jump" aria-label="本页导航">
      <button type="button" @click="scrollToId('grad-lessons')"><b>01</b> 先懂 8 件事</button>
      <button type="button" @click="scrollToId('grad-steps')"><b>02</b> 照着办的 6 步</button>
      <button type="button" @click="scrollToId('grad-faq')"><b>03</b> 常见追问</button>
      <button type="button" @click="scrollToId('grad-city')"><b>04</b> 我的城市路口</button>
      <button type="button" @click="scrollToId('grad-tools')"><b>05</b> 顺手工具</button>
    </nav>

    <FirstLessonWorkbench
      role-key="graduate"
      :lessons-count="GRADUATE_LESSONS.length"
      :items="workbenchItems"
      :active-key="activeWorkbenchKey"
      :done="doneCount"
      :total="GRADUATE_ITEM_IDS.length"
      @select="selectWorkbench"
      @stamp="stampWorkbench"
      @unstamp="unstampWorkbench"
      @open-lesson="openWorkbenchLesson"
      @open-item="openWorkbenchItem"
    />

    <section id="grad-lessons" class="grad-section" aria-labelledby="grad-lessons-title">
      <header class="grad-sec-head">
        <div>
          <span class="grad-sec-kicker">该懂的</span>
          <h3 id="grad-lessons-title">先懂这 8 件事，<em>听不懂术语也没关系</em>。</h3>
          <p>每张卡先给一句人话；点开“多知道一点”再看补充，不用一次背完。</p>
        </div>
        <span class="grad-sec-pill">8 个常识 · 手机也能读</span>
      </header>
      <div class="grad-lessons" role="tablist" aria-label="先懂这 8 件事">
        <button
          v-for="lesson in GRADUATE_LESSONS"
          :key="lesson.id"
          type="button"
          class="grad-lesson"
          :class="{ active: activeLessonId === lesson.id }"
          role="tab"
          :aria-selected="activeLessonId === lesson.id"
          aria-controls="gl-detail-panel"
          @click="activeLessonId = lesson.id"
        >
          <span class="gl-top"><span class="gl-num">{{ lesson.index }}</span><span class="gl-top-right"><span v-if="isUnderstood(lesson.id)" class="gl-understood">已懂</span><span class="gl-tag">{{ lesson.tag }}</span></span></span>
          <span class="gl-title">{{ lesson.title }}</span>
          <span class="gl-hook">{{ lesson.plain }}</span>
          <span class="gl-open-hint">{{ activeLessonId === lesson.id ? '正在看 ↓' : '点开看 ↓' }}</span>
        </button>
      </div>
      <article v-if="activeLesson" id="gl-detail-panel" class="gl-detail" role="tabpanel" :aria-label="activeLesson.title">
        <div class="gl-detail-main">
          <div class="gl-detail-head"><span class="gl-num">{{ activeLesson.index }}</span><span class="gl-tag">{{ activeLesson.tag }}</span></div>
          <h4>{{ activeLesson.title }}</h4>
          <p class="gl-plain">{{ activeLesson.plain }}</p>
          <p class="gl-remember"><b>记住</b>{{ activeLesson.remember }}</p>
          <details class="gl-more">
            <summary>多知道一点</summary>
            <ul>
              <li v-for="(line, i) in activeLesson.details" :key="i">{{ line }}</li>
            </ul>
          </details>
        </div>
        <div class="gl-detail-side">
          <TopicIllustration :text="`${activeLesson.tag} ${activeLesson.title}`" size="md" />
          <div class="gl-links">
            <button type="button" class="gl-link gl-stamp" :class="{ 'is-understood': isUnderstood(activeLesson.id) }" data-testid="lesson-stamp" :aria-pressed="isUnderstood(activeLesson.id)" @click="toggleUnderstood(activeLesson.id)">{{ isUnderstood(activeLesson.id) ? '已懂 ✓（点此撤销）' : '我看懂了 · 盖个章' }}</button>
            <button v-if="activeLesson.itemId" type="button" class="gl-link" @click="goLessonItem(activeLesson.itemId)">看对应教程 ↓</button>
            <button v-if="activeLesson.service" type="button" class="gl-link" @click="scrollToId('grad-city')">本地官方入口 ↓</button>
          </div>
          <p class="gl-side-note">一次只看一张。点上面任意一张卡，就换成那一张的完整人话；不用一次背完。</p>
        </div>
      </article>
    </section>

    <section id="grad-steps" class="grad-section" aria-labelledby="grad-steps-title">
      <header class="grad-sec-head">
        <div>
          <span class="grad-sec-kicker">要办的</span>
          <h3 id="grad-steps-title">照着这 6 步走，<em>{{ GRADUATE_ITEM_IDS.length }} 件事都有教程</em>。</h3>
          <p>每条都写了步骤、材料、时限和官方入口；先办当前最相关的一步，不用一次全办完。点“加入清单”会存进「我的清单」，下次打开还在。</p>
        </div>
        <div class="grad-progress-card" role="group" aria-label="我的新人清单进度">
          <div class="gpc-head">
            <span>我的新人清单</span>
            <strong>{{ doneCount }} / {{ GRADUATE_ITEM_IDS.length }} 已办</strong>
          </div>
          <div class="gpc-bar" role="progressbar" aria-label="新人清单完成进度" aria-valuemin="0" aria-valuemax="100" :aria-valuenow="progressPct">
            <i :style="{ width: `${progressPct}%` }"></i>
          </div>
          <p class="gpc-sub">已加入 {{ trackedCount }} 条 · 只在本机 · 不上传</p>
          <div class="gpc-actions">
            <button type="button" class="grad-btn grad-btn-main grad-btn-sm" @click="saveAll">全部加入我的清单</button>
            <button type="button" class="grad-btn grad-btn-sm" @click="exportChecklist">导出清单</button>
            <button type="button" class="grad-btn grad-btn-sm" @click="printChecklist">打印</button>
            <button type="button" class="grad-btn grad-btn-sm" :disabled="sharingChecklist" @click="shareChecklist">{{ sharingChecklist ? '分享中…' : '分享清单' }}</button>
          </div>
          <p v-if="actionNote" class="gpc-note" role="status">{{ actionNote }}</p>
        </div>
      </header>

      <div class="grad-step-chips" role="group" aria-label="6 步路线快速跳转">
        <button
          v-for="stage in GRADUATE_STAGES"
          :key="`chip-${stage.id}`"
          type="button"
          class="gstep-chip"
          :class="{ active: activeStageId === stage.id, done: stageDoneCount(stage) === stage.itemIds.length }"
          :aria-pressed="activeStageId === stage.id"
          @click="openStage(stage.id)"
        >
          <b>{{ stage.index }}</b>
          <span>{{ stage.short }}</span>
          <em>{{ stageDoneCount(stage) }}/{{ stage.itemIds.length }}</em>
        </button>
      </div>

      <div class="grad-stages">
        <section
          v-for="stage in GRADUATE_STAGES"
          v-show="activeStageId === stage.id"
          :id="`stage-${stage.id}`"
          :key="stage.id"
          class="grad-stage"
          :aria-labelledby="`stage-title-${stage.id}`"
        >
          <aside class="grad-stage-rail">
            <div class="gs-top">
              <span class="gs-index">{{ stage.index }}</span>
              <TopicIllustration :text="`${stage.short} ${stage.title}`" size="sm" />
            </div>
            <span class="gs-kicker">{{ stage.kicker }}</span>
            <h3 :id="`stage-title-${stage.id}`">{{ stage.title }}</h3>
            <p class="gs-lede">{{ stage.lede }}</p>
            <p class="gs-tip"><b>先记住</b>{{ stage.tip }}</p>
            <div class="gs-foot">
              <span class="gs-count">已办 {{ stageDoneCount(stage) }} / {{ stage.itemIds.length }}</span>
              <button v-if="stage.tool" type="button" class="gs-tool" @click="router.push(stage.tool.to)">{{ stage.tool.label }} →</button>
            </div>
          </aside>
          <div class="grad-stage-cards">
            <RightsItemCard v-for="item in graduateItemsOfStage(stage)" :key="item.id" :item="item" dense />
          </div>
          <div class="gs-nav">
            <button v-if="prevStage" type="button" @click="openStage(prevStage.id)">← 上一阶段：{{ prevStage.short }}</button>
            <span v-else></span>
            <span class="gs-nav-step">第 {{ stage.index }} / {{ GRADUATE_STAGES.length }} 步</span>
            <button v-if="nextStage" type="button" class="gs-next" @click="openStage(nextStage.id)">下一阶段：{{ nextStage.short }} →</button>
          </div>
        </section>
      </div>
    </section>

    <section id="grad-faq" class="grad-section" aria-labelledby="grad-faq-title">
      <header class="grad-sec-head">
        <div>
          <span class="grad-sec-kicker">更详细</span>
          <h3 id="grad-faq-title">还有这些问题，<em>再讲细一点</em>。</h3>
          <p>点开看条件和例外；每条都只讲办理顺序和常见坑，具体以你当地最新文件为准。</p>
        </div>
        <span class="grad-sec-pill">{{ GRADUATE_FAQS.length }} 个常见追问</span>
      </header>
      <div class="grad-faqs">
        <details v-for="(faq, i) in GRADUATE_FAQS" :key="i" class="grad-faq">
          <summary>{{ faq.q }}</summary>
          <p>{{ faq.a }}</p>
        </details>
      </div>
    </section>

    <section id="grad-city" class="grad-section" aria-labelledby="grad-city-title">
      <header class="grad-sec-head">
        <div>
          <span class="grad-sec-kicker">路口</span>
          <h3 id="grad-city-title">你的城市，<em>办事去哪</em>。</h3>
          <p>社保、医保、公积金、就业服务，各去各的官网；只放官网首页/栏目页，不放容易失效的办件深链。选城市只换入口，不改你的测算城市。</p>
        </div>
        <span class="grad-sec-pill">已核验 {{ CITY_CHANNELS.length }} 城本地官网</span>
      </header>

      <div class="grad-city-bar">
        <label for="grad-city-select">你在哪个城市工作 / 参保？</label>
        <select id="grad-city-select" v-model="city" class="grad-select" aria-label="选择工作或参保城市">
          <option v-for="o in CITY_OPTIONS" :key="o.value" :value="o.value">{{ o.label }}</option>
        </select>
        <span>当前：<b>{{ cityLabel }}</b> · 选城市后下方四类入口自动换</span>
      </div>

      <CityServiceLinks :city="city" />

      <details class="grad-nation-more">
        <summary>全国通用入口与求助热线 <span>6 个入口 · 6 条热线</span></summary>
        <div class="grad-nation">
          <div class="grad-nation-grid">
            <a
              v-for="link in GRADUATE_NATIONAL_LINKS"
              :key="link.url"
              class="grad-nation-link"
              :href="link.url"
              target="_blank"
              rel="noopener noreferrer"
            >
              <b>{{ link.name }}</b>
              <span>{{ link.for }}</span>
              <em>打开官网 ↗</em>
            </a>
          </div>
          <p class="grad-hotlines"><b>记不住网址就打电话：</b>{{ GRADUATE_HOTLINES.join(' · ') }}</p>
        </div>
      </details>
    </section>

    <section id="grad-tools" class="grad-section" aria-labelledby="grad-tools-title">
      <header class="grad-sec-head">
        <div>
          <span class="grad-sec-kicker">辅助</span>
          <h3 id="grad-tools-title">拿不准的时候，<em>用这些顺手工具</em>。</h3>
          <p>不用换网站：算到手、查政策、遇到麻烦、看全部教程都在这。</p>
        </div>
      </header>
      <div class="grad-tools">
        <button
          v-for="tool in GRADUATE_TOOLS"
          :key="tool.to"
          type="button"
          class="grad-tool-card"
          @click="router.push(tool.to)"
        >
          <b>{{ tool.title }}</b>
          <span>{{ tool.desc }}</span>
          <em>{{ tool.cta }} →</em>
        </button>
        <button type="button" class="grad-tool-card grad-tool-ai" @click="openAi">
          <b>问 AI：把情况说给它听</b>
          <span>不知道从哪问起？先问它材料、流程、去哪办；答复要回到官方链接核对。</span>
          <em>打开 AI 助手 →</em>
        </button>
      </div>
    </section>

    <p class="grad-foot">
      本页只做办事教程与官方入口导航：不代办、不代缴、不收任何费用；不保存身份证、工资；所有内容核验至 2026-12-27，金额、比例、时限以当地最新文件为准。遇到收费“代办、内推、包过”请直接拒绝并打 12345/12333。
    </p>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { createPageHeading } from '../components/PageHeading'
import CityServiceLinks from '../components/CityServiceLinks.vue'
import RightsItemCard from '../components/RightsItemCard.vue'
import RoleSwitcher from '../components/RoleSwitcher.vue'
import TopicIllustration from '../components/TopicIllustration.vue'
import PaperInkBackdrop from '../components/first-lesson/PaperInkBackdrop.vue'
import FirstLessonWorkbench from '../components/first-lesson/FirstLessonWorkbench.vue'
import { CITY_OPTIONS } from '../data/cities'
import { CITY_CHANNELS } from '../data/cityChannels'
import { RIGHTS_CATALOG } from '../data/rights/catalog'
import { buildWorkbenchItems, nextUndoneStep, type WorkbenchPropKey } from '../data/firstLesson/workbench'
import { loadUnderstood, saveUnderstood } from '../utils/lessonUnderstood'
import {
  GRADUATE_FAQS,
  GRADUATE_HOTLINES,
  GRADUATE_ITEM_IDS,
  GRADUATE_ITEMS,
  GRADUATE_LESSONS,
  GRADUATE_NATIONAL_LINKS,
  GRADUATE_STAGES,
  GRADUATE_TOOLS,
  graduateItemsOfStage,
  graduateStageOfItem,
  type GraduateStage,
} from '../data/rights/graduate'
import { useMainStore } from '../stores/main'
import { useRightsChecklistStore } from '../stores/rightsChecklist'
import { downloadTextFile } from '../utils/download'
import { buildChecklistHtml, buildChecklistShareText, buildChecklistText } from '../utils/checklistExport'
import { shareErrorMessage, shareRightsText } from '../utils/rightsShare'
import { saveLastRole } from '../utils/roleMemory'
import { localDateString } from '../utils/localDate'

const PageHeading = createPageHeading('graduate')
const router = useRouter()
const store = useMainStore()
const checklist = useRightsChecklistStore()

const isValidCity = (v: string | null | undefined) => CITY_OPTIONS.some((o) => o.value === v)
const city = ref<string>(isValidCity(store.work.city) ? (store.work.city as string) : 'guangzhou')
const cityLabel = computed(() => CITY_OPTIONS.find((o) => o.value === city.value)?.label ?? '本地')

const actionNote = ref('')
const sharingChecklist = ref(false)
const activeLessonId = ref(GRADUATE_LESSONS[0]?.id ?? '')
const activeLesson = computed(() => GRADUATE_LESSONS.find((l) => l.id === activeLessonId.value) ?? GRADUATE_LESSONS[0])
const activeStageId = ref(GRADUATE_STAGES[0].id)
const activeStageIndex = computed(() => GRADUATE_STAGES.findIndex((s) => s.id === activeStageId.value))
const prevStage = computed(() => (activeStageIndex.value > 0 ? GRADUATE_STAGES[activeStageIndex.value - 1] : null))
const nextStage = computed(() => (activeStageIndex.value >= 0 && activeStageIndex.value < GRADUATE_STAGES.length - 1 ? GRADUATE_STAGES[activeStageIndex.value + 1] : null))
const doneCount = computed(() => GRADUATE_ITEM_IDS.filter((id) => checklist.isDone(id)).length)
const trackedCount = computed(() => GRADUATE_ITEM_IDS.filter((id) => checklist.isSaved(id) || checklist.isDone(id)).length)
const progressPct = computed(() => (GRADUATE_ITEM_IDS.length ? Math.round((doneCount.value / GRADUATE_ITEM_IDS.length) * 100) : 0))

const workbenchRole = 'graduate'
const understoodIds = ref<string[]>(loadUnderstood(workbenchRole))
const workbenchItems = computed(() => buildWorkbenchItems(workbenchRole, GRADUATE_LESSONS, understoodIds.value))
const activeWorkbenchKey = computed<WorkbenchPropKey | null>(() => {
  const found = workbenchItems.value.find((i) => i.lessonId === activeLessonId.value)
  return found ? found.key : null
})
const nextStep = computed(() => nextUndoneStep(GRADUATE_STAGES, (id) => checklist.isDone(id)))
const nextStepTitle = computed(() => {
  if (!nextStep.value) return ''
  const item = RIGHTS_CATALOG.find((i) => i.id === nextStep.value?.itemId)
  return `${nextStep.value.stage.short} · ${item?.title ?? '去办这一件'}`
})

function isUnderstood(lessonId: string): boolean {
  return understoodIds.value.includes(lessonId)
}

function markUnderstood(lessonId: string) {
  if (understoodIds.value.includes(lessonId)) return
  understoodIds.value = [...understoodIds.value, lessonId]
  saveUnderstood(workbenchRole, understoodIds.value)
}

function unmarkUnderstood(lessonId: string) {
  understoodIds.value = understoodIds.value.filter((id) => id !== lessonId)
  saveUnderstood(workbenchRole, understoodIds.value)
}

function toggleUnderstood(lessonId: string) {
  if (isUnderstood(lessonId)) unmarkUnderstood(lessonId)
  else markUnderstood(lessonId)
}

function selectWorkbench(key: WorkbenchPropKey) {
  const item = workbenchItems.value.find((i) => i.key === key)
  if (item) activeLessonId.value = item.lessonId
}

function stampWorkbench(key: WorkbenchPropKey) {
  const item = workbenchItems.value.find((i) => i.key === key)
  if (item) markUnderstood(item.lessonId)
}

function unstampWorkbench(key: WorkbenchPropKey) {
  const item = workbenchItems.value.find((i) => i.key === key)
  if (item) unmarkUnderstood(item.lessonId)
}

function openWorkbenchLesson(lessonId: string) {
  activeLessonId.value = lessonId
  void nextTick(() => {
    document.getElementById('gl-detail-panel')?.scrollIntoView({ behavior: 'smooth', block: 'center' })
  })
}

function openWorkbenchItem(lessonId: string) {
  const item = workbenchItems.value.find((i) => i.lessonId === lessonId)
  if (item?.itemId) goLessonItem(item.itemId)
}

function openNextStep() {
  if (nextStep.value) openStage(nextStep.value.stage.id)
}

function stageDoneCount(stage: GraduateStage): number {
  return stage.itemIds.filter((id) => checklist.isDone(id)).length
}

function scrollToId(id: string) {
  if (typeof document === 'undefined') return
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function openStage(id: string) {
  activeStageId.value = id
  void nextTick(() => scrollToId(`stage-${id}`))
}

function goLessonItem(itemId: string) {
  const stage = graduateStageOfItem(itemId)
  if (stage) openStage(stage.id)
  else void router.push('/guides')
}

function saveAll() {
  const added = checklist.saveMany(GRADUATE_ITEM_IDS)
  actionNote.value = added
    ? `已加入我的清单：${added} 条；下次打开还在。先办第 1 件，其余按顺序来。`
    : '这 13 条都已经在我的清单里了。'
}

function exportChecklist() {
  const date = localDateString()
  const ok = downloadTextFile({
    filename: `没钱-毕业第一课新人清单-${date}.txt`,
    content: buildChecklistText(GRADUATE_ITEMS, checklist.isDone, date, '毕业第一课 · 新人清单'),
  })
  actionNote.value = ok ? '已导出 txt，可打印或发给同学；不含身份证、工资。' : '当前浏览器不支持下载，可改用「打印」。'
}

function printChecklist() {
  const win = window.open('', '_blank')
  if (!win) {
    actionNote.value = '浏览器拦截了打印窗口，请允许弹窗，或先「导出清单」。'
    return
  }
  win.document.write(buildChecklistHtml(GRADUATE_ITEMS, checklist.isDone))
  win.document.close()
  win.opener = null
  win.focus()
  window.setTimeout(() => win.print(), 200)
  actionNote.value = '已打开打印页；在打印窗口选「另存为 PDF」。'
}

async function shareChecklist() {
  if (sharingChecklist.value) return
  sharingChecklist.value = true
  try {
    const mode = await shareRightsText(
      '毕业第一课 · 新人清单',
      buildChecklistShareText(GRADUATE_ITEMS, {
        done: checklist.isDone,
        date: localDateString(),
        title: '毕业第一课 · 新人清单',
      }),
    )
    actionNote.value = mode === 'shared' ? '已打开系统分享，可直接发给同学。' : '已复制整张清单，可直接发给同学。'
  } catch (error) {
    const message = shareErrorMessage(error)
    if (message) actionNote.value = message
  } finally {
    sharingChecklist.value = false
  }
}

onMounted(() => {
  saveLastRole('new-grad')
})

function openAi() {
  const prompt = `我是刚毕业的大学生，在${cityLabel.value}，第一次工作什么都不懂。请按顺序告诉我：离校前、签劳动合同、入职交社保医保公积金、第一份工资和个税，分别要注意什么、带什么材料、去哪里办。只写有官方依据的内容；金额、比例、文号、电话或链接不确定就直说“以当地最新公布为准”，不要编。`
  window.dispatchEvent(new CustomEvent('app:open-ai', { detail: { prompt } }))
}
</script>

<style src="../styles/role-guide.css"></style>
