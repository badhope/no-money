<template>
  <section class="flw" :class="[`flw-${roleKey}`, { compact, 'flw-ready': ready, 'flw-failed': failed }]" aria-labelledby="flw-title">
    <header class="flw-head">
      <div>
        <span class="flw-kicker">第一课 · 办事桌</span>
        <h3 id="flw-title">桌上有五件东西，<em>拿起来看就懂了</em>。</h3>
        <p>真人大小的一张办事桌：拖动纸张、点桌上的社保卡 / 合同 / 工资条 / 档案袋 / 手册，就能换一条常识；把印章拖到纸上，给看明白的那条盖个「已懂」章。</p>
      </div>
      <span class="flw-pill">{{ understoodCount }} / {{ items.length }} 已懂</span>
    </header>

    <div class="flw-body">
      <div class="flw-stage">
        <div ref="mountEl" class="flw-mount" aria-hidden="true"></div>
        <div v-if="!ready && !failed" class="flw-loading" role="status">
          <span class="flw-loading-seal">没</span>
          <span>正在铺开办事桌…</span>
        </div>
        <div v-if="failed" class="flw-fallback">
          <TopicIllustration kind="insurance" size="md" />
          <p>当前设备没开 3D（WebGL），不影响阅读：下面五件物品和下方闪卡一样能点。</p>
        </div>
        <div v-if="ready" class="flw-hint" aria-hidden="true">
          <span>拖动纸张</span><i></i><span>点物件看常识</span><i></i><span>拖印章到纸上盖章</span>
        </div>
        <div v-if="ready" class="flw-badge" aria-hidden="true">
          已懂 {{ understoodCount }}/{{ items.length }} · 已办 {{ done }}/{{ total }}
        </div>
      </div>

      <aside class="flw-panel" aria-label="桌面物件对应的常识">
        <template v-if="activeItem">
          <span class="flw-panel-kicker">当前拿起 · {{ activeItem.tag }}</span>
          <h4>{{ activeItem.title }}</h4>
          <p class="flw-plain">{{ activeItem.plain }}</p>
          <div class="flw-actions">
            <button
              type="button"
              class="flw-btn flw-btn-main"
              :class="{ 'is-understood': activeItem.understood }"
              :aria-pressed="activeItem.understood"
              data-testid="flw-stamp"
              @click="onStampClick"
            >
              {{ activeItem.understood ? '已盖章 ✓ 再盖一次' : '我看懂了 · 盖章' }}
            </button>
            <button type="button" class="flw-btn" data-testid="flw-open-lesson" @click="emit('openLesson', activeItem.lessonId)">
              看完整解释 ↓
            </button>
            <button v-if="activeItem.itemId" type="button" class="flw-btn" data-testid="flw-open-item" @click="emit('openItem', activeItem.lessonId)">
              去办这步教程 ↓
            </button>
          </div>
          <button v-if="activeItem.understood" type="button" class="flw-undo" @click="emit('unstamp', activeItem.key)">
            撤销这枚「已懂」章
          </button>
          <p class="flw-note" role="status" aria-live="polite">{{ note }}</p>
        </template>
        <template v-else>
          <span class="flw-panel-kicker">桌外常识</span>
          <h4>这条常识在下方闪卡里。</h4>
          <p class="flw-plain">桌上的五件是精选：点桌上的物件，或从下面五件里挑一件拿起来看。</p>
        </template>

        <div class="flw-legend" role="group" aria-label="桌面上五件物品">
          <button
            v-for="item in items"
            :key="item.key"
            type="button"
            class="flw-legend-item"
            :class="{ active: item.key === activeKey, understood: item.understood }"
            :aria-pressed="item.key === activeKey"
            :data-prop="item.key"
            @click="emit('select', item.key)"
          >
            <span class="flw-legend-dot">{{ item.understood ? '✓' : item.index }}</span>
            <span class="flw-legend-copy"><b>{{ item.tag }}</b><small>{{ item.understood ? '已懂' : '点这看' }}</small></span>
          </button>
        </div>
        <p class="flw-foot">
          桌子上的五件是精选常识；本页还有 {{ Math.max(0, lessonsCount - items.length) }} 条在下方闪卡里，全部本机保存、不上传。
        </p>
      </aside>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import TopicIllustration from '../TopicIllustration.vue'
import { assetUrl } from '../../utils/asset'
import type { WorkbenchPropKey } from '../../data/firstLesson/workbench'
import type { WorkbenchController, WorkbenchItem, WorkbenchPropKey as ScenePropKey, WorkbenchState } from './workbenchScene'

export interface WorkbenchPanelItem {
  key: WorkbenchPropKey
  lessonId: string
  index: string
  tag: string
  title: string
  plain: string
  itemId?: string
  understood: boolean
}

const props = withDefaults(defineProps<{
  roleKey: string
  lessonsCount: number
  items: WorkbenchPanelItem[]
  activeKey: WorkbenchPropKey | null
  done: number
  total: number
  compact?: boolean
}>(), { compact: false })

const emit = defineEmits<{
  (e: 'select', key: WorkbenchPropKey): void
  (e: 'stamp', key: WorkbenchPropKey): void
  (e: 'unstamp', key: WorkbenchPropKey): void
  (e: 'openLesson', lessonId: string): void
  (e: 'openItem', lessonId: string): void
}>()

const mountEl = ref<HTMLElement | null>(null)
const ready = ref(false)
const failed = ref(false)
const note = ref('')
let controller: WorkbenchController | null = null
let observer: IntersectionObserver | null = null
let disposed = false
let noteTimer = 0

const activeItem = computed(() => props.items.find((i) => i.key === props.activeKey) ?? null)
const understoodCount = computed(() => props.items.filter((i) => i.understood).length)

function snapshot(): WorkbenchState {
  return {
    items: props.items.map<WorkbenchItem>((i) => ({ key: i.key, tag: i.tag, title: i.title, understood: i.understood })),
    activeKey: props.activeKey,
    done: props.done,
    total: props.total,
  }
}

function supportsWebGL2(): boolean {
  try {
    const c = document.createElement('canvas')
    return Boolean(c.getContext('webgl2'))
  } catch {
    return false
  }
}

function setNote(text: string) {
  note.value = text
  if (noteTimer) window.clearTimeout(noteTimer)
  noteTimer = window.setTimeout(() => { note.value = '' }, 3200)
}

function onStampClick() {
  const item = activeItem.value
  if (!item) return
  if (!item.understood) {
    emit('stamp', item.key)
    controller?.playStamp(item.key as ScenePropKey)
    setNote('给这条常识盖了「已懂」章，只存本机。')
  } else {
    controller?.playStamp(item.key as ScenePropKey)
    setNote('又盖了一遍，章印已在本机保存。')
  }
}

function onVisibility() {
  if (!controller) return
  controller.setActive(!document.hidden)
}

onMounted(async () => {
  if (typeof window === 'undefined') return
  const reduced = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false
  const compact = window.innerWidth < 720 || props.compact
  if (!supportsWebGL2()) {
    failed.value = true
    return
  }
  try {
    const mod = await import('./workbenchScene')
    if (disposed || !mountEl.value) return
    controller = await mod.createWorkbenchScene(mountEl.value, {
      texturesBase: assetUrl('textures/first-lesson/'),
      state: snapshot(),
      compact,
      reducedMotion: reduced,
      callbacks: {
        onSelect(key) {
          emit('select', key)
        },
        onStamp(key) {
          emit('stamp', key)
          setNote('印章落纸：给这条常识盖了「已懂」章，只存本机。')
        },
        onDragChange(key) {
          if (key) document.body.classList.add('flw-dragging')
          else document.body.classList.remove('flw-dragging')
        },
        onImpact(key) {
          const item = props.items.find((i) => i.key === key)
          if (item) setNote(`「${item.tag}」盖章完成。`)
        },
      },
    })
    if (disposed) {
      controller.dispose()
      controller = null
      return
    }
    ready.value = true
    observer = new IntersectionObserver((entries) => {
      const visible = entries.some((e) => e.isIntersecting)
      controller?.setActive(visible && !document.hidden)
    }, { threshold: 0.04 })
    if (mountEl.value) observer.observe(mountEl.value)
    document.addEventListener('visibilitychange', onVisibility)
  } catch (error) {
    console.error('[first-lesson workbench] init failed', error)
    if (!disposed) failed.value = true
  }
})

watch(
  () => [props.activeKey, props.done, props.total, props.items.map((i) => `${i.key}:${i.tag}:${i.title}:${i.understood ? 1 : 0}`).join('|')].join('~~'),
  () => {
    controller?.update(snapshot())
  },
)

onBeforeUnmount(() => {
  disposed = true
  if (noteTimer) window.clearTimeout(noteTimer)
  observer?.disconnect()
  document.removeEventListener('visibilitychange', onVisibility)
  document.body.classList.remove('flw-dragging')
  controller?.dispose()
  controller = null
})
</script>

<style scoped>
.flw {
  position: relative; display: flex; flex-direction: column; gap: 12px;
  padding: 16px 18px 16px; border-radius: 20px;
  border: 1px solid var(--hero-border, var(--color-border-primary));
  background:
    radial-gradient(120% 90% at 8% 0%, rgba(201, 162, 94, .12), transparent 55%),
    var(--color-bg-primary);
  box-shadow: 0 14px 34px rgba(54, 44, 26, .08);
  overflow: hidden;
}
.flw-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 18px; }
.flw-kicker { display: inline-flex; align-items: center; gap: 7px; font-size: 11px; font-weight: 700; letter-spacing: 1.3px; color: var(--color-seal-text); }
.flw-kicker::before { content: ''; width: 18px; height: 2px; background: var(--color-seal); }
.flw-head h3 { margin: 4px 0 0; font-family: var(--font-family-display); font-size: clamp(21px, 1.9vw, 27px); line-height: 1.25; font-weight: 700; color: var(--color-text-primary); }
.flw-head h3 em { font-style: normal; color: var(--color-seal); }
.flw-head p { margin: 5px 0 0; font-size: 12.5px; line-height: 1.65; color: var(--color-text-secondary); max-width: 820px; }
.flw-pill {
  flex: none; display: inline-flex; align-items: center; min-height: 32px; padding: 0 12px;
  border: 1px solid var(--color-border-primary); border-radius: 99px; background: var(--color-bg-primary);
  font-size: 11.5px; font-weight: 700; color: var(--color-seal-text); white-space: nowrap;
}
.flw-body { display: grid; grid-template-columns: minmax(0, 1fr) 296px; gap: 14px; align-items: stretch; }
.flw-stage {
  position: relative; min-height: 400px; border-radius: 16px; overflow: hidden;
  border: 1px solid var(--color-border-primary);
  background: linear-gradient(160deg, #2b2018, #1b1410);
  box-shadow: inset 0 0 0 1px rgba(255, 238, 205, .06), inset 0 -60px 90px rgba(0, 0, 0, .28);
}
.flw-mount { position: absolute; inset: 0; }
.flw-mount :deep(canvas) { display: block; width: 100%; height: 100%; touch-action: none; cursor: grab; outline: none; }
.flw-stage::after {
  content: ''; position: absolute; inset: 0; pointer-events: none; z-index: 2;
  background: radial-gradient(115% 105% at 50% 42%, transparent 58%, rgba(12, 8, 5, .42) 100%);
}
.flw-loading {
  position: absolute; inset: 0; z-index: 3; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 10px;
  color: #f1e4cc; font-size: 13px; background: linear-gradient(160deg, #2b2018, #1b1410);
}
.flw-loading-seal {
  width: 44px; height: 44px; display: inline-flex; align-items: center; justify-content: center;
  border-radius: 10px; background: #a62f25; color: #fbf3e4; font-family: var(--font-family-display); font-size: 24px; font-weight: 700;
  box-shadow: 0 4px 0 rgba(0, 0, 0, .25); animation: flw-breathe 1.6s ease-in-out infinite;
}
@keyframes flw-breathe { 0%, 100% { transform: translateY(0); } 50% { transform: translateY(-5px); } }
.flw-fallback {
  position: absolute; inset: 0; z-index: 3; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 8px;
  padding: 24px; text-align: center; background: var(--color-bg-secondary); color: var(--color-text-secondary); font-size: 12.5px; line-height: 1.7;
}
.flw-fallback p { margin: 0; max-width: 360px; }
.flw-hint {
  position: absolute; left: 12px; bottom: 11px; z-index: 4; display: inline-flex; align-items: center; gap: 7px;
  padding: 5px 10px; border-radius: 99px; background: rgba(20, 14, 10, .58); backdrop-filter: blur(6px);
  color: #f0e2c8; font-size: 10.5px; letter-spacing: .2px; pointer-events: none;
}
.flw-hint i { width: 3px; height: 3px; border-radius: 50%; background: #c9a25e; opacity: .8; }
.flw-badge {
  position: absolute; right: 12px; top: 12px; z-index: 4; padding: 5px 10px; border-radius: 99px;
  background: rgba(20, 14, 10, .55); backdrop-filter: blur(6px); border: 1px solid rgba(201, 162, 94, .35);
  color: #efd8a8; font-size: 10.5px; font-weight: 700; pointer-events: none;
}
.flw-panel {
  display: flex; flex-direction: column; gap: 8px; min-width: 0; padding: 12px 13px 11px;
  border-radius: 16px; border: 1px solid var(--color-border-primary); background: var(--color-bg-secondary);
}
.flw-panel-kicker { font-size: 10.5px; font-weight: 700; letter-spacing: .6px; color: var(--color-seal-text); }
.flw-panel h4 { margin: 0; font-family: var(--font-family-display); font-size: 18px; line-height: 1.35; font-weight: 700; color: var(--color-text-primary); }
.flw-plain {
  margin: 0; font-size: 12px; line-height: 1.68; color: var(--color-text-secondary);
  display: -webkit-box; -webkit-line-clamp: 4; -webkit-box-orient: vertical; overflow: hidden;
}
.flw-actions { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 2px; }
.flw-btn {
  min-height: 34px; padding: 0 11px; border-radius: 10px; cursor: pointer;
  border: 1px solid var(--color-border-secondary); background: var(--color-bg-primary);
  color: var(--color-text-primary); font: inherit; font-size: 11.5px; font-weight: 600;
  transition: border-color .15s ease, transform .15s ease, background .15s ease;
}
.flw-btn:hover { border-color: var(--color-seal); transform: translateY(-1px); }
.flw-btn-main { border-color: var(--color-text-primary); background: var(--color-text-primary); color: var(--color-bg-primary); }
.flw-btn-main.is-understood { border-color: var(--color-seal); background: var(--color-seal); color: var(--color-seal-ink); }
.flw-undo { align-self: flex-start; padding: 0; border: 0; background: transparent; color: var(--color-text-tertiary); font: inherit; font-size: 10.5px; text-decoration: underline; cursor: pointer; }
.flw-undo:hover { color: var(--color-seal-text); }
.flw-note { margin: 0; min-height: 16px; font-size: 10.5px; line-height: 1.5; color: var(--color-text-success); }
.flw-legend { display: flex; flex-direction: column; gap: 5px; margin-top: 2px; padding-top: 8px; border-top: 1px dashed var(--color-border-primary); }
.flw-legend-item {
  display: flex; align-items: center; gap: 8px; width: 100%; padding: 5px 7px; min-height: 34px;
  border: 1px solid transparent; border-radius: 10px; background: transparent; cursor: pointer; text-align: left;
  color: var(--color-text-primary); font: inherit;
}
.flw-legend-item:hover { background: var(--color-bg-primary); border-color: var(--color-border-primary); }
.flw-legend-item.active { background: var(--color-bg-primary); border-color: var(--color-seal); box-shadow: 2px 2px 0 var(--color-seal-soft); }
.flw-legend-dot {
  flex: none; width: 24px; height: 24px; display: inline-flex; align-items: center; justify-content: center;
  border-radius: 50%; border: 1px solid var(--color-border-primary); background: var(--color-bg-primary);
  font-family: var(--font-family-display); font-size: 10.5px; font-weight: 700; color: var(--color-seal-text);
}
.flw-legend-item.understood .flw-legend-dot { background: var(--color-seal); border-color: var(--color-seal); color: #fff; }
.flw-legend-copy { display: flex; align-items: baseline; justify-content: space-between; gap: 8px; flex: 1; min-width: 0; }
.flw-legend-copy b { font-size: 11.5px; font-weight: 700; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.flw-legend-copy small { flex: none; font-size: 10px; color: var(--color-text-tertiary); }
.flw-legend-item.understood .flw-legend-copy small { color: var(--color-text-success); }
.flw-foot { margin: auto 0 0; padding-top: 7px; border-top: 1px dashed var(--color-border-primary); font-size: 10px; line-height: 1.55; color: var(--color-text-tertiary); }

@media (max-width: 980px) {
  .flw-body { grid-template-columns: minmax(0, 1fr) 260px; }
}
@media (max-width: 820px) {
  .flw { padding: 13px 12px 12px; border-radius: 16px; }
  .flw-head { flex-direction: column; align-items: flex-start; gap: 6px; }
  .flw-body { grid-template-columns: minmax(0, 1fr); }
  .flw-stage { min-height: 330px; }
  .flw-panel { padding: 11px 11px 10px; }
  .flw-plain { -webkit-line-clamp: 3; }
  .flw-legend { flex-direction: row; flex-wrap: wrap; }
  .flw-legend-item { width: calc(50% - 3px); flex: 1 1 calc(50% - 3px); }
  .flw-hint { font-size: 9.5px; padding: 4px 8px; gap: 5px; }
  .flw-badge { font-size: 9.5px; padding: 4px 8px; }
}
@media (prefers-reduced-motion: reduce) {
  .flw-loading-seal { animation: none; }
  .flw-btn, .flw-legend-item { transition: none; }
}
</style>
