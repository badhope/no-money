<template>
  <div class="ti" :class="[`ti-${size}`, `ti-kind-${kind}`]" aria-hidden="true">
    <svg v-if="kind === 'insurance'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <path class="ti-paper" d="M64 22h32l14 14v42H64z" />
      <path class="ti-paper" d="M96 22v14h14" />
      <path class="ti-line" d="M72 47h24M72 55h20M72 63h16" />
      <circle class="ti-seal-fill" cx="118" cy="30" r="12" />
      <text class="ti-char" x="118" y="35" text-anchor="middle">保</text>
      <circle class="ti-accent" cx="42" cy="62" r="9" />
      <path class="ti-accent-line" d="M42 57v10M38 60h8M38 65h8" />
      <circle class="ti-accent" cx="52" cy="82" r="6" />
    </svg>

    <svg v-else-if="kind === 'contract'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <g transform="rotate(-4 80 52)">
        <rect class="ti-paper" x="48" y="14" width="60" height="74" rx="5" />
        <path class="ti-line" d="M58 28h40M58 37h34M58 46h40M58 55h26M58 64h30" />
        <path class="ti-squiggle" d="M58 76c8-8 12 6 20-2s10 4 16-1" />
        <circle class="ti-seal-ring" cx="98" cy="72" r="11" />
        <text class="ti-char ti-char-sm" x="98" y="76" text-anchor="middle">章</text>
      </g>
      <path class="ti-pen" d="M112 70l24-30 6 5-24 30-9 3z" />
      <path class="ti-line" d="M128 48l6 5" />
    </svg>

    <svg v-else-if="kind === 'social'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <rect class="ti-paper" x="34" y="32" width="68" height="42" rx="7" />
      <rect class="ti-soft" x="50" y="22" width="68" height="42" rx="7" />
      <circle class="ti-accent" cx="58" cy="36" r="6" />
      <path class="ti-line" d="M72 33h34M72 40h40M72 47h28" />
      <circle class="ti-seal-fill" cx="116" cy="68" r="13" />
      <path class="ti-check-white" d="M110 68l4 4 8-9" />
    </svg>

    <svg v-else-if="kind === 'medical'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <rect class="ti-paper" x="36" y="26" width="74" height="48" rx="8" />
      <rect class="ti-seal-soft-fill" x="45" y="35" width="20" height="20" rx="4" />
      <path class="ti-seal-line" d="M55 39v12M49 45h12" />
      <path class="ti-line" d="M73 38h28M73 46h20M73 54h28M73 62h16" />
      <path class="ti-pulse" d="M112 54h8l4-10 5 20 4-10h14" />
      <circle class="ti-accent" cx="132" cy="30" r="5" />
    </svg>

    <svg v-else-if="kind === 'fund'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <path class="ti-paper" d="M44 52L80 24l36 28v30H44z" />
      <path class="ti-line" d="M36 54L80 20l44 34" />
      <rect class="ti-seal-soft-fill" x="68" y="48" width="24" height="24" rx="4" />
      <text class="ti-char ti-char-sm" x="80" y="66" text-anchor="middle">金</text>
      <circle class="ti-accent" cx="122" cy="72" r="9" />
      <path class="ti-accent-line" d="M122 67v10M118 70h8M118 75h8" />
      <path class="ti-line" d="M52 84h56" />
    </svg>

    <svg v-else-if="kind === 'payslip'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <path class="ti-paper" d="M52 12h56v68l-7-5-7 5-7-5-7 5-7-5-7 5-7-5-7 5z" />
      <path class="ti-line" d="M62 26h36M62 36h28M82 36h12M82 44h18" />
      <rect class="ti-seal-soft-fill" x="62" y="54" width="36" height="6" rx="3" />
      <rect class="ti-accent" x="62" y="64" width="22" height="6" rx="3" />
      <circle class="ti-seal-fill" cx="122" cy="34" r="13" />
      <text class="ti-char ti-char-sm" x="122" y="39" text-anchor="middle">薪</text>
      <circle class="ti-accent" cx="40" cy="70" r="8" />
      <path class="ti-accent-line" d="M40 65v10M36 68h8M36 73h8" />
    </svg>

    <svg v-else-if="kind === 'tax'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <rect class="ti-paper" x="46" y="16" width="50" height="68" rx="8" />
      <rect class="ti-soft" x="57" y="26" width="28" height="16" rx="3" />
      <text class="ti-char ti-char-sm" x="71" y="38" text-anchor="middle">%</text>
      <circle class="ti-accent" cx="61" cy="58" r="5" /><circle class="ti-accent" cx="81" cy="58" r="5" />
      <circle class="ti-accent" cx="61" cy="72" r="5" /><circle class="ti-seal-fill" cx="81" cy="72" r="5" />
      <circle class="ti-seal-fill" cx="118" cy="40" r="14" />
      <text class="ti-char ti-char-sm" x="118" y="45" text-anchor="middle">税</text>
      <path class="ti-line" d="M104 68h34M104 76h22" />
    </svg>

    <svg v-else-if="kind === 'archive'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <path class="ti-paper" d="M34 32h42l8 10h42v40H34z" />
      <path class="ti-line" d="M34 48h92M44 58h30M44 66h42" />
      <circle class="ti-seal-fill" cx="112" cy="66" r="12" />
      <text class="ti-char ti-char-sm" x="112" y="70" text-anchor="middle">档</text>
      <path class="ti-line" d="M58 22h30v8H58z" />
    </svg>

    <svg v-else-if="kind === 'intern'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <path class="ti-lanyard" d="M62 14l18 32 18-32" />
      <rect class="ti-paper" x="48" y="40" width="48" height="40" rx="6" />
      <circle class="ti-soft" cx="62" cy="54" r="6" />
      <path class="ti-line" d="M74 50h14M74 58h10M58 68h28" />
      <rect class="ti-seal-soft-fill" x="104" y="48" width="28" height="34" rx="4" />
      <path class="ti-seal-line" d="M110 56h16M110 63h16M110 70h10" />
      <path class="ti-pen" d="M118 36l8 2-2 12-6 1z" />
    </svg>

    <svg v-else-if="kind === 'safety'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <path class="ti-paper" d="M62 16l30 9v23c0 18-12 31-30 38-18-7-30-20-30-38V25z" />
      <path class="ti-check" d="M47 52l10 10 20-22" />
      <circle class="ti-lens" cx="108" cy="60" r="16" />
      <path class="ti-line" d="M119 72l14 14" />
      <path class="ti-line" d="M100 60h16M108 52v16" />
    </svg>

    <svg v-else-if="kind === 'subsidy'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <rect class="ti-paper" x="34" y="34" width="72" height="48" rx="6" />
      <path class="ti-line" d="M34 38l36 26 36-26" />
      <circle class="ti-seal-fill" cx="114" cy="34" r="14" />
      <text class="ti-char ti-char-sm" x="114" y="39" text-anchor="middle">补</text>
      <circle class="ti-accent" cx="122" cy="72" r="9" />
      <path class="ti-accent-line" d="M122 67v10M118 70h8M118 75h8" />
    </svg>

    <svg v-else-if="kind === 'unemployment'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <rect class="ti-paper" x="36" y="38" width="66" height="40" rx="7" />
      <path class="ti-line" d="M58 38v-8c0-4 3-7 7-7h8c4 0 7 3 7 7v8M36 56h66" />
      <rect class="ti-seal-soft-fill" x="62" y="51" width="14" height="10" rx="2" />
      <circle class="ti-seal-fill" cx="116" cy="40" r="15" />
      <path class="ti-check-white" d="M109 40l5 5 9-10" />
      <path class="ti-line" d="M112 72h26M118 80h14" />
    </svg>

    <svg v-else-if="kind === 'flex'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <rect class="ti-paper" x="50" y="14" width="42" height="72" rx="9" />
      <path class="ti-line" d="M59 66h24" />
      <path class="ti-pulse" d="M60 48l8-12 8 10 8-14" />
      <circle class="ti-seal-fill" cx="71" cy="48" r="4" />
      <circle class="ti-accent" cx="112" cy="34" r="10" />
      <path class="ti-accent-line" d="M112 29v10M108 32h8M108 37h8" />
      <path class="ti-line" d="M104 62h24M110 54v16" />
      <circle class="ti-line" cx="112" cy="76" r="5" />
      <circle class="ti-line" cx="124" cy="76" r="5" />
    </svg>

    <svg v-else-if="kind === 'rights'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <path class="ti-line" d="M80 22v58M58 80h44M50 34h60" />
      <path class="ti-paper" d="M50 34l-14 24h28z" />
      <path class="ti-paper" d="M110 34l-14 24h28z" />
      <circle class="ti-seal-fill" cx="80" cy="20" r="7" />
      <rect class="ti-seal-soft-fill" x="108" y="66" width="26" height="16" rx="3" />
      <path class="ti-seal-line" d="M113 72h16M113 77h10" />
    </svg>

    <svg v-else-if="kind === 'job'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <rect class="ti-paper" x="40" y="28" width="68" height="56" rx="7" />
      <path class="ti-line" d="M60 28v-6c0-4 3-7 7-7h12c4 0 7 3 7 7v6M40 46h68" />
      <path class="ti-seal-line" d="M52 58h30M52 66h22M52 74h36" />
      <circle class="ti-lens" cx="112" cy="58" r="15" />
      <path class="ti-line" d="M123 69l12 12" />
    </svg>

    <svg v-else-if="kind === 'leave'" viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <rect class="ti-paper" x="46" y="22" width="64" height="62" rx="8" />
      <path class="ti-line" d="M46 38h64M62 16v12M94 16v12" />
      <circle class="ti-line" cx="62" cy="52" r="3" /><circle class="ti-line" cx="78" cy="52" r="3" /><circle class="ti-seal-fill" cx="94" cy="52" r="4" />
      <circle class="ti-line" cx="62" cy="68" r="3" /><path class="ti-check" d="M88 68l5 5 9-10" />
    </svg>

    <svg v-else viewBox="0 0 160 100">
      <circle class="ti-soft" cx="80" cy="52" r="40" />
      <rect class="ti-paper" x="50" y="18" width="60" height="68" rx="7" />
      <path class="ti-line" d="M62 34h36M62 44h28M62 54h34M62 64h20" />
      <circle class="ti-seal-fill" cx="108" cy="72" r="10" />
      <path class="ti-check-white" d="M103 72l3 3 6-6" />
    </svg>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{ kind?: string; text?: string; size?: 'sm' | 'md' | 'lg' }>()

const KINDS = ['insurance', 'contract', 'social', 'medical', 'fund', 'payslip', 'tax', 'archive', 'intern', 'safety', 'subsidy', 'unemployment', 'flex', 'rights', 'job', 'leave']

function inferKind(text: string): string {
  const t = text.toLowerCase()
  if (/实习生|实习前|实习中|实习协议|实习报酬|学校与三方|留用转正|\.?\bintern\b/.test(t)) {
    if (/安全|防骗|受伤/.test(t)) return 'safety'
    if (/转正/.test(t)) return 'contract'
    return 'intern'
  }
  if (/档案|离校/.test(t)) return 'archive'
  if (/职业伤害|意外|安全|防骗/.test(t)) return 'safety'
  if (/合同|协议|续签|转正|重新入职/.test(t)) return 'contract'
  if (/维权|欠薪|出事|劳动/.test(t)) return 'rights'
  if (/公积金/.test(t)) return 'fund'
  if (/医保|医疗|保障接续|看病/.test(t)) return 'medical'
  if (/五险一金|能交哪几险|入职头月|登记参保|社保|参保/.test(t)) {
    if (/五险一金|能交哪几险|入职头月|登记参保|能交/.test(t)) return 'insurance'
    return 'social'
  }
  if (/工资|对账|第一笔工资|报酬|到手/.test(t)) return 'payslip'
  if (/个税|税/.test(t)) return 'tax'
  if (/补贴|安顿|省钱/.test(t)) return 'subsidy'
  if (/失业|待业|离职手续/.test(t)) return 'unemployment'
  if (/找工作|求职|招聘/.test(t)) return 'job'
  if (/休假|年假|加班/.test(t)) return 'leave'
  if (/灵活|零工|自由职业/.test(t)) return 'flex'
  return 'paper'
}

const kind = computed(() => {
  if (props.kind) return props.kind
  return inferKind(props.text ?? '')
})
const size = computed(() => props.size ?? 'md')
// keep KINDS referenced for the exhaustive list above; helps editors catch typos
void KINDS
</script>

<style scoped>
.ti { display: block; width: 100%; max-width: 190px; margin: 0 auto; line-height: 0; }
.ti-sm { max-width: 120px; }
.ti-lg { max-width: 230px; }
.ti svg { display: block; width: 100%; height: auto; overflow: visible; }
.ti-soft { fill: var(--color-bg-tertiary); opacity: .75; }
.ti-paper { fill: var(--color-bg-primary); stroke: var(--color-text-primary); stroke-width: 1.6; stroke-linejoin: round; }
.ti-line { fill: none; stroke: var(--color-text-secondary); stroke-width: 1.8; stroke-linecap: round; stroke-linejoin: round; }
.ti-seal-fill { fill: var(--color-seal); }
.ti-seal-soft-fill { fill: var(--color-seal-soft); stroke: var(--color-seal); stroke-width: 1.2; }
.ti-seal-line { fill: none; stroke: var(--color-seal-text); stroke-width: 1.8; stroke-linecap: round; }
.ti-seal-ring { fill: none; stroke: var(--color-seal); stroke-width: 1.8; opacity: .85; }
.ti-accent { fill: var(--accent-income); opacity: .9; }
.ti-accent-line { fill: none; stroke: var(--color-bg-primary); stroke-width: 1.5; stroke-linecap: round; }
.ti-check { fill: none; stroke: var(--color-seal); stroke-width: 2.4; stroke-linecap: round; stroke-linejoin: round; }
.ti-check-white { fill: none; stroke: #fff; stroke-width: 2.2; stroke-linecap: round; stroke-linejoin: round; }
.ti-pulse { fill: none; stroke: var(--accent-income); stroke-width: 2.2; stroke-linecap: round; stroke-linejoin: round; }
.ti-pen { fill: var(--color-seal-soft); stroke: var(--color-seal-text); stroke-width: 1.4; stroke-linejoin: round; }
.ti-lanyard { fill: none; stroke: var(--color-text-secondary); stroke-width: 2; stroke-linecap: round; }
.ti-lens { fill: var(--color-bg-primary); stroke: var(--color-text-primary); stroke-width: 2; }
.ti-char { font-family: var(--font-family-display); font-size: 13px; font-weight: 700; fill: #fff; }
.ti-char-sm { font-size: 12px; }
.ti-squiggle { fill: none; stroke: var(--color-text-primary); stroke-width: 1.6; stroke-linecap: round; }
</style>
