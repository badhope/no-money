<template>
  <div class="guides">
    <PageHeading />

    <section class="ux-page-head">
      <div class="ux-head-copy">
        <div class="ux-crumb">怎么弄 <span>/</span> 可办教程</div>
        <h2 class="ux-title">照着这张清单办，<em>不用再到处问</em>。</h2>
        <p class="ux-lede">只收能直接照着办的教程：有材料、有步骤、有时限、有官方入口。点一个主题，挑和你最相关的一条。</p>
      </div>
      <div class="ux-head-tools">
        <a class="guides-grad-link" href="/graduate" @click.prevent="router.push('/graduate')">毕业第一课 · 新人 6 步 ↗</a>
        <span class="ux-pill"><i></i>{{ totalCount }} 条可办 · {{ officialCount }} 条带官方入口</span>
      </div>
    </section>

    <!-- 分类导览：每个主题一张小卡，数字 + 细条一眼看出哪类教程最多，点一下就是筛选 -->
    <section class="guides-cats" aria-label="教程分类">
      <button
        v-for="filter in filters"
        :key="filter.key"
        type="button"
        class="guides-cat"
        :class="{ active: category === filter.key }"
        :aria-pressed="category === filter.key"
        @click="setCategory(filter.key)"
      >
        <span class="gcat-label">{{ filter.label }}</span>
        <span class="gcat-count">{{ filter.count }}<small> 条</small></span>
        <span class="gcat-bar" aria-hidden="true"><i :style="{ width: barPct(filter.count) }"></i></span>
      </button>
    </section>

    <section class="guides-search">
      <n-input
        v-model:value="query"
        size="large"
        clearable
        placeholder="用大白话说：被辞退能领失业金吗、异地看病怎么报销…"
        :input-props="{ 'aria-label': '按问题搜教程' }"
      />
      <p v-if="query.trim()" class="guides-search-count" role="status">
        {{ items.length ? `找到 ${items.length} 条相关教程` : '没有匹配的教程，换个说法再试' }}
      </p>
    </section>

    <n-alert v-if="!items.length && !query.trim()" type="info" :show-icon="true">
      这个分类还没有 L2 教程。先回「该做什么」看清单，或到「政策与数据」查官方原文。
    </n-alert>

    <div v-else-if="!items.length" class="guides-empty">
      <p>没搜到。试试大家常问的说法：</p>
      <div class="guides-empty-samples">
        <button
          v-for="example in SEARCH_EXAMPLES"
          :key="example"
          type="button"
          class="guides-empty-sample"
          @click="query = example"
        >
          {{ example }}
        </button>
      </div>
    </div>

    <section v-else class="guides-list" aria-label="可办教程列表">
      <RightsItemCard v-for="item in items" :key="item.id" :item="item" dense />
    </section>

    <p class="guides-foot">
      只列能直接照着办的 L2；L1「知道有这件事」的条目在
      <a href="/start" @click.prevent="router.push('/start')">该做什么</a>
      里，不在这里凑数。
    </p>
  </div>
</template>

<script setup lang="ts">
import { createPageHeading } from '../components/PageHeading'
const PageHeading = createPageHeading('guides')

import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NAlert, NInput } from 'naive-ui'
import RightsItemCard from '../components/RightsItemCard.vue'
import {
  guideFilters,
  guidesForCategory,
  searchGuides,
  type GuideFilterKey,
} from '../data/rights/guides'

const router = useRouter()
const route = useRoute()
const filters = guideFilters()
const allGuides = guidesForCategory('all')
const totalCount = allGuides.length
const officialCount = allGuides.filter((item) => item.officialUrl).length
const maxCount = Math.max(...filters.map((filter) => filter.count), 1)
const SEARCH_EXAMPLES = ['被辞退能领失业金吗', '异地看病怎么报销', '租房提取公积金']

function barPct(count: number): string {
  return `${Math.max(8, Math.round((count / maxCount) * 100))}%`
}

function readCategory(): GuideFilterKey {
  const q = route.query.cat
  return typeof q === 'string' && filters.some((filter) => filter.key === q)
    ? (q as GuideFilterKey)
    : 'all'
}

const category = ref<GuideFilterKey>(readCategory())
const query = ref('')
const items = computed(() => searchGuides(query.value, category.value))

watch(() => route.query.cat, () => { category.value = readCategory() })

function setCategory(next: GuideFilterKey) {
  category.value = next
  void router.replace({ path: '/guides', query: next === 'all' ? {} : { cat: next } })
}
</script>

<style scoped>
.guides { display: flex; flex-direction: column; gap: 14px; padding-bottom: 10px; max-width: 1240px; margin: 0 auto; }

.guides-cats { display: grid; grid-template-columns: repeat(auto-fit, minmax(98px, 1fr)); gap: 10px; }
.guides-cat {
  display: flex; flex-direction: column; align-items: flex-start; gap: 2px;
  padding: 13px 14px 11px; text-align: left; cursor: pointer;
  border: 1px solid var(--color-border-primary); border-radius: 14px;
  background: var(--color-bg-primary); color: var(--color-text-secondary);
  box-shadow: var(--shadow-card);
  transition: border-color .15s ease, background .15s ease, transform .15s ease;
}
.guides-cat:hover { border-color: var(--color-seal); transform: translateY(-1px); }
.guides-cat.active { border-color: var(--color-seal); background: linear-gradient(155deg, var(--color-bg-primary), var(--color-bg-secondary)); }
.gcat-label { font-size: 12px; font-weight: 700; color: var(--color-text-secondary); }
.gcat-count { font-family: var(--font-family-display); font-size: 24px; font-weight: 700; line-height: 1.2; color: var(--color-text-primary); font-variant-numeric: tabular-nums; }
.guides-cat.active .gcat-count { color: var(--color-seal-text); }
.gcat-count small { font-family: var(--font-family-sans); font-size: 10.5px; font-weight: 500; color: var(--color-text-tertiary); }
.gcat-bar { display: block; width: 100%; height: 4px; margin-top: 5px; border-radius: 999px; background: var(--color-bg-tertiary); overflow: hidden; }
.gcat-bar i { display: block; height: 100%; border-radius: 999px; background: var(--accent-income); opacity: .7; }
.guides-cat.active .gcat-bar i { opacity: 1; background: var(--color-seal); }

.guides-grad-link {
  display: inline-flex; align-items: center; height: 36px; padding: 0 13px; border-radius: 99px;
  border: 1px solid var(--color-seal); background: var(--color-bg-primary); color: var(--color-seal-text);
  font-size: 12px; font-weight: 700; text-decoration: none; white-space: nowrap;
}
.guides-grad-link:hover { background: var(--color-bg-secondary); }
.guides-search {
  display: flex; flex-direction: column; gap: 6px; padding: 13px 16px;
  border: 1px solid var(--color-border-primary); border-radius: 16px; background: var(--color-bg-primary);
  box-shadow: var(--shadow-card);
}
.guides-search :deep(.n-input) { max-width: none; width: 100%; }
.guides-search-count { margin: 0; font-size: 12px; color: var(--color-text-tertiary); }
.guides-empty {
  display: flex; flex-direction: column; gap: 10px; padding: 18px 20px;
  border: 1px dashed var(--color-border-primary); border-radius: 16px; background: var(--color-bg-primary);
}
.guides-empty p { margin: 0; font-size: 13px; color: var(--color-text-secondary); }
.guides-empty-samples { display: flex; flex-wrap: wrap; gap: 8px; }
.guides-empty-sample {
  padding: 7px 12px; border: 1px solid var(--color-border-primary); border-radius: 999px;
  background: var(--color-bg-secondary); color: var(--color-text-primary);
  font-size: 12px; font-weight: 600; cursor: pointer;
}
.guides-empty-sample:hover { border-color: var(--color-seal); }
.guides-list { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 12px; align-items: start; }
.guides-foot { margin: 2px 0 0; font-size: 12px; line-height: 1.7; color: var(--color-text-tertiary); }
.guides-foot a { color: var(--color-text-brand); text-decoration: underline; text-underline-offset: 2px; }
@media (max-width: 640px) {
  .guides-cats { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .guides-list { grid-template-columns: 1fr; }
}
</style>
