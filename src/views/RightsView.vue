<template>
  <PageHeading />
  <section class="ux-page-head">
    <div class="ux-head-copy">
      <div class="ux-crumb">遇到麻烦 <span>/</span> 维权工具</div>
      <h2 class="ux-title">先把事情理清，<em>再决定怎么谈</em>。</h2>
      <p class="ux-lede">同一页走完：说清情况 → 估算补偿 → 看流程与时限 → 生成可提交的文书。全程只在本机，不上传、不保存。</p>
    </div>
  </section>
  <!-- display-directive="show:lazy"：三个面板是同一条链路（补偿 → 指南 → 文书），
       用户会反复来回切。首次访问才挂载（lazy），访问过就保留（show），
       避免每次切换都重建表单与重算模型。

       注意：这不是在修一个"切页签丢金额"的 bug。
       store.compensation 只在切换城市与重置参数时清空，面板重挂载不会清它
       （calc() 只由规则变更与用户输入触发，不在 onMounted 里跑）。
       这里选 show:lazy 是为了省掉重复挂载的开销，不是因为不加就会丢数据。 -->
  <n-tabs type="line" v-model:value="tab" display-directive="show:lazy">
    <n-tab-pane name="prep" tab="情况梳理">
      <RightsCasePrep />
    </n-tab-pane>
    <n-tab-pane name="compensation" tab="补偿计算">
      <RightsCompensation />
    </n-tab-pane>
    <n-tab-pane name="guide" tab="维权指南">
      <RightsGuide />
    </n-tab-pane>
    <n-tab-pane name="document" tab="文书生成">
      <DocumentGenerator />
    </n-tab-pane>
  </n-tabs>
</template>

<script setup lang="ts">
import { createPageHeading } from '../components/PageHeading'
const PageHeading = createPageHeading('rights')

import { provide } from 'vue'
import { NTabs, NTabPane } from 'naive-ui'
import RightsCasePrep from '../components/panels/RightsCasePrep.vue'
import RightsCompensation from '../components/panels/RightsCompensation.vue'
import RightsGuide from '../components/panels/RightsGuide.vue'
import DocumentGenerator from '../components/panels/DocumentGenerator.vue'
import { useTabQuery } from '../composables/useTabQuery'

const TAB_NAMES = ['prep', 'compensation', 'guide', 'document'] as const

// 维权是一条链路：算补偿 → 查指南 → 出文书，面板间通过该 ref 切换。
// 页签同时写回 ?tab=，让 /start 的三个快捷入口能落到各自面板，而不是全停在补偿计算。
const tab = useTabQuery(TAB_NAMES, 'prep')
provide('rightsTab', tab)
</script>
