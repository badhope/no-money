<template>
  <nav class="role-switch" aria-label="切换身份">
    <span class="role-switch-label">你现在是：</span>
    <div class="role-switch-list">
      <button
        v-for="r in ROLE_CARDS"
        :key="r.id"
        type="button"
        class="role-switch-btn"
        :class="{ active: r.id === active }"
        :aria-current="r.id === active ? 'page' : undefined"
        @click="go(r.id)"
      >
        {{ r.quickLabel }}
      </button>
    </div>
  </nav>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ROLE_CARDS, roleRoute, type RoleId } from '../data/rights/roles'

const props = defineProps<{ active: RoleId }>()
const router = useRouter()

function go(id: RoleId) {
  if (id === props.active) return
  void router.push(roleRoute(id))
}
</script>

<style scoped>
.role-switch {
  display: flex; align-items: center; gap: 10px; flex-wrap: wrap;
  padding: 8px 12px; border: 1px solid var(--color-border-primary); border-radius: 14px;
  background: var(--color-bg-primary); box-shadow: var(--shadow-card);
}
.role-switch-label { flex: none; font-size: 11.5px; font-weight: 700; color: var(--color-text-tertiary); letter-spacing: .4px; }
.role-switch-list { display: flex; flex-wrap: wrap; gap: 6px; min-width: 0; }
.role-switch-btn {
  min-height: 34px; padding: 0 12px; border-radius: 99px; cursor: pointer;
  border: 1px solid var(--color-border-primary); background: var(--color-bg-secondary);
  color: var(--color-text-secondary); font-family: inherit; font-size: 12px; font-weight: 600;
  transition: border-color .15s ease, background .15s ease, color .15s ease;
}
.role-switch-btn:hover { border-color: var(--color-seal); color: var(--color-seal-text); }
.role-switch-btn.active {
  border-color: var(--color-seal); background: var(--color-seal); color: var(--color-seal-ink);
  font-weight: 700;
}
@media (max-width: 640px) {
  .role-switch { padding: 8px 10px; }
  .role-switch-label { width: 100%; }
  .role-switch-btn { min-height: 32px; padding: 0 10px; font-size: 11.5px; }
}
</style>
