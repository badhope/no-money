<template>
  <div class="dashboard">
    <PageHeading />
    <OnboardingHint />

    <section class="ux-page-head dash-head">
      <div class="ux-head-copy">
        <div class="ux-crumb">算一算 <span>/</span> 收入与权益</div>
        <h2 class="ux-title">这份活，<em>到手能剩多少</em>？</h2>
        <p class="ux-lede">
          先办事，再算钱——这一页只负责算钱；入职、补贴、社保医保、维权四个入口在
          <router-link class="dash-link" to="/start">办事入口 →</router-link>。<br>
          口径：当前只支持灵活就业 / 平台按单计价；有工资条的，直接
          <router-link class="dash-link" to="/employee">按工资条算到手 →</router-link>。
        </p>
      </div>
      <div class="ux-head-tools">
        <span class="ux-pill"><i></i>{{ store.rule?.cityName || '本城' }} · {{ store.rule?.year || 2026 }} 版</span>
      </div>
    </section>

    <!-- 规则未就绪（加载中/加载失败）时不得显示 0 值：¥0/0分 会被读成真实结论。
         加载中给骨架屏而不是空白页——空白会让人以为页面坏了。 -->
    <SkeletonLoader v-if="!store.rule && !store.loadError" />
    <n-alert v-else-if="!store.rule" type="error" :show-icon="true" style="margin-bottom: 12px">
      本城规则加载失败，以下数字无法计算。请用顶部提示的「重新加载」重试，或切换城市。
    </n-alert>

    <!-- 测算前提收成一条可展开摘要：原来两条黄色警告占掉 140px，
         把 KPI 推到首屏下。摘要把“假设测算 / 高强度方案”两个关键词留在外面，
         细节展开才看，既不藏风险，也不挡数字。 -->
    <details v-if="caveatCount" class="calc-caveats">
      <summary>
        <span class="cc-badge">测算前提</span>
        <span v-if="provisional" class="cc-tag">假设测算</span>
        <span v-if="overriddenFields.length" class="cc-tag">按实测参数</span>
        <span v-if="dataReady && bestOverwork" class="cc-tag cc-tag-warn">
          高强度方案 {{ store.comparison?.best?.work.dailyHours }}h/天
        </span>
        <span class="cc-more">{{ caveatCount }} 条 · 展开看依据</span>
      </summary>
      <div class="cc-body">
        <div v-if="provisional" class="cc-item cc-item-warn">
          <b>当前结论为假设测算，不能直接用于决策</b>
          <p>
            以下参数尚未回溯官方来源：{{ unverifiedFields.join('、') }}。
            「最优方案」「推荐」只是按这些占位假设算出的排序——请先在左侧「我的计价」填入你 APP 里的真实单价与倍率再参考。
          </p>
        </div>
        <div v-if="overriddenFields.length > 0" class="cc-item cc-item-info">
          <b>计价参数已按你填写的实际值计算</b>
          <p>这些是你自己的流水数据，非官方发布值。</p>
          <p v-if="missingOverrideFields.length">
            仍有 {{ missingOverrideFields.length }} 项沿用占位假设：{{ missingOverrideFields.join('、') }}——补全后结论才完全基于你的流水。
          </p>
        </div>
        <div v-if="dataReady && bestOverwork" class="cc-item cc-item-warn">
          <b>「{{ store.comparison?.best?.name }}」是 {{ store.comparison?.best?.work.dailyHours }} 小时/天的高强度方案</b>
          <p>
            按净收入排序它排第一，但日均超过 12 小时的事故与健康风险显著上升（权益评分已因此扣分）。
            它更适合当作「上限参考」，不建议作为长期节奏——先看「当前方案」的可持续收入。
          </p>
        </div>
      </div>
    </details>

    <!-- KPI 归属说明：这三个数字是「最优方案」的，不是左侧参数那一套。
         不加这句时，用户设 10h 却看到 12h 的钱，会以为工具算错了。 -->
    <div v-if="dataReady" class="kpi-scope">
      <span class="kpi-scope-label">以下为最优方案</span>
      <b class="kpi-scope-name">{{ store.comparison?.best?.name || '—' }}</b>
      <span class="kpi-scope-detail">
        {{ store.comparison?.best?.work.dailyHours }}h/天 ·
        {{ store.comparison?.best?.work.dailyOrders }}单/天 ·
        {{ store.comparison?.best?.work.workDaysMonth }}天/月
      </span>
      <span class="kpi-scope-hint">左侧「当前方案」的数字见 <router-link class="dash-link" to="/scenario">方案对比页</router-link></span>
    </div>

    <!-- KPI Row：数字用滚动动画呈现，让"拖滑块 → 数字变化"的因果可见 -->
    <div class="kpi-row">
      <div class="stat">
        <span class="stat-label">月净收入{{ provisional ? '（假设）' : '' }}</span>
        <span class="stat-value">
          <template v-if="dataReady">
            <AnimatedNumber :value="bestNetMonthly" prefix="¥" />
          </template>
          <template v-else>—</template>
        </span>
        <span class="stat-foot">{{ dataReady ? (store.comparison?.best?.name || '—') : '等待规则加载' }}</span>
      </div>
      <div class="stat">
        <span class="stat-label">年净收入</span>
        <span class="stat-value">
          <template v-if="dataReady">
            <AnimatedNumber :value="bestNetAnnual" prefix="¥" />
          </template>
          <template v-else>—</template>
        </span>
        <span class="stat-foot">含成本扣除</span>
      </div>
      <div class="stat">
        <span class="stat-label">有效时薪</span>
        <span class="stat-value">
          <template v-if="dataReady">
            <AnimatedNumber :value="bestHourly" prefix="¥" :formatter="oneDecimal" />
          </template>
          <template v-else>—</template>
        </span>
        <span class="stat-foot">{{ dataReady ? (store.comparison?.best?.work.dailyHours ?? '—') + 'h/天' : '—' }}</span>
      </div>
      <div class="stat">
        <span class="stat-label">权益评分</span>
        <span class="stat-value" :class="rightsScoreClass">
          <template v-if="dataReady">
            <AnimatedNumber :value="rightsScore" :formatter="scoreFormatter" />
          </template>
          <template v-else>—</template>
        </span>
        <span class="stat-foot">{{ dataReady ? rightsLevel : '等待规则加载' }}</span>
      </div>
    </div>

    <!-- 一眼看懂：左边权益评分环，右边收支结构图，并排摆在 KPI 正下方。
         原先权益是「一条横线 + 五条文字」，图还折在折叠面板里，首屏一张图都看不到。 -->
    <div class="dash-visual-grid">
      <n-card title="权益保障评估" class="card">
        <div class="rights-row">
          <div class="rights-score-box">
            <div class="rs-gauge-wrap">
              <svg
                class="rs-gauge"
                viewBox="0 0 120 120"
                role="img"
                :aria-label="`权益保护评分 ${rightsScore} / 100，${rightsLevel}`"
              >
                <circle class="rs-gauge-track" cx="60" cy="60" r="52" />
                <circle
                  class="rs-gauge-fill"
                  cx="60"
                  cy="60"
                  r="52"
                  :stroke="barColor"
                  :stroke-dasharray="`${gaugeDash} 999`"
                />
              </svg>
              <div class="rs-gauge-center">
                <span class="rs-value" :class="rightsScoreClass">{{ rightsScore }}<small>/100</small></span>
                <span class="rs-level">{{ rightsLevel }}</span>
              </div>
            </div>
          </div>
          <div class="rights-flags">
            <div class="rf-title">保障缺口 {{ rightsFlags.length }} 项</div>
            <div class="rf-list">
              <div v-for="(flag, i) in rightsFlags" :key="i" class="rf-item">
                <span class="rf-dot"></span>{{ flag }}
              </div>
            </div>
            <n-button size="small" @click="router.push('/rights')" ghost style="margin-top:8px">前往权益护航 →</n-button>
          </div>
        </div>
      </n-card>

      <n-card title="收支结构" class="card">
        <template #header-extra>
          <span class="dash-card-note">当前最优方案 · 每月</span>
        </template>
        <ChartBox
          :option="pieOption"
          :height="252"
          label="收支结构饼图：实得净收入、运营成本、个税、社保的构成"
        />
      </n-card>
    </div>

    <!-- 收入波动与风险：单点数字会让人误以为是稳定现金流 -->
    <n-card v-if="volatility" title="这个收入有多稳？—— 收入波动与应急储备" class="card" style="margin-top: 12px">
      <n-alert type="info" :show-icon="true" style="margin-bottom: 10px">
        上面的 ¥{{ bestNetMonthly.toLocaleString() }} 是<strong>点估计</strong>。灵活就业的收入会波动，
        更该看「最差的月份能有多少」——按 {{ (volatilityCv * 100).toFixed(0) }}% 的月度波动率
        模拟 {{ volatility.sampleSize }} 个月、逐月扣掉固定成本（固定种子，可复现）。
      </n-alert>

      <!-- 收入区间尺：P10–P90 落在整段模拟区间里的位置，中点竖线是 P50 -->
      <div v-if="volRange" class="vol-scale" aria-hidden="true">
        <div class="vol-scale-track">
          <span class="vol-scale-band" :style="{ left: volRange.left + '%', width: volRange.width + '%' }"></span>
          <span class="vol-scale-pin" :style="{ left: volRange.median + '%' }"></span>
        </div>
        <div class="vol-scale-ends">
          <span>模拟最差 ¥{{ Math.round(volatility.min).toLocaleString() }}</span>
          <span>模拟最好 ¥{{ Math.round(volatility.max).toLocaleString() }}</span>
        </div>
      </div>

      <div class="vol-controls">
        <span class="vc-label">月度波动率假设</span>
        <n-slider :value="Math.round(volatilityCv * 100)" :min="5" :max="60" :step="5" style="flex:1;max-width:260px"
          @update:value="(v: number) => store.volatilityCv = v / 100" />
        <span class="vc-value">{{ (volatilityCv * 100).toFixed(0) }}%</span>
      </div>

      <n-grid :x-gap="12" cols="2 m:4" responsive="screen" style="margin-top: 8px">
        <n-gi>
          <div class="vol-stat"><span class="vs-label">最差 10% 月份</span><span class="vs-value danger">¥{{ Math.round(volatility.p10).toLocaleString() }}</span><span class="vs-foot">P10 分位</span></div>
        </n-gi>
        <n-gi>
          <div class="vol-stat"><span class="vs-label">中位数月份</span><span class="vs-value">¥{{ Math.round(volatility.p50).toLocaleString() }}</span><span class="vs-foot">P50 分位</span></div>
        </n-gi>
        <n-gi>
          <div class="vol-stat"><span class="vs-label">最好 10% 月份</span><span class="vs-value ok">¥{{ Math.round(volatility.p90).toLocaleString() }}</span><span class="vs-foot">P90 分位</span></div>
        </n-gi>
        <n-gi>
          <div class="vol-stat"><span class="vs-label">收入不够覆盖成本的月份</span><span class="vs-value danger">{{ (volatility.belowCostMonthRatio * 100).toFixed(1) }}%</span><span class="vs-foot">低于生存线</span></div>
        </n-gi>
      </n-grid>

      <n-alert type="warning" :show-icon="true" style="margin-top: 10px">
        <div><b>应急储备建议：¥{{ Math.round(buffer.recommendedBuffer).toLocaleString() }}</b></div>
        <div style="margin-top:4px;font-size:12px">{{ buffer.rationale }}</div>
      </n-alert>
      <p class="vol-boundary">
        模型边界：乘性波动假设（收入恒为正、波动幅度与收入成比例），未建模封号/伤病等断流事件；
        波动率是假设，请按自己的实际流水调整。此处的储备建议不含社保断缴与债务月供。
      </p>
    </n-card>

    <!-- 洞察 + 排行：默认收起 -->
    <FoldCard
      title="决策洞察与方案排行"
      :summary="`${insights.length} 条洞察 · ${rankedScenarios.length} 个方案`"
      style="margin-top: 12px"
    >
      <n-grid :x-gap="12" cols="1 m:3" responsive="screen">
        <n-gi :span="1">
          <n-card title="决策洞察" class="card">
            <ul class="insight-list">
              <li v-for="(insight, i) in insights" :key="i">{{ insight }}</li>
            </ul>
            <n-empty v-if="!insights.length" description="调整参数后生成决策建议" style="padding: 20px 0" />
          </n-card>
        </n-gi>
        <n-gi :span="2">
          <n-card title="方案排行榜" class="card">
            <template #header-extra>
              <n-button text size="small" @click="router.push('/scenario')">方案对比实验室 →</n-button>
            </template>
            <n-data-table :data="rankedScenarios" :columns="rankCols" :bordered="false" :single-line="false" size="small" />
          </n-card>
        </n-gi>
      </n-grid>
    </FoldCard>
  </div>
</template>

<script setup lang="ts">
import { createPageHeading } from '../components/PageHeading'
const PageHeading = createPageHeading('dashboard')

import { computed } from 'vue'
import { useRouter } from 'vue-router'
import type { EChartsCoreOption } from 'echarts/core'
import { NCard, NGrid, NGi, NEmpty, NDataTable, NButton, NAlert, NSlider, type DataTableColumns } from 'naive-ui'
import { useMainStore } from '../stores/main'
import AnimatedNumber from '../components/AnimatedNumber.vue'
import SkeletonLoader from '../components/SkeletonLoader.vue'
import { simulateIncomeDistribution, recommendBuffer } from '../domain/income/volatility'
import { chartColors } from '../utils/chart'
import { scoreTier, scoreLevel, TIER_COLORS } from '../utils/score'
import ChartBox from '../components/ChartBox.vue'
import FoldCard from '../components/FoldCard.vue'
import OnboardingHint from '../components/OnboardingHint.vue'

const router = useRouter()
const store = useMainStore()

/** 规则就绪才显示数字：加载中/失败时展示「—」，避免 0 被误读为真实结论 */
const dataReady = computed(() => !!store.rule && !!store.comparison?.best)

/** 占位数据门禁：最优方案建立在未核实参数上时，措辞降级为「假设测算」 */
const provisional = computed(() => store.comparison?.best?.dataQuality?.provisional === true)
const unverifiedFields = computed(() => store.comparison?.best?.dataQuality?.unverifiedFields ?? [])
const overriddenFields = computed(() => store.comparison?.best?.dataQuality?.overriddenFields ?? [])
const missingOverrideFields = computed(() => store.comparison?.best?.dataQuality?.missingOverrideFields ?? [])

/**
 * 收入波动：以当前方案的**月毛收入**为均值做乘性波动模拟，
 * 再逐月扣除固定支出得到净收入分布。
 * 为什么不用净收入当均值：净收入永远为正，会导致「收入不够覆盖成本」的
 * 月份统计恒为 0（生存线指标失效），储备建议也会把成本重复计入。
 * 固定种子保证同一参数下结果稳定（不是每次刷新都跳）。
 */
const volatilityCv = computed(() => store.volatilityCv)
const volatility = computed(() => {
  const best = store.comparison?.best
  if (!best) return null
  return simulateIncomeDistribution(best.income.grossIncome, { cv: volatilityCv.value, months: 600, seed: 20260101 }, best.costBreakdown.total)
})
const buffer = computed(() => {
  const best = store.comparison?.best
  if (!best || !volatility.value) return { recommendedBuffer: 0, months: 3, rationale: '' }
  return recommendBuffer(best.netMonthly, best.costBreakdown.total, volatility.value)
})

const bestNetMonthly = computed(() => store.comparison?.best?.netMonthly || 0)
const bestNetAnnual = computed(() => store.comparison?.best?.netAnnual || 0)
/** 数值型时薪：交给 AnimatedNumber 做滚动，格式化由 oneDecimal 负责 */
const bestHourly = computed(() => store.comparison?.best?.netHourly ?? 0)
const oneDecimal = (n: number) => n.toFixed(1)
/** 评分显示为 "62/100"，动画过程中也要保持这个形状 */
const scoreFormatter = (n: number) => `${Math.round(n)}/100`
/** 最优方案是否属于超长工时（≥12h/天）：用于在页顶明确提示，而不是默默推荐 */
const bestOverwork = computed(() => (store.comparison?.best?.work.dailyHours ?? 0) >= 12)
const caveatCount = computed(
  () => (provisional.value ? 1 : 0) + (overriddenFields.value.length > 0 ? 1 : 0) + (dataReady.value && bestOverwork.value ? 1 : 0),
)

// 统一权益评分（越高越好）
const bestScenario = computed(() => store.comparison?.best)
const rightsScore = computed(() => bestScenario.value?.rightsScore ?? 0)
const rightsFlags = computed(() => bestScenario.value?.rightsFlags || [])
const rightsLevel = computed(() => scoreLevel(rightsScore.value))
const rightsScoreClass = computed(() => ({ good: 'text-safe', mid: 'text-warn', bad: 'text-danger' })[scoreTier(rightsScore.value)])
const barColor = computed(() => TIER_COLORS[scoreTier(rightsScore.value)])
/** 环形仪表弧长：半径 52 的圆周长 ≈ 326.7，按评分比例取弧段 */
const gaugeDash = computed(() => (Math.max(0, Math.min(100, rightsScore.value)) / 100) * 2 * Math.PI * 52)

/** 收入区间尺：P10–P90 落在 [min, max] 里的位置（%），中位线用 P50 */
const volRange = computed(() => {
  const v = volatility.value
  if (!v || v.max <= v.min) return null
  const span = v.max - v.min
  const pct = (x: number) => Math.min(100, Math.max(0, ((x - v.min) / span) * 100))
  return {
    left: pct(v.p10),
    width: Math.max(2, pct(v.p90) - pct(v.p10)),
    median: pct(v.p50),
  }
})

const insights = computed(() => store.comparison?.best?.keyInsights || [])

interface RankRow { rank: number; name: string; netAnnual: number; netMonthly: number; rights: number; tag: string }
const rankedScenarios = computed<RankRow[]>(() => {
  const comp = store.comparison
  if (!comp) return []
  return comp.ranking.map((r, i) => {
    const s = comp.scenarios.find(sc => sc.id === r.id)
    return { rank: i + 1, name: r.label, netAnnual: r.netAnnual, netMonthly: s?.netMonthly || 0, rights: s?.rightsScore || 0, tag: s?.recommendation || 'viable' }
  })
})

const rankCols: DataTableColumns<RankRow> = [
  { title: '#', key: 'rank', width: 48, align: 'center' },
  { title: '方案', key: 'name' },
  { title: '年净收入', key: 'netAnnual', align: 'right', render: (row) => '¥' + row.netAnnual.toLocaleString() },
  { title: '月净收入', key: 'netMonthly', align: 'right', render: (row) => '¥' + row.netMonthly.toLocaleString() },
  { title: '权益', key: 'rights', width: 60, align: 'center' },
  // 占位数据下把「推荐」换成「假设」：评级只是占位假设下的相对排序，不是真实建议
  { title: '评级', key: 'tag', width: 72, align: 'center', render: (row) => provisional.value ? '假设' : row.tag === 'recommended' ? '推荐' : row.tag === 'viable' ? '可行' : '有风险' },
]

const pieOption = computed<EChartsCoreOption>(() => {
  void store.isDark
  const best = store.comparison?.best
  if (!best) return {}
  const P = chartColors()
  // 环形图不放外置标签：卡片只有半栏宽，引线和图例文字会叠成一团。
  // 图例在右侧竖排，鼠标悬停看金额（tooltip），图本身只负责「构成比例」这一件事。
  return {
    tooltip: { trigger: 'item' },
    legend: {
      orient: 'vertical', right: 6, top: 'center', itemWidth: 12, itemHeight: 12, itemGap: 10,
      textStyle: { fontSize: 12, color: P.legendText },
    },
    series: [{
      type: 'pie', radius: ['54%', '80%'], center: ['30%', '50%'], avoidLabelOverlap: false,
      label: { show: false }, labelLine: { show: false },
      emphasis: { scale: true, scaleSize: 4 },
      data: [
        { value: best.netMonthly, name: '实得净收入', itemStyle: { color: P.primary } },
        { value: best.costBreakdown.total, name: '运营成本', itemStyle: { color: P.warn } },
        { value: Math.round(best.tax.annualTax / 12), name: '个税', itemStyle: { color: P.gray } },
        { value: best.benefit.totalMonthly, name: '社保', itemStyle: { color: P.light } }
      ]
    }]
  }
})
</script>

<style scoped>
/* 一条窄带：先办事再算钱 + 口径，两行小字说完 */
.dash-strip {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 11px 16px;
  margin: 0 0 12px;
  background: var(--color-bg-secondary);
  border-left: 3px solid var(--color-primary-500);
  border-radius: var(--radius-md);
}
.dash-strip-line { margin: 0; font-size: var(--font-size-base); line-height: 1.6; color: var(--color-text-secondary); }
.dash-strip-line b { color: var(--color-text-primary); }
.dash-strip-muted { font-size: var(--font-size-xs); color: var(--color-text-tertiary); }
.dash-link { display: inline-flex; align-items: center; min-height: 24px; vertical-align: middle; color: var(--color-text-brand); font-weight: 600; text-decoration: none; white-space: nowrap; }
.dash-link:hover { text-decoration: underline; }

/* 测算前提：折叠时只占一条，关键词仍露在外面 */
.calc-caveats {
  margin: 0 0 12px;
  padding: 10px 14px;
  background: var(--color-alert-bg-warning);
  border: 1px solid var(--color-alert-border-warning);
  border-radius: var(--radius-md);
}
.calc-caveats summary {
  display: flex; align-items: center; flex-wrap: wrap; gap: 8px;
  min-height: 16px; cursor: pointer; list-style: none;
}
.calc-caveats summary::-webkit-details-marker { display: none; }
.cc-badge {
  flex: none; padding: 1px 8px; border-radius: var(--radius-full);
  background: var(--color-bg-primary); color: var(--color-text-warning);
  font-size: var(--font-size-xs); font-weight: 700;
}
.cc-tag {
  padding: 1px 8px; border-radius: var(--radius-full);
  background: rgba(180, 83, 9, .1); color: var(--color-text-primary);
  font-size: var(--font-size-xs); font-weight: 650;
}
.cc-tag-warn { background: rgba(185, 28, 28, .1); color: var(--color-text-danger); }
.cc-more { margin-left: auto; font-size: var(--font-size-xs); color: var(--color-text-secondary); }
.cc-body { display: flex; flex-direction: column; gap: 10px; margin-top: 10px; padding-top: 10px; border-top: 1px dashed var(--color-border-primary); }
.cc-item { padding-left: 10px; border-left: 3px solid var(--color-warning-500); }
.cc-item-info { border-left-color: var(--color-success-500); }
.cc-item b { font-size: var(--font-size-sm); color: var(--color-text-primary); }
.cc-item p { margin: 4px 0 0; font-size: var(--font-size-xs); line-height: 1.65; color: var(--color-text-secondary); }

.kpi-scope {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: var(--space-2);
  padding: 0 0 var(--space-2) 2px;
  font-size: var(--font-size-xs);
  color: var(--color-text-tertiary);
}

.kpi-scope-label {
  color: var(--color-text-secondary);
}

.kpi-scope-name {
  color: var(--color-text-brand);
  font-weight: var(--font-weight-semibold);
}

.kpi-scope-detail {
  font-family: var(--font-family-num);
  font-variant-numeric: tabular-nums;
}

.kpi-scope-hint {
  margin-left: auto;
  font-size: 10px;
}

@media (max-width: 768px) {
  .kpi-scope-hint { margin-left: 0; width: 100%; }
}

/* 一眼看懂：左评分环 + 右收支图，并排 */
.dash-visual-grid {
  display: grid;
  grid-template-columns: minmax(0, .95fr) minmax(0, 1.05fr);
  gap: 12px;
  margin-top: 12px;
  align-items: stretch;
}
.dash-visual-grid > * { min-width: 0; }
.dash-card-note { font-size: var(--font-size-xs); color: var(--color-text-tertiary); }

.rights-row { display: flex; gap: 14px; align-items: center; }
.rights-score-box {
  flex: none; width: 168px;
  display: flex; flex-direction: column; align-items: center;
  padding-right: 10px;
  border-right: 1px solid var(--color-border-primary);
}
.rs-gauge-wrap { position: relative; width: 144px; height: 144px; }
.rs-gauge { width: 100%; height: 100%; transform: rotate(-90deg); }
.rs-gauge-track { fill: none; stroke: var(--color-bg-tertiary); stroke-width: 12; }
.rs-gauge-fill { fill: none; stroke-width: 12; stroke-linecap: round; transition: stroke-dasharray .5s; }
.rs-gauge-center {
  position: absolute; inset: 0;
  display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 1px;
}
.rs-value { font-size: 30px; font-weight: 750; color: var(--color-text-primary); line-height: 1.1; font-variant-numeric: tabular-nums; }
.rs-value small { font-size: 12px; font-weight: 500; color: var(--color-text-tertiary); margin-left: 1px; }
.rs-level { font-size: var(--font-size-xs); color: var(--color-text-secondary); }
.rights-flags { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.rf-title { font-size: var(--font-size-xs); font-weight: 650; color: var(--color-text-primary); margin-bottom: 4px; }
.rf-list { flex: 1; display: flex; flex-direction: column; gap: 3px; max-height: 132px; overflow-y: auto; }
.rf-item { font-size: var(--font-size-xs); color: var(--color-text-secondary); line-height: 1.55; display: flex; align-items: flex-start; gap: 6px; }
.rf-item span:last-child { min-width: 0; }
.rf-dot { width: 4px; height: 4px; border-radius: 50%; background: var(--color-text-warning); flex-shrink: 0; margin-top: 7px; }

/* 收入区间尺 */
.vol-scale { margin: 2px 0 12px; }
.vol-scale-track {
  position: relative; height: 12px; border-radius: var(--radius-full);
  background: var(--color-bg-tertiary);
}
.vol-scale-band {
  position: absolute; top: 0; bottom: 0; border-radius: var(--radius-full);
  background: linear-gradient(90deg, var(--color-warning-500), var(--color-primary-500));
  opacity: .82;
}
.vol-scale-pin {
  position: absolute; top: -3px; bottom: -3px; width: 3px; margin-left: -1px;
  border-radius: 2px; background: var(--color-text-primary);
}
.vol-scale-ends {
  display: flex; justify-content: space-between; margin-top: 4px;
  font-size: var(--font-size-xs); color: var(--color-text-tertiary);
  font-variant-numeric: tabular-nums;
}

@media (max-width: 900px) {
  .dash-visual-grid { grid-template-columns: 1fr; }
}
/* 窄屏改纵向：评分环 + 缺口列表在 390px 视口里会把文字挤成竖条。
   必须写在基础规则之后，否则同特异性下基础规则的 width/border 会覆盖它 */
@media (max-width: 640px) {
  .rights-row { flex-direction: column; align-items: stretch; }
  .rights-score-box {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid var(--color-border-primary);
    padding: 0 0 10px;
  }
  .rf-list { max-height: none; }
}
.vol-controls { display: flex; align-items: center; gap: 10px; }
.vc-label { font-size: 12px; color: var(--color-text-secondary); white-space: nowrap; }
.vc-value { font-size: 13px; font-weight: 600; color: var(--color-text-primary); min-width: 40px; }
.vol-stat { display: flex; flex-direction: column; gap: 2px; padding: 8px 0; }
.vs-label { font-size: 12px; color: var(--color-text-secondary); }
.vs-value { font-size: 20px; font-weight: 600; color: var(--color-text-primary); }
.vs-value.ok { color: var(--color-text-success); }
.vs-value.danger { color: var(--color-text-danger, #d03050); }
.vs-foot { font-size: 11px; color: var(--color-text-tertiary); }
.vol-boundary { font-size: 11px; color: var(--color-text-tertiary); line-height: 1.6; margin: 8px 0 0; }

</style>
