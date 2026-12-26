<template>
  <div class="grad">
    <PageHeading />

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
        <div class="grad-map-head">
          <span>6 步路线</span>
          <b>{{ doneCount }} / {{ GRADUATE_ITEM_IDS.length }} 已办</b>
        </div>
        <ol class="grad-map-list">
          <li v-for="stage in GRADUATE_STAGES" :key="stage.id" :class="{ done: stageDoneCount(stage) === stage.itemIds.length }">
            <button type="button" @click="scrollToId(`stage-${stage.id}`)">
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
      </aside>
    </section>

    <nav class="grad-jump" aria-label="本页导航">
      <button type="button" @click="scrollToId('grad-lessons')"><b>01</b> 先懂 8 件事</button>
      <button type="button" @click="scrollToId('grad-steps')"><b>02</b> 照着办的 6 步</button>
      <button type="button" @click="scrollToId('grad-city')"><b>03</b> 我的城市路口</button>
      <button type="button" @click="scrollToId('grad-tools')"><b>04</b> 顺手工具</button>
    </nav>

    <section id="grad-lessons" class="grad-section" aria-labelledby="grad-lessons-title">
      <header class="grad-sec-head">
        <div>
          <span class="grad-sec-kicker">该懂的</span>
          <h3 id="grad-lessons-title">先懂这 8 件事，<em>听不懂术语也没关系</em>。</h3>
          <p>每张卡先给一句人话；点开“多知道一点”再看补充，不用一次背完。</p>
        </div>
        <span class="grad-sec-pill">8 个常识 · 手机也能读</span>
      </header>
      <div class="grad-lessons">
        <article v-for="lesson in GRADUATE_LESSONS" :key="lesson.id" class="grad-lesson">
          <header class="gl-top">
            <span class="gl-num">{{ lesson.index }}</span>
            <span class="gl-tag">{{ lesson.tag }}</span>
          </header>
          <h4>{{ lesson.title }}</h4>
          <p class="gl-plain">{{ lesson.plain }}</p>
          <p class="gl-remember"><b>记住</b>{{ lesson.remember }}</p>
          <details class="gl-more">
            <summary>多知道一点</summary>
            <ul>
              <li v-for="(line, i) in lesson.details" :key="i">{{ line }}</li>
            </ul>
          </details>
          <div class="gl-links">
            <button v-if="lesson.itemId" type="button" class="gl-link" @click="goLessonItem(lesson.itemId)">看对应教程 ↓</button>
            <button v-if="lesson.service" type="button" class="gl-link" @click="scrollToId('grad-city')">本地官方入口 ↓</button>
          </div>
        </article>
      </div>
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
          :class="{ done: stageDoneCount(stage) === stage.itemIds.length }"
          @click="scrollToId(`stage-${stage.id}`)"
        >
          <b>{{ stage.index }}</b>
          <span>{{ stage.short }}</span>
          <em>{{ stageDoneCount(stage) }}/{{ stage.itemIds.length }}</em>
        </button>
      </div>

      <div class="grad-stages">
        <section
          v-for="stage in GRADUATE_STAGES"
          :id="`stage-${stage.id}`"
          :key="stage.id"
          class="grad-stage"
          :aria-labelledby="`stage-title-${stage.id}`"
        >
          <aside class="grad-stage-rail">
            <span class="gs-index">{{ stage.index }}</span>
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
        </section>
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

      <div class="grad-nation">
        <h4>全国通用入口（不知道去哪查时，从这里进）</h4>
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
      本页只做办事教程与官方入口导航：不代办、不代缴、不收任何费用；不保存身份证、工资；所有内容核验至 2026-12-26，金额、比例、时限以当地最新文件为准。遇到收费“代办、内推、包过”请直接拒绝并打 12345/12333。
    </p>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { createPageHeading } from '../components/PageHeading'
import CityServiceLinks from '../components/CityServiceLinks.vue'
import RightsItemCard from '../components/RightsItemCard.vue'
import { CITY_OPTIONS } from '../data/cities'
import { CITY_CHANNELS } from '../data/cityChannels'
import {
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
import { buildChecklistHtml, buildChecklistText } from '../utils/checklistExport'
import { localDateString } from '../utils/localDate'

const PageHeading = createPageHeading('graduate')
const router = useRouter()
const store = useMainStore()
const checklist = useRightsChecklistStore()

const isValidCity = (v: string | null | undefined) => CITY_OPTIONS.some((o) => o.value === v)
const city = ref<string>(isValidCity(store.work.city) ? (store.work.city as string) : 'guangzhou')
const cityLabel = computed(() => CITY_OPTIONS.find((o) => o.value === city.value)?.label ?? '本地')

const actionNote = ref('')
const doneCount = computed(() => GRADUATE_ITEM_IDS.filter((id) => checklist.isDone(id)).length)
const trackedCount = computed(() => GRADUATE_ITEM_IDS.filter((id) => checklist.isSaved(id) || checklist.isDone(id)).length)
const progressPct = computed(() => (GRADUATE_ITEM_IDS.length ? Math.round((doneCount.value / GRADUATE_ITEM_IDS.length) * 100) : 0))

function stageDoneCount(stage: GraduateStage): number {
  return stage.itemIds.filter((id) => checklist.isDone(id)).length
}

function scrollToId(id: string) {
  if (typeof document === 'undefined') return
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function goLessonItem(itemId: string) {
  const stage = graduateStageOfItem(itemId)
  if (stage) scrollToId(`stage-${stage.id}`)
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

function openAi() {
  const prompt = `我是刚毕业的大学生，在${cityLabel.value}，第一次工作什么都不懂。请按顺序告诉我：离校前、签劳动合同、入职交社保医保公积金、第一份工资和个税，分别要注意什么、带什么材料、去哪里办。只写有官方依据的内容；金额、比例、文号、电话或链接不确定就直说“以当地最新公布为准”，不要编。`
  window.dispatchEvent(new CustomEvent('app:open-ai', { detail: { prompt } }))
}
</script>

<style scoped>
.grad { display: flex; flex-direction: column; gap: 18px; max-width: 1240px; margin: 0 auto; padding-bottom: 14px; }

/* 首屏：左文案 + 右“6 步路线”纸质地图 */
.grad-hero {
  display: grid; grid-template-columns: minmax(0, 1fr) 372px; align-items: center; gap: 30px;
  padding: 26px 30px 24px; margin: 0;
  background: var(--paper-dots) 0 0 / 16px 16px, var(--hero-bg);
  border: 1px solid var(--hero-border); border-radius: 20px;
  box-shadow: 0 14px 34px rgba(54, 44, 26, .07);
}
.grad-hero .ux-title { max-width: 680px; }
.grad-hero-actions { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 16px; }
.grad-btn {
  min-height: 42px; padding: 0 16px; border-radius: 12px; cursor: pointer;
  border: 1px solid var(--color-border-secondary); background: var(--color-bg-primary);
  color: var(--color-text-primary); font-family: inherit; font-size: 13px; font-weight: 600;
  transition: transform .15s ease, border-color .15s ease, background .15s ease;
}
.grad-btn:hover { border-color: var(--color-seal); transform: translateY(-1px); }
.grad-btn-main {
  border-color: var(--color-text-primary); background: var(--color-text-primary); color: var(--color-bg-primary);
  box-shadow: 0 8px 18px rgba(24, 38, 31, .16);
}
.grad-btn-main:hover { border-color: var(--color-text-primary); }
.grad-btn-sm { min-height: 36px; padding: 0 12px; font-size: 12px; border-radius: 10px; }
.grad-hero-note { margin: 12px 0 0; font-size: 11.5px; line-height: 1.65; color: var(--color-text-tertiary); }

.grad-map {
  padding: 14px 14px 12px; border-radius: 16px;
  border: 1px solid var(--hero-border); background: var(--color-bg-primary);
  box-shadow: 0 10px 24px rgba(54, 44, 26, .08);
}
.grad-map-head { display: flex; align-items: baseline; justify-content: space-between; gap: 8px; padding: 0 4px 8px; border-bottom: 1px solid var(--color-border-primary); }
.grad-map-head span { font-family: var(--font-family-display); font-size: 16px; font-weight: 700; color: var(--color-text-primary); }
.grad-map-head b { font-size: 11.5px; color: var(--color-seal-text); font-weight: 700; }
.grad-map-list { list-style: none; margin: 0; padding: 4px 0 2px; display: flex; flex-direction: column; }
.grad-map-list li { border-bottom: 1px dashed var(--color-border-primary); }
.grad-map-list li:last-child { border-bottom: 0; }
.grad-map-list button {
  width: 100%; display: flex; align-items: center; gap: 10px; padding: 8px 4px;
  border: 0; background: transparent; text-align: left; cursor: pointer; color: var(--color-text-primary); font: inherit;
}
.grad-map-list button:hover .gm-copy b { color: var(--color-seal-text); }
.gm-num { flex: none; width: 27px; height: 27px; display: inline-flex; align-items: center; justify-content: center; border-radius: 50%; border: 1px solid var(--color-border-primary); font-family: var(--font-family-display); font-size: 12px; font-weight: 700; color: var(--color-text-secondary); }
.grad-map-list li.done .gm-num { background: var(--accent-income); border-color: var(--accent-income); color: #fff; }
.gm-copy { display: flex; flex-direction: column; min-width: 0; flex: 1; gap: 1px; }
.gm-copy b { font-size: 13px; font-weight: 700; }
.gm-copy small { font-size: 11px; color: var(--color-text-tertiary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.grad-map-list em { flex: none; font-style: normal; font-size: 11px; color: var(--color-text-tertiary); font-variant-numeric: tabular-nums; }
.grad-map-list li.done em { color: var(--color-text-success); }
.grad-map-foot { margin: 0; padding: 8px 4px 0; border-top: 1px dashed var(--color-border-primary); font-size: 10.5px; color: var(--color-text-tertiary); text-align: center; }

.grad-jump { display: flex; flex-wrap: wrap; gap: 8px; }
.grad-jump button {
  display: inline-flex; align-items: center; gap: 7px; min-height: 36px; padding: 0 13px;
  border: 1px solid var(--color-border-primary); border-radius: 99px; background: var(--color-bg-primary);
  color: var(--color-text-secondary); font: inherit; font-size: 12px; font-weight: 600; cursor: pointer;
}
.grad-jump button:hover { border-color: var(--color-seal); color: var(--color-seal-text); }
.grad-jump b { font-family: var(--font-family-display); font-size: 12px; color: var(--color-seal-text); }

.grad-section { display: flex; flex-direction: column; gap: 14px; scroll-margin-top: 86px; }
.grad-sec-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 18px; padding-top: 4px; }
.grad-sec-head > div:first-child { min-width: 0; }
.grad-sec-kicker { display: inline-flex; align-items: center; gap: 7px; font-size: 11px; font-weight: 700; letter-spacing: 1.3px; color: var(--color-seal-text); }
.grad-sec-kicker::before { content: ''; width: 18px; height: 2px; background: var(--color-seal); }
.grad-sec-head h3 { margin: 4px 0 0; font-family: var(--font-family-display); font-size: clamp(23px, 2.1vw, 30px); font-weight: 700; line-height: 1.25; color: var(--color-text-primary); }
.grad-sec-head h3 em { font-style: normal; color: var(--color-seal); }
.grad-sec-head p { margin: 6px 0 0; font-size: 13px; line-height: 1.7; color: var(--color-text-secondary); max-width: 780px; }
.grad-sec-pill { flex: none; display: inline-flex; align-items: center; min-height: 32px; padding: 0 12px; border: 1px solid var(--color-border-primary); border-radius: 99px; background: var(--color-bg-primary); font-size: 11.5px; font-weight: 600; color: var(--color-text-secondary); white-space: nowrap; }

/* “该懂的” 8 张卡：4×2，卡片只露人话 + 记住，补充收进折叠 */
.grad-lessons { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px; align-items: start; }
.grad-lesson {
  display: flex; flex-direction: column; gap: 7px; padding: 14px 14px 12px; min-width: 0;
  border: 1px solid var(--color-border-primary); border-radius: 16px; background: var(--color-bg-primary);
  box-shadow: var(--shadow-card);
}
.gl-top { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.gl-num { font-family: var(--font-family-display); font-size: 15px; font-weight: 700; color: var(--color-seal-text); }
.gl-tag { font-size: 10.5px; font-weight: 700; color: var(--color-text-brand); background: var(--color-primary-100); border-radius: 99px; padding: 2px 8px; }
.grad-lesson h4 { margin: 0; font-family: var(--font-family-display); font-size: 17px; line-height: 1.4; font-weight: 700; color: var(--color-text-primary); }
.gl-plain { margin: 0; font-size: 12.5px; line-height: 1.72; color: var(--color-text-secondary); }
.gl-remember { margin: 0; padding: 6px 8px; border-left: 3px solid var(--color-seal); border-radius: 0 6px 6px 0; background: var(--color-bg-secondary); font-size: 11.5px; line-height: 1.62; color: var(--color-text-primary); }
.gl-remember b { margin-right: 5px; color: var(--color-seal-text); font-weight: 700; }
.gl-more { font-size: 11.5px; color: var(--color-text-secondary); border-top: 1px dashed var(--color-border-primary); padding-top: 6px; }
.gl-more summary { cursor: pointer; color: var(--color-text-brand); font-weight: 600; min-height: 28px; display: flex; align-items: center; }
.gl-more ul { margin: 4px 0 0; padding-left: 16px; display: flex; flex-direction: column; gap: 4px; line-height: 1.65; }
.gl-links { display: flex; flex-wrap: wrap; gap: 6px 10px; margin-top: auto; padding-top: 2px; }
.gl-link { padding: 0; border: 0; background: transparent; color: var(--color-text-brand); font: inherit; font-size: 11.5px; font-weight: 600; cursor: pointer; min-height: 28px; }
.gl-link:hover { text-decoration: underline; text-underline-offset: 2px; }

/* 6 步清单 */
.grad-progress-card {
  flex: 0 0 300px; display: flex; flex-direction: column; gap: 6px; padding: 11px 13px;
  border: 1px solid var(--color-border-primary); border-radius: 14px; background: var(--color-bg-primary);
  box-shadow: var(--shadow-card);
}
.gpc-head { display: flex; align-items: baseline; justify-content: space-between; gap: 8px; }
.gpc-head span { font-size: 11.5px; color: var(--color-text-tertiary); }
.gpc-head strong { font-family: var(--font-family-display); font-size: 16px; color: var(--color-text-primary); }
.gpc-bar { height: 6px; border-radius: 99px; background: var(--color-bg-tertiary); overflow: hidden; }
.gpc-bar i { display: block; height: 100%; border-radius: inherit; background: var(--accent-income); transition: width .2s; }
.gpc-sub { margin: 0; font-size: 10.5px; color: var(--color-text-tertiary); }
.gpc-actions { display: flex; flex-wrap: wrap; gap: 6px; }
.gpc-note { margin: 0; font-size: 11px; line-height: 1.55; color: var(--color-text-success); }

.grad-step-chips { display: grid; grid-template-columns: repeat(6, minmax(0, 1fr)); gap: 8px; }
.gstep-chip {
  display: flex; align-items: center; gap: 7px; min-height: 40px; padding: 0 10px;
  border: 1px solid var(--color-border-primary); border-radius: 12px; background: var(--color-bg-primary);
  color: var(--color-text-secondary); font: inherit; font-size: 12px; font-weight: 600; cursor: pointer; text-align: left;
  transition: border-color .15s ease, transform .15s ease;
}
.gstep-chip:hover { border-color: var(--color-seal); transform: translateY(-1px); }
.gstep-chip b { font-family: var(--font-family-display); font-size: 13px; color: var(--color-seal-text); }
.gstep-chip span { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; flex: 1; }
.gstep-chip em { font-style: normal; font-size: 10.5px; color: var(--color-text-tertiary); }
.gstep-chip.done { border-color: var(--color-success-500); background: var(--color-success-50); }
.gstep-chip.done em { color: var(--color-text-success); }

.grad-stages { display: flex; flex-direction: column; gap: 14px; }
.grad-stage {
  display: grid; grid-template-columns: 250px minmax(0, 1fr); gap: 20px; align-items: start;
  padding: 18px 18px 18px 20px; scroll-margin-top: 86px;
  border: 1px solid var(--color-border-primary); border-radius: 18px; background: var(--color-bg-primary);
  box-shadow: var(--shadow-card);
}
.grad-stage-rail { display: flex; flex-direction: column; gap: 6px; min-width: 0; }
.gs-index { font-family: var(--font-family-display); font-size: 34px; font-weight: 700; font-style: italic; line-height: 1; color: var(--color-seal); }
.gs-kicker { font-size: 11px; font-weight: 700; letter-spacing: .8px; color: var(--color-text-tertiary); }
.grad-stage-rail h3 { margin: 0; font-family: var(--font-family-display); font-size: 21px; line-height: 1.32; font-weight: 700; color: var(--color-text-primary); }
.gs-lede { margin: 2px 0 0; font-size: 12.5px; line-height: 1.7; color: var(--color-text-secondary); }
.gs-tip { margin: 4px 0 0; padding: 7px 9px; border-left: 3px solid var(--color-seal); border-radius: 0 8px 8px 0; background: var(--color-bg-secondary); font-size: 11.5px; line-height: 1.62; color: var(--color-text-primary); }
.gs-tip b { margin-right: 5px; color: var(--color-seal-text); }
.gs-foot { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-top: 4px; }
.gs-count { font-size: 11px; color: var(--color-text-tertiary); font-variant-numeric: tabular-nums; }
.gs-tool { border: 1px solid var(--color-border-primary); background: var(--color-bg-secondary); color: var(--color-text-brand); border-radius: 99px; padding: 5px 10px; font: inherit; font-size: 11px; font-weight: 600; cursor: pointer; }
.gs-tool:hover { border-color: var(--color-seal); }
.grad-stage-cards { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px; align-items: start; }
.grad-stage-cards > :only-child { grid-column: 1 / -1; }

/* 城市路口 */
.grad-city-bar {
  display: flex; flex-wrap: wrap; align-items: center; gap: 10px 12px; padding: 12px 14px;
  border: 1px solid var(--color-border-primary); border-radius: 14px; background: var(--color-bg-primary);
  box-shadow: var(--shadow-card);
}
.grad-city-bar label { font-size: 12.5px; font-weight: 700; color: var(--color-text-primary); }
.grad-select {
  min-height: 38px; min-width: 150px; padding: 0 30px 0 11px; border-radius: 10px;
  border: 1px solid var(--color-border-secondary); background: var(--color-bg-primary); color: var(--color-text-primary);
  font: inherit; font-size: 13px; font-weight: 600;
}
.grad-select:focus-visible { outline: 2px solid var(--color-seal); outline-offset: 2px; }
.grad-city-bar > span { font-size: 11.5px; color: var(--color-text-tertiary); }
.grad-city-bar > span b { color: var(--color-seal-text); }
.grad-nation { display: flex; flex-direction: column; gap: 8px; padding: 14px; border: 1px solid var(--color-border-primary); border-radius: 16px; background: var(--color-bg-secondary); }
.grad-nation h4 { margin: 0; font-family: var(--font-family-display); font-size: 16px; font-weight: 700; color: var(--color-text-primary); }
.grad-nation-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 8px; }
.grad-nation-link {
  display: flex; flex-direction: column; gap: 3px; padding: 10px 12px; min-width: 0;
  border: 1px solid var(--color-border-primary); border-radius: 12px; background: var(--color-bg-primary);
  text-decoration: none; color: var(--color-text-primary);
  transition: border-color .15s ease, transform .15s ease;
}
.grad-nation-link:hover { border-color: var(--color-seal); transform: translateY(-1px); }
.grad-nation-link b { font-size: 12.5px; font-weight: 700; line-height: 1.4; }
.grad-nation-link span { font-size: 11px; line-height: 1.5; color: var(--color-text-tertiary); }
.grad-nation-link em { margin-top: 2px; font-style: normal; font-size: 11px; font-weight: 600; color: var(--color-text-brand); }
.grad-hotlines { margin: 0; padding-top: 6px; border-top: 1px dashed var(--color-border-primary); font-size: 11.5px; line-height: 1.7; color: var(--color-text-secondary); }
.grad-hotlines b { color: var(--color-text-primary); }

/* 顺手工具 */
.grad-tools { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 10px; }
.grad-tools > :last-child:nth-child(4n+1) { grid-column: 1 / -1; }
.grad-tool-card {
  display: flex; flex-direction: column; align-items: flex-start; gap: 5px; padding: 14px 14px 12px; min-height: 104px;
  border: 1px solid var(--color-border-primary); border-radius: 16px; background: var(--color-bg-primary);
  box-shadow: var(--shadow-card); text-align: left; cursor: pointer; color: var(--color-text-primary); font: inherit;
  transition: border-color .15s ease, transform .15s ease;
}
.grad-tool-card:hover { border-color: var(--color-seal); transform: translateY(-1px); }
.grad-tool-card b { font-family: var(--font-family-display); font-size: 17px; font-weight: 700; }
.grad-tool-card span { font-size: 11.5px; line-height: 1.6; color: var(--color-text-secondary); }
.grad-tool-card em { margin-top: auto; font-style: normal; font-size: 11.5px; font-weight: 700; color: var(--color-text-brand); }
.grad-tool-ai { background: linear-gradient(145deg, var(--color-bg-primary), var(--color-bg-secondary)); border-color: var(--color-seal); }

.grad-foot { margin: 2px 0 0; padding-top: 12px; border-top: 1px dashed var(--color-border-primary); font-size: 11.5px; line-height: 1.7; color: var(--color-text-tertiary); }

@media (max-width: 1080px) {
  .grad-hero { grid-template-columns: minmax(0, 1fr); gap: 18px; }
  .grad-map { max-width: 520px; }
  .grad-lessons { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .grad-tools { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .grad-nation-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
@media (max-width: 860px) {
  .grad-sec-head { flex-direction: column; align-items: flex-start; gap: 10px; }
  .grad-progress-card { flex: 0 0 auto; width: 100%; }
  .grad-step-chips { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .grad-stage { grid-template-columns: 1fr; gap: 12px; padding: 14px; }
  .grad-stage-cards { grid-template-columns: 1fr; }
  .grad-stage-rail h3 { font-size: 20px; }
  .gs-index { font-size: 28px; }
}
@media (max-width: 640px) {
  .grad { gap: 14px; }
  .grad-hero { padding: 20px 18px 18px; border-radius: 16px; }
  .grad-lessons { grid-template-columns: 1fr; }
  .grad-tools { grid-template-columns: 1fr; }
  .grad-nation-grid { grid-template-columns: 1fr; }
  .grad-step-chips { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .grad-city-bar { align-items: flex-start; }
  .grad-select { width: 100%; }
  .grad-sec-pill { white-space: normal; line-height: 1.4; }
}
</style>
