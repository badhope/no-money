<template>
  <div class="nf-page">
    <section class="nf-sheet">
      <div class="nf-code" data-status="404" aria-hidden="true">404</div>
      <div class="nf-copy">
        <div class="ux-crumb">走错路了 <span>/</span> 404</div>
        <h1 class="ux-title nf-title">页面不存在</h1>
        <p class="ux-lede">没有找到路径 {{ path }}。可能是链接写错了，或者旧页面已经搬走。</p>
        <div class="nf-actions">
          <n-button type="primary" @click="router.push('/dashboard')">回到总览</n-button>
          <n-button @click="router.back()">返回上一页</n-button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NButton } from 'naive-ui'

// 未知路径此前被静默重定向到 /dashboard：用户以为自己点对了地方，
// 地址栏却显示另一个页面，深链写错时也无从察觉。改为显式 404 并提供出口。
const route = useRoute()
const router = useRouter()
const path = computed(() => route.fullPath)
</script>

<style scoped>
.nf-page { max-width: 920px; margin: 0 auto; padding-top: 24px; }
.nf-sheet {
  display: flex; align-items: center; gap: 32px; padding: 34px 34px 32px;
  border-radius: 20px; border: 1px solid var(--color-border-primary);
  background: var(--paper-dots) 0 0 / 16px 16px, var(--hero-bg);
  box-shadow: var(--shadow-card);
}
.nf-code {
  flex: 0 0 auto; font-family: var(--font-family-display); font-size: 112px; font-weight: 700;
  line-height: 1; color: var(--color-seal); letter-spacing: -4px; opacity: .9;
}
.nf-copy { min-width: 0; }
.nf-title { font-size: clamp(32px, 3.4vw, 46px); }
.nf-actions { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 18px; }
@media (max-width: 640px) {
  .nf-sheet { flex-direction: column; align-items: flex-start; gap: 10px; padding: 24px 20px; }
  .nf-code { font-size: 72px; }
}
</style>