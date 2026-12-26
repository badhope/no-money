<template>
  <section class="rp" aria-label="遇到麻烦先走哪条路">
    <div class="rp-tabs" role="tablist" aria-label="你遇到的是哪种情况">
      <button
        v-for="p in TROUBLE_PATHS"
        :key="p.id"
        type="button"
        role="tab"
        class="rp-tab"
        :class="{ active: p.id === activeId }"
        :aria-selected="p.id === activeId"
        @click="activeId = p.id"
      >{{ p.short }}</button>
    </div>

    <div class="rp-board" role="tabpanel" :aria-label="active.label">
      <div class="rp-main">
        <p class="rp-intro">{{ active.intro }}</p>
        <h4 class="rp-h">先做这 {{ active.firstSteps.length }} 件事</h4>
        <ol class="rp-steps">
          <li v-for="(step, i) in active.firstSteps" :key="i">{{ step }}</li>
        </ol>
        <dl class="rp-meta">
          <div><dt>时限</dt><dd>{{ active.deadline }}</dd></div>
          <div><dt>别踩坑</dt><dd>{{ active.caution }}</dd></div>
        </dl>
      </div>

      <aside class="rp-side">
        <h4 class="rp-h">可以找这些官方渠道</h4>
        <ul class="rp-channels">
          <li v-for="key in active.channels" :key="key" class="rp-channel">
            <div class="rp-channel-text">
              <b>{{ OFFICIAL_CHANNELS[key].name }}</b>
              <span>{{ OFFICIAL_CHANNELS[key].how }}</span>
              <small v-if="'app' in OFFICIAL_CHANNELS[key]">{{ OFFICIAL_CHANNELS[key].app }}</small>
            </div>
            <div class="rp-channel-links">
              <a v-if="OFFICIAL_CHANNELS[key].url" :href="OFFICIAL_CHANNELS[key].url" target="_blank" rel="noopener noreferrer">打开官方入口 ↗</a>
              <span v-if="OFFICIAL_CHANNELS[key].phone" class="rp-phone">{{ OFFICIAL_CHANNELS[key].phone }}</span>
            </div>
          </li>
        </ul>
        <div class="rp-actions">
          <button type="button" class="rp-btn rp-btn-primary" @click="addToList">
            {{ saved ? '已在「我的清单」✓' : '加入我的清单' }}
          </button>
          <button
            v-if="active.calcScene"
            type="button"
            class="rp-btn"
            @click="goCalc"
          >{{ active.calcLabel }} →</button>
          <button type="button" class="rp-btn" @click="router.push('/rights?tab=prep')">先理清情况 →</button>
        </div>
        <p class="rp-saved" role="status" aria-live="polite">{{ savedNote }}</p>
      </aside>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { TROUBLE_PATHS } from '../data/rights/troublePaths'
import { OFFICIAL_CHANNELS } from '../data/rights/officialChannels'
import { RIGHTS_CATALOG } from '../data/rights/catalog'
import { useRightsChecklistStore } from '../stores/rightsChecklist'

const router = useRouter()
const checklist = useRightsChecklistStore()
const activeId = ref(TROUBLE_PATHS[0].id)
const active = computed(() => TROUBLE_PATHS.find((p) => p.id === activeId.value) ?? TROUBLE_PATHS[0])
const saved = computed(() => checklist.isSaved(active.value.rightsItemId))
const savedNote = ref('')

watch(activeId, () => { savedNote.value = '' })

function addToList() {
  if (!checklist.isSaved(active.value.rightsItemId)) {
    checklist.toggleSaved(active.value.rightsItemId)
  }
  const item = RIGHTS_CATALOG.find((r) => r.id === active.value.rightsItemId)
  savedNote.value = `已加入「我的清单」：${item?.title ?? active.value.label}`
}

function goCalc() {
  if (!active.value.calcScene) return
  router.push(`/rights?tab=compensation&scene=${active.value.calcScene}`)
}
</script>

<style scoped>
.rp {
  margin: 4px 0 6px;
  padding: 18px 20px 16px;
  border: 1px solid var(--color-border-primary);
  border-radius: var(--radius-md);
  background: var(--color-bg-primary);
  box-shadow: var(--shadow-card);
}
.rp-tabs { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 16px; }
.rp-tab {
  padding: 7px 14px; border: 1px solid var(--color-border-secondary); border-radius: 999px;
  background: transparent; color: var(--color-text-secondary); font: inherit; font-size: 14px;
  cursor: pointer; transition: background var(--transition-fast), border-color var(--transition-fast), color var(--transition-fast);
}
.rp-tab:hover { border-color: var(--color-primary-700); color: var(--color-text-primary); }
.rp-tab.active { background: var(--color-bg-brand); border-color: var(--color-bg-brand); color: var(--color-text-on-primary); font-weight: 700; }
.rp-board { display: grid; grid-template-columns: minmax(0, 1.18fr) minmax(280px, .82fr); gap: 28px; align-items: start; }
.rp-main { min-width: 0; }
.rp-side { min-width: 0; padding-left: 24px; border-left: 1px solid var(--color-border-primary); }
.rp-intro {
  margin: 0 0 14px; font-family: var(--font-family-display); font-size: 19px; font-weight: 700; line-height: 1.5;
  color: var(--color-text-primary);
}
.rp-h { margin: 0 0 8px; font-family: var(--font-family-display); font-size: 15px; font-weight: 700; color: var(--color-text-primary); letter-spacing: .02em; }
.rp-steps { margin: 0; padding: 0 0 0 22px; display: flex; flex-direction: column; gap: 9px; }
.rp-steps li { padding-left: 2px; font-size: 14.5px; line-height: 1.8; color: var(--color-text-secondary); }
.rp-steps li::marker { color: var(--color-seal-text); font-family: var(--font-family-num); font-weight: 700; }
.rp-meta { margin: 16px 0 0; display: grid; gap: 8px; }
.rp-meta div { display: grid; grid-template-columns: 52px minmax(0, 1fr); gap: 8px; font-size: 13.5px; line-height: 1.7; }
.rp-meta dt { font-weight: 700; color: var(--color-seal-text); }
.rp-meta dd { margin: 0; color: var(--color-text-secondary); }
.rp-channels { list-style: none; margin: 0 0 14px; padding: 0; display: flex; flex-direction: column; gap: 10px; }
.rp-channel {
  display: flex; flex-direction: column; gap: 5px; padding: 10px 12px;
  border: 1px solid var(--color-border-primary); border-radius: var(--radius-sm); background: var(--color-bg-secondary);
}
.rp-channel-text { display: flex; flex-direction: column; gap: 3px; }
.rp-channel-text b { font-size: 14px; color: var(--color-text-primary); line-height: 1.45; }
.rp-channel-text span { font-size: 12.5px; line-height: 1.6; color: var(--color-text-secondary); }
.rp-channel-text small { font-size: 12px; color: var(--color-text-tertiary); }
.rp-channel-links { display: flex; align-items: center; flex-wrap: wrap; gap: 6px 10px; font-size: 13px; }
.rp-channel-links a { font-weight: 600; text-decoration: underline; text-underline-offset: 2px; }
.rp-phone { padding: 1px 8px; border: 1px solid var(--color-border-secondary); border-radius: 999px; font-family: var(--font-family-num); color: var(--color-text-primary); }
.rp-actions { display: flex; flex-wrap: wrap; gap: 8px; }
.rp-btn {
  min-height: 38px; padding: 0 14px; border: 1px solid var(--color-border-secondary); border-radius: var(--radius-sm);
  background: transparent; color: var(--color-text-primary); font: inherit; font-size: 13.5px; font-weight: 600; cursor: pointer;
}
.rp-btn:hover { border-color: var(--color-primary-700); background: var(--color-bg-tertiary); }
.rp-btn-primary { background: var(--color-bg-brand); border-color: var(--color-bg-brand); color: var(--color-text-on-primary); }
.rp-btn-primary:hover { background: var(--color-bg-brand-hover); border-color: var(--color-bg-brand-hover); }
.rp-saved { margin: 8px 0 0; min-height: 1.4em; font-size: 12.5px; color: var(--color-text-success); }
@media (max-width: 900px) {
  .rp-board { grid-template-columns: 1fr; gap: 20px; }
  .rp-side { padding-left: 0; padding-top: 18px; border-left: 0; border-top: 1px solid var(--color-border-primary); }
}
@media (max-width: 560px) {
  .rp { padding: 14px; }
  .rp-tab { padding: 6px 11px; font-size: 13px; }
  .rp-intro { font-size: 17px; }
}
</style>
