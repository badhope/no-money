<template>
  <div class="ux-stack">
    <PageHeading />
    <section class="ux-page-head">
      <div class="ux-head-copy">
        <div class="ux-crumb">算一算 <span>/</span> 方案对比</div>
        <h2 class="ux-title">两种活法，<em>摆在一起看</em>。</h2>
        <p class="ux-lede">三种常见排法，或你自己加一组——先把每种方案的净收入和代价摆在明面，再决定怎么干。</p>
      </div>
    </section>
    <n-tabs type="line" v-model:value="tab">
      <n-tab-pane name="compare" tab="方案对比">
        <ScenarioCompare />
      </n-tab-pane>
      <n-tab-pane name="detail" tab="收支明细">
        <IncomeDetail />
      </n-tab-pane>
    </n-tabs>
  </div>
</template>

<script setup lang="ts">
import { createPageHeading } from '../components/PageHeading'
const PageHeading = createPageHeading('scenario')

import { NTabs, NTabPane } from 'naive-ui'
import ScenarioCompare from '../components/panels/ScenarioCompare.vue'
import IncomeDetail from '../components/panels/IncomeDetail.vue'
import { useTabQuery } from '../composables/useTabQuery'

const TAB_NAMES = ['compare', 'detail'] as const
const tab = useTabQuery(TAB_NAMES, 'compare')
</script>

<style scoped>
.ux-stack { display: flex; flex-direction: column; min-width: 0; }
</style>
