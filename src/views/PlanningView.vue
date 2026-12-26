<template>
  <PageHeading />
  <div class="planning-page">
    <section class="plan-head">
      <div class="plan-head-copy">
        <div class="plan-crumb">算一算 <span>/</span> {{ tab === 'tax' ? '税务对照' : '养老规划' }}</div>
        <h2 v-if="tab === 'tax'" class="plan-title">换个身份，<em>到手的钱</em>会差多少？</h2>
        <h2 v-else class="plan-title">交多交少，<em>老了能领多少</em>？</h2>
        <p class="plan-lede">
          {{ tab === 'tax'
            ? '先看清「劳务报酬」和「个体工商户」两条路的真实差别，再决定要不要注册。只改一个数字，整页跟着重算。'
            : '把缴费年限、缴费档次和退休年龄放在一起看，估算退休后每月能领多少；所有比例都可以改，不替你拍板。' }}
        </p>
      </div>
      <div class="plan-tools">
        <button type="button" class="plan-income-pill" @click="openParams">
          <span>月均收入</span>
          <b>¥{{ monthlyIncomeText }}</b>
          <i>调整参数</i>
        </button>
      </div>
    </section>

    <div class="planning-tabs" role="tablist" aria-label="规划视图">
      <button
        v-for="item in TABS"
        :key="item.key"
        type="button"
        role="tab"
        class="planning-tab"
        :class="{ active: tab === item.key }"
        :aria-selected="tab === item.key"
        @click="tab = item.key"
      >{{ item.label }}</button>
    </div>

    <div class="plan-tab-body">
      <TaxOptimizer v-if="tab === 'tax'" />
      <RetirementPlanner v-else />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { createPageHeading } from '../components/PageHeading'
const PageHeading = createPageHeading('planning')

import TaxOptimizer from '../components/panels/TaxOptimizer.vue'
import RetirementPlanner from '../components/panels/RetirementPlanner.vue'
import { useTabQuery } from '../composables/useTabQuery'
import { useMainStore } from '../stores/main'

const TAB_NAMES = ['tax', 'retirement'] as const
const tab = useTabQuery(TAB_NAMES, 'tax')
const TABS = [
  { key: 'tax', label: '税务对照' },
  { key: 'retirement', label: '养老规划' },
] as const

const store = useMainStore()
const monthlyIncomeText = computed(() => {
  const scenario = store.scenarios[0]
  const value = scenario ? scenario.income.grossIncome : 0
  return Math.round(value).toLocaleString('zh-CN')
})

function openParams() {
  window.dispatchEvent(new CustomEvent('app:open-params'))
}
</script>

<style scoped>
.planning-page { display: flex; flex-direction: column; }
.plan-head {
  display: flex; align-items: flex-end; justify-content: space-between; gap: 24px;
  padding: 6px 0 14px;
}
.plan-head-copy { min-width: 0; }
.plan-crumb { font-size: 12px; letter-spacing: 1.4px; color: var(--color-text-tertiary); margin-bottom: 8px; }
.plan-crumb span { margin: 0 7px; opacity: .55; }
.plan-title {
  margin: 0; font-family: var(--font-family-display);
  font-size: clamp(30px, 3.1vw, 44px); font-weight: 700; line-height: 1.14; letter-spacing: -.4px;
  color: var(--color-text-primary); text-wrap: balance;
}
.plan-title em {
  font-style: normal; color: var(--color-seal); position: relative; white-space: nowrap;
}
.plan-title em::after {
  content: ""; position: absolute; left: 1px; right: 1px; bottom: 3px; height: 7px;
  background: var(--color-seal-soft); z-index: -1; border-radius: 2px;
}
.plan-lede { margin: 10px 0 0; max-width: 680px; font-size: 14px; line-height: 1.72; color: var(--color-text-secondary); }
.plan-tools { flex: 0 0 auto; padding-bottom: 2px; }
.plan-income-pill {
  display: inline-flex; align-items: center; gap: 9px; height: 46px; padding: 0 8px 0 15px;
  border-radius: 13px; border: 1px solid var(--color-border-primary);
  background: var(--color-bg-primary); color: var(--color-text-tertiary);
  font: inherit; font-size: 12px; cursor: pointer; white-space: nowrap;
  box-shadow: var(--shadow-card);
  transition: border-color var(--transition-fast), transform var(--transition-fast);
}
.plan-income-pill:hover { border-color: var(--color-primary-700); transform: translateY(-1px); }
.plan-income-pill b {
  font-size: 16px; font-weight: 700; color: var(--color-text-primary); letter-spacing: .2px;
  font-variant-numeric: tabular-nums;
}
.plan-income-pill i {
  font-style: normal; font-size: 12px; font-weight: 700; color: var(--color-seal-text);
  padding: 7px 10px; border-radius: 8px; background: var(--color-seal-soft); margin-left: 2px;
}
.planning-tabs {
  display: inline-flex; align-self: flex-start; gap: 4px; padding: 4px;
  margin-bottom: 14px; border-radius: 11px;
  background: var(--color-bg-secondary); border: 1px solid var(--color-border-primary);
}
.planning-tab {
  min-height: 34px; padding: 0 16px; border: 0; border-radius: 8px; cursor: pointer;
  background: transparent; color: var(--color-text-secondary);
  font: inherit; font-size: 13px; font-weight: 600;
  transition: background var(--transition-fast), color var(--transition-fast);
}
.planning-tab:hover { color: var(--color-text-primary); }
.planning-tab.active {
  background: var(--color-bg-primary); color: var(--color-text-primary); font-weight: 700;
  box-shadow: 0 1px 0 rgba(27, 40, 34, .05), 0 2px 6px rgba(27, 40, 34, .08);
}
.plan-tab-body { min-width: 0; }

@media (max-width: 767px) {
  .plan-head { align-items: flex-start; flex-direction: column; gap: 12px; padding-bottom: 12px; }
  .plan-title { font-size: 30px; }
  .plan-lede { font-size: 13px; }
  .plan-tools { width: 100%; }
  .plan-income-pill { width: 100%; justify-content: space-between; }
  .planning-tabs { align-self: stretch; margin-bottom: 12px; }
  .planning-tab { flex: 1; }
}
</style>